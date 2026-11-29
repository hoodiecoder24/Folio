# Folio upload keystore (Bilal)

Google Play signs the app people download; you sign what you upload with your own
**upload key**. Lose it and you have to ask Google to reset it, so back it up.

Never put the keystore or its passwords in the repo. `.gitignore` already blocks `*.jks`
and `*.keystore`, and `local.properties` (where the passwords go) is ignored too.

## 1. Make the keystore (once)

In PowerShell:

```powershell
New-Item -ItemType Directory -Force E:\dev\keys | Out-Null
& "$env:JAVA_HOME\bin\keytool.exe" -genkeypair -v `
  -keystore E:\dev\keys\folio-upload.jks `
  -alias folio-upload -keyalg RSA -keysize 4096 -validity 10000
```

It asks for a password (twice), then your name, organisation, city and country. Use a
long password and write it in your password manager straight away.

## 2. Tell the build where it is

Add these four lines to `E:\pennywiseTRACKER\local.properties` (it is not committed):

```
RELEASE_STORE_FILE=E\:\\dev\\keys\\folio-upload.jks
RELEASE_STORE_PASSWORD=your keystore password
RELEASE_KEY_ALIAS=folio-upload
RELEASE_KEY_PASSWORD=your keystore password
```

On a build server you can set the same four names as environment variables instead.

## 3. Back it up (do this before your first upload)

Keep at least two copies outside this laptop, for example:

1. A USB drive kept somewhere safe: copy `E:\dev\keys\folio-upload.jks`.
2. Your password manager: attach the `.jks` file to the entry that holds the password.

Don't email it to yourself or put it in a public or shared cloud folder.

## 4. Build the bundle for Play

```powershell
cd E:\pennywiseTRACKER
.\gradlew.bat :app:bundleStandardRelease --no-parallel --max-workers=2 "-Dorg.gradle.jvmargs=-Xmx3g"
```

The file to upload is `app\build\outputs\bundle\standardRelease\app-standard-release.aab`.
When you create the app in Play Console, keep **Play App Signing** on (the default).
