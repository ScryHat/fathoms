#!/usr/bin/env bash
# Starts a NeoForge server, checks the ocean, its creatures and its gear with commands, and stops it. The game tests cover the
# details, but only run on Fabric. Arguments are passed to Gradle, e.g. -Pminecraft=26.3.
set -uo pipefail
cd "$(dirname "$0")/.."
log=$(mktemp)
creatures='reef_shark tiger_shark great_white_shark whale_shark snatcher anglerfish giant_eel leviathan'
# Something of everything that the mod adds as an item.
items='kelp_mask sharkskin_suit deepglow_leggings abyssal_flippers copper_diving_helmet netherite_diving_boots diving_lantern
	bullseye_lantern shark_skin snatcher_hide anglerfish_lure leviathan_scale leviathan_spawn_egg'

# Waits until the log has something.
wait_for() {
	for _ in {1..1200}; do
		if grep -qE "$1|BUILD (FAILED|SUCCESSFUL)" "$log"; then return; fi
		sleep 0.5
	done
}

{
	wait_for 'Done \('
	there='execute in scryhatfathoms:fathoms'
	echo "$there run forceload add 0 0 31 31"
	sleep 15
	echo "$there if block 8 155 8 minecraft:water if block 8 160 8 scryhatfathoms:ice_ceiling run say The ocean is there"
	echo 'fathoms diving water current_speed 25'
	echo 'fathoms diving water current_speed reset'
	for creature in $creatures; do
		echo "$there positioned 8 100 8 run summon scryhatfathoms:$creature"
		echo "$there positioned 8 100 8 as @e[type=scryhatfathoms:$creature,limit=1] run say swims here: $creature"
	done
	echo "$there run setblock 8 120 8 minecraft:chest"
	for item in $items; do
		echo "$there run item replace block 8 120 8 container.0 with scryhatfathoms:$item"
	done
	echo "$there run locate structure scryhatfathoms:ruin_twilight"
	echo 'locate structure #scryhatfathoms:broken_portal'
	wait_for 'nearest .*broken_portal'
	sleep 5
	echo 'stop'
} | ./gradlew --no-daemon --max-workers=2 "$@" :neoforge:runServer 2>&1 | tee "$log"

fail() {
	echo "Missing: $1"
	exit 1
}
for check in 'The ocean is there' 'current_speed is now 25' 'current_speed is now 20' 'nearest .*ruin_twilight' 'nearest .*broken_portal'; do
	grep -qE "$check" "$log" || fail "$check"
done
for creature in $creatures; do
	grep -q "swims here: $creature" "$log" || fail "$creature"
done
[ "$(grep -cE 'Replaced .*slot.* with \[' "$log")" -ge "$(wc -w <<< "$items")" ] || fail "an item"
if grep -E 'Mixin apply .*failed|scryhatfathoms.*InjectionError|Unknown item|Couldn.t parse data file .scryhatfathoms' "$log"; then
	exit 1
fi
echo "Fathoms works on NeoForge."
