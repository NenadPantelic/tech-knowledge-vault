package edu.fink.np.rest.booksapi.dto.message;

import edu.fink.np.rest.booksapi.model.Book;
import edu.fink.np.rest.booksapi.model.BookEdition;

import java.util.Set;
import java.util.UUID;

public record BookUpdateMessage(String eventId,
                                UUID bookId,
                                String title,
                                String publisher,
                                Integer publishingYear,
                                Float price,
                                Float discount,
                                BookEdition edition,
                                Set<Long> authorsIds,
                                Set<Long> genresIds) {

    public static BookUpdateMessage of(String eventId,
                                       Book book,
                                       Set<Long> authorIds,
                                       Set<Long> genreIds) {
        return new BookUpdateMessage(
                eventId,
                book.getId(),
                book.getTitle(),
                book.getPublisher(),
                book.getPublishingYear(),
                book.getPrice(),
                book.getDiscountInPercent(),
                book.getEdition(),
                authorIds,
                genreIds
        );
    }
}
