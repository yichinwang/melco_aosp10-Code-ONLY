package com.siriusxm.emma.platform.http.proxy;

public interface IProxyTool {
    boolean useProxy();
    String proxyIp();
    int proxyPort();
}
