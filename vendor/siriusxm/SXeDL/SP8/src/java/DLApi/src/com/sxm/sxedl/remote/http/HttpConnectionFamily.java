package com.sxm.sxedl.remote.http;

public interface HttpConnectionFamily {
    HttpConnectionFactory getForAddress(String addr);
}
