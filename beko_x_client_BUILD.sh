#!/usr/bin/env bash
set -euo pipefail

echo "============================================"
echo "  MC Mod Forge - Otomatik Derleme"
echo "  Mod: beko_x_client"
echo "============================================"
echo ""

# Java version kontrol
REQUIRED_JAVA=21
if command -v java &>/dev/null; then
    INSTALLED=$(java -version 2>&1 | grep -oE '"[0-9]+' | head -1 | tr -d '"')
    if [ "$INSTALLED" -ge "$REQUIRED_JAVA" ] 2>/dev/null; then
        echo "[BILGI] Java $INSTALLED bulundu."
        chmod +x ./gradlew
        ./gradlew build --stacktrace
        echo ""
        echo "BASARILI! Mod: build/libs/ klasorunde"
        exit 0
    fi
fi

# SDKMAN ile Java indir (yoksa sdkman kur)
echo "[BILGI] Java 21+ gerekli. SDKMAN ile kuruluyor..."
if ! command -v sdk &>/dev/null; then
    curl -s "https://get.sdkman.io" | bash
    source "$HOME/.sdkman/bin/sdkman-init.sh"
fi
source "$HOME/.sdkman/bin/sdkman-init.sh"
sdk install java 21.0.0-tem 2>/dev/null || sdk use java $(sdk list java | grep "21." | grep tem | head -1 | awk '{print $NF}')
chmod +x ./gradlew
./gradlew build --stacktrace
echo ""
echo "BASARILI! Mod: build/libs/ klasorunde"
