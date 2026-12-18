package dev.cjber.overworldodds.compat;

import net.minecraft.resources.ResourceLocation;

/** Builds {@link ResourceLocation}s: 1.21 replaced the public constructors with factories. */
public final class Ids {
  private Ids() {}

  public static ResourceLocation of(String namespace, String path) {
//? if >=1.21 {
    return ResourceLocation.fromNamespaceAndPath(namespace, path);
//?} else {
/*    return new ResourceLocation(namespace, path);
*///?}
  }

  /** An id in the {@code minecraft} namespace. */
  public static ResourceLocation minecraft(String path) {
//? if >=1.21 {
    return ResourceLocation.withDefaultNamespace(path);
//?} else {
/*    return new ResourceLocation("minecraft", path);
*///?}
  }

  /** Parses {@code namespace:path}, throwing on a malformed id. */
  public static ResourceLocation parse(String id) {
//? if >=1.21 {
    return ResourceLocation.parse(id);
//?} else {
/*    return new ResourceLocation(id);
*///?}
  }
}
