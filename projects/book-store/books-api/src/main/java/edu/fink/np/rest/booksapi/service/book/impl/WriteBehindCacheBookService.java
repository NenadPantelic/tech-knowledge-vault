package edu.fink.np.rest.booksapi.service.book.impl;

import edu.fink.np.rest.booksapi.amqp.BookEnrichmentRequestProducer;
import edu.fink.np.rest.booksapi.amqp.BookUpdateProducer;
import edu.fink.np.rest.booksapi.cache.RedisBookCache;
import edu.fink.np.rest.booksapi.dto.request.NewBook;
import edu.fink.np.rest.booksapi.model.Book;
import edu.fink.np.rest.booksapi.repository.BookRepository;
import edu.fink.np.rest.booksapi.service.AuthorService;
import edu.fink.np.rest.booksapi.service.GenreService;
import edu.fink.np.rest.booksapi.service.book.CacheableBookService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
public class WriteBehindCacheBookService extends BookServiceImpl implements CacheableBookService {

    private final RedisBookCache bookCache;
    private final BookUpdateProducer bookUpdateProducer;

    public WriteBehindCacheBookService(BookRepository bookRepository,
                                       AuthorService authorService,
                                       GenreService genreService,
                                       BookEnrichmentRequestProducer producer,
                                       @Qualifier("writeBehindCache") RedisBookCache bookCache,
                                       BookUpdateProducer bookUpdateProducer) {
        super(bookRepository, authorService, genreService, producer);
        this.bookCache = bookCache;
        this.bookUpdateProducer = bookUpdateProducer;
    }

    public Book updateBook(UUID id, NewBook newBook) {
        log.info("Update the book with id {}", id);
        Book updatedBook = createBook(newBook);

        // 1. Update cache immediately
        bookCache.put(updatedBook.getId(), updatedBook);
        // 2. Publish asynchronous persistence event
        bookUpdateProducer.send(updatedBook, newBook)
                .whenComplete((result, exception) -> {
                    if (exception != null) {
                        log.error("Unable to save the book[id = {}] update", id);
                        bookCache.evict(id);
                    } else {
                        log.info("Successfully initiated the book[id = {}] update save", id);
                    }
                });
        return updatedBook;
    }
}
