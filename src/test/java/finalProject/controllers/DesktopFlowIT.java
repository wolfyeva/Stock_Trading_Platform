package finalProject.controllers;

import finalProject.StockTradingApp;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;

import static org.junit.jupiter.api.Assertions.*;

/** Run with the Maven ui profile on a desktop or under Xvfb. */
@ResourceLock(Resources.SYSTEM_PROPERTIES)
class DesktopFlowIT {
    private Scene scene;

    @Test
    void registerReplayTradeAndLogInAgain(@TempDir Path home) throws Exception {
        String previous = System.setProperty("stock.demo.home", home.toString());
        try {
            var flow = new FutureTask<Void>(() -> {
                exercise();
                return null;
            });
            Platform.startup(flow);
            flow.get(60, TimeUnit.SECONDS);
        } finally {
            Platform.exit();
            if (previous == null) System.clearProperty("stock.demo.home");
            else System.setProperty("stock.demo.home", previous);
        }
    }

    private void exercise() throws Exception {
        if (Boolean.getBoolean("stock.checkJar")) {
            assertEquals("jar", StockTradingApp.class.getResource("views/main.fxml").getProtocol());
        }
        scene = StockTradingApp.createScene();
        snapshot("login");
        click("create");
        click("register");
        assertFalse(label("error").isBlank());
        String password = UUID.randomUUID().toString();
        type("username", "demo");
        type("password", password);
        type("confirm", password);
        click("register");
        assertEquals("1,000.00", label("balance"));
        assertEquals("25.73", label("quote"));
        ((Slider) scene.lookup("#zoom")).setValue(60);
        assertEquals("25.73", label("quote"));
        click("buy");
        assertEquals("974.27", label("balance"));
        assertEquals("1", label("units"));
        click("next");
        assertEquals("25.62", label("quote"));
        assertEquals("-0.11", label("profit"));
        snapshot("replay");
        click("sell");
        assertEquals("0", label("units"));
        assertEquals("999.89", label("balance"));

        click("settings");
        ((RadioButton) scene.lookup("#auto")).fire();
        snapshot("settings");
        click("apply");
        assertFalse(scene.lookup("#next").isVisible());
        click("play");
        assertEquals("Stop", button("play").getText());
        click("settings");
        click("apply");
        assertEquals("Start", button("play").getText());
        click("settings");
        click("logout");
        type("username", "demo");
        type("password", password);
        click("login");
        assertEquals("999.89", label("balance"));
        assertEquals("0", label("units"));
        click("sell");
        assertEquals("-1", label("units"));
        assertEquals("+0.00", label("profit"));
        assertEquals("+0.00%", label("percent"));
    }

    private void snapshot(String name) throws IOException {
        var image = scene.snapshot(null);
        assertTrue(image.getWidth() >= 880 && image.getHeight() >= 600);
        Path output = Files.createDirectories(Path.of("target", "screenshots"));
        assertTrue(ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png",
                                 output.resolve(name + ".png").toFile()));
    }

    private String label(String id) {
        return ((Label) scene.lookup("#" + id)).getText();
    }

    private void type(String id, String text) {
        ((TextField) scene.lookup("#" + id)).setText(text);
    }

    private Button button(String id) {
        return (Button) scene.lookup("#" + id);
    }

    private void click(String id) {
        Button button = button(id);
        assertNotNull(button, id);
        assertTrue(button.isVisible() && !button.isDisabled(), id);
        button.fire();
    }
}
