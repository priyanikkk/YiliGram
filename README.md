# YiliGram

YiliGram is an **unofficial** Telegram client for Android, based on the official
[Telegram for Android](https://github.com/DrKLO/Telegram) source code. It uses the
[Telegram API](https://core.telegram.org/api) but is not affiliated with or endorsed by Telegram.

Goals:

- **Material 3 Expressive** design: dynamic color, expressive shapes, spring motion.
- **Deep customization**: colors, shapes, fonts, density, motion, navigation and more, in one place.
- **Plugins**: a Python plugin engine compatible with exteraGram plugins.

## Download

The latest APK for phones (arm64-v8a, armeabi-v7a) is on the
[Releases page](https://github.com/priyanikkk/YiliGram/releases/latest).
Installed builds offer new versions themselves (Settings → YiliGram appearance → Updates).

> Status: test builds. Material 3 Expressive themes and controls, customization (presets, fonts,
> interface scale, icon packs, menus, tabs), typing animation, YiliGram badges and exteraGram-compatible
> Python plugins with Java hooks work.

## Building

### Requirements

| Tool | Version |
|---|---|
| JDK | 21 |
| Android SDK | platform 36, build-tools 36.0.0 |
| Android NDK | 27.2.12479018, and 30.0.16248370 for the `yili-hook` module |
| CMake | 3.22.1, and 3.31.6 for `yili-hook` (both from the SDK manager) |

The native part (MTProto, media codecs, VoIP) is compiled from source, so a full build
takes 30–60 minutes the first time and needs ~15 GB of disk space.

### Steps

1. Clone with submodules (some of LSPlant's nested submodules use SSH URLs; the `-c` option
   fetches them over HTTPS):
   ```bash
   git -c url."https://github.com/".insteadOf=git@github.com: \
       clone --recursive --shallow-submodules https://github.com/yiligram/YiliGram.git
   ```
   For an existing clone:
   `git -c url."https://github.com/".insteadOf=git@github.com: submodule update --init --recursive --depth 1`.
2. Get your own `api_id` and `api_hash` at <https://my.telegram.org> (API development tools).
3. Copy `local.properties.example` to `local.properties` and fill in `sdk.dir`,
   `yili.apiId` and `yili.apiHash`. Environment variables `YILI_API_ID` / `YILI_API_HASH`
   work too. **Never commit these values.**
4. Build a debug APK:
   ```bash
   ./gradlew :TMessagesProj_App:assembleAfatDebug
   ```
   To speed up local builds, compile native code for one ABI only:
   `./gradlew -PyiliAbis=arm64-v8a :TMessagesProj_App:assembleAfatDebug`.
   The APK is written to `TMessagesProj_App/build/outputs/apk/afat/debug/`.

### Release signing

Debug builds are signed with the standard Android debug key. For release builds, create a
keystore and describe it in `keystore.properties` (see `keystore.properties.example`; the
file and `*.jks` are git-ignored), then run:

```bash
./gradlew :TMessagesProj_App:assembleAfatRelease
```

Without `keystore.properties` (or the `YILI_KEYSTORE_*` environment variables) the
release APK is left unsigned.

### Continuous integration

`.github/workflows/build.yml` builds a debug APK on every push and pull request, and a
signed release APK for `v*` tags (published as a GitHub release). It needs these
repository secrets: `YILI_API_ID`, `YILI_API_HASH`, `YILI_KEYSTORE_BASE64`,
`YILI_KEYSTORE_PASSWORD`, `YILI_KEY_ALIAS`, `YILI_KEY_PASSWORD`.

### Branding assets

Launcher, monochrome (themed), notification and splash icons are generated from
`branding/logo.png`, and the wordmark from `branding/fonts/GoogleSansFlex.ttf`:

```bash
python3 -m venv .venv && .venv/bin/pip install -r tools/branding/requirements.txt
.venv/bin/python tools/branding/gen_icons.py
.venv/bin/python tools/branding/gen_wordmark.py
```

## Plugins

YiliGram runs exteraGram-compatible Python plugins (`.plugin` / `.py`, Python 3.11 via
Chaquopy): **Settings → Plugins → Install from file**, tap a `.plugin` file in a chat, or
add a Git repository with an `extera-plugins.json` index in **Plugins → Plugin catalog**
(files are checked against the index's size and SHA-256 before installing).
Implemented: metadata, lifecycle, request / response / update / outgoing-message hooks,
**Xposed-style Java method hooks** (`hook_method`, `hook_all_methods`, `hook_all_constructors`,
`MethodHook`, `MethodReplacement`; [LSPlant](https://github.com/LSPosed/LSPlant) underneath),
class proxies (`extera_utils.classes`: Java subclasses implemented in Python, generated with
DexMaker), menu items, plugin settings, `client_utils`, `android_utils`, `hook_utils`, `file_utils`, `log_utils`,
`intents`, `ui.settings`, `ui.alert`, `ui.bulletin`, `extera_utils.text_formatting`, the pip
installer for pure-Python `__requirements__`, the dev server (developer mode, with VS Code
debugging through debugpy) and safe mode.
Examples: [examples/plugins](examples/plugins). Static compatibility check of third-party
plugins: `python3.11 tools/plugin_compat.py path/to/*.plugin`.

Building needs a host Python 3.11 for Chaquopy: put `yili.buildPython=/path/to/python3.11`
into `local.properties` (or have `python3.11` on PATH). Engine tests:
`python3.11 -m unittest discover -s TMessagesProj_App/src/test/python`.

## Notifications

YiliGram does not use Firebase Cloud Messaging. Install a [UnifiedPush](https://unifiedpush.org)
distributor (ntfy, NextPush, Sunup, …) and pick it in **Settings → Push notifications**: the
endpoint is registered with Telegram as a Web Push subscription (token_type 10, keys and
RFC 8291 decryption by the UnifiedPush connector). Without a distributor, notifications arrive
through Telegram's background connection, like on devices without Google Play Services.

## License

YiliGram is free software: you can redistribute it and/or modify it under the terms of the
**GNU General Public License, version 3 or (at your option) any later version**
([LICENSE](LICENSE)).

Telegram for Android is licensed under the GNU GPL version 2 or later
([LICENSE.upstream-GPL-2.0](LICENSE.upstream-GPL-2.0)); YiliGram uses the "or later"
option. The source code of every YiliGram release must stay publicly available.
Third-party components and their licenses are listed in [NOTICE.md](NOTICE.md).

## Telegram API Terms of Service

YiliGram follows the [Telegram API Terms of Service](https://core.telegram.org/api/terms):
it uses its own `api_id`, does not use the name "Telegram" or the Telegram logo as its own
name or logo, and tells users that it is an unofficial client built on the Telegram API.
If you build and distribute your own version, you are responsible for complying with these
terms, starting with obtaining your own `api_id`.

жэээээээээээээээээээээээээээв больна ээээээээээээээээээээээээээээээээ нинада эжжжжжжжжжэээээээээээээээээ турист
