# SlimefunZT

一个 Slimefun4 附属（addon）。原作者 [zimzaza4](https://github.com/zimzaza4)，现由 [balugaq](https://github.com/balugaq) 维护。

以「精英怪掉落物 → 灵魂材料 → 无尽/奇点」为主线：强化水晶（速度/抗性/力量/生命回复 4 系 × 3 级）、多台自动合成机器（金/碳/灵魂/铸锭/糖/筛矿/装备锻造等）、激光防御塔（Antier）、自定义「虚空世界」（`world_void`，含虚空树与天然石头建筑摆放）。

## 前置

| 插件 | 必需 |
| --- | --- |
| [Slimefun4](https://github.com/SlimefunGuguProject/Slimefun4) | 必需 |
| [InfinityExpansion](https://github.com/SlimefunGuguProject/InfinityExpansion)（**改造版**，随插件发布） | 必需 |
| [FastAsyncWorldEdit](https://github.com/IntellectualSites/FastAsyncWorldEdit) | 必需（虚空世界生成用） |
| [EliteMobs](https://www.magmaguy.com/) | 软前置（精英怪掉落；未装时回退普通怪掉落） |
| [GeneticChickengineering](https://github.com/Slotterleet/GeneticChickengineering) | 软前置（按需注册部分内容） |

## 安装

1. 服务端：Paper 1.21+（Java 21+）。
2. 把本插件 jar 与上表「必需」插件放进 `plugins/`。
3. `config.yml` 里 `enable-void-world: true` 可开关虚空世界。

## 构建

```bash
./gradlew clean build   # 产出 build/libs/[sf][需要精英怪]SlimefunZT v2.0.jar
./gradlew runServer     # 本地起 26.3 测试服（调试端口 5001）
```

`lib/` 下的 IE/GC/EliteMobs 本地 jar 是改造/特定版本，必须随源码一起获取，否则无法编译。

## 兼容性

- 编译目标 Java 21，API 级别 1.21。
- 改过名的 Bukkit 常量经 Slimefun 的 `VersionedParticle` / `VersionedPotionEffectType` 走版本兼容层。
- `InventoryView`（1.21 由类改为接口）相关调用统一走 `util/InventoryViewCompat` 反射封装，保证跨 1.21 前后版本运行。

## 反馈

问题请提交到 [Issues](https://github.com/balugaq/SlimefunZT/issues)。

## 许可

沿用上游项目的原有许可。
