package np.telemetr.invoiceservice.order;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@RequiredArgsConstructor
public class OrderServiceClient {

    private final RestClient restClient;

    public Order getOrder(Long orderId) {
        return this.restClient.get()
                .uri("/orders/{id}", orderId)
                .retrieve()
                .body(Order.class);
    }
}
