package com.jpmc.midascore;

import com.jpmc.midascore.foundation.Transaction;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest
@DirtiesContext
@EmbeddedKafka(partitions = 1, brokerProperties = {"listeners=PLAINTEXT://localhost:9092", "port=9092"})
class TaskTwoTests {

    static final Logger logger = LoggerFactory.getLogger(TaskTwoTests.class);

    @Autowired
    private KafkaProducer kafkaProducer;

    @Autowired
    private FileLoader fileLoader;

    @Autowired
    private KafkaConsumer kafkaConsumer;

    @Test
    void task_two_verifier() throws InterruptedException {
        // Load transactions from test data file
        String[] transactionLines = fileLoader.loadStrings("/test_data/poiuytrewq.uiop");

        // Send transactions to Kafka
        for (String transactionLine : transactionLines) {
            kafkaProducer.send(transactionLine);
        }

        // Give Kafka some time to process messages
        Thread.sleep(2000);

        logger.info("----------------------------------------------------------");
        logger.info("----------------------------------------------------------");
        logger.info("----------------------------------------------------------");
        logger.info("Use your debugger to watch for incoming transactions");

        // Print the first 4 transaction amounts to console
        for (int i = 0; i < Math.min(4, kafkaConsumer.getReceived().size()); i++) {
            Transaction t = kafkaConsumer.getReceived().get(i);
            logger.info("Transaction #{} amount={}", i + 1, t.getAmount());
        }

        // Keep the test alive to let you inspect in debugger
        while (true) {
            Thread.sleep(20000);
            logger.info("...");
        }
    }
}
