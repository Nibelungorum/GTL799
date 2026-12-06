GTO Extra (gtoex) — GregTech Odyssey 0.6.0-dev33

使用 Java 21、Gradle Wrapper 和 Forge 1.20.1-47.4.29。
构建时从 dev33 的 mods 目录读取 GTCEu、GTOCore、AE2、LDLib 的原始发行 jar，
由 ForgeGradle 映射为开发依赖，不复制到成品，不需要旧 GTL 的 libs。

    ./gradlew -PgtoModsDir=/path/to/dev33/minecraft/mods check build
    python3 scripts/verify-dev33.py build/libs/gtoex-1.1.3.jar

也可以设置 GTO_MODS_DIR。两者都未设置时默认使用本机 FreesmLauncher 的 dev33 实例。
远程构建也需要预先提供这个目录；构建成功不表示已经在完整整合包内运行过。

物品：
- gtoex:neutronium_wrench：EV 金刚杵类型、中子素工具属性；保留扳手模型和工作台配方。
- gtoex:infinite_circuit_cell：放入 ME 驱动器，给网络提供 0～32 号编程电路。
  不接收写入，每号报告 Long.MAX_VALUE，提取不扣库存。可从创造栏或 /give 获取。
- gtoex:infinite_ae_cell：无限供应原 AE 物品白名单中已加载的物品。
- gtoex:infinite_basic_fluid_cell：无限供应水和熔岩。两张盘对每个键均报告 Long.MAX_VALUE
  （物品按件、流体按 mB），只接受同一白名单的写入。物品和驱动器图标沿用闪电科技。
  与重新编译的 AE2LT 一起替换；不迁移原 ae2lt: ID。
