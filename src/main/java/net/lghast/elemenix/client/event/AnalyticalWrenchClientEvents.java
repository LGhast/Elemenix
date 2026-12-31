package net.lghast.elemenix.client.event;

import net.lghast.elemenix.Elemenics;
import net.lghast.elemenix.common.util.Palette;
import net.lghast.elemenix.client.render.BlockOutlineRenderer;
import net.lghast.elemenix.config.ClientConfig;
import net.lghast.elemenix.common.content.block.ChannelBlock;
import net.lghast.elemenix.common.content.block.ElemenicComparatorBlock;
import net.lghast.elemenix.common.content.block.MemoryRegistrarBlock;
import net.lghast.elemenix.common.content.block.OutletBlock;
import net.lghast.elemenix.common.content.blockentity.AbstractPrinterBlockEntity;
import net.lghast.elemenix.common.content.blockentity.EjectorBlockEntity;
import net.lghast.elemenix.common.content.blockentity.ElemenicComparatorBlockEntity;
import net.lghast.elemenix.common.content.blockentity.InfuserBlockEntity;
import net.lghast.elemenix.common.content.blockentity.MemoryRegistrarBlockEntity;
import net.lghast.elemenix.common.content.blockentity.ReplicatorBlockEntity;
import net.lghast.elemenix.common.content.blockentity.OutletBlockEntity;
import net.lghast.elemenix.common.content.blockentity.ShuntBlockEntity;
import net.lghast.elemenix.common.content.blockentity.TransformerBlockEntity;
import net.lghast.elemenix.common.content.item.AnalyticalWrenchItem;
import net.lghast.elemenix.common.content.item.MemorizerItem;
import net.lghast.elemenix.common.content.item.ScannerItem;
import net.lghast.elemenix.common.content.item.ScanningStorageItem;
import net.lghast.elemenix.common.system.datacomponent.ElemenicStorage;
import net.lghast.elemenix.common.system.datacomponent.Style;
import net.lghast.elemenix.common.system.transformer.SoultractingPage;
import net.lghast.elemenix.common.system.transformer.TransformerSpecialPage;
import net.lghast.elemenix.register.content.ModItems;
import net.lghast.elemenix.register.system.ModTags;
import net.lghast.elemenix.core.Elemenix;
import net.lghast.elemenix.common.system.transfer.ElemenixHolder;
import net.lghast.elemenix.common.util.ModUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@SuppressWarnings("unused")
@EventBusSubscriber(modid = Elemenics.MOD_ID, value = Dist.CLIENT)
public class AnalyticalWrenchClientEvents {
    private static final Object HOVER_SLOT = new Object();
    private static final int TITLE_COLOR = Palette.ANALYSIS;
    private static final String[] LETTERS = {"O", "T", "F", "M", "E", "A"};
    private static final String[] RULE_SYMBOLS = {">", "<", "=", "≥", "≤"};
    private static final long[] UNIT_MULTIPLIERS = {1L, 10_000L, 100_000_000L, 1_000_000_000_000L};

    private static int getDefaultColor() {
        return 0xFF000000 | ClientConfig.ANALYTICAL_WRENCH_OUTLINE_COLOR.get();
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        BlockOutlineRenderer.INSTANCE.tick();
        updateHoverOverlay();
    }

    private static boolean isWrenchActive(ItemStack main, ItemStack off) {
        if (main.getItem() instanceof AnalyticalWrenchItem) return true;
        return off.getItem() instanceof AnalyticalWrenchItem
                && !(main.getItem() instanceof ScannerItem)
                && !(main.getItem() instanceof ScanningStorageItem);
    }

    private static void updateHoverOverlay() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        ItemStack main = mc.player.getMainHandItem();
        ItemStack off = mc.player.getOffhandItem();
        if (!isWrenchActive(main, off)) return;

