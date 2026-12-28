package np.telemetr.invoiceservice.invoice;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import np.telemetr.invoiceservice.order.Order;
import np.telemetr.invoiceservice.order.OrderServiceClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/invoices")
@RequiredArgsConstructor
@Slf4j
public class InvoiceController {

    private final OrderServiceClient orderServiceClient;

    @GetMapping("/{id}")
    public Invoice getInvoice(@PathVariable Long id) {
        Order order = orderServiceClient.getOrder(id);
        log.info("Invoice saved!");
        return new Invoice(id, order.orderDate(), order.totalAmount());
    }

    @ExceptionHandler(value = {RuntimeException.class})
    protected ResponseEntity<?> handleException(RuntimeException ex) {
        log.error(ex.getMessage(), ex);
        return ResponseEntity.internalServerError().body(ex.getMessage());
    }
}
