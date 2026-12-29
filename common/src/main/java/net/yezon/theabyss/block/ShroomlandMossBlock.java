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

public class ShroomlandMossBlock extends Block implements PlantSoilBlock {
    public ShroomlandMossBlock(BlockBehaviour.Properties properties) {
        super(properties.sound(SoundType.NYLIUM).strength(0.6F).randomTicks());
    }

    @Override
    public TriState canSustainPlant(BlockState state, BlockGetter level, BlockPos soilPosition, Direction facing, BlockState plant) {
        return TriState.TRUE;
    }

}
