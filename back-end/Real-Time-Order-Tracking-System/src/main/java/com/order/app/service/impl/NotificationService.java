package com.order.app.service.impl;

import java.io.IOException;
import java.lang.module.ResolutionException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.order.app.dto.NotificationDTO;
import com.order.app.model.Notification;
import com.order.app.model.User;
import com.order.app.repositories.NotificationRepo;
import com.order.app.repositories.UserRepository;

@Service
public class NotificationService {

	@Autowired private UserRepository repository;
	@Autowired
	private NotificationRepo notificationRepo;
    // Key can be role or userId as string
    private final ConcurrentHashMap<String, CopyOnWriteArrayList<SseEmitter>> emitters = new ConcurrentHashMap<>();

    // Subscribe by key (role or userId)
    public SseEmitter subscribe(String key) {
        String lowerKey = key.toLowerCase();
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);

        emitters.computeIfAbsent(lowerKey, k -> new CopyOnWriteArrayList<>()).add(emitter);

        emitter.onCompletion(() -> emitters.get(lowerKey).remove(emitter));
        emitter.onTimeout(() -> emitters.get(lowerKey).remove(emitter));
        emitter.onError(e -> emitters.get(lowerKey).remove(emitter));

        System.out.println("SSE subscription: " + lowerKey);
        return emitter;
    }

 // Send notification to a specific userId
    public void sendToUser(Notification notification) {
        // Pehle DB me save karo
    	Notification saved = notificationRepo.save(notification);
    	NotificationDTO dto = new NotificationDTO(saved);

        // Key as userId
        String key = saved.getUser().getId().toString().toLowerCase();
        List<SseEmitter> userEmitters = emitters.get(key);

        if (userEmitters == null || userEmitters.isEmpty()) return;

        for (SseEmitter emitter : userEmitters) {
            try {
                emitter.send(SseEmitter.event()
                        .name("notification")
                        .data(saved));
            } catch (IOException e) {
                userEmitters.remove(emitter);
            }
        }
    }

    // 🔔 send to role (like admin)
    public void sendToRole(String role, Notification notification) {
        notification.setCreatedAt(LocalDateTime.now());
        Notification saved = notificationRepo.save(notification);
        NotificationDTO dto = new NotificationDTO(saved);
        String key = role.toLowerCase();
        List<SseEmitter> roleEmitters = emitters.get(key);
        if (roleEmitters == null) return;
        for (SseEmitter emitter : roleEmitters) {
            try {
                emitter.send(SseEmitter.event()
                        .name("notification")
                        .data(saved));
            } catch (IOException e) {
                roleEmitters.remove(emitter);
            }
        }
    }
    
    
    public void sendToAll(Notification notification) {
        // Pehle DB me save karo
//    	Notification saved = notificationRepo.save(notification);
//    	NotificationDTO dto = new NotificationDTO(saved);

        // Key as userId
        String key = notification.getUser().getId().toString().toLowerCase();
        List<SseEmitter> userEmitters = emitters.get(key);

        if (userEmitters == null || userEmitters.isEmpty()) return;

        for (SseEmitter emitter : userEmitters) {
            try {
                emitter.send(SseEmitter.event()
                        .name("notification")
                        .data(notification));
            } catch (IOException e) {
                userEmitters.remove(emitter);
            }
        }
    }
    
    @Transactional
    public void deleteByUser(Long userId) {
    	User user = repository.findById(userId).orElseThrow(()-> new ResolutionException("user not found"));
    	notificationRepo.deleteByUser(user);
    }
    
    public void deleteById(Long id) {
    	Notification user = notificationRepo.findById(id).orElseThrow(()-> new ResolutionException("notification not found"));
    	notificationRepo.deleteById(id);
    }

}
