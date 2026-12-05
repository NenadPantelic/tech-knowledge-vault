package edu.fink.np.rest.booksapi.service.book.impl;

import edu.fink.np.rest.booksapi.amqp.BookEnrichmentRequestProducer;
import edu.fink.np.rest.booksapi.cache.RedisBookCache;
import edu.fink.np.rest.booksapi.model.Book;
import edu.fink.np.rest.booksapi.repository.BookRepository;
import edu.fink.np.rest.booksapi.service.AuthorService;
import edu.fink.np.rest.booksapi.service.GenreService;
import edu.fink.np.rest.booksapi.service.book.CacheableBookService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
public class RefreshAheadCacheBookService extends BookServiceImpl implements CacheableBookService {

    private static final Duration TTL = Duration.ofMinutes(30);

    private final RedisBookCache bookCache;
    private final StringRedisTemplate redisTemplate;

    public RefreshAheadCacheBookService(BookRepository bookRepository,
                                        AuthorService authorService,
                                        GenreService genreService,
                                        BookEnrichmentRequestProducer producer,
                                        @Qualifier("refreshAheadCache") RedisBookCache bookCache,
                                        StringRedisTemplate redisTemplate) {
        super(bookRepository, authorService, genreService, producer);
        this.bookCache = bookCache;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public Book getBook(UUID id) {
        log.info("Fetch the book by id {}", id);
        Book book = bookCache.get(id).orElseGet(() -> loadAndCache(id));
        recordAccess(book.getId());
        return book;
    }

    public Book loadAndCache(UUID id) {
        log.info("Loading a book with id {}", id);
        Book book = bookRepository.findById(id).orElseThrow();
        bookCache.put(id, book, TTL);
        return book;
    }

    public Long getExpireTime(UUID id) {
        return bookCache.getExpire(id);
    }

    // Track frequently accessed blocks
    private void recordAccess(UUID bookId) {
        redisTemplate.opsForZSet().add(
                "books:access",
                bookId.toString(),
                Instant.now().toEpochMilli()
        );
    }
}
