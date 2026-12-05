package edu.fink.np.rest.booksapi.amqp;

import edu.fink.np.rest.booksapi.dto.message.BookUpdateMessage;
import edu.fink.np.rest.booksapi.exception.ApiException;
import edu.fink.np.rest.booksapi.exception.ErrorReport;
import edu.fink.np.rest.booksapi.model.Author;
import edu.fink.np.rest.booksapi.model.Book;
import edu.fink.np.rest.booksapi.model.Genre;
import edu.fink.np.rest.booksapi.repository.BookRepository;
import edu.fink.np.rest.booksapi.service.AuthorService;
import edu.fink.np.rest.booksapi.service.GenreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookUpdateConsumer {

    private final BookRepository bookRepository;
    private final AuthorService authorService;
    private final GenreService genreService;

    @KafkaListener(
            topics = "book.update",
            groupId = "book-persistence-service"
    )
    @Transactional
    public void consume(BookUpdateMessage message) {
        log.info("Consuming a message[eventId = {}, bookId = {}]", message.eventId(), message.bookId());
        Book book = bookRepository.findById(message.bookId()).orElseThrow(
                () -> new ApiException(ErrorReport.BOOK_NOT_FOUND)
        );

        Set<Author> authors = authorService.findAuthors(message.authorsIds());
        Set<Genre> genres = genreService.findGenres(message.genresIds());

        book.setTitle(message.title());
        book.setEdition(message.edition());
        book.setPrice(message.price());
        book.setDiscountInPercent(message.discount());
        book.setPublisher(message.publisher());
        book.setPublishingYear(message.publishingYear());

        book.replaceAuthors(authors);
        book.replaceGenres(genres);

        bookRepository.save(book);
    }
}