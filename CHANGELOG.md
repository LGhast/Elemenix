# Changelog

## 1.20.0 *

- Added the Soul Wisp, used to brew the Potion of Phasma and craft the Soul Reshaper.
- The Transpiring Incinerator now has a Soultracting mode: it extracts Soul from certain items, and accumulated Soul can be assembled into Soul Wisps. Soultracting recipes can be viewed in JEI.
- Added the Soul Reshaper; its functionality is not implemented yet.
- Added the Semiphasm effect: affected entities fall slowly, are immune to suffocation, and can pass directly through blocks such as doors and fences, while appearing as translucent spectral figures. These behaviors can be adjusted in the config.
- Added the Potion of Phasma, brewed from an Awkward Potion and a Soul Wisp. Drinking it grants the Semiphasm effect.
- Adjusted the default Elemenix constituents of Soul Sand and Soul Soil.
- The memory lists of the Elemenic Analyzer and the Printers, as well as the Elemenic Analysis Terminal, now clearly indicate when an item is unreconstructable.
- The Memory Registrar's item tag list now shows dedicated icons for undeconstructable, unreconstructable, and unmemorizable tags.

## 1.19.2

- Binding a Remote Elemenic Storage now plays a sound effect as feedback.
- Updated descriptions for many items to make them clearer, more accurate, and more complete, and added some lore text.
- In the Memory Registrar's tag list, the ID shown in the hover tooltip for an overlong tag name is now light gray, making it easier to distinguish from the name.
- Fixed some text in the Memory Registrar missing the space after the colon in certain languages.
- Fixed the 'Just a CD Burner' advancement showing a translation key instead of its title, and adjusted the placement of 'The Enrichment of Nations' in the advancement tree.
- Improved code structure and maintainability.

## 1.19.1

- Updated compatibility with Goety, GoetyDelight and Untitled Duck Mod: more items and recipes are now supported, and some Goety staffs use smaller icons in the mod's interfaces.
- Fixed pinyin search in the Elemenic Analysis Terminal and Memory Registrar with newer versions of Just Enough Characters.
- Fixed a few incorrect item analysis results.

## 1.19.0 *

- Added the Predecessor's Bequest, which can be right-clicked to unpack into one Elemenic Analyzer and two Elemenic Memorizers. A bequest crafted by the player keeps all the properties of the analyzer and memorizers used.
- Added a 'Give Starting Items' config option, off by default; when enabled, new players receive a Predecessor's Bequest as a starting item, making it easier to experience the mod's content quickly.
- Armor trims now add to an armor's Elemenix constituents, counting both the smithing template and the trim material.
- Adjusted part of the logic that calculates item constituents, so Elemenix added by enchantments now also decreases with the item's durability.
- The Elemenic Analysis Terminal now shows a barrier icon for invalid items in a memorizer's list, with the item's ID in the tooltip; the memory lists of the Elemenic Analyzer and the Memory Burner now also show the ID when hovering an invalid entry.
- Changed the Elemenic Analysis Terminal's item rarity to Rare.
- Renamed the `elemenix:analyzer_unrecordable` item tag to `elemenix:unmemorizable` to better match the mod's terminology.

## 1.18.9

- Hovering a potion in the memory lists of the Elemenic Analyzer, the Memory Burner and similar screens now shows its effects, making potions easier to tell apart.
- Some items now show a smaller icon in most of the mod's interfaces, so their originally larger artwork fits the UI better. Change which items are shrunk with the `elemenix:shrunk_in_ui` item tag, and adjust the scale in the config.
- On the Memory Registrar page, Curios slot tags in the item tag list now show the slot's own icon and name unless a representative item is set. More item tags now also show a suitable icon in the Memory Registrar, including Twilight Forest and Cataclysm tags.
- Adjusted the base Elemenix constituents of some Twilight Forest items.
- Fixed tags in the `c` namespace, such as slimeballs, showing a missing item's icon.
- Improved code readability and maintainability.

