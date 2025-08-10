package com.fitness.controller;

import com.fitness.model.User;
import com.fitness.model.UserData;
import com.fitness.repository.UserDataRepository;
import com.fitness.repository.UserRepository;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserDataRepository userDataRepository;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> payload, HttpSession session) {
        String email = payload.get("email");
        String password = payload.get("password");

        User user = userRepository.findById(email).orElse(null);
        Map<String, Object> response = new HashMap<>();

        if (user != null && BCrypt.checkpw(password, user.getPassword())) {
            session.setAttribute("isLoggedIn", true);
            session.setAttribute("userEmail", user.getEmail());
            session.setAttribute("userName", user.getName());

            response.put("success", true);
            response.put("name", user.getName());
            response.put("message", "Login successful.");
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "Invalid email or password.");
            return ResponseEntity.status(401).body(response);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, String> payload) {
        String name = payload.get("name");
        String email = payload.get("email");
        String password = payload.get("password");

        if (userRepository.existsById(email)) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "User with this email already exists.");
            return ResponseEntity.status(409).body(response);
        }

        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
        User user = new User(email, name, hashedPassword);
        userRepository.save(user);

        UserData userData = new UserData();
        userData.setUserEmail(email);
        userData.setTrackedData(new HashMap<>());
        userData.setPlan(new HashMap<>());
        userDataRepository.save(userData);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Account created successfully.");
        return ResponseEntity.status(201).body(response);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, Object>> resetPassword(@RequestBody Map<String, String> payload, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        String userEmail = (String) session.getAttribute("userEmail");

        if (userEmail == null || !session.getAttribute("isLoggedIn").equals(true)) {
            response.put("success", false);
            response.put("message", "User not logged in");
            return ResponseEntity.status(401).body(response);
        }

        String oldPassword = payload.get("old_password");
        String newPassword = payload.get("new_password");

        User user = userRepository.findById(userEmail).orElse(null);
        if (user != null && BCrypt.checkpw(oldPassword, user.getPassword())) {
            String newHashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
            user.setPassword(newHashedPassword);
            userRepository.save(user);
            response.put("success", true);
            response.put("message", "Password updated successfully.");
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "Incorrect old password.");
            return ResponseEntity.status(401).body(response);
        }
    }
}