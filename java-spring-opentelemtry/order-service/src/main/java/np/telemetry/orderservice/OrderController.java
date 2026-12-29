package np.telemetry.orderservice;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.ZonedDateTime;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @GetMapping("/{id}")
    public Order findById(@PathVariable Long id) {
        return orderRepository.findById(id)
                .orElseThrow(
                        () -> new RuntimeException(String.format("Order with id %d not found", id))
                );
    }

    @PostMapping
    public void placeOrder() {
        OrderPlacedEvent event = new OrderPlacedEvent(
                1L, 1L, ZonedDateTime.now(), BigDecimal.valueOf(100)
        );
        kafkaTemplate.send("public.order.orders.v1", event);
    }
}
