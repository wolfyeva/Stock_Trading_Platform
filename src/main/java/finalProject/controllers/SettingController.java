package finalProject.controllers;

import java.io.File;
import java.io.IOException;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.FileChooser;

public class SettingController {
    @FXML private CheckBox showRsi;
    @FXML private RadioButton manual, auto;
    @FXML private Label dataName, error;
    private MainController dashboard;
    private List<MarketData.Bar> replacement;

    void configure(MainController dashboard, String name, boolean automatic, boolean show) {
        this.dashboard = dashboard;
        dataName.setText(name);
        (automatic ? auto : manual).setSelected(true);
        showRsi.setSelected(show);
    }

    @FXML private void onKeys(KeyEvent event) {
        if (event.getCode() == KeyCode.R) onReturn();
        if (event.getCode() == KeyCode.E) onLogOut();
    }

    @FXML private void onChooseFile() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv", "*.CSV"));
        File file = chooser.showOpenDialog(dataName.getScene().getWindow());
        if (file == null) return;
        try {
            replacement = MarketData.load(file.toPath());
            dataName.setText(file.getName());
            error.setText("");
        } catch (IOException e) {
            String message = e.getMessage();
            error.setText(message != null && message.startsWith("CSV line") ? message : "Cannot read this CSV.");
        }
    }

    @FXML private void onReturn() {
        dashboard.resume(dataName.getScene(), auto.isSelected(), showRsi.isSelected(),
                         dataName.getText(), replacement);
    }

    @FXML private void onLogOut() {
        try {
            dashboard.logOut(dataName.getScene());
        } catch (IOException e) {
            error.setText("Could not save the balance. Check local folder permissions.");
        }
    }
}
