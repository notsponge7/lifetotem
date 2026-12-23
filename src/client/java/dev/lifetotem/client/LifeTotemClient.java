package dev.lifetotem.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.particle.ParticleTypes;

import dev.lifetotem.LifeTotem;
import dev.lifetotem.LifeTotemBlockEntity;

public class LifeTotemClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// hold da totem item n a ring shows how far da aura reaches (outer = aura,
		// inner = da guardian zap range). every 8 ticks so it dont spam particles
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player == null || client.world == null) {
				return;
			}
			if (client.player.age % 8 != 0) {
				return;
			}
			boolean holding = client.player.getMainHandStack().isOf(LifeTotem.LIFE_TOTEM_BLOCK.asItem())
					|| client.player.getOffHandStack().isOf(LifeTotem.LIFE_TOTEM_BLOCK.asItem());
			if (!holding) {
				return;
			}
			double x = client.player.getX();
			double y = client.player.getY() + 0.05;
			double z = client.player.getZ();
			int auraSteps = 36;
			for (int i = 0; i < auraSteps; i++) {
				double a = i * Math.PI * 2.0 / auraSteps;
				client.world.addParticleClient(ParticleTypes.SOUL,
						x + Math.cos(a) * LifeTotemBlockEntity.AURA_RADIUS, y,
						z + Math.sin(a) * LifeTotemBlockEntity.AURA_RADIUS, 0.0, 0.01, 0.0);
			}
			int guardSteps = 16;
			for (int i = 0; i < guardSteps; i++) {
				double a = i * Math.PI * 2.0 / guardSteps;
				client.world.addParticleClient(ParticleTypes.SOUL_FIRE_FLAME,
						x + Math.cos(a) * LifeTotemBlockEntity.GUARD_RADIUS, y,
						z + Math.sin(a) * LifeTotemBlockEntity.GUARD_RADIUS, 0.0, 0.01, 0.0);
			}
		});
	}
}
