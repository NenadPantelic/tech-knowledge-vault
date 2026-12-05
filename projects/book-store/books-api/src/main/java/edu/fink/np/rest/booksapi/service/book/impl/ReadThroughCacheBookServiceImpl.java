package edu.fink.np.rest.booksapi.service.book.impl;

import edu.fink.np.rest.booksapi.amqp.BookEnrichmentRequestProducer;
import edu.fink.np.rest.booksapi.cache.BookCache;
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
public class ReadThroughCacheBookServiceImpl extends BookServiceImpl implements CacheableBookService {

    private final BookCache bookCache;

    public ReadThroughCacheBookServiceImpl(BookRepository bookRepository,
                                           AuthorService authorService,
                                           GenreService genreService,
                                           BookEnrichmentRequestProducer producer,
                                           @Qualifier("readThroughCache") BookCache bookCache) {
        super(bookRepository, authorService, genreService, producer);
        this.bookCache = bookCache;
    }

    @Override
    public Book getBook(UUID id) {
        log.info("Fetch a book with id {}", id);
        return bookCache.get(id);
    }

    @Override
    public Book updateBook(UUID id, NewBook newBook) {
        Book updatedBook = super.updateBook(id, newBook);
        bookCache.evict(id);
        return updatedBook;
    }

    @Override
    public void deleteBook(UUID id) {
        super.deleteBook(id);
        bookCache.evict(id);
    }
}
