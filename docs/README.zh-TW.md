# 柴柴的股票模擬系統

[回到專案首頁](../README.md) · [自動建置與下載](https://github.com/wolfyeva/Stock_Trading_Platform/actions/workflows/build.yml) · [範例行情](../src/main/resources/finalProject/data/0056.csv)

這是大一計算機概論期末專案。用 JavaFX 播放 CSV 裡的歷史行情，在本機模擬買賣，觀察收盤價、成交量、均線、RSI 和持倉損益。

![在第 100 筆買進一股，前進到第 101 筆後的交易畫面](images/replay.png)

## 啟動

準備 64 位元 JDK 17，執行 `java -version` 確認版本。第一次從原始碼建置時需要網路，Maven Wrapper 會下載 Maven 和 JavaFX。

### 下載建置好的版本

到 [GitHub Actions](https://github.com/wolfyeva/Stock_Trading_Platform/actions/workflows/build.yml) 選擇成功的執行紀錄，在 Artifacts 下載與電腦作業系統相符的 ZIP。完整解壓縮，保留 JAR 旁邊的 `lib/` 目錄。從解壓縮目錄執行下列指令。

```shell
java -jar stock-trading-platform.jar
```

### 從原始碼執行

在 Windows PowerShell 執行以下指令。Linux 請將 `.\mvnw.cmd` 換成 `./mvnw`。

```powershell
git clone https://github.com/wolfyeva/Stock_Trading_Platform.git
cd Stock_Trading_Platform
.\mvnw.cmd clean verify
java -jar target/stock-trading-platform.jar
```

## 第一次操作

1. 按 **Create Account**，用虛構名稱和專用測試密碼註冊。初始模擬現金為 1,000.00。
2. 內建的 `0056.csv` 從第 100 筆開始。按 **Buy** 以 25.73 買進一股，餘額變為 974.27。
3. 按 **Next** 前進一筆，收盤價變成 25.62，未實現損益為 −0.11。調整 **Chart window** 可以改變顯示範圍，成交價不會跟著改變。
4. 按 **Sell** 平倉後，餘額為 999.89。到 **Settings → Log Out** 儲存現金餘額。

| 登入與註冊 | 播放設定 |
| --- | --- |
| ![本機登入與建立帳號](images/login.png) | ![行情檔案、自動播放與 RSI 選項](images/settings.png) |

- **N** 前進一筆，**S** 開啟設定。設定內按 **R** 套用並返回，按 **E** 登出。
- 選 **Auto → Return → Start** 可每 0.5 秒前進一筆。開啟設定時會暫停，到檔尾會停止。
- **Choose CSV** 可匯入 UTF-8 資料。請沿用[格式範例](../README.md#csv-format)的八個欄名與順序，依序為收盤價、成交量、10 期均線、30 期均線、RSI 5、RSI 10、MACD 與訊號線。欄名忽略大小寫和前後空白，最後一欄接受 `Signal` 或範例檔的 `指標線`。最後兩欄只讀取，未繪圖。
- 切換行情檔時會重設回放位置，保留當次現金和持倉。模擬器允許放空和負現金，不計手續費，也不會連線到券商。
- **登出只儲存現金餘額**。持倉與進度只保留在當次操作。若要把持倉變回現金，請先在模擬器內平倉。
- 帳號驗證資料與餘額存放在使用者家目錄的 `.stock-trading-demo/`。請勿使用真實金融帳密或重複使用其他服務的密碼。

## 測試與截圖

```powershell
.\mvnw.cmd test
.\mvnw.cmd -Pui clean verify
```

第二條指令會執行單元測試及 JavaFX 操作測試，從打包好的 JAR 載入畫面，使用隔離的臨時帳號，將登入、交易與設定畫面輸出到 `target/screenshots/`。
