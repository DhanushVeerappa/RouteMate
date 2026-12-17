package com.routemate.ui;

import com.routemate.exception.InvalidInputException;
import com.routemate.model.Student;
import com.routemate.service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RegisterFrame extends JFrame {
    private final AuthService authService = new AuthService();
    private final JTextField nameField = new JTextField(18);
    private final JTextField emailField = new JTextField(18);
    private final JTextField phoneField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);

    public RegisterFrame() {
        setTitle("RouteMate - Register");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setPreferredSize(new Dimension(UITheme.PHONE_WIDTH, UITheme.PHONE_HEIGHT));
        root.setBackground(UITheme.BG_CANVAS);
        root.setBorder(new EmptyBorder(36, 22, 28, 22));

        JLabel title = new JLabel("Create Student Account", SwingConstants.CENTER);
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_WHITE);
        root.add(title, BorderLayout.NORTH);

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setBackground(UITheme.BG_CANVAS);

        JPanel card = UITheme.curvedCard(22);
        card.setLayout(new GridLayout(10, 1, 6, 8));

        UITheme.styleCurvedInput(nameField);
        UITheme.styleCurvedInput(emailField);
        UITheme.styleCurvedInput(phoneField);
        UITheme.styleCurvedInput(passwordField);

        card.add(muted("Full Name"));
        card.add(nameField);
        card.add(muted("College Email"));
        card.add(emailField);
        card.add(muted("Mobile Number (10 digits)"));
        card.add(phoneField);
        card.add(muted("Password (6+ chars)"));
        card.add(passwordField);

        JButton submitBtn = UITheme.lightButton("Register");
        JButton backBtn = UITheme.ghostButton("Back to Sign In");
        card.add(submitBtn);
        card.add(backBtn);
        centerWrap.add(card, BorderLayout.NORTH);
        root.add(centerWrap, BorderLayout.CENTER);

        submitBtn.addActionListener(e -> handleRegister());
        backBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        setContentPane(root);
        pack();
        setLocationRelativeTo(null);
    }

    private JLabel muted(String s) {
        JLabel l = new JLabel(s);
        l.setFont(UITheme.FONT_SMALL);
        l.setForeground(UITheme.TEXT_GRAY);
        return l;
    }

    private void handleRegister() {
        try {
            Student created = authService.registerStudent(
                    nameField.getText(),
                    emailField.getText(),
                    phoneField.getText(),
                    new String(passwordField.getPassword())
            );
            JOptionPane.showMessageDialog(this, "Account created. Welcome, " + created.getName() + "!");
            dispose();
            new StudentDashboardFrame(created).setVisible(true);
        } catch (InvalidInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
