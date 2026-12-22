package dev.lifetotem;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;

// da life source effect - da badge dat shows ur totem is awake n workin
// awake=true = on logo (green totem icon), awake=false = off logo (snoozin totem icon, no particles)
public class LifeSourceEffect extends StatusEffect {
	private final boolean awake;

	public LifeSourceEffect() {
		this(true);
	}

	public LifeSourceEffect(boolean awake) {
		super(StatusEffectCategory.BENEFICIAL, awake ? 0x3CE07A : 0x526A6E);
		this.awake = awake;
	}

	// only da awake one ticks (particles); da off one just sits dere lookin sleepy
	@Override
	public boolean canApplyUpdateEffect(int duration, int amplifier) {
		return awake && duration % 10 == 0;
	}

	// little blue soul flames floatin round u = proof da totem got ur back
	// more fuel = higher amplifier = a few more sparkles (but never a screen full)
	@Override
	public boolean applyUpdateEffect(ServerWorld world, LivingEntity entity, int amplifier) {
		world.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME,
				entity.getX(), entity.getY() + 1.2, entity.getZ(),
				1 + amplifier, 0.4, 0.6, 0.4, 0.02);
		// high tier totem (III) adds a rare green totem sparkle
		if (amplifier >= 2 && world.getTime() % 20 == 0) {
			world.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING,
					entity.getX(), entity.getY() + 1.3, entity.getZ(),
					1, 0.3, 0.4, 0.3, 0.01);
		}
		return true;
	}
}
