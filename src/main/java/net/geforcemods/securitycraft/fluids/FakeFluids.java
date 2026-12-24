package net.geforcemods.securitycraft.fluids;

import net.geforcemods.securitycraft.SCContent;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidIds;

public class FakeFluids {
	private FakeFluids() {}

	/** Whether {@code fluid} is the fake version of the vanilla fluid with the given key, so entities have to move in it the same way. */
	public static boolean imitates(Holder<Fluid> fluid, ResourceKey<Fluid> vanilla) {
		return (vanilla == FluidIds.WATER && fluid.value() == SCContent.FAKE_WATER) || (vanilla == FluidIds.LAVA && fluid.value() == SCContent.FAKE_LAVA);
	}
}