## 1.18.8

- Added compatibility with The Graveyard: its items now have Elemenix constituents, and its ossuary carving recipes are supported. Also adjusted the Elemenix constituents of vanilla Coal and Charcoal.
- Added config options for the maximum Elemenic Channel length and the transfer interval of the Elemenic Outlet. The Channel length counts only Channels and does not include the Outlet or the target block.
- Added config options for a developer name list and for allowing the Memory Registrar's developer mode.
- Hoppers and item transport blocks from other mods can now insert an Elemenic Storage into the Elemenic Infuser from any side except the bottom.
- Added a compatibility interface so other mods can read and write Elemenix in blocks that store it.
- Improved compatibility with item transport systems from other mods when inserting items into Elemenic device blocks.
- Fixed Imitforging not consuming Energix when only a single item was placed in the target slot, allowing unlimited free Imitforging.
- Fixed the Elemenic Comparator's threshold overflowing when using the trillion unit, which could reverse its comparisons.
- Fixed the Elemenic Deconstructor not accepting items from other mods' item transport blocks.
- Fixed the Elemenic Analysis Terminal being able to record items into a Memorizer when non-creative recording was disabled in the config.
- Fixed the six Essence-to-Essenplex recipes not appearing in the recipe book until an Essenplex had already been crafted.
- Fixed an issue where invalid entries sent to the Substance or Witchcraft Printer could make its saved disabled-item list grow without limit.
- Improved performance by reducing unnecessary work in idle Printers, bound groups of Elemenic Shunts, and disconnected Outlets, and by making the Memory Registrar's search and several GUIs faster.
- Improved code structure and internal data handling.

## 1.18.7

- Added a unified search syntax to the Elemenic Analysis Terminal and Memory Registrar. Use `@namespace` / `@@namespace` for fuzzy and exact namespace filters, `#tag` / `##tag` for fuzzy and exact tag filters, and `O>20`-style constituent filters. Separate rules with semicolons, keep the item name last, and use pinyin in the name search if desired.
- The Memory Registrar now remembers the search text between openings and shows a "no matching items" message when the current filters return nothing.
- When pointing the Analytical Wrench at a Channel or Outlet, it now outlines the complete valid transfer path, including the upstream Outlet and the target input block.
- When pointing the Analytical Wrench at an Elemenic Infuser, it now shows the infusion target.
- Added namespace-wide rules to the config's unanalysable-items list: prefixing a namespace with `%` marks every item in that namespace as unanalysable; exact item IDs and `#tags` remain supported.
- Added constituent support for newly added Eternal Starlight items.
- Fixed stale tag and recipe-derived values and Outlet paths not refreshing after reloads, datapack changes, or world changes.
- Fixed the Memory Registrar not refreshing the contents of a Memorizer Box before registering it.
- Fixed an occasional Germinal Accelerator crash while germinating.
- Fixed client synchronization issues that could leave custom Elemenix values, machine GUI values, or the Elemenic Comparator's threshold and unit out of date.
- Fixed edge cases where recipes with unanalysable ingredients could produce incomplete Elemenix constituents.
- Reduced unnecessary machine updates when no player is nearby.
- Further completed the language files.

## 1.18.6

- Fixed an issue where shift-clicking items in the Substance Printer or Witchcraft Printer could duplicate them.
- Fixed an issue where the Elemenic Analyzer could reconstruct items that had not been recorded on a Memorizer.
- Fixed an issue where breaking one Elemenic Shunt in a bound group could delete all Elemenix stored by the group.
- Fixed an issue where items in the Elemenic Deconstructor's input slots were lost when the block was broken.
- Fixed an issue where swapping Memorizers in the Memory Registrar could skip some items during registration.
- Fixed an issue where the remote storage preview in the Elemenic Analyzer did not update immediately after transferring Elemenix.
- Fixed an issue where an Elemenic Transformer could reset its mode or toggle state after leaving the area and coming back.
- Fixed an issue where pipes or hoppers could overfill some machine slots with items that have a lower stack limit.
- Fixed several multiplayer issues related to the Elemenic Scanner, Remote Elemenic Storage, and machine menus.
- Improved the performance of the Germinal Accelerator in Germinating Mode, several GUIs, and item tooltips.
- Improved code structure and internal data handling.

