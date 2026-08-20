package com.raghad.banking.ui;

import com.raghad.banking.exception.DuplicateEmailException;
import com.raghad.banking.service.AccountService;
import com.raghad.banking.service.UserService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public class RegisterView {

    private final BorderPane root;

    private final Runnable onBackToLogin;

    public RegisterView(Runnable onBackToLogin) {

        this.onBackToLogin = onBackToLogin;

        root = new BorderPane();

        // =====================================================
        // BRANDING
        // =====================================================

        VBox branding = new VBox(18);

        branding.setAlignment(Pos.CENTER);
        branding.setPrefWidth(340);
        branding.setPadding(new Insets(40));

        Label bankIcon =
                new Label("◆");

        bankIcon.getStyleClass().add(
                "brand-icon"
        );

        Label bankName =
                new Label("RAGHAD BANK");

        bankName.getStyleClass().add(
                "brand-name"
        );

        Label slogan =
                new Label(
                        "Your money. Your future."
                );

        slogan.getStyleClass().add(
                "brand-slogan"
        );

        Label secure =
                new Label(
                        "OPEN YOUR ACCOUNT TODAY"
                );

        secure.setStyle(
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #BDE7F5;"
        );

        branding.getChildren().addAll(
                bankIcon,
                bankName,
                slogan,
                secure
        );

        branding.getStyleClass().add(
                "branding-panel"
        );

        root.setLeft(branding);

        // =====================================================
        // FORM
        // =====================================================

        VBox form = new VBox(8);

        form.setAlignment(
                Pos.CENTER_LEFT
        );

        form.setPadding(
                new Insets(35, 45, 35, 45)
        );

        form.setPrefWidth(500);

        Label title =
                new Label(
                        "Create Your Account"
                );

        title.getStyleClass().add(
                "auth-title"
        );

        Label description =
                new Label(
                        "Join Raghad Bank and manage your finances securely."
                );

        description.getStyleClass().add(
                "auth-description"
        );

        // =====================================================
        // FIRST NAME
        // =====================================================

        Label firstNameLabel =
                new Label("First Name");

        firstNameLabel.getStyleClass().add(
                "field-label"
        );

        TextField firstNameField =
                new TextField();

        firstNameField.setPromptText(
                "Enter your first name"
        );

        firstNameField.setPrefHeight(40);

        firstNameField.getStyleClass().add(
                "text-field"
        );

        // =====================================================
        // LAST NAME
        // =====================================================

        Label lastNameLabel =
                new Label("Last Name");

        lastNameLabel.getStyleClass().add(
                "field-label"
        );

        TextField lastNameField =
                new TextField();

        lastNameField.setPromptText(
                "Enter your last name"
        );

        lastNameField.setPrefHeight(40);

        lastNameField.getStyleClass().add(
                "text-field"
        );

        // =====================================================
        // EMAIL
        // =====================================================

        Label emailLabel =
                new Label("Email");

        emailLabel.getStyleClass().add(
                "field-label"
        );

        TextField emailField =
                new TextField();

        emailField.setPromptText(
                "Enter your email"
        );

        emailField.setPrefHeight(40);

        emailField.getStyleClass().add(
                "text-field"
        );

        // =====================================================
        // PASSWORD
        // =====================================================

        Label passwordLabel =
                new Label("Password");

        passwordLabel.getStyleClass().add(
                "field-label"
        );

        PasswordField passwordField =
                new PasswordField();

        passwordField.setPromptText(
                "Create a password"
        );

        passwordField.setPrefHeight(40);

        passwordField.getStyleClass().add(
                "password-field"
        );

        // =====================================================
        // CONFIRM PASSWORD
        // =====================================================

        Label confirmLabel =
                new Label("Confirm Password");

        confirmLabel.getStyleClass().add(
                "field-label"
        );

        PasswordField confirmField =
                new PasswordField();

        confirmField.setPromptText(
                "Repeat your password"
        );

        confirmField.setPrefHeight(40);

        confirmField.getStyleClass().add(
                "password-field"
        );

        // =====================================================
        // MESSAGE
        // =====================================================

        Label message =
                new Label();

        message.setWrapText(true);

        // =====================================================
        // CREATE BUTTON
        // =====================================================

        Button registerButton =
                new Button("CREATE ACCOUNT");

        registerButton.setPrefHeight(46);

        registerButton.setMaxWidth(
                Double.MAX_VALUE
        );

        registerButton.getStyleClass().add(
                "primary-button"
        );

        // =====================================================
        // BACK BUTTON
        // =====================================================

        Button backButton =
                new Button("← Back to Login");

        backButton.setPrefHeight(38);

        backButton.setMaxWidth(
                Double.MAX_VALUE
        );

        backButton.getStyleClass().add(
                "link-button"
        );

        // =====================================================
        // REGISTER ACTION
        // =====================================================

        registerButton.setOnAction(event -> {

            String firstName =
                    firstNameField.getText().trim();

            String lastName =
                    lastNameField.getText().trim();

            String email =
                    emailField.getText().trim();

            String password =
                    passwordField.getText();

            String confirmPassword =
                    confirmField.getText();

            // =================================================
            // VALIDATE EMPTY FIELDS
            // =================================================

            if (firstName.isBlank()
                    || lastName.isBlank()
                    || email.isBlank()
                    || password.isBlank()
                    || confirmPassword.isBlank()) {

                message.setText(
                        "Please fill in all fields."
                );

                message.getStyleClass().setAll(
                        "error-message"
                );

                return;
            }

            // =================================================
            // PASSWORD CHECK
            // =================================================

            if (!password.equals(confirmPassword)) {

                message.setText(
                        "Passwords do not match."
                );

                message.getStyleClass().setAll(
                        "error-message"
                );

                return;
            }

            try {

                UserService userService =
                        new UserService();

                AccountService accountService =
                        new AccountService();

                // =================================================
                // CREATE USER
                // =================================================

                Long userId =
                        userService.register(
                                firstName,
                                lastName,
                                email,
                                password
                        );

                // =================================================
                // CREATE BANK ACCOUNT
                // =================================================

                accountService.createAccount(
                        userId
                );

                // =================================================
                // SUCCESS
                // =================================================

                message.setText(
                        "Account created successfully!"
                );

                message.getStyleClass().setAll(
                        "success-message"
                );

                registerButton.setDisable(true);

                if (onBackToLogin != null) {
                    onBackToLogin.run();
                }

            } catch (DuplicateEmailException e) {

                message.setText(
                        "An account with this email already exists."
                );

                message.getStyleClass().setAll(
                        "error-message"
                );

            } catch (Exception e) {

                message.setText(
                        "Registration failed: "
                                + e.getMessage()
                );

                message.getStyleClass().setAll(
                        "error-message"
                );
            }
        });

        // =====================================================
        // BACK ACTION
        // =====================================================

        backButton.setOnAction(event -> {

            if (onBackToLogin != null) {
                onBackToLogin.run();
            }
        });

        // =====================================================
        // FORM
        // =====================================================

        form.getChildren().addAll(

                title,

                description,

                firstNameLabel,
                firstNameField,

                lastNameLabel,
                lastNameField,

                emailLabel,
                emailField,

                passwordLabel,
                passwordField,

                confirmLabel,
                confirmField,

                registerButton,

                message,

                backButton
        );

        root.setCenter(form);

        root.setStyle(
                "-fx-background-color: #F4F7FB;"
        );
    }

    // =====================================================
    // GET ROOT
    // =====================================================

    public Parent getRoot() {

        return root;
    }
}