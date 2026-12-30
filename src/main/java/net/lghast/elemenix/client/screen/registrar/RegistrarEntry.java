package net.lghast.elemenix.client.screen.registrar;

import net.minecraft.world.item.ItemStack;

public record RegistrarEntry(ItemStack stack, boolean registered, String sortNamespace, String sortPath, String sortTiebreak) {
}
