package com.siriusxm.emma.platform.http;

import java.util.Map;

public interface ApiRouter {

    byte[] getHeader(String name);

    byte[] getResponse(String url);

    byte[] postResponse(String method, String url, byte[] data);

    void requestDataSent(String data);

    void setHeaders(Map<String, String> headers);

    void clearHeaders();

}
