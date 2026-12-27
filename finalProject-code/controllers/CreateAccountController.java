package finalProject.controllers;

import java.io.IOException;
import finalProject.f1;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

public class CreateAccountController {
	static boolean yes=false;

	@FXML
	TextField _Name;
	@FXML
	PasswordField _Password;
	@FXML
	PasswordField _RePassword;
	@FXML
	Label _SameName;
	@FXML
	Label _WrongPassword;
	@FXML
	Label _NoName;
	@FXML
	Label _NoPassword;
	public static Scene newScene;
	public void onRegister() throws IOException {
		String name = _Name.getText();
		String password = _Password.getText();
		_NoName.setVisible(name.isBlank());
		_NoPassword.setVisible(password.isEmpty() || _RePassword.getText().isEmpty());
		_WrongPassword.setVisible(!password.equals(_RePassword.getText()));
		_SameName.setVisible(false);
		if (_NoName.isVisible() || _NoPassword.isVisible() || _WrongPassword.isVisible()) return;
		if (!LocalAccounts.register(name, password)) {
			_SameName.setVisible(true);
			return;
		}
		_Password.clear();
		_RePassword.clear();
		MainController.account = name;
		yes = true;
		FXMLLoader loader = new FXMLLoader(getClass().getResource("../views/main.fxml"));
		Parent main = loader.load();
		newScene = new Scene(main);
		MainController mainCtrl = loader.getController();
		newScene.setOnKeyPressed(mainCtrl.onKeyPressed);
		f1.primaryStage.setScene(newScene);
	}
	public void onReturn() {
		_Name.clear();
		_Password.clear();
		_RePassword.clear();
		_SameName.setVisible(false);
		_WrongPassword.setVisible(false);
		_NoPassword.setVisible(false);
		_NoName.setVisible(false);
		f1.primaryStage.setScene(f1.primaryScene); //change scene
	}
	public EventHandler<KeyEvent> onKeyPressed = (e)->{ //get input from keyboard
		if (e.getCode() == KeyCode.ENTER)
			try {
				onRegister();
			} catch (IOException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
	}; //lambda~
}
