package net.yezon.theabyss.block;

import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

public class NightgroveButtonBlock extends ButtonBlock {
    public NightgroveButtonBlock(BlockBehaviour.Properties properties) {
        super(
            BlockSetType.OAK,
            30,
            properties.ignitedByLava().instrument(NoteBlockInstrument.BASS).sound(SoundType.WOOD).strength(1.5F, 10.0F).dynamicShape()
        );
    }

}
