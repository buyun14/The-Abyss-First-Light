package net.yezon.theabyss.block;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

public class CobbleStoneWallBlock extends WallBlock {
    public CobbleStoneWallBlock(BlockBehaviour.Properties properties) {
        super(
            properties
                .instrument(NoteBlockInstrument.BASEDRUM)
                .sound(SoundType.STONE)
                .strength(3.0F, 10.0F)
                .requiresCorrectToolForDrops()
                .dynamicShape()
                .forceSolidOn()
        );
    }

    @Override
    protected int getLightDampening(BlockState state) {
        return 0;
    }

}
