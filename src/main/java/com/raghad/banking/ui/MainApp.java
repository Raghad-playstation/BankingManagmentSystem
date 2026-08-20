package com.raghad.banking.ui;

import com.raghad.banking.model.User;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    private static final String CSS =
            MainApp.class
                    .getResource(
                            "/css/style.css"
                    )
                    .toExternalForm();

    @Override
    public void start(Stage stage) {

        showLoginScreen(stage);

        stage.setMinWidth(900);
        stage.setMinHeight(600);

        stage.setWidth(1100);
        stage.setHeight(700);

        stage.setResizable(true);
    }

    // =====================================================
    // SHOW LOGIN
    // =====================================================

    private void showLoginScreen(Stage stage) {

        LoginView loginView =
                new LoginView(

                        // CREATE ACCOUNT

                        () -> {

                            showRegisterScreen(
                                    stage
                            );
                        },

                        // LOGIN SUCCESS

                        (User user) -> {

                            showDashboardScreen(
                                    stage,
                                    user
                            );
                        }
                );

        Scene scene =
                new Scene(
                        loginView.getRoot(),
                        1100,
                        700
                );

        scene.getStylesheets().add(
                CSS
        );

        stage.setTitle(
                "Raghad Bank - Banking Management System"
        );

        stage.setScene(scene);

        stage.show();
    }

    // =====================================================
    // SHOW REGISTER
    // =====================================================

    private void showRegisterScreen(
            Stage stage) {

        RegisterView registerView =
                new RegisterView(() -> {

                    showLoginScreen(stage);
                });

        stage.getScene().setRoot(
                registerView.getRoot()
        );
    }

    // =====================================================
    // SHOW DASHBOARD
    // =====================================================

    private void showDashboardScreen(
            Stage stage,
            User user) {

        DashboardView dashboardView =
                new DashboardView(

                        user,

                        // LOGOUT

                        () -> {

                            showLoginScreen(stage);
                        }
                );

        stage.getScene().setRoot(
                dashboardView.getRoot()
        );
    }

    // =====================================================
    // MAIN
    // =====================================================

    public static void main(String[] args) {

        launch(args);
    }
}