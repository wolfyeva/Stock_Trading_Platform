# Stock Trading Platform

[![Build and test](https://github.com/wolfyeva/Stock_Trading_Platform/actions/workflows/build.yml/badge.svg)](https://github.com/wolfyeva/Stock_Trading_Platform/actions/workflows/build.yml) · [繁體中文](docs/README.zh-TW.md) · [Run the demo](#run-the-demo) · [CSV format](#csv-format) · [Tests](#tests)

Replay historical prices from a CSV file, place simulated orders and see how a position changes as the next closing price arrives. This JavaFX desktop app started as a first-year computer science project. All trades stay on your machine.

![Replay dashboard after buying one share at 25.73 and advancing to a close of 25.62. The cash balance is 974.27 and the open loss is 0.11.](docs/images/replay.png)

The dashboard shows the closing price, 10- and 30-period moving averages, volume in millions and two RSI series. The zoom slider changes the visible history. Orders always use the latest visible close.

## Run the demo

Use a **64-bit JDK 17** and a desktop session. Check your Java version with `java -version`. The Maven Wrapper downloads Maven and JavaFX on the first build.

### From a build artifact

Open [Build and test](https://github.com/wolfyeva/Stock_Trading_Platform/actions/workflows/build.yml), select a successful run, and download the artifact for your OS and architecture. Extract the full ZIP and keep `lib/` beside the JAR. In the extracted folder, run

```sh
java -jar stock-trading-platform.jar
```

### From source

```sh
git clone https://github.com/wolfyeva/Stock_Trading_Platform.git
cd Stock_Trading_Platform
```

**Windows PowerShell**

```powershell
.\mvnw.cmd clean verify
java -jar target/stock-trading-platform.jar
```

**Linux**

```sh
./mvnw clean verify
java -jar target/stock-trading-platform.jar
```

If JavaFX prints a warning about loading classes from an unnamed module, it is reporting the classpath layout of this JAR. Keep the matching platform libraries in `lib/`.

### Reproduce the screenshot

1. Click **Create Account** and register with a fictional name and a demo-only password. New profiles start with **1,000.00** in simulated cash.
2. The included [0056.csv](src/main/resources/finalProject/data/0056.csv) opens at row 100. Click **Buy** once at 25.73. Cash drops to 974.27.
3. Click **Next**. Row 101 closes at 25.62, giving an open loss of 0.11. Move **Chart window** to show rows 42–101.
4. Click **Sell** once to close the position. Cash is now 999.89. Open **Settings** and click **Log Out** to save it.

| Local login | Replay settings |
| --- | --- |
| ![Log in or create a local demo profile](docs/images/login.png) | ![Choose CSV, manual or automatic advance, and RSI visibility](docs/images/settings.png) |

### Controls and limits

| Control | Behavior |
| --- | --- |
| **Buy** / **Sell** | Trade one share at the current close. Negative cash and short positions are allowed. |
| **Next** or **N** | Advance one row. Playback stops at the end of the file. |
| **Settings** or **S** | Pause playback and choose a CSV, advance mode and RSI visibility. |
| **Auto** → **Return** → **Start** | Advance every 0.5 seconds. Click **Stop** to pause. |
| **Return** or **R** | Apply settings. A different CSV restarts the cursor while retaining cash and holdings. |
| **Log Out** or **E** in Settings | Save the cash balance. Positions and replay progress are session-only. |

This classroom simulation uses historical rows and has no brokerage connection, fees or margin checks. **Cost** is the signed cost of the open position. **Open P/L** uses its average entry price. Close open positions before logging out if you want the saved cash balance to reflect them.

Local profiles live in `~/.stock-trading-demo/` (Windows `%USERPROFILE%\.stock-trading-demo\`). Use disposable demo credentials. The app stores salted password hashes and balances outside the checkout and does not import the old plaintext account files.

## CSV format

Choose **Settings → Choose CSV → Return**. Use UTF-8 and the eight column names below in this order. Names are case-insensitive and allow surrounding spaces. The samples use `指標線` for `Signal` and include a UTF-8 BOM. Empty lines are ignored.

```csv
Close,Volume,average10,average30,RSI5,RSI10,MACD1216,Signal
26.040001,3440000,26.04,26.04,0,0,0,0
25.75,3806000,25.9,25.9,0,0,0,0
```

Use a positive closing price, a nonnegative integer volume and finite numbers for the remaining fields. Indicators are read from the file. The final two columns are accepted for compatibility and are not plotted. A file shorter than 100 rows opens at its final row.

## Tests

```sh
./mvnw test
./mvnw -Pui clean verify
```

On Windows use `.\mvnw.cmd` in place of `./mvnw`. On a headless Linux runner use `xvfb-run -a ./mvnw -Pui clean verify` with GTK 3 and Xvfb available.

The unit tests cover local accounts, CSV validation, playback boundaries and simulated trades. The [desktop test](src/test/java/finalProject/controllers/DesktopFlowIT.java) loads the packaged FXML and sample data, registers a temporary profile, trades, changes playback mode, logs out and signs back in. It writes scene captures to `target/screenshots/`. The [workflow](.github/workflows/build.yml) runs both suites on Windows and Linux, then uploads the runnable JAR with its platform-specific libraries.

## Project layout

| Path | Contents |
| --- | --- |
| [src/main/java/finalProject/](src/main/java/finalProject/) | Application entry points, controllers, market data and trading logic |
| [src/main/resources/finalProject/](src/main/resources/finalProject/) | FXML views, styles, icons and two sample price histories |
| [src/test/java/](src/test/java/) | Unit and JavaFX integration tests |
| [docs/](docs/) | Traditional Chinese guide and screenshots |
| [pom.xml](pom.xml) | Java 17 build, JUnit, JavaFX and distribution packaging |
