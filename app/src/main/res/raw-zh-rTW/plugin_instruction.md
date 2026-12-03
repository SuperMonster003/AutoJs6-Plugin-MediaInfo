MediaInfo 外掛為 AutoJs6 讀取影片, 音訊與圖片檔案的技術資訊, 例如容器格式, 編碼, 時長, 解析度, 位元率與聲道. 指令碼透過 `mediainfo` 模組取得這些資訊, AutoJs6 檔案管理員中的媒體資訊對話方塊也由本外掛提供完整報告. 解析能力來自開放原始碼函式庫 MediaInfoLib.

### 開始使用

1. 確認 AutoJs6 外掛中心裡本外掛已啟用.
2. 在 AutoJs6 的檔案管理員中輕觸一個影片或音訊檔案, 在彈出的對話方塊中輕觸 "MediaInfo", 即可查看完整報告.
3. 在指令碼中呼叫 `mediainfo("檔案路徑")` 讀取同樣的資訊, 範例見下文.

### 在指令碼中使用

Rhino 指令碼中, `mediainfo(path)` 同步回傳解析後的物件. 串流類型 (`general`, `video`, `audio` 等) 可以作為屬性讀取已解析的欄位, 也可以作為函式查詢 MediaInfo 的原生參數:

```js
let info = mediainfo("./sample.mp4");
console.log(info.general.format);
console.log(info.video.width);
console.log(info.audio("BitRate"));
console.log(mediainfo.get("./sample.mp4", "audio", "SamplingRate"));
```

Node.js 指令碼中透過 `require("mediainfo")` 載入, 方法均回傳 Promise:

```js
"nodejs";
const mediainfo = require("mediainfo");

(async () => {
  const snapshot = await mediainfo.read("sample.mp4");
  console.log(snapshot.sections.general[0].format);
  console.log(await mediainfo.get("sample.mp4", "general", "Duration"));
})();
```

- `mediainfo.get(path, streamKind, parameter)` 回傳單一參數的原始文字, `streamKind` 可為 `general`, `video`, `audio`, `text` 等; 不存在的串流或參數回傳空字串.
- 傳入檔案路徑而不是 content URI, 相對路徑依指令碼的工作目錄解析; 檔案需位於 AutoJs6 有權讀取的位置.
- Bun 中透過 `host.mediainfo` 使用, 需先在 Bun Runtime 外掛的設定頁開啟 `mediainfo.control`.

### 執行需求

- Android 7.0 或更高版本, AutoJs6 6.8.0 或更高版本.
- 讀取的檔案由 AutoJs6 開啟, 因此 AutoJs6 需要儲存空間權限; 外掛本身不需要額外權限.

### 常見問題

**媒體資訊對話方塊中 "MediaInfo" 按鈕無法使用的原因**

本外掛未啟用或無法解析該檔案時, 該按鈕無法使用, 對話方塊只顯示基本資訊. 在外掛中心啟用本外掛後重新開啟對話方塊即可.

**呼叫 `mediainfo` 時拋出例外的原因**

AutoJs6 找不到可用的 MediaInfo 外掛時呼叫會拋出例外, 通常是本外掛在外掛中心被關閉, 或版本與 AutoJs6 不相容. 檔案不存在時同樣會拋出例外.

完整的方法與欄位說明見 [AutoJs6 文件 > 媒體資訊](https://supermonster003.github.io/AutoJs6-Documentation/#/mediainfo), 其他資訊見 [專案主頁](https://github.com/SuperMonster003/AutoJs6-Plugin-MediaInfo).
