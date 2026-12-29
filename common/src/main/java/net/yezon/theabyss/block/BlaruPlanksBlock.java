package net.yezon.theabyss.block;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.yezon.theabyss.platform.common.util.DeferredSoundType;

public class BlaruPlanksBlock extends Block {
    public BlaruPlanksBlock(BlockBehaviour.Properties properties) {
        super(
            properties
                .ignitedByLava()
                .instrument(NoteBlockInstrument.BASS)
                .sound(
                    new DeferredSoundType(
                        1.0F,
                        1.0F,
                        () -> BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("theabyss:wood_place")),
                        () -> BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("theabyss:wood_step")),
                        () -> BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("theabyss:wood_place")),
                        () -> BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("block.wood.hit")),
                        () -> BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("block.wood.fall"))
                    )
                )
                .strength(2.0F, 10.0F)
        );
    }

}
