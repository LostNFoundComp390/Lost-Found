package com.lostandfound.ui;

import com.lostandfound.controller.ControllerFrame;
import com.lostandfound.exception.UserNotFoundException;
import com.lostandfound.model.User;
import com.lostandfound.model.UserSession;
import com.lostandfound.services.FieldChecks;
import com.lostandfound.services.UserService;

import javax.swing.*;
import java.awt.*;
import java.lang.reflect.Field;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class AccountSettings extends JPanel {
    private ControllerFrame controller;
    private UserService userService;

    private JButton deleteAccountButton;
    private JButton backToBrowsingButton;
    private JButton changeUsernameButton;
    private JButton changeEmailButton;
    private JButton changePasswordButton;

    private JLabel usernameLabel;
    private JLabel passwordLabel;
    private JLabel emailLabel;
    private JLabel titleLabel;
    private JLabel nameLabel;

    FieldChecks fieldChecks = new FieldChecks();

    public AccountSettings(ControllerFrame controller, UserService userService) {
        this.userService = userService;
        this.controller = controller;
        buildPanel();
        setPreferredSize(new Dimension(700, 500));
    }

    private GridBagConstraints constraints(int column, int row, int width, int fill, double weightx, int anchor) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = column;
        gbc.gridy = row;
        gbc.gridwidth = width;
        gbc.fill = fill;
        gbc.weightx = weightx;
        gbc.anchor = anchor;
        return gbc;
    }

    private void buildPanel() {
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        titleLabel = new JLabel("Account Settings");
        usernameLabel = new JLabel("Username: ");
        passwordLabel = new JLabel("Password: ");
        emailLabel = new JLabel("Email: ");
        nameLabel = new JLabel("Name: ");

        backToBrowsingButton = new JButton("Back to Browsing");
        changeUsernameButton = new JButton("Change Username");
        changePasswordButton = new JButton("Change Password");
        changeEmailButton = new JButton("Change Email");
        deleteAccountButton = new JButton("DELETE ACCOUNT");

        add(titleLabel, constraints(0, 0, 2, GridBagConstraints.NONE, 0, GridBagConstraints.NORTH));

        GridBagConstraints spacer = constraints(0, 99, 2, GridBagConstraints.BOTH, 1.0, GridBagConstraints.CENTER);
        spacer.weighty = 1.0;
        add(new JPanel(), spacer);

     //   add(nameLabel, constraints(0, 1, 1, GridBagConstraints.NONE, 0, GridBagConstraints.LINE_START));
        add(usernameLabel, constraints(0, 2, 1, GridBagConstraints.NONE, 0, GridBagConstraints.LINE_START));
        add(passwordLabel, constraints(0, 3, 1, GridBagConstraints.NONE, 0, GridBagConstraints.LINE_START));
        add(emailLabel, constraints(0, 4, 1, GridBagConstraints.NONE, 0, GridBagConstraints.LINE_START));

        add(changeUsernameButton, constraints(1, 2, 1, GridBagConstraints.NONE, 0, GridBagConstraints.CENTER));
        add(changePasswordButton, constraints(1, 3, 1, GridBagConstraints.NONE, 0, GridBagConstraints.CENTER));
        add(changeEmailButton, constraints(1, 4, 1, GridBagConstraints.NONE, 0, GridBagConstraints.CENTER));

        GridBagConstraints backBtn = constraints(0, 100, 1, GridBagConstraints.NONE, 0, GridBagConstraints.LINE_START);
        add(backToBrowsingButton, backBtn);

        GridBagConstraints deleteBtn = constraints(1, 100, 1, GridBagConstraints.NONE, 0, GridBagConstraints.LINE_END);
        add(deleteAccountButton, deleteBtn);

        backToBrowsingButton.addActionListener(e -> controller.showBrowsing());
        changeUsernameButton.addActionListener(e -> changeUsername());
        deleteAccountButton.addActionListener(e -> deleteAccount());
        changePasswordButton.addActionListener(e -> changePassword());
        changeEmailButton.addActionListener(e-> changeEmail());
    }

    public void refresh() {
        User user = UserSession.getInstance().getCurrentUser();
        if (user != null) {
            usernameLabel.setText("Username: " + user.getUsername());
            emailLabel.setText("Email: " + user.getEmail());
            passwordLabel.setText("Password: ********");
        } else {
            usernameLabel.setText("");
            emailLabel.setText("");
            passwordLabel.setText("");
        }
    }

    private void changeUsername() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Change Username", true);
        dialog.setLayout(new GridBagLayout());
        dialog.setSize(850, 350);
        dialog.setLocationRelativeTo(this);

        JTextField usernameField = new JTextField(20);
        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Cancel");

        okButton.addActionListener(e -> {
            String newUsername = usernameField.getText().trim();
            boolean isUsernameFieldEmpty = fieldChecks.isUsernameFieldEmpty(newUsername);
            boolean isUsernameAvailable = fieldChecks.isUsernameAvailable(newUsername);
            boolean isUsernameMinimumLength = fieldChecks.isUsernameMinimumLength(newUsername);

            if (isUsernameFieldEmpty) {
                JOptionPane.showMessageDialog(dialog, "Username cannot be empty.");
                return;
            }
            else if (!isUsernameAvailable) {
                JOptionPane.showMessageDialog(dialog, "Username is unavailable.");
                return;
            }
            else if (!isUsernameMinimumLength) {
                JOptionPane.showMessageDialog(dialog, "Username is not long enough.");
                return;
            }

            User currentUser = UserSession.getInstance().getCurrentUser();
            boolean success = userService.changeUsername(currentUser, newUsername);

            if (success) {
                refresh();
                JOptionPane.showMessageDialog(dialog, "Username updated!");
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "That username is already taken or invalid.");
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("New username:"), gbc);
        gbc.gridx = 1;
        dialog.add(usernameField, gbc);
        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(okButton, gbc);
        gbc.gridx = 1;
        dialog.add(cancelButton, gbc);

        dialog.setVisible(true);
    }
    private void changePassword() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Change Password", true);
        dialog.setLayout(new GridBagLayout());
        dialog.setSize(850, 350);
        dialog.setLocationRelativeTo(this);

        JPasswordField passwordField = new JPasswordField(20);
        JPasswordField confirmPasswordField = new JPasswordField(20);
        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Cancel");

        okButton.addActionListener(e -> {
            String newPassword = new String(passwordField.getPassword()).trim();
            String confirmPassword = new String(confirmPasswordField.getPassword()).trim();

            boolean isPasswordFieldEmpty = fieldChecks.isPasswordFieldEmpty(newPassword);
            boolean doPasswordsMatch = fieldChecks.doPasswordsMatch(newPassword, confirmPassword);
            boolean isPasswordLegal = fieldChecks.isPasswordLegal(newPassword);

            if (isPasswordFieldEmpty) {
                JOptionPane.showMessageDialog(dialog, "Password cannot be empty.");
                return;
            }

            if (!doPasswordsMatch) {
                JOptionPane.showMessageDialog(dialog, "Passwords do not match.");
                return;
            }
            if (!isPasswordLegal) {
                JOptionPane.showMessageDialog(dialog, "Illegal password. Try again.");
                return;
            }

            // Optional: add your FieldChecks here
            // if (!fieldChecks.isPasswordLegal(newPassword) || !fieldChecks.passwordLength(newPassword)) { ... }

            User currentUser = UserSession.getInstance().getCurrentUser();
            boolean success = userService.changePassword(currentUser, newPassword);

            if (success) {
                JOptionPane.showMessageDialog(dialog, "Password was changed!");
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Could not update password.");
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("New password:"), gbc);
        gbc.gridx = 1;
        dialog.add(passwordField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(new JLabel("Confirm password:"), gbc);
        gbc.gridx = 1;
        dialog.add(confirmPasswordField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(okButton, gbc);
        gbc.gridx = 1;
        dialog.add(cancelButton, gbc);

        dialog.setVisible(true);
    }
    private void changeEmail() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Change Email", true);
        dialog.setLayout(new GridBagLayout());
        dialog.setSize(400, 180);
        dialog.setLocationRelativeTo(this);

        JTextField emailField = new JTextField(20);
        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Cancel");

        okButton.addActionListener(e -> {
            String newEmail = emailField.getText().trim();

            if (newEmail.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter an email.");
                return;
            }

            // Optional: basic email format check
            if (!newEmail.contains("@") || !newEmail.contains(".")) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid email.");
                return;
            }

            User currentUser = UserSession.getInstance().getCurrentUser();
            boolean success = userService.changeEmail(currentUser, newEmail);

            if (success) {
                refresh();
                JOptionPane.showMessageDialog(dialog, "Email was changed!");
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Could not update email.");
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("New email:"), gbc);
        gbc.gridx = 1;
        dialog.add(emailField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(okButton, gbc);
        gbc.gridx = 1;
        dialog.add(cancelButton, gbc);

        dialog.setVisible(true);
    }

    private void deleteAccount() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Delete Account", true);
        dialog.setLayout(new GridBagLayout());
        dialog.setSize(850, 350);
        dialog.setLocationRelativeTo(this);

        JTextField deleteAccountField = new JTextField(20);
        JButton okButton = new JButton("DELETE ACCOUNT");
        JButton cancelButton = new JButton("Cancel");
        okButton.setEnabled(false);

        deleteAccountField.getDocument().addDocumentListener(new DocumentListener() {
            private void check() {
                okButton.setEnabled("DELETE".equals(deleteAccountField.getText().trim()));
            }
            public void insertUpdate(DocumentEvent e) { check(); }
            public void removeUpdate(DocumentEvent e) { check(); }
            public void changedUpdate(DocumentEvent e) { check(); }
        });

        okButton.addActionListener(e -> {
            User currentUser = UserSession.getInstance().getCurrentUser();
            if (currentUser == null) {
                JOptionPane.showMessageDialog(dialog, "No user is logged in.");
                return;
            }
            try {
                userService.delete(currentUser.getUsername());
                JOptionPane.showMessageDialog(dialog, "Account Deleted!");
                dialog.dispose();
                UserSession.getInstance().logout();
                controller.showLogin();
            } catch (UserNotFoundException ex) {
                JOptionPane.showMessageDialog(dialog, "User not found: " + ex.getMessage());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Could not delete account:\n" + ex.getMessage());
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        dialog.add(new JLabel("Type DELETE to confirm:"), gbc);
        gbc.gridy = 1;
        dialog.add(deleteAccountField, gbc);
        gbc.gridy = 2; gbc.gridwidth = 1; gbc.gridx = 0;
        dialog.add(okButton, gbc);
        gbc.gridx = 1;
        dialog.add(cancelButton, gbc);

        dialog.setVisible(true);
    }
}