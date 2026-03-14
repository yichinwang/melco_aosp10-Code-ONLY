package com.siriusxm.emma.platform.http.proxy;

public enum ProxyTool implements IProxyTool {
    INSTANCE;

    @Override
    public boolean useProxy() {
        return impl.useProxy();
    }

    @Override
    public String proxyIp() {
        return impl.proxyIp();
    }

    @Override
    public int proxyPort() {
        return impl.proxyPort();
    }

    private IProxyTool impl = new NullProxyToolImpl();

    public void setImpl(IProxyTool newImpl) {
        impl = newImpl;
    }
}