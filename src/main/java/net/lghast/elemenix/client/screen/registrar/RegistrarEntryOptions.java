package net.lghast.elemenix.client.screen.registrar;

public record RegistrarEntryOptions(boolean developerMode, int developerFilter, boolean showUnregistered,
                                    boolean showPotions, boolean sortByMod, boolean putUnregisteredLast) {
}
