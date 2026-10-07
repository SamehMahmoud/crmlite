package com.sameh.crm.backend.services;

import java.util.Collections;
import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.sameh.crm.backend.entities.User;
import com.sameh.crm.backend.repositories.UserRepository;
import com.sameh.crm.backend.services.cache.UserCacheService;

@Service
public class CrmUserDetailsService implements UserDetailsService {


    private static final String EMAIL_REGEX = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
    private static final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);

    
    private UserRepository userRepository;

    private UserCacheService cacheService;

    @Autowired 
    public CrmUserDetailsService(UserRepository repository, UserCacheService cacheService){
        this.userRepository = repository;
        this.cacheService = cacheService;
    }
    

    protected boolean isEmail(String input){
        if(input == null)
            return false;
        return EMAIL_PATTERN.matcher(input.trim()).matches();
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        
        Optional<User> userOpt = null;

        if(isEmail(username)){
            userOpt = this.userRepository.findByEmail(username);
        }else{
            userOpt = this.userRepository.findByUsername(username);
        }

        User user = userOpt.orElseThrow(() -> new UsernameNotFoundException("Invalid username or email"));

        UserDetails details = new CrmUserDetails(user);

        return details;
    }

    public CrmUserDetails findByUserId(String userId){


        Optional<CrmUserDetails> userOpt = loadFromCache(userId);

        CrmUserDetails details = userOpt.orElseGet(()->{
            
            User userEntity = userRepository.findById(userId).orElseThrow(()-> new UsernameNotFoundException("Invalid user id " + userId));
            
            CrmUserDetails userDetails = new CrmUserDetails(userEntity);

            // put to the cache
            CrmUserDetailsService.this.putInCache(userDetails);

            return userDetails;
        
        });

        return details;

    }

    // this method is supposed to be controlled using Circuit breaker
    protected Optional<CrmUserDetails> loadFromCache(String id){
        return this.cacheService.get(id);
    }

    // this method is supposed to be controlled using Circuit breaker
    protected void putInCache(CrmUserDetails userDetails){
        this.cacheService.putAsync(userDetails);
    }

}
