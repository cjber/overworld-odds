package dev.cjber.overworldodds.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.cjber.overworldodds.Feature;
import dev.cjber.overworldodds.Features;
import dev.cjber.overworldodds.config.ConfigFile;
import dev.cjber.overworldodds.regionalresources.RegionalResourcesFeature;
import java.io.IOException;
import java.nio.file.Files;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

public final class ConfigGameTest {
  /** The server wrote the config file at start-up with a switch for every feature. */
  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
  public void configListsEveryFeature(GameTestHelper helper) {
    JsonObject root;
    try {
      root =
          JsonParser.parseString(
                  Files.readString(
                      FabricLoader.getInstance().getConfigDir().resolve(ConfigFile.FILE_NAME)))
              .getAsJsonObject();
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
    for (Feature<?> feature : Features.ALL) {
      helper.assertTrue(
          root.has(feature.id()) && root.getAsJsonObject(feature.id()).has("enabled"),
          "config has no switch for " + feature.id());
    }
    helper.succeed();
  }

  /** Regional Resources replaces vanilla ores, so it alone waits to be switched on. */
  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
  public void onlyRegionalResourcesIsOffByDefault(GameTestHelper helper) {
    for (Feature<?> feature : Features.ALL) {
      helper.assertTrue(
          feature.enabledByDefault() == (feature != RegionalResourcesFeature.INSTANCE),
          "unexpected default switch for " + feature.id());
    }
    helper.succeed();
  }
}
