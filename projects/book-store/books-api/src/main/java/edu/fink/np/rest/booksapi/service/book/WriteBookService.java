package edu.fink.np.rest.booksapi.service.book;

import edu.fink.np.rest.booksapi.dto.message.BookEnrichmentResponseMessage;
import edu.fink.np.rest.booksapi.dto.request.NewBook;
import edu.fink.np.rest.booksapi.model.Book;

import java.util.List;
import java.util.UUID;

public interface WriteBookService {

    Book addBook(NewBook newBook);

    Book updateBook(UUID id, NewBook newBook);

    void enrichBook(UUID bookId, List<BookEnrichmentResponseMessage.EnrichmentResult> enrichmentResults);

    void deleteBook(UUID id);
}
