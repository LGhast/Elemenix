package net.lghast.elemenix.client.screen.registrar;

import net.lghast.elemenix.client.misc.ClientRepresentatives;
import net.lghast.elemenix.client.misc.CuriosSlotIcons;
import net.lghast.elemenix.register.system.ModTags;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public final class RegistrarTagSupport {
    private static Map<ResourceLocation, Item> itemTagRepresentatives;
    private static Map<ResourceLocation, ItemStack> entityTagRepresentatives;

    private RegistrarTagSupport() {
    }

    public static List<RegistrarTagInfo> buildSortedTags(ItemStack stack) {
        List<RegistrarTagInfo> tags = new ArrayList<>();
        stack.getTags()
                .map(TagKey::location)
                .map(tag -> new RegistrarTagInfo(tag, false))
                .forEach(tags::add);
        if (stack.getItem() instanceof SpawnEggItem spawnEggItem) {
            EntityType<?> entityType = spawnEggItem.getType(stack);
            entityType.getTags()
                    .map(TagKey::location)
                    .map(tag -> new RegistrarTagInfo(tag, true))
                    .forEach(tags::add);
        }
        tags.sort(Comparator.comparing((RegistrarTagInfo t) -> t.entity() ? 0 : 1)
                .thenComparing(t -> RegistrarTextSupport.namespaceKey(t.tag().getNamespace()))
                .thenComparing(t -> t.tag().getPath()));
        return tags;
    }

    public static String computeTagName(RegistrarTagInfo info) {
        String prefix = info.entity() ? "tag.entity_type." : "tag.item.";
        String namespace = info.tag().getNamespace();
        String path = info.tag().getPath();
        String key = prefix + namespace + "." + path;
        if (I18n.exists(key)) {
            return I18n.get(key);
        }
        if (path.contains("/")) {
            key = prefix + namespace + "." + path.replace('/', '.');
            if (I18n.exists(key)) {
                return I18n.get(key);
            }
        }
        if (!info.entity() && CuriosApi.MODID.equals(namespace)) {
            String identifierKey = "curios.identifier." + path;
            if (I18n.exists(identifierKey)) {
                return I18n.get(identifierKey);
            }
        }
        return info.tag().toString();
    }

    public static RegistrarTagIcon computeTagIcon(RegistrarTagInfo info) {
        if (info.entity()) {
            ItemStack icon = getEntityTagRepresentatives().get(info.tag());
            return icon != null ? RegistrarTagIcon.ofItem(icon) : RegistrarTagIcon.MISSING;
        }
        if (info.tag().equals(ModTags.UNDECONSTRUCTABLE.location())
                || info.tag().equals(ModTags.UNRECONSTRUCTABLE.location())
                || info.tag().equals(ModTags.UNMEMORIZABLE.location())) {
            return RegistrarTagIcon.ofBannedIcon();
        }
        Item item = getItemTagRepresentatives().get(info.tag());
        if (item != null) {
            return RegistrarTagIcon.ofItem(new ItemStack(item));
        }
        if (info.tag().equals(ModTags.SHRUNK_IN_UI.location())) {
            return RegistrarTagIcon.ofShrunkIcon();
        }
        ResourceLocation slotIcon = CuriosSlotIcons.findIcon(info.tag());
        return slotIcon != null ? RegistrarTagIcon.ofSprite(slotIcon) : RegistrarTagIcon.MISSING;
    }

    private static Map<ResourceLocation, Item> getItemTagRepresentatives() {
        if (itemTagRepresentatives == null) {
            itemTagRepresentatives = ClientRepresentatives.loadItemRepresentatives();
        }
        return itemTagRepresentatives;
    }

    private static Map<ResourceLocation, ItemStack> getEntityTagRepresentatives() {
        if (entityTagRepresentatives == null) {
            entityTagRepresentatives = ClientRepresentatives.loadEntityRepresentatives();
        }
        return entityTagRepresentatives;
    }
}
