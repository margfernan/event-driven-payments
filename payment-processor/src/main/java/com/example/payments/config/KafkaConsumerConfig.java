package com.example.payments.config;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

/*
Retries + DLQ en Kafka (visión general)
📌 Punto de partida (importante)
Kafka NO tiene retries automáticos como un queue tradicional.
Kafka garantiza:
1️⃣ at-least-once delivery
2️⃣ orden por key
3️⃣ replays

👉 Los retries los implementa el consumidor (o el framework). 🎯 Objetivo
Cuando el Consumer falla:
1️⃣ Reintentar X veces
2️⃣ Si sigue fallando → enviar el mensaje a una DLQ (Dead Letter Topic)
3️⃣ No bloquear el consumer group
4️⃣ Mantener idempotencia

1️⃣ Estrategia que vamos a usar (recomendada) -> Vamos a usar Spring Kafka Error Handling con:
*DefaultErrorHandler
*FixedBackOff
*DeadLetterPublishingRecoverer
👉 Es la forma estándar y profesional en Spring Boot 3.

 */
@Configuration
public class KafkaConsumerConfig {
/*
El mensaje enviado a DLQ tiene:
payload original
headers con:
    exception
    stacktrace
    topic original
    offset

📌 En la vida real:
    se analiza
    se reprocesa manualmente
    se corrige data
 */

    public DefaultErrorHandler errorHandler(KafkaTemplate<Object, Object> kafkaTemplate) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                kafkaTemplate,
                (ConsumerRecord<?,?> record, Exception ex) ->
                        new TopicPartition(record.topic() + ".dlq", record.partition())
        ) ;

        /*
        🧠 Qué hace esto exactamente
           Comportamiento	Resultado
               *Falla 1: vez	retry
               *Falla 2: veces retry
               *Falla 3: veces retry
               *Falla 4ª: va a DLQ

            📌 El offset se commite solo cuando:
                *se procesa OK
                *o se envía a DLQ
                Esto evita loops infinitos.
         */

        FixedBackOff backOff = new FixedBackOff(
                1000, //1 second between retries
                3 // max retries
        );
        return new DefaultErrorHandler(recoverer, backOff);
    }



}
