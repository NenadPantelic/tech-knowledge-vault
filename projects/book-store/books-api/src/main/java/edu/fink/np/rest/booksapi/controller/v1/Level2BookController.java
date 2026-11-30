package edu.fink.np.rest.booksapi.controller.v1;

import edu.fink.np.rest.booksapi.dto.request.NewBook;
import edu.fink.np.rest.booksapi.dto.response.book.BookDTOV1;
import edu.fink.np.rest.booksapi.mapper.BookMapperV1;
import edu.fink.np.rest.booksapi.model.Book;
import edu.fink.np.rest.booksapi.service.book.BookService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/level-two/books")
// dedicated resources path - better organization and more suitable for caching
// 1. use HTTP verbs
// 2. use status codes
public class Level2BookController {

    private final BookService bookService;

    public Level2BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED) // 201
    public BookDTOV1 addBook(@RequestBody NewBook newBook) {
        log.info("Received a request to add a new book");
        Book book = bookService.addBook(newBook);
        return BookMapperV1.mapToDTO(book);
    }

    @RequestMapping("/{id}")
    @GetMapping
    public BookDTOV1 getBook(@PathVariable("id") UUID bookId) {
        log.info("Received a request to fetch a book by ID: {}", bookId);
        Book book = bookService.getBook(bookId);
        return BookMapperV1.mapToDTO(book);
    }
}
