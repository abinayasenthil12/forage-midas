package com.jpmc.midascore;

import com.jpmc.midascore.component.DatabaseConduit;
import com.jpmc.midascore.entity.UserRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UserPopulator {

    @Autowired
    private FileLoader fileLoader;

    @Autowired
    private DatabaseConduit databaseConduit;

    public void populate() {
        // Load lines from your file (each line: "username, balance")
        String[] userLines = fileLoader.loadStrings("/test_data/lkjhgfdsa.hjkl");

        for (String userLine : userLines) {
            String[] userData = userLine.split(",\\s*"); // split by comma and optional spaces
            String name = userData[0];
            double balance = Double.parseDouble(userData[1]);

            UserRecord userRecord = new UserRecord(name, balance);
            databaseConduit.save(userRecord);
        }

        System.out.println("Users populated successfully.");
    }
}
