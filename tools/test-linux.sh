set -eu
root=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
: "${JAVA_HOME:?Set JAVA_HOME to JDK 21}"
lib="$root/app/build/host-jni"
mkdir -p "$lib"
"${CXX:-g++}" -O2 -std=c++17 -fPIC -shared -ffp-contract=off -fno-math-errno -I"$JAVA_HOME/include" -I"$JAVA_HOME/include/linux" "$root/app/src/main/cpp/liquid_menu_sdf.cpp" -o "$lib/libglasmio_liquid_menu_sdf.so"
"${GRADLE_BIN:-$root/gradlew}" -p "$root" -PhostJniDir="$lib" :app:testDebugUnitTest "$@"
