# Hello World — Hammerhead Karoo Extension

A first test extension for the Hammerhead Karoo, built from the official
[karoo-ext-template](https://github.com/hammerheadnav/karoo-ext-template)
using the [karoo-ext](https://github.com/hammerheadnav/karoo-ext) SDK (1.1.10).

It adds one data field, **Hello Speed**, which shows "Hello World" with your
live speed in km/h. Opening the app shows the same greeting and speed.

## Install on a Karoo

Easiest (Karoo 3, via the Hammerhead Companion app — per Hammerhead's
sideloading guide, the Companion app accepts an APK file or a URL to an APK,
not a manifest):

1. On your phone's browser, open the APK link:
   `https://github.com/fbruxel/karoo-hello-world/releases/latest/download/karoo-hello-world.apk`
2. Long-press the link (or download the APK and share the file) and select
   the **Hammerhead Companion** app from the share menu.
3. The Companion app shows a Transferring screen and an Install screen
   appears on the Karoo — tap **Install** on the Karoo.
4. On the Karoo: Settings → Extensions → enable **Hello World**, then add the
   **Hello Speed** field to a data page in your ride profile.

The `manifest.json` in each release (and the MANIFEST_URL meta-data in the
APK) is what the Karoo uses to detect future updates once installed.

Or download `karoo-hello-world.apk` from the
[latest release](https://github.com/fbruxel/karoo-hello-world/releases/latest)
and install it with `adb install -r karoo-hello-world.apk`.

## How it works

- `HelloWorldExtension` (a `KarooExtension` service) connects to
  `KarooSystemService` in `onCreate`.
- `HelloSpeedDataType` subscribes to the built-in `DataType.Type.SPEED`
  stream, republishes it as the custom `hello-speed` type, and renders a
  Glance view with "Hello World" + speed (Karoo reports speed in m/s;
  the view converts to km/h).
- The extension is declared in `app/src/main/res/xml/extension_info.xml`
  and `AndroidManifest.xml`, which also carries the `MANIFEST_URL`
  meta-data pointing at the release manifest above, so the Karoo can
  pick up future updates.

## Building

Releases are built by GitHub Actions (`.github/workflows/release.yml`):
push a `v*` tag or run the workflow manually. The workflow's built-in
token with `packages: read` is enough to fetch karoo-ext from GitHub
Packages — no personal access token is needed in CI.

For a **local** build you need JDK 17, the Android SDK, and a GitHub
personal access token (classic) with `read:packages`, because GitHub
Packages requires authentication even for public packages:

```properties
# local.properties (gitignored) or ~/.gradle/gradle.properties
gpr.user=<your-github-username>
gpr.key=<token with read:packages>
```

Then decode the signing key and build:

```bash
base64 -d hello-release.keystore.b64 > hello-release.keystore
./gradlew :app:assembleRelease
```

Signing: releases are signed with the throwaway key in
`hello-release.keystore.b64` (password `karoohello`, alias `karoohello`)
so every build is signed identically and updates install over the top.
It's a personal test extension — if this ever becomes a real product,
move the key into GitHub Secrets and expect users to reinstall once.

## Publishing to the Hammerhead Extension Library

A GitHub release makes the extension installable via the Companion app /
manifest URL above. Listing in Hammerhead's in-device Extension Library
is a separate step: download the signed APK from the GitHub release and
upload it in the Hammerhead Extension Library dashboard.
