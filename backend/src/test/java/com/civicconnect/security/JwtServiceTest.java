package com.civicconnect.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    @Test void generatesAndReadsSignedToken(){
        JwtService jwt=new JwtService("civicconnect-test-secret-that-is-at-least-32-characters",3600000);
        String token=jwt.generate("citizen@civicconnect.demo","CITIZEN");
        assertEquals("citizen@civicconnect.demo",jwt.extractEmail(token));
    }
}
