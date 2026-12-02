package com.ares.service;

import com.ares.model.User;
import com.ares.model.UserNotification;
import com.ares.repository.UserNotificationRepository;
import org.springframework.stereotype.Service;

@Service
public class NotifyService {
    private final UserNotificationRepository notes;

    public NotifyService(UserNotificationRepository notes) {
        this.notes = notes;
    }

    public void send(User user, String kind, String title, String body, String link) {
        if (user == null) return;
        UserNotification n = new UserNotification();
        n.setUser(user);
        n.setKind(kind == null ? "SYSTEM" : kind);
        n.setTitle(title);
        n.setBody(body);
        n.setLink(link);
        notes.save(n);
    }
}
