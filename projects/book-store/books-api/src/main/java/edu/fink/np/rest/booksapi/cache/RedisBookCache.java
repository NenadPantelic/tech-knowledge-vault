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

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisBookCache {

    private static final String KEY_PREFIX = "books:";
    private static final Duration TTL = Duration.ofMinutes(10);

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public Optional<Book> get(UUID id) {
        String json = redisTemplate.opsForValue().get(KEY_PREFIX + id);
        if (json == null) {
            return Optional.empty();
        }

        try {
            return Optional.of(objectMapper.readValue(json, Book.class));
        } catch (JsonProcessingException e) {
            redisTemplate.delete(KEY_PREFIX + id);
            throw new IllegalStateException("Invalid cached book", e);
        }
    }

    public void put(UUID id, Book book) {
        try {
            String json = objectMapper.writeValueAsString(book);
            redisTemplate.opsForValue().set(KEY_PREFIX + id, json, TTL);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot cache book", e);
        }
    }

    public void evict(UUID id) {
        redisTemplate.delete(KEY_PREFIX + id);
    }
}
