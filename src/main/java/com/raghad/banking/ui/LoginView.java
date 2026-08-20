package com.raghad.banking.ui;

import java.sql.SQLException;
import java.util.function.Consumer;

import com.raghad.banking.exception.AuthenticationException;
import com.raghad.banking.model.User;
import com.raghad.banking.service.UserService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

/**
 * Login screen for Raghad Bank.
 *
 * Handles:
 * - User login
 * - Password reset
 * - Navigation to registration
 * - Input validation
 * - User-friendly error messages
 */
public class LoginView {

    private final BorderPane root;

    private final Runnable onCreateAccount;

    private final Consumer<User> onLoginSuccess;

    public LoginView(
            Runnable onCreateAccount,
            Consumer<User> onLoginSuccess) {

        this.onCreateAccount = onCreateAccount;
        this.onLoginSuccess = onLoginSuccess;

        root = new BorderPane();

        // =====================================================
        // LEFT SIDE - BANK BRANDING
        // =====================================================

        VBox branding = new VBox(18);

        branding.setAlignment(Pos.CENTER);
        branding.setPrefWidth(360);
        branding.setPadding(new Insets(40));

        Label bankIcon = new Label("BANK");

        bankIcon.setStyle(
                "-fx-font-size: 42px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: white;"
        );

        Label bankName = new Label("RAGHAD BANK");

        bankName.setStyle(
                "-fx-font-size: 28px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: white;"
        );

        Label slogan = new Label(
                "Your money. Your future."
        );

        slogan.setStyle(
                "-fx-font-size: 15px;" +
                "-fx-text-fill: #DCEBFF;"
        );

        Label securityText = new Label(
                "Secure banking made simple."
        );

        securityText.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: #BFD8F2;"
        );

        branding.getChildren().addAll(
                bankIcon,
                bankName,
                slogan,
                securityText
        );

        branding.setStyle(
                "-fx-background-color: " +
                "linear-gradient(to bottom, #1769AA, #0D3B66);"
        );

        root.setLeft(branding);

        // =====================================================
        // RIGHT SIDE - LOGIN FORM
        // =====================================================

        VBox form = new VBox(12);

        form.setAlignment(Pos.CENTER_LEFT);
        form.setPadding(new Insets(55));
        form.setPrefWidth(600);

        // =====================================================
        // TITLE
        // =====================================================

        Label title = new Label(
                "Welcome Back"
        );

        title.setStyle(
                "-fx-font-size: 30px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label description = new Label(
                "Sign in to access your banking account."
        );

