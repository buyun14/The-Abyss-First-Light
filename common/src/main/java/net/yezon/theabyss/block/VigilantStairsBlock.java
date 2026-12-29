package net.yezon.theabyss.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.yezon.theabyss.block.hooks.FlammableBlock;

public class VigilantStairsBlock extends StairBlock implements FlammableBlock {
    public VigilantStairsBlock(BlockBehaviour.Properties properties) {
        super(
            Blocks.AIR.defaultBlockState(),
            properties.ignitedByLava().instrument(NoteBlockInstrument.BASS).sound(SoundType.WOOD).strength(2.0F, 3.0F).dynamicShape()
        );
    }

    @Override
    public float getExplosionResistance() {
        return 3.0F;
    }

    @Override
    public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
        return 5;
    }

}
