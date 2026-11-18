package edu.campus.gongkao.cache;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import java.time.Duration;
import java.util.function.Supplier;

@Component
public class PlatformCache {
    private final StringRedisTemplate redis; private final ObjectMapper json;
    public PlatformCache(StringRedisTemplate redis,ObjectMapper json){this.redis=redis;this.json=json;}
    public <T>T getOrLoad(String key,Duration ttl,TypeReference<T> type,Supplier<T> loader){
        try{String cached=redis.opsForValue().get(key);if(cached!=null)return json.readValue(cached,type);}catch(Exception ignored){}
        T value=loader.get();try{redis.opsForValue().set(key,json.writeValueAsString(value),ttl);}catch(Exception ignored){}return value;
    }
}
