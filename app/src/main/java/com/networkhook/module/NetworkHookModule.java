package com.networkhook.module;

import android.util.Log;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Map;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class NetworkHookModule implements IXposedHookLoadPackage {
    private static final String TAG = "NetworkHook";

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        // 只Hook指定的应用包名（在这里配置你要监控的应用）
        // 留空则Hook所有应用
        String targetPackage = ""; // 例如: "com.example.app"

        if (!targetPackage.isEmpty() && !lpparam.packageName.equals(targetPackage)) {
            return;
        }

        XposedBridge.log(TAG + ": 开始Hook应用 " + lpparam.packageName);

        // Hook HttpURLConnection
        hookHttpURLConnection(lpparam);

        // Hook OkHttp (如果应用使用OkHttp)
        try {
            hookOkHttp3(lpparam);
        } catch (Throwable e) {
            // 应用可能没有使用OkHttp
        }
    }

    /**
     * Hook HttpURLConnection - 标准的HTTP请求
     */
    private void hookHttpURLConnection(XC_LoadPackage.LoadPackageParam lpparam) {
        // Hook getInputStream - 请求发送
        XposedHelpers.findAndHookMethod(
            "java.net.HttpURLConnection",
            lpparam.classLoader,
            "getInputStream",
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                    HttpURLConnection conn = (HttpURLConnection) param.thisObject;
                    URL url = (URL) XposedHelpers.getObjectField(conn, "url");
                    String method = conn.getRequestMethod();

                    StringBuilder info = new StringBuilder();
                    info.append("\n========== HTTP 请求 ==========\n");
                    info.append("URL: ").append(url.toString()).append("\n");
                    info.append("方法: ").append(method).append("\n");

                    // 获取请求头
                    Map<String, List<String>> headers = conn.getRequestProperties();
                    if (headers != null && !headers.isEmpty()) {
                        info.append("请求头:\n");
                        for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
                            info.append("  ").append(entry.getKey()).append(": ")
                                .append(entry.getValue()).append("\n");
                        }
                    }

                    XposedBridge.log(TAG + info.toString());
                }

                @Override
                protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                    HttpURLConnection conn = (HttpURLConnection) param.thisObject;
                    InputStream inputStream = (InputStream) param.getResult();

                    // 读取响应内容（小心：只能读一次）
                    int responseCode = conn.getResponseCode();
                    String contentType = conn.getContentType();

                    StringBuilder info = new StringBuilder();
                    info.append("\n========== HTTP 响应 ==========\n");
                    info.append("状态码: ").append(responseCode).append("\n");
                    info.append("Content-Type: ").append(contentType).append("\n");

                    // 获取响应头
                    Map<String, List<String>> headers = conn.getHeaderFields();
                    if (headers != null && !headers.isEmpty()) {
                        info.append("响应头:\n");
                        for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
                            if (entry.getKey() != null) {
                                info.append("  ").append(entry.getKey()).append(": ")
                                    .append(entry.getValue()).append("\n");
                            }
                        }
                    }

                    XposedBridge.log(TAG + info.toString());

                    // 注意：读取响应体会消耗流，需要重新包装
                    // 这里只记录，不修改
                }
            }
        );
    }

    /**
     * Hook OkHttp3 - 现代应用常用的网络库
     */
    private void hookOkHttp3(XC_LoadPackage.LoadPackageParam lpparam) {
        // Hook OkHttp的RealCall.execute()
        Class<?> realCallClass = XposedHelpers.findClass(
            "okhttp3.RealCall",
            lpparam.classLoader
        );

        XposedHelpers.findAndHookMethod(
            realCallClass,
            "execute",
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                    Object request = XposedHelpers.getObjectField(param.thisObject, "originalRequest");
                    Object url = XposedHelpers.callMethod(request, "url");
                    String method = (String) XposedHelpers.callMethod(request, "method");

                    StringBuilder info = new StringBuilder();
                    info.append("\n========== OkHttp 请求 ==========\n");
                    info.append("URL: ").append(url.toString()).append("\n");
                    info.append("方法: ").append(method).append("\n");

                    // 获取请求头
                    Object headers = XposedHelpers.callMethod(request, "headers");
                    int size = (int) XposedHelpers.callMethod(headers, "size");
                    if (size > 0) {
                        info.append("请求头:\n");
                        for (int i = 0; i < size; i++) {
                            String name = (String) XposedHelpers.callMethod(headers, "name", i);
                            String value = (String) XposedHelpers.callMethod(headers, "value", i);
                            info.append("  ").append(name).append(": ").append(value).append("\n");
                        }
                    }

                    // 尝试获取请求体
                    Object body = XposedHelpers.callMethod(request, "body");
                    if (body != null) {
                        Object contentType = XposedHelpers.callMethod(body, "contentType");
                        if (contentType != null) {
                            info.append("Content-Type: ").append(contentType.toString()).append("\n");
                        }
                    }

                    XposedBridge.log(TAG + info.toString());
                }

                @Override
                protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                    Object response = param.getResult();
                    if (response != null) {
                        int code = (int) XposedHelpers.callMethod(response, "code");
                        String message = (String) XposedHelpers.callMethod(response, "message");

                        StringBuilder info = new StringBuilder();
                        info.append("\n========== OkHttp 响应 ==========\n");
                        info.append("状态码: ").append(code).append(" ").append(message).append("\n");

                        // 获取响应头
                        Object headers = XposedHelpers.callMethod(response, "headers");
                        int size = (int) XposedHelpers.callMethod(headers, "size");
                        if (size > 0) {
                            info.append("响应头:\n");
                            for (int i = 0; i < size; i++) {
                                String name = (String) XposedHelpers.callMethod(headers, "name", i);
                                String value = (String) XposedHelpers.callMethod(headers, "value", i);
                                info.append("  ").append(name).append(": ").append(value).append("\n");
                            }
                        }

                        XposedBridge.log(TAG + info.toString());
                    }
                }
            }
        );
    }
}
