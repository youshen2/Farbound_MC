# 远境 · Farbound

**地名使用 HarmonyOS Sans SC Black**  ·  Copyright 2021 Huawei Device Co., Ltd.

当你走近村庄、第一次踏入新的生物群系时，进行终末地同款雷霆大字的显示。

## 安装

在 Minecraft Java 版安装 Fabric Loader 0.18.4 或更新版本。将与游戏版本完全一致的一个 JAR 放进该实例的 `mods` 文件夹。

| 游戏版本 | 运行时 | 文件示例 |
| --- | --- | --- |
| 1.21、1.21.1 至 1.21.11 | Java 21 | `farbound-1.0.0+mc1.21.1.jar` |
| 26.1、26.1.1、26.1.2 | Java 25 | `farbound-1.0.0+mc26.1.jar` |

## 触发方式

- 第一人称步行跨过群系边界，稳定停留约一秒并继续移动时，会发现新地形。支持 64 种原版地形，完整名称见 [地名表](src/main/resources/assets/farbound/places.txt)。
- 村庄优先显示。玩家走到距钟约 52 格内，客户端会在已加载的区块中寻找附近的床，按所在地形显示平原、沙漠、雪原、草原或林间村庄。住宅分散、钟被破坏、服务器隐藏方块实体时可能漏判。人工搭建的聚落也可能触发。

## 其他模组和数据包的群系

进入具有独立注册名的群系时，远境会自动读取客户端提供的群系 ID。来自不同命名空间的同名群系分别记录。
地形生成器如果沿用原版群系 ID，就沿用该群系的地名。

以 `terralith:highlands` 为例，客户端通过 `biome.terralith.highlands` 查找当前语言的译文。
装有对应中文语言包时可以显示「高地」。缺少可用译文时自动将路径整理成「Highlands」。

嵌套路径也支持，例如 `terralith:cave/ice_caves` 会查找 `biome.terralith.cave.ice_caves`。

## 游戏内设置与模组兼容

安装 Mod Menu 后，在模组列表里选中「远境 · Farbound」，点击设置按钮。也可以在「选项 → 控制 → 按键绑定 → 杂项」中为「打开远境设置」指定按键，进入世界后按该键打开。快捷键默认未绑定。

点击「保存」立即应用并写入 `config/farbound.properties`。「恢复默认」需要再点「保存」才会生效。按 Esc 或点击「取消」会放弃本次修改。手动编辑配置文件后，重启游戏即可加载。

| 选项 | 默认值 | 用途 |
| --- | --- | --- |
| `enabled` | true | 总开关 |
| `camera` | true | 使用自由视角、回放或其他镜头模组时，可设为 false 只显示地名 |
| `hideHotbar` | true | 演出期间隐藏原版准星和快捷栏区域，依赖这些绘制回调的 HUD 可设为 false |
| `terrain` | true | 发现生物群系 |
| `villages` | true | 发现村庄 |
| `cooldownSeconds` | 45 | 地形及连续村庄提示的冷却秒数，范围 0 到 3600。发现村庄可提前结束地形冷却 |

资源包可以覆盖 `assets/farbound/textures/title/<地名键>.png`。
模组群系可使用 `assets/farbound/textures/title/<命名空间>/<路径>.png`。
覆盖图建议使用 2048 × 512 的透明 PNG。

## 构建与录制

使用 JDK 25 运行 Gradle，构建 1.21 系列时还需要本地 JDK 21。

```sh
./gradlew build -Pmc=1.21.1
./gradlew build -Pmc=26.1
./tools/build-all.sh
```
