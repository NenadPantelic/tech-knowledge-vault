package edu.fink.np.rest.booksapi.amqp;

import edu.fink.np.rest.booksapi.dto.message.BookUpdateMessage;
import edu.fink.np.rest.booksapi.dto.request.NewBook;
import edu.fink.np.rest.booksapi.model.Book;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
public class BookUpdateProducer {

    // TODO: make it configurable
    private static final String BOOK_UPDATE_TOPIC = "book.update";

    private final KafkaTemplate<String, BookUpdateMessage> kafkaTemplate;

    public BookUpdateProducer(KafkaTemplate<String, BookUpdateMessage> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }


    public CompletableFuture<SendResult<String, BookUpdateMessage>> send(Book book, NewBook newBook) {
        String eventId = UUID.randomUUID().toString(); // TODO: idempotency...
        BookUpdateMessage bookUpdateMessage = BookUpdateMessage.of(
                eventId, book, newBook.authorsIds(), newBook.genresIds()
        );

        try {
            return kafkaTemplate.send(BOOK_UPDATE_TOPIC, book.getId().toString(), bookUpdateMessage);
        } catch (Exception e) {
            log.error("Error while sending a BookEnrichmentRequestMessage to Kafka with bookId = {} and " +
                    "eventId = {}. Error: {}", book.getId(), eventId, e.getMessage()
            );
            return null;
        }
    }
}
