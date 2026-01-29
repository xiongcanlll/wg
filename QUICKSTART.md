# 快速开始指南

## 1. 准备环境

### 手机要求
- Android 7.0+ (API 24+)
- 已解锁Bootloader
- 已安装 Magisk
- 已安装 LSPosed 框架

### 开发环境
- Android Studio
- JDK 8+
- Gradle

## 2. 编译安装

### 方法一：Android Studio
1. 用 Android Studio 打开 `NetworkHookModule` 文件夹
2. 等待 Gradle 同步完成
3. 点击 `Build -> Build Bundle(s) / APK(s) -> Build APK(s)`
4. 编译完成后在 `app/build/outputs/apk/debug/` 找到 APK

### 方法二：命令行
```bash
cd NetworkHookModule
chmod +x gradlew
./gradlew assembleDebug
```

## 3. 安装使用

### 步骤1：安装模块APK
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

### 步骤2：在 LSPosed 中激活
1. 打开手机上的 **LSPosed** 应用
2. 进入 **"模块"** 标签
3. 找到 **"NetworkHook Module"**，勾选启用
4. 点击模块名称，进入详情
5. 点击 **"作用域"**
6. 搜索并添加你要监控的应用（例如：微信、QQ等）
7. 保存并返回

### 步骤3：重启目标应用
- 完全关闭目标应用（从后台清除）
- 重新打开目标应用

## 4. 查看抓取的数据

### 方法一：LSPosed 日志
1. 打开 LSPosed 应用
2. 进入 **"日志"** 标签
3. 筛选 "NetworkHook" 标签
4. 使用目标应用产生网络请求
5. 实时查看抓取的数据

### 方法二：ADB Logcat
```bash
# 实时查看（推荐）
adb logcat -s NetworkHook:V

# 保存到文件
adb logcat -s NetworkHook:V > network_logs.txt

# 清空后查看
adb logcat -c && adb logcat -s NetworkHook:V
```

## 5. 配置目标应用

### 方式1：代码配置（推荐单个应用）
编辑 `NetworkHookModule.java` 第18行：
```java
String targetPackage = "com.tencent.mm"; // 微信
// String targetPackage = "com.tencent.mobileqq"; // QQ
// String targetPackage = ""; // 留空则Hook所有应用
```

重新编译安装。

### 方式2：LSPosed作用域配置（推荐多个应用）
在 LSPosed 模块详情的"作用域"中添加多个应用。

## 6. 日志示例

```
NetworkHook: 开始Hook应用 com.example.app

========== HTTP 请求 ==========
URL: https://api.example.com/v1/user/profile
方法: GET
请求头:
  Accept: [application/json]
  Authorization: [Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...]
  User-Agent: [Android/12 App/1.0]

========== HTTP 响应 ==========
状态码: 200
Content-Type: application/json
响应头:
  Server: [nginx/1.18.0]
  Date: [Wed, 29 Jan 2026 12:00:00 GMT]
  Content-Length: [1024]

========== OkHttp 请求 ==========
URL: https://api.example.com/v1/posts
方法: POST
请求头:
  Content-Type: [application/json; charset=utf-8]
  Content-Length: [256]
```

## 7. 常见问题

### 模块不生效？
1. **确认LSPosed状态**
   - 打开 LSPosed，查看框架状态是否正常

2. **检查模块启用**
   - 模块列表中，"NetworkHook Module" 是否勾选

3. **检查作用域**
   - 是否添加了目标应用到作用域
   - 包名是否正确

4. **重启应用**
   - 完全杀死目标应用进程
   - 重新启动

5. **查看错误日志**
   ```bash
   adb logcat | grep -E "LSPosed|NetworkHook|XposedBridge"
   ```

### 看不到HTTPS内容？
HTTPS是加密的，只能看到：
- ✅ 请求URL（域名和路径）
- ✅ 请求方法（GET/POST）
- ✅ 请求头和响应头
- ❌ 请求体和响应体的**明文**内容

要解密HTTPS需要绕过SSL Pinning（更高级的技术）。

### 如何获取应用包名？
```bash
# 列出所有已安装应用
adb shell pm list packages

# 查看当前运行的应用
adb shell dumpsys window | grep mCurrentFocus

# 微信：com.tencent.mm
# QQ：com.tencent.mobileqq
# 支付宝：com.eg.android.AlipayGphone
```

## 8. 进阶使用

### 修改请求/响应
在 Hook 代码中，你可以：
```java
@Override
protected void beforeHookedMethod(MethodHookParam param) {
    // 修改请求参数
    param.args[0] = "修改后的值";
}

@Override
protected void afterHookedMethod(MethodHookParam param) {
    // 修改返回值
    param.setResult("修改后的响应");
}
```

### 添加更多网络库支持
参考代码结构，添加对其他网络库的Hook：
- Retrofit
- Volley
- Apache HttpClient

## 9. 注意事项

⚠️ **合法使用**
- ✅ 调试自己开发的应用
- ✅ 安全研究（已获授权）
- ✅ 学习Android原理
- ❌ 破解付费功能
- ❌ 游戏作弊
- ❌ 窃取隐私数据

⚠️ **隐私保护**
- 日志中可能包含敏感信息（Token、密码等）
- 不要分享日志给他人
- 测试完成后及时清理日志

## 10. 技术支持

如有问题：
1. 检查 README.md 中的常见问题
2. 查看 Logcat 错误信息
3. 确认 LSPosed 版本兼容性
