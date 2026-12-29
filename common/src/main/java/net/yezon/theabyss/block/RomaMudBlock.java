package net.yezon.theabyss.block;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.yezon.theabyss.platform.common.util.DeferredSoundType;

public class RomaMudBlock extends Block {
    public RomaMudBlock(BlockBehaviour.Properties properties) {
        super(
            properties
                .sound(
                    new DeferredSoundType(
                        1.0F,
                        1.0F,
                        () -> BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("theabyss:mud_step")),
                        () -> BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("theabyss:mud_step")),
                        () -> BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("theabyss:mud_step")),
                        () -> BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("theabyss:mud_step")),
                        () -> BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("theabyss:mud_step"))
                    )
                )
                .strength(1.0F, 10.0F)
                .speedFactor(0.6F)
        );
    }

}
