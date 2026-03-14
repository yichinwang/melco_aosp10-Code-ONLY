package com.siriusxm.emma.platform.http;

import androidx.annotation.VisibleForTesting;
import android.util.Log;

import com.siriusxm.emma.platform.http.proxy.ProxyTool;

import java.net.HttpCookie;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;

public enum JniNetworkRequestFactory {
    INSTANCE;

    public static final String TAG = JniNetworkRequestFactory.class.getSimpleName();

    public static final String COOKIES_HEADER = "Set-Cookie";

    // region Native methods
    public static native void callbackWithResponse(long nativePtr, byte[] response, long code, int responseLength, byte[] protocol, byte[] requestHeaders, byte[] responseHeaders, long[] timings);

    private native void initNative();
    private native void teardownNative();
    // endregion

    private ScheduledThreadPoolExecutor scheduledThreadPoolExecutor = null;
    private CookieUtil mCookieUtil;
    private ProxyTool mProxyTool;

    public synchronized void init(CookieUtil cookieUtil, ProxyTool proxyTool) {
        mCookieUtil = cookieUtil;
        mProxyTool = proxyTool;
        scheduledThreadPoolExecutor = new ScheduledThreadPoolExecutor(1);
        initNative();
    }

    public synchronized void teardown() {
        teardownNative();
        if(scheduledThreadPoolExecutor == null) {
            throw new IllegalStateException("scheduledThreadPoolExecutor is null");
        }
        scheduledThreadPoolExecutor.shutdownNow();

        mCookieUtil = null;
        mProxyTool = null;
    }

    public JniNetworkRequest create(long nativePtr) {
        if(scheduledThreadPoolExecutor == null) {
            throw new IllegalStateException("scheduledThreadPoolExecutor is null");
        }
        return new JniNetworkRequest(nativePtr, mCookieUtil, scheduledThreadPoolExecutor, mRequestHeaders, mProxyTool);
    }

    // region Proxy specific
    public synchronized ProxyTool getProxyTool() {
        return mProxyTool;
    }

    public synchronized void setProxyTool(ProxyTool proxyTool) {
        mProxyTool = proxyTool;
    }
    // endregion


    // region called by jni
    private final Map<String, String> mRequestHeaders = new ConcurrentHashMap<>();

    public void setHeader(byte[] header, byte[] value) {
        if (header == null) {
            return;
        }

        // Add or remove a header according to value
        if (value == null) {
            mRequestHeaders.remove(new String(header));
        } else {
            mRequestHeaders.put(new String(header), new String(value));
        }
    }

    public byte[] getCookie(byte[] domain, byte[] name) {
        synchronized (mCookieUtil) {
            String domainStr = new String(domain);
            String nameStr = new String(name);
            List<HttpCookie> cookies = mCookieUtil.get(domainStr);
            for (HttpCookie cookie : cookies) {
                if (nameStr.equalsIgnoreCase(cookie.getName())) {
                    return cookie.getValue() == null ? "".getBytes() : cookie.getValue().getBytes();
                }
            }
            return "".getBytes();
        }
    }

    public void clearSessionCookies() {
        synchronized (mCookieUtil) {
            Log.d(TAG, "clearSessionCookies");
            mCookieUtil.removeAll();
        }
        mRequestHeaders.clear();
    }

    public void clearPersistentCookies() {
        synchronized (mCookieUtil) {
            Log.d(TAG, "clearPersistentCookies");
            mCookieUtil.removeAll();
        }
        mRequestHeaders.clear();
    }

    public boolean supportsPostChunked() {
        return false;
    }
    // endregion

    void clearHeaders() {
        Log.d(TAG, "clearHeaders");
        mRequestHeaders.clear();
    }

    @VisibleForTesting
    Map<String, String> getRequestHeaders() {
        return mRequestHeaders;
    }

    @VisibleForTesting
    ScheduledExecutorService getScheduledThreadPoolExecutor() {
        return scheduledThreadPoolExecutor;
    }
}
