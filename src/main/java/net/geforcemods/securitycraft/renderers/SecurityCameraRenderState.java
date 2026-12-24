package net.geforcemods.securitycraft.renderers;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;

public class SecurityCameraRenderState extends BlockEntityRenderState {
	public BlockEntityRenderState disguiseRenderState;
	public boolean shouldSkip;
	public boolean isDown;
	public boolean isDisguised;
	public Direction facing = Direction.NORTH;
	public float cameraRotation;
	public boolean isShutDown;
	public boolean hasColor;
	public int color;
	public Identifier texture;
}
