# 模块使用说明

## ⚡ 快速开始（基于LSPosed）

### 系统要求
- ✅ Android 8.0+
- ✅ 已安装 Magisk
- ✅ 已安装 LSPosed 框架

**没有安装LSPosed？** → 查看 [LSPOSED_GUIDE.md](LSPOSED_GUIDE.md)

---

## 📦 编译安装

### Windows
```batch
cd NetworkHookModule
gradlew.bat assembleDebug
adb install app\build\outputs\apk\debug\app-debug.apk
```

### Linux/Mac
```bash
cd NetworkHookModule
./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

---

## 🔧 配置模块

### 1. 修改目标应用

编辑 `NetworkHookModule.java` 第18行：

```java
// 监控单个应用（推荐）
String targetPackage = "com.tencent.mm";  // 微信

// 常用应用包名：
// com.tencent.mm              - 微信
// com.tencent.mobileqq        - QQ
// com.eg.android.AlipayGphone - 支付宝
// com.taobao.taobao           - 淘宝
// com.jingdong.app.mall       - 京东

// 留空则监控所有应用（不推荐，影响性能）
String targetPackage = "";
```

### 2. 在LSPosed中激活

```
1. 打开 LSPosed Manager
2. 进入"模块"页面
3. 勾选 ☑ NetworkHook Module
4. 点击模块名称进入详情
5. 点击"作用域"
6. 添加目标应用（如：微信）
7. 保存并退出
8. 完全关闭目标应用
9. 重新打开目标应用
```

---

## 📊 查看抓取的数据

### 方法1: LSPosed日志（推荐）

```
LSPosed Manager → 日志 → 筛选"NetworkHook"
```

### 方法2: ADB Logcat

```bash
# 实时查看
adb logcat -s NetworkHook:V

# 保存到文件
adb logcat -s NetworkHook:V > network_logs.txt

# 清空后查看
adb logcat -c && adb logcat -s NetworkHook:V

# Windows PowerShell
adb logcat -s NetworkHook:V | Out-File -Encoding utf8 network_logs.txt
```

---

## 📝 日志示例

```
NetworkHook: 开始Hook应用 com.example.app

========== HTTP 请求 ==========
URL: https://api.example.com/v1/user/profile
方法: GET
请求头:
  Accept: [application/json]
  Authorization: [Bearer eyJhbGc...]
  User-Agent: [Android/12]

========== HTTP 响应 ==========
状态码: 200
Content-Type: application/json
响应头:
  Server: [nginx/1.18.0]
  Date: [Wed, 29 Jan 2026 12:00:00 GMT]

========== OkHttp 请求 ==========
URL: https://api.example.com/v1/posts
方法: POST
请求头:
  Content-Type: [application/json; charset=utf-8]
```

---

## 🎯 功能模块

### 1. 网络监控模块（NetworkHookModule.java）

**功能**:
- ✅ 监控 HttpURLConnection 请求
- ✅ 监控 OkHttp3 请求
- ✅ 显示请求URL、方法、请求头
- ✅ 显示响应状态码、响应头

**使用**: 默认启用

**入口配置**:
```
xposed_init → com.networkhook.module.NetworkHookModule
```

---

### 2. 功能调用模块（FunctionCallModule.java）

**功能**:
- ✅ 主动调用应用的方法
- ✅ 获取/修改应用数据
- ✅ 自动化操作（自动登录、自动签到等）
- ✅ 模拟用户操作

**切换到此模块**:

编辑 `assets/xposed_init`：
```
com.networkhook.module.FunctionCallModule
```

**文档**: 查看 [FUNCTION_CALL_GUIDE.md](FUNCTION_CALL_GUIDE.md)

---

## 🛠️ 开发自己的功能

### 创建新的Hook类

```java
package com.networkhook.module;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MyCustomHook implements IXposedHookLoadPackage {

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        // 只Hook指定应用
        if (!lpparam.packageName.equals("com.example.targetapp")) {
            return;
        }

        XposedBridge.log("MyHook: 开始Hook " + lpparam.packageName);

        // Hook某个方法
        XposedHelpers.findAndHookMethod(
            "com.example.targetapp.SomeClass",
            lpparam.classLoader,
            "someMethod",
            String.class,  // 参数类型
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    XposedBridge.log("方法被调用，参数: " + param.args[0]);
                }

                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    XposedBridge.log("方法返回: " + param.getResult());
                }
            }
        );
    }
}
```

### 注册新的Hook类

编辑 `assets/xposed_init`：
```
com.networkhook.module.MyCustomHook
```

---

## 📚 相关文档

| 文档 | 说明 |
|------|------|
| [README.md](README.md) | 项目总体说明 |
| [QUICKSTART.md](QUICKSTART.md) | 快速开始指南 |
| [LSPOSED_GUIDE.md](LSPOSED_GUIDE.md) | LSPosed框架安装教程 |
| [FUNCTION_CALL_GUIDE.md](FUNCTION_CALL_GUIDE.md) | 调用应用功能教程 |

---

## ❓ 常见问题

### Q: 模块不生效？

**检查清单**:
```
✓ LSPosed Manager显示"已激活"
✓ 模块已在"模块"列表中勾选
✓ 已添加目标应用到"作用域"
✓ 目标应用已完全重启（从后台清除）
✓ Logcat中有"开始Hook应用 xxx"的日志
```

**排查命令**:
```bash
# 检查LSPosed状态
adb shell su -c "ls /data/adb/lspd"

