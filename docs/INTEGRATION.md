# Host integration contract

| Field | Value |
| --- | --- |
| Saver ID | `prism-dial` |
| Repository | `jeremykenedy/prism-dial` |
| Package | `com.jeremykenedy.prismdial` |
| Dream | `com.jeremykenedy.prismdial/.PrismDreamService` |
| Settings | `com.jeremykenedy.prismdial/.SettingsActivity` |
| APK | `prism-dial.apk` |
| Checksum | `prism-dial.apk.sha256` |
| Preview | `res/drawable-nodpi/screensaver_preview.jpg` |
| Schema | `content://com.jeremykenedy.prismdial.settings/schema` |
| Values | `content://com.jeremykenedy.prismdial.settings/settings` |

Use [the 1.0.0 release](https://github.com/jeremykenedy/prism-dial/releases/tag/v1.0.0) and verify the APK against its checksum. The signing certificate SHA256 is `24c9d7b3fccced630c5014235a0ca2c9e97614e818b562cef1ed49eeb72e17f6`.

Query the provider for accepted values, then write one key at a time. Settings apply when the next preview or dream begins.

```sh
adb -s YOUR_TV_IP:5555 shell content query --uri content://com.jeremykenedy.prismdial.settings/schema
adb -s YOUR_TV_IP:5555 shell content update --uri content://com.jeremykenedy.prismdial.settings/settings --bind key:s:palette --bind value:s:ember
```

The provider exposes only visual preferences. Fire TV UI discovers the installed DreamService independently of its download catalog. For a new catalog pin, check the exact release size and digest, regenerate the preview from the reviewed scene, and verify selection, preview and Back on TV. The Toolkit registry uses the same ID, component and APK name.

The preview activity is `com.jeremykenedy.prismdial/.PreviewActivity`. API 23 is the minimum. The Apache-2.0 release APK has 62373 bytes. Its SHA-256 digest is `24c7231a5bd132f46c2fe1bfc27ce4394569c25c1b4944ff4eee070190a83db1`.
