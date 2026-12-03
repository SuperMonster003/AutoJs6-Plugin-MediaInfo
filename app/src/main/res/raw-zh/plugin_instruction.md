MediaInfo 插件为 AutoJs6 读取视频, 音频与图片文件的技术信息, 例如容器格式, 编码, 时长, 分辨率, 码率与声道. 脚本通过 `mediainfo` 模块获取这些信息, AutoJs6 文件管理器中的媒体信息对话框也由本插件提供完整报告. 解析能力来自开源库 MediaInfoLib.

### 开始使用

1. 确认 AutoJs6 插件中心里本插件已启用.
2. 在 AutoJs6 的文件管理器中点按一个视频或音频文件, 在弹出的对话框中点按 "MediaInfo", 即可查看完整报告.
3. 在脚本中调用 `mediainfo("文件路径")` 读取同样的信息, 示例见下文.

### 在脚本中使用

Rhino 脚本中, `mediainfo(path)` 同步返回解析后的对象. 流类型 (`general`, `video`, `audio` 等) 可以作为属性读取已解析的字段, 也可以作为函数查询 MediaInfo 的原生参数:

```js
let info = mediainfo("./sample.mp4");
console.log(info.general.format);
console.log(info.video.width);
console.log(info.audio("BitRate"));
console.log(mediainfo.get("./sample.mp4", "audio", "SamplingRate"));
```

Node.js 脚本中通过 `require("mediainfo")` 加载, 方法均返回 Promise:

```js
"nodejs";
const mediainfo = require("mediainfo");

(async () => {
  const snapshot = await mediainfo.read("sample.mp4");
  console.log(snapshot.sections.general[0].format);
  console.log(await mediainfo.get("sample.mp4", "general", "Duration"));
})();
```

- `mediainfo.get(path, streamKind, parameter)` 返回单个参数的原始文本, `streamKind` 可为 `general`, `video`, `audio`, `text` 等; 不存在的流或参数返回空字符串.
- 传入文件路径而不是 content URI, 相对路径按脚本的工作目录解析; 文件需位于 AutoJs6 有权读取的位置.
- Bun 中通过 `host.mediainfo` 使用, 需先在 Bun Runtime 插件的设置页开启 `mediainfo.control`.

### 运行要求

- Android 7.0 或更高版本, AutoJs6 6.8.0 或更高版本.
- 读取的文件由 AutoJs6 打开, 因此 AutoJs6 需要存储权限; 插件本身不需要额外权限.

### 常见问题

**媒体信息对话框中 "MediaInfo" 按钮不可用的原因**

本插件未启用或无法解析该文件时, 该按钮不可用, 对话框只显示基本信息. 在插件中心启用本插件后重新打开对话框即可.

**调用 `mediainfo` 时抛出异常的原因**

AutoJs6 找不到可用的 MediaInfo 插件时调用会抛出异常, 通常是本插件在插件中心被关闭, 或版本与 AutoJs6 不兼容. 文件不存在时同样会抛出异常.

完整的方法与字段说明见 [AutoJs6 文档 > 媒体信息](https://supermonster003.github.io/AutoJs6-Documentation/#/mediainfo), 其他信息见 [项目主页](https://github.com/SuperMonster003/AutoJs6-Plugin-MediaInfo).
