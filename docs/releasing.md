# Releasing

Run the **Release** workflow: Actions > Release > Run workflow, or

```sh
gh workflow run release.yml -f bump=patch   # or minor, major
```

It builds the tip of `main`, signs the APK and publishes a GitHub release. Obtainium
picks it up from there. The version comes from the latest tag, and the first release
is 0.1.0.

## The signing key

Android only installs an update if it's signed with the same key as the installed
app. **If the key is lost, everyone has to uninstall and reinstall.** GitHub won't
show a secret again after it's saved, so keep the key file and its password somewhere
else too, like a password manager.

One-time setup:

```sh
# Asks for a password. Keep the file outside the repo.
.tools/jdk/bin/keytool -genkeypair -alias release -storetype PKCS12 \
  -keyalg RSA -keysize 4096 -validity 36500 -dname "CN=Vehicle Motion Dots" \
  -keystore ~/vehicle-motion-dots.p12

# The `release` environment has to exist first.
base64 -i ~/vehicle-motion-dots.p12 | gh secret set KEYSTORE_BASE64 --env release
gh secret set KEYSTORE_PASSWORD --env release
```
