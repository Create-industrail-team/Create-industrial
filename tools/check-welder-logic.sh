#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

output=$(mktemp -d)
trap 'rm -rf "$output"' EXIT

source_root=src/main/java/net/createindustrialteam/createindustrial
javac -d "$output" \
    "$source_root"/multiblock/{VoxelPattern,PatternGeometry,BlastFurnaceLayout,LargeBlastFurnaceLayout,FurnaceCellMatcher,FurnaceControllerOffsets}.java \
    "$source_root"/items/SelectionPolicy.java \
    "$source_root"/foundry/{FurnaceRules,FurnaceTransferRules}.java tests/*.java

for test in tests/*Test.java; do
    package=$(sed -n 's/^package \(.*\);/\1/p' "$test")
    class=$(basename "$test" .java)
    java -cp "$output" "$package.$class"
done
