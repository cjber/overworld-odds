package dev.cjber.overworldodds.capture;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.CompiledSection;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection;

/**
 * Whether the terrain in view is built. {@link LevelRenderer#hasRenderedAllSections()} alone is
 * also true before anything has been queued, which photographs a blank sky, and it misses sections
 * still on a worker. The capture runs under mapped names, so the renderer's state is read by name.
 */
final class ViewReady {
  private ViewReady() {}

  static boolean test(Minecraft client) {
    LevelRenderer renderer = client.levelRenderer;
    if (!renderer.isSectionCompiled(client.gameRenderer.getMainCamera().getBlockPosition())
        || !renderer.hasRenderedAllSections()) {
      return false;
    }
    // The occlusion graph finds further sections as nearer ones are built.
    Object graph = read(renderer, "sectionOcclusionGraph");
    Future<?> update = (Future<?>) read(graph, "fullUpdateTask");
    if ((boolean) read(graph, "needsFullUpdate")
        || (update != null && !update.isDone())
        || ((AtomicBoolean) read(graph, "needsFrustumUpdate")).get()) {
      return false;
    }
    Object state = ((AtomicReference<?>) read(graph, "currentGraph")).get();
    Object events = call(state, "events");
    if (!((Queue<?>) call(events, "sectionsToPropagateFrom")).isEmpty()) return false;
    // A section on a worker is no longer dirty and not yet compiled.
    for (Object visible : (List<?>) read(renderer, "visibleSections")) {
      RenderSection section = (RenderSection) visible;
      if (section.getCompiled() == CompiledSection.UNCOMPILED && !section.isDirty()) return false;
    }
    return true;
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
