package com.sxm.sxedl.remote.localsocket;

import android.net.LocalSocketAddress;

import com.sxm.sxedl.remote.http.HttpConnectionFactory;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

public class DefaultLocalSocketConnectionFactory implements HttpConnectionFactory {
    private final LocalSocketAddress mAddress;

    public DefaultLocalSocketConnectionFactory(String serverAddr) {
        if (serverAddr.charAt(0) == '@') {
            mAddress = new LocalSocketAddress(serverAddr.substring(1), LocalSocketAddress.Namespace.ABSTRACT);
        } else {
            mAddress = new LocalSocketAddress(serverAddr, LocalSocketAddress.Namespace.FILESYSTEM);
        }
    }

    @Override
    public HttpURLConnection getConnection(String path) throws  IOException {
        return new LocalSocketConnection(mAddress, path);
    }
}
