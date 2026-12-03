#!/bin/bash
set -euo pipefail
PIKO_COMMIT=86fb221bf9d901cf8d3f8d3dcd94fa498a9966fb
VERSION=3.75.0-qpf.1
ROOT=$(cd "$(dirname "$0")" && pwd)
WORK="$ROOT/work"
rm -rf "$WORK"; mkdir -p "$WORK"; cd "$WORK"
git init -q piko; cd piko
git remote add origin https://github.com/crimera/piko.git
git fetch -q --depth 1 origin "$PIKO_COMMIT"
git checkout -q FETCH_HEAD
# pre_build_cleanup: keep only NewX
rm -rf patches/src/main/kotlin/app/crimera/patches/instagram patches/src/main/kotlin/app/crimera/patches/twitter patches/src/main/kotlin/app/revanced
rm -rf extensions/instagram extensions/twitter
# overlay extension + patches + tests + resources
EXT=extensions/newx/src/main/java/app/morphe/extension/newx
mkdir -p "$EXT"
cp -r "$ROOT/overlay/extensions/newx/src/main/java/app/morphe/extension/newx/pornfilter" "$EXT/"
cp -r "$ROOT/overlay/extensions/newx/src/main/java/app/morphe/extension/newx/quota" "$EXT/"
mkdir -p extensions/newx/src/main/res/values
cp "$ROOT/overlay/extensions/newx/src/main/res/values/strings.xml" extensions/newx/src/main/res/values/
TEST=extensions/newx/src/test/java/app/morphe/extension/newx
mkdir -p "$TEST"
cp -r "$ROOT/overlay/extensions/newx/src/test/java/app/morphe/extension/newx/pornfilter" "$TEST/"
cp -r "$ROOT/overlay/extensions/newx/src/test/java/app/morphe/extension/newx/quota" "$TEST/"
PK=patches/src/main/kotlin/app/crimera/patches/newx
cp -r "$ROOT/overlay/patches/src/main/kotlin/app/crimera/patches/newx/quota" "$PK/"
cp -r "$ROOT/overlay/patches/src/main/kotlin/app/crimera/patches/newx/pornfilter" "$PK/"
# dispatch edit
python3 "$ROOT/tools/apply_dispatch.py" "$EXT/timeline/NewXTimelineFilter.java"
# version
sed -i "s/^version = .*/version = $VERSION/" gradle.properties
echo "sdk.dir=${ANDROID_HOME:-/usr/local/lib/android/sdk}" > local.properties
# build .mpp + run our unit tests
./gradlew buildAndroid :extensions:newx:testDebugUnitTest --tests "app.morphe.extension.newx.pornfilter.*" --tests "app.morphe.extension.newx.quota.*" --no-daemon --console=plain -x animalsnifferMain -x lintNewxResolvers -x checkExtensionDescriptors -x lintReportRelease -x lintAnalyzeRelease -x lintRelease -x lint
mkdir -p "$ROOT/out"
cp patches/build/libs/patches-$VERSION.mpp "$ROOT/out/"
echo "BUILD_OK"
