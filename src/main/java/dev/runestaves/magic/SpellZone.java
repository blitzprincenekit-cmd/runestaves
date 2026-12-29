package dev.runestaves.magic;

import dev.runestaves.core.School;
import dev.runestaves.core.SpellStats;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public record SpellZone(ResourceKey<Level> dimension, UUID owner, School school, SpellStats stats,
		List<Vec3> points, long start, long end, boolean mayBuild, boolean echo) {

	private static final Identifier FREEZING = Identifier.withDefaultNamespace("freezing");

	void apply(ServerLevel level, long now) {
		for (Vec3 p : points) {
			if (!level.isLoaded(BlockPos.containing(p))) continue;
			if (now < start) { // руна задержки: место видно заранее
				particles(level, p, ParticleTypes.ENCHANTED_HIT, 4);
				continue;
			}
			particles(level, p, switch (school) {
				case AMETHYST -> ParticleTypes.REVERSE_PORTAL;
				case LAPIS -> ParticleTypes.SNOWFLAKE;
				case EMERALD -> ParticleTypes.HAPPY_VILLAGER;
				case NETHERITE -> ParticleTypes.FLAME;
			}, 12);
			if (school == School.LAPIS && mayBuild) freezeWater(level, p);

			AABB box = new AABB(p, p).inflate(stats.radius(), 2.0, stats.radius());
			for (Mob mob : level.getEntitiesOfClass(Mob.class, box, SpellZone::affects)) {
				affect(mob, p);
			}
		}
	}

	/** Жителей, големов, прирученных, игроков и стойки для брони чары не трогают. */
	private static boolean affects(Mob mob) {
		return mob.isAlive() && mob.getType().getCategory() != MobCategory.MISC
				&& !(mob instanceof TamableAnimal pet && pet.isTame());
	}

	private void affect(Mob mob, Vec3 center) {
		int power = stats.power();
		switch (school) {
			case AMETHYST -> {
				Vec3 pull = new Vec3(center.x - mob.getX(), 0, center.z - mob.getZ());
				if (pull.lengthSqr() > 0.5) {
					mob.setDeltaMovement(mob.getDeltaMovement().add(pull.normalize().scale(0.15 * power)));
				}
			}
			case LAPIS -> mob.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, power - 1));
			case EMERALD -> {
				mob.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 20, 3 + power));
				if (power > 1) mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 0));
			}
			case NETHERITE -> mob.igniteForSeconds(1.0F + power);
		}
		if (stats.frost()) {
			BuiltInRegistries.MOB_EFFECT.get(FREEZING)
					.ifPresent(effect -> mob.addEffect(new MobEffectInstance(effect, 40, 0)));
		}
	}

	/** Ванильный frosted_ice тает сам: постройки и схемы не меняются навсегда. */
	private void freezeWater(ServerLevel level, Vec3 center) {
		int r = (int) Math.ceil(stats.radius());
		BlockPos origin = BlockPos.containing(center);
		for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-r, -1, -r), origin.offset(r, 0, r))) {
			if (level.getBlockState(pos).is(Blocks.WATER) && level.getFluidState(pos).isSource()
					&& level.getBlockState(pos.above()).isAir()) {
				BlockPos fixed = pos.immutable();
				level.setBlockAndUpdate(fixed, Blocks.FROSTED_ICE.defaultBlockState());
				level.scheduleTick(fixed, Blocks.FROSTED_ICE, 60);
			}
		}
	}

	private void particles(ServerLevel level, Vec3 p, SimpleParticleType type, int count) {
		double spread = stats.radius() * 0.5;
		level.sendParticles(type, p.x, p.y + 0.3, p.z, count, spread, 0.2, spread, 0.01);
	}
}
