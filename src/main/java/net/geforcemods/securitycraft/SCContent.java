package net.geforcemods.securitycraft;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.world.entity.EntityDimensions;
import net.geforcemods.securitycraft.blockentities.KeypadBlockEntity;
import net.geforcemods.securitycraft.blockentities.KeypadDoorBlockEntity;
import net.geforcemods.securitycraft.blockentities.RetinalScannerBlockEntity;
import net.geforcemods.securitycraft.blockentities.ScannerDoorBlockEntity;
import net.geforcemods.securitycraft.blockentities.ScannerTrapdoorBlockEntity;
import net.geforcemods.securitycraft.blocks.RetinalScannerBlock;
import net.geforcemods.securitycraft.blocks.ScannerDoorBlock;
import net.geforcemods.securitycraft.blocks.ScannerTrapdoorBlock;
import net.geforcemods.securitycraft.blockentities.KeycardReaderBlockEntity;
import net.geforcemods.securitycraft.blockentities.KeycardLockBlockEntity;
import net.geforcemods.securitycraft.blocks.KeycardReaderBlock;
import net.geforcemods.securitycraft.blocks.KeycardLockBlock;
import net.geforcemods.securitycraft.blocks.KeypadBlock;
import net.geforcemods.securitycraft.blocks.KeypadDoorBlock;
import net.geforcemods.securitycraft.blockentities.KeypadTrapdoorBlockEntity;
import net.geforcemods.securitycraft.blocks.KeypadTrapdoorBlock;
import net.geforcemods.securitycraft.blocks.mines.BaseFullMineBlock;
import net.geforcemods.securitycraft.blocks.mines.BrushableMineBlock;
import net.geforcemods.securitycraft.blocks.mines.CreakingHeartMineBlock;
import net.geforcemods.securitycraft.blocks.mines.DeepslateMineBlock;
import net.geforcemods.securitycraft.blocks.mines.FallingBlockMineBlock;
import net.geforcemods.securitycraft.blocks.mines.FurnaceMineBlock;
import net.geforcemods.securitycraft.blocks.mines.RedstoneOreMineBlock;
import net.geforcemods.securitycraft.blocks.reinforced.BaseReinforcedBlock;
import net.geforcemods.securitycraft.entity.BouncingBetty;
import net.geforcemods.securitycraft.entity.IMSBomb;
import net.geforcemods.securitycraft.items.BlockReinforcerItem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** Central registration. Keypad + full reinforced block set (all shapes). */
public class SCContent {
	private static final List<ItemLike> TAB_ITEMS = new ArrayList<>();
	public static final List<Block> GLASS_BLOCKS = new ArrayList<>();
	public static final List<Block> REINFORCED_BLOCKS = new ArrayList<>();
	public static final Map<String, Block> REINFORCED_BY_NAME = new HashMap<>();
	public static final List<Block> CUTOUT_BLOCKS = new ArrayList<>();
	public static final List<Block> GLASS_PANE_BLOCKS = new ArrayList<>();

	public static Block KEYPAD;
	public static net.geforcemods.securitycraft.blocks.LaserBlock LASER_BLOCK;
	public static net.geforcemods.securitycraft.blocks.LaserFieldBlock LASER_FIELD;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.LaserBlockBlockEntity> LASER_BLOCK_BLOCK_ENTITY;
	public static BlockEntityType<net.geforcemods.securitycraft.api.OwnableBlockEntity> ABSTRACT_BLOCK_ENTITY;
	public static Block REINFORCED_DOOR;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.ReinforcedDoorBlockEntity> REINFORCED_DOOR_BLOCK_ENTITY;
	public static Block KEYPAD_DOOR;
	public static BlockEntityType<KeypadDoorBlockEntity> KEYPAD_DOOR_BLOCK_ENTITY;
	public static Block KEYPAD_TRAPDOOR;
	public static BlockEntityType<KeypadTrapdoorBlockEntity> KEYPAD_TRAPDOOR_BLOCK_ENTITY;
	public static Block RETINAL_SCANNER;
	public static BlockEntityType<RetinalScannerBlockEntity> RETINAL_SCANNER_BLOCK_ENTITY;
	public static Block SCANNER_DOOR;
	public static BlockEntityType<ScannerDoorBlockEntity> SCANNER_DOOR_BLOCK_ENTITY;
	public static Block SCANNER_TRAPDOOR;
	public static BlockEntityType<ScannerTrapdoorBlockEntity> SCANNER_TRAPDOOR_BLOCK_ENTITY;
	public static Block KEYCARD_READER;
	public static BlockEntityType<KeycardReaderBlockEntity> KEYCARD_READER_BLOCK_ENTITY;
	public static Block KEYCARD_LOCK;
	public static BlockEntityType<KeycardLockBlockEntity> KEYCARD_LOCK_BLOCK_ENTITY;
	public static net.minecraft.world.inventory.MenuType<net.geforcemods.securitycraft.inventory.KeycardReaderMenu> KEYCARD_READER_MENU;
	public static net.minecraft.world.inventory.MenuType<net.geforcemods.securitycraft.inventory.KeycardHolderMenu> KEYCARD_HOLDER_MENU;
	public static Item KEYCARD_LV1;
	public static Item KEYCARD_LV2;
	public static Item KEYCARD_LV3;
	public static Item KEYCARD_LV4;
	public static Item KEYCARD_LV5;
	public static Item LIMITED_USE_KEYCARD;
	public static Item KEYCARD_HOLDER;
	public static net.minecraft.core.component.DataComponentType<net.geforcemods.securitycraft.components.KeycardData> KEYCARD_DATA;
	public static net.minecraft.core.component.DataComponentType<net.geforcemods.securitycraft.components.KeycardHolderData> KEYCARD_HOLDER_DATA;
	public static net.geforcemods.securitycraft.blocks.ElectrifiedIronFenceBlock ELECTRIFIED_IRON_FENCE;
	public static net.geforcemods.securitycraft.blocks.ElectrifiedIronFenceGateBlock ELECTRIFIED_IRON_FENCE_GATE;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.ElectrifiedFenceAndGateBlockEntity> ELECTRIFIED_FENCE_AND_GATE_BLOCK_ENTITY;
	public static Item UNIVERSAL_OWNER_CHANGER;
	public static Item UNIVERSAL_KEY_CHANGER;
	public static Item CODEBREAKER;
	public static net.minecraft.core.component.DataComponentType<Long> CODEBREAKER_LAST_USED;
	public static net.minecraft.core.component.DataComponentType<net.geforcemods.securitycraft.components.CodebreakerData> CODEBREAKER_DATA;
	/** Chance of a codebreaker to break a code, overriding the config. Negative values disable the codebreaker. */
	public static net.minecraft.core.component.DataComponentType<Double> SUCCESS_CHANCE;
	public static Item SC_MANUAL;
	/** The secret sign items, in registration order, for the creative tab. */
	public static final List<ItemLike> SECRET_SIGN_ITEMS = new ArrayList<>();
	public static Block SECRET_OAK_SIGN;
	public static Block SECRET_OAK_WALL_SIGN;
	public static Block SECRET_OAK_HANGING_SIGN;
	public static Block SECRET_OAK_WALL_HANGING_SIGN;
	public static Block SECRET_SPRUCE_SIGN;
	public static Block SECRET_SPRUCE_WALL_SIGN;
	public static Block SECRET_SPRUCE_HANGING_SIGN;
	public static Block SECRET_SPRUCE_WALL_HANGING_SIGN;
	public static Block SECRET_BIRCH_SIGN;
	public static Block SECRET_BIRCH_WALL_SIGN;
	public static Block SECRET_BIRCH_HANGING_SIGN;
	public static Block SECRET_BIRCH_WALL_HANGING_SIGN;
	public static Block SECRET_JUNGLE_SIGN;
	public static Block SECRET_JUNGLE_WALL_SIGN;
	public static Block SECRET_JUNGLE_HANGING_SIGN;
	public static Block SECRET_JUNGLE_WALL_HANGING_SIGN;
	public static Block SECRET_ACACIA_SIGN;
	public static Block SECRET_ACACIA_WALL_SIGN;
	public static Block SECRET_ACACIA_HANGING_SIGN;
	public static Block SECRET_ACACIA_WALL_HANGING_SIGN;
	public static Block SECRET_DARK_OAK_SIGN;
	public static Block SECRET_DARK_OAK_WALL_SIGN;
	public static Block SECRET_DARK_OAK_HANGING_SIGN;
	public static Block SECRET_DARK_OAK_WALL_HANGING_SIGN;
	public static Block SECRET_MANGROVE_SIGN;
	public static Block SECRET_MANGROVE_WALL_SIGN;
	public static Block SECRET_MANGROVE_HANGING_SIGN;
	public static Block SECRET_MANGROVE_WALL_HANGING_SIGN;
	public static Block SECRET_CHERRY_SIGN;
	public static Block SECRET_CHERRY_WALL_SIGN;
	public static Block SECRET_CHERRY_HANGING_SIGN;
	public static Block SECRET_CHERRY_WALL_HANGING_SIGN;
	public static Block SECRET_PALE_OAK_SIGN;
	public static Block SECRET_PALE_OAK_WALL_SIGN;
	public static Block SECRET_PALE_OAK_HANGING_SIGN;
	public static Block SECRET_PALE_OAK_WALL_HANGING_SIGN;
	public static Block SECRET_BAMBOO_SIGN;
	public static Block SECRET_BAMBOO_WALL_SIGN;
	public static Block SECRET_BAMBOO_HANGING_SIGN;
	public static Block SECRET_BAMBOO_WALL_HANGING_SIGN;
	public static Block SECRET_CRIMSON_SIGN;
	public static Block SECRET_CRIMSON_WALL_SIGN;
	public static Block SECRET_CRIMSON_HANGING_SIGN;
	public static Block SECRET_CRIMSON_WALL_HANGING_SIGN;
	public static Block SECRET_WARPED_SIGN;
	public static Block SECRET_WARPED_WALL_SIGN;
	public static Block SECRET_WARPED_HANGING_SIGN;
	public static Block SECRET_WARPED_WALL_HANGING_SIGN;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.SecretSignBlockEntity> SECRET_SIGN_BLOCK_ENTITY;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.SecretHangingSignBlockEntity> SECRET_HANGING_SIGN_BLOCK_ENTITY;
	public static Item CRYSTAL_QUARTZ_ITEM;
	public static Block CRYSTAL_QUARTZ;
	public static Block SMOOTH_CRYSTAL_QUARTZ;
	public static Block CHISELED_CRYSTAL_QUARTZ;
	public static Block CRYSTAL_QUARTZ_BRICKS;
	public static Block CRYSTAL_QUARTZ_PILLAR;
	public static Block CRYSTAL_QUARTZ_STAIRS;
	public static Block CRYSTAL_QUARTZ_SLAB;
	public static Block SMOOTH_CRYSTAL_QUARTZ_STAIRS;
	public static Block SMOOTH_CRYSTAL_QUARTZ_SLAB;
	public static net.minecraft.world.level.material.FlowingFluid FAKE_WATER;
	public static net.minecraft.world.level.material.FlowingFluid FAKE_LAVA;
	public static Block FAKE_WATER_BLOCK;
	public static Block FAKE_LAVA_BLOCK;
	public static Item FAKE_WATER_BUCKET;
	public static Item FAKE_LAVA_BUCKET;
	public static Item UNIVERSAL_BLOCK_MODIFIER;
	public static net.geforcemods.securitycraft.blocks.KeyPanelBlock KEY_PANEL;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.KeyPanelBlockEntity> KEY_PANEL_BLOCK_ENTITY;
	public static Item KEY_PANEL_ITEM;
	public static net.geforcemods.securitycraft.blocks.FrameBlock FRAME;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.FrameBlockEntity> FRAME_BLOCK_ENTITY;
	public static net.geforcemods.securitycraft.items.ModuleItem REDSTONE_MODULE;
	public static net.geforcemods.securitycraft.items.ModuleItem ALLOWLIST_MODULE;
	public static net.geforcemods.securitycraft.items.ModuleItem DENYLIST_MODULE;
	public static net.geforcemods.securitycraft.items.ModuleItem HARMING_MODULE;
	public static net.geforcemods.securitycraft.items.ModuleItem SMART_MODULE;
	public static net.geforcemods.securitycraft.items.ModuleItem STORAGE_MODULE;
	public static net.geforcemods.securitycraft.items.ModuleItem DISGUISE_MODULE;
	public static net.geforcemods.securitycraft.items.ModuleItem SPEED_MODULE;
	public static net.minecraft.core.component.DataComponentType<net.geforcemods.securitycraft.components.ListModuleData> LIST_MODULE_DATA;
	public static Item LENS;
	public static Item UNIVERSAL_BLOCK_REINFORCER_LVL1;
	public static Item UNIVERSAL_BLOCK_REINFORCER_LVL2;
	public static Item UNIVERSAL_BLOCK_REINFORCER_LVL3;
	public static Item UNIVERSAL_BLOCK_REMOVER;
	public static BlockEntityType<KeypadBlockEntity> KEYPAD_BLOCK_ENTITY;
	public static Block REINFORCED_PISTON;
	public static Block REINFORCED_STICKY_PISTON;
	public static Block REINFORCED_PISTON_HEAD;
	public static Block REINFORCED_MOVING_PISTON;
	public static Block REINFORCED_CAULDRON;
	public static Block REINFORCED_WATER_CAULDRON;
	public static Block REINFORCED_LAVA_CAULDRON;
	public static Block REINFORCED_POWDER_SNOW_CAULDRON;
	public static Block REINFORCED_LECTERN;
	public static Block REINFORCED_CHISELED_BOOKSHELF;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.ReinforcedPistonMovingBlockEntity> REINFORCED_MOVING_PISTON_BLOCK_ENTITY;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.ReinforcedCauldronBlockEntity> REINFORCED_CAULDRON_BLOCK_ENTITY;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.ReinforcedLecternBlockEntity> REINFORCED_LECTERN_BLOCK_ENTITY;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.ReinforcedChiseledBookshelfBlockEntity> REINFORCED_CHISELED_BOOKSHELF_BLOCK_ENTITY;
	public static net.minecraft.world.inventory.MenuType<net.geforcemods.securitycraft.inventory.ReinforcedLecternMenu> REINFORCED_LECTERN_MENU;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.ReinforcedHopperBlockEntity> REINFORCED_HOPPER_BLOCK_ENTITY;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.ReinforcedDispenserBlockEntity> REINFORCED_DISPENSER_BLOCK_ENTITY;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.ReinforcedDropperBlockEntity> REINFORCED_DROPPER_BLOCK_ENTITY;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.ReinforcedObserverBlockEntity> REINFORCED_OBSERVER_BLOCK_ENTITY;
	public static Block KEYPAD_CHEST;
	public static Block KEYPAD_BARREL;
	public static Block KEYPAD_FURNACE;
	public static Block KEYPAD_SMOKER;
	public static Block KEYPAD_BLAST_FURNACE;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.KeypadChestBlockEntity> KEYPAD_CHEST_BLOCK_ENTITY;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.KeypadBarrelBlockEntity> KEYPAD_BARREL_BLOCK_ENTITY;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.KeypadFurnaceBlockEntity> KEYPAD_FURNACE_BLOCK_ENTITY;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.KeypadSmokerBlockEntity> KEYPAD_SMOKER_BLOCK_ENTITY;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.KeypadBlastFurnaceBlockEntity> KEYPAD_BLAST_FURNACE_BLOCK_ENTITY;
	public static net.minecraft.world.inventory.MenuType<net.geforcemods.securitycraft.inventory.KeypadFurnaceMenu> KEYPAD_FURNACE_MENU;
	public static net.minecraft.world.inventory.MenuType<net.geforcemods.securitycraft.inventory.KeypadSmokerMenu> KEYPAD_SMOKER_MENU;
	public static net.minecraft.world.inventory.MenuType<net.geforcemods.securitycraft.inventory.KeypadBlastFurnaceMenu> KEYPAD_BLAST_FURNACE_MENU;

	//explosives
	public static net.geforcemods.securitycraft.blocks.PortableRadarBlock PORTABLE_RADAR;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.PortableRadarBlockEntity> PORTABLE_RADAR_BLOCK_ENTITY;
	public static Block MINE;
	public static Block BOUNCING_BETTY;
	public static Block CLAYMORE;
	public static Block IMS;
	public static Block TRACK_MINE;
	public static Block STONE_MINE;
	public static Block DEEPSLATE_MINE;
	public static Block COBBLED_DEEPSLATE_MINE;
	public static Block DIRT_MINE;
	public static Block COBBLESTONE_MINE;
	public static Block SAND_MINE;
	public static Block GRAVEL_MINE;
	public static Block NETHERRACK_MINE;
	public static Block END_STONE_MINE;
	public static Block COAL_MINE;
	public static Block DEEPSLATE_COAL_MINE;
	public static Block IRON_MINE;
	public static Block DEEPSLATE_IRON_MINE;
	public static Block GOLD_MINE;
	public static Block DEEPSLATE_GOLD_MINE;
	public static Block COPPER_MINE;
	public static Block DEEPSLATE_COPPER_MINE;
	public static Block REDSTONE_MINE;
	public static Block DEEPSLATE_REDSTONE_MINE;
	public static Block EMERALD_MINE;
	public static Block DEEPSLATE_EMERALD_MINE;
	public static Block LAPIS_MINE;
	public static Block DEEPSLATE_LAPIS_MINE;
	public static Block DIAMOND_MINE;
	public static Block DEEPSLATE_DIAMOND_MINE;
	public static Block NETHER_GOLD_MINE;
	public static Block QUARTZ_MINE;
	public static Block ANCIENT_DEBRIS_MINE;
	public static Block GILDED_BLACKSTONE_MINE;
	public static Block FURNACE_MINE;
	public static Block SMOKER_MINE;
	public static Block BLAST_FURNACE_MINE;
	public static Block SUSPICIOUS_SAND_MINE;
	public static Block SUSPICIOUS_GRAVEL_MINE;
	public static Block CREAKING_HEART_MINE;
	public static Block REINFORCED_PALE_MOSS_CARPET;
	public static Item ANCIENT_DEBRIS_MINE_ITEM;
	public static Item MINE_REMOTE_ACCESS_TOOL;
	public static Item WIRE_CUTTERS;
	public static net.minecraft.core.component.DataComponentType<net.geforcemods.securitycraft.components.GlobalPositions> BOUND_MINES;
	public static Block MOTION_ACTIVATED_LIGHT;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.MotionActivatedLightBlockEntity> MOTION_LIGHT_BLOCK_ENTITY;
	public static Block SECURITY_CAMERA;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.SecurityCameraBlockEntity> SECURITY_CAMERA_BLOCK_ENTITY;
	public static EntityType<net.geforcemods.securitycraft.entity.camera.SecurityCamera> SECURITY_CAMERA_ENTITY;
	public static Item SECURITY_CAMERA_ITEM;
	public static Item CAMERA_MONITOR;
	public static Block ALARM;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.AlarmBlockEntity> ALARM_BLOCK_ENTITY;
	public static Block PANIC_BUTTON;
	public static Block USERNAME_LOGGER;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.UsernameLoggerBlockEntity> USERNAME_LOGGER_BLOCK_ENTITY;
	public static Block BLOCK_CHANGE_DETECTOR;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.BlockChangeDetectorBlockEntity> BLOCK_CHANGE_DETECTOR_BLOCK_ENTITY;
	public static net.minecraft.world.inventory.MenuType<net.geforcemods.securitycraft.inventory.BlockChangeDetectorMenu> BLOCK_CHANGE_DETECTOR_MENU;
	public static Block PROJECTOR;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.ProjectorBlockEntity> PROJECTOR_BLOCK_ENTITY;
	public static net.minecraft.world.inventory.MenuType<net.geforcemods.securitycraft.inventory.ProjectorMenu> PROJECTOR_MENU;
	public static Block SECURE_TRADING_STATION;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.SecureTradingStationBlockEntity> SECURE_TRADING_STATION_BLOCK_ENTITY;
	public static net.minecraft.world.inventory.MenuType<net.geforcemods.securitycraft.inventory.SecureTradingStationMenu> SECURE_TRADING_STATION_MENU;
	public static net.minecraft.core.component.DataComponentType<net.geforcemods.securitycraft.components.SavedBlockState> SAVED_BLOCK_STATE;
	public static net.minecraft.core.component.DataComponentType<net.geforcemods.securitycraft.components.NamedPositions> BOUND_CAMERAS;
	public static RecipeSerializer<net.geforcemods.securitycraft.recipe.CopyPositionComponentItemRecipe<net.geforcemods.securitycraft.components.NamedPositions>> COPY_CAMERA_MONITOR_RECIPE_SERIALIZER;

	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.MineBlockEntity> MINE_BLOCK_ENTITY;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.BouncingBettyBlockEntity> BOUNCING_BETTY_BLOCK_ENTITY;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.ClaymoreBlockEntity> CLAYMORE_BLOCK_ENTITY;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.IMSBlockEntity> IMS_BLOCK_ENTITY;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.TrackMineBlockEntity> TRACK_MINE_BLOCK_ENTITY;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.BrushableMineBlockEntity> BRUSHABLE_MINE_BLOCK_ENTITY;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.CreakingHeartMineBlockEntity> CREAKING_HEART_MINE_BLOCK_ENTITY;
	public static EntityType<BouncingBetty> BOUNCING_BETTY_ENTITY;
	public static EntityType<IMSBomb> IMS_BOMB_ENTITY;
	public static net.minecraft.world.inventory.MenuType<net.geforcemods.securitycraft.inventory.SingleLensMenu> SINGLE_LENS_MENU;
	public static RecipeSerializer<? extends net.minecraft.world.item.crafting.CustomRecipe> COPY_MINE_REMOTE_ACCESS_TOOL_RECIPE_SERIALIZER;
	public static net.minecraft.world.inventory.MenuType<net.geforcemods.securitycraft.inventory.CustomizeBlockMenu> CUSTOMIZE_BLOCK_MENU;

	public static final ResourceKey<CreativeModeTab> TAB_KEY = ResourceKey.create(Registries.CREATIVE_MODE_TAB, id("general"));

	public static net.minecraft.core.component.DataComponentType<net.minecraft.util.Unit> UNREINFORCING;
	public static RecipeSerializer<? extends net.minecraft.world.item.crafting.CustomRecipe> BLOCK_REINFORCING_SERIALIZER;
	public static RecipeSerializer<? extends net.minecraft.world.item.crafting.CustomRecipe> BLOCK_UNREINFORCING_SERIALIZER;
	public static RecipeSerializer<? extends net.minecraft.world.item.crafting.CustomRecipe> LIMITED_USE_KEYCARD_RECIPE_SERIALIZER;
	public static net.minecraft.world.inventory.MenuType<net.geforcemods.securitycraft.inventory.BlockReinforcerMenu> BLOCK_REINFORCER_MENU;
	public static net.minecraft.world.inventory.MenuType<net.geforcemods.securitycraft.inventory.LaserBlockMenu> LASER_BLOCK_MENU;
	public static net.minecraft.world.inventory.MenuType<net.geforcemods.securitycraft.inventory.DisguiseModuleMenu> DISGUISE_MODULE_MENU;
	public static net.minecraft.network.syncher.EntityDataSerializer<net.geforcemods.securitycraft.api.Owner> OWNER_SERIALIZER;
	public static com.mojang.serialization.MapCodec<net.geforcemods.securitycraft.misc.BlockEntityNBTCondition> BLOCK_ENTITY_NBT_LOOT_CONDITION;
	public static net.minecraft.core.particles.SimpleParticleType FLOOR_TRAP_CLOUD;
	public static net.geforcemods.securitycraft.blocks.CageTrapBlock CAGE_TRAP;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.CageTrapBlockEntity> CAGE_TRAP_BLOCK_ENTITY;
	public static net.geforcemods.securitycraft.blocks.FloorTrapBlock FLOOR_TRAP;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.FloorTrapBlockEntity> FLOOR_TRAP_BLOCK_ENTITY;
	public static net.geforcemods.securitycraft.blocks.InventoryScannerBlock INVENTORY_SCANNER;
	public static net.geforcemods.securitycraft.blocks.InventoryScannerFieldBlock INVENTORY_SCANNER_FIELD;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.InventoryScannerBlockEntity> INVENTORY_SCANNER_BLOCK_ENTITY;
	public static net.minecraft.world.inventory.MenuType<net.geforcemods.securitycraft.inventory.InventoryScannerMenu> INVENTORY_SCANNER_MENU;
	public static net.geforcemods.securitycraft.blocks.ProtectoBlock PROTECTO;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.ProtectoBlockEntity> PROTECTO_BLOCK_ENTITY;
	public static net.geforcemods.securitycraft.blocks.reinforced.ReinforcedIronBarsBlock REINFORCED_IRON_BARS;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.ReinforcedIronBarsBlockEntity> REINFORCED_IRON_BARS_BLOCK_ENTITY;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.ReinforcedShelfBlockEntity> REINFORCED_SHELF_BLOCK_ENTITY;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.ReinforcedPotentSulfurBlockEntity> REINFORCED_POTENT_SULFUR_BLOCK_ENTITY;
	public static net.geforcemods.securitycraft.blocks.reinforced.HorizontalReinforcedIronBars HORIZONTAL_REINFORCED_IRON_BARS;
	public static net.geforcemods.securitycraft.blocks.RiftStabilizerBlock RIFT_STABILIZER;
	public static Item RIFT_STABILIZER_ITEM;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.RiftStabilizerBlockEntity> RIFT_STABILIZER_BLOCK_ENTITY;
	public static net.geforcemods.securitycraft.blocks.TrophySystemBlock TROPHY_SYSTEM;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.TrophySystemBlockEntity> TROPHY_SYSTEM_BLOCK_ENTITY;
	public static net.minecraft.world.inventory.MenuType<net.geforcemods.securitycraft.inventory.TrophySystemMenu> TROPHY_SYSTEM_MENU;
	public static net.minecraft.core.component.DataComponentType<net.geforcemods.securitycraft.components.NamedPositions> BOUND_SENTRIES;
	public static RecipeSerializer<? extends net.minecraft.world.item.crafting.CustomRecipe> COPY_SENTRY_REMOTE_ACCESS_TOOL_RECIPE_SERIALIZER;
	public static net.geforcemods.securitycraft.blocks.SometimesVisibleBlock SENTRY_DISGUISE;
	public static BlockEntityType<net.geforcemods.securitycraft.blockentities.DisguisableBlockEntity> DISGUISABLE_BLOCK_ENTITY;
	public static Item SENTRY;
	public static Item REMOTE_ACCESS_SENTRY;
	public static Item TASER;
	public static Item TASER_POWERED;
	public static EntityType<net.geforcemods.securitycraft.entity.sentry.Sentry> SENTRY_ENTITY;
	public static EntityType<net.geforcemods.securitycraft.entity.sentry.Bullet> BULLET_ENTITY;

