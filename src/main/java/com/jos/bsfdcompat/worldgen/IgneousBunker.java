package com.jos.bsfdcompat.worldgen;

import com.jos.bsfdcompat.BSFDCompat;
import com.legacy.blue_skies.registries.SkiesBlocks;
import com.legacy.blue_skies.registries.SkiesEntityTypes;
import com.legacy.structure_gel.api.events.RegisterJigsawCapabilityEvent;
import com.legacy.structure_gel.api.structure.jigsaw.ExtendedJigsawStructurePiece;
import com.legacy.structure_gel.api.structure.jigsaw.IPieceFactory;
import com.legacy.structure_gel.api.structure.jigsaw.JigsawCapability;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegisterEvent;

/** Structure Gel assembles the rooms; this class handles their spawner/chest markers. */
@Mod.EventBusSubscriber(modid = BSFDCompat.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class IgneousBunker {
    public static final ResourceLocation ID = new ResourceLocation(BSFDCompat.MODID, "igneous_bunker");

    // TODO: Replace this test mob when the bunker mob list is decided.
    private static final float RARE_CHEST_CHANCE = 0.25F;
    private static final ResourceLocation COMMON_LOOT =
            new ResourceLocation(BSFDCompat.MODID, "chests/igneous_bunker/common");
    private static final ResourceLocation RARE_LOOT =
            new ResourceLocation(BSFDCompat.MODID, "chests/igneous_bunker/rare");

    private static final StructurePieceType PIECE_TYPE = Piece::new;
    private static final JigsawCapability.JigsawType<Capability> CAPABILITY_TYPE = () -> Capability.CODEC;

    private IgneousBunker() {
    }

    @SubscribeEvent
    public static void registerPieceType(RegisterEvent event) {
        event.register(Registries.STRUCTURE_PIECE, helper -> helper.register(ID, PIECE_TYPE));
    }

    @SubscribeEvent
    public static void registerCapability(RegisterJigsawCapabilityEvent event) {
        event.register(ID, CAPABILITY_TYPE);
    }

    public static final class Capability implements JigsawCapability.IJigsawCapability {
        private static final Capability INSTANCE = new Capability();
        public static final Codec<Capability> CODEC = Codec.unit(INSTANCE);

        @Override
        public JigsawCapability.JigsawType<?> getType() {
            return CAPABILITY_TYPE;
        }

        @Override
        public IPieceFactory getPieceFactory() {
            return Piece::new;
        }
    }

    public static final class Piece extends ExtendedJigsawStructurePiece {
        public Piece(IPieceFactory.Context context) {
            super(context);
        }

        public Piece(StructurePieceSerializationContext context, CompoundTag tag) {
            super(context, tag);
        }

        @Override
        public StructurePieceType getType() {
            return PIECE_TYPE;
        }

        @Override
        public void handleDataMarker(String marker, BlockPos pos, ServerLevelAccessor level,
                                     RandomSource random, BoundingBox bounds) {
            if (!bounds.isInside(pos)) {
                return;
            }

            if (marker.equals("spawner")) {
                level.setBlock(pos, Blocks.SPAWNER.defaultBlockState(), 2);
                if (level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner) {
                    spawner.setEntityId(SkiesEntityTypes.EMBERBACK, random);
                }
            } else if (marker.startsWith("chest-")) {
                Direction facing = Direction.byName(marker.substring("chest-".length()));
                if (facing == null) {
                    return;
                }

                boolean rare = random.nextFloat() < RARE_CHEST_CHANCE;
                BlockState chest = (rare ? SkiesBlocks.maple_chest : SkiesBlocks.dusk_chest)
                        .defaultBlockState()
                        .setValue(ChestBlock.FACING, facing)
                        .rotate(level, pos, this.rotation);
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                createChest(level, bounds, random, pos, rare ? RARE_LOOT : COMMON_LOOT, chest);
            }
        }
    }
}
