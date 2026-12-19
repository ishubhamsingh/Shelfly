# Releasing Shelfly

Release builds are signed with an **upload key** that you keep. Google Play App Signing holds the
app signing key, so a lost upload key can be reset through Play Console support.

## 1. Create the upload key (once, on your own machine)

```bash
keytool -genkeypair -v \
  -keystore shelfly-upload.jks \
  -alias shelfly-upload \
  -keyalg RSA -keysize 4096 -validity 10000
```

`keytool` asks for a keystore password and your name/organisation. Store the `.jks` file and both
passwords in your password manager. Never commit them (`*.jks` and `keystore.properties` are in
`.gitignore`).

## 2. Local release builds (optional)

Copy the template and fill in your values:

```bash
cp keystore.properties.example keystore.properties
```

Recent `keytool` versions use the keystore password for the key as well, so `keyPassword` is usually the same as `storePassword`.

Then `./gradlew :app:bundleRelease`. Without this file, release builds are produced unsigned.

## 3. GitHub secrets for CI

In the repo: **Settings → Secrets and variables → Actions**. Add them as repository secrets, or under
the `play-release` environment if you want to require your approval before each release run.

| Secret | Value |
|---|---|
| `SHELFLY_UPLOAD_KEYSTORE_BASE64` | output of `base64 -i shelfly-upload.jks` (macOS) or `base64 -w0 shelfly-upload.jks` (Linux) |
| `SHELFLY_KEYSTORE_PASSWORD` | keystore password |
| `SHELFLY_KEY_ALIAS` | `shelfly-upload` |
| `SHELFLY_KEY_PASSWORD` | key password |
| `PLAY_SERVICE_ACCOUNT_JSON` | contents of the service account JSON key (step 4) |

## 4. Play Console API access

1. In Google Cloud, create (or pick) a project and enable the **Google Play Android Developer API**.
2. Create a service account and a JSON key for it.
3. In Play Console → **Users and permissions**, invite the service account's email. Give it access to
   Shelfly only, with release permissions for testing tracks.

## 5. First release (manual, once)

The Play API can't create an app or accept its first upload.

1. Create the app in Play Console with package name `dev.ishubhamsingh.shelfly`.
2. Run the **Release** workflow with **Upload to Google Play** turned off.
3. Download the `shelfly-release-<n>` artifact and upload the `.aab` to the internal testing track
   by hand. Accept Play App Signing when asked.

## 6. Every release after that

Run the **Release** workflow (Actions tab, or `gh workflow run release.yml -f track=internal`).
It builds a signed bundle with `versionCode` = the workflow run number and uploads it to the chosen
track. Use status `draft` until the app has been published once. Promoting to production stays a
manual step in Play Console.
