package net.lghast.elemenix.common.system.menu.transformer;

import net.lghast.elemenix.common.content.blockentity.TransformerBlockEntity;
import net.lghast.elemenix.common.system.advancement.ImitforgeTrigger;
import net.lghast.elemenix.common.system.misc.Imitforging;
import net.lghast.elemenix.common.system.menu.HintSlot;
import net.lghast.elemenix.core.resolver.BaseResolver;
import net.lghast.elemenix.register.system.ModStats;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class ImitforgingPageMenu extends ManualTransformerPageMenu {
    public static final int IMITFORGING_TARGET_SLOT = 3;
    public static final int IMITFORGING_APPEARANCE_SLOT = 4;
    public static final int SPECIAL_OUTPUT_SLOT = 5;

    private static final int SLOT_X_IMITFORGING_TARGET = 36;
    private static final int SLOT_Y_IMITFORGING_TARGET = 49;
    private static final int SLOT_X_IMITFORGING_APPEARANCE = 80;
    private static final int SLOT_Y_IMITFORGING_APPEARANCE = 49;
    private static final int SLOT_X_IMITFORGING_OUTPUT = 124;
    private static final int SLOT_Y_IMITFORGING_OUTPUT = 49;

    public ImitforgingPageMenu(TransformerMenu menu, TransformerBlockEntity blockEntity) {
        super(menu, blockEntity);
    }

    @Override
    public void addSlots() {
        menu.addPageSlot(new HintSlot(blockEntity, IMITFORGING_TARGET_SLOT, SLOT_X_IMITFORGING_TARGET, SLOT_Y_IMITFORGING_TARGET,
                Component.translatable("gui.elemenix.transformer.imitforging_target_hint")) {
            @Override
            public boolean isActive() {
                return menu.getMode() == TransformerBlockEntity.MODE_SPECIAL;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return isImitforgingTarget(stack);
            }

            @Override
            public void setChanged() {
                super.setChanged();
                menu.slotsChanged(blockEntity);
            }
        });

        menu.addPageSlot(new HintSlot(blockEntity, IMITFORGING_APPEARANCE_SLOT, SLOT_X_IMITFORGING_APPEARANCE, SLOT_Y_IMITFORGING_APPEARANCE,
                Component.translatable("gui.elemenix.transformer.imitforging_appearance_hint")) {
            @Override
            public boolean isActive() {
                return menu.getMode() == TransformerBlockEntity.MODE_SPECIAL;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return isImitforgingAppearance(stack);
            }

            @Override
            public void setChanged() {
                super.setChanged();
                menu.slotsChanged(blockEntity);
            }
        });

        menu.addPageSlot(new Slot(previewContainer, 0, SLOT_X_IMITFORGING_OUTPUT, SLOT_Y_IMITFORGING_OUTPUT) {
            @Override
            public boolean isActive() {
                return menu.getMode() == TransformerBlockEntity.MODE_SPECIAL;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public boolean mayPickup(Player player) {
                if (BaseResolver.isWarmingUp()) return false;
                return hasItem() && canAffordImitforging();
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                boolean removal = isImitforgingRemoval();
                consumeImitforging(player);
                if (!removal) {
                    player.awardStat(ModStats.IMITFORGING_COUNT.get());
                    if (player instanceof ServerPlayer serverPlayer) {
                        ImitforgeTrigger.TRIGGER.get().trigger(serverPlayer);
                    }
                }
                refreshPreview();
                menu.broadcastChanges();
                super.onTake(player, stack);
            }
        });
    }

    public boolean isImitforgingTarget(ItemStack stack) {
        return Imitforging.isImitforgable(stack);
    }

    public boolean isImitforgingAppearance(ItemStack stack) {
        return !stack.isEmpty() && Imitforging.isAllowedAppearance(stack);
    }

    public boolean canImitforge() {
        ItemStack target = blockEntity.getItem(IMITFORGING_TARGET_SLOT);
        ItemStack appearance = blockEntity.getItem(IMITFORGING_APPEARANCE_SLOT);
        return Imitforging.canApply(target, appearance);
    }

    public boolean canAffordImitforging() {
        if (!canImitforge()) return false;
        int cost = imitforgingCost();
        return cost >= 0 && blockEntity.getInputB() >= cost;
    }

    public int getImitforgingCost() {
        if (BaseResolver.isWarmingUp()) return 0;
        return Math.max(imitforgingCost(), 0);
    }

    private int imitforgingCost() {
        if (isImitforgingRemoval()) return 0;
        return Imitforging.getEnergixCost(blockEntity.getItem(IMITFORGING_TARGET_SLOT));
    }

    public ItemStack getImitforgingResult() {
        ItemStack target = blockEntity.getItem(IMITFORGING_TARGET_SLOT);
        ItemStack appearance = blockEntity.getItem(IMITFORGING_APPEARANCE_SLOT);
        return Imitforging.forgeResult(target, appearance);
    }

    @Nullable
    public Component getImitforgingError() {
        if (BaseResolver.isWarmingUp()) return null;
        if (Imitforging.isDisabled()) {
            return Component.translatable("gui.elemenix.imitforging.error.disabled");
        }

        ItemStack target = blockEntity.getItem(IMITFORGING_TARGET_SLOT);
        ItemStack appearance = blockEntity.getItem(IMITFORGING_APPEARANCE_SLOT);
        if (target.isEmpty()) return null;

        boolean removal = isImitforgingRemoval();
        if (!removal) {
            if (appearance.isEmpty()) return null;
            if (target.getItem() == appearance.getItem()) {
                return Component.translatable("gui.elemenix.imitforging.error.same_item");
            }
        } else {
            return null;
        }

        int cost = imitforgingCost();
        if (cost < 0) return null;
        if (blockEntity.getInputB() < cost) {
            return Component.translatable("gui.elemenix.imitforging.error.not_enough_energix");
        }
        return null;
    }

    private boolean isImitforgingRemoval() {
        return Imitforging.isImitforged(blockEntity.getItem(IMITFORGING_TARGET_SLOT))
                && blockEntity.getItem(IMITFORGING_APPEARANCE_SLOT).isEmpty();
    }

    private void consumeImitforging(Player player) {
        ItemStack target = blockEntity.getItem(IMITFORGING_TARGET_SLOT);
        if (target.isEmpty()) return;

        int cost = imitforgingCost();
        target.shrink(1);
        blockEntity.setItem(IMITFORGING_TARGET_SLOT, target);

        if (cost > 0) {
            blockEntity.setInputB(Math.max(0L, blockEntity.getInputB() - cost));
        }
        blockEntity.setChanged();

        Level level = blockEntity.getLevel();
        if (level != null) {
            level.playSound(null, player.blockPosition(), SoundEvents.SMITHING_TABLE_USE,
                    SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack originalStack = ItemStack.EMPTY;
        Slot slot = menu.getSlot(index);
        if (!slot.hasItem()) {
            return originalStack;
        }

        ItemStack slotStack = slot.getItem();
        originalStack = slotStack.copy();
        if (index == SPECIAL_OUTPUT_SLOT) {
            if (!slot.mayPickup(player)) return ItemStack.EMPTY;

            ItemStack crafted = slot.getItem().copy();
            if (crafted.getCount() != 1) return ItemStack.EMPTY;

            ItemStack toMove = crafted.copy();
            int playerInvStart = menu.getPlayerInvStart();
            if (!menu.movePageStack(toMove, playerInvStart, playerInvStart + 36, false)) return ItemStack.EMPTY;
            if (!toMove.isEmpty()) return ItemStack.EMPTY;

            boolean removal = isImitforgingRemoval();
            slot.set(ItemStack.EMPTY);
            consumeImitforging(player);

            if (!removal) {
                player.awardStat(ModStats.IMITFORGING_COUNT.get());
                if (player instanceof ServerPlayer serverPlayer) {
                    ImitforgeTrigger.TRIGGER.get().trigger(serverPlayer);
                }
            }

            refreshPreview();
            menu.broadcastChanges();
            return crafted;
        }

        boolean moved = false;
        if (index >= IMITFORGING_TARGET_SLOT && index <= SPECIAL_OUTPUT_SLOT) {
            moved = menu.movePageStack(slotStack, menu.getPlayerInvStart(), menu.getPlayerInvStart() + 36, true);
        } else {
            Slot targetSlot = menu.getSlot(IMITFORGING_TARGET_SLOT);
            if (targetSlot.mayPlace(slotStack) && !targetSlot.hasItem()) {
                moved = menu.movePageStack(slotStack,
                        IMITFORGING_TARGET_SLOT,
                        IMITFORGING_TARGET_SLOT + 1,
                        false
                );
            }
            if (!moved) {
                Slot appearanceSlot = menu.getSlot(IMITFORGING_APPEARANCE_SLOT);
                if (appearanceSlot.mayPlace(slotStack) && !appearanceSlot.hasItem()) {
                    moved = menu.movePageStack(slotStack,
                            IMITFORGING_APPEARANCE_SLOT,
                            IMITFORGING_APPEARANCE_SLOT + 1,
                            false
                    );
                }
            }
            if (!moved) {
                int playerInvStart = menu.getPlayerInvStart();
                moved = index < playerInvStart + 27
                        ? menu.movePageStack(slotStack, playerInvStart + 27, playerInvStart + 36, false)
                        : menu.movePageStack(slotStack, playerInvStart, playerInvStart + 27, false);
            }
        }

        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (slotStack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (slotStack.getCount() == originalStack.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, slotStack);
        return originalStack;
    }

    @Override
    protected ItemStack previewInputA() {
        return blockEntity.getItem(IMITFORGING_TARGET_SLOT);
    }

    @Override
    protected ItemStack previewInputB() {
        return blockEntity.getItem(IMITFORGING_APPEARANCE_SLOT);
    }

    @Override
    protected ItemStack computePreview() {
        return canImitforge() ? getImitforgingResult() : ItemStack.EMPTY;
    }
}
