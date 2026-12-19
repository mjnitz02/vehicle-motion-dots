# Vehicle Motion Dots

Dots at the edges of the screen that move with the vehicle you're in, to help with
motion sickness. It's the idea behind Vehicle Motion Cues on the iPhone, for Android.

**Status: first working version.** The dots show up and move, but they haven't been
tuned on a real ride yet.

It's built for the AYN Thor (Android 13) and only tested there. There's one
switch, a Quick Settings tile, and no settings. Open the app once to allow it to
display over other apps and to add the tile.

## Install

Add `https://github.com/mjnitz02/vehicle-motion-dots` to
[Obtainium](https://github.com/ImranR98/Obtainium), or download the APK from
[Releases](https://github.com/mjnitz02/vehicle-motion-dots/releases). Needs
Android 13 or newer. It isn't on Google Play and won't be.

## Development

You need [uv](https://docs.astral.sh/uv/), and `adb` to install on a device. Works
on Apple Silicon Macs and x86-64 Linux. You don't need Java or Android Studio: the
JDK, Android SDK and Gradle are downloaded into `.tools/` in this folder and nothing
is installed anywhere else. Delete `.tools` and they're gone.

```sh
uv run task install              # everything above, about 2 GB
uv run task pre-commit-install   # git hooks: format and secret scan on commit

uv run task build                # debug APK
uv run task deploy               # build, install on the connected device, open it
uv run task fake-motion          # sway the dots on the debug app without moving it
uv run task recordings           # fetch recordings made with the debug app's tile
uv run task test                 # release build, unit tests, Android Lint
uv run task check                # what the CI lint job runs
```

`uv run task` lists the rest. The debug build has its own app ID, so it installs next
to the released app. Releases are covered in [docs/releasing.md](docs/releasing.md).

## License

[MIT](LICENSE)
