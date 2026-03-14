package com.sxm.sxedl.remote.localsocket;

import com.sxm.sxedl.remote.http.HttpConnectionFactory;
import com.sxm.sxedl.remote.http.HttpConnectionFamily;

import java.io.IOException;

public class DefaultLocalSocketConnectionFamily implements HttpConnectionFamily {
    private boolean isFormatOK(String addr) {
        if (addr.indexOf(':') != -1) {
            return false; // has to be no port number
        }
        // there may be other checks
        return true;
    }

    @Override
    public HttpConnectionFactory getForAddress(String addr) {
        if (isFormatOK(addr) == false) {
            return null;
        }
        return new DefaultLocalSocketConnectionFactory(addr);
    }
}
