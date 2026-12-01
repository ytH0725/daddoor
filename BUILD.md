# daddoor — 按门 3 秒开（Forge 1.20.1）

右键门 → 屏幕中心出现黑色圆环 → 3 秒内被黄色逐格填满 → 门打开。
离开门 6 格以上会自动取消。潜行右键同样走 3 秒（没有绕过）。

## 环境要求

| 组件 | 版本 |
|---|---|
| JDK | **17**（Gradle 8.1.1 不支持 21/25） |
| Gradle | **8.1.1**（已带 wrapper 时可省略） |
| ForgeGradle | 6.0.20（工程已配好） |
| Minecraft | 1.20.1 |
| Forge | 47.4.29 |

## 构建

```bash
unzip daddoor-source.zip -d doorchannel
cd doorchannel

export JAVA_HOME=/path/to/jdk-17        # Windows: set JAVA_HOME=C:\path\to\jdk-17

gradle build --no-daemon --no-configuration-cache
```

产物：

```
build/libs/daddoor-1.0.0.jar
```

> 如果 `gradle` 不在 PATH，先下 `https://services.gradle.org/distributions/gradle-8.1.1-bin.zip`，
> 解压后用 `gradle-8.1.1/bin/gradle` 代替上面的 `gradle`。

## 装进客户端

把 `daddoor-1.0.0.jar` 丢进：

```
.minecraft/versions/<你的实例>/mods/
```

## 装进服务端（如果开服）

同一个 jar 放进服务端的 `mods/`，服务端侧只需要 `Net` 的包处理逻辑，会自动生效。

## 已知注意点

- 第 4 步 `compileJava` 前 ForgeGradle 会反编译整个 Minecraft，**第一次构建 5–10 分钟**，之后有缓存会快
- 如果报 `Could not find ..._mapped_official_1.20.1`，说明反编译产物没生成，删掉 `.gradle` 和 `~/.gradle/caches/forge_gradle` 重跑
- 如果报 `ReadOnlyFileSystemException`，通常是杀软拦截了 jar 写入，把工作目录加白名单

## 代码结构

```
src/main/java/com/dad/door/
├── DoorChannelMod.java   入口：注册网络通道，客户端事件
├── Net.java              网络包：客户端→服务端请求开门，服务端校验 6 格距离
└── ClientHandler.java    右键拦截、60 tick 计时、屏幕中心画环
```

## 可调参数

`ClientHandler.java` 顶部：

```java
private static final int TOTAL_TICKS = 60;   // 3 秒 = 60 tick，改这个调时长
private static final int RADIUS = 46;        // 圆环半径（像素）
```

颜色在 `onRender` 里：`0xFF0B0B0B` 是黑底，`0xFFFFC21E` 是黄色填充。
