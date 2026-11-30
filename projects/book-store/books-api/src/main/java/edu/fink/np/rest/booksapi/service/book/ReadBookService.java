package edu.fink.np.rest.booksapi.service.book;

import edu.fink.np.rest.booksapi.model.Book;

import java.util.List;
import java.util.UUID;

public interface ReadBookService {

    List<Book> listBooks(int page, int size, String sortBy, String sortOrder);

    Book getBook(UUID id);

    List<Book> findBooksByAuthor(Long authorId);
}
