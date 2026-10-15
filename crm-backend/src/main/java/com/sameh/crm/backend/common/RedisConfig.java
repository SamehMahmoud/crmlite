package com.sameh.crm.backend.common;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sameh.crm.backend.domains.auth.services.CrmUserDetails;

@Configuration 
public class RedisConfig {

@Bean
    public RedisTemplate<String, CrmUserDetails> redisTemplate(RedisConnectionFactory connectionFactory) {

        RedisTemplate<String, CrmUserDetails> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        // Key & Hash Key Serializers
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        template.setKeySerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);

        // Modern JSON Serializer replacing Jackson2JsonRedisSerializer
        RedisSerializer<Object> jsonSerializer = RedisSerializer.json();

        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);

        template.afterPropertiesSet();

        return template;
    }
    

}
