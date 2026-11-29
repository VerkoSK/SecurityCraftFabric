package net.geforcemods.securitycraft.entity.camera;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.vertex.PoseStack;

import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.blockentities.FrameBlockEntity;
import net.geforcemods.securitycraft.blockentities.SecurityCameraBlockEntity;
import net.geforcemods.securitycraft.blocks.SecurityCameraBlock;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer.RenderChunkInfo;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Renders the views of all security cameras shown in frames into their feeds' render targets, once per frame after the
 * normal world rendering. Port of upstream's class of the same name; {@link #onRenderFramePost} is called from a mixin
 * at the point Forge fires its end-of-render-tick event.
 */
public class FrameFeedHandler {
	private static final Map<GlobalPos, CameraFeed> FRAME_CAMERA_FEEDS = new ConcurrentHashMap<>();
	private static GlobalPos currentlyCapturedCamera;
	private static double lastFrameRendered = 0.0D;

	private FrameFeedHandler() {}

	public static void onRenderFramePost(float partialTick) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;

		if (player == null || player.connection.getLevel() == null || !hasFeeds() || !ConfigHandler.frameFeedViewingEnabled)
			return;

		ProfilerFiller profiler = mc.getProfiler();
		double currentTime = GLFW.glfwGetTime();
		Map<GlobalPos, CameraFeed> activeFrameCameraFeeds = getFeedsToRender(mc, currentTime);

		if (activeFrameCameraFeeds.isEmpty())
			return;

		lastFrameRendered = currentTime;
		profiler.push("gameRenderer");
		profiler.push("securitycraft:frame_level");

		Level level = player.level();
		Camera camera = mc.gameRenderer.getMainCamera();
		Entity oldCamEntity = mc.cameraEntity;
		Window window = mc.getWindow();
		int oldWidth = window.getWidth();
		int oldHeight = window.getHeight();
		List<RenderChunkInfo> oldVisibleSections = mc.levelRenderer.renderChunksInFrustum.clone();
		int newFrameFeedViewDistance = getFrameFeedViewDistance(null);
		double oldX = player.getX();
		double oldXO = player.xOld;
		double oldY = player.getY();
		double oldYO = player.yOld;
		double oldZ = player.getZ();
		double oldZO = player.zOld;
		float oldXRot = player.getXRot();
		float oldXRotO = player.xRotO;
		float oldYRot = player.getYRot();
		float oldYRotO = player.yRotO;
		float oldEyeHeight = camera.eyeHeight;
		float oldEyeHeightO = camera.eyeHeightOld;
		CameraType oldCameraType = mc.options.getCameraType();
		Entity securityCamera = new Marker(EntityType.MARKER, level); //A separate entity is used instead of moving the player to allow the player to see themselves
		RenderTarget oldMainRenderTarget = mc.getMainRenderTarget();
		RenderTarget oldTranslucentTarget = mc.levelRenderer.translucentTarget;
		RenderTarget oldItemEntityTarget = mc.levelRenderer.itemEntityTarget;
		RenderTarget oldWeatherTarget = mc.levelRenderer.weatherTarget;
		PostChain oldTransparencyChain = mc.levelRenderer.transparencyChain;
		Frustum playerFrustum = getFrustum(mc); //Saved once before the loop, because the frustum changes depending on which camera is viewed

		mc.gameRenderer.setRenderBlockOutline(false);
		mc.gameRenderer.setRenderHand(false);
		mc.gameRenderer.setPanoramicMode(true);
		window.setWidth(100);
		window.setHeight(100); //Different width/height values seem to have no effect, although the ratio needs to be 1:1
		mc.options.setCameraType(CameraType.FIRST_PERSON);
		camera.eyeHeight = camera.eyeHeightOld = player.getEyeHeight(Pose.STANDING);
		//In Fabulous mode these targets are non-null and improve layer rendering, but Fabulous breaks frame capturing in too many ways to fix (e.g. resizing of these additional render targets), so it is disabled while capturing
		mc.levelRenderer.translucentTarget = null;
		mc.levelRenderer.itemEntityTarget = null;
		mc.levelRenderer.weatherTarget = null;
		mc.levelRenderer.transparencyChain = null;
		mc.renderBuffers().bufferSource().endBatch(); //Makes sure that previous world rendering is done

