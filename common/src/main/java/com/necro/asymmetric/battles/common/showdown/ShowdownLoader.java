package com.necro.asymmetric.battles.common.showdown;

import com.necro.asymmetric.battles.common.AsymmetricBattlesAPI;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

// Implementation of Mega Showdown's Showdown Loader.
public abstract class ShowdownLoader {
    protected abstract boolean isMegaShowdownLoaded();
    protected abstract boolean isGenesisFormsLoaded();

    public void load() {
        this.load(Path.of("./showdown"));
    }

    public void load(Path showdown) {
        AsymmetricBattlesAPI.LOGGER.info("Initiating showdown files");

        Path showdown_sim = showdown.resolve("sim");

        String indexJs = "assets/asymmetricbattles/showdown/index.js";
        String battleJs = "assets/asymmetricbattles/showdown/battle.js";
        String battleStreamJs = "assets/asymmetricbattles/showdown/battle-stream.js";
        String sideJs = "assets/asymmetricbattles/showdown/side.js";
        String teamsJs = "assets/asymmetricbattles/showdown/teams.js";
        String pokemonJs = "assets/asymmetricbattles/showdown/pokemon.js";
        String dexFormatsJs = "assets/asymmetricbattles/showdown/dex-formats.js";
        if (this.isMegaShowdownLoaded()) {
            battleJs = "assets/asymmetricbattles/showdown/mega_showdown/battle.js";
            sideJs = "assets/asymmetricbattles/showdown/mega_showdown/side.js";
            pokemonJs = "assets/asymmetricbattles/showdown/mega_showdown/pokemon.js";
        }
        else if (this.isGenesisFormsLoaded()) {
            indexJs = "assets/asymmetricbattles/showdown/genesisforms/index.js";
            sideJs = "assets/asymmetricbattles/showdown/genesisforms/side.js";
        }

        try {
            Files.createDirectories(showdown_sim);
            this.restoreOverwrittenSimIndex(showdown_sim.resolve("index.js"));
            if (!this.isMegaShowdownLoaded()) {
                yoink(indexJs, showdown.resolve("index.js"));
            } else {
                this.ensureConditionCacheInvalidation(showdown.resolve("index.js"));
            }
            yoink(battleJs, showdown_sim.resolve("battle.js"));
            yoink(battleStreamJs, showdown_sim.resolve("battle-stream.js"));
            yoink(sideJs, showdown_sim.resolve("side.js"));
            yoink(teamsJs, showdown_sim.resolve("teams.js"));
            yoink(pokemonJs, showdown_sim.resolve("pokemon.js"));
            yoink(dexFormatsJs, showdown_sim.resolve("dex-formats.js"));
        } catch (IOException e) {
            AsymmetricBattlesAPI.LOGGER.error("Failed to load showdown files: {}", e.getMessage());
        }
    }

    private void ensureConditionCacheInvalidation(Path rootIndex) throws IOException {
        if (!Files.exists(rootIndex)) return;
        String content = Files.readString(rootIndex, StandardCharsets.UTF_8);
        if (content.contains("conditionCache.delete")) return;
        String target = "function receiveConditionData(conditionId, conditionData) {\n  conditions.Conditions[conditionId] = eval(`(${conditionData})`);\n}";
        String normalized = content.replace("\r\n", "\n");
        if (normalized.contains(target)) {
            String replacement = """
                function receiveConditionData(conditionId, conditionData) {
                  const id = toID(conditionId);
                  const parsed = eval(`(${conditionData})`);
                  conditions.Conditions[id] = parsed;
                  if (typeof Dex !== 'undefined' && Dex.dexes) {
                    for (const mod in Dex.dexes) {
                      const moddedDex = Dex.dexes[mod];
                      if (moddedDex && moddedDex.dataCache && moddedDex.dataCache.Conditions) {
                        moddedDex.dataCache.Conditions[id] = parsed;
                      }
                      if (moddedDex && moddedDex.conditions && moddedDex.conditions.conditionCache) {
                        moddedDex.conditions.conditionCache.delete(id);
                      }
                    }
                  }
                }""".stripTrailing();
            Files.writeString(rootIndex, normalized.replace(target, replacement), StandardCharsets.UTF_8);
        }
    }

    private void restoreOverwrittenSimIndex(Path simIndex) throws IOException {
        if (!Files.exists(simIndex)) return;
        String existing = Files.readString(simIndex, StandardCharsets.UTF_8);
        byte[] stockIndex = readStockSimIndex();
        boolean knownMisplacedIndex = false;
        for (String resource : new String[]{"assets/asymmetricbattles/showdown/legacy-misplaced-index.js", "assets/asymmetricbattles/showdown/genesisforms/legacy-misplaced-index.js"}) {
            try (InputStream candidate = getClass().getClassLoader().getResourceAsStream(resource)) {
                if (candidate == null) continue;
                String expected = new String(candidate.readAllBytes(), StandardCharsets.UTF_8);
                if (existing.replace("\r\n", "\n").equals(expected.replace("\r\n", "\n"))) knownMisplacedIndex = true;
            }
        }
        if (!knownMisplacedIndex) {
            if (stockIndex == null || !java.util.Arrays.equals(Files.readAllBytes(simIndex), stockIndex)) {
                AsymmetricBattlesAPI.LOGGER.warn("Leaving unrecognized showdown/sim/index.js untouched; inspect it if Showdown fails to start");
            }
            return;
        }
        if (stockIndex == null) {
            AsymmetricBattlesAPI.LOGGER.warn("Recognized legacy showdown/sim/index.js, but Cobblemon's stock simulator index is unavailable; leaving the file untouched");
            return;
        }
        Path backup = simIndex.resolveSibling("index.js.asymmetric-backup");
        if (!Files.exists(backup)) Files.copy(simIndex, backup);
        Files.write(simIndex, stockIndex);
        AsymmetricBattlesAPI.LOGGER.info("Restored overwritten showdown/sim/index.js from Cobblemon archive");
    }

    private byte[] readStockSimIndex() throws IOException {
        try (InputStream zipStream = getClass().getClassLoader().getResourceAsStream("data/cobblemon/showdown.zip")) {
            if (zipStream == null) return null;
            try (ZipInputStream zis = new ZipInputStream(zipStream)) {
                ZipEntry entry;
                while ((entry = zis.getNextEntry()) != null) {
                    if ("sim/index.js".equals(entry.getName())) {
                        return zis.readAllBytes();
                    }
                }
            }
        }
        return null;
    }

    private void yoink(String resourcePath, Path targetPath) throws IOException {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                AsymmetricBattlesAPI.LOGGER.error("Failed to load js override: {}", resourcePath);
                return;
            }
            Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
