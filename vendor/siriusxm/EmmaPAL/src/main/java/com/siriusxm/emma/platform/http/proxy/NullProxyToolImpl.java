package com.siriusxm.emma.platform.http.proxy;

class NullProxyToolImpl implements IProxyTool {

    @Override
    public boolean useProxy() {
        return false;
    }

    @Override
    public String proxyIp() {
        return "127.0.0.1";
    }

    @Override
    public int proxyPort() {
        return 8888;
    }
}
