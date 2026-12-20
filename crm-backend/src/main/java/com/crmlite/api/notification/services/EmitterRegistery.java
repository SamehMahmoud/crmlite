package com.crmlite.api.notification.services;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import com.crmlite.api.organization.entities.UserOrg;
import com.crmlite.api.organization.entities.UserOrg.UserRole;
import com.google.common.util.concurrent.Striped;

@Component
@Scope(value = ConfigurableBeanFactory.SCOPE_SINGLETON)
public class EmitterRegistery {

    private static final Striped<Lock> striped = Striped.lock(500);

    private static record LockKey(String orgId, String userId) {
    }

    private static Lock getStripedLock(String orgId, String userId){
        LockKey key = new LockKey(orgId, userId);
        return striped.get(key);
    }

    private static class Org{
        
        private final Map<UserOrg.UserRole, Map<String, Set<SseEmitter>>> emitterGroups;

        private final String orgId;

        Org(String orgId){
            this.emitterGroups = new ConcurrentHashMap<>();
            this.emitterGroups.put(UserRole.OWNER, new ConcurrentHashMap<>());
            this.emitterGroups.put(UserRole.ADMIN, new ConcurrentHashMap<>());
            this.emitterGroups.put(UserRole.MEMBER, new ConcurrentHashMap<>());
            this.orgId = orgId;
        }
        
        public Collection<SseEmitter> getEmitters(UserRole role) {
            Map<String, Set<SseEmitter>> roleEmitters = this.emitterGroups.get(role);
            List<SseEmitter> result = new ArrayList<>();
            for(Set<SseEmitter> emitters : roleEmitters.values()){
                result.addAll(emitters);
            }
            return result;
        }

        public Set<SseEmitter> getUserEmitters(String id){
            for(UserRole role : UserRole.values()){
                Map<String, Set<SseEmitter>> roleEmitters = this.emitterGroups.get(role);
                if(roleEmitters.containsKey(id))
                    return Set.copyOf(roleEmitters.get(id));
            }
            return Set.of();
        }

        

        public SseEmitter addUser(String userId, UserRole role){

            Lock lock = getStripedLock(orgId, userId);

            lock.lock();
            
            try{


                for(UserRole currentRole : UserRole.values()){

                    Map<String, Set<SseEmitter>> usersEmitterMap = this.emitterGroups.get(currentRole);

                    if(currentRole != role){

                        Set<SseEmitter> userCurrentEmitters = usersEmitterMap.remove(userId);

                        if(userCurrentEmitters != null){

                            this.emitterGroups.get(role).computeIfAbsent(userId, key-> ConcurrentHashMap.newKeySet()).addAll(userCurrentEmitters);
                            
                        }
                        
                    }

                }

                Map<String, Set<SseEmitter>> usersEmitterMap = this.emitterGroups.get(role);

                Set<SseEmitter> emitterSet = usersEmitterMap.computeIfAbsent(userId, key-> ConcurrentHashMap.newKeySet());
                
                SseEmitter newemitter = new SseEmitter(Long.MAX_VALUE);
                
                emitterSet.add(newemitter);

                Runnable cleanup = ()->{
                    Lock lockx = getStripedLock(orgId, userId);
                    lockx.lock();
                    try{
                        if(emitterSet.remove(newemitter) && emitterSet.isEmpty()){
                            for(UserRole userRole : UserRole.values()){
                                emitterGroups.get(userRole).remove(userId, emitterSet);
                            }
                        }
                    }finally{
                        lockx.unlock();
                    }
                    
                };
                
                newemitter.onCompletion(cleanup);
                
                newemitter.onTimeout(cleanup);
                
                newemitter.onError((e)->cleanup.run());

                return newemitter;

            }catch(Exception ex){
                ex.printStackTrace();
                throw new RuntimeException(ex);
            }finally{
                lock.unlock();
            }
            
        }

        public boolean changeUserRole(String userId, UserRole newRole){
            Lock lock = getStripedLock(orgId, userId);
            lock.lock();
            boolean result = false;
            try{
                for(UserRole role : UserRole.values()){

                    if(newRole == role){
                        if(this.emitterGroups.get(role).containsKey(userId))
                            result = true;
                        continue;
                    }
                    
                    Map<String, Set<SseEmitter>> roleEmitters = this.emitterGroups.get(role);
                    
                    Set<SseEmitter> emitters = roleEmitters.remove(userId);
                    
                    if(emitters != null){
                        this.emitterGroups.get(newRole).computeIfAbsent(userId, key-> ConcurrentHashMap.newKeySet()).addAll(emitters);
                        result = true;
                    }
                }
            }finally{
                lock.unlock();
            }
            return result;
        }

        /*
            Remove entirly from the org
        */
        public void removeUser(String id){
            Lock lock = getStripedLock(orgId, id);
            lock.lock();
            List<SseEmitter> emittersToComplete = new ArrayList<>();
            try{
                for(UserRole role : UserRole.values()){
                    Map<String, Set<SseEmitter>> userEmitters = this.emitterGroups.get(role);
                    Set<SseEmitter> emitters = userEmitters.remove(id);
                    if(emitters != null){
                        emittersToComplete.addAll(emitters);
                    }
                }
            }catch(Exception ex){
                ex.printStackTrace();
                throw new RuntimeException(ex);
            }finally{
                lock.unlock();
            }
            emittersToComplete.forEach(SseEmitter::complete);
        }

        public boolean isUserOnline(String userId, UserRole roleForFastLookup){
            Lock lock = getStripedLock(orgId, userId);
            lock.lock();
            try {
                if(roleForFastLookup != null){
                    Set<SseEmitter> existing = this.emitterGroups.get(roleForFastLookup).get(userId);
                    if(existing != null && !existing.isEmpty())
                        return true;
                }
                for(UserRole role : UserRole.values()){
                    if(role == roleForFastLookup){
                        continue;
                    }
                    Set<SseEmitter> existing = this.emitterGroups.get(role).get(userId);
                    if(existing != null && !existing.isEmpty())
                        return true;
                }
                return false;
            } finally{
                lock.unlock();
            }
            
        }
    }

    private final Map<String, Org> orgMap;

    EmitterRegistery(){
        orgMap = new ConcurrentHashMap<String, Org>();
    }

    public SseEmitter initEmitter(String orgId, String userId, UserOrg.UserRole role){
        Org org = orgMap.computeIfAbsent(orgId, key -> new Org(key));
        return org.addUser(userId, role);
    }

    /*
        Remove entirly from the org. E.g., User blocked or kicked from the org
    */
    public void removeUser(String orgId, String userId){
        Org org = orgMap.get(orgId);
        if(org != null)
            org.removeUser(userId);
    }

    public boolean changeUserRole(String orgId, String userId, UserRole newRole){
        Org org = orgMap.get(orgId);
        if(org != null)
            return org.changeUserRole(userId, newRole);
        return false;
    }

    public boolean isUserOnline(String orgId, String userId, UserRole roleForFastLookup){
        Org org = orgMap.get(orgId);
        if(org != null)
            return org.isUserOnline(userId, roleForFastLookup);
        return false;        
    }

    public Collection<SseEmitter> getUserEmitters(String orgId, String userId){
        Org org = orgMap.get(orgId);
        if(org != null){
            return org.getUserEmitters(userId);
        }
        return Collections.emptyList();
    }

    public Collection<SseEmitter> getEmittersGroup(String orgId, UserRole role){
        Org org = orgMap.get(orgId);
        if(org != null){
            return org.getEmitters(role);
        }
        return Collections.emptyList();       
    }


}
