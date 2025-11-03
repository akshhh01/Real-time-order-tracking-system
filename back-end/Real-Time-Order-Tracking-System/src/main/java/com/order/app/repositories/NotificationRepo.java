package com.order.app.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.order.app.model.Notification;
import com.order.app.model.User;
import java.util.List;


public interface NotificationRepo extends JpaRepository<Notification, Long>{
List<Notification> findByUser(User user);
void deleteByUser(User user);
}
