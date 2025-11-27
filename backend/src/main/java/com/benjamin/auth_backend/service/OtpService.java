package com.benjamin.auth_backend.service;

import com.benjamin.auth_backend.model.OtpCode;
import com.benjamin.auth_backend.model.User;
import com.benjamin.auth_backend.repository.OtpCodeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

@Service
public class OtpService {

    @Autowired
    private OtpCodeRepository otpRepo;

    public String generateOtp(User user) {
        String code = String.format("%06d", new Random().nextInt(999999));

        OtpCode otp = OtpCode.builder()
                .user(user)
                .code(code)
                .expiresAt(LocalDateTime.now().plusMinutes(5))
                .validated(false)
                .build();

        otpRepo.save(otp);
        return code;
    }

    public boolean validateOtp(User user, String code) {
        return otpRepo.findTopByUserOrderByExpiresAtDesc(user)
                .filter(o -> o.getCode().equals(code)
                        && o.getExpiresAt().isAfter(LocalDateTime.now())
                        && !o.isValidated())
                .map(o -> {
                    o.setValidated(true);
                    otpRepo.save(o);
                    return true;
                })
                .orElse(false);
    }
}
