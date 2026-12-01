package edu.fink.np.rest.booksapi.service.book.impl;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import edu.fink.np.rest.booksapi.amqp.BookEnrichmentRequestProducer;
import edu.fink.np.rest.booksapi.dto.request.NewBook;
import edu.fink.np.rest.booksapi.exception.ApiException;
import edu.fink.np.rest.booksapi.exception.ErrorReport;
import edu.fink.np.rest.booksapi.model.Book;
import edu.fink.np.rest.booksapi.repository.BookRepository;
import edu.fink.np.rest.booksapi.service.AuthorService;
import edu.fink.np.rest.booksapi.service.GenreService;
import edu.fink.np.rest.booksapi.service.book.CacheableBookService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Slf4j
@Service
public class SimpleCacheAsideBookService extends BookServiceImpl implements CacheableBookService {

    private static final String CACHE_MISS_MESSAGE_TEMPLATE = "Book with id {} not found in cache. Querying the database...";

    private final Cache<UUID, Book> bookCache;
    private final LoadingCache<UUID, Book> bookLoadingCache;

    public SimpleCacheAsideBookService(BookRepository bookRepository,
                                       AuthorService authorService,
                                       GenreService genreService,
                                       BookEnrichmentRequestProducer producer) {
        super(bookRepository, authorService, genreService, producer);
        this.bookCache = Caffeine.newBuilder()
                .maximumSize(1_000)
                .expireAfterWrite(Duration.ofMinutes(10))
                .recordStats()
                .build();

        this.bookLoadingCache = Caffeine.newBuilder()
                .maximumSize(1_000)
                .expireAfterWrite(Duration.ofMinutes(10))
                .recordStats()
                .build(id -> bookRepository.findById(id)
                        .orElseThrow(() -> new ApiException(
                                        ErrorReport.NOT_FOUND.withMessage("Book not found")
                                )
                        )
                );
    }

    @Override
    public Book getBook(UUID id) {
        log.info("Fetching a book by id {}", id);
        return getIfPresentOrLoad(id);
        // getOrLoad(id);
        // bookLoadingCache.get(id);
    }


    private Book getIfPresentOrLoad(UUID id) {
        Book book = bookCache.getIfPresent(id);

        if (book == null) {
            log.info(CACHE_MISS_MESSAGE_TEMPLATE, id);
            book = getBook(id);
            bookCache.put(id, book);
        } else {
            log.info("Using the cached book with id {}", id);
        }

        return book;
    }


    // This is still cache-aside, but Caffeine handles the lookup and population.
    // An important difference: Caffeine's get(key, mappingFunction) performs the computation atomically for a given key.
    // Concurrent callers for the same missing key share the computation rather than independently loading it.
    // Also, if the mapping function throws an exception or returns null, no entry is stored.
    private Book getOrLoad(UUID id) {
        return bookCache.get(id, key -> {
            log.info(CACHE_MISS_MESSAGE_TEMPLATE, key);
            return getBook(key);
        });
    }

    @Override
    public Book updateBook(UUID id, NewBook newBook) {
        Book book = super.updateBook(id, newBook);
        bookCache.invalidate(id);
        bookLoadingCache.invalidate(id);
        return book;
    }

    @Override
    public void deleteBook(UUID id) {
        super.deleteBook(id);
        bookCache.invalidate(id);
        bookLoadingCache.invalidate(id);
    }
}
