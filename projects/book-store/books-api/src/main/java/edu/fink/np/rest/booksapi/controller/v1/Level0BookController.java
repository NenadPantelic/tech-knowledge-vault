package edu.fink.np.rest.booksapi.controller.v1;

import edu.fink.np.rest.booksapi.dto.request.NewBook;
import edu.fink.np.rest.booksapi.dto.response.book.BookDTOV1;
import edu.fink.np.rest.booksapi.mapper.BookMapperV1;
import edu.fink.np.rest.booksapi.model.Book;
import edu.fink.np.rest.booksapi.service.book.BookService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
// should always return 200, this one return error status codes by RFC though
public class Level0BookController {

    private final BookService bookService;

    public Level0BookController(BookService bookService) {
        this.bookService = bookService;
    }


    @RequestMapping("/addBook")
    @PostMapping(consumes = MediaType.APPLICATION_XML_VALUE, produces = MediaType.APPLICATION_XML_VALUE)
    public BookDTOV1 addBook(@RequestBody NewBook newBook) {
        log.info("Received a request to add a new book");
        Book book = bookService.addBook(newBook);
        return BookMapperV1.mapToDTO(book);
    }

    @RequestMapping("/getBook/{id}")
    @PostMapping(consumes = MediaType.APPLICATION_XML_VALUE, produces = MediaType.APPLICATION_XML_VALUE)
    public BookDTOV1 getBook(@PathVariable("id") UUID bookId) {
        log.info("Received a request to fetch a book by ID: {}", bookId);
        Book book = bookService.getBook(bookId);
        return BookMapperV1.mapToDTO(book);
    }
}
