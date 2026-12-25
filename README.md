<p align="center">
  <a href="https://github.com/jeremykenedy/prism-dial#gh-light-mode-only"><picture><source media="(max-width: 600px) and (prefers-reduced-motion: reduce)" srcset="art/banner-mobile-still-light.1386aec9eb9b.svg"><source media="(prefers-reduced-motion: reduce)" srcset="art/banner-still-light.686e0005a993.svg"><source media="(max-width: 600px)" srcset="art/banner-mobile-light.fabf5c9ab36f.svg"><img src="art/banner-light.82fe907d98f6.svg#gh-light-mode-only" alt="Prism Dial" width="800"></picture></a>
  <a href="https://github.com/jeremykenedy/prism-dial#gh-dark-mode-only"><picture><source media="(max-width: 600px) and (prefers-reduced-motion: reduce)" srcset="art/banner-mobile-still-dark.e827f1092961.svg"><source media="(prefers-reduced-motion: reduce)" srcset="art/banner-still-dark.40b2f926b5e0.svg"><source media="(max-width: 600px)" srcset="art/banner-mobile-dark.282738ab2634.svg"><img src="art/banner-dark.ba91fb24979c.svg#gh-dark-mode-only" alt="Prism Dial" width="800"></picture></a>
</p>

<p align="center">A curved digital watch.</p>

<p align="center"><strong><a href="https://github.com/jeremykenedy/fire-tv-toolkit#desktop-app">Install with Fire TV Toolkit</a></strong><br>Download Toolkit for macOS, Windows or Linux, connect your TV and open <a href="https://github.com/jeremykenedy/fire-tv-toolkit/blob/main/docs/DESKTOP.md#install-all-screensavers">Screensavers</a>.</p>

<p align="center">
  <a href="https://github.com/jeremykenedy/prism-dial/actions/workflows/ci.yml"><img src="https://github.com/jeremykenedy/prism-dial/actions/workflows/ci.yml/badge.svg" alt="Build and coverage"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-Apache_2.0-blue.svg" alt="Apache 2.0"></a>
</p>
<p align="center">
  <a href="https://github.com/jeremykenedy"><img src="https://img.shields.io/github/followers/jeremykenedy?label=Follow" alt="Follow on GitHub"></a>
  <a href="https://github.com/jeremykenedy/prism-dial/stargazers"><img src="https://img.shields.io/github/stars/jeremykenedy/prism-dial?label=Star" alt="Star on GitHub"></a>
  <a href="https://github.com/sponsors/jeremykenedy"><img src="https://img.shields.io/badge/Sponsor-GitHub-pink.svg" alt="Sponsor on GitHub"></a>
</p>

[Download Prism Dial 1.0.0](https://github.com/jeremykenedy/prism-dial/releases/tag/v1.0.0) and choose **Preview animation** to try it on your TV. If you enjoy it, please star this repository on GitHub.

[![A curved digital watch on Fire TV](art/screenshots/preview-firetv.png)](docs/CONFIGURATION.md)

## Table of contents

- [Features](#features)
- [Requirements](#requirements)
- [Installation](#installation)
- [Fire TV Toolkit](#fire-tv-toolkit)
- [Documentation](#documentation)
- [License](#license)

## Features

| Feature | What you can do | Guide |
| --- | --- | --- |
| Model | Choose pulse, orbit or ribbon. | [Scene controls](docs/CONFIGURATION.md) |
| Palette | Switch between aurora, ember and glacier. | [Colors](docs/CONFIGURATION.md) |
| Watch face | Toggle the diamond bezel and choose 12 or 24 hour time. | [Dial options](docs/CONFIGURATION.md) |
| Motion and lighting | Change the pace and brightness or randomize the next session. | [Settings](docs/CONFIGURATION.md) |

## Requirements

Android 6.0 (API 23) or newer with OpenGL ES 2.0. The installer needs Python 3 and ADB with an authorized TV connection. See the [device checks](docs/VERIFICATION.md) for measured results.

## Installation

Download [the APK and checksum](https://github.com/jeremykenedy/prism-dial/releases/tag/v1.0.0). From a checkout of this repository, the guided installer can also download and check the latest release.

```sh
python3 install.py --serial YOUR_TV_IP:5555
```

Open **Prism Dial** and choose **Preview animation**. Press Back to return. Use your TV's screensaver picker to make Prism Dial active. Installing it leaves the current screensaver and sleep timer in place.

Repeat the installer command to update without deleting preferences. Select another screensaver before uninstalling with `python3 install.py --serial YOUR_TV_IP:5555 --uninstall`. The installer does not change screensaver selection or TV timers. Uninstalling removes this app's preferences.

## Fire TV Toolkit

[Fire TV Toolkit](https://github.com/jeremykenedy/fire-tv-toolkit) provides guided ADB setup, screensaver installation, launcher choices, TV timers and supported settings protection.

```sh
git clone https://github.com/jeremykenedy/fire-tv-toolkit.git
cd fire-tv-toolkit
node setup.js
```

Use a Toolkit version that lists `prism-dial`. The install command also updates an existing copy. Select a different screensaver before removal.

```sh
firetv-screensavers --install=prism-dial --yes
firetv-set-screensaver --set=prism-dial --yes
firetv-screensavers --uninstall=prism-dial --yes --force
```

Fire TV UI discovers an installed protected DreamService and opens its app-owned settings. If your download catalog omits Prism Dial, use the standalone installer above.

## Documentation

- [Controls and screenshots](docs/CONFIGURATION.md)
- [Device checks](docs/VERIFICATION.md)
- [Build and tests](docs/BUILDING.md)
- [Integration guide](docs/INTEGRATION.md)
- [Release notes](docs/v1.0.0.md)

## License

Prism Dial is licensed under the [Apache License 2.0](LICENSE). See [NOTICE](NOTICE).
