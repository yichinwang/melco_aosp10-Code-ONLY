package com.sxm.sxedl.remote.http;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

public class DefaultHttpUrlConnectionFactory implements HttpConnectionFactory {
    private final String mPathPrefix;

    public DefaultHttpUrlConnectionFactory(String serverAddr, int serverPort) {
        mPathPrefix = "http://" + serverAddr + ":" + serverPort + "/";
    }
    @Override
    public HttpURLConnection getConnection(String path) throws  IOException {
        String fullPath = mPathPrefix + path;

        URL url = new URL(fullPath);

        return (HttpURLConnection) url.openConnection();
    }
}
