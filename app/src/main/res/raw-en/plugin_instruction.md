The MediaInfo plugin reads technical information from video, audio and image files for AutoJs6, such as the container format, codecs, duration, resolution, bit rate and channels. Scripts get it through the `mediainfo` module, and the plugin also provides the full report in the media info dialog of the AutoJs6 file manager. The parsing comes from the open-source library MediaInfoLib.

### Getting started

1. Make sure this plugin is enabled in the AutoJs6 Plugin Center.
2. Tap a video or audio file in the AutoJs6 file manager, then tap "MediaInfo" in the dialog to see the full report.
3. Call `mediainfo("file path")` in a script to read the same information. Examples follow below.

### Using it in scripts

In Rhino scripts, `mediainfo(path)` returns the parsed object synchronously. Stream kinds (`general`, `video`, `audio` and so on) work as properties that read the parsed fields and as functions that query native MediaInfo parameters:

```js
let info = mediainfo("./sample.mp4");
console.log(info.general.format);
console.log(info.video.width);
console.log(info.audio("BitRate"));
console.log(mediainfo.get("./sample.mp4", "audio", "SamplingRate"));
```

In Node.js scripts, load it with `require("mediainfo")`; all methods return a Promise:

```js
"nodejs";
const mediainfo = require("mediainfo");

(async () => {
  const snapshot = await mediainfo.read("sample.mp4");
  console.log(snapshot.sections.general[0].format);
  console.log(await mediainfo.get("sample.mp4", "general", "Duration"));
})();
```

- `mediainfo.get(path, streamKind, parameter)` returns the raw text of one parameter; `streamKind` can be `general`, `video`, `audio`, `text` and others. A missing stream or parameter returns an empty string.
- Pass a file path, not a content URI; relative paths are resolved against the working directory of the script. The file must be in a location AutoJs6 is allowed to read.
- In Bun, use `host.mediainfo` after turning on `mediainfo.control` in the settings page of the Bun Runtime plugin.

### Requirements

- Android 7.0 or later, AutoJs6 6.8.0 or later.
- AutoJs6 opens the files that are read, so AutoJs6 needs the storage permission; the plugin itself needs no extra permissions.

### FAQ

**Why the "MediaInfo" button in the media info dialog is unavailable**

When this plugin is not enabled or cannot parse the file, the button is unavailable and the dialog shows only basic information. Enable this plugin in the Plugin Center and open the dialog again.

**Why calls to `mediainfo` throw an exception**

A call throws when AutoJs6 cannot find a usable MediaInfo plugin, usually because this plugin is turned off in the Plugin Center or its version is not compatible with AutoJs6. A call also throws when the file does not exist.

See [AutoJs6 documentation > MediaInfo](https://supermonster003.github.io/AutoJs6-Documentation/#/mediainfo) for all methods and fields, and the [project homepage](https://github.com/SuperMonster003/AutoJs6-Plugin-MediaInfo) for other information.
