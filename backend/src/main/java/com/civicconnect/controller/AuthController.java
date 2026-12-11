package com.civicconnect.controller;
import com.civicconnect.dto.Dtos.*;
import com.civicconnect.entity.User;
import com.civicconnect.exception.ApiException;
import com.civicconnect.repository.UserRepository;
import com.civicconnect.security.JwtService;
import com.civicconnect.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.Locale;

@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository users; private final PasswordEncoder encoder; private final JwtService jwt;
    public AuthController(UserRepository users,PasswordEncoder encoder,JwtService jwt){this.users=users;this.encoder=encoder;this.jwt=jwt;}
    @PostMapping("/register") public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest r){
        String email=r.email().trim().toLowerCase(Locale.ROOT);
        if(users.existsByEmail(email)) throw new ApiException(HttpStatus.CONFLICT,"Email already registered");
        User u=new User(); u.setName(r.name().trim()); u.setEmail(email); u.setPassword(encoder.encode(r.password()));
        u.setPhone(r.phone()==null?null:r.phone().trim()); u.setRole(com.civicconnect.entity.Role.CITIZEN);
        try { users.save(u); }
        catch(DataIntegrityViolationException ex) { throw new ApiException(HttpStatus.CONFLICT,"Email already registered"); }
        return ResponseEntity.status(HttpStatus.CREATED).body(new AuthResponse(jwt.generate(u.getEmail(),"CITIZEN"),u.getId(),u.getName(),u.getEmail(),u.getRole()));
    }
    @PostMapping("/login") public AuthResponse login(@Valid @RequestBody LoginRequest r){
        User u=users.findByEmail(r.email().toLowerCase()).orElseThrow(()->new ApiException(HttpStatus.UNAUTHORIZED,"Invalid email or password"));
        if(!u.isActive()||!encoder.matches(r.password(),u.getPassword())) throw new ApiException(HttpStatus.UNAUTHORIZED,"Invalid email or password");
        return new AuthResponse(jwt.generate(u.getEmail(),u.getRole().name()),u.getId(),u.getName(),u.getEmail(),u.getRole());
    }
    @GetMapping("/me") public UserDto me(@AuthenticationPrincipal UserPrincipal principal){
        User u=principal.user(); return new UserDto(u.getId(),u.getName(),u.getEmail(),u.getPhone(),u.getRole(),u.isActive());
    }
    @PostMapping("/logout") public MapHttp logout(){return new MapHttp();}
    public static class MapHttp extends java.util.HashMap<String,String>{public MapHttp(){put("message","Logged out");}}
}
