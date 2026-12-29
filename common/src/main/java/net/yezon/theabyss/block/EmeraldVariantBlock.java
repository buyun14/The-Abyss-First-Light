package net.yezon.theabyss.block;

import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

public class EmeraldVariantBlock extends DropExperienceBlock {
    public EmeraldVariantBlock(BlockBehaviour.Properties properties) {
        super(UniformInt.of(3, 7), properties.instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE).strength(1.0F, 10.0F).requiresCorrectToolForDrops());
    }

}
