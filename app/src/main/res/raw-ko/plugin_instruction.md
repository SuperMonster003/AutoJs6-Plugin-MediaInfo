MediaInfo 플러그인은 AutoJs6 를 위해 동영상, 오디오, 이미지 파일의 기술 정보 (컨테이너 형식, 코덱, 재생 시간, 해상도, 비트레이트, 채널 등) 를 읽습니다. 스크립트는 `mediainfo` 모듈로 이 정보를 얻을 수 있으며, AutoJs6 파일 관리자의 미디어 정보 대화 상자에서도 이 플러그인이 전체 보고서를 제공합니다. 분석 기능은 오픈 소스 라이브러리 MediaInfoLib 에서 나옵니다.

### 시작하기

1. AutoJs6 플러그인 센터에서 이 플러그인이 활성화되어 있는지 확인합니다.
2. AutoJs6 파일 관리자에서 동영상 또는 오디오 파일을 탭한 뒤, 대화 상자에서 "MediaInfo" 를 탭하면 전체 보고서를 볼 수 있습니다.
3. 스크립트에서 `mediainfo("파일 경로")` 를 호출하면 같은 정보를 읽을 수 있습니다. 예제는 아래를 참고하세요.

### 스크립트에서 사용하기

Rhino 스크립트에서 `mediainfo(path)` 는 분석된 객체를 동기적으로 반환합니다. 스트림 종류 (`general`, `video`, `audio` 등) 는 분석된 필드를 읽는 속성으로도, MediaInfo 의 네이티브 매개변수를 조회하는 함수로도 쓸 수 있습니다:

```js
let info = mediainfo("./sample.mp4");
console.log(info.general.format);
console.log(info.video.width);
console.log(info.audio("BitRate"));
console.log(mediainfo.get("./sample.mp4", "audio", "SamplingRate"));
```

Node.js 스크립트에서는 `require("mediainfo")` 로 불러오며, 모든 메서드가 Promise 를 반환합니다:

```js
"nodejs";
const mediainfo = require("mediainfo");

(async () => {
  const snapshot = await mediainfo.read("sample.mp4");
  console.log(snapshot.sections.general[0].format);
  console.log(await mediainfo.get("sample.mp4", "general", "Duration"));
})();
```

- `mediainfo.get(path, streamKind, parameter)` 는 매개변수 하나의 원본 텍스트를 반환합니다. `streamKind` 에는 `general`, `video`, `audio`, `text` 등을 지정할 수 있으며, 없는 스트림이나 매개변수는 빈 문자열을 반환합니다.
- content URI 가 아닌 파일 경로를 전달하세요. 상대 경로는 스크립트의 작업 디렉터리를 기준으로 해석되며, 파일은 AutoJs6 가 읽을 수 있는 위치에 있어야 합니다.
- Bun 에서는 Bun Runtime 플러그인의 설정 페이지에서 `mediainfo.control` 을 켠 뒤 `host.mediainfo` 를 사용합니다.

### 요구 사항

- Android 7.0 이상, AutoJs6 6.8.0 이상.
- 읽는 파일은 AutoJs6 가 열기 때문에 AutoJs6 에 저장소 권한이 필요합니다. 플러그인 자체에는 추가 권한이 필요하지 않습니다.

### 자주 묻는 질문

**미디어 정보 대화 상자의 "MediaInfo" 버튼을 사용할 수 없는 이유**

이 플러그인이 활성화되지 않았거나 파일을 분석할 수 없으면 버튼을 사용할 수 없고 대화 상자에는 기본 정보만 표시됩니다. 플러그인 센터에서 이 플러그인을 활성화한 뒤 대화 상자를 다시 여세요.

**`mediainfo` 호출 시 예외가 발생하는 이유**

AutoJs6 가 사용할 수 있는 MediaInfo 플러그인을 찾지 못하면 호출 시 예외가 발생합니다. 대개 이 플러그인이 플러그인 센터에서 꺼져 있거나 버전이 AutoJs6 와 호환되지 않는 경우입니다. 파일이 없을 때도 예외가 발생합니다.

모든 메서드와 필드는 [AutoJs6 문서 > 미디어 정보](https://supermonster003.github.io/AutoJs6-Documentation/#/mediainfo) 를, 기타 정보는 [프로젝트 홈페이지](https://github.com/SuperMonster003/AutoJs6-Plugin-MediaInfo) 를 참고하세요.
