
/*
*    MCreator note: This file will be REGENERATED on each build.
*/
package net.ctfm.massandreltoabs.init;

import net.ctfm.massandreltoabs.MassAndRelToAbsMod;
import net.ctfm.massandreltoabs.entity.ColorMassEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MassAndRelToAbsModEntities {
	public static final DeferredRegister<EntityType<?>> REGISTRY =
			DeferredRegister.create(Registries.ENTITY_TYPE, MassAndRelToAbsMod.MODID);
	public static final DeferredHolder<EntityType<?>, EntityType<ColorMassEntity>> COLOR_MASS_ENTITY =
			register("color_mass_entity",
			EntityType.Builder.<ColorMassEntity>of(ColorMassEntity::new, MobCategory.MISC)
					.setShouldReceiveVelocityUpdates(true)
					.setTrackingRange(1024)
					.setUpdateInterval(1)
					.sized(0.3215f, 0.3125f));
	private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String registryname, EntityType.Builder<T> entityTypeBuilder) {
		return REGISTRY.register(registryname, () -> (EntityType<T>) entityTypeBuilder.build(registryname));
	}

}
