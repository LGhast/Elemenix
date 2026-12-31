package net.lghast.elemenix.config;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public class CommonConfig {
    private static final String CONFIG_PREFIX = "config.elemenix.";

    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec SPEC;

    public static ModConfigSpec.ConfigValue<List<? extends String>> ELEMENIX_MAPPINGS;
    public static ModConfigSpec.ConfigValue<List<? extends String>> UNANALYSABLE_LIST;
    public static final ModConfigSpec.DoubleValue DC_DISCOUNT;
    public static final ModConfigSpec.DoubleValue RC_PREMIUM;
    public static ModConfigSpec.DoubleValue PRINTER_LOSS;
    public static ModConfigSpec.DoubleValue WITCHCRAFT_PRINTER_LOSS;
    public static ModConfigSpec.BooleanValue ALLOW_NON_CREATIVE_RECORDING;
    public static ModConfigSpec.BooleanValue GIVE_PREDECESSORS_BEQUEST;

    public static ModConfigSpec.BooleanValue DISABLE_SCANNER_SCANNING;
    public static ModConfigSpec.BooleanValue DISABLE_SCANNING_STORAGE_SCANNING;
    public static ModConfigSpec.ConfigValue<List<? extends String>> SCANNER_BLACKLIST;
    public static ModConfigSpec.ConfigValue<List<? extends String>> SCANNING_STORAGE_BLACKLIST;

    public static ModConfigSpec.IntValue GS_CONSUMPTION;
    public static ModConfigSpec.IntValue GS_PRODUCTION;
    public static ModConfigSpec.IntValue GS_DC_INTERVAL;
    public static ModConfigSpec.IntValue GS_RC_INTERVAL;

    public static ModConfigSpec.IntValue MA_CONSUMPTION;
    public static ModConfigSpec.IntValue MA_PRODUCTION;
    public static ModConfigSpec.IntValue MA_DC_INTERVAL;
    public static ModConfigSpec.IntValue MA_RC_INTERVAL;
    public static ModConfigSpec.BooleanValue DISABLE_IMITFORGING;
    public static ModConfigSpec.DoubleValue IMITFORGING_ENERGIX_COST_RATIO;

    public static ModConfigSpec.IntValue GA_CONSUMPTION;
    public static ModConfigSpec.IntValue GA_PRODUCTION;
    public static ModConfigSpec.IntValue GA_DC_INTERVAL;
    public static ModConfigSpec.IntValue GA_RC_INTERVAL;
    public static ModConfigSpec.IntValue GA_GERMINATION_INTERVAL;

    public static ModConfigSpec.IntValue TI_CONSUMPTION;
    public static ModConfigSpec.IntValue TI_PRODUCTION;
    public static ModConfigSpec.IntValue TI_DC_INTERVAL;
    public static ModConfigSpec.IntValue TI_RC_INTERVAL;
    public static ModConfigSpec.IntValue TI_SOULTRACT_INTERVAL;
    public static ModConfigSpec.IntValue TI_SOUL_ASSEMBLY_INTERVAL;
    public static ModConfigSpec.IntValue TI_SOUL_ASSEMBLY_COST;

    public static ModConfigSpec.IntValue OC_CONSUMPTION;
    public static ModConfigSpec.IntValue OC_PRODUCTION;
    public static ModConfigSpec.IntValue OC_DC_INTERVAL;
    public static ModConfigSpec.IntValue OC_RC_INTERVAL;

    public static ModConfigSpec.IntValue DECONSTRUCTOR_DC_INTERVAL;
    public static ModConfigSpec.IntValue INFUSION_INTERVAL;
    public static ModConfigSpec.IntValue MAX_INFUSION;

    public static ModConfigSpec.IntValue ENRICHER_ENRICHING_INTERVAL;

    public static ModConfigSpec.IntValue PRINTER_RECONSTRUCTION_INTERVAL;
    public static ModConfigSpec.IntValue WITCHCRAFT_PRINTER_RECONSTRUCTION_INTERVAL;
    public static ModConfigSpec.IntValue REGISTRAR_REGISTER_INTERVAL;
    public static ModConfigSpec.BooleanValue BROADCAST_REGISTRATION_STAGE;

    public static ModConfigSpec.IntValue REPLICATOR_REPLICATION_ENERGIX_COST;
    public static ModConfigSpec.BooleanValue REPLICATOR_FORBID_READONLY_REPLICATION;
    public static ModConfigSpec.IntValue REPLICATOR_REPLICATION_INTERVAL;

    public static final ModConfigSpec.DoubleValue EJECTOR_FRONT_BONUS;
    public static ModConfigSpec.IntValue OUTLET_MAX_OUTPUT_PER_TYPE;
    public static ModConfigSpec.IntValue OUTLET_MAX_CHANNEL_LENGTH;
    public static ModConfigSpec.IntValue OUTLET_OUTPUT_INTERVAL;

    public static ModConfigSpec.BooleanValue SHOW_SCANNING_PARTICLES;
    public static ModConfigSpec.BooleanValue SEMIPHASM_SLOW_FALLING;
    public static ModConfigSpec.BooleanValue SEMIPHASM_SUFFOCATION_IMMUNITY;

    public static ModConfigSpec.ConfigValue<List<? extends String>> DEVELOPER_NAMES;
    public static ModConfigSpec.BooleanValue ALLOW_REGISTRAR_DEVELOPER_MODE;

    static {
        BUILDER.push("核心内容 Core Content");

        ELEMENIX_MAPPINGS = BUILDER
                .comment("元质附加映射，用于自定义物品元质成分，可覆盖原有内容。",
                        "若以#开头，表示标签。若一个物品处于多个标签，选择元质总量最大的。",
                        "元质值顺序为：有机质, 矿化质, 流动质, 金属质, 激发质, 神秘质。",
                        "例：\"minecraft:apple,32,0,15,0,0,0\", \"#minecraft:redstone_ores,0,42,0,0,6,0\"",
                        "Elemenix Additional Mappings, used to customize the Elemenic composition of items, allowing overwriting of original content.",
                        "If it starts with #, it indicates an item tag. ",
                        "If an item matches multiple tags, the one with the highest total Elemenic value will be selected.",
                        "The order of Elemenic values is: Organix, Terrix, Flumix, Metallix, Energix, Arcanix.",
                        "Examples: \"minecraft:apple,32,0,15,0,0,0\", \"#minecraft:redstone_ores,0,42,0,0,6,0\"")
                .translation(CONFIG_PREFIX + "elemenix_mappings")
                .defineList("elemenix_mappings",
                        List::of,
                        () -> "",
                        it -> it instanceof String
                );

        UNANALYSABLE_LIST = BUILDER
                .comment("不可解析物品附加表，用于直接设定某物品为不可解析，可覆盖原有内容。",
                        "输入物品ID；#开头表示标签，%开头表示该命名空间下的全部物品。",
                        "Additional list for unanalysable items, used to directly set an item as unanalysable, overwriting original content.",
                        "Enter an item ID; # for a tag, % for all items in that namespace.")
                .translation(CONFIG_PREFIX + "unanalysable_list")
                .defineList("unanalysable_list",
                        List::of,
                        () -> "",
                        it -> it instanceof String
                );

        DC_DISCOUNT = BUILDER
                .comment("解构贬值：",
                        "当元质解析器、扫描式储存器、转化仪、注入塔、富集塔、射流塔解构物品时，",
                        "获得的元质 = 原始元质 × 解构贬值（向上取整）",
                        "Deconstruction Discount:",
                        "When Elemenic Analyzer, Scanning Storage, Transformer, Infuser, Enricher or Ejector deconstructs items,",
                        "the obtained constituents = original constituents × discount (rounded up).")
                .translation(CONFIG_PREFIX + "deconstruction_discount")
                .defineInRange("deconstruction_discount", 1.0, Double.MIN_VALUE, 1.0);

        RC_PREMIUM = BUILDER
                .comment("重构溢价：",
                        "当元质解析器或实物打印机重构物品时，",
                        "消耗的元质 = 原始元质 × （1 + 重构溢价）（向下取整）",
                        "Reconstruction Premium:",
                        "When the elemenic analyzer or Substance Printer reconstructs items, ",
                        "consumed constituents = original constituents × (1 + premium) (rounded down).")
                .translation(CONFIG_PREFIX + "reconstruction_premium")
                .defineInRange("reconstruction_premium", 0.0, 0.0, 99.0);

        PRINTER_LOSS = BUILDER
                .comment("实物打印机损耗：",
                        "实物打印机重构物品时，在重构溢价的基础上再乘以该损耗倍率（向下取整）。",
                        "默认 1.0，即无损耗。",
                        "Substance Printer Loss:",
                        "When the Substance Printer reconstructs items, the cost is additionally multiplied by this loss (rounded down).",
                        "Default 1.0 means no loss.")
                .translation(CONFIG_PREFIX + "printer_loss")
                .defineInRange("printer_loss", 1.0, 0.0, 99.0);

        WITCHCRAFT_PRINTER_LOSS = BUILDER
                .comment("巫术打印机损耗：",
                        "巫术打印机重构物品时，在重构溢价的基础上再乘以该损耗倍率（向下取整）。",
                        "默认 1.0，即无损耗。",
                        "Witchcraft Printer Loss:",
                        "When the Witchcraft Printer reconstructs items, the cost is additionally multiplied by this loss (rounded down).",
                        "Default 1.0 means no loss.")
                .translation(CONFIG_PREFIX + "witchcraft_printer_loss")
                .defineInRange("witchcraft_printer_loss", 1.0, 0.0, 99.0);

        ALLOW_NON_CREATIVE_RECORDING = BUILDER
                .comment("是否允许非创造模式下的玩家将物品录入记忆碟。",
                        "若为 false，只有创造模式玩家能够录入。",
                        "Whether to allow non-creative players to record items into the Memorizer.",
                        "If false, only creative players can record.")
                .translation(CONFIG_PREFIX + "allow_non_creative_recording")
                .define("allow_non_creative_recording", true);

        BROADCAST_REGISTRATION_STAGE = BUILDER
                .comment("是否在聊天栏播报物品采录进度（每采录满100个物品时）",
                        "Whether to broadcast the registration progress in chat (every 100 registered items)")
                .translation(CONFIG_PREFIX + "broadcast_registration_stage")
                .define("broadcast_registration_stage", true);

        GIVE_PREDECESSORS_BEQUEST = BUILDER
                .comment("是否在玩家首次进入世界时给予一套前辈的遗赠（元质解析器 ×1、元质记忆碟 ×2）。",
                        "每位玩家只会获得一次，重新登录或死亡重生都不会重复给予。",
                        "Whether to give each player a Predecessor's Bequest (1 Elemenic Analyzer and 2 Elemenic Memorizers) when they first join a world.",
                        "Each player receives it only once; rejoining or respawning does not grant it again.")
                .translation(CONFIG_PREFIX + "give_predecessors_bequest")
                .define("give_predecessors_bequest", false);

        BUILDER.pop();

        BUILDER.push("扫描 Scanning");

        DISABLE_SCANNER_SCANNING = BUILDER
                .comment("是否禁用元质扫描器扫描容器内物品的功能",
                        "Whether to disable the Elemenic Scanner's ability to scan items inside containers")
                .translation(CONFIG_PREFIX + "disable_scanner_scanning")
                .define("disable_scanner_scanning", false);

        DISABLE_SCANNING_STORAGE_SCANNING = BUILDER
                .comment("是否禁用扫描式储存器扫描容器内物品并将其解构的功能",
                        "Whether to disable the Scanning Storage's ability to scan and deconstruct items inside containers")
                .translation(CONFIG_PREFIX + "disable_scanning_storage_scanning")
                .define("disable_scanning_storage_scanning", false);

        SCANNER_BLACKLIST = BUILDER
                .comment("元质扫描器禁止扫描的容器方块ID列表",
                        "List of container block IDs that cannot be scanned by Elemenic Scanners")
                .translation(CONFIG_PREFIX + "scanner_blacklist")
                .defineList("scanner_blacklist",
                        List::of,
                        () -> "",
                        it -> it instanceof String);

        SCANNING_STORAGE_BLACKLIST = BUILDER
                .comment("扫描式储存器禁止扫描的容器方块ID列表",
                        "Scanning Storage blacklist: list of container block IDs that cannot be scanned by Scanning Storages")
                .translation(CONFIG_PREFIX + "scanning_storage_blacklist")
                .defineList("scanning_storage_blacklist",
                        List::of,
                        () -> "",
                        it -> it instanceof String);

        SHOW_SCANNING_PARTICLES = BUILDER
                .comment("是否显示扫描器与扫描式储存器的扫描粒子",
                        "Whether to display scanning particles for the Scanner and the Scanning Storage")
                .translation(CONFIG_PREFIX + "show_scanning_particles")
                .define("show_scanning_particles", true);

        BUILDER.pop();

        BUILDER.push("状态效果 Status Effect");

        SEMIPHASM_SLOW_FALLING = BUILDER
                .comment("半灵体化是否提供缓降效果",
                        "Whether Semiphasm grants slow falling")
                .translation(CONFIG_PREFIX + "semiphasm_slow_falling")
                .define("semiphasm_slow_falling", true);

        SEMIPHASM_SUFFOCATION_IMMUNITY = BUILDER
                .comment("半灵体化是否免疫窒息",
                        "Whether Semiphasm grants suffocation immunity")
                .translation(CONFIG_PREFIX + "semiphasm_suffocation_immunity")
                .define("semiphasm_suffocation_immunity", true);

        BUILDER.pop();

        BUILDER.push("元质转化仪 Elemenic Transformers");

        GS_CONSUMPTION = BUILDER
                .comment("地质模拟仪每次消耗输入元质的量",
                        "Amount of input elemenix consumed per operation by the Geological Simulator")
                .translation(CONFIG_PREFIX + "geological_simulator_consumption")
                .defineInRange("geological_simulator_consumption", 100, 1, Integer.MAX_VALUE);

        GS_PRODUCTION = BUILDER
                .comment("地质模拟仪每次转化产生元质的量",
                        "Amount of elemenix produced per transformation by the Geological Simulator")
                .translation(CONFIG_PREFIX + "geological_simulator_production")
                .defineInRange("geological_simulator_production", 100, 1, Integer.MAX_VALUE);

        GS_DC_INTERVAL = BUILDER
                .comment("地质模拟仪解构输入物品的时间间隔（刻）",
                        "Time interval (in ticks) for the Geological Simulator to deconstruct input items")
                .translation(CONFIG_PREFIX + "geological_simulator_dc_interval")
                .defineInRange("geological_simulator_dc_interval", 8, 1, Integer.MAX_VALUE);

        GS_RC_INTERVAL = BUILDER
                .comment("地质模拟仪重构输出物品的时间间隔（刻）",
                        "Time interval (in ticks) for the Geological Simulator to reconstruct output items")
                .translation(CONFIG_PREFIX + "geological_simulator_rc_interval")
                .defineInRange("geological_simulator_rc_interval", 15, 1, Integer.MAX_VALUE);

        MA_CONSUMPTION = BUILDER
                .comment("激化锻冶仪每次消耗输入元质的量",
                        "Amount of input elemenix consumed per operation by the Metallurgical Activator")
                .translation(CONFIG_PREFIX + "metallurgical_activator_consumption")
                .defineInRange("metallurgical_activator_consumption", 100, 1, Integer.MAX_VALUE);

        MA_PRODUCTION = BUILDER
                .comment("激化锻冶仪每次转化产生元质的量",
                        "Amount of elemenix produced per transformation by the Metallurgical Activator")
                .translation(CONFIG_PREFIX + "metallurgical_activator_production")
                .defineInRange("metallurgical_activator_production", 100, 1, Integer.MAX_VALUE);

        MA_DC_INTERVAL = BUILDER
                .comment("激化锻冶仪解构输入物品的时间间隔（刻）",
                        "Time interval (in ticks) for the Metallurgical Activator to deconstruct input items")
                .translation(CONFIG_PREFIX + "metallurgical_activator_dc_interval")
                .defineInRange("metallurgical_activator_dc_interval", 8, 1, Integer.MAX_VALUE);

        MA_RC_INTERVAL = BUILDER
                .comment("激化锻冶仪重构输出物品的时间间隔（刻）",
                        "Time interval (in ticks) for the Metallurgical Activator to reconstruct output items")
                .translation(CONFIG_PREFIX + "metallurgical_activator_rc_interval")
                .defineInRange("metallurgical_activator_rc_interval", 15, 1, Integer.MAX_VALUE);

        DISABLE_IMITFORGING = BUILDER
                .comment("是否禁用激化锻冶仪的摹锻功能。禁用后无法进行新的摹锻操作，已经摹锻的物品不受影响。",
                        "Whether to disable the Imitforging function of the Metallurgical Activator. When disabled, no new Imitforging operations can be performed, and already Imitforged items are unaffected.")
                .translation(CONFIG_PREFIX + "disable_imitforging")
                .define("disable_imitforging", false);

        IMITFORGING_ENERGIX_COST_RATIO = BUILDER
                .comment("摹锻消耗的激发质 = 被摹锻物品元质总量 × 该比例",
                        "The Energix consumed by Imitforging = the target item's total constituents × this ratio")
                .translation(CONFIG_PREFIX + "imitforging_energix_cost_ratio")
                .defineInRange("imitforging_energix_cost_ratio", 0.15, 0.0, 1.0);

        GA_CONSUMPTION = BUILDER
                .comment("蕃孕加速仪每次消耗输入元质的量",
                        "Amount of input elemenix consumed per operation by the Germinal Accelerator")
                .translation(CONFIG_PREFIX + "germinal_accelerator_consumption")
                .defineInRange("germinal_accelerator_consumption", 100, 1, Integer.MAX_VALUE);

        GA_PRODUCTION = BUILDER
                .comment("蕃孕加速仪每次转化产生元质的量",
                        "Amount of elemenix produced per transformation by the Germinal Accelerator")
                .translation(CONFIG_PREFIX + "germinal_accelerator_production")
                .defineInRange("germinal_accelerator_production", 100, 1, Integer.MAX_VALUE);

        GA_DC_INTERVAL = BUILDER
                .comment("蕃孕加速仪解构输入物品的时间间隔（刻）",
                        "Time interval (in ticks) for the Germinal Accelerator to deconstruct input items")
                .translation(CONFIG_PREFIX + "germinal_accelerator_dc_interval")
                .defineInRange("germinal_accelerator_dc_interval", 8, 1, Integer.MAX_VALUE);

        GA_RC_INTERVAL = BUILDER
                .comment("蕃孕加速仪重构输出物品的时间间隔（刻）",
                        "Time interval (in ticks) for the Germinal Accelerator to reconstruct output items")
                .translation(CONFIG_PREFIX + "germinal_accelerator_rc_interval")
                .defineInRange("germinal_accelerator_rc_interval", 15, 1, Integer.MAX_VALUE);

        GA_GERMINATION_INTERVAL = BUILDER
                .comment("蕃孕加速仪完成一次蕃育所需的时间间隔（刻）",
                        "Time interval (in ticks) for the Germinal Accelerator to complete one germination")
                .translation(CONFIG_PREFIX + "germinal_accelerator_germination_interval")
                .defineInRange("germinal_accelerator_germination_interval", 100, 1, Integer.MAX_VALUE);

        TI_CONSUMPTION = BUILDER
                .comment("蒸腾焚化仪每次消耗输入元质的量",
                        "Amount of input elemenix consumed per operation by the Transpiring Incinerator")
                .translation(CONFIG_PREFIX + "transpiring_incinerator_consumption")
                .defineInRange("transpiring_incinerator_consumption", 100, 1, Integer.MAX_VALUE);

        TI_PRODUCTION = BUILDER
                .comment("蒸腾焚化仪每次转化产生元质的量",
                        "Amount of elemenix produced per transformation by the Transpiring Incinerator")
                .translation(CONFIG_PREFIX + "transpiring_incinerator_production")
                .defineInRange("transpiring_incinerator_production", 100, 1, Integer.MAX_VALUE);

        TI_DC_INTERVAL = BUILDER
                .comment("蒸腾焚化仪解构输入物品的时间间隔（刻）",
                        "Time interval (in ticks) for the Transpiring Incinerator to deconstruct input items")
                .translation(CONFIG_PREFIX + "transpiring_incinerator_dc_interval")
                .defineInRange("transpiring_incinerator_dc_interval", 8, 1, Integer.MAX_VALUE);

        TI_RC_INTERVAL = BUILDER
                .comment("蒸腾焚化仪重构输出物品的时间间隔（刻）",
                        "Time interval (in ticks) for the Transpiring Incinerator to reconstruct output items")
                .translation(CONFIG_PREFIX + "transpiring_incinerator_rc_interval")
                .defineInRange("transpiring_incinerator_rc_interval", 15, 1, Integer.MAX_VALUE);

        TI_SOULTRACT_INTERVAL = BUILDER
                .comment("蒸腾焚化仪萃魂的时间间隔（刻）",
                        "Time interval (in ticks) for the Transpiring Incinerator to soultract")
                .translation(CONFIG_PREFIX + "transpiring_incinerator_soultract_interval")
                .defineInRange("transpiring_incinerator_soultract_interval", 8, 1, Integer.MAX_VALUE);

        TI_SOUL_ASSEMBLY_INTERVAL = BUILDER
                .comment("蒸腾焚化仪聚魂的时间间隔（刻）",
                        "Time interval (in ticks) for the Transpiring Incinerator to perform Soul Assembly")
                .translation(CONFIG_PREFIX + "transpiring_incinerator_soul_assembly_interval")
                .defineInRange("transpiring_incinerator_soul_assembly_interval", 8, 1, Integer.MAX_VALUE);

        TI_SOUL_ASSEMBLY_COST = BUILDER
                .comment("蒸腾焚化仪每次聚魂消耗的灵魂值（不影响残魂的萃魂配方和元质成分）",
                        "Soul amount consumed per Soul Assembly by the Transpiring Incinerator (does not affect the Soul Wisp's soultracting recipe or elemenix constituents)")
                .translation(CONFIG_PREFIX + "transpiring_incinerator_soul_assembly_cost")
                .defineInRange("transpiring_incinerator_soul_assembly_cost", 120, 1, Integer.MAX_VALUE);

        OC_CONSUMPTION = BUILDER
                .comment("光能捕获仪每次消耗输入元质的量",
                        "Amount of input elemenix consumed per operation by the Optical Capturer")
                .translation(CONFIG_PREFIX + "optical_capturer_consumption")
                .defineInRange("optical_capturer_consumption", 100, 1, Integer.MAX_VALUE);

        OC_PRODUCTION = BUILDER
                .comment("光能捕获仪每次转化产生元质的量",
                        "Amount of elemenix produced per transformation by the Optical Capturer")
                .translation(CONFIG_PREFIX + "optical_capturer_production")
                .defineInRange("optical_capturer_production", 100, 1, Integer.MAX_VALUE);

        OC_DC_INTERVAL = BUILDER
                .comment("光能捕获仪解构输入物品的时间间隔（刻）",
                        "Time interval (in ticks) for the Optical Capturer to deconstruct input items")
                .translation(CONFIG_PREFIX + "optical_capturer_dc_interval")
                .defineInRange("optical_capturer_dc_interval", 8, 1, Integer.MAX_VALUE);

        OC_RC_INTERVAL = BUILDER
                .comment("光能捕获仪重构输出物品的时间间隔（刻）",
                        "Time interval (in ticks) for the Optical Capturer to reconstruct output items")
                .translation(CONFIG_PREFIX + "optical_capturer_rc_interval")
                .defineInRange("optical_capturer_rc_interval", 15, 1, Integer.MAX_VALUE);

        BUILDER.pop();

        BUILDER.push("其他元质器械 Other Elemenic Devices");

        DECONSTRUCTOR_DC_INTERVAL = BUILDER
                .comment("元质解构塔解构输入物品的时间间隔（刻）",
                        "Time interval (in ticks) for the Elemenic Deconstructor to deconstruct input items")
                .translation(CONFIG_PREFIX + "deconstructor_dc_interval")
                .defineInRange("deconstructor_dc_interval", 8, 1, Integer.MAX_VALUE);

        INFUSION_INTERVAL = BUILDER
                .comment("元质注入塔注入元质的时间间隔（刻）",
                        "Time interval (in ticks) for the Elemenic Infuser to infuse elemenix")
                .translation(CONFIG_PREFIX + "infusion_interval")
                .defineInRange("infusion_interval", 20, 1, Integer.MAX_VALUE);

        MAX_INFUSION = BUILDER
                .comment("元质注入塔每次注入元质的最大值",
                        "Maximum amount of elemenix infused per operation by the Elemenic Infuser")
                .translation(CONFIG_PREFIX + "max_infusion")
                .defineInRange("max_infusion", 7776, 1, Integer.MAX_VALUE);

        ENRICHER_ENRICHING_INTERVAL = BUILDER
                .comment("元质富集塔生产纯质的时间间隔（刻）",
                        "Time interval (in ticks) for the Elemenic Enricher to produce essence")
                .translation(CONFIG_PREFIX + "enricher_enriching_interval")
                .defineInRange("enricher_enriching_interval", 15, 1, Integer.MAX_VALUE);

        PRINTER_RECONSTRUCTION_INTERVAL = BUILDER
                .comment("实物打印机进行一次重构的时间间隔（刻）",
                        "Time interval (in ticks) for the Substance Printer to perform one reconstruction")
                .translation(CONFIG_PREFIX + "printer_reconstruction_interval")
                .defineInRange("printer_reconstruction_interval", 40, 1, Integer.MAX_VALUE);

        WITCHCRAFT_PRINTER_RECONSTRUCTION_INTERVAL = BUILDER
                .comment("巫术打印机进行一次重构的时间间隔（刻）",
                        "Time interval (in ticks) for the Witchcraft Printer to perform one reconstruction")
                .translation(CONFIG_PREFIX + "witchcraft_printer_reconstruction_interval")
                .defineInRange("witchcraft_printer_reconstruction_interval", 40, 1, Integer.MAX_VALUE);

        REGISTRAR_REGISTER_INTERVAL = BUILDER
                .comment("记忆采录器采录一个物品的时间间隔（刻）",
                        "Time interval (in ticks) for the Memory Registrar to register one item")
                .translation(CONFIG_PREFIX + "registrar_register_interval")
                .defineInRange("registrar_register_interval", 20, 1, Integer.MAX_VALUE);

        REPLICATOR_REPLICATION_ENERGIX_COST = BUILDER
                .comment("记忆碟复刻机复刻单条记忆所消耗的激发质量",
                        "Amount of Energix consumed per memory entry replicated by the Memorizer Replicator")
                .translation(CONFIG_PREFIX + "replicator_replication_energix_cost")
                .defineInRange("replicator_replication_energix_cost", 3, 1, 32);

        REPLICATOR_FORBID_READONLY_REPLICATION = BUILDER
                .comment("是否禁止复刻只读（涂蜡）的记忆碟",
                        "Whether to forbid replicating read-only (waxed) memorizers")
                .translation(CONFIG_PREFIX + "replicator_forbid_readonly_replication")
                .define("replicator_forbid_readonly_replication", false);

        REPLICATOR_REPLICATION_INTERVAL = BUILDER
                .comment("记忆碟复刻机复刻单个记忆碟所需的时间（刻）",
                        "Time (in ticks) required for the Memorizer Replicator to replicate one memorizer")
                .translation(CONFIG_PREFIX + "replicator_replication_interval")
                .defineInRange("replicator_replication_interval", 60, 1, Integer.MAX_VALUE);

        EJECTOR_FRONT_BONUS = BUILDER
                .comment("元质射流塔正面输出量增益：",
                        "当输出口从元质射流塔正面输出单一元质时，输出量 = 基础输出量 × 增益",
                        "Front output bonus of the Elemenic Ejector:",
                        "When an Outlet draws a single type from the Ejector's front, output = base output × bonus.")
                .translation(CONFIG_PREFIX + "ejector_front_output_bonus")
                .defineInRange("ejector_front_output_bonus", 2.0, 1.0, 99.0);

        OUTLET_MAX_OUTPUT_PER_TYPE = BUILDER
                .comment("元质输出口每秒每种元质的最大输出量（上限为 int 最大值的一半，以免增压输出口翻倍后溢出）",
                        "Maximum amount of each elemenix type output per second by the Elemenic Outlet (capped at half of int max to avoid overflow in the Pressurized Outlet)")
                .translation(CONFIG_PREFIX + "outlet_max_output_per_type")
                .defineInRange("outlet_max_output_per_type", 500, 1, Integer.MAX_VALUE / 2);

        OUTLET_MAX_CHANNEL_LENGTH = BUILDER
                .comment("元质输出口可连接的元质流道最大格数（不含输出口与目标方块）；默认 15，即最多 15 格流道加 1 格目标方块",
                        "Maximum number of Elemenic Channel blocks connected to an Elemenic Outlet (excluding the outlet and the target block); the default 15 allows 15 Channels plus one target block")
                .translation(CONFIG_PREFIX + "outlet_max_channel_length")
                .defineInRange("outlet_max_channel_length", 15, 1, 64);

        OUTLET_OUTPUT_INTERVAL = BUILDER
                .comment("元质输出口每次搬运之间的间隔（刻）",
                        "Interval (in ticks) between two transfer operations of an Elemenic Outlet")
                .translation(CONFIG_PREFIX + "outlet_output_interval")
                .defineInRange("outlet_output_interval", 20, 1, 200);

        BUILDER.pop();

        BUILDER.push("开发者 Developer");

        DEVELOPER_NAMES = BUILDER
                .comment("开发者名单：名单内的玩家可以使用开发者专用功能（如记忆采录器开发者模式）",
                        "Developer names: players in this list can use developer-only features (such as the Memory Registrar developer mode)")
                .translation(CONFIG_PREFIX + "developer_names")
                .defineListAllowEmpty("developer_names",
                        List.of("Dev", "LGhast"),
                        () -> "",
                        it -> it instanceof String);

        ALLOW_REGISTRAR_DEVELOPER_MODE = BUILDER
                .comment("是否允许开发者开启记忆采录器的开发者模式",
                        "Whether developers may enable the Memory Registrar's developer mode")
                .translation(CONFIG_PREFIX + "allow_registrar_developer_mode")
                .define("allow_registrar_developer_mode", true);

        BUILDER.pop();

        SPEC = BUILDER.build();
    }
}