	/**
	 * The reinforced blocks whose properties are copied straight off their vanilla counterpart, the way upstream's
	 * {@code reinforcedBlock(name, vanillaBlock, ...)} does it, instead of being spelled out by shape the way the
	 * {@link #REINFORCED} table above does.
	 */
	private static final Object[][] REINFORCED_COPIES = {
			{"reinforced_white_carpet", Blocks.CARPET.pick(DyeColor.WHITE), "carpet"},
			{"reinforced_orange_carpet", Blocks.CARPET.pick(DyeColor.ORANGE), "carpet"},
			{"reinforced_magenta_carpet", Blocks.CARPET.pick(DyeColor.MAGENTA), "carpet"},
			{"reinforced_light_blue_carpet", Blocks.CARPET.pick(DyeColor.LIGHT_BLUE), "carpet"},
			{"reinforced_yellow_carpet", Blocks.CARPET.pick(DyeColor.YELLOW), "carpet"},
			{"reinforced_lime_carpet", Blocks.CARPET.pick(DyeColor.LIME), "carpet"},
			{"reinforced_pink_carpet", Blocks.CARPET.pick(DyeColor.PINK), "carpet"},
			{"reinforced_gray_carpet", Blocks.CARPET.pick(DyeColor.GRAY), "carpet"},
			{"reinforced_light_gray_carpet", Blocks.CARPET.pick(DyeColor.LIGHT_GRAY), "carpet"},
			{"reinforced_cyan_carpet", Blocks.CARPET.pick(DyeColor.CYAN), "carpet"},
			{"reinforced_purple_carpet", Blocks.CARPET.pick(DyeColor.PURPLE), "carpet"},
			{"reinforced_blue_carpet", Blocks.CARPET.pick(DyeColor.BLUE), "carpet"},
			{"reinforced_brown_carpet", Blocks.CARPET.pick(DyeColor.BROWN), "carpet"},
			{"reinforced_green_carpet", Blocks.CARPET.pick(DyeColor.GREEN), "carpet"},
			{"reinforced_red_carpet", Blocks.CARPET.pick(DyeColor.RED), "carpet"},
			{"reinforced_black_carpet", Blocks.CARPET.pick(DyeColor.BLACK), "carpet"},
			{"reinforced_moss_carpet", Blocks.MOSS_CARPET, "carpet"},
			{"reinforced_pale_moss_carpet", Blocks.PALE_MOSS_CARPET, "mossy_carpet"},
			{"reinforced_white_glazed_terracotta", Blocks.GLAZED_TERRACOTTA.pick(DyeColor.WHITE), "glazed_terracotta"},
			{"reinforced_orange_glazed_terracotta", Blocks.GLAZED_TERRACOTTA.pick(DyeColor.ORANGE), "glazed_terracotta"},
			{"reinforced_magenta_glazed_terracotta", Blocks.GLAZED_TERRACOTTA.pick(DyeColor.MAGENTA), "glazed_terracotta"},
			{"reinforced_light_blue_glazed_terracotta", Blocks.GLAZED_TERRACOTTA.pick(DyeColor.LIGHT_BLUE), "glazed_terracotta"},
			{"reinforced_yellow_glazed_terracotta", Blocks.GLAZED_TERRACOTTA.pick(DyeColor.YELLOW), "glazed_terracotta"},
			{"reinforced_lime_glazed_terracotta", Blocks.GLAZED_TERRACOTTA.pick(DyeColor.LIME), "glazed_terracotta"},
			{"reinforced_pink_glazed_terracotta", Blocks.GLAZED_TERRACOTTA.pick(DyeColor.PINK), "glazed_terracotta"},
			{"reinforced_gray_glazed_terracotta", Blocks.GLAZED_TERRACOTTA.pick(DyeColor.GRAY), "glazed_terracotta"},
			{"reinforced_light_gray_glazed_terracotta", Blocks.GLAZED_TERRACOTTA.pick(DyeColor.LIGHT_GRAY), "glazed_terracotta"},
			{"reinforced_cyan_glazed_terracotta", Blocks.GLAZED_TERRACOTTA.pick(DyeColor.CYAN), "glazed_terracotta"},
			{"reinforced_purple_glazed_terracotta", Blocks.GLAZED_TERRACOTTA.pick(DyeColor.PURPLE), "glazed_terracotta"},
			{"reinforced_blue_glazed_terracotta", Blocks.GLAZED_TERRACOTTA.pick(DyeColor.BLUE), "glazed_terracotta"},
			{"reinforced_brown_glazed_terracotta", Blocks.GLAZED_TERRACOTTA.pick(DyeColor.BROWN), "glazed_terracotta"},
			{"reinforced_green_glazed_terracotta", Blocks.GLAZED_TERRACOTTA.pick(DyeColor.GREEN), "glazed_terracotta"},
			{"reinforced_red_glazed_terracotta", Blocks.GLAZED_TERRACOTTA.pick(DyeColor.RED), "glazed_terracotta"},
			{"reinforced_black_glazed_terracotta", Blocks.GLAZED_TERRACOTTA.pick(DyeColor.BLACK), "glazed_terracotta"},
			{"reinforced_bookshelf", Blocks.BOOKSHELF, "cube"},
			{"reinforced_sea_lantern", Blocks.SEA_LANTERN, "cube"},
			{"reinforced_redstone_lamp", Blocks.REDSTONE_LAMP, "redstone_lamp"},
			{"reinforced_grass_block", Blocks.GRASS_BLOCK, "grass_block"},
			{"reinforced_podzol", Blocks.PODZOL, "snowy_dirt"},
			{"reinforced_mycelium", Blocks.MYCELIUM, "snowy_dirt"},
			{"reinforced_cobweb", Blocks.COBWEB, "cobweb"},
			{"reinforced_chain", Blocks.IRON_CHAIN, "chain"},
			{"reinforced_end_rod", Blocks.END_ROD, "end_rod"},
			{"reinforced_lantern", Blocks.LANTERN, "lantern"},
			{"reinforced_soul_lantern", Blocks.SOUL_LANTERN, "lantern"},
			{"reinforced_ladder", Blocks.LADDER, "ladder"},
			{"reinforced_scaffolding", Blocks.SCAFFOLDING, "scaffolding"},
			{"reinforced_lever", Blocks.LEVER, "lever"},
			{"reinforced_copper_bars", Blocks.COPPER_BARS.weathering().unaffected(), "pane"},
			{"reinforced_exposed_copper_bars", Blocks.COPPER_BARS.weathering().exposed(), "pane"},
			{"reinforced_weathered_copper_bars", Blocks.COPPER_BARS.weathering().weathered(), "pane"},
			{"reinforced_oxidized_copper_bars", Blocks.COPPER_BARS.weathering().oxidized(), "pane"},
			{"reinforced_copper_chain", Blocks.COPPER_CHAIN.weathering().unaffected(), "chain"},
			{"reinforced_exposed_copper_chain", Blocks.COPPER_CHAIN.weathering().exposed(), "chain"},
			{"reinforced_weathered_copper_chain", Blocks.COPPER_CHAIN.weathering().weathered(), "chain"},
			{"reinforced_oxidized_copper_chain", Blocks.COPPER_CHAIN.weathering().oxidized(), "chain"},
			{"reinforced_copper_lantern", Blocks.COPPER_LANTERN.weathering().unaffected(), "lantern"},
			{"reinforced_exposed_copper_lantern", Blocks.COPPER_LANTERN.weathering().exposed(), "lantern"},
			{"reinforced_weathered_copper_lantern", Blocks.COPPER_LANTERN.weathering().weathered(), "lantern"},
			{"reinforced_oxidized_copper_lantern", Blocks.COPPER_LANTERN.weathering().oxidized(), "lantern"},
			{"reinforced_sulfur", Blocks.SULFUR, "cube"},
			{"reinforced_sulfur_slab", Blocks.SULFUR_SLAB, "slab"},
			{"reinforced_sulfur_stairs", Blocks.SULFUR_STAIRS, "stairs"},
			{"reinforced_sulfur_wall", Blocks.SULFUR_WALL, "wall"},
			{"reinforced_polished_sulfur", Blocks.POLISHED_SULFUR, "cube"},
			{"reinforced_polished_sulfur_slab", Blocks.POLISHED_SULFUR_SLAB, "slab"},
			{"reinforced_polished_sulfur_stairs", Blocks.POLISHED_SULFUR_STAIRS, "stairs"},
			{"reinforced_polished_sulfur_wall", Blocks.POLISHED_SULFUR_WALL, "wall"},
			{"reinforced_sulfur_bricks", Blocks.SULFUR_BRICKS, "cube"},
			{"reinforced_sulfur_brick_slab", Blocks.SULFUR_BRICK_SLAB, "slab"},
			{"reinforced_sulfur_brick_stairs", Blocks.SULFUR_BRICK_STAIRS, "stairs"},
			{"reinforced_sulfur_brick_wall", Blocks.SULFUR_BRICK_WALL, "wall"},
			{"reinforced_chiseled_sulfur", Blocks.CHISELED_SULFUR, "cube"},
			{"reinforced_cinnabar", Blocks.CINNABAR, "cube"},
			{"reinforced_cinnabar_slab", Blocks.CINNABAR_SLAB, "slab"},
			{"reinforced_cinnabar_stairs", Blocks.CINNABAR_STAIRS, "stairs"},
			{"reinforced_cinnabar_wall", Blocks.CINNABAR_WALL, "wall"},
			{"reinforced_polished_cinnabar", Blocks.POLISHED_CINNABAR, "cube"},
			{"reinforced_polished_cinnabar_slab", Blocks.POLISHED_CINNABAR_SLAB, "slab"},
			{"reinforced_polished_cinnabar_stairs", Blocks.POLISHED_CINNABAR_STAIRS, "stairs"},
			{"reinforced_polished_cinnabar_wall", Blocks.POLISHED_CINNABAR_WALL, "wall"},
			{"reinforced_cinnabar_bricks", Blocks.CINNABAR_BRICKS, "cube"},
			{"reinforced_cinnabar_brick_slab", Blocks.CINNABAR_BRICK_SLAB, "slab"},
			{"reinforced_cinnabar_brick_stairs", Blocks.CINNABAR_BRICK_STAIRS, "stairs"},
			{"reinforced_cinnabar_brick_wall", Blocks.CINNABAR_BRICK_WALL, "wall"},
			{"reinforced_chiseled_cinnabar", Blocks.CHISELED_CINNABAR, "cube"},
	};

	/**
	 * The reinforced half of the crystal quartz set. It goes through the same path as {@link #REINFORCED_COPIES},
	 * copying the vanilla quartz block each one is shaped after; the cyan tint comes from {@link #crystalQuartzProps}.
	 */
	private static final Object[][] CRYSTAL_QUARTZ_REINFORCED = {
			{"reinforced_crystal_quartz_block", Blocks.QUARTZ_BLOCK, "cube"},
			{"reinforced_smooth_crystal_quartz", Blocks.SMOOTH_QUARTZ, "cube"},
			{"reinforced_chiseled_crystal_quartz_block", Blocks.CHISELED_QUARTZ_BLOCK, "cube"},
			{"reinforced_crystal_quartz_bricks", Blocks.QUARTZ_BRICKS, "cube"},
			{"reinforced_crystal_quartz_pillar", Blocks.QUARTZ_PILLAR, "pillar"},
			{"reinforced_crystal_quartz_stairs", Blocks.QUARTZ_STAIRS, "stairs"},
			{"reinforced_crystal_quartz_slab", Blocks.QUARTZ_SLAB, "slab"},
			{"reinforced_smooth_crystal_quartz_stairs", Blocks.SMOOTH_QUARTZ_STAIRS, "stairs"},
			{"reinforced_smooth_crystal_quartz_slab", Blocks.SMOOTH_QUARTZ_SLAB, "slab"}
	};

