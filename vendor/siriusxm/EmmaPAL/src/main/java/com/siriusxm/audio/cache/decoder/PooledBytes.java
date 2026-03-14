package com.siriusxm.audio.cache.decoder;

import java.util.ArrayList;
import java.util.List;

public class PooledBytes {

    private final List<byte[]> mPool = new ArrayList<>();
    private final int mPoolBytesLength;
    private int mIndex;

    public PooledBytes(int poolBytesLength) {
        mPoolBytesLength = poolBytesLength;
        mIndex = 0;
    }

    public void resetIndex() {
        synchronized (mPool) {
            mIndex = 0;
        }
    }

    public int size() {
        return mPool.size();
    }

    public byte[] acquire(LRUPoolCallback callback) {
        synchronized (mPool) {
            if (mIndex < mPool.size()) {
                callback.cacheHit();
                return mPool.get(mIndex++);
            }

            if (callback.shouldEvict()) {
                callback.evictOldest();
            }

            byte[] data = new byte[mPoolBytesLength];
            mPool.add(data);
            mIndex++;
            callback.newEntry();
            return data;
        }
    }

    public int evict() {
        if (mPool.isEmpty()) {
            return 0;
        }

        synchronized (mPool) {
            mPool.remove(0);
            mIndex = mIndex < 1 ? 0 : mIndex - 1;

            return mPool.size();
        }
    }
}
