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
3. Install pinentry-mac so that `gpg` called from Gradle can ask for the passphrase
   (check "Save in Keychain" in the dialog to keep the passphrase in the Keychain).
   ```shell
   brew install pinentry-mac
   echo "pinentry-program $(brew --prefix)/bin/pinentry-mac" >> ~/.gnupg/gpg-agent.conf
   gpgconf --kill gpg-agent
   ```
4. Prepare a GPG key and upload the public key to a key server.
   ```shell
   gpg --full-generate-key
   gpg --list-secret-keys --keyid-format short   # KEY_ID is the 8 chars after "ed25519/" etc.
   gpg --keyserver keyserver.ubuntu.com --send-keys <KEY_ID>
   ```

Testing
-------

Run with JDK 21 (`JAVA_HOME`).

```shell
./gradlew assemble :footprint:test
```

Footprint writes logs with `android.util.Log`, so how logs look cannot be checked by JVM unit tests.
Run the sample app (`app`) on a device or emulator and check logcat with the tag `Footprint`.
The expected output is written as comments in
[KtxExampleActivity.kt](/app/src/main/java/com/morayl/footprintexample/KtxExampleActivity.kt).

Release
-------

1. Update `footprint_version` in `versions.gradle`, `CHANGELOG.md` (release date) and the version in `README.md`.
2. Run [Testing](#testing), then check the artifacts locally (signing is skipped).
   ```shell
   ./gradlew :footprint:publishToMavenLocal :footprint-noop:publishToMavenLocal -PsignAllPublications=false
   ```
   They are written to `~/.m2/repository/io/github/morayl/`. Delete them after checking
   so that other projects using `mavenLocal()` do not pick them up.
3. Publish.
   ```shell
   ORG_GRADLE_PROJECT_mavenCentralUsername="$(security find-generic-password -s maven-central-morayl -a mavenCentralUsername -w)" \
   ORG_GRADLE_PROJECT_mavenCentralPassword="$(security find-generic-password -s maven-central-morayl -a mavenCentralPassword -w)" \
   ./gradlew -Psigning.gnupg.keyName=<KEY_ID> \
     :footprint:publishAndReleaseToMavenCentral :footprint-noop:publishAndReleaseToMavenCentral
   ```
   To check the deployment on the Central Portal before releasing, use `publishToMavenCentral`
   instead and press "Publish" at https://central.sonatype.com/publishing/deployments.
4. After a while (usually 10-30 minutes), check that the version appears in
   https://repo1.maven.org/maven2/io/github/morayl/footprint/
5. Tag the release commit (e.g. `release/footprint/2.1.0`) and push it.
