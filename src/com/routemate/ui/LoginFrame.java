package com.routemate.ui;

import com.routemate.exception.InvalidInputException;
import com.routemate.model.Admin;
import com.routemate.model.Student;
import com.routemate.model.User;
import com.routemate.service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final AuthService authService = new AuthService();
    private final JTextField emailField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);

    public LoginFrame() {
        setTitle("RouteMate - Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setPreferredSize(new Dimension(UITheme.PHONE_WIDTH, UITheme.PHONE_HEIGHT));
        root.setBackground(UITheme.BG_CANVAS);
        root.setBorder(new EmptyBorder(48, 22, 32, 22));

        JPanel header = new JPanel(new GridLayout(2, 1, 4, 4));
        header.setBackground(UITheme.BG_CANVAS);
        JLabel brand = new JLabel("RouteMate", SwingConstants.CENTER);
        brand.setFont(UITheme.uiFont(Font.BOLD, 26));
        brand.setForeground(UITheme.TEXT_WHITE);
        JLabel sub = new JLabel("BMSCE Campus Ride-Sharing", SwingConstants.CENTER);
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.TEXT_GRAY);
        header.add(brand);
        header.add(sub);
        root.add(header, BorderLayout.NORTH);

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setBackground(UITheme.BG_CANVAS);

        JPanel card = UITheme.curvedCard(22);
        card.setLayout(new GridLayout(6, 1, 10, 10));

        UITheme.styleCurvedInput(emailField);
        UITheme.styleCurvedInput(passwordField);
        emailField.setText("dhanush@bmsce.ac.in");
        passwordField.setText("pass123");

        JLabel eLbl = new JLabel("College Email");
        eLbl.setFont(UITheme.FONT_SMALL);
        eLbl.setForeground(UITheme.TEXT_GRAY);

        JLabel pLbl = new JLabel("Password");
        pLbl.setFont(UITheme.FONT_SMALL);
        pLbl.setForeground(UITheme.TEXT_GRAY);

        JButton loginBtn = UITheme.lightButton("Continue");
        JButton regBtn = UITheme.ghostButton("Create Student Account");

        card.add(eLbl);
        card.add(emailField);
        card.add(pLbl);
        card.add(passwordField);
        card.add(loginBtn);
        card.add(regBtn);
        centerWrap.add(card, BorderLayout.NORTH);
        root.add(centerWrap, BorderLayout.CENTER);

        JLabel demo = new JLabel("Admin: admin@bmsce.ac.in / admin123", SwingConstants.CENTER);
        demo.setFont(UITheme.FONT_SMALL);
        demo.setForeground(UITheme.TEXT_DIM);
        root.add(demo, BorderLayout.SOUTH);

        loginBtn.addActionListener(e -> handleLogin());
        regBtn.addActionListener(e -> {
            dispose();
            new RegisterFrame().setVisible(true);
        });

        setContentPane(root);
        pack();
        setLocationRelativeTo(null);
    }

    private void handleLogin() {
        try {
            User user = authService.login(emailField.getText(), new String(passwordField.getPassword()));
            dispose();
            if (user instanceof Admin) {
                new AdminDashboardFrame((Admin) user).setVisible(true);
            } else if (user instanceof Student) {
                new StudentDashboardFrame((Student) user).setVisible(true);
            }
        } catch (InvalidInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Sign In Failed", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
