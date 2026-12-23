package net.geforcemods.securitycraft.misc;

import net.geforcemods.securitycraft.SCContent;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

/**
 * The mod's own sound events. 1:1 with upstream SCSounds, except that Fabric has no deferred registry, so
 * {@link #register()} has to be called from the mod initializer to put the events into the sound registry.
 */
public enum SCSounds {
	ALARM("alarm"),
	CAMERAZOOMIN("camerazoomin"),
	CAMERASNAP("camerasnap"),
	TASERFIRED("taserfire"),
	ELECTRIFIED("electrified"),
	LOCK("lock"),
	PING("ping"),
	GET_ITEM("get_item");

	public final String path;
	public final ResourceLocation location;
	public final SoundEvent event;

	private SCSounds(String path) {
		this.path = path;
		location = SCContent.id(path);
		event = SoundEvent.createVariableRangeEvent(location);
	}

	public static void register() {
		for (SCSounds sound : values()) {
			Registry.register(BuiltInRegistries.SOUND_EVENT, sound.location, sound.event);
		}
	}
}