        description.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #6B778C;"
        );

        // =====================================================
        // EMAIL
        // =====================================================

        Label emailLabel = new Label(
                "Email"
        );

        emailLabel.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #344563;"
        );

        TextField emailField = new TextField();

        emailField.setPromptText(
                "Enter your email"
        );

        emailField.setPrefHeight(46);

        emailField.setStyle(
                "-fx-background-color: #F7F9FC;" +
                "-fx-border-color: #D6DCE5;" +
                "-fx-border-width: 1;" +
                "-fx-border-radius: 7;" +
                "-fx-background-radius: 7;" +
                "-fx-padding: 0 12;" +
                "-fx-font-size: 14px;"
        );

        // =====================================================
        // PASSWORD
        // =====================================================

        Label passwordLabel = new Label(
                "Password"
        );

        passwordLabel.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #344563;"
        );

        PasswordField passwordField =
                new PasswordField();

        passwordField.setPromptText(
                "Enter your password"
        );

        passwordField.setPrefHeight(46);

        passwordField.setStyle(
                "-fx-background-color: #F7F9FC;" +
                "-fx-border-color: #D6DCE5;" +
                "-fx-border-width: 1;" +
                "-fx-border-radius: 7;" +
                "-fx-background-radius: 7;" +
                "-fx-padding: 0 12;" +
                "-fx-font-size: 14px;"
        );

        // =====================================================
        // MESSAGE
        // =====================================================

        Label message = new Label();

        message.setWrapText(true);

        message.setMaxWidth(
                Double.MAX_VALUE
        );

        // =====================================================
        // LOGIN BUTTON
        // =====================================================

        Button loginButton =
                new Button("LOGIN");

        loginButton.setPrefHeight(48);

        loginButton.setMaxWidth(
                Double.MAX_VALUE
        );

        loginButton.setStyle(
                "-fx-background-color: #1769AA;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;"
        );

        // =====================================================
        // RESET PASSWORD BUTTON
        // =====================================================

        Button resetPasswordButton =
                new Button("RESET PASSWORD");

        resetPasswordButton.setPrefHeight(42);

        resetPasswordButton.setMaxWidth(
                Double.MAX_VALUE
        );

        resetPasswordButton.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-border-color: #1769AA;" +
                "-fx-border-width: 1.5;" +
                "-fx-text-fill: #1769AA;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8;" +
                "-fx-border-radius: 8;" +
                "-fx-cursor: hand;"
        );

        // =====================================================
        // CREATE ACCOUNT BUTTON
        // =====================================================

        Button createAccountButton =
                new Button("CREATE ACCOUNT");

        createAccountButton.setPrefHeight(45);

        createAccountButton.setMaxWidth(
                Double.MAX_VALUE
        );

        createAccountButton.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-border-color: #D6DCE5;" +
                "-fx-border-width: 1;" +
                "-fx-text-fill: #344563;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8;" +
                "-fx-border-radius: 8;" +
                "-fx-cursor: hand;"
        );

        // =====================================================
        // LOGIN ACTION
        // =====================================================

        loginButton.setOnAction(event -> {

            String email =
                    emailField.getText()
                            .trim()
                            .toLowerCase();

            String password =
                    passwordField.getText();

            // -------------------------
            // EMPTY FIELD VALIDATION
            // -------------------------

            if (email.isBlank()
                    || password.isBlank()) {

                showMessage(
                        message,
                        "Please enter your email and password.",
                        false
                );

                return;
            }

            // -------------------------
            // BASIC EMAIL VALIDATION
            // -------------------------

            if (!email.contains("@")
                    || !email.contains(".")) {

                showMessage(
                        message,
                        "Please enter a valid email address.",
                        false
                );

                return;
            }

            try {

                UserService userService =
                        new UserService();

                User user =
                        userService.login(
                                email,
                                password
                        );

                // -------------------------
                // LOGIN SUCCESS
                // -------------------------

                showMessage(
                        message,
                        "Login successful.",
                        true
                );

                if (onLoginSuccess != null) {

                    onLoginSuccess.accept(user);
                }

            } catch (AuthenticationException e) {

                // -------------------------
                // WRONG LOGIN
                // -------------------------

                showMessage(
                        message,
                        "Invalid email or password.",
                        false
                );

            } catch (SQLException e) {

                // -------------------------
                // DATABASE ERROR
                // -------------------------

                showMessage(
                        message,
                        "Unable to connect to the database. "
                        + "Please try again.",
                        false
                );

                e.printStackTrace();

            } catch (Exception e) {

                // -------------------------
                // UNEXPECTED ERROR
                // -------------------------

                showMessage(
                        message,
                        "Something went wrong. "
                        + "Please try again.",
                        false
                );

                e.printStackTrace();
            }
        });

        // =====================================================
        // ENTER KEY SUPPORT
        // =====================================================

        passwordField.setOnAction(event -> {

            loginButton.fire();
        });

        emailField.setOnAction(event -> {

            passwordField.requestFocus();
        });

        // =====================================================
        // RESET PASSWORD ACTION
        // =====================================================

        resetPasswordButton.setOnAction(event -> {

            showResetPasswordDialog(
                    emailField.getText().trim()
            );
        });

        // =====================================================
        // CREATE ACCOUNT ACTION
        // =====================================================

        createAccountButton.setOnAction(event -> {

            if (onCreateAccount != null) {

                onCreateAccount.run();
            }
        });

        // =====================================================
        // FORM
        // =====================================================

        form.getChildren().addAll(

                title,

                description,

                new Label(" "),

                emailLabel,

                emailField,

                passwordLabel,

                passwordField,

                loginButton,

                resetPasswordButton,

                message,

                createAccountButton
        );

        root.setCenter(form);

        root.setStyle(
                "-fx-background-color: white;"
        );
    }

    // =====================================================
    // MESSAGE HELPER
    // =====================================================

    private void showMessage(
            Label message,
            String text,
            boolean success) {

        message.setText(text);

        if (success) {

            message.setStyle(
                    "-fx-text-fill: #16825D;" +
                    "-fx-font-weight: bold;"
            );

        } else {

            message.setStyle(
                    "-fx-text-fill: #D64545;" +
                    "-fx-font-weight: bold;"
            );
        }
    }

    // =====================================================
    // RESET PASSWORD DIALOG
    // =====================================================

    private void showResetPasswordDialog(
            String existingEmail) {

        Dialog<ButtonType> dialog =
                new Dialog<>();

        dialog.setTitle(
                "Reset Password"
        );

        dialog.setHeaderText(
                "Create a new password"
        );

        ButtonType resetButton =
                new ButtonType(
                        "RESET"
                );

        ButtonType cancelButton =
                new ButtonType(
                        "CANCEL"
                );

        dialog.getDialogPane()
                .getButtonTypes()
                .addAll(
                        resetButton,
                        cancelButton
                );

        // =================================================
        // EMAIL
        // =================================================

        TextField emailField =
                new TextField();

        emailField.setPromptText(
                "Enter your email"
        );

        emailField.setText(
                existingEmail
        );

        // =================================================
        // NEW PASSWORD
        // =================================================

        PasswordField newPasswordField =
                new PasswordField();

        newPasswordField.setPromptText(
                "Enter new password"
        );

        // =================================================
        // CONFIRM PASSWORD
        // =================================================

        PasswordField confirmPasswordField =
                new PasswordField();

        confirmPasswordField.setPromptText(
                "Confirm new password"
        );

        // =================================================
        // GRID
        // =================================================

        GridPane grid =
                new GridPane();

        grid.setHgap(12);
        grid.setVgap(15);

        grid.setPadding(
                new Insets(20)
        );

        grid.add(
                new Label("Email:"),
                0,
                0
        );

        grid.add(
                emailField,
                1,
                0
        );

        grid.add(
                new Label("New Password:"),
                0,
                1
        );

        grid.add(
                newPasswordField,
                1,
                1
        );

        grid.add(
                new Label("Confirm Password:"),
                0,
                2
        );

        grid.add(
                confirmPasswordField,
                1,
                2
        );

        dialog.getDialogPane()
                .setContent(grid);

        // =================================================
        // RESULT
        // =================================================

        dialog.showAndWait()
                .ifPresent(result -> {

                    if (result == resetButton) {

                        resetPassword(
                                emailField.getText()
                                        .trim(),

                                newPasswordField
                                        .getText(),

                                confirmPasswordField
                                        .getText()
                        );
                    }
                });
    }

    // =====================================================
    // RESET PASSWORD
    // =====================================================

    private void resetPassword(
            String email,
            String newPassword,
            String confirmPassword) {

        try {

            UserService userService =
                    new UserService();

            userService.resetPassword(
                    email,
                    newPassword,
                    confirmPassword
            );

            Alert success =
                    new Alert(
                            Alert.AlertType.INFORMATION
                    );

            success.setTitle(
                    "Password Reset"
            );

            success.setHeaderText(
                    "Password Reset Successful"
            );

            success.setContentText(
                    "Your password has been updated "
                    + "successfully.\n\n"
                    + "You can now log in with your new password."
            );

            success.showAndWait();

        } catch (Exception e) {

            Alert error =
                    new Alert(
                            Alert.AlertType.ERROR
                    );

            error.setTitle(
                    "Password Reset"
            );

            error.setHeaderText(
                    "Password Reset Failed"
            );

            error.setContentText(
                    e.getMessage() != null
                            ? e.getMessage()
                            : "Unable to reset password."
            );

            error.showAndWait();
        }
    }

    // =====================================================
    // GET ROOT
    // =====================================================

    public Parent getRoot() {

        return root;
    }
}