package com.networkhook.module;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import java.lang.reflect.Method;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class FunctionCallModule implements IXposedHookLoadPackage {
    private static final String TAG = "FunctionCall";

    // 保存应用的Context，用于后续调用
    private static Context appContext;
    private static Application appInstance;

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        // 配置要Hook的应用包名
        String targetPackage = "com.example.app"; // 修改为目标应用包名

        if (!lpparam.packageName.equals(targetPackage)) {
            return;
        }

        XposedBridge.log(TAG + ": 开始Hook应用 " + lpparam.packageName);

        // 方法1: Hook Application，获取应用上下文
        hookApplicationOnCreate(lpparam);

        // 方法2: Hook Activity，在Activity启动时调用功能
        hookActivityOnCreate(lpparam);

        // 方法3: Hook特定类的方法
        hookSpecificMethod(lpparam);

        // 方法4: 主动调用应用的静态方法
        callStaticMethod(lpparam);
    }

    /**
     * 方法1: Hook Application.onCreate - 获取应用上下文
     * 这是最早的Hook点，可以获取应用的Context
     */
    private void hookApplicationOnCreate(XC_LoadPackage.LoadPackageParam lpparam) {
        XposedHelpers.findAndHookMethod(
            Application.class,
            "onCreate",
            new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                    appInstance = (Application) param.thisObject;
                    appContext = appInstance.getApplicationContext();

                    XposedBridge.log(TAG + ": 成功获取Application Context");

                    // 现在可以使用appContext调用应用的功能
                    // 例如：显示Toast
                    showToast(appContext, "Hook成功！");

                    // 延迟3秒后调用应用的某个功能
                    new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                        try {
                            // 调用应用的功能示例
                            callAppFunction(lpparam);
                        } catch (Exception e) {
                            XposedBridge.log(TAG + ": 调用失败 - " + e.getMessage());
                        }
                    }, 3000);
                }
            }
        );
    }

    /**
     * 方法2: Hook Activity.onCreate - 在界面创建时触发
     */
    private void hookActivityOnCreate(XC_LoadPackage.LoadPackageParam lpparam) {
        XposedHelpers.findAndHookMethod(
            Activity.class,
            "onCreate",
            Bundle.class,
            new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                    Activity activity = (Activity) param.thisObject;
                    String activityName = activity.getClass().getName();

                    XposedBridge.log(TAG + ": Activity创建 - " + activityName);

                    // 示例：当特定Activity启动时，调用某个功能
                    if (activityName.contains("MainActivity")) {
                        XposedBridge.log(TAG + ": 检测到MainActivity，准备调用功能");

                        // 延迟1秒后调用（等待界面完全加载）
                        activity.runOnUiThread(() -> {
                            new android.os.Handler().postDelayed(() -> {
                                callActivityMethod(activity, lpparam);
                            }, 1000);
                        });
                    }
                }
            }
        );
    }

    /**
     * 方法3: Hook特定类的特定方法
     * 示例：Hook一个工具类的方法
     */
    private void hookSpecificMethod(XC_LoadPackage.LoadPackageParam lpparam) {
        try {
            // 假设应用有一个工具类: com.example.app.utils.NetworkHelper
            Class<?> networkHelperClass = XposedHelpers.findClass(
                "com.example.app.utils.NetworkHelper",
                lpparam.classLoader
            );

            // Hook它的某个方法，例如 sendRequest(String url)
            XposedHelpers.findAndHookMethod(
                networkHelperClass,
                "sendRequest",
                String.class,
                new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                        String url = (String) param.args[0];
                        XposedBridge.log(TAG + ": 拦截到请求 - " + url);

                        // 可以修改参数
                        // param.args[0] = "https://my-custom-url.com";

                        // 或者阻止方法执行
                        // param.setResult(null);
                    }

                    @Override
                    protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                        Object result = param.getResult();
                        XposedBridge.log(TAG + ": 请求结果 - " + result);

                        // 可以修改返回值
                        // param.setResult("修改后的结果");
                    }
                }
            );
        } catch (Throwable e) {
            XposedBridge.log(TAG + ": Hook失败，类可能不存在 - " + e.getMessage());
        }
    }

    /**
     * 主动调用应用的功能示例1: 调用静态方法
     */
    private void callStaticMethod(XC_LoadPackage.LoadPackageParam lpparam) {
        try {
            // 假设应用有一个工具类: com.example.app.utils.LoginHelper
            // 它有一个静态方法: public static boolean isUserLoggedIn()

            Class<?> loginHelperClass = XposedHelpers.findClass(
                "com.example.app.utils.LoginHelper",
                lpparam.classLoader
            );

            // 调用静态方法
            boolean isLoggedIn = (boolean) XposedHelpers.callStaticMethod(
                loginHelperClass,
                "isUserLoggedIn"
            );

            XposedBridge.log(TAG + ": 用户登录状态 - " + isLoggedIn);

            // 调用带参数的静态方法
            // 例如: public static void login(String username, String password)
            XposedHelpers.callStaticMethod(
                loginHelperClass,
                "login",
                "testuser",      // 参数1: username
                "testpassword"   // 参数2: password
            );

        } catch (Throwable e) {
            XposedBridge.log(TAG + ": 调用静态方法失败 - " + e.getMessage());
        }
    }

    /**
     * 主动调用应用功能示例2: 调用实例方法
     */
    private void callAppFunction(XC_LoadPackage.LoadPackageParam lpparam) {
        try {
            // 方式A: 如果知道类名和方法名
            // 假设应用有: com.example.app.manager.DataManager
            Class<?> dataManagerClass = XposedHelpers.findClass(
                "com.example.app.manager.DataManager",
                lpparam.classLoader
            );

            // 获取单例实例（假设有 getInstance() 静态方法）
            Object dataManagerInstance = XposedHelpers.callStaticMethod(
                dataManagerClass,
                "getInstance"
            );

            // 调用实例方法，例如: loadData()
            Object result = XposedHelpers.callMethod(
                dataManagerInstance,
                "loadData"
            );

            XposedBridge.log(TAG + ": 调用loadData结果 - " + result);

            // 调用带参数的方法，例如: saveData(String key, String value)
            XposedHelpers.callMethod(
                dataManagerInstance,
                "saveData",
                "myKey",      // 参数1
                "myValue"     // 参数2
            );

        } catch (Throwable e) {
            XposedBridge.log(TAG + ": 调用失败 - " + e.getMessage());
        }
    }

    /**
     * 在Activity中调用方法
     */
    private void callActivityMethod(Activity activity, XC_LoadPackage.LoadPackageParam lpparam) {
        try {
            // 方式1: 直接调用Activity的公共方法
            // 假设MainActivity有一个方法: public void refreshData()
            XposedHelpers.callMethod(activity, "refreshData");

            // 方式2: 获取Activity中的成员变量
            // 假设有: private DataAdapter mAdapter;
            Object adapter = XposedHelpers.getObjectField(activity, "mAdapter");
            if (adapter != null) {
                // 调用adapter的方法
                XposedHelpers.callMethod(adapter, "notifyDataSetChanged");
            }

            // 方式3: 修改Activity的成员变量
            // 假设有: private boolean isDataLoaded;
            XposedHelpers.setObjectField(activity, "isDataLoaded", true);

            XposedBridge.log(TAG + ": 成功调用Activity方法");

        } catch (Throwable e) {
            XposedBridge.log(TAG + ": 调用Activity方法失败 - " + e.getMessage());
        }
    }

    /**
     * 工具方法: 显示Toast
     */
    private void showToast(Context context, String message) {
        if (context != null) {
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
            });
        }
    }

    /**
     * 高级示例: 反射调用私有方法
     */
    private void callPrivateMethod(XC_LoadPackage.LoadPackageParam lpparam) {
        try {
            Class<?> targetClass = XposedHelpers.findClass(
                "com.example.app.SomeClass",
                lpparam.classLoader
            );

            // 获取实例
            Object instance = XposedHelpers.callStaticMethod(targetClass, "getInstance");

            // 调用私有方法（XposedHelpers会自动处理访问权限）
            XposedHelpers.callMethod(instance, "privateMethod", "参数");

            // 或者使用标准反射
            Method privateMethod = targetClass.getDeclaredMethod("privateMethod", String.class);
            privateMethod.setAccessible(true);
            Object result = privateMethod.invoke(instance, "参数");

            XposedBridge.log(TAG + ": 私有方法调用结果 - " + result);

        } catch (Throwable e) {
            XposedBridge.log(TAG + ": 反射调用失败 - " + e.getMessage());
        }
    }

    /**
     * 实战示例: 模拟用户点击
     */
    private void simulateUserAction(Activity activity) {
        try {
            // 获取Activity中的某个按钮
            // 假设有: private Button mLoginButton;
            Object loginButton = XposedHelpers.getObjectField(activity, "mLoginButton");

            if (loginButton != null && loginButton instanceof android.widget.Button) {
                android.widget.Button button = (android.widget.Button) loginButton;

                // 模拟点击
                activity.runOnUiThread(() -> {
                    button.performClick();
                    XposedBridge.log(TAG + ": 模拟点击登录按钮");
                });
            }

        } catch (Throwable e) {
            XposedBridge.log(TAG + ": 模拟点击失败 - " + e.getMessage());
        }
    }
}
