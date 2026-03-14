package com.siriusxm.emma.platform.http.cookie;

import com.siriusxm.emma.platform.http.CookieUtil;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.annotation.VisibleForTesting;

import java.net.HttpCookie;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

public class DefaultCookieUtil implements CookieUtil {

    private WebkitCookieManagerProxy mWebkitCookieManagerProxy;

    private final Context context;

    private String domain;

    public DefaultCookieUtil(Context context, String domain) {
        this.context = context;
        this.domain = domain;
    }

    @Override
    public void init() {
        // build our .net cookie manager
        initCookieManager();

        // magic starts here
        mWebkitCookieManagerProxy = initWebkitCookieManager();

        // clear old session cookies
        clearSessionCookies();
    }

    @Override
    public void clearSessionCookies() {
        mWebkitCookieManagerProxy.clearSessionCookies();
    }

    @Override
    public String getEnvironmentDomain() {
        return domain;
    }

    // Below code requires Android environment, can't be tested in pure junit tests
    public void initCookieManager() {
        android.webkit.CookieSyncManager.createInstance(context);
        // unrelated, just make sure cookies are generally allowed
        android.webkit.CookieManager.getInstance().setAcceptCookie(true);
    }

    public WebkitCookieManagerProxy initWebkitCookieManager() {
        WebkitCookieManagerProxy webkitCookieManagerProxy =
                new WebkitCookieManagerProxy(null, java.net.CookiePolicy.ACCEPT_ALL,
                        domain);
        java.net.CookieHandler.setDefault(webkitCookieManagerProxy);
        return webkitCookieManagerProxy;
    }

    @Override
    public String getCookies() {
        checkValid();
        return mWebkitCookieManagerProxy.getCookies();
    }

    @Override
    public void removeAll() {
        checkValid();
        mWebkitCookieManagerProxy.clear();
    }

    @Override
    public List<HttpCookie> get(URI uri) {
        List<HttpCookie> cookies = new ArrayList<>();
        String cookieStrings = getCookies();
        for (String cookie : cookieStrings.split(";")) {
            if (cookie != null && !cookie.isEmpty()) {
                cookies.add(HttpCookie.parse(cookie).get(0));
            }
        }
        return cookies;
    }

    @Override
    public List<HttpCookie> get(@NonNull String domain) {
        return get(URI.create(domain));
    }

    private void checkValid() {
        if (mWebkitCookieManagerProxy == null) {
            throw new IllegalStateException("CookieUtil has not been initialized");
        }
    }

    @VisibleForTesting
    public WebkitCookieManagerProxy getWebkitCookieManagerProxy() {
        return mWebkitCookieManagerProxy;
    }
}