# 查看错误日志
adb logcat | grep -E "LSPosed|NetworkHook|XposedBridge"

# 检查模块是否被加载
adb logcat | grep "NetworkHook"
```

### Q: 看不到HTTPS请求的内容？

**A**: HTTPS是加密的，只能看到：
- ✅ URL（域名和路径）
- ✅ 请求方法（GET/POST）
- ✅ 请求头和响应头
- ❌ 请求体和响应体的明文（已加密）

要解密HTTPS需要绕过SSL Pinning（更复杂的技术）。

### Q: 如何获取应用包名？

```bash
# 方法1: 列出所有应用
adb shell pm list packages | grep 关键字

# 方法2: 查看当前运行的应用
adb shell dumpsys window | findstr mCurrentFocus

# 方法3: 使用第三方工具
# Android上安装"Package Name Viewer"等应用
```

### Q: Hook后应用崩溃？

**可能原因**:
1. Hook的方法不存在（应用版本不匹配）
2. 参数类型错误
3. 在错误的线程调用UI操作

**解决方法**:
```java
// 添加异常处理
try {
    XposedHelpers.findAndHookMethod(...);
} catch (Throwable e) {
    XposedBridge.log("Hook失败: " + e.getMessage());
}

// 在UI线程操作
activity.runOnUiThread(() -> {
    // UI操作
});
```

### Q: 如何调试模块？

```java
// 大量输出日志
XposedBridge.log("调试信息: " + variable);

// 打印堆栈跟踪
XposedBridge.log(android.util.Log.getStackTraceString(new Throwable()));

// 实时查看
adb logcat -s NetworkHook:V
```

---

## ⚠️ 安全提示

### 合法使用场景
- ✅ 调试自己开发的应用
- ✅ 安全研究（已获授权）
- ✅ 学习Android系统原理
- ✅ 分析应用行为（非商业）

### 禁止使用场景
- ❌ 破解付费应用/游戏
- ❌ 修改游戏数据/作弊
- ❌ 窃取他人隐私数据
- ❌ 任何违法用途

### 隐私保护
- 🔒 日志可能包含敏感信息（Token、密码）
- 🔒 不要分享日志给他人
- 🔒 测试完成后及时清理日志
- 🔒 只在自己的设备上使用

---

## 📞 技术支持

**文档**:
- 查看本目录所有 `.md` 文件
- 特别是 `FUNCTION_CALL_GUIDE.md`（最详细）

**问题排查**:
1. 检查 Logcat 输出
2. 确认 LSPosed 状态
3. 验证模块配置
4. 查看常见问题

**学习资源**:
- LSPosed官方文档: https://github.com/LSPosed/LSPosed
- Xposed API文档: https://api.xposed.info/
- Android开发文档: https://developer.android.com/

---

## 🎓 进阶学习

### 推荐工具

1. **jadx-gui** - APK反编译
   - https://github.com/skylot/jadx

2. **Frida** - 动态插桩（比Xposed更灵活）
   - https://frida.re/

3. **Charles Proxy** - HTTP抓包
   - https://www.charlesproxy.com/

4. **Wireshark** - 网络协议分析
   - https://www.wireshark.org/

### 学习路径

```
1. 掌握Xposed基础 → 本项目
2. 学习Android逆向 → jadx反编译
3. 动态分析 → Frida
4. 网络分析 → Charles/Wireshark
5. 深入系统层 → AOSP源码
```

---

**版本**: 1.0.0
**更新时间**: 2026-01-29
**框架**: LSPosed (兼容EdXposed/原生Xposed)
**API版本**: 82 (Android 8.1+)
