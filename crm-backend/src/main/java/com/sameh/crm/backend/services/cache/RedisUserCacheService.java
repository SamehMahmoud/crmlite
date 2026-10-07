package com.sameh.crm.backend.services.cache;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.sameh.crm.backend.services.CrmUserDetails;

@Service 
public class RedisUserCacheService implements UserCacheService {


    private RedisTemplate<String,CrmUserDetails> redisTemplate;

    @Autowired 
    public RedisUserCacheService(RedisTemplate<String, CrmUserDetails> template){
        this.redisTemplate = template;
    }

    @Override
    public Optional<CrmUserDetails> get(String id) {
        CrmUserDetails details = null;
        if(id != null){
            String key = buildKey(id);
            details = this.redisTemplate.opsForValue().get(key);
        }
        return Optional.ofNullable(details);
    }

    @Override
    public void put(CrmUserDetails userDetails) {
        if(userDetails != null){
            String key = buildKey(userDetails.getId());
            this.redisTemplate.opsForValue().set(key, userDetails);
        }
    }

    @Override
    public void evict(String id) {
        if(id != null){
            String key = buildKey(id);
            this.redisTemplate.delete(key);
        }
    }

    protected String buildKey(String id){
        return "user:" + id;
    }

    @Override
    @Async
    public void putAsync(CrmUserDetails userDetails) {
        put(userDetails);
    }

}
