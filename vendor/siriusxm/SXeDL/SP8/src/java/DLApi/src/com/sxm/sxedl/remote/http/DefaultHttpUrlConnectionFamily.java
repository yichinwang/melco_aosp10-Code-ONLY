package com.sxm.sxedl.remote.http;

public class DefaultHttpUrlConnectionFamily implements HttpConnectionFamily {
    private boolean isFormatOK(String addr) {
        if (addr.indexOf(':') == -1) {
            return false;
        }
        // there may be other checks
        return true;
    }

    @Override
    public HttpConnectionFactory getForAddress(String addr) {
        if (isFormatOK(addr) == false) {
            return null;
        }
        String[] parts = addr.split(":");
        return new DefaultHttpUrlConnectionFactory(parts[0], Integer.valueOf(parts[1]));
    }
}
