package finalProject.controllers;

import finalProject.StockTradingApp;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.function.ToDoubleFunction;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import javafx.util.converter.NumberStringConverter;

public class MainController {
    @FXML private VBox dashboard, rsiPanel;
    @FXML private LineChart<Number, Number> prices, rsi;
    @FXML private BarChart<String, Number> volume;
    @FXML private NumberAxis priceX, rsiX;
    @FXML private Label balance, position, units, profit, percent, quote, status, step, filename, range, hover;
    @FXML private Button next, play;
    @FXML private Slider zoom;

    private final Timeline timer = new Timeline(new KeyFrame(Duration.millis(500), e -> advance()));
    private TradingSession session;
    private String account;
    private boolean automatic;

    static void open(Scene scene, String account) throws IOException {
        FXMLLoader loader = StockTradingApp.view("main");
        Parent view = loader.load();
        MainController controller = loader.getController();
        controller.account = account;
        controller.session = new TradingSession(MarketData.sample("0056.csv"), LocalAccounts.balance(account));
        controller.refresh();
        scene.setRoot(view);
    }

    @FXML private void initialize() {
        timer.setCycleCount(Animation.INDEFINITE);
        // The half-row margins align line points with the centers of volume bars.
        priceX.setTickLabelFormatter(new NumberStringConverter(Locale.ROOT, "0") {
            @Override public String toString(Number value) {
                return value.doubleValue() == value.intValue() ? super.toString(value) : "";
            }
        });
        rsiPanel.managedProperty().bind(rsiPanel.visibleProperty());
        play.managedProperty().bind(play.visibleProperty());
        next.managedProperty().bind(next.visibleProperty());
        zoom.valueProperty().addListener((observable, from, to) -> {
            if (from.intValue() != to.intValue()) refresh();
        });
        dashboard.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.N) {
                advance();
                event.consume();
            } else if (event.getCode() == KeyCode.S) {
                settings();
                event.consume();
            }
        });
        dashboard.sceneProperty().addListener((obs, before, after) -> {
            if (after == null) stop();
        });
    }

    private static String format(String pattern, Object... args) {
        return String.format(Locale.ROOT, pattern, args);
    }

    private static XYChart.Series<Number, Number> series(List<MarketData.Bar> bars, int first,
                                                        ToDoubleFunction<MarketData.Bar> field) {
        var series = new XYChart.Series<Number, Number>();
        for (int i = 0; i < bars.size(); i++) {
            series.getData().add(new XYChart.Data<>(first + i, field.applyAsDouble(bars.get(i))));
        }
        return series;
    }

    private void refresh() {
        var bars = session.window((int) zoom.getValue());
        int first = session.row() - bars.size() + 1;
        for (NumberAxis axis : List.of(priceX, rsiX)) {
            axis.setLowerBound(first - 0.5);
            axis.setUpperBound(session.row() + 0.5);
            axis.setTickUnit(Math.max(1, Math.ceil(bars.size() / 8.0)));
        }
        prices.getData().setAll(List.of(series(bars, first, MarketData.Bar::close),
            series(bars, first, MarketData.Bar::ma10), series(bars, first, MarketData.Bar::ma30)));
        rsi.getData().setAll(List.of(series(bars, first, MarketData.Bar::rsi5),
            series(bars, first, MarketData.Bar::rsi10)));
        var volumes = new XYChart.Series<String, Number>();
        for (int i = 0; i < bars.size(); i++) {
            volumes.getData().add(new XYChart.Data<>(Integer.toString(first + i),
                                                     bars.get(i).volume() / 1_000_000.0));
        }
        volume.getData().setAll(List.of(volumes));
        step.setText(format("Row %,d of %,d", session.row(), session.size()));
        range.setText(format("Rows %d – %d", first, session.row()));
        quote.setText(format("%.2f", session.price()));
        hover.setText("");
        next.setDisable(!session.hasNext());
        play.setDisable(!session.hasNext());
        updatePortfolio();
    }

    private void updatePortfolio() {
        balance.setText(format("%,.2f", session.cash()));
        units.setText(Integer.toString(session.shares()));
        position.setText(format("%,.2f", session.position()));
        profit.setText(format("%+,.2f", session.profit()));
        percent.setText(format("%+.2f%%", session.percent()));
        String color = session.profit() < 0 ? "#ff9487" : "#56dac3";
        profit.setStyle("-fx-text-fill: " + color);
        percent.setStyle("-fx-text-fill: " + color);
    }

    @FXML private void buy() {
        session.buy();
        status.setText(format("Bought 1 share at %.2f", session.price()));
        updatePortfolio();
    }

    @FXML private void sell() {
        session.sell();
        status.setText(format("Sold 1 share at %.2f", session.price()));
        updatePortfolio();
    }

    @FXML private void inspect(MouseEvent event) {
        double x = priceX.sceneToLocal(event.getSceneX(), event.getSceneY()).getX();
        int row = (int) Math.round(priceX.getValueForDisplay(x).doubleValue());
        var bars = session.window((int) zoom.getValue());
        int i = row - session.row() + bars.size() - 1;
        hover.setText(i < 0 || i >= bars.size() ? "" : format("Row %d    %.2f", row, bars.get(i).close()));
    }

    @FXML private void resetHover() { hover.setText(""); }

    @FXML private void advance() {
        if (session.advance()) refresh();
        if (!session.hasNext()) {
            stop();
            status.setText("End of data");
        }
    }

    @FXML private void togglePlay() {
        if (timer.getStatus() == Animation.Status.RUNNING) {
            stop();
        } else if (session.hasNext()) {
            play.setText("Stop");
            timer.play();
        }
    }

    private void stop() {
        timer.stop();
        play.setText("Start");
    }

    @FXML private void settings() {
        stop();
        try {
            FXMLLoader loader = StockTradingApp.view("setting");
            Parent root = loader.load();
            SettingController controller = loader.getController();
            controller.configure(this, filename.getText(), automatic, rsiPanel.isVisible());
            dashboard.getScene().setRoot(root);
        } catch (IOException e) {
            status.setText("Settings could not be opened.");
        }
    }

    void resume(Scene scene, boolean auto, boolean showRsi, String name, List<MarketData.Bar> bars) {
        automatic = auto;
        next.setVisible(!auto);
        play.setVisible(auto);
        rsiPanel.setVisible(showRsi);
        if (bars != null) {
            session.setBars(bars);
            filename.setText(name);
            status.setText("Loaded new data");
        }
        scene.setRoot(dashboard);
        refresh();
    }

    void logOut(Scene scene) throws IOException {
        stop();
        LocalAccounts.saveBalance(account, session.cash());
        scene.setRoot(StockTradingApp.view("login").load());
    }
}
