#!/usr/bin/env bash
# Instala um servidor Forge real, carrega o JAR compilado e executa os comandos do mod.
# Só rode se você aceita a EULA do Minecraft: https://aka.ms/MinecraftEULA
set -euo pipefail
V=1.20.1-47.2.20
JAR="$PWD/build/libs/TheSkyHungry-1.0.0.jar"
mkdir -p server/mods && cd server
curl -fsSLO "https://maven.minecraftforge.net/net/minecraftforge/forge/$V/forge-$V-installer.jar"
java -jar "forge-$V-installer.jar" --installServer >installer.out
cp "$JAR" mods/
echo "eula=true" > eula.txt
mkfifo console
bash run.sh nogui < console > server.out 2>&1 &
PID=$!
exec 3>console
for _ in $(seq 1 300); do
  grep -q 'Done (' server.out && break
  kill -0 $PID 2>/dev/null || { cat server.out; echo "FALHOU: servidor encerrou"; exit 1; }
  sleep 1
done
grep -q 'Done (' server.out || { cat server.out; kill $PID; echo "FALHOU: tempo esgotado"; exit 1; }
for c in "skyhungry start" "skyhungry start" "skyhungry stop" "skyhungry stop"; do echo "$c" >&3; sleep 5; done
echo stop >&3
wait $PID
cat server.out
for msg in "Sky Hunger started." "Sky Hunger is already active." "Sky Hunger stopped." "Sky Hunger is not active."; do
  grep -qF "$msg" server.out || { echo "FALHOU: sem resposta '$msg'"; exit 1; }
done
if grep -E 'NoSuchMethodError|NoSuchFieldError|NoClassDefFoundError|at com\.theskyhungry' server.out; then echo "FALHOU: erro no log"; exit 1; fi
echo "OK: servidor iniciou com o mod e os comandos responderam."
