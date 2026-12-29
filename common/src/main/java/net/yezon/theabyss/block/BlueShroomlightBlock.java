package net.yezon.theabyss.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class BlueShroomlightBlock extends Block {
    public BlueShroomlightBlock(BlockBehaviour.Properties properties) {
        super(
            properties
                .sound(SoundType.SHROOMLIGHT)
                .strength(0.25F, 10.0F)
                .lightLevel(s -> 15)
                .postProcess((bs, br, bp) -> bp)
                .emissiveRendering(bs -> true)
        );
    }

}
