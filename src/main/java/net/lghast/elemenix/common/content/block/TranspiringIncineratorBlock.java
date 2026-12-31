package net.lghast.elemenix.common.content.block;

import com.mojang.serialization.MapCodec;
import net.lghast.elemenix.common.content.blockentity.TransformerBlockEntity;
import net.lghast.elemenix.common.system.transformer.SoultractingPage;
import net.lghast.elemenix.common.system.transformer.TransformerSpecialPage;
import net.lghast.elemenix.config.CommonConfig;
import net.lghast.elemenix.register.content.ModItems;
import net.lghast.elemenix.core.Elemenix;
import net.lghast.elemenix.core.resolver.BaseResolver;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class TranspiringIncineratorBlock extends AbstractTransformerBlock {
    public static final MapCodec<TranspiringIncineratorBlock> CODEC = simpleCodec(TranspiringIncineratorBlock::new);
    private static final SoultractingPage SOULTRACTING_PAGE = new SoultractingPage();

    public TranspiringIncineratorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Elemenix getInputElemenixA() {
        return Elemenix.ORGANIX;
    }

    @Override
    public Elemenix getInputElemenixB() {
        return Elemenix.ENERGIX;
    }

    @Override
    public Elemenix getOutputElemenix() {
        return Elemenix.FLUMIX;
    }

    @Override
    public Item getOutputItem() {
        return ModItems.FLUMIX_ESSENCE.asItem();
    }

    @Override
    public int getConsumptionA() {
        return CommonConfig.TI_CONSUMPTION.get();
    }

    @Override
    public int getConsumptionB() {
        return CommonConfig.TI_CONSUMPTION.get();
    }

    @Override
    public int getProduction() {
        return CommonConfig.TI_PRODUCTION.get();
    }

    @Override
    public int getRcRequirement() {
        return BaseResolver.ESSENCE_VALUE;
    }

    @Override
    public int getDcInterval() {
        return CommonConfig.TI_DC_INTERVAL.get();
    }

    @Override
    public int getRcInterval() {
        return CommonConfig.TI_RC_INTERVAL.get();
    }

    @Override
    public ResourceLocation getGuiTexture() {
        return ResourceLocation.fromNamespaceAndPath("elemenix", "textures/gui/transpiring_incinerator.png");
    }

    @Override
    public Component getGuiTitle() {
        return Component.translatable("container.elemenix.transpiring_incinerator");
    }

    @Override
    protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TransformerBlockEntity(pos, state);
    }

    @Override
    public TransformerSpecialPage getSpecialPage() {
        return SOULTRACTING_PAGE;
    }
}
