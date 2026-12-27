package finalProject;

import java.io.IOException;
import java.util.Objects;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/** JavaFX entry point shared by the desktop launcher and the scene test. */
public class StockTradingApp extends Application {
    public static FXMLLoader view(String name) {
        return new FXMLLoader(Objects.requireNonNull(
            StockTradingApp.class.getResource("/finalProject/views/" + name + ".fxml"), name));
    }

    public static Scene createScene() throws IOException {
        Parent root = view("login").load();
        Scene scene = new Scene(root, 1040, 658);
        scene.getStylesheets().add(Objects.requireNonNull(
            StockTradingApp.class.getResource("/finalProject/views/chart.css")).toExternalForm());
        return scene;
    }

    @Override
    public void start(Stage stage) throws IOException {
        stage.setTitle("柴柴的股票模擬系統 · Stock Trading Platform");
        stage.getIcons().add(new Image(Objects.requireNonNull(
            StockTradingApp.class.getResourceAsStream("/finalProject/views/image/Shiba.gif"))));
        stage.setMinWidth(880);
        stage.setMinHeight(620);
        stage.setScene(createScene());
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
