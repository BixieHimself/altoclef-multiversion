# Runner diagnostics
run_id=49404698395 sha=1b30bc1df28a3e87b30fccf337c1e3810219e918 at=2026-12-14T22:13:17Z
图例：[RUNNER]=Runner 真实命令输出；[SCRIPT]=脚本判定；[PENDING]=未实证仅声明预期。

## 1. actionlint (workflow 校验) [RUNNER]
[33m.github/workflows/build.yml[0m[90m:[0m304[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2086:info:5:76: Double quote to prevent globbing and word splitting[0m[90m [shellcheck]
[0m[90m    |
[0m[90m304 | [0m        run: |
[90m    | [0m[32m        ^~~~[0m
[33m.github/workflows/build.yml[0m[90m:[0m343[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2086:info:1:84: Double quote to prevent globbing and word splitting[0m[90m [shellcheck]
[0m[90m    |
[0m[90m343 | [0m        run: ./gradlew ":${{ matrix.mc }}:compileJava" -Ptarget=legacy --no-daemon --stacktrace $BARITONE_ARGS 2>&1 | tee compile-${{ matrix.mc }}.log
[90m    | [0m[32m        ^~~~[0m
[33m.github/workflows/build.yml[0m[90m:[0m345[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2086:info:2:78: Double quote to prevent globbing and word splitting[0m[90m [shellcheck]
[0m[90m    |
[0m[90m345 | [0m        run: |
[90m    | [0m[32m        ^~~~[0m
[33m.github/workflows/build.yml[0m[90m:[0m356[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2086:info:5:8: Double quote to prevent globbing and word splitting[0m[90m [shellcheck]
[0m[90m    |
[0m[90m356 | [0m        run: |
[90m    | [0m[32m        ^~~~[0m
[33m.github/workflows/build.yml[0m[90m:[0m365[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2086:info:2:93: Double quote to prevent globbing and word splitting[0m[90m [shellcheck]
[0m[90m    |
[0m[90m365 | [0m        run: |
[90m    | [0m[32m        ^~~~[0m
[33m.github/workflows/build.yml[0m[90m:[0m435[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2086:info:23:78: Double quote to prevent globbing and word splitting[0m[90m [shellcheck]
[0m[90m    |
[0m[90m435 | [0m        run: |
[90m    | [0m[32m        ^~~~[0m
[33m.github/workflows/build.yml[0m[90m:[0m435[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2086:info:4:76: Double quote to prevent globbing and word splitting[0m[90m [shellcheck]
[0m[90m    |
[0m[90m435 | [0m        run: |
[90m    | [0m[32m        ^~~~[0m
[33m.github/workflows/build.yml[0m[90m:[0m480[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2086:info:1:84: Double quote to prevent globbing and word splitting[0m[90m [shellcheck]
[0m[90m    |
[0m[90m480 | [0m        run: ./gradlew ":${{ matrix.mc }}:compileJava" -Ptarget=modern --no-daemon --stacktrace $BARITONE_ARGS 2>&1 | tee compile-${{ matrix.mc }}.log
[90m    | [0m[32m        ^~~~[0m
[33m.github/workflows/build.yml[0m[90m:[0m482[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2086:info:2:78: Double quote to prevent globbing and word splitting[0m[90m [shellcheck]
[0m[90m    |
[0m[90m482 | [0m        run: |
[90m    | [0m[32m        ^~~~[0m
[33m.github/workflows/build.yml[0m[90m:[0m493[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2086:info:5:8: Double quote to prevent globbing and word splitting[0m[90m [shellcheck]
[0m[90m    |
[0m[90m493 | [0m        run: |
[90m    | [0m[32m        ^~~~[0m
[33m.github/workflows/build.yml[0m[90m:[0m503[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2086:info:2:93: Double quote to prevent globbing and word splitting[0m[90m [shellcheck]
[0m[90m    |
[0m[90m503 | [0m        run: |
[90m    | [0m[32m        ^~~~[0m
[33m.github/workflows/mc-runtime-test.yml[0m[90m:[0m78[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2129:style:10:3: Consider using { cmd1; cmd2; } >> file instead of individual redirects[0m[90m [shellcheck]
[0m[90m   |
[0m[90m78 | [0m        run: |
[90m   | [0m[32m        ^~~~[0m
[33m.github/workflows/mc-runtime-test.yml[0m[90m:[0m78[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2129:style:4:3: Consider using { cmd1; cmd2; } >> file instead of individual redirects[0m[90m [shellcheck]
[0m[90m   |
[0m[90m78 | [0m        run: |
[90m   | [0m[32m        ^~~~[0m
[33m.github/workflows/mc-runtime-test.yml[0m[90m:[0m175[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2086:info:10:64: Double quote to prevent globbing and word splitting[0m[90m [shellcheck]
[0m[90m    |
[0m[90m175 | [0m        run: |
[90m    | [0m[32m        ^~~~[0m
[33m.github/workflows/mc-runtime-test.yml[0m[90m:[0m175[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2086:info:14:118: Double quote to prevent globbing and word splitting[0m[90m [shellcheck]
[0m[90m    |
[0m[90m175 | [0m        run: |
[90m    | [0m[32m        ^~~~[0m
[33m.github/workflows/mc-runtime-test.yml[0m[90m:[0m175[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2086:info:17:53: Double quote to prevent globbing and word splitting[0m[90m [shellcheck]
[0m[90m    |
[0m[90m175 | [0m        run: |
[90m    | [0m[32m        ^~~~[0m
[33m.github/workflows/mc-runtime-test.yml[0m[90m:[0m175[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2086:info:35:29: Double quote to prevent globbing and word splitting[0m[90m [shellcheck]
[0m[90m    |
[0m[90m175 | [0m        run: |
[90m    | [0m[32m        ^~~~[0m
[33m.github/workflows/mc-runtime-test.yml[0m[90m:[0m175[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2086:info:9:68: Double quote to prevent globbing and word splitting[0m[90m [shellcheck]
[0m[90m    |
[0m[90m175 | [0m        run: |
[90m    | [0m[32m        ^~~~[0m
[33m.github/workflows/mc-runtime-test.yml[0m[90m:[0m294[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2086:info:17:18: Double quote to prevent globbing and word splitting[0m[90m [shellcheck]
[0m[90m    |
[0m[90m294 | [0m        run: |
[90m    | [0m[32m        ^~~~[0m
[33m.github/workflows/runner-diagnostics.yml[0m[90m:[0m58[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2129:style:14:3: Consider using { cmd1; cmd2; } >> file instead of individual redirects[0m[90m [shellcheck]
[0m[90m   |
[0m[90m58 | [0m        run: |
[90m   | [0m[32m        ^~~~[0m
[33m.github/workflows/runner-diagnostics.yml[0m[90m:[0m58[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2129:style:18:3: Consider using { cmd1; cmd2; } >> file instead of individual redirects[0m[90m [shellcheck]
[0m[90m   |
[0m[90m58 | [0m        run: |
[90m   | [0m[32m        ^~~~[0m
[33m.github/workflows/runner-diagnostics.yml[0m[90m:[0m58[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2129:style:23:3: Consider using { cmd1; cmd2; } >> file instead of individual redirects[0m[90m [shellcheck]
[0m[90m   |
[0m[90m58 | [0m        run: |
[90m   | [0m[32m        ^~~~[0m
[33m.github/workflows/runner-diagnostics.yml[0m[90m:[0m294[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2012:info:94:35: Use find instead of ls to better handle non-alphanumeric filenames[0m[90m [shellcheck]
[0m[90m    |
[0m[90m294 | [0m        run: |
[90m    | [0m[32m        ^~~~[0m
[33m.github/workflows/runner-diagnostics.yml[0m[90m:[0m294[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2086:info:101:74: Double quote to prevent globbing and word splitting[0m[90m [shellcheck]
[0m[90m    |
[0m[90m294 | [0m        run: |
[90m    | [0m[32m        ^~~~[0m
[33m.github/workflows/runner-diagnostics.yml[0m[90m:[0m294[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2086:info:105:70: Double quote to prevent globbing and word splitting[0m[90m [shellcheck]
[0m[90m    |
[0m[90m294 | [0m        run: |
[90m    | [0m[32m        ^~~~[0m
[33m.github/workflows/runner-diagnostics.yml[0m[90m:[0m294[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2086:info:109:76: Double quote to prevent globbing and word splitting[0m[90m [shellcheck]
[0m[90m    |
[0m[90m294 | [0m        run: |
[90m    | [0m[32m        ^~~~[0m
[33m.github/workflows/runner-diagnostics.yml[0m[90m:[0m294[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2086:info:113:74: Double quote to prevent globbing and word splitting[0m[90m [shellcheck]
[0m[90m    |
[0m[90m294 | [0m        run: |
[90m    | [0m[32m        ^~~~[0m
[33m.github/workflows/runner-diagnostics.yml[0m[90m:[0m294[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2086:info:117:70: Double quote to prevent globbing and word splitting[0m[90m [shellcheck]
[0m[90m    |
[0m[90m294 | [0m        run: |
[90m    | [0m[32m        ^~~~[0m
[33m.github/workflows/runner-diagnostics.yml[0m[90m:[0m294[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2086:info:81:58: Double quote to prevent globbing and word splitting[0m[90m [shellcheck]
[0m[90m    |
[0m[90m294 | [0m        run: |
[90m    | [0m[32m        ^~~~[0m
[33m.github/workflows/runner-diagnostics.yml[0m[90m:[0m294[90m:[0m9[90m: [0m[1mshellcheck reported issue in this script: SC2086:info:96:61: Double quote to prevent globbing and word splitting[0m[90m [shellcheck]
[0m[90m    |
[0m[90m294 | [0m        run: |
[90m    | [0m[32m        ^~~~[0m

## 2. gradle wrapper [RUNNER]
WARNING: A restricted method in java.lang.System has been called
WARNING: java.lang.System::load has been called by net.rubygrapefruit.platform.internal.NativeLibraryLoader in an unnamed module (file:/home/runner/.gradle/wrapper/dists/gradle-9.8.0-bin/3m7h6ceboy5k31n8kzwzuxssm/gradle-9.8.0/lib/native-platform-0.22-milestone-29.jar)
WARNING: Use --enable-native-access=ALL-UNNAMED to avoid a warning for callers in this module
WARNING: Restricted methods will be blocked in a future release unless native access is enabled


------------------------------------------------------------
Gradle 9.8.0
------------------------------------------------------------

Build time:    2026-09-24 13:40:00 UTC
Revision:      a927be5e08efe79e0b87ada06c762dde6bb9f8b8

Kotlin:        2.4.10
Groovy:        4.0.33
Ant:           Apache Ant(TM) version 1.10.17 compiled on April 6 2026
Launcher JVM:  25.0.5.1 (Azul Systems, Inc. 25.0.5.1+2-LTS)
Daemon JVM:    /opt/hostedtoolcache/Java_Zulu_jdk/25.0.5-2/x64 (no Daemon JVM specified, using current Java home)
OS:            Linux 7.0.0-1018-aws amd64


## 3. probe (供应链真实状态) [RUNNER]
write_back=0 event=workflow_dispatch ref=refs/heads/main
[P01] expect=200 got=200 https://api.github.com/repos/cabaletta/baritone
[P18] expect=200 got=200 https://api.github.com/repos/MiranCZ/maven
control cabaletta=200 mirancz=200
[P02] expect=200 got=200 https://api.github.com/repos/cabaletta/baritone/releases/tags/v1.11.3
[P03] expect=200 got=200 https://api.github.com/repos/cabaletta/baritone/releases/tags/v1.12.0
[P04] expect=200 got=200 https://api.github.com/repos/cabaletta/baritone/releases/tags/v1.13.1
[P05] expect=200 got=200 https://api.github.com/repos/cabaletta/baritone/releases/tags/v1.14.0
[P06] expect=200 got=200 https://api.github.com/repos/cabaletta/baritone/releases/tags/v1.15.0
[P07] expect=200 got=200 https://api.github.com/repos/cabaletta/baritone/releases/tags/v1.16.0
[P08] expect=200 got=200 https://api.github.com/repos/cabaletta/baritone/releases/tags/v1.17.0
[P09] expect=200 got=200 https://api.github.com/repos/cabaletta/baritone/releases/tags/v1.18.0
[P10] expect=200 got=200 https://api.github.com/repos/cabaletta/baritone/releases/tags/v1.19.0
[P11] expect=200 got=200 https://api.github.com/repos/cabaletta/baritone/releases/tags/v1.20.0
[P12] expect=404 got=404 https://api.github.com/repos/cabaletta/baritone/releases/tags/v1.13.0
[P13] expect=200 got=200 https://github.com/cabaletta/baritone/releases/download/v1.20.0/baritone-unoptimized-fabric-1.20.0.jar
[P14] expect=200 got=200 https://github.com/cabaletta/baritone/releases/download/v1.20.0/checksums.txt
[P15] expect=404 got=404 https://github.com/cabaletta/baritone/releases/download/v1.20.0/baritone-unoptimized-fabric-26.3.jar
[P16] expect=200 got=200 https://api.github.com/repos/cabaletta/baritone/actions/artifacts?per_page=100
[P17] expect=200 got=200 https://api.github.com/repos/cabaletta/baritone/actions/artifacts/16777276212/zip
[P19] expect=200 got=200 https://api.github.com/repos/MiranCZ/maven/git/trees/main?recursive=1
[P20] expect=200 got=200 https://api.github.com/repos/MiranCZ/maven/contents/cabaletta/baritone-unoptimized-fabric/maven-metadata-local.xml
[P24] expect=200 got=200 https://api.github.com/repos/MiranCZ/baritone_altoclef/contents/patches?ref=1.21.4
[P25] expect=200 got=200 https://api.github.com/repos/MiranCZ/baritone_altoclef/releases
[P21] expect=200 got=200 https://mirancz.github.io/maven/cabaletta/baritone-unoptimized-fabric/1.21.1/baritone-unoptimized-fabric-1.21.1.jar
[P22] expect=404 got=404 https://mirancz.github.io/maven/cabaletta/baritone-unoptimized-fabric/1.21.4/baritone-unoptimized-fabric-1.21.4.jar
[P23] expect=404 got=404 https://mirancz.github.io/maven/cabaletta/baritone-unoptimized-fabric/26.3/baritone-unoptimized-fabric-26.3.jar
[P26] expect=404 got=404 https://mirancz.github.io/maven/cabaletta/baritone-unoptimized/1.21.1/
probe result: pass problems: []
nodes: {"1.21.1": {"selected": "remote", "mirancz": "available", "official_release": "available", "source": "MiranCZ/baritone_altoclef patched dist"}, "1.21.3": {"selected": "remote", "mirancz": "missing", "official_release": "available", "probe": "P02"}, "1.21.4": {"selected": "self_build", "mirancz": "missing", "official_release": "available", "source": "self_build_from_locked_branch"}, "1.21.5": {"selected": "remote", "mirancz": "missing", "official_release": "available", "probe": "P03"}, "1.21.8": {"selected": "remote", "mirancz": "missing", "official_release": "available", "probe": "P04"}, "1.21.10": {"selected": "remote", "mirancz": "missing", "official_release": "available", "probe": "P06"}, "1.21.11": {"selected": "remote", "mirancz": "missing", "official_release": "available", "probe": "P08"}, "26.1": {"selected": "self_build", "mirancz": "missing", "official_release": "missing", "source": "self_build (26.x 无按 MC 命名的官方 Release asset)"}, "26.2": {"selected": "self_build", "mirancz": "missing", "official_release": "missing", "source": "self_build (26.x 无按 MC 命名的官方 Release asset)"}, "26.3": {"selected": "self_build", "mirancz": "missing", "official_release": "missing", "source": "self_build (26.x 无按 MC 命名的官方 Release asset)"}}
matrix write skipped (write_back=0 controls=200/200 probe_rc=0); probe.json only
--- probe.json ---
result pass
controls {'P01_cabaletta': '200', 'P18_mirancz': '200', 'all_ok': True}
nodes {'1.21.1': 'remote', '1.21.3': 'remote', '1.21.4': 'self_build', '1.21.5': 'remote', '1.21.8': 'remote', '1.21.10': 'remote', '1.21.11': 'remote', '26.1': 'self_build', '26.2': 'self_build', '26.3': 'self_build'}
problems []

## 3b-1. Baritone self-build 1.21.4 log [RUNNER/SCRIPT]
leg_rc=0 jar=local-maven/cabaletta/baritone-unoptimized-fabric/1.21.4/baritone-unoptimized-fabric-1.21.4.jar jdk=temurin21 patches_base=c630969aa5803af5e17a7ab2b9ab9cb31d8526c3
Checking patch src/main/java/baritone/pathing/calc/PathNode.java...
Applied patch to 'src/main/java/baritone/pathing/calc/PathNode.java' cleanly.
Checking patch src/main/java/baritone/pathing/movement/CalculationContext.java...
error: while searching for:
import net.minecraft.world.item.enchantment.effects.EnchantmentAttributeEffect;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;

error: patch failed: src/main/java/baritone/pathing/movement/CalculationContext.java:34
Falling back to direct application...
Hunk #2 succeeded at 38 (offset 3 lines).
Hunk #3 succeeded at 101 (offset 3 lines).
Hunk #4 succeeded at 197 (offset 28 lines).
Hunk #5 succeeded at 210 (offset 28 lines).
Checking patch src/main/java/baritone/pathing/movement/MovementHelper.java...
Applied patch to 'src/main/java/baritone/pathing/movement/MovementHelper.java' cleanly.
Checking patch src/main/java/baritone/pathing/movement/movements/MovementDescend.java...
Applied patch to 'src/main/java/baritone/pathing/movement/movements/MovementDescend.java' cleanly.
Checking patch src/main/java/baritone/pathing/movement/movements/MovementFall.java...
Applied patch to 'src/main/java/baritone/pathing/movement/movements/MovementFall.java' cleanly.
Checking patch src/main/java/baritone/pathing/movement/movements/MovementTraverse.java...
Applied patch to 'src/main/java/baritone/pathing/movement/movements/MovementTraverse.java' cleanly.
Checking patch src/main/java/baritone/pathing/path/PathExecutor.java...
Applied patch to 'src/main/java/baritone/pathing/path/PathExecutor.java' cleanly.
Checking patch src/main/java/baritone/process/MineProcess.java...
Applied patch to 'src/main/java/baritone/process/MineProcess.java' cleanly.
Checking patch src/main/java/baritone/utils/InputOverrideHandler.java...
Applied patch to 'src/main/java/baritone/utils/InputOverrideHandler.java' cleanly.
Checking patch src/main/java/baritone/utils/ToolSet.java...
error: while searching for:
package baritone.utils;

import baritone.Baritone;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.tags.ItemTags;

error: patch failed: src/main/java/baritone/utils/ToolSet.java:18
Falling back to direct application...
Hunk #2 succeeded at 143 (offset 28 lines).
Hunk #3 succeeded at 159 (offset 28 lines).
Hunk #4 succeeded at 234 (offset 34 lines).
Applied patch src/api/java/baritone/api/process/IBuilderProcess.java cleanly.
Applied patch src/api/java/baritone/api/utils/RayTraceUtils.java cleanly.
Applied patch src/main/java/baritone/behavior/InventoryBehavior.java cleanly.
Applied patch src/main/java/baritone/pathing/calc/PathNode.java cleanly.
Applied patch src/main/java/baritone/pathing/movement/CalculationContext.java cleanly.
Applied patch src/main/java/baritone/pathing/movement/MovementHelper.java cleanly.
Applied patch src/main/java/baritone/pathing/movement/movements/MovementDescend.java cleanly.
Applied patch src/main/java/baritone/pathing/movement/movements/MovementFall.java cleanly.
Applied patch src/main/java/baritone/pathing/movement/movements/MovementTraverse.java cleanly.
Applied patch src/main/java/baritone/pathing/path/PathExecutor.java cleanly.
Applied patch src/main/java/baritone/process/MineProcess.java cleanly.
Applied patch src/main/java/baritone/utils/InputOverrideHandler.java cleanly.
Applied patch src/main/java/baritone/utils/ToolSet.java cleanly.
Checking patch src/main/java/baritone/process/BuilderProcess.java...
Hunk #3 succeeded at 79 (offset -1 lines).
error: while searching for:
                baritone.getInputOverrideHandler().setInputForceState(Input.SNEAK, true);
            }
            if (ctx.isLookingAt(pos) || ctx.playerRotations().isReallyCloseTo(rot)) {
                baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_LEFT, true);
            }
            return new PathingCommand(null, PathingCommandType.CANCEL_AND_SET_GOAL);
        }
        List<BlockState> desirableOnHotbar = new ArrayList<>();
        Optional<Placement> toPlace = searchForPlacables(bcc, desirableOnHotbar);
        if (toPlace.isPresent() && isSafeToCancel && ctx.player().onGround() && ticks <= 0) {
            Rotation rot = toPlace.get().rot;
            baritone.getLookBehavior().updateTarget(rot, true);
            ctx.player().getInventory().selected = toPlace.get().hotbarSelection;

error: patch failed: src/main/java/baritone/process/BuilderProcess.java:559
Falling back to direct application...
Hunk #3 succeeded at 78 (offset -2 lines).
Hunk #4 succeeded at 106 (offset -1 lines).
Hunk #5 succeeded at 232 (offset -1 lines).
Hunk #6 succeeded at 488 (offset -1 lines).
Hunk #7 succeeded at 529 (offset -1 lines).
Hunk #8 succeeded at 600 (offset -1 lines).
Hunk #9 succeeded at 688 (offset -1 lines).
Hunk #10 succeeded at 725 (offset -1 lines).
Hunk #11 succeeded at 742 (offset -1 lines).
Hunk #12 succeeded at 788 (offset -1 lines).
Hunk #13 succeeded at 1178 (offset -1 lines).
Hunk #14 succeeded at 1189 (offset -1 lines).
Hunk #15 succeeded at 1394 (offset -1 lines).
Applied patch src/main/java/baritone/process/BuilderProcess.java cleanly.
Checking patch build.gradle...
Applied patch to 'build.gradle' cleanly.
Checking patch gradle.properties...
error: while searching for:

available_loaders=fabric,forge,neoforge,tweaker

mod_version=1.13.0
maven_group=baritone
archives_base_name=baritone


error: patch failed: gradle.properties:2
Falling back to direct application...
Applied patch build.gradle cleanly.
Applied patch gradle.properties cleanly.
::notice::3way 回退直接应用 6 次（rc=0 且逐个 cleanly，接纳；U 状态/冲突标记另作硬校验）
patches applied: files=4 cleanly_reported=28
::notice::上游构建注入预热仓库: /home/runner/work/altoclef-multiversion/altoclef-multiversion/local-maven (init=/home/runner/work/altoclef-multiversion/altoclef-multiversion/staging-1.21.4/local-repo-init.gradle)
upstream wrapper=gradle-8.7-bin（上游 ./gradlew 自解析，不要求与本仓 9.8.0 一致；仅记录不拦截）
::notice::build 存在于任务图，但本脚本只调用 :fabric:remapJar，不会触发 proguard/createDist
::notice::proguard 存在于任务图，但本脚本只调用 :fabric:remapJar，不会触发 proguard/createDist
::notice::createDist 存在于任务图，但本脚本只调用 :fabric:remapJar，不会触发 proguard/createDist
selected task: :fabric:remapJar（未混淆；proguard 之后不可用于本项目）
jar(from gradle)=/tmp/baritone-1.21.4/fabric/build/libs/baritone-fabric-1.13.1+ac1.jar
patch hook verified in jar: baritone/altoclef/AltoClefSettings.class
666bf39a54f81fce882a14102cf7de8cf7e4ea4c17e84e84c5983113d3f3209f  staging-1.21.4/baritone-unoptimized-fabric-1.13.1+ac1.jar
built staging-1.21.4/baritone-unoptimized-fabric-1.13.1+ac1.jar (sha256=666bf39a54f81fce882a14102cf7de8cf7e4ea4c17e84e84c5983113d3f3209f)
SELFBUILD_1_21_4_RC=0
--- local-maven tree after 1.21.4 leg
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.4/BUILD-info.json
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.4/baritone-unoptimized-fabric-1.21.4.jar
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.4/baritone-unoptimized-fabric-1.21.4.pom
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.4/fabric-tasks.txt

## 3b-2. Baritone self-build 26.1 log [RUNNER/SCRIPT]
leg_rc=0 jar=local-maven/cabaletta/baritone-unoptimized-fabric/26.1/baritone-unoptimized-fabric-26.1.jar jdk=zulu-25 match_lock=true
[RUNNER] 26.1 leg distribution=zulu match_lock=true JAVA_HOME=/opt/hostedtoolcache/Java_Zulu_jdk/25.0.5-2/x64
openjdk version "25.0.5.1" 2026-11-17 LTS
[SCRIPT] lock 要求 modern/JDK25/zulu（branch 26.1, sha ea39f87a8dd3fc48a77e22311e677a5e236f4d5e, baritone_version 1.18.0）；actual=zulu
[SCRIPT] 注意 lock expected_mc=26.1.2：build-baritone.sh 若校验 MC id 严格等于 26.1 会 fail-closed，届时按 BUILD-info.json 实值裁决，不伪造
node=26.1 repo=cabaletta/baritone branch=26.1 sha=ea39f87a8dd3fc48a77e22311e677a5e236f4d5e jdk=25/zulu task=:fabric:remapJar (lock.task=null)
From https://github.com/cabaletta/baritone
 * branch            26.1       -> FETCH_HEAD
 * [new branch]      26.1       -> origin/26.1
checkout: target=ea39f87a8dd3fc48a77e22311e677a5e236f4d5e actual_HEAD=ea39f87a8dd3fc48a77e22311e677a5e236f4d5e lock_sha=ea39f87a8dd3fc48a77e22311e677a5e236f4d5e lock_sha_match=true shallow=true
::notice::26.1 无 patches_repo，走上游 lock.sha 直构（remote 节点）
::notice::上游构建注入预热仓库: /home/runner/work/altoclef-multiversion/altoclef-multiversion/local-maven (init=/home/runner/work/altoclef-multiversion/altoclef-multiversion/staging-26.1/local-repo-init.gradle)
upstream wrapper=gradle-8.14.4-bin（上游 ./gradlew 自解析，不要求与本仓 9.8.0 一致；仅记录不拦截）
::notice::build 存在于任务图，但本脚本只调用 :fabric:remapJar，不会触发 proguard/createDist
::notice::proguard 存在于任务图，但本脚本只调用 :fabric:remapJar，不会触发 proguard/createDist
::notice::createDist 存在于任务图，但本脚本只调用 :fabric:remapJar，不会触发 proguard/createDist
selected task: :fabric:remapJar（未混淆；proguard 之后不可用于本项目）
jar(from gradle)=/tmp/baritone-26.1/fabric/build/libs/baritone-fabric-1.18.0.jar
::notice::本节点无 patches_repo（26.x）：上游 Ostinato 分支自带 AltoClef hooks，不要求 AltoClefSettings.class；仅由 class major 与无 intermediary 名兜底
05f7cfecdd8191aa203f546991359bf53ff51550ea40467b62e727192b7d26b0  staging-26.1/baritone-unoptimized-fabric-1.18.0.jar
built staging-26.1/baritone-unoptimized-fabric-1.18.0.jar (sha256=05f7cfecdd8191aa203f546991359bf53ff51550ea40467b62e727192b7d26b0)
SELFBUILD_26_1_RC=0
--- local-maven tree after 26.1 leg
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.4/BUILD-info.json
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.4/baritone-unoptimized-fabric-1.21.4.jar
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.4/baritone-unoptimized-fabric-1.21.4.pom
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.4/fabric-tasks.txt
local-maven/cabaletta/baritone-unoptimized-fabric/26.1/BUILD-info.json
local-maven/cabaletta/baritone-unoptimized-fabric/26.1/baritone-unoptimized-fabric-26.1.jar
local-maven/cabaletta/baritone-unoptimized-fabric/26.1/baritone-unoptimized-fabric-26.1.pom
local-maven/cabaletta/baritone-unoptimized-fabric/26.1/fabric-tasks.txt
local-maven/cabaletta/baritone-unoptimized-fabric/26.3/BUILD-info.json
local-maven/cabaletta/baritone-unoptimized-fabric/26.3/baritone-unoptimized-fabric-26.3.jar
local-maven/cabaletta/baritone-unoptimized-fabric/26.3/baritone-unoptimized-fabric-26.3.pom
local-maven/cabaletta/baritone-unoptimized-fabric/26.3/fabric-tasks.txt

## 3b-3. Baritone self-build 26.2 log [RUNNER/SCRIPT]
leg_rc=0 jar=local-maven/cabaletta/baritone-unoptimized-fabric/26.2/baritone-unoptimized-fabric-26.2.jar jdk=zulu-25 match_lock=true
[RUNNER] 26.2 leg distribution=zulu match_lock=true JAVA_HOME=/opt/hostedtoolcache/Java_Zulu_jdk/25.0.5-2/x64
openjdk version "25.0.5.1" 2026-11-17 LTS
[SCRIPT] lock 要求 modern/JDK25/zulu（branch 26.2, sha 8503cbfe81c6d0f70945ac307e474088f25b550e, baritone_version 1.19.0）；actual=zulu
node=26.2 repo=cabaletta/baritone branch=26.2 sha=8503cbfe81c6d0f70945ac307e474088f25b550e jdk=25/zulu task=:fabric:remapJar (lock.task=null)
From https://github.com/cabaletta/baritone
 * branch            26.2       -> FETCH_HEAD
 * [new branch]      26.2       -> origin/26.2
checkout: target=8503cbfe81c6d0f70945ac307e474088f25b550e actual_HEAD=8503cbfe81c6d0f70945ac307e474088f25b550e lock_sha=8503cbfe81c6d0f70945ac307e474088f25b550e lock_sha_match=true shallow=true
::notice::26.2 无 patches_repo，走上游 lock.sha 直构（remote 节点）
::notice::上游构建注入预热仓库: /home/runner/work/altoclef-multiversion/altoclef-multiversion/local-maven (init=/home/runner/work/altoclef-multiversion/altoclef-multiversion/staging-26.2/local-repo-init.gradle)
upstream wrapper=gradle-8.14.4-bin（上游 ./gradlew 自解析，不要求与本仓 9.8.0 一致；仅记录不拦截）
::notice::build 存在于任务图，但本脚本只调用 :fabric:remapJar，不会触发 proguard/createDist
::notice::proguard 存在于任务图，但本脚本只调用 :fabric:remapJar，不会触发 proguard/createDist
::notice::createDist 存在于任务图，但本脚本只调用 :fabric:remapJar，不会触发 proguard/createDist
selected task: :fabric:remapJar（未混淆；proguard 之后不可用于本项目）
jar(from gradle)=/tmp/baritone-26.2/fabric/build/libs/baritone-fabric-1.19.0.jar
::notice::本节点无 patches_repo（26.x）：上游 Ostinato 分支自带 AltoClef hooks，不要求 AltoClefSettings.class；仅由 class major 与无 intermediary 名兜底
d3a9e38e3e1f951acd32080cd61722237aeebdc506007141b8f16d0a4d7b9a78  staging-26.2/baritone-unoptimized-fabric-1.19.0.jar
built staging-26.2/baritone-unoptimized-fabric-1.19.0.jar (sha256=d3a9e38e3e1f951acd32080cd61722237aeebdc506007141b8f16d0a4d7b9a78)
SELFBUILD_26_2_RC=0
--- local-maven tree after 26.2 leg
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.4/BUILD-info.json
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.4/baritone-unoptimized-fabric-1.21.4.jar
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.4/baritone-unoptimized-fabric-1.21.4.pom
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.4/fabric-tasks.txt
local-maven/cabaletta/baritone-unoptimized-fabric/26.1/BUILD-info.json
local-maven/cabaletta/baritone-unoptimized-fabric/26.1/baritone-unoptimized-fabric-26.1.jar
local-maven/cabaletta/baritone-unoptimized-fabric/26.1/baritone-unoptimized-fabric-26.1.pom
local-maven/cabaletta/baritone-unoptimized-fabric/26.1/fabric-tasks.txt
local-maven/cabaletta/baritone-unoptimized-fabric/26.2/BUILD-info.json
local-maven/cabaletta/baritone-unoptimized-fabric/26.2/baritone-unoptimized-fabric-26.2.jar
local-maven/cabaletta/baritone-unoptimized-fabric/26.2/baritone-unoptimized-fabric-26.2.pom
local-maven/cabaletta/baritone-unoptimized-fabric/26.2/fabric-tasks.txt
local-maven/cabaletta/baritone-unoptimized-fabric/26.3/BUILD-info.json
local-maven/cabaletta/baritone-unoptimized-fabric/26.3/baritone-unoptimized-fabric-26.3.jar
local-maven/cabaletta/baritone-unoptimized-fabric/26.3/baritone-unoptimized-fabric-26.3.pom
local-maven/cabaletta/baritone-unoptimized-fabric/26.3/fabric-tasks.txt

## 3b-4. Baritone self-build 26.3 log [RUNNER/SCRIPT]
leg_rc=0 jar=local-maven/cabaletta/baritone-unoptimized-fabric/26.3/baritone-unoptimized-fabric-26.3.jar jdk=zulu-25 match_lock=true
[RUNNER] 26.3 leg distribution=zulu match_lock=true JAVA_HOME=/opt/hostedtoolcache/Java_Zulu_jdk/25.0.5-2/x64
openjdk version "25.0.5.1" 2026-11-17 LTS
[SCRIPT] lock 要求 modern/JDK25/zulu；actual=zulu（不匹配时 build-baritone.sh BUILD-info.json 会写实际值，不伪装）
node=26.3 repo=cabaletta/baritone branch=26.3 sha=5bb372eff0cf0da68f7c29f3917ed8d4828e5288 jdk=25/zulu task=:fabric:remapJar (lock.task=null)
From https://github.com/cabaletta/baritone
 * branch            26.3       -> FETCH_HEAD
 * [new branch]      26.3       -> origin/26.3
checkout: target=5bb372eff0cf0da68f7c29f3917ed8d4828e5288 actual_HEAD=5bb372eff0cf0da68f7c29f3917ed8d4828e5288 lock_sha=5bb372eff0cf0da68f7c29f3917ed8d4828e5288 lock_sha_match=true shallow=true
::notice::26.3 无 patches_repo，走上游 lock.sha 直构（remote 节点）
::notice::上游构建注入预热仓库: /home/runner/work/altoclef-multiversion/altoclef-multiversion/local-maven (init=/home/runner/work/altoclef-multiversion/altoclef-multiversion/staging-26.3/local-repo-init.gradle)
upstream wrapper=gradle-8.14.4-bin（上游 ./gradlew 自解析，不要求与本仓 9.8.0 一致；仅记录不拦截）
::notice::build 存在于任务图，但本脚本只调用 :fabric:remapJar，不会触发 proguard/createDist
::notice::proguard 存在于任务图，但本脚本只调用 :fabric:remapJar，不会触发 proguard/createDist
::notice::createDist 存在于任务图，但本脚本只调用 :fabric:remapJar，不会触发 proguard/createDist
selected task: :fabric:remapJar（未混淆；proguard 之后不可用于本项目）
jar(from gradle)=/tmp/baritone-26.3/fabric/build/libs/baritone-fabric-1.20.0.jar
::notice::本节点无 patches_repo（26.x）：上游 Ostinato 分支自带 AltoClef hooks，不要求 AltoClefSettings.class；仅由 class major 与无 intermediary 名兜底
28de659dad5dd271b09fe003b6b3ae0e5972f2bd642ee99a1a07d5179aab584f  staging-26.3/baritone-unoptimized-fabric-1.20.0.jar
built staging-26.3/baritone-unoptimized-fabric-1.20.0.jar (sha256=28de659dad5dd271b09fe003b6b3ae0e5972f2bd642ee99a1a07d5179aab584f)
SELFBUILD_26_3_RC=0
--- local-maven tree after 26.3 leg
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.4/BUILD-info.json
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.4/baritone-unoptimized-fabric-1.21.4.jar
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.4/baritone-unoptimized-fabric-1.21.4.pom
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.4/fabric-tasks.txt
local-maven/cabaletta/baritone-unoptimized-fabric/26.3/BUILD-info.json
local-maven/cabaletta/baritone-unoptimized-fabric/26.3/baritone-unoptimized-fabric-26.3.jar
local-maven/cabaletta/baritone-unoptimized-fabric/26.3/baritone-unoptimized-fabric-26.3.pom
local-maven/cabaletta/baritone-unoptimized-fabric/26.3/fabric-tasks.txt

## 3c. remote 6 节点 Baritone 补齐 (fetch-official-baritone.sh) [RUNNER/SCRIPT]
step_rc=0（0=6 节点坐标齐备；非 0=见下方 FAIL 行，403 policy_default_denied≠missing）
映射（API 实证 target_commitish + baritone-lock.baritone_version 双证，2026-12-13 核实）：1.21.1←MiranCZ maven(P21)；1.21.3←v1.12.0（旧 v1.11.3 错）；1.21.5←v1.14.0（旧 v1.12.0 错）；1.21.8←v1.15.0（旧 v1.13.1 错）；1.21.10←v1.16.0（旧 v1.15.0 错）；1.21.11←v1.17.0（不变）
[SCRIPT] auth: Bearer token present (len=377)
[SCRIPT] REMOTE_MAP ↔ baritone-lock.baritone_version 一致（5 条 release + 1 条 MiranCZ）
[SCRIPT] 1.21.1 OK tag=MiranCZ-maven asset=baritone-unoptimized-fabric-1.21.1.jar http= sha256=2fa4a78e5224920840d98ef20156f9fb05812394f1ba95b78e45d628da2a0aae
         → local-maven/cabaletta/baritone-unoptimized-fabric/1.21.1/baritone-unoptimized-fabric-1.21.1.jar
[SCRIPT] 1.21.3 OK tag=v1.12.0 asset=baritone-unoptimized-fabric-1.12.0.jar http=200 sha256=a5e64ea7d196f7305666b52b2561fff5e8239c0d439ed31fc067ca29113e6911
         → local-maven/cabaletta/baritone-unoptimized-fabric/1.21.3/baritone-unoptimized-fabric-1.21.3.jar
[SCRIPT] 1.21.5 OK tag=v1.14.0 asset=baritone-unoptimized-fabric-1.14.0.jar http=200 sha256=bb97d15c0bce925a730c3e9f6e35dcc3d4bafe4b14ad6f853682f0f8d28f8a91
         → local-maven/cabaletta/baritone-unoptimized-fabric/1.21.5/baritone-unoptimized-fabric-1.21.5.jar
[SCRIPT] 1.21.8 OK tag=v1.15.0 asset=baritone-unoptimized-fabric-1.15.0.jar http=200 sha256=d82f590654a901d28a705c0a0f13d916350620301bd86dd33de8c0bcc3a8d5d1
         → local-maven/cabaletta/baritone-unoptimized-fabric/1.21.8/baritone-unoptimized-fabric-1.21.8.jar
[SCRIPT] 1.21.10 OK tag=v1.16.0 asset=baritone-unoptimized-fabric-1.16.0.jar http=200 sha256=71a984781b03640b69948b89221aeb226346d195f219e86c2f6b24bb4f4810ab
         → local-maven/cabaletta/baritone-unoptimized-fabric/1.21.10/baritone-unoptimized-fabric-1.21.10.jar
[SCRIPT] 1.21.11 OK tag=v1.17.0 asset=baritone-unoptimized-fabric-1.17.0.jar http=200 sha256=e6a737f4b603b43a17b00285a788d99e5ce0852897dbae7adc347ecc331efc93
         → local-maven/cabaletta/baritone-unoptimized-fabric/1.21.11/baritone-unoptimized-fabric-1.21.11.jar
[SCRIPT] maven-metadata.xml versions: ['1.21.1', '1.21.3', '1.21.4', '1.21.5', '1.21.8', '1.21.10', '1.21.11', '26.1', '26.2', '26.3']
[SCRIPT] remote fetch summary: ok=6 skip=0 fail=0
--- local-maven 全量清单（10 节点坐标检查）
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.1/REMOTE-origin.json
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.1/baritone-unoptimized-fabric-1.21.1.jar
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.1/baritone-unoptimized-fabric-1.21.1.jar.sha256
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.1/baritone-unoptimized-fabric-1.21.1.pom
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.10/REMOTE-origin.json
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.10/baritone-unoptimized-fabric-1.21.10.jar
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.10/baritone-unoptimized-fabric-1.21.10.jar.sha256
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.10/baritone-unoptimized-fabric-1.21.10.pom
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.11/REMOTE-origin.json
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.11/baritone-unoptimized-fabric-1.21.11.jar
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.11/baritone-unoptimized-fabric-1.21.11.jar.sha256
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.11/baritone-unoptimized-fabric-1.21.11.pom
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.3/REMOTE-origin.json
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.3/baritone-unoptimized-fabric-1.21.3.jar
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.3/baritone-unoptimized-fabric-1.21.3.jar.sha256
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.3/baritone-unoptimized-fabric-1.21.3.pom
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.4/BUILD-info.json
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.4/baritone-unoptimized-fabric-1.21.4.jar
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.4/baritone-unoptimized-fabric-1.21.4.pom
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.4/fabric-tasks.txt
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.5/REMOTE-origin.json
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.5/baritone-unoptimized-fabric-1.21.5.jar
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.5/baritone-unoptimized-fabric-1.21.5.jar.sha256
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.5/baritone-unoptimized-fabric-1.21.5.pom
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.8/REMOTE-origin.json
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.8/baritone-unoptimized-fabric-1.21.8.jar
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.8/baritone-unoptimized-fabric-1.21.8.jar.sha256
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.8/baritone-unoptimized-fabric-1.21.8.pom
local-maven/cabaletta/baritone-unoptimized-fabric/26.1/BUILD-info.json
local-maven/cabaletta/baritone-unoptimized-fabric/26.1/baritone-unoptimized-fabric-26.1.jar
local-maven/cabaletta/baritone-unoptimized-fabric/26.1/baritone-unoptimized-fabric-26.1.pom
local-maven/cabaletta/baritone-unoptimized-fabric/26.1/fabric-tasks.txt
local-maven/cabaletta/baritone-unoptimized-fabric/26.2/BUILD-info.json
local-maven/cabaletta/baritone-unoptimized-fabric/26.2/baritone-unoptimized-fabric-26.2.jar
local-maven/cabaletta/baritone-unoptimized-fabric/26.2/baritone-unoptimized-fabric-26.2.pom
local-maven/cabaletta/baritone-unoptimized-fabric/26.2/fabric-tasks.txt
local-maven/cabaletta/baritone-unoptimized-fabric/26.3/BUILD-info.json
local-maven/cabaletta/baritone-unoptimized-fabric/26.3/baritone-unoptimized-fabric-26.3.jar
local-maven/cabaletta/baritone-unoptimized-fabric/26.3/baritone-unoptimized-fabric-26.3.pom
local-maven/cabaletta/baritone-unoptimized-fabric/26.3/fabric-tasks.txt
local-maven/cabaletta/baritone-unoptimized-fabric/maven-metadata.xml
  [PRESENT] 1.21.1
  [PRESENT] 1.21.3
  [PRESENT] 1.21.4
  [PRESENT] 1.21.5
  [PRESENT] 1.21.8
  [PRESENT] 1.21.10
  [PRESENT] 1.21.11
  [PRESENT] 26.1
  [PRESENT] 26.2
  [PRESENT] 26.3
[SCRIPT] json → diag/remote-baritone.json
REMOTE_FETCH_RC=0
--- remote-baritone.json（逐节点 tag/asset/http/sha256）
ok=6 skip=0 fail=0
1.21.1 OK  baritone-unoptimized-fabric-1.21.1.jar  
1.21.3 OK v1.12.0 baritone-unoptimized-fabric-1.12.0.jar 200 
1.21.5 OK v1.14.0 baritone-unoptimized-fabric-1.14.0.jar 200 
1.21.8 OK v1.15.0 baritone-unoptimized-fabric-1.15.0.jar 200 
1.21.10 OK v1.16.0 baritone-unoptimized-fabric-1.16.0.jar 200 
1.21.11 OK v1.17.0 baritone-unoptimized-fabric-1.17.0.jar 200 
--- local-maven 全量清单（补齐后，10 节点）
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.1/REMOTE-origin.json
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.1/baritone-unoptimized-fabric-1.21.1.jar
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.1/baritone-unoptimized-fabric-1.21.1.jar.sha256
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.1/baritone-unoptimized-fabric-1.21.1.pom
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.10/REMOTE-origin.json
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.10/baritone-unoptimized-fabric-1.21.10.jar
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.10/baritone-unoptimized-fabric-1.21.10.jar.sha256
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.10/baritone-unoptimized-fabric-1.21.10.pom
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.11/REMOTE-origin.json
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.11/baritone-unoptimized-fabric-1.21.11.jar
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.11/baritone-unoptimized-fabric-1.21.11.jar.sha256
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.11/baritone-unoptimized-fabric-1.21.11.pom
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.3/REMOTE-origin.json
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.3/baritone-unoptimized-fabric-1.21.3.jar
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.3/baritone-unoptimized-fabric-1.21.3.jar.sha256
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.3/baritone-unoptimized-fabric-1.21.3.pom
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.4/BUILD-info.json
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.4/baritone-unoptimized-fabric-1.21.4.jar
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.4/baritone-unoptimized-fabric-1.21.4.pom
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.4/fabric-tasks.txt
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.5/REMOTE-origin.json
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.5/baritone-unoptimized-fabric-1.21.5.jar
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.5/baritone-unoptimized-fabric-1.21.5.jar.sha256
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.5/baritone-unoptimized-fabric-1.21.5.pom
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.8/REMOTE-origin.json
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.8/baritone-unoptimized-fabric-1.21.8.jar
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.8/baritone-unoptimized-fabric-1.21.8.jar.sha256
local-maven/cabaletta/baritone-unoptimized-fabric/1.21.8/baritone-unoptimized-fabric-1.21.8.pom
local-maven/cabaletta/baritone-unoptimized-fabric/26.1/BUILD-info.json
local-maven/cabaletta/baritone-unoptimized-fabric/26.1/baritone-unoptimized-fabric-26.1.jar
local-maven/cabaletta/baritone-unoptimized-fabric/26.1/baritone-unoptimized-fabric-26.1.pom
local-maven/cabaletta/baritone-unoptimized-fabric/26.1/fabric-tasks.txt
local-maven/cabaletta/baritone-unoptimized-fabric/26.2/BUILD-info.json
local-maven/cabaletta/baritone-unoptimized-fabric/26.2/baritone-unoptimized-fabric-26.2.jar
local-maven/cabaletta/baritone-unoptimized-fabric/26.2/baritone-unoptimized-fabric-26.2.pom
local-maven/cabaletta/baritone-unoptimized-fabric/26.2/fabric-tasks.txt
local-maven/cabaletta/baritone-unoptimized-fabric/26.3/BUILD-info.json
local-maven/cabaletta/baritone-unoptimized-fabric/26.3/baritone-unoptimized-fabric-26.3.jar
local-maven/cabaletta/baritone-unoptimized-fabric/26.3/baritone-unoptimized-fabric-26.3.pom
local-maven/cabaletta/baritone-unoptimized-fabric/26.3/fabric-tasks.txt
local-maven/cabaletta/baritone-unoptimized-fabric/maven-metadata.xml

## 4. gradle projects -Ptarget=all (配置期) [RUNNER]
>>> [RUNNER] projects-cfg :: timeout 600s :: ./gradlew projects -Ptarget=all -Pbaritone.repo=file:///home/runner/work/altoclef-multiversion/altoclef-multiversion/local-maven --no-daemon --stacktrace
WARNING: A restricted method in java.lang.System has been called
WARNING: java.lang.System::load has been called by net.rubygrapefruit.platform.internal.NativeLibraryLoader in an unnamed module (file:/home/runner/.gradle/wrapper/dists/gradle-9.8.0-bin/3m7h6ceboy5k31n8kzwzuxssm/gradle-9.8.0/lib/native-platform-0.22-milestone-29.jar)
WARNING: Use --enable-native-access=ALL-UNNAMED to avoid a warning for callers in this module
WARNING: Restricted methods will be blocked in a future release unless native access is enabled

To honour the JVM settings for this build a single-use Daemon process will be forked. For more on this, please refer to https://docs.gradle.org/9.8.0/userguide/gradle_daemon.html#sec:disabling_the_daemon in the Gradle documentation.
Daemon will be stopped at the end of the build 
> Task :remap:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :preprocessor:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :preprocessor:pluginDescriptors
> Task :preprocessor:processResources
> Task :remap:compileKotlin FROM-CACHE
> Task :remap:compileJava NO-SOURCE
> Task :remap:processResources NO-SOURCE
> Task :remap:classes UP-TO-DATE
> Task :remap:jar
> Task :preprocessor:compileKotlin FROM-CACHE
> Task :preprocessor:compileJava NO-SOURCE
> Task :preprocessor:compileGroovy NO-SOURCE
> Task :preprocessor:classes
> Task :preprocessor:jar

> Configure project :1.21.1
Fabric Loom: 1.19.7

> Configure project :1.21.4
Fabric Loom: 1.19.7
Failed to parse fabric.mod.json: /home/runner/work/altoclef-multiversion/altoclef-multiversion/src/main/resources/fabric.mod.json
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.3
Fabric Loom: 1.19.7
Build file '/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle': line 422
Properties should be assigned using the 'propName = value' syntax. Setting a property via the Gradle-generated 'propName value' or 'propName(value)' syntax in Groovy DSL has been deprecated. This is scheduled to be removed in Gradle 10. Use assignment ('duplicatesStrategy = <value>') instead. Consult the upgrading guide for further information: https://docs.gradle.org/9.8.0/userguide/upgrading_version_8.html#groovy_space_assignment_syntax
	at org.gradle.internal.instantiation.generator.AsmBackedClassGenerator.logGroovySpaceAssignmentDeprecation(AsmBackedClassGenerator.java:264)
	at org.gradle.api.internal.file.copy.CopySpecWrapper_Decorated.duplicatesStrategy(Unknown Source)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19$_closure40.doCall$original(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:422)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19$_closure40.doCall(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at groovy.lang.Closure.call(Closure.java:433)
	at groovy.lang.Closure.call(Closure.java:422)
	at org.gradle.util.internal.ClosureBackedAction.execute(ClosureBackedAction.java:73)
	at org.gradle.api.internal.file.copy.DefaultCopySpec.from(DefaultCopySpec.java:170)
	at org.gradle.api.tasks.AbstractCopyTask.from(AbstractCopyTask.java:321)
	at org.gradle.api.tasks.AbstractCopyTask.from(AbstractCopyTask.java:71)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at org.gradle.internal.extensibility.ExtensibleDynamicObject.doTryInvokeMethod(ExtensibleDynamicObject.java:345)
	at org.gradle.internal.extensibility.ExtensibleDynamicObject.tryInvokeMethod(ExtensibleDynamicObject.java:394)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19.doCall$original(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:421)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19.doCall(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at groovy.lang.Closure.call(Closure.java:433)
	at groovy.lang.Closure.call(Closure.java:422)
	at org.gradle.util.internal.ClosureBackedAction.execute(ClosureBackedAction.java:73)
	at org.gradle.util.internal.ConfigureUtil.configureTarget(ConfigureUtil.java:166)
	at org.gradle.util.internal.ConfigureUtil.configureSelf(ConfigureUtil.java:142)
	at org.gradle.api.internal.AbstractTask.configure(AbstractTask.java:726)
	at org.gradle.api.DefaultTask.configure(DefaultTask.java:323)
	at org.gradle.api.DefaultTask.configure(DefaultTask.java:47)
	at org.gradle.util.internal.ConfigureUtil.configure(ConfigureUtil.java:105)
	at org.gradle.util.internal.ConfigureUtil$WrappedConfigureAction.execute(ConfigureUtil.java:178)
	at org.gradle.api.internal.DefaultMutationGuard$1.execute(DefaultMutationGuard.java:66)
	at org.gradle.api.internal.DefaultMutationGuard$1.execute(DefaultMutationGuard.java:66)
	at org.gradle.api.internal.DefaultNamedDomainObjectCollection$ExistingNamedDomainObjectProvider.configure(DefaultNamedDomainObjectCollection.java:910)
	at org.gradle.api.internal.tasks.DefaultTaskCollection$ExistingTaskProvider.configure(DefaultTaskCollection.java:217)
	at org.gradle.api.internal.DefaultNamedDomainObjectCollection.named(DefaultNamedDomainObjectCollection.java:398)
	at org.gradle.api.internal.tasks.DefaultTaskCollection.named(DefaultTaskCollection.java:134)
	at org.gradle.api.internal.tasks.DefaultTaskCollection.named(DefaultTaskCollection.java:47)
	at org.gradle.api.internal.tasks.DefaultTaskContainer_Decorated.named(Unknown Source)
	at build_21eacjo5m35ttqypzj44x740m.run(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:406)
	at org.gradle.groovy.scripts.internal.DefaultScriptRunnerFactory$ScriptRunnerImpl.run(DefaultScriptRunnerFactory.java:91)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.lambda$apply$1(DefaultScriptPluginFactory.java:141)
	at org.gradle.configuration.ProjectScriptTarget.addConfiguration(ProjectScriptTarget.java:79)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.apply(DefaultScriptPluginFactory.java:144)
	at org.gradle.configuration.BuildOperationScriptPlugin$1.run(BuildOperationScriptPlugin.java:68)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.BuildOperationScriptPlugin.lambda$apply$0(BuildOperationScriptPlugin.java:65)
	at org.gradle.internal.code.DefaultUserCodeApplicationContext.apply(DefaultUserCodeApplicationContext.java:44)
	at org.gradle.configuration.BuildOperationScriptPlugin.apply(BuildOperationScriptPlugin.java:65)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:46)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:27)
	at org.gradle.configuration.project.ConfigureActionsProjectEvaluator.evaluate(ConfigureActionsProjectEvaluator.java:35)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.lambda$run$0(LifecycleProjectEvaluator.java:109)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.run(LifecycleProjectEvaluator.java:100)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.project.LifecycleProjectEvaluator.evaluate(LifecycleProjectEvaluator.java:72)
	at org.gradle.api.internal.project.DefaultProject.evaluateUnchecked(DefaultProject.java:773)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$1(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$withProjectLock$0(DefaultProjectState.java:234)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$runAndReleaseLocks$0(DefaultWorkerLeaseService.java:296)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAndReleaseLocks(DefaultWorkerLeaseService.java:294)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocksAcquired(DefaultWorkerLeaseService.java:290)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$withReplacedLocks$0(DefaultWorkerLeaseService.java:446)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$withoutLocks$0(DefaultWorkerLeaseService.java:375)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withoutLocks(DefaultWorkerLeaseService.java:373)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withReplacedLocks(DefaultWorkerLeaseService.java:445)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:257)
	at org.gradle.api.internal.project.DefaultProjectState.withProjectLock(DefaultProjectState.java:233)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$0(ProjectLifecycleController.java:96)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$maybeTransitionIfNotCurrentlyTransitioning$0(StateTransitionController.java:257)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.maybeTransitionIfNotCurrentlyTransitioning(StateTransitionController.java:253)
	at org.gradle.api.internal.project.ProjectLifecycleController.ensureSelfConfigured(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.ensureConfigured(DefaultProjectState.java:190)
	at org.gradle.api.internal.project.DefaultProject.evaluationDependsOn(DefaultProject.java:851)
	at org.gradle.api.internal.project.DefaultProject.evaluationDependsOn(DefaultProject.java:843)
	at org.gradle.api.internal.project.MutableStateAccessAwareProject.evaluationDependsOn(MutableStateAccessAwareProject.java:727)
	at com.replaymod.gradle.preprocess.PreprocessPlugin.apply(PreprocessPlugin.kt:106)
	at com.replaymod.gradle.preprocess.PreprocessPlugin.apply(PreprocessPlugin.kt:24)
	at org.gradle.api.internal.plugins.ImperativeOnlyPluginTarget.applyImperative(ImperativeOnlyPluginTarget.java:54)
	at org.gradle.api.internal.plugins.RuleBasedPluginTarget.applyImperative(RuleBasedPluginTarget.java:52)
	at org.gradle.api.internal.plugins.DefaultPluginManager.addPlugin(DefaultPluginManager.java:191)
	at org.gradle.api.internal.plugins.DefaultPluginManager.access$200(DefaultPluginManager.java:53)
	at org.gradle.api.internal.plugins.DefaultPluginManager$AddPluginBuildOperation.run(DefaultPluginManager.java:286)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.api.internal.plugins.DefaultPluginManager.lambda$doApply$0(DefaultPluginManager.java:170)
	at org.gradle.internal.code.DefaultUserCodeApplicationContext.apply(DefaultUserCodeApplicationContext.java:44)
	at org.gradle.api.internal.plugins.DefaultPluginManager.doApply(DefaultPluginManager.java:169)
	at org.gradle.api.internal.plugins.DefaultPluginManager.apply(DefaultPluginManager.java:148)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction.applyType(DefaultObjectConfigurationAction.java:162)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction.access$200(DefaultObjectConfigurationAction.java:44)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction$3.run(DefaultObjectConfigurationAction.java:99)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction.execute(DefaultObjectConfigurationAction.java:185)
	at org.gradle.api.internal.project.AbstractPluginAware.apply(AbstractPluginAware.java:49)
	at org.gradle.api.internal.project.DefaultProject.apply(DefaultProject.java:1480)
	at org.gradle.api.internal.project.ProjectScript.apply(ProjectScript.java:37)
	at build_21eacjo5m35ttqypzj44x740m.run(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:66)
	at org.gradle.groovy.scripts.internal.DefaultScriptRunnerFactory$ScriptRunnerImpl.run(DefaultScriptRunnerFactory.java:91)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.lambda$apply$1(DefaultScriptPluginFactory.java:141)
	at org.gradle.configuration.ProjectScriptTarget.addConfiguration(ProjectScriptTarget.java:79)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.apply(DefaultScriptPluginFactory.java:144)
	at org.gradle.configuration.BuildOperationScriptPlugin$1.run(BuildOperationScriptPlugin.java:68)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.BuildOperationScriptPlugin.lambda$apply$0(BuildOperationScriptPlugin.java:65)
	at org.gradle.internal.code.DefaultUserCodeApplicationContext.apply(DefaultUserCodeApplicationContext.java:44)
	at org.gradle.configuration.BuildOperationScriptPlugin.apply(BuildOperationScriptPlugin.java:65)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:46)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:27)
	at org.gradle.configuration.project.ConfigureActionsProjectEvaluator.evaluate(ConfigureActionsProjectEvaluator.java:35)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.lambda$run$0(LifecycleProjectEvaluator.java:109)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.run(LifecycleProjectEvaluator.java:100)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.project.LifecycleProjectEvaluator.evaluate(LifecycleProjectEvaluator.java:72)
	at org.gradle.api.internal.project.DefaultProject.evaluateUnchecked(DefaultProject.java:773)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$1(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$withProjectLock$0(DefaultProjectState.java:234)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$runAndReleaseLocks$0(DefaultWorkerLeaseService.java:296)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAndReleaseLocks(DefaultWorkerLeaseService.java:294)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocksAcquired(DefaultWorkerLeaseService.java:290)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$withReplacedLocks$0(DefaultWorkerLeaseService.java:446)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withoutLocks(DefaultWorkerLeaseService.java:368)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withReplacedLocks(DefaultWorkerLeaseService.java:445)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:257)
	at org.gradle.api.internal.project.DefaultProjectState.withProjectLock(DefaultProjectState.java:233)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$0(ProjectLifecycleController.java:96)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$maybeTransitionIfNotCurrentlyTransitioning$0(StateTransitionController.java:257)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.maybeTransitionIfNotCurrentlyTransitioning(StateTransitionController.java:253)
	at org.gradle.api.internal.project.ProjectLifecycleController.ensureSelfConfigured(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.ensureConfigured(DefaultProjectState.java:190)
	at org.gradle.execution.TaskPathProjectEvaluator.configureHierarchy(TaskPathProjectEvaluator.java:79)
	at org.gradle.configuration.DefaultProjectsPreparer.prepareProjects(DefaultProjectsPreparer.java:52)
	at org.gradle.configuration.BuildTreePreparingProjectsPreparer.prepareProjects(BuildTreePreparingProjectsPreparer.java:65)
	at org.gradle.configuration.BuildOperationFiringProjectsPreparer$ConfigureBuild.run(BuildOperationFiringProjectsPreparer.java:52)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.BuildOperationFiringProjectsPreparer.prepareProjects(BuildOperationFiringProjectsPreparer.java:40)
	at org.gradle.initialization.VintageBuildModelController.lambda$prepareProjects$0(VintageBuildModelController.java:83)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$transitionIfNotPreviously$0(StateTransitionController.java:271)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.transitionIfNotPreviously(StateTransitionController.java:267)
	at org.gradle.initialization.VintageBuildModelController.prepareProjects(VintageBuildModelController.java:83)
	at org.gradle.initialization.VintageBuildModelController.prepareToScheduleTasks(VintageBuildModelController.java:70)
	at org.gradle.internal.build.DefaultBuildLifecycleController.lambda$prepareToScheduleTasks$0(DefaultBuildLifecycleController.java:185)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$maybeTransition$0(StateTransitionController.java:248)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.maybeTransition(StateTransitionController.java:244)
	at org.gradle.internal.build.DefaultBuildLifecycleController.prepareToScheduleTasks(DefaultBuildLifecycleController.java:183)
	at org.gradle.internal.buildtree.DefaultBuildTreeWorkPreparer.scheduleRequestedTasks(DefaultBuildTreeWorkPreparer.java:35)
	at org.gradle.internal.cc.impl.barrier.BarrierAwareBuildTreeWorkPreparer.scheduleRequestedTasks$lambda$0(BarrierAwareBuildTreeWorkPreparer.kt:34)
	at org.gradle.internal.cc.impl.barrier.VintageConfigurationTimeActionRunner.runConfigurationTimeAction(VintageConfigurationTimeActionRunner.kt:48)
	at org.gradle.internal.cc.impl.barrier.BarrierAwareBuildTreeWorkPreparer.scheduleRequestedTasks(BarrierAwareBuildTreeWorkPreparer.kt:33)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1$finalizedGraph$1.call(VintageBuildTreeWorkController.kt:37)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1$finalizedGraph$1.call(VintageBuildTreeWorkController.kt:37)
	at org.gradle.internal.Try.ofFailable(Try.java:46)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1.apply(VintageBuildTreeWorkController.kt:37)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1.apply(VintageBuildTreeWorkController.kt:36)
	at org.gradle.composite.internal.DefaultIncludedBuildTaskGraph.withNewWorkGraph(DefaultIncludedBuildTaskGraph.java:115)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController.scheduleAndRunRequestedTasks(VintageBuildTreeWorkController.kt:36)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.lambda$scheduleAndRunTasks$0(DefaultBuildTreeLifecycleController.java:79)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.lambda$runBuild$0(DefaultBuildTreeLifecycleController.java:159)
	at org.gradle.internal.model.StateTransitionController.lambda$transition$2(StateTransitionController.java:227)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.lambda$transition$1(StateTransitionController.java:227)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:45)
	at org.gradle.internal.model.StateTransitionController.transition(StateTransitionController.java:227)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.runBuild(DefaultBuildTreeLifecycleController.java:156)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.scheduleAndRunTasks(DefaultBuildTreeLifecycleController.java:79)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.scheduleAndRunTasks(DefaultBuildTreeLifecycleController.java:74)
	at org.gradle.tooling.internal.provider.ExecuteBuildActionRunner.run(ExecuteBuildActionRunner.java:31)
	at org.gradle.launcher.exec.ChainingBuildActionRunner.run(ChainingBuildActionRunner.java:35)
	at org.gradle.internal.buildtree.ProblemReportingBuildActionRunner.run(ProblemReportingBuildActionRunner.java:55)
	at org.gradle.launcher.exec.BuildOutcomeReportingBuildActionRunner.run(BuildOutcomeReportingBuildActionRunner.java:83)
	at org.gradle.tooling.internal.provider.FileSystemWatchingBuildActionRunner.run(FileSystemWatchingBuildActionRunner.java:118)
	at org.gradle.launcher.exec.BuildCompletionNotifyingBuildActionRunner.run(BuildCompletionNotifyingBuildActionRunner.java:64)
	at org.gradle.launcher.exec.RootBuildLifecycleBuildActionExecutor.lambda$execute$0(RootBuildLifecycleBuildActionExecutor.java:99)
	at org.gradle.composite.internal.DefaultRootBuildState.run(DefaultRootBuildState.java:119)
	at org.gradle.launcher.exec.RootBuildLifecycleBuildActionExecutor.execute(RootBuildLifecycleBuildActionExecutor.java:99)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.runBuildTreeLifecycle(DefaultBuildTreeActionExecutor.java:132)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.access$200(DefaultBuildTreeActionExecutor.java:54)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor$2.call(DefaultBuildTreeActionExecutor.java:104)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor$2.call(DefaultBuildTreeActionExecutor.java:99)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:210)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:205)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:54)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.runAsBuildOperation(DefaultBuildTreeActionExecutor.java:99)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.lambda$runBuildTreeAction$0(DefaultBuildTreeActionExecutor.java:93)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$runAndReleaseLocks$0(DefaultWorkerLeaseService.java:296)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAndReleaseLocks(DefaultWorkerLeaseService.java:294)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocksAcquired(DefaultWorkerLeaseService.java:290)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocks(DefaultWorkerLeaseService.java:282)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAsWorkerThread(DefaultWorkerLeaseService.java:132)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.runBuildTreeAction(DefaultBuildTreeActionExecutor.java:93)
	at org.gradle.tooling.internal.provider.continuous.ContinuousBuildActionExecutor.execute(ContinuousBuildActionExecutor.java:111)
	at org.gradle.tooling.internal.provider.SubscribableBuildActionExecutor.execute(SubscribableBuildActionExecutor.java:64)
	at org.gradle.internal.session.DefaultBuildSessionContext.execute(DefaultBuildSessionContext.java:46)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor$ActionImpl.apply(BuildSessionLifecycleBuildActionExecutor.java:106)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor$ActionImpl.apply(BuildSessionLifecycleBuildActionExecutor.java:94)
	at org.gradle.internal.session.BuildSessionState.run(BuildSessionState.java:73)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor.execute(BuildSessionLifecycleBuildActionExecutor.java:67)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor.execute(BuildSessionLifecycleBuildActionExecutor.java:45)
	at org.gradle.internal.buildprocess.execution.StartParamsValidatingActionExecutor.execute(StartParamsValidatingActionExecutor.java:57)
	at org.gradle.internal.buildprocess.execution.StartParamsValidatingActionExecutor.execute(StartParamsValidatingActionExecutor.java:32)
	at org.gradle.internal.buildprocess.execution.SessionFailureReportingActionExecutor.execute(SessionFailureReportingActionExecutor.java:51)
	at org.gradle.internal.buildprocess.execution.SessionFailureReportingActionExecutor.execute(SessionFailureReportingActionExecutor.java:39)
	at org.gradle.internal.buildprocess.execution.SetupLoggingActionExecutor.execute(SetupLoggingActionExecutor.java:47)
	at org.gradle.internal.buildprocess.execution.SetupLoggingActionExecutor.execute(SetupLoggingActionExecutor.java:31)
	at org.gradle.launcher.daemon.server.exec.ExecuteBuild.doBuild(ExecuteBuild.java:70)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.WatchForDisconnection.execute(WatchForDisconnection.java:39)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.ResetDeprecationLogger.execute(ResetDeprecationLogger.java:29)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.RequestStopIfSingleUsedDaemon.execute(RequestStopIfSingleUsedDaemon.java:35)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.ForwardClientInput.lambda$execute$0(ForwardClientInput.java:40)
	at org.gradle.internal.daemon.clientinput.ClientInputForwarder.forwardInput(ClientInputForwarder.java:80)
	at org.gradle.launcher.daemon.server.exec.ForwardClientInput.execute(ForwardClientInput.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.LogAndCheckHealth.execute(LogAndCheckHealth.java:53)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.ApplyClientEnvironmentVariables.doBuild(ApplyClientEnvironmentVariables.java:82)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.LogToClient.doBuild(LogToClient.java:63)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.EstablishBuildEnvironment.doBuild(EstablishBuildEnvironment.java:74)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.StartBuildOrRespondWithBusy$1.run(StartBuildOrRespondWithBusy.java:52)
	at org.gradle.launcher.daemon.server.DaemonStateCoordinator.lambda$runCommand$0(DaemonStateCoordinator.java:321)
	at org.gradle.internal.concurrent.ExecutorPolicy$CatchAndRecordFailures.onExecute(ExecutorPolicy.java:65)
	at org.gradle.internal.concurrent.AbstractManagedExecutor$1.run(AbstractManagedExecutor.java:47)
	at java.base/java.util.concurrent.ThreadPoolExecutor.runWorker(ThreadPoolExecutor.java:1090)
	at java.base/java.util.concurrent.ThreadPoolExecutor$Worker.run(ThreadPoolExecutor.java:614)
	at java.base/java.lang.Thread.run(Thread.java:1474)
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.
duplicate input class net/fabricmc/fabric/mixin/tag/package-info, from /home/runner/.gradle/caches/modules-2/files-2.1/net.fabricmc.fabric-api/fabric-convention-tags-v2/2.12.0+c3656daa19/15d1c28521897a305d7cca2d2c78ecd4ff02bd46/fabric-convention-tags-v2-2.12.0+c3656daa19.jar and /home/runner/.gradle/caches/modules-2/files-2.1/net.fabricmc.fabric-api/fabric-tag-api-v1/1.3.1+1eb36c0719/1bf87cb97360251988e24a68907157a5c5f6636e/fabric-tag-api-v1-1.3.1+1eb36c0719.jar

> Configure project :1.21.1
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.10
Fabric Loom: 1.19.7

> Configure project :1.21.5
Fabric Loom: 1.19.7
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.8
Fabric Loom: 1.19.7
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.10
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.11
Fabric Loom: 1.19.7
[T] 1.21.11: mappings ← loom 原生 Dependency loom:mappings:layered+hash.2198（由 loom 本地 maven 生成，不走远程）

Cannot remap modifiers because it does not exist in any of the targets [] or their parents.

> Configure project :1.21.11
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :26.1
Fabric Loom: 1.19.7
[T] 26.1: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.1: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.1: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）

> Configure project :26.2
Fabric Loom: 1.19.7
[T] 26.2: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.2: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.2: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）

> Configure project :26.3
Fabric Loom: 1.19.7
[T] 26.3: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.3: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.3: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）

> Task :projects

Projects:

------------------------------------------------------------
Root project 'altoclef'
------------------------------------------------------------

Location: /home/runner/work/altoclef-multiversion/altoclef-multiversion

Project hierarchy:

Root project 'altoclef'
+--- Project ':1.21.1'
+--- Project ':1.21.10'
+--- Project ':1.21.11'
+--- Project ':1.21.3'
+--- Project ':1.21.4'
+--- Project ':1.21.5'
+--- Project ':1.21.8'
+--- Project ':26.1'
+--- Project ':26.2'
+--- Project ':26.3'
\--- Project ':universal'

Project locations:

project ':1.21.1' - /versions/1.21.1
project ':1.21.10' - /versions/1.21.10
project ':1.21.11' - /versions/1.21.11
project ':1.21.3' - /versions/1.21.3
project ':1.21.4' - /versions/1.21.4
project ':1.21.5' - /versions/1.21.5
project ':1.21.8' - /versions/1.21.8
project ':26.1' - /versions/26.1
project ':26.2' - /versions/26.2
project ':26.3' - /versions/26.3
project ':universal' - /universal

Included builds:

+--- Included build ':preprocessor'
\--- Included build ':remap'

To see a list of the tasks of a project, run gradlew <project-path>:tasks
For example, try running gradlew :1.21.1:tasks
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run_2-1797286412425.json

[Incubating] Problems report is available at: file:///home/runner/work/altoclef-multiversion/altoclef-multiversion/build/reports/problems/problems-report.html

BUILD SUCCESSFUL in 37s
7 actionable tasks: 5 executed, 2 from cache
Consider enabling configuration cache to speed up this build: https://docs.gradle.org/9.8.0/userguide/configuration_cache_enabling.html
projects-cfg_DONE (rc=0)

## 4b. 1.21.11 mappings 配置 + loom 扩展探测 [RUNNER]
[PROBE-MAP] dir /home/runner/.gradle/caches/fabric-loom/minecraftMaven/loom/mappings -> layered+hash.1927168949 layered+hash.253056520 
[PROBE-MAP] dir .gradle/loom-cache/minecraftMaven/loom/mappings -> 
[PROBE-MAP] dir .gradle/loom-cache/remapped_mods/loom/mappings -> 
>>> [RUNNER] mappings-1.21.11 :: timeout 600s :: ./gradlew help -Ptarget=legacy -Pbaritone.repo=file:///home/runner/work/altoclef-multiversion/altoclef-multiversion/local-maven --no-daemon --stacktrace -I diag/probe-mappings.gradle
WARNING: A restricted method in java.lang.System has been called
WARNING: java.lang.System::load has been called by net.rubygrapefruit.platform.internal.NativeLibraryLoader in an unnamed module (file:/home/runner/.gradle/wrapper/dists/gradle-9.8.0-bin/3m7h6ceboy5k31n8kzwzuxssm/gradle-9.8.0/lib/native-platform-0.22-milestone-29.jar)
WARNING: Use --enable-native-access=ALL-UNNAMED to avoid a warning for callers in this module
WARNING: Restricted methods will be blocked in a future release unless native access is enabled

To honour the JVM settings for this build a single-use Daemon process will be forked. For more on this, please refer to https://docs.gradle.org/9.8.0/userguide/gradle_daemon.html#sec:disabling_the_daemon in the Gradle documentation.
Daemon will be stopped at the end of the build 
[PROBE-MAP] :1.21.11 not included
> Task :remap:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :preprocessor:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :preprocessor:pluginDescriptors UP-TO-DATE
> Task :preprocessor:processResources UP-TO-DATE
> Task :remap:compileKotlin UP-TO-DATE
> Task :remap:compileJava NO-SOURCE
> Task :remap:processResources NO-SOURCE
> Task :remap:classes UP-TO-DATE
> Task :remap:jar UP-TO-DATE
> Task :preprocessor:compileKotlin UP-TO-DATE
> Task :preprocessor:compileJava NO-SOURCE
> Task :preprocessor:compileGroovy NO-SOURCE
> Task :preprocessor:classes UP-TO-DATE
> Task :preprocessor:jar UP-TO-DATE

> Configure project :
[PROBE-MAP] :1.21.11 not included

> Configure project :1.21.4
Fabric Loom: 1.19.7
Failed to parse fabric.mod.json: /home/runner/work/altoclef-multiversion/altoclef-multiversion/src/main/resources/fabric.mod.json
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.3
Fabric Loom: 1.19.7
Build file '/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle': line 422
Properties should be assigned using the 'propName = value' syntax. Setting a property via the Gradle-generated 'propName value' or 'propName(value)' syntax in Groovy DSL has been deprecated. This is scheduled to be removed in Gradle 10. Use assignment ('duplicatesStrategy = <value>') instead. Consult the upgrading guide for further information: https://docs.gradle.org/9.8.0/userguide/upgrading_version_8.html#groovy_space_assignment_syntax
	at org.gradle.internal.instantiation.generator.AsmBackedClassGenerator.logGroovySpaceAssignmentDeprecation(AsmBackedClassGenerator.java:264)
	at org.gradle.api.internal.file.copy.CopySpecWrapper_Decorated.duplicatesStrategy(Unknown Source)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19$_closure40.doCall$original(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:422)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19$_closure40.doCall(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at groovy.lang.Closure.call(Closure.java:433)
	at groovy.lang.Closure.call(Closure.java:422)
	at org.gradle.util.internal.ClosureBackedAction.execute(ClosureBackedAction.java:73)
	at org.gradle.api.internal.file.copy.DefaultCopySpec.from(DefaultCopySpec.java:170)
	at org.gradle.api.tasks.AbstractCopyTask.from(AbstractCopyTask.java:321)
	at org.gradle.api.tasks.AbstractCopyTask.from(AbstractCopyTask.java:71)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at org.gradle.internal.extensibility.ExtensibleDynamicObject.doTryInvokeMethod(ExtensibleDynamicObject.java:345)
	at org.gradle.internal.extensibility.ExtensibleDynamicObject.tryInvokeMethod(ExtensibleDynamicObject.java:394)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19.doCall$original(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:421)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19.doCall(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at groovy.lang.Closure.call(Closure.java:433)
	at groovy.lang.Closure.call(Closure.java:422)
	at org.gradle.util.internal.ClosureBackedAction.execute(ClosureBackedAction.java:73)
	at org.gradle.util.internal.ConfigureUtil.configureTarget(ConfigureUtil.java:166)
	at org.gradle.util.internal.ConfigureUtil.configureSelf(ConfigureUtil.java:142)
	at org.gradle.api.internal.AbstractTask.configure(AbstractTask.java:726)
	at org.gradle.api.DefaultTask.configure(DefaultTask.java:323)
	at org.gradle.api.DefaultTask.configure(DefaultTask.java:47)
	at org.gradle.util.internal.ConfigureUtil.configure(ConfigureUtil.java:105)
	at org.gradle.util.internal.ConfigureUtil$WrappedConfigureAction.execute(ConfigureUtil.java:178)
	at org.gradle.api.internal.DefaultMutationGuard$1.execute(DefaultMutationGuard.java:66)
	at org.gradle.api.internal.DefaultMutationGuard$1.execute(DefaultMutationGuard.java:66)
	at org.gradle.api.internal.DefaultNamedDomainObjectCollection$ExistingNamedDomainObjectProvider.configure(DefaultNamedDomainObjectCollection.java:910)
	at org.gradle.api.internal.tasks.DefaultTaskCollection$ExistingTaskProvider.configure(DefaultTaskCollection.java:217)
	at org.gradle.api.internal.DefaultNamedDomainObjectCollection.named(DefaultNamedDomainObjectCollection.java:398)
	at org.gradle.api.internal.tasks.DefaultTaskCollection.named(DefaultTaskCollection.java:134)
	at org.gradle.api.internal.tasks.DefaultTaskCollection.named(DefaultTaskCollection.java:47)
	at org.gradle.api.internal.tasks.DefaultTaskContainer_Decorated.named(Unknown Source)
	at build_21eacjo5m35ttqypzj44x740m.run(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:406)
	at org.gradle.groovy.scripts.internal.DefaultScriptRunnerFactory$ScriptRunnerImpl.run(DefaultScriptRunnerFactory.java:91)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.lambda$apply$1(DefaultScriptPluginFactory.java:141)
	at org.gradle.configuration.ProjectScriptTarget.addConfiguration(ProjectScriptTarget.java:79)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.apply(DefaultScriptPluginFactory.java:144)
	at org.gradle.configuration.BuildOperationScriptPlugin$1.run(BuildOperationScriptPlugin.java:68)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.BuildOperationScriptPlugin.lambda$apply$0(BuildOperationScriptPlugin.java:65)
	at org.gradle.internal.code.DefaultUserCodeApplicationContext.apply(DefaultUserCodeApplicationContext.java:44)
	at org.gradle.configuration.BuildOperationScriptPlugin.apply(BuildOperationScriptPlugin.java:65)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:46)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:27)
	at org.gradle.configuration.project.ConfigureActionsProjectEvaluator.evaluate(ConfigureActionsProjectEvaluator.java:35)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.lambda$run$0(LifecycleProjectEvaluator.java:109)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.run(LifecycleProjectEvaluator.java:100)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.project.LifecycleProjectEvaluator.evaluate(LifecycleProjectEvaluator.java:72)
	at org.gradle.api.internal.project.DefaultProject.evaluateUnchecked(DefaultProject.java:773)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$1(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$withProjectLock$0(DefaultProjectState.java:234)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$runAndReleaseLocks$0(DefaultWorkerLeaseService.java:296)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAndReleaseLocks(DefaultWorkerLeaseService.java:294)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocksAcquired(DefaultWorkerLeaseService.java:290)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$withReplacedLocks$0(DefaultWorkerLeaseService.java:446)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$withoutLocks$0(DefaultWorkerLeaseService.java:375)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withoutLocks(DefaultWorkerLeaseService.java:373)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withReplacedLocks(DefaultWorkerLeaseService.java:445)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:257)
	at org.gradle.api.internal.project.DefaultProjectState.withProjectLock(DefaultProjectState.java:233)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$0(ProjectLifecycleController.java:96)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$maybeTransitionIfNotCurrentlyTransitioning$0(StateTransitionController.java:257)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.maybeTransitionIfNotCurrentlyTransitioning(StateTransitionController.java:253)
	at org.gradle.api.internal.project.ProjectLifecycleController.ensureSelfConfigured(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.ensureConfigured(DefaultProjectState.java:190)
	at org.gradle.api.internal.project.DefaultProject.evaluationDependsOn(DefaultProject.java:851)
	at org.gradle.api.internal.project.DefaultProject.evaluationDependsOn(DefaultProject.java:843)
	at org.gradle.api.internal.project.MutableStateAccessAwareProject.evaluationDependsOn(MutableStateAccessAwareProject.java:727)
	at com.replaymod.gradle.preprocess.PreprocessPlugin.apply(PreprocessPlugin.kt:106)
	at com.replaymod.gradle.preprocess.PreprocessPlugin.apply(PreprocessPlugin.kt:24)
	at org.gradle.api.internal.plugins.ImperativeOnlyPluginTarget.applyImperative(ImperativeOnlyPluginTarget.java:54)
	at org.gradle.api.internal.plugins.RuleBasedPluginTarget.applyImperative(RuleBasedPluginTarget.java:52)
	at org.gradle.api.internal.plugins.DefaultPluginManager.addPlugin(DefaultPluginManager.java:191)
	at org.gradle.api.internal.plugins.DefaultPluginManager.access$200(DefaultPluginManager.java:53)
	at org.gradle.api.internal.plugins.DefaultPluginManager$AddPluginBuildOperation.run(DefaultPluginManager.java:286)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.api.internal.plugins.DefaultPluginManager.lambda$doApply$0(DefaultPluginManager.java:170)
	at org.gradle.internal.code.DefaultUserCodeApplicationContext.apply(DefaultUserCodeApplicationContext.java:44)
	at org.gradle.api.internal.plugins.DefaultPluginManager.doApply(DefaultPluginManager.java:169)
	at org.gradle.api.internal.plugins.DefaultPluginManager.apply(DefaultPluginManager.java:148)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction.applyType(DefaultObjectConfigurationAction.java:162)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction.access$200(DefaultObjectConfigurationAction.java:44)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction$3.run(DefaultObjectConfigurationAction.java:99)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction.execute(DefaultObjectConfigurationAction.java:185)
	at org.gradle.api.internal.project.AbstractPluginAware.apply(AbstractPluginAware.java:49)
	at org.gradle.api.internal.project.DefaultProject.apply(DefaultProject.java:1480)
	at org.gradle.api.internal.project.ProjectScript.apply(ProjectScript.java:37)
	at build_21eacjo5m35ttqypzj44x740m.run(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:66)
	at org.gradle.groovy.scripts.internal.DefaultScriptRunnerFactory$ScriptRunnerImpl.run(DefaultScriptRunnerFactory.java:91)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.lambda$apply$1(DefaultScriptPluginFactory.java:141)
	at org.gradle.configuration.ProjectScriptTarget.addConfiguration(ProjectScriptTarget.java:79)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.apply(DefaultScriptPluginFactory.java:144)
	at org.gradle.configuration.BuildOperationScriptPlugin$1.run(BuildOperationScriptPlugin.java:68)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.BuildOperationScriptPlugin.lambda$apply$0(BuildOperationScriptPlugin.java:65)
	at org.gradle.internal.code.DefaultUserCodeApplicationContext.apply(DefaultUserCodeApplicationContext.java:44)
	at org.gradle.configuration.BuildOperationScriptPlugin.apply(BuildOperationScriptPlugin.java:65)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:46)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:27)
	at org.gradle.configuration.project.ConfigureActionsProjectEvaluator.evaluate(ConfigureActionsProjectEvaluator.java:35)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.lambda$run$0(LifecycleProjectEvaluator.java:109)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.run(LifecycleProjectEvaluator.java:100)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.project.LifecycleProjectEvaluator.evaluate(LifecycleProjectEvaluator.java:72)
	at org.gradle.api.internal.project.DefaultProject.evaluateUnchecked(DefaultProject.java:773)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$1(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$withProjectLock$0(DefaultProjectState.java:234)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$runAndReleaseLocks$0(DefaultWorkerLeaseService.java:296)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAndReleaseLocks(DefaultWorkerLeaseService.java:294)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocksAcquired(DefaultWorkerLeaseService.java:290)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$withReplacedLocks$0(DefaultWorkerLeaseService.java:446)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withoutLocks(DefaultWorkerLeaseService.java:368)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withReplacedLocks(DefaultWorkerLeaseService.java:445)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:257)
	at org.gradle.api.internal.project.DefaultProjectState.withProjectLock(DefaultProjectState.java:233)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$0(ProjectLifecycleController.java:96)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$maybeTransitionIfNotCurrentlyTransitioning$0(StateTransitionController.java:257)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.maybeTransitionIfNotCurrentlyTransitioning(StateTransitionController.java:253)
	at org.gradle.api.internal.project.ProjectLifecycleController.ensureSelfConfigured(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.ensureConfigured(DefaultProjectState.java:190)
	at org.gradle.execution.TaskPathProjectEvaluator.configureHierarchy(TaskPathProjectEvaluator.java:79)
	at org.gradle.configuration.DefaultProjectsPreparer.prepareProjects(DefaultProjectsPreparer.java:52)
	at org.gradle.configuration.BuildTreePreparingProjectsPreparer.prepareProjects(BuildTreePreparingProjectsPreparer.java:65)
	at org.gradle.configuration.BuildOperationFiringProjectsPreparer$ConfigureBuild.run(BuildOperationFiringProjectsPreparer.java:52)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.BuildOperationFiringProjectsPreparer.prepareProjects(BuildOperationFiringProjectsPreparer.java:40)
	at org.gradle.initialization.VintageBuildModelController.lambda$prepareProjects$0(VintageBuildModelController.java:83)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$transitionIfNotPreviously$0(StateTransitionController.java:271)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.transitionIfNotPreviously(StateTransitionController.java:267)
	at org.gradle.initialization.VintageBuildModelController.prepareProjects(VintageBuildModelController.java:83)
	at org.gradle.initialization.VintageBuildModelController.prepareToScheduleTasks(VintageBuildModelController.java:70)
	at org.gradle.internal.build.DefaultBuildLifecycleController.lambda$prepareToScheduleTasks$0(DefaultBuildLifecycleController.java:185)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$maybeTransition$0(StateTransitionController.java:248)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.maybeTransition(StateTransitionController.java:244)
	at org.gradle.internal.build.DefaultBuildLifecycleController.prepareToScheduleTasks(DefaultBuildLifecycleController.java:183)
	at org.gradle.internal.buildtree.DefaultBuildTreeWorkPreparer.scheduleRequestedTasks(DefaultBuildTreeWorkPreparer.java:35)
	at org.gradle.internal.cc.impl.barrier.BarrierAwareBuildTreeWorkPreparer.scheduleRequestedTasks$lambda$0(BarrierAwareBuildTreeWorkPreparer.kt:34)
	at org.gradle.internal.cc.impl.barrier.VintageConfigurationTimeActionRunner.runConfigurationTimeAction(VintageConfigurationTimeActionRunner.kt:48)
	at org.gradle.internal.cc.impl.barrier.BarrierAwareBuildTreeWorkPreparer.scheduleRequestedTasks(BarrierAwareBuildTreeWorkPreparer.kt:33)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1$finalizedGraph$1.call(VintageBuildTreeWorkController.kt:37)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1$finalizedGraph$1.call(VintageBuildTreeWorkController.kt:37)
	at org.gradle.internal.Try.ofFailable(Try.java:46)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1.apply(VintageBuildTreeWorkController.kt:37)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1.apply(VintageBuildTreeWorkController.kt:36)
	at org.gradle.composite.internal.DefaultIncludedBuildTaskGraph.withNewWorkGraph(DefaultIncludedBuildTaskGraph.java:115)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController.scheduleAndRunRequestedTasks(VintageBuildTreeWorkController.kt:36)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.lambda$scheduleAndRunTasks$0(DefaultBuildTreeLifecycleController.java:79)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.lambda$runBuild$0(DefaultBuildTreeLifecycleController.java:159)
	at org.gradle.internal.model.StateTransitionController.lambda$transition$2(StateTransitionController.java:227)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.lambda$transition$1(StateTransitionController.java:227)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:45)
	at org.gradle.internal.model.StateTransitionController.transition(StateTransitionController.java:227)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.runBuild(DefaultBuildTreeLifecycleController.java:156)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.scheduleAndRunTasks(DefaultBuildTreeLifecycleController.java:79)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.scheduleAndRunTasks(DefaultBuildTreeLifecycleController.java:74)
	at org.gradle.tooling.internal.provider.ExecuteBuildActionRunner.run(ExecuteBuildActionRunner.java:31)
	at org.gradle.launcher.exec.ChainingBuildActionRunner.run(ChainingBuildActionRunner.java:35)
	at org.gradle.internal.buildtree.ProblemReportingBuildActionRunner.run(ProblemReportingBuildActionRunner.java:55)
	at org.gradle.launcher.exec.BuildOutcomeReportingBuildActionRunner.run(BuildOutcomeReportingBuildActionRunner.java:83)
	at org.gradle.tooling.internal.provider.FileSystemWatchingBuildActionRunner.run(FileSystemWatchingBuildActionRunner.java:118)
	at org.gradle.launcher.exec.BuildCompletionNotifyingBuildActionRunner.run(BuildCompletionNotifyingBuildActionRunner.java:64)
	at org.gradle.launcher.exec.RootBuildLifecycleBuildActionExecutor.lambda$execute$0(RootBuildLifecycleBuildActionExecutor.java:99)
	at org.gradle.composite.internal.DefaultRootBuildState.run(DefaultRootBuildState.java:119)
	at org.gradle.launcher.exec.RootBuildLifecycleBuildActionExecutor.execute(RootBuildLifecycleBuildActionExecutor.java:99)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.runBuildTreeLifecycle(DefaultBuildTreeActionExecutor.java:132)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.access$200(DefaultBuildTreeActionExecutor.java:54)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor$2.call(DefaultBuildTreeActionExecutor.java:104)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor$2.call(DefaultBuildTreeActionExecutor.java:99)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:210)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:205)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:54)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.runAsBuildOperation(DefaultBuildTreeActionExecutor.java:99)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.lambda$runBuildTreeAction$0(DefaultBuildTreeActionExecutor.java:93)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$runAndReleaseLocks$0(DefaultWorkerLeaseService.java:296)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAndReleaseLocks(DefaultWorkerLeaseService.java:294)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocksAcquired(DefaultWorkerLeaseService.java:290)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocks(DefaultWorkerLeaseService.java:282)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAsWorkerThread(DefaultWorkerLeaseService.java:132)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.runBuildTreeAction(DefaultBuildTreeActionExecutor.java:93)
	at org.gradle.tooling.internal.provider.continuous.ContinuousBuildActionExecutor.execute(ContinuousBuildActionExecutor.java:111)
	at org.gradle.tooling.internal.provider.SubscribableBuildActionExecutor.execute(SubscribableBuildActionExecutor.java:64)
	at org.gradle.internal.session.DefaultBuildSessionContext.execute(DefaultBuildSessionContext.java:46)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor$ActionImpl.apply(BuildSessionLifecycleBuildActionExecutor.java:106)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor$ActionImpl.apply(BuildSessionLifecycleBuildActionExecutor.java:94)
	at org.gradle.internal.session.BuildSessionState.run(BuildSessionState.java:73)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor.execute(BuildSessionLifecycleBuildActionExecutor.java:67)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor.execute(BuildSessionLifecycleBuildActionExecutor.java:45)
	at org.gradle.internal.buildprocess.execution.StartParamsValidatingActionExecutor.execute(StartParamsValidatingActionExecutor.java:57)
	at org.gradle.internal.buildprocess.execution.StartParamsValidatingActionExecutor.execute(StartParamsValidatingActionExecutor.java:32)
	at org.gradle.internal.buildprocess.execution.SessionFailureReportingActionExecutor.execute(SessionFailureReportingActionExecutor.java:51)
	at org.gradle.internal.buildprocess.execution.SessionFailureReportingActionExecutor.execute(SessionFailureReportingActionExecutor.java:39)
	at org.gradle.internal.buildprocess.execution.SetupLoggingActionExecutor.execute(SetupLoggingActionExecutor.java:47)
	at org.gradle.internal.buildprocess.execution.SetupLoggingActionExecutor.execute(SetupLoggingActionExecutor.java:31)
	at org.gradle.launcher.daemon.server.exec.ExecuteBuild.doBuild(ExecuteBuild.java:70)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.WatchForDisconnection.execute(WatchForDisconnection.java:39)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.ResetDeprecationLogger.execute(ResetDeprecationLogger.java:29)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.RequestStopIfSingleUsedDaemon.execute(RequestStopIfSingleUsedDaemon.java:35)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.ForwardClientInput.lambda$execute$0(ForwardClientInput.java:40)
	at org.gradle.internal.daemon.clientinput.ClientInputForwarder.forwardInput(ClientInputForwarder.java:80)
	at org.gradle.launcher.daemon.server.exec.ForwardClientInput.execute(ForwardClientInput.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.LogAndCheckHealth.execute(LogAndCheckHealth.java:53)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.ApplyClientEnvironmentVariables.doBuild(ApplyClientEnvironmentVariables.java:82)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.LogToClient.doBuild(LogToClient.java:63)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.EstablishBuildEnvironment.doBuild(EstablishBuildEnvironment.java:74)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.StartBuildOrRespondWithBusy$1.run(StartBuildOrRespondWithBusy.java:52)
	at org.gradle.launcher.daemon.server.DaemonStateCoordinator.lambda$runCommand$0(DaemonStateCoordinator.java:321)
	at org.gradle.internal.concurrent.ExecutorPolicy$CatchAndRecordFailures.onExecute(ExecutorPolicy.java:65)
	at org.gradle.internal.concurrent.AbstractManagedExecutor$1.run(AbstractManagedExecutor.java:47)
	at java.base/java.util.concurrent.ThreadPoolExecutor.runWorker(ThreadPoolExecutor.java:1090)
	at java.base/java.util.concurrent.ThreadPoolExecutor$Worker.run(ThreadPoolExecutor.java:614)
	at java.base/java.lang.Thread.run(Thread.java:1474)
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.1
Fabric Loom: 1.19.7
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.5
Fabric Loom: 1.19.7
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.8
Fabric Loom: 1.19.7
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.10
Fabric Loom: 1.19.7
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.11
Fabric Loom: 1.19.7
[T] 1.21.11: mappings ← loom 原生 Dependency loom:mappings:layered+hash.2198（由 loom 本地 maven 生成，不走远程）
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :26.1
Fabric Loom: 1.19.7
[T] 26.1: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.1: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.1: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）

> Configure project :26.2
Fabric Loom: 1.19.7
[T] 26.2: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.2: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.2: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）

> Configure project :26.3
Fabric Loom: 1.19.7
[T] 26.3: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.3: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.3: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[PROBE-MAP] mappings cfg=mappings deps=1
[PROBE-MAP]   dep class=org.gradle.api.internal.artifacts.dependencies.DefaultExternalModuleDependency_Decorated g=loom n=mappings v=layered+hash.253056520 str=loom:mappings:layered+hash.253056520
[PROBE-MAP] loom ext=net.fabricmc.loom.extension.LoomGradleExtensionImpl_Decorated
[PROBE-MAP]   loom.officialMojangMappings responds=true
[PROBE-MAP]   loom.layered responds=true
[PROBE-MAP]   loom.migrateMappings responds=false
[PROBE-MAP]   loom.getMappingsProvider responds=false
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run_2-1797286450637.json

[Incubating] Problems report is available at: file:///home/runner/work/altoclef-multiversion/altoclef-multiversion/build/reports/problems/problems-report.html

FAILURE: Build failed with an exception.

* Where:
Initialization script '/home/runner/work/altoclef-multiversion/altoclef-multiversion/diag/probe-mappings.gradle' line: 15

* What went wrong:
Layered mappings have already been evaluated

* Try:
> Run with --info or --debug option to get more log output.
> Run with --scan to get full insights from a Build Scan (powered by Develocity).
> Get more help at https://help.gradle.org.

* Exception is:
java.lang.IllegalStateException: Layered mappings have already been evaluated
	at net.fabricmc.loom.extension.LoomGradleExtensionApiImpl.layered(LoomGradleExtensionApiImpl.java:291)
	at net.fabricmc.loom.extension.LoomGradleExtensionApiImpl.officialMojangMappings(LoomGradleExtensionApiImpl.java:281)
	at probe_mappings_tkjciimbdft07rp0y9i2dlqa$_run_closure1.doCall$original(/home/runner/work/altoclef-multiversion/altoclef-multiversion/diag/probe-mappings.gradle:15)
	at probe_mappings_tkjciimbdft07rp0y9i2dlqa$_run_closure1.doCall(/home/runner/work/altoclef-multiversion/altoclef-multiversion/diag/probe-mappings.gradle)
	at org.gradle.configuration.internal.DefaultListenerBuildOperationDecorator$BuildOperationEmittingClosure$1.lambda$run$0(DefaultListenerBuildOperationDecorator.java:201)
	at org.gradle.internal.code.DefaultUserCodeApplicationContext$CurrentApplication.reapply(DefaultUserCodeApplicationContext.java:99)
	at org.gradle.configuration.internal.DefaultListenerBuildOperationDecorator$BuildOperationEmittingClosure$1.run(DefaultListenerBuildOperationDecorator.java:198)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.internal.DefaultListenerBuildOperationDecorator$BuildOperationEmittingClosure.doCall(DefaultListenerBuildOperationDecorator.java:195)
	at org.gradle.listener.ClosureBackedMethodInvocationDispatch.dispatch(ClosureBackedMethodInvocationDispatch.java:41)
	at org.gradle.listener.ClosureBackedMethodInvocationDispatch.dispatch(ClosureBackedMethodInvocationDispatch.java:25)
	at org.gradle.internal.event.AbstractBroadcastDispatch.dispatch(AbstractBroadcastDispatch.java:44)
	at org.gradle.internal.event.BroadcastDispatch$SingletonDispatch.dispatch(BroadcastDispatch.java:270)
	at org.gradle.internal.event.BroadcastDispatch$SingletonDispatch.dispatch(BroadcastDispatch.java:172)
	at org.gradle.internal.event.AbstractBroadcastDispatch.dispatch(AbstractBroadcastDispatch.java:84)
	at org.gradle.internal.event.AbstractBroadcastDispatch.dispatch(AbstractBroadcastDispatch.java:70)
	at org.gradle.internal.event.BroadcastDispatch$CompositeDispatch.dispatch(BroadcastDispatch.java:382)
	at org.gradle.internal.event.BroadcastDispatch$CompositeDispatch.dispatch(BroadcastDispatch.java:274)
	at org.gradle.internal.event.ListenerBroadcast.dispatch(ListenerBroadcast.java:160)
	at org.gradle.internal.event.ListenerBroadcast.dispatch(ListenerBroadcast.java:37)
	at org.gradle.internal.dispatch.ProxyDispatchAdapter$DispatchingInvocationHandler.invoke(ProxyDispatchAdapter.java:88)
	at jdk.proxy1/jdk.proxy1.$Proxy36.projectsEvaluated(Unknown Source)
	at org.gradle.initialization.ProjectsEvaluatedNotifier$NotifyProjectsEvaluatedListeners.run(ProjectsEvaluatedNotifier.java:47)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.initialization.ProjectsEvaluatedNotifier.notify(ProjectsEvaluatedNotifier.java:35)
	at org.gradle.configuration.DefaultProjectsPreparer.prepareProjects(DefaultProjectsPreparer.java:54)
	at org.gradle.configuration.BuildTreePreparingProjectsPreparer.prepareProjects(BuildTreePreparingProjectsPreparer.java:65)
	at org.gradle.configuration.BuildOperationFiringProjectsPreparer$ConfigureBuild.run(BuildOperationFiringProjectsPreparer.java:52)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.BuildOperationFiringProjectsPreparer.prepareProjects(BuildOperationFiringProjectsPreparer.java:40)
	at org.gradle.initialization.VintageBuildModelController.lambda$prepareProjects$0(VintageBuildModelController.java:83)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$transitionIfNotPreviously$0(StateTransitionController.java:271)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.transitionIfNotPreviously(StateTransitionController.java:267)
	at org.gradle.initialization.VintageBuildModelController.prepareProjects(VintageBuildModelController.java:83)
	at org.gradle.initialization.VintageBuildModelController.prepareToScheduleTasks(VintageBuildModelController.java:70)
	at org.gradle.internal.build.DefaultBuildLifecycleController.lambda$prepareToScheduleTasks$0(DefaultBuildLifecycleController.java:185)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$maybeTransition$0(StateTransitionController.java:248)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.maybeTransition(StateTransitionController.java:244)
	at org.gradle.internal.build.DefaultBuildLifecycleController.prepareToScheduleTasks(DefaultBuildLifecycleController.java:183)
	at org.gradle.internal.buildtree.DefaultBuildTreeWorkPreparer.scheduleRequestedTasks(DefaultBuildTreeWorkPreparer.java:35)
	at org.gradle.internal.cc.impl.barrier.BarrierAwareBuildTreeWorkPreparer.scheduleRequestedTasks$lambda$0(BarrierAwareBuildTreeWorkPreparer.kt:34)
	at org.gradle.internal.cc.impl.barrier.VintageConfigurationTimeActionRunner.runConfigurationTimeAction(VintageConfigurationTimeActionRunner.kt:48)
	at org.gradle.internal.cc.impl.barrier.BarrierAwareBuildTreeWorkPreparer.scheduleRequestedTasks(BarrierAwareBuildTreeWorkPreparer.kt:33)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1$finalizedGraph$1.call(VintageBuildTreeWorkController.kt:37)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1$finalizedGraph$1.call(VintageBuildTreeWorkController.kt:37)
	at org.gradle.internal.Try.ofFailable(Try.java:46)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1.apply(VintageBuildTreeWorkController.kt:37)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1.apply(VintageBuildTreeWorkController.kt:36)
	at org.gradle.composite.internal.DefaultIncludedBuildTaskGraph.withNewWorkGraph(DefaultIncludedBuildTaskGraph.java:115)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController.scheduleAndRunRequestedTasks(VintageBuildTreeWorkController.kt:36)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.lambda$scheduleAndRunTasks$0(DefaultBuildTreeLifecycleController.java:79)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.lambda$runBuild$0(DefaultBuildTreeLifecycleController.java:159)
	at org.gradle.internal.model.StateTransitionController.lambda$transition$2(StateTransitionController.java:227)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.lambda$transition$1(StateTransitionController.java:227)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:45)
	at org.gradle.internal.model.StateTransitionController.transition(StateTransitionController.java:227)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.runBuild(DefaultBuildTreeLifecycleController.java:156)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.scheduleAndRunTasks(DefaultBuildTreeLifecycleController.java:79)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.scheduleAndRunTasks(DefaultBuildTreeLifecycleController.java:74)
	at org.gradle.tooling.internal.provider.ExecuteBuildActionRunner.run(ExecuteBuildActionRunner.java:31)
	at org.gradle.launcher.exec.ChainingBuildActionRunner.run(ChainingBuildActionRunner.java:35)
	at org.gradle.internal.buildtree.ProblemReportingBuildActionRunner.run(ProblemReportingBuildActionRunner.java:55)
	at org.gradle.launcher.exec.BuildOutcomeReportingBuildActionRunner.run(BuildOutcomeReportingBuildActionRunner.java:83)
	at org.gradle.tooling.internal.provider.FileSystemWatchingBuildActionRunner.run(FileSystemWatchingBuildActionRunner.java:118)
	at org.gradle.launcher.exec.BuildCompletionNotifyingBuildActionRunner.run(BuildCompletionNotifyingBuildActionRunner.java:64)
	at org.gradle.launcher.exec.RootBuildLifecycleBuildActionExecutor.lambda$execute$0(RootBuildLifecycleBuildActionExecutor.java:99)
	at org.gradle.composite.internal.DefaultRootBuildState.run(DefaultRootBuildState.java:119)
	at org.gradle.launcher.exec.RootBuildLifecycleBuildActionExecutor.execute(RootBuildLifecycleBuildActionExecutor.java:99)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.runBuildTreeLifecycle(DefaultBuildTreeActionExecutor.java:132)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.access$200(DefaultBuildTreeActionExecutor.java:54)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor$2.call(DefaultBuildTreeActionExecutor.java:104)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor$2.call(DefaultBuildTreeActionExecutor.java:99)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:210)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:205)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:54)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.runAsBuildOperation(DefaultBuildTreeActionExecutor.java:99)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.lambda$runBuildTreeAction$0(DefaultBuildTreeActionExecutor.java:93)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$runAndReleaseLocks$0(DefaultWorkerLeaseService.java:296)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAndReleaseLocks(DefaultWorkerLeaseService.java:294)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocksAcquired(DefaultWorkerLeaseService.java:290)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocks(DefaultWorkerLeaseService.java:282)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAsWorkerThread(DefaultWorkerLeaseService.java:132)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.runBuildTreeAction(DefaultBuildTreeActionExecutor.java:93)
	at org.gradle.tooling.internal.provider.continuous.ContinuousBuildActionExecutor.execute(ContinuousBuildActionExecutor.java:111)
	at org.gradle.tooling.internal.provider.SubscribableBuildActionExecutor.execute(SubscribableBuildActionExecutor.java:64)
	at org.gradle.internal.session.DefaultBuildSessionContext.execute(DefaultBuildSessionContext.java:46)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor$ActionImpl.apply(BuildSessionLifecycleBuildActionExecutor.java:106)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor$ActionImpl.apply(BuildSessionLifecycleBuildActionExecutor.java:94)
	at org.gradle.internal.session.BuildSessionState.run(BuildSessionState.java:73)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor.execute(BuildSessionLifecycleBuildActionExecutor.java:67)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor.execute(BuildSessionLifecycleBuildActionExecutor.java:45)
	at org.gradle.internal.buildprocess.execution.StartParamsValidatingActionExecutor.execute(StartParamsValidatingActionExecutor.java:57)
	at org.gradle.internal.buildprocess.execution.StartParamsValidatingActionExecutor.execute(StartParamsValidatingActionExecutor.java:32)
	at org.gradle.internal.buildprocess.execution.SessionFailureReportingActionExecutor.execute(SessionFailureReportingActionExecutor.java:51)
	at org.gradle.internal.buildprocess.execution.SessionFailureReportingActionExecutor.execute(SessionFailureReportingActionExecutor.java:39)
	at org.gradle.internal.buildprocess.execution.SetupLoggingActionExecutor.execute(SetupLoggingActionExecutor.java:47)
	at org.gradle.internal.buildprocess.execution.SetupLoggingActionExecutor.execute(SetupLoggingActionExecutor.java:31)
	at org.gradle.launcher.daemon.server.exec.ExecuteBuild.doBuild(ExecuteBuild.java:70)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.WatchForDisconnection.execute(WatchForDisconnection.java:39)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.ResetDeprecationLogger.execute(ResetDeprecationLogger.java:29)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.RequestStopIfSingleUsedDaemon.execute(RequestStopIfSingleUsedDaemon.java:35)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.ForwardClientInput.lambda$execute$0(ForwardClientInput.java:40)
	at org.gradle.internal.daemon.clientinput.ClientInputForwarder.forwardInput(ClientInputForwarder.java:80)
	at org.gradle.launcher.daemon.server.exec.ForwardClientInput.execute(ForwardClientInput.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.LogAndCheckHealth.execute(LogAndCheckHealth.java:53)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.ApplyClientEnvironmentVariables.doBuild(ApplyClientEnvironmentVariables.java:82)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.LogToClient.doBuild(LogToClient.java:63)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.EstablishBuildEnvironment.doBuild(EstablishBuildEnvironment.java:74)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.StartBuildOrRespondWithBusy$1.run(StartBuildOrRespondWithBusy.java:52)
	at org.gradle.launcher.daemon.server.DaemonStateCoordinator.lambda$runCommand$0(DaemonStateCoordinator.java:321)
	at org.gradle.internal.concurrent.ExecutorPolicy$CatchAndRecordFailures.onExecute(ExecutorPolicy.java:65)
	at org.gradle.internal.concurrent.AbstractManagedExecutor$1.run(AbstractManagedExecutor.java:47)


BUILD FAILED in 10s
6 actionable tasks: 6 up-to-date
mappings-1.21.11_FAILED (rc=1)
[PROBE-MAP] 判定口径：dep class 应为 LayeredMappingsDependency（非 DefaultExternalModuleDependency）；若仍为外部模块依赖且 coord=loom:mappings:layered+hash.* → build.gradle 修复未生效

## 5. compileJava legacy 1.21.4 [RUNNER]
>>> [RUNNER] compile-1.21.4 :: timeout 900s :: ./gradlew :1.21.4:compileJava -Ptarget=legacy -Pbaritone.repo=file:///home/runner/work/altoclef-multiversion/altoclef-multiversion/local-maven --no-daemon --stacktrace
WARNING: A restricted method in java.lang.System has been called
WARNING: java.lang.System::load has been called by net.rubygrapefruit.platform.internal.NativeLibraryLoader in an unnamed module (file:/home/runner/.gradle/wrapper/dists/gradle-9.8.0-bin/3m7h6ceboy5k31n8kzwzuxssm/gradle-9.8.0/lib/native-platform-0.22-milestone-29.jar)
WARNING: Use --enable-native-access=ALL-UNNAMED to avoid a warning for callers in this module
WARNING: Restricted methods will be blocked in a future release unless native access is enabled

To honour the JVM settings for this build a single-use Daemon process will be forked. For more on this, please refer to https://docs.gradle.org/9.8.0/userguide/gradle_daemon.html#sec:disabling_the_daemon in the Gradle documentation.
Daemon will be stopped at the end of the build 
> Task :remap:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :preprocessor:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :preprocessor:pluginDescriptors UP-TO-DATE
> Task :preprocessor:processResources UP-TO-DATE
> Task :remap:compileKotlin UP-TO-DATE
> Task :remap:compileJava NO-SOURCE
> Task :remap:processResources NO-SOURCE
> Task :remap:classes UP-TO-DATE
> Task :remap:jar UP-TO-DATE
> Task :preprocessor:compileKotlin UP-TO-DATE
> Task :preprocessor:compileJava NO-SOURCE
> Task :preprocessor:compileGroovy NO-SOURCE
> Task :preprocessor:classes UP-TO-DATE
> Task :preprocessor:jar UP-TO-DATE

> Configure project :1.21.4
Fabric Loom: 1.19.7
Failed to parse fabric.mod.json: /home/runner/work/altoclef-multiversion/altoclef-multiversion/src/main/resources/fabric.mod.json
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.3
Fabric Loom: 1.19.7
Build file '/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle': line 422
Properties should be assigned using the 'propName = value' syntax. Setting a property via the Gradle-generated 'propName value' or 'propName(value)' syntax in Groovy DSL has been deprecated. This is scheduled to be removed in Gradle 10. Use assignment ('duplicatesStrategy = <value>') instead. Consult the upgrading guide for further information: https://docs.gradle.org/9.8.0/userguide/upgrading_version_8.html#groovy_space_assignment_syntax
	at org.gradle.internal.instantiation.generator.AsmBackedClassGenerator.logGroovySpaceAssignmentDeprecation(AsmBackedClassGenerator.java:264)
	at org.gradle.api.internal.file.copy.CopySpecWrapper_Decorated.duplicatesStrategy(Unknown Source)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19$_closure40.doCall$original(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:422)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19$_closure40.doCall(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at groovy.lang.Closure.call(Closure.java:433)
	at groovy.lang.Closure.call(Closure.java:422)
	at org.gradle.util.internal.ClosureBackedAction.execute(ClosureBackedAction.java:73)
	at org.gradle.api.internal.file.copy.DefaultCopySpec.from(DefaultCopySpec.java:170)
	at org.gradle.api.tasks.AbstractCopyTask.from(AbstractCopyTask.java:321)
	at org.gradle.api.tasks.AbstractCopyTask.from(AbstractCopyTask.java:71)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at org.gradle.internal.extensibility.ExtensibleDynamicObject.doTryInvokeMethod(ExtensibleDynamicObject.java:345)
	at org.gradle.internal.extensibility.ExtensibleDynamicObject.tryInvokeMethod(ExtensibleDynamicObject.java:394)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19.doCall$original(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:421)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19.doCall(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at groovy.lang.Closure.call(Closure.java:433)
	at groovy.lang.Closure.call(Closure.java:422)
	at org.gradle.util.internal.ClosureBackedAction.execute(ClosureBackedAction.java:73)
	at org.gradle.util.internal.ConfigureUtil.configureTarget(ConfigureUtil.java:166)
	at org.gradle.util.internal.ConfigureUtil.configureSelf(ConfigureUtil.java:142)
	at org.gradle.api.internal.AbstractTask.configure(AbstractTask.java:726)
	at org.gradle.api.DefaultTask.configure(DefaultTask.java:323)
	at org.gradle.api.DefaultTask.configure(DefaultTask.java:47)
	at org.gradle.util.internal.ConfigureUtil.configure(ConfigureUtil.java:105)
	at org.gradle.util.internal.ConfigureUtil$WrappedConfigureAction.execute(ConfigureUtil.java:178)
	at org.gradle.api.internal.DefaultMutationGuard$1.execute(DefaultMutationGuard.java:66)
	at org.gradle.api.internal.DefaultMutationGuard$1.execute(DefaultMutationGuard.java:66)
	at org.gradle.api.internal.DefaultNamedDomainObjectCollection$ExistingNamedDomainObjectProvider.configure(DefaultNamedDomainObjectCollection.java:910)
	at org.gradle.api.internal.tasks.DefaultTaskCollection$ExistingTaskProvider.configure(DefaultTaskCollection.java:217)
	at org.gradle.api.internal.DefaultNamedDomainObjectCollection.named(DefaultNamedDomainObjectCollection.java:398)
	at org.gradle.api.internal.tasks.DefaultTaskCollection.named(DefaultTaskCollection.java:134)
	at org.gradle.api.internal.tasks.DefaultTaskCollection.named(DefaultTaskCollection.java:47)
	at org.gradle.api.internal.tasks.DefaultTaskContainer_Decorated.named(Unknown Source)
	at build_21eacjo5m35ttqypzj44x740m.run(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:406)
	at org.gradle.groovy.scripts.internal.DefaultScriptRunnerFactory$ScriptRunnerImpl.run(DefaultScriptRunnerFactory.java:91)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.lambda$apply$1(DefaultScriptPluginFactory.java:141)
	at org.gradle.configuration.ProjectScriptTarget.addConfiguration(ProjectScriptTarget.java:79)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.apply(DefaultScriptPluginFactory.java:144)
	at org.gradle.configuration.BuildOperationScriptPlugin$1.run(BuildOperationScriptPlugin.java:68)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.BuildOperationScriptPlugin.lambda$apply$0(BuildOperationScriptPlugin.java:65)
	at org.gradle.internal.code.DefaultUserCodeApplicationContext.apply(DefaultUserCodeApplicationContext.java:44)
	at org.gradle.configuration.BuildOperationScriptPlugin.apply(BuildOperationScriptPlugin.java:65)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:46)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:27)
	at org.gradle.configuration.project.ConfigureActionsProjectEvaluator.evaluate(ConfigureActionsProjectEvaluator.java:35)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.lambda$run$0(LifecycleProjectEvaluator.java:109)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.run(LifecycleProjectEvaluator.java:100)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.project.LifecycleProjectEvaluator.evaluate(LifecycleProjectEvaluator.java:72)
	at org.gradle.api.internal.project.DefaultProject.evaluateUnchecked(DefaultProject.java:773)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$1(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$withProjectLock$0(DefaultProjectState.java:234)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$runAndReleaseLocks$0(DefaultWorkerLeaseService.java:296)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAndReleaseLocks(DefaultWorkerLeaseService.java:294)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocksAcquired(DefaultWorkerLeaseService.java:290)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$withReplacedLocks$0(DefaultWorkerLeaseService.java:446)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$withoutLocks$0(DefaultWorkerLeaseService.java:375)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withoutLocks(DefaultWorkerLeaseService.java:373)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withReplacedLocks(DefaultWorkerLeaseService.java:445)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:257)
	at org.gradle.api.internal.project.DefaultProjectState.withProjectLock(DefaultProjectState.java:233)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$0(ProjectLifecycleController.java:96)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$maybeTransitionIfNotCurrentlyTransitioning$0(StateTransitionController.java:257)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.maybeTransitionIfNotCurrentlyTransitioning(StateTransitionController.java:253)
	at org.gradle.api.internal.project.ProjectLifecycleController.ensureSelfConfigured(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.ensureConfigured(DefaultProjectState.java:190)
	at org.gradle.api.internal.project.DefaultProject.evaluationDependsOn(DefaultProject.java:851)
	at org.gradle.api.internal.project.DefaultProject.evaluationDependsOn(DefaultProject.java:843)
	at org.gradle.api.internal.project.MutableStateAccessAwareProject.evaluationDependsOn(MutableStateAccessAwareProject.java:727)
	at com.replaymod.gradle.preprocess.PreprocessPlugin.apply(PreprocessPlugin.kt:106)
	at com.replaymod.gradle.preprocess.PreprocessPlugin.apply(PreprocessPlugin.kt:24)
	at org.gradle.api.internal.plugins.ImperativeOnlyPluginTarget.applyImperative(ImperativeOnlyPluginTarget.java:54)
	at org.gradle.api.internal.plugins.RuleBasedPluginTarget.applyImperative(RuleBasedPluginTarget.java:52)
	at org.gradle.api.internal.plugins.DefaultPluginManager.addPlugin(DefaultPluginManager.java:191)
	at org.gradle.api.internal.plugins.DefaultPluginManager.access$200(DefaultPluginManager.java:53)
	at org.gradle.api.internal.plugins.DefaultPluginManager$AddPluginBuildOperation.run(DefaultPluginManager.java:286)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.api.internal.plugins.DefaultPluginManager.lambda$doApply$0(DefaultPluginManager.java:170)
	at org.gradle.internal.code.DefaultUserCodeApplicationContext.apply(DefaultUserCodeApplicationContext.java:44)
	at org.gradle.api.internal.plugins.DefaultPluginManager.doApply(DefaultPluginManager.java:169)
	at org.gradle.api.internal.plugins.DefaultPluginManager.apply(DefaultPluginManager.java:148)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction.applyType(DefaultObjectConfigurationAction.java:162)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction.access$200(DefaultObjectConfigurationAction.java:44)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction$3.run(DefaultObjectConfigurationAction.java:99)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction.execute(DefaultObjectConfigurationAction.java:185)
	at org.gradle.api.internal.project.AbstractPluginAware.apply(AbstractPluginAware.java:49)
	at org.gradle.api.internal.project.DefaultProject.apply(DefaultProject.java:1480)
	at org.gradle.api.internal.project.ProjectScript.apply(ProjectScript.java:37)
	at build_21eacjo5m35ttqypzj44x740m.run(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:66)
	at org.gradle.groovy.scripts.internal.DefaultScriptRunnerFactory$ScriptRunnerImpl.run(DefaultScriptRunnerFactory.java:91)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.lambda$apply$1(DefaultScriptPluginFactory.java:141)
	at org.gradle.configuration.ProjectScriptTarget.addConfiguration(ProjectScriptTarget.java:79)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.apply(DefaultScriptPluginFactory.java:144)
	at org.gradle.configuration.BuildOperationScriptPlugin$1.run(BuildOperationScriptPlugin.java:68)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.BuildOperationScriptPlugin.lambda$apply$0(BuildOperationScriptPlugin.java:65)
	at org.gradle.internal.code.DefaultUserCodeApplicationContext.apply(DefaultUserCodeApplicationContext.java:44)
	at org.gradle.configuration.BuildOperationScriptPlugin.apply(BuildOperationScriptPlugin.java:65)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:46)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:27)
	at org.gradle.configuration.project.ConfigureActionsProjectEvaluator.evaluate(ConfigureActionsProjectEvaluator.java:35)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.lambda$run$0(LifecycleProjectEvaluator.java:109)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.run(LifecycleProjectEvaluator.java:100)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.project.LifecycleProjectEvaluator.evaluate(LifecycleProjectEvaluator.java:72)
	at org.gradle.api.internal.project.DefaultProject.evaluateUnchecked(DefaultProject.java:773)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$1(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$withProjectLock$0(DefaultProjectState.java:234)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$runAndReleaseLocks$0(DefaultWorkerLeaseService.java:296)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAndReleaseLocks(DefaultWorkerLeaseService.java:294)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocksAcquired(DefaultWorkerLeaseService.java:290)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$withReplacedLocks$0(DefaultWorkerLeaseService.java:446)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withoutLocks(DefaultWorkerLeaseService.java:368)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withReplacedLocks(DefaultWorkerLeaseService.java:445)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:257)
	at org.gradle.api.internal.project.DefaultProjectState.withProjectLock(DefaultProjectState.java:233)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$0(ProjectLifecycleController.java:96)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$maybeTransitionIfNotCurrentlyTransitioning$0(StateTransitionController.java:257)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.maybeTransitionIfNotCurrentlyTransitioning(StateTransitionController.java:253)
	at org.gradle.api.internal.project.ProjectLifecycleController.ensureSelfConfigured(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.ensureConfigured(DefaultProjectState.java:190)
	at org.gradle.execution.TaskPathProjectEvaluator.configureHierarchy(TaskPathProjectEvaluator.java:79)
	at org.gradle.configuration.DefaultProjectsPreparer.prepareProjects(DefaultProjectsPreparer.java:52)
	at org.gradle.configuration.BuildTreePreparingProjectsPreparer.prepareProjects(BuildTreePreparingProjectsPreparer.java:65)
	at org.gradle.configuration.BuildOperationFiringProjectsPreparer$ConfigureBuild.run(BuildOperationFiringProjectsPreparer.java:52)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.BuildOperationFiringProjectsPreparer.prepareProjects(BuildOperationFiringProjectsPreparer.java:40)
	at org.gradle.initialization.VintageBuildModelController.lambda$prepareProjects$0(VintageBuildModelController.java:83)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$transitionIfNotPreviously$0(StateTransitionController.java:271)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.transitionIfNotPreviously(StateTransitionController.java:267)
	at org.gradle.initialization.VintageBuildModelController.prepareProjects(VintageBuildModelController.java:83)
	at org.gradle.initialization.VintageBuildModelController.prepareToScheduleTasks(VintageBuildModelController.java:70)
	at org.gradle.internal.build.DefaultBuildLifecycleController.lambda$prepareToScheduleTasks$0(DefaultBuildLifecycleController.java:185)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$maybeTransition$0(StateTransitionController.java:248)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.maybeTransition(StateTransitionController.java:244)
	at org.gradle.internal.build.DefaultBuildLifecycleController.prepareToScheduleTasks(DefaultBuildLifecycleController.java:183)
	at org.gradle.internal.buildtree.DefaultBuildTreeWorkPreparer.scheduleRequestedTasks(DefaultBuildTreeWorkPreparer.java:35)
	at org.gradle.internal.cc.impl.barrier.BarrierAwareBuildTreeWorkPreparer.scheduleRequestedTasks$lambda$0(BarrierAwareBuildTreeWorkPreparer.kt:34)
	at org.gradle.internal.cc.impl.barrier.VintageConfigurationTimeActionRunner.runConfigurationTimeAction(VintageConfigurationTimeActionRunner.kt:48)
	at org.gradle.internal.cc.impl.barrier.BarrierAwareBuildTreeWorkPreparer.scheduleRequestedTasks(BarrierAwareBuildTreeWorkPreparer.kt:33)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1$finalizedGraph$1.call(VintageBuildTreeWorkController.kt:37)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1$finalizedGraph$1.call(VintageBuildTreeWorkController.kt:37)
	at org.gradle.internal.Try.ofFailable(Try.java:46)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1.apply(VintageBuildTreeWorkController.kt:37)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1.apply(VintageBuildTreeWorkController.kt:36)
	at org.gradle.composite.internal.DefaultIncludedBuildTaskGraph.withNewWorkGraph(DefaultIncludedBuildTaskGraph.java:115)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController.scheduleAndRunRequestedTasks(VintageBuildTreeWorkController.kt:36)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.lambda$scheduleAndRunTasks$0(DefaultBuildTreeLifecycleController.java:79)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.lambda$runBuild$0(DefaultBuildTreeLifecycleController.java:159)
	at org.gradle.internal.model.StateTransitionController.lambda$transition$2(StateTransitionController.java:227)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.lambda$transition$1(StateTransitionController.java:227)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:45)
	at org.gradle.internal.model.StateTransitionController.transition(StateTransitionController.java:227)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.runBuild(DefaultBuildTreeLifecycleController.java:156)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.scheduleAndRunTasks(DefaultBuildTreeLifecycleController.java:79)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.scheduleAndRunTasks(DefaultBuildTreeLifecycleController.java:74)
	at org.gradle.tooling.internal.provider.ExecuteBuildActionRunner.run(ExecuteBuildActionRunner.java:31)
	at org.gradle.launcher.exec.ChainingBuildActionRunner.run(ChainingBuildActionRunner.java:35)
	at org.gradle.internal.buildtree.ProblemReportingBuildActionRunner.run(ProblemReportingBuildActionRunner.java:55)
	at org.gradle.launcher.exec.BuildOutcomeReportingBuildActionRunner.run(BuildOutcomeReportingBuildActionRunner.java:83)
	at org.gradle.tooling.internal.provider.FileSystemWatchingBuildActionRunner.run(FileSystemWatchingBuildActionRunner.java:118)
	at org.gradle.launcher.exec.BuildCompletionNotifyingBuildActionRunner.run(BuildCompletionNotifyingBuildActionRunner.java:64)
	at org.gradle.launcher.exec.RootBuildLifecycleBuildActionExecutor.lambda$execute$0(RootBuildLifecycleBuildActionExecutor.java:99)
	at org.gradle.composite.internal.DefaultRootBuildState.run(DefaultRootBuildState.java:119)
	at org.gradle.launcher.exec.RootBuildLifecycleBuildActionExecutor.execute(RootBuildLifecycleBuildActionExecutor.java:99)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.runBuildTreeLifecycle(DefaultBuildTreeActionExecutor.java:132)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.access$200(DefaultBuildTreeActionExecutor.java:54)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor$2.call(DefaultBuildTreeActionExecutor.java:104)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor$2.call(DefaultBuildTreeActionExecutor.java:99)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:210)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:205)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:54)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.runAsBuildOperation(DefaultBuildTreeActionExecutor.java:99)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.lambda$runBuildTreeAction$0(DefaultBuildTreeActionExecutor.java:93)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$runAndReleaseLocks$0(DefaultWorkerLeaseService.java:296)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAndReleaseLocks(DefaultWorkerLeaseService.java:294)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocksAcquired(DefaultWorkerLeaseService.java:290)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocks(DefaultWorkerLeaseService.java:282)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAsWorkerThread(DefaultWorkerLeaseService.java:132)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.runBuildTreeAction(DefaultBuildTreeActionExecutor.java:93)
	at org.gradle.tooling.internal.provider.continuous.ContinuousBuildActionExecutor.execute(ContinuousBuildActionExecutor.java:111)
	at org.gradle.tooling.internal.provider.SubscribableBuildActionExecutor.execute(SubscribableBuildActionExecutor.java:64)
	at org.gradle.internal.session.DefaultBuildSessionContext.execute(DefaultBuildSessionContext.java:46)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor$ActionImpl.apply(BuildSessionLifecycleBuildActionExecutor.java:106)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor$ActionImpl.apply(BuildSessionLifecycleBuildActionExecutor.java:94)
	at org.gradle.internal.session.BuildSessionState.run(BuildSessionState.java:73)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor.execute(BuildSessionLifecycleBuildActionExecutor.java:67)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor.execute(BuildSessionLifecycleBuildActionExecutor.java:45)
	at org.gradle.internal.buildprocess.execution.StartParamsValidatingActionExecutor.execute(StartParamsValidatingActionExecutor.java:57)
	at org.gradle.internal.buildprocess.execution.StartParamsValidatingActionExecutor.execute(StartParamsValidatingActionExecutor.java:32)
	at org.gradle.internal.buildprocess.execution.SessionFailureReportingActionExecutor.execute(SessionFailureReportingActionExecutor.java:51)
	at org.gradle.internal.buildprocess.execution.SessionFailureReportingActionExecutor.execute(SessionFailureReportingActionExecutor.java:39)
	at org.gradle.internal.buildprocess.execution.SetupLoggingActionExecutor.execute(SetupLoggingActionExecutor.java:47)
	at org.gradle.internal.buildprocess.execution.SetupLoggingActionExecutor.execute(SetupLoggingActionExecutor.java:31)
	at org.gradle.launcher.daemon.server.exec.ExecuteBuild.doBuild(ExecuteBuild.java:70)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.WatchForDisconnection.execute(WatchForDisconnection.java:39)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.ResetDeprecationLogger.execute(ResetDeprecationLogger.java:29)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.RequestStopIfSingleUsedDaemon.execute(RequestStopIfSingleUsedDaemon.java:35)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.ForwardClientInput.lambda$execute$0(ForwardClientInput.java:40)
	at org.gradle.internal.daemon.clientinput.ClientInputForwarder.forwardInput(ClientInputForwarder.java:80)
	at org.gradle.launcher.daemon.server.exec.ForwardClientInput.execute(ForwardClientInput.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.LogAndCheckHealth.execute(LogAndCheckHealth.java:53)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.ApplyClientEnvironmentVariables.doBuild(ApplyClientEnvironmentVariables.java:82)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.LogToClient.doBuild(LogToClient.java:63)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.EstablishBuildEnvironment.doBuild(EstablishBuildEnvironment.java:74)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.StartBuildOrRespondWithBusy$1.run(StartBuildOrRespondWithBusy.java:52)
	at org.gradle.launcher.daemon.server.DaemonStateCoordinator.lambda$runCommand$0(DaemonStateCoordinator.java:321)
	at org.gradle.internal.concurrent.ExecutorPolicy$CatchAndRecordFailures.onExecute(ExecutorPolicy.java:65)
	at org.gradle.internal.concurrent.AbstractManagedExecutor$1.run(AbstractManagedExecutor.java:47)
	at java.base/java.util.concurrent.ThreadPoolExecutor.runWorker(ThreadPoolExecutor.java:1090)
	at java.base/java.util.concurrent.ThreadPoolExecutor$Worker.run(ThreadPoolExecutor.java:614)
	at java.base/java.lang.Thread.run(Thread.java:1474)
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.1
Fabric Loom: 1.19.7
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.5
Fabric Loom: 1.19.7
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.8
Fabric Loom: 1.19.7
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.10
Fabric Loom: 1.19.7
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.11
Fabric Loom: 1.19.7
[T] 1.21.11: mappings ← loom 原生 Dependency loom:mappings:layered+hash.2198（由 loom 本地 maven 生成，不走远程）
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :26.1
Fabric Loom: 1.19.7
[T] 26.1: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.1: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.1: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）

> Configure project :26.2
Fabric Loom: 1.19.7
[T] 26.2: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.2: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.2: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）

> Configure project :26.3
Fabric Loom: 1.19.7
[T] 26.3: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.3: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.3: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）

> Task :universal:compileJava FROM-CACHE
> Task :universal:processResources
> Task :universal:classes
> Task :universal:jar
> Task :1.21.4:compileJava FROM-CACHE
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run_2-1797286460684.json

[Incubating] Problems report is available at: file:///home/runner/work/altoclef-multiversion/altoclef-multiversion/build/reports/problems/problems-report.html

BUILD SUCCESSFUL in 11s
10 actionable tasks: 2 executed, 2 from cache, 6 up-to-date
Consider enabling configuration cache to speed up this build: https://docs.gradle.org/9.8.0/userguide/configuration_cache_enabling.html
compile-1.21.4_DONE (rc=0)

## 6. compileJava modern 26.3 [RUNNER]
>>> [RUNNER] compile-26.3 :: timeout 900s :: ./gradlew :26.3:compileJava -Ptarget=modern -Pbaritone.repo=file:///home/runner/work/altoclef-multiversion/altoclef-multiversion/local-maven --no-daemon --stacktrace
WARNING: A restricted method in java.lang.System has been called
WARNING: java.lang.System::load has been called by net.rubygrapefruit.platform.internal.NativeLibraryLoader in an unnamed module (file:/home/runner/.gradle/wrapper/dists/gradle-9.8.0-bin/3m7h6ceboy5k31n8kzwzuxssm/gradle-9.8.0/lib/native-platform-0.22-milestone-29.jar)
WARNING: Use --enable-native-access=ALL-UNNAMED to avoid a warning for callers in this module
WARNING: Restricted methods will be blocked in a future release unless native access is enabled

To honour the JVM settings for this build a single-use Daemon process will be forked. For more on this, please refer to https://docs.gradle.org/9.8.0/userguide/gradle_daemon.html#sec:disabling_the_daemon in the Gradle documentation.
Daemon will be stopped at the end of the build 
> Task :remap:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :preprocessor:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :preprocessor:pluginDescriptors UP-TO-DATE
> Task :preprocessor:processResources UP-TO-DATE
> Task :remap:compileKotlin UP-TO-DATE
> Task :remap:compileJava NO-SOURCE
> Task :remap:processResources NO-SOURCE
> Task :remap:classes UP-TO-DATE
> Task :remap:jar UP-TO-DATE
> Task :preprocessor:compileKotlin UP-TO-DATE
> Task :preprocessor:compileJava NO-SOURCE
> Task :preprocessor:compileGroovy NO-SOURCE
> Task :preprocessor:classes UP-TO-DATE
> Task :preprocessor:jar UP-TO-DATE

> Configure project :1.21.4
Fabric Loom: 1.19.7
Failed to parse fabric.mod.json: /home/runner/work/altoclef-multiversion/altoclef-multiversion/src/main/resources/fabric.mod.json
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.3
Fabric Loom: 1.19.7
Build file '/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle': line 422
Properties should be assigned using the 'propName = value' syntax. Setting a property via the Gradle-generated 'propName value' or 'propName(value)' syntax in Groovy DSL has been deprecated. This is scheduled to be removed in Gradle 10. Use assignment ('duplicatesStrategy = <value>') instead. Consult the upgrading guide for further information: https://docs.gradle.org/9.8.0/userguide/upgrading_version_8.html#groovy_space_assignment_syntax
	at org.gradle.internal.instantiation.generator.AsmBackedClassGenerator.logGroovySpaceAssignmentDeprecation(AsmBackedClassGenerator.java:264)
	at org.gradle.api.internal.file.copy.CopySpecWrapper_Decorated.duplicatesStrategy(Unknown Source)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19$_closure40.doCall$original(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:422)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19$_closure40.doCall(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at groovy.lang.Closure.call(Closure.java:433)
	at groovy.lang.Closure.call(Closure.java:422)
	at org.gradle.util.internal.ClosureBackedAction.execute(ClosureBackedAction.java:73)
	at org.gradle.api.internal.file.copy.DefaultCopySpec.from(DefaultCopySpec.java:170)
	at org.gradle.api.tasks.AbstractCopyTask.from(AbstractCopyTask.java:321)
	at org.gradle.api.tasks.AbstractCopyTask.from(AbstractCopyTask.java:71)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at org.gradle.internal.extensibility.ExtensibleDynamicObject.doTryInvokeMethod(ExtensibleDynamicObject.java:345)
	at org.gradle.internal.extensibility.ExtensibleDynamicObject.tryInvokeMethod(ExtensibleDynamicObject.java:394)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19.doCall$original(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:421)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19.doCall(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at groovy.lang.Closure.call(Closure.java:433)
	at groovy.lang.Closure.call(Closure.java:422)
	at org.gradle.util.internal.ClosureBackedAction.execute(ClosureBackedAction.java:73)
	at org.gradle.util.internal.ConfigureUtil.configureTarget(ConfigureUtil.java:166)
	at org.gradle.util.internal.ConfigureUtil.configureSelf(ConfigureUtil.java:142)
	at org.gradle.api.internal.AbstractTask.configure(AbstractTask.java:726)
	at org.gradle.api.DefaultTask.configure(DefaultTask.java:323)
	at org.gradle.api.DefaultTask.configure(DefaultTask.java:47)
	at org.gradle.util.internal.ConfigureUtil.configure(ConfigureUtil.java:105)
	at org.gradle.util.internal.ConfigureUtil$WrappedConfigureAction.execute(ConfigureUtil.java:178)
	at org.gradle.api.internal.DefaultMutationGuard$1.execute(DefaultMutationGuard.java:66)
	at org.gradle.api.internal.DefaultMutationGuard$1.execute(DefaultMutationGuard.java:66)
	at org.gradle.api.internal.DefaultNamedDomainObjectCollection$ExistingNamedDomainObjectProvider.configure(DefaultNamedDomainObjectCollection.java:910)
	at org.gradle.api.internal.tasks.DefaultTaskCollection$ExistingTaskProvider.configure(DefaultTaskCollection.java:217)
	at org.gradle.api.internal.DefaultNamedDomainObjectCollection.named(DefaultNamedDomainObjectCollection.java:398)
	at org.gradle.api.internal.tasks.DefaultTaskCollection.named(DefaultTaskCollection.java:134)
	at org.gradle.api.internal.tasks.DefaultTaskCollection.named(DefaultTaskCollection.java:47)
	at org.gradle.api.internal.tasks.DefaultTaskContainer_Decorated.named(Unknown Source)
	at build_21eacjo5m35ttqypzj44x740m.run(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:406)
	at org.gradle.groovy.scripts.internal.DefaultScriptRunnerFactory$ScriptRunnerImpl.run(DefaultScriptRunnerFactory.java:91)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.lambda$apply$1(DefaultScriptPluginFactory.java:141)
	at org.gradle.configuration.ProjectScriptTarget.addConfiguration(ProjectScriptTarget.java:79)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.apply(DefaultScriptPluginFactory.java:144)
	at org.gradle.configuration.BuildOperationScriptPlugin$1.run(BuildOperationScriptPlugin.java:68)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.BuildOperationScriptPlugin.lambda$apply$0(BuildOperationScriptPlugin.java:65)
	at org.gradle.internal.code.DefaultUserCodeApplicationContext.apply(DefaultUserCodeApplicationContext.java:44)
	at org.gradle.configuration.BuildOperationScriptPlugin.apply(BuildOperationScriptPlugin.java:65)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:46)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:27)
	at org.gradle.configuration.project.ConfigureActionsProjectEvaluator.evaluate(ConfigureActionsProjectEvaluator.java:35)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.lambda$run$0(LifecycleProjectEvaluator.java:109)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.run(LifecycleProjectEvaluator.java:100)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.project.LifecycleProjectEvaluator.evaluate(LifecycleProjectEvaluator.java:72)
	at org.gradle.api.internal.project.DefaultProject.evaluateUnchecked(DefaultProject.java:773)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$1(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$withProjectLock$0(DefaultProjectState.java:234)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$runAndReleaseLocks$0(DefaultWorkerLeaseService.java:296)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAndReleaseLocks(DefaultWorkerLeaseService.java:294)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocksAcquired(DefaultWorkerLeaseService.java:290)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$withReplacedLocks$0(DefaultWorkerLeaseService.java:446)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$withoutLocks$0(DefaultWorkerLeaseService.java:375)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withoutLocks(DefaultWorkerLeaseService.java:373)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withReplacedLocks(DefaultWorkerLeaseService.java:445)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:257)
	at org.gradle.api.internal.project.DefaultProjectState.withProjectLock(DefaultProjectState.java:233)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$0(ProjectLifecycleController.java:96)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$maybeTransitionIfNotCurrentlyTransitioning$0(StateTransitionController.java:257)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.maybeTransitionIfNotCurrentlyTransitioning(StateTransitionController.java:253)
	at org.gradle.api.internal.project.ProjectLifecycleController.ensureSelfConfigured(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.ensureConfigured(DefaultProjectState.java:190)
	at org.gradle.api.internal.project.DefaultProject.evaluationDependsOn(DefaultProject.java:851)
	at org.gradle.api.internal.project.DefaultProject.evaluationDependsOn(DefaultProject.java:843)
	at org.gradle.api.internal.project.MutableStateAccessAwareProject.evaluationDependsOn(MutableStateAccessAwareProject.java:727)
	at com.replaymod.gradle.preprocess.PreprocessPlugin.apply(PreprocessPlugin.kt:106)
	at com.replaymod.gradle.preprocess.PreprocessPlugin.apply(PreprocessPlugin.kt:24)
	at org.gradle.api.internal.plugins.ImperativeOnlyPluginTarget.applyImperative(ImperativeOnlyPluginTarget.java:54)
	at org.gradle.api.internal.plugins.RuleBasedPluginTarget.applyImperative(RuleBasedPluginTarget.java:52)
	at org.gradle.api.internal.plugins.DefaultPluginManager.addPlugin(DefaultPluginManager.java:191)
	at org.gradle.api.internal.plugins.DefaultPluginManager.access$200(DefaultPluginManager.java:53)
	at org.gradle.api.internal.plugins.DefaultPluginManager$AddPluginBuildOperation.run(DefaultPluginManager.java:286)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.api.internal.plugins.DefaultPluginManager.lambda$doApply$0(DefaultPluginManager.java:170)
	at org.gradle.internal.code.DefaultUserCodeApplicationContext.apply(DefaultUserCodeApplicationContext.java:44)
	at org.gradle.api.internal.plugins.DefaultPluginManager.doApply(DefaultPluginManager.java:169)
	at org.gradle.api.internal.plugins.DefaultPluginManager.apply(DefaultPluginManager.java:148)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction.applyType(DefaultObjectConfigurationAction.java:162)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction.access$200(DefaultObjectConfigurationAction.java:44)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction$3.run(DefaultObjectConfigurationAction.java:99)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction.execute(DefaultObjectConfigurationAction.java:185)
	at org.gradle.api.internal.project.AbstractPluginAware.apply(AbstractPluginAware.java:49)
	at org.gradle.api.internal.project.DefaultProject.apply(DefaultProject.java:1480)
	at org.gradle.api.internal.project.ProjectScript.apply(ProjectScript.java:37)
	at build_21eacjo5m35ttqypzj44x740m.run(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:66)
	at org.gradle.groovy.scripts.internal.DefaultScriptRunnerFactory$ScriptRunnerImpl.run(DefaultScriptRunnerFactory.java:91)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.lambda$apply$1(DefaultScriptPluginFactory.java:141)
	at org.gradle.configuration.ProjectScriptTarget.addConfiguration(ProjectScriptTarget.java:79)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.apply(DefaultScriptPluginFactory.java:144)
	at org.gradle.configuration.BuildOperationScriptPlugin$1.run(BuildOperationScriptPlugin.java:68)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.BuildOperationScriptPlugin.lambda$apply$0(BuildOperationScriptPlugin.java:65)
	at org.gradle.internal.code.DefaultUserCodeApplicationContext.apply(DefaultUserCodeApplicationContext.java:44)
	at org.gradle.configuration.BuildOperationScriptPlugin.apply(BuildOperationScriptPlugin.java:65)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:46)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:27)
	at org.gradle.configuration.project.ConfigureActionsProjectEvaluator.evaluate(ConfigureActionsProjectEvaluator.java:35)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.lambda$run$0(LifecycleProjectEvaluator.java:109)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.run(LifecycleProjectEvaluator.java:100)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.project.LifecycleProjectEvaluator.evaluate(LifecycleProjectEvaluator.java:72)
	at org.gradle.api.internal.project.DefaultProject.evaluateUnchecked(DefaultProject.java:773)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$1(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$withProjectLock$0(DefaultProjectState.java:234)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$runAndReleaseLocks$0(DefaultWorkerLeaseService.java:296)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAndReleaseLocks(DefaultWorkerLeaseService.java:294)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocksAcquired(DefaultWorkerLeaseService.java:290)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$withReplacedLocks$0(DefaultWorkerLeaseService.java:446)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withoutLocks(DefaultWorkerLeaseService.java:368)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withReplacedLocks(DefaultWorkerLeaseService.java:445)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:257)
	at org.gradle.api.internal.project.DefaultProjectState.withProjectLock(DefaultProjectState.java:233)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$0(ProjectLifecycleController.java:96)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$maybeTransitionIfNotCurrentlyTransitioning$0(StateTransitionController.java:257)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.maybeTransitionIfNotCurrentlyTransitioning(StateTransitionController.java:253)
	at org.gradle.api.internal.project.ProjectLifecycleController.ensureSelfConfigured(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.ensureConfigured(DefaultProjectState.java:190)
	at org.gradle.execution.TaskPathProjectEvaluator.configureHierarchy(TaskPathProjectEvaluator.java:79)
	at org.gradle.configuration.DefaultProjectsPreparer.prepareProjects(DefaultProjectsPreparer.java:52)
	at org.gradle.configuration.BuildTreePreparingProjectsPreparer.prepareProjects(BuildTreePreparingProjectsPreparer.java:65)
	at org.gradle.configuration.BuildOperationFiringProjectsPreparer$ConfigureBuild.run(BuildOperationFiringProjectsPreparer.java:52)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.BuildOperationFiringProjectsPreparer.prepareProjects(BuildOperationFiringProjectsPreparer.java:40)
	at org.gradle.initialization.VintageBuildModelController.lambda$prepareProjects$0(VintageBuildModelController.java:83)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$transitionIfNotPreviously$0(StateTransitionController.java:271)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.transitionIfNotPreviously(StateTransitionController.java:267)
	at org.gradle.initialization.VintageBuildModelController.prepareProjects(VintageBuildModelController.java:83)
	at org.gradle.initialization.VintageBuildModelController.prepareToScheduleTasks(VintageBuildModelController.java:70)
	at org.gradle.internal.build.DefaultBuildLifecycleController.lambda$prepareToScheduleTasks$0(DefaultBuildLifecycleController.java:185)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$maybeTransition$0(StateTransitionController.java:248)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.maybeTransition(StateTransitionController.java:244)
	at org.gradle.internal.build.DefaultBuildLifecycleController.prepareToScheduleTasks(DefaultBuildLifecycleController.java:183)
	at org.gradle.internal.buildtree.DefaultBuildTreeWorkPreparer.scheduleRequestedTasks(DefaultBuildTreeWorkPreparer.java:35)
	at org.gradle.internal.cc.impl.barrier.BarrierAwareBuildTreeWorkPreparer.scheduleRequestedTasks$lambda$0(BarrierAwareBuildTreeWorkPreparer.kt:34)
	at org.gradle.internal.cc.impl.barrier.VintageConfigurationTimeActionRunner.runConfigurationTimeAction(VintageConfigurationTimeActionRunner.kt:48)
	at org.gradle.internal.cc.impl.barrier.BarrierAwareBuildTreeWorkPreparer.scheduleRequestedTasks(BarrierAwareBuildTreeWorkPreparer.kt:33)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1$finalizedGraph$1.call(VintageBuildTreeWorkController.kt:37)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1$finalizedGraph$1.call(VintageBuildTreeWorkController.kt:37)
	at org.gradle.internal.Try.ofFailable(Try.java:46)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1.apply(VintageBuildTreeWorkController.kt:37)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1.apply(VintageBuildTreeWorkController.kt:36)
	at org.gradle.composite.internal.DefaultIncludedBuildTaskGraph.withNewWorkGraph(DefaultIncludedBuildTaskGraph.java:115)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController.scheduleAndRunRequestedTasks(VintageBuildTreeWorkController.kt:36)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.lambda$scheduleAndRunTasks$0(DefaultBuildTreeLifecycleController.java:79)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.lambda$runBuild$0(DefaultBuildTreeLifecycleController.java:159)
	at org.gradle.internal.model.StateTransitionController.lambda$transition$2(StateTransitionController.java:227)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.lambda$transition$1(StateTransitionController.java:227)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:45)
	at org.gradle.internal.model.StateTransitionController.transition(StateTransitionController.java:227)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.runBuild(DefaultBuildTreeLifecycleController.java:156)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.scheduleAndRunTasks(DefaultBuildTreeLifecycleController.java:79)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.scheduleAndRunTasks(DefaultBuildTreeLifecycleController.java:74)
	at org.gradle.tooling.internal.provider.ExecuteBuildActionRunner.run(ExecuteBuildActionRunner.java:31)
	at org.gradle.launcher.exec.ChainingBuildActionRunner.run(ChainingBuildActionRunner.java:35)
	at org.gradle.internal.buildtree.ProblemReportingBuildActionRunner.run(ProblemReportingBuildActionRunner.java:55)
	at org.gradle.launcher.exec.BuildOutcomeReportingBuildActionRunner.run(BuildOutcomeReportingBuildActionRunner.java:83)
	at org.gradle.tooling.internal.provider.FileSystemWatchingBuildActionRunner.run(FileSystemWatchingBuildActionRunner.java:118)
	at org.gradle.launcher.exec.BuildCompletionNotifyingBuildActionRunner.run(BuildCompletionNotifyingBuildActionRunner.java:64)
	at org.gradle.launcher.exec.RootBuildLifecycleBuildActionExecutor.lambda$execute$0(RootBuildLifecycleBuildActionExecutor.java:99)
	at org.gradle.composite.internal.DefaultRootBuildState.run(DefaultRootBuildState.java:119)
	at org.gradle.launcher.exec.RootBuildLifecycleBuildActionExecutor.execute(RootBuildLifecycleBuildActionExecutor.java:99)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.runBuildTreeLifecycle(DefaultBuildTreeActionExecutor.java:132)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.access$200(DefaultBuildTreeActionExecutor.java:54)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor$2.call(DefaultBuildTreeActionExecutor.java:104)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor$2.call(DefaultBuildTreeActionExecutor.java:99)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:210)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:205)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:54)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.runAsBuildOperation(DefaultBuildTreeActionExecutor.java:99)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.lambda$runBuildTreeAction$0(DefaultBuildTreeActionExecutor.java:93)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$runAndReleaseLocks$0(DefaultWorkerLeaseService.java:296)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAndReleaseLocks(DefaultWorkerLeaseService.java:294)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocksAcquired(DefaultWorkerLeaseService.java:290)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocks(DefaultWorkerLeaseService.java:282)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAsWorkerThread(DefaultWorkerLeaseService.java:132)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.runBuildTreeAction(DefaultBuildTreeActionExecutor.java:93)
	at org.gradle.tooling.internal.provider.continuous.ContinuousBuildActionExecutor.execute(ContinuousBuildActionExecutor.java:111)
	at org.gradle.tooling.internal.provider.SubscribableBuildActionExecutor.execute(SubscribableBuildActionExecutor.java:64)
	at org.gradle.internal.session.DefaultBuildSessionContext.execute(DefaultBuildSessionContext.java:46)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor$ActionImpl.apply(BuildSessionLifecycleBuildActionExecutor.java:106)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor$ActionImpl.apply(BuildSessionLifecycleBuildActionExecutor.java:94)
	at org.gradle.internal.session.BuildSessionState.run(BuildSessionState.java:73)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor.execute(BuildSessionLifecycleBuildActionExecutor.java:67)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor.execute(BuildSessionLifecycleBuildActionExecutor.java:45)
	at org.gradle.internal.buildprocess.execution.StartParamsValidatingActionExecutor.execute(StartParamsValidatingActionExecutor.java:57)
	at org.gradle.internal.buildprocess.execution.StartParamsValidatingActionExecutor.execute(StartParamsValidatingActionExecutor.java:32)
	at org.gradle.internal.buildprocess.execution.SessionFailureReportingActionExecutor.execute(SessionFailureReportingActionExecutor.java:51)
	at org.gradle.internal.buildprocess.execution.SessionFailureReportingActionExecutor.execute(SessionFailureReportingActionExecutor.java:39)
	at org.gradle.internal.buildprocess.execution.SetupLoggingActionExecutor.execute(SetupLoggingActionExecutor.java:47)
	at org.gradle.internal.buildprocess.execution.SetupLoggingActionExecutor.execute(SetupLoggingActionExecutor.java:31)
	at org.gradle.launcher.daemon.server.exec.ExecuteBuild.doBuild(ExecuteBuild.java:70)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.WatchForDisconnection.execute(WatchForDisconnection.java:39)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.ResetDeprecationLogger.execute(ResetDeprecationLogger.java:29)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.RequestStopIfSingleUsedDaemon.execute(RequestStopIfSingleUsedDaemon.java:35)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.ForwardClientInput.lambda$execute$0(ForwardClientInput.java:40)
	at org.gradle.internal.daemon.clientinput.ClientInputForwarder.forwardInput(ClientInputForwarder.java:80)
	at org.gradle.launcher.daemon.server.exec.ForwardClientInput.execute(ForwardClientInput.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.LogAndCheckHealth.execute(LogAndCheckHealth.java:53)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.ApplyClientEnvironmentVariables.doBuild(ApplyClientEnvironmentVariables.java:82)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.LogToClient.doBuild(LogToClient.java:63)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.EstablishBuildEnvironment.doBuild(EstablishBuildEnvironment.java:74)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.StartBuildOrRespondWithBusy$1.run(StartBuildOrRespondWithBusy.java:52)
	at org.gradle.launcher.daemon.server.DaemonStateCoordinator.lambda$runCommand$0(DaemonStateCoordinator.java:321)
	at org.gradle.internal.concurrent.ExecutorPolicy$CatchAndRecordFailures.onExecute(ExecutorPolicy.java:65)
	at org.gradle.internal.concurrent.AbstractManagedExecutor$1.run(AbstractManagedExecutor.java:47)
	at java.base/java.util.concurrent.ThreadPoolExecutor.runWorker(ThreadPoolExecutor.java:1090)
	at java.base/java.util.concurrent.ThreadPoolExecutor$Worker.run(ThreadPoolExecutor.java:614)
	at java.base/java.lang.Thread.run(Thread.java:1474)
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.1
Fabric Loom: 1.19.7
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.5
Fabric Loom: 1.19.7
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.8
Fabric Loom: 1.19.7
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.10
Fabric Loom: 1.19.7
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.11
Fabric Loom: 1.19.7
[T] 1.21.11: mappings ← loom 原生 Dependency loom:mappings:layered+hash.2198（由 loom 本地 maven 生成，不走远程）
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :26.1
Fabric Loom: 1.19.7
[T] 26.1: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.1: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.1: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）

> Configure project :26.2
Fabric Loom: 1.19.7
[T] 26.2: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.2: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.2: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）

> Configure project :26.3
Fabric Loom: 1.19.7
[T] 26.3: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.3: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.3: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）

> Task :universal:compileJava UP-TO-DATE
> Task :universal:processResources UP-TO-DATE
> Task :universal:classes UP-TO-DATE
> Task :universal:jar UP-TO-DATE
> Task :1.21.5:preprocessResources FROM-CACHE

> Task :1.21.5:processResources
Build file '/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle': line 414
Invocation of Task.project at execution time has been deprecated. This will fail with an error in Gradle 10. This API is incompatible with the configuration cache, which will become the only mode supported by Gradle in a future release. Consult the upgrading guide for further information: https://docs.gradle.org/9.8.0/userguide/upgrading_version_7.html#task_project
	at org.gradle.internal.cc.impl.DeprecatedFeaturesListener.nagUserAbout(DeprecatedFeaturesListener.kt:98)
	at org.gradle.internal.cc.impl.DeprecatedFeaturesListener.onProjectAccess(DeprecatedFeaturesListener.kt:70)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at org.gradle.internal.dispatch.MethodInvocation.invokeOn(MethodInvocation.java:77)
	at org.gradle.internal.dispatch.ReflectionDispatch.dispatch(ReflectionDispatch.java:28)
	at org.gradle.internal.dispatch.ReflectionDispatch.dispatch(ReflectionDispatch.java:19)
	at org.gradle.internal.event.DefaultListenerManager$ListenerDetails.dispatch(DefaultListenerManager.java:574)
	at org.gradle.internal.event.DefaultListenerManager$ListenerDetails.dispatch(DefaultListenerManager.java:544)
	at org.gradle.internal.event.AbstractBroadcastDispatch.dispatch(AbstractBroadcastDispatch.java:84)
	at org.gradle.internal.event.AbstractBroadcastDispatch.dispatch(AbstractBroadcastDispatch.java:70)
	at org.gradle.internal.event.DefaultListenerManager$EventBroadcast$ListenerDispatch.dispatch(DefaultListenerManager.java:416)
	at org.gradle.internal.event.DefaultListenerManager$EventBroadcast$ListenerDispatch.dispatch(DefaultListenerManager.java:401)
	at org.gradle.internal.event.AbstractBroadcastDispatch.dispatch(AbstractBroadcastDispatch.java:44)
	at org.gradle.internal.event.AbstractBroadcastDispatch.dispatch(AbstractBroadcastDispatch.java:67)
	at org.gradle.internal.event.DefaultListenerManager$EventBroadcast$ListenerDispatch.dispatch(DefaultListenerManager.java:416)
	at org.gradle.internal.event.DefaultListenerManager$EventBroadcast$ListenerDispatch.dispatch(DefaultListenerManager.java:401)
	at org.gradle.internal.dispatch.ProxyDispatchAdapter$DispatchingInvocationHandler.invoke(ProxyDispatchAdapter.java:88)
	at jdk.proxy1/jdk.proxy1.$Proxy102.onProjectAccess(Unknown Source)
	at org.gradle.internal.cc.impl.AbstractTaskProjectAccessChecker.notifyProjectAccess(TaskExecutionAccessCheckers.kt:47)
	at org.gradle.api.internal.AbstractTask.getProject(AbstractTask.java:245)
	at org.gradle.api.DefaultTask.getProject(DefaultTask.java:61)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaBeanProperty.getProperty(MetaBeanProperty.java:60)
	at org.gradle.internal.extensibility.ExtensibleDynamicObject.tryGetProperty(ExtensibleDynamicObject.java:280)
	at groovy.lang.Closure.getProperty(Closure.java:305)
	at groovy.lang.Closure.getProperty(Closure.java:305)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19$_closure38.doCall$original(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:414)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19$_closure38.doCall(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at groovy.lang.Closure.call(Closure.java:433)
	at groovy.lang.Closure.call(Closure.java:422)
	at org.gradle.util.internal.ClosureBackedAction.execute(ClosureBackedAction.java:73)
	at org.gradle.util.internal.ConfigureUtil.configureTarget(ConfigureUtil.java:166)
	at org.gradle.util.internal.ConfigureUtil.configure(ConfigureUtil.java:107)
	at org.gradle.util.internal.ConfigureUtil$WrappedConfigureAction.execute(ConfigureUtil.java:178)
	at org.gradle.api.internal.file.copy.MatchingCopyAction.execute(MatchingCopyAction.java:38)
	at org.gradle.api.internal.file.copy.MatchingCopyAction.execute(MatchingCopyAction.java:23)
	at org.gradle.api.internal.file.copy.CopyFileVisitorImpl.processFile(CopyFileVisitorImpl.java:63)
	at org.gradle.api.internal.file.copy.CopyFileVisitorImpl.visitFile(CopyFileVisitorImpl.java:52)
	at org.gradle.api.internal.file.collections.PathVisitor.visitFile(PathVisitor.java:88)
	at org.gradle.api.internal.file.collections.PathVisitor.visitFile(PathVisitor.java:38)
	at java.base/java.nio.file.Files.walkFileTree(Files.java:2543)
	at org.gradle.api.internal.file.collections.DefaultDirectoryWalker.walkDir(DefaultDirectoryWalker.java:44)
	at org.gradle.api.internal.file.collections.DirectoryFileTree.walkDir(DirectoryFileTree.java:150)
	at org.gradle.api.internal.file.collections.DirectoryFileTree.visitFrom(DirectoryFileTree.java:128)
	at org.gradle.api.internal.file.collections.DirectoryFileTree.visit(DirectoryFileTree.java:114)
	at org.gradle.api.internal.file.collections.FileTreeAdapter.visit(FileTreeAdapter.java:110)
	at org.gradle.api.internal.file.CompositeFileTree.visit(CompositeFileTree.java:108)
	at org.gradle.api.internal.file.copy.CopySpecActionImpl.execute(CopySpecActionImpl.java:43)
	at org.gradle.api.internal.file.copy.CopySpecActionImpl.execute(CopySpecActionImpl.java:25)
	at org.gradle.api.internal.file.copy.DefaultCopySpec$DefaultCopySpecResolver.walk(DefaultCopySpec.java:809)
	at org.gradle.api.internal.file.copy.DefaultCopySpec$DefaultCopySpecResolver.walk(DefaultCopySpec.java:811)
	at org.gradle.api.internal.file.copy.DefaultCopySpec.walk(DefaultCopySpec.java:544)
	at org.gradle.api.internal.file.copy.DelegatingCopySpecInternal.walk(DelegatingCopySpecInternal.java:292)
	at org.gradle.api.internal.file.copy.CopySpecBackedCopyActionProcessingStream.process(CopySpecBackedCopyActionProcessingStream.java:42)
	at org.gradle.api.internal.file.copy.DuplicateHandlingCopyActionDecorator.lambda$execute$0(DuplicateHandlingCopyActionDecorator.java:50)
	at org.gradle.api.internal.file.copy.NormalizingCopyActionDecorator.lambda$execute$0(NormalizingCopyActionDecorator.java:64)
	at org.gradle.api.internal.file.copy.FileCopyAction.execute(FileCopyAction.java:38)
	at org.gradle.api.internal.file.copy.NormalizingCopyActionDecorator.execute(NormalizingCopyActionDecorator.java:63)
	at org.gradle.api.internal.file.copy.DuplicateHandlingCopyActionDecorator.execute(DuplicateHandlingCopyActionDecorator.java:50)
	at org.gradle.api.internal.file.copy.CopyActionExecuter.execute(CopyActionExecuter.java:48)
	at org.gradle.api.tasks.AbstractCopyTask.copy(AbstractCopyTask.java:168)
	at org.gradle.language.jvm.tasks.ProcessResources.copy(ProcessResources.java:36)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at org.gradle.internal.reflect.JavaMethod.invoke(JavaMethod.java:125)
	at org.gradle.api.internal.project.taskfactory.StandardTaskAction.doExecute(StandardTaskAction.java:58)
	at org.gradle.api.internal.project.taskfactory.StandardTaskAction.execute(StandardTaskAction.java:51)
	at org.gradle.api.internal.project.taskfactory.StandardTaskAction.execute(StandardTaskAction.java:29)
	at org.gradle.api.internal.tasks.execution.TaskExecution$3.run(TaskExecution.java:268)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.api.internal.tasks.execution.TaskExecution.executeAction(TaskExecution.java:253)
	at org.gradle.api.internal.tasks.execution.TaskExecution.executeActions(TaskExecution.java:236)
	at org.gradle.api.internal.tasks.execution.TaskExecution.executeWithPreviousOutputFiles(TaskExecution.java:219)
	at org.gradle.api.internal.tasks.execution.TaskExecution.execute(TaskExecution.java:185)
	at org.gradle.internal.execution.steps.ExecuteStep.executeInternal(ExecuteStep.java:167)
	at org.gradle.internal.execution.steps.ExecuteStep.access$000(ExecuteStep.java:47)
	at org.gradle.internal.execution.steps.ExecuteStep$1.call(ExecuteStep.java:137)
	at org.gradle.internal.execution.steps.ExecuteStep$1.call(ExecuteStep.java:134)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:210)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:205)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:54)
	at org.gradle.internal.execution.steps.ExecuteStep.execute(ExecuteStep.java:134)
	at org.gradle.internal.execution.steps.ExecuteStep$Mutable.execute(ExecuteStep.java:80)
	at org.gradle.internal.execution.steps.CancelExecutionStep.execute(CancelExecutionStep.java:42)
	at org.gradle.internal.execution.steps.TimeoutStep.executeWithoutTimeout(TimeoutStep.java:75)
	at org.gradle.internal.execution.steps.TimeoutStep.execute(TimeoutStep.java:55)
	at org.gradle.internal.execution.steps.PreCreateOutputParentsStep.execute(PreCreateOutputParentsStep.java:51)
	at org.gradle.internal.execution.steps.PreCreateOutputParentsStep.execute(PreCreateOutputParentsStep.java:29)
	at org.gradle.internal.execution.steps.RemovePreviousOutputsStep.executeMutable(RemovePreviousOutputsStep.java:67)
	at org.gradle.internal.execution.steps.RemovePreviousOutputsStep.executeMutable(RemovePreviousOutputsStep.java:39)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.BroadcastChangingOutputsStep.execute(BroadcastChangingOutputsStep.java:42)
	at org.gradle.internal.execution.steps.BroadcastChangingOutputsStep.execute(BroadcastChangingOutputsStep.java:24)
	at org.gradle.internal.execution.steps.CaptureOutputsAfterExecutionStep.execute(CaptureOutputsAfterExecutionStep.java:69)
	at org.gradle.internal.execution.steps.CaptureOutputsAfterExecutionStep.execute(CaptureOutputsAfterExecutionStep.java:46)
	at org.gradle.internal.execution.steps.ResolveInputChangesStep.executeMutable(ResolveInputChangesStep.java:39)
	at org.gradle.internal.execution.steps.ResolveInputChangesStep.executeMutable(ResolveInputChangesStep.java:28)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.BuildCacheStep.executeWithoutCache(BuildCacheStep.java:189)
	at org.gradle.internal.execution.steps.BuildCacheStep.lambda$execute$1(BuildCacheStep.java:76)
	at org.gradle.internal.Either$Right.fold(Either.java:176)
	at org.gradle.internal.execution.caching.CachingState.fold(CachingState.java:62)
	at org.gradle.internal.execution.steps.BuildCacheStep.execute(BuildCacheStep.java:74)
	at org.gradle.internal.execution.steps.BuildCacheStep.execute(BuildCacheStep.java:49)
	at org.gradle.internal.execution.steps.StoreExecutionStateStep.executeMutable(StoreExecutionStateStep.java:46)
	at org.gradle.internal.execution.steps.StoreExecutionStateStep.executeMutable(StoreExecutionStateStep.java:35)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.executeBecause(SkipUpToDateStep.java:75)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.lambda$execute$2(SkipUpToDateStep.java:53)
	at java.base/java.util.Optional.orElseGet(Optional.java:364)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.execute(SkipUpToDateStep.java:53)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.execute(SkipUpToDateStep.java:35)
	at org.gradle.internal.execution.steps.legacy.MarkSnapshottingInputsFinishedStep.execute(MarkSnapshottingInputsFinishedStep.java:37)
	at org.gradle.internal.execution.steps.legacy.MarkSnapshottingInputsFinishedStep.execute(MarkSnapshottingInputsFinishedStep.java:27)
	at org.gradle.internal.execution.steps.ResolveMutableCachingStateStep.executeDelegate(ResolveMutableCachingStateStep.java:70)
	at org.gradle.internal.execution.steps.ResolveMutableCachingStateStep.executeDelegate(ResolveMutableCachingStateStep.java:32)
	at org.gradle.internal.execution.steps.AbstractResolveCachingStateStep.execute(AbstractResolveCachingStateStep.java:69)
	at org.gradle.internal.execution.steps.AbstractResolveCachingStateStep.execute(AbstractResolveCachingStateStep.java:37)
	at org.gradle.internal.execution.steps.ResolveChangesStep.executeMutable(ResolveChangesStep.java:63)
	at org.gradle.internal.execution.steps.ResolveChangesStep.executeMutable(ResolveChangesStep.java:34)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.ValidateStep$Mutable.executeDelegate(ValidateStep.java:79)
	at org.gradle.internal.execution.steps.ValidateStep$Mutable.executeDelegate(ValidateStep.java:65)
	at org.gradle.internal.execution.steps.ValidateStep.execute(ValidateStep.java:105)
	at org.gradle.internal.execution.steps.ValidateStep$Mutable.execute(ValidateStep.java:65)
	at org.gradle.internal.execution.steps.CaptureMutableStateBeforeExecutionStep.executeMutable(CaptureMutableStateBeforeExecutionStep.java:86)
	at org.gradle.internal.execution.steps.CaptureMutableStateBeforeExecutionStep.execute(CaptureMutableStateBeforeExecutionStep.java:65)
	at org.gradle.internal.execution.steps.CaptureMutableStateBeforeExecutionStep.execute(CaptureMutableStateBeforeExecutionStep.java:45)
	at org.gradle.internal.execution.steps.SkipEmptyMutableWorkStep.executeWithNonEmptySources(SkipEmptyMutableWorkStep.java:210)
	at org.gradle.internal.execution.steps.SkipEmptyMutableWorkStep.executeMutable(SkipEmptyMutableWorkStep.java:90)
	at org.gradle.internal.execution.steps.SkipEmptyMutableWorkStep.executeMutable(SkipEmptyMutableWorkStep.java:53)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.legacy.MarkSnapshottingInputsStartedStep.execute(MarkSnapshottingInputsStartedStep.java:38)
	at org.gradle.internal.execution.steps.LoadPreviousExecutionStateStep.executeMutable(LoadPreviousExecutionStateStep.java:36)
	at org.gradle.internal.execution.steps.LoadPreviousExecutionStateStep.executeMutable(LoadPreviousExecutionStateStep.java:23)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.HandleStaleOutputsStep.executeMutable(HandleStaleOutputsStep.java:77)
	at org.gradle.internal.execution.steps.HandleStaleOutputsStep.executeMutable(HandleStaleOutputsStep.java:43)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.lambda$executeMutable$0(AssignMutableWorkspaceStep.java:34)
	at org.gradle.api.internal.tasks.execution.TaskExecution$4.withWorkspace(TaskExecution.java:314)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.executeMutable(AssignMutableWorkspaceStep.java:30)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.executeMutable(AssignMutableWorkspaceStep.java:21)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.ChoosePipelineStep.execute(ChoosePipelineStep.java:40)
	at org.gradle.internal.execution.steps.ChoosePipelineStep.execute(ChoosePipelineStep.java:23)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.lambda$execute$2(ExecuteWorkBuildOperationFiringStep.java:67)
	at java.base/java.util.Optional.orElseGet(Optional.java:364)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.execute(ExecuteWorkBuildOperationFiringStep.java:67)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.execute(ExecuteWorkBuildOperationFiringStep.java:39)
	at org.gradle.internal.execution.steps.IdentityCacheStep.execute(IdentityCacheStep.java:46)
	at org.gradle.internal.execution.steps.IdentityCacheStep.execute(IdentityCacheStep.java:34)
	at org.gradle.internal.execution.steps.IdentifyStep.execute(IdentifyStep.java:56)
	at org.gradle.internal.execution.steps.IdentifyStep.execute(IdentifyStep.java:38)
	at org.gradle.internal.execution.impl.DefaultExecutionEngine$1.execute(DefaultExecutionEngine.java:68)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.doExecute(DefaultTaskNodeExecutor.java:364)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeTrackingTaskIdentity(DefaultTaskNodeExecutor.java:332)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeFinalizingProperties(DefaultTaskNodeExecutor.java:318)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeSkippingWithNoActions(DefaultTaskNodeExecutor.java:289)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeSkippingOnlyIf(DefaultTaskNodeExecutor.java:272)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeCatchingFailures(DefaultTaskNodeExecutor.java:228)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeWithFallbackOperationId(DefaultTaskNodeExecutor.java:197)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeWithLifecycle(DefaultTaskNodeExecutor.java:171)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.access$000(DefaultTaskNodeExecutor.java:67)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor$1.run(DefaultTaskNodeExecutor.java:136)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.execute(DefaultTaskNodeExecutor.java:133)
	at org.gradle.execution.plan.LocalTaskNode.execute(LocalTaskNode.java:229)
	at org.gradle.execution.DefaultBuildWorkExecutor.lambda$executePlan$0(DefaultBuildWorkExecutor.java:153)
	at org.gradle.execution.plan.DefaultPlanExecutor$ExecutorWorker.lambda$execute$0(DefaultPlanExecutor.java:476)
	at org.gradle.internal.operations.CurrentBuildOperationRef.with(CurrentBuildOperationRef.java:85)
	at org.gradle.execution.plan.DefaultPlanExecutor$ExecutorWorker.execute(DefaultPlanExecutor.java:475)
	at org.gradle.execution.plan.DefaultPlanExecutor$ExecutorWorker.run(DefaultPlanExecutor.java:392)
	at org.gradle.internal.concurrent.ExecutorPolicy$CatchAndRecordFailures.onExecute(ExecutorPolicy.java:65)
	at org.gradle.internal.concurrent.AbstractManagedExecutor$1.run(AbstractManagedExecutor.java:47)
	at java.base/java.util.concurrent.ThreadPoolExecutor.runWorker(ThreadPoolExecutor.java:1090)
	at java.base/java.util.concurrent.ThreadPoolExecutor$Worker.run(ThreadPoolExecutor.java:614)
	at java.base/java.lang.Thread.run(Thread.java:1474)

> Task :1.21.4:processResources
> Task :1.21.8:preprocessResources FROM-CACHE
> Task :1.21.8:processResources
> Task :1.21.10:preprocessResources FROM-CACHE
> Task :1.21.10:processResources
> Task :1.21.11:preprocessResources FROM-CACHE
> Task :1.21.11:processResources
> Task :1.21.4:compileJava UP-TO-DATE
> Task :1.21.4:classes
> Task :26.1:generateIdentityMappingsFromDestinationMinecraftJars
> Task :1.21.4:shadowJar FROM-CACHE
> Task :26.2:generateIdentityMappingsFromDestinationMinecraftJars
> Task :26.1:mergeSourceNamedAndMojangMappings
> Task :26.1:preprocessResources FROM-CACHE
> Task :26.2:generateIdentityMappingsFromSourceMinecraftJars
> Task :26.2:preprocessResources FROM-CACHE
> Task :26.2:processResources
> Task :26.3:generateIdentityMappingsFromDestinationMinecraftJars
> Task :26.1:processResources
> Task :26.3:generateIdentityMappingsFromSourceMinecraftJars
> Task :1.21.5:preprocessCode FROM-CACHE
> Task :1.21.5:compileJava FROM-CACHE
> Task :1.21.5:classes
> Task :1.21.5:shadowJar FROM-CACHE
> Task :1.21.8:preprocessCode FROM-CACHE
> Task :1.21.8:compileJava FROM-CACHE
> Task :1.21.8:classes
> Task :1.21.8:shadowJar FROM-CACHE
> Task :1.21.10:preprocessCode FROM-CACHE

> Task :1.21.10:compileJava
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/trackers/BlockScanner.java:311: error: cannot find symbol
        World world = mod.getPlayer().getWorld();
                                     ^
  symbol:   method getWorld()
  location: class ClientPlayerEntity
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:19: warning: Unsafe is internal proprietary API and may be removed in a future release
            Field theUnsafe = Unsafe.class.getDeclaredField("theUnsafe");
                              ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:21: warning: Unsafe is internal proprietary API and may be removed in a future release
            unsafe = (Unsafe) theUnsafe.get(null);
                      ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/entity/EntityVer.java:39: error: cannot find symbol
        return entity.getPos();
                     ^
  symbol:   method getPos()
  location: variable entity of type Entity
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/util/helpers/InputHelper.java:9: error: incompatible types: long cannot be converted to Window
        return InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow().getHandle(), code);
                                                                                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/util/helpers/LookHelper.java:279: error: cannot find symbol
        World world = entity.getWorld();
                            ^
  symbol:   method getWorld()
  location: variable entity of type Entity
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/mixins/BlockModifiedByPlayerMixin.java:31: error: cannot find symbol
        if (player.getWorld() == world) {
                  ^
  symbol:   method getWorld()
  location: variable player of type PlayerEntity
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/mixins/ChatReadMixin.java:23: error: cannot find symbol
        ChatMessageEvent evt = new ChatMessageEvent(message.getContent().getString(), sender.getName(), MessageTypeVer.getMessageType(params));
                                                                                            ^
  symbol:   method getName()
  location: variable sender of type GameProfile
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/tasks/movement/EscapeFromLavaTask.java:199: error: cannot find symbol
        return mod.getPlayer().getWorld()
                              ^
  symbol:   method getWorld()
  location: class ClientPlayerEntity
Note: Some input files use or override a deprecated API.
Note: Recompile with -Xlint:deprecation for details.
Note: Some input files use unchecked or unsafe operations.
Note: Recompile with -Xlint:unchecked for details.
Note: Some messages have been simplified; recompile with -Xdiags:verbose to get full output
7 errors
8 warnings

> Task :1.21.10:compileJava FAILED
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run_2-1797286472554.json

[Incubating] Problems report is available at: file:///home/runner/work/altoclef-multiversion/altoclef-multiversion/build/reports/problems/problems-report.html

FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':1.21.10:compileJava' (registered by plugin class 'org.gradle.api.plugins.JavaBasePlugin').
> Compilation failed; see the compiler output below.
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
  import sun.misc.Unsafe;
                 ^
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
      private static final Unsafe unsafe;
                           ^
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:19: warning: Unsafe is internal proprietary API and may be removed in a future release
              Field theUnsafe = Unsafe.class.getDeclaredField("theUnsafe");
                                ^
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:21: warning: Unsafe is internal proprietary API and may be removed in a future release
              unsafe = (Unsafe) theUnsafe.get(null);
                        ^
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/trackers/BlockScanner.java:311: error: cannot find symbol
          World world = mod.getPlayer().getWorld();
                                       ^
    symbol:   method getWorld()
    location: class ClientPlayerEntity
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/entity/EntityVer.java:39: error: cannot find symbol
          return entity.getPos();
                       ^
    symbol:   method getPos()
    location: variable entity of type Entity
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/util/helpers/LookHelper.java:279: error: cannot find symbol
          World world = entity.getWorld();
                              ^
    symbol:   method getWorld()
    location: variable entity of type Entity
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/mixins/BlockModifiedByPlayerMixin.java:31: error: cannot find symbol
          if (player.getWorld() == world) {
                    ^
    symbol:   method getWorld()
    location: variable player of type PlayerEntity
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/mixins/ChatReadMixin.java:23: error: cannot find symbol
          ChatMessageEvent evt = new ChatMessageEvent(message.getContent().getString(), sender.getName(), MessageTypeVer.getMessageType(params));
                                                                                              ^
    symbol:   method getName()
    location: variable sender of type GameProfile
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/tasks/movement/EscapeFromLavaTask.java:199: error: cannot find symbol
          return mod.getPlayer().getWorld()
                                ^
    symbol:   method getWorld()
    location: class ClientPlayerEntity
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/util/helpers/InputHelper.java:9: error: incompatible types: long cannot be converted to Window
          return InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow().getHandle(), code);
                                                                                           ^
  Note: Some input files use or override a deprecated API.
  Note: Recompile with -Xlint:deprecation for details.
  Note: Some input files use unchecked or unsafe operations.
  Note: Recompile with -Xlint:unchecked for details.
  Note: Some messages have been simplified; recompile with -Xdiags:verbose to get full output
  7 errors
  8 warnings

* Try:
> Check your code and dependencies to fix the compilation error(s)
> Run with --scan to get full insights from a Build Scan (powered by Develocity).

* Exception is:
org.gradle.api.tasks.TaskExecutionException: Execution failed for task ':1.21.10:compileJava' (registered by plugin class 'org.gradle.api.plugins.JavaBasePlugin').
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.lambda$doExecute$1(DefaultTaskNodeExecutor.java:367)
	at org.gradle.internal.Try$Failure.ifSuccessfulOrElse(Try.java:288)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.doExecute(DefaultTaskNodeExecutor.java:365)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeTrackingTaskIdentity(DefaultTaskNodeExecutor.java:332)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeFinalizingProperties(DefaultTaskNodeExecutor.java:318)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeSkippingWithNoActions(DefaultTaskNodeExecutor.java:289)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeSkippingOnlyIf(DefaultTaskNodeExecutor.java:272)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeCatchingFailures(DefaultTaskNodeExecutor.java:228)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeWithFallbackOperationId(DefaultTaskNodeExecutor.java:197)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeWithLifecycle(DefaultTaskNodeExecutor.java:171)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.access$000(DefaultTaskNodeExecutor.java:67)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor$1.run(DefaultTaskNodeExecutor.java:136)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.execute(DefaultTaskNodeExecutor.java:133)
	at org.gradle.execution.plan.LocalTaskNode.execute(LocalTaskNode.java:229)
	at org.gradle.execution.DefaultBuildWorkExecutor.lambda$executePlan$0(DefaultBuildWorkExecutor.java:153)
	at org.gradle.execution.plan.DefaultPlanExecutor$ExecutorWorker.lambda$execute$0(DefaultPlanExecutor.java:476)
	at org.gradle.internal.operations.CurrentBuildOperationRef.with(CurrentBuildOperationRef.java:85)
	at org.gradle.execution.plan.DefaultPlanExecutor$ExecutorWorker.execute(DefaultPlanExecutor.java:475)
	at org.gradle.execution.plan.DefaultPlanExecutor$ExecutorWorker.run(DefaultPlanExecutor.java:392)
	at org.gradle.execution.plan.DefaultPlanExecutor.process(DefaultPlanExecutor.java:118)
	at org.gradle.execution.DefaultBuildWorkExecutor.executePlan(DefaultBuildWorkExecutor.java:143)
	at org.gradle.execution.DefaultBuildWorkExecutor.displayOrExecutePlan(DefaultBuildWorkExecutor.java:128)
	at org.gradle.execution.DefaultBuildWorkExecutor$1.call(DefaultBuildWorkExecutor.java:79)
	at org.gradle.execution.DefaultBuildWorkExecutor$1.call(DefaultBuildWorkExecutor.java:75)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:210)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:205)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:54)
	at org.gradle.execution.DefaultBuildWorkExecutor.execute(DefaultBuildWorkExecutor.java:75)
	at org.gradle.internal.build.DefaultBuildLifecycleController.lambda$executeTasks$0(DefaultBuildLifecycleController.java:323)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.lambda$tryTransition$0(StateTransitionController.java:235)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:45)
	at org.gradle.internal.model.StateTransitionController.tryTransition(StateTransitionController.java:235)
	at org.gradle.internal.build.DefaultBuildLifecycleController.executeTasks(DefaultBuildLifecycleController.java:314)
	at org.gradle.internal.build.DefaultBuildWorkGraphController$DefaultBuildWorkGraph.runWork(DefaultBuildWorkGraphController.java:207)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$runAndReleaseLocks$0(DefaultWorkerLeaseService.java:296)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAndReleaseLocks(DefaultWorkerLeaseService.java:294)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocksAcquired(DefaultWorkerLeaseService.java:290)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocks(DefaultWorkerLeaseService.java:282)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAsWorkerThread(DefaultWorkerLeaseService.java:132)
	at org.gradle.composite.internal.DefaultBuildController.doRun(DefaultBuildController.java:182)
	at org.gradle.composite.internal.DefaultBuildController$BuildOpRunnable.lambda$run$0(DefaultBuildController.java:199)
	at org.gradle.internal.operations.CurrentBuildOperationRef.with(CurrentBuildOperationRef.java:85)
	at org.gradle.composite.internal.DefaultBuildController$BuildOpRunnable.run(DefaultBuildController.java:199)
	at org.gradle.internal.concurrent.ExecutorPolicy$CatchAndRecordFailures.onExecute(ExecutorPolicy.java:65)
	at org.gradle.internal.concurrent.AbstractManagedExecutor$1.run(AbstractManagedExecutor.java:47)
Caused by: org.gradle.api.internal.tasks.compile.CompilationFailedException: Compilation failed; see the compiler output below.
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/trackers/BlockScanner.java:311: error: cannot find symbol
        World world = mod.getPlayer().getWorld();
                                     ^
  symbol:   method getWorld()
  location: class ClientPlayerEntity
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:19: warning: Unsafe is internal proprietary API and may be removed in a future release
            Field theUnsafe = Unsafe.class.getDeclaredField("theUnsafe");
                              ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:21: warning: Unsafe is internal proprietary API and may be removed in a future release
            unsafe = (Unsafe) theUnsafe.get(null);
                      ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/entity/EntityVer.java:39: error: cannot find symbol
        return entity.getPos();
                     ^
  symbol:   method getPos()
  location: variable entity of type Entity
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/util/helpers/InputHelper.java:9: error: incompatible types: long cannot be converted to Window
        return InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow().getHandle(), code);
                                                                                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/util/helpers/LookHelper.java:279: error: cannot find symbol
        World world = entity.getWorld();
                            ^
  symbol:   method getWorld()
  location: variable entity of type Entity
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/mixins/BlockModifiedByPlayerMixin.java:31: error: cannot find symbol
        if (player.getWorld() == world) {
                  ^
  symbol:   method getWorld()
  location: variable player of type PlayerEntity
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/mixins/ChatReadMixin.java:23: error: cannot find symbol
        ChatMessageEvent evt = new ChatMessageEvent(message.getContent().getString(), sender.getName(), MessageTypeVer.getMessageType(params));
                                                                                            ^
  symbol:   method getName()
  location: variable sender of type GameProfile
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/tasks/movement/EscapeFromLavaTask.java:199: error: cannot find symbol
        return mod.getPlayer().getWorld()
                              ^
  symbol:   method getWorld()
  location: class ClientPlayerEntity
Note: Some input files use or override a deprecated API.
Note: Recompile with -Xlint:deprecation for details.
Note: Some input files use unchecked or unsafe operations.
Note: Recompile with -Xlint:unchecked for details.
Note: Some messages have been simplified; recompile with -Xdiags:verbose to get full output
7 errors
8 warnings
	at org.gradle.api.internal.tasks.compile.JdkJavaCompiler.execute(JdkJavaCompiler.java:88)
	at org.gradle.api.internal.tasks.compile.JdkJavaCompiler.execute(JdkJavaCompiler.java:49)
	at org.gradle.api.internal.tasks.compile.NormalizingJavaCompiler.delegateAndHandleErrors(NormalizingJavaCompiler.java:98)
	at org.gradle.api.internal.tasks.compile.NormalizingJavaCompiler.execute(NormalizingJavaCompiler.java:52)
	at org.gradle.api.internal.tasks.compile.NormalizingJavaCompiler.execute(NormalizingJavaCompiler.java:38)
	at org.gradle.api.internal.tasks.compile.AnnotationProcessorDiscoveringCompiler.execute(AnnotationProcessorDiscoveringCompiler.java:52)
	at org.gradle.api.internal.tasks.compile.AnnotationProcessorDiscoveringCompiler.execute(AnnotationProcessorDiscoveringCompiler.java:38)
	at org.gradle.api.internal.tasks.compile.ModuleApplicationNameWritingCompiler.execute(ModuleApplicationNameWritingCompiler.java:46)
	at org.gradle.api.internal.tasks.compile.ModuleApplicationNameWritingCompiler.execute(ModuleApplicationNameWritingCompiler.java:36)
	at org.gradle.jvm.toolchain.internal.DefaultToolchainJavaCompiler.execute(DefaultToolchainJavaCompiler.java:57)
	at org.gradle.api.tasks.compile.JavaCompile.lambda$createToolchainCompiler$0(JavaCompile.java:213)
	at org.gradle.api.internal.tasks.compile.CleaningJavaCompiler.execute(CleaningJavaCompiler.java:53)
	at org.gradle.api.internal.tasks.compile.incremental.IncrementalCompilerFactory.lambda$createRebuildAllCompiler$0(IncrementalCompilerFactory.java:55)
	at org.gradle.api.internal.tasks.compile.incremental.SelectiveCompiler.execute(SelectiveCompiler.java:70)
	at org.gradle.api.internal.tasks.compile.incremental.SelectiveCompiler.execute(SelectiveCompiler.java:44)
	at org.gradle.api.internal.tasks.compile.incremental.IncrementalResultStoringCompiler.execute(IncrementalResultStoringCompiler.java:66)
	at org.gradle.api.internal.tasks.compile.incremental.IncrementalResultStoringCompiler.execute(IncrementalResultStoringCompiler.java:52)
	at org.gradle.api.internal.tasks.compile.CompileJavaBuildOperationReportingCompiler$CompileOperation.call(CompileJavaBuildOperationReportingCompiler.java:78)
	at org.gradle.api.internal.tasks.compile.CompileJavaBuildOperationReportingCompiler$CompileOperation.call(CompileJavaBuildOperationReportingCompiler.java:52)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:210)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:205)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:54)
	at org.gradle.api.internal.tasks.compile.CompileJavaBuildOperationReportingCompiler.execute(CompileJavaBuildOperationReportingCompiler.java:49)
	at org.gradle.api.tasks.compile.JavaCompile.performCompilation(JavaCompile.java:231)
	at org.gradle.api.tasks.compile.JavaCompile.performIncrementalCompilation(JavaCompile.java:172)
	at org.gradle.api.tasks.compile.JavaCompile.compile(JavaCompile.java:157)
	at org.gradle.internal.reflect.JavaMethod.invoke(JavaMethod.java:125)
	at org.gradle.api.internal.project.taskfactory.IncrementalTaskAction.doExecute(IncrementalTaskAction.java:45)
	at org.gradle.api.internal.project.taskfactory.StandardTaskAction.execute(StandardTaskAction.java:51)
	at org.gradle.api.internal.project.taskfactory.IncrementalTaskAction.execute(IncrementalTaskAction.java:26)
	at org.gradle.api.internal.project.taskfactory.StandardTaskAction.execute(StandardTaskAction.java:29)
	at org.gradle.api.internal.tasks.execution.TaskExecution$3.run(TaskExecution.java:268)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.api.internal.tasks.execution.TaskExecution.executeAction(TaskExecution.java:253)
	at org.gradle.api.internal.tasks.execution.TaskExecution.executeActions(TaskExecution.java:236)
	at org.gradle.api.internal.tasks.execution.TaskExecution.executeWithPreviousOutputFiles(TaskExecution.java:219)
	at org.gradle.api.internal.tasks.execution.TaskExecution.execute(TaskExecution.java:185)
	at org.gradle.internal.execution.steps.ExecuteStep.executeInternal(ExecuteStep.java:167)
	at org.gradle.internal.execution.steps.ExecuteStep.access$000(ExecuteStep.java:47)
	at org.gradle.internal.execution.steps.ExecuteStep$1.call(ExecuteStep.java:137)
	at org.gradle.internal.execution.steps.ExecuteStep$1.call(ExecuteStep.java:134)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:210)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:205)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:54)
	at org.gradle.internal.execution.steps.ExecuteStep.execute(ExecuteStep.java:134)
	at org.gradle.internal.execution.steps.ExecuteStep$Mutable.execute(ExecuteStep.java:80)
	at org.gradle.internal.execution.steps.CancelExecutionStep.execute(CancelExecutionStep.java:42)
	at org.gradle.internal.execution.steps.TimeoutStep.executeWithoutTimeout(TimeoutStep.java:75)
	at org.gradle.internal.execution.steps.TimeoutStep.execute(TimeoutStep.java:55)
	at org.gradle.internal.execution.steps.PreCreateOutputParentsStep.execute(PreCreateOutputParentsStep.java:51)
	at org.gradle.internal.execution.steps.PreCreateOutputParentsStep.execute(PreCreateOutputParentsStep.java:29)
	at org.gradle.internal.execution.steps.RemovePreviousOutputsStep.executeMutable(RemovePreviousOutputsStep.java:67)
	at org.gradle.internal.execution.steps.RemovePreviousOutputsStep.executeMutable(RemovePreviousOutputsStep.java:39)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.BroadcastChangingOutputsStep.execute(BroadcastChangingOutputsStep.java:42)
	at org.gradle.internal.execution.steps.BroadcastChangingOutputsStep.execute(BroadcastChangingOutputsStep.java:24)
	at org.gradle.internal.execution.steps.CaptureOutputsAfterExecutionStep.execute(CaptureOutputsAfterExecutionStep.java:69)
	at org.gradle.internal.execution.steps.CaptureOutputsAfterExecutionStep.execute(CaptureOutputsAfterExecutionStep.java:46)
	at org.gradle.internal.execution.steps.ResolveInputChangesStep.executeMutable(ResolveInputChangesStep.java:39)
	at org.gradle.internal.execution.steps.ResolveInputChangesStep.executeMutable(ResolveInputChangesStep.java:28)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.BuildCacheStep.executeWithoutCache(BuildCacheStep.java:189)
	at org.gradle.internal.execution.steps.BuildCacheStep.executeAndStoreInCache(BuildCacheStep.java:145)
	at org.gradle.internal.execution.steps.BuildCacheStep.lambda$executeWithCache$3(BuildCacheStep.java:104)
	at org.gradle.internal.execution.steps.BuildCacheStep.lambda$executeWithCache$1(BuildCacheStep.java:104)
	at org.gradle.internal.Try$Success.map(Try.java:170)
	at org.gradle.internal.execution.steps.BuildCacheStep.executeWithCache(BuildCacheStep.java:88)
	at org.gradle.internal.execution.steps.BuildCacheStep.lambda$execute$0(BuildCacheStep.java:75)
	at org.gradle.internal.Either$Left.fold(Either.java:116)
	at org.gradle.internal.execution.caching.CachingState.fold(CachingState.java:62)
	at org.gradle.internal.execution.steps.BuildCacheStep.execute(BuildCacheStep.java:74)
	at org.gradle.internal.execution.steps.BuildCacheStep.execute(BuildCacheStep.java:49)
	at org.gradle.internal.execution.steps.StoreExecutionStateStep.executeMutable(StoreExecutionStateStep.java:46)
	at org.gradle.internal.execution.steps.StoreExecutionStateStep.executeMutable(StoreExecutionStateStep.java:35)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.executeBecause(SkipUpToDateStep.java:75)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.lambda$execute$2(SkipUpToDateStep.java:53)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.execute(SkipUpToDateStep.java:53)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.execute(SkipUpToDateStep.java:35)
	at org.gradle.internal.execution.steps.legacy.MarkSnapshottingInputsFinishedStep.execute(MarkSnapshottingInputsFinishedStep.java:37)
	at org.gradle.internal.execution.steps.legacy.MarkSnapshottingInputsFinishedStep.execute(MarkSnapshottingInputsFinishedStep.java:27)
	at org.gradle.internal.execution.steps.ResolveMutableCachingStateStep.executeDelegate(ResolveMutableCachingStateStep.java:70)
	at org.gradle.internal.execution.steps.ResolveMutableCachingStateStep.executeDelegate(ResolveMutableCachingStateStep.java:32)
	at org.gradle.internal.execution.steps.AbstractResolveCachingStateStep.execute(AbstractResolveCachingStateStep.java:69)
	at org.gradle.internal.execution.steps.AbstractResolveCachingStateStep.execute(AbstractResolveCachingStateStep.java:37)
	at org.gradle.internal.execution.steps.ResolveChangesStep.executeMutable(ResolveChangesStep.java:63)
	at org.gradle.internal.execution.steps.ResolveChangesStep.executeMutable(ResolveChangesStep.java:34)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.ValidateStep$Mutable.executeDelegate(ValidateStep.java:79)
	at org.gradle.internal.execution.steps.ValidateStep$Mutable.executeDelegate(ValidateStep.java:65)
	at org.gradle.internal.execution.steps.ValidateStep.execute(ValidateStep.java:105)
	at org.gradle.internal.execution.steps.ValidateStep$Mutable.execute(ValidateStep.java:65)
	at org.gradle.internal.execution.steps.CaptureMutableStateBeforeExecutionStep.executeMutable(CaptureMutableStateBeforeExecutionStep.java:86)
	at org.gradle.internal.execution.steps.CaptureMutableStateBeforeExecutionStep.execute(CaptureMutableStateBeforeExecutionStep.java:65)
	at org.gradle.internal.execution.steps.CaptureMutableStateBeforeExecutionStep.execute(CaptureMutableStateBeforeExecutionStep.java:45)
	at org.gradle.internal.execution.steps.SkipEmptyMutableWorkStep.executeWithNonEmptySources(SkipEmptyMutableWorkStep.java:210)
	at org.gradle.internal.execution.steps.SkipEmptyMutableWorkStep.executeMutable(SkipEmptyMutableWorkStep.java:90)
	at org.gradle.internal.execution.steps.SkipEmptyMutableWorkStep.executeMutable(SkipEmptyMutableWorkStep.java:53)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.legacy.MarkSnapshottingInputsStartedStep.execute(MarkSnapshottingInputsStartedStep.java:38)
	at org.gradle.internal.execution.steps.LoadPreviousExecutionStateStep.executeMutable(LoadPreviousExecutionStateStep.java:36)
	at org.gradle.internal.execution.steps.LoadPreviousExecutionStateStep.executeMutable(LoadPreviousExecutionStateStep.java:23)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.HandleStaleOutputsStep.executeMutable(HandleStaleOutputsStep.java:77)
	at org.gradle.internal.execution.steps.HandleStaleOutputsStep.executeMutable(HandleStaleOutputsStep.java:43)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.lambda$executeMutable$0(AssignMutableWorkspaceStep.java:34)
	at org.gradle.api.internal.tasks.execution.TaskExecution$4.withWorkspace(TaskExecution.java:314)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.executeMutable(AssignMutableWorkspaceStep.java:30)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.executeMutable(AssignMutableWorkspaceStep.java:21)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.ChoosePipelineStep.execute(ChoosePipelineStep.java:40)
	at org.gradle.internal.execution.steps.ChoosePipelineStep.execute(ChoosePipelineStep.java:23)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.lambda$execute$2(ExecuteWorkBuildOperationFiringStep.java:67)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.execute(ExecuteWorkBuildOperationFiringStep.java:67)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.execute(ExecuteWorkBuildOperationFiringStep.java:39)
	at org.gradle.internal.execution.steps.IdentityCacheStep.execute(IdentityCacheStep.java:46)
	at org.gradle.internal.execution.steps.IdentityCacheStep.execute(IdentityCacheStep.java:34)
	at org.gradle.internal.execution.steps.IdentifyStep.execute(IdentifyStep.java:56)
	at org.gradle.internal.execution.steps.IdentifyStep.execute(IdentifyStep.java:38)
	at org.gradle.internal.execution.impl.DefaultExecutionEngine$1.execute(DefaultExecutionEngine.java:68)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.doExecute(DefaultTaskNodeExecutor.java:364)
	... 55 more


BUILD FAILED in 19s
38 actionable tasks: 14 executed, 14 from cache, 10 up-to-date
compile-26.3_FAILED (rc=1)

## 7. compileJava legacy 1.21.11 (Mojmap 切点上沿) [RUNNER]
>>> [RUNNER] compile-1.21.11 :: timeout 900s :: ./gradlew :1.21.11:compileJava -Ptarget=legacy -Pbaritone.repo=file:///home/runner/work/altoclef-multiversion/altoclef-multiversion/local-maven --no-daemon --stacktrace
WARNING: A restricted method in java.lang.System has been called
WARNING: java.lang.System::load has been called by net.rubygrapefruit.platform.internal.NativeLibraryLoader in an unnamed module (file:/home/runner/.gradle/wrapper/dists/gradle-9.8.0-bin/3m7h6ceboy5k31n8kzwzuxssm/gradle-9.8.0/lib/native-platform-0.22-milestone-29.jar)
WARNING: Use --enable-native-access=ALL-UNNAMED to avoid a warning for callers in this module
WARNING: Restricted methods will be blocked in a future release unless native access is enabled

To honour the JVM settings for this build a single-use Daemon process will be forked. For more on this, please refer to https://docs.gradle.org/9.8.0/userguide/gradle_daemon.html#sec:disabling_the_daemon in the Gradle documentation.
Daemon will be stopped at the end of the build 
> Task :remap:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :preprocessor:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :preprocessor:pluginDescriptors UP-TO-DATE
> Task :preprocessor:processResources UP-TO-DATE
> Task :remap:compileKotlin UP-TO-DATE
> Task :remap:compileJava NO-SOURCE
> Task :remap:processResources NO-SOURCE
> Task :remap:classes UP-TO-DATE
> Task :remap:jar UP-TO-DATE
> Task :preprocessor:compileKotlin UP-TO-DATE
> Task :preprocessor:compileJava NO-SOURCE
> Task :preprocessor:compileGroovy NO-SOURCE
> Task :preprocessor:classes UP-TO-DATE
> Task :preprocessor:jar UP-TO-DATE

> Configure project :1.21.4
Fabric Loom: 1.19.7
Failed to parse fabric.mod.json: /home/runner/work/altoclef-multiversion/altoclef-multiversion/src/main/resources/fabric.mod.json
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.3
Fabric Loom: 1.19.7
Build file '/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle': line 422
Properties should be assigned using the 'propName = value' syntax. Setting a property via the Gradle-generated 'propName value' or 'propName(value)' syntax in Groovy DSL has been deprecated. This is scheduled to be removed in Gradle 10. Use assignment ('duplicatesStrategy = <value>') instead. Consult the upgrading guide for further information: https://docs.gradle.org/9.8.0/userguide/upgrading_version_8.html#groovy_space_assignment_syntax
	at org.gradle.internal.instantiation.generator.AsmBackedClassGenerator.logGroovySpaceAssignmentDeprecation(AsmBackedClassGenerator.java:264)
	at org.gradle.api.internal.file.copy.CopySpecWrapper_Decorated.duplicatesStrategy(Unknown Source)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19$_closure40.doCall$original(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:422)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19$_closure40.doCall(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at groovy.lang.Closure.call(Closure.java:433)
	at groovy.lang.Closure.call(Closure.java:422)
	at org.gradle.util.internal.ClosureBackedAction.execute(ClosureBackedAction.java:73)
	at org.gradle.api.internal.file.copy.DefaultCopySpec.from(DefaultCopySpec.java:170)
	at org.gradle.api.tasks.AbstractCopyTask.from(AbstractCopyTask.java:321)
	at org.gradle.api.tasks.AbstractCopyTask.from(AbstractCopyTask.java:71)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at org.gradle.internal.extensibility.ExtensibleDynamicObject.doTryInvokeMethod(ExtensibleDynamicObject.java:345)
	at org.gradle.internal.extensibility.ExtensibleDynamicObject.tryInvokeMethod(ExtensibleDynamicObject.java:394)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19.doCall$original(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:421)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19.doCall(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at groovy.lang.Closure.call(Closure.java:433)
	at groovy.lang.Closure.call(Closure.java:422)
	at org.gradle.util.internal.ClosureBackedAction.execute(ClosureBackedAction.java:73)
	at org.gradle.util.internal.ConfigureUtil.configureTarget(ConfigureUtil.java:166)
	at org.gradle.util.internal.ConfigureUtil.configureSelf(ConfigureUtil.java:142)
	at org.gradle.api.internal.AbstractTask.configure(AbstractTask.java:726)
	at org.gradle.api.DefaultTask.configure(DefaultTask.java:323)
	at org.gradle.api.DefaultTask.configure(DefaultTask.java:47)
	at org.gradle.util.internal.ConfigureUtil.configure(ConfigureUtil.java:105)
	at org.gradle.util.internal.ConfigureUtil$WrappedConfigureAction.execute(ConfigureUtil.java:178)
	at org.gradle.api.internal.DefaultMutationGuard$1.execute(DefaultMutationGuard.java:66)
	at org.gradle.api.internal.DefaultMutationGuard$1.execute(DefaultMutationGuard.java:66)
	at org.gradle.api.internal.DefaultNamedDomainObjectCollection$ExistingNamedDomainObjectProvider.configure(DefaultNamedDomainObjectCollection.java:910)
	at org.gradle.api.internal.tasks.DefaultTaskCollection$ExistingTaskProvider.configure(DefaultTaskCollection.java:217)
	at org.gradle.api.internal.DefaultNamedDomainObjectCollection.named(DefaultNamedDomainObjectCollection.java:398)
	at org.gradle.api.internal.tasks.DefaultTaskCollection.named(DefaultTaskCollection.java:134)
	at org.gradle.api.internal.tasks.DefaultTaskCollection.named(DefaultTaskCollection.java:47)
	at org.gradle.api.internal.tasks.DefaultTaskContainer_Decorated.named(Unknown Source)
	at build_21eacjo5m35ttqypzj44x740m.run(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:406)
	at org.gradle.groovy.scripts.internal.DefaultScriptRunnerFactory$ScriptRunnerImpl.run(DefaultScriptRunnerFactory.java:91)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.lambda$apply$1(DefaultScriptPluginFactory.java:141)
	at org.gradle.configuration.ProjectScriptTarget.addConfiguration(ProjectScriptTarget.java:79)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.apply(DefaultScriptPluginFactory.java:144)
	at org.gradle.configuration.BuildOperationScriptPlugin$1.run(BuildOperationScriptPlugin.java:68)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.BuildOperationScriptPlugin.lambda$apply$0(BuildOperationScriptPlugin.java:65)
	at org.gradle.internal.code.DefaultUserCodeApplicationContext.apply(DefaultUserCodeApplicationContext.java:44)
	at org.gradle.configuration.BuildOperationScriptPlugin.apply(BuildOperationScriptPlugin.java:65)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:46)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:27)
	at org.gradle.configuration.project.ConfigureActionsProjectEvaluator.evaluate(ConfigureActionsProjectEvaluator.java:35)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.lambda$run$0(LifecycleProjectEvaluator.java:109)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.run(LifecycleProjectEvaluator.java:100)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.project.LifecycleProjectEvaluator.evaluate(LifecycleProjectEvaluator.java:72)
	at org.gradle.api.internal.project.DefaultProject.evaluateUnchecked(DefaultProject.java:773)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$1(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$withProjectLock$0(DefaultProjectState.java:234)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$runAndReleaseLocks$0(DefaultWorkerLeaseService.java:296)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAndReleaseLocks(DefaultWorkerLeaseService.java:294)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocksAcquired(DefaultWorkerLeaseService.java:290)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$withReplacedLocks$0(DefaultWorkerLeaseService.java:446)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$withoutLocks$0(DefaultWorkerLeaseService.java:375)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withoutLocks(DefaultWorkerLeaseService.java:373)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withReplacedLocks(DefaultWorkerLeaseService.java:445)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:257)
	at org.gradle.api.internal.project.DefaultProjectState.withProjectLock(DefaultProjectState.java:233)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$0(ProjectLifecycleController.java:96)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$maybeTransitionIfNotCurrentlyTransitioning$0(StateTransitionController.java:257)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.maybeTransitionIfNotCurrentlyTransitioning(StateTransitionController.java:253)
	at org.gradle.api.internal.project.ProjectLifecycleController.ensureSelfConfigured(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.ensureConfigured(DefaultProjectState.java:190)
	at org.gradle.api.internal.project.DefaultProject.evaluationDependsOn(DefaultProject.java:851)
	at org.gradle.api.internal.project.DefaultProject.evaluationDependsOn(DefaultProject.java:843)
	at org.gradle.api.internal.project.MutableStateAccessAwareProject.evaluationDependsOn(MutableStateAccessAwareProject.java:727)
	at com.replaymod.gradle.preprocess.PreprocessPlugin.apply(PreprocessPlugin.kt:106)
	at com.replaymod.gradle.preprocess.PreprocessPlugin.apply(PreprocessPlugin.kt:24)
	at org.gradle.api.internal.plugins.ImperativeOnlyPluginTarget.applyImperative(ImperativeOnlyPluginTarget.java:54)
	at org.gradle.api.internal.plugins.RuleBasedPluginTarget.applyImperative(RuleBasedPluginTarget.java:52)
	at org.gradle.api.internal.plugins.DefaultPluginManager.addPlugin(DefaultPluginManager.java:191)
	at org.gradle.api.internal.plugins.DefaultPluginManager.access$200(DefaultPluginManager.java:53)
	at org.gradle.api.internal.plugins.DefaultPluginManager$AddPluginBuildOperation.run(DefaultPluginManager.java:286)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.api.internal.plugins.DefaultPluginManager.lambda$doApply$0(DefaultPluginManager.java:170)
	at org.gradle.internal.code.DefaultUserCodeApplicationContext.apply(DefaultUserCodeApplicationContext.java:44)
	at org.gradle.api.internal.plugins.DefaultPluginManager.doApply(DefaultPluginManager.java:169)
	at org.gradle.api.internal.plugins.DefaultPluginManager.apply(DefaultPluginManager.java:148)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction.applyType(DefaultObjectConfigurationAction.java:162)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction.access$200(DefaultObjectConfigurationAction.java:44)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction$3.run(DefaultObjectConfigurationAction.java:99)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction.execute(DefaultObjectConfigurationAction.java:185)
	at org.gradle.api.internal.project.AbstractPluginAware.apply(AbstractPluginAware.java:49)
	at org.gradle.api.internal.project.DefaultProject.apply(DefaultProject.java:1480)
	at org.gradle.api.internal.project.ProjectScript.apply(ProjectScript.java:37)
	at build_21eacjo5m35ttqypzj44x740m.run(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:66)
	at org.gradle.groovy.scripts.internal.DefaultScriptRunnerFactory$ScriptRunnerImpl.run(DefaultScriptRunnerFactory.java:91)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.lambda$apply$1(DefaultScriptPluginFactory.java:141)
	at org.gradle.configuration.ProjectScriptTarget.addConfiguration(ProjectScriptTarget.java:79)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.apply(DefaultScriptPluginFactory.java:144)
	at org.gradle.configuration.BuildOperationScriptPlugin$1.run(BuildOperationScriptPlugin.java:68)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.BuildOperationScriptPlugin.lambda$apply$0(BuildOperationScriptPlugin.java:65)
	at org.gradle.internal.code.DefaultUserCodeApplicationContext.apply(DefaultUserCodeApplicationContext.java:44)
	at org.gradle.configuration.BuildOperationScriptPlugin.apply(BuildOperationScriptPlugin.java:65)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:46)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:27)
	at org.gradle.configuration.project.ConfigureActionsProjectEvaluator.evaluate(ConfigureActionsProjectEvaluator.java:35)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.lambda$run$0(LifecycleProjectEvaluator.java:109)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.run(LifecycleProjectEvaluator.java:100)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.project.LifecycleProjectEvaluator.evaluate(LifecycleProjectEvaluator.java:72)
	at org.gradle.api.internal.project.DefaultProject.evaluateUnchecked(DefaultProject.java:773)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$1(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$withProjectLock$0(DefaultProjectState.java:234)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$runAndReleaseLocks$0(DefaultWorkerLeaseService.java:296)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAndReleaseLocks(DefaultWorkerLeaseService.java:294)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocksAcquired(DefaultWorkerLeaseService.java:290)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$withReplacedLocks$0(DefaultWorkerLeaseService.java:446)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withoutLocks(DefaultWorkerLeaseService.java:368)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withReplacedLocks(DefaultWorkerLeaseService.java:445)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:257)
	at org.gradle.api.internal.project.DefaultProjectState.withProjectLock(DefaultProjectState.java:233)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$0(ProjectLifecycleController.java:96)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$maybeTransitionIfNotCurrentlyTransitioning$0(StateTransitionController.java:257)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.maybeTransitionIfNotCurrentlyTransitioning(StateTransitionController.java:253)
	at org.gradle.api.internal.project.ProjectLifecycleController.ensureSelfConfigured(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.ensureConfigured(DefaultProjectState.java:190)
	at org.gradle.execution.TaskPathProjectEvaluator.configureHierarchy(TaskPathProjectEvaluator.java:79)
	at org.gradle.configuration.DefaultProjectsPreparer.prepareProjects(DefaultProjectsPreparer.java:52)
	at org.gradle.configuration.BuildTreePreparingProjectsPreparer.prepareProjects(BuildTreePreparingProjectsPreparer.java:65)
	at org.gradle.configuration.BuildOperationFiringProjectsPreparer$ConfigureBuild.run(BuildOperationFiringProjectsPreparer.java:52)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.BuildOperationFiringProjectsPreparer.prepareProjects(BuildOperationFiringProjectsPreparer.java:40)
	at org.gradle.initialization.VintageBuildModelController.lambda$prepareProjects$0(VintageBuildModelController.java:83)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$transitionIfNotPreviously$0(StateTransitionController.java:271)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.transitionIfNotPreviously(StateTransitionController.java:267)
	at org.gradle.initialization.VintageBuildModelController.prepareProjects(VintageBuildModelController.java:83)
	at org.gradle.initialization.VintageBuildModelController.prepareToScheduleTasks(VintageBuildModelController.java:70)
	at org.gradle.internal.build.DefaultBuildLifecycleController.lambda$prepareToScheduleTasks$0(DefaultBuildLifecycleController.java:185)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$maybeTransition$0(StateTransitionController.java:248)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.maybeTransition(StateTransitionController.java:244)
	at org.gradle.internal.build.DefaultBuildLifecycleController.prepareToScheduleTasks(DefaultBuildLifecycleController.java:183)
	at org.gradle.internal.buildtree.DefaultBuildTreeWorkPreparer.scheduleRequestedTasks(DefaultBuildTreeWorkPreparer.java:35)
	at org.gradle.internal.cc.impl.barrier.BarrierAwareBuildTreeWorkPreparer.scheduleRequestedTasks$lambda$0(BarrierAwareBuildTreeWorkPreparer.kt:34)
	at org.gradle.internal.cc.impl.barrier.VintageConfigurationTimeActionRunner.runConfigurationTimeAction(VintageConfigurationTimeActionRunner.kt:48)
	at org.gradle.internal.cc.impl.barrier.BarrierAwareBuildTreeWorkPreparer.scheduleRequestedTasks(BarrierAwareBuildTreeWorkPreparer.kt:33)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1$finalizedGraph$1.call(VintageBuildTreeWorkController.kt:37)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1$finalizedGraph$1.call(VintageBuildTreeWorkController.kt:37)
	at org.gradle.internal.Try.ofFailable(Try.java:46)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1.apply(VintageBuildTreeWorkController.kt:37)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1.apply(VintageBuildTreeWorkController.kt:36)
	at org.gradle.composite.internal.DefaultIncludedBuildTaskGraph.withNewWorkGraph(DefaultIncludedBuildTaskGraph.java:115)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController.scheduleAndRunRequestedTasks(VintageBuildTreeWorkController.kt:36)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.lambda$scheduleAndRunTasks$0(DefaultBuildTreeLifecycleController.java:79)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.lambda$runBuild$0(DefaultBuildTreeLifecycleController.java:159)
	at org.gradle.internal.model.StateTransitionController.lambda$transition$2(StateTransitionController.java:227)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.lambda$transition$1(StateTransitionController.java:227)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:45)
	at org.gradle.internal.model.StateTransitionController.transition(StateTransitionController.java:227)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.runBuild(DefaultBuildTreeLifecycleController.java:156)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.scheduleAndRunTasks(DefaultBuildTreeLifecycleController.java:79)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.scheduleAndRunTasks(DefaultBuildTreeLifecycleController.java:74)
	at org.gradle.tooling.internal.provider.ExecuteBuildActionRunner.run(ExecuteBuildActionRunner.java:31)
	at org.gradle.launcher.exec.ChainingBuildActionRunner.run(ChainingBuildActionRunner.java:35)
	at org.gradle.internal.buildtree.ProblemReportingBuildActionRunner.run(ProblemReportingBuildActionRunner.java:55)
	at org.gradle.launcher.exec.BuildOutcomeReportingBuildActionRunner.run(BuildOutcomeReportingBuildActionRunner.java:83)
	at org.gradle.tooling.internal.provider.FileSystemWatchingBuildActionRunner.run(FileSystemWatchingBuildActionRunner.java:118)
	at org.gradle.launcher.exec.BuildCompletionNotifyingBuildActionRunner.run(BuildCompletionNotifyingBuildActionRunner.java:64)
	at org.gradle.launcher.exec.RootBuildLifecycleBuildActionExecutor.lambda$execute$0(RootBuildLifecycleBuildActionExecutor.java:99)
	at org.gradle.composite.internal.DefaultRootBuildState.run(DefaultRootBuildState.java:119)
	at org.gradle.launcher.exec.RootBuildLifecycleBuildActionExecutor.execute(RootBuildLifecycleBuildActionExecutor.java:99)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.runBuildTreeLifecycle(DefaultBuildTreeActionExecutor.java:132)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.access$200(DefaultBuildTreeActionExecutor.java:54)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor$2.call(DefaultBuildTreeActionExecutor.java:104)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor$2.call(DefaultBuildTreeActionExecutor.java:99)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:210)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:205)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:54)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.runAsBuildOperation(DefaultBuildTreeActionExecutor.java:99)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.lambda$runBuildTreeAction$0(DefaultBuildTreeActionExecutor.java:93)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$runAndReleaseLocks$0(DefaultWorkerLeaseService.java:296)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAndReleaseLocks(DefaultWorkerLeaseService.java:294)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocksAcquired(DefaultWorkerLeaseService.java:290)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocks(DefaultWorkerLeaseService.java:282)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAsWorkerThread(DefaultWorkerLeaseService.java:132)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.runBuildTreeAction(DefaultBuildTreeActionExecutor.java:93)
	at org.gradle.tooling.internal.provider.continuous.ContinuousBuildActionExecutor.execute(ContinuousBuildActionExecutor.java:111)
	at org.gradle.tooling.internal.provider.SubscribableBuildActionExecutor.execute(SubscribableBuildActionExecutor.java:64)
	at org.gradle.internal.session.DefaultBuildSessionContext.execute(DefaultBuildSessionContext.java:46)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor$ActionImpl.apply(BuildSessionLifecycleBuildActionExecutor.java:106)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor$ActionImpl.apply(BuildSessionLifecycleBuildActionExecutor.java:94)
	at org.gradle.internal.session.BuildSessionState.run(BuildSessionState.java:73)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor.execute(BuildSessionLifecycleBuildActionExecutor.java:67)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor.execute(BuildSessionLifecycleBuildActionExecutor.java:45)
	at org.gradle.internal.buildprocess.execution.StartParamsValidatingActionExecutor.execute(StartParamsValidatingActionExecutor.java:57)
	at org.gradle.internal.buildprocess.execution.StartParamsValidatingActionExecutor.execute(StartParamsValidatingActionExecutor.java:32)
	at org.gradle.internal.buildprocess.execution.SessionFailureReportingActionExecutor.execute(SessionFailureReportingActionExecutor.java:51)
	at org.gradle.internal.buildprocess.execution.SessionFailureReportingActionExecutor.execute(SessionFailureReportingActionExecutor.java:39)
	at org.gradle.internal.buildprocess.execution.SetupLoggingActionExecutor.execute(SetupLoggingActionExecutor.java:47)
	at org.gradle.internal.buildprocess.execution.SetupLoggingActionExecutor.execute(SetupLoggingActionExecutor.java:31)
	at org.gradle.launcher.daemon.server.exec.ExecuteBuild.doBuild(ExecuteBuild.java:70)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.WatchForDisconnection.execute(WatchForDisconnection.java:39)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.ResetDeprecationLogger.execute(ResetDeprecationLogger.java:29)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.RequestStopIfSingleUsedDaemon.execute(RequestStopIfSingleUsedDaemon.java:35)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.ForwardClientInput.lambda$execute$0(ForwardClientInput.java:40)
	at org.gradle.internal.daemon.clientinput.ClientInputForwarder.forwardInput(ClientInputForwarder.java:80)
	at org.gradle.launcher.daemon.server.exec.ForwardClientInput.execute(ForwardClientInput.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.LogAndCheckHealth.execute(LogAndCheckHealth.java:53)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.ApplyClientEnvironmentVariables.doBuild(ApplyClientEnvironmentVariables.java:82)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.LogToClient.doBuild(LogToClient.java:63)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.EstablishBuildEnvironment.doBuild(EstablishBuildEnvironment.java:74)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.StartBuildOrRespondWithBusy$1.run(StartBuildOrRespondWithBusy.java:52)
	at org.gradle.launcher.daemon.server.DaemonStateCoordinator.lambda$runCommand$0(DaemonStateCoordinator.java:321)
	at org.gradle.internal.concurrent.ExecutorPolicy$CatchAndRecordFailures.onExecute(ExecutorPolicy.java:65)
	at org.gradle.internal.concurrent.AbstractManagedExecutor$1.run(AbstractManagedExecutor.java:47)
	at java.base/java.util.concurrent.ThreadPoolExecutor.runWorker(ThreadPoolExecutor.java:1090)
	at java.base/java.util.concurrent.ThreadPoolExecutor$Worker.run(ThreadPoolExecutor.java:614)
	at java.base/java.lang.Thread.run(Thread.java:1474)
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.1
Fabric Loom: 1.19.7
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.5
Fabric Loom: 1.19.7
Failed to parse fabric.mod.json: /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.5/build/preprocessed/main/resources/fabric.mod.json
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.8
Fabric Loom: 1.19.7
Failed to parse fabric.mod.json: /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.8/build/preprocessed/main/resources/fabric.mod.json
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.10
Fabric Loom: 1.19.7
Failed to parse fabric.mod.json: /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/resources/fabric.mod.json
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.11
Fabric Loom: 1.19.7
[T] 1.21.11: mappings ← loom 原生 Dependency loom:mappings:layered+hash.2198（由 loom 本地 maven 生成，不走远程）
Failed to parse fabric.mod.json: /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.11/build/preprocessed/main/resources/fabric.mod.json
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :26.1
Fabric Loom: 1.19.7
[T] 26.1: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.1: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.1: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
Failed to parse fabric.mod.json: /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/26.1/build/preprocessed/main/resources/fabric.mod.json

> Configure project :26.2
Fabric Loom: 1.19.7
[T] 26.2: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.2: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.2: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
Failed to parse fabric.mod.json: /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/26.2/build/preprocessed/main/resources/fabric.mod.json

> Configure project :26.3
Fabric Loom: 1.19.7
[T] 26.3: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.3: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.3: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）

> Task :1.21.4:processResources UP-TO-DATE
> Task :1.21.5:preprocessResources UP-TO-DATE
> Task :universal:compileJava UP-TO-DATE
> Task :1.21.8:preprocessResources UP-TO-DATE
> Task :1.21.5:processResources UP-TO-DATE
> Task :universal:processResources UP-TO-DATE
> Task :universal:classes UP-TO-DATE
> Task :1.21.8:processResources UP-TO-DATE
> Task :1.21.10:preprocessResources UP-TO-DATE
> Task :universal:jar UP-TO-DATE
> Task :1.21.10:processResources UP-TO-DATE
> Task :1.21.4:compileJava UP-TO-DATE
> Task :1.21.4:classes UP-TO-DATE
> Task :1.21.4:shadowJar UP-TO-DATE
> Task :1.21.5:preprocessCode UP-TO-DATE
> Task :1.21.5:compileJava UP-TO-DATE
> Task :1.21.5:classes UP-TO-DATE
> Task :1.21.5:shadowJar UP-TO-DATE
> Task :1.21.8:preprocessCode UP-TO-DATE
> Task :1.21.8:compileJava UP-TO-DATE
> Task :1.21.8:classes UP-TO-DATE
> Task :1.21.8:shadowJar UP-TO-DATE
> Task :1.21.10:preprocessCode UP-TO-DATE

> Task :1.21.10:compileJava
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/trackers/BlockScanner.java:311: error: cannot find symbol
        World world = mod.getPlayer().getWorld();
                                     ^
  symbol:   method getWorld()
  location: class ClientPlayerEntity
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:19: warning: Unsafe is internal proprietary API and may be removed in a future release
            Field theUnsafe = Unsafe.class.getDeclaredField("theUnsafe");
                              ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:21: warning: Unsafe is internal proprietary API and may be removed in a future release
            unsafe = (Unsafe) theUnsafe.get(null);
                      ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/entity/EntityVer.java:39: error: cannot find symbol
        return entity.getPos();
                     ^
  symbol:   method getPos()
  location: variable entity of type Entity
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/util/helpers/InputHelper.java:9: error: incompatible types: long cannot be converted to Window
        return InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow().getHandle(), code);
                                                                                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/util/helpers/LookHelper.java:279: error: cannot find symbol
        World world = entity.getWorld();
                            ^
  symbol:   method getWorld()
  location: variable entity of type Entity
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/mixins/BlockModifiedByPlayerMixin.java:31: error: cannot find symbol
        if (player.getWorld() == world) {
                  ^
  symbol:   method getWorld()
  location: variable player of type PlayerEntity
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/mixins/ChatReadMixin.java:23: error: cannot find symbol
        ChatMessageEvent evt = new ChatMessageEvent(message.getContent().getString(), sender.getName(), MessageTypeVer.getMessageType(params));
                                                                                            ^
  symbol:   method getName()
  location: variable sender of type GameProfile
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/tasks/movement/EscapeFromLavaTask.java:199: error: cannot find symbol
        return mod.getPlayer().getWorld()
                              ^
  symbol:   method getWorld()
  location: class ClientPlayerEntity
Note: Some input files use or override a deprecated API.
Note: Recompile with -Xlint:deprecation for details.
Note: Some input files use unchecked or unsafe operations.
Note: Recompile with -Xlint:unchecked for details.
Note: Some messages have been simplified; recompile with -Xdiags:verbose to get full output
7 errors
8 warnings

> Task :1.21.10:compileJava FAILED
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run_2-1797286493068.json

[Incubating] Problems report is available at: file:///home/runner/work/altoclef-multiversion/altoclef-multiversion/build/reports/problems/problems-report.html

FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':1.21.10:compileJava' (registered by plugin class 'org.gradle.api.plugins.JavaBasePlugin').
> Compilation failed; see the compiler output below.
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
  import sun.misc.Unsafe;
                 ^
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
      private static final Unsafe unsafe;
                           ^
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:19: warning: Unsafe is internal proprietary API and may be removed in a future release
              Field theUnsafe = Unsafe.class.getDeclaredField("theUnsafe");
                                ^
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:21: warning: Unsafe is internal proprietary API and may be removed in a future release
              unsafe = (Unsafe) theUnsafe.get(null);
                        ^
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/trackers/BlockScanner.java:311: error: cannot find symbol
          World world = mod.getPlayer().getWorld();
                                       ^
    symbol:   method getWorld()
    location: class ClientPlayerEntity
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/entity/EntityVer.java:39: error: cannot find symbol
          return entity.getPos();
                       ^
    symbol:   method getPos()
    location: variable entity of type Entity
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/util/helpers/LookHelper.java:279: error: cannot find symbol
          World world = entity.getWorld();
                              ^
    symbol:   method getWorld()
    location: variable entity of type Entity
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/mixins/BlockModifiedByPlayerMixin.java:31: error: cannot find symbol
          if (player.getWorld() == world) {
                    ^
    symbol:   method getWorld()
    location: variable player of type PlayerEntity
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/mixins/ChatReadMixin.java:23: error: cannot find symbol
          ChatMessageEvent evt = new ChatMessageEvent(message.getContent().getString(), sender.getName(), MessageTypeVer.getMessageType(params));
                                                                                              ^
    symbol:   method getName()
    location: variable sender of type GameProfile
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/tasks/movement/EscapeFromLavaTask.java:199: error: cannot find symbol
          return mod.getPlayer().getWorld()
                                ^
    symbol:   method getWorld()
    location: class ClientPlayerEntity
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/util/helpers/InputHelper.java:9: error: incompatible types: long cannot be converted to Window
          return InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow().getHandle(), code);
                                                                                           ^
  Note: Some input files use or override a deprecated API.
  Note: Recompile with -Xlint:deprecation for details.
  Note: Some input files use unchecked or unsafe operations.
  Note: Recompile with -Xlint:unchecked for details.
  Note: Some messages have been simplified; recompile with -Xdiags:verbose to get full output
  7 errors
  8 warnings

* Try:
> Check your code and dependencies to fix the compilation error(s)
> Run with --scan to get full insights from a Build Scan (powered by Develocity).

* Exception is:
org.gradle.api.tasks.TaskExecutionException: Execution failed for task ':1.21.10:compileJava' (registered by plugin class 'org.gradle.api.plugins.JavaBasePlugin').
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.lambda$doExecute$1(DefaultTaskNodeExecutor.java:367)
	at org.gradle.internal.Try$Failure.ifSuccessfulOrElse(Try.java:288)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.doExecute(DefaultTaskNodeExecutor.java:365)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeTrackingTaskIdentity(DefaultTaskNodeExecutor.java:332)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeFinalizingProperties(DefaultTaskNodeExecutor.java:318)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeSkippingWithNoActions(DefaultTaskNodeExecutor.java:289)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeSkippingOnlyIf(DefaultTaskNodeExecutor.java:272)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeCatchingFailures(DefaultTaskNodeExecutor.java:228)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeWithFallbackOperationId(DefaultTaskNodeExecutor.java:197)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeWithLifecycle(DefaultTaskNodeExecutor.java:171)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.access$000(DefaultTaskNodeExecutor.java:67)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor$1.run(DefaultTaskNodeExecutor.java:136)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.execute(DefaultTaskNodeExecutor.java:133)
	at org.gradle.execution.plan.LocalTaskNode.execute(LocalTaskNode.java:229)
	at org.gradle.execution.DefaultBuildWorkExecutor.lambda$executePlan$0(DefaultBuildWorkExecutor.java:153)
	at org.gradle.execution.plan.DefaultPlanExecutor$ExecutorWorker.lambda$execute$0(DefaultPlanExecutor.java:476)
	at org.gradle.internal.operations.CurrentBuildOperationRef.with(CurrentBuildOperationRef.java:85)
	at org.gradle.execution.plan.DefaultPlanExecutor$ExecutorWorker.execute(DefaultPlanExecutor.java:475)
	at org.gradle.execution.plan.DefaultPlanExecutor$ExecutorWorker.run(DefaultPlanExecutor.java:392)
	at org.gradle.internal.concurrent.ExecutorPolicy$CatchAndRecordFailures.onExecute(ExecutorPolicy.java:65)
	at org.gradle.internal.concurrent.AbstractManagedExecutor$1.run(AbstractManagedExecutor.java:47)
Caused by: org.gradle.api.internal.tasks.compile.CompilationFailedException: Compilation failed; see the compiler output below.
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/trackers/BlockScanner.java:311: error: cannot find symbol
        World world = mod.getPlayer().getWorld();
                                     ^
  symbol:   method getWorld()
  location: class ClientPlayerEntity
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:19: warning: Unsafe is internal proprietary API and may be removed in a future release
            Field theUnsafe = Unsafe.class.getDeclaredField("theUnsafe");
                              ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:21: warning: Unsafe is internal proprietary API and may be removed in a future release
            unsafe = (Unsafe) theUnsafe.get(null);
                      ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/entity/EntityVer.java:39: error: cannot find symbol
        return entity.getPos();
                     ^
  symbol:   method getPos()
  location: variable entity of type Entity
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/util/helpers/InputHelper.java:9: error: incompatible types: long cannot be converted to Window
        return InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow().getHandle(), code);
                                                                                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/util/helpers/LookHelper.java:279: error: cannot find symbol
        World world = entity.getWorld();
                            ^
  symbol:   method getWorld()
  location: variable entity of type Entity
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/mixins/BlockModifiedByPlayerMixin.java:31: error: cannot find symbol
        if (player.getWorld() == world) {
                  ^
  symbol:   method getWorld()
  location: variable player of type PlayerEntity
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/mixins/ChatReadMixin.java:23: error: cannot find symbol
        ChatMessageEvent evt = new ChatMessageEvent(message.getContent().getString(), sender.getName(), MessageTypeVer.getMessageType(params));
                                                                                            ^
  symbol:   method getName()
  location: variable sender of type GameProfile
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/tasks/movement/EscapeFromLavaTask.java:199: error: cannot find symbol
        return mod.getPlayer().getWorld()
                              ^
  symbol:   method getWorld()
  location: class ClientPlayerEntity
Note: Some input files use or override a deprecated API.
Note: Recompile with -Xlint:deprecation for details.
Note: Some input files use unchecked or unsafe operations.
Note: Recompile with -Xlint:unchecked for details.
Note: Some messages have been simplified; recompile with -Xdiags:verbose to get full output
7 errors
8 warnings
	at org.gradle.api.internal.tasks.compile.JdkJavaCompiler.execute(JdkJavaCompiler.java:88)
	at org.gradle.api.internal.tasks.compile.JdkJavaCompiler.execute(JdkJavaCompiler.java:49)
	at org.gradle.api.internal.tasks.compile.NormalizingJavaCompiler.delegateAndHandleErrors(NormalizingJavaCompiler.java:98)
	at org.gradle.api.internal.tasks.compile.NormalizingJavaCompiler.execute(NormalizingJavaCompiler.java:52)
	at org.gradle.api.internal.tasks.compile.NormalizingJavaCompiler.execute(NormalizingJavaCompiler.java:38)
	at org.gradle.api.internal.tasks.compile.AnnotationProcessorDiscoveringCompiler.execute(AnnotationProcessorDiscoveringCompiler.java:52)
	at org.gradle.api.internal.tasks.compile.AnnotationProcessorDiscoveringCompiler.execute(AnnotationProcessorDiscoveringCompiler.java:38)
	at org.gradle.api.internal.tasks.compile.ModuleApplicationNameWritingCompiler.execute(ModuleApplicationNameWritingCompiler.java:46)
	at org.gradle.api.internal.tasks.compile.ModuleApplicationNameWritingCompiler.execute(ModuleApplicationNameWritingCompiler.java:36)
	at org.gradle.jvm.toolchain.internal.DefaultToolchainJavaCompiler.execute(DefaultToolchainJavaCompiler.java:57)
	at org.gradle.api.tasks.compile.JavaCompile.lambda$createToolchainCompiler$0(JavaCompile.java:213)
	at org.gradle.api.internal.tasks.compile.CleaningJavaCompiler.execute(CleaningJavaCompiler.java:53)
	at org.gradle.api.internal.tasks.compile.incremental.IncrementalCompilerFactory.lambda$createRebuildAllCompiler$0(IncrementalCompilerFactory.java:55)
	at org.gradle.api.internal.tasks.compile.incremental.SelectiveCompiler.execute(SelectiveCompiler.java:70)
	at org.gradle.api.internal.tasks.compile.incremental.SelectiveCompiler.execute(SelectiveCompiler.java:44)
	at org.gradle.api.internal.tasks.compile.incremental.IncrementalResultStoringCompiler.execute(IncrementalResultStoringCompiler.java:66)
	at org.gradle.api.internal.tasks.compile.incremental.IncrementalResultStoringCompiler.execute(IncrementalResultStoringCompiler.java:52)
	at org.gradle.api.internal.tasks.compile.CompileJavaBuildOperationReportingCompiler$CompileOperation.call(CompileJavaBuildOperationReportingCompiler.java:78)
	at org.gradle.api.internal.tasks.compile.CompileJavaBuildOperationReportingCompiler$CompileOperation.call(CompileJavaBuildOperationReportingCompiler.java:52)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:210)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:205)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:54)
	at org.gradle.api.internal.tasks.compile.CompileJavaBuildOperationReportingCompiler.execute(CompileJavaBuildOperationReportingCompiler.java:49)
	at org.gradle.api.tasks.compile.JavaCompile.performCompilation(JavaCompile.java:231)
	at org.gradle.api.tasks.compile.JavaCompile.performIncrementalCompilation(JavaCompile.java:172)
	at org.gradle.api.tasks.compile.JavaCompile.compile(JavaCompile.java:157)
	at org.gradle.internal.reflect.JavaMethod.invoke(JavaMethod.java:125)
	at org.gradle.api.internal.project.taskfactory.IncrementalTaskAction.doExecute(IncrementalTaskAction.java:45)
	at org.gradle.api.internal.project.taskfactory.StandardTaskAction.execute(StandardTaskAction.java:51)
	at org.gradle.api.internal.project.taskfactory.IncrementalTaskAction.execute(IncrementalTaskAction.java:26)
	at org.gradle.api.internal.project.taskfactory.StandardTaskAction.execute(StandardTaskAction.java:29)
	at org.gradle.api.internal.tasks.execution.TaskExecution$3.run(TaskExecution.java:268)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.api.internal.tasks.execution.TaskExecution.executeAction(TaskExecution.java:253)
	at org.gradle.api.internal.tasks.execution.TaskExecution.executeActions(TaskExecution.java:236)
	at org.gradle.api.internal.tasks.execution.TaskExecution.executeWithPreviousOutputFiles(TaskExecution.java:219)
	at org.gradle.api.internal.tasks.execution.TaskExecution.execute(TaskExecution.java:185)
	at org.gradle.internal.execution.steps.ExecuteStep.executeInternal(ExecuteStep.java:167)
	at org.gradle.internal.execution.steps.ExecuteStep.access$000(ExecuteStep.java:47)
	at org.gradle.internal.execution.steps.ExecuteStep$1.call(ExecuteStep.java:137)
	at org.gradle.internal.execution.steps.ExecuteStep$1.call(ExecuteStep.java:134)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:210)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:205)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:54)
	at org.gradle.internal.execution.steps.ExecuteStep.execute(ExecuteStep.java:134)
	at org.gradle.internal.execution.steps.ExecuteStep$Mutable.execute(ExecuteStep.java:80)
	at org.gradle.internal.execution.steps.CancelExecutionStep.execute(CancelExecutionStep.java:42)
	at org.gradle.internal.execution.steps.TimeoutStep.executeWithoutTimeout(TimeoutStep.java:75)
	at org.gradle.internal.execution.steps.TimeoutStep.execute(TimeoutStep.java:55)
	at org.gradle.internal.execution.steps.PreCreateOutputParentsStep.execute(PreCreateOutputParentsStep.java:51)
	at org.gradle.internal.execution.steps.PreCreateOutputParentsStep.execute(PreCreateOutputParentsStep.java:29)
	at org.gradle.internal.execution.steps.RemovePreviousOutputsStep.executeMutable(RemovePreviousOutputsStep.java:67)
	at org.gradle.internal.execution.steps.RemovePreviousOutputsStep.executeMutable(RemovePreviousOutputsStep.java:39)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.BroadcastChangingOutputsStep.execute(BroadcastChangingOutputsStep.java:42)
	at org.gradle.internal.execution.steps.BroadcastChangingOutputsStep.execute(BroadcastChangingOutputsStep.java:24)
	at org.gradle.internal.execution.steps.CaptureOutputsAfterExecutionStep.execute(CaptureOutputsAfterExecutionStep.java:69)
	at org.gradle.internal.execution.steps.CaptureOutputsAfterExecutionStep.execute(CaptureOutputsAfterExecutionStep.java:46)
	at org.gradle.internal.execution.steps.ResolveInputChangesStep.executeMutable(ResolveInputChangesStep.java:39)
	at org.gradle.internal.execution.steps.ResolveInputChangesStep.executeMutable(ResolveInputChangesStep.java:28)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.BuildCacheStep.executeWithoutCache(BuildCacheStep.java:189)
	at org.gradle.internal.execution.steps.BuildCacheStep.executeAndStoreInCache(BuildCacheStep.java:145)
	at org.gradle.internal.execution.steps.BuildCacheStep.lambda$executeWithCache$3(BuildCacheStep.java:104)
	at org.gradle.internal.execution.steps.BuildCacheStep.lambda$executeWithCache$1(BuildCacheStep.java:104)
	at org.gradle.internal.Try$Success.map(Try.java:170)
	at org.gradle.internal.execution.steps.BuildCacheStep.executeWithCache(BuildCacheStep.java:88)
	at org.gradle.internal.execution.steps.BuildCacheStep.lambda$execute$0(BuildCacheStep.java:75)
	at org.gradle.internal.Either$Left.fold(Either.java:116)
	at org.gradle.internal.execution.caching.CachingState.fold(CachingState.java:62)
	at org.gradle.internal.execution.steps.BuildCacheStep.execute(BuildCacheStep.java:74)
	at org.gradle.internal.execution.steps.BuildCacheStep.execute(BuildCacheStep.java:49)
	at org.gradle.internal.execution.steps.StoreExecutionStateStep.executeMutable(StoreExecutionStateStep.java:46)
	at org.gradle.internal.execution.steps.StoreExecutionStateStep.executeMutable(StoreExecutionStateStep.java:35)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.executeBecause(SkipUpToDateStep.java:75)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.lambda$execute$2(SkipUpToDateStep.java:53)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.execute(SkipUpToDateStep.java:53)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.execute(SkipUpToDateStep.java:35)
	at org.gradle.internal.execution.steps.legacy.MarkSnapshottingInputsFinishedStep.execute(MarkSnapshottingInputsFinishedStep.java:37)
	at org.gradle.internal.execution.steps.legacy.MarkSnapshottingInputsFinishedStep.execute(MarkSnapshottingInputsFinishedStep.java:27)
	at org.gradle.internal.execution.steps.ResolveMutableCachingStateStep.executeDelegate(ResolveMutableCachingStateStep.java:70)
	at org.gradle.internal.execution.steps.ResolveMutableCachingStateStep.executeDelegate(ResolveMutableCachingStateStep.java:32)
	at org.gradle.internal.execution.steps.AbstractResolveCachingStateStep.execute(AbstractResolveCachingStateStep.java:69)
	at org.gradle.internal.execution.steps.AbstractResolveCachingStateStep.execute(AbstractResolveCachingStateStep.java:37)
	at org.gradle.internal.execution.steps.ResolveChangesStep.executeMutable(ResolveChangesStep.java:63)
	at org.gradle.internal.execution.steps.ResolveChangesStep.executeMutable(ResolveChangesStep.java:34)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.ValidateStep$Mutable.executeDelegate(ValidateStep.java:79)
	at org.gradle.internal.execution.steps.ValidateStep$Mutable.executeDelegate(ValidateStep.java:65)
	at org.gradle.internal.execution.steps.ValidateStep.execute(ValidateStep.java:105)
	at org.gradle.internal.execution.steps.ValidateStep$Mutable.execute(ValidateStep.java:65)
	at org.gradle.internal.execution.steps.CaptureMutableStateBeforeExecutionStep.executeMutable(CaptureMutableStateBeforeExecutionStep.java:86)
	at org.gradle.internal.execution.steps.CaptureMutableStateBeforeExecutionStep.execute(CaptureMutableStateBeforeExecutionStep.java:65)
	at org.gradle.internal.execution.steps.CaptureMutableStateBeforeExecutionStep.execute(CaptureMutableStateBeforeExecutionStep.java:45)
	at org.gradle.internal.execution.steps.SkipEmptyMutableWorkStep.executeWithNonEmptySources(SkipEmptyMutableWorkStep.java:210)
	at org.gradle.internal.execution.steps.SkipEmptyMutableWorkStep.executeMutable(SkipEmptyMutableWorkStep.java:90)
	at org.gradle.internal.execution.steps.SkipEmptyMutableWorkStep.executeMutable(SkipEmptyMutableWorkStep.java:53)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.legacy.MarkSnapshottingInputsStartedStep.execute(MarkSnapshottingInputsStartedStep.java:38)
	at org.gradle.internal.execution.steps.LoadPreviousExecutionStateStep.executeMutable(LoadPreviousExecutionStateStep.java:36)
	at org.gradle.internal.execution.steps.LoadPreviousExecutionStateStep.executeMutable(LoadPreviousExecutionStateStep.java:23)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.HandleStaleOutputsStep.executeMutable(HandleStaleOutputsStep.java:77)
	at org.gradle.internal.execution.steps.HandleStaleOutputsStep.executeMutable(HandleStaleOutputsStep.java:43)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.lambda$executeMutable$0(AssignMutableWorkspaceStep.java:34)
	at org.gradle.api.internal.tasks.execution.TaskExecution$4.withWorkspace(TaskExecution.java:314)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.executeMutable(AssignMutableWorkspaceStep.java:30)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.executeMutable(AssignMutableWorkspaceStep.java:21)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.ChoosePipelineStep.execute(ChoosePipelineStep.java:40)
	at org.gradle.internal.execution.steps.ChoosePipelineStep.execute(ChoosePipelineStep.java:23)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.lambda$execute$2(ExecuteWorkBuildOperationFiringStep.java:67)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.execute(ExecuteWorkBuildOperationFiringStep.java:67)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.execute(ExecuteWorkBuildOperationFiringStep.java:39)
	at org.gradle.internal.execution.steps.IdentityCacheStep.execute(IdentityCacheStep.java:46)
	at org.gradle.internal.execution.steps.IdentityCacheStep.execute(IdentityCacheStep.java:34)
	at org.gradle.internal.execution.steps.IdentifyStep.execute(IdentifyStep.java:56)
	at org.gradle.internal.execution.steps.IdentifyStep.execute(IdentifyStep.java:38)
	at org.gradle.internal.execution.impl.DefaultExecutionEngine$1.execute(DefaultExecutionEngine.java:68)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.doExecute(DefaultTaskNodeExecutor.java:364)
	... 25 more


BUILD FAILED in 14s
26 actionable tasks: 1 executed, 25 up-to-date
compile-1.21.11_FAILED (rc=1)

## 8. compileJava legacy 1.21.1 (Mojmap 切点下沿) [RUNNER]
>>> [RUNNER] compile-1.21.1 :: timeout 900s :: ./gradlew :1.21.1:compileJava -Ptarget=legacy -Pbaritone.repo=file:///home/runner/work/altoclef-multiversion/altoclef-multiversion/local-maven --no-daemon --stacktrace
WARNING: A restricted method in java.lang.System has been called
WARNING: java.lang.System::load has been called by net.rubygrapefruit.platform.internal.NativeLibraryLoader in an unnamed module (file:/home/runner/.gradle/wrapper/dists/gradle-9.8.0-bin/3m7h6ceboy5k31n8kzwzuxssm/gradle-9.8.0/lib/native-platform-0.22-milestone-29.jar)
WARNING: Use --enable-native-access=ALL-UNNAMED to avoid a warning for callers in this module
WARNING: Restricted methods will be blocked in a future release unless native access is enabled

To honour the JVM settings for this build a single-use Daemon process will be forked. For more on this, please refer to https://docs.gradle.org/9.8.0/userguide/gradle_daemon.html#sec:disabling_the_daemon in the Gradle documentation.
Daemon will be stopped at the end of the build 
> Task :preprocessor:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :remap:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :preprocessor:pluginDescriptors UP-TO-DATE
> Task :preprocessor:processResources UP-TO-DATE
> Task :remap:compileKotlin UP-TO-DATE
> Task :remap:compileJava NO-SOURCE
> Task :remap:processResources NO-SOURCE
> Task :remap:classes UP-TO-DATE
> Task :remap:jar UP-TO-DATE
> Task :preprocessor:compileKotlin UP-TO-DATE
> Task :preprocessor:compileJava NO-SOURCE
> Task :preprocessor:compileGroovy NO-SOURCE
> Task :preprocessor:classes UP-TO-DATE
> Task :preprocessor:jar UP-TO-DATE

> Configure project :1.21.4
Fabric Loom: 1.19.7
Failed to parse fabric.mod.json: /home/runner/work/altoclef-multiversion/altoclef-multiversion/src/main/resources/fabric.mod.json
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.3
Fabric Loom: 1.19.7
Build file '/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle': line 422
Properties should be assigned using the 'propName = value' syntax. Setting a property via the Gradle-generated 'propName value' or 'propName(value)' syntax in Groovy DSL has been deprecated. This is scheduled to be removed in Gradle 10. Use assignment ('duplicatesStrategy = <value>') instead. Consult the upgrading guide for further information: https://docs.gradle.org/9.8.0/userguide/upgrading_version_8.html#groovy_space_assignment_syntax
	at org.gradle.internal.instantiation.generator.AsmBackedClassGenerator.logGroovySpaceAssignmentDeprecation(AsmBackedClassGenerator.java:264)
	at org.gradle.api.internal.file.copy.CopySpecWrapper_Decorated.duplicatesStrategy(Unknown Source)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19$_closure40.doCall$original(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:422)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19$_closure40.doCall(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at groovy.lang.Closure.call(Closure.java:433)
	at groovy.lang.Closure.call(Closure.java:422)
	at org.gradle.util.internal.ClosureBackedAction.execute(ClosureBackedAction.java:73)
	at org.gradle.api.internal.file.copy.DefaultCopySpec.from(DefaultCopySpec.java:170)
	at org.gradle.api.tasks.AbstractCopyTask.from(AbstractCopyTask.java:321)
	at org.gradle.api.tasks.AbstractCopyTask.from(AbstractCopyTask.java:71)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at org.gradle.internal.extensibility.ExtensibleDynamicObject.doTryInvokeMethod(ExtensibleDynamicObject.java:345)
	at org.gradle.internal.extensibility.ExtensibleDynamicObject.tryInvokeMethod(ExtensibleDynamicObject.java:394)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19.doCall$original(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:421)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19.doCall(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at groovy.lang.Closure.call(Closure.java:433)
	at groovy.lang.Closure.call(Closure.java:422)
	at org.gradle.util.internal.ClosureBackedAction.execute(ClosureBackedAction.java:73)
	at org.gradle.util.internal.ConfigureUtil.configureTarget(ConfigureUtil.java:166)
	at org.gradle.util.internal.ConfigureUtil.configureSelf(ConfigureUtil.java:142)
	at org.gradle.api.internal.AbstractTask.configure(AbstractTask.java:726)
	at org.gradle.api.DefaultTask.configure(DefaultTask.java:323)
	at org.gradle.api.DefaultTask.configure(DefaultTask.java:47)
	at org.gradle.util.internal.ConfigureUtil.configure(ConfigureUtil.java:105)
	at org.gradle.util.internal.ConfigureUtil$WrappedConfigureAction.execute(ConfigureUtil.java:178)
	at org.gradle.api.internal.DefaultMutationGuard$1.execute(DefaultMutationGuard.java:66)
	at org.gradle.api.internal.DefaultMutationGuard$1.execute(DefaultMutationGuard.java:66)
	at org.gradle.api.internal.DefaultNamedDomainObjectCollection$ExistingNamedDomainObjectProvider.configure(DefaultNamedDomainObjectCollection.java:910)
	at org.gradle.api.internal.tasks.DefaultTaskCollection$ExistingTaskProvider.configure(DefaultTaskCollection.java:217)
	at org.gradle.api.internal.DefaultNamedDomainObjectCollection.named(DefaultNamedDomainObjectCollection.java:398)
	at org.gradle.api.internal.tasks.DefaultTaskCollection.named(DefaultTaskCollection.java:134)
	at org.gradle.api.internal.tasks.DefaultTaskCollection.named(DefaultTaskCollection.java:47)
	at org.gradle.api.internal.tasks.DefaultTaskContainer_Decorated.named(Unknown Source)
	at build_21eacjo5m35ttqypzj44x740m.run(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:406)
	at org.gradle.groovy.scripts.internal.DefaultScriptRunnerFactory$ScriptRunnerImpl.run(DefaultScriptRunnerFactory.java:91)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.lambda$apply$1(DefaultScriptPluginFactory.java:141)
	at org.gradle.configuration.ProjectScriptTarget.addConfiguration(ProjectScriptTarget.java:79)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.apply(DefaultScriptPluginFactory.java:144)
	at org.gradle.configuration.BuildOperationScriptPlugin$1.run(BuildOperationScriptPlugin.java:68)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.BuildOperationScriptPlugin.lambda$apply$0(BuildOperationScriptPlugin.java:65)
	at org.gradle.internal.code.DefaultUserCodeApplicationContext.apply(DefaultUserCodeApplicationContext.java:44)
	at org.gradle.configuration.BuildOperationScriptPlugin.apply(BuildOperationScriptPlugin.java:65)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:46)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:27)
	at org.gradle.configuration.project.ConfigureActionsProjectEvaluator.evaluate(ConfigureActionsProjectEvaluator.java:35)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.lambda$run$0(LifecycleProjectEvaluator.java:109)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.run(LifecycleProjectEvaluator.java:100)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.project.LifecycleProjectEvaluator.evaluate(LifecycleProjectEvaluator.java:72)
	at org.gradle.api.internal.project.DefaultProject.evaluateUnchecked(DefaultProject.java:773)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$1(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$withProjectLock$0(DefaultProjectState.java:234)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$runAndReleaseLocks$0(DefaultWorkerLeaseService.java:296)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAndReleaseLocks(DefaultWorkerLeaseService.java:294)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocksAcquired(DefaultWorkerLeaseService.java:290)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$withReplacedLocks$0(DefaultWorkerLeaseService.java:446)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$withoutLocks$0(DefaultWorkerLeaseService.java:375)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withoutLocks(DefaultWorkerLeaseService.java:373)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withReplacedLocks(DefaultWorkerLeaseService.java:445)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:257)
	at org.gradle.api.internal.project.DefaultProjectState.withProjectLock(DefaultProjectState.java:233)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$0(ProjectLifecycleController.java:96)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$maybeTransitionIfNotCurrentlyTransitioning$0(StateTransitionController.java:257)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.maybeTransitionIfNotCurrentlyTransitioning(StateTransitionController.java:253)
	at org.gradle.api.internal.project.ProjectLifecycleController.ensureSelfConfigured(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.ensureConfigured(DefaultProjectState.java:190)
	at org.gradle.api.internal.project.DefaultProject.evaluationDependsOn(DefaultProject.java:851)
	at org.gradle.api.internal.project.DefaultProject.evaluationDependsOn(DefaultProject.java:843)
	at org.gradle.api.internal.project.MutableStateAccessAwareProject.evaluationDependsOn(MutableStateAccessAwareProject.java:727)
	at com.replaymod.gradle.preprocess.PreprocessPlugin.apply(PreprocessPlugin.kt:106)
	at com.replaymod.gradle.preprocess.PreprocessPlugin.apply(PreprocessPlugin.kt:24)
	at org.gradle.api.internal.plugins.ImperativeOnlyPluginTarget.applyImperative(ImperativeOnlyPluginTarget.java:54)
	at org.gradle.api.internal.plugins.RuleBasedPluginTarget.applyImperative(RuleBasedPluginTarget.java:52)
	at org.gradle.api.internal.plugins.DefaultPluginManager.addPlugin(DefaultPluginManager.java:191)
	at org.gradle.api.internal.plugins.DefaultPluginManager.access$200(DefaultPluginManager.java:53)
	at org.gradle.api.internal.plugins.DefaultPluginManager$AddPluginBuildOperation.run(DefaultPluginManager.java:286)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.api.internal.plugins.DefaultPluginManager.lambda$doApply$0(DefaultPluginManager.java:170)
	at org.gradle.internal.code.DefaultUserCodeApplicationContext.apply(DefaultUserCodeApplicationContext.java:44)
	at org.gradle.api.internal.plugins.DefaultPluginManager.doApply(DefaultPluginManager.java:169)
	at org.gradle.api.internal.plugins.DefaultPluginManager.apply(DefaultPluginManager.java:148)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction.applyType(DefaultObjectConfigurationAction.java:162)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction.access$200(DefaultObjectConfigurationAction.java:44)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction$3.run(DefaultObjectConfigurationAction.java:99)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction.execute(DefaultObjectConfigurationAction.java:185)
	at org.gradle.api.internal.project.AbstractPluginAware.apply(AbstractPluginAware.java:49)
	at org.gradle.api.internal.project.DefaultProject.apply(DefaultProject.java:1480)
	at org.gradle.api.internal.project.ProjectScript.apply(ProjectScript.java:37)
	at build_21eacjo5m35ttqypzj44x740m.run(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:66)
	at org.gradle.groovy.scripts.internal.DefaultScriptRunnerFactory$ScriptRunnerImpl.run(DefaultScriptRunnerFactory.java:91)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.lambda$apply$1(DefaultScriptPluginFactory.java:141)
	at org.gradle.configuration.ProjectScriptTarget.addConfiguration(ProjectScriptTarget.java:79)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.apply(DefaultScriptPluginFactory.java:144)
	at org.gradle.configuration.BuildOperationScriptPlugin$1.run(BuildOperationScriptPlugin.java:68)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.BuildOperationScriptPlugin.lambda$apply$0(BuildOperationScriptPlugin.java:65)
	at org.gradle.internal.code.DefaultUserCodeApplicationContext.apply(DefaultUserCodeApplicationContext.java:44)
	at org.gradle.configuration.BuildOperationScriptPlugin.apply(BuildOperationScriptPlugin.java:65)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:46)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:27)
	at org.gradle.configuration.project.ConfigureActionsProjectEvaluator.evaluate(ConfigureActionsProjectEvaluator.java:35)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.lambda$run$0(LifecycleProjectEvaluator.java:109)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.run(LifecycleProjectEvaluator.java:100)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.project.LifecycleProjectEvaluator.evaluate(LifecycleProjectEvaluator.java:72)
	at org.gradle.api.internal.project.DefaultProject.evaluateUnchecked(DefaultProject.java:773)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$1(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$withProjectLock$0(DefaultProjectState.java:234)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$runAndReleaseLocks$0(DefaultWorkerLeaseService.java:296)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAndReleaseLocks(DefaultWorkerLeaseService.java:294)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocksAcquired(DefaultWorkerLeaseService.java:290)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$withReplacedLocks$0(DefaultWorkerLeaseService.java:446)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withoutLocks(DefaultWorkerLeaseService.java:368)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withReplacedLocks(DefaultWorkerLeaseService.java:445)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:257)
	at org.gradle.api.internal.project.DefaultProjectState.withProjectLock(DefaultProjectState.java:233)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$0(ProjectLifecycleController.java:96)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$maybeTransitionIfNotCurrentlyTransitioning$0(StateTransitionController.java:257)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.maybeTransitionIfNotCurrentlyTransitioning(StateTransitionController.java:253)
	at org.gradle.api.internal.project.ProjectLifecycleController.ensureSelfConfigured(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.ensureConfigured(DefaultProjectState.java:190)
	at org.gradle.execution.TaskPathProjectEvaluator.configureHierarchy(TaskPathProjectEvaluator.java:79)
	at org.gradle.configuration.DefaultProjectsPreparer.prepareProjects(DefaultProjectsPreparer.java:52)
	at org.gradle.configuration.BuildTreePreparingProjectsPreparer.prepareProjects(BuildTreePreparingProjectsPreparer.java:65)
	at org.gradle.configuration.BuildOperationFiringProjectsPreparer$ConfigureBuild.run(BuildOperationFiringProjectsPreparer.java:52)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.BuildOperationFiringProjectsPreparer.prepareProjects(BuildOperationFiringProjectsPreparer.java:40)
	at org.gradle.initialization.VintageBuildModelController.lambda$prepareProjects$0(VintageBuildModelController.java:83)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$transitionIfNotPreviously$0(StateTransitionController.java:271)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.transitionIfNotPreviously(StateTransitionController.java:267)
	at org.gradle.initialization.VintageBuildModelController.prepareProjects(VintageBuildModelController.java:83)
	at org.gradle.initialization.VintageBuildModelController.prepareToScheduleTasks(VintageBuildModelController.java:70)
	at org.gradle.internal.build.DefaultBuildLifecycleController.lambda$prepareToScheduleTasks$0(DefaultBuildLifecycleController.java:185)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$maybeTransition$0(StateTransitionController.java:248)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.maybeTransition(StateTransitionController.java:244)
	at org.gradle.internal.build.DefaultBuildLifecycleController.prepareToScheduleTasks(DefaultBuildLifecycleController.java:183)
	at org.gradle.internal.buildtree.DefaultBuildTreeWorkPreparer.scheduleRequestedTasks(DefaultBuildTreeWorkPreparer.java:35)
	at org.gradle.internal.cc.impl.barrier.BarrierAwareBuildTreeWorkPreparer.scheduleRequestedTasks$lambda$0(BarrierAwareBuildTreeWorkPreparer.kt:34)
	at org.gradle.internal.cc.impl.barrier.VintageConfigurationTimeActionRunner.runConfigurationTimeAction(VintageConfigurationTimeActionRunner.kt:48)
	at org.gradle.internal.cc.impl.barrier.BarrierAwareBuildTreeWorkPreparer.scheduleRequestedTasks(BarrierAwareBuildTreeWorkPreparer.kt:33)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1$finalizedGraph$1.call(VintageBuildTreeWorkController.kt:37)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1$finalizedGraph$1.call(VintageBuildTreeWorkController.kt:37)
	at org.gradle.internal.Try.ofFailable(Try.java:46)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1.apply(VintageBuildTreeWorkController.kt:37)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1.apply(VintageBuildTreeWorkController.kt:36)
	at org.gradle.composite.internal.DefaultIncludedBuildTaskGraph.withNewWorkGraph(DefaultIncludedBuildTaskGraph.java:115)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController.scheduleAndRunRequestedTasks(VintageBuildTreeWorkController.kt:36)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.lambda$scheduleAndRunTasks$0(DefaultBuildTreeLifecycleController.java:79)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.lambda$runBuild$0(DefaultBuildTreeLifecycleController.java:159)
	at org.gradle.internal.model.StateTransitionController.lambda$transition$2(StateTransitionController.java:227)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.lambda$transition$1(StateTransitionController.java:227)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:45)
	at org.gradle.internal.model.StateTransitionController.transition(StateTransitionController.java:227)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.runBuild(DefaultBuildTreeLifecycleController.java:156)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.scheduleAndRunTasks(DefaultBuildTreeLifecycleController.java:79)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.scheduleAndRunTasks(DefaultBuildTreeLifecycleController.java:74)
	at org.gradle.tooling.internal.provider.ExecuteBuildActionRunner.run(ExecuteBuildActionRunner.java:31)
	at org.gradle.launcher.exec.ChainingBuildActionRunner.run(ChainingBuildActionRunner.java:35)
	at org.gradle.internal.buildtree.ProblemReportingBuildActionRunner.run(ProblemReportingBuildActionRunner.java:55)
	at org.gradle.launcher.exec.BuildOutcomeReportingBuildActionRunner.run(BuildOutcomeReportingBuildActionRunner.java:83)
	at org.gradle.tooling.internal.provider.FileSystemWatchingBuildActionRunner.run(FileSystemWatchingBuildActionRunner.java:118)
	at org.gradle.launcher.exec.BuildCompletionNotifyingBuildActionRunner.run(BuildCompletionNotifyingBuildActionRunner.java:64)
	at org.gradle.launcher.exec.RootBuildLifecycleBuildActionExecutor.lambda$execute$0(RootBuildLifecycleBuildActionExecutor.java:99)
	at org.gradle.composite.internal.DefaultRootBuildState.run(DefaultRootBuildState.java:119)
	at org.gradle.launcher.exec.RootBuildLifecycleBuildActionExecutor.execute(RootBuildLifecycleBuildActionExecutor.java:99)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.runBuildTreeLifecycle(DefaultBuildTreeActionExecutor.java:132)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.access$200(DefaultBuildTreeActionExecutor.java:54)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor$2.call(DefaultBuildTreeActionExecutor.java:104)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor$2.call(DefaultBuildTreeActionExecutor.java:99)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:210)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:205)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:54)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.runAsBuildOperation(DefaultBuildTreeActionExecutor.java:99)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.lambda$runBuildTreeAction$0(DefaultBuildTreeActionExecutor.java:93)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$runAndReleaseLocks$0(DefaultWorkerLeaseService.java:296)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAndReleaseLocks(DefaultWorkerLeaseService.java:294)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocksAcquired(DefaultWorkerLeaseService.java:290)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocks(DefaultWorkerLeaseService.java:282)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAsWorkerThread(DefaultWorkerLeaseService.java:132)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.runBuildTreeAction(DefaultBuildTreeActionExecutor.java:93)
	at org.gradle.tooling.internal.provider.continuous.ContinuousBuildActionExecutor.execute(ContinuousBuildActionExecutor.java:111)
	at org.gradle.tooling.internal.provider.SubscribableBuildActionExecutor.execute(SubscribableBuildActionExecutor.java:64)
	at org.gradle.internal.session.DefaultBuildSessionContext.execute(DefaultBuildSessionContext.java:46)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor$ActionImpl.apply(BuildSessionLifecycleBuildActionExecutor.java:106)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor$ActionImpl.apply(BuildSessionLifecycleBuildActionExecutor.java:94)
	at org.gradle.internal.session.BuildSessionState.run(BuildSessionState.java:73)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor.execute(BuildSessionLifecycleBuildActionExecutor.java:67)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor.execute(BuildSessionLifecycleBuildActionExecutor.java:45)
	at org.gradle.internal.buildprocess.execution.StartParamsValidatingActionExecutor.execute(StartParamsValidatingActionExecutor.java:57)
	at org.gradle.internal.buildprocess.execution.StartParamsValidatingActionExecutor.execute(StartParamsValidatingActionExecutor.java:32)
	at org.gradle.internal.buildprocess.execution.SessionFailureReportingActionExecutor.execute(SessionFailureReportingActionExecutor.java:51)
	at org.gradle.internal.buildprocess.execution.SessionFailureReportingActionExecutor.execute(SessionFailureReportingActionExecutor.java:39)
	at org.gradle.internal.buildprocess.execution.SetupLoggingActionExecutor.execute(SetupLoggingActionExecutor.java:47)
	at org.gradle.internal.buildprocess.execution.SetupLoggingActionExecutor.execute(SetupLoggingActionExecutor.java:31)
	at org.gradle.launcher.daemon.server.exec.ExecuteBuild.doBuild(ExecuteBuild.java:70)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.WatchForDisconnection.execute(WatchForDisconnection.java:39)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.ResetDeprecationLogger.execute(ResetDeprecationLogger.java:29)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.RequestStopIfSingleUsedDaemon.execute(RequestStopIfSingleUsedDaemon.java:35)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.ForwardClientInput.lambda$execute$0(ForwardClientInput.java:40)
	at org.gradle.internal.daemon.clientinput.ClientInputForwarder.forwardInput(ClientInputForwarder.java:80)
	at org.gradle.launcher.daemon.server.exec.ForwardClientInput.execute(ForwardClientInput.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.LogAndCheckHealth.execute(LogAndCheckHealth.java:53)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.ApplyClientEnvironmentVariables.doBuild(ApplyClientEnvironmentVariables.java:82)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.LogToClient.doBuild(LogToClient.java:63)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.EstablishBuildEnvironment.doBuild(EstablishBuildEnvironment.java:74)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.StartBuildOrRespondWithBusy$1.run(StartBuildOrRespondWithBusy.java:52)
	at org.gradle.launcher.daemon.server.DaemonStateCoordinator.lambda$runCommand$0(DaemonStateCoordinator.java:321)
	at org.gradle.internal.concurrent.ExecutorPolicy$CatchAndRecordFailures.onExecute(ExecutorPolicy.java:65)
	at org.gradle.internal.concurrent.AbstractManagedExecutor$1.run(AbstractManagedExecutor.java:47)
	at java.base/java.util.concurrent.ThreadPoolExecutor.runWorker(ThreadPoolExecutor.java:1090)
	at java.base/java.util.concurrent.ThreadPoolExecutor$Worker.run(ThreadPoolExecutor.java:614)
	at java.base/java.lang.Thread.run(Thread.java:1474)
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.1
Fabric Loom: 1.19.7
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.5
Fabric Loom: 1.19.7
Failed to parse fabric.mod.json: /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.5/build/preprocessed/main/resources/fabric.mod.json
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.8
Fabric Loom: 1.19.7
Failed to parse fabric.mod.json: /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.8/build/preprocessed/main/resources/fabric.mod.json
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.10
Fabric Loom: 1.19.7
Failed to parse fabric.mod.json: /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/resources/fabric.mod.json
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.11
Fabric Loom: 1.19.7
[T] 1.21.11: mappings ← loom 原生 Dependency loom:mappings:layered+hash.2198（由 loom 本地 maven 生成，不走远程）
Failed to parse fabric.mod.json: /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.11/build/preprocessed/main/resources/fabric.mod.json
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :26.1
Fabric Loom: 1.19.7
[T] 26.1: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.1: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.1: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
Failed to parse fabric.mod.json: /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/26.1/build/preprocessed/main/resources/fabric.mod.json

> Configure project :26.2
Fabric Loom: 1.19.7
[T] 26.2: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.2: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.2: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
Failed to parse fabric.mod.json: /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/26.2/build/preprocessed/main/resources/fabric.mod.json

> Configure project :26.3
Fabric Loom: 1.19.7
[T] 26.3: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.3: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.3: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）

> Task :1.21.4:processResources UP-TO-DATE
> Task :universal:compileJava UP-TO-DATE
> Task :universal:processResources UP-TO-DATE
> Task :universal:classes UP-TO-DATE
> Task :universal:jar UP-TO-DATE
> Task :1.21.4:compileJava UP-TO-DATE
> Task :1.21.4:classes UP-TO-DATE
> Task :1.21.4:shadowJar UP-TO-DATE
> Task :1.21.3:preprocessResources
> Task :1.21.3:preprocessCode

> Task :1.21.3:compileJava
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.3/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.3/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.3/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.3/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.3/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.3/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.3/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:19: warning: Unsafe is internal proprietary API and may be removed in a future release
            Field theUnsafe = Unsafe.class.getDeclaredField("theUnsafe");
                              ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.3/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:21: warning: Unsafe is internal proprietary API and may be removed in a future release
            unsafe = (Unsafe) theUnsafe.get(null);
                      ^
Note: Some input files use or override a deprecated API.
Note: Recompile with -Xlint:deprecation for details.
Note: Some input files use unchecked or unsafe operations.
Note: Recompile with -Xlint:unchecked for details.
8 warnings

> Task :1.21.3:processResources
Build file '/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle': line 414
Invocation of Task.project at execution time has been deprecated. This will fail with an error in Gradle 10. This API is incompatible with the configuration cache, which will become the only mode supported by Gradle in a future release. Consult the upgrading guide for further information: https://docs.gradle.org/9.8.0/userguide/upgrading_version_7.html#task_project
	at org.gradle.internal.cc.impl.DeprecatedFeaturesListener.nagUserAbout(DeprecatedFeaturesListener.kt:98)
	at org.gradle.internal.cc.impl.DeprecatedFeaturesListener.onProjectAccess(DeprecatedFeaturesListener.kt:70)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at org.gradle.internal.dispatch.MethodInvocation.invokeOn(MethodInvocation.java:77)
	at org.gradle.internal.dispatch.ReflectionDispatch.dispatch(ReflectionDispatch.java:28)
	at org.gradle.internal.dispatch.ReflectionDispatch.dispatch(ReflectionDispatch.java:19)
	at org.gradle.internal.event.DefaultListenerManager$ListenerDetails.dispatch(DefaultListenerManager.java:574)
	at org.gradle.internal.event.DefaultListenerManager$ListenerDetails.dispatch(DefaultListenerManager.java:544)
	at org.gradle.internal.event.AbstractBroadcastDispatch.dispatch(AbstractBroadcastDispatch.java:84)
	at org.gradle.internal.event.AbstractBroadcastDispatch.dispatch(AbstractBroadcastDispatch.java:70)
	at org.gradle.internal.event.DefaultListenerManager$EventBroadcast$ListenerDispatch.dispatch(DefaultListenerManager.java:416)
	at org.gradle.internal.event.DefaultListenerManager$EventBroadcast$ListenerDispatch.dispatch(DefaultListenerManager.java:401)
	at org.gradle.internal.event.AbstractBroadcastDispatch.dispatch(AbstractBroadcastDispatch.java:44)
	at org.gradle.internal.event.AbstractBroadcastDispatch.dispatch(AbstractBroadcastDispatch.java:67)
	at org.gradle.internal.event.DefaultListenerManager$EventBroadcast$ListenerDispatch.dispatch(DefaultListenerManager.java:416)
	at org.gradle.internal.event.DefaultListenerManager$EventBroadcast$ListenerDispatch.dispatch(DefaultListenerManager.java:401)
	at org.gradle.internal.dispatch.ProxyDispatchAdapter$DispatchingInvocationHandler.invoke(ProxyDispatchAdapter.java:88)
	at jdk.proxy1/jdk.proxy1.$Proxy102.onProjectAccess(Unknown Source)
	at org.gradle.internal.cc.impl.AbstractTaskProjectAccessChecker.notifyProjectAccess(TaskExecutionAccessCheckers.kt:47)
	at org.gradle.api.internal.AbstractTask.getProject(AbstractTask.java:245)
	at org.gradle.api.DefaultTask.getProject(DefaultTask.java:61)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaBeanProperty.getProperty(MetaBeanProperty.java:60)
	at org.gradle.internal.extensibility.ExtensibleDynamicObject.tryGetProperty(ExtensibleDynamicObject.java:280)
	at groovy.lang.Closure.getProperty(Closure.java:305)
	at groovy.lang.Closure.getProperty(Closure.java:305)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19$_closure38.doCall$original(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:414)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19$_closure38.doCall(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at groovy.lang.Closure.call(Closure.java:433)
	at groovy.lang.Closure.call(Closure.java:422)
	at org.gradle.util.internal.ClosureBackedAction.execute(ClosureBackedAction.java:73)
	at org.gradle.util.internal.ConfigureUtil.configureTarget(ConfigureUtil.java:166)
	at org.gradle.util.internal.ConfigureUtil.configure(ConfigureUtil.java:107)
	at org.gradle.util.internal.ConfigureUtil$WrappedConfigureAction.execute(ConfigureUtil.java:178)
	at org.gradle.api.internal.file.copy.MatchingCopyAction.execute(MatchingCopyAction.java:38)
	at org.gradle.api.internal.file.copy.MatchingCopyAction.execute(MatchingCopyAction.java:23)
	at org.gradle.api.internal.file.copy.CopyFileVisitorImpl.processFile(CopyFileVisitorImpl.java:63)
	at org.gradle.api.internal.file.copy.CopyFileVisitorImpl.visitFile(CopyFileVisitorImpl.java:52)
	at org.gradle.api.internal.file.collections.PathVisitor.visitFile(PathVisitor.java:88)
	at org.gradle.api.internal.file.collections.PathVisitor.visitFile(PathVisitor.java:38)
	at java.base/java.nio.file.Files.walkFileTree(Files.java:2543)
	at org.gradle.api.internal.file.collections.DefaultDirectoryWalker.walkDir(DefaultDirectoryWalker.java:44)
	at org.gradle.api.internal.file.collections.DirectoryFileTree.walkDir(DirectoryFileTree.java:150)
	at org.gradle.api.internal.file.collections.DirectoryFileTree.visitFrom(DirectoryFileTree.java:128)
	at org.gradle.api.internal.file.collections.DirectoryFileTree.visit(DirectoryFileTree.java:114)
	at org.gradle.api.internal.file.collections.FileTreeAdapter.visit(FileTreeAdapter.java:110)
	at org.gradle.api.internal.file.CompositeFileTree.visit(CompositeFileTree.java:108)
	at org.gradle.api.internal.file.copy.CopySpecActionImpl.execute(CopySpecActionImpl.java:43)
	at org.gradle.api.internal.file.copy.CopySpecActionImpl.execute(CopySpecActionImpl.java:25)
	at org.gradle.api.internal.file.copy.DefaultCopySpec$DefaultCopySpecResolver.walk(DefaultCopySpec.java:809)
	at org.gradle.api.internal.file.copy.DefaultCopySpec$DefaultCopySpecResolver.walk(DefaultCopySpec.java:811)
	at org.gradle.api.internal.file.copy.DefaultCopySpec.walk(DefaultCopySpec.java:544)
	at org.gradle.api.internal.file.copy.DelegatingCopySpecInternal.walk(DelegatingCopySpecInternal.java:292)
	at org.gradle.api.internal.file.copy.CopySpecBackedCopyActionProcessingStream.process(CopySpecBackedCopyActionProcessingStream.java:42)
	at org.gradle.api.internal.file.copy.DuplicateHandlingCopyActionDecorator.lambda$execute$0(DuplicateHandlingCopyActionDecorator.java:50)
	at org.gradle.api.internal.file.copy.NormalizingCopyActionDecorator.lambda$execute$0(NormalizingCopyActionDecorator.java:64)
	at org.gradle.api.internal.file.copy.FileCopyAction.execute(FileCopyAction.java:38)
	at org.gradle.api.internal.file.copy.NormalizingCopyActionDecorator.execute(NormalizingCopyActionDecorator.java:63)
	at org.gradle.api.internal.file.copy.DuplicateHandlingCopyActionDecorator.execute(DuplicateHandlingCopyActionDecorator.java:50)
	at org.gradle.api.internal.file.copy.CopyActionExecuter.execute(CopyActionExecuter.java:48)
	at org.gradle.api.tasks.AbstractCopyTask.copy(AbstractCopyTask.java:168)
	at org.gradle.language.jvm.tasks.ProcessResources.copy(ProcessResources.java:36)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at org.gradle.internal.reflect.JavaMethod.invoke(JavaMethod.java:125)
	at org.gradle.api.internal.project.taskfactory.StandardTaskAction.doExecute(StandardTaskAction.java:58)
	at org.gradle.api.internal.project.taskfactory.StandardTaskAction.execute(StandardTaskAction.java:51)
	at org.gradle.api.internal.project.taskfactory.StandardTaskAction.execute(StandardTaskAction.java:29)
	at org.gradle.api.internal.tasks.execution.TaskExecution$3.run(TaskExecution.java:268)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.api.internal.tasks.execution.TaskExecution.executeAction(TaskExecution.java:253)
	at org.gradle.api.internal.tasks.execution.TaskExecution.executeActions(TaskExecution.java:236)
	at org.gradle.api.internal.tasks.execution.TaskExecution.executeWithPreviousOutputFiles(TaskExecution.java:219)
	at org.gradle.api.internal.tasks.execution.TaskExecution.execute(TaskExecution.java:185)
	at org.gradle.internal.execution.steps.ExecuteStep.executeInternal(ExecuteStep.java:167)
	at org.gradle.internal.execution.steps.ExecuteStep.access$000(ExecuteStep.java:47)
	at org.gradle.internal.execution.steps.ExecuteStep$1.call(ExecuteStep.java:137)
	at org.gradle.internal.execution.steps.ExecuteStep$1.call(ExecuteStep.java:134)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:210)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:205)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:54)
	at org.gradle.internal.execution.steps.ExecuteStep.execute(ExecuteStep.java:134)
	at org.gradle.internal.execution.steps.ExecuteStep$Mutable.execute(ExecuteStep.java:80)
	at org.gradle.internal.execution.steps.CancelExecutionStep.execute(CancelExecutionStep.java:42)
	at org.gradle.internal.execution.steps.TimeoutStep.executeWithoutTimeout(TimeoutStep.java:75)
	at org.gradle.internal.execution.steps.TimeoutStep.execute(TimeoutStep.java:55)
	at org.gradle.internal.execution.steps.PreCreateOutputParentsStep.execute(PreCreateOutputParentsStep.java:51)
	at org.gradle.internal.execution.steps.PreCreateOutputParentsStep.execute(PreCreateOutputParentsStep.java:29)
	at org.gradle.internal.execution.steps.RemovePreviousOutputsStep.executeMutable(RemovePreviousOutputsStep.java:67)
	at org.gradle.internal.execution.steps.RemovePreviousOutputsStep.executeMutable(RemovePreviousOutputsStep.java:39)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.BroadcastChangingOutputsStep.execute(BroadcastChangingOutputsStep.java:42)
	at org.gradle.internal.execution.steps.BroadcastChangingOutputsStep.execute(BroadcastChangingOutputsStep.java:24)
	at org.gradle.internal.execution.steps.CaptureOutputsAfterExecutionStep.execute(CaptureOutputsAfterExecutionStep.java:69)
	at org.gradle.internal.execution.steps.CaptureOutputsAfterExecutionStep.execute(CaptureOutputsAfterExecutionStep.java:46)
	at org.gradle.internal.execution.steps.ResolveInputChangesStep.executeMutable(ResolveInputChangesStep.java:39)
	at org.gradle.internal.execution.steps.ResolveInputChangesStep.executeMutable(ResolveInputChangesStep.java:28)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.BuildCacheStep.executeWithoutCache(BuildCacheStep.java:189)
	at org.gradle.internal.execution.steps.BuildCacheStep.lambda$execute$1(BuildCacheStep.java:76)
	at org.gradle.internal.Either$Right.fold(Either.java:176)
	at org.gradle.internal.execution.caching.CachingState.fold(CachingState.java:62)
	at org.gradle.internal.execution.steps.BuildCacheStep.execute(BuildCacheStep.java:74)
	at org.gradle.internal.execution.steps.BuildCacheStep.execute(BuildCacheStep.java:49)
	at org.gradle.internal.execution.steps.StoreExecutionStateStep.executeMutable(StoreExecutionStateStep.java:46)
	at org.gradle.internal.execution.steps.StoreExecutionStateStep.executeMutable(StoreExecutionStateStep.java:35)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.executeBecause(SkipUpToDateStep.java:75)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.lambda$execute$2(SkipUpToDateStep.java:53)
	at java.base/java.util.Optional.orElseGet(Optional.java:364)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.execute(SkipUpToDateStep.java:53)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.execute(SkipUpToDateStep.java:35)
	at org.gradle.internal.execution.steps.legacy.MarkSnapshottingInputsFinishedStep.execute(MarkSnapshottingInputsFinishedStep.java:37)
	at org.gradle.internal.execution.steps.legacy.MarkSnapshottingInputsFinishedStep.execute(MarkSnapshottingInputsFinishedStep.java:27)
	at org.gradle.internal.execution.steps.ResolveMutableCachingStateStep.executeDelegate(ResolveMutableCachingStateStep.java:70)
	at org.gradle.internal.execution.steps.ResolveMutableCachingStateStep.executeDelegate(ResolveMutableCachingStateStep.java:32)
	at org.gradle.internal.execution.steps.AbstractResolveCachingStateStep.execute(AbstractResolveCachingStateStep.java:69)
	at org.gradle.internal.execution.steps.AbstractResolveCachingStateStep.execute(AbstractResolveCachingStateStep.java:37)
	at org.gradle.internal.execution.steps.ResolveChangesStep.executeMutable(ResolveChangesStep.java:63)
	at org.gradle.internal.execution.steps.ResolveChangesStep.executeMutable(ResolveChangesStep.java:34)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.ValidateStep$Mutable.executeDelegate(ValidateStep.java:79)
	at org.gradle.internal.execution.steps.ValidateStep$Mutable.executeDelegate(ValidateStep.java:65)
	at org.gradle.internal.execution.steps.ValidateStep.execute(ValidateStep.java:105)
	at org.gradle.internal.execution.steps.ValidateStep$Mutable.execute(ValidateStep.java:65)
	at org.gradle.internal.execution.steps.CaptureMutableStateBeforeExecutionStep.executeMutable(CaptureMutableStateBeforeExecutionStep.java:86)
	at org.gradle.internal.execution.steps.CaptureMutableStateBeforeExecutionStep.execute(CaptureMutableStateBeforeExecutionStep.java:65)
	at org.gradle.internal.execution.steps.CaptureMutableStateBeforeExecutionStep.execute(CaptureMutableStateBeforeExecutionStep.java:45)
	at org.gradle.internal.execution.steps.SkipEmptyMutableWorkStep.executeWithNonEmptySources(SkipEmptyMutableWorkStep.java:210)
	at org.gradle.internal.execution.steps.SkipEmptyMutableWorkStep.executeMutable(SkipEmptyMutableWorkStep.java:90)
	at org.gradle.internal.execution.steps.SkipEmptyMutableWorkStep.executeMutable(SkipEmptyMutableWorkStep.java:53)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.legacy.MarkSnapshottingInputsStartedStep.execute(MarkSnapshottingInputsStartedStep.java:38)
	at org.gradle.internal.execution.steps.LoadPreviousExecutionStateStep.executeMutable(LoadPreviousExecutionStateStep.java:36)
	at org.gradle.internal.execution.steps.LoadPreviousExecutionStateStep.executeMutable(LoadPreviousExecutionStateStep.java:23)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.HandleStaleOutputsStep.executeMutable(HandleStaleOutputsStep.java:77)
	at org.gradle.internal.execution.steps.HandleStaleOutputsStep.executeMutable(HandleStaleOutputsStep.java:43)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.lambda$executeMutable$0(AssignMutableWorkspaceStep.java:34)
	at org.gradle.api.internal.tasks.execution.TaskExecution$4.withWorkspace(TaskExecution.java:314)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.executeMutable(AssignMutableWorkspaceStep.java:30)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.executeMutable(AssignMutableWorkspaceStep.java:21)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.ChoosePipelineStep.execute(ChoosePipelineStep.java:40)
	at org.gradle.internal.execution.steps.ChoosePipelineStep.execute(ChoosePipelineStep.java:23)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.lambda$execute$2(ExecuteWorkBuildOperationFiringStep.java:67)
	at java.base/java.util.Optional.orElseGet(Optional.java:364)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.execute(ExecuteWorkBuildOperationFiringStep.java:67)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.execute(ExecuteWorkBuildOperationFiringStep.java:39)
	at org.gradle.internal.execution.steps.IdentityCacheStep.execute(IdentityCacheStep.java:46)
	at org.gradle.internal.execution.steps.IdentityCacheStep.execute(IdentityCacheStep.java:34)
	at org.gradle.internal.execution.steps.IdentifyStep.execute(IdentifyStep.java:56)
	at org.gradle.internal.execution.steps.IdentifyStep.execute(IdentifyStep.java:38)
	at org.gradle.internal.execution.impl.DefaultExecutionEngine$1.execute(DefaultExecutionEngine.java:68)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.doExecute(DefaultTaskNodeExecutor.java:364)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeTrackingTaskIdentity(DefaultTaskNodeExecutor.java:332)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeFinalizingProperties(DefaultTaskNodeExecutor.java:318)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeSkippingWithNoActions(DefaultTaskNodeExecutor.java:289)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeSkippingOnlyIf(DefaultTaskNodeExecutor.java:272)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeCatchingFailures(DefaultTaskNodeExecutor.java:228)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeWithFallbackOperationId(DefaultTaskNodeExecutor.java:197)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeWithLifecycle(DefaultTaskNodeExecutor.java:171)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.access$000(DefaultTaskNodeExecutor.java:67)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor$1.run(DefaultTaskNodeExecutor.java:136)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.execute(DefaultTaskNodeExecutor.java:133)
	at org.gradle.execution.plan.LocalTaskNode.execute(LocalTaskNode.java:229)
	at org.gradle.execution.DefaultBuildWorkExecutor.lambda$executePlan$0(DefaultBuildWorkExecutor.java:153)
	at org.gradle.execution.plan.DefaultPlanExecutor$ExecutorWorker.lambda$execute$0(DefaultPlanExecutor.java:476)
	at org.gradle.internal.operations.CurrentBuildOperationRef.with(CurrentBuildOperationRef.java:85)
	at org.gradle.execution.plan.DefaultPlanExecutor$ExecutorWorker.execute(DefaultPlanExecutor.java:475)
	at org.gradle.execution.plan.DefaultPlanExecutor$ExecutorWorker.run(DefaultPlanExecutor.java:392)
	at org.gradle.internal.concurrent.ExecutorPolicy$CatchAndRecordFailures.onExecute(ExecutorPolicy.java:65)
	at org.gradle.internal.concurrent.AbstractManagedExecutor$1.run(AbstractManagedExecutor.java:47)
	at java.base/java.util.concurrent.ThreadPoolExecutor.runWorker(ThreadPoolExecutor.java:1090)
	at java.base/java.util.concurrent.ThreadPoolExecutor$Worker.run(ThreadPoolExecutor.java:614)
	at java.base/java.lang.Thread.run(Thread.java:1474)

> Task :1.21.3:classes
> Task :1.21.3:shadowJar
> Task :1.21.1:preprocessCode

> Task :1.21.1:compileJava
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/serverdata/RecipeSnapshotBuilder.java:417: error: missing return statement
}
^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/serverdata/RecipeSnapshotBuilder.java:422: error: missing return statement
}
^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/serverdata/RecipeSnapshotBuilder.java:466: error: missing return statement
}
^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:19: warning: Unsafe is internal proprietary API and may be removed in a future release
            Field theUnsafe = Unsafe.class.getDeclaredField("theUnsafe");
                              ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:21: warning: Unsafe is internal proprietary API and may be removed in a future release
            unsafe = (Unsafe) theUnsafe.get(null);
                      ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:77: error: method fromVector in enum Direction cannot be applied to given types;
            new LavaTarget(0, 0, -1, Direction.fromVector(-1, 0, 0, Direction.DOWN)),
                                              ^
  required: int,int,int
  found:    int,int,int,Direction
  reason: actual and formal argument lists differ in length
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:78: error: method fromVector in enum Direction cannot be applied to given types;
            new LavaTarget(0, 1, -1, Direction.fromVector(-1, 0, 0, Direction.DOWN)),
                                              ^
  required: int,int,int
  found:    int,int,int,Direction
  reason: actual and formal argument lists differ in length
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:79: error: method fromVector in enum Direction cannot be applied to given types;
            new LavaTarget(0, 2, -1, Direction.fromVector(0, 1, 0, Direction.DOWN)),
                                              ^
  required: int,int,int
  found:    int,int,int,Direction
  reason: actual and formal argument lists differ in length
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:81: error: method fromVector in enum Direction cannot be applied to given types;
            new LavaTarget(0, 0, 2, Direction.fromVector(-1, 0, 0, Direction.DOWN)),
                                             ^
  required: int,int,int
  found:    int,int,int,Direction
  reason: actual and formal argument lists differ in length
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:82: error: method fromVector in enum Direction cannot be applied to given types;
            new LavaTarget(0, 1, 2, Direction.fromVector(0, 1, 0, Direction.DOWN)),
                                             ^
  required: int,int,int
  found:    int,int,int,Direction
  reason: actual and formal argument lists differ in length
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:83: error: method fromVector in enum Direction cannot be applied to given types;
            new LavaTarget(0, 2, 2, Direction.fromVector(0, 1, 0, Direction.DOWN)),
                                             ^
  required: int,int,int
  found:    int,int,int,Direction
  reason: actual and formal argument lists differ in length
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:85: error: method fromVector in enum Direction cannot be applied to given types;
            new LavaTarget(0, -1, 0, Direction.fromVector(0, 1, 0, Direction.DOWN)),
                                              ^
  required: int,int,int
  found:    int,int,int,Direction
  reason: actual and formal argument lists differ in length
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:86: error: method fromVector in enum Direction cannot be applied to given types;
            new LavaTarget(0, -1, 1, Direction.fromVector(0, 1, 0, Direction.DOWN)),
                                              ^
  required: int,int,int
  found:    int,int,int,Direction
  reason: actual and formal argument lists differ in length
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:88: error: method fromVector in enum Direction cannot be applied to given types;
            new LavaTarget(0, 3, 0, Direction.fromVector(0, 0, 1, Direction.DOWN)),
                                             ^
  required: int,int,int
  found:    int,int,int,Direction
  reason: actual and formal argument lists differ in length
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:89: error: method fromVector in enum Direction cannot be applied to given types;
            new LavaTarget(0, 3, 1, Direction.fromVector(0, 0, 1, Direction.DOWN))
                                             ^
  required: int,int,int
  found:    int,int,int,Direction
  reason: actual and formal argument lists differ in length
Note: Some input files use or override a deprecated API.
Note: Recompile with -Xlint:deprecation for details.
Note: Some input files use unchecked or unsafe operations.
Note: Recompile with -Xlint:unchecked for details.
13 errors
8 warnings

> Task :1.21.1:compileJava FAILED
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run_2-1797286507960.json

[Incubating] Problems report is available at: file:///home/runner/work/altoclef-multiversion/altoclef-multiversion/build/reports/problems/problems-report.html

FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':1.21.1:compileJava' (registered by plugin class 'org.gradle.api.plugins.JavaBasePlugin').
> Compilation failed; see the compiler output below.
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
  import sun.misc.Unsafe;
                 ^
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
      private static final Unsafe unsafe;
                           ^
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:19: warning: Unsafe is internal proprietary API and may be removed in a future release
              Field theUnsafe = Unsafe.class.getDeclaredField("theUnsafe");
                                ^
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:21: warning: Unsafe is internal proprietary API and may be removed in a future release
              unsafe = (Unsafe) theUnsafe.get(null);
                        ^
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/serverdata/RecipeSnapshotBuilder.java:417: error: missing return statement
  }
  ^
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/serverdata/RecipeSnapshotBuilder.java:422: error: missing return statement
  }
  ^
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/serverdata/RecipeSnapshotBuilder.java:466: error: missing return statement
  }
  ^
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:77: error: method fromVector in enum Direction cannot be applied to given types;
              new LavaTarget(0, 0, -1, Direction.fromVector(-1, 0, 0, Direction.DOWN)),
                                                ^
    required: int,int,int
    found:    int,int,int,Direction
    reason: actual and formal argument lists differ in length
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:78: error: method fromVector in enum Direction cannot be applied to given types;
              new LavaTarget(0, 1, -1, Direction.fromVector(-1, 0, 0, Direction.DOWN)),
                                                ^
    required: int,int,int
    found:    int,int,int,Direction
    reason: actual and formal argument lists differ in length
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:79: error: method fromVector in enum Direction cannot be applied to given types;
              new LavaTarget(0, 2, -1, Direction.fromVector(0, 1, 0, Direction.DOWN)),
                                                ^
    required: int,int,int
    found:    int,int,int,Direction
    reason: actual and formal argument lists differ in length
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:81: error: method fromVector in enum Direction cannot be applied to given types;
              new LavaTarget(0, 0, 2, Direction.fromVector(-1, 0, 0, Direction.DOWN)),
                                               ^
    required: int,int,int
    found:    int,int,int,Direction
    reason: actual and formal argument lists differ in length
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:82: error: method fromVector in enum Direction cannot be applied to given types;
              new LavaTarget(0, 1, 2, Direction.fromVector(0, 1, 0, Direction.DOWN)),
                                               ^
    required: int,int,int
    found:    int,int,int,Direction
    reason: actual and formal argument lists differ in length
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:83: error: method fromVector in enum Direction cannot be applied to given types;
              new LavaTarget(0, 2, 2, Direction.fromVector(0, 1, 0, Direction.DOWN)),
                                               ^
    required: int,int,int
    found:    int,int,int,Direction
    reason: actual and formal argument lists differ in length
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:85: error: method fromVector in enum Direction cannot be applied to given types;
              new LavaTarget(0, -1, 0, Direction.fromVector(0, 1, 0, Direction.DOWN)),
                                                ^
    required: int,int,int
    found:    int,int,int,Direction
    reason: actual and formal argument lists differ in length
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:86: error: method fromVector in enum Direction cannot be applied to given types;
              new LavaTarget(0, -1, 1, Direction.fromVector(0, 1, 0, Direction.DOWN)),
                                                ^
    required: int,int,int
    found:    int,int,int,Direction
    reason: actual and formal argument lists differ in length
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:88: error: method fromVector in enum Direction cannot be applied to given types;
              new LavaTarget(0, 3, 0, Direction.fromVector(0, 0, 1, Direction.DOWN)),
                                               ^
    required: int,int,int
    found:    int,int,int,Direction
    reason: actual and formal argument lists differ in length
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:89: error: method fromVector in enum Direction cannot be applied to given types;
              new LavaTarget(0, 3, 1, Direction.fromVector(0, 0, 1, Direction.DOWN))
                                               ^
    required: int,int,int
    found:    int,int,int,Direction
    reason: actual and formal argument lists differ in length
  Note: Some input files use or override a deprecated API.
  Note: Recompile with -Xlint:deprecation for details.
  Note: Some input files use unchecked or unsafe operations.
  Note: Recompile with -Xlint:unchecked for details.
  13 errors
  8 warnings

* Try:
> Check your code and dependencies to fix the compilation error(s)
> Run with --scan to get full insights from a Build Scan (powered by Develocity).

* Exception is:
org.gradle.api.tasks.TaskExecutionException: Execution failed for task ':1.21.1:compileJava' (registered by plugin class 'org.gradle.api.plugins.JavaBasePlugin').
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.lambda$doExecute$1(DefaultTaskNodeExecutor.java:367)
	at org.gradle.internal.Try$Failure.ifSuccessfulOrElse(Try.java:288)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.doExecute(DefaultTaskNodeExecutor.java:365)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeTrackingTaskIdentity(DefaultTaskNodeExecutor.java:332)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeFinalizingProperties(DefaultTaskNodeExecutor.java:318)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeSkippingWithNoActions(DefaultTaskNodeExecutor.java:289)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeSkippingOnlyIf(DefaultTaskNodeExecutor.java:272)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeCatchingFailures(DefaultTaskNodeExecutor.java:228)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeWithFallbackOperationId(DefaultTaskNodeExecutor.java:197)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeWithLifecycle(DefaultTaskNodeExecutor.java:171)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.access$000(DefaultTaskNodeExecutor.java:67)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor$1.run(DefaultTaskNodeExecutor.java:136)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.execute(DefaultTaskNodeExecutor.java:133)
	at org.gradle.execution.plan.LocalTaskNode.execute(LocalTaskNode.java:229)
	at org.gradle.execution.DefaultBuildWorkExecutor.lambda$executePlan$0(DefaultBuildWorkExecutor.java:153)
	at org.gradle.execution.plan.DefaultPlanExecutor$ExecutorWorker.lambda$execute$0(DefaultPlanExecutor.java:476)
	at org.gradle.internal.operations.CurrentBuildOperationRef.with(CurrentBuildOperationRef.java:85)
	at org.gradle.execution.plan.DefaultPlanExecutor$ExecutorWorker.execute(DefaultPlanExecutor.java:475)
	at org.gradle.execution.plan.DefaultPlanExecutor$ExecutorWorker.run(DefaultPlanExecutor.java:392)
	at org.gradle.internal.concurrent.ExecutorPolicy$CatchAndRecordFailures.onExecute(ExecutorPolicy.java:65)
	at org.gradle.internal.concurrent.AbstractManagedExecutor$1.run(AbstractManagedExecutor.java:47)
Caused by: org.gradle.api.internal.tasks.compile.CompilationFailedException: Compilation failed; see the compiler output below.
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/serverdata/RecipeSnapshotBuilder.java:417: error: missing return statement
}
^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/serverdata/RecipeSnapshotBuilder.java:422: error: missing return statement
}
^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/serverdata/RecipeSnapshotBuilder.java:466: error: missing return statement
}
^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:19: warning: Unsafe is internal proprietary API and may be removed in a future release
            Field theUnsafe = Unsafe.class.getDeclaredField("theUnsafe");
                              ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:21: warning: Unsafe is internal proprietary API and may be removed in a future release
            unsafe = (Unsafe) theUnsafe.get(null);
                      ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:77: error: method fromVector in enum Direction cannot be applied to given types;
            new LavaTarget(0, 0, -1, Direction.fromVector(-1, 0, 0, Direction.DOWN)),
                                              ^
  required: int,int,int
  found:    int,int,int,Direction
  reason: actual and formal argument lists differ in length
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:78: error: method fromVector in enum Direction cannot be applied to given types;
            new LavaTarget(0, 1, -1, Direction.fromVector(-1, 0, 0, Direction.DOWN)),
                                              ^
  required: int,int,int
  found:    int,int,int,Direction
  reason: actual and formal argument lists differ in length
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:79: error: method fromVector in enum Direction cannot be applied to given types;
            new LavaTarget(0, 2, -1, Direction.fromVector(0, 1, 0, Direction.DOWN)),
                                              ^
  required: int,int,int
  found:    int,int,int,Direction
  reason: actual and formal argument lists differ in length
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:81: error: method fromVector in enum Direction cannot be applied to given types;
            new LavaTarget(0, 0, 2, Direction.fromVector(-1, 0, 0, Direction.DOWN)),
                                             ^
  required: int,int,int
  found:    int,int,int,Direction
  reason: actual and formal argument lists differ in length
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:82: error: method fromVector in enum Direction cannot be applied to given types;
            new LavaTarget(0, 1, 2, Direction.fromVector(0, 1, 0, Direction.DOWN)),
                                             ^
  required: int,int,int
  found:    int,int,int,Direction
  reason: actual and formal argument lists differ in length
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:83: error: method fromVector in enum Direction cannot be applied to given types;
            new LavaTarget(0, 2, 2, Direction.fromVector(0, 1, 0, Direction.DOWN)),
                                             ^
  required: int,int,int
  found:    int,int,int,Direction
  reason: actual and formal argument lists differ in length
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:85: error: method fromVector in enum Direction cannot be applied to given types;
            new LavaTarget(0, -1, 0, Direction.fromVector(0, 1, 0, Direction.DOWN)),
                                              ^
  required: int,int,int
  found:    int,int,int,Direction
  reason: actual and formal argument lists differ in length
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:86: error: method fromVector in enum Direction cannot be applied to given types;
            new LavaTarget(0, -1, 1, Direction.fromVector(0, 1, 0, Direction.DOWN)),
                                              ^
  required: int,int,int
  found:    int,int,int,Direction
  reason: actual and formal argument lists differ in length
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:88: error: method fromVector in enum Direction cannot be applied to given types;
            new LavaTarget(0, 3, 0, Direction.fromVector(0, 0, 1, Direction.DOWN)),
                                             ^
  required: int,int,int
  found:    int,int,int,Direction
  reason: actual and formal argument lists differ in length
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.1/build/preprocessed/main/java/adris/altoclef/tasks/construction/compound/ConstructNetherPortalSpeedrunTask.java:89: error: method fromVector in enum Direction cannot be applied to given types;
            new LavaTarget(0, 3, 1, Direction.fromVector(0, 0, 1, Direction.DOWN))
                                             ^
  required: int,int,int
  found:    int,int,int,Direction
  reason: actual and formal argument lists differ in length
Note: Some input files use or override a deprecated API.
Note: Recompile with -Xlint:deprecation for details.
Note: Some input files use unchecked or unsafe operations.
Note: Recompile with -Xlint:unchecked for details.
13 errors
8 warnings
	at org.gradle.api.internal.tasks.compile.JdkJavaCompiler.execute(JdkJavaCompiler.java:88)
	at org.gradle.api.internal.tasks.compile.JdkJavaCompiler.execute(JdkJavaCompiler.java:49)
	at org.gradle.api.internal.tasks.compile.NormalizingJavaCompiler.delegateAndHandleErrors(NormalizingJavaCompiler.java:98)
	at org.gradle.api.internal.tasks.compile.NormalizingJavaCompiler.execute(NormalizingJavaCompiler.java:52)
	at org.gradle.api.internal.tasks.compile.NormalizingJavaCompiler.execute(NormalizingJavaCompiler.java:38)
	at org.gradle.api.internal.tasks.compile.AnnotationProcessorDiscoveringCompiler.execute(AnnotationProcessorDiscoveringCompiler.java:52)
	at org.gradle.api.internal.tasks.compile.AnnotationProcessorDiscoveringCompiler.execute(AnnotationProcessorDiscoveringCompiler.java:38)
	at org.gradle.api.internal.tasks.compile.ModuleApplicationNameWritingCompiler.execute(ModuleApplicationNameWritingCompiler.java:46)
	at org.gradle.api.internal.tasks.compile.ModuleApplicationNameWritingCompiler.execute(ModuleApplicationNameWritingCompiler.java:36)
	at org.gradle.jvm.toolchain.internal.DefaultToolchainJavaCompiler.execute(DefaultToolchainJavaCompiler.java:57)
	at org.gradle.api.tasks.compile.JavaCompile.lambda$createToolchainCompiler$0(JavaCompile.java:213)
	at org.gradle.api.internal.tasks.compile.CleaningJavaCompiler.execute(CleaningJavaCompiler.java:53)
	at org.gradle.api.internal.tasks.compile.incremental.IncrementalCompilerFactory.lambda$createRebuildAllCompiler$0(IncrementalCompilerFactory.java:55)
	at org.gradle.api.internal.tasks.compile.incremental.SelectiveCompiler.execute(SelectiveCompiler.java:70)
	at org.gradle.api.internal.tasks.compile.incremental.SelectiveCompiler.execute(SelectiveCompiler.java:44)
	at org.gradle.api.internal.tasks.compile.incremental.IncrementalResultStoringCompiler.execute(IncrementalResultStoringCompiler.java:66)
	at org.gradle.api.internal.tasks.compile.incremental.IncrementalResultStoringCompiler.execute(IncrementalResultStoringCompiler.java:52)
	at org.gradle.api.internal.tasks.compile.CompileJavaBuildOperationReportingCompiler$CompileOperation.call(CompileJavaBuildOperationReportingCompiler.java:78)
	at org.gradle.api.internal.tasks.compile.CompileJavaBuildOperationReportingCompiler$CompileOperation.call(CompileJavaBuildOperationReportingCompiler.java:52)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:210)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:205)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:54)
	at org.gradle.api.internal.tasks.compile.CompileJavaBuildOperationReportingCompiler.execute(CompileJavaBuildOperationReportingCompiler.java:49)
	at org.gradle.api.tasks.compile.JavaCompile.performCompilation(JavaCompile.java:231)
	at org.gradle.api.tasks.compile.JavaCompile.performIncrementalCompilation(JavaCompile.java:172)
	at org.gradle.api.tasks.compile.JavaCompile.compile(JavaCompile.java:157)
	at org.gradle.internal.reflect.JavaMethod.invoke(JavaMethod.java:125)
	at org.gradle.api.internal.project.taskfactory.IncrementalTaskAction.doExecute(IncrementalTaskAction.java:45)
	at org.gradle.api.internal.project.taskfactory.StandardTaskAction.execute(StandardTaskAction.java:51)
	at org.gradle.api.internal.project.taskfactory.IncrementalTaskAction.execute(IncrementalTaskAction.java:26)
	at org.gradle.api.internal.project.taskfactory.StandardTaskAction.execute(StandardTaskAction.java:29)
	at org.gradle.api.internal.tasks.execution.TaskExecution$3.run(TaskExecution.java:268)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.api.internal.tasks.execution.TaskExecution.executeAction(TaskExecution.java:253)
	at org.gradle.api.internal.tasks.execution.TaskExecution.executeActions(TaskExecution.java:236)
	at org.gradle.api.internal.tasks.execution.TaskExecution.executeWithPreviousOutputFiles(TaskExecution.java:219)
	at org.gradle.api.internal.tasks.execution.TaskExecution.execute(TaskExecution.java:185)
	at org.gradle.internal.execution.steps.ExecuteStep.executeInternal(ExecuteStep.java:167)
	at org.gradle.internal.execution.steps.ExecuteStep.access$000(ExecuteStep.java:47)
	at org.gradle.internal.execution.steps.ExecuteStep$1.call(ExecuteStep.java:137)
	at org.gradle.internal.execution.steps.ExecuteStep$1.call(ExecuteStep.java:134)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:210)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:205)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:54)
	at org.gradle.internal.execution.steps.ExecuteStep.execute(ExecuteStep.java:134)
	at org.gradle.internal.execution.steps.ExecuteStep$Mutable.execute(ExecuteStep.java:80)
	at org.gradle.internal.execution.steps.CancelExecutionStep.execute(CancelExecutionStep.java:42)
	at org.gradle.internal.execution.steps.TimeoutStep.executeWithoutTimeout(TimeoutStep.java:75)
	at org.gradle.internal.execution.steps.TimeoutStep.execute(TimeoutStep.java:55)
	at org.gradle.internal.execution.steps.PreCreateOutputParentsStep.execute(PreCreateOutputParentsStep.java:51)
	at org.gradle.internal.execution.steps.PreCreateOutputParentsStep.execute(PreCreateOutputParentsStep.java:29)
	at org.gradle.internal.execution.steps.RemovePreviousOutputsStep.executeMutable(RemovePreviousOutputsStep.java:67)
	at org.gradle.internal.execution.steps.RemovePreviousOutputsStep.executeMutable(RemovePreviousOutputsStep.java:39)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.BroadcastChangingOutputsStep.execute(BroadcastChangingOutputsStep.java:42)
	at org.gradle.internal.execution.steps.BroadcastChangingOutputsStep.execute(BroadcastChangingOutputsStep.java:24)
	at org.gradle.internal.execution.steps.CaptureOutputsAfterExecutionStep.execute(CaptureOutputsAfterExecutionStep.java:69)
	at org.gradle.internal.execution.steps.CaptureOutputsAfterExecutionStep.execute(CaptureOutputsAfterExecutionStep.java:46)
	at org.gradle.internal.execution.steps.ResolveInputChangesStep.executeMutable(ResolveInputChangesStep.java:39)
	at org.gradle.internal.execution.steps.ResolveInputChangesStep.executeMutable(ResolveInputChangesStep.java:28)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.BuildCacheStep.executeWithoutCache(BuildCacheStep.java:189)
	at org.gradle.internal.execution.steps.BuildCacheStep.executeAndStoreInCache(BuildCacheStep.java:145)
	at org.gradle.internal.execution.steps.BuildCacheStep.lambda$executeWithCache$3(BuildCacheStep.java:104)
	at org.gradle.internal.execution.steps.BuildCacheStep.lambda$executeWithCache$1(BuildCacheStep.java:104)
	at org.gradle.internal.Try$Success.map(Try.java:170)
	at org.gradle.internal.execution.steps.BuildCacheStep.executeWithCache(BuildCacheStep.java:88)
	at org.gradle.internal.execution.steps.BuildCacheStep.lambda$execute$0(BuildCacheStep.java:75)
	at org.gradle.internal.Either$Left.fold(Either.java:116)
	at org.gradle.internal.execution.caching.CachingState.fold(CachingState.java:62)
	at org.gradle.internal.execution.steps.BuildCacheStep.execute(BuildCacheStep.java:74)
	at org.gradle.internal.execution.steps.BuildCacheStep.execute(BuildCacheStep.java:49)
	at org.gradle.internal.execution.steps.StoreExecutionStateStep.executeMutable(StoreExecutionStateStep.java:46)
	at org.gradle.internal.execution.steps.StoreExecutionStateStep.executeMutable(StoreExecutionStateStep.java:35)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.executeBecause(SkipUpToDateStep.java:75)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.lambda$execute$2(SkipUpToDateStep.java:53)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.execute(SkipUpToDateStep.java:53)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.execute(SkipUpToDateStep.java:35)
	at org.gradle.internal.execution.steps.legacy.MarkSnapshottingInputsFinishedStep.execute(MarkSnapshottingInputsFinishedStep.java:37)
	at org.gradle.internal.execution.steps.legacy.MarkSnapshottingInputsFinishedStep.execute(MarkSnapshottingInputsFinishedStep.java:27)
	at org.gradle.internal.execution.steps.ResolveMutableCachingStateStep.executeDelegate(ResolveMutableCachingStateStep.java:70)
	at org.gradle.internal.execution.steps.ResolveMutableCachingStateStep.executeDelegate(ResolveMutableCachingStateStep.java:32)
	at org.gradle.internal.execution.steps.AbstractResolveCachingStateStep.execute(AbstractResolveCachingStateStep.java:69)
	at org.gradle.internal.execution.steps.AbstractResolveCachingStateStep.execute(AbstractResolveCachingStateStep.java:37)
	at org.gradle.internal.execution.steps.ResolveChangesStep.executeMutable(ResolveChangesStep.java:63)
	at org.gradle.internal.execution.steps.ResolveChangesStep.executeMutable(ResolveChangesStep.java:34)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.ValidateStep$Mutable.executeDelegate(ValidateStep.java:79)
	at org.gradle.internal.execution.steps.ValidateStep$Mutable.executeDelegate(ValidateStep.java:65)
	at org.gradle.internal.execution.steps.ValidateStep.execute(ValidateStep.java:105)
	at org.gradle.internal.execution.steps.ValidateStep$Mutable.execute(ValidateStep.java:65)
	at org.gradle.internal.execution.steps.CaptureMutableStateBeforeExecutionStep.executeMutable(CaptureMutableStateBeforeExecutionStep.java:86)
	at org.gradle.internal.execution.steps.CaptureMutableStateBeforeExecutionStep.execute(CaptureMutableStateBeforeExecutionStep.java:65)
	at org.gradle.internal.execution.steps.CaptureMutableStateBeforeExecutionStep.execute(CaptureMutableStateBeforeExecutionStep.java:45)
	at org.gradle.internal.execution.steps.SkipEmptyMutableWorkStep.executeWithNonEmptySources(SkipEmptyMutableWorkStep.java:210)
	at org.gradle.internal.execution.steps.SkipEmptyMutableWorkStep.executeMutable(SkipEmptyMutableWorkStep.java:90)
	at org.gradle.internal.execution.steps.SkipEmptyMutableWorkStep.executeMutable(SkipEmptyMutableWorkStep.java:53)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.legacy.MarkSnapshottingInputsStartedStep.execute(MarkSnapshottingInputsStartedStep.java:38)
	at org.gradle.internal.execution.steps.LoadPreviousExecutionStateStep.executeMutable(LoadPreviousExecutionStateStep.java:36)
	at org.gradle.internal.execution.steps.LoadPreviousExecutionStateStep.executeMutable(LoadPreviousExecutionStateStep.java:23)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.HandleStaleOutputsStep.executeMutable(HandleStaleOutputsStep.java:77)
	at org.gradle.internal.execution.steps.HandleStaleOutputsStep.executeMutable(HandleStaleOutputsStep.java:43)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.lambda$executeMutable$0(AssignMutableWorkspaceStep.java:34)
	at org.gradle.api.internal.tasks.execution.TaskExecution$4.withWorkspace(TaskExecution.java:314)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.executeMutable(AssignMutableWorkspaceStep.java:30)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.executeMutable(AssignMutableWorkspaceStep.java:21)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.ChoosePipelineStep.execute(ChoosePipelineStep.java:40)
	at org.gradle.internal.execution.steps.ChoosePipelineStep.execute(ChoosePipelineStep.java:23)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.lambda$execute$2(ExecuteWorkBuildOperationFiringStep.java:67)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.execute(ExecuteWorkBuildOperationFiringStep.java:67)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.execute(ExecuteWorkBuildOperationFiringStep.java:39)
	at org.gradle.internal.execution.steps.IdentityCacheStep.execute(IdentityCacheStep.java:46)
	at org.gradle.internal.execution.steps.IdentityCacheStep.execute(IdentityCacheStep.java:34)
	at org.gradle.internal.execution.steps.IdentifyStep.execute(IdentifyStep.java:56)
	at org.gradle.internal.execution.steps.IdentifyStep.execute(IdentifyStep.java:38)
	at org.gradle.internal.execution.impl.DefaultExecutionEngine$1.execute(DefaultExecutionEngine.java:68)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.doExecute(DefaultTaskNodeExecutor.java:364)
	... 25 more


BUILD FAILED in 41s
19 actionable tasks: 7 executed, 12 up-to-date
compile-1.21.1_FAILED (rc=1)

## 9. compileJava modern 26.1 [RUNNER]
>>> [RUNNER] compile-26.1 :: timeout 900s :: ./gradlew :26.1:compileJava -Ptarget=modern -Pbaritone.repo=file:///home/runner/work/altoclef-multiversion/altoclef-multiversion/local-maven --no-daemon --stacktrace
WARNING: A restricted method in java.lang.System has been called
WARNING: java.lang.System::load has been called by net.rubygrapefruit.platform.internal.NativeLibraryLoader in an unnamed module (file:/home/runner/.gradle/wrapper/dists/gradle-9.8.0-bin/3m7h6ceboy5k31n8kzwzuxssm/gradle-9.8.0/lib/native-platform-0.22-milestone-29.jar)
WARNING: Use --enable-native-access=ALL-UNNAMED to avoid a warning for callers in this module
WARNING: Restricted methods will be blocked in a future release unless native access is enabled

To honour the JVM settings for this build a single-use Daemon process will be forked. For more on this, please refer to https://docs.gradle.org/9.8.0/userguide/gradle_daemon.html#sec:disabling_the_daemon in the Gradle documentation.
Daemon will be stopped at the end of the build 
> Task :remap:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :preprocessor:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :preprocessor:pluginDescriptors UP-TO-DATE
> Task :preprocessor:processResources UP-TO-DATE
> Task :remap:compileKotlin UP-TO-DATE
> Task :remap:compileJava NO-SOURCE
> Task :remap:processResources NO-SOURCE
> Task :remap:classes UP-TO-DATE
> Task :remap:jar UP-TO-DATE
> Task :preprocessor:compileKotlin UP-TO-DATE
> Task :preprocessor:compileJava NO-SOURCE
> Task :preprocessor:compileGroovy NO-SOURCE
> Task :preprocessor:classes UP-TO-DATE
> Task :preprocessor:jar UP-TO-DATE

> Configure project :1.21.4
Fabric Loom: 1.19.7
Failed to parse fabric.mod.json: /home/runner/work/altoclef-multiversion/altoclef-multiversion/src/main/resources/fabric.mod.json
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.3
Fabric Loom: 1.19.7
Build file '/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle': line 422
Properties should be assigned using the 'propName = value' syntax. Setting a property via the Gradle-generated 'propName value' or 'propName(value)' syntax in Groovy DSL has been deprecated. This is scheduled to be removed in Gradle 10. Use assignment ('duplicatesStrategy = <value>') instead. Consult the upgrading guide for further information: https://docs.gradle.org/9.8.0/userguide/upgrading_version_8.html#groovy_space_assignment_syntax
	at org.gradle.internal.instantiation.generator.AsmBackedClassGenerator.logGroovySpaceAssignmentDeprecation(AsmBackedClassGenerator.java:264)
	at org.gradle.api.internal.file.copy.CopySpecWrapper_Decorated.duplicatesStrategy(Unknown Source)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19$_closure40.doCall$original(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:422)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19$_closure40.doCall(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at groovy.lang.Closure.call(Closure.java:433)
	at groovy.lang.Closure.call(Closure.java:422)
	at org.gradle.util.internal.ClosureBackedAction.execute(ClosureBackedAction.java:73)
	at org.gradle.api.internal.file.copy.DefaultCopySpec.from(DefaultCopySpec.java:170)
	at org.gradle.api.tasks.AbstractCopyTask.from(AbstractCopyTask.java:321)
	at org.gradle.api.tasks.AbstractCopyTask.from(AbstractCopyTask.java:71)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at org.gradle.internal.extensibility.ExtensibleDynamicObject.doTryInvokeMethod(ExtensibleDynamicObject.java:345)
	at org.gradle.internal.extensibility.ExtensibleDynamicObject.tryInvokeMethod(ExtensibleDynamicObject.java:394)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19.doCall$original(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:421)
	at build_21eacjo5m35ttqypzj44x740m$_run_closure19.doCall(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at groovy.lang.MetaMethod.doMethodInvoke(MetaMethod.java:328)
	at groovy.lang.MetaClassImpl.invokeMethod(MetaClassImpl.java:1009)
	at groovy.lang.Closure.call(Closure.java:433)
	at groovy.lang.Closure.call(Closure.java:422)
	at org.gradle.util.internal.ClosureBackedAction.execute(ClosureBackedAction.java:73)
	at org.gradle.util.internal.ConfigureUtil.configureTarget(ConfigureUtil.java:166)
	at org.gradle.util.internal.ConfigureUtil.configureSelf(ConfigureUtil.java:142)
	at org.gradle.api.internal.AbstractTask.configure(AbstractTask.java:726)
	at org.gradle.api.DefaultTask.configure(DefaultTask.java:323)
	at org.gradle.api.DefaultTask.configure(DefaultTask.java:47)
	at org.gradle.util.internal.ConfigureUtil.configure(ConfigureUtil.java:105)
	at org.gradle.util.internal.ConfigureUtil$WrappedConfigureAction.execute(ConfigureUtil.java:178)
	at org.gradle.api.internal.DefaultMutationGuard$1.execute(DefaultMutationGuard.java:66)
	at org.gradle.api.internal.DefaultMutationGuard$1.execute(DefaultMutationGuard.java:66)
	at org.gradle.api.internal.DefaultNamedDomainObjectCollection$ExistingNamedDomainObjectProvider.configure(DefaultNamedDomainObjectCollection.java:910)
	at org.gradle.api.internal.tasks.DefaultTaskCollection$ExistingTaskProvider.configure(DefaultTaskCollection.java:217)
	at org.gradle.api.internal.DefaultNamedDomainObjectCollection.named(DefaultNamedDomainObjectCollection.java:398)
	at org.gradle.api.internal.tasks.DefaultTaskCollection.named(DefaultTaskCollection.java:134)
	at org.gradle.api.internal.tasks.DefaultTaskCollection.named(DefaultTaskCollection.java:47)
	at org.gradle.api.internal.tasks.DefaultTaskContainer_Decorated.named(Unknown Source)
	at build_21eacjo5m35ttqypzj44x740m.run(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:406)
	at org.gradle.groovy.scripts.internal.DefaultScriptRunnerFactory$ScriptRunnerImpl.run(DefaultScriptRunnerFactory.java:91)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.lambda$apply$1(DefaultScriptPluginFactory.java:141)
	at org.gradle.configuration.ProjectScriptTarget.addConfiguration(ProjectScriptTarget.java:79)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.apply(DefaultScriptPluginFactory.java:144)
	at org.gradle.configuration.BuildOperationScriptPlugin$1.run(BuildOperationScriptPlugin.java:68)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.BuildOperationScriptPlugin.lambda$apply$0(BuildOperationScriptPlugin.java:65)
	at org.gradle.internal.code.DefaultUserCodeApplicationContext.apply(DefaultUserCodeApplicationContext.java:44)
	at org.gradle.configuration.BuildOperationScriptPlugin.apply(BuildOperationScriptPlugin.java:65)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:46)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:27)
	at org.gradle.configuration.project.ConfigureActionsProjectEvaluator.evaluate(ConfigureActionsProjectEvaluator.java:35)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.lambda$run$0(LifecycleProjectEvaluator.java:109)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.run(LifecycleProjectEvaluator.java:100)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.project.LifecycleProjectEvaluator.evaluate(LifecycleProjectEvaluator.java:72)
	at org.gradle.api.internal.project.DefaultProject.evaluateUnchecked(DefaultProject.java:773)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$1(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$withProjectLock$0(DefaultProjectState.java:234)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$runAndReleaseLocks$0(DefaultWorkerLeaseService.java:296)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAndReleaseLocks(DefaultWorkerLeaseService.java:294)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocksAcquired(DefaultWorkerLeaseService.java:290)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$withReplacedLocks$0(DefaultWorkerLeaseService.java:446)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$withoutLocks$0(DefaultWorkerLeaseService.java:375)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withoutLocks(DefaultWorkerLeaseService.java:373)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withReplacedLocks(DefaultWorkerLeaseService.java:445)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:257)
	at org.gradle.api.internal.project.DefaultProjectState.withProjectLock(DefaultProjectState.java:233)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$0(ProjectLifecycleController.java:96)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$maybeTransitionIfNotCurrentlyTransitioning$0(StateTransitionController.java:257)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.maybeTransitionIfNotCurrentlyTransitioning(StateTransitionController.java:253)
	at org.gradle.api.internal.project.ProjectLifecycleController.ensureSelfConfigured(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.ensureConfigured(DefaultProjectState.java:190)
	at org.gradle.api.internal.project.DefaultProject.evaluationDependsOn(DefaultProject.java:851)
	at org.gradle.api.internal.project.DefaultProject.evaluationDependsOn(DefaultProject.java:843)
	at org.gradle.api.internal.project.MutableStateAccessAwareProject.evaluationDependsOn(MutableStateAccessAwareProject.java:727)
	at com.replaymod.gradle.preprocess.PreprocessPlugin.apply(PreprocessPlugin.kt:106)
	at com.replaymod.gradle.preprocess.PreprocessPlugin.apply(PreprocessPlugin.kt:24)
	at org.gradle.api.internal.plugins.ImperativeOnlyPluginTarget.applyImperative(ImperativeOnlyPluginTarget.java:54)
	at org.gradle.api.internal.plugins.RuleBasedPluginTarget.applyImperative(RuleBasedPluginTarget.java:52)
	at org.gradle.api.internal.plugins.DefaultPluginManager.addPlugin(DefaultPluginManager.java:191)
	at org.gradle.api.internal.plugins.DefaultPluginManager.access$200(DefaultPluginManager.java:53)
	at org.gradle.api.internal.plugins.DefaultPluginManager$AddPluginBuildOperation.run(DefaultPluginManager.java:286)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.api.internal.plugins.DefaultPluginManager.lambda$doApply$0(DefaultPluginManager.java:170)
	at org.gradle.internal.code.DefaultUserCodeApplicationContext.apply(DefaultUserCodeApplicationContext.java:44)
	at org.gradle.api.internal.plugins.DefaultPluginManager.doApply(DefaultPluginManager.java:169)
	at org.gradle.api.internal.plugins.DefaultPluginManager.apply(DefaultPluginManager.java:148)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction.applyType(DefaultObjectConfigurationAction.java:162)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction.access$200(DefaultObjectConfigurationAction.java:44)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction$3.run(DefaultObjectConfigurationAction.java:99)
	at org.gradle.api.internal.plugins.DefaultObjectConfigurationAction.execute(DefaultObjectConfigurationAction.java:185)
	at org.gradle.api.internal.project.AbstractPluginAware.apply(AbstractPluginAware.java:49)
	at org.gradle.api.internal.project.DefaultProject.apply(DefaultProject.java:1480)
	at org.gradle.api.internal.project.ProjectScript.apply(ProjectScript.java:37)
	at build_21eacjo5m35ttqypzj44x740m.run(/home/runner/work/altoclef-multiversion/altoclef-multiversion/build.gradle:66)
	at org.gradle.groovy.scripts.internal.DefaultScriptRunnerFactory$ScriptRunnerImpl.run(DefaultScriptRunnerFactory.java:91)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.lambda$apply$1(DefaultScriptPluginFactory.java:141)
	at org.gradle.configuration.ProjectScriptTarget.addConfiguration(ProjectScriptTarget.java:79)
	at org.gradle.configuration.DefaultScriptPluginFactory$ScriptPluginImpl.apply(DefaultScriptPluginFactory.java:144)
	at org.gradle.configuration.BuildOperationScriptPlugin$1.run(BuildOperationScriptPlugin.java:68)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.BuildOperationScriptPlugin.lambda$apply$0(BuildOperationScriptPlugin.java:65)
	at org.gradle.internal.code.DefaultUserCodeApplicationContext.apply(DefaultUserCodeApplicationContext.java:44)
	at org.gradle.configuration.BuildOperationScriptPlugin.apply(BuildOperationScriptPlugin.java:65)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:46)
	at org.gradle.configuration.project.BuildScriptProcessor.execute(BuildScriptProcessor.java:27)
	at org.gradle.configuration.project.ConfigureActionsProjectEvaluator.evaluate(ConfigureActionsProjectEvaluator.java:35)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.lambda$run$0(LifecycleProjectEvaluator.java:109)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$applyToMutableState$0(DefaultProjectState.java:222)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$fromMutableState$0(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:252)
	at org.gradle.api.internal.project.DefaultProjectState.fromMutableState(DefaultProjectState.java:229)
	at org.gradle.api.internal.project.DefaultProjectState.applyToMutableState(DefaultProjectState.java:221)
	at org.gradle.configuration.project.LifecycleProjectEvaluator$EvaluateProject.run(LifecycleProjectEvaluator.java:100)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.project.LifecycleProjectEvaluator.evaluate(LifecycleProjectEvaluator.java:72)
	at org.gradle.api.internal.project.DefaultProject.evaluateUnchecked(DefaultProject.java:773)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$1(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.lambda$withProjectLock$0(DefaultProjectState.java:234)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$runAndReleaseLocks$0(DefaultWorkerLeaseService.java:296)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAndReleaseLocks(DefaultWorkerLeaseService.java:294)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocksAcquired(DefaultWorkerLeaseService.java:290)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$withReplacedLocks$0(DefaultWorkerLeaseService.java:446)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withoutLocks(DefaultWorkerLeaseService.java:368)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withReplacedLocks(DefaultWorkerLeaseService.java:445)
	at org.gradle.api.internal.project.DefaultProjectState.runWithModelLock(DefaultProjectState.java:257)
	at org.gradle.api.internal.project.DefaultProjectState.withProjectLock(DefaultProjectState.java:233)
	at org.gradle.api.internal.project.ProjectLifecycleController.lambda$ensureSelfConfigured$0(ProjectLifecycleController.java:96)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$maybeTransitionIfNotCurrentlyTransitioning$0(StateTransitionController.java:257)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.maybeTransitionIfNotCurrentlyTransitioning(StateTransitionController.java:253)
	at org.gradle.api.internal.project.ProjectLifecycleController.ensureSelfConfigured(ProjectLifecycleController.java:96)
	at org.gradle.api.internal.project.DefaultProjectState.ensureConfigured(DefaultProjectState.java:190)
	at org.gradle.execution.TaskPathProjectEvaluator.configureHierarchy(TaskPathProjectEvaluator.java:79)
	at org.gradle.configuration.DefaultProjectsPreparer.prepareProjects(DefaultProjectsPreparer.java:52)
	at org.gradle.configuration.BuildTreePreparingProjectsPreparer.prepareProjects(BuildTreePreparingProjectsPreparer.java:65)
	at org.gradle.configuration.BuildOperationFiringProjectsPreparer$ConfigureBuild.run(BuildOperationFiringProjectsPreparer.java:52)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.configuration.BuildOperationFiringProjectsPreparer.prepareProjects(BuildOperationFiringProjectsPreparer.java:40)
	at org.gradle.initialization.VintageBuildModelController.lambda$prepareProjects$0(VintageBuildModelController.java:83)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$transitionIfNotPreviously$0(StateTransitionController.java:271)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.transitionIfNotPreviously(StateTransitionController.java:267)
	at org.gradle.initialization.VintageBuildModelController.prepareProjects(VintageBuildModelController.java:83)
	at org.gradle.initialization.VintageBuildModelController.prepareToScheduleTasks(VintageBuildModelController.java:70)
	at org.gradle.internal.build.DefaultBuildLifecycleController.lambda$prepareToScheduleTasks$0(DefaultBuildLifecycleController.java:185)
	at org.gradle.internal.model.StateTransitionController.lambda$doTransition$0(StateTransitionController.java:313)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:312)
	at org.gradle.internal.model.StateTransitionController.lambda$maybeTransition$0(StateTransitionController.java:248)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:35)
	at org.gradle.internal.model.StateTransitionController.maybeTransition(StateTransitionController.java:244)
	at org.gradle.internal.build.DefaultBuildLifecycleController.prepareToScheduleTasks(DefaultBuildLifecycleController.java:183)
	at org.gradle.internal.buildtree.DefaultBuildTreeWorkPreparer.scheduleRequestedTasks(DefaultBuildTreeWorkPreparer.java:35)
	at org.gradle.internal.cc.impl.barrier.BarrierAwareBuildTreeWorkPreparer.scheduleRequestedTasks$lambda$0(BarrierAwareBuildTreeWorkPreparer.kt:34)
	at org.gradle.internal.cc.impl.barrier.VintageConfigurationTimeActionRunner.runConfigurationTimeAction(VintageConfigurationTimeActionRunner.kt:48)
	at org.gradle.internal.cc.impl.barrier.BarrierAwareBuildTreeWorkPreparer.scheduleRequestedTasks(BarrierAwareBuildTreeWorkPreparer.kt:33)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1$finalizedGraph$1.call(VintageBuildTreeWorkController.kt:37)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1$finalizedGraph$1.call(VintageBuildTreeWorkController.kt:37)
	at org.gradle.internal.Try.ofFailable(Try.java:46)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1.apply(VintageBuildTreeWorkController.kt:37)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController$scheduleAndRunRequestedTasks$1.apply(VintageBuildTreeWorkController.kt:36)
	at org.gradle.composite.internal.DefaultIncludedBuildTaskGraph.withNewWorkGraph(DefaultIncludedBuildTaskGraph.java:115)
	at org.gradle.internal.cc.impl.VintageBuildTreeWorkController.scheduleAndRunRequestedTasks(VintageBuildTreeWorkController.kt:36)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.lambda$scheduleAndRunTasks$0(DefaultBuildTreeLifecycleController.java:79)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.lambda$runBuild$0(DefaultBuildTreeLifecycleController.java:159)
	at org.gradle.internal.model.StateTransitionController.lambda$transition$2(StateTransitionController.java:227)
	at org.gradle.internal.model.StateTransitionController.doTransition(StateTransitionController.java:324)
	at org.gradle.internal.model.StateTransitionController.lambda$transition$1(StateTransitionController.java:227)
	at org.gradle.internal.work.DefaultSynchronizer.withLock(DefaultSynchronizer.java:45)
	at org.gradle.internal.model.StateTransitionController.transition(StateTransitionController.java:227)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.runBuild(DefaultBuildTreeLifecycleController.java:156)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.scheduleAndRunTasks(DefaultBuildTreeLifecycleController.java:79)
	at org.gradle.internal.buildtree.DefaultBuildTreeLifecycleController.scheduleAndRunTasks(DefaultBuildTreeLifecycleController.java:74)
	at org.gradle.tooling.internal.provider.ExecuteBuildActionRunner.run(ExecuteBuildActionRunner.java:31)
	at org.gradle.launcher.exec.ChainingBuildActionRunner.run(ChainingBuildActionRunner.java:35)
	at org.gradle.internal.buildtree.ProblemReportingBuildActionRunner.run(ProblemReportingBuildActionRunner.java:55)
	at org.gradle.launcher.exec.BuildOutcomeReportingBuildActionRunner.run(BuildOutcomeReportingBuildActionRunner.java:83)
	at org.gradle.tooling.internal.provider.FileSystemWatchingBuildActionRunner.run(FileSystemWatchingBuildActionRunner.java:118)
	at org.gradle.launcher.exec.BuildCompletionNotifyingBuildActionRunner.run(BuildCompletionNotifyingBuildActionRunner.java:64)
	at org.gradle.launcher.exec.RootBuildLifecycleBuildActionExecutor.lambda$execute$0(RootBuildLifecycleBuildActionExecutor.java:99)
	at org.gradle.composite.internal.DefaultRootBuildState.run(DefaultRootBuildState.java:119)
	at org.gradle.launcher.exec.RootBuildLifecycleBuildActionExecutor.execute(RootBuildLifecycleBuildActionExecutor.java:99)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.runBuildTreeLifecycle(DefaultBuildTreeActionExecutor.java:132)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.access$200(DefaultBuildTreeActionExecutor.java:54)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor$2.call(DefaultBuildTreeActionExecutor.java:104)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor$2.call(DefaultBuildTreeActionExecutor.java:99)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:210)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:205)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:54)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.runAsBuildOperation(DefaultBuildTreeActionExecutor.java:99)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.lambda$runBuildTreeAction$0(DefaultBuildTreeActionExecutor.java:93)
	at org.gradle.internal.work.DefaultWorkerLeaseService.lambda$runAndReleaseLocks$0(DefaultWorkerLeaseService.java:296)
	at org.gradle.internal.work.ResourceLockStatistics$1.measure(ResourceLockStatistics.java:43)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAndReleaseLocks(DefaultWorkerLeaseService.java:294)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocksAcquired(DefaultWorkerLeaseService.java:290)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocks(DefaultWorkerLeaseService.java:282)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAsWorkerThread(DefaultWorkerLeaseService.java:132)
	at org.gradle.launcher.exec.DefaultBuildTreeActionExecutor.runBuildTreeAction(DefaultBuildTreeActionExecutor.java:93)
	at org.gradle.tooling.internal.provider.continuous.ContinuousBuildActionExecutor.execute(ContinuousBuildActionExecutor.java:111)
	at org.gradle.tooling.internal.provider.SubscribableBuildActionExecutor.execute(SubscribableBuildActionExecutor.java:64)
	at org.gradle.internal.session.DefaultBuildSessionContext.execute(DefaultBuildSessionContext.java:46)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor$ActionImpl.apply(BuildSessionLifecycleBuildActionExecutor.java:106)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor$ActionImpl.apply(BuildSessionLifecycleBuildActionExecutor.java:94)
	at org.gradle.internal.session.BuildSessionState.run(BuildSessionState.java:73)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor.execute(BuildSessionLifecycleBuildActionExecutor.java:67)
	at org.gradle.internal.buildprocess.execution.BuildSessionLifecycleBuildActionExecutor.execute(BuildSessionLifecycleBuildActionExecutor.java:45)
	at org.gradle.internal.buildprocess.execution.StartParamsValidatingActionExecutor.execute(StartParamsValidatingActionExecutor.java:57)
	at org.gradle.internal.buildprocess.execution.StartParamsValidatingActionExecutor.execute(StartParamsValidatingActionExecutor.java:32)
	at org.gradle.internal.buildprocess.execution.SessionFailureReportingActionExecutor.execute(SessionFailureReportingActionExecutor.java:51)
	at org.gradle.internal.buildprocess.execution.SessionFailureReportingActionExecutor.execute(SessionFailureReportingActionExecutor.java:39)
	at org.gradle.internal.buildprocess.execution.SetupLoggingActionExecutor.execute(SetupLoggingActionExecutor.java:47)
	at org.gradle.internal.buildprocess.execution.SetupLoggingActionExecutor.execute(SetupLoggingActionExecutor.java:31)
	at org.gradle.launcher.daemon.server.exec.ExecuteBuild.doBuild(ExecuteBuild.java:70)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.WatchForDisconnection.execute(WatchForDisconnection.java:39)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.ResetDeprecationLogger.execute(ResetDeprecationLogger.java:29)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.RequestStopIfSingleUsedDaemon.execute(RequestStopIfSingleUsedDaemon.java:35)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.ForwardClientInput.lambda$execute$0(ForwardClientInput.java:40)
	at org.gradle.internal.daemon.clientinput.ClientInputForwarder.forwardInput(ClientInputForwarder.java:80)
	at org.gradle.launcher.daemon.server.exec.ForwardClientInput.execute(ForwardClientInput.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.LogAndCheckHealth.execute(LogAndCheckHealth.java:53)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.ApplyClientEnvironmentVariables.doBuild(ApplyClientEnvironmentVariables.java:82)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.LogToClient.doBuild(LogToClient.java:63)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.EstablishBuildEnvironment.doBuild(EstablishBuildEnvironment.java:74)
	at org.gradle.launcher.daemon.server.exec.BuildCommandOnly.execute(BuildCommandOnly.java:37)
	at org.gradle.launcher.daemon.server.api.DaemonCommandExecution.proceed(DaemonCommandExecution.java:104)
	at org.gradle.launcher.daemon.server.exec.StartBuildOrRespondWithBusy$1.run(StartBuildOrRespondWithBusy.java:52)
	at org.gradle.launcher.daemon.server.DaemonStateCoordinator.lambda$runCommand$0(DaemonStateCoordinator.java:321)
	at org.gradle.internal.concurrent.ExecutorPolicy$CatchAndRecordFailures.onExecute(ExecutorPolicy.java:65)
	at org.gradle.internal.concurrent.AbstractManagedExecutor$1.run(AbstractManagedExecutor.java:47)
	at java.base/java.util.concurrent.ThreadPoolExecutor.runWorker(ThreadPoolExecutor.java:1090)
	at java.base/java.util.concurrent.ThreadPoolExecutor$Worker.run(ThreadPoolExecutor.java:614)
	at java.base/java.lang.Thread.run(Thread.java:1474)
Failed to parse fabric.mod.json: /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.3/build/preprocessed/main/resources/fabric.mod.json
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.1
Fabric Loom: 1.19.7
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.5
Fabric Loom: 1.19.7
Failed to parse fabric.mod.json: /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.5/build/preprocessed/main/resources/fabric.mod.json
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.8
Fabric Loom: 1.19.7
Failed to parse fabric.mod.json: /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.8/build/preprocessed/main/resources/fabric.mod.json
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.10
Fabric Loom: 1.19.7
Failed to parse fabric.mod.json: /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/resources/fabric.mod.json
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :1.21.11
Fabric Loom: 1.19.7
[T] 1.21.11: mappings ← loom 原生 Dependency loom:mappings:layered+hash.2198（由 loom 本地 maven 生成，不走远程）
Failed to parse fabric.mod.json: /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.11/build/preprocessed/main/resources/fabric.mod.json
Not publishing sources jar as it was not created by the java plugin. Use java.withSourcesJar() to fix.

> Configure project :26.1
Fabric Loom: 1.19.7
[T] 26.1: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.1: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.1: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
Failed to parse fabric.mod.json: /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/26.1/build/preprocessed/main/resources/fabric.mod.json

> Configure project :26.2
Fabric Loom: 1.19.7
[T] 26.2: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.2: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.2: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
Failed to parse fabric.mod.json: /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/26.2/build/preprocessed/main/resources/fabric.mod.json

> Configure project :26.3
Fabric Loom: 1.19.7
[T] 26.3: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.3: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）
[T] 26.3: mod 依赖 无 [modImplementation, modCompileOnly] 配置，回落 implementation（[annotationProcessor, annotations, api, apiElements, archives, cfrDecompilerClasspath, compileClasspath, compileOnly, compileOnlyApi, default, implementation, include, includeInternal, loaderLibraries, localRuntime, loomDevelopmentDependencies, loomExportedClasspath, mainSourceElements, mappingsConstants, minecraft, minecraftClientLibraries, minecraftClientRuntimeLibraries, minecraftLibraries, minecraftNatives, minecraftRuntimeLibraries, minecraftServerLibraries, minecraftServerRuntimeLibraries, minecraftTestClientRuntimeLibraries, modCompileClasspath, modCompileClasspathMapped, preprocess-incoming-compileClasspath, preprocess-incoming-compileClasspath-resolver, preprocess-incoming-mojangMappings, preprocess-incoming-mojangMappings-resolver, preprocess-incoming-testCompileClasspath, preprocess-incoming-testCompileClasspath-resolver, preprocess-mojangMappings, preprocess-outgoing-compileClasspath, preprocess-outgoing-testCompileClasspath, preprocess-remap, preprocess-remap-resolver, productionRuntimeMods, runtimeClasspath, runtimeElements, runtimeOnly, shadow, shadowR8, shadowRuntimeElements, testAnnotationProcessor, testCompileClasspath, testCompileOnly, testImplementation, testResultsElementsForTest, testRuntimeClasspath, testRuntimeOnly, vineflowerDecompilerClasspath]）

> Task :1.21.4:processResources UP-TO-DATE
> Task :1.21.5:preprocessResources UP-TO-DATE
> Task :26.1:generateIdentityMappingsFromDestinationMinecraftJars UP-TO-DATE
> Task :1.21.5:processResources UP-TO-DATE
> Task :26.1:mergeSourceNamedAndMojangMappings UP-TO-DATE
> Task :universal:compileJava UP-TO-DATE
> Task :1.21.8:preprocessResources UP-TO-DATE
> Task :1.21.8:processResources UP-TO-DATE
> Task :universal:processResources UP-TO-DATE
> Task :1.21.10:preprocessResources UP-TO-DATE
> Task :universal:classes UP-TO-DATE
> Task :1.21.10:processResources UP-TO-DATE
> Task :universal:jar UP-TO-DATE
> Task :1.21.11:preprocessResources UP-TO-DATE
> Task :1.21.11:processResources UP-TO-DATE
> Task :1.21.4:compileJava UP-TO-DATE
> Task :1.21.4:classes UP-TO-DATE
> Task :1.21.4:shadowJar UP-TO-DATE
> Task :1.21.5:preprocessCode UP-TO-DATE
> Task :1.21.5:compileJava UP-TO-DATE
> Task :1.21.5:classes UP-TO-DATE
> Task :1.21.5:shadowJar UP-TO-DATE
> Task :1.21.8:preprocessCode UP-TO-DATE
> Task :1.21.8:compileJava UP-TO-DATE
> Task :1.21.8:classes UP-TO-DATE
> Task :1.21.8:shadowJar UP-TO-DATE
> Task :1.21.10:preprocessCode UP-TO-DATE

> Task :1.21.10:compileJava
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/trackers/BlockScanner.java:311: error: cannot find symbol
        World world = mod.getPlayer().getWorld();
                                     ^
  symbol:   method getWorld()
  location: class ClientPlayerEntity
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:19: warning: Unsafe is internal proprietary API and may be removed in a future release
            Field theUnsafe = Unsafe.class.getDeclaredField("theUnsafe");
                              ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:21: warning: Unsafe is internal proprietary API and may be removed in a future release
            unsafe = (Unsafe) theUnsafe.get(null);
                      ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/entity/EntityVer.java:39: error: cannot find symbol
        return entity.getPos();
                     ^
  symbol:   method getPos()
  location: variable entity of type Entity
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/util/helpers/InputHelper.java:9: error: incompatible types: long cannot be converted to Window
        return InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow().getHandle(), code);
                                                                                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/util/helpers/LookHelper.java:279: error: cannot find symbol
        World world = entity.getWorld();
                            ^
  symbol:   method getWorld()
  location: variable entity of type Entity
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/mixins/BlockModifiedByPlayerMixin.java:31: error: cannot find symbol
        if (player.getWorld() == world) {
                  ^
  symbol:   method getWorld()
  location: variable player of type PlayerEntity
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/mixins/ChatReadMixin.java:23: error: cannot find symbol
        ChatMessageEvent evt = new ChatMessageEvent(message.getContent().getString(), sender.getName(), MessageTypeVer.getMessageType(params));
                                                                                            ^
  symbol:   method getName()
  location: variable sender of type GameProfile
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/tasks/movement/EscapeFromLavaTask.java:199: error: cannot find symbol
        return mod.getPlayer().getWorld()
                              ^
  symbol:   method getWorld()
  location: class ClientPlayerEntity
Note: Some input files use or override a deprecated API.
Note: Recompile with -Xlint:deprecation for details.
Note: Some input files use unchecked or unsafe operations.
Note: Recompile with -Xlint:unchecked for details.
Note: Some messages have been simplified; recompile with -Xdiags:verbose to get full output
7 errors
8 warnings

> Task :1.21.10:compileJava FAILED
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run_2-1797286550052.json

[Incubating] Problems report is available at: file:///home/runner/work/altoclef-multiversion/altoclef-multiversion/build/reports/problems/problems-report.html

FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':1.21.10:compileJava' (registered by plugin class 'org.gradle.api.plugins.JavaBasePlugin').
> Compilation failed; see the compiler output below.
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
  import sun.misc.Unsafe;
                 ^
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
      private static final Unsafe unsafe;
                           ^
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:19: warning: Unsafe is internal proprietary API and may be removed in a future release
              Field theUnsafe = Unsafe.class.getDeclaredField("theUnsafe");
                                ^
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:21: warning: Unsafe is internal proprietary API and may be removed in a future release
              unsafe = (Unsafe) theUnsafe.get(null);
                        ^
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/trackers/BlockScanner.java:311: error: cannot find symbol
          World world = mod.getPlayer().getWorld();
                                       ^
    symbol:   method getWorld()
    location: class ClientPlayerEntity
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/entity/EntityVer.java:39: error: cannot find symbol
          return entity.getPos();
                       ^
    symbol:   method getPos()
    location: variable entity of type Entity
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/util/helpers/LookHelper.java:279: error: cannot find symbol
          World world = entity.getWorld();
                              ^
    symbol:   method getWorld()
    location: variable entity of type Entity
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/mixins/BlockModifiedByPlayerMixin.java:31: error: cannot find symbol
          if (player.getWorld() == world) {
                    ^
    symbol:   method getWorld()
    location: variable player of type PlayerEntity
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/mixins/ChatReadMixin.java:23: error: cannot find symbol
          ChatMessageEvent evt = new ChatMessageEvent(message.getContent().getString(), sender.getName(), MessageTypeVer.getMessageType(params));
                                                                                              ^
    symbol:   method getName()
    location: variable sender of type GameProfile
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/tasks/movement/EscapeFromLavaTask.java:199: error: cannot find symbol
          return mod.getPlayer().getWorld()
                                ^
    symbol:   method getWorld()
    location: class ClientPlayerEntity
  /home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/util/helpers/InputHelper.java:9: error: incompatible types: long cannot be converted to Window
          return InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow().getHandle(), code);
                                                                                           ^
  Note: Some input files use or override a deprecated API.
  Note: Recompile with -Xlint:deprecation for details.
  Note: Some input files use unchecked or unsafe operations.
  Note: Recompile with -Xlint:unchecked for details.
  Note: Some messages have been simplified; recompile with -Xdiags:verbose to get full output
  7 errors
  8 warnings

* Try:
> Check your code and dependencies to fix the compilation error(s)
> Run with --scan to get full insights from a Build Scan (powered by Develocity).

* Exception is:
org.gradle.api.tasks.TaskExecutionException: Execution failed for task ':1.21.10:compileJava' (registered by plugin class 'org.gradle.api.plugins.JavaBasePlugin').
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.lambda$doExecute$1(DefaultTaskNodeExecutor.java:367)
	at org.gradle.internal.Try$Failure.ifSuccessfulOrElse(Try.java:288)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.doExecute(DefaultTaskNodeExecutor.java:365)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeTrackingTaskIdentity(DefaultTaskNodeExecutor.java:332)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeFinalizingProperties(DefaultTaskNodeExecutor.java:318)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeSkippingWithNoActions(DefaultTaskNodeExecutor.java:289)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeSkippingOnlyIf(DefaultTaskNodeExecutor.java:272)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeCatchingFailures(DefaultTaskNodeExecutor.java:228)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeWithFallbackOperationId(DefaultTaskNodeExecutor.java:197)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.executeWithLifecycle(DefaultTaskNodeExecutor.java:171)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.access$000(DefaultTaskNodeExecutor.java:67)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor$1.run(DefaultTaskNodeExecutor.java:136)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.execute(DefaultTaskNodeExecutor.java:133)
	at org.gradle.execution.plan.LocalTaskNode.execute(LocalTaskNode.java:229)
	at org.gradle.execution.DefaultBuildWorkExecutor.lambda$executePlan$0(DefaultBuildWorkExecutor.java:153)
	at org.gradle.execution.plan.DefaultPlanExecutor$ExecutorWorker.lambda$execute$0(DefaultPlanExecutor.java:476)
	at org.gradle.internal.operations.CurrentBuildOperationRef.with(CurrentBuildOperationRef.java:85)
	at org.gradle.execution.plan.DefaultPlanExecutor$ExecutorWorker.execute(DefaultPlanExecutor.java:475)
	at org.gradle.execution.plan.DefaultPlanExecutor$ExecutorWorker.run(DefaultPlanExecutor.java:392)
	at org.gradle.internal.concurrent.ExecutorPolicy$CatchAndRecordFailures.onExecute(ExecutorPolicy.java:65)
	at org.gradle.internal.concurrent.AbstractManagedExecutor$1.run(AbstractManagedExecutor.java:47)
Caused by: org.gradle.api.internal.tasks.compile.CompilationFailedException: Compilation failed; see the compiler output below.
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:8: warning: Unsafe is internal proprietary API and may be removed in a future release
import sun.misc.Unsafe;
               ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/trackers/BlockScanner.java:311: error: cannot find symbol
        World world = mod.getPlayer().getWorld();
                                     ^
  symbol:   method getWorld()
  location: class ClientPlayerEntity
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:15: warning: Unsafe is internal proprietary API and may be removed in a future release
    private static final Unsafe unsafe;
                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:19: warning: Unsafe is internal proprietary API and may be removed in a future release
            Field theUnsafe = Unsafe.class.getDeclaredField("theUnsafe");
                              ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/versionedfields/VersionedFieldHelper.java:21: warning: Unsafe is internal proprietary API and may be removed in a future release
            unsafe = (Unsafe) theUnsafe.get(null);
                      ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/multiversion/entity/EntityVer.java:39: error: cannot find symbol
        return entity.getPos();
                     ^
  symbol:   method getPos()
  location: variable entity of type Entity
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/util/helpers/InputHelper.java:9: error: incompatible types: long cannot be converted to Window
        return InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow().getHandle(), code);
                                                                                         ^
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/util/helpers/LookHelper.java:279: error: cannot find symbol
        World world = entity.getWorld();
                            ^
  symbol:   method getWorld()
  location: variable entity of type Entity
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/mixins/BlockModifiedByPlayerMixin.java:31: error: cannot find symbol
        if (player.getWorld() == world) {
                  ^
  symbol:   method getWorld()
  location: variable player of type PlayerEntity
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/mixins/ChatReadMixin.java:23: error: cannot find symbol
        ChatMessageEvent evt = new ChatMessageEvent(message.getContent().getString(), sender.getName(), MessageTypeVer.getMessageType(params));
                                                                                            ^
  symbol:   method getName()
  location: variable sender of type GameProfile
/home/runner/work/altoclef-multiversion/altoclef-multiversion/versions/1.21.10/build/preprocessed/main/java/adris/altoclef/tasks/movement/EscapeFromLavaTask.java:199: error: cannot find symbol
        return mod.getPlayer().getWorld()
                              ^
  symbol:   method getWorld()
  location: class ClientPlayerEntity
Note: Some input files use or override a deprecated API.
Note: Recompile with -Xlint:deprecation for details.
Note: Some input files use unchecked or unsafe operations.
Note: Recompile with -Xlint:unchecked for details.
Note: Some messages have been simplified; recompile with -Xdiags:verbose to get full output
7 errors
8 warnings
	at org.gradle.api.internal.tasks.compile.JdkJavaCompiler.execute(JdkJavaCompiler.java:88)
	at org.gradle.api.internal.tasks.compile.JdkJavaCompiler.execute(JdkJavaCompiler.java:49)
	at org.gradle.api.internal.tasks.compile.NormalizingJavaCompiler.delegateAndHandleErrors(NormalizingJavaCompiler.java:98)
	at org.gradle.api.internal.tasks.compile.NormalizingJavaCompiler.execute(NormalizingJavaCompiler.java:52)
	at org.gradle.api.internal.tasks.compile.NormalizingJavaCompiler.execute(NormalizingJavaCompiler.java:38)
	at org.gradle.api.internal.tasks.compile.AnnotationProcessorDiscoveringCompiler.execute(AnnotationProcessorDiscoveringCompiler.java:52)
	at org.gradle.api.internal.tasks.compile.AnnotationProcessorDiscoveringCompiler.execute(AnnotationProcessorDiscoveringCompiler.java:38)
	at org.gradle.api.internal.tasks.compile.ModuleApplicationNameWritingCompiler.execute(ModuleApplicationNameWritingCompiler.java:46)
	at org.gradle.api.internal.tasks.compile.ModuleApplicationNameWritingCompiler.execute(ModuleApplicationNameWritingCompiler.java:36)
	at org.gradle.jvm.toolchain.internal.DefaultToolchainJavaCompiler.execute(DefaultToolchainJavaCompiler.java:57)
	at org.gradle.api.tasks.compile.JavaCompile.lambda$createToolchainCompiler$0(JavaCompile.java:213)
	at org.gradle.api.internal.tasks.compile.CleaningJavaCompiler.execute(CleaningJavaCompiler.java:53)
	at org.gradle.api.internal.tasks.compile.incremental.IncrementalCompilerFactory.lambda$createRebuildAllCompiler$0(IncrementalCompilerFactory.java:55)
	at org.gradle.api.internal.tasks.compile.incremental.SelectiveCompiler.execute(SelectiveCompiler.java:70)
	at org.gradle.api.internal.tasks.compile.incremental.SelectiveCompiler.execute(SelectiveCompiler.java:44)
	at org.gradle.api.internal.tasks.compile.incremental.IncrementalResultStoringCompiler.execute(IncrementalResultStoringCompiler.java:66)
	at org.gradle.api.internal.tasks.compile.incremental.IncrementalResultStoringCompiler.execute(IncrementalResultStoringCompiler.java:52)
	at org.gradle.api.internal.tasks.compile.CompileJavaBuildOperationReportingCompiler$CompileOperation.call(CompileJavaBuildOperationReportingCompiler.java:78)
	at org.gradle.api.internal.tasks.compile.CompileJavaBuildOperationReportingCompiler$CompileOperation.call(CompileJavaBuildOperationReportingCompiler.java:52)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:210)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:205)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:54)
	at org.gradle.api.internal.tasks.compile.CompileJavaBuildOperationReportingCompiler.execute(CompileJavaBuildOperationReportingCompiler.java:49)
	at org.gradle.api.tasks.compile.JavaCompile.performCompilation(JavaCompile.java:231)
	at org.gradle.api.tasks.compile.JavaCompile.performIncrementalCompilation(JavaCompile.java:172)
	at org.gradle.api.tasks.compile.JavaCompile.compile(JavaCompile.java:157)
	at org.gradle.internal.reflect.JavaMethod.invoke(JavaMethod.java:125)
	at org.gradle.api.internal.project.taskfactory.IncrementalTaskAction.doExecute(IncrementalTaskAction.java:45)
	at org.gradle.api.internal.project.taskfactory.StandardTaskAction.execute(StandardTaskAction.java:51)
	at org.gradle.api.internal.project.taskfactory.IncrementalTaskAction.execute(IncrementalTaskAction.java:26)
	at org.gradle.api.internal.project.taskfactory.StandardTaskAction.execute(StandardTaskAction.java:29)
	at org.gradle.api.internal.tasks.execution.TaskExecution$3.run(TaskExecution.java:268)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:30)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:27)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:48)
	at org.gradle.api.internal.tasks.execution.TaskExecution.executeAction(TaskExecution.java:253)
	at org.gradle.api.internal.tasks.execution.TaskExecution.executeActions(TaskExecution.java:236)
	at org.gradle.api.internal.tasks.execution.TaskExecution.executeWithPreviousOutputFiles(TaskExecution.java:219)
	at org.gradle.api.internal.tasks.execution.TaskExecution.execute(TaskExecution.java:185)
	at org.gradle.internal.execution.steps.ExecuteStep.executeInternal(ExecuteStep.java:167)
	at org.gradle.internal.execution.steps.ExecuteStep.access$000(ExecuteStep.java:47)
	at org.gradle.internal.execution.steps.ExecuteStep$1.call(ExecuteStep.java:137)
	at org.gradle.internal.execution.steps.ExecuteStep$1.call(ExecuteStep.java:134)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:210)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:205)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:54)
	at org.gradle.internal.execution.steps.ExecuteStep.execute(ExecuteStep.java:134)
	at org.gradle.internal.execution.steps.ExecuteStep$Mutable.execute(ExecuteStep.java:80)
	at org.gradle.internal.execution.steps.CancelExecutionStep.execute(CancelExecutionStep.java:42)
	at org.gradle.internal.execution.steps.TimeoutStep.executeWithoutTimeout(TimeoutStep.java:75)
	at org.gradle.internal.execution.steps.TimeoutStep.execute(TimeoutStep.java:55)
	at org.gradle.internal.execution.steps.PreCreateOutputParentsStep.execute(PreCreateOutputParentsStep.java:51)
	at org.gradle.internal.execution.steps.PreCreateOutputParentsStep.execute(PreCreateOutputParentsStep.java:29)
	at org.gradle.internal.execution.steps.RemovePreviousOutputsStep.executeMutable(RemovePreviousOutputsStep.java:67)
	at org.gradle.internal.execution.steps.RemovePreviousOutputsStep.executeMutable(RemovePreviousOutputsStep.java:39)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.BroadcastChangingOutputsStep.execute(BroadcastChangingOutputsStep.java:42)
	at org.gradle.internal.execution.steps.BroadcastChangingOutputsStep.execute(BroadcastChangingOutputsStep.java:24)
	at org.gradle.internal.execution.steps.CaptureOutputsAfterExecutionStep.execute(CaptureOutputsAfterExecutionStep.java:69)
	at org.gradle.internal.execution.steps.CaptureOutputsAfterExecutionStep.execute(CaptureOutputsAfterExecutionStep.java:46)
	at org.gradle.internal.execution.steps.ResolveInputChangesStep.executeMutable(ResolveInputChangesStep.java:39)
	at org.gradle.internal.execution.steps.ResolveInputChangesStep.executeMutable(ResolveInputChangesStep.java:28)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.BuildCacheStep.executeWithoutCache(BuildCacheStep.java:189)
	at org.gradle.internal.execution.steps.BuildCacheStep.executeAndStoreInCache(BuildCacheStep.java:145)
	at org.gradle.internal.execution.steps.BuildCacheStep.lambda$executeWithCache$3(BuildCacheStep.java:104)
	at org.gradle.internal.execution.steps.BuildCacheStep.lambda$executeWithCache$1(BuildCacheStep.java:104)
	at org.gradle.internal.Try$Success.map(Try.java:170)
	at org.gradle.internal.execution.steps.BuildCacheStep.executeWithCache(BuildCacheStep.java:88)
	at org.gradle.internal.execution.steps.BuildCacheStep.lambda$execute$0(BuildCacheStep.java:75)
	at org.gradle.internal.Either$Left.fold(Either.java:116)
	at org.gradle.internal.execution.caching.CachingState.fold(CachingState.java:62)
	at org.gradle.internal.execution.steps.BuildCacheStep.execute(BuildCacheStep.java:74)
	at org.gradle.internal.execution.steps.BuildCacheStep.execute(BuildCacheStep.java:49)
	at org.gradle.internal.execution.steps.StoreExecutionStateStep.executeMutable(StoreExecutionStateStep.java:46)
	at org.gradle.internal.execution.steps.StoreExecutionStateStep.executeMutable(StoreExecutionStateStep.java:35)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.executeBecause(SkipUpToDateStep.java:75)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.lambda$execute$2(SkipUpToDateStep.java:53)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.execute(SkipUpToDateStep.java:53)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.execute(SkipUpToDateStep.java:35)
	at org.gradle.internal.execution.steps.legacy.MarkSnapshottingInputsFinishedStep.execute(MarkSnapshottingInputsFinishedStep.java:37)
	at org.gradle.internal.execution.steps.legacy.MarkSnapshottingInputsFinishedStep.execute(MarkSnapshottingInputsFinishedStep.java:27)
	at org.gradle.internal.execution.steps.ResolveMutableCachingStateStep.executeDelegate(ResolveMutableCachingStateStep.java:70)
	at org.gradle.internal.execution.steps.ResolveMutableCachingStateStep.executeDelegate(ResolveMutableCachingStateStep.java:32)
	at org.gradle.internal.execution.steps.AbstractResolveCachingStateStep.execute(AbstractResolveCachingStateStep.java:69)
	at org.gradle.internal.execution.steps.AbstractResolveCachingStateStep.execute(AbstractResolveCachingStateStep.java:37)
	at org.gradle.internal.execution.steps.ResolveChangesStep.executeMutable(ResolveChangesStep.java:63)
	at org.gradle.internal.execution.steps.ResolveChangesStep.executeMutable(ResolveChangesStep.java:34)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.ValidateStep$Mutable.executeDelegate(ValidateStep.java:79)
	at org.gradle.internal.execution.steps.ValidateStep$Mutable.executeDelegate(ValidateStep.java:65)
	at org.gradle.internal.execution.steps.ValidateStep.execute(ValidateStep.java:105)
	at org.gradle.internal.execution.steps.ValidateStep$Mutable.execute(ValidateStep.java:65)
	at org.gradle.internal.execution.steps.CaptureMutableStateBeforeExecutionStep.executeMutable(CaptureMutableStateBeforeExecutionStep.java:86)
	at org.gradle.internal.execution.steps.CaptureMutableStateBeforeExecutionStep.execute(CaptureMutableStateBeforeExecutionStep.java:65)
	at org.gradle.internal.execution.steps.CaptureMutableStateBeforeExecutionStep.execute(CaptureMutableStateBeforeExecutionStep.java:45)
	at org.gradle.internal.execution.steps.SkipEmptyMutableWorkStep.executeWithNonEmptySources(SkipEmptyMutableWorkStep.java:210)
	at org.gradle.internal.execution.steps.SkipEmptyMutableWorkStep.executeMutable(SkipEmptyMutableWorkStep.java:90)
	at org.gradle.internal.execution.steps.SkipEmptyMutableWorkStep.executeMutable(SkipEmptyMutableWorkStep.java:53)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.legacy.MarkSnapshottingInputsStartedStep.execute(MarkSnapshottingInputsStartedStep.java:38)
	at org.gradle.internal.execution.steps.LoadPreviousExecutionStateStep.executeMutable(LoadPreviousExecutionStateStep.java:36)
	at org.gradle.internal.execution.steps.LoadPreviousExecutionStateStep.executeMutable(LoadPreviousExecutionStateStep.java:23)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.HandleStaleOutputsStep.executeMutable(HandleStaleOutputsStep.java:77)
	at org.gradle.internal.execution.steps.HandleStaleOutputsStep.executeMutable(HandleStaleOutputsStep.java:43)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.lambda$executeMutable$0(AssignMutableWorkspaceStep.java:34)
	at org.gradle.api.internal.tasks.execution.TaskExecution$4.withWorkspace(TaskExecution.java:314)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.executeMutable(AssignMutableWorkspaceStep.java:30)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.executeMutable(AssignMutableWorkspaceStep.java:21)
	at org.gradle.internal.execution.steps.MutableStep.execute(MutableStep.java:26)
	at org.gradle.internal.execution.steps.ChoosePipelineStep.execute(ChoosePipelineStep.java:40)
	at org.gradle.internal.execution.steps.ChoosePipelineStep.execute(ChoosePipelineStep.java:23)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.lambda$execute$2(ExecuteWorkBuildOperationFiringStep.java:67)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.execute(ExecuteWorkBuildOperationFiringStep.java:67)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.execute(ExecuteWorkBuildOperationFiringStep.java:39)
	at org.gradle.internal.execution.steps.IdentityCacheStep.execute(IdentityCacheStep.java:46)
	at org.gradle.internal.execution.steps.IdentityCacheStep.execute(IdentityCacheStep.java:34)
	at org.gradle.internal.execution.steps.IdentifyStep.execute(IdentifyStep.java:56)
	at org.gradle.internal.execution.steps.IdentifyStep.execute(IdentifyStep.java:38)
	at org.gradle.internal.execution.impl.DefaultExecutionEngine$1.execute(DefaultExecutionEngine.java:68)
	at org.gradle.api.internal.tasks.execution.DefaultTaskNodeExecutor.doExecute(DefaultTaskNodeExecutor.java:364)
	... 25 more


BUILD FAILED in 14s
30 actionable tasks: 1 executed, 29 up-to-date
compile-26.1_FAILED (rc=1)

## 10. cabaletta 26.3 :fabric:tasks --all (remapJar 判死) [RUNNER]
--- source: staging-26.3/fabric-tasks.txt（build-baritone.sh 实跑产出）
jar - Assembles a jar archive containing the classes of the 'main' feature.
shadowJar - Create a combined JAR of project and runtime dependencies
remapJar - Remaps task ':fabric:jar''s output jar
createDist
proguard

## 11. loom plugin markers on maven.fabricmc.net [RUNNER]
--- net.fabricmc.fabric-loom
      <version>1.20.0-alpha.18</version>
      <version>1.20.0-alpha.19</version>
      <version>1.19.4</version>
      <version>1.20.0-alpha.21</version>
      <version>1.20.0-alpha.22</version>
      <version>1.20.0-alpha.23</version>
      <version>1.20.0-alpha.24</version>
      <version>1.20.0-alpha.25</version>
      <version>1.20.0-alpha.27</version>
      <version>1.20.0-alpha.28</version>
      <version>1.20.0-alpha.29</version>
      <version>1.20.0-alpha.30</version>
      <version>1.20.0-alpha.31</version>
      <version>1.20.0-alpha.32</version>
      <version>1.19.5</version>
      <version>1.19.6</version>
      <version>1.19.7</version>
      <version>1.20.0-alpha.33</version>
      <version>1.20.0-alpha.34</version>
      <version>1.20.0-alpha.35</version>
      <version>1.20.0-alpha.36</version>
      <version>1.20.0-alpha.37</version>
      <version>1.20.0-alpha.39</version>
      <version>1.20.1</version>
      <version>1.20-SNAPSHOT</version>
      <version>1.20.2</version>
    </versions>
    <lastUpdated>20261212114115</lastUpdated>
  </versioning>
</metadata>
--- raw dir net.fabricmc.fabric-loom
<a href="1.9.0-alpha.12/">1.9.0-alpha.12/</a>                                    29-Nov-2024 17:13       -
<a href="1.9.0-alpha.13/">1.9.0-alpha.13/</a>                                    30-Nov-2024 12:25       -
<a href="1.9.0-alpha.2/">1.9.0-alpha.2/</a>                                     14-Nov-2024 21:59       -
<a href="1.9.0-alpha.3/">1.9.0-alpha.3/</a>                                     15-Nov-2024 10:28       -
<a href="1.9.0-alpha.4/">1.9.0-alpha.4/</a>                                     22-Nov-2024 10:28       -
<a href="1.9.0-alpha.5/">1.9.0-alpha.5/</a>                                     26-Nov-2024 10:01       -
<a href="1.9.0-alpha.6/">1.9.0-alpha.6/</a>                                     28-Nov-2024 10:42       -
<a href="1.9.0-alpha.7/">1.9.0-alpha.7/</a>                                     28-Nov-2024 10:44       -
<a href="1.9.0-alpha.8/">1.9.0-alpha.8/</a>                                     28-Nov-2024 15:03       -
<a href="1.9.0-alpha.9/">1.9.0-alpha.9/</a>                                     28-Nov-2024 20:21       -
<a href="1.9.1/">1.9.1/</a>                                             30-Nov-2024 15:21       -
<a href="1.9.2/">1.9.2/</a>                                             02-Dec-2024 18:05       -
<a href="net.fabricmc.fabric-loom.gradle.plugin/">net.fabricmc.fabric-loom.gradle.plugin/</a>            12-Dec-2026 11:40       -
<a href="maven-metadata.xml">maven-metadata.xml</a>                                 12-Dec-2026 11:41     32K
<a href="maven-metadata.xml.md5">maven-metadata.xml.md5</a>                             12-Dec-2026 11:41      32
<a href="maven-metadata.xml.sha1">maven-metadata.xml.sha1</a>                            12-Dec-2026 11:41      40
<a href="maven-metadata.xml.sha256">maven-metadata.xml.sha256</a>                          12-Dec-2026 11:41      64
<a href="maven-metadata.xml.sha512">maven-metadata.xml.sha512</a>                          12-Dec-2026 11:41     128
</pre><hr></body>
</html>
--- net.fabricmc.fabric-loom-remap
      <version>1.20.0-alpha.18</version>
      <version>1.20.0-alpha.19</version>
      <version>1.19.4</version>
      <version>1.20.0-alpha.21</version>
      <version>1.20.0-alpha.22</version>
      <version>1.20.0-alpha.23</version>
      <version>1.20.0-alpha.24</version>
      <version>1.20.0-alpha.25</version>
      <version>1.20.0-alpha.27</version>
      <version>1.20.0-alpha.28</version>
      <version>1.20.0-alpha.29</version>
      <version>1.20.0-alpha.30</version>
      <version>1.20.0-alpha.31</version>
      <version>1.20.0-alpha.32</version>
      <version>1.19.5</version>
      <version>1.19.6</version>
      <version>1.19.7</version>
      <version>1.20.0-alpha.33</version>
      <version>1.20.0-alpha.34</version>
      <version>1.20.0-alpha.35</version>
      <version>1.20.0-alpha.36</version>
      <version>1.20.0-alpha.37</version>
      <version>1.20.0-alpha.39</version>
      <version>1.20.1</version>
      <version>1.20-SNAPSHOT</version>
      <version>1.20.2</version>
    </versions>
    <lastUpdated>20261212114058</lastUpdated>
  </versioning>
</metadata>
--- raw dir net.fabricmc.fabric-loom-remap
<html>
<head><title>Index of /net/fabricmc/fabric-loom-remap/</title></head>
<body>
<h1>Index of /net/fabricmc/fabric-loom-remap/</h1><hr><pre><a href="../">../</a>
<a href="net.fabricmc.fabric-loom-remap.gradle.plugin/">net.fabricmc.fabric-loom-remap.gradle.plugin/</a>      12-Dec-2026 11:40       -
</pre><hr></body>
</html>
--- net.fabricmc.fabric-loom-no-remap
<?xml version="1.0" encoding="UTF-8"?>
<metadata>
  <groupId>net.fabricmc.fabric-loom-no-remap</groupId>
  <artifactId>net.fabricmc.fabric-loom-no-remap.gradle.plugin</artifactId>
  <versioning>
    <latest>1.14.0-alpha.31</latest>
    <release>1.14.0-alpha.31</release>
    <versions>
      <version>1.14.0-alpha.18</version>
      <version>1.14.0-alpha.19</version>
      <version>1.14.0-alpha.20</version>
      <version>1.14.0-alpha.21</version>
      <version>1.14.0-alpha.22</version>
      <version>1.14.0-alpha.23</version>
      <version>1.14.0-alpha.24</version>
      <version>1.14.0-alpha.25</version>
      <version>1.14.0-alpha.26</version>
      <version>1.14.0-alpha.27</version>
      <version>1.14.0-alpha.28</version>
      <version>1.14.0-alpha.29</version>
      <version>1.14.0-alpha.30</version>
      <version>1.14.0-alpha.31</version>
    </versions>
    <lastUpdated>20251201224347</lastUpdated>
  </versioning>
</metadata>
--- raw dir net.fabricmc.fabric-loom-no-remap
<html>
<head><title>Index of /net/fabricmc/fabric-loom-no-remap/</title></head>
<body>
<h1>Index of /net/fabricmc/fabric-loom-no-remap/</h1><hr><pre><a href="../">../</a>
<a href="net.fabricmc.fabric-loom-no-remap.gradle.plugin/">net.fabricmc.fabric-loom-no-remap.gradle.plugin/</a>   01-Dec-2025 22:43       -
</pre><hr></body>
</html>
--- net.fabricmc.loom-companion
curl: (22) The requested URL returned error: 404
--- raw dir net.fabricmc.loom-companion
curl: (22) The requested URL returned error: 404

## 12. FabricMC/fabric-loom tags [RUNNER]
['v1.20.2', 'v1.20.1', 'v1.20.0-alpha.39', 'v1.20.0-alpha.37', 'v1.20.0-alpha.36', 'v1.20.0-alpha.35', 'v1.20.0-alpha.34', 'v1.20.0-alpha.33', 'v1.20.0-alpha.32', 'v1.20.0-alpha.31', 'v1.20.0-alpha.30', 'v1.20.0-alpha.29', 'v1.20.0-alpha.28', 'v1.20.0-alpha.27', 'v1.20.0-alpha.25', 'v1.20.0-alpha.24', 'v1.20.0-alpha.23', 'v1.20.0-alpha.22', 'v1.20.0-alpha.21', 'v1.20.0-alpha.19', 'v1.20.0-alpha.18', 'v1.20.0-alpha.17', 'v1.20.0-alpha.16', 'v1.20.0-alpha.15', 'v1.20.0-alpha.14', 'v1.20.0-alpha.13', 'v1.20.0-alpha.12', 'v1.20.0-alpha.11', 'v1.20.0-alpha.10', 'v1.20.0-alpha.9', 'v1.20.0-alpha.8', 'v1.20.0-alpha.7', 'v1.20.0-alpha.6', 'v1.20.0-alpha.5', 'v1.20.0-alpha.4', 'v1.20.0-alpha.2', 'v1.20.0-alpha.1', 'v1.19.7', 'v1.19.6', 'v1.19.5']

## 13. preprocessor jitpack build log [RUNNER]
com.github.replaymod.preprocessor:com.replaymod.preprocess.gradle.plugin:dc13fe6d5bd7
com.github.replaymod.preprocessor:com.replaymod.preprocess-root.gradle.plugin:dc13fe6d5bd7
com.github.replaymod.preprocessor:preprocessor:dc13fe6d5bd7

Files: 
com/github/replaymod/preprocessor/com.replaymod.preprocess.gradle.plugin/dc13fe6d5bd7
com/github/replaymod/preprocessor/com.replaymod.preprocess.gradle.plugin/dc13fe6d5bd7/com.replaymod.preprocess.gradle.plugin-dc13fe6d5bd7.pom
com/github/replaymod/preprocessor/com.replaymod.preprocess.gradle.plugin/dc13fe6d5bd7/com.replaymod.preprocess.gradle.plugin-dc13fe6d5bd7.pom.md5
com/github/replaymod/preprocessor/com.replaymod.preprocess.gradle.plugin/dc13fe6d5bd7/com.replaymod.preprocess.gradle.plugin-dc13fe6d5bd7.pom.sha1
com/github/replaymod/preprocessor/com.replaymod.preprocess.gradle.plugin/dc13fe6d5bd7/maven-metadata-local.xml

com/github/replaymod/preprocessor/com.replaymod.preprocess-root.gradle.plugin/dc13fe6d5bd7
com/github/replaymod/preprocessor/com.replaymod.preprocess-root.gradle.plugin/dc13fe6d5bd7/com.replaymod.preprocess-root.gradle.plugin-dc13fe6d5bd7.pom
com/github/replaymod/preprocessor/com.replaymod.preprocess-root.gradle.plugin/dc13fe6d5bd7/com.replaymod.preprocess-root.gradle.plugin-dc13fe6d5bd7.pom.md5
com/github/replaymod/preprocessor/com.replaymod.preprocess-root.gradle.plugin/dc13fe6d5bd7/com.replaymod.preprocess-root.gradle.plugin-dc13fe6d5bd7.pom.sha1
com/github/replaymod/preprocessor/com.replaymod.preprocess-root.gradle.plugin/dc13fe6d5bd7/maven-metadata-local.xml

com/github/replaymod/preprocessor/preprocessor/dc13fe6d5bd7
com/github/replaymod/preprocessor/preprocessor/dc13fe6d5bd7/maven-metadata-local.xml
com/github/replaymod/preprocessor/preprocessor/dc13fe6d5bd7/preprocessor-dc13fe6d5bd7.jar
com/github/replaymod/preprocessor/preprocessor/dc13fe6d5bd7/preprocessor-dc13fe6d5bd7.module
com/github/replaymod/preprocessor/preprocessor/dc13fe6d5bd7/preprocessor-dc13fe6d5bd7.pom
com/github/replaymod/preprocessor/preprocessor/dc13fe6d5bd7/preprocessor-dc13fe6d5bd7.pom.md5
com/github/replaymod/preprocessor/preprocessor/dc13fe6d5bd7/preprocessor-dc13fe6d5bd7.pom.sha1


## 14. jitpack preprocessor coordinates (HTTP + pom head) [RUNNER]
--- 200 https://jitpack.io/com/github/replaymod/preprocessor/preprocessor/dc13fe6d5bd7/preprocessor-dc13fe6d5bd7.pom
<?xml version="1.0" encoding="UTF-8"?>
<project xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd" xmlns="http://maven.apache.org/POM/4.0.0"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">
  <!-- do_not_remove: published-with-gradle-metadata -->
<modelVersion>4.0.0</modelVersion>
  <groupId>com.github.replaymod.preprocessor</groupId>
  <ar
--- 200 https://jitpack.io/com/github/replaymod/preprocessor/preprocessor/dc13fe6d5bd7/preprocessor-dc13fe6d5bd7.jar
PK     A            	   META-INF/ PK     A ��         META-INF/MANIFEST.MF�M��LK-.�K-*��ϳR0�3���� PK     A K˓LX   q   8   META-INF/com.github.replaymod_preprocessor.kotlin_modulec```f```�b0�
�O���+J-�I���O�K/JL�I�+ ��'���&d楇�d�{�	��rJ�3�b����l�%- PK     A               com/ PK     A               com/replaymod/ PK     A            
--- 200 https://jitpack.io/com/github/replaymod/preprocessor/com.replaymod.preprocess.gradle.plugin/dc13fe6d5bd7/com.replaymod.preprocess.gradle.plugin-dc13fe6d5bd7.pom
<?xml version="1.0" encoding="UTF-8"?>
<project xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd" xmlns="http://maven.apache.org/POM/4.0.0"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.github.replaymod.preprocessor</groupId>
  <artifactId>com.replaymod.preprocess.gradle.plugin</artifa
--- 200 https://jitpack.io/com/github/replaymod/preprocessor/dc13fe6d5bd7/preprocessor-dc13fe6d5bd7.pom
<?xml version="1.0" encoding="UTF-8"?>
<project xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd" xmlns="http://maven.apache.org/POM/4.0.0"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.github.replaymod</groupId>
  <artifactId>preprocessor</artifactId>
  <version>dc13fe6d5bd7</version>
--- 200 https://jitpack.io/com/github/replaymod/preprocessor/preprocessor/dc13fe6d5bd7/maven-metadata-local.xml
<?xml version="1.0" encoding="UTF-8"?>
<metadata modelVersion="1.1.0">
  <groupId>com.github.replaymod</groupId>
  <artifactId>preprocessor</artifactId>
  <versioning>
    <lastUpdated>20261211215039</lastUpdated>
    <snapshot>
      <localCopy>true</localCopy>
    </snapshot>
    <snapshotVersions>
      <snapshotVersion>
        <extension>jar</extension>
        <value>SNAPSHOT</value>
       
--- jar plugin descriptors
        0  1980-02-01 00:00   META-INF/
       25  1980-02-01 00:00   META-INF/MANIFEST.MF
      113  1980-02-01 00:00   META-INF/com.github.replaymod_preprocessor.kotlin_module
        0  1980-02-01 00:00   META-INF/gradle-plugins/
       74  1980-02-01 00:00   META-INF/gradle-plugins/com.replaymod.preprocess-root.properties
       70  1980-02-01 00:00   META-INF/gradle-plugins/com.replaymod.preprocess.properties

## 15. gradle --info plugin resolution (excerpt) [RUNNER]
Now considering [/home/runner/work/altoclef-multiversion/altoclef-multiversion/preprocessor, /home/runner/work/altoclef-multiversion/altoclef-multiversion] as hierarchies to watch
Now considering [/home/runner/work/altoclef-multiversion/altoclef-multiversion/remap, /home/runner/work/altoclef-multiversion/altoclef-multiversion/preprocessor, /home/runner/work/altoclef-multiversion/altoclef-multiversion] as hierarchies to watch
> Configure project :preprocessor
Evaluating project ':preprocessor' using build file '/home/runner/work/altoclef-multiversion/altoclef-multiversion/preprocessor/build.gradle.kts'.
file or directory '/home/runner/work/altoclef-multiversion/altoclef-multiversion/preprocessor/src/main/java', not found
Resolve mutations for :preprocessor:checkKotlinGradlePluginConfigurationErrors (Thread[#64,Execution worker,5,main]) started.
:preprocessor:checkKotlinGradlePluginConfigurationErrors (Thread[#64,Execution worker,5,main]) started.
> Task :preprocessor:checkKotlinGradlePluginConfigurationErrors SKIPPED
Skipping task ':preprocessor:checkKotlinGradlePluginConfigurationErrors' as task onlyIf 'errorDiagnostics are present' is false.
Skipping task ':remap:checkKotlinGradlePluginConfigurationErrors' as task onlyIf 'errorDiagnostics are present' is false.
> Task :preprocessor:pluginDescriptors UP-TO-DATE
Caching disabled for task ':preprocessor:pluginDescriptors' because:
Skipping task ':preprocessor:pluginDescriptors' as it is up-to-date.
> Task :preprocessor:processResources UP-TO-DATE
Caching disabled for task ':preprocessor:processResources' because:
Skipping task ':preprocessor:processResources' as it is up-to-date.
Skipping task ':remap:compileKotlin' as it is up-to-date.
Skipping task ':remap:compileJava' as it has no source files and no previous output files.
Skipping task ':remap:processResources' as it has no source files and no previous output files.
Skipping task ':remap:classes' as it has no actions.
Skipping task ':remap:jar' as it is up-to-date.
Resolve mutations for :preprocessor:compileKotlin (Thread[#65,Execution worker Thread 2,5,main]) started.
:preprocessor:compileKotlin (Thread[#64,Execution worker,5,main]) started.
> Task :preprocessor:compileKotlin UP-TO-DATE
Build cache key for task ':preprocessor:compileKotlin' is 828347d2ccd132008aafe30603ad652f
Skipping task ':preprocessor:compileKotlin' as it is up-to-date.
Resolve mutations for :preprocessor:compileJava (Thread[#64,Execution worker,5,main]) started.
:preprocessor:compileJava (Thread[#65,Execution worker Thread 2,5,main]) started.
> Task :preprocessor:compileJava NO-SOURCE
Skipping task ':preprocessor:compileJava' as it has no source files and no previous output files.
Resolve mutations for :preprocessor:compileGroovy (Thread[#65,Execution worker Thread 2,5,main]) started.
:preprocessor:compileGroovy (Thread[#65,Execution worker Thread 2,5,main]) started.
> Task :preprocessor:compileGroovy NO-SOURCE
Skipping task ':preprocessor:compileGroovy' as it has no source files and no previous output files.
Resolve mutations for :preprocessor:classes (Thread[#65,Execution worker Thread 2,5,main]) started.
:preprocessor:classes (Thread[#65,Execution worker Thread 2,5,main]) started.
> Task :preprocessor:classes UP-TO-DATE
Skipping task ':preprocessor:classes' as it has no actions.
Resolve mutations for :preprocessor:jar (Thread[#64,Execution worker,5,main]) started.
:preprocessor:jar (Thread[#64,Execution worker,5,main]) started.
> Task :preprocessor:jar UP-TO-DATE
Caching disabled for task ':preprocessor:jar' because:
Skipping task ':preprocessor:jar' as it is up-to-date.
Resolved plugin [id: 'com.replaymod.preprocess', version: 'dc13fe6d5bd7', artifact: 'com.github.replaymod:preprocessor:dc13fe6d5bd7']
Tasks to be executed: [task ':preprocessor:checkKotlinGradlePluginConfigurationErrors', task ':preprocessor:compileKotlin', task ':preprocessor:compileJava', task ':preprocessor:compileGroovy', task ':preprocessor:pluginDescriptors', task ':preprocessor:processResources', task ':preprocessor:classes', task ':preprocessor:jar']
Resolve mutations for :preprocessor:pluginDescriptors (Thread[#62,included builds,5,main]) started.
:preprocessor:pluginDescriptors (Thread[#62,included builds,5,main]) started.
Resolve mutations for :preprocessor:processResources (Thread[#62,included builds,5,main]) started.
:preprocessor:processResources (Thread[#62,included builds,5,main]) started.
Skipping Develocity integration for Shadow plugin.
Skipping Develocity integration for Shadow plugin.
Skipping Develocity integration for Shadow plugin.
Skipping Develocity integration for Shadow plugin.
Skipping Develocity integration for Shadow plugin.
Skipping Develocity integration for Shadow plugin.
Skipping Develocity integration for Shadow plugin.
Skipping Develocity integration for Shadow plugin.
Resource missing. [HTTP GET: https://MiranCZ.github.io/maven/dev/babbaj/nether-pathfinder/1.5/nether-pathfinder-1.5.pom]
Skipping Develocity integration for Shadow plugin.
Skipping Develocity integration for Shadow plugin.

## 16. 结论摘要 (结构化, 由 python 从 diag/*.log 真实解析) [RUNNER/SCRIPT]
```json
{
  "run_id": "49404698395",
  "legend": "[RUNNER]=真实输出解析; [SCRIPT]=本地文件/日志判定; null=未产出日志，不得视为通过",
  "gradle_result_counts": {
    "BUILD SUCCESSFUL": 3,
    "BUILD FAILED": 5,
    "note": "统计范围为 diag/*.log；0/0 表示日志缺失，非‘全绿’"
  },
  "what_went_wrong_first_line": {
    "config_projects_all": null,
    "compile_1.21.4_legacy": null,
    "compile_26.3_modern": "Execution failed for task ':1.21.10:compileJava' (registered by plugin class 'org.gradle.api.plugins.JavaBasePlugin').",
    "compile_1.21.11_legacy": "Execution failed for task ':1.21.10:compileJava' (registered by plugin class 'org.gradle.api.plugins.JavaBasePlugin').",
    "compile_1.21.1_legacy": "Execution failed for task ':1.21.1:compileJava' (registered by plugin class 'org.gradle.api.plugins.JavaBasePlugin').",
    "compile_26.1_modern": "Execution failed for task ':1.21.10:compileJava' (registered by plugin class 'org.gradle.api.plugins.JavaBasePlugin')."
  },
  "self_build": {
    "1.21.4": {
      "leg_rc": "0",
      "jar_in_local_maven": "baritone-unoptimized-fabric-1.21.4.jar",
      "verdict": "PASS"
    },
    "26.1": {
      "leg_rc": "0",
      "jar_in_local_maven": "baritone-unoptimized-fabric-26.1.jar",
      "verdict": "PASS"
    },
    "26.2": {
      "leg_rc": "0",
      "jar_in_local_maven": "baritone-unoptimized-fabric-26.2.jar",
      "verdict": "PASS"
    },
    "26.3": {
      "leg_rc": "0",
      "jar_in_local_maven": "baritone-unoptimized-fabric-26.3.jar",
      "verdict": "PASS"
    }
  },
  "self_build_jdk": {
    "1.21.4": {
      "expected": "temurin 21",
      "actual": "temurin 21 (leg 内导出 JAVA_HOME_21_X64)"
    },
    "26.1": {
      "expected": "zulu 25 (lock distribution)",
      "actual": "zulu 25",
      "matches_lock": "true"
    },
    "26.2": {
      "expected": "zulu 25 (lock distribution)",
      "actual": "zulu 25",
      "matches_lock": "true"
    },
    "26.3": {
      "expected": "zulu 25 (lock distribution)",
      "actual": "zulu 25",
      "matches_lock": "true"
    }
  },
  "mappings_probe_1_21_11": {
    "mappings_dependencies": [
      {
        "class": "org.gradle.api.internal.artifacts.dependencies.DefaultExternalModuleDependency_Decorated",
        "coord": "loom:mappings:layered+hash.253056520"
      }
    ],
    "fresh_officialMojangMappings": null,
    "still_external_fake_coordinate": true,
    "verdict": "FAIL_STILL_EXTERNAL(loom:mappings:layered+hash.* 被当外部模块解析)",
    "note": "静态推断：官方 mappings loom.officialMojangMappings() 返回 loom 内部 LayeredMappingsDependency，须原样加入 mappings 配置；toString 后 create(String) 会变外部坐标 → diag17:931"
  },
  "local_maven_files": [
    "cabaletta/baritone-unoptimized-fabric/maven-metadata.xml",
    "cabaletta/baritone-unoptimized-fabric/1.21.8/REMOTE-origin.json",
    "cabaletta/baritone-unoptimized-fabric/1.21.8/baritone-unoptimized-fabric-1.21.8.jar",
    "cabaletta/baritone-unoptimized-fabric/1.21.8/baritone-unoptimized-fabric-1.21.8.jar.sha256",
    "cabaletta/baritone-unoptimized-fabric/1.21.8/baritone-unoptimized-fabric-1.21.8.pom",
    "cabaletta/baritone-unoptimized-fabric/1.21.4/BUILD-info.json",
    "cabaletta/baritone-unoptimized-fabric/1.21.4/baritone-unoptimized-fabric-1.21.4.jar",
    "cabaletta/baritone-unoptimized-fabric/1.21.4/baritone-unoptimized-fabric-1.21.4.pom",
    "cabaletta/baritone-unoptimized-fabric/1.21.4/fabric-tasks.txt",
    "cabaletta/baritone-unoptimized-fabric/1.21.3/REMOTE-origin.json",
    "cabaletta/baritone-unoptimized-fabric/1.21.3/baritone-unoptimized-fabric-1.21.3.jar",
    "cabaletta/baritone-unoptimized-fabric/1.21.3/baritone-unoptimized-fabric-1.21.3.jar.sha256",
    "cabaletta/baritone-unoptimized-fabric/1.21.3/baritone-unoptimized-fabric-1.21.3.pom",
    "cabaletta/baritone-unoptimized-fabric/26.2/BUILD-info.json",
    "cabaletta/baritone-unoptimized-fabric/26.2/baritone-unoptimized-fabric-26.2.jar",
    "cabaletta/baritone-unoptimized-fabric/26.2/baritone-unoptimized-fabric-26.2.pom",
    "cabaletta/baritone-unoptimized-fabric/26.2/fabric-tasks.txt",
    "cabaletta/baritone-unoptimized-fabric/1.21.5/REMOTE-origin.json",
    "cabaletta/baritone-unoptimized-fabric/1.21.5/baritone-unoptimized-fabric-1.21.5.jar",
    "cabaletta/baritone-unoptimized-fabric/1.21.5/baritone-unoptimized-fabric-1.21.5.jar.sha256",
    "cabaletta/baritone-unoptimized-fabric/1.21.5/baritone-unoptimized-fabric-1.21.5.pom",
    "cabaletta/baritone-unoptimized-fabric/26.1/BUILD-info.json",
    "cabaletta/baritone-unoptimized-fabric/26.1/baritone-unoptimized-fabric-26.1.jar",
    "cabaletta/baritone-unoptimized-fabric/26.1/baritone-unoptimized-fabric-26.1.pom",
    "cabaletta/baritone-unoptimized-fabric/26.1/fabric-tasks.txt",
    "cabaletta/baritone-unoptimized-fabric/26.3/BUILD-info.json",
    "cabaletta/baritone-unoptimized-fabric/26.3/baritone-unoptimized-fabric-26.3.jar",
    "cabaletta/baritone-unoptimized-fabric/26.3/baritone-unoptimized-fabric-26.3.pom",
    "cabaletta/baritone-unoptimized-fabric/26.3/fabric-tasks.txt",
    "cabaletta/baritone-unoptimized-fabric/1.21.1/REMOTE-origin.json",
    "cabaletta/baritone-unoptimized-fabric/1.21.1/baritone-unoptimized-fabric-1.21.1.jar",
    "cabaletta/baritone-unoptimized-fabric/1.21.1/baritone-unoptimized-fabric-1.21.1.jar.sha256",
    "cabaletta/baritone-unoptimized-fabric/1.21.1/baritone-unoptimized-fabric-1.21.1.pom",
    "cabaletta/baritone-unoptimized-fabric/1.21.10/REMOTE-origin.json",
    "cabaletta/baritone-unoptimized-fabric/1.21.10/baritone-unoptimized-fabric-1.21.10.jar",
    "cabaletta/baritone-unoptimized-fabric/1.21.10/baritone-unoptimized-fabric-1.21.10.jar.sha256",
    "cabaletta/baritone-unoptimized-fabric/1.21.10/baritone-unoptimized-fabric-1.21.10.pom",
    "cabaletta/baritone-unoptimized-fabric/1.21.11/REMOTE-origin.json",
    "cabaletta/baritone-unoptimized-fabric/1.21.11/baritone-unoptimized-fabric-1.21.11.jar",
    "cabaletta/baritone-unoptimized-fabric/1.21.11/baritone-unoptimized-fabric-1.21.11.jar.sha256",
    "cabaletta/baritone-unoptimized-fabric/1.21.11/baritone-unoptimized-fabric-1.21.11.pom"
  ],
  "local_maven_files_note": "local-maven 全量相对路径；应覆盖 10 节点各自的 <artifactId>-<mc>.jar/.pom（self_build 另含 BUILD-info.json/fabric-tasks.txt，remote 另含 .sha256/REMOTE-origin.json）",
  "local_maven_nodes": {
    "1.21.1": {
      "source": "remote",
      "tag_or_repo": "MiranCZ-maven",
      "jar": true,
      "pom": true,
      "remote_origin_json": true,
      "resolved_by_gradle": true
    },
    "1.21.3": {
      "source": "remote",
      "tag_or_repo": "v1.12.0",
      "jar": true,
      "pom": true,
      "remote_origin_json": true,
      "resolved_by_gradle": true
    },
    "1.21.4": {
      "source": "self_build",
      "tag_or_repo": "lock branch (build-baritone.sh)",
      "jar": true,
      "pom": true,
      "remote_origin_json": null,
      "resolved_by_gradle": true
    },
    "1.21.5": {
      "source": "remote",
      "tag_or_repo": "v1.14.0",
      "jar": true,
      "pom": true,
      "remote_origin_json": true,
      "resolved_by_gradle": true
    },
    "1.21.8": {
      "source": "remote",
      "tag_or_repo": "v1.15.0",
      "jar": true,
      "pom": true,
      "remote_origin_json": true,
      "resolved_by_gradle": true
    },
    "1.21.10": {
      "source": "remote",
      "tag_or_repo": "v1.16.0",
      "jar": true,
      "pom": true,
      "remote_origin_json": true,
      "resolved_by_gradle": true
    },
    "1.21.11": {
      "source": "remote",
      "tag_or_repo": "v1.17.0",
      "jar": true,
      "pom": true,
      "remote_origin_json": true,
      "resolved_by_gradle": true
    },
    "26.1": {
      "source": "self_build",
      "tag_or_repo": "lock branch (build-baritone.sh)",
      "jar": true,
      "pom": true,
      "remote_origin_json": null,
      "resolved_by_gradle": true
    },
    "26.2": {
      "source": "self_build",
      "tag_or_repo": "lock branch (build-baritone.sh)",
      "jar": true,
      "pom": true,
      "remote_origin_json": null,
      "resolved_by_gradle": true
    },
    "26.3": {
      "source": "self_build",
      "tag_or_repo": "lock branch (build-baritone.sh)",
      "jar": true,
      "pom": true,
      "remote_origin_json": null,
      "resolved_by_gradle": true
    }
  },
  "local_maven_nodes_all_10_resolvable": true,
  "remote_fetch": {
    "step_rc": "0",
    "all_6_remote_ready": true,
    "detail": {
      "checked_at": "2026-12-14T22:13:13Z",
      "ok": 6,
      "skipped": 0,
      "failed": 0,
      "nodes": [
        {
          "mc": "1.21.1",
          "status": "OK",
          "tag": "",
          "asset": "baritone-unoptimized-fabric-1.21.1.jar",
          "http": "",
          "url": "https://mirancz.github.io/maven/cabaletta/baritone-unoptimized-fabric/1.21.1/baritone-unoptimized-fabric-1.21.1.jar",
          "sha256": "2fa4a78e5224920840d98ef20156f9fb05812394f1ba95b78e45d628da2a0aae",
          "jar": "local-maven/cabaletta/baritone-unoptimized-fabric/1.21.1/baritone-unoptimized-fabric-1.21.1.jar"
        },
        {
          "mc": "1.21.3",
          "status": "OK",
          "tag": "v1.12.0",
          "asset": "baritone-unoptimized-fabric-1.12.0.jar",
          "http": "200",
          "url": "https://github.com/cabaletta/baritone/releases/download/v1.12.0/baritone-unoptimized-fabric-1.12.0.jar",
          "sha256": "a5e64ea7d196f7305666b52b2561fff5e8239c0d439ed31fc067ca29113e6911",
          "jar": "local-maven/cabaletta/baritone-unoptimized-fabric/1.21.3/baritone-unoptimized-fabric-1.21.3.jar"
        },
        {
          "mc": "1.21.5",
          "status": "OK",
          "tag": "v1.14.0",
          "asset": "baritone-unoptimized-fabric-1.14.0.jar",
          "http": "200",
          "url": "https://github.com/cabaletta/baritone/releases/download/v1.14.0/baritone-unoptimized-fabric-1.14.0.jar",
          "sha256": "bb97d15c0bce925a730c3e9f6e35dcc3d4bafe4b14ad6f853682f0f8d28f8a91",
          "jar": "local-maven/cabaletta/baritone-unoptimized-fabric/1.21.5/baritone-unoptimized-fabric-1.21.5.jar"
        },
        {
          "mc": "1.21.8",
          "status": "OK",
          "tag": "v1.15.0",
          "asset": "baritone-unoptimized-fabric-1.15.0.jar",
          "http": "200",
          "url": "https://github.com/cabaletta/baritone/releases/download/v1.15.0/baritone-unoptimized-fabric-1.15.0.jar",
          "sha256": "d82f590654a901d28a705c0a0f13d916350620301bd86dd33de8c0bcc3a8d5d1",
          "jar": "local-maven/cabaletta/baritone-unoptimized-fabric/1.21.8/baritone-unoptimized-fabric-1.21.8.jar"
        },
        {
          "mc": "1.21.10",
          "status": "OK",
          "tag": "v1.16.0",
          "asset": "baritone-unoptimized-fabric-1.16.0.jar",
          "http": "200",
          "url": "https://github.com/cabaletta/baritone/releases/download/v1.16.0/baritone-unoptimized-fabric-1.16.0.jar",
          "sha256": "71a984781b03640b69948b89221aeb226346d195f219e86c2f6b24bb4f4810ab",
          "jar": "local-maven/cabaletta/baritone-unoptimized-fabric/1.21.10/baritone-unoptimized-fabric-1.21.10.jar"
        },
        {
          "mc": "1.21.11",
          "status": "OK",
          "tag": "v1.17.0",
          "asset": "baritone-unoptimized-fabric-1.17.0.jar",
          "http": "200",
          "url": "https://github.com/cabaletta/baritone/releases/download/v1.17.0/baritone-unoptimized-fabric-1.17.0.jar",
          "sha256": "e6a737f4b603b43a17b00285a788d99e5ce0852897dbae7adc347ecc331efc93",
          "jar": "local-maven/cabaletta/baritone-unoptimized-fabric/1.21.11/baritone-unoptimized-fabric-1.21.11.jar"
        }
      ]
    },
    "note": "status=FAIL 且 error 含 POLICY_DENIED 表示 403/429 策略拒绝，不是 asset missing"
  },
  "upstream_26_3_fabric_tasks": {
    "remapJar_present": null,
    "source": "staging-26.3/fabric-tasks.txt",
    "note": "null=任务表未产出（自建腿失败且 clone 探测失败），不得推断为不存在"
  },
  "actionlint": {
    "log": [
      "\u001b[90m    | \u001b[0m\u001b[32m        ^~~~\u001b[0m",
      "\u001b[33m.github/workflows/runner-diagnostics.yml\u001b[0m\u001b[90m:\u001b[0m294\u001b[90m:\u001b[0m9\u001b[90m: \u001b[0m\u001b[1mshellcheck reported issue in this script: SC2086:info:96:61: Double quote to prevent globbing and word splitting\u001b[0m\u001b[90m [shellcheck]",
      "\u001b[0m\u001b[90m    |",
      "\u001b[0m\u001b[90m294 | \u001b[0m        run: |",
      "\u001b[90m    | \u001b[0m\u001b[32m        ^~~~\u001b[0m"
    ],
    "note": "空输出=通过；含 'command not found'=安装失败，非 workflow 错误"
  },
  "overall": "FAIL_OR_INCOMPLETE(按 3b/3c 段、4b 段与 4-9 段 What went wrong 定位；local_maven_nodes 标出缺哪个节点，mappings_probe_1_21_11 标出 mappings 卡点)"
}
```

## END