	private static final String[][] REINFORCED = {
			{"reinforced_acacia_button", "button"},
			{"reinforced_acacia_fence", "fence"},
			{"reinforced_acacia_fence_gate", "fence_gate"},
			{"reinforced_acacia_log", "pillar"},
			{"reinforced_acacia_planks", "cube"},
			{"reinforced_acacia_pressure_plate", "pressure_plate"},
			{"reinforced_acacia_slab", "slab"},
			{"reinforced_acacia_stairs", "stairs"},
			{"reinforced_acacia_wood", "pillar"},
			{"reinforced_amethyst_block", "cube"},
			{"reinforced_andesite", "cube"},
			{"reinforced_andesite_slab", "slab"},
			{"reinforced_andesite_stairs", "stairs"},
			{"reinforced_andesite_wall", "wall"},
			{"reinforced_bamboo_block", "pillar"},
			{"reinforced_bamboo_button", "button"},
			{"reinforced_bamboo_fence", "fence"},
			{"reinforced_bamboo_fence_gate", "fence_gate"},
			{"reinforced_bamboo_mosaic", "cube"},
			{"reinforced_bamboo_mosaic_slab", "slab"},
			{"reinforced_bamboo_mosaic_stairs", "stairs"},
			{"reinforced_bamboo_planks", "cube"},
			{"reinforced_bamboo_pressure_plate", "pressure_plate"},
			{"reinforced_bamboo_slab", "slab"},
			{"reinforced_bamboo_stairs", "stairs"},
			{"reinforced_basalt", "pillar"},
			{"reinforced_birch_button", "button"},
			{"reinforced_birch_fence", "fence"},
			{"reinforced_birch_fence_gate", "fence_gate"},
			{"reinforced_birch_log", "pillar"},
			{"reinforced_birch_planks", "cube"},
			{"reinforced_birch_pressure_plate", "pressure_plate"},
			{"reinforced_birch_slab", "slab"},
			{"reinforced_birch_stairs", "stairs"},
			{"reinforced_birch_wood", "pillar"},
			{"reinforced_black_concrete", "cube"},
			{"reinforced_black_stained_glass", "glass"},
			{"reinforced_black_stained_glass_pane", "pane"},
			{"reinforced_black_terracotta", "cube"},
			{"reinforced_black_wool", "cube"},
			{"reinforced_blackstone", "cube"},
			{"reinforced_blackstone_slab", "slab"},
			{"reinforced_blackstone_stairs", "stairs"},
			{"reinforced_blackstone_wall", "wall"},
			{"reinforced_blue_concrete", "cube"},
			{"reinforced_blue_ice", "cube"},
			{"reinforced_blue_stained_glass", "glass"},
			{"reinforced_blue_stained_glass_pane", "pane"},
			{"reinforced_blue_terracotta", "cube"},
			{"reinforced_blue_wool", "cube"},
			{"reinforced_bone_block", "pillar"},
			{"reinforced_brick_slab", "slab"},
			{"reinforced_brick_stairs", "stairs"},
			{"reinforced_brick_wall", "wall"},
			{"reinforced_bricks", "cube"},
			{"reinforced_brown_concrete", "cube"},
			{"reinforced_brown_stained_glass", "glass"},
			{"reinforced_brown_stained_glass_pane", "pane"},
			{"reinforced_brown_terracotta", "cube"},
			{"reinforced_brown_wool", "cube"},
			{"reinforced_calcite", "cube"},
			{"reinforced_cherry_button", "button"},
			{"reinforced_cherry_fence", "fence"},
			{"reinforced_cherry_fence_gate", "fence_gate"},
			{"reinforced_cherry_log", "pillar"},
			{"reinforced_cherry_planks", "cube"},
			{"reinforced_cherry_pressure_plate", "pressure_plate"},
			{"reinforced_cherry_slab", "slab"},
			{"reinforced_cherry_stairs", "stairs"},
			{"reinforced_cherry_wood", "pillar"},
			{"reinforced_chiseled_copper", "cube"},
			{"reinforced_chiseled_deepslate", "cube"},
			{"reinforced_chiseled_nether_bricks", "cube"},
			{"reinforced_chiseled_polished_blackstone", "cube"},
			{"reinforced_chiseled_quartz_block", "cube"},
			{"reinforced_chiseled_red_sandstone", "cube"},
			{"reinforced_chiseled_sandstone", "cube"},
			{"reinforced_chiseled_stone_bricks", "cube"},
			{"reinforced_chiseled_tuff", "cube"},
			{"reinforced_chiseled_tuff_bricks", "cube"},
			{"reinforced_clay", "cube"},
			{"reinforced_coal_block", "cube"},
			{"reinforced_coarse_dirt", "cube"},
			{"reinforced_cobbled_deepslate", "cube"},
			{"reinforced_cobbled_deepslate_slab", "slab"},
			{"reinforced_cobbled_deepslate_stairs", "stairs"},
			{"reinforced_cobbled_deepslate_wall", "wall"},
			{"reinforced_cobblestone", "cube"},
			{"reinforced_cobblestone_slab", "slab"},
			{"reinforced_cobblestone_stairs", "stairs"},
			{"reinforced_cobblestone_wall", "wall"},
			{"reinforced_copper_block", "cube"},
			{"reinforced_cracked_deepslate_bricks", "cube"},
			{"reinforced_cracked_deepslate_tiles", "cube"},
			{"reinforced_cracked_nether_bricks", "cube"},
			{"reinforced_cracked_polished_blackstone_bricks", "cube"},
			{"reinforced_cracked_stone_bricks", "cube"},
			{"reinforced_crimson_button", "button"},
			{"reinforced_crimson_fence", "fence"},
			{"reinforced_crimson_fence_gate", "fence_gate"},
			{"reinforced_crimson_hyphae", "pillar"},
			{"reinforced_crimson_nylium", "cube"},
			{"reinforced_crimson_planks", "cube"},
			{"reinforced_crimson_pressure_plate", "pressure_plate"},
			{"reinforced_crimson_slab", "slab"},
			{"reinforced_crimson_stairs", "stairs"},
			{"reinforced_crimson_stem", "pillar"},
			{"reinforced_crying_obsidian", "cube"},
			{"reinforced_cut_copper", "cube"},
			{"reinforced_cut_copper_slab", "slab"},
			{"reinforced_cut_copper_stairs", "stairs"},
			{"reinforced_cut_red_sandstone", "cube"},
			{"reinforced_cut_red_sandstone_slab", "slab"},
			{"reinforced_cut_sandstone", "cube"},
			{"reinforced_cut_sandstone_slab", "slab"},
			{"reinforced_cyan_concrete", "cube"},
			{"reinforced_cyan_stained_glass", "glass"},
			{"reinforced_cyan_stained_glass_pane", "pane"},
			{"reinforced_cyan_terracotta", "cube"},
			{"reinforced_cyan_wool", "cube"},
			{"reinforced_dark_oak_button", "button"},
			{"reinforced_dark_oak_fence", "fence"},
			{"reinforced_dark_oak_fence_gate", "fence_gate"},
			{"reinforced_dark_oak_log", "pillar"},
			{"reinforced_dark_oak_planks", "cube"},
			{"reinforced_dark_oak_pressure_plate", "pressure_plate"},
			{"reinforced_dark_oak_slab", "slab"},
			{"reinforced_dark_oak_stairs", "stairs"},
			{"reinforced_dark_oak_wood", "pillar"},
			{"reinforced_dark_prismarine", "cube"},
			{"reinforced_dark_prismarine_slab", "slab"},
			{"reinforced_dark_prismarine_stairs", "stairs"},
			{"reinforced_deepslate", "pillar"},
			{"reinforced_deepslate_brick_slab", "slab"},
			{"reinforced_deepslate_brick_stairs", "stairs"},
			{"reinforced_deepslate_brick_wall", "wall"},
			{"reinforced_deepslate_bricks", "cube"},
			{"reinforced_deepslate_tile_slab", "slab"},
			{"reinforced_deepslate_tile_stairs", "stairs"},
			{"reinforced_deepslate_tile_wall", "wall"},
			{"reinforced_deepslate_tiles", "cube"},
			{"reinforced_diamond_block", "cube"},
			{"reinforced_diorite", "cube"},
			{"reinforced_diorite_slab", "slab"},
			{"reinforced_diorite_stairs", "stairs"},
			{"reinforced_diorite_wall", "wall"},
			{"reinforced_dirt", "cube"},
			{"reinforced_dripstone_block", "cube"},
			{"reinforced_emerald_block", "cube"},
			{"reinforced_end_stone", "cube"},
			{"reinforced_end_stone_brick_slab", "slab"},
			{"reinforced_end_stone_brick_stairs", "stairs"},
			{"reinforced_end_stone_brick_wall", "wall"},
			{"reinforced_end_stone_bricks", "cube"},
			{"reinforced_exposed_chiseled_copper", "cube"},
			{"reinforced_exposed_copper", "cube"},
			{"reinforced_exposed_cut_copper", "cube"},
			{"reinforced_exposed_cut_copper_slab", "slab"},
			{"reinforced_exposed_cut_copper_stairs", "stairs"},
			{"reinforced_glass", "glass"},
			{"reinforced_glass_pane", "pane"},
			{"reinforced_glowstone", "cube"},
			{"reinforced_gold_block", "cube"},
			{"reinforced_granite", "cube"},
			{"reinforced_granite_slab", "slab"},
			{"reinforced_granite_stairs", "stairs"},
			{"reinforced_granite_wall", "wall"},
			{"reinforced_grass_path", "cube"},
			{"reinforced_gravel", "cube"},
			{"reinforced_gray_concrete", "cube"},
			{"reinforced_gray_stained_glass", "glass"},
			{"reinforced_gray_stained_glass_pane", "pane"},
			{"reinforced_gray_terracotta", "cube"},
			{"reinforced_gray_wool", "cube"},
			{"reinforced_green_concrete", "cube"},
			{"reinforced_green_stained_glass", "glass"},
			{"reinforced_green_stained_glass_pane", "pane"},
			{"reinforced_green_terracotta", "cube"},
			{"reinforced_green_wool", "cube"},
			{"reinforced_hardened_clay", "cube"},
			{"reinforced_ice", "cube"},
			{"reinforced_iron_bars", "pane"},
			{"reinforced_iron_block", "cube"},
			{"reinforced_iron_trapdoor", "trapdoor"},
			{"reinforced_jungle_button", "button"},
			{"reinforced_jungle_fence", "fence"},
			{"reinforced_jungle_fence_gate", "fence_gate"},
			{"reinforced_jungle_log", "pillar"},
			{"reinforced_jungle_planks", "cube"},
			{"reinforced_jungle_pressure_plate", "pressure_plate"},
			{"reinforced_jungle_slab", "slab"},
			{"reinforced_jungle_stairs", "stairs"},
			{"reinforced_jungle_wood", "pillar"},
			{"reinforced_lapis_block", "cube"},
			{"reinforced_light_blue_concrete", "cube"},
			{"reinforced_light_blue_stained_glass", "glass"},
			{"reinforced_light_blue_stained_glass_pane", "pane"},
			{"reinforced_light_blue_terracotta", "cube"},
			{"reinforced_light_blue_wool", "cube"},
			{"reinforced_light_gray_concrete", "cube"},
			{"reinforced_light_gray_stained_glass", "glass"},
			{"reinforced_light_gray_stained_glass_pane", "pane"},
			{"reinforced_light_gray_terracotta", "cube"},
			{"reinforced_light_gray_wool", "cube"},
			{"reinforced_lime_concrete", "cube"},
			{"reinforced_lime_stained_glass", "glass"},
			{"reinforced_lime_stained_glass_pane", "pane"},
			{"reinforced_lime_terracotta", "cube"},
			{"reinforced_lime_wool", "cube"},
			{"reinforced_magenta_concrete", "cube"},
			{"reinforced_magenta_stained_glass", "glass"},
			{"reinforced_magenta_stained_glass_pane", "pane"},
			{"reinforced_magenta_terracotta", "cube"},
			{"reinforced_magenta_wool", "cube"},
			{"reinforced_magma_block", "cube"},
			{"reinforced_mangrove_button", "button"},
			{"reinforced_mangrove_fence", "fence"},
			{"reinforced_mangrove_fence_gate", "fence_gate"},
			{"reinforced_mangrove_log", "pillar"},
			{"reinforced_mangrove_planks", "cube"},
			{"reinforced_mangrove_pressure_plate", "pressure_plate"},
			{"reinforced_mangrove_slab", "slab"},
			{"reinforced_mangrove_stairs", "stairs"},
			{"reinforced_mangrove_wood", "pillar"},
			{"reinforced_moss_block", "cube"},
			{"reinforced_mossy_cobblestone", "cube"},
			{"reinforced_mossy_cobblestone_slab", "slab"},
			{"reinforced_mossy_cobblestone_stairs", "stairs"},
			{"reinforced_mossy_cobblestone_wall", "wall"},
			{"reinforced_mossy_stone_brick_slab", "slab"},
			{"reinforced_mossy_stone_brick_stairs", "stairs"},
			{"reinforced_mossy_stone_brick_wall", "wall"},
			{"reinforced_mossy_stone_bricks", "cube"},
			{"reinforced_mud", "cube"},
			{"reinforced_mud_brick_slab", "slab"},
			{"reinforced_mud_brick_stairs", "stairs"},
			{"reinforced_mud_brick_wall", "wall"},
			{"reinforced_mud_bricks", "cube"},
			{"reinforced_nether_brick_fence", "fence"},
			{"reinforced_nether_brick_slab", "slab"},
			{"reinforced_nether_brick_stairs", "stairs"},
			{"reinforced_nether_brick_wall", "wall"},
			{"reinforced_nether_bricks", "cube"},
			{"reinforced_nether_wart_block", "cube"},
			{"reinforced_netherite_block", "cube"},
			{"reinforced_netherrack", "cube"},
			{"reinforced_normal_stone_slab", "slab"},
			{"reinforced_oak_button", "button"},
			{"reinforced_oak_fence", "fence"},
			{"reinforced_oak_fence_gate", "fence_gate"},
			{"reinforced_oak_log", "pillar"},
			{"reinforced_oak_planks", "cube"},
			{"reinforced_oak_pressure_plate", "pressure_plate"},
			{"reinforced_oak_slab", "slab"},
			{"reinforced_oak_stairs", "stairs"},
			{"reinforced_oak_wood", "pillar"},
			{"reinforced_obsidian", "cube"},
			{"reinforced_ochre_froglight", "pillar"},
			{"reinforced_orange_concrete", "cube"},
			{"reinforced_orange_stained_glass", "glass"},
			{"reinforced_orange_stained_glass_pane", "pane"},
			{"reinforced_orange_terracotta", "cube"},
			{"reinforced_orange_wool", "cube"},
			{"reinforced_oxidized_chiseled_copper", "cube"},
			{"reinforced_oxidized_copper", "cube"},
			{"reinforced_oxidized_cut_copper", "cube"},
			{"reinforced_oxidized_cut_copper_slab", "slab"},
			{"reinforced_oxidized_cut_copper_stairs", "stairs"},
			{"reinforced_packed_ice", "cube"},
			{"reinforced_packed_mud", "cube"},
			{"reinforced_pearlescent_froglight", "pillar"},
			{"reinforced_pink_concrete", "cube"},
			{"reinforced_pink_stained_glass", "glass"},
			{"reinforced_pink_stained_glass_pane", "pane"},
			{"reinforced_pink_terracotta", "cube"},
			{"reinforced_pink_wool", "cube"},
			{"reinforced_polished_andesite", "cube"},
			{"reinforced_polished_andesite_slab", "slab"},
			{"reinforced_polished_andesite_stairs", "stairs"},
			{"reinforced_polished_basalt", "pillar"},
			{"reinforced_polished_blackstone", "cube"},
			{"reinforced_polished_blackstone_brick_slab", "slab"},
			{"reinforced_polished_blackstone_brick_stairs", "stairs"},
			{"reinforced_polished_blackstone_brick_wall", "wall"},
			{"reinforced_polished_blackstone_bricks", "cube"},
			{"reinforced_polished_blackstone_button", "button"},
			{"reinforced_polished_blackstone_pressure_plate", "pressure_plate"},
			{"reinforced_polished_blackstone_slab", "slab"},
			{"reinforced_polished_blackstone_stairs", "stairs"},
			{"reinforced_polished_blackstone_wall", "wall"},
			{"reinforced_polished_deepslate", "cube"},
			{"reinforced_polished_deepslate_slab", "slab"},
			{"reinforced_polished_deepslate_stairs", "stairs"},
			{"reinforced_polished_deepslate_wall", "wall"},
			{"reinforced_polished_diorite", "cube"},
			{"reinforced_polished_diorite_slab", "slab"},
			{"reinforced_polished_diorite_stairs", "stairs"},
			{"reinforced_polished_granite", "cube"},
			{"reinforced_polished_granite_slab", "slab"},
			{"reinforced_polished_granite_stairs", "stairs"},
			{"reinforced_polished_tuff", "cube"},
			{"reinforced_polished_tuff_slab", "slab"},
			{"reinforced_polished_tuff_stairs", "stairs"},
			{"reinforced_polished_tuff_wall", "wall"},
			{"reinforced_prismarine", "cube"},
			{"reinforced_prismarine_brick_slab", "slab"},
			{"reinforced_prismarine_brick_stairs", "stairs"},
			{"reinforced_prismarine_bricks", "cube"},
			{"reinforced_prismarine_slab", "slab"},
			{"reinforced_prismarine_stairs", "stairs"},
			{"reinforced_prismarine_wall", "wall"},
			{"reinforced_purple_concrete", "cube"},
			{"reinforced_purple_stained_glass", "glass"},
			{"reinforced_purple_stained_glass_pane", "pane"},
			{"reinforced_purple_terracotta", "cube"},
			{"reinforced_purple_wool", "cube"},
			{"reinforced_purpur_block", "cube"},
			{"reinforced_purpur_pillar", "pillar"},
			{"reinforced_purpur_slab", "slab"},
			{"reinforced_purpur_stairs", "stairs"},
			{"reinforced_quartz_block", "cube"},
			{"reinforced_quartz_bricks", "cube"},
			{"reinforced_quartz_pillar", "pillar"},
			{"reinforced_quartz_slab", "slab"},
			{"reinforced_quartz_stairs", "stairs"},
			{"reinforced_raw_copper_block", "cube"},
			{"reinforced_raw_gold_block", "cube"},
			{"reinforced_raw_iron_block", "cube"},
			{"reinforced_red_concrete", "cube"},
			{"reinforced_red_nether_brick_slab", "slab"},
			{"reinforced_red_nether_brick_stairs", "stairs"},
			{"reinforced_red_nether_brick_wall", "wall"},
			{"reinforced_red_nether_bricks", "cube"},
			{"reinforced_red_sand", "cube"},
			{"reinforced_red_sandstone", "cube"},
			{"reinforced_red_sandstone_slab", "slab"},
			{"reinforced_red_sandstone_stairs", "stairs"},
			{"reinforced_red_sandstone_wall", "wall"},
			{"reinforced_red_stained_glass", "glass"},
			{"reinforced_red_stained_glass_pane", "pane"},
			{"reinforced_red_terracotta", "cube"},
			{"reinforced_red_wool", "cube"},
			{"reinforced_redstone_block", "cube"},
			{"reinforced_rooted_dirt", "cube"},
			{"reinforced_sand", "cube"},
			{"reinforced_sandstone", "cube"},
			{"reinforced_sandstone_slab", "slab"},
			{"reinforced_sandstone_stairs", "stairs"},
			{"reinforced_sandstone_wall", "wall"},
			{"reinforced_shroomlight", "cube"},
			{"reinforced_smooth_basalt", "cube"},
			{"reinforced_smooth_quartz", "cube"},
			{"reinforced_smooth_quartz_slab", "slab"},
			{"reinforced_smooth_quartz_stairs", "stairs"},
			{"reinforced_smooth_red_sandstone", "cube"},
			{"reinforced_smooth_red_sandstone_slab", "slab"},
			{"reinforced_smooth_red_sandstone_stairs", "stairs"},
			{"reinforced_smooth_sandstone", "cube"},
			{"reinforced_smooth_sandstone_slab", "slab"},
			{"reinforced_smooth_sandstone_stairs", "stairs"},
			{"reinforced_smooth_stone", "cube"},
			{"reinforced_snow_block", "cube"},
			{"reinforced_soul_sand", "cube"},
			{"reinforced_soul_soil", "cube"},
			{"reinforced_spruce_button", "button"},
			{"reinforced_spruce_fence", "fence"},
			{"reinforced_spruce_fence_gate", "fence_gate"},
			{"reinforced_spruce_log", "pillar"},
			{"reinforced_spruce_planks", "cube"},
			{"reinforced_spruce_pressure_plate", "pressure_plate"},
			{"reinforced_spruce_slab", "slab"},
			{"reinforced_spruce_stairs", "stairs"},
			{"reinforced_spruce_wood", "pillar"},
			{"reinforced_stone", "cube"},
			{"reinforced_stone_brick_slab", "slab"},
			{"reinforced_stone_brick_stairs", "stairs"},
			{"reinforced_stone_brick_wall", "wall"},
			{"reinforced_stone_bricks", "cube"},
			{"reinforced_stone_button", "button"},
			{"reinforced_stone_pressure_plate", "pressure_plate"},
			{"reinforced_stone_slab", "slab"},
			{"reinforced_stone_stairs", "stairs"},
			{"reinforced_stripped_acacia_log", "pillar"},
			{"reinforced_stripped_acacia_wood", "pillar"},
			{"reinforced_stripped_bamboo_block", "pillar"},
			{"reinforced_stripped_birch_log", "pillar"},
			{"reinforced_stripped_birch_wood", "pillar"},
			{"reinforced_stripped_cherry_log", "pillar"},
			{"reinforced_stripped_cherry_wood", "pillar"},
			{"reinforced_stripped_crimson_hyphae", "pillar"},
			{"reinforced_stripped_crimson_stem", "pillar"},
			{"reinforced_stripped_dark_oak_log", "pillar"},
			{"reinforced_stripped_dark_oak_wood", "pillar"},
			{"reinforced_stripped_jungle_log", "pillar"},
			{"reinforced_stripped_jungle_wood", "pillar"},
			{"reinforced_stripped_mangrove_log", "pillar"},
			{"reinforced_stripped_mangrove_wood", "pillar"},
			{"reinforced_stripped_oak_log", "pillar"},
			{"reinforced_stripped_oak_wood", "pillar"},
			{"reinforced_stripped_spruce_log", "pillar"},
			{"reinforced_stripped_spruce_wood", "pillar"},
			{"reinforced_stripped_warped_hyphae", "pillar"},
			{"reinforced_stripped_warped_stem", "pillar"},
			{"reinforced_tinted_glass", "glass"},
			{"reinforced_tuff", "cube"},
			{"reinforced_tuff_brick_slab", "slab"},
			{"reinforced_tuff_brick_stairs", "stairs"},
			{"reinforced_tuff_brick_wall", "wall"},
			{"reinforced_tuff_bricks", "cube"},
			{"reinforced_verdant_froglight", "pillar"},
			{"reinforced_warped_button", "button"},
			{"reinforced_warped_fence", "fence"},
			{"reinforced_warped_fence_gate", "fence_gate"},
			{"reinforced_warped_hyphae", "pillar"},
			{"reinforced_warped_nylium", "cube"},
			{"reinforced_warped_planks", "cube"},
			{"reinforced_warped_pressure_plate", "pressure_plate"},
			{"reinforced_warped_slab", "slab"},
			{"reinforced_warped_stairs", "stairs"},
			{"reinforced_warped_stem", "pillar"},
			{"reinforced_warped_wart_block", "cube"},
			{"reinforced_weathered_chiseled_copper", "cube"},
			{"reinforced_weathered_copper", "cube"},
			{"reinforced_weathered_cut_copper", "cube"},
			{"reinforced_weathered_cut_copper_slab", "slab"},
			{"reinforced_weathered_cut_copper_stairs", "stairs"},
			{"reinforced_white_concrete", "cube"},
			{"reinforced_white_stained_glass", "glass"},
			{"reinforced_white_stained_glass_pane", "pane"},
			{"reinforced_white_terracotta", "cube"},
			{"reinforced_white_wool", "cube"},
			{"reinforced_yellow_concrete", "cube"},
			{"reinforced_yellow_stained_glass", "glass"},
			{"reinforced_yellow_stained_glass_pane", "pane"},
			{"reinforced_yellow_terracotta", "cube"},
			{"reinforced_yellow_wool", "cube"},
			//restored to match the 1.21.11 V0.5 set after the V0.5-propagation regression dropped them on this branch
			{"reinforced_chiseled_resin_bricks", "cube"},
			{"reinforced_pale_moss_block", "cube"},
			{"reinforced_pale_oak_button", "button"},
			{"reinforced_pale_oak_fence", "fence"},
			{"reinforced_pale_oak_fence_gate", "fence_gate"},
			{"reinforced_pale_oak_log", "pillar"},
			{"reinforced_pale_oak_planks", "cube"},
			{"reinforced_pale_oak_pressure_plate", "pressure_plate"},
			{"reinforced_pale_oak_slab", "slab"},
			{"reinforced_pale_oak_stairs", "stairs"},
			{"reinforced_pale_oak_wood", "pillar"},
			{"reinforced_resin_block", "cube"},
			{"reinforced_resin_brick_slab", "slab"},
			{"reinforced_resin_brick_stairs", "stairs"},
			{"reinforced_resin_brick_wall", "wall"},
			{"reinforced_resin_bricks", "cube"},
			{"reinforced_stripped_pale_oak_log", "pillar"},
			{"reinforced_stripped_pale_oak_wood", "pillar"},
			{"reinforced_tuff_slab", "slab"},
			{"reinforced_tuff_stairs", "stairs"},
			{"reinforced_tuff_wall", "wall"}
	};

	public static Identifier id(String name) {
		return Identifier.fromNamespaceAndPath(SecurityCraft.MODID, name);
	}

