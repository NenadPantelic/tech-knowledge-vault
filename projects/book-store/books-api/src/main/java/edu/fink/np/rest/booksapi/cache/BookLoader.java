package edu.fink.np.rest.booksapi.cache;

import edu.fink.np.rest.booksapi.exception.ApiException;
import edu.fink.np.rest.booksapi.exception.ErrorReport;
import edu.fink.np.rest.booksapi.model.Book;
import edu.fink.np.rest.booksapi.repository.BookRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@AllArgsConstructor
@Component
@Slf4j
public class BookLoader {

    private static final ApiException BOOK_NOT_FOUND_EXCEPTION = new ApiException(
            ErrorReport.NOT_FOUND.withMessage("Book not found.")
    );
    private final BookRepository bookRepository;


    public Book load(UUID id) {
        log.info("Loading a book with id {}", id);
        return bookRepository.findById(id).orElseThrow(() -> BOOK_NOT_FOUND_EXCEPTION);
    }
}
