package com.routemate.service;

import com.routemate.dao.UserDAO;
import com.routemate.exception.InvalidInputException;
import com.routemate.model.Student;
import com.routemate.model.User;
import com.routemate.util.PasswordUtil;
import com.routemate.util.ValidationUtil;

import java.util.Optional;

public class AuthService {
    private final UserDAO userDAO = new UserDAO();

    public User login(String email, String password) throws InvalidInputException {
        ValidationUtil.validateEmail(email);
        ValidationUtil.requireNonEmpty(password, "Password");

        Optional<User> userOpt = userDAO.findByEmail(email);
        if (userOpt.isEmpty() || !PasswordUtil.verifyPassword(password, userOpt.get().getPasswordHash())) {
            throw new InvalidInputException("Invalid email or password.");
        }
        return userOpt.get();
    }

    public Student registerStudent(String name, String email, String phone, String password) throws InvalidInputException {
        ValidationUtil.requireNonEmpty(name, "Full Name");
        ValidationUtil.validateEmail(email);
        ValidationUtil.validatePhone(phone);
        ValidationUtil.validatePassword(password);

        if (userDAO.findByEmail(email).isPresent()) {
            throw new InvalidInputException("An account with this email already exists.");
        }

        Student student = new Student(
                name.trim(),
                email.trim().toLowerCase(),
                PasswordUtil.hashPassword(password),
                phone.trim()
        );
        return (Student) userDAO.save(student);
    }

    public void updateProfile(User user, String newName, String newPhone) throws InvalidInputException {
        ValidationUtil.requireNonEmpty(newName, "Name");
        ValidationUtil.validatePhone(newPhone);
        user.setName(newName.trim());
        user.setPhone(newPhone.trim());
        userDAO.update(user);
    }
}
