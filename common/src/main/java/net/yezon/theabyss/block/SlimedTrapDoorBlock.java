package net.yezon.theabyss.block;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;

public class SlimedTrapDoorBlock extends TrapDoorBlock {
    public SlimedTrapDoorBlock(BlockBehaviour.Properties properties) {
        super(BlockSetType.STONE, properties.ignitedByLava().sound(SoundType.WOOD).strength(1.0F, 10.0F).dynamicShape());
    }

    @Override
    protected int getLightDampening(BlockState state) {
        return 0;
    }

}
