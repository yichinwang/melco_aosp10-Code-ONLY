package com.siriusxm.emma.platform.http.cookie;

import android.webkit.CookieSyncManager;

import java.io.IOException;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.CookieStore;
import java.net.URI;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WebkitCookieManagerProxy extends CookieManager {

    public static final String HTTPS = "https://";

    private android.webkit.CookieManager mWebkitCookieManager;
    private String mEnvironmentUrl = HTTPS;
    private String env;

    public WebkitCookieManagerProxy(String env) {
        this(null, null, env);
    }

    public WebkitCookieManagerProxy(CookieStore store, CookiePolicy cookiePolicy, String env) {
        super(store, cookiePolicy);
        this.env = env;
        mWebkitCookieManager = android.webkit.CookieManager.getInstance();
    }

    String getEnvironment() {
        if (HTTPS.equalsIgnoreCase(mEnvironmentUrl)) {
            mEnvironmentUrl = HTTPS.concat(env);
        }
        return mEnvironmentUrl;
    }

    @Override
    public void put(URI uri, Map<String, List<String>> responseHeaders) throws IOException {
        synchronized (this) {
            // make sure our args are valid
            if ((uri == null) || (responseHeaders == null)) {
                return;
            }

            if (uri.getHost() != null && uri.getHost().contains("localhost")) {
                return;
            }

            // go over the headers
            for (String headerKey : responseHeaders.keySet()) {
                // ignore headers which aren't cookie related
                if ((headerKey == null) || !(headerKey.equalsIgnoreCase("Set-Cookie2")
                        || headerKey.equalsIgnoreCase("Set-Cookie"))) {
                    continue;
                }

                // process each of the headers
                for (String headerValue : responseHeaders.get(headerKey)) {
                    mWebkitCookieManager.setCookie(getEnvironment(), headerValue);
                }
            }
            CookieSyncManager.getInstance().sync();
        }
    }

    @Override
    public Map<String, List<String>> get(URI uri, Map<String, List<String>> requestHeaders)
            throws IOException {
        synchronized (this) {
            // make sure our args are valid
            if ((uri == null) || (requestHeaders == null)) {
                throw new IllegalArgumentException("Argument is null");
            }

            // prepare our response
            Map<String, List<String>> res = new HashMap<>();

            if (uri.getHost() != null && uri.getHost().contains("localhost")) {
                return res;
            }

            // get the cookie
            String cookie = mWebkitCookieManager.getCookie(getEnvironment());

            // return it
            if (cookie != null) {
                res.put("Cookie", Collections.singletonList(cookie));
            }
            return res;
        }
    }

    @Override
    public CookieStore getCookieStore() {
        // we don't want anyone to work with this cookie store directly
        throw new UnsupportedOperationException();
    }

    public void clear() {
        mWebkitCookieManager.removeAllCookies(null);
    }

    public String getCookies() {
        return mWebkitCookieManager.getCookie(getEnvironment());
    }

    public void clearSessionCookies() {
        mWebkitCookieManager.removeSessionCookies(null);
    }
}