        HitResult hit = mc.hitResult;
        if (!(hit instanceof BlockHitResult blockHit) || blockHit.getType() != HitResult.Type.BLOCK) return;

        Level level = mc.level;
        BlockPos pos = blockHit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        BlockEntity be = level.getBlockEntity(pos);

        if (!isWrenchTarget(state)) return;

        for (BlockPos p : collectGroup(be, level, pos, state)) {
            BlockState s = level.getBlockState(p);
            int color = getBoxColor(level.getBlockEntity(p));
            Block block = s.getBlock();
            if (block instanceof ChannelBlock || block instanceof OutletBlock) {
                BlockOutlineRenderer.INSTANCE.submitShape(p, s.getShape(level, p).move(p.getX(), p.getY(), p.getZ()), color);
            } else {
                BlockOutlineRenderer.INSTANCE.submitBox(p, s.getShape(level, p).bounds().move(p.getX(), p.getY(), p.getZ()), color);
            }
        }

        List<Component> lines = buildLines(be, state);
        if (!lines.isEmpty()) {
            float height = (float) state.getShape(level, pos).bounds().maxY + 0.15f;
            BlockOutlineRenderer.INSTANCE.submitText(HOVER_SLOT, pos, height, lines);
        }
    }

    private static boolean isWrenchTarget(BlockState state) {
        Block block = state.getBlock();
        return state.is(ModTags.ELEMENIX_OUTPUT_BLOCKS)
                || state.is(ModTags.ELEMENIX_INPUT_BLOCKS)
                || state.is(ModTags.ELEMENIC_OUTLET_BLOCKS)
                || block instanceof ChannelBlock
                || block instanceof ElemenicComparatorBlock
                || block instanceof MemoryRegistrarBlock
                || block instanceof RedStoneWireBlock;
    }

    private static int getBoxColor(BlockEntity be) {
        if (be instanceof EjectorBlockEntity ejector && ejector.getFilterIndex() != EjectorBlockEntity.FILTER_ALL) {
            return Elemenix.values()[ejector.getFilterIndex()].getColor();
        }
        if (be instanceof ShuntBlockEntity shunt && shunt.getFilterIndex() != ShuntBlockEntity.FILTER_UNSPECIFIED) {
            return Elemenix.values()[shunt.getFilterIndex()].getColor();
        }
        return getDefaultColor();
    }

    private static List<BlockPos> collectGroup(BlockEntity be, Level level, BlockPos pos, BlockState state) {
        if (be instanceof ShuntBlockEntity shunt) {
            List<BlockPos> members = shunt.getGroupMembers();
            if (!members.isEmpty()) return members;
        }
        if (be instanceof ElemenicComparatorBlockEntity) {
            return collectComparatorChain(level, pos, state);
        }
        if (state.getBlock() instanceof ChannelBlock || state.getBlock() instanceof OutletBlock) {
            return collectChannelChain(level, pos, state);
        }
        return List.of(pos);
    }

    private static List<BlockPos> collectChannelChain(Level level, BlockPos pos, BlockState state) {
        List<BlockPos> chain = new ArrayList<>();
        chain.add(pos);

        boolean isOutlet = state.getBlock() instanceof OutletBlock;
        Direction downFacing = state.getBlock() instanceof ChannelBlock
                ? state.getValue(ChannelBlock.FACING)
                : state.getValue(OutletBlock.FACING);

        BlockPos target = null;
        BlockPos next = pos.relative(downFacing);
        for (int i = 0; i < 64; i++) {
            BlockState s = level.getBlockState(next);
            if (!(s.getBlock() instanceof ChannelBlock)) {
                if (level.getBlockEntity(next) instanceof ElemenixHolder) {
                    target = next;
                }
                break;
            }
            if (s.getValue(ChannelBlock.INPUT) != downFacing.getOpposite()) break;
            chain.add(next);
            downFacing = s.getValue(ChannelBlock.FACING);
            next = next.relative(downFacing);
        }
        if (target != null && !chain.contains(target)) {
            chain.add(target);
        }

        if (!isOutlet) {
            Direction upFacing = state.getValue(ChannelBlock.INPUT);
            BlockPos prev = pos.relative(upFacing);
            BlockPos outletPos = null;
            for (int i = 0; i < 64; i++) {
                BlockState s = level.getBlockState(prev);
                if (!(s.getBlock() instanceof ChannelBlock)) {
                    if (s.getBlock() instanceof OutletBlock
                            && s.getValue(OutletBlock.FACING) == upFacing.getOpposite()) {
                        outletPos = prev;
                    }
                    break;
                }
                if (s.getValue(ChannelBlock.FACING) != upFacing.getOpposite()) break;
                chain.add(prev);
                upFacing = s.getValue(ChannelBlock.INPUT);
                prev = prev.relative(upFacing);
            }
            if (outletPos != null && !chain.contains(outletPos)) {
                chain.add(outletPos);
            }
        }

        return chain;
    }

    private static List<BlockPos> collectComparatorChain(Level level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(ElemenicComparatorBlock.FACING);
        List<BlockPos> chain = new ArrayList<>();
        chain.add(pos);

        BlockPos cursor = pos.relative(facing.getOpposite());
        for (int i = 0; i < 16; i++) {
            BlockState s = level.getBlockState(cursor);
            if (s.getBlock() instanceof ElemenicComparatorBlock && s.getValue(ElemenicComparatorBlock.FACING) == facing) {
                chain.add(cursor);
                cursor = cursor.relative(facing.getOpposite());
            } else {
                break;
            }
        }

        cursor = pos.relative(facing);
        for (int i = 0; i < 16; i++) {
            BlockState s = level.getBlockState(cursor);
            if (s.getBlock() instanceof ElemenicComparatorBlock && s.getValue(ElemenicComparatorBlock.FACING) == facing) {
                chain.add(cursor);
                cursor = cursor.relative(facing);
            } else {
                break;
            }
        }

        return chain;
    }

    private static List<Component> buildLines(BlockEntity be, BlockState state) {
        List<Component> lines = new ArrayList<>();

        if (state.getBlock() instanceof RedStoneWireBlock) {
            int power = state.getValue(BlockStateProperties.POWER);
            lines.add(Component.translatable("status.elemenix.signal_strength", power).withColor(TITLE_COLOR));
        }

        if (be instanceof OutletBlockEntity outlet) {
            lines.add(buildOutputLine(true, outlet.getAllowedOutputs()));
            lines.add(buildOutputLine(false, outlet.getCurrentOutputs()));
        }

        if (be instanceof AbstractPrinterBlockEntity printer) {
            String modeName = AbstractPrinterBlockEntity.getModeName(printer.getMode());
            lines.add(Component.translatable("status.elemenix.mode",
                    Component.literal(modeName).withColor(Palette.WHITE)).withColor(TITLE_COLOR));

            ItemStack printingStack = printer.getPrintingItemStack();
            if (!printingStack.isEmpty()) {
                String itemName = printingStack.getHoverName().getString();
                lines.add(Component.translatable("status.elemenix.printing",
                        Component.literal(itemName).withColor(Palette.WHITE)).withColor(TITLE_COLOR));
            }
        }

        if (be instanceof ReplicatorBlockEntity replicator) {
            ItemStack master = replicator.getMasterStack();
            if (!master.isEmpty()) {
                String masterName = master.getHoverName().getString();
                lines.add(Component.translatable("status.elemenix.replicator_master",
                        Component.literal(masterName).withColor(Palette.WHITE)).withColor(TITLE_COLOR));
            }

            ItemStack replicating = replicator.getReplicatingItemStack();
            if (!replicating.isEmpty()) {
                String name = getReplicatingName(replicating);
                lines.add(Component.translatable("status.elemenix.replicating",
                        Component.literal(name).withColor(Palette.WHITE)).withColor(TITLE_COLOR));
            }

            long energix = replicator.getStored(Elemenix.ENERGIX);
            lines.add(Component.translatable("status.elemenix.energix",
                    Component.literal(ModUtils.formatNumber(energix)).withColor(Elemenix.ENERGIX.getColor())).withColor(TITLE_COLOR));
        }

        if (be instanceof TransformerBlockEntity transformer) {
            String currentPage = getTransformerCurrentPage(transformer);
            lines.add(Component.translatable("status.elemenix.current_page",
                    Component.literal(currentPage).withColor(Palette.WHITE)).withColor(TITLE_COLOR));

            String workContent = getTransformerWorkContent(transformer);
            lines.add(Component.translatable("status.elemenix.work_content",
                    Component.literal(workContent).withColor(Palette.WHITE)).withColor(TITLE_COLOR));

            if (transformer.getSoul() > 0) {
                lines.add(Component.translatable("status.elemenix.soul",
                        Component.literal(ModUtils.formatNumber(transformer.getSoul())).withColor(Palette.SOUL))
                        .withColor(TITLE_COLOR));
            }
        }

        if (be instanceof InfuserBlockEntity infuser) {
            ItemStack target = infuser.getInfusionTarget();
            Component targetName = target.isEmpty()
                    ? Component.translatable("status.elemenix.infusion_target.missing").withColor(Palette.FAILURE)
                    : Component.literal(target.getHoverName().getString()).withColor(Palette.WHITE);
            lines.add(Component.translatable("status.elemenix.infusion_target", targetName).withColor(TITLE_COLOR));
        }

        if (be instanceof ElemenixHolder holder && !(be instanceof ReplicatorBlockEntity)) {
            long[] storage = new long[6];
            for (Elemenix type : Elemenix.values()) {
                storage[type.getIndex()] = holder.getStored(type);
            }
            ElemenicStorage es = new ElemenicStorage(storage);
            lines.add(Component.translatable("status.elemenix.storage").withColor(TITLE_COLOR));
            lines.add(es.toComponentFormer());
            lines.add(es.toComponentLatter());
        }

        if (be instanceof ElemenicComparatorBlockEntity comparator) {
            Component criterionContent = Component.literal(buildCriterion(comparator)).withColor(Palette.WHITE);
            lines.add(Component.translatable("status.elemenix.criterion", criterionContent).withColor(TITLE_COLOR));
            boolean passing = comparator.isOwnCriterionPassing();
            Component judgmentContent = Component.translatable(passing
                    ? "status.elemenix.judgment.true"
                    : "status.elemenix.judgment.false")
                    .withColor(passing ? Palette.SUCCESS : Palette.FAILURE);
            lines.add(Component.translatable("status.elemenix.judgment", judgmentContent).withColor(TITLE_COLOR));
        }

        if (be instanceof MemoryRegistrarBlockEntity registrar && registrar.hasMemorizer()) {
            UUID owner = registrar.getOwner();
            if (owner != null) {
                lines.add(Component.translatable("status.elemenix.registrar_owner",
                        Component.literal(resolveOwnerName(owner)).withColor(Palette.WHITE)).withColor(TITLE_COLOR));
            }
            ItemStack current = registrar.getCurrentRegisteringStack();
            if (!current.isEmpty()) {
                lines.add(Component.translatable("status.elemenix.registrar_item",
                        Component.literal(current.getHoverName().getString()).withColor(Palette.WHITE)).withColor(TITLE_COLOR));
            }
        }

        return lines;
    }

    private static String getReplicatingName(ItemStack replicating) {
        String typeName;
        if (replicating.is(ModItems.ELEMENIC_MEMORIZER)) {
            typeName = Component.translatable("item.elemenix.elemenic_memorizer").getString();
        } else if (replicating.is(ModItems.WITCHCRAFT_MEMORIZER)) {
            typeName = Component.translatable("item.elemenix.witchcraft_memorizer").getString();
        } else {
            return "";
        }
        Style style = MemorizerItem.getOrCreateStyle(replicating);
        if (style.style() != 0) {
            return Component.translatable("status.elemenix.styled_name",
                    typeName, Component.translatable(style.getStyleKey()).getString()).getString();
        }
        return typeName;
    }

    private static String resolveOwnerName(UUID owner) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getConnection() != null) {
            PlayerInfo info = mc.getConnection().getPlayerInfo(owner);
            if (info != null) {
                return info.getProfile().getName();
            }
        }
        return owner.toString();
    }

    private static String getTransformerCurrentPage(TransformerBlockEntity transformer) {
        if (transformer.getMode() != TransformerBlockEntity.MODE_SPECIAL) {
            return Component.translatable("mode.elemenix.transformer.transform").getString();
        }
        TransformerSpecialPage page = transformer.getSpecialPage();
        if (page != null) {
            return page.getDisplayName().getString();
        }
        return Component.translatable("mode.elemenix.transformer.mineralize").getString();
    }

    private static String getTransformerWorkContent(TransformerBlockEntity transformer) {
        List<String> works = new ArrayList<>();
        works.add(Component.translatable("status.elemenix.work.deconstruct").getString());
        if (transformer.isTransformEnabled()) {
            works.add(Component.translatable("status.elemenix.work.transform").getString());
        }
        if (transformer.isEnrichEnabled()) {
            works.add(Component.translatable("status.elemenix.work.enrich").getString());
        }
        if (transformer.getSpecialPage() instanceof SoultractingPage) {
            works.add(Component.translatable("status.elemenix.work.soultract").getString());
            if (transformer.isSoulAssemblyEnabled()) {
                works.add(Component.translatable("status.elemenix.work.soul_assembly").getString());
            }
        } else if (transformer.getMode() == TransformerBlockEntity.MODE_SPECIAL) {
            TransformerSpecialPage page = transformer.getSpecialPage();
            if (page != null && page.getWorkName() != null) {
                works.add(page.getWorkName().getString());
            }
        }
        return String.join("/", works);
    }

    private static Component buildOutputLine(boolean allowed, boolean[] flags) {
        MutableComponent line = Component.translatable(allowed
                ? "status.elemenix.output.allowed"
                : "status.elemenix.output.current").withColor(TITLE_COLOR);
        for (int i = 0; i < 6; i++) {
            int color = flags[i] ? Elemenix.values()[i].getColor() : getDefaultColor();
            line.append(Component.literal(LETTERS[i] + " ").withColor(color));
        }
        return line;
    }

    private static String buildCriterion(ElemenicComparatorBlockEntity comparator) {
        BlockState state = comparator.getBlockState();
        int target = state.getValue(ElemenicComparatorBlock.TARGET);
        int rule = state.getValue(ElemenicComparatorBlock.RULE);
        int threshold = comparator.getThreshold();
        int unit = comparator.getUnit();

        String targetPart;
        if (target == ElemenicComparatorBlockEntity.TARGET_SUM) {
            targetPart = Component.translatable("status.elemenix.elemenix_sum").getString();
        } else if (target == ElemenicComparatorBlockEntity.TARGET_ANY) {
            targetPart = Component.translatable("status.elemenix.elemenix_any").getString();
        } else {
            targetPart = Elemenix.values()[target].getName();
        }

        long value = (long) threshold * UNIT_MULTIPLIERS[unit];
        String valuePart = Screen.hasAltDown() ? String.valueOf(value) : ModUtils.formatNumber(value);

        return targetPart + " " + RULE_SYMBOLS[rule] + " " + valuePart;
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
        BlockOutlineRenderer.INSTANCE.render(
                event.getPoseStack(),
                bufferSource,
                event.getCamera());
        bufferSource.endBatch();
    }
}