## 1.18.5

- Fixed datapack customizations for elemenic constituents, technical recipes, and related content not taking effect correctly.
- Fixed the Deconstruction Discount and Reconstruction Premium configs not syncing to the client in multiplayer, causing incorrect text.
- Fixed Elemenix being lost during transfer when the receiving block reached its storage capacity; the same issue with Remote Elemenic Storage in the Elemenic Analyzer and Elemenic Analysis Terminal has also been fixed.
- Fixed the Elemenic Outlet tooltip showing incorrect information for high-capacity input destinations.
- Fixed the Memory Burner being able to modify read-only memorizers.
- Fixed `/elemenix` command autocomplete missing some item, fluid, or potion IDs.
- Improved the performance of some blocks and pages, and optimized reflection caching during recipe processing.

## 1.18.4

- Quick-equipping the four instruments by sneaking and right-clicking now plays an equip sound.
- Moving a Memorizer into the box with one click now plays a sound.
- Fixed Memorizers briefly disappearing while being registered one by one inside the box.
- The Scanning Storage container outline color now updates in real time with its contents.

## 1.18.3

- Sneaking and right-clicking with the Elemenic Analyzer, Elemenic Analysis Terminal, Memorizer Box, or Memory Burner now equips it directly into its Curios slot.
- Added Style Lock to the Memorizer Box.
- Right-clicking the box icon in the instrument selection screen now moves all Memorizers into it at once.
- Adjusted Memory Registrar page text colors and display.
- Fixed the Scanning Storage outline color not updating immediately after deconstruction.

## 1.18.2

- Added Curios slots for the Memory Burner and the Elemenic Analysis Terminal.
- Added an instrument selection screen (default X) for opening the Analyzer, Memorizer Box, Elemenic Analysis Terminal, and Memory Burner from Curios slots; the same key also switches between them.
- A Memorizer Box can now be placed on the Memory Registrar to register every Memorizer inside it; its tooltip shows the number of stored Memorizers.
- Fixed and improved several other issues.

## 1.18.1

- Improved the display of several Memory Registrar pages.
- Unified mod color display.
- Improved constituent calculation so Firework Stars and Firework Rockets use their actual crafting materials.
- Removed obsolete config options and improved config descriptions.

## 1.18.0 *

- Added the Memory Registrar and its registration system, which collects memories from Elemenic Memorizers, Witchcraft Memorizers, the Analyzer, and the Elemenic Analysis Terminal, and provides an item codex.
- Added the Memorizer Replicator for automated bulk Memorizer copying.
- The Witchcraft Memorizer can now be styled like the Elemenic Memorizer, with a corresponding advancement.
- Reworked most GUIs with improved text, icons, layout, and automatic text scaling.
- The six Essences and the Witchcraft Trove can now be used as armor trim materials.
- Bundles, Shulker Boxes, and Memorizer Boxes now include the Elemenix of their stored items in their constituents.
- Added Re:Avaritia compatibility: six Essence Singularities, recipe support, Matter Cluster and Singularity constituents, and disabled halo and cosmic effects on Registrar pages.
- Fixed Curios and JEI being bundled incorrectly; they are now a required dependency and an optional compatibility mod respectively.
- Fixed and improved several other issues.
- Refactored core code for readability and maintainability.

## 1.17.0 *

