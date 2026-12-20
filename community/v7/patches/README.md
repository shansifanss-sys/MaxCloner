# V7 patch provenance

The APKs are archived community test builds. The source port on this branch targets the changes suitable for upstream review. These patches document the earlier build pipeline separately. Work in clean temporary directories.

1. `01-camera-network.patch` applies to a clean checkout of upstream commit `fd3f410962f24a3ebbb4c26d2ed38f95c58de75e`. It covers the V3 camera checks, the debug application suffix and the explicit network declarations. It omits CI settings. Use `git apply --check` before applying it.
2. `02-v3-to-v7-smali.patch` targets the decoded classes from the V3 Universal build. [FILES.txt](FILES.txt) lists the 47 changed or added files. Each modified unit includes a notice.
3. `03-v3-to-v7-resources.patch` is a Git binary diff against the compiled V3 manifest and resource table, plus two new widget resources. Apply it only to a matching extracted APK, never to the Gradle source directory.

## Check the archived changes

The V3 reference APK has SHA-256 `bd2efd4d5a0e49c6e9ec764e8fb4dc33ee9c3635f36bb032f4402191324851b4`. The exact DEX hashes are listed below. Do not apply these deltas to the stock project or to a different build. V3 is a separate prerequisite for replaying the historical deltas. No signing key is distributed.

| V3 file | SHA-256 |
| --- | --- |
| classes2.dex | eef6965d56645a31c4114f0fe6492a8d4655745d9c187e7d8b79fb640f3042b4 |
| classes5.dex | ccdbc17769d4ad2af14a48b620f205813cf4a35a8b06e0e78276510756995ecc |

With baksmali and smali 2.5.2 on the path, run in an empty directory outside any Git worktree. Copy the two V3-to-V7 patches and the matching APK into that directory first.

```sh
set -eu
unzip MaxCloner_CameraFix_V3_Universal.apk classes2.dex classes5.dex AndroidManifest.xml resources.arsc
for n in 2 5; do
  baksmali d -a 23 "classes$n.dex" -o "smali$n"
done
git apply --check 02-v3-to-v7-smali.patch 03-v3-to-v7-resources.patch
git apply 02-v3-to-v7-smali.patch 03-v3-to-v7-resources.patch
for n in 2 5; do
  smali a -a 23 "smali$n" -o "v7-classes$n.dex"
done
```

In verification, disassembling both reassembled DEX files produced identical Smali text to the distributed V7 APK with the same settings. The four compiled resources matched byte for byte. DEX serialization and signatures can differ. This is a change record and verification procedure, not a reproducible signed build.
