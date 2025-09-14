package com.jpmc.midascore.foundation;

import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.repository.TransactionRecordRepository;
import com.jpmc.midascore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

@Service
public class TransactionService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRecordRepository transactionRecordRepository;

    private final RestTemplate restTemplate = new RestTemplate();

    // Incentive API endpoint
    private static final String INCENTIVE_API_URL = "http://localhost:8080/incentive";

    // Handle a transaction given senderId and recipientId as Strings
    public void handleTransaction(String senderId, String recipientId, double amount) {

        try {
            Long senderLongId = Long.parseLong(senderId);
            Long recipientLongId = Long.parseLong(recipientId);

            Optional<UserRecord> senderOpt = userRepository.findById(senderLongId);
            Optional<UserRecord> recipientOpt = userRepository.findById(recipientLongId);

            if (senderOpt.isPresent() && recipientOpt.isPresent()) {
                UserRecord sender = senderOpt.get();
                UserRecord recipient = recipientOpt.get();

                if (sender.getBalance() >= amount) {
                    // Update balances
                    sender.setBalance(sender.getBalance() - amount);
                    recipient.setBalance(recipient.getBalance() + amount);

                    userRepository.save(sender);
                    userRepository.save(recipient);

                    // Record the transaction
                    TransactionRecord record = new TransactionRecord();
                    record.setSender(sender);
                    record.setRecipient(recipient);
                    record.setAmount(amount);
                    record.setTimestamp(System.currentTimeMillis());

                    // ✅ Call Incentive API
                    try {
                        Double incentive = restTemplate.postForObject(
                                INCENTIVE_API_URL,
                                new Transaction(senderId, recipientId, amount),
                                Double.class
                        );

                        if (incentive != null) {
                            record.setIncentive(incentive);
                            System.out.println("Incentive applied: " + incentive);
                        }
                    } catch (Exception e) {
                        System.out.println("Incentive API call failed: " + e.getMessage());
                    }

                    transactionRecordRepository.save(record);

                    System.out.println("Transaction successful: " + amount + " from " + senderId + " to " + recipientId);
                } else {
                    System.out.println("Transaction invalid: insufficient funds from " + senderId);
                }
            } else {
                System.out.println("Transaction invalid: sender or recipient not found");
            }

        } catch (NumberFormatException e) {
            System.out.println("Transaction invalid: senderId or recipientId is not a valid number");
        }
    }
}
