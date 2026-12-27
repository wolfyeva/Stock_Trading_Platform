柴柴的股票模擬系統

這是本機教學用的模擬程式。請用虛構的名稱和專用測試密碼，勿使用真實金融帳號或重複使用其他服務的密碼。

將 finalProject-code 的內容放在 Java 專案的 src/finalProject 目錄，保留 controllers、views 和 data 的目錄結構。設定 JavaFX 後，從專案根目錄啟動 finalProject.f1。

首次使用請在登入頁選擇建立帳號。每個新帳號有 1000 單位的模擬餘額，登出時儲存餘額。
登入驗證資料和餘額只存放於目前使用者家目錄下的 .stock-trading-demo。程式不會讀取或匯入舊版的明文帳號檔。
請勿提交本機帳號、餘額或測試密碼。

Java版本 : JavaSE-11
所用套件 ： SceneBuilder, JavaFX, FileI/O, CSS
操作方法:
1.) 登入or創建帳號
2.) 開始交易, 更換股票數據, 選擇手動/自動更新, 是否顯示指標, 圖表放大縮小
3.) 登出

匯入的數據檔案為 Excel .csv 格式
每"欄"內容依序為
1.收盤價
2.成交量
3.十日平均線
4.三十日平均線
5.RSI五日
6.RSI十日
7.MACD
8.指標線
