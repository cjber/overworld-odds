package dev.cjber.overworldodds.compat;

import net.minecraft.resources.Identifier;

/** Builds {@link Identifier}s: 1.21 replaced the public constructors with factories. */
public final class Ids {
  private Ids() {}

  public static Identifier of(String namespace, String path) {
//? if >=1.21 {
    return Identifier.fromNamespaceAndPath(namespace, path);
//?} else {
/*    return new Identifier(namespace, path);
*///?}
  }

  /** An id in the {@code minecraft} namespace. */
  public static Identifier minecraft(String path) {
//? if >=1.21 {
    return Identifier.withDefaultNamespace(path);
//?} else {
/*    return new Identifier("minecraft", path);
*///?}
  }

  /** Parses {@code namespace:path}, throwing on a malformed id. */
  public static Identifier parse(String id) {
//? if >=1.21 {
    return Identifier.parse(id);
//?} else {
/*    return new Identifier(id);
*///?}
  }
}
