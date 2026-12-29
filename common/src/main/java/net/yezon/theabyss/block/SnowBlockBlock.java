package net.yezon.theabyss.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.TriState;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.yezon.theabyss.block.hooks.PlantSoilBlock;

public class SnowBlockBlock extends Block implements PlantSoilBlock {
    public SnowBlockBlock(BlockBehaviour.Properties properties) {
        super(properties.sound(SoundType.SNOW).strength(1.0F, 10.0F).requiresCorrectToolForDrops());
    }

    @Override
    public TriState canSustainPlant(BlockState state, BlockGetter level, BlockPos soilPosition, Direction facing, BlockState plant) {
        return TriState.TRUE;
    }

}