- Added the Substance Printer and Witchcraft Printer, which automatically reconstruct items and potions from received Elemenix; the Printer Nozzle is their crafting material.
- The Analytical Wrench now shows redstone signal strength and the current Transformer mode.
- Holding a Remote Elemenic Storage now outlines the targeted Elemenic Infuser.
- Added automatic text scaling to some GUI text.
- Updated the Piston Pump texture and removed excess white fill from the Elemenic Infuser, Elemenic Ejector, and Elemenic Shunt GUIs.
- Fixed and improved several other issues.
- Reworked translation keys, which may require updates to resource packs that change text.

## 1.16.1

- The Flow Straightener and Throttle Valve now stack to 64.
- Added compatibility for Delight o' Flight's cotton candy recipe and Cobblemon's cooking pot recipe.
- Fixed incorrect model files for the Elemenic Storage and Remote Elemenic Storage.

## 1.16.0 *

- Added the Elemenic Shunt: six Shunts with different selected types, placed adjacent, facing the same direction, and on the same plane, bind into a group that shares stored Elemenix; each Shunt outputs only its own type.
- Added the Analytical Wrench, which inherits all Wrench functions and shows stored Elemenix, Comparator rules and chains, Shunt bindings, Outlet output, and Channel connections.
- The Elemenic Scanner now shows the constituents of the block it points at.
- The Scanning Storage now indicates whether the targeted block can be scanned and deconstructed.
- Fixed and improved several other issues.

## 1.15.4 *

- Added the Elemenic Pressurized Outlet, an upgraded Elemenic Outlet with twice the maximum transfer per operation.
- Added the Piston Pump, used to craft the Pressurized Outlet and in new Elemenic Ejector recipes.
- Reworked the Elemenic Ejector: it now acts as a type-filtering relay, an Outlet drawing from its front receives only the selected type, and front output is doubled for a single type and stacks with the Pressurized Outlet bonus.
- Removed the original functions of the Throttle Valve and Flow Straightener; they remain crafting materials.
- Added automatic text scaling to long Comparator rule text.
- Fixed the Elemenic Comparator's threshold and unit not updating immediately after rejoining.

## 1.15.3

- Increased the maximum Elemenix values items can have (from int to long storage), supporting larger values from modded items.
- Improved AnvilCraft compatibility through updated compatibility JSON.

## 1.15.2

- Potions can now be defined directly in `mod_constituents` JSON or used in technical recipes with the `@` prefix for potion IDs.
- Added compatibility for Goety Delight, and improved compatibility for Trail & Tales Delight and YUNG's Cave Biomes.

## 1.15.1 *

- Added the Elemenic Comparator, which outputs redstone based on customizable rules for stored Elemenix; chaining Comparators facing the same direction performs an AND operation.
- Added the Wrench for adjusting Channel direction, checking Outlet connections, and copying and pasting Comparator rules.
- Improved Channel auto-connection and cornering.
- Holding Alt now shows full, unshortened stored Elemenix for Elemenic Storage, Analyzer, and Elemenic Tank item tooltips, and for the Elemenic Tank GUI.
- Fixed and improved several other issues.

## 1.15.0 *

- Added the Elemenic Channel and Elemenic Outlet for directional Elemenix transfer between storage blocks.
- Added the Elemenic Tank, a storage block and crafting base for other automation blocks.
- Added the Elemenic Deconstructor, replacing the Elemenic Infuser and Elemenic Enricher deconstruction function.
- Major automation update: the Elemenic Infuser and Elemenic Enricher no longer deconstruct items and lock when receiving a redstone signal.
- Updated automation recipes, advancements, stats, and configs.
- Added Jade compatibility for stored Elemenix and Outlet valve openness.

## 1.14.2 *

- Added elemenic constituents for potion-like items (potions, splash and lingering potions, and tipped arrows), calculated from brewing recipes and applied to items in the `elemenix:potionlike` tag through their potion data component.
- Added the Witchcraft Memorizer for recording potion-like items; it works with the Analyzer, Memory Burner, Elemenic Analysis Terminal, and Memorizer Box.
- Added the Witchcraft Trove, obtained from Witches and used to craft the Witchcraft Memorizer, with related advancements.
- Added constituent compatibility for recently updated items from Twilight's Flavors & Delight and Vanilla Backport.

