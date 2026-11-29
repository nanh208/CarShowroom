package com.ares.service;

import com.ares.model.User;
import com.ares.model.UserRole;
import com.ares.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class SessionAuth {
    private final UserRepository users;

    public SessionAuth(UserRepository users) {
        this.users = users;
    }

    public User currentOrNull(HttpSession session) {
        if (session == null) return null;
        Object val = session.getAttribute("currentUser");
        if (!(val instanceof User u) || u.getId() == null) return null;
        return users.findById(u.getId()).orElse(null);
    }

    public User requireUser(HttpSession session) {
        User u = currentOrNull(session);
        if (u == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Vui lòng đăng nhập");
        if (u.isLocked()) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tài khoản đã bị khóa");
        return u;
    }

    public User requireStaff(HttpSession session) {
        User u = requireUser(session);
        if (u.getRole() != UserRole.ADMIN && u.getRole() != UserRole.STAFF) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Không có quyền truy cập");
        }
        return u;
    }

    public User requireAdmin(HttpSession session) {
        User u = requireUser(session);
        if (u.getRole() != UserRole.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Chỉ quản trị viên mới có quyền");
        }
        return u;
    }
}
