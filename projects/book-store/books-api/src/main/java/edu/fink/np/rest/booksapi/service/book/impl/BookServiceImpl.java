package edu.fink.np.rest.booksapi.service.book.impl;

import edu.fink.np.rest.booksapi.amqp.BookEnrichmentRequestProducer;
import edu.fink.np.rest.booksapi.dto.message.BookEnrichmentResponseMessage;
import edu.fink.np.rest.booksapi.dto.message.EnrichmentResultStatus;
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
import edu.fink.np.rest.booksapi.service.book.BookService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static edu.fink.np.rest.booksapi.common.Constants.ORDER_TO_SORT_DIRECTION_MAP;

@Slf4j
@Service
public class BookServiceImpl implements BookService {

    private static final String BOOK_NOT_FOUND = "Book not found.";
    private static final String DESCRIPTION_ATTRIBUTE = "description";

    protected final BookRepository bookRepository;
    protected final AuthorService authorService;
    protected final GenreService genreService;
    protected final BookEnrichmentRequestProducer producer;

    public BookServiceImpl(BookRepository bookRepository,
                           AuthorService authorService,
                           GenreService genreService,
                           BookEnrichmentRequestProducer producer) {
        this.bookRepository = bookRepository;
        this.authorService = authorService;
        this.genreService = genreService;
        this.producer = producer;
    }


    @Transactional
    @Override
    public Book addBook(NewBook newBook) {
        log.info("Adding a new book: {}", newBook);
        Book book = createBook(newBook);
        book = bookRepository.save(book);
        String bookId = book.getId().toString();

        producer.send(book)
                .whenComplete((result, exception) -> {
                    if (exception != null) {
                        log.error("Unable to enrich the book[id = {}]", bookId);
                    } else {
                        log.info("Successfully sent the book[id = {}] to enrichment...", bookId);
                    }
                });


        return book;
    }


    @Override
    public List<Book> listBooks(int page, int size, String sortBy, String sortOrder) {
        log.info("List books using the following paging parameters: page = {}, size = {}, sort by = {}, order = {}",
                page, size, sortBy, sortOrder);

        // TODO: validate sortBy field
        Sort.Direction sortDirection = ORDER_TO_SORT_DIRECTION_MAP.getOrDefault(sortOrder, Sort.Direction.DESC);
        PageRequest pageRequest = PageRequest.of(
                page, size, Sort.by(sortDirection, sortBy)
        );

        return bookRepository.findAll(pageRequest).stream().toList();
    }

    @Override
    public Book getBook(UUID id) {
        log.info("Get a book by id: {}", id);
        return bookRepository.findById(id).orElseThrow(() -> new ApiException(
                ErrorReport.NOT_FOUND.withMessage(BOOK_NOT_FOUND)
        ));
    }

    @Transactional
    @Override
    public Book updateBook(UUID id, NewBook newBook) {
        log.info("Updating a book[id = {}] with new data {}", id, newBook);
        Book book = getBook(id);
        editBook(book, newBook);
        return bookRepository.save(book);
    }

    @Override
    public void enrichBook(UUID bookId, List<BookEnrichmentResponseMessage.EnrichmentResult> enrichmentResults) {
        log.info("Enrich a book {}", bookId);
        Optional<Book> bookOptional = bookRepository.findById(bookId);
        if (bookOptional.isEmpty()) {
            log.warn("Unable to enrich book[id = {}]. Book not found!", bookId);
            return;
        }

        Book book = bookOptional.get();

        for (var result : enrichmentResults) {
            if (result.status() == EnrichmentResultStatus.FAILED) {
                log.error("Book enrichment has faced an error: {}. Attribute {} will not be enriched.", result.error(), result.attribute());
                continue;
            }

            if (DESCRIPTION_ATTRIBUTE.equals(result.attribute())) {
                book.setDescription(result.value());
            } else {
                log.info("The attribute is unknown. Skipping the enrichment...");
            }
        }

        bookRepository.save(book);
    }

    @Override
    public void deleteBook(UUID id) {
        log.info("Delete a book by id: {}", id);
        int count = bookRepository.deleteWithCountById(id);

        if (count == 0) {
            log.error("Book with id {} does not exist.", id);
            throw new ApiException(
                    ErrorReport.NOT_FOUND.withMessage(BOOK_NOT_FOUND)
            );
        }
    }

    @Override
    public List<Book> findBooksByAuthor(Long authorId) {
        log.info("Find all books of the author with id: {}", authorId);
        Author author = authorService.findAuthor(authorId);
        return author.getBooks().stream().toList();
    }

    protected Book createBook(NewBook newBook) {
        Set<Author> authors = authorService.findAuthors(newBook.authorsIds());
        Set<Genre> genres = genreService.findGenres(newBook.genresIds());

        return Book.builder()
                .title(newBook.title())
                .publisher(newBook.publisher())
                .edition(BookEdition.fromValue(newBook.edition()))
                .price(newBook.price())
                .discountInPercent(newBook.discount())
                .publishingYear(newBook.publishingYear())
                .authors(authors)
                .genres(genres)
                .build();
    }

    protected void editBook(Book book, NewBook newBook) {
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
    }
}
