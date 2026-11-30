package edu.fink.np.rest.booksapi.amqp;

import edu.fink.np.rest.booksapi.dto.message.BookEnrichmentResponseMessage;
import edu.fink.np.rest.booksapi.service.book.BookService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class BookEnrichmentResponseConsumer {

    private final BookService bookService;

    public BookEnrichmentResponseConsumer(BookService bookService) {
        this.bookService = bookService;
    }

    @KafkaListener(
            topics = "${enrichment.result-topic}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(BookEnrichmentResponseMessage event) {
        log.info(
                "Received enrichment response: eventId={}, correlationId={}, bookId={}, status={}",
                event.eventId(),
                event.correlationId(),
                event.bookId(),
                event.status()
        );

        switch (event.status()) {
            case SUCCESS, PARTIAL_SUCCESS -> bookService.enrichBook(event.bookId(), event.results());

            case FAILED -> log.error(
                    "Enrichment failed for book {}",
                    event.bookId()
            );
        }
    }
}