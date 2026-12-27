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

public class LogginController {

	@FXML
	TextField _Name;
	@FXML
	PasswordField _Password;
	@FXML
	Label _NotExist;
	@FXML
	Label _WrongPassword;
	public static Scene mainScene;
	public void onLogIn() throws IOException {
		String name = _Name.getText();
		boolean exists = LocalAccounts.exists(name);
		_NotExist.setVisible(!exists);
		boolean valid = exists && LocalAccounts.matches(name, _Password.getText());
		_WrongPassword.setVisible(exists && !valid);
		_Password.clear();
		if (!valid) return;

		MainController.account = name;
		FXMLLoader loader = new FXMLLoader(getClass().getResource("../views/main.fxml"));
		Parent main = loader.load();
		mainScene = new Scene(main);
		MainController mainCtrl = loader.getController();
		mainScene.setOnKeyPressed(mainCtrl.onKeyPressed);
		f1.primaryStage.setScene(mainScene);
	}
	public void onCreateAccount () throws IOException {
		_Name.clear();
		_Password.clear();
		_NotExist.setVisible(false);
		_WrongPassword.setVisible(false);
		FXMLLoader loadder = new FXMLLoader(getClass().getResource("../views/createAccount.fxml")); //get fxml
	    Parent maze = loadder.load(); //load it
	    Scene mazeScene = new Scene(maze); //create a scene
	    CreateAccountController createCtrl = loadder.getController(); //for keyboard input
	    mazeScene.setOnKeyPressed(createCtrl.onKeyPressed); //for keyboard input
	    f1.primaryStage.setScene(mazeScene); //change scene
	}
	public EventHandler<KeyEvent> onKeyPressed = (e)->{ //get input from keyboard
		if (e.getCode() == KeyCode.ENTER)
			try {
				onLogIn ();
			} catch (IOException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
	}; //lambda~
}
