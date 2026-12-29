package net.yezon.theabyss.block;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

public class LoranEndOreBlock extends DropExperienceBlock implements HoverTextBlock {
    public LoranEndOreBlock(BlockBehaviour.Properties properties) {
        super(UniformInt.of(2, 5), properties.instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.AMETHYST).strength(4.0F, 10.0F).requiresCorrectToolForDrops());
    }

    @Override
    public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.theabyss.craft_armor_1"));
        tooltip.accept(Component.translatable("tooltip.theabyss.craft_armor_2"));
    }

}
