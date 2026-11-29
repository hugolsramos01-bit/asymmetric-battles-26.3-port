# Fabric 26.3 public port review

## 1.5.1 integration in progress

The isolated integration branch merges upstream `bf98fc3d3e157d6a6dde6baac25c9a6802f947c7`
(1.5.1) into the 26.3 review checkpoint. It preserves the 26.3 build and
Showdown repair/cache work, retains upstream's new loader error logging, and
adds the RCT API compile-only input to the Fabric source set for its new mixin.
The merge must still be audited for behavioral parity, optional integrations,
licensing and an independent external install.

On 28 November 2026 the candidate passed JDK 25 `:fabric:build` (no standalone
unit tests in that project). Its JAR SHA-256 was
`635bdf204d012ec9fc43a90a2d4d3ddecc740fff3ceedce08797754780e8b16d`.
The existing 0.14.3 Raid Dens suite then passed all 15 required server
GameTests with this exact 1.5.1 JAR, including its current real raid battle and
Showdown recovery/reload checks; see `C:/dev/logs/raid-asymmetric151-gametest.log`.
That suite does not cover all new 1.5.1 multi-attacker, player-versus-player,
RCT or Mega Showdown paths, and it is not a substitute for multiplayer tests.

The 1.5.1 development JAR was subsequently started with the public Cobblemon
1.8.4 audit JAR and the sanitized Raid Dens 0.14.4 development JAR in a new
loopback-only dedicated server. A datapack reload and clean shutdown succeeded.
No player connected, Mega Showdown and RCT were absent, and the server logged
Cobblemon brewing-recipe placement warnings. This is an installation smoke
check, not a battle or multiplayer validation.

The 1.5.1 source also compiled using a local JAR built from the public RCT API
26.3 candidate and the original Mega Showdown artifact as compile-only input.
With that RCT API candidate loaded, the sanitized Raid Dens 0.14.4 server
suite passed all 17 required GameTests. This covers coexistence for those
scenarios, not a battle against an RCT trainer or Mega Showdown at runtime.
The test debug log confirms that the Asymmetric `BattleManagerMixin` was
applied to RCT API's `BattleManager`; it does not prove the injected path was
executed in a trainer battle.

## Previous 1.4.2 checkpoint

This review branch starts at `bb7cfb3`, the Asymmetric Battles API 1.4.2
checkpoint used by Aventura r21, descended from the original project. It
targets Fabric, Minecraft 26.3 and Cobblemon 1.8.4. The included MIT license
belongs to the original project; this is not an official release.

On 28 November 2026, `:fabric:build` succeeded on JDK 25 in this worktree. No
standalone test source was present in that build (`:fabric:test NO-SOURCE`).
The resulting development JAR has SHA-256
`996c2bbbfd47c5bbabbad215b1d3e07a70afde9a4388d1c51d920dc5e174291b`, includes
`LICENSE_asymmetricbattles`, and nests Cloth Config. This does not establish
artifact redistribution readiness or prove all required third-party notices.
The nested `cloth-config-26.3.158+fabric.jar` declares GNU LGPLv3 in its Fabric
metadata and contains `LICENSE.md`; this inspection does not decide all binary
redistribution obligations.

The initial Windows checkout converted two historical Showdown snapshot files
to CRLF. The loader already normalizes CRLF when comparing them, so this was
not shown to be a functional failure. The review branch now pins their checkout
to LF. A second JDK 25 `:fabric:build` succeeded and produced SHA-256
`10741c75eeea27643a5ba88b3a15c4bfaa189701025be04c9b47be955b19d066`;
every ZIP entry matched the local Aventura checkpoint artifact byte for byte,
and the entire JAR hash also matched. This does not add multiplayer coverage.

The checkpoint was also exercised as a dependency of the Raid Dens review
suite: the latter's real battle test covers selected Showdown loader recovery,
condition loading, raid damage and reload/cleanup. It is not a comprehensive
test of 4v4, 5v5, 6v6, horde, dynamic actors, multiplayer, or every optional
mod combination. Those remain open. The default Gradle paths use JARs in
sibling private/local worktrees, so independent builds currently require the
appropriate documented Gradle path properties and compatible build inputs.

Before publishing source or binaries, inspect the exact outgoing history and
generated JAR, verify third-party notices for nested libraries, test external
client/server installation, and publish links only after their destinations
actually exist. Do not publish to upstream CurseForge/Modrinth project IDs
inherited in `gradle.properties`.
