package net.yezon.theabyss.block;

import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;

public class RenaFenceGateBlock extends FenceGateBlock {
    public RenaFenceGateBlock(BlockBehaviour.Properties properties) {
        super(
            WoodType.OAK,
            properties
                .ignitedByLava()
                .instrument(NoteBlockInstrument.BASS)
                .sound(SoundType.STEM)
                .strength(3.0F, 10.0F)
                .noOcclusion()
                .isRedstoneConductor((bs, br, bp) -> false)
                .dynamicShape()
                .forceSolidOn()
        );
    }

}
