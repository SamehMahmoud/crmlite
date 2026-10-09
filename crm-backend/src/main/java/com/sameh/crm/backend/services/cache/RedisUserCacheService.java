package com.sameh.crm.backend.services.cache;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.sameh.crm.backend.services.CrmUserDetails;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

@Service 
public class RedisUserCacheService implements UserCacheService {

    private static final String CIRCUIT_BREAKER_NAME = "rediscache";

    private static final Logger LOG = LoggerFactory.getLogger(RedisUserCacheService.class);


    private RedisTemplate<String,CrmUserDetails> redisTemplate;

    @Autowired 
    public RedisUserCacheService(RedisTemplate<String, CrmUserDetails> template){
        this.redisTemplate = template;
    }

    @Override
    @CircuitBreaker(name = CIRCUIT_BREAKER_NAME, fallbackMethod = "getFullback")
    public Optional<CrmUserDetails> get(String id) {
        LOG.info("Calling GET --------------------------> " + id);
        CrmUserDetails details = null;
        if(id != null){
            String key = buildKey(id);
            details = this.redisTemplate.opsForValue().get(key);
        }
        return Optional.ofNullable(details);
    }

    protected Optional<CrmUserDetails> getFullback(String id, Throwable ex){
        if(ex.getClass() == CallNotPermittedException.class){
            LOG.warn("The Circuit breaker is OPEN while trying to load object id " + id , ex.getMessage());
        }
        return Optional.empty();
    }

    @Override
    @CircuitBreaker(name = CIRCUIT_BREAKER_NAME, fallbackMethod = "putFallback")
    public void put(CrmUserDetails userDetails) {
        doPut(userDetails);
    }

    private void doPut(CrmUserDetails userDetails) {
        if(userDetails != null){
            String key = buildKey(userDetails.getId());
            this.redisTemplate.opsForValue().set(key, userDetails);
        }
    }

    protected void putFallback(CrmUserDetails crmUserDetails, Throwable thrw){
        if(thrw.getClass() == CallNotPermittedException.class){
            LOG.warn("---------------------------------------------------");
            LOG.warn("Circuit breaker interceped the call to Redis cache");
            LOG.warn("---------------------------------------------------");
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
    @CircuitBreaker(name=CIRCUIT_BREAKER_NAME, fallbackMethod = "putFallback")
    public void putAsync(CrmUserDetails userDetails) {
        doPut(userDetails);
    }

}
