package dev.lifetotem.client.mixin;

import org.spongepowered.asm.mixin.Mixin;

/**
 * Client-only mixins go here.
 * Add a target class with {@code @Mixin(SomeClientClass.class)} and your injections.
 */
@Mixin(targets = "net.minecraft.client.MinecraftClient")
public class LifeTotemClientMixin {
}
