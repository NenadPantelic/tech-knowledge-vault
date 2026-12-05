package edu.fink.np.rest.booksapi.cache;

import edu.fink.np.rest.booksapi.model.Book;
import edu.fink.np.rest.booksapi.service.book.impl.RefreshAheadCacheBookService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class BookRefreshScheduler {

    private final RedisTemplate<String, Book> redisTemplate;
    private final RefreshAheadCacheBookService cacheService;

    @Scheduled(fixedDelay = 60_000)
    public void refreshPopularBooks() {
        long cutoff = Instant.now()
                .minus(Duration.ofHours(1))
                .toEpochMilli();

        Set<Book> books = redisTemplate.opsForZSet()
                .rangeByScore(
                        "books:access",
                        cutoff,
                        Double.MAX_VALUE
                );

        if (books == null) {
            return;
        }

        for (Book book : books) {
            refreshIfNecessary(book.getId());
        }
    }

    private void refreshIfNecessary(UUID id) {
        Long ttl = cacheService.getExpireTime(id);
        if (ttl == null || ttl < 0) {
            return;
        }

        // Refresh when less than 5 minutes remain
        if (ttl < 300) {
            cacheService.loadAndCache(id);
        }
    }
}