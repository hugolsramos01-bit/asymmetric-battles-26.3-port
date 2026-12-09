[![Modrinth](https://img.shields.io/modrinth/dt/sI88vVWl?style=for-the-badge&logo=modrinth&label=Modrinth)](https://modrinth.com/mod/sI88vVWl)
[![CurseForge](https://img.shields.io/curseforge/dt/1717490?style=for-the-badge&logo=curseforge&label=Curseforge)](https://www.curseforge.com/minecraft/mc-mods/asymmetric-battles-api)
[![Discord](https://img.shields.io/discord/1355016729679499284?style=for-the-badge&logo=discord&label=Discord)](https://discord.gg/6jBar3y6nt)
[![GitHub](https://img.shields.io/badge/GitHub-565656?style=for-the-badge&logo=github)](https://github.com/necro50n3/asymmetric-battles-api)

# Asymmetric Battles API

> **Community Fabric 26.3 port, under review.** This development branch adapts
> Asymmetric Battles API 1.5.1 for Minecraft 26.3 and Cobblemon 1.8.4. It is
> not an official release and does not establish support for NeoForge or other
> Minecraft versions. The original project is by [necro50n3 and contributors](https://github.com/necro50n3/asymmetric-battles-api)
> and remains available under its included [MIT license](LICENSE).

The port is part of a related set of projects: the [Cobblemon 1.8.4 / Fabric 26.3 candidate](https://github.com/hugolsramos01-bit/cobblemon-26.3-fabric-port/tree/fabric/26.3-cobblemon-1.8.4),
the [Raid Dens 26.3 port](https://github.com/hugolsramos01-bit/cobblemon-raiddens-26.3-fabric-port),
the [Raid Dens upstream project](https://github.com/necro50n3/cobblemon-raiddens),
and the [community port index](https://github.com/hugolsramos01-bit/cobblemon-26.3-ecosystem).
The public Cobblemon repository may have a different version on its default
branch; use matching 1.8.4/26.3 builds. The original Raid Dens link is for attribution,
not a claim that its upstream download supports 26.3.

This branch was used in automated Raid Dens battle tests, including Showdown
condition loading, shared damage and reload cleanup. Those tests do not prove
every battle format, optional-mod combination or two-player scenario. The port
and compatible distributions are still being prepared. A [dev.2 pre-release JAR](https://github.com/hugolsramos01-bit/asymmetric-battles-26.3-port/releases/tag/asymmetric-1.5.1-26.3-dev.2) is available for testing with matching 26.3 ports.

**dev.2 target-selection fix:** the previous build crashed when a raid move opened
the target selector. Cobblemon 1.8.4 already handles empty target slots; the old
null-handling mixin targeted bytecode no longer present and has been removed.
With the dev.2 candidate on an offline dedicated server and client in separate
processes, a test helper opened a Zubat den, chose a move through the battle GUI,
won the raid and selected an item reward. The saved player inventory contained a
raid pouch. This does not validate authenticated multiplayer or every battle format.

To build, use JDK 25 and supply compatible Cobblemon 1.8.4/26.3 common and
Fabric JARs via Gradle properties `cobblemonCommonJar` and
`cobblemonFabricJar`. Build the [RCT API 26.3 source port](https://github.com/hugolsramos01-bit/rctapi-26.3-fabric-port)
and pass its local JAR as `rctApiJar` to compile the RCT integration. For Mega
Showdown, the build uses the original published artifact as a compile-only
dependency unless `megaShowdownJar` supplies another local file. The original
Mega artifact is not a compatible 26.3 runtime mod.
Defaults in the Gradle files point at sibling development checkouts and are not
automatically published dependencies. See `gradle.properties` for the versions
used for this port.

## Expand the capabilities of Cobblemon's battle engine!

Asymmetric Battles API lifts core restrictions around Cobblemon's and Showdown's battle engine allowing for some truly wild battles.

![Sextuple Battle](https://i.imgur.com/1xtuMNX.png)

- Adds Quadruple (4v4), Pentuple (5v5), Sextuple (6v6) and Horde (1v6) battles.
- Allows starting Double and Triple battles (and the new formats) with fewer than the required number of Pokémon.
- Allows Multi Battles to start with only one actor on either side.
- Allows actors to join Multi Battles after they have already started.
- Allows Pokémon backed by an AI (Trainers, Wild Pokémon, etc) to attack multiple times per turn by giving it the `attacks_per_turn` aspect.

## Compatibilities
Asymmetric Battles API heavily modifies the showdown files and may cause incompatibility issues with mods that do similar things, but includes built-in compatibility with a few popular mods.
- Mega Showdown
- Genesis Forms
- RCT API

## For Developers
<details>
<summary><b style="font-size: 16px">Getting Started</b></summary>

<pre><code>repositories {
    maven {
        name = "Cobbled Creators Maven"
        url = "https://maven.cobbled-creators.org/releases/"
    }
}</code></pre>
<details>
<summary><b>Common</b></summary>
<pre><code>dependencies {
    modImplementation "com.necro.asymmetric.battles:asymmetricbattles-common:&lt;version&gt;"
}</code></pre>
</details>

<details>
<summary><b>Fabric</b></summary>
<pre><code>dependencies {
    modImplementation "com.necro.asymmetric.battles:asymmetricbattles-fabric:&lt;version&gt;"
}</code></pre>
</details>

<details>
<summary><b>NeoForge</b></summary>
<pre><code>dependencies {
    modImplementation "com.necro.asymmetric.battles:asymmetricbattles-neoforge:&lt;version&gt;"
}</code></pre>
</details>

</details>
ㅤ
<details>
<summary><b style="font-size: 16px">Custom Spawns</b></summary>

A custom spawn listener can be registered using the BattleSpawnReloadListener, with a key word that defines the sub folder spawns can be registered in.
See [Cobblemon Horde Enocunters](https://github.com/necro50n3/cobblemon-horde-encounters) for an example on how to implement this.

A random spawn can be generated from the valid spawn pool using `AsymmetricAPI.getRandomBattleSpawn()`.

</details>
ㅤ
<details>
<summary><b style="font-size: 16px">Multi Battles</b></summary>

A BattleActor can be dynamically injected into an existing Multi Battle or Raid Battle using `AsymmetricAPI.setMultiBattleActor()` and `AsymmetricAPI.setRaidBattleActor()` respectively.

Additionally, a Multi Battle or Raid Battle can be started with insufficient actors on either side by using a `DummyActor`.
It is important to note that P1 and P2 cannot be a `DummyActor` when starting a battle, but can be replaced mid-battle.

</details>
