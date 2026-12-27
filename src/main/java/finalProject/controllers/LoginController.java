package finalProject.controllers;

import finalProject.StockTradingApp;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {
    @FXML private TextField username;
    @FXML private PasswordField password;
    @FXML private Label error;

    @FXML private void onLogIn() {
        String name = username.getText();
        try {
            if (!LocalAccounts.matches(name, password.getText())) {
                error.setText("Check your demo name and password.");
                return;
            }
            MainController.open(username.getScene(), name);
        } catch (IOException e) {
            error.setText("Could not open the local profile or sample data.");
        } finally {
            password.clear();
        }
    }

    @FXML private void onCreateAccount() throws IOException {
        password.clear();
        username.getScene().setRoot(StockTradingApp.view("createAccount").load());
    }
}
