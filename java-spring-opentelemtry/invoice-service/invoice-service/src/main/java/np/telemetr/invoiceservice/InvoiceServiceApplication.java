package np.telemetr.invoiceservice;

import np.telemetr.invoiceservice.order.Order;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestClient;

@SpringBootApplication
@RegisterReflectionForBinding({Order.class}) // it's not a Spring bean, so it must be registered for binding via r
// reflection, so it could be serialized
public class InvoiceServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(InvoiceServiceApplication.class, args);
    }

    @Bean
    public RestClient restClient(@Value("${order.service.base-url}") String baseUrl) {
        return RestClient.builder()
                .baseUrl("http://localhost:8080")
                .build();
    }
}
