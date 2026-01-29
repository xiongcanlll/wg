# NetworkHook LSPosed Module

## 使用说明

### 前置条件
1. 已安装 Magisk
2. 已安装 LSPosed 框架
3. 已 Root 的 Android 设备

### 安装步骤

1. **编译模块**
   ```bash
   cd NetworkHookModule
   ./gradlew assembleDebug
   ```
   APK 位置: `app/build/outputs/apk/debug/app-debug.apk`

2. **安装到手机**
   - 将 APK 传输到手机并安装
   - 或使用 adb: `adb install app-debug.apk`

3. **在 LSPosed 中激活**
   - 打开 LSPosed Manager
   - 进入"模块"页面
   - 找到"NetworkHook Module"并勾选启用
   - 点击模块，选择"作用域"
   - 添加你要监控的目标应用
   - 重启目标应用

4. **查看日志**
   - 打开 LSPosed Manager
   - 进入"日志"页面
   - 筛选 "NetworkHook" 标签
   - 或使用 adb: `adb logcat | grep NetworkHook`

### 配置目标应用

编辑 `NetworkHookModule.java` 第18行：
```java
String targetPackage = "com.example.targetapp"; // 填入目标应用包名
```

或在 `res/values/strings.xml` 的 `xposed_scope` 中配置。

### 查看抓取的数据

所有网络请求都会输出到 Logcat：
```bash
# 实时查看
adb logcat -s NetworkHook:V

# 保存到文件
adb logcat -s NetworkHook:V > network_logs.txt
```

### 日志格式

```
========== HTTP 请求 ==========
URL: https://api.example.com/data
方法: POST
请求头:
  Content-Type: [application/json]
  Authorization: [Bearer token...]

========== HTTP 响应 ==========
状态码: 200
Content-Type: application/json
响应头:
  Server: [nginx]
  Date: [...]
```

### 安全提示

⚠️ **仅用于学习和防御性安全研究**
- 不要用于破解付费应用
- 不要用于游戏作弊
- 不要用于窃取他人隐私
- 仅监控自己开发的应用或已获授权的应用

### 技术原理

该模块通过 Xposed/LSPosed 框架 Hook 以下API：
- `java.net.HttpURLConnection` - 标准HTTP请求
- `okhttp3.RealCall` - OkHttp3 网络库
- 其他常见网络库可自行扩展

### 常见问题

**Q: 为什么看不到HTTPS内容？**
A: HTTPS是加密的，只能看到URL、请求头、响应头，无法看到请求/响应体的明文内容。

**Q: 如何解密HTTPS？**
A: 需要实现SSL Pinning绕过，这涉及更复杂的Hook技术，且可能违法。

**Q: 模块不生效？**
A:
1. 确认LSPosed已正确安装
2. 确认模块已启用
3. 确认已添加作用域
4. 重启目标应用
5. 检查Logcat是否有错误

### 合法使用场景

✅ 调试自己开发的应用
✅ 安全测试（已获授权）
✅ 学习Android网络原理
✅ 分析应用行为（非商业用途）

❌ 破解付费功能
❌ 游戏外挂
❌ 窃取用户数据
❌ 任何违法用途
