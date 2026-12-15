# misaka Mod

一个面向 Minecraft 26.3（Fabric）的辅助模组，提供额外装备栏、药水/不死图腾堆叠上限调整、一键整理、Shift 拖拽快速移动和准星容器预览等功能。

当前版本：`2.0.0`，许可证：`MIT`。

## 文档

- [模组内容与使用说明](MOD_CONTENT.md)
- [更新日志](CHANGELOG.md)
- [26.2 → 26.3 升级说明](升级说明-26.2到26.3.md)

## 环境要求

- Minecraft `26.3`
- Fabric Loader `0.19.5` 及以上
- Fabric API
- Java `25` 及以上

联机使用容器预览、统一配置等功能时，服务端也需要安装同一版本的模组。

## 构建

项目开发环境使用 JDK 26。构建命令：

```bash
./gradlew build
```

Windows 下使用：

```bat
gradlew.bat build
```

构建产物位于 `build/libs/`。

## 许可证

本项目基于 MIT 许可证发布，详见 [LICENSE](LICENSE)。
