# AGENTS.md — SlimefunZT

给在本仓库工作的 AI/协作者看的速查手册。**先读懂结构与约定，再动手改代码。**

---

## 1. 这是什么

`SlimefunZT`（原名 Slimefun-SCrafter）是一个 **Minecraft 服务端插件**，用于 **Slimefun4** 的拓展（addon）。
作者是 `zimzaza4`，当前版本 `2.0`，目标运行环境 **Paper 1.21.x**。

核心内容：
- 一条以「精英怪掉落物 → 灵魂材料 → 无尽/奇点」为主线的材料与机器线（基于 InfinityExpansion 改造版）。
- 大量自动合成机器（金、碳、灵魂、铸锭、糖、筛矿、装备锻造等）。
- 强化水晶系统（速度/抗性/力量/生命回复 4 系，各 3 级）。
- 一个自定义「虚空世界」生成器（`world_void`），并用 FAWE 的 schematic 在世界上摆放建筑。

---

## 2. 技术栈与构建

- **语言**：Java 21（`compileJava.options.release = 21`，本机可用更高 JDK 编译）
- **构建**：Gradle（Kotlin DSL）。`./gradlew clean build` 产出 `build/libs/[sf][需要精英怪]SlimefunZT v2.0.jar`；`./gradlew runServer` 可起测试服（26.3，远程调试端口 5001）。
- **框架基类**：`io.github.mooy1.infinitylib.core.AbstractAddon`（InfinityLib，由 Mooy1 提供）。主类 `SlimefunZT` 继承它，**不要用原生 JavaPlugin 的思路去改生命周期**——入口是 `enable()` / `disable()`，不是 `onEnable()`。
- **shade / relocation**：`shadowJar`（com.gradleup.shadow）把 `io.github.mooy1.infinitylib` 重定位到 `cn.zimzaza4.slimefunzt.infinitylib`；`minimize()`（会裁掉未引用类，若运行时报 `NoClassDefFoundError` 先怀疑这里）。
- **成品命名**：archiveBaseName 前缀 `[sf][需要精英怪]`（提醒玩家需装 EliteMobs）。

### 关键依赖（`gradle/libs.versions.toml`）
| 依赖 | scope | 说明 |
|---|---|---|
| `io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT` | compileOnly | 服务端 API |
| `Slimefun4:2025.1` (jitpack) | compileOnly | 核心前置 |
| `FastAsyncWorldEdit-Core/-Bukkit:2.15.0` | compileOnly | 世界编辑 / schematic |
| `dough-api:1.0.2` | implementation | Slimefun 工具库（CustomItemStack、物品工具），会被 shade |
| `InfinityLib:1.3.10` | implementation | 被 shade 重定位 |
| `InfinityExpansion` (`lib/IE.jar`) | 本地 fileTree | **改造版**，放本地 `lib/` |
| `GeneticChickengineering` (`lib/GC.jar`) | 本地 fileTree | 软前置，运行时按需 |
| `EliteMobs` (`lib/EliteMobs.jar`) | 本地 fileTree | 软前置，运行时按需 |
| `lombok:1.18.48` | annotationProcessor | 编译期注解（≥1.18.48 才兼容 JDK 25+ 的 javac） |

> `lib/` 下三个本地 jar 必须随仓库提交，否则 `./gradlew build` 会失败。改版后记得更新 `lib/` 与版本号。

> 跨版本兼容：改过名的 Bukkit 常量（Particle.DUST、PotionEffectType.STRENGTH/RESISTANCE 等）用 Slimefun 的 `VersionedParticle` / `VersionedPotionEffectType`；InventoryView（1.21 类改接口）一律走 `util/InventoryViewCompat` 反射封装，禁止直连方法引用。

---

## 3. 目录结构与职责

```
src/main/java/cn/zimzaza4/slimefunzt/
├─ SlimefunZT.java          # 主类，生命周期、配置初始化、虚空世界、schematic 加载
├─ lists/
│  └─ Items.java            # 所有 ItemGroup（分类）与 SlimefunItemStack（物品定义）的常量池
├─ tasks/
│  ├─ RegSFItem.java        # 注册全部「物品/装备/水晶」（enable 时调用）
│  └─ RegSFMachine.java     # 注册全部「机器」（enable 时调用；含 GC 条件注册）
├─ items/                   # 普通物品类：IEItem、Weapon、ElectricAxe、gear/*、material/*
├─ machines/                # 机器类：各种自动合成机、Antier（激光防御）、虚空系列…
│  └─ ie/NewSingConer.java  # 奇点构造器（InfinityExpansion 风格）
├─ listeners/               # ClickMac、EliteMobD（有 EliteMobs）、NormalMobD（无时回退）
├─ World/                   # VoidWorld(ChunkGenerator)、VoidPopulator、VoidWorldDamage
└─ util/                    # SingCreater、SchematicUtil、RecipeTypes、SkUtils、PartLoreBuilder、BuffCheck
src/main/resources/
├─ plugin.yml               # 插件元信息（depend / softdepend / loadbefore）
├─ config.yml              # 默认配置（debug-mode / auto-update / enable-void-world / void-world）
└─ *.schem                  # 7 个 FAWE schematic：void_ring / void_tree(×3) / stone_natural(×3)
```

