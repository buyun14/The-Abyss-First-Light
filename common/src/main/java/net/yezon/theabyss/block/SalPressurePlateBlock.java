package net.yezon.theabyss.block;

import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

public class SalPressurePlateBlock extends PressurePlateBlock {
    public SalPressurePlateBlock(BlockBehaviour.Properties properties) {
        super(
            BlockSetType.OAK,
            properties.ignitedByLava().instrument(NoteBlockInstrument.BASS).sound(SoundType.WOOD).strength(1.0F, 10.0F).dynamicShape().forceSolidOn()
        );
    }

}
