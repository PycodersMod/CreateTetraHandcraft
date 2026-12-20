# Create: Tetra Handcraft

> **Required version: CTH 1.0.0 works only with Create: Hand Made 0.5.0-beta.** If your launcher installs a newer version, switch to 0.5.0-beta before starting Minecraft. Forge will block startup with any other version.

Put an iron ingot on a depot and hold right-click with the Universal Tool to press your first sheet. Later, take the same tool to a Tetra workbench and turn it into a batch saw, a high-capacity filling tool or a mix of both.

## What changes when you install CTH?

**Seven Create machines now require a brass casing.** You can use the Universal Tool for manual processing while working toward brass.

| Machine | Original casing | With CTH |
|---|---|---|
| Mechanical press, mechanical saw, millstone, encased fan, mechanical mixer and deployer | Andesite | Brass |
| Spout | Copper | Brass |

Only the casing changes. The other ingredients, crafting patterns and outputs stay the same. The machines still process the same recipes once built.

**The eight original Create: Hand Made tools are crafting ingredients only.** They keep their names and remain searchable in the creative inventory and JEI. They no longer process items, offer recipe selection or apply attribute modifiers such as attack damage and attack speed. You cannot apply enchanted books to them at an anvil. Use them to craft the Universal Tool or its schematic. The Universal Tool handles processing and recipe selection in both its crafted and modular forms.

## Installation

Install on both client and server for Minecraft 1.20.1, Java 17 and Forge 47.4.23 or newer in the 47.x series. Version 1.0.0 requires these **exact** mod versions and their dependencies.

- [Create](https://www.curseforge.com/minecraft/mc-mods/create) 6.0.8
- [Tetra](https://www.curseforge.com/minecraft/mc-mods/tetra) 6.17.0 with [mutil](https://www.curseforge.com/minecraft/mc-mods/mutil) (tested with 6.3.0)
- [Create: Hand Made](https://www.curseforge.com/minecraft/mc-mods/create-hand-made) 0.5.0-beta

JEI is optional. If installed, use JEI 15.20.0.106 or newer for Minecraft 1.20.1 to meet the requirements of Create: Hand Made. Back up development worlds and craft a fresh tool. Experimental specializations do not migrate.

## Crafting

Use this exact arrangement in a crafting table. No rotation or mirroring. Use a **stick** for a working tool. Craft a second set of components and use **paper** for the Universal Tool Schematic when you want to customize the heads.

| Left | Center | Right |
|---|---|---|
| Infusion gun | Press hammer | Mortar |
| Bellows | Stick or paper | Crusher mortar |
| Hand saw | Pointer | Stirring staff |

## Processing

Hold the tool in either hand. The other hand supplies the input or secondary ingredient. If both tools can process a world target, the main hand controls selection and processing.

| Head | Create operation | Where to put the input |
|---|---|---|
| Press hammer | Mechanical press | Ingot on a depot or compacting ingredients in a basin |
| Mortar | Millstone | Other hand, e.g. wheat |
| Crusher mortar | Crushing wheels | Other hand, e.g. crushable ore |
| Stirring staff | Mechanical mixer | Ingredients in a basin |
| Pointer | Deployer | Workpiece on a depot, applied item in the other hand |
| Hand saw | Mechanical saw | Other hand, e.g. wood |
| Bellows | Encased fan | Workpiece on a depot, matching medium in the other hand |
| Infusion gun | Spout | Container on a depot, fluid in the tool |

**Hold right-click** to process. With multiple matches, **sneak and right-click** to cycle through outputs. Release sneak and hold right-click to run the selected recipe. A single match needs no selection.

With no processing target, right-click a source or tank to draw fluid. Sneak and right-click to discharge. The HUD shows the fluid and current amount while holding a tool with an infusion head. All infusion heads share one fluid. **Drain before reducing capacity.** Excess fluid is lost.

## Customization and upkeep

The crafted tool works like eight iron heads on an oak handle (16/18 integrity). Previewing it leaves it unchanged. Completing the first modification, even with the same material, converts it to a modular tool and starts honing progress. Damage, stored fluid and compatible enchantments carry over.

- Keep the schematic within workbench range. Each functional head takes four matching materials. Hammer requirements depend on material. The top slot must stay functional. The other seven accept tool butts even without the schematic.
- Compare materials in the Holosphere. Hone for efficiency or durability, wrap the handle or fit an inlay under Binding. Each repair uses one material, cycling through eight heads and the handle. Wraps and inlays are skipped.
- Three saw heads run up to three copies of one recipe per batch. A precision mechanism inlay adds 50%, rounded up, raising three to five. Durability costs apply per operation. Different recipes never run together.
- Infusion heads add capacity and transfer speed. Iron contributes 1,000 mB, gold 1,250, diamond 1,500 and netherite 2,000. The precision mechanism adds 50% capacity without increasing flow.
- A missing head type disables its operation. Otherwise its efficiency is 1 plus all matching bonuses. Multiply by tool efficiency to determine processing and transfer speed. Efficiency and Haste increase speed. Unbreaking and Mending help maintain the tool.

Pack authors can override **data/create_tetra_handcraft/tool_properties/defaults.json** in a data pack and run **/reload**. See **docs/examples/cth-balance** in the source repository. New materials also need matching Tetra modules and schematics. Sweat and Sticky are under consideration for a later version and are absent from 1.0.0.

---

# 机械动力：Tetra 手搓学

> **版本要求：CTH 1.0.0 必须搭配机械动力：手搓学 0.5.0-beta。** 如果启动器自动安装了新版手搓学，请先切换到 0.5.0-beta。使用其他版本时，Forge 会阻止游戏启动。

还没架起动力轴，第一块铁板怎么做？把铁锭放在置物台上，手持全能工具长按右键就能冲压。等到需要成批锯木头时，再把不常用的头换成手锯头。想随身多带些熔岩，也可以给注液器多留几个位置。

## 安装后，原有玩法有哪些变化？

**七台机械动力机器改用黄铜机壳合成。** 在做出黄铜机壳之前，可以先用全能工具手动加工原料。

| 机器 | 机械动力原配方 | 安装 CTH 后 |
|---|---|---|
| 辊压机、动力锯、石磨、鼓风机、动力搅拌器、机械手 | 安山机壳 | 黄铜机壳 |
| 注液器 | 铜机壳 | 黄铜机壳 |

这七个合成配方只替换机壳，其他材料、摆放方式和产出数量保持不变。机器建成后，可执行的加工配方也保持不变。

**手搓学原有的八件工具仅用作合成材料。** 它们保留物品名称，仍可在创造模式物品栏和 JEI 中搜索。单独手持时无法加工或切换配方，也不会弹出配方选择界面。攻击伤害、攻击速度等属性加成已移除，无法再通过铁砧给它们添加附魔书。

用这八件工具合成全能工具或全能工具原理图。刚合成的全能工具和改装后的模块化全能工具都能加工和切换配方。

## 安装与存档

客户端与服务端均需安装。适用 Minecraft 1.20.1、Java 17、Forge 47.4.23 及以上的 47.x 版本。CTH 1.0.0 要求以下三个模组的版本完全匹配，并需装齐各自的前置。

- [机械动力](https://www.curseforge.com/minecraft/mc-mods/create) 6.0.8
- [Tetra](https://www.curseforge.com/minecraft/mc-mods/tetra) 6.17.0，测试时搭配 [mutil](https://www.curseforge.com/minecraft/mc-mods/mutil) 6.3.0
- [机械动力：手搓学](https://www.curseforge.com/minecraft/mc-mods/create-hand-made) 0.5.0-beta

JEI 为可选依赖。如需安装，请选用适配 1.20.1 的 JEI 15.20.0.106 或更高版本，以满足手搓学的版本要求。使用过开发版的玩家请先备份存档，旧特化工具没有迁移功能，建议重新合成。

## 第一次合成

在工作台按下表摆放，旋转或镜像均不匹配。中心放**木棍**，得到可直接使用的全能工具。需要改装头部时，再准备一套八件，中心换成**纸**，制作全能工具原理图。

| 左列 | 中列 | 右列 |
|---|---|---|
| 灌注枪 | 冲压锤 | 研钵 |
| 风箱 | 木棍或纸 | 碾钵 |
| 手锯 | 指杆 | 搅拌杖 |

## 八个头怎么用

全能工具放在主手或副手都能用，下表中的“另一只手”随工具位置互换。双手各拿一把工具且都能加工同一个世界目标时，由主手负责选配方和加工。

| 头部 | 对应机器 | 原料摆放 |
|---|---|---|
| 冲压锤 | 辊压机 | 铁锭等放置物台，压实配方的原料放工作盆 |
| 研钵 | 石磨 | 另一只手拿小麦等原料 |
| 碾钵 | 粉碎轮 | 另一只手拿可粉碎的矿物等原料 |
| 搅拌杖 | 动力搅拌器 | 原料放工作盆 |
| 指杆 | 机械手 | 工件放置物台，另一只手拿要施加的材料 |
| 手锯 | 动力锯 | 另一只手拿木料等原料 |
| 风箱 | 鼓风机 | 工件放置物台，另一只手拿对应加工介质 |
| 注液器 | 注液器 | 容器放置物台，工具内预先吸入配方所需流体 |

**长按右键加工。** 只有一个匹配配方时直接执行。有多个选项时，潜行并右键循环切换，看准高亮产物和批量上限，松开潜行后长按右键。每批只执行选中的一种配方。

**吸排液体。** 没有加工目标时，对准液体源或储罐右键吸入，潜行右键排出。手持装有注液器头的工具时，屏幕下方实时显示液体名称、存量和总容量。所有注液器头共用一个储罐，只能同时储存一种流体。

## 第一次改装

初始工具相当于橡木柄配八个铁头，完整度占用 16/18。普通形态没有预装 Tetra 部件数据，使用期间不累计打磨进度。放入加工台查看或预览不会转换。**首次完成改装**后，即使用铁重新制作原来的铁头，也会转成模块化工具，保留耐久损耗、储液及兼容附魔，从此开始累计打磨进度。

1. 在全息球首页进入“全能工具”，选定一种材料后悬停另一种，比较属性差值。
2. 把全能工具原理图放在加工台可识别的范围内。更换功能头需要四份相同材料，所需锤等级随材料变化。
3. 顶部必须保留功能头。其余七个位置还可以装工具尾部，改成尾部无需原理图。手柄支持裹柄，选择“绑定 → 镶嵌”可安装精密构件。
4. 打磨可选效率或耐久。每次修理消耗一份对应材料，在八个头部和手柄之间轮换，裹柄和镶嵌不参与。

## 多装几个相同的头有什么用？

**批量加工。** 三个手锯头一次最多锯三份同一配方。镶嵌精密构件后，并行上限增加 50%，向上取整，三份变五份。耐久按实际加工份数结算。不同类型的头无法同时运行不同配方。

**储液与流速。** 铁、金、钻石、下界合金注液器头分别提供 1000、1250、1500、2000 mB。多个头同时提高容量和吸排速度。精密构件额外增加 50% 容量，流速保持不变。**降容前请先排液。** 例如已有 1800 mB 水，改装后只剩 1500 mB 容量，多出的 300 mB 会直接消失。

**加工速度。** 缺少某类头部时，对应效率为零。装有该类头部时，头部效率为 1 加上所有同类头的效率增量。例如每个铁手锯头提供 0.30，单头效率为 1.30，双头为 1.60，即使只锯一件也能提速。加工与吸排速度由工具效率和对应头部效率相乘决定。手柄、裹柄和工具尾部影响工具效率，效率附魔和急迫也能提速。耐久附魔和经验修补可减少维护负担。

## 整合包调整与后续计划

可通过数据包覆盖 **data/create_tetra_handcraft/tool_properties/defaults.json**，修改材料数值后执行 **/reload**。源码仓库的 **docs/examples/cth-balance** 提供调整示例。新增材料还需提供相应的 Tetra 模块和原理图定义。

Sweat 和 Sticky 两种状态效果留待后续版本评估，1.0.0 未加入。
