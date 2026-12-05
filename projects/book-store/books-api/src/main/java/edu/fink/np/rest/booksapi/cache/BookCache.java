package edu.fink.np.rest.booksapi.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.fink.np.rest.booksapi.model.Book;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
public class BookCache {


    private static final Duration TTL = Duration.ofMinutes(10);

    private final String cacheName;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final BookLoader bookLoader;

    public Book get(UUID id) {
        log.info("Retrieving a book[id = {}] from cache", id);
        String key = resolveCacheKey(id);

        // try in Redis
        String cachedValue = redisTemplate.opsForValue().get(key);
        if (cachedValue != null) {
            log.debug("Cache hit: {}", id);
            return deserialize(cachedValue);
        }

        log.debug("Cache miss: {}", id);
        // read from database
        Book book = bookLoader.load(id);

        // set in cache
        redisTemplate.opsForValue().set(key, serialize(book), TTL);

        return book;
    }

    public void evict(UUID id) {
        redisTemplate.delete(resolveCacheKey(id));
    }

    private String serialize(Book book) {
        try {
            return objectMapper.writeValueAsString(book);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Book serialization failed", e);
        }
    }

    private Book deserialize(String json) {
        try {
            return objectMapper.readValue(json, Book.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Book deserialization failed", e);
        }
    }

    private String resolveCacheKey(UUID id) {
        return cacheName + ":" + id;
    }
}
