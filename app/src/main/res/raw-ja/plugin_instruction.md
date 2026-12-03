MediaInfo プラグインは, 動画, 音声, 画像ファイルの技術情報 (コンテナー形式, コーデック, 再生時間, 解像度, ビットレート, チャンネルなど) を AutoJs6 のために読み取ります. スクリプトは `mediainfo` モジュールでこれらの情報を取得でき, AutoJs6 のファイルマネージャーのメディア情報ダイアログでも本プラグインが完全なレポートを提供します. 解析にはオープンソースライブラリ MediaInfoLib を使用しています.

### はじめに

1. AutoJs6 のプラグインセンターで本プラグインが有効になっていることを確認します.
2. AutoJs6 のファイルマネージャーで動画または音声ファイルをタップし, 表示されたダイアログで "MediaInfo" をタップすると, 完全なレポートを確認できます.
3. スクリプトで `mediainfo("ファイルパス")` を呼び出すと, 同じ情報を読み取れます. 例は以下を参照してください.

### スクリプトでの使い方

Rhino スクリプトでは, `mediainfo(path)` が解析済みのオブジェクトを同期的に返します. ストリーム種別 (`general`, `video`, `audio` など) は, 解析済みフィールドを読むプロパティとしても, MediaInfo のネイティブパラメーターを問い合わせる関数としても使えます:

```js
let info = mediainfo("./sample.mp4");
console.log(info.general.format);
console.log(info.video.width);
console.log(info.audio("BitRate"));
console.log(mediainfo.get("./sample.mp4", "audio", "SamplingRate"));
```

Node.js スクリプトでは `require("mediainfo")` で読み込み, メソッドはすべて Promise を返します:

```js
"nodejs";
const mediainfo = require("mediainfo");

(async () => {
  const snapshot = await mediainfo.read("sample.mp4");
  console.log(snapshot.sections.general[0].format);
  console.log(await mediainfo.get("sample.mp4", "general", "Duration"));
})();
```

- `mediainfo.get(path, streamKind, parameter)` は 1 つのパラメーターの生のテキストを返します. `streamKind` には `general`, `video`, `audio`, `text` などを指定でき, 存在しないストリームやパラメーターでは空文字列を返します.
- content URI ではなくファイルパスを渡してください. 相対パスはスクリプトの作業ディレクトリを基準に解決され, ファイルは AutoJs6 が読み取りを許可された場所にある必要があります.
- Bun では, Bun Runtime プラグインの設定ページで `mediainfo.control` をオンにしてから `host.mediainfo` を使います.

### 動作要件

- Android 7.0 以降, AutoJs6 6.8.0 以降.
- 読み取るファイルは AutoJs6 が開くため, AutoJs6 にストレージの権限が必要です. プラグイン自体に追加の権限は不要です.

### よくある質問

**メディア情報ダイアログの "MediaInfo" ボタンが使用できない理由**

本プラグインが有効でないか, ファイルを解析できない場合, ボタンは使用できず, ダイアログには基本情報だけが表示されます. プラグインセンターで本プラグインを有効にしてから, ダイアログを開き直してください.

**`mediainfo` の呼び出しで例外が発生する理由**

AutoJs6 が使用可能な MediaInfo プラグインを見つけられないと, 呼び出しは例外を投げます. 多くの場合, 本プラグインがプラグインセンターでオフになっているか, バージョンが AutoJs6 と互換性がありません. ファイルが存在しない場合も例外が発生します.

すべてのメソッドとフィールドは [AutoJs6 ドキュメント > メディア情報](https://supermonster003.github.io/AutoJs6-Documentation/#/mediainfo) を, その他の情報は [プロジェクトホームページ](https://github.com/SuperMonster003/AutoJs6-Plugin-MediaInfo) を参照してください.
