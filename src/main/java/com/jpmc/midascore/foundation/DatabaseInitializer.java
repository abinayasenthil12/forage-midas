package com.jpmc.midascore.foundation;

import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Override
    public void run(String... args) {
        // Let H2 auto-generate IDs
        userRepository.save(new UserRecord("waldorf", 1000));
        userRepository.save(new UserRecord("alice", 1000));
        userRepository.save(new UserRecord("bob", 1000));
    }
}
