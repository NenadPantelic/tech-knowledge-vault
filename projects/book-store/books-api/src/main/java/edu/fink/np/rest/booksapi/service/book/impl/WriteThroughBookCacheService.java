package edu.fink.np.rest.booksapi.service.book.impl;

import edu.fink.np.rest.booksapi.amqp.BookEnrichmentRequestProducer;
import edu.fink.np.rest.booksapi.cache.BookWriteThroughCache;
import edu.fink.np.rest.booksapi.cache.RedisBookCache;
import edu.fink.np.rest.booksapi.dto.request.NewBook;
import edu.fink.np.rest.booksapi.exception.ApiException;
import edu.fink.np.rest.booksapi.exception.ErrorReport;
import edu.fink.np.rest.booksapi.model.Author;
import edu.fink.np.rest.booksapi.model.Book;
import edu.fink.np.rest.booksapi.model.BookEdition;
import edu.fink.np.rest.booksapi.model.Genre;
import edu.fink.np.rest.booksapi.repository.BookRepository;
import edu.fink.np.rest.booksapi.service.AuthorService;
import edu.fink.np.rest.booksapi.service.GenreService;
import edu.fink.np.rest.booksapi.service.book.CacheableBookService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@Slf4j
public class WriteThroughBookCacheService implements CacheableBookService {

    private static final ApiException BOOK_NOT_FOUND_EXCEPTION = new ApiException(
            ErrorReport.NOT_FOUND.withMessage("Book not found.")
    );

    private final BookRepository bookRepository;
    private final RedisBookCache redisBookCache;
    private final BookWriteThroughCache writeThroughCache;
    private final AuthorService authorService;
    private final GenreService genreService;
    private final BookEnrichmentRequestProducer producer;

    public WriteThroughBookCacheService(BookRepository bookRepository,
                                        AuthorService authorService,
                                        GenreService genreService,
                                        BookEnrichmentRequestProducer producer,
                                        @Qualifier("writeThroughCache") RedisBookCache redisBookCache,
                                        BookWriteThroughCache writeThroughCache) {
        this.bookRepository = bookRepository;
        this.authorService = authorService;
        this.genreService = genreService;
        this.producer = producer;
        this.redisBookCache = redisBookCache;
        this.writeThroughCache = writeThroughCache;
    }

    @Override
    public Book addBook(NewBook newBook) {
        log.info("Adding a new book: {}", newBook);

        Set<Author> authors = authorService.findAuthors(newBook.authorsIds());
        Set<Genre> genres = genreService.findGenres(newBook.genresIds());

        Book book = Book.builder()
                .title(newBook.title())
                .publisher(newBook.publisher())
                .edition(BookEdition.fromValue(newBook.edition()))
                .price(newBook.price())
                .discountInPercent(newBook.discount())
                .publishingYear(newBook.publishingYear())
                .authors(authors)
                .genres(genres)
                .build();

        final Book savedBook = writeThroughCache.save(book);
        producer.send(book)
                .whenComplete((result, exception) -> {
                    if (exception != null) {
                        log.error("Unable to enrich the book[id = {}]", savedBook.getId());
                    } else {
                        log.info("Successfully sent the book[id = {}] to enrichment...", savedBook.getId());
                    }
                });


        return savedBook;
    }

    @Override
    public Book getBook(UUID id) {
        log.info("Fetch a book with id {}", id);
        // Read from Redis first
        Optional<Book> cached = redisBookCache.get(id);

        if (cached.isPresent()) {
            return cached.get();
        }

        // Cache miss: query PostgreSQL
        Book book = bookRepository.findById(id).orElseThrow(() -> BOOK_NOT_FOUND_EXCEPTION);
        redisBookCache.put(id, book);
        return book;
    }

    @Override
    public Book updateBook(UUID id, NewBook newBook) {
        log.info("Updating a book[id = {}] with new data {}", id, newBook);
        Book book = getBook(id);

        Set<Author> authors = authorService.findAuthors(newBook.authorsIds());
        Set<Genre> genres = genreService.findGenres(newBook.genresIds());

        book.setTitle(newBook.title());
        book.setEdition(BookEdition.fromValue(newBook.edition()));
        book.setPrice(newBook.price());
        book.setDiscountInPercent(newBook.discount());
        book.setPublisher(newBook.publisher());
        book.setPublishingYear(newBook.publishingYear());

        book.replaceAuthors(authors);
        book.replaceGenres(genres);

        return writeThroughCache.save(book);
    }

    @Override
    public void deleteBook(UUID id) {
        log.info("Delete a book[id = {}]", id);
        writeThroughCache.delete(id);
    }
}