## 1.14.0 *

- Added the Transforming Chip for new Transformer recipes.
- Added Imitforging as the Metallurgical Activator's second function: it consumes Energix to replace an item's appearance without changing its function, and can be disabled in config.
- Added advancements and stats for Mineralizing, Germinating, and Imitforging.
- Mineralizing now plays the rock medium's break sound as feedback.
- Improved advancement name translations in language files.

## 1.13.4

- Fixed and improved several other issues.
- Greatly reduced the time needed for recipe calculation.
- Improved constituent calculation, largely eliminating calculation failures caused by recipe recursion.
- Improved language files for consistent terminology.

## 1.13.3

- Enchanted books and other enchanted items now gain Arcanix based on enchantment types and total levels: (types - 1) x 5 + total levels x 10.
- Ominous Bottles now gain 20 Energix and 20 Arcanix per Ominous Bottle amplifier level.
- Added compatibility for Farmer's Spell 'n Spell Book.
- Fixed incorrect constituents for Farmer's Delight's Milk Bottle and similar items.
- Fixed the `eggs_with_terrix_shell` tag not working.

## 1.13.2

- Added constituents for several common fluid tags and slightly optimized Create-related technical recipes.
- Improved item interaction between all eight machine blocks and Hoppers and modded pipes such as Create Chutes.
- Added compatibility for Kaleidoscope Chinese Food and Create: Dragons Plus, including constituents and recipe calculation support for their items.
- Fixed the `/memorizer` command permission level being too low.

## 1.13.1

- Added fluid elemenic constituents: fluids can now participate in recipe and technical recipe calculations and be defined in JSON like items; prefix fluid IDs with `&`, for example `&minecraft:water`.
- Improved several constituent definitions and technical recipes using fluids.
- Added fluid support for Create mixing, compacting, and filling recipes.
- Optimized technical recipe and overall recipe calculation to reduce calculation time.

## 1.13.0

- Added Mineralizing as the Geological Simulator's second function: combine an ore and a rock medium to produce the corresponding ore, consuming Flumix.
- Added Germinating as the Germinal Accelerator's second function: insert a plant item as a Gene Template and consume Flumix and Terrix to produce all natural derivatives of that plant.
- Added checkboxes for enabling or disabling transformation and enrichment to all Transformers.
- Improved compatibility for AnvilCraft, Ars Nouveau, and Create.
- Fixed Create compatibility JSON files being missing.

## 1.12.2

- Elemenic Memorizers can now be restyled through crafting.
- The Elemenic Analysis Terminal's Memorizer tooltip now shows remaining capacity.
- Added Elemenix constituents for Twilight's Flavors & Delight's new items and adjusted the constituents of some Twilight Forest items.
- Improved French and Russian language files.

## 1.12.0 *

- Added the Elemenic Chaos, crafted from nine Elemenic Equiliplexes and used to craft the Elemenic Analysis Terminal.
- Added the Elemenic Analysis Terminal, which combines the Analyzer and Memorizer functions and manages the Analyzer, Memorizer Box, and all their Memorizers from Curios slots in one GUI.
- Added dedicated Curios slots for the Memorizer Box and Analyzer; X and Ctrl+X open the Memorizer Box and Analyzer in those slots.
- Improved Memorizer read-only behavior: only the player who set read-only can remove it, and a Memorizer whose owner is missing becomes permanently read-only.
- Added `/elemenix readonly` for applying a read-only or permanent read-only state to the held Memorizer.
- Item lists in the Analyzer and Memory Burner now automatically shrink long names.
- The Memorizer Box can no longer be deconstructed by the Scanning Storage.
- Fixed the Elemenic Scanner not showing container totals correctly in multiplayer.
- Fixed several advancements being incorrectly marked as hidden.
- Improved constituent calculation to reduce the initial lag after joining a world.

