package com.jpmc.midascore;

import com.jpmc.midascore.foundation.Transaction;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaProducer {

    private final String topic;
    private final KafkaTemplate<String, Transaction> kafkaTemplate;

    public KafkaProducer(@Value("${general.kafka-topic}") String topic,
                         KafkaTemplate<String, Transaction> kafkaTemplate) {
        this.topic = topic;
        this.kafkaTemplate = kafkaTemplate;
    }

    public void send(String transactionLine) {
        try {
            // Split the CSV line safely
            String[] transactionData = transactionLine.split(",\\s*"); // handles optional spaces
            if (transactionData.length != 3) {
                throw new IllegalArgumentException("Invalid transaction format: " + transactionLine);
            }

            // Convert values to the correct types
            String transactionId = transactionData[0]; // String
            String userId = transactionData[1];        // String
            double amount = Double.parseDouble(transactionData[2]); // double

            // Create Transaction object
            Transaction txn = new Transaction(transactionId, userId, amount);

            // Send to Kafka using transactionId as key
            kafkaTemplate.send(topic, transactionId, txn);

        } catch (NumberFormatException e) {
            System.err.println("Failed to parse transaction amount: " + transactionLine + " | Error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
        }
    }
}