	public static void init() {
		OWNER_SERIALIZER = new net.geforcemods.securitycraft.misc.OwnerDataSerializer();
		net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityDataRegistry.register(id("owner"), OWNER_SERIALIZER);
		BLOCK_ENTITY_NBT_LOOT_CONDITION = Registry.register(BuiltInRegistries.LOOT_CONDITION_TYPE, id("tile_entity_nbt"), net.geforcemods.securitycraft.misc.BlockEntityNBTCondition.CODEC);
		FLOOR_TRAP_CLOUD = Registry.register(BuiltInRegistries.PARTICLE_TYPE, id("floor_trap_cloud"), net.fabricmc.fabric.api.particle.v1.FabricParticleTypes.simple());

		KEYPAD = register("keypad", key -> new KeypadBlock(propDisguisable(MapColor.METAL, 5.0F).sound(BlockSoundSets.METAL).setId(key)));
		LASER_BLOCK = (net.geforcemods.securitycraft.blocks.LaserBlock) register("laser_block", key -> new net.geforcemods.securitycraft.blocks.LaserBlock(propDisguisable(3.5F).setId(key)));
		LASER_FIELD = (net.geforcemods.securitycraft.blocks.LaserFieldBlock) registerBlockNoItem("laser", key -> new net.geforcemods.securitycraft.blocks.LaserFieldBlock(prop(MapColor.NONE, -1.0F).noLootTable().setId(key)));
		PORTABLE_RADAR = (net.geforcemods.securitycraft.blocks.PortableRadarBlock) register("portable_radar", key -> new net.geforcemods.securitycraft.blocks.PortableRadarBlock(alwaysDrop(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(5.0F, Float.MAX_VALUE)).setId(key)));
		MOTION_ACTIVATED_LIGHT = register("motion_activated_light", key -> new net.geforcemods.securitycraft.blocks.MotionActivatedLightBlock(prop(MapColor.NONE, 5.0F).sound(BlockSoundSets.GLASS).lightLevel(state -> state.getValue(net.geforcemods.securitycraft.blocks.MotionActivatedLightBlock.LIT) ? 15 : 0).setId(key)));
		CUTOUT_BLOCKS.add(MOTION_ACTIVATED_LIGHT);
		PANIC_BUTTON = register("panic_button", key -> new net.geforcemods.securitycraft.blocks.PanicButtonBlock(prop(3.5F).lightLevel(state -> state.getValue(net.minecraft.world.level.block.ButtonBlock.POWERED) ? 4 : 0).setId(key)));
		ALARM = register("alarm", key -> new net.geforcemods.securitycraft.blocks.AlarmBlock(prop(MapColor.COLOR_RED, 3.5F).sound(BlockSoundSets.METAL).lightLevel(state -> state.getValue(net.geforcemods.securitycraft.blocks.AlarmBlock.LIT) ? 15 : 0).setId(key)));
		CUTOUT_BLOCKS.add(ALARM);
		USERNAME_LOGGER = register("username_logger", key -> new net.geforcemods.securitycraft.blocks.UsernameLoggerBlock(propDisguisable(3.5F).sound(BlockSoundSets.STONE).setId(key)));
		BLOCK_CHANGE_DETECTOR = register("block_change_detector", key -> new net.geforcemods.securitycraft.blocks.BlockChangeDetectorBlock(propDisguisable(3.5F).sound(BlockSoundSets.STONE).setId(key)));
		PROJECTOR = register("projector", key -> new net.geforcemods.securitycraft.blocks.ProjectorBlock(propDisguisable(MapColor.METAL, 5.0F).sound(BlockSoundSets.METAL).setId(key)));
		CUTOUT_BLOCKS.add(PROJECTOR);
		SECURE_TRADING_STATION = register("secure_trading_station", key -> new net.geforcemods.securitycraft.blocks.SecureTradingStationBlock(propDisguisable(MapColor.METAL, 5.0F).setId(key)));
		CUTOUT_BLOCKS.add(SECURE_TRADING_STATION);
		RIFT_STABILIZER = (net.geforcemods.securitycraft.blocks.RiftStabilizerBlock) registerBlockNoItem("rift_stabilizer", key -> new net.geforcemods.securitycraft.blocks.RiftStabilizerBlock(propDisguisable(MapColor.METAL, 5.0F).sound(BlockSoundSets.METAL).setId(key)));
		RIFT_STABILIZER_ITEM = registerItem("rift_stabilizer", new net.minecraft.world.item.DoubleHighBlockItem(RIFT_STABILIZER, new Item.Properties().useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, id("rift_stabilizer")))));
		((BlockItem) RIFT_STABILIZER_ITEM).registerBlocks(Item.BY_BLOCK, RIFT_STABILIZER_ITEM);
		TAB_ITEMS.add(RIFT_STABILIZER_ITEM);
		TROPHY_SYSTEM = (net.geforcemods.securitycraft.blocks.TrophySystemBlock) register("trophy_system", key -> new net.geforcemods.securitycraft.blocks.TrophySystemBlock(propDisguisable(MapColor.METAL, 5.0F, false).sound(BlockSoundSets.METAL).setId(key)));
		CUTOUT_BLOCKS.add(TROPHY_SYSTEM);
		CAGE_TRAP = (net.geforcemods.securitycraft.blocks.CageTrapBlock) register("cage_trap", key -> new net.geforcemods.securitycraft.blocks.CageTrapBlock(propDisguisable(MapColor.METAL, 5.0F).sound(BlockSoundSets.METAL).noCollision().setId(key)));
		CUTOUT_BLOCKS.add(CAGE_TRAP);
		FLOOR_TRAP = (net.geforcemods.securitycraft.blocks.FloorTrapBlock) register("floor_trap", key -> new net.geforcemods.securitycraft.blocks.FloorTrapBlock(propDisguisable(MapColor.METAL, 5.0F).sound(BlockSoundSets.METAL).setId(key)));
		INVENTORY_SCANNER = (net.geforcemods.securitycraft.blocks.InventoryScannerBlock) register("inventory_scanner", key -> new net.geforcemods.securitycraft.blocks.InventoryScannerBlock(propDisguisable(3.5F).setId(key)));
		INVENTORY_SCANNER_FIELD = (net.geforcemods.securitycraft.blocks.InventoryScannerFieldBlock) registerBlockNoItem("inventory_scanner_field", key -> new net.geforcemods.securitycraft.blocks.InventoryScannerFieldBlock(prop(MapColor.NONE, -1.0F).noLootTable().setId(key)));
		PROTECTO = (net.geforcemods.securitycraft.blocks.ProtectoBlock) register("protecto", key -> new net.geforcemods.securitycraft.blocks.ProtectoBlock(propDisguisable(MapColor.METAL, 10.0F).sound(BlockSoundSets.METAL).lightLevel(state -> 7).setId(key)));
		HORIZONTAL_REINFORCED_IRON_BARS = (net.geforcemods.securitycraft.blocks.reinforced.HorizontalReinforcedIronBars) registerBlockNoItem("horizontal_reinforced_iron_bars", key -> new net.geforcemods.securitycraft.blocks.reinforced.HorizontalReinforcedIronBars(reinforcedCopy(Blocks.IRON_BARS).noLootTable().setId(key)));
		CUTOUT_BLOCKS.add(HORIZONTAL_REINFORCED_IRON_BARS);
		SENTRY_DISGUISE = (net.geforcemods.securitycraft.blocks.SometimesVisibleBlock) registerBlockNoItem("sentry_disguise", key -> new net.geforcemods.securitycraft.blocks.SometimesVisibleBlock(propDisguisable(-1.0F).noLootTable().pushReaction(PushReaction.IMMOVEABLE).setId(key)));
		SECURITY_CAMERA = registerBlockNoItem("security_camera", key -> new net.geforcemods.securitycraft.blocks.SecurityCameraBlock(propDisguisable(MapColor.METAL, 5.0F, false).noCollision().setId(key)));
		CUTOUT_BLOCKS.add(SECURITY_CAMERA);
		SECURITY_CAMERA_ITEM = registerItem("security_camera", new net.geforcemods.securitycraft.items.SecurityCameraItem(SECURITY_CAMERA, new Item.Properties().useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, id("security_camera")))));
		((BlockItem) SECURITY_CAMERA_ITEM).registerBlocks(Item.BY_BLOCK, SECURITY_CAMERA_ITEM);

		KEY_PANEL = (net.geforcemods.securitycraft.blocks.KeyPanelBlock) registerBlockNoItem("key_panel", key -> new net.geforcemods.securitycraft.blocks.KeyPanelBlock(prop(MapColor.METAL, 3.5F).sound(BlockSoundSets.METAL).setId(key)));
		KEY_PANEL_ITEM = registerItem("keypad_item", new net.geforcemods.securitycraft.items.KeyPanelItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id("keypad_item")))));
		FRAME = (net.geforcemods.securitycraft.blocks.FrameBlock) register("keypad_frame", key -> new net.geforcemods.securitycraft.blocks.FrameBlock(prop(MapColor.METAL, 5.0F).sound(BlockSoundSets.METAL).setId(key)));
		REINFORCED_DOOR = register("reinforced_iron_door", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedDoorBlock(BlockSetType.IRON, alwaysDrop(BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.METAL).strength(5.0F, Float.MAX_VALUE).sound(BlockSoundSets.METAL).noOcclusion().pushReaction(PushReaction.IMMOVEABLE)).setId(key)));
		//listing the door here is what lets the Universal Block Reinforcer turn a vanilla iron door into it, and
		//the Remover turn it back; both look the counterpart up by the reinforced_<vanilla> name
		//deliberately NOT added to REINFORCED_BLOCKS: that list drives the grey tint, and the door has its own
		//artwork, so tinting it would grey out an item the original leaves alone
		REINFORCED_BY_NAME.put("reinforced_iron_door", REINFORCED_DOOR);
		CUTOUT_BLOCKS.add(REINFORCED_DOOR);
		KEYPAD_DOOR = register("keypad_door", key -> new KeypadDoorBlock(BlockSetType.IRON, propDisguisable(MapColor.METAL, 5.0F).sound(BlockSoundSets.METAL).pushReaction(PushReaction.IMMOVEABLE).setId(key)));
		CUTOUT_BLOCKS.add(KEYPAD_DOOR);
		KEYPAD_TRAPDOOR = register("keypad_trapdoor", key -> new KeypadTrapdoorBlock(BlockSetType.IRON, propDisguisable(MapColor.METAL, 5.0F).sound(BlockSoundSets.METAL).isValidSpawn((state, level, pos, type) -> false).setId(key)));
		CUTOUT_BLOCKS.add(KEYPAD_TRAPDOOR);
		RETINAL_SCANNER = register("retinal_scanner", key -> new RetinalScannerBlock(propDisguisable(3.5F).setId(key)));
		CUTOUT_BLOCKS.add(RETINAL_SCANNER);
		SCANNER_DOOR = register("scanner_door", key -> new ScannerDoorBlock(BlockSetType.IRON, propDisguisable(MapColor.METAL, 5.0F).sound(BlockSoundSets.METAL).pushReaction(PushReaction.IMMOVEABLE).setId(key)));
		CUTOUT_BLOCKS.add(SCANNER_DOOR);
		SCANNER_TRAPDOOR = register("scanner_trapdoor", key -> new ScannerTrapdoorBlock(BlockSetType.IRON, propDisguisable(MapColor.METAL, 5.0F).sound(BlockSoundSets.METAL).isValidSpawn((state, level, pos, type) -> false).setId(key)));
		CUTOUT_BLOCKS.add(SCANNER_TRAPDOOR);
		KEYCARD_READER = register("keycard_reader", key -> new KeycardReaderBlock(propDisguisable(3.5F).setId(key)));
		CUTOUT_BLOCKS.add(KEYCARD_READER);
		KEYCARD_LOCK = register("keycard_lock", key -> new KeycardLockBlock(prop(2.0F).setId(key)));
		CUTOUT_BLOCKS.add(KEYCARD_LOCK);
		//upstream registers the electrified iron fence gate under the legacy name "reinforced_fence_gate"
		ELECTRIFIED_IRON_FENCE = (net.geforcemods.securitycraft.blocks.ElectrifiedIronFenceBlock) register("electrified_iron_fence", key -> new net.geforcemods.securitycraft.blocks.ElectrifiedIronFenceBlock(alwaysDrop(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, Float.MAX_VALUE).sound(BlockSoundSets.METAL)).setId(key)));
		ELECTRIFIED_IRON_FENCE_GATE = (net.geforcemods.securitycraft.blocks.ElectrifiedIronFenceGateBlock) register("reinforced_fence_gate", key -> new net.geforcemods.securitycraft.blocks.ElectrifiedIronFenceGateBlock(alwaysDrop(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, Float.MAX_VALUE).sound(BlockSoundSets.METAL).forceSolidOn()).setId(key)));
		//both textures have transparent pixels; Fabric has no equivalent of the "render_type" model field upstream relies on
		CUTOUT_BLOCKS.add(ELECTRIFIED_IRON_FENCE);
		CUTOUT_BLOCKS.add(ELECTRIFIED_IRON_FENCE_GATE);
		//the passcode-protected containers; the furnace family's light level reads the LIT property the way vanilla's does
		KEYPAD_CHEST = register("keypad_chest", key -> new net.geforcemods.securitycraft.blocks.KeypadChestBlock(propDisguisable(alwaysDrop(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, Float.MAX_VALUE).sound(BlockSoundSets.METAL)), true).setId(key)));
		KEYPAD_BARREL = register("keypad_barrel", key -> new net.geforcemods.securitycraft.blocks.KeypadBarrelBlock(propDisguisable(alwaysDrop(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, Float.MAX_VALUE).sound(BlockSoundSets.METAL)), true).setId(key)));
		KEYPAD_FURNACE = register("keypad_furnace", key -> new net.geforcemods.securitycraft.blocks.KeypadFurnaceBlock(keypadFurnaceProps().setId(key)));
		KEYPAD_SMOKER = register("keypad_smoker", key -> new net.geforcemods.securitycraft.blocks.KeypadSmokerBlock(keypadFurnaceProps().setId(key)));
		KEYPAD_BLAST_FURNACE = register("keypad_blast_furnace", key -> new net.geforcemods.securitycraft.blocks.KeypadBlastFurnaceBlock(keypadFurnaceProps().setId(key)));
		//the furnace family's front window is a see-through texture, same situation as the reinforced door
		CUTOUT_BLOCKS.add(KEYPAD_FURNACE);
		CUTOUT_BLOCKS.add(KEYPAD_SMOKER);
		CUTOUT_BLOCKS.add(KEYPAD_BLAST_FURNACE);
		net.geforcemods.securitycraft.api.SecurityCraftAPI.registerPasscodeConvertible(new net.geforcemods.securitycraft.blocks.KeypadBlock.Convertible());
		net.geforcemods.securitycraft.api.SecurityCraftAPI.registerPasscodeConvertible(new net.geforcemods.securitycraft.blocks.KeypadChestBlock.Convertible());
		net.geforcemods.securitycraft.api.SecurityCraftAPI.registerPasscodeConvertible(new net.geforcemods.securitycraft.blocks.KeypadBarrelBlock.Convertible());
		net.geforcemods.securitycraft.api.SecurityCraftAPI.registerPasscodeConvertible(new net.geforcemods.securitycraft.blocks.AbstractKeypadFurnaceBlock.Convertible(Blocks.FURNACE, KEYPAD_FURNACE));
		net.geforcemods.securitycraft.api.SecurityCraftAPI.registerPasscodeConvertible(new net.geforcemods.securitycraft.blocks.AbstractKeypadFurnaceBlock.Convertible(Blocks.SMOKER, KEYPAD_SMOKER));
		net.geforcemods.securitycraft.api.SecurityCraftAPI.registerPasscodeConvertible(new net.geforcemods.securitycraft.blocks.AbstractKeypadFurnaceBlock.Convertible(Blocks.BLAST_FURNACE, KEYPAD_BLAST_FURNACE));
		net.geforcemods.securitycraft.api.SecurityCraftAPI.registerPasscodeConvertible(new net.geforcemods.securitycraft.blocks.KeypadTrapdoorBlock.Convertible());

		for (String[] entry : REINFORCED)
			registerReinforced(entry[0], entry[1]);

		//the reinforced blocks that keep a vanilla block entity of their own, so they cannot go through either table
		REINFORCED_PISTON = registerFunctionalReinforced("reinforced_piston", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedPistonBaseBlock(false, reinforcedCopy(Blocks.PISTON).setId(key)));
		REINFORCED_STICKY_PISTON = registerFunctionalReinforced("reinforced_sticky_piston", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedPistonBaseBlock(true, reinforcedCopy(Blocks.STICKY_PISTON).setId(key)));
		//the head and the moving piston are placed by the piston itself, never by a player, so they get no item
		REINFORCED_PISTON_HEAD = registerBlockNoItem("reinforced_piston_head", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedPistonHeadBlock(reinforcedCopy(Blocks.PISTON_HEAD).setId(key)));
		REINFORCED_MOVING_PISTON = registerBlockNoItem("reinforced_moving_piston", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedMovingPistonBlock(reinforcedCopy(Blocks.MOVING_PISTON).setId(key)));
		REINFORCED_CAULDRON = registerFunctionalReinforced("reinforced_cauldron", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedCauldronBlock(reinforcedCopy(Blocks.CAULDRON).setId(key), net.geforcemods.securitycraft.blocks.reinforced.ReinforcedCauldronBlock.IReinforcedCauldronInteraction.EMPTY));
		//the filled cauldrons are states of the empty one, so like vanilla they have no item of their own
		REINFORCED_WATER_CAULDRON = registerBlockNoItem("reinforced_water_cauldron", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedLayeredCauldronBlock(reinforcedCopy(Blocks.WATER_CAULDRON).setId(key), net.minecraft.world.level.biome.Biome.Precipitation.RAIN, net.geforcemods.securitycraft.blocks.reinforced.ReinforcedCauldronBlock.IReinforcedCauldronInteraction.WATER, Blocks.WATER_CAULDRON));
		REINFORCED_LAVA_CAULDRON = registerBlockNoItem("reinforced_lava_cauldron", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedLavaCauldronBlock(reinforcedCopy(Blocks.LAVA_CAULDRON).setId(key)));
		REINFORCED_POWDER_SNOW_CAULDRON = registerBlockNoItem("reinforced_powder_snow_cauldron", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedLayeredCauldronBlock(reinforcedCopy(Blocks.POWDER_SNOW_CAULDRON).setId(key), net.minecraft.world.level.biome.Biome.Precipitation.SNOW, net.geforcemods.securitycraft.blocks.reinforced.ReinforcedCauldronBlock.IReinforcedCauldronInteraction.POWDER_SNOW, Blocks.POWDER_SNOW_CAULDRON));
		REINFORCED_LECTERN = registerFunctionalReinforced("reinforced_lectern", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedLecternBlock(reinforcedCopy(Blocks.LECTERN).setId(key)));
		REINFORCED_CHISELED_BOOKSHELF = registerFunctionalReinforced("reinforced_chiseled_bookshelf", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedChiseledBookshelfBlock(reinforcedCopy(Blocks.CHISELED_BOOKSHELF).setId(key)));
		Block reinforcedPotentSulfur = registerFunctionalReinforced("reinforced_potent_sulfur", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedPotentSulfurBlock(reinforcedCopy(Blocks.POTENT_SULFUR).setId(key)));
		registerFunctionalReinforced("reinforced_hopper", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedHopperBlock(propDisguisable(reinforcedCopy(Blocks.HOPPER), false).setId(key)));
		registerFunctionalReinforced("reinforced_dispenser", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedDispenserBlock(propDisguisable(reinforcedCopy(Blocks.DISPENSER), false).setId(key)));
		registerFunctionalReinforced("reinforced_dropper", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedDropperBlock(propDisguisable(reinforcedCopy(Blocks.DROPPER), false).setId(key)));
		registerFunctionalReinforced("reinforced_observer", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedObserverBlock(propDisguisable(reinforcedCopy(Blocks.OBSERVER), false).setId(key)));
		//the copper bulb, copper grate and lightning rod: registered here because each carries vanilla state the shape tables cannot express
		registerFunctionalReinforced("reinforced_copper_bulb", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedCopperBulbBlock(reinforcedCopy(Blocks.COPPER_BULB.weathering().unaffected()).setId(key)));
		registerFunctionalReinforced("reinforced_exposed_copper_bulb", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedCopperBulbBlock(reinforcedCopy(Blocks.COPPER_BULB.weathering().exposed()).setId(key)));
		registerFunctionalReinforced("reinforced_weathered_copper_bulb", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedCopperBulbBlock(reinforcedCopy(Blocks.COPPER_BULB.weathering().weathered()).setId(key)));
		registerFunctionalReinforced("reinforced_oxidized_copper_bulb", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedCopperBulbBlock(reinforcedCopy(Blocks.COPPER_BULB.weathering().oxidized()).setId(key)));
		registerFunctionalReinforced("reinforced_copper_grate", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedCopperGrateBlock(reinforcedCopy(Blocks.COPPER_GRATE.weathering().unaffected()).setId(key)));
		registerFunctionalReinforced("reinforced_exposed_copper_grate", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedCopperGrateBlock(reinforcedCopy(Blocks.COPPER_GRATE.weathering().exposed()).setId(key)));
		registerFunctionalReinforced("reinforced_weathered_copper_grate", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedCopperGrateBlock(reinforcedCopy(Blocks.COPPER_GRATE.weathering().weathered()).setId(key)));
		registerFunctionalReinforced("reinforced_oxidized_copper_grate", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedCopperGrateBlock(reinforcedCopy(Blocks.COPPER_GRATE.weathering().oxidized()).setId(key)));
		registerFunctionalReinforced("reinforced_lightning_rod", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedLightningRodBlock(reinforcedCopy(Blocks.LIGHTNING_ROD.weathering().unaffected()).setId(key)));
		CUTOUT_BLOCKS.add(REINFORCED_BY_NAME.get("reinforced_lightning_rod"));

		for (String oxidation : new String[] {"exposed_", "weathered_", "oxidized_"}) {
			Block vanillaRod = BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(oxidation + "lightning_rod"));

			CUTOUT_BLOCKS.add(registerFunctionalReinforced("reinforced_" + oxidation + "lightning_rod", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedLightningRodBlock(reinforcedCopy(vanillaRod).setId(key))));
		}

		for (String wood : new String[] {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "pale_oak", "bamboo", "crimson", "warped"}) {
			Block vanillaShelf = BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(wood + "_shelf"));

			registerFunctionalReinforced("reinforced_" + wood + "_shelf", key -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedShelfBlock(reinforcedCopy(vanillaShelf).setId(key)));
		}

		//the crystal quartz set: the mod's own decorative stone, plus its reinforced counterparts
		CRYSTAL_QUARTZ = register("crystal_quartz", key -> new Block(crystalQuartzProps(Blocks.QUARTZ_BLOCK).setId(key)));
		SMOOTH_CRYSTAL_QUARTZ = register("smooth_crystal_quartz", key -> new Block(crystalQuartzProps(Blocks.SMOOTH_QUARTZ).setId(key)));
		CHISELED_CRYSTAL_QUARTZ = register("chiseled_crystal_quartz", key -> new Block(crystalQuartzProps(Blocks.CHISELED_QUARTZ_BLOCK).setId(key)));
		CRYSTAL_QUARTZ_BRICKS = register("crystal_quartz_bricks", key -> new Block(crystalQuartzProps(Blocks.QUARTZ_BRICKS).setId(key)));
		CRYSTAL_QUARTZ_PILLAR = register("crystal_quartz_pillar", key -> new RotatedPillarBlock(crystalQuartzProps(Blocks.QUARTZ_PILLAR).setId(key)));
		CRYSTAL_QUARTZ_STAIRS = register("crystal_quartz_stairs", key -> new StairBlock(CRYSTAL_QUARTZ.defaultBlockState(), crystalQuartzProps(Blocks.QUARTZ_STAIRS).setId(key)));
		CRYSTAL_QUARTZ_SLAB = register("crystal_quartz_slab", key -> new SlabBlock(crystalQuartzProps(Blocks.QUARTZ_SLAB).setId(key)));
		SMOOTH_CRYSTAL_QUARTZ_STAIRS = register("smooth_crystal_quartz_stairs", key -> new StairBlock(SMOOTH_CRYSTAL_QUARTZ.defaultBlockState(), crystalQuartzProps(Blocks.SMOOTH_QUARTZ_STAIRS).setId(key)));
		SMOOTH_CRYSTAL_QUARTZ_SLAB = register("smooth_crystal_quartz_slab", key -> new SlabBlock(crystalQuartzProps(Blocks.SMOOTH_QUARTZ_SLAB).setId(key)));
		CRYSTAL_QUARTZ_ITEM = registerItem("crystal_quartz_item", new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id("crystal_quartz_item")))));

		//the secret signs: only their owner and the players on their allowlist can read what is written on them
		SECRET_OAK_SIGN = registerBlockNoItem("secret_sign_standing", key -> new net.geforcemods.securitycraft.blocks.SecretStandingSignBlock(reinforcedCopy(Blocks.OAK_SIGN).setId(key).overrideDescription("block.securitycraft.secret_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.OAK_SIGN)));
		SECRET_OAK_WALL_SIGN = registerBlockNoItem("secret_sign_wall", key -> new net.geforcemods.securitycraft.blocks.SecretWallSignBlock(reinforcedCopy(Blocks.OAK_SIGN).setId(key).overrideDescription("block.securitycraft.secret_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.OAK_SIGN)));
		SECRET_OAK_HANGING_SIGN = registerBlockNoItem("secret_oak_hanging_sign", key -> new net.geforcemods.securitycraft.blocks.SecretCeilingHangingSignBlock(reinforcedCopy(Blocks.OAK_HANGING_SIGN).setId(key), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.OAK_HANGING_SIGN)));
		SECRET_OAK_WALL_HANGING_SIGN = registerBlockNoItem("secret_oak_wall_hanging_sign", key -> new net.geforcemods.securitycraft.blocks.SecretWallHangingSignBlock(reinforcedCopy(Blocks.OAK_HANGING_SIGN).setId(key).overrideDescription("block.securitycraft.secret_oak_hanging_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.OAK_HANGING_SIGN)));
		SECRET_SIGN_ITEMS.add(registerItem("secret_sign_item", new net.minecraft.world.item.StandingAndWallBlockItem(SECRET_OAK_SIGN, SECRET_OAK_WALL_SIGN, net.minecraft.core.Direction.DOWN, new Item.Properties().stacksTo(16).overrideDescription("block.securitycraft.secret_sign").setId(ResourceKey.create(Registries.ITEM, id("secret_sign_item"))))));
		SECRET_SIGN_ITEMS.add(registerItem("secret_oak_hanging_sign", new net.minecraft.world.item.HangingSignItem(SECRET_OAK_HANGING_SIGN, SECRET_OAK_WALL_HANGING_SIGN, new Item.Properties().stacksTo(16).useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, id("secret_oak_hanging_sign"))))));
		SECRET_SPRUCE_SIGN = registerBlockNoItem("secret_spruce_sign_standing", key -> new net.geforcemods.securitycraft.blocks.SecretStandingSignBlock(reinforcedCopy(Blocks.SPRUCE_SIGN).setId(key).overrideDescription("block.securitycraft.secret_spruce_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.SPRUCE_SIGN)));
		SECRET_SPRUCE_WALL_SIGN = registerBlockNoItem("secret_spruce_sign_wall", key -> new net.geforcemods.securitycraft.blocks.SecretWallSignBlock(reinforcedCopy(Blocks.SPRUCE_SIGN).setId(key).overrideDescription("block.securitycraft.secret_spruce_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.SPRUCE_SIGN)));
		SECRET_SPRUCE_HANGING_SIGN = registerBlockNoItem("secret_spruce_hanging_sign", key -> new net.geforcemods.securitycraft.blocks.SecretCeilingHangingSignBlock(reinforcedCopy(Blocks.SPRUCE_HANGING_SIGN).setId(key), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.SPRUCE_HANGING_SIGN)));
		SECRET_SPRUCE_WALL_HANGING_SIGN = registerBlockNoItem("secret_spruce_wall_hanging_sign", key -> new net.geforcemods.securitycraft.blocks.SecretWallHangingSignBlock(reinforcedCopy(Blocks.SPRUCE_HANGING_SIGN).setId(key).overrideDescription("block.securitycraft.secret_spruce_hanging_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.SPRUCE_HANGING_SIGN)));
		SECRET_SIGN_ITEMS.add(registerItem("secret_spruce_sign_item", new net.minecraft.world.item.StandingAndWallBlockItem(SECRET_SPRUCE_SIGN, SECRET_SPRUCE_WALL_SIGN, net.minecraft.core.Direction.DOWN, new Item.Properties().stacksTo(16).overrideDescription("block.securitycraft.secret_spruce_sign").setId(ResourceKey.create(Registries.ITEM, id("secret_spruce_sign_item"))))));
		SECRET_SIGN_ITEMS.add(registerItem("secret_spruce_hanging_sign", new net.minecraft.world.item.HangingSignItem(SECRET_SPRUCE_HANGING_SIGN, SECRET_SPRUCE_WALL_HANGING_SIGN, new Item.Properties().stacksTo(16).useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, id("secret_spruce_hanging_sign"))))));
		SECRET_BIRCH_SIGN = registerBlockNoItem("secret_birch_sign_standing", key -> new net.geforcemods.securitycraft.blocks.SecretStandingSignBlock(reinforcedCopy(Blocks.BIRCH_SIGN).setId(key).overrideDescription("block.securitycraft.secret_birch_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.BIRCH_SIGN)));
		SECRET_BIRCH_WALL_SIGN = registerBlockNoItem("secret_birch_sign_wall", key -> new net.geforcemods.securitycraft.blocks.SecretWallSignBlock(reinforcedCopy(Blocks.BIRCH_SIGN).setId(key).overrideDescription("block.securitycraft.secret_birch_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.BIRCH_SIGN)));
		SECRET_BIRCH_HANGING_SIGN = registerBlockNoItem("secret_birch_hanging_sign", key -> new net.geforcemods.securitycraft.blocks.SecretCeilingHangingSignBlock(reinforcedCopy(Blocks.BIRCH_HANGING_SIGN).setId(key), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.BIRCH_HANGING_SIGN)));
		SECRET_BIRCH_WALL_HANGING_SIGN = registerBlockNoItem("secret_birch_wall_hanging_sign", key -> new net.geforcemods.securitycraft.blocks.SecretWallHangingSignBlock(reinforcedCopy(Blocks.BIRCH_HANGING_SIGN).setId(key).overrideDescription("block.securitycraft.secret_birch_hanging_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.BIRCH_HANGING_SIGN)));
		SECRET_SIGN_ITEMS.add(registerItem("secret_birch_sign_item", new net.minecraft.world.item.StandingAndWallBlockItem(SECRET_BIRCH_SIGN, SECRET_BIRCH_WALL_SIGN, net.minecraft.core.Direction.DOWN, new Item.Properties().stacksTo(16).overrideDescription("block.securitycraft.secret_birch_sign").setId(ResourceKey.create(Registries.ITEM, id("secret_birch_sign_item"))))));
		SECRET_SIGN_ITEMS.add(registerItem("secret_birch_hanging_sign", new net.minecraft.world.item.HangingSignItem(SECRET_BIRCH_HANGING_SIGN, SECRET_BIRCH_WALL_HANGING_SIGN, new Item.Properties().stacksTo(16).useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, id("secret_birch_hanging_sign"))))));
		SECRET_JUNGLE_SIGN = registerBlockNoItem("secret_jungle_sign_standing", key -> new net.geforcemods.securitycraft.blocks.SecretStandingSignBlock(reinforcedCopy(Blocks.JUNGLE_SIGN).setId(key).overrideDescription("block.securitycraft.secret_jungle_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.JUNGLE_SIGN)));
		SECRET_JUNGLE_WALL_SIGN = registerBlockNoItem("secret_jungle_sign_wall", key -> new net.geforcemods.securitycraft.blocks.SecretWallSignBlock(reinforcedCopy(Blocks.JUNGLE_SIGN).setId(key).overrideDescription("block.securitycraft.secret_jungle_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.JUNGLE_SIGN)));
		SECRET_JUNGLE_HANGING_SIGN = registerBlockNoItem("secret_jungle_hanging_sign", key -> new net.geforcemods.securitycraft.blocks.SecretCeilingHangingSignBlock(reinforcedCopy(Blocks.JUNGLE_HANGING_SIGN).setId(key), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.JUNGLE_HANGING_SIGN)));
		SECRET_JUNGLE_WALL_HANGING_SIGN = registerBlockNoItem("secret_jungle_wall_hanging_sign", key -> new net.geforcemods.securitycraft.blocks.SecretWallHangingSignBlock(reinforcedCopy(Blocks.JUNGLE_HANGING_SIGN).setId(key).overrideDescription("block.securitycraft.secret_jungle_hanging_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.JUNGLE_HANGING_SIGN)));
		SECRET_SIGN_ITEMS.add(registerItem("secret_jungle_sign_item", new net.minecraft.world.item.StandingAndWallBlockItem(SECRET_JUNGLE_SIGN, SECRET_JUNGLE_WALL_SIGN, net.minecraft.core.Direction.DOWN, new Item.Properties().stacksTo(16).overrideDescription("block.securitycraft.secret_jungle_sign").setId(ResourceKey.create(Registries.ITEM, id("secret_jungle_sign_item"))))));
		SECRET_SIGN_ITEMS.add(registerItem("secret_jungle_hanging_sign", new net.minecraft.world.item.HangingSignItem(SECRET_JUNGLE_HANGING_SIGN, SECRET_JUNGLE_WALL_HANGING_SIGN, new Item.Properties().stacksTo(16).useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, id("secret_jungle_hanging_sign"))))));
		SECRET_ACACIA_SIGN = registerBlockNoItem("secret_acacia_sign_standing", key -> new net.geforcemods.securitycraft.blocks.SecretStandingSignBlock(reinforcedCopy(Blocks.ACACIA_SIGN).setId(key).overrideDescription("block.securitycraft.secret_acacia_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.ACACIA_SIGN)));
		SECRET_ACACIA_WALL_SIGN = registerBlockNoItem("secret_acacia_sign_wall", key -> new net.geforcemods.securitycraft.blocks.SecretWallSignBlock(reinforcedCopy(Blocks.ACACIA_SIGN).setId(key).overrideDescription("block.securitycraft.secret_acacia_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.ACACIA_SIGN)));
		SECRET_ACACIA_HANGING_SIGN = registerBlockNoItem("secret_acacia_hanging_sign", key -> new net.geforcemods.securitycraft.blocks.SecretCeilingHangingSignBlock(reinforcedCopy(Blocks.ACACIA_HANGING_SIGN).setId(key), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.ACACIA_HANGING_SIGN)));
		SECRET_ACACIA_WALL_HANGING_SIGN = registerBlockNoItem("secret_acacia_wall_hanging_sign", key -> new net.geforcemods.securitycraft.blocks.SecretWallHangingSignBlock(reinforcedCopy(Blocks.ACACIA_HANGING_SIGN).setId(key).overrideDescription("block.securitycraft.secret_acacia_hanging_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.ACACIA_HANGING_SIGN)));
		SECRET_SIGN_ITEMS.add(registerItem("secret_acacia_sign_item", new net.minecraft.world.item.StandingAndWallBlockItem(SECRET_ACACIA_SIGN, SECRET_ACACIA_WALL_SIGN, net.minecraft.core.Direction.DOWN, new Item.Properties().stacksTo(16).overrideDescription("block.securitycraft.secret_acacia_sign").setId(ResourceKey.create(Registries.ITEM, id("secret_acacia_sign_item"))))));
		SECRET_SIGN_ITEMS.add(registerItem("secret_acacia_hanging_sign", new net.minecraft.world.item.HangingSignItem(SECRET_ACACIA_HANGING_SIGN, SECRET_ACACIA_WALL_HANGING_SIGN, new Item.Properties().stacksTo(16).useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, id("secret_acacia_hanging_sign"))))));
		SECRET_DARK_OAK_SIGN = registerBlockNoItem("secret_dark_oak_sign_standing", key -> new net.geforcemods.securitycraft.blocks.SecretStandingSignBlock(reinforcedCopy(Blocks.DARK_OAK_SIGN).setId(key).overrideDescription("block.securitycraft.secret_dark_oak_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.DARK_OAK_SIGN)));
		SECRET_DARK_OAK_WALL_SIGN = registerBlockNoItem("secret_dark_oak_sign_wall", key -> new net.geforcemods.securitycraft.blocks.SecretWallSignBlock(reinforcedCopy(Blocks.DARK_OAK_SIGN).setId(key).overrideDescription("block.securitycraft.secret_dark_oak_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.DARK_OAK_SIGN)));
		SECRET_DARK_OAK_HANGING_SIGN = registerBlockNoItem("secret_dark_oak_hanging_sign", key -> new net.geforcemods.securitycraft.blocks.SecretCeilingHangingSignBlock(reinforcedCopy(Blocks.DARK_OAK_HANGING_SIGN).setId(key), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.DARK_OAK_HANGING_SIGN)));
		SECRET_DARK_OAK_WALL_HANGING_SIGN = registerBlockNoItem("secret_dark_oak_wall_hanging_sign", key -> new net.geforcemods.securitycraft.blocks.SecretWallHangingSignBlock(reinforcedCopy(Blocks.DARK_OAK_HANGING_SIGN).setId(key).overrideDescription("block.securitycraft.secret_dark_oak_hanging_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.DARK_OAK_HANGING_SIGN)));
		SECRET_SIGN_ITEMS.add(registerItem("secret_dark_oak_sign_item", new net.minecraft.world.item.StandingAndWallBlockItem(SECRET_DARK_OAK_SIGN, SECRET_DARK_OAK_WALL_SIGN, net.minecraft.core.Direction.DOWN, new Item.Properties().stacksTo(16).overrideDescription("block.securitycraft.secret_dark_oak_sign").setId(ResourceKey.create(Registries.ITEM, id("secret_dark_oak_sign_item"))))));
		SECRET_SIGN_ITEMS.add(registerItem("secret_dark_oak_hanging_sign", new net.minecraft.world.item.HangingSignItem(SECRET_DARK_OAK_HANGING_SIGN, SECRET_DARK_OAK_WALL_HANGING_SIGN, new Item.Properties().stacksTo(16).useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, id("secret_dark_oak_hanging_sign"))))));
		SECRET_MANGROVE_SIGN = registerBlockNoItem("secret_mangrove_sign_standing", key -> new net.geforcemods.securitycraft.blocks.SecretStandingSignBlock(reinforcedCopy(Blocks.MANGROVE_SIGN).setId(key).overrideDescription("block.securitycraft.secret_mangrove_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.MANGROVE_SIGN)));
		SECRET_MANGROVE_WALL_SIGN = registerBlockNoItem("secret_mangrove_sign_wall", key -> new net.geforcemods.securitycraft.blocks.SecretWallSignBlock(reinforcedCopy(Blocks.MANGROVE_SIGN).setId(key).overrideDescription("block.securitycraft.secret_mangrove_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.MANGROVE_SIGN)));
		SECRET_MANGROVE_HANGING_SIGN = registerBlockNoItem("secret_mangrove_hanging_sign", key -> new net.geforcemods.securitycraft.blocks.SecretCeilingHangingSignBlock(reinforcedCopy(Blocks.MANGROVE_HANGING_SIGN).setId(key), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.MANGROVE_HANGING_SIGN)));
		SECRET_MANGROVE_WALL_HANGING_SIGN = registerBlockNoItem("secret_mangrove_wall_hanging_sign", key -> new net.geforcemods.securitycraft.blocks.SecretWallHangingSignBlock(reinforcedCopy(Blocks.MANGROVE_HANGING_SIGN).setId(key).overrideDescription("block.securitycraft.secret_mangrove_hanging_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.MANGROVE_HANGING_SIGN)));
		SECRET_SIGN_ITEMS.add(registerItem("secret_mangrove_sign_item", new net.minecraft.world.item.StandingAndWallBlockItem(SECRET_MANGROVE_SIGN, SECRET_MANGROVE_WALL_SIGN, net.minecraft.core.Direction.DOWN, new Item.Properties().stacksTo(16).overrideDescription("block.securitycraft.secret_mangrove_sign").setId(ResourceKey.create(Registries.ITEM, id("secret_mangrove_sign_item"))))));
		SECRET_SIGN_ITEMS.add(registerItem("secret_mangrove_hanging_sign", new net.minecraft.world.item.HangingSignItem(SECRET_MANGROVE_HANGING_SIGN, SECRET_MANGROVE_WALL_HANGING_SIGN, new Item.Properties().stacksTo(16).useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, id("secret_mangrove_hanging_sign"))))));
		SECRET_CHERRY_SIGN = registerBlockNoItem("secret_cherry_sign_standing", key -> new net.geforcemods.securitycraft.blocks.SecretStandingSignBlock(reinforcedCopy(Blocks.CHERRY_SIGN).setId(key).overrideDescription("block.securitycraft.secret_cherry_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.CHERRY_SIGN)));
		SECRET_CHERRY_WALL_SIGN = registerBlockNoItem("secret_cherry_sign_wall", key -> new net.geforcemods.securitycraft.blocks.SecretWallSignBlock(reinforcedCopy(Blocks.CHERRY_SIGN).setId(key).overrideDescription("block.securitycraft.secret_cherry_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.CHERRY_SIGN)));
		SECRET_CHERRY_HANGING_SIGN = registerBlockNoItem("secret_cherry_hanging_sign", key -> new net.geforcemods.securitycraft.blocks.SecretCeilingHangingSignBlock(reinforcedCopy(Blocks.CHERRY_HANGING_SIGN).setId(key), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.CHERRY_HANGING_SIGN)));
		SECRET_CHERRY_WALL_HANGING_SIGN = registerBlockNoItem("secret_cherry_wall_hanging_sign", key -> new net.geforcemods.securitycraft.blocks.SecretWallHangingSignBlock(reinforcedCopy(Blocks.CHERRY_HANGING_SIGN).setId(key).overrideDescription("block.securitycraft.secret_cherry_hanging_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.CHERRY_HANGING_SIGN)));
		SECRET_SIGN_ITEMS.add(registerItem("secret_cherry_sign_item", new net.minecraft.world.item.StandingAndWallBlockItem(SECRET_CHERRY_SIGN, SECRET_CHERRY_WALL_SIGN, net.minecraft.core.Direction.DOWN, new Item.Properties().stacksTo(16).overrideDescription("block.securitycraft.secret_cherry_sign").setId(ResourceKey.create(Registries.ITEM, id("secret_cherry_sign_item"))))));
		SECRET_SIGN_ITEMS.add(registerItem("secret_cherry_hanging_sign", new net.minecraft.world.item.HangingSignItem(SECRET_CHERRY_HANGING_SIGN, SECRET_CHERRY_WALL_HANGING_SIGN, new Item.Properties().stacksTo(16).useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, id("secret_cherry_hanging_sign"))))));
		SECRET_PALE_OAK_SIGN = registerBlockNoItem("secret_pale_oak_sign_standing", key -> new net.geforcemods.securitycraft.blocks.SecretStandingSignBlock(reinforcedCopy(Blocks.PALE_OAK_SIGN).overrideDescription("block.securitycraft.secret_pale_oak_sign").setId(key).overrideDescription("block.securitycraft.secret_pale_oak_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.PALE_OAK_SIGN)));
		SECRET_PALE_OAK_WALL_SIGN = registerBlockNoItem("secret_pale_oak_sign_wall", key -> new net.geforcemods.securitycraft.blocks.SecretWallSignBlock(reinforcedCopy(Blocks.PALE_OAK_SIGN).overrideDescription("block.securitycraft.secret_pale_oak_sign").setId(key).overrideDescription("block.securitycraft.secret_pale_oak_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.PALE_OAK_SIGN)));
		SECRET_PALE_OAK_HANGING_SIGN = registerBlockNoItem("secret_pale_oak_hanging_sign", key -> new net.geforcemods.securitycraft.blocks.SecretCeilingHangingSignBlock(reinforcedCopy(Blocks.PALE_OAK_HANGING_SIGN).setId(key), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.PALE_OAK_HANGING_SIGN)));
		SECRET_PALE_OAK_WALL_HANGING_SIGN = registerBlockNoItem("secret_pale_oak_wall_hanging_sign", key -> new net.geforcemods.securitycraft.blocks.SecretWallHangingSignBlock(reinforcedCopy(Blocks.PALE_OAK_HANGING_SIGN).overrideDescription("block.securitycraft.secret_pale_oak_hanging_sign").setId(key).overrideDescription("block.securitycraft.secret_pale_oak_hanging_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.PALE_OAK_HANGING_SIGN)));
		SECRET_SIGN_ITEMS.add(registerItem("secret_pale_oak_sign_item", new net.minecraft.world.item.StandingAndWallBlockItem(SECRET_PALE_OAK_SIGN, SECRET_PALE_OAK_WALL_SIGN, net.minecraft.core.Direction.DOWN, new Item.Properties().stacksTo(16).overrideDescription("block.securitycraft.secret_pale_oak_sign").setId(ResourceKey.create(Registries.ITEM, id("secret_pale_oak_sign_item"))))));
		SECRET_SIGN_ITEMS.add(registerItem("secret_pale_oak_hanging_sign", new net.minecraft.world.item.HangingSignItem(SECRET_PALE_OAK_HANGING_SIGN, SECRET_PALE_OAK_WALL_HANGING_SIGN, new Item.Properties().stacksTo(16).useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, id("secret_pale_oak_hanging_sign"))))));
		SECRET_BAMBOO_SIGN = registerBlockNoItem("secret_bamboo_sign_standing", key -> new net.geforcemods.securitycraft.blocks.SecretStandingSignBlock(reinforcedCopy(Blocks.BAMBOO_SIGN).setId(key).overrideDescription("block.securitycraft.secret_bamboo_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.BAMBOO_SIGN)));
		SECRET_BAMBOO_WALL_SIGN = registerBlockNoItem("secret_bamboo_sign_wall", key -> new net.geforcemods.securitycraft.blocks.SecretWallSignBlock(reinforcedCopy(Blocks.BAMBOO_SIGN).setId(key).overrideDescription("block.securitycraft.secret_bamboo_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.BAMBOO_SIGN)));
		SECRET_BAMBOO_HANGING_SIGN = registerBlockNoItem("secret_bamboo_hanging_sign", key -> new net.geforcemods.securitycraft.blocks.SecretCeilingHangingSignBlock(reinforcedCopy(Blocks.BAMBOO_HANGING_SIGN).setId(key), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.BAMBOO_HANGING_SIGN)));
		SECRET_BAMBOO_WALL_HANGING_SIGN = registerBlockNoItem("secret_bamboo_wall_hanging_sign", key -> new net.geforcemods.securitycraft.blocks.SecretWallHangingSignBlock(reinforcedCopy(Blocks.BAMBOO_HANGING_SIGN).setId(key).overrideDescription("block.securitycraft.secret_bamboo_hanging_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.BAMBOO_HANGING_SIGN)));
		SECRET_SIGN_ITEMS.add(registerItem("secret_bamboo_sign_item", new net.minecraft.world.item.StandingAndWallBlockItem(SECRET_BAMBOO_SIGN, SECRET_BAMBOO_WALL_SIGN, net.minecraft.core.Direction.DOWN, new Item.Properties().stacksTo(16).overrideDescription("block.securitycraft.secret_bamboo_sign").setId(ResourceKey.create(Registries.ITEM, id("secret_bamboo_sign_item"))))));
		SECRET_SIGN_ITEMS.add(registerItem("secret_bamboo_hanging_sign", new net.minecraft.world.item.HangingSignItem(SECRET_BAMBOO_HANGING_SIGN, SECRET_BAMBOO_WALL_HANGING_SIGN, new Item.Properties().stacksTo(16).useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, id("secret_bamboo_hanging_sign"))))));
		SECRET_CRIMSON_SIGN = registerBlockNoItem("secret_crimson_sign_standing", key -> new net.geforcemods.securitycraft.blocks.SecretStandingSignBlock(reinforcedCopy(Blocks.CRIMSON_SIGN).setId(key).overrideDescription("block.securitycraft.secret_crimson_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.CRIMSON_SIGN)));
		SECRET_CRIMSON_WALL_SIGN = registerBlockNoItem("secret_crimson_sign_wall", key -> new net.geforcemods.securitycraft.blocks.SecretWallSignBlock(reinforcedCopy(Blocks.CRIMSON_SIGN).setId(key).overrideDescription("block.securitycraft.secret_crimson_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.CRIMSON_SIGN)));
		SECRET_CRIMSON_HANGING_SIGN = registerBlockNoItem("secret_crimson_hanging_sign", key -> new net.geforcemods.securitycraft.blocks.SecretCeilingHangingSignBlock(reinforcedCopy(Blocks.CRIMSON_HANGING_SIGN).setId(key), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.CRIMSON_HANGING_SIGN)));
		SECRET_CRIMSON_WALL_HANGING_SIGN = registerBlockNoItem("secret_crimson_wall_hanging_sign", key -> new net.geforcemods.securitycraft.blocks.SecretWallHangingSignBlock(reinforcedCopy(Blocks.CRIMSON_HANGING_SIGN).setId(key).overrideDescription("block.securitycraft.secret_crimson_hanging_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.CRIMSON_HANGING_SIGN)));
		SECRET_SIGN_ITEMS.add(registerItem("secret_crimson_sign_item", new net.minecraft.world.item.StandingAndWallBlockItem(SECRET_CRIMSON_SIGN, SECRET_CRIMSON_WALL_SIGN, net.minecraft.core.Direction.DOWN, new Item.Properties().stacksTo(16).overrideDescription("block.securitycraft.secret_crimson_sign").setId(ResourceKey.create(Registries.ITEM, id("secret_crimson_sign_item"))))));
		SECRET_SIGN_ITEMS.add(registerItem("secret_crimson_hanging_sign", new net.minecraft.world.item.HangingSignItem(SECRET_CRIMSON_HANGING_SIGN, SECRET_CRIMSON_WALL_HANGING_SIGN, new Item.Properties().stacksTo(16).useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, id("secret_crimson_hanging_sign"))))));
		SECRET_WARPED_SIGN = registerBlockNoItem("secret_warped_sign_standing", key -> new net.geforcemods.securitycraft.blocks.SecretStandingSignBlock(reinforcedCopy(Blocks.WARPED_SIGN).setId(key).overrideDescription("block.securitycraft.secret_warped_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.WARPED_SIGN)));
		SECRET_WARPED_WALL_SIGN = registerBlockNoItem("secret_warped_sign_wall", key -> new net.geforcemods.securitycraft.blocks.SecretWallSignBlock(reinforcedCopy(Blocks.WARPED_SIGN).setId(key).overrideDescription("block.securitycraft.secret_warped_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.WARPED_SIGN)));
		SECRET_WARPED_HANGING_SIGN = registerBlockNoItem("secret_warped_hanging_sign", key -> new net.geforcemods.securitycraft.blocks.SecretCeilingHangingSignBlock(reinforcedCopy(Blocks.WARPED_HANGING_SIGN).setId(key), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.WARPED_HANGING_SIGN)));
		SECRET_WARPED_WALL_HANGING_SIGN = registerBlockNoItem("secret_warped_wall_hanging_sign", key -> new net.geforcemods.securitycraft.blocks.SecretWallHangingSignBlock(reinforcedCopy(Blocks.WARPED_HANGING_SIGN).setId(key).overrideDescription("block.securitycraft.secret_warped_hanging_sign"), net.minecraft.world.level.block.SignBlock.getWoodType(Blocks.WARPED_HANGING_SIGN)));
		SECRET_SIGN_ITEMS.add(registerItem("secret_warped_sign_item", new net.minecraft.world.item.StandingAndWallBlockItem(SECRET_WARPED_SIGN, SECRET_WARPED_WALL_SIGN, net.minecraft.core.Direction.DOWN, new Item.Properties().stacksTo(16).overrideDescription("block.securitycraft.secret_warped_sign").setId(ResourceKey.create(Registries.ITEM, id("secret_warped_sign_item"))))));
		SECRET_SIGN_ITEMS.add(registerItem("secret_warped_hanging_sign", new net.minecraft.world.item.HangingSignItem(SECRET_WARPED_HANGING_SIGN, SECRET_WARPED_WALL_HANGING_SIGN, new Item.Properties().stacksTo(16).useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, id("secret_warped_hanging_sign"))))));

		for (Object[] entry : CRYSTAL_QUARTZ_REINFORCED)
			registerReinforcedCopy((String) entry[0], (Block) entry[1], (String) entry[2]);

		for (Object[] entry : REINFORCED_COPIES)
			registerReinforcedCopy((String) entry[0], (Block) entry[1], (String) entry[2]);

		LIST_MODULE_DATA = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id("list_module_data"), net.minecraft.core.component.DataComponentType.<net.geforcemods.securitycraft.components.ListModuleData>builder().persistent(net.geforcemods.securitycraft.components.ListModuleData.CODEC).networkSynchronized(net.geforcemods.securitycraft.components.ListModuleData.STREAM_CODEC).cacheEncoding().build());
		REDSTONE_MODULE = registerModule("redstone_module", net.geforcemods.securitycraft.misc.ModuleType.REDSTONE, false, false, false);
		ALLOWLIST_MODULE = registerModule("whitelist_module", net.geforcemods.securitycraft.misc.ModuleType.ALLOWLIST, true, true, true);
		DENYLIST_MODULE = registerModule("blacklist_module", net.geforcemods.securitycraft.misc.ModuleType.DENYLIST, true, true, true);
		HARMING_MODULE = registerModule("harming_module", net.geforcemods.securitycraft.misc.ModuleType.HARMING, false, false, false);
		SMART_MODULE = registerModule("smart_module", net.geforcemods.securitycraft.misc.ModuleType.SMART, false, false, false);
		STORAGE_MODULE = registerModule("storage_module", net.geforcemods.securitycraft.misc.ModuleType.STORAGE, false, false, false);
		DISGUISE_MODULE = registerModule("disguise_module", net.geforcemods.securitycraft.misc.ModuleType.DISGUISE, false, true, false);
		SPEED_MODULE = registerModule("speed_module", net.geforcemods.securitycraft.misc.ModuleType.SPEED, false, false, false);
		UNIVERSAL_BLOCK_MODIFIER = registerItem("universal_block_modifier", new net.geforcemods.securitycraft.items.UniversalBlockModifierItem(new Item.Properties().stacksTo(1).setId(ResourceKey.create(Registries.ITEM, id("universal_block_modifier")))));
		UNIVERSAL_OWNER_CHANGER = registerItem("universal_owner_changer", new net.geforcemods.securitycraft.items.UniversalOwnerChangerItem(new Item.Properties().durability(48).setId(ResourceKey.create(Registries.ITEM, id("universal_owner_changer")))));
		UNIVERSAL_KEY_CHANGER = registerItem("universal_key_changer", new net.geforcemods.securitycraft.items.UniversalKeyChangerItem(new Item.Properties().stacksTo(1).setId(ResourceKey.create(Registries.ITEM, id("universal_key_changer")))));
		CODEBREAKER = registerItem("codebreaker", new net.geforcemods.securitycraft.items.CodebreakerItem(new Item.Properties().durability(5).rarity(net.minecraft.world.item.Rarity.RARE).setId(ResourceKey.create(Registries.ITEM, id("codebreaker")))));
		KEYCARD_LV1 = registerItem("keycard_lv1", new net.geforcemods.securitycraft.items.KeycardItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id("keycard_lv1"))), 0));
		KEYCARD_LV2 = registerItem("keycard_lv2", new net.geforcemods.securitycraft.items.KeycardItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id("keycard_lv2"))), 1));
		KEYCARD_LV3 = registerItem("keycard_lv3", new net.geforcemods.securitycraft.items.KeycardItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id("keycard_lv3"))), 2));
		KEYCARD_LV4 = registerItem("keycard_lv4", new net.geforcemods.securitycraft.items.KeycardItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id("keycard_lv4"))), 3));
		KEYCARD_LV5 = registerItem("keycard_lv5", new net.geforcemods.securitycraft.items.KeycardItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id("keycard_lv5"))), 4));
		LIMITED_USE_KEYCARD = registerItem("limited_use_keycard", new net.geforcemods.securitycraft.items.KeycardItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id("limited_use_keycard"))), -1));
		KEYCARD_HOLDER = registerItem("keycard_holder", new net.geforcemods.securitycraft.items.KeycardHolderItem(new Item.Properties().stacksTo(1).setId(ResourceKey.create(Registries.ITEM, id("keycard_holder")))));
		SC_MANUAL = registerItem("sc_manual", new net.geforcemods.securitycraft.items.SCManualItem(new Item.Properties().stacksTo(1).setId(ResourceKey.create(Registries.ITEM, id("sc_manual")))));
		LENS = registerItem("lens", new net.geforcemods.securitycraft.items.LensItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id("lens")))));
		//the fluids have to exist before their blocks, and the blocks before the buckets, since each refers back
		ResourceKey<Item> fakeWaterBucketKey = ResourceKey.create(Registries.ITEM, id("bucket_f_water"));
		ResourceKey<Item> fakeLavaBucketKey = ResourceKey.create(Registries.ITEM, id("bucket_f_lava"));
		FAKE_WATER = Registry.register(BuiltInRegistries.FLUID, id("fake_water"), new net.geforcemods.securitycraft.fluids.FakeWaterFluid(
				net.minecraft.world.level.material.Fluid.Properties.of()
						.bucketItem(fakeWaterBucketKey)
						.soundEvent(net.minecraft.sounds.SoundEvents.BUCKET_FILL)
						.dripParticle(net.minecraft.core.particles.ParticleTypes.DRIPPING_WATER)
						.explosionResistance(100.0F)
						.drag(0.8F)
						.fogType(net.minecraft.world.level.material.FogType.WATER)
						.useCameraPositionForFogDetection()
						.fallDistanceMultiplier(0.0F)
						.pathfindable()
						.dripstoneTransferProbability(0.0F)));
		FAKE_LAVA = Registry.register(BuiltInRegistries.FLUID, id("fake_lava"), new net.geforcemods.securitycraft.fluids.FakeLavaFluid(
				net.minecraft.world.level.material.Fluid.Properties.of()
						.bucketItem(fakeLavaBucketKey)
						.soundEvent(net.minecraft.sounds.SoundEvents.BUCKET_FILL_LAVA)
						.dripParticle(net.minecraft.core.particles.ParticleTypes.DRIPPING_LAVA)
						.explosionResistance(100.0F)
						.randomTicking()
						.drag(0.5F)
						.fogType(net.minecraft.world.level.material.FogType.LAVA)
						.fallDistanceMultiplier(0.5F)
						.dripstoneTransferProbability(0.0F)));
		FAKE_WATER_BLOCK = registerBlockNoItem("fake_water_block", key -> new net.geforcemods.securitycraft.blocks.FakeWaterBlock(reinforcedCopy(Blocks.WATER).setId(key), () -> FAKE_WATER));
		FAKE_LAVA_BLOCK = registerBlockNoItem("fake_lava_block", key -> new net.geforcemods.securitycraft.blocks.FakeLavaBlock(reinforcedCopy(Blocks.LAVA).setId(key), () -> FAKE_LAVA));
		FAKE_WATER_BUCKET = registerItem("bucket_f_water", new net.minecraft.world.item.BucketItem(FAKE_WATER, new Item.Properties().stacksTo(1).dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.FILLED_BUCKET).setId(fakeWaterBucketKey)));
		FAKE_LAVA_BUCKET = registerItem("bucket_f_lava", new net.minecraft.world.item.BucketItem(FAKE_LAVA, new Item.Properties().stacksTo(1).dispensed(net.minecraft.core.dispenser.DispenseBehaviorIds.FILLED_BUCKET).setId(fakeLavaBucketKey)));


		MINE = register("mine", key -> new net.geforcemods.securitycraft.blocks.mines.MineBlock(mineProp(MapColor.METAL, 3.5F).sound(BlockSoundSets.METAL).forceSolidOn().pushReaction(PushReaction.PUSH_PULL).setId(key)));
		BOUNCING_BETTY = register("bouncing_betty", key -> new net.geforcemods.securitycraft.blocks.mines.BouncingBettyBlock(mineProp(MapColor.METAL, 3.5F).sound(BlockSoundSets.METAL).forceSolidOn().pushReaction(PushReaction.PUSH_PULL).setId(key)));
		CLAYMORE = register("claymore", key -> new net.geforcemods.securitycraft.blocks.mines.ClaymoreBlock(mineProp(MapColor.TERRACOTTA_GREEN, 3.5F).sound(BlockSoundSets.METAL).forceSolidOn().pushReaction(PushReaction.PUSH_PULL).setId(key)));
		IMS = register("ims", key -> new net.geforcemods.securitycraft.blocks.mines.IMSBlock(mineProp(MapColor.TERRACOTTA_GREEN, 3.5F).sound(BlockSoundSets.METAL).setId(key)));
		TRACK_MINE = register("track_mine", key -> new net.geforcemods.securitycraft.blocks.mines.TrackMineBlock(mineProp(MapColor.METAL, 0.7F).noCollision().sound(BlockSoundSets.METAL).setId(key)));
		CUTOUT_BLOCKS.add(TRACK_MINE);
		STONE_MINE = blockMine("stone_mine", Blocks.STONE);
		DEEPSLATE_MINE = register("deepslate_mine", key -> new DeepslateMineBlock(reinforcedCopy(Blocks.DEEPSLATE).setId(key), Blocks.DEEPSLATE));
		COBBLED_DEEPSLATE_MINE = blockMine("cobbled_deepslate_mine", Blocks.COBBLED_DEEPSLATE);
		DIRT_MINE = blockMine("dirt_mine", Blocks.DIRT);
		COBBLESTONE_MINE = blockMine("cobblestone_mine", Blocks.COBBLESTONE);
		SAND_MINE = register("sand_mine", key -> new FallingBlockMineBlock(reinforcedCopy(Blocks.SAND).setId(key), Blocks.SAND));
		GRAVEL_MINE = register("gravel_mine", key -> new FallingBlockMineBlock(reinforcedCopy(Blocks.GRAVEL).setId(key), Blocks.GRAVEL));
		NETHERRACK_MINE = blockMine("netherrack_mine", Blocks.NETHERRACK);
		END_STONE_MINE = blockMine("end_stone_mine", Blocks.END_STONE);
		COAL_MINE = blockMine("coal_mine", Blocks.COAL_ORE);
		DEEPSLATE_COAL_MINE = blockMine("deepslate_coal_mine", Blocks.DEEPSLATE_COAL_ORE);
		IRON_MINE = blockMine("iron_mine", Blocks.IRON_ORE);
		DEEPSLATE_IRON_MINE = blockMine("deepslate_iron_mine", Blocks.DEEPSLATE_IRON_ORE);
		GOLD_MINE = blockMine("gold_mine", Blocks.GOLD_ORE);
		DEEPSLATE_GOLD_MINE = blockMine("deepslate_gold_mine", Blocks.DEEPSLATE_GOLD_ORE);
		COPPER_MINE = blockMine("copper_mine", Blocks.COPPER_ORE);
		DEEPSLATE_COPPER_MINE = blockMine("deepslate_copper_mine", Blocks.DEEPSLATE_COPPER_ORE);
		REDSTONE_MINE = register("redstone_mine", key -> new RedstoneOreMineBlock(reinforcedCopy(Blocks.REDSTONE_ORE).setId(key), Blocks.REDSTONE_ORE));
		DEEPSLATE_REDSTONE_MINE = register("deepslate_redstone_mine", key -> new RedstoneOreMineBlock(reinforcedCopy(Blocks.DEEPSLATE_REDSTONE_ORE).setId(key), Blocks.DEEPSLATE_REDSTONE_ORE));
		EMERALD_MINE = blockMine("emerald_mine", Blocks.EMERALD_ORE);
		DEEPSLATE_EMERALD_MINE = blockMine("deepslate_emerald_mine", Blocks.DEEPSLATE_EMERALD_ORE);
		LAPIS_MINE = blockMine("lapis_mine", Blocks.LAPIS_ORE);
		DEEPSLATE_LAPIS_MINE = blockMine("deepslate_lapis_mine", Blocks.DEEPSLATE_LAPIS_ORE);
		DIAMOND_MINE = blockMine("diamond_mine", Blocks.DIAMOND_ORE);
		DEEPSLATE_DIAMOND_MINE = blockMine("deepslate_diamond_mine", Blocks.DEEPSLATE_DIAMOND_ORE);
		NETHER_GOLD_MINE = blockMine("nether_gold_mine", Blocks.NETHER_GOLD_ORE);
		QUARTZ_MINE = blockMine("quartz_mine", Blocks.NETHER_QUARTZ_ORE);
		//the only block mine whose item is fire resistant, so it is registered separately from its block
		ANCIENT_DEBRIS_MINE = registerBlockNoItem("ancient_debris_mine", key -> new BaseFullMineBlock(reinforcedCopy(Blocks.ANCIENT_DEBRIS).setId(key), Blocks.ANCIENT_DEBRIS));
		ANCIENT_DEBRIS_MINE_ITEM = registerItem("ancient_debris_mine", new BlockItem(ANCIENT_DEBRIS_MINE, new Item.Properties().fireResistant().useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, id("ancient_debris_mine")))));
		GILDED_BLACKSTONE_MINE = blockMine("gilded_blackstone_mine", Blocks.GILDED_BLACKSTONE);
		//the light level override is mandatory: ofFullCopy carries vanilla lit-block emission, which reads a LIT property FurnaceMineBlock does not have
		FURNACE_MINE = register("furnace_mine", key -> new FurnaceMineBlock(reinforcedCopy(Blocks.FURNACE).lightLevel(state -> 0).setId(key), Blocks.FURNACE));
		SMOKER_MINE = register("smoker_mine", key -> new FurnaceMineBlock(reinforcedCopy(Blocks.SMOKER).lightLevel(state -> 0).setId(key), Blocks.SMOKER));
		BLAST_FURNACE_MINE = register("blast_furnace_mine", key -> new FurnaceMineBlock(reinforcedCopy(Blocks.BLAST_FURNACE).lightLevel(state -> 0).setId(key), Blocks.BLAST_FURNACE));
		SUSPICIOUS_SAND_MINE = register("suspicious_sand_mine", key -> new BrushableMineBlock(reinforcedCopy(Blocks.SUSPICIOUS_SAND).setId(key), Blocks.SUSPICIOUS_SAND));
		SUSPICIOUS_GRAVEL_MINE = register("suspicious_gravel_mine", key -> new BrushableMineBlock(reinforcedCopy(Blocks.SUSPICIOUS_GRAVEL).setId(key), Blocks.SUSPICIOUS_GRAVEL));
		CREAKING_HEART_MINE = register("creaking_heart_mine", key -> new CreakingHeartMineBlock(reinforcedCopy(Blocks.CREAKING_HEART).setId(key), Blocks.CREAKING_HEART));
		SAVED_BLOCK_STATE = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id("saved_block_state"), net.minecraft.core.component.DataComponentType.<net.geforcemods.securitycraft.components.SavedBlockState>builder().persistent(net.geforcemods.securitycraft.components.SavedBlockState.CODEC).networkSynchronized(net.geforcemods.securitycraft.components.SavedBlockState.STREAM_CODEC).cacheEncoding().build());
		BOUND_CAMERAS = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id("bound_cameras"), net.minecraft.core.component.DataComponentType.<net.geforcemods.securitycraft.components.NamedPositions>builder().persistent(net.geforcemods.securitycraft.components.NamedPositions.codec(net.geforcemods.securitycraft.items.CameraMonitorItem.MAX_CAMERAS)).networkSynchronized(net.geforcemods.securitycraft.components.NamedPositions.streamCodec(net.geforcemods.securitycraft.items.CameraMonitorItem.MAX_CAMERAS)).cacheEncoding().build());
		BOUND_SENTRIES = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id("bound_sentries"), net.minecraft.core.component.DataComponentType.<net.geforcemods.securitycraft.components.NamedPositions>builder().persistent(net.geforcemods.securitycraft.components.NamedPositions.codec(net.geforcemods.securitycraft.items.SentryRemoteAccessToolItem.MAX_SENTRIES)).networkSynchronized(net.geforcemods.securitycraft.components.NamedPositions.streamCodec(net.geforcemods.securitycraft.items.SentryRemoteAccessToolItem.MAX_SENTRIES)).cacheEncoding().build());
		BOUND_MINES = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id("bound_mines"), net.minecraft.core.component.DataComponentType.<net.geforcemods.securitycraft.components.GlobalPositions>builder().persistent(net.geforcemods.securitycraft.components.GlobalPositions.codec(net.geforcemods.securitycraft.items.MineRemoteAccessToolItem.MAX_MINES)).networkSynchronized(net.geforcemods.securitycraft.components.GlobalPositions.streamCodec(net.geforcemods.securitycraft.items.MineRemoteAccessToolItem.MAX_MINES)).cacheEncoding().build());
		MINE_REMOTE_ACCESS_TOOL = registerItem("remote_access_mine", new net.geforcemods.securitycraft.items.MineRemoteAccessToolItem(new Item.Properties().stacksTo(1).component(BOUND_MINES, net.geforcemods.securitycraft.items.MineRemoteAccessToolItem.DEFAULT_POSITIONS).setId(ResourceKey.create(Registries.ITEM, id("remote_access_mine")))));
		CAMERA_MONITOR = registerItem("camera_monitor", new net.geforcemods.securitycraft.items.CameraMonitorItem(new Item.Properties().stacksTo(1).component(BOUND_CAMERAS, net.geforcemods.securitycraft.items.CameraMonitorItem.DEFAULT_NAMED_POSITIONS).setId(ResourceKey.create(Registries.ITEM, id("camera_monitor")))));
		SENTRY = registerItem("sentry", new net.geforcemods.securitycraft.items.SentryItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id("sentry")))));
		REMOTE_ACCESS_SENTRY = registerItem("remote_access_sentry", new net.geforcemods.securitycraft.items.SentryRemoteAccessToolItem(new Item.Properties().stacksTo(1).component(BOUND_SENTRIES, net.geforcemods.securitycraft.items.SentryRemoteAccessToolItem.DEFAULT_NAMED_POSITIONS).setId(ResourceKey.create(Registries.ITEM, id("remote_access_sentry")))));
		TAB_ITEMS.add(SENTRY);
		TAB_ITEMS.add(REMOTE_ACCESS_SENTRY);
		TASER = registerItem("taser", new net.geforcemods.securitycraft.items.TaserItem(new Item.Properties().durability(151).setId(ResourceKey.create(Registries.ITEM, id("taser"))), false));
		TASER_POWERED = registerItem("taser_powered", new net.geforcemods.securitycraft.items.TaserItem(new Item.Properties().durability(151).setId(ResourceKey.create(Registries.ITEM, id("taser_powered"))), true));
		TAB_ITEMS.add(TASER);
		COPY_MINE_REMOTE_ACCESS_TOOL_RECIPE_SERIALIZER = Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, id("copy_mine_remote_access_tool_recipe"), net.geforcemods.securitycraft.recipe.SimpleCraftingRecipeSerializer.create(net.geforcemods.securitycraft.recipe.CopyPositionComponentItemRecipe::mineRemoteAccessTool));
		COPY_CAMERA_MONITOR_RECIPE_SERIALIZER = Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, id("copy_camera_monitor_recipe"), net.geforcemods.securitycraft.recipe.SimpleCraftingRecipeSerializer.create(net.geforcemods.securitycraft.recipe.CopyPositionComponentItemRecipe::cameraMonitor));
		COPY_SENTRY_REMOTE_ACCESS_TOOL_RECIPE_SERIALIZER = Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, id("copy_sentry_remote_access_tool_recipe"), net.geforcemods.securitycraft.recipe.SimpleCraftingRecipeSerializer.create(net.geforcemods.securitycraft.recipe.CopyPositionComponentItemRecipe::sentryRemoteAccessTool));
		WIRE_CUTTERS = registerItem("wire_cutters", new net.geforcemods.securitycraft.items.WireCuttersItem(new Item.Properties().durability(476).setId(ResourceKey.create(Registries.ITEM, id("wire_cutters")))));

		Registry.register(BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE, id("reinforce_item"), net.geforcemods.securitycraft.misc.ReinforceBlockDispenseBehavior.MAP_CODEC);
		UNIVERSAL_BLOCK_REINFORCER_LVL1 = registerConverterItem("universal_block_reinforcer_lvl1", 300, true);
		UNIVERSAL_BLOCK_REINFORCER_LVL2 = registerConverterItem("universal_block_reinforcer_lvl2", 2700, true);
		UNIVERSAL_BLOCK_REINFORCER_LVL3 = registerConverterItem("universal_block_reinforcer_lvl3", 0, true);
		UNIVERSAL_BLOCK_REMOVER = registerItem("universal_block_remover", new net.geforcemods.securitycraft.items.UniversalBlockRemoverItem(new Item.Properties().stacksTo(1).durability(476).setId(ResourceKey.create(Registries.ITEM, id("universal_block_remover")))));

		UNREINFORCING = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id("unreinforcing"), net.minecraft.core.component.DataComponentType.<net.minecraft.util.Unit>builder().persistent(com.mojang.serialization.MapCodec.unitCodec(net.minecraft.util.Unit.INSTANCE)).networkSynchronized(net.minecraft.network.codec.StreamCodec.unit(net.minecraft.util.Unit.INSTANCE)).build());
		CODEBREAKER_LAST_USED = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id("codebreaker_last_used"), net.minecraft.core.component.DataComponentType.<Long>builder().persistent(com.mojang.serialization.Codec.LONG).networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.VAR_LONG).build());
		CODEBREAKER_DATA = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id("codebreaker_data"), net.minecraft.core.component.DataComponentType.<net.geforcemods.securitycraft.components.CodebreakerData>builder().persistent(net.geforcemods.securitycraft.components.CodebreakerData.CODEC).networkSynchronized(net.geforcemods.securitycraft.components.CodebreakerData.STREAM_CODEC).cacheEncoding().build());
		SUCCESS_CHANCE = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id("success_chance"), net.minecraft.core.component.DataComponentType.<Double>builder().persistent(com.mojang.serialization.Codec.doubleRange(-1.0D, 1.0D)).networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.DOUBLE).cacheEncoding().build());
		KEYCARD_DATA = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id("keycard_data"), net.minecraft.core.component.DataComponentType.<net.geforcemods.securitycraft.components.KeycardData>builder().persistent(net.geforcemods.securitycraft.components.KeycardData.CODEC).networkSynchronized(net.geforcemods.securitycraft.components.KeycardData.STREAM_CODEC).cacheEncoding().build());
		KEYCARD_HOLDER_DATA = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id("keycard_holder_data"), net.minecraft.core.component.DataComponentType.<net.geforcemods.securitycraft.components.KeycardHolderData>builder().persistent(net.geforcemods.securitycraft.components.KeycardHolderData.codec(net.geforcemods.securitycraft.items.KeycardHolderItem.SLOTS)).networkSynchronized(net.geforcemods.securitycraft.components.KeycardHolderData.streamCodec(net.geforcemods.securitycraft.items.KeycardHolderItem.SLOTS)).cacheEncoding().build());
		BLOCK_REINFORCING_SERIALIZER = Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, id("block_reinforcing"), net.geforcemods.securitycraft.recipe.SimpleCraftingRecipeSerializer.create(net.geforcemods.securitycraft.recipe.ReinforcerRecipe.Reinforcing::new));
		BLOCK_UNREINFORCING_SERIALIZER = Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, id("block_unreinforcing"), net.geforcemods.securitycraft.recipe.SimpleCraftingRecipeSerializer.create(net.geforcemods.securitycraft.recipe.ReinforcerRecipe.Unreinforcing::new));
		LIMITED_USE_KEYCARD_RECIPE_SERIALIZER = Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, id("limited_use_keycard_recipe"), new net.minecraft.world.item.crafting.RecipeSerializer<>(com.mojang.serialization.MapCodec.unit(new net.geforcemods.securitycraft.recipe.LimitedUseKeycardRecipe()), net.minecraft.network.codec.StreamCodec.unit(new net.geforcemods.securitycraft.recipe.LimitedUseKeycardRecipe())));
		BLOCK_REINFORCER_MENU = Registry.register(BuiltInRegistries.MENU, id("block_reinforcer"), new net.minecraft.world.inventory.MenuType<>(net.geforcemods.securitycraft.inventory.BlockReinforcerMenu::new, net.minecraft.world.flag.FeatureFlags.VANILLA_SET));

		KEYPAD_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("keypad"), FabricBlockEntityTypeBuilder.create(KeypadBlockEntity::new, KEYPAD).build());
		LASER_BLOCK_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("laser_block"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.LaserBlockBlockEntity::new, LASER_BLOCK).build());
		//every reinforced block carries this block entity purely to remember its owner, so they all have to be
		//listed as valid for the type; REINFORCED_BLOCKS is already fully populated by this point in init()
		java.util.List<Block> abstractBeBlocks = new ArrayList<>(java.util.List.of(LASER_FIELD, INVENTORY_SCANNER_FIELD, HORIZONTAL_REINFORCED_IRON_BARS, STONE_MINE, DEEPSLATE_MINE, COBBLED_DEEPSLATE_MINE, DIRT_MINE, COBBLESTONE_MINE, SAND_MINE, GRAVEL_MINE, NETHERRACK_MINE, END_STONE_MINE, COAL_MINE, DEEPSLATE_COAL_MINE, IRON_MINE, DEEPSLATE_IRON_MINE, GOLD_MINE, DEEPSLATE_GOLD_MINE, COPPER_MINE, DEEPSLATE_COPPER_MINE, REDSTONE_MINE, DEEPSLATE_REDSTONE_MINE, EMERALD_MINE, DEEPSLATE_EMERALD_MINE, LAPIS_MINE, DEEPSLATE_LAPIS_MINE, DIAMOND_MINE, DEEPSLATE_DIAMOND_MINE, NETHER_GOLD_MINE, QUARTZ_MINE, ANCIENT_DEBRIS_MINE, GILDED_BLACKSTONE_MINE, FURNACE_MINE, SMOKER_MINE, BLAST_FURNACE_MINE));

		abstractBeBlocks.addAll(REINFORCED_BLOCKS);
		//the door has its own block entity type now; it stays listed here so doors placed by an older build,
		//whose saved block entity still says "abstract", keep loading with their owner intact
		abstractBeBlocks.add(PANIC_BUTTON);
		abstractBeBlocks.add(REINFORCED_DOOR);
		abstractBeBlocks.add(REINFORCED_PISTON_HEAD);
		ABSTRACT_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("abstract"), FabricBlockEntityTypeBuilder.create((pos, state) -> {
			//reinforced buttons, levers and pressure plates got Allowlist Module support after they shipped, and keep
			//this block entity type so ones placed earlier, saved as "abstract", load into the new block entity
			if (state.getBlock() instanceof net.geforcemods.securitycraft.blocks.reinforced.ReinforcedButtonBlock || state.getBlock() instanceof net.geforcemods.securitycraft.blocks.reinforced.ReinforcedLeverBlock || state.getBlock() instanceof net.geforcemods.securitycraft.blocks.reinforced.ReinforcedPressurePlateBlock || state.getBlock() instanceof net.geforcemods.securitycraft.blocks.reinforced.ReinforcedFenceGateBlock)
				return new net.geforcemods.securitycraft.blockentities.AllowlistOnlyBlockEntity(pos, state);
			else if (state.is(PANIC_BUTTON))
				return new net.geforcemods.securitycraft.blockentities.PanicButtonBlockEntity(pos, state);
			else if (state.getBlock() instanceof net.geforcemods.securitycraft.blocks.reinforced.ReinforcedPistonBaseBlock)
				return new net.geforcemods.securitycraft.blockentities.ValidationOwnableBlockEntity(pos, state);

			return new net.geforcemods.securitycraft.api.OwnableBlockEntity(ABSTRACT_BLOCK_ENTITY, pos, state);
		}, abstractBeBlocks.toArray(new Block[0])).build());
		ELECTRIFIED_FENCE_AND_GATE_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("electrified_fence_and_gate"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.ElectrifiedFenceAndGateBlockEntity::new, ELECTRIFIED_IRON_FENCE, ELECTRIFIED_IRON_FENCE_GATE).build());
		REINFORCED_DOOR_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("reinforced_door"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.ReinforcedDoorBlockEntity::new, REINFORCED_DOOR).build());
		KEYPAD_DOOR_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("keypad_door"), FabricBlockEntityTypeBuilder.create(KeypadDoorBlockEntity::new, KEYPAD_DOOR).build());
		KEYPAD_TRAPDOOR_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("keypad_trapdoor"), FabricBlockEntityTypeBuilder.create(KeypadTrapdoorBlockEntity::new, KEYPAD_TRAPDOOR).build());
		RETINAL_SCANNER_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("retinal_scanner"), FabricBlockEntityTypeBuilder.create(RetinalScannerBlockEntity::new, RETINAL_SCANNER).build());
		SCANNER_DOOR_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("scanner_door"), FabricBlockEntityTypeBuilder.create(ScannerDoorBlockEntity::new, SCANNER_DOOR).build());
		SCANNER_TRAPDOOR_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("scanner_trapdoor"), FabricBlockEntityTypeBuilder.create(ScannerTrapdoorBlockEntity::new, SCANNER_TRAPDOOR).build());
		KEYCARD_READER_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("keycard_reader"), FabricBlockEntityTypeBuilder.create(KeycardReaderBlockEntity::new, KEYCARD_READER).build());
		KEYCARD_LOCK_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("keycard_lock"), FabricBlockEntityTypeBuilder.create(KeycardLockBlockEntity::new, KEYCARD_LOCK).build());
		KEYPAD_CHEST_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("keypad_chest"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.KeypadChestBlockEntity::new, KEYPAD_CHEST).build());
		KEYPAD_BARREL_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("keypad_barrel"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.KeypadBarrelBlockEntity::new, KEYPAD_BARREL).build());
		KEYPAD_FURNACE_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("keypad_furnace"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.KeypadFurnaceBlockEntity::new, KEYPAD_FURNACE).build());
		KEYPAD_SMOKER_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("keypad_smoker"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.KeypadSmokerBlockEntity::new, KEYPAD_SMOKER).build());
		KEYPAD_BLAST_FURNACE_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("keypad_blast_furnace"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.KeypadBlastFurnaceBlockEntity::new, KEYPAD_BLAST_FURNACE).build());
		KEYPAD_FURNACE_MENU = Registry.register(BuiltInRegistries.MENU, id("keypad_furnace"), new net.fabricmc.fabric.api.menu.v1.ExtendedMenuType<>((syncId, inv, pos) -> new net.geforcemods.securitycraft.inventory.KeypadFurnaceMenu(syncId, inv.player.level(), pos, inv), net.minecraft.core.BlockPos.STREAM_CODEC));
		KEYPAD_SMOKER_MENU = Registry.register(BuiltInRegistries.MENU, id("keypad_smoker"), new net.fabricmc.fabric.api.menu.v1.ExtendedMenuType<>((syncId, inv, pos) -> new net.geforcemods.securitycraft.inventory.KeypadSmokerMenu(syncId, inv.player.level(), pos, inv), net.minecraft.core.BlockPos.STREAM_CODEC));
		KEYPAD_BLAST_FURNACE_MENU = Registry.register(BuiltInRegistries.MENU, id("keypad_blast_furnace"), new net.fabricmc.fabric.api.menu.v1.ExtendedMenuType<>((syncId, inv, pos) -> new net.geforcemods.securitycraft.inventory.KeypadBlastFurnaceMenu(syncId, inv.player.level(), pos, inv), net.minecraft.core.BlockPos.STREAM_CODEC));
		KEYCARD_READER_MENU = Registry.register(BuiltInRegistries.MENU, id("keycard_reader"), new net.fabricmc.fabric.api.menu.v1.ExtendedMenuType<>((syncId, inv, pos) -> new net.geforcemods.securitycraft.inventory.KeycardReaderMenu(syncId, inv.player.level(), pos, inv), net.minecraft.core.BlockPos.STREAM_CODEC));
		KEYCARD_HOLDER_MENU = Registry.register(BuiltInRegistries.MENU, id("keycard_holder"), new net.minecraft.world.inventory.MenuType<>(net.geforcemods.securitycraft.inventory.KeycardHolderMenu::new, net.minecraft.world.flag.FeatureFlags.VANILLA_SET));
		REINFORCED_HOPPER_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("reinforced_hopper"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.ReinforcedHopperBlockEntity::new, REINFORCED_BY_NAME.get("reinforced_hopper")).build());
		REINFORCED_DISPENSER_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("reinforced_dispenser"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.ReinforcedDispenserBlockEntity::new, REINFORCED_BY_NAME.get("reinforced_dispenser")).build());
		REINFORCED_DROPPER_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("reinforced_dropper"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.ReinforcedDropperBlockEntity::new, REINFORCED_BY_NAME.get("reinforced_dropper")).build());
		REINFORCED_OBSERVER_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("reinforced_observer"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.ReinforcedObserverBlockEntity::new, REINFORCED_BY_NAME.get("reinforced_observer")).build());
		REINFORCED_MOVING_PISTON_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("reinforced_moving_piston"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.ReinforcedPistonMovingBlockEntity::new, REINFORCED_MOVING_PISTON).build());
		REINFORCED_CAULDRON_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("reinforced_cauldron"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.ReinforcedCauldronBlockEntity::new, REINFORCED_CAULDRON, REINFORCED_WATER_CAULDRON, REINFORCED_LAVA_CAULDRON, REINFORCED_POWDER_SNOW_CAULDRON).build());
		REINFORCED_LECTERN_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("reinforced_lectern"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.ReinforcedLecternBlockEntity::new, REINFORCED_LECTERN).build());
		REINFORCED_CHISELED_BOOKSHELF_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("reinforced_chiseled_bookshelf"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.ReinforcedChiseledBookshelfBlockEntity::new, REINFORCED_CHISELED_BOOKSHELF).build());
		REINFORCED_POTENT_SULFUR_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("reinforced_potent_sulfur"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.ReinforcedPotentSulfurBlockEntity::new, reinforcedPotentSulfur).build());
		REINFORCED_LECTERN_MENU = Registry.register(BuiltInRegistries.MENU, id("reinforced_lectern"), new net.fabricmc.fabric.api.menu.v1.ExtendedMenuType<>((syncId, inv, pos) -> new net.geforcemods.securitycraft.inventory.ReinforcedLecternMenu(syncId, inv.player.level(), pos, inv), net.minecraft.core.BlockPos.STREAM_CODEC));
		SECRET_SIGN_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("secret_sign"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.SecretSignBlockEntity::new, SECRET_OAK_SIGN, SECRET_OAK_WALL_SIGN, SECRET_SPRUCE_SIGN, SECRET_SPRUCE_WALL_SIGN, SECRET_BIRCH_SIGN, SECRET_BIRCH_WALL_SIGN, SECRET_JUNGLE_SIGN, SECRET_JUNGLE_WALL_SIGN, SECRET_ACACIA_SIGN, SECRET_ACACIA_WALL_SIGN, SECRET_DARK_OAK_SIGN, SECRET_DARK_OAK_WALL_SIGN, SECRET_MANGROVE_SIGN, SECRET_MANGROVE_WALL_SIGN, SECRET_CHERRY_SIGN, SECRET_CHERRY_WALL_SIGN, SECRET_PALE_OAK_SIGN, SECRET_PALE_OAK_WALL_SIGN, SECRET_BAMBOO_SIGN, SECRET_BAMBOO_WALL_SIGN, SECRET_CRIMSON_SIGN, SECRET_CRIMSON_WALL_SIGN, SECRET_WARPED_SIGN, SECRET_WARPED_WALL_SIGN).build());
		SECRET_HANGING_SIGN_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("secret_hanging_sign"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.SecretHangingSignBlockEntity::new, SECRET_OAK_HANGING_SIGN, SECRET_OAK_WALL_HANGING_SIGN, SECRET_SPRUCE_HANGING_SIGN, SECRET_SPRUCE_WALL_HANGING_SIGN, SECRET_BIRCH_HANGING_SIGN, SECRET_BIRCH_WALL_HANGING_SIGN, SECRET_JUNGLE_HANGING_SIGN, SECRET_JUNGLE_WALL_HANGING_SIGN, SECRET_ACACIA_HANGING_SIGN, SECRET_ACACIA_WALL_HANGING_SIGN, SECRET_DARK_OAK_HANGING_SIGN, SECRET_DARK_OAK_WALL_HANGING_SIGN, SECRET_MANGROVE_HANGING_SIGN, SECRET_MANGROVE_WALL_HANGING_SIGN, SECRET_CHERRY_HANGING_SIGN, SECRET_CHERRY_WALL_HANGING_SIGN, SECRET_PALE_OAK_HANGING_SIGN, SECRET_PALE_OAK_WALL_HANGING_SIGN, SECRET_BAMBOO_HANGING_SIGN, SECRET_BAMBOO_WALL_HANGING_SIGN, SECRET_CRIMSON_HANGING_SIGN, SECRET_CRIMSON_WALL_HANGING_SIGN, SECRET_WARPED_HANGING_SIGN, SECRET_WARPED_WALL_HANGING_SIGN).build());
		MINE_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("mine"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.MineBlockEntity::new, MINE).build());
		BOUNCING_BETTY_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("bouncing_betty"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.BouncingBettyBlockEntity::new, BOUNCING_BETTY).build());
		CLAYMORE_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("claymore"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.ClaymoreBlockEntity::new, CLAYMORE).build());
		IMS_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("ims"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.IMSBlockEntity::new, IMS).build());
		TRACK_MINE_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("track_mine"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.TrackMineBlockEntity::new, TRACK_MINE).build());
		BRUSHABLE_MINE_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("brushable_mine"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.BrushableMineBlockEntity::new, SUSPICIOUS_SAND_MINE, SUSPICIOUS_GRAVEL_MINE).build());
		CREAKING_HEART_MINE_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("creaking_heart_mine"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.CreakingHeartMineBlockEntity::new, CREAKING_HEART_MINE).build());
		PORTABLE_RADAR_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("portable_radar"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.PortableRadarBlockEntity::new, PORTABLE_RADAR).build());
		BOUNCING_BETTY_ENTITY = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("bouncingbetty"), EntityType.Builder.<BouncingBetty>of(BouncingBetty::new, MobCategory.MISC).sized(0.5F, 0.2F).clientTrackingRange(8).updateInterval(1).build(ResourceKey.create(Registries.ENTITY_TYPE, id("bouncingbetty"))));
		IMS_BOMB_ENTITY = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("imsbomb"), EntityType.Builder.<IMSBomb>of(IMSBomb::new, MobCategory.MISC).sized(0.25F, 0.3F).clientTrackingRange(16).updateInterval(1).build(ResourceKey.create(Registries.ENTITY_TYPE, id("imsbomb"))));
		SENTRY_ENTITY = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("sentry"), EntityType.Builder.<net.geforcemods.securitycraft.entity.sentry.Sentry>of(net.geforcemods.securitycraft.entity.sentry.Sentry::new, MobCategory.MISC).sized(1.0F, 1.01F).eyeHeight(1.6F).clientTrackingRange(256).updateInterval(1).build(ResourceKey.create(Registries.ENTITY_TYPE, id("sentry"))));
		BULLET_ENTITY = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("bullet"), EntityType.Builder.<net.geforcemods.securitycraft.entity.sentry.Bullet>of(net.geforcemods.securitycraft.entity.sentry.Bullet::new, MobCategory.MISC).sized(0.15F, 0.1F).clientTrackingRange(256).updateInterval(1).build(ResourceKey.create(Registries.ENTITY_TYPE, id("bullet"))));
		DISGUISABLE_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("disguisable"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.DisguisableBlockEntity::new, SENTRY_DISGUISE).build());
		CAGE_TRAP_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("cage_trap"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.CageTrapBlockEntity::new, CAGE_TRAP).build());
		FLOOR_TRAP_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("floor_trap"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.FloorTrapBlockEntity::new, FLOOR_TRAP).build());
		INVENTORY_SCANNER_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("inventory_scanner"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.InventoryScannerBlockEntity::new, INVENTORY_SCANNER).build());
		INVENTORY_SCANNER_MENU = Registry.register(BuiltInRegistries.MENU, id("inventory_scanner"), new net.fabricmc.fabric.api.menu.v1.ExtendedMenuType<>((syncId, inv, pos) -> new net.geforcemods.securitycraft.inventory.InventoryScannerMenu(syncId, inv.player.level(), pos, inv), net.minecraft.core.BlockPos.STREAM_CODEC));
		PROTECTO_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("protecto"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.ProtectoBlockEntity::new, PROTECTO).build());
		REINFORCED_IRON_BARS_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("reinforced_iron_bars"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.ReinforcedIronBarsBlockEntity::new, REINFORCED_IRON_BARS).build());
		REINFORCED_SHELF_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("reinforced_shelf"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.ReinforcedShelfBlockEntity::new, REINFORCED_BLOCKS.stream().filter(net.geforcemods.securitycraft.blocks.reinforced.ReinforcedShelfBlock.class::isInstance).toArray(Block[]::new)).build());
		CUSTOMIZE_BLOCK_MENU = Registry.register(BuiltInRegistries.MENU, id("customize_block"), new net.fabricmc.fabric.api.menu.v1.ExtendedMenuType<>((syncId, inv, pos) -> new net.geforcemods.securitycraft.inventory.CustomizeBlockMenu(syncId, inv.player.level(), pos, inv), net.minecraft.core.BlockPos.STREAM_CODEC));
		SINGLE_LENS_MENU = Registry.register(BuiltInRegistries.MENU, id("single_lens"), new net.fabricmc.fabric.api.menu.v1.ExtendedMenuType<>((syncId, inv, pos) -> new net.geforcemods.securitycraft.inventory.SingleLensMenu(syncId, inv.player.level(), pos, inv), net.minecraft.core.BlockPos.STREAM_CODEC));
		net.geforcemods.securitycraft.misc.SCSounds.register();
		KEY_PANEL_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("key_panel"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.KeyPanelBlockEntity::new, KEY_PANEL).build());
		FRAME_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("keypad_frame"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.FrameBlockEntity::new, FRAME).build());
		LASER_BLOCK_MENU = Registry.register(BuiltInRegistries.MENU, id("laser_block"), new net.fabricmc.fabric.api.menu.v1.ExtendedMenuType<>((syncId, inv, data) -> new net.geforcemods.securitycraft.inventory.LaserBlockMenu(syncId, inv.player.level(), data.pos(), data.sideConfig(), inv), net.geforcemods.securitycraft.inventory.LaserBlockData.STREAM_CODEC));
		DISGUISE_MODULE_MENU = Registry.register(BuiltInRegistries.MENU, id("disguise_module"), new net.minecraft.world.inventory.MenuType<>(net.geforcemods.securitycraft.inventory.DisguiseModuleMenu::new, net.minecraft.world.flag.FeatureFlags.VANILLA_SET));

		abstractBeBlocks.add(PANIC_BUTTON);
		MOTION_LIGHT_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("motion_light"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.MotionActivatedLightBlockEntity::new, MOTION_ACTIVATED_LIGHT).build());
		SECURITY_CAMERA_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("security_camera"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.SecurityCameraBlockEntity::new, SECURITY_CAMERA).build());
		net.minecraft.resources.ResourceKey<EntityType<?>> camKey = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, id("securitycamera"));
		SECURITY_CAMERA_ENTITY = Registry.register(BuiltInRegistries.ENTITY_TYPE, camKey, EntityType.Builder.<net.geforcemods.securitycraft.entity.camera.SecurityCamera>of(net.geforcemods.securitycraft.entity.camera.SecurityCamera::new, MobCategory.MISC).sized(0.0001F, 0.0001F).clientTrackingRange(16).updateInterval(1).build(camKey));
		ALARM_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("alarm"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.AlarmBlockEntity::new, ALARM).build());
		USERNAME_LOGGER_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("username_logger"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.UsernameLoggerBlockEntity::new, USERNAME_LOGGER).build());
		BLOCK_CHANGE_DETECTOR_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("block_change_detector"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.BlockChangeDetectorBlockEntity::new, BLOCK_CHANGE_DETECTOR).build());
		PROJECTOR_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("projector"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.ProjectorBlockEntity::new, PROJECTOR).build());
		SECURE_TRADING_STATION_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("secure_trading_station"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.SecureTradingStationBlockEntity::new, SECURE_TRADING_STATION).build());
		RIFT_STABILIZER_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("rift_stabilizer"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.RiftStabilizerBlockEntity::new, RIFT_STABILIZER).build());
		TROPHY_SYSTEM_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("trophy_system"), FabricBlockEntityTypeBuilder.create(net.geforcemods.securitycraft.blockentities.TrophySystemBlockEntity::new, TROPHY_SYSTEM).build());
		TROPHY_SYSTEM_MENU = Registry.register(BuiltInRegistries.MENU, id("trophy_system"), new net.fabricmc.fabric.api.menu.v1.ExtendedMenuType<>((syncId, inv, pos) -> new net.geforcemods.securitycraft.inventory.TrophySystemMenu(syncId, inv.player.level(), pos, inv), net.minecraft.core.BlockPos.STREAM_CODEC));

		BLOCK_CHANGE_DETECTOR_MENU = Registry.register(BuiltInRegistries.MENU, id("block_change_detector"), new net.fabricmc.fabric.api.menu.v1.ExtendedMenuType<>((syncId, inv, pos) -> new net.geforcemods.securitycraft.inventory.BlockChangeDetectorMenu(syncId, inv.player.level(), pos, inv), net.minecraft.core.BlockPos.STREAM_CODEC));
		PROJECTOR_MENU = Registry.register(BuiltInRegistries.MENU, id("projector"), new net.fabricmc.fabric.api.menu.v1.ExtendedMenuType<>((syncId, inv, pos) -> new net.geforcemods.securitycraft.inventory.ProjectorMenu(syncId, inv.player.level(), pos, inv), net.minecraft.core.BlockPos.STREAM_CODEC));
		SECURE_TRADING_STATION_MENU = Registry.register(BuiltInRegistries.MENU, id("secure_trading_station"), new net.fabricmc.fabric.api.menu.v1.ExtendedMenuType<>((syncId, inv, pos) -> new net.geforcemods.securitycraft.inventory.SecureTradingStationMenu(syncId, inv.player.level(), pos, inv), net.minecraft.core.BlockPos.STREAM_CODEC));

		//These block entities subclass a vanilla one whose (BlockPos, BlockState) constructor hard-codes the vanilla
		//BlockEntityType, so MC's BlockEntity#validateBlockState rejects the SecurityCraft block before the subclass
		//constructor can run. Register the SecurityCraft blocks into the vanilla type's valid-block set too.
		allowVanillaBlockEntityOn(net.minecraft.world.level.block.entity.BlockEntityTypes.HOPPER, REINFORCED_HOPPER_BLOCK_ENTITY);
		allowVanillaBlockEntityOn(net.minecraft.world.level.block.entity.BlockEntityTypes.LECTERN, REINFORCED_LECTERN_BLOCK_ENTITY);
		allowVanillaBlockEntityOn(net.minecraft.world.level.block.entity.BlockEntityTypes.CHISELED_BOOKSHELF, REINFORCED_CHISELED_BOOKSHELF_BLOCK_ENTITY);
		allowVanillaBlockEntityOn(net.minecraft.world.level.block.entity.BlockEntityTypes.SHELF, REINFORCED_SHELF_BLOCK_ENTITY);
		allowVanillaBlockEntityOn(net.minecraft.world.level.block.entity.BlockEntityTypes.POTENT_SULFUR, REINFORCED_POTENT_SULFUR_BLOCK_ENTITY);
		allowVanillaBlockEntityOn(net.minecraft.world.level.block.entity.BlockEntityTypes.SIGN, SECRET_SIGN_BLOCK_ENTITY);
		allowVanillaBlockEntityOn(net.minecraft.world.level.block.entity.BlockEntityTypes.HANGING_SIGN, SECRET_HANGING_SIGN_BLOCK_ENTITY);
		allowVanillaBlockEntityOn(net.minecraft.world.level.block.entity.BlockEntityTypes.BRUSHABLE_BLOCK, BRUSHABLE_MINE_BLOCK_ENTITY);
		allowVanillaBlockEntityOn(net.minecraft.world.level.block.entity.BlockEntityTypes.CREAKING_HEART, CREAKING_HEART_MINE_BLOCK_ENTITY);
		registerCreativeTab();
	}

	private static boolean isGlass(String name, String category) {
		return category.equals("glass") || (category.equals("pane") && name.contains("glass"));
	}

	private static boolean isCutout(String name, String category) {
		return category.equals("trapdoor") || name.equals("reinforced_iron_bars");
	}

	private static void registerReinforced(String name, String category) {
		//every shape uses its own reinforced subclass so the block carries an owner; see OwnershipUtils for why
		//this port keeps the vanilla class as the superclass instead of reimplementing it the way upstream does
		BlockBehaviour.Properties props = reinforcedProps(name, category);

		if (name.equals("reinforced_moss_block") || name.equals("reinforced_pale_moss_block"))
			props.pushReaction(PushReaction.PUSH_PULL);

		Block block = switch (category) {
			case "pillar" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedPillarBlock(props);
			case "glass" -> name.equals("reinforced_tinted_glass") ? new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedTintedGlassBlock(props) : name.contains("stained_glass") ? new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedStainedGlassBlock(props) : new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedGlassBlock(props);
			case "pane" -> name.equals("reinforced_iron_bars") ? (REINFORCED_IRON_BARS = new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedIronBarsBlock(props)) : name.contains("stained_glass_pane") ? new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedStainedGlassPaneBlock(props) : new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedPaneBlock(props);
			case "fence" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedFenceBlock(props);
			case "fence_gate" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedFenceGateBlock(props, woodTypeFor(name));
			case "wall" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedWallBlock(props);
			case "slab" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedSlabBlock(props);
			case "stairs" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedStairBlock(Blocks.STONE.defaultBlockState(), props);
			case "button" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedButtonBlock(props.pushReaction(PushReaction.IMMOVEABLE).forceSolidOn(), blockSetTypeFor(name), isStoneButton(name) ? 20 : 30);
			case "pressure_plate" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedPressurePlateBlock(props.pushReaction(PushReaction.IMMOVEABLE).forceSolidOn(), blockSetTypeFor(name));
			case "trapdoor" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedTrapdoorBlock(BlockSetType.IRON, props);
			default -> switch (name) {
				case "reinforced_amethyst_block" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedAmethystBlock(props);
				case "reinforced_crying_obsidian" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedCryingObsidianBlock(props);
				case "reinforced_mud" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedMudBlock(props);
				case "reinforced_redstone_block" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedRedstoneBlock(props);
				case "reinforced_magma_block" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedMagmaBlock(props);
				case "reinforced_soul_sand" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedSoulSandBlock(props);
				case "reinforced_sand", "reinforced_red_sand", "reinforced_gravel" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedFallingBlock(props);
				case "reinforced_grass_path" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedDirtPathBlock(props);
				case "reinforced_crimson_nylium", "reinforced_warped_nylium" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedNyliumBlock(props);
				case "reinforced_rooted_dirt" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedRootedDirtBlock(props);
				case "reinforced_obsidian" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedObsidianBlock(props);
				default -> new BaseReinforcedBlock(props);
			};
		};
		register(name, block);
		REINFORCED_BLOCKS.add(block);
		REINFORCED_BY_NAME.put(name, block);

		if (isGlass(name, category))
			GLASS_BLOCKS.add(block);

		if (isCutout(name, category))
			CUTOUT_BLOCKS.add(block);

		if (category.equals("pane") && name.contains("glass"))
			GLASS_PANE_BLOCKS.add(block);
	}

	private static Block register(String name, java.util.function.Function<ResourceKey<Block>, Block> factory) {
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id(name));
		Block block = factory.apply(blockKey);
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id(name));
		BlockItem item = block instanceof net.minecraft.world.level.block.DoorBlock ? new net.minecraft.world.item.DoubleHighBlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(itemKey)) : block instanceof net.geforcemods.securitycraft.blocks.ProjectorBlock ? new net.geforcemods.securitycraft.items.ProjectorItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(itemKey)) : new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(itemKey));
		//link block -> item before the block is registered: Fabric's shape-cache warm-up calls Block#asItem the
		//moment a block registers and Block caches that result forever, so a BlockItem registered afterwards is
		//never seen (asItem stays air) - which drops the block from the manual's recipe grid and item lookups
		item.registerBlocks(Item.BY_BLOCK, item);
		Registry.register(BuiltInRegistries.BLOCK, blockKey, block);
		Registry.register(BuiltInRegistries.ITEM, itemKey, item);
		TAB_ITEMS.add(item);
		return block;
	}

	/** Registers one of the {@link #REINFORCED_COPIES}: same shape class as vanilla, properties copied off it. */
	private static void registerReinforcedCopy(String name, Block vanilla, String category) {
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id(name));
		BlockBehaviour.Properties props = reinforcedCopy(vanilla).setId(blockKey);

		if (name.contains("crystal_quartz"))
			props.mapColor(MapColor.COLOR_CYAN);

		Block block = switch (category) {
			case "pillar" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedPillarBlock(props);
			case "stairs" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedStairBlock(Blocks.STONE.defaultBlockState(), props);
			case "slab" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedSlabBlock(props);
			case "carpet" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedCarpetBlock(props.forceSolidOn());
			case "wall" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedWallBlock(props);
			case "mossy_carpet" -> REINFORCED_PALE_MOSS_CARPET = new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedMossyCarpetBlock(props.pushReaction(PushReaction.PUSH_PULL));
			case "glazed_terracotta" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedGlazedTerracottaBlock(props);
			case "redstone_lamp" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedRedstoneLampBlock(props);
			case "grass_block" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedGrassBlock(props);
			case "snowy_dirt" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedSnowyDirtBlock(props);
			case "cobweb" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedCobwebBlock(props);
			case "pane" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedPaneBlock(props);
			case "chain" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedChainBlock(props);
			case "end_rod" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedEndRodBlock(props);
			case "lantern" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedLanternBlock(props.pushReaction(PushReaction.IMMOVEABLE));
			case "ladder" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedLadderBlock(props.pushReaction(PushReaction.IMMOVEABLE));
			case "scaffolding" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedScaffoldingBlock(props.pushReaction(PushReaction.PUSH_PULL));
			case "lever" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedLeverBlock(props.pushReaction(PushReaction.IMMOVEABLE).forceSolidOn());
			default -> switch (name) {
				case "reinforced_redstone_block" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedRedstoneBlock(props);
				case "reinforced_magma_block" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedMagmaBlock(props);
				case "reinforced_soul_sand" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedSoulSandBlock(props);
				case "reinforced_sand", "reinforced_red_sand", "reinforced_gravel" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedFallingBlock(props);
				case "reinforced_grass_path" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedDirtPathBlock(props);
				case "reinforced_crimson_nylium", "reinforced_warped_nylium" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedNyliumBlock(props);
				case "reinforced_rooted_dirt" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedRootedDirtBlock(props);
				case "reinforced_obsidian" -> new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedObsidianBlock(props);
				default -> new BaseReinforcedBlock(props);
			};
		};

		//the scaffolding needs its own block item to enforce ownership and use ReinforcedScaffoldingBlock#getDistance
		if (category.equals("scaffolding")) {
			ResourceKey<Item> scaffoldingKey = ResourceKey.create(Registries.ITEM, id(name));
			net.geforcemods.securitycraft.items.ReinforcedScaffoldingBlockItem scaffoldingItem = new net.geforcemods.securitycraft.items.ReinforcedScaffoldingBlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(scaffoldingKey));

			//ScaffoldingBlock#getCollisionShape calls Block#asItem, which the Fabric shape-cache warm-up runs the
			//moment the block is registered - and Block caches that first result forever. So the block -> item link
			//has to be in place before the block is registered, or the scaffolding ends up with no item (asItem == air).
			scaffoldingItem.registerBlocks(net.minecraft.world.item.Item.BY_BLOCK, scaffoldingItem);
			registerBlockNoItem(name, block);
			Registry.register(BuiltInRegistries.ITEM, scaffoldingKey, scaffoldingItem);
		}
		else
			register(name, block);

		REINFORCED_BLOCKS.add(block);
		REINFORCED_BY_NAME.put(name, block);

		//the grass block's side-overlay texture is part-transparent, so it needs the cutout layer
		if (NON_SOLID_CATEGORIES.contains(category) || category.equals("grass_block"))
			CUTOUT_BLOCKS.add(block);
	}

	private static final java.util.Set<String> NON_SOLID_CATEGORIES = java.util.Set.of("cobweb", "pane", "chain", "end_rod", "lantern", "ladder", "scaffolding", "lever", "mossy_carpet");

	/** A reinforced block that brings its own block entity, so it is not covered by either reinforced table. */
	private static Block registerFunctionalReinforced(String name, java.util.function.Function<ResourceKey<Block>, Block> factory) {
		Block block = register(name, factory);
		REINFORCED_BLOCKS.add(block);
		REINFORCED_BY_NAME.put(name, block);
		return block;
	}

	/**
	 * The properties a reinforced block is registered with: copied straight off the vanilla block it reinforces,
	 * the way upstream's {@code reinforcedCopy} does it, so hardness, tool requirement, sound and light all match.
	 * Only when there is no vanilla counterpart does this fall back to the by-shape guess.
	 *
	 * <p>Upstream copies through Forge's {@code ofFullCopy}, which also carries the four state predicates vanilla's
	 * own {@code Properties#copy} leaves behind; those matter for glass, so they are re-applied here.
	 */
		private static BlockBehaviour.Properties prop(float hardness) {
		return prop(MapColor.STONE, hardness);
	}

	private static BlockBehaviour.Properties prop(MapColor color, float hardness) {
		return alwaysDrop(BlockBehaviour.Properties.of().mapColor(color).requiresCorrectToolForDrops().strength(hardness, Float.MAX_VALUE));
	}

	private static BlockBehaviour.Properties propDisguisable(float hardness) {
		return propDisguisable(MapColor.STONE, hardness, true);
	}

	private static BlockBehaviour.Properties propDisguisable(MapColor color, float hardness) {
		return propDisguisable(color, hardness, true);
	}

	private static BlockBehaviour.Properties propDisguisable(MapColor color, float hardness, boolean forceSolidOn) {
		return propDisguisable(prop(color, hardness), forceSolidOn);
	}

	private static BlockBehaviour.Properties propDisguisable(BlockBehaviour.Properties properties, boolean forceSolidOn) {
		if (forceSolidOn)
			properties.forceSolidOn();

		return properties.noOcclusion().dynamicShape().isRedstoneConductor(net.geforcemods.securitycraft.blocks.DisguisableBlock::isNormalCube).isSuffocating(net.geforcemods.securitycraft.blocks.DisguisableBlock::isSuffocating);
	}

	private static boolean isStoneButton(String name) {
		return name.contains("stone");
	}

	private static BlockSetType blockSetTypeFor(String name) {
		if (name.contains("polished_blackstone"))
			return BlockSetType.POLISHED_BLACKSTONE;
		if (name.contains("stone"))
			return BlockSetType.STONE;
		if (name.contains("cherry"))
			return BlockSetType.CHERRY;
		if (name.contains("crimson"))
			return BlockSetType.CRIMSON;
		if (name.contains("warped"))
			return BlockSetType.WARPED;
		if (name.contains("bamboo"))
			return BlockSetType.BAMBOO;
		return BlockSetType.DEFAULT_WOOD;
	}

	private static WoodType woodTypeFor(String name) {
		if (name.contains("spruce"))
			return WoodType.SPRUCE;
		if (name.contains("birch"))
			return WoodType.BIRCH;
		if (name.contains("acacia"))
			return WoodType.ACACIA;
		if (name.contains("cherry"))
			return WoodType.CHERRY;
		if (name.contains("jungle"))
			return WoodType.JUNGLE;
		if (name.contains("dark_oak"))
			return WoodType.DARK_OAK;
		if (name.contains("crimson"))
			return WoodType.CRIMSON;
		if (name.contains("warped"))
			return WoodType.WARPED;
		if (name.contains("mangrove"))
			return WoodType.MANGROVE;
		if (name.contains("bamboo"))
			return WoodType.BAMBOO;
		if (name.contains("pale_oak"))
			return WoodType.PALE_OAK;
		return WoodType.OAK;
	}

	private static BlockBehaviour.Properties reinforcedProps(String name, String category) {
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id(name));
		Block vanilla = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("minecraft", COUNTERPART_EXCEPTIONS.getOrDefault(name, name.substring("reinforced_".length()))));

		if (vanilla == Blocks.AIR)
			return (isGlass(name, category) ? glassProps() : category.equals("pane") ? paneProps() : shapeProps(name)).setId(blockKey);

		BlockBehaviour.Properties props = reinforcedCopy(vanilla).setId(blockKey);

		if (isGlass(name, category))
			props.isValidSpawn((state, level, pos, type) -> false).isRedstoneConductor((state, level, pos) -> false).isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos, aabb) -> false);

		return props;
	}

	private static Block register(String name, Block block) {
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id(name));
		BlockItem item = block instanceof net.minecraft.world.level.block.DoorBlock ? new net.minecraft.world.item.DoubleHighBlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(itemKey)) : new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(itemKey));
		//see the note in register(String, Function): the block -> item link must exist before the block registers
		item.registerBlocks(Item.BY_BLOCK, item);
		Registry.register(BuiltInRegistries.BLOCK, id(name), block);
		Registry.register(BuiltInRegistries.ITEM, itemKey, item);
		TAB_ITEMS.add(item);
		return block;
	}

	private static Block registerBlockNoItem(String name, java.util.function.Function<ResourceKey<Block>, Block> factory) {
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id(name));
		return Registry.register(BuiltInRegistries.BLOCK, blockKey, factory.apply(blockKey));
	}

	private static Block registerBlockNoItem(String name, Block block) {
		return Registry.register(BuiltInRegistries.BLOCK, id(name), block);
	}

	private static void registerCreativeTab() {
		CreativeModeTab technical = CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
				.icon(() -> new ItemStack(USERNAME_LOGGER))
				.title(Component.translatable("itemGroup.securitycraft.technical"))
				//upstream's SCCreativeModeTabs order, with the entries whose blocks this port does not have yet left out
				.displayItems((params, output) -> {
					output.accept(SC_MANUAL);
					output.accept(FRAME);
					output.accept(KEY_PANEL_ITEM);
					output.accept(KEYPAD);
					output.accept(KEYPAD_CHEST);
					output.accept(KEYPAD_BARREL);
					output.accept(KEYPAD_FURNACE);
					output.accept(KEYPAD_SMOKER);
					output.accept(KEYPAD_BLAST_FURNACE);
					output.accept(KEYCARD_READER);
					output.accept(KEYCARD_LOCK);
					output.accept(KEYCARD_LV1);
					output.accept(KEYCARD_LV2);
					output.accept(KEYCARD_LV3);
					output.accept(KEYCARD_LV4);
					output.accept(KEYCARD_LV5);
					output.accept(KEYCARD_HOLDER);
					output.accept(LIMITED_USE_KEYCARD);
					output.accept(CODEBREAKER);
					output.accept(UNIVERSAL_KEY_CHANGER);
					output.accept(RETINAL_SCANNER);
					output.accept(LASER_BLOCK);
					output.accept(INVENTORY_SCANNER);
					output.accept(PORTABLE_RADAR);
					output.accept(TROPHY_SYSTEM);
					output.accept(RIFT_STABILIZER_ITEM);
					output.accept(SENTRY);
					output.accept(REMOTE_ACCESS_SENTRY);
					output.accept(PROTECTO);
					output.accept(FLOOR_TRAP);
					output.accept(CAGE_TRAP);
					output.accept(MINE_REMOTE_ACCESS_TOOL);
					output.accept(WIRE_CUTTERS);
					output.accept(CAMERA_MONITOR);
					output.accept(SECURITY_CAMERA_ITEM);
					output.accept(ALARM);
					output.accept(PANIC_BUTTON);
					output.accept(MOTION_ACTIVATED_LIGHT);
					output.accept(USERNAME_LOGGER);
					output.accept(PROJECTOR);
					output.accept(BLOCK_CHANGE_DETECTOR);
					output.accept(SECURE_TRADING_STATION);

					output.accept(ELECTRIFIED_IRON_FENCE);
					output.accept(ELECTRIFIED_IRON_FENCE_GATE);
					output.accept(REINFORCED_BY_NAME.get("reinforced_iron_trapdoor"));
					output.accept(KEYPAD_TRAPDOOR);
					output.accept(SCANNER_TRAPDOOR);
					output.accept(REINFORCED_DOOR);
					output.accept(KEYPAD_DOOR);
					output.accept(SCANNER_DOOR);
					output.accept(REINFORCED_PISTON);
					output.accept(REINFORCED_STICKY_PISTON);
					output.accept(REINFORCED_BY_NAME.get("reinforced_dispenser"));
					output.accept(REINFORCED_BY_NAME.get("reinforced_dropper"));
					output.accept(REINFORCED_BY_NAME.get("reinforced_observer"));
					output.accept(REINFORCED_CAULDRON);
					output.accept(REINFORCED_BY_NAME.get("reinforced_ladder"));
					output.accept(REINFORCED_BY_NAME.get("reinforced_hopper"));
					output.accept(LENS);
					output.accept(ALLOWLIST_MODULE);
					output.accept(DENYLIST_MODULE);
					output.accept(DISGUISE_MODULE);
					output.accept(REDSTONE_MODULE);
					output.accept(SPEED_MODULE);
					output.accept(SMART_MODULE);
					output.accept(STORAGE_MODULE);
					output.accept(HARMING_MODULE);
					output.accept(UNIVERSAL_BLOCK_MODIFIER);
					output.accept(UNIVERSAL_OWNER_CHANGER);
					output.accept(UNIVERSAL_BLOCK_REINFORCER_LVL1);
					output.accept(UNIVERSAL_BLOCK_REINFORCER_LVL2);
					output.accept(UNIVERSAL_BLOCK_REINFORCER_LVL3);
					output.accept(UNIVERSAL_BLOCK_REMOVER);
					output.accept(TASER);
					output.accept(FAKE_WATER_BUCKET);
					output.accept(FAKE_LAVA_BUCKET);
				})
				.build();
		//Fabric's ItemGroupsMixin sorts every non-vanilla creative tab by its Identifier and assigns the tab
		//positions from that order, so registration order has no effect. Upstream gets the order it wants from
		//NeoForge's withTabsBefore(); here the numeric prefixes are what put the tabs in upstream's order
		//(technical, explosives, decoration) instead of the alphabetical decoration/mine/technical.
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("1_technical"), technical);

		//the 42 entries are upstream's resolved order: the four non-block mines in declaration order, then the block mines sorted by the vanilla creative index of the block they are disguised as.
		CreativeModeTab mine = CreativeModeTab.builder(CreativeModeTab.Row.TOP, 1)
				.icon(() -> new ItemStack(MINE))
				.title(Component.translatable("itemGroup.securitycraft.explosives"))
				.displayItems((params, output) -> {
					output.accept(MINE_REMOTE_ACCESS_TOOL);
					output.accept(WIRE_CUTTERS);
					output.accept(CAMERA_MONITOR);
					output.accept(SECURITY_CAMERA_ITEM);
					output.accept(ALARM);
					output.accept(PANIC_BUTTON);
					output.accept(MOTION_ACTIVATED_LIGHT);
					output.accept(USERNAME_LOGGER);
					output.accept(PROJECTOR);
					output.accept(BLOCK_CHANGE_DETECTOR);
					output.accept(SECURE_TRADING_STATION);

					output.accept(Items.FLINT_AND_STEEL);
					output.accept(MINE);
					output.accept(BOUNCING_BETTY);
					output.accept(CLAYMORE);
					output.accept(IMS);
					output.accept(TRACK_MINE);
					output.accept(STONE_MINE);
					output.accept(COBBLESTONE_MINE);
					output.accept(DEEPSLATE_MINE);
					output.accept(COBBLED_DEEPSLATE_MINE);
					output.accept(NETHERRACK_MINE);
					output.accept(GILDED_BLACKSTONE_MINE);
					output.accept(END_STONE_MINE);
					output.accept(DIRT_MINE);
					output.accept(GRAVEL_MINE);
					output.accept(SAND_MINE);
					output.accept(COAL_MINE);
					output.accept(DEEPSLATE_COAL_MINE);
					output.accept(IRON_MINE);
					output.accept(DEEPSLATE_IRON_MINE);
					output.accept(COPPER_MINE);
					output.accept(DEEPSLATE_COPPER_MINE);
					output.accept(GOLD_MINE);
					output.accept(DEEPSLATE_GOLD_MINE);
					output.accept(REDSTONE_MINE);
					output.accept(DEEPSLATE_REDSTONE_MINE);
					output.accept(EMERALD_MINE);
					output.accept(DEEPSLATE_EMERALD_MINE);
					output.accept(LAPIS_MINE);
					output.accept(DEEPSLATE_LAPIS_MINE);
					output.accept(DIAMOND_MINE);
					output.accept(DEEPSLATE_DIAMOND_MINE);
					output.accept(NETHER_GOLD_MINE);
					output.accept(QUARTZ_MINE);
					output.accept(SUSPICIOUS_SAND_MINE);
					output.accept(SUSPICIOUS_GRAVEL_MINE);
					output.accept(CREAKING_HEART_MINE);
					output.accept(ANCIENT_DEBRIS_MINE_ITEM);
					output.accept(FURNACE_MINE);
					output.accept(SMOKER_MINE);
					output.accept(BLAST_FURNACE_MINE);
				})
				.build();
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("2_mine"), mine);

		CreativeModeTab decoration = CreativeModeTab.builder(CreativeModeTab.Row.TOP, 2)
				.icon(() -> new ItemStack(REINFORCED_BY_NAME.getOrDefault("reinforced_oak_stairs", KEYPAD)))
				.title(Component.translatable("itemGroup.securitycraft.decoration"))
				.displayItems((params, output) -> {
					output.accept(UNIVERSAL_BLOCK_REINFORCER_LVL1);
					output.accept(UNIVERSAL_BLOCK_REINFORCER_LVL2);
					output.accept(UNIVERSAL_BLOCK_REINFORCER_LVL3);
					output.accept(UNIVERSAL_BLOCK_REMOVER);
					//upstream keeps the iron trapdoor out of the sorted run (its item group is MANUAL) and appends
					//it, the door and the two electrified blocks at the end of the tab instead
					for (Block block : sortByVanillaOrder(REINFORCED_BLOCKS)) {
						if (block != REINFORCED_BY_NAME.get("reinforced_iron_trapdoor"))
							output.accept(block);

						//the original slots the secret signs in right behind the reinforced lectern, which is what puts
						//them ahead of everything that sorts by the vanilla redstone tab - the pistons, lever and so on
						if (block == REINFORCED_LECTERN) {
							for (ItemLike sign : SECRET_SIGN_ITEMS)
								output.accept(sign);
						}
					}

					output.accept(ELECTRIFIED_IRON_FENCE);
					output.accept(ELECTRIFIED_IRON_FENCE_GATE);
					output.accept(REINFORCED_BY_NAME.get("reinforced_iron_trapdoor"));
					output.accept(REINFORCED_DOOR);
					output.accept(KEYPAD_DOOR);
					output.accept(KEYPAD_TRAPDOOR);
					output.accept(SCANNER_DOOR);
					output.accept(SCANNER_TRAPDOOR);
					output.accept(RETINAL_SCANNER);
					output.accept(KEYCARD_READER);
					output.accept(KEYCARD_LOCK);
					output.accept(KEYCARD_LV1);
					output.accept(KEYCARD_LV2);
					output.accept(KEYCARD_LV3);
					output.accept(KEYCARD_LV4);
					output.accept(KEYCARD_LV5);
					output.accept(LIMITED_USE_KEYCARD);
					output.accept(KEYCARD_HOLDER);
				})
				.build();
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("3_decoration"), decoration);
	}

	private static List<Block> sortByVanillaOrder(List<Block> blocks) {
		List<Item> vanillaOrder = new ArrayList<>();

		for (ResourceKey<CreativeModeTab> key : List.of(CreativeModeTabs.BUILDING_BLOCKS, CreativeModeTabs.COLORED_BLOCKS, CreativeModeTabs.NATURAL_BLOCKS, CreativeModeTabs.FUNCTIONAL_BLOCKS, CreativeModeTabs.REDSTONE_BLOCKS)) {
			CreativeModeTab tab = BuiltInRegistries.CREATIVE_MODE_TAB.getValue(key);

			if (tab != null)
				for (ItemStack stack : tab.getDisplayItems())
					vanillaOrder.add(stack.getItem());
		}

		java.util.Map<Item, Integer> index = new HashMap<>();

		for (int i = 0; i < vanillaOrder.size(); i++)
			index.putIfAbsent(vanillaOrder.get(i), i);

		List<Block> sorted = new ArrayList<>(blocks);

		sorted.sort(java.util.Comparator.<Block>comparingInt(block -> {
			Block vanilla = vanillaCounterpart(block);
			Integer i = vanilla == null ? null : index.get(vanilla.asItem());
			return i == null ? Integer.MAX_VALUE : i.intValue();
		}));
		return sorted;
	}

	/**
	 * The handful of reinforced blocks whose plain counterpart is not simply their own name minus the prefix. The
	 * crystal quartz set is the mod's own, so upstream hands the counterpart to the constructor; this port derives
	 * it from the name everywhere else, which needs these two spelled out.
	 */
	private static final Map<String, String> COUNTERPART_EXCEPTIONS = Map.of(
			"reinforced_crystal_quartz_block", "crystal_quartz",
			"reinforced_chiseled_crystal_quartz_block", "chiseled_crystal_quartz",
			"reinforced_grass_path", "dirt_path",
			"reinforced_hardened_clay", "terracotta",
			"reinforced_normal_stone_slab", "stone_slab",
			"reinforced_stone_slab", "smooth_stone_slab");

	public static Block vanillaCounterpart(Block reinforced) {
		Identifier loc = BuiltInRegistries.BLOCK.getKey(reinforced);

		if (!loc.getNamespace().equals(SecurityCraft.MODID) || !loc.getPath().startsWith("reinforced_"))
			return null;

		String path = COUNTERPART_EXCEPTIONS.getOrDefault(loc.getPath(), loc.getPath().substring("reinforced_".length()));
		//the crystal quartz set is this mod's own, so its plain form lives in this namespace rather than vanilla's
		Block counterpart = BuiltInRegistries.BLOCK.getValue(id(path));

		if (counterpart == Blocks.AIR)
			counterpart = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("minecraft", path));

		return counterpart == Blocks.AIR ? null : counterpart;
	}

	public static Block reinforcedCounterpart(Block plain) {
		Identifier loc = BuiltInRegistries.BLOCK.getKey(plain);

		if (!loc.getNamespace().equals("minecraft") && !loc.getNamespace().equals(SecurityCraft.MODID))
			return null;

		for (Map.Entry<String, String> exception : COUNTERPART_EXCEPTIONS.entrySet()) {
			if (exception.getValue().equals(loc.getPath()))
				return REINFORCED_BY_NAME.get(exception.getKey());
		}

		return REINFORCED_BY_NAME.get("reinforced_" + loc.getPath());
	}

	private static Item registerItem(String name, Item item) {
		Registry.register(BuiltInRegistries.ITEM, id(name), item);
		return item;
	}

	/** Adds every block from {@code from}'s valid-block set to {@code vanilla}'s, so vanilla block-entity construction accepts them. */
	private static void allowVanillaBlockEntityOn(net.minecraft.world.level.block.entity.BlockEntityType<?> vanilla, net.minecraft.world.level.block.entity.BlockEntityType<?> from) {
		java.util.Set<Block> merged = new java.util.HashSet<>(vanilla.validBlocks);

		merged.addAll(from.validBlocks);
		vanilla.validBlocks = merged;
	}

	private static net.geforcemods.securitycraft.items.ModuleItem registerModule(String name, net.geforcemods.securitycraft.misc.ModuleType type, boolean containsCustomData, boolean canBeCustomized, boolean hasListData) {
		Item.Properties props = new Item.Properties().stacksTo(1).setId(ResourceKey.create(Registries.ITEM, id(name)));

		if (hasListData)
			props.component(LIST_MODULE_DATA, net.geforcemods.securitycraft.components.ListModuleData.EMPTY);

		if (type == net.geforcemods.securitycraft.misc.ModuleType.DISGUISE)
			props.component(net.minecraft.core.component.DataComponents.CONTAINER, net.minecraft.world.item.component.ItemContainerContents.EMPTY).component(SAVED_BLOCK_STATE, net.geforcemods.securitycraft.components.SavedBlockState.EMPTY);

		net.geforcemods.securitycraft.items.ModuleItem item = new net.geforcemods.securitycraft.items.ModuleItem(props, type, containsCustomData, canBeCustomized);

		Registry.register(BuiltInRegistries.ITEM, id(name), item);
		TAB_ITEMS.add(item);
		return item;
	}

	private static Item registerConverterItem(String name, int durability, boolean reinforcing) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name));
		Item.Properties props = new Item.Properties().stacksTo(1).setId(key);

		if (durability > 0)
			props.durability(durability);

		if (reinforcing)
			props.dispensed(ResourceKey.create(Registries.DISPENSE_BEHAVIOR, id("block_reinforcer")));

		Item item = new BlockReinforcerItem(props, reinforcing);
		Registry.register(BuiltInRegistries.ITEM, key, item);
		return item;
	}


	private static boolean isWood(String name) {
		return name.matches(".*(oak|spruce|birch|jungle|acacia|mangrove|cherry|bamboo|crimson|warped|planks|mosaic).*");
	}

	/** 1:1 with upstream: the furnace family lights up at level 13 while it is smelting. */
	private static BlockBehaviour.Properties keypadFurnaceProps() {
		return alwaysDrop(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, Float.MAX_VALUE).sound(BlockSoundSets.METAL)).lightLevel(state -> state.getValue(net.geforcemods.securitycraft.blocks.AbstractKeypadFurnaceBlock.LIT) ? 13 : 0);
	}

	/**
	 * Clears the "needs the right tool to drop" flag. Upstream's {@code always_drop} config defaults to true and is
	 * honoured by overriding Forge's {@code canHarvestBlock}, so every SecurityCraft block drops itself no matter
	 * what it was mined with - and, because vanilla reads the same flag to pick the mining-speed penalty, breaks at
	 * the same speed as if the right tool were held. Fabric has no such hook, so the flag is cleared here instead.
	 */
	private static BlockBehaviour.Properties alwaysDrop(BlockBehaviour.Properties props) {
		if (ConfigHandler.alwaysDrop)
			props.requiresCorrectToolForDrops = false;

		return props;
	}

	/** The crystal quartz set is vanilla quartz in cyan, so each block copies the quartz block it is shaped after. */
	private static BlockBehaviour.Properties crystalQuartzProps(Block quartzBlock) {
		return BlockBehaviour.Properties.ofFullCopy(quartzBlock).mapColor(MapColor.COLOR_CYAN);
	}

	private static BlockBehaviour.Properties shapeProps(String name) {
		boolean wood = isWood(name);
		boolean wool = name.contains("wool");
		BlockBehaviour.Properties p = BlockBehaviour.Properties.of().strength(wood || wool ? 2.0F : 5.0F, 12000.0F).sound(wood ? BlockSoundSets.WOOD : wool ? BlockSoundSets.WOOL : BlockSoundSets.STONE);

		return alwaysDrop(p);
	}

	/** 1:1 with upstream SCContent#prop(MapColor, float): the shared base for the standalone explosives. */
	private static BlockBehaviour.Properties mineProp(MapColor color, float hardness) {
		return alwaysDrop(BlockBehaviour.Properties.of().mapColor(color).requiresCorrectToolForDrops().strength(hardness, Float.MAX_VALUE));
	}

	/** 1:1 with upstream SCContent#reinforcedCopy(Block). */
	private static BlockBehaviour.Properties reinforcedCopy(Block block) {
		return alwaysDrop(BlockBehaviour.Properties.ofFullCopy(block).explosionResistance(Float.MAX_VALUE));
	}

	/** 1:1 with upstream SCContent#blockMine(String, Block). */
	private static Block blockMine(String name, Block vanillaBlock) {
		return register(name, key -> new BaseFullMineBlock(reinforcedCopy(vanillaBlock).setId(key), vanillaBlock));
	}

	private static BlockBehaviour.Properties glassProps() {
		return alwaysDrop(BlockBehaviour.Properties.of().strength(1.5F, 12000.0F).sound(BlockSoundSets.GLASS).noOcclusion().isValidSpawn((state, level, pos, type) -> false).isRedstoneConductor((state, level, pos) -> false).isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos, aabb) -> false));
	}

	private static BlockBehaviour.Properties paneProps() {
		return alwaysDrop(BlockBehaviour.Properties.of().strength(5.0F, 12000.0F).sound(BlockSoundSets.METAL).noOcclusion());
	}
}