## 1.11.5

- Added base constituents for the Kaleidoscope series: Kaleidoscope Cookery, Kaleidoscope Nether, Kaleidoscope End, and Kaleidoscope Twilight.
- Added recipe calculation for Kaleidoscope Cookery's Pot, Stockpot, and Millstone.

## 1.11.3

- Expanded the materials usable in the Analyzer recipe, including mod items.
- Further fixed cases where items could be lost in the Analyzer and Memorizer Box.
- Fixed concurrency and other stability issues.

## 1.11.2

- Completed Applied Energistics 2 base constituents and technical recipes.
- Added item compatibility for The Undergarden, Bosses' Rise, Regions Unexplored, Crabber's Delight, Trail & Tales Delight, Beyond Dimensions, Magic From The East, and Adorable Hamster Pets.

## 1.11.0

- Technical recipes are now defined in JSON data packs under `data/elemenix/technical_recipes`, allowing customization.
- Added compatibility for Untitled Duck and new content from Deeper and Darker and Eternal Starlight.
- Added defensive technical recipes to prevent potential calculation failures.
- Added compatibility for the new Minecraft version "Chaos Cubed" through Vanilla Backport.
- Fixed and improved several other issues.

## 1.10.1

- Fixed cases where the Memorizer Box could lose items.
- Added a config option to prevent non-creative players from recording items on Memorizers.

## 1.10.0

- Base item constituents are now defined in JSON files under `data/elemenix/mod_constituents`, allowing data pack customization.
- Added FTB Quests compatibility: task types for deconstructing, reconstructing, and memorizing items with the Analyzer.
- Added Lootr compatibility for the Elemenic Scanner and Scanning Storage.
- Added constituent compatibility for Miner's Delight, YUNG's Cave Biomes, and Eternal Nether.
- Fixed Farmer's Delight cutting board recipe calculation.
- Fixed the Elemenic Scanner and Scanning Storage freezing servers in some cases.
- Improved code readability and maintainability.

## 1.9.1

- Balanced some item constituents.
- Added compatibility for Confluence: Otherworld and its add-ons such as Terra Curio.
- Improved recipe processing performance to reduce lag.

## 1.9.0

- Added the `/elemenix` command for querying item constituents and listing unanalysable items.
- Added the `elemenix:strictly_unanalysable` item tag to distinguish intentionally unanalysable items from calculation failures.
- Reworked recipe calculation with virtual recipes for items without crafting recipes; for example, the Bucket of Cod now uses Raw Cod + Water Bucket.
- Cleaned up and expanded base constituents for Farmer's Delight, Twilight Forest, Eternal Starlight, and other mods.

## 1.8.1

- Added missing constituents for some vanilla blocks, such as copper doors and trapdoors.
- Improved smithing recipe calculation.
- Added compatibility for Ars Nouveau glyph recipes.

## 1.8.0 *

- Added the Elemenic Scanner for totaling the Elemenix in a container and the Scanning Storage for deconstructing all items in a container at once; both can be disabled in config.
- Added the Analyzing Chip, used to craft the Analyzer and Infuser, replacing the old recipes.
- Adjusted textures for some Memorizer styles.
- Rebalanced and completed constituents for Twilight Forest, Eternal Starlight, and the Aether.
- Added item constituents for ProjectE and Deeper and Darker.

## 1.7.3

- Reworked the config and fixed config errors; the config now supports Configured.
- Added an unanalysable item list to the config.
- Added compatibility for the Aether, Deep Aether, and Mowzie's Mobs.
- Completed missing language entries.

## 1.7.1

- Memorizers can now stay in the Analyzer's memorizer slot permanently.
- Added JEI info pages for the mod's items and blocks.
- Added compatibility for ExtendedAE and Advanced AE.

## 1.7.0

