# Xposed框架选择指南

## 当前主流框架对比（2026年）

### ✅ LSPosed（强烈推荐）

**官网**: https://github.com/LSPosed/LSPosed

**优点**:
- ✅ 持续维护中（最活跃）
- ✅ 支持 Android 8.0 - 14+
- ✅ 基于 Magisk Zygisk/Riru，更安全
- ✅ 完全兼容 Xposed API
- ✅ 支持作用域隔离（只Hook指定应用）
- ✅ 性能优秀，稳定性高

**安装要求**:
- Android 8.0+
- Magisk 24.0+
- Zygisk 或 Riru 模块

**安装步骤**:
```bash
# 1. 安装Magisk
# 2. 在Magisk中启用Zygisk
#    Magisk设置 → Zygisk → 启用 → 重启

# 3. 下载LSPosed
#    https://github.com/LSPosed/LSPosed/releases
#    选择: LSPosed-v1.x.x-xxxxx-zygisk-release.zip

# 4. 在Magisk中刷入
#    Magisk → 模块 → 从本地安装 → 选择zip → 重启

# 5. 打开LSPosed Manager（会自动出现）
```

---

### ⚠️ EdXposed（已停止维护）

**状态**: 2021年停止更新

**问题**:
- ❌ 不支持 Android 12+
- ❌ 已停止维护
- ❌ 存在兼容性问题

**不推荐使用**

---

### ⚠️ 原生 Xposed（已停止维护）

**状态**: 2018年停止更新

**问题**:
- ❌ 只支持到 Android 8.1
- ❌ 需要刷入系统（风险高）
- ❌ 已完全停止维护

**不推荐使用**

---

### 🔄 TaiChi（太极）- 免Root方案

**官网**: https://taichi.cool

**优点**:
- ✅ 免Root（部分功能）
- ✅ 支持 Android 5.0+
- ✅ 安装简单

**缺点**:
- ❌ 免Root模式功能受限
- ❌ 需要重新打包目标应用
- ❌ 部分应用检测后无法使用

**适用场景**: 无法Root的设备，且只需Hook少数应用

---

## 我们的模块配置（已适配LSPosed）

### 当前配置

```gradle
// app/build.gradle
dependencies {
    // Xposed API（LSPosed完全兼容）
    compileOnly 'de.robv.android.xposed:api:82'
    compileOnly 'de.robv.android.xposed:api:82:sources'
}
```

```xml
<!-- AndroidManifest.xml -->
<meta-data
    android:name="xposedmodule"
    android:value="true" />
<meta-data
    android:name="xposedminversion"
    android:value="82" />
```

**这些配置同时兼容**:
- ✅ LSPosed（推荐）
- ✅ EdXposed（如果还在用）
- ✅ 原生 Xposed（如果系统支持）

---

## LSPosed 安装教程（详细版）

### 前置条件

1. **已Root的设备**
   - 使用 Magisk Root

2. **Magisk 版本**
   - 建议 Magisk 24.0 或更高

### 安装步骤

#### 方法1: Zygisk模式（推荐，Android 8.0+）

```bash
# 步骤1: 启用Zygisk
# 打开 Magisk → 设置 → Zygisk → 启用 → 重启

# 步骤2: 下载LSPosed
# https://github.com/LSPosed/LSPosed/releases
# 文件名: LSPosed-v1.x.x-xxxxx-zygisk-release.zip

# 步骤3: 在Magisk中安装
# Magisk → 模块 → 从本地安装 → 选择zip文件 → 重启

# 步骤4: 安装LSPosed Manager
# 重启后会自动出现"LSPosed"应用图标
# 如果没有，重新安装一次模块
```

#### 方法2: Riru模式（旧设备，Android 8-11）

```bash
# 步骤1: 安装Riru
# 下载: https://github.com/RikkaApps/Riru/releases
# Magisk → 模块 → 安装 Riru-v26.x.x.zip → 重启

# 步骤2: 安装LSPosed
# 下载: LSPosed-v1.x.x-xxxxx-riru-release.zip
# Magisk → 模块 → 安装 → 重启

# 步骤3: 打开LSPosed Manager
```

### 验证安装成功

```bash
# 方法1: 查看Magisk模块列表
# Magisk → 模块 → 看到"LSPosed"且已启用

# 方法2: ADB检查
adb shell su -c "ls /data/adb/lspd"

# 方法3: 打开LSPosed Manager
# 应用列表中有"LSPosed"图标
# 打开后能看到"LSPosed框架 已激活"
```

