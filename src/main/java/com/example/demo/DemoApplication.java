package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

@SpringBootApplication
public class DemoApplication implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        String password = "utn_2026";

        System.out.println("=== TAREA A: COMPARATIVA DE ALGORITMOS ===");
        
        // 1. MD5
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] hashMd5 = md.digest(password.getBytes());
        System.out.println("MD5: " + HexFormat.of().formatHex(hashMd5));
        System.out.println("MD5 Longitud: " + (hashMd5.length * 8) + " bits");
		System.out.println("------");
        // 2. BCrypt con diferentes Rounds
        int[] rounds = {4, 10, 15};
        for (int r : rounds) {
            BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder(r);
            long start = System.currentTimeMillis();
            String hashB = bcrypt.encode(password);
            long end = System.currentTimeMillis();
            System.out.println("BCrypt (Rounds " + r + "): " + hashB + " | Tiempo: " + (end - start) + "ms");
        }
		System.out.println("------");

        // 3. Argon2
        Argon2PasswordEncoder argon2 = Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();
        String hashArgon = argon2.encode(password);
        System.out.println("Argon2: " + hashArgon);
		System.out.println("------");

        System.out.println("\n=== TAREA B: SALT Y PEPPER MANUAL ===");
        
        String pepper = "Pepper_Estatico_2026"; // Constante en código
        
        // Generar Salt aleatorio
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        String saltString = Base64.getEncoder().encodeToString(salt);

        // Concatenación
        String combined = password + saltString + pepper;
        
        // Hash final (usando SHA-256 para el ejemplo manual)
        MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
        byte[] finalHash = sha256.digest(combined.getBytes());
        String finalHashHex = HexFormat.of().formatHex(finalHash);

        System.out.println("--- Línea de Base de Datos Simulada ---");
        System.out.println("User: admin | Salt: " + saltString + " | Hash: " + finalHashHex);
    }
}