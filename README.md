# Create: Tetra Handcraft

Build one eight-head tool to process materials before your first Create production line. See the [player guide](introduction.md) and [1.0.0 changes](v1.0.0.md).

## Build and customize

Use Java 17 and Minecraft 1.20.1 with Forge 47.4.23, Tetra 6.17.0, mUtil 6.3.0, Create 6.0.8 and Create: Hand Made 0.5.0-beta. JEI is optional. Run `gradlew.bat clean build` from forge/1.20.1. The playable jar is under build/libs. Skip the sources archive.

Copy [the example pack](docs/examples/cth-balance) into a world's datapacks folder and run /reload. The example increases iron infusion capacity to 1200 mB without changing other materials. Remove it and reload to restore defaults. Back up fluid-filled tools before lowering capacity.

- [Base values](forge/1.20.1/src/main/resources/data/create_tetra_handcraft/tool_properties/defaults.json) load first. Other JSON files under data/create_tetra_handcraft/tool_properties merge by resource ID. Later values override earlier ones. A head-specific material overrides its general material.
- To add materials, register a Tetra material, include it in both the corresponding module variants and schematic outcomes under data/tetra, then set bonus, base and capacity in tool_properties. Adding a stat entry alone does not unlock a recipe.
- The project is MIT licensed. Obtain dependencies separately under their upstream terms.

## 中文开发说明

[玩家指南](introduction.md) · [更新日志](v1.0.0.md)

使用 Java 17，在 forge/1.20.1 下运行 gradlew.bat clean build。版本组合见上表述。build/libs 中不带 sources 的 JAR 用于游戏。依赖请单独获取，项目自身采用 MIT 许可。

把 docs/examples/cth-balance 整个目录复制到存档的 datapacks 中，执行 /reload。示例只将铁制灌注枪头的容量改为 1200 mB。移除并重载即可恢复。下调容量前先排空工具，防止多余液体损失。

data/create_tetra_handcraft/tool_properties 下优先读取 defaults.json，其余 JSON 按资源 ID 排序合并。相同字段以靠后者为准。heads 下的专用材料参数可以覆盖 materials 的通用参数。bonus 表示头部或工具尾部的效率增量，base 表示手柄效率，capacity 以 mB 计。新增材料还要注册 Tetra 材料，并同步修改 data/tetra/modules 与 schematics 中对应的材料列表、完整度和耐久参数。