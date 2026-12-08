Releasing
=========

`footprint` and `footprint-noop` are published to Maven Central through the
[Central Portal](https://central.sonatype.com/) with
[gradle-maven-publish-plugin](https://github.com/vanniktech/gradle-maven-publish-plugin).
(The old OSSRH / `s01.oss.sonatype.org` was shut down on 2025-06-30.)

One-time setup
--------------

Credentials are kept in the macOS Keychain and passed to Gradle only when publishing
(as `ORG_GRADLE_PROJECT_*` environment variables). Artifacts are signed with the local `gpg`
command, so the private key stays in the GnuPG keyring and is never written to a file.

1. Sign in to https://central.sonatype.com/ and check that the namespace `io.github.morayl` is verified.
2. Generate a user token at https://central.sonatype.com/usertoken and save it to the Keychain.
   (`-w` at the end prompts for the value, so it is not left in the shell history.)
   ```shell
   security add-generic-password -s maven-central-morayl -a mavenCentralUsername -w
   security add-generic-password -s maven-central-morayl -a mavenCentralPassword -w
   ```
3. Prepare a GPG key on the machine you release from and upload the public key to a key server.
   RSA 4096 is used because it is the key type shown in Sonatype's examples.
   The name and email in the key are public on the key server. Each machine can have its own key;
   Maven Central accepts any key that is on a key server.
   ```shell
   gpg --quick-generate-key "<NAME> <EMAIL>" rsa4096 sign never
   gpg --list-secret-keys --keyid-format long   # KEY_ID is the 16 chars after "rsa4096/".
   gpg --keyserver keyserver.ubuntu.com --send-keys <KEY_ID>
   ```
   If `--send-keys` fails with `Invalid argument`, make dirmngr use the system resolver and retry.
   ```shell
   echo standard-resolver >> ~/.gnupg/dirmngr.conf
   gpgconf --kill dirmngr
   ```
4. Install pinentry-mac so that `gpg` called from Gradle can ask for the passphrase
   (check "Save in Keychain" in the dialog to keep the passphrase in the Keychain).
   ```shell
   brew install pinentry-mac
   grep pinentry-program ~/.gnupg/gpg-agent.conf   # If a line exists, replace it instead of appending.
   echo "pinentry-program $(brew --prefix)/bin/pinentry-mac" >> ~/.gnupg/gpg-agent.conf
   gpgconf --kill gpg-agent
   ```
5. Set the key ID for this machine in `~/.gradle/gradle.properties`.
   It is a public key ID, and it differs per machine, so it is not committed to the repository.
   ```properties
   signing.gnupg.keyName=<KEY_ID>
   ```

Testing
-------

Run with JDK 21 (`JAVA_HOME`).

```shell
./gradlew assemble :footprint:test
```

Footprint writes logs with `android.util.Log`, so how logs look cannot be checked by JVM unit tests.
Run the sample app (`app`) on a device or emulator and check logcat with the tag `Footprint`.
For Compose, the sample app is built with compileSdk 37.1 and runs on API 24 or later
(the libraries use compileSdk 36 and support API 21).
Android Studio 2026.2.3 (Rabbit 3) or later is needed to open this project (AGP 9.5.3).
The expected output is written as comments in
[KtxExampleActivity.kt](/app/src/main/java/com/morayl/footprintexample/KtxExampleActivity.kt).
Line numbers in the comments (e.g. `Footprint.kt:293`) shift when the files are edited,
so update them to match the logcat output.

Release
-------

1. Update `footprint_version` in `versions.gradle`, `CHANGELOG.md` (release date) and the version in `README.md`.
2. Run [Testing](#testing), then check the artifacts locally (signing is skipped).
   ```shell
   ./gradlew :footprint:publishToMavenLocal :footprint-noop:publishToMavenLocal -PsignAllPublications=false
   ```
   They are written to `~/.m2/repository/io/github/morayl/`.
   Check that `minCompileSdk` in the AAR metadata is the minSdk (21), not the compileSdk,
   so that apps are not forced to raise their compileSdk.
   ```shell
   for a in footprint footprint-noop; do
     unzip -p ~/.m2/repository/io/github/morayl/$a/<VERSION>/$a-<VERSION>.aar \
       META-INF/com/android/build/gradle/aar-metadata.properties | grep minCompileSdk
   done
   ```
   Then make a small app outside this repository that depends on `io.github.morayl:footprint` (debug) and
   `footprint-noop` (release) from `mavenLocal()`, with a compileSdk lower than this repository and the oldest
   supported Kotlin (2.0). Check that `assembleDebug assembleRelease` passes.
   Delete the local artifacts after checking
   so that other projects using `mavenLocal()` do not pick up the unsigned artifacts.
   ```shell
   rm -rf ~/.m2/repository/io/github/morayl/footprint ~/.m2/repository/io/github/morayl/footprint-noop
   ```
3. Upload both modules to the Central Portal. This does not publish them yet.
   ```shell
   ORG_GRADLE_PROJECT_mavenCentralUsername="$(security find-generic-password -s maven-central-morayl -a mavenCentralUsername -w)" \
   ORG_GRADLE_PROJECT_mavenCentralPassword="$(security find-generic-password -s maven-central-morayl -a mavenCentralPassword -w)" \
   ./gradlew --no-daemon :footprint:publishToMavenCentral :footprint-noop:publishToMavenCentral
   ```
   `--no-daemon` avoids reusing a Gradle daemon started by Android Studio,
   whose `PATH` may not include `gpg` (signing then fails with "A problem occurred starting process 'command 'gpg''").
4. Open https://central.sonatype.com/publishing/deployments. Both modules are uploaded as one deployment.
   Check that it is validated and contains both `footprint` and `footprint-noop`, then press "Publish".
   (If they are split into two deployments, publish both, not only one.)
   Publishing cannot be undone.
   (`publishAndReleaseToMavenCentral` publishes without this check.)
5. After a while (usually 10-30 minutes), check that the version appears in
   https://repo1.maven.org/maven2/io/github/morayl/footprint/
6. Build the small app from step 2 again with `mavenCentral()` only (without `mavenLocal()`).
7. Tag the release commit as `release/footprint/<VERSION>` and push it.
