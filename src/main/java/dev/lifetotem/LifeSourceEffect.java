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

	// little blue soul flames lick round ur feet = proof da totem got ur back
	// (at da feet, not da head, so they dont fill up first person view)
	// more fuel = higher amplifier = a few more sparkles (but never a screen full)
	@Override
	public boolean applyUpdateEffect(ServerWorld world, LivingEntity entity, int amplifier) {
		world.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME,
				entity.getX(), entity.getY() + 0.15, entity.getZ(),
				1 + amplifier, 0.45, 0.2, 0.45, 0.02);
		// high tier totem (III) adds a rare green totem sparkle
		if (amplifier >= 2 && world.getTime() % 20 == 0) {
			world.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING,
					entity.getX(), entity.getY() + 0.3, entity.getZ(),
					1, 0.35, 0.25, 0.35, 0.01);
		}
		return true;
	}
}
