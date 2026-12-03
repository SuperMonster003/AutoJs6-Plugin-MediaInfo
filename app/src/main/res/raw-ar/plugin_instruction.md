يقرأ مكون MediaInfo الإضافي لـ AutoJs6 المعلومات التقنية لملفات الفيديو والصوت والصور, مثل تنسيق الحاوية والترميز والمدة والدقة ومعدل البت والقنوات. تحصل السكربتات على هذه المعلومات عبر الوحدة `mediainfo`, ويوفر المكون أيضا التقرير الكامل في مربع حوار معلومات الوسائط في مدير ملفات AutoJs6. وتأتي قدرة التحليل من المكتبة مفتوحة المصدر MediaInfoLib.

### البدء

1. تأكد من تفعيل هذا المكون في مركز الإضافات في AutoJs6.
2. انقر على ملف فيديو أو صوت في مدير ملفات AutoJs6, ثم انقر على "MediaInfo" في مربع الحوار لعرض التقرير الكامل.
3. استدع `mediainfo("مسار الملف")` في سكربت لقراءة المعلومات نفسها. توجد أمثلة أدناه.

### الاستخدام في السكربتات

في سكربتات Rhino تعيد `mediainfo(path)` الكائن المحلل بشكل متزامن. وتعمل أنواع التدفقات (`general` و `video` و `audio` وغيرها) خصائص لقراءة الحقول المحللة ودوال للاستعلام عن معلمات MediaInfo الأصلية:

```js
let info = mediainfo("./sample.mp4");
console.log(info.general.format);
console.log(info.video.width);
console.log(info.audio("BitRate"));
console.log(mediainfo.get("./sample.mp4", "audio", "SamplingRate"));
```

في سكربتات Node.js حمّل الوحدة عبر `require("mediainfo")`, وكل الدوال تعيد Promise:

```js
"nodejs";
const mediainfo = require("mediainfo");

(async () => {
  const snapshot = await mediainfo.read("sample.mp4");
  console.log(snapshot.sections.general[0].format);
  console.log(await mediainfo.get("sample.mp4", "general", "Duration"));
})();
```

- تعيد `mediainfo.get(path, streamKind, parameter)` النص الخام لمعلمة واحدة, ويمكن أن يكون `streamKind` هو `general` أو `video` أو `audio` أو `text` وغيرها; ويعاد نص فارغ للتدفق أو المعلمة غير الموجودة.
- مرر مسار ملف لا عنوان content URI, وتحل المسارات النسبية انطلاقا من دليل عمل السكربت; ويجب أن يكون الملف في موضع يسمح لـ AutoJs6 بقراءته.
- في Bun استخدم `host.mediainfo` بعد تفعيل `mediainfo.control` في صفحة إعدادات مكون Bun Runtime.

### المتطلبات

- Android 7.0 أو أحدث, و AutoJs6 6.8.0 أو أحدث.
- يفتح AutoJs6 الملفات المقروءة, لذا يحتاج AutoJs6 إلى إذن التخزين, ولا يحتاج المكون نفسه إلى أذونات إضافية.

### الأسئلة الشائعة

**سبب عدم توفر الزر "MediaInfo" في مربع حوار معلومات الوسائط**

عندما يكون هذا المكون غير مفعل أو يتعذر عليه تحليل الملف يصبح الزر غير متاح, ولا يعرض مربع الحوار إلا المعلومات الأساسية. فعّل هذا المكون في مركز الإضافات ثم افتح مربع الحوار من جديد.

**سبب رمي استثناء عند استدعاء `mediainfo`**

يرمي الاستدعاء استثناء عندما لا يجد AutoJs6 مكون MediaInfo صالحا للاستخدام, وغالبا يكون هذا المكون معطلا في مركز الإضافات أو يكون إصداره غير متوافق مع AutoJs6. ويرمي استثناء أيضا عندما لا يكون الملف موجودا.

راجع [وثائق AutoJs6 > MediaInfo](https://supermonster003.github.io/AutoJs6-Documentation/#/mediainfo) لجميع الدوال والحقول, و [صفحة المشروع](https://github.com/SuperMonster003/AutoJs6-Plugin-MediaInfo) لمعلومات أخرى.
