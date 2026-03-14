package com.siriusxm.audio.cache.decoder;

public interface LRUPoolCallback {
    boolean shouldEvict();
    void evictOldest();
    void newEntry();
    void cacheHit();
}
