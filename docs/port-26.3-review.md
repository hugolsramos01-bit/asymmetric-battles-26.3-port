# Fabric 26.3 public port review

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
