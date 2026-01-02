package com.example.payments.kafka;

import com.example.payments.common.event.PaymentRequestedEvent;
import com.example.payments.store.ProcessedPaymentStore;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class PaymentEventConsumer {

    private final ProcessedPaymentStore store;

    public PaymentEventConsumer(ProcessedPaymentStore store) {
        this.store = store;
    }

    @KafkaListener(
            topics = "payment.requested",
            groupId = "payment-processor-group"
    )
    public void consume (PaymentRequestedEvent event, Acknowledgment acknowledgment) {
        UUID paymentId = event.getData().getPaymentId();
        // check idemPotency
        if (store.alreadyProcessed(paymentId)) {
            //duplicate event-ignore
            acknowledgment.acknowledge();
            return;
        }

//        // Simulamos error para testing
//        if (event.getData().getAmount().doubleValue() > 1000) {
//            throw new RuntimeException("Simulated processing error");
//        }

        processPayment(event);
        store.markAsProcessed(paymentId);

        // Commit manual del offset. 📌 El commit ocurre solo cuando llamás a acknowledge().
        acknowledgment.acknowledge();
/*
Qué pasa si hay error:
❌ acknowledge() NO se ejecuta
❌ offset NO se commitea
✅ Spring Kafka hace retry
✅ luego DLQ
 */

    }

    private void processPayment(PaymentRequestedEvent event) {
        System.out.println("Processing payment " + event.getData().getPaymentId());
    }

/*
📌 IMPORTANTE
No atrapás la excepción.
👉 La dejás propagar para que Spring Kafka maneje el retry.
Qué pasa con la idempotencia
Escenario:
    Falla en el procesamiento
    Kafka reintenta
    Se vuelve a recibir el mensaje

✔ Como usás paymentId como key
✔ Y chequeás alreadyProcessed
👉 NO procesás dos veces.
Esto es exactamente lo que buscan.
 */

}