- Holding Shift shows constituents, and holding Alt as well shows exact values instead of rounded ones.
- The memorizer slot turns green when the input item can be recorded.
- Added several stats for pack authors.
- Added compatibility for Apotheosis, Bosses of Mass Destruction, and Illager Invasion.

## 1.6.2

- Fixed a long-standing dedicated server compatibility issue; the mod now runs correctly on dedicated servers.
- Optimized some code logic.

## 1.6.1

- Added the `elemenix:undeconstructable` and `elemenix:unreconstructable` item tags for precise control over which items can be deconstructed or reconstructed.
- Added compatibility for updated Delight o' Flight content.

## 1.6.0 *

- Added the Elemenic Storage, usable in the Elemenic Infuser and transferable to the Analyzer.
- Added the Remote Elemenic Storage, which binds to a Storage inside an Infuser for remote viewing and withdrawal.
- Adjusted item constituents for AnvilCraft, Nature's Spirit, Twilight Forest, and other mods.
- Added recipe support for Twilight Forest's new drying recipes.
- Added compatibility for L_Ender's Cataclysm Delight and Applied Energistics 2, including their item constituents and support for calculating some of their recipes.

## 1.5.1

- Item constituent tooltips are now shown only while holding Shift by default, configurable to avoid overly long tooltips.
- Balanced some mod item constituents.
- Added compatibility for L_Ender's Cataclysm.
- Improved code structure and internal data handling.

## 1.5.0 *

- Added the Elemenic Equiliplex, completing the Elemenic Equilibrium line.
- Memorizers now hold at most 147 items, encouraging the use of multiple Memorizers.
- Increased the Analyzer's per-type storage limit (from int to long).
- Adjusted the constituents of Ice and Fire and other mods.
- Added compatibility for Cobblemon and Youkai's Homecoming, including their item constituents and recipe calculation support.

## 1.4.2

- Adjusted and completed some item values.
- Added compatibility for Cobblemon items and recipes.
- Fixed constituent calculation errors after returning to the title screen and re-entering a world while machines were working.

## 1.4.0

- Adjusted some item values.
- Added compatibility for Ars Nouveau, Delight o' Flight, Nature's Spirit, Ars Nouveau's Flavors & Delight, and Vanilla Backport.
- Added the Deconstruction Discount and Reconstruction Premium config options.
- Optimized recipe-based constituent calculation.

## 1.3.1

- Improved shift-moving behavior.
- Fixed a crash when shift-moving non-Memorizer items in the Memory Burner GUI.

## 1.3.0 *

- Added Memorizer dyeing.
- Added the Memorizer Box, which holds up to 18 Memorizers.
- Added the Memory Burner for reordering, copying, and merging Memorizer lists.
- Added compatibility for Iron's Spells 'n Spellbooks and AnvilCraft.
- Improved code structure and maintainability.

## 1.2.0

- Added compatibility for Ice and Fire.
- Improved code structure and internal data handling.

## 1.1.0

- Added compatibility for Create, Dungeon's Delight, and Eternal Starlight.
- Added JEI support for enrichment and transformation recipes.
- Optimized recipe-based constituent calculation to prevent lag or crashes caused by large numbers of unanalysable items from other mods.

## 1.0.0 *

- Initial release with the Elemenic Analyzer, Elemenic Memorizer, Elemenic Infuser, Elemenic Enricher, Elemenic Ejector, Elemenic Equilibrium, Throttle Valve, Flow Straightener, Geological Simulator, Germinal Accelerator, Metallurgical Activator, Transpiring Incinerator, and Optical Capturer.
- Also included the six Essences (Organix, Terrix, Flumix, Metallix, Energix, and Arcanix Essence) and the six Essenplexes (Organix, Terrix, Flumix, Metallix, Energix, and Arcanix Essenplex), as well as Fondant Cake.

## Other changes

- Small fixes, balance adjustments, and internal improvements from versions without detailed release notes.

\* This version added new items or blocks.
