package net.yezon.theabyss.block;

import java.util.function.Supplier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class AbyssLanternBlock extends LanternBlock {
    public AbyssLanternBlock(BlockBehaviour.Properties properties, Supplier<Block> dropAs, boolean hangingByDefault) {
        super(properties.mapColor(MapColor.METAL).forceSolidOn().strength(3.5F).sound(SoundType.LANTERN).lightLevel(s -> 15).noOcclusion()
            .pushReaction(PushReaction.POPPED));
        if (hangingByDefault) {
            this.registerDefaultState(this.defaultBlockState().setValue(HANGING, true));
        }
    }

}
