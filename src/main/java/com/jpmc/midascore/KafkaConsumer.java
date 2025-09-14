package com.jpmc.midascore;

import com.jpmc.midascore.foundation.TransactionService;
import com.jpmc.midascore.foundation.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class KafkaConsumer {

    private final List<Transaction> received = new CopyOnWriteArrayList<>();
    private final AtomicInteger counter = new AtomicInteger(0);

    @Autowired
    private TransactionService transactionService;

    @KafkaListener(
            topics = "${general.kafka-topic}",
            groupId = "midas-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(Transaction transaction) {

        int seq = counter.incrementAndGet();
        received.add(transaction);

        System.out.printf("KafkaConsumer received #%d: senderId=%s, recipientId=%s, amount=%.2f%n",
                seq,
                transaction.getSenderId(),
                transaction.getRecipientId(),
                transaction.getAmount()
        );

        // Pass IDs as Strings
        transactionService.handleTransaction(
                transaction.getSenderId(),
                transaction.getRecipientId(),
                transaction.getAmount()
        );
    }

    public List<Transaction> getReceived() {
        return received;
    }
}
