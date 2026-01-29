# 调用应用功能完整指南

## 目录
1. [基础概念](#基础概念)
2. [获取应用上下文](#获取应用上下文)
3. [调用方法的4种方式](#调用方法的4种方式)
4. [实战案例](#实战案例)
5. [常见问题](#常见问题)

---

## 基础概念

### XposedHelpers 核心API

```java
// 1. 查找类
Class<?> clazz = XposedHelpers.findClass("完整类名", classLoader);

// 2. 调用静态方法
Object result = XposedHelpers.callStaticMethod(clazz, "方法名", 参数1, 参数2...);

// 3. 调用实例方法
Object result = XposedHelpers.callMethod(实例对象, "方法名", 参数1, 参数2...);

// 4. 获取字段值
Object value = XposedHelpers.getObjectField(对象, "字段名");

// 5. 设置字段值
XposedHelpers.setObjectField(对象, "字段名", 新值);

// 6. 获取静态字段
Object value = XposedHelpers.getStaticObjectField(类, "字段名");
```

---

## 获取应用上下文

### 方法1: Hook Application (推荐)

```java
XposedHelpers.findAndHookMethod(
    Application.class,
    "onCreate",
    new XC_MethodHook() {
        @Override
        protected void afterHookedMethod(MethodHookParam param) {
            Application app = (Application) param.thisObject;
            Context context = app.getApplicationContext();

            // 保存context供后续使用
            // 现在可以调用任何需要Context的功能
        }
    }
);
```

### 方法2: Hook Activity

```java
XposedHelpers.findAndHookMethod(
    Activity.class,
    "onCreate",
    Bundle.class,
    new XC_MethodHook() {
        @Override
        protected void afterHookedMethod(MethodHookParam param) {
            Activity activity = (Activity) param.thisObject;
            // 使用activity调用功能
        }
    }
);
```

---

## 调用方法的4种方式

### 1. 调用静态方法（无需实例）

**场景**: 工具类、单例的getInstance()等

```java
// 示例1: 调用无参静态方法
Class<?> utilClass = XposedHelpers.findClass(
    "com.example.app.utils.NetworkUtil",
    lpparam.classLoader
);

boolean isConnected = (boolean) XposedHelpers.callStaticMethod(
    utilClass,
    "isNetworkConnected"  // 方法名
);

// 示例2: 调用带参数的静态方法
String result = (String) XposedHelpers.callStaticMethod(
    utilClass,
    "formatData",    // 方法名
    "2026-01-29",    // 参数1
    "yyyy-MM-dd"     // 参数2
);
```

### 2. 调用实例方法（需要对象）

**场景**: 普通类的方法

```java
// 步骤1: 获取或创建实例
Class<?> managerClass = XposedHelpers.findClass(
    "com.example.app.manager.UserManager",
    lpparam.classLoader
);

// 方式A: 通过单例获取
Object manager = XposedHelpers.callStaticMethod(
    managerClass,
    "getInstance"
);

// 方式B: 通过构造函数创建（如果是普通类）
Object manager2 = XposedHelpers.newInstance(
    managerClass,
    context  // 构造函数参数
);

// 步骤2: 调用实例方法
String username = (String) XposedHelpers.callMethod(
    manager,
    "getUserName"
);

// 带参数的实例方法
XposedHelpers.callMethod(
    manager,
    "updateUserInfo",
    "新用户名",    // 参数1
    25,           // 参数2: age
    "male"        // 参数3: gender
);
```

### 3. 访问和修改字段

```java
// 获取实例字段
Object userData = XposedHelpers.getObjectField(manager, "mUserData");

// 修改实例字段
XposedHelpers.setObjectField(manager, "isLoggedIn", true);

// 获取静态字段
int maxRetry = (int) XposedHelpers.getStaticObjectField(
    managerClass,
    "MAX_RETRY_COUNT"
);

// 修改静态字段
XposedHelpers.setStaticObjectField(
    managerClass,
    "DEBUG_MODE",
    true
);
```

### 4. Hook后在回调中调用

```java
XposedHelpers.findAndHookMethod(
    "com.example.app.LoginActivity",
    lpparam.classLoader,
    "onLoginSuccess",
    new XC_MethodHook() {
        @Override
        protected void afterHookedMethod(MethodHookParam param) {
            // param.thisObject 就是LoginActivity实例
            Activity activity = (Activity) param.thisObject;

            // 调用Activity的方法
            XposedHelpers.callMethod(activity, "showWelcomeDialog");

            // 获取Activity的字段
            Object userInfo = XposedHelpers.getObjectField(
                activity,
                "mUserInfo"
            );
        }
    }
);
```

---

## 实战案例

### 案例1: 自动登录

```java
// 1. Hook登录界面
XposedHelpers.findAndHookMethod(
    "com.example.app.LoginActivity",
    lpparam.classLoader,
    "onCreate",
    Bundle.class,
    new XC_MethodHook() {
        @Override
        protected void afterHookedMethod(MethodHookParam param) {
            Activity loginActivity = (Activity) param.thisObject;

            // 延迟2秒执行（等待界面加载完成）
            new android.os.Handler(android.os.Looper.getMainLooper())
                .postDelayed(() -> {
                    try {
                        // 填充用户名
                        Object usernameEditText = XposedHelpers.getObjectField(
                            loginActivity,
                            "mUsernameEdit"
                        );
                        XposedHelpers.callMethod(
                            usernameEditText,
                            "setText",
                            "myusername"
                        );

                        // 填充密码
                        Object passwordEditText = XposedHelpers.getObjectField(
                            loginActivity,
                            "mPasswordEdit"
                        );
                        XposedHelpers.callMethod(
                            passwordEditText,
                            "setText",
                            "mypassword"
                        );

                        // 点击登录按钮
                        Object loginButton = XposedHelpers.getObjectField(
                            loginActivity,
                            "mLoginButton"
                        );
                        XposedHelpers.callMethod(loginButton, "performClick");

                        XposedBridge.log("自动登录完成");

                    } catch (Throwable e) {
                        XposedBridge.log("自动登录失败: " + e.getMessage());
                    }
                }, 2000);
        }
    }
);
```

### 案例2: 调用应用的网络请求功能

```java
// 假设应用有一个API类
Class<?> apiClass = XposedHelpers.findClass(
    "com.example.app.api.ApiClient",
    lpparam.classLoader
);

// 获取API客户端实例
Object apiClient = XposedHelpers.callStaticMethod(apiClass, "getInstance");

// 调用网络请求方法
// public void getUserInfo(String userId, ApiCallback callback)
XposedHelpers.callMethod(
    apiClient,
    "getUserInfo",
    "12345",  // userId
    new Object() {  // 回调对象（需要实现对应接口）
        // 这里可以创建一个代理对象来接收回调
    }
);
```

### 案例3: 修改应用行为（自动签到）

```java
// Hook应用启动
XposedHelpers.findAndHookMethod(
    Application.class,
    "onCreate",
    new XC_MethodHook() {
        @Override
        protected void afterHookedMethod(MethodHookParam param) {
            Context context = ((Application) param.thisObject).getApplicationContext();

            // 延迟10秒后自动签到
            new android.os.Handler(android.os.Looper.getMainLooper())
                .postDelayed(() -> {
                    try {
                        // 获取签到管理器
                        Class<?> checkinManager = XposedHelpers.findClass(
                            "com.example.app.manager.CheckinManager",
                            lpparam.classLoader
                        );

                        Object manager = XposedHelpers.callStaticMethod(
                            checkinManager,
                            "getInstance"
                        );

                        // 调用签到方法
                        XposedHelpers.callMethod(manager, "doCheckIn");

                        XposedBridge.log("自动签到成功");

                    } catch (Throwable e) {
                        XposedBridge.log("自动签到失败: " + e.getMessage());
                    }
                }, 10000);
        }
    }
);
```

### 案例4: 获取应用数据

```java
// Hook数据加载完成的方法
XposedHelpers.findAndHookMethod(
    "com.example.app.MainActivity",
    lpparam.classLoader,
    "onDataLoaded",
    new XC_MethodHook() {
        @Override
        protected void afterHookedMethod(MethodHookParam param) {
            Activity activity = (Activity) param.thisObject;

            // 获取数据适配器
            Object adapter = XposedHelpers.getObjectField(activity, "mAdapter");

            // 获取数据列表
            Object dataList = XposedHelpers.callMethod(adapter, "getData");

            // 如果是List，可以遍历
            if (dataList instanceof java.util.List) {
                java.util.List<?> list = (java.util.List<?>) dataList;
                XposedBridge.log("数据条数: " + list.size());

                for (Object item : list) {
                    // 获取每个item的信息
                    String title = (String) XposedHelpers.getObjectField(item, "title");
                    XposedBridge.log("标题: " + title);
                }
            }
        }
    }
);
```

---

## 如何找到要调用的类和方法？

### 方法1: 反编译APK (推荐)

```bash
# 使用jadx反编译
jadx-gui app.apk

# 查看代码结构，找到：
# - 类名（完整包名）
# - 方法名
# - 参数类型
# - 返回值类型
```

### 方法2: 使用Hook打印类信息

```java
// Hook所有Activity，打印类名和方法
XposedHelpers.findAndHookMethod(
    Activity.class,
    "onCreate",
    Bundle.class,
    new XC_MethodHook() {
        @Override
        protected void afterHookedMethod(MethodHookParam param) {
            Activity activity = (Activity) param.thisObject;
            Class<?> activityClass = activity.getClass();

            // 打印类名
            XposedBridge.log("Activity: " + activityClass.getName());

            // 打印所有方法
            Method[] methods = activityClass.getDeclaredMethods();
            for (Method method : methods) {
                XposedBridge.log("  方法: " + method.getName());
            }

            // 打印所有字段
            Field[] fields = activityClass.getDeclaredFields();
            for (Field field : fields) {
                XposedBridge.log("  字段: " + field.getName() + " (" + field.getType() + ")");
            }
        }
    }
);
```

### 方法3: Logcat搜索关键字

```bash
# 运行应用，在执行某功能时
adb logcat | grep -i "关键字"

# 查找日志中的类名和方法名
```

---

## 常见问题

### Q1: 调用失败，提示"NoSuchMethodError"？

**原因**: 方法名或参数类型不匹配

**解决**:
```java
// 确认方法签名完全一致
// 例如: public void login(String username, String password)

// 正确调用
XposedHelpers.callMethod(instance, "login", "user", "pass");

// 如果有重载方法，需要指定参数类型
XposedHelpers.findAndHookMethod(
    MyClass.class,
    "overloadMethod",
    String.class,  // 第一个参数类型
    int.class,     // 第二个参数类型
    new XC_MethodHook() { ... }
);
```

### Q2: 获取实例失败？

```java
// 检查单例模式的方法名
// 常见的有: getInstance(), get(), instance(), shared()

// 如果不是单例，尝试从其他地方获取
// 例如从Activity中获取:
Object manager = XposedHelpers.getObjectField(activity, "mManager");
```

### Q3: 调用私有方法？

```java
// XposedHelpers自动处理访问权限，直接调用即可
XposedHelpers.callMethod(instance, "privateMethod", args);

// 或使用反射
Method method = clazz.getDeclaredMethod("privateMethod", String.class);
method.setAccessible(true);
method.invoke(instance, "arg");
```

### Q4: 如何传递回调参数？

```java
// 需要创建实现了接口的对象
// 使用动态代理或匿名内部类

// 示例: 假设有接口 ApiCallback
Class<?> callbackInterface = XposedHelpers.findClass(
    "com.example.app.api.ApiCallback",
    lpparam.classLoader
);

Object callback = java.lang.reflect.Proxy.newProxyInstance(
    lpparam.classLoader,
    new Class<?>[] { callbackInterface },
    (proxy, method, args) -> {
        XposedBridge.log("回调方法: " + method.getName());
        if (method.getName().equals("onSuccess")) {
            XposedBridge.log("请求成功: " + args[0]);
        }
        return null;
    }
);

// 使用callback
XposedHelpers.callMethod(apiClient, "request", "url", callback);
```

---

## 完整示例：自动抢红包

```java
public class RedPacketHook implements IXposedHookLoadPackage {

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!lpparam.packageName.equals("com.tencent.mm")) { // 微信
            return;
        }

        // Hook红包界面
        XposedHelpers.findAndHookMethod(
            "com.tencent.mm.plugin.luckymoney.ui.LuckyMoneyReceiveUI",
            lpparam.classLoader,
            "onCreate",
            Bundle.class,
            new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    final Object activity = param.thisObject;

                    // 延迟500ms后自动点击"开"按钮
                    new android.os.Handler(android.os.Looper.getMainLooper())
                        .postDelayed(() -> {
                            try {
                                // 调用开红包方法
                                XposedHelpers.callMethod(activity, "openRedPacket");
                                XposedBridge.log("自动抢红包成功");
                            } catch (Throwable e) {
                                XposedBridge.log("抢红包失败: " + e);
                            }
                        }, 500);
                }
            }
        );
    }
}
```

---

## 进阶技巧

### 1. 定时执行任务

```java
// 每10秒执行一次
android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
Runnable task = new Runnable() {
    @Override
    public void run() {
        // 执行任务
        callSomeFunction();

        // 10秒后再次执行
        handler.postDelayed(this, 10000);
    }
};
handler.post(task);
```

### 2. 监听应用状态

```java
// Hook Activity生命周期
XposedHelpers.findAndHookMethod(
    Activity.class,
    "onResume",
    new XC_MethodHook() {
        @Override
        protected void afterHookedMethod(MethodHookParam param) {
            // 应用进入前台
            XposedBridge.log("应用回到前台");
        }
    }
);

XposedHelpers.findAndHookMethod(
    Activity.class,
    "onPause",
    new XC_MethodHook() {
        @Override
        protected void afterHookedMethod(MethodHookParam param) {
            // 应用进入后台
            XposedBridge.log("应用进入后台");
        }
    }
);
```

### 3. 批量Hook

```java
String[] methodNames = {"method1", "method2", "method3"};

for (String methodName : methodNames) {
    try {
        XposedHelpers.findAndHookMethod(
            targetClass,
            methodName,
            new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    XposedBridge.log("调用了: " + methodName);
                }
            }
        );
    } catch (Throwable e) {
        // 某些方法可能不存在
    }
}
```

---

现在你可以：
1. 调用应用的任何功能
2. 修改应用的行为逻辑
3. 自动化执行任务
4. 获取应用内部数据

记住：**仅用于学习和防御性安全研究！**
