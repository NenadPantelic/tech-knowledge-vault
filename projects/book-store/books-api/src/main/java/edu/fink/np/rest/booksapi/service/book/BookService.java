package edu.fink.np.rest.booksapi.service.book;

import edu.fink.np.rest.booksapi.dto.message.BookEnrichmentResponseMessage;
import edu.fink.np.rest.booksapi.dto.request.NewBook;
import edu.fink.np.rest.booksapi.dto.response.book.BookDTOV1;
import edu.fink.np.rest.booksapi.dto.response.book.MinimalBookDTOV1;
import edu.fink.np.rest.booksapi.model.Book;

import java.util.List;
import java.util.UUID;

public interface BookService {

    Book addBook(NewBook newBook);

    List<Book> listBooks(int page, int size, String sortBy, String sortOrder);

    Book getBook(UUID id);

    Book updateBook(UUID id, NewBook newBook);

    void enrichBook(UUID bookId, List<BookEnrichmentResponseMessage.EnrichmentResult> enrichmentResults);

    void deleteBook(UUID id);

    List<Book> findBooksByAuthor(Long authorId);
}
