package com.order.app.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.order.app.model.VisitorLog;
import com.order.app.repositories.VisitorLogRepository;

@RestController
@RequestMapping("/api/analytics")
@Validated
public class AnalyticsController {

    @Autowired
    private VisitorLogRepository visitorLogRepository;

    // Record a new visitor (anonymous visit)
    @PostMapping("/visitor")
    public ResponseEntity<?> recordVisitor() {
        VisitorLog log = new VisitorLog();
        log.setAction("VISIT");
        log.setTimestamp(LocalDateTime.now());
        visitorLogRepository.save(log);

        return ResponseEntity.ok(Map.of("message", "visitor counted"));
    }

    // Record a signin event (with userId)
    @PostMapping("/signin")
    public ResponseEntity<?> recordSignin() {

        VisitorLog log = new VisitorLog();
        log.setAction("SIGNIN");
        log.setTimestamp(LocalDateTime.now());
        visitorLogRepository.save(log);

        return ResponseEntity.ok(Map.of("message", "Signin counted for userId "));
    }

    // Return current stats from DB
    @GetMapping("/stats")
    public ResponseEntity<?> getStats() {
    	System.out.println("================");
        long visitorCount = visitorLogRepository.countByAction("VISIT");
        long signinCount  = visitorLogRepository.countByAction("SIGNIN");
        Map<String, Long> stats = new HashMap<>();
      
        return ResponseEntity.ok(Map.of("visitorCount", visitorCount,"signinCount", signinCount));
    }
}