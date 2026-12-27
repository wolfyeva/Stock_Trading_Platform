package finalProject.controllers;

import finalProject.StockTradingApp;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class CreateAccountController {
    @FXML private TextField username;
    @FXML private PasswordField password;
    @FXML private PasswordField confirm;
    @FXML private Label error;

    @FXML private void onRegister() {
        String name = username.getText();
        if (name.isBlank() || password.getText().isEmpty()) {
            error.setText("Enter a demo name and password.");
            return;
        }
        if (!password.getText().equals(confirm.getText())) {
            error.setText("The passwords do not match.");
            return;
        }
        try {
            if (!LocalAccounts.register(name, password.getText())) {
                error.setText("This demo name is already in use.");
                return;
            }
            password.clear();
            confirm.clear();
            MainController.open(username.getScene(), name);
        } catch (IOException e) {
            error.setText("Could not open the local profile or sample data.");
        }
    }

    @FXML private void onReturn() throws IOException {
        username.getScene().setRoot(StockTradingApp.view("login").load());
    }
}
