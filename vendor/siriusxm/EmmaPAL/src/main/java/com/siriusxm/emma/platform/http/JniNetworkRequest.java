package com.siriusxm.emma.platform.http;

import android.annotation.SuppressLint;
import androidx.annotation.NonNull;
import androidx.annotation.VisibleForTesting;
import android.util.Log;

import com.siriusxm.emma.platform.http.proxy.ProxyTool;
import com.siriusxm.emmapal.BuildConfig;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLDecoder;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.siriusxm.emma.platform.http.JniNetworkRequestFactory.COOKIES_HEADER;
import static com.siriusxm.emma.platform.http.JniNetworkRequestFactory.callbackWithResponse;

@SuppressWarnings("unused")
public class JniNetworkRequest {

    public native byte[] getChunk(long nativePtr);

    private static final String TAG = JniNetworkRequest.class.getSimpleName();

    private static final String METHOD_PUT = "PUT";
    private static final String METHOD_POST = "POST";
    private static final String METHOD_GET = "GET";
    private static final String METHOD_DELETE = "DELETE";

    private static final long INVALID_PTR = -1;

    // Currently set to 0 according to internal CCL error logic implementation but shall be set to 408 according to HTTP spec
    private static final int TRANSMISSION_TIMEOUT_RESPONSE_CODE = 0;

    private static final int DEFAULT_RESPONSE_CODE = 0;

    public static final byte[] EMPTY_RESPONSE = new byte[0];
    public static final long[] EMPTY_TIMINGS = new long[0];

    // For testing
    private static ApiRouter sApiRouter;

    private final CookieUtil mCookieUtil;

    private final ScheduledThreadPoolExecutor mExecutor;

    // Request specific headers
    private final Map<String, String> mResponseHeaders = new HashMap<>();

    private final Map<String, String> mRequestHeaders;

    private final String mUserAgentDefault = "SXM360L/Android";

    private static final String mExceptionDescription = "We caught an exception ";

    private final Pattern mACdetected = Pattern.compile("\\.aac\\?|\\.m3u8\\?|\\/key\\/");

    private String mUrl;    // For debugging urls in hprof tracing


    // Params
    private final AtomicLong mNativePtr;
    private final ProxyTool mProxyTool;

    private final Object nativeLock = new Object();

    public JniNetworkRequest(
            long nativePtr,
            @NonNull CookieUtil cookieUtil,
            @NonNull ScheduledThreadPoolExecutor executor,
            Map<String, String> requestHeaders,
            @NonNull ProxyTool proxyTool) {
        mNativePtr = new AtomicLong(nativePtr);
        mCookieUtil = cookieUtil;
        mExecutor = executor;
        mRequestHeaders = requestHeaders;
        mProxyTool = proxyTool;
    }

    // region Worker calls
    private static class ResponseDataCallback {
        private final WeakReference<JniNetworkRequest> jniReqRef;
        private final byte[] reqUrl;
        private final byte[] reqData;

        ResponseDataCallback(JniNetworkRequest jniReq, byte[] url, byte[] data) {
            jniReqRef = new WeakReference<>(jniReq);
            reqUrl = url;
            reqData = data;
        }

        void responseHeaders(Map<String, List<String>> headerFields) {
        }

        void response(int code, byte[] response, byte[] protocol, byte[] requestHeaders, byte[] responseHeaders, long[] timings) {
        }
    }

    private void getNetworkResponse(final byte[] inUrl, final ResponseDataCallback callback) {
    }

    private void postNetworkResponse(final byte[] inMethod, final byte[] inUrl, final byte[] data, final ResponseDataCallback callback) {
    }
    // endregion

    private void callToNativeOnResponse(byte[] response, long code, byte[] protocol, byte[] requestHeaders, byte[] responseHeaders, long[] timings) {
        synchronized (nativeLock) {
            long nativePtr = mNativePtr.getAndSet(INVALID_PTR);
            if (nativePtr != INVALID_PTR) {
                // the following native callback shall be called only once because
                // it destroys the native request object and releases global reference to this java object
                callbackWithResponse(nativePtr, response, code, response.length, protocol, requestHeaders, responseHeaders, timings);
            }
        }

    }

    // region JNI Interface (called by C)
    public void getNetworkResponse(final byte[] inUrl) {
    }

    public void postNetworkResponse(final byte[] inMethod, final byte[] inUrl, final byte[] data) {
    }

    public void postChunkedNetworkResponse(final byte[] inMethod, final byte[] inUrl, final byte[] data) {
    }

    public byte[] getHeader(byte[] name) {
        return EMPTY_RESPONSE;
    }

    public void cancel() {
    }

    public boolean isCancelled() {
        return false;
    }

    public void unsubscribeFromJNICallbacks() {
        synchronized (nativeLock) {
            mNativePtr.set(INVALID_PTR);
        }
    }
    // endregion

    boolean checkPostRoutedResponse(String inMethod, String inUrl, byte[] data,
                                    ResponseDataCallback callback) {
        if (sApiRouter != null) {
            byte[] response = sApiRouter.postResponse(inMethod, inUrl, data);
            if (response != null) {
                Log.d(TAG, "Routing response to ApiRouter: " + inUrl);
                sApiRouter.requestDataSent(new String(data));
                callback.response(HttpURLConnection.HTTP_OK, response, EMPTY_RESPONSE, EMPTY_RESPONSE, EMPTY_RESPONSE, EMPTY_TIMINGS);
            } else {
                callback.response(HttpURLConnection.HTTP_NOT_FOUND, EMPTY_RESPONSE, EMPTY_RESPONSE, EMPTY_RESPONSE, EMPTY_RESPONSE, EMPTY_TIMINGS);
            }
            return true;
        }
        return false;
    }

    boolean checkGetRoutedResponse(String inUrl, ResponseDataCallback callback) {
        if (sApiRouter != null) {
            byte[] response = sApiRouter.getResponse(inUrl);
            if (response != null) {
                Log.d(TAG, "Routing response to ApiRouter: " + inUrl);
                callback.response(HttpURLConnection.HTTP_OK, response, EMPTY_RESPONSE, EMPTY_RESPONSE, EMPTY_RESPONSE, EMPTY_TIMINGS);
            } else {
                callback.response(HttpURLConnection.HTTP_NOT_FOUND, EMPTY_RESPONSE, EMPTY_RESPONSE, EMPTY_RESPONSE, EMPTY_RESPONSE, EMPTY_TIMINGS);
            }
            return true;
        }
        return false;
    }

    @VisibleForTesting
    public boolean isRedirect(int responseCode) {
        return responseCode != HttpURLConnection.HTTP_OK
                && (responseCode == HttpURLConnection.HTTP_MOVED_TEMP
                    || responseCode == HttpURLConnection.HTTP_MOVED_PERM
                    || responseCode == HttpURLConnection.HTTP_SEE_OTHER);
    }

    // region Testing
    public static void setApiRouter(ApiRouter apiRouter) {
        sApiRouter = apiRouter;
    }
    // endregion

    // region debug log
    private static void logResponse(String url, byte[] data) {
        if (url.contains(".aac") || url.contains(".png") || url.contains(".jpeg") || url.contains(".jpg") || url.contains(".bmp")) {
            return;
        }

        String response = new String(data);
        longLog(response);
    }

    public static void longLog(String str) {
        if (str.length() > 4000) {
            Log.v(TAG, str.substring(0, 4000));
            longLog(str.substring(4000));
        } else {
            Log.v(TAG, str);
        }
    }
    // endregion
}
