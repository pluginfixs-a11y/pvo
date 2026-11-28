package com.example;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Vex;

public class Pvo implements ModInitializer {

	private static final Map<ServerLevel, AerialCache> AERIAL_CACHE = new HashMap<>();

	private static final class AerialCache {
		long refreshedAt = -1000L;
		final List<LivingEntity> entities = new ArrayList<>();
	}

	@Override
	public void onInitialize() {
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			AERIAL_CACHE.clear();
		});
	}

	public static List<LivingEntity> aerialTargets(ServerLevel level) {
		AerialCache cache = AERIAL_CACHE.computeIfAbsent(level, key -> new AerialCache());
		int tick = level.getServer().getTickCount();
		// tick < refreshedAt бывает после нечистого рестарта в одном JVM: тогда кэш пересобираем,
		// иначе мёртвые сущности отдавались бы тысячи тиков
		if (tick >= cache.refreshedAt && tick - cache.refreshedAt < 10) {
			return cache.entities;
		}
		cache.refreshedAt = tick;
		cache.entities.clear();
		for (Entity entity : level.getAllEntities()) {
			if (entity instanceof LivingEntity living && living.isAlive() && !living.isRemoved()
					&& living.level() == level && isAerial(living)) {
				cache.entities.add(living);
			}
		}
		return cache.entities;
	}

	private static boolean isAerial(LivingEntity entity) {
		return entity instanceof Phantom
				|| entity instanceof Vex
				|| entity instanceof Ghast
				|| entity instanceof HappyGhast
				|| entity instanceof WitherBoss
				|| entity instanceof EnderDragon
				|| entity instanceof Allay
				|| entity instanceof Blaze;
	}
}