**注册顺序（在 `SlimefunZT.enable()` 中固定）**：
`setupConfig()` → `RegSFMachine.run()` → `RegSFItem.run()` →（可选）建虚空世界 → 按是否装 EliteMobs 注册 `EliteMobD` 或 `NormalMobD` → 注册 `ClickMac`。

---

## 4. 约定（改代码前必看）

1. **分类体系**：所有物品挂在同一个 `NestedItemGroup Main_Cate`（显示名 `&c精英之魂`）下的多个 `SubItemGroup`：
   `Cate`(机器) / `MatCate`(材料) / `crystal`(强化) / `ToolCate`(工具) / `WeaponCate`(武器锻造) / `IE`(无限) / `NB`(新板块)。
   新增物品时从 `Items.java` 里选对分组，不要新建顶层分类。

2. **物品定义集中在 `Items.java`**：新物品的 `SlimefunItemStack` 常量大概率应加在这里，再在 `RegSFItem` / `RegSFMachine` 里 `register()`。注册统一用 `.register(SlimefunZT.getInstance())`。

3. **物品 ID 命名**：大多以 `ZIM_` 前缀；`SlimefunItemStack` 第一个字符串参数就是 SF 内部 ID（会进存档，改名/改大小写会丢已有机器的数据，**不要随意改**）。

4. **配方用 `RecipeType`**：自定义配方类型在 `util/RecipeTypes.java`（`KillEliteMobs`、`KillBossMobs`、`SoulCraft`、`Natural` 等）。`SkUtils.regitem(...)` 是封装好的古祭坛注册助手。

5. **中文 lore**：物品名称/描述用中文 + 颜色码（`&` 前缀），保持和现有风格一致。

6. **条件依赖**：用到 EliteMobs / GeneticChickengineering 的功能，运行时用 `Bukkit.getPluginManager().getPlugin("...") != null` 判断，**不要**在编译期 hard-depend。

7. **虚空世界 / schematic**：schematic 资源在 `enable-void-world: true` 时从 jar 解压到数据目录再 `SchematicUtil.LoadSchmatic` 读成 `Clipboard`；改世界结构要改 `World/` 与对应 `.schem`。

---

## 5. 常见任务怎么做

- **加一个新物品**：在 `Items.java` 加 `SlimefunItemStack` 常量 → 在 `RegSFItem.run()` 里 `new SlimefunItem(group, item, RecipeType.X, recipe).register(instance)`。
- **加一台新机器**：继承合适的 SF 基类（如 `AContainer` / 自定义 `SlimefunItem`）→ 在 `RegSFMachine.run()` 注册；带产能/耗电的机器用 `.setCapacity()/.setEnergyConsumption()/.setProcessingSpeed()`。
- **加新配方类型**：在 `util/RecipeTypes.java` 定义，再在注册处引用。
- **加新分类**：尽量用现有 `SubItemGroup`；必须新建时改 `Items.java` 并在注册处传入。

---

## 6. 已知坑 / 注意点

- `SlimefunZT.java` 里有未使用字段/被注释掉的大段代码（`Instance`/`inst`/`void_world`/`isFAWE`/`isDebug`、旧 `tick` 实现）。新增代码前先确认哪个是活路径，**别照着死代码学**。
- `minimize()`：若把某个依赖类从注册调用链上"看起来"拿掉了，但运行时仍需要，会被裁掉导致 `NoClassDefFoundError`。
- **区块生成阶段禁止用 FAWE EditSession 写世界**：主线程同步生成时每 chunk 数万次 setBlock 会卡死启动（选出生点阶段），生成器必须走 `ChunkData` 缓冲区；FAWE 只留给 populator 贴 schematic。
- `README.md` 严重过时（还叫 Slimefun-SCrafter、前置描述不全），**以 `plugin.yml` + `build.gradle.kts` 为准**。
- 本地 jar（IE/GC/EliteMobs）是**改造/特定版本**，升级 SF 或 IE 时务必同步替换并本地测过再提交。
- **提交权归用户**：AI 只把工作区改到可通过验收的状态，不要自行 `git commit/push`。

---

## 7. 本地验证建议

1. `./gradlew clean build` 必须成功产出 jar。
2. `./gradlew runServer` 或把 jar 丢进带 Slimefun4 + InfinityExpansion(改造版) + FAWE +（可选）EliteMobs/GC 的服务端 `plugins/` 目录，启动看无报错、物品进分类、机器能注册。
3. 改了虚空世界/schematic，要实际进 `world_void` 验证生成与摆放。
