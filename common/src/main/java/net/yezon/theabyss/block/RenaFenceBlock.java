package net.yezon.theabyss.block;

import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

public class RenaFenceBlock extends FenceBlock {
    public RenaFenceBlock(BlockBehaviour.Properties properties) {
        super(
            properties
                .ignitedByLava()
                .instrument(NoteBlockInstrument.BASS)
                .sound(SoundType.STEM)
                .strength(2.0F, 10.0F)
                .noOcclusion()
                .isRedstoneConductor((bs, br, bp) -> false)
                .dynamicShape()
                .forceSolidOn()
        );
    }

    @Override
    protected int getLightDampening(BlockState state) {
        return 0;
    }

}
