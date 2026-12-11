package dev.lifetotem.mixin;

import org.spongepowered.asm.mixin.Mixin;

/**
 * Common (client + server) mixins go here.
 * Add a target class with {@code @Mixin(SomeClass.class)} and your injections.
 */
@Mixin(targets = "net.minecraft.server.MinecraftServer")
public class LifeTotemMixin {
}
