Releasing
=========

`footprint` and `footprint-noop` are published to Maven Central through the
[Central Portal](https://central.sonatype.com/) with
[gradle-maven-publish-plugin](https://github.com/vanniktech/gradle-maven-publish-plugin).
(The old OSSRH / `s01.oss.sonatype.org` was shut down on 2025-06-30.)

One-time setup
--------------

1. Sign in to https://central.sonatype.com/ and check that the namespace `io.github.morayl` is verified.
2. Generate a user token (Account > Generate User Token).
3. Prepare a GPG key and upload the public key to a key server.
   ```shell
   gpg --full-generate-key
   gpg --list-secret-keys --keyid-format short   # KEY_ID is the 8 chars after "rsa4096/" etc.
   gpg --keyserver keyserver.ubuntu.com --send-keys <KEY_ID>
   ```
4. Add the following to `~/.gradle/gradle.properties` (never commit them).
   ```properties
   mavenCentralUsername=<user token username>
   mavenCentralPassword=<user token password>
   signingInMemoryKeyId=<KEY_ID (last 8 chars)>
   signingInMemoryKeyPassword=<passphrase of the key>
   # Output of `gpg --export-secret-keys --armor <KEY_ID>`. Join lines with "\n".
   signingInMemoryKey=-----BEGIN PGP PRIVATE KEY BLOCK-----\n...\n-----END PGP PRIVATE KEY BLOCK-----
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
3. Publish.
   ```shell
   ./gradlew :footprint:publishAndReleaseToMavenCentral :footprint-noop:publishAndReleaseToMavenCentral
   ```
   To check the deployment on the Central Portal before releasing, use `publishToMavenCentral`
   instead and press "Publish" at https://central.sonatype.com/publishing/deployments.
4. After a while (usually 10-30 minutes), check that the version appears in
   https://repo1.maven.org/maven2/io/github/morayl/footprint/
5. Tag the release commit (e.g. `release/footprint/2.1.0`) and push it.
