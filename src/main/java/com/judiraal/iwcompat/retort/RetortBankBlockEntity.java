package com.judiraal.iwcompat.retort;

import com.judiraal.iwcompat.IWBlockEntities;
import com.judiraal.iwcompat.IWBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * The bank has no inventory of its own. It mirrors the heat of an adjacent YTech
 * alloy smelter only while a physical ceramic retort is mounted above it.
 */
public final class RetortBankBlockEntity extends BlockEntity {
    public RetortBankBlockEntity(BlockPos pos, BlockState state) {
        super(IWBlockEntities.RETORT_BANK.get(), pos, state);
    }

    public static void serverTick(
            Level level,
            BlockPos pos,
            BlockState state,
            RetortBankBlockEntity bank
    ) {
        if ((level.getGameTime() & 3L) != 0L) {
            return;
        }
        boolean hasRetort = level.getBlockState(pos.above()).is(IWBlocks.CERAMIC_RETORT);
        boolean heated = hasRetort && hasLitAlloySmelter(level, pos);
        if (state.getValue(RetortBankBlock.LIT) != heated) {
            level.setBlock(pos, state.setValue(RetortBankBlock.LIT, heated), Block.UPDATE_ALL);
        }
    }

    private static boolean hasLitAlloySmelter(Level level, BlockPos bankPos) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockState smelter = level.getBlockState(bankPos.relative(direction));
            if (RetortHeat.isAlloySmelter(smelter)
                    && smelter.hasProperty(BlockStateProperties.LIT)
                    && smelter.getValue(BlockStateProperties.LIT)) {
                return true;
            }
        }
        return false;
    }
}
