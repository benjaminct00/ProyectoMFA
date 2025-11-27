package com.benjamin.auth_backend.controller;

import com.benjamin.auth_backend.model.User;
import com.benjamin.auth_backend.service.MailService;
import com.benjamin.auth_backend.service.OtpService;
import com.benjamin.auth_backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private OtpService otpService;

    @Autowired
    private MailService mailService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String firstName = body.get("nombre");
        String lastName  = body.get("apellidos");
        String email     = body.get("correo");
        String password  = body.get("contraseña");

        if (firstName == null || lastName == null || email == null || password == null) {
            return ResponseEntity.badRequest().body("Faltan campos");
        }

        if (userService.findByEmail(email).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("El correo ya está registrado");
        }

        User user = User.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .password(password)
                .build();

        userService.register(user);
        return ResponseEntity.ok("Usuario registrado correctamente");
    }

    @PostMapping("/login")
public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
    String email    = body.get("email");
    String password = body.get("password");

    return userService.login(email, password)
            .map(user -> {
                String otp = otpService.generateOtp(user);
                mailService.sendOtpEmail(user.getEmail(), otp);

                Map<String, String> response = Map.of(
                        "message", "OTP enviado a tu correo",
                        "email", user.getEmail()
                );

                return ResponseEntity.ok(response);
            })
            .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Credenciales inválidas"));
}


    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String otp   = body.get("otp");

        var userOpt = userService.findByEmail(email);
        if (userOpt.isPresent() && otpService.validateOtp(userOpt.get(), otp)) {
            return ResponseEntity.ok("Acceso exitoso ✅");
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body("Código OTP inválido o expirado ❌");
    }
}
