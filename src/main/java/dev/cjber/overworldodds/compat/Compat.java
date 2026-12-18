package dev.cjber.overworldodds.compat;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
//? if >=1.21 {
import java.util.Optional;
import net.minecraft.world.item.trading.ItemCost;
//?} else {
/*
*///?}

/** Version differences that more than one class meets. */
public final class Compat {
  private Compat() {}

  /** A trade that takes {@code count} of one item for {@code result}. */
  public static MerchantOffer offer(
      Item cost, int count, ItemStack result, int maxUses, int xp, float priceMultiplier) {
//? if >=1.21 {
    return new MerchantOffer(
        new ItemCost(cost, count), result, maxUses, xp, priceMultiplier);
//?} else {
/*    return new MerchantOffer(new ItemStack(cost, count), result, maxUses, xp, priceMultiplier);
*///?}
  }

  /** A trade that takes {@code count} of one item and one of another for {@code result}. */
  public static MerchantOffer offer(
      Item cost,
      int count,
      Item secondCost,
      ItemStack result,
      int maxUses,
      int xp,
      float priceMultiplier) {
//? if >=1.21 {
    return new MerchantOffer(
        new ItemCost(cost, count),
        Optional.of(new ItemCost(secondCost)),
        result,
        maxUses,
        xp,
        priceMultiplier);
//?} else {
/*    return new MerchantOffer(
        new ItemStack(cost, count),
        new ItemStack(secondCost),
        result,
        maxUses,
        xp,
        priceMultiplier);
*///?}
  }
}
