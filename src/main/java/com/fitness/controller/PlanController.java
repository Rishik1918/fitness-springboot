package com.fitness.controller;

import com.fitness.model.Plan;
import com.fitness.model.UserData;
import com.fitness.repository.UserDataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class PlanController {

    @Autowired
    private UserDataRepository userDataRepository;

    @PostMapping("/generate-plan")
    public ResponseEntity<Plan> generatePlan(@RequestBody Map<String, Object> payload, HttpSession session) {
        String userEmail = (String) session.getAttribute("userEmail");
        if (userEmail == null || !session.getAttribute("isLoggedIn").equals(true)) {
            return ResponseEntity.status(401).build();
        }

        // Simulating the Gemini API call and plan generation
        Plan plan = new Plan();
        plan.setProgramType((String) payload.get("programType"));
        plan.setAge((Integer) payload.get("age"));
        plan.setWeight((Double) payload.get("weight"));

        // This part would be a real API call
        // For now, it returns a placeholder plan
        Map<String, Object> generatedPlan = new HashMap<>();
        generatedPlan.put("workout_plan", "Generated workout plan based on criteria");
        generatedPlan.put("diet_plan", "Generated diet plan based on criteria");
        generatedPlan.put("sleep_schedule", "Generated sleep schedule");

        Optional<UserData> userDataOptional = userDataRepository.findById(userEmail);
        UserData userData = userDataOptional.orElseGet(() -> {
            UserData newUserData = new UserData();
            newUserData.setUserEmail(userEmail);
            newUserData.setTrackedData(new HashMap<>());
            return newUserData;
        });

        userData.setPlan(generatedPlan);
        userDataRepository.save(userData);

        return ResponseEntity.ok(plan);
    }
}