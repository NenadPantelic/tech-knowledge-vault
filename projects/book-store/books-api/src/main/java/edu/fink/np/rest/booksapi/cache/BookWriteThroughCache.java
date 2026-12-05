package edu.fink.np.rest.booksapi.cache;

import edu.fink.np.rest.booksapi.model.Book;
import edu.fink.np.rest.booksapi.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@Slf4j
public class BookWriteThroughCache {

    private final BookRepository bookRepository;
    private final RedisBookCache bookCache;

    public BookWriteThroughCache(BookRepository bookRepository,
                                 @Qualifier("writeThroughCache") RedisBookCache redisBookCache) {
        this.bookRepository = bookRepository;
        this.bookCache = redisBookCache;
    }

    @Transactional
    public Book save(Book book) {
        log.info("Saving a book[id = {}]", book.getId());

        Book savedBook = bookRepository.save(book);
        bookCache.put(book.getId(), book);
        return savedBook;
    }


    @Transactional
    public void delete(UUID id) {
        log.info("Deleting a book[id = {}]", id);
        bookRepository.deleteById(id);
        bookCache.evict(id);
    }
}
