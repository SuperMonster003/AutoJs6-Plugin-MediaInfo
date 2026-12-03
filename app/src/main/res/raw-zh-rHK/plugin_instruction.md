MediaInfo 插件為 AutoJs6 讀取影片, 音訊與圖片檔案的技術資訊, 例如容器格式, 編碼, 時長, 解像度, 位元率與聲道. 腳本透過 `mediainfo` 模組取得這些資訊, AutoJs6 檔案管理器中的媒體資訊對話框也由本插件提供完整報告. 解析能力來自開源庫 MediaInfoLib.

### 開始使用

1. 確認 AutoJs6 插件中心裏本插件已啟用.
2. 在 AutoJs6 的檔案管理器中點按一個影片或音訊檔案, 在彈出的對話框中點按 "MediaInfo", 即可查看完整報告.
3. 在腳本中調用 `mediainfo("檔案路徑")` 讀取同樣的資訊, 範例見下文.

### 在腳本中使用

Rhino 腳本中, `mediainfo(path)` 同步返回解析後的物件. 流類型 (`general`, `video`, `audio` 等) 可以作為屬性讀取已解析的欄位, 也可以作為函數查詢 MediaInfo 的原生參數:

```js
let info = mediainfo("./sample.mp4");
console.log(info.general.format);
console.log(info.video.width);
console.log(info.audio("BitRate"));
console.log(mediainfo.get("./sample.mp4", "audio", "SamplingRate"));
```

Node.js 腳本中透過 `require("mediainfo")` 載入, 方法均返回 Promise:

```js
"nodejs";
const mediainfo = require("mediainfo");

(async () => {
  const snapshot = await mediainfo.read("sample.mp4");
  console.log(snapshot.sections.general[0].format);
  console.log(await mediainfo.get("sample.mp4", "general", "Duration"));
})();
```

- `mediainfo.get(path, streamKind, parameter)` 返回單個參數的原始文字, `streamKind` 可為 `general`, `video`, `audio`, `text` 等; 不存在的流或參數返回空字串.
- 傳入檔案路徑而不是 content URI, 相對路徑按腳本的工作目錄解析; 檔案需位於 AutoJs6 有權讀取的位置.
- Bun 中透過 `host.mediainfo` 使用, 需先在 Bun Runtime 插件的設定頁開啟 `mediainfo.control`.

### 運行要求

- Android 7.0 或更高版本, AutoJs6 6.8.0 或更高版本.
- 讀取的檔案由 AutoJs6 開啟, 因此 AutoJs6 需要儲存權限; 插件本身不需要額外權限.

### 常見問題

**媒體資訊對話框中 "MediaInfo" 按鈕不可用的原因**

本插件未啟用或無法解析該檔案時, 該按鈕不可用, 對話框只顯示基本資訊. 在插件中心啟用本插件後重新開啟對話框即可.

**調用 `mediainfo` 時拋出異常的原因**

AutoJs6 找不到可用的 MediaInfo 插件時調用會拋出異常, 通常是本插件在插件中心被關閉, 或版本與 AutoJs6 不兼容. 檔案不存在時同樣會拋出異常.

完整的方法與欄位說明見 [AutoJs6 文檔 > 媒體資訊](https://supermonster003.github.io/AutoJs6-Documentation/#/mediainfo), 其他資訊見 [項目主頁](https://github.com/SuperMonster003/AutoJs6-Plugin-MediaInfo).
