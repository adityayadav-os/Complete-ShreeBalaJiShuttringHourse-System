package com.adi.ShreeBalaJiSettringHouseApp.security;

import com.adi.ShreeBalaJiSettringHouseApp.entity.Role;
import com.adi.ShreeBalaJiSettringHouseApp.entity.UserEntity;
import com.adi.ShreeBalaJiSettringHouseApp.repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${admin.name:Admin}")
    private String adminName;

    @Value("${admin.notification.email:admin@example.com}")
    private String adminEmail;

    @Value("${admin.default.password:admin123}")
    private String adminPassword;

    @Override
    public void run(String... args) throws Exception {
        if (userRepo.count() == 0) {
            UserEntity admin = new UserEntity();
            admin.setName(adminName);
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRole(Role.ADMIN);
            userRepo.save(admin);
            
            System.out.println("=======================================================");
            System.out.println("Default Admin User created!");
            System.out.println("Email: " + adminEmail);
            System.out.println("Password: " + adminPassword);
            System.out.println("=======================================================");
        }
    }
}
