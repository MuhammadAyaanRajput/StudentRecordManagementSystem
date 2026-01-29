package com.sms.app;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class LoginPage {

    private boolean authenticated = false;

    // 🔐 CHANGE LOGIN CREDENTIALS HERE
    private static final String VALID_REG_ID = "2412160";
    private static final String VALID_PASSWORD = "MuhammadAyaan";

    public LoginPage(Stage ownerStage) {
        Stage stage = new Stage();
        stage.initOwner(ownerStage);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Login - Student Management System");

        // ===== UI Controls =====
        TextField tfRegId = new TextField();
        tfRegId.setPromptText("Registration ID");

        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Password");

        TextField tfVisiblePassword = new TextField();
        tfVisiblePassword.setPromptText("Password");
        tfVisiblePassword.setManaged(false);
        tfVisiblePassword.setVisible(false);

        // 👁 Eye toggle button
        ToggleButton btnEye = new ToggleButton("👁");
        btnEye.setFocusTraversable(false);

        btnEye.setOnAction(e -> {
            if (btnEye.isSelected()) {
                tfVisiblePassword.setText(pfPassword.getText());
                tfVisiblePassword.setVisible(true);
                tfVisiblePassword.setManaged(true);
                pfPassword.setVisible(false);
                pfPassword.setManaged(false);
            } else {
                pfPassword.setText(tfVisiblePassword.getText());
                pfPassword.setVisible(true);
                pfPassword.setManaged(true);
                tfVisiblePassword.setVisible(false);
                tfVisiblePassword.setManaged(false);
            }
        });

        HBox passwordBox = new HBox(5, pfPassword, tfVisiblePassword, btnEye);
        passwordBox.setAlignment(Pos.CENTER_LEFT);

        Button btnLogin = new Button("Login");
        Button btnCancel = new Button("Cancel");

        Label lblMsg = new Label();
        lblMsg.setStyle("-fx-text-fill: red;");

        // ===== Button Actions =====
        btnLogin.setOnAction(e -> {
            String regId = tfRegId.getText().trim();
            String password = btnEye.isSelected()
                    ? tfVisiblePassword.getText()
                    : pfPassword.getText();

            // 🔎 Validation
            if (regId.isEmpty() || password.isEmpty()) {
                lblMsg.setText("❌ Registration ID and Password are required.");
                return;
            }

            // 🔐 Authentication
            if (regId.equals(VALID_REG_ID) && password.equals(VALID_PASSWORD)) {
                authenticated = true;
                stage.close();
            } else {
                lblMsg.setText("❌ Authentication failed. Invalid credentials.");
            }
        });

        btnCancel.setOnAction(e -> stage.close());

        // ===== Layout =====
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Registration ID:"), 0, 0);
        grid.add(tfRegId, 1, 0);

        grid.add(new Label("Password:"), 0, 1);
        grid.add(passwordBox, 1, 1);

        HBox buttons = new HBox(10, btnLogin, btnCancel);
        grid.add(buttons, 1, 2);
        grid.add(lblMsg, 1, 3);

        Scene scene = new Scene(grid, 380, 220);
        stage.setScene(scene);
        stage.showAndWait();
    }

    public boolean show() {
        return authenticated;
    }
}
