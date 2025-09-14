package com.jpmc.midascore.repository;

import com.jpmc.midascore.entity.UserRecord;
import org.springframework.data.repository.CrudRepository;

public interface UserRepository extends CrudRepository<UserRecord, Long> {
    // Optional<UserRecord> is already provided by CrudRepository

    // ✅ Add this method to find a user by name
    UserRecord findByName(String name);
}
