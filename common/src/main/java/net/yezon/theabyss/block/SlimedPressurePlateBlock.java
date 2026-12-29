package net.yezon.theabyss.block;

import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class SlimedPressurePlateBlock extends PressurePlateBlock {
    public SlimedPressurePlateBlock(BlockBehaviour.Properties properties) {
        super(
            TheabyssBlockSetTypes.IRON_MOBS,
            properties.ignitedByLava().sound(SoundType.WOOD).strength(1.0F, 10.0F).dynamicShape().forceSolidOn()
        );
    }

}
