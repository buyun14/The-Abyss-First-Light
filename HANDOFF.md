# The Abyss First Light 开发交接

2026-12-29 · main · Minecraft 26.3 · Java 25 · Gradle 9.7.1 · Fabric / NeoForge

## 从这里继续

用户希望按批次改善代码规范、模组兼容性和可配置性。前三批已完成，**第四批配置治理尚未开始**。工作从 `b829879` 开始，在本地 main 提交，未推送。先执行 `git status -sb`，如工作区有 AGENTS.md 请先阅读。保留用户新改动，按 Conventional Commits 小步提交。

下一步打开 `common/src/main/java/net/yezon/theabyss/configuration/ConfigConfiguration.java`，搜索以下字段及配置键。初审只查到定义和翻译，尚未发现运行时读取。

| 字段与旧键 | 默认值 | 建议验证 |
|---|---|---|
| PARTICLE_SET / PotatoParticles | false | 先做这一项。追踪客户端粒子生成和服务端发包路径。只减少装饰粒子，保留攻击预警，比较开关前后的粒子数。 |
| SHADER_SET / PotatoShaders | false | 检查 client/fx/ScreenFx.java 的效果选择及 ColoredLight 的后台计算，验证关闭与恢复效果，不改变玩家的原版设置。 |
| OREGEN_SET / OreRarity | 10.0 | 核对 data/theabyss/worldgen/placed_feature 和 FabricBiomeModifiers 的注册时机，验证同种子新生成区块。 |
| STRUCTURE_SET / StructureGen | 15.0 | 先区分结构集和地物。确认哪些规则可由数据包覆盖，哪些需要重启，避免重载时重复注册。 |

现有文件名为 `ta_theotherside.toml`，Fabric 用 COMMON，NeoForge 用 LOCAL。保留原键、默认行为与旧配置兼容，区分客户端视觉选项和服务端规则。世界生成优先数据包，避免直接改写既有区块。若决定弃用旧键，先说明迁移方式。每批改动后验证两端，向用户说明实际测试边界。

## 已完成的提交

- `72b8178` 隔离每次开服的延迟队列，停服清除 AbyssEchoes 状态。延迟 0 和 1 保持同刻执行。引入 5 个 JUnit 回归测试。
- `d4f7786` 调试工具移入 common/src/dev/java，接入 Fabric check 和 NeoForge devtest。保留协议 1 的 AbilDebugMessage 空通道。checkReleaseIsolation 检查发布包，已用故意混入调试类的临时 JAR 验证拦截。
- `6b10e9d` Fabric 接入原生 addAlias，修正两个墙牌物品目标。RegistryAliasCheck 在开发环境验证 25 个方块、29 个物品、2 个实体的注册表 NBT 解码和规范 ID 写回。
- `d0ffbc9` 用原版 COMPOSTABLE_LOW 恢复两种植物的 30% 堆肥设置，清除失效的 NeoForge 数据表警告。

## 验证和限制

在项目根目录执行。离线依赖不足时去掉 --offline。仓库中的 gradlew 没有可执行位。

```bash
bash gradlew --offline --console=plain --max-workers=4 :common:check :fabric:build :neoforge:build
git diff --check
```

上述构建已通过，包含 common 测试、中文校验、两端开发代码编译和正式 JAR 隔离检查。运行时测试另行执行，构建不会自动启动游戏。

- Fabric 的 `:fabric:runCheckServer` 本次通过临时 Gradle 初始化脚本追加游戏参数 `--initSettings`，只做初始化，未进入世界。核对日志标记 `[ABYSS-CHECK] registry alias round trips passed` 和启动错误，不能仅看 Gradle 退出码。检查必须在通用注册结束后运行。
- NeoForge 用 `:neoforge:runDevTestServer`，在独立目录绑定回环地址和临时端口，别名检查、Mixin 服务端审计、新世界保存和重开均通过。等日志出现 Done 后再发送 stop。NeoForge 的 --initSettings 会跳过模组加载，常规 runCheckServer 不加载 devtest。
- 未验证真实历史存档升级、同一游戏进程切档、客户端画面和第三方整合包。旧档验证只用副本。注册表往返成功不保证所有历史 NBT 都能迁移。
- 初审材料在原工作区的 `docs/review-2026-12-29/`，含报告、编译器警告和配方差异 CSV。该目录被 Git 忽略，换机器可能没有。报告记录的是修复前基线，以上提交优先。

## 后续待办

1. 工作站与 JEI 统一能源匹配、支付和研究门槛。检查 StationRecipes、StationEnergy、CrystalResearch、菜单、方块实体和自动化接口。默认 12 个灌注与 8 个切割配方掩盖了硬编码能源的差异。
2. 原版 114 个同 ID 配方中 111 个仅替换木棍为 #c:rods/wooden。先试火把、木镐、围栏，验证混合材料与重复匹配。另三项弓、箱子、木棍有特殊排除规则。
3. 排查 Fabric 直接扫描包内世界生成规则、嵌套方块掉落捕获、第三方生物受深渊难度影响、SetMiniBossEvents 中 elder_lvl_x 与注册名 elder 不一致。
4. 先做性能基线再改队列扫描和渲染。初审去重警告 186 条，优先处理泛型和共用提示逻辑。避免批量改外部 ID、存档字段及网络键。
