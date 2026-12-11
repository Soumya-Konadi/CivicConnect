package com.civicconnect.config;

import com.civicconnect.repository.CategoryRepository;
import com.civicconnect.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class DataInitializerTest {
    @Mock private UserRepository users;
    @Mock private CategoryRepository categories;
    @Mock private PasswordEncoder encoder;

    @Test
    void doesNotSeedDemoAccountsWithoutExplicitBootstrapConfiguration() throws Exception {
        CommandLineRunner runner=new DataInitializer().init(users,categories,encoder,"","","","","","");

        runner.run();

        verifyNoInteractions(users);
    }
}
