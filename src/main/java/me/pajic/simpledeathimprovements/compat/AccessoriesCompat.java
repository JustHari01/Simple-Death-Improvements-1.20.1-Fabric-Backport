package me.pajic.simpledeathimprovements.compat;

import io.wispforest.accessories.api.DropRule;
import io.wispforest.accessories.api.events.OnDropCallback;
import me.pajic.simpledeathimprovements.Main;
import net.minecraft.core.registries.BuiltInRegistries;

public class AccessoriesCompat {
    public static void init() {
        OnDropCallback.EVENT.register((dropRule, stack, reference, damageSource) -> {
            switch (Main.CONFIG.keepAccessories) {
                case ALL -> {
                    return DropRule.KEEP;
                }
                case LIST -> {
                    return Main.CONFIG.accessoryKeepList.contains(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString()) ? DropRule.KEEP : dropRule;
                }
                case NONE -> {
                    return dropRule;
                }
            }
            return dropRule;
        });
    }
}
