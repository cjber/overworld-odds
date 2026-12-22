package dev.cjber.overworldodds.capture;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.CompiledSection;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection;
import net.minecraft.server.level.ChunkTrackingView;
import net.minecraft.world.level.chunk.status.ChunkStatus;

/**
 * Whether the terrain in view is built. {@link LevelRenderer#hasRenderedAllSections()} alone is
 * also true before anything has been queued, which photographs a blank sky, and it misses first
 * builds still on a worker. The capture runs under mapped names, so the renderer's state is read by
 * name.
 */
final class ViewReady {
  private ViewReady() {}

  static boolean test(Minecraft client) {
    LevelRenderer renderer = client.levelRenderer;
    if (!chunksArrived(client)
        || !renderer.isSectionCompiled(client.gameRenderer.getMainCamera().getBlockPosition())
        || !renderer.hasRenderedAllSections()) {
      return false;
    }
    // Covers sections still waiting for light or on a worker.
    for (Object visible : (List<?>) read(renderer, "visibleSections")) {
      if (((RenderSection) visible).getCompiled() == CompiledSection.UNCOMPILED) return false;
    }
    // The occlusion graph finds further sections as nearer ones are built. It is read after the
    // scan, so a section that finishes during the scan is still waiting here.
    Object graph = read(renderer, "sectionOcclusionGraph");
    Future<?> update = (Future<?>) read(graph, "fullUpdateTask");
    if ((boolean) read(graph, "needsFullUpdate")
        || (update != null && !update.isDone())
        || ((AtomicBoolean) read(graph, "needsFrustumUpdate")).get()) {
      return false;
    }
    Object events = call(((AtomicReference<?>) read(graph, "currentGraph")).get(), "events");
    return ((Collection<?>) call(events, "sectionsToPropagateFrom")).isEmpty()
        && ((Collection<?>) call(events, "chunksWhichReceivedNeighbors")).isEmpty();
  }

  /** The graph leaves out terrain the server has not sent yet, so the chunks are checked first. */
  private static boolean chunksArrived(Minecraft client) {
    AtomicBoolean arrived = new AtomicBoolean(true);
    ChunkTrackingView.of(client.player.chunkPosition(), client.options.getEffectiveRenderDistance())
        .forEach(chunk -> {
          if (client.level.getChunkSource().getChunk(chunk.x, chunk.z, ChunkStatus.FULL, false)
              == null) {
            arrived.set(false);
          }
        });
    return arrived.get();
  }

  private static Object read(Object target, String name) {
    try {
      Field field = target.getClass().getDeclaredField(name);
      field.setAccessible(true);
      return field.get(target);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException("Renderer field " + name, e);
    }
  }

  private static Object call(Object target, String name) {
    try {
      Method method = target.getClass().getDeclaredMethod(name);
      method.setAccessible(true);
      return method.invoke(target);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException("Renderer method " + name, e);
    }
  }
}
