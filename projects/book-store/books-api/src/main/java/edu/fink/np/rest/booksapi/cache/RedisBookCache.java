package edu.fink.np.rest.booksapi.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.fink.np.rest.booksapi.model.Book;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisBookCache {

    private static final Duration TTL = Duration.ofMinutes(10);

    private final String cacheName;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public Optional<Book> get(UUID id) {
        String json = redisTemplate.opsForValue().get(resolveCacheKey(id));
        if (json == null) {
            return Optional.empty();
        }

        try {
            return Optional.of(objectMapper.readValue(json, Book.class));
        } catch (JsonProcessingException e) {
            redisTemplate.delete(resolveCacheKey(id));
            throw new IllegalStateException("Invalid cached book", e);
        }
    }

    public void put(UUID id, Book book, Duration ttl) {
        try {
            String json = objectMapper.writeValueAsString(book);
            redisTemplate.opsForValue().set(resolveCacheKey(id), json, ttl);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot cache book", e);
        }
    }


    public void put(UUID id, Book book) {
        put(id, book, TTL);
    }

    public void evict(UUID id) {
        redisTemplate.delete(resolveCacheKey(id));
    }

    public Long getExpire(UUID id) {
        return redisTemplate.getExpire(resolveCacheKey(id), TimeUnit.SECONDS);
    }
    private String resolveCacheKey(UUID id) {
        return cacheName + ":" + id;
    }
}
