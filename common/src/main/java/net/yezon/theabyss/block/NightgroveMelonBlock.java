package net.yezon.theabyss.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class NightgroveMelonBlock extends Block {
    public NightgroveMelonBlock(BlockBehaviour.Properties properties) {
        super(
            properties
                .sound(SoundType.CROP)
                .strength(0.6F, 10.0F)
                .lightLevel(s -> 5)
                .postProcess((bs, br, bp) -> bp)
        );
    }

}
