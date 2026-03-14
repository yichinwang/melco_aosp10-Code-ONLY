package com.siriusxm.emma.platform.http;

import androidx.annotation.NonNull;
import java.net.HttpCookie;
import java.net.URI;
import java.util.List;

public interface CookieUtil {

    String getCookies();
    void removeAll();
    List<HttpCookie> get(URI uri);
    List<HttpCookie> get(@NonNull String domain);
    void init();
    void clearSessionCookies();
    String getEnvironmentDomain();
}
