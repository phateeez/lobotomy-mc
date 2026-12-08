package net.phatetics.lobotomy.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;

public class LongBlock extends Block {

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);

    public enum Part implements StringRepresentable {
        LEFT("left"), CENTER("center"), RIGHT("right");

        private final String name;

        Part(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public LongBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(PART, Part.CENTER));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    private static BlockPos leftOf(BlockPos center, Direction facing) {
        return center.relative(facing.getClockWise());
    }

    private static BlockPos rightOf(BlockPos center, Direction facing) {
        return center.relative(facing.getCounterClockWise());
    }

    private static BlockPos centerOf(BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        return switch (state.getValue(PART)) {
            case CENTER -> pos;
            case LEFT -> pos.relative(facing.getCounterClockWise());
            case RIGHT -> pos.relative(facing.getClockWise());
        };
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        BlockPos center = context.getClickedPos();
        Level level = context.getLevel();

        // ถ้าที่ซ้ายหรือขวาไม่ว่าง ห้ามวาง
        if (!level.getBlockState(leftOf(center, facing)).canBeReplaced()
                || !level.getBlockState(rightOf(center, facing)).canBeReplaced()) {
            return null;
        }
        return defaultBlockState().setValue(FACING, facing).setValue(PART, Part.CENTER);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        Direction facing = state.getValue(FACING);
        level.setBlock(leftOf(pos, facing), state.setValue(PART, Part.LEFT), Block.UPDATE_ALL);
        level.setBlock(rightOf(pos, facing), state.setValue(PART, Part.RIGHT), Block.UPDATE_ALL);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (level instanceof ServerLevel) {
            Direction facing = state.getValue(FACING);
            BlockPos center = centerOf(pos, state);

            for (BlockPos p : new BlockPos[]{center, leftOf(center, facing), rightOf(center, facing)}) {
                if (p.equals(pos) || !level.getBlockState(p).is(this)) {
                    continue;
                }
                if (p.equals(center) && !player.isCreative()) {
                    level.destroyBlock(p, true, player);   // ส่วนกลางเป็นตัวดรอปของ
                } else {
                    level.setBlock(p, Blocks.AIR.defaultBlockState(),
                            Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                }
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
}