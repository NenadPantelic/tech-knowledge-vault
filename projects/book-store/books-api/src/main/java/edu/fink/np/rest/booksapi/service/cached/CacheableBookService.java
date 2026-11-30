package edu.fink.np.rest.booksapi.service.cached;

import edu.fink.np.rest.booksapi.dto.request.NewBook;
import edu.fink.np.rest.booksapi.model.Book;

import java.util.UUID;

public interface CacheableBookService {

    Book addBook(NewBook newBook);

    Book getBook(UUID id);

    Book updateBook(UUID id, NewBook newBook);

    void deleteBook(UUID id);
}
