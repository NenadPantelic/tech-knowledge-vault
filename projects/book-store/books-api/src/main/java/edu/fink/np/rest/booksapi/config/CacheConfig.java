package edu.fink.np.rest.booksapi.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.fink.np.rest.booksapi.cache.BookCache;
import edu.fink.np.rest.booksapi.cache.BookLoader;
import edu.fink.np.rest.booksapi.cache.RedisBookCache;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
public class CacheConfig {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final BookLoader bookLoader;

    public CacheConfig(StringRedisTemplate redisTemplate, ObjectMapper objectMapper, BookLoader bookLoader) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.bookLoader = bookLoader;
    }

    @Bean(name = "readThroughCache")
    public BookCache readThroughCache() {
        return new BookCache("books:rtc", this.redisTemplate, this.objectMapper, this.bookLoader);
    }

    @Bean(name = "writeThroughCache")
    public RedisBookCache writeThroughCache() {
        return new RedisBookCache("books:cac", this.redisTemplate, this.objectMapper);
    }

    @Bean(name = "refreshAheadCache")
    public RedisBookCache refreshAheadCache() {
        return new RedisBookCache("books:rac", this.redisTemplate, this.objectMapper);
    }
}
