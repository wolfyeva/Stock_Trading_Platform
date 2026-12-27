package finalProject.controllers;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Reads the simulator's eight-column, UTF-8 market data format. */
final class MarketData {
    private static final String[] HEADER = {
        "Close", "Volume", "average10", "average30", "RSI5", "RSI10", "MACD1216", "Signal"
    };

    record Bar(double close, long volume, double ma10, double ma30,
               double rsi5, double rsi10, double macd, double signal) {}

    private MarketData() {}

    static List<Bar> sample(String filename) throws IOException {
        if (!"0056.csv".equals(filename) && !"0056www.csv".equals(filename)) {
            throw new IOException("Unknown market data sample.");
        }
        InputStream stream = MarketData.class.getResourceAsStream("/finalProject/data/" + filename);
        if (stream == null) throw new IOException("Missing market data sample: " + filename);
        try (var reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            return read(reader);
        }
    }

    static List<Bar> load(Path file) throws IOException {
        try (var reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            return read(reader);
        }
    }

    private static List<Bar> read(BufferedReader reader) throws IOException {
        List<Bar> bars = new ArrayList<>();
        int line = 0;
        boolean header = false;
        String row;
        while ((row = reader.readLine()) != null) {
            line++;
            if (line == 1 && row.startsWith("\uFEFF")) row = row.substring(1);
            if (row.isBlank()) continue;
            String[] cells = row.split(",", -1);
            if (cells.length != HEADER.length) throw invalid(line, "expected eight columns");
            if (!header) {
                for (int i = 0; i < cells.length; i++) {
                    String name = cells[i].strip();
                    // The bundled price histories use a Chinese label for Signal.
                    if (i == HEADER.length - 1 && name.equals("指標線")) continue;
                    if (!HEADER[i].equalsIgnoreCase(name)) {
                        throw invalid(line, "expected " + HEADER[i] + " in column " + (i + 1));
                    }
                }
                header = true;
                continue;
            }
            try {
                double close = number(cells[0]);
                long volume = Long.parseLong(cells[1].strip());
                if (close <= 0) throw invalid(line, "close must be positive");
                if (volume < 0) throw invalid(line, "volume must be nonnegative");
                bars.add(new Bar(close, volume, number(cells[2]), number(cells[3]),
                        number(cells[4]), number(cells[5]), number(cells[6]), number(cells[7])));
            } catch (NumberFormatException e) {
                throw invalid(line, "expected finite numbers and an integer volume");
            }
        }
        if (bars.isEmpty()) throw invalid(line + 1, "no market data rows");
        return List.copyOf(bars);
    }

    private static double number(String cell) {
        double value = Double.parseDouble(cell.strip());
        if (!Double.isFinite(value)) throw new NumberFormatException();
        return value;
    }

    private static IOException invalid(int line, String reason) {
        return new IOException("CSV line " + line + ": " + reason);
    }
}
