package net.geforcemods.securitycraft.renderers;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;

public class TrophySystemRenderState extends BlockEntityRenderState {
	public BlockEntityRenderState disguiseRenderState;
	public boolean hasTarget;
	public float targetX;
	public float targetY;
	public float targetZ;
	public int r = 255;
	public int g = 255;
	public int b = 255;
}
