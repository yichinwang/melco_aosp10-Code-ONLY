package com.sxm.sxedl.remote.http;

import java.io.IOException;
import java.net.HttpURLConnection;

public interface HttpConnectionFactory {
    HttpURLConnection getConnection(String path) throws IOException;
}
