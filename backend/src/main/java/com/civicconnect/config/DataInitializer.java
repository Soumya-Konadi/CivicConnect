package com.civicconnect.config;

import com.civicconnect.entity.*;
import com.civicconnect.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.*;
import java.util.stream.Collectors;

@Configuration
public class DataInitializer {
    private static final List<CategorySeed> CATEGORIES=List.of(
        new CategorySeed("Potholes","Road surface holes"),
        new CategorySeed("Garbage","Waste and litter"),
        new CategorySeed("Streetlights","Street light faults"),
        new CategorySeed("Water leakage","Pipe or supply leakage"),
        new CategorySeed("Drainage","Blocked drainage"),
        new CategorySeed("Damaged roads","Road damage"),
        new CategorySeed("Public sanitation","Public sanitation issues")
    );

    @Bean
    CommandLineRunner init(
        UserRepository users,
        CategoryRepository categories,
        PasswordEncoder encoder,
        @Value("${app.bootstrap.citizen.email:}") String citizenEmail,
        @Value("${app.bootstrap.citizen.password:}") String citizenPassword,
        @Value("${app.bootstrap.admin.email:}") String adminEmail,
        @Value("${app.bootstrap.admin.password:}") String adminPassword,
        @Value("${app.bootstrap.worker.email:}") String workerEmail,
        @Value("${app.bootstrap.worker.password:}") String workerPassword
    ) {
        return args -> {
            Set<String> existingCategories=categories.findAll().stream()
                .map(category->category.getName().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
            for(CategorySeed seed:CATEGORIES){
                if(existingCategories.add(seed.name().toLowerCase(Locale.ROOT))){
                    Category category=new Category();
                    category.setName(seed.name());
                    category.setDescription(seed.description());
                    categories.save(category);
                }
            }
            bootstrap(users,encoder,citizenEmail,citizenPassword,Role.CITIZEN);
            bootstrap(users,encoder,adminEmail,adminPassword,Role.ADMIN);
            bootstrap(users,encoder,workerEmail,workerPassword,Role.WORKER);
        };
    }

    private void bootstrap(UserRepository users,PasswordEncoder encoder,String email,String password,Role role){
        if(email.isBlank()&&password.isBlank()) return;
        if(email.isBlank()||password.isBlank()){
            throw new IllegalStateException("Both bootstrap email and password must be configured for "+role);
        }
        String normalizedEmail=email.trim().toLowerCase(Locale.ROOT);
        User user=users.findByEmail(normalizedEmail).orElseGet(User::new);
        if(user.getRole()!=null&&user.getRole()!=role){
            throw new IllegalStateException("Bootstrap email is already assigned a different role");
        }
        user.setName(user.getName()==null?role.name()+" Account":user.getName());
        user.setEmail(normalizedEmail);
        user.setPassword(encoder.encode(password));
        user.setRole(role);
        users.save(user);
    }

    private record CategorySeed(String name,String description) {}
}
