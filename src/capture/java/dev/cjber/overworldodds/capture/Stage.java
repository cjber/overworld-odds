package dev.cjber.overworldodds.capture;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.phys.Vec3;

/**
 * A place to set a scene: a standing position and the direction towards the camera. Points are
 * given as blocks to the camera's right, up, and towards the camera.
 */
public record Stage(BlockPos pos, Direction out) {
  public Vec3 at(double right, double up, double towards) {
    Direction side = out.getCounterClockWise();
    return Vec3.atBottomCenterOf(pos)
        .add(
            side.getStepX() * right + out.getStepX() * towards,
            up,
            side.getStepZ() * right + out.getStepZ() * towards);
  }

  public BlockPos block(int right, int up, int towards) {
    return pos.relative(out.getCounterClockWise(), right).above(up).relative(out, towards);
  }

  /** The yaw that faces the camera's side, plus a turn in degrees. */
  public float yaw(double turn) {
    return out.toYRot() + (float) turn;
  }

  public void look(MinecraftServer server, Vec3 eye, Vec3 at) {
    CaptureKit.look(server, at(eye.x, eye.y, eye.z), at(at.x, at.y, at.z));
  }
}