---

## 使用我们的模块

### 1. 编译模块

```bash
cd d:\wg\NetworkHookModule
gradlew.bat assembleDebug
```

### 2. 安装到手机

```bash
adb install app\build\outputs\apk\debug\app-debug.apk
```

### 3. 在LSPosed中激活

```
LSPosed Manager
  ├─ 模块
  │   └─ ☑ NetworkHook Module (勾选启用)
  │
  ├─ 点击"NetworkHook Module"
  │   ├─ 作用域
  │   │   └─ ➕ 添加目标应用
  │   │       例如: com.tencent.mm (微信)
  │   │
  │   └─ 保存
  │
  └─ 强制停止目标应用并重启
```

### 4. 查看日志

```bash
# LSPosed Manager → 日志 → 筛选"NetworkHook"

# 或使用ADB
adb logcat -s NetworkHook:V
```

---

## LSPosed vs 原生Xposed 区别

| 特性 | 原生Xposed | LSPosed |
|------|-----------|---------|
| 支持系统 | Android 5-8.1 | Android 8.0-14+ |
| 安装方式 | 刷入系统 | Magisk模块 |
| 安全性 | 较低（修改系统） | 高（隔离） |
| 作用域 | 全局Hook | 可选作用域 |
| 更新维护 | ❌ 已停止 | ✅ 活跃 |
| API兼容 | Xposed API | ✅ 完全兼容 |
| 性能 | 一般 | 优秀 |

---

## 代码兼容性说明

### ✅ 我们的代码无需修改

```java
// 这些API在LSPosed中完全相同
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;

// 使用方式完全一致
XposedHelpers.findAndHookMethod(...);
XposedHelpers.callMethod(...);
XposedBridge.log(...);
```

### LSPosed特有功能（可选）

```java
// 1. 获取模块资源
Resources modRes = XposedBridge.getModuleResources("/data/app/...");

// 2. 共享配置（需要在AndroidManifest中声明）
XSharedPreferences prefs = new XSharedPreferences(BuildConfig.APPLICATION_ID);

// 3. Hook系统服务
XposedHelpers.findAndHookMethod(
    "android.app.ActivityManagerService",
    lpparam.classLoader,
    "methodName",
    ...
);
```

---

## 常见问题

### Q: 我的设备已安装EdXposed，需要换吗？

**A**: 如果系统是Android 11及以下，EdXposed还能用，但建议升级到LSPosed以获得更好的稳定性。

**迁移步骤**:
```
1. 在Magisk中禁用EdXposed模块
2. 重启手机
3. 安装LSPosed模块
4. 重启手机
5. 在LSPosed中重新激活所有Xposed模块
```

### Q: LSPosed和原生Xposed可以共存吗？

**A**: 不能。同一时间只能使用一个Xposed框架。

### Q: 我的模块在LSPosed中不工作？

**检查清单**:
```
✓ LSPosed框架已激活（打开Manager查看）
✓ 模块已在LSPosed中勾选启用
✓ 已添加正确的作用域（目标应用）
✓ 目标应用已完全重启
✓ 检查Logcat是否有错误
```

### Q: 如何检查LSPosed是否正常工作？

```bash
# 方法1: 打开LSPosed Manager
# 顶部应显示"LSPosed 已激活"

# 方法2: ADB命令
adb shell su -c "ls /data/adb/lspd"
# 应该能看到文件列表

# 方法3: 安装测试模块
# 安装任何Xposed模块，看是否能正常Hook
```

---

## 推荐配置

### 1. Magisk + LSPosed (Zygisk)

**适用**: Android 8.0+ 所有设备

**优点**: 最新、最稳定、性能最好

**缺点**: 需要Root

### 2. TaiChi（太极）免Root

**适用**: 无法Root的设备

**优点**: 免Root，安装简单

**缺点**: 功能受限，需要重打包应用

---

## 总结

🎯 **2026年最佳选择**:
- **LSPosed (Zygisk模式)** - 适用于所有已Root设备
- 我们的模块已完全兼容LSPosed
- 无需修改任何代码
- 只需按照上述步骤安装LSPosed框架即可

📱 **无Root设备**:
- 使用TaiChi（太极）
- 功能会受限，但基本Hook可用

⚠️ **不推荐**:
- ❌ 原生Xposed（已停止维护）
- ❌ EdXposed（不支持新系统）

---

有任何LSPosed安装或使用问题，随时问我！
