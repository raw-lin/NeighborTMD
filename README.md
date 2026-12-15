# NeighborTMD

NeighborTMD 是一個 Android 即時重低音監聽與回放應用程式。

手機麥克風貼近或朝向天花板接收樓板震動產生的低頻聲音；偵測到重低音後，程式將訊號或內建測試音效透過已連線的藍牙重低音喇叭播放。喇叭安裝在天花板上、揚聲器朝向天花板，用於在樓上重踩地板時，將重低音即時回放到樓板。

> 僅在可安全接受聲學回饋、震動回饋和連續播放的環境使用。麥克風、喇叭與樓板之間若形成回饋迴路，應先降低音量並進行隔離測試。

## 運作流程

1. 使用手機麥克風擷取音訊。
2. 使用取樣、FFT 及頻帶分析偵測低頻聲音。
3. 套用增益、頻帶門檻、幅度係數和時間計數條件判定是否觸發。
4. 將即時麥克風訊號或內建 `tmd.ogg` 測試音效送至藍牙 A2DP 重低音喇叭。
5. 輸出持續受到音量、排程、濾波及觸發設定控制。

主監聽與回放邏輯位於 `MonitorThread`；FFT 頻譜分析位於 `AudioFilter`；`AudioRecord` 與 `AudioTrack` 的建立位於 `AudioUtil`。

## 現有功能

- 啟停麥克風監聽
- 使用 FFT 分析低頻頻帶
- 可調整輸入增益、幅度係數和音量係數
- 可啟用低頻頻帶濾波
- 可強制觸發或依偵測結果觸發播放
- 可設定每日收音排程
- 可設定持續觸發模式
- 優先將播放路由至已連線的藍牙 A2DP 裝置
- 播放內建 `tmd.ogg`，若外部檔案存在則優先使用
- 記錄監聽與音訊事件

## 安裝建議

1. 將手機固定在天花板附近，麥克風朝向樓板。
2. 將藍牙重低音喇叭安裝在天花板上，揚聲器朝向天花板。
3. 在 Android 系統中配對藍牙喇叭並確認已啟用 A2DP 音訊。
4. 開啟手機音樂或媒體音量。
5. 啟動程式並允許錄音權限。
6. 開啟監聽，從低音量開始調整增益與門檻。
7. 在樓上重踩地板進行測試，確認觸發與播放方向。

由於裝置延遲、藍牙編解碼、喇叭緩衝及樓板回傳時間會影響結果，目前只能說明為低延遲即時處理，不保證零延遲或固定毫秒延遲。

## 使用介面

主畫面提供：

- `Toggle Monitor`：開啟或停止麥克風監聽
- `Fight Back Force`：強制播放一次
- `Volume`：調整輸出音量係數
- `Gain`：調整麥克風輸入增益
- `Mag. Factor`：調整頻譜幅度係數
- `Vol. Factor`：調整處理後音訊的輸出係數
- `Fired All The Time`：持續觸發模式
- `收音排程`：啟用收音時間排程
- `Filter Lower Bin`：啟用低頻頻帶濾波
- `Fight Back On`：啟用偵測後播放

建議先只啟用低頻濾波、增益和觸發，再逐步提高音量，避免聲學回饋失控。

## 開發環境

- Android Studio
- JDK 17
- Android Gradle Plugin 9.5.3
- Android compile SDK / target SDK 36
- 最低支援 Android API 25
- Gradle Wrapper

專案套件名稱：

```text
tw.rawly.neighbortmd
```

主要相依套件：

- AndroidX AppCompat
- Material Components
- ConstraintLayout
- Lifecycle LiveData/ViewModel
- Apache Commons Math、Collections、Lang
- SQLite JDBC（本地 JAR）

## 建置與執行

確認已安裝 JDK 17、Android SDK Platform 36 和相對應 build tools。

Windows：

```bat
gradlew.bat assembleDebug
```

安裝到已連線的 Android 裝置：

```bat
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

啟動程式：

```bat
adb shell am start -n tw.rawly.neighbortmd/.MainActivity
```

建置 release APK：

```bat
gradlew.bat assembleRelease
```

產物位置：

```text
app/build/outputs/apk/debug/app-debug.apk
app/build/outputs/apk/release/
```

## 權限

程式需要：

- `RECORD_AUDIO`：使用麥克風
- `MODIFY_AUDIO_SETTINGS`：調整與路由音訊
- `BLUETOOTH` / `BLUETOOTH_ADMIN`：偵測藍牙音訊裝置
- `WAKE_LOCK`：維持監聽工作
- 外部儲存讀寫權限：讀取外部音效及相關資料

首次執行時需在 Android 權限提示中允許麥克風存取。

## 音訊設定

預設麥克風來源為 `MediaRecorder.AudioSource.MIC`。程式也嘗試啟用設備可用的回聲消除與雜訊抑制。

內建輸出資源：

```text
app/src/main/res/raw/tmd.ogg
```

程式會優先尋找應用程式外部檔案目錄中的 `tmd.ogg`；若不存在，則播放內建資源。

## Bluetooth 輸出

偵測到觸發訊號後，程式會尋找類型為 `TYPE_BLUETOOTH_A2DP` 的已連線裝置，並嘗試將播放音訊路由至該裝置。

- 若沒有連線的 A2DP 裝置，播放不會送出至藍牙喇叭。
- 螢幕中的藍牙狀態、配對狀態和媒體音量應先確認正常。
- 建議使用支援低延遲模式的藍牙傳輸與喇叭。

## 安全與測試建議

- 初次測試時將輸出音量設為最低。
- 確認麥克風與喇叭沒有直接形成過強聲學回饋。
- 先使用短暫重踩測試，再調整增益和門檻。
- 避免將喇叭音量長時間設於最大。
- 若出現持續尖銳、回音或無限重複觸發，立即停止監聽並拉開麥克風或喇叭距離。

## 專案結構

```text
app/src/main/java/tw/rawly/
├── dsp/                 # FFT、濾波、取樣與音訊工具
├── neighbortmd/         # Android UI、服務、資料庫與監聽執行緒
└── util/                # 通用工具

app/src/main/res/
├── layout/              # 主畫面與控制介面
├── raw/tmd.ogg          # 預設回放音效
└── values/              # 字串、主題與色彩
```

## License

版權聲明與授權條款尚未於專案中明確指定。
