# INF 的 Maestro 真机测试

示例页面位于「工具 → 当前 Activity 检测」。Maestro 通过 Android 的无障碍节点读取 Compose 文本，用已安装的 APK 就可以运行，无需添加 Gradle 依赖。

## 准备

1. 使用 JDK 17 或更高版本，按 [Maestro CLI 安装指南](https://docs.maestro.dev/maestro-cli/how-to-install-maestro-cli) 配置命令行。本例在 CLI 2.14.0、Android 16 的 MEIZU 20 上验证过。
2. 打开 USB 调试，解锁设备。运行 `adb devices -l`，确认目标设备状态为 `device`。如果还没安装 INF，在项目根目录执行 `./gradlew :app:installDebug`。
3. 如果需要跑完四种组合，先在 INF 的「工具 → 当前 Activity 检测」中授予「悬浮窗」和「使用情况访问」两项特殊权限。测试前关闭悬浮窗。

如果本机已在项目的 `build/maestro-cli` 中解压 CLI，可在项目根目录执行以下命令。该目录不进 Git，清理后可改用上面的安装指南。

```sh
export PATH="$PWD/build/maestro-cli/maestro/bin:$PATH"
maestro --version
```

## 一次验证四种权限组合

在项目根目录运行以下命令。连接多台设备时，在脚本名后加上目标设备序列号。

```sh
./.maestro/test-activity-detect.sh
```

| 悬浮窗权限 | 使用情况访问权限 | 第一个按钮 | 第二个按钮 | 开启悬浮窗显示 |
| --- | --- | --- | --- | --- |
| 关 | 关 | 去开启悬浮窗权限 | 去开启使用情况访问权限 | 禁用 |
| 开 | 关 | 悬浮窗权限已开启 | 去开启使用情况访问权限 | 禁用 |
| 关 | 开 | 去开启悬浮窗权限 | 使用情况访问权限已开启 | 禁用 |
| 开 | 开 | 悬浮窗权限已开启 | 使用情况访问权限已开启 | 可用，验证开启、检测结果和关闭 |

脚本用 ADB 临时切换当前 Android 用户下 INF 的 `SYSTEM_ALERT_WINDOW` 和 `GET_USAGE_STATS`，每种组合都重新启动 INF。前三种组合共用 [未授权用例](subflows/activity-detect-blocked.yaml)，同时检查两个权限入口没有被禁用。Compose 的文字节点即使在按钮禁用时也可能显示为可用，所以第三个按钮用 `containsChild` 定位父控件并检查 `enabled`。

脚本只收回原本已开启的权限，跳过需要新增授权的组合。正常结束、断言失败或按 Ctrl+C 时会尝试恢复原授权。运行期间保持 USB 连接，若意外断开，请在系统设置中核对授权并重新进入页面。测试会重启应用，结束时悬浮窗关闭。

## 单独运行已授权用例

以下命令适用于只连接一台设备的情况。多台设备时，在 `maestro` 和 `test` 之间加上 `--device <设备序列号>`。

**从当前页面检查**。保持检测页在前台，运行这条命令。它只检查标题、两项权限和「开启悬浮窗显示」按钮，不重启应用。

```sh
maestro test .maestro/subflows/activity-detect-ready.yaml
```

**从首页验证悬浮窗**。可从任意页面开始。用例会重启 INF，保留应用数据，点击「工具 → 当前 Activity 检测」，复用上面的检查，再开启悬浮窗、核对包名和 Activity，最后关闭悬浮窗并确认结果消失。

```sh
maestro test .maestro/activity-detect.yaml
```

## 为什么这样写

- `appId` 指定应用。只检查当前页面时，省略 `launchApp` 即可。完整流程重新进入工具页，是因为 [检测逻辑](../app/src/main/java/com/josense/inf/tools/activitydetect/LatestResumedActivityDetect.kt) 只查询最近 60 秒的 Activity 恢复事件。
- [页面](../app/src/main/java/com/josense/inf/tools/activitydetect/ActivityDetectPage.kt) 用本地状态切换按钮文案。单看按钮无法确认服务是否正常，所以用例还检查悬浮窗实际输出，用 `\s+` 匹配包名与 Activity 之间的换行。
- 如果用例找不到控件，先用 `maestro hierarchy` 查看当前可见文本，再对照 `tapOn` 和 `assertVisible`。若标题匹配但权限断言失败，先检查系统授权。若流程中断后悬浮窗仍在，回到检测页点击「关闭悬浮窗显示」。
