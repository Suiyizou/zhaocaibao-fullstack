package com.zdy.zhaocaibao;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

public class JwtBCryptGeneratePSW {
    public void generatePSW() {
        String string = "123456";
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        String BCPassword = passwordEncoder.encode(string);
        System.out.println(BCPassword);
    }

    public static void main(String[] args) {
        JwtBCryptGeneratePSW jwtBCryptGeneratePSW = new JwtBCryptGeneratePSW();
        jwtBCryptGeneratePSW.generatePSW();
    }
}
