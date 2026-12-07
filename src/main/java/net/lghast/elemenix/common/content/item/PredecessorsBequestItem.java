package net.lghast.elemenix.common.content.item;

import net.lghast.elemenix.client.misc.Palette;
import net.lghast.elemenix.register.content.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.ArrayList;
import java.util.List;

@ParametersAreNonnullByDefault
public class PredecessorsBequestItem extends Item {
    private static final int SLOT_COUNT = 3;

    public PredecessorsBequestItem(Properties properties) {
        super(properties.stacksTo(1).rarity(Rarity.RARE));
    }

    public static ItemStack createDefault() {
        return create(List.of(
                new ItemStack(ModItems.ELEMENIC_ANALYZER.get()),
                new ItemStack(ModItems.ELEMENIC_MEMORIZER.get()),
                new ItemStack(ModItems.ELEMENIC_MEMORIZER.get())
        ));
    }

    public static ItemStack create(List<ItemStack> contents) {
        ItemStack stack = new ItemStack(ModItems.PREDECESSORS_BEQUEST.get());
        stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(contents));
        return stack;
    }

    public static List<ItemStack> getStoredStacks(ItemStack stack) {
        ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
        if (contents == null) {
            return List.of();
        }
        List<ItemStack> stacks = new ArrayList<>(SLOT_COUNT);
        contents.nonEmptyItemsCopy().forEach(stacks::add);
        return stacks;
    }

    private static List<ItemStack> getUnpackStacks(ItemStack stack) {
        List<ItemStack> stored = getStoredStacks(stack);
        if (!stored.isEmpty()) {
            return stored;
        }
        return getStoredStacks(createDefault());
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);

        if (!level.isClientSide) {
            for (ItemStack content : getUnpackStacks(stack)) {
                if (!player.getInventory().add(content)) {
                    player.drop(content, false);
                }
            }
            stack.shrink(1);
            player.playSound(SoundEvents.BUNDLE_DROP_CONTENTS, 0.8F, 0.8F + player.getRandom().nextFloat() * 0.4F);
        }

        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> components, TooltipFlag tooltipFlag) {
        components.add(Component.translatable("tooltip.elemenix.predecessors_bequest").withColor(Palette.GRAY_DARK));
        super.appendHoverText(stack, context, components, tooltipFlag);
    }
}