		try {
			for (Entry<GlobalPos, CameraFeed> cameraView : activeFrameCameraFeeds.entrySet()) {
				GlobalPos cameraPos = cameraView.getKey();

				if (!cameraPos.dimension().equals(level.dimension()))
					continue;

				BlockPos pos = cameraPos.pos();

				if (!(level.getBlockEntity(pos) instanceof SecurityCameraBlockEntity be))
					continue;

				CameraFeed feed = cameraView.getValue();

				if (!feed.hasFrameInFrustum(playerFrustum))
					continue;

				RenderTarget frameTarget = feed.renderTarget();
				Vec3 cameraEntityPos = new Vec3(pos.getX() + 0.5D, pos.getY() - player.getEyeHeight(Pose.STANDING) + 0.5D, pos.getZ() + 0.5D);
				float cameraXRot = be.getDefaultXRotation();
				float cameraYRot = be.getDefaultYRotation(be.getBlockState().getValue(SecurityCameraBlock.FACING)) + (float) Mth.lerp(partialTick, be.getOriginalCameraRotation(), be.getCameraRotation()) * Mth.RAD_TO_DEG;

				securityCamera.setPos(cameraEntityPos);
				mc.cameraEntity = securityCamera; //Don't use the setter because the post effect shouldn't be modified
				securityCamera.setXRot(cameraXRot);
				securityCamera.setYRot(cameraYRot);
				currentlyCapturedCamera = cameraPos;
				feed.applyVisibleSections(mc.levelRenderer.renderChunksInFrustum);
				profiler.push("securitycraft:discover_frame_sections");
				feed.discoverVisibleSections(cameraPos, newFrameFeedViewDistance);
				profiler.popPush("securitycraft:bind_frame_target");
				frameTarget.clear(true);
				frameTarget.bindWrite(true);
				mc.mainRenderTarget = frameTarget;
				profiler.pop();

				try {
					mc.gameRenderer.renderLevel(1.0F, 0L, new PoseStack());
				}
				catch (Exception e) {
					PlayerUtils.sendMessageToPlayer(player, Utils.localize(SCContent.FRAME.getDescriptionId()), Utils.localize("messages.securitycraft:frame.error"), ChatFormatting.RED);
					SecurityCraft.LOGGER.error("Frame feed at {} threw an exception while rendering the level. Deactivating clientside rendering for this feed", be.getBlockPos(), e);
					feed.markForRemoval();
				}

				frameTarget.unbindWrite();
				profiler.push("securitycraft:apply_frame_frustum");

				Frustum frustum = new Frustum(getFrustum(mc)).offsetToFullyIncludeCameraCube(8); //This needs the frame's newly calculated frustum, so it needs to be queried from inside the loop

				if (be.shouldRotate() || !feed.hasVisibleSections() || feed.requiresFrustumUpdate())
					feed.updateVisibleSections(frustum);

				profiler.pop();
			}
		}
		finally {
			securityCamera.discard();
			mc.cameraEntity = oldCamEntity; //Don't use the setter because the post effect shouldn't be modified
			window.setWidth(oldWidth);
			window.setHeight(oldHeight);
			mc.levelRenderer.renderChunksInFrustum.clear();
			mc.levelRenderer.renderChunksInFrustum.addAll(oldVisibleSections);
			player.setPosRaw(oldX, oldY, oldZ);
			player.xOld = player.xo = oldXO;
			player.yOld = player.yo = oldYO;
			player.zOld = player.zo = oldZO;
			player.setXRot(oldXRot);
			player.xRotO = oldXRotO;
			player.setYRot(oldYRot);
			player.yRotO = oldYRotO;
			camera.setup(level, oldCamEntity == null ? player : oldCamEntity, !mc.options.getCameraType().isFirstPerson(), mc.options.getCameraType().isMirrored(), partialTick);
			camera.eyeHeight = oldEyeHeight;
			camera.eyeHeightOld = oldEyeHeightO;
			mc.options.setCameraType(oldCameraType);
			mc.gameRenderer.setRenderBlockOutline(true);
			mc.gameRenderer.setRenderHand(true);
			mc.gameRenderer.setPanoramicMode(false);
			mc.mainRenderTarget = oldMainRenderTarget;
			mc.getMainRenderTarget().bindWrite(true);
			mc.levelRenderer.translucentTarget = oldTranslucentTarget;
			mc.levelRenderer.itemEntityTarget = oldItemEntityTarget;
			mc.levelRenderer.weatherTarget = oldWeatherTarget;
			mc.levelRenderer.transparencyChain = oldTransparencyChain;
			currentlyCapturedCamera = null;
			profiler.pop();
			profiler.pop();
		}
	}

	/** Vanilla equivalent of Forge's LevelRenderer#getFrustum. */
	private static Frustum getFrustum(Minecraft mc) {
		return mc.levelRenderer.capturedFrustum != null ? mc.levelRenderer.capturedFrustum : mc.levelRenderer.cullingFrustum;
	}

	public static void onClientTickPost() {
		if (hasFeeds()) {
			FRAME_CAMERA_FEEDS.entrySet().removeIf(e -> {
				if (e.getValue().shouldBeRemoved()) {
					e.getValue().destroy();
					return true;
				}

				return false;
			});
		}
	}

	public static Map<GlobalPos, CameraFeed> getFeedsToRender(Minecraft mc, double currentTime) {
		//+1 helps to reduce stuttering when many frames are active at once
		double feedsToRender = FRAME_CAMERA_FEEDS.size() + 1;
		double fpsCap = ConfigHandler.frameFeedFpsLimit;
		double frameInterval = 1.0D / fpsCap;
		double activeFramesPerMcFrame = Mth.ceil((fpsCap * feedsToRender) / Math.max(1, mc.getFps()));

		if (fpsCap < 260.0D) {
			Map<GlobalPos, CameraFeed> activeFrameCameraFeeds = new HashMap<>();

			for (Entry<GlobalPos, CameraFeed> cameraView : FRAME_CAMERA_FEEDS.entrySet()) {
				double timeBetweenFrames = frameInterval / feedsToRender;
				double lastActiveTime = cameraView.getValue().lastActiveTime().get();

				if (currentTime < lastActiveTime + frameInterval || currentTime < lastFrameRendered + timeBetweenFrames || activeFramesPerMcFrame-- <= 0)
					continue;

				cameraView.getValue().lastActiveTime().set(currentTime);
				activeFrameCameraFeeds.put(cameraView.getKey(), cameraView.getValue());
			}

			return activeFrameCameraFeeds;
		}
		else
			return FRAME_CAMERA_FEEDS;
	}

	public static void addFrameLink(FrameBlockEntity be, GlobalPos cameraPos) {
		CameraFeed feed = FRAME_CAMERA_FEEDS.computeIfAbsent(cameraPos, FrameFeedHandler::createFeedForCamera);

		feed.linkFrame(be);
	}

	private static CameraFeed createFeedForCamera(GlobalPos cameraPos) {
		SectionPos cameraSectionPos = SectionPos.of(cameraPos.pos());
		RenderChunkInfo startingSection = new RenderChunkInfo(CameraViewAreaExtension.rawFetch(cameraSectionPos.x(), Mth.clamp(cameraSectionPos.y(), CameraViewAreaExtension.minSectionY(), CameraViewAreaExtension.maxSectionY() - 1), cameraSectionPos.z(), true), null, 0);

		return new CameraFeed(cameraPos, startingSection);
	}

	public static void removeFrameLink(GlobalPos cameraPos, FrameBlockEntity be) {
		CameraFeed feed = FRAME_CAMERA_FEEDS.get(cameraPos);

		if (feed != null)
			feed.unlinkFrame(be);
	}

	public static void removeAllFrameLinks(GlobalPos cameraPos) {
		CameraFeed feed = FRAME_CAMERA_FEEDS.remove(cameraPos);

		if (feed != null)
			feed.destroy();
	}

	public static boolean isCapturingCamera() {
		return currentlyCapturedCamera != null;
	}

	public static boolean amIBeingCaptured(SecurityCameraBlockEntity be) {
		return isCapturingCamera() && currentlyCapturedCamera.pos().equals(be.getBlockPos());
	}

	public static boolean shouldAddChunk(ChunkPos pos, int renderDistance) {
		for (GlobalPos cameraPos : FRAME_CAMERA_FEEDS.keySet()) {
			if (pos.getChessboardDistance(new ChunkPos(cameraPos.pos())) <= (renderDistance + 1))
				return true;
		}

		return false;
	}

	public static boolean hasFeeds() {
		return !FRAME_CAMERA_FEEDS.isEmpty();
	}

	public static boolean hasFeed(GlobalPos cameraPos) {
		return FRAME_CAMERA_FEEDS.containsKey(cameraPos);
	}

	public static CameraFeed getFeed(GlobalPos cameraPos) {
		return FRAME_CAMERA_FEEDS.get(cameraPos);
	}

	public static void removeAllFeeds() {
		FRAME_CAMERA_FEEDS.values().forEach(CameraFeed::destroy);
		FRAME_CAMERA_FEEDS.clear();
	}

	public static int getFrameFeedViewDistance(FrameBlockEntity be) {
		int frameSpecificRenderDistance = be == null ? 32 : be.getChunkLoadingDistanceOption();

		return Math.min(frameSpecificRenderDistance, Math.min(ConfigHandler.frameFeedRenderDistance, Math.min(ConfigHandler.frameFeedViewDistance, Minecraft.getInstance().options.getEffectiveRenderDistance())));
	}
}
