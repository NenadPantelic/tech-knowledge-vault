package edu.fink.np.rest.booksapi.controller.v2;

import edu.fink.np.rest.booksapi.dto.response.book.BookDTOV2;
import edu.fink.np.rest.booksapi.dto.response.book.MinimalBookDTOV2;
import edu.fink.np.rest.booksapi.mapper.BookMapperV2;
import edu.fink.np.rest.booksapi.model.Book;
import edu.fink.np.rest.booksapi.service.book.BookService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v2/books")
public class BookControllerV2 {

    private final BookService bookService;

    public BookControllerV2(BookService bookService) {
        this.bookService = bookService;
    }


    @GetMapping
    public List<MinimalBookDTOV2> listBooks(@RequestParam(value = "page", defaultValue = "0") int page,
                                            @RequestParam(value = "size", defaultValue = "50") int size,
                                            @RequestParam(value = "sort", defaultValue = "createdOn") String sortBy,
                                            @RequestParam(value = "order", defaultValue = "DESC") String order) {
        log.info("Received a request to list books...");
        List<Book> books = bookService.listBooks(page, size, sortBy, order);
        return BookMapperV2.mapToDTOList(books);
    }

    @RequestMapping("/{id}")
    @GetMapping
    public BookDTOV2 getBook(@PathVariable("id") UUID bookId) {
        log.info("Received a request to fetch a book by ID: {}", bookId);
        Book book = bookService.getBook(bookId);
        return BookMapperV2.mapToDTO(book);
    }
}
