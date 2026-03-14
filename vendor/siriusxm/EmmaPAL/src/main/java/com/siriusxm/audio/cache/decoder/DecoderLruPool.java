package com.siriusxm.audio.cache.decoder;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * This class is a simple implementation of a LRU cache (Least-Recently-Used cache) that supports
 * duplicate entries of the same identified byte[].length.
 * The purpose of this particular pool is to allow for a cache that stores unique allocations
 * dynamically (up until a max value), evicting older values, so that
 * future allocations of the same lengths allow to "hit" these pre-allocated byte[] entries,
 * preventing GC from having to free and re-allocate all of these values over time.
 * See {@link android.util.LruCache} or
 * {@link androidx.core.util.Pools.androidx.core.util.Pools.Pool}
 * for more concepts of this nature.
 */
public class DecoderLruPool implements LRUPoolCallback {

    public static final String TAG = DecoderLruPool.class.getSimpleName();
    private final int mMaxCacheSize;

    private long mCurrentCount = 0;
    private final PriorityQueue<PooledBytesEntry> mPoolPriority;
    private final HashMap<Integer, PooledBytes> mBytePool;

    private long mEvictionCount = 0, mHitCount = 0, mMissCount = 0;

    public DecoderLruPool(int maxSize) {
        mMaxCacheSize = maxSize;
        mPoolPriority = new PriorityQueue<>(maxSize);
        mBytePool = new HashMap<>(maxSize);
    }

    /**
     * Either allocate a new array of this length or retrieve a pre-allocated, unused array that is
     * available. This method will evict according to our pool's max size
     * and increment used-counts of pre-allocated entries so we can continue to add more
     * allocations
     * to our pool as needed.
     *
     * @param length The length of the array to create or index
     * @return the requested array of size length
     */
    public byte[] acquire(int length) {
        synchronized (mBytePool) {
            PooledBytes data = mBytePool.get(length);
            if (data == null) {
                data = new PooledBytes(length);
                mBytePool.put(length, data);
            }

            updatePriority(length);
            return data.acquire(this);
        }
    }

    /**
     * Reset which cached allocations have been used, to allow future requests to pull those
     * allocations again (resets all of them).
     */
    public void resetHits() {
        synchronized (mBytePool) {
            for (Map.Entry<Integer, PooledBytes> entry : mBytePool.entrySet()) {
                entry.getValue().resetIndex();
            }
        }
    }

    /**
     * Releases a specific subset of allocations from the pool (all allocations of the input
     * length).
     *
     * @param length Allocation length to remove cache for
     */
    public void release(int length) {
        synchronized (mBytePool) {
            Iterator<PooledBytesEntry> iter = mPoolPriority.iterator();
            while (iter.hasNext()) {
                PooledBytesEntry entry = iter.next();
                if (entry.getValue() == length) {
                    iter.remove();
                }
            }
            PooledBytes pooledBytes = mBytePool.get(length);
            if (pooledBytes != null) {
                mCurrentCount -= pooledBytes.size();
            }
            mBytePool.remove(length);
        }
    }

    /**
     * Clear all of the pool.
     */
    public void clear() {
        synchronized (mBytePool) {
            mCurrentCount = mMissCount = mEvictionCount = mHitCount = 0;
            mBytePool.clear();
        }
    }

    @Override
    public boolean shouldEvict() {
        return mCurrentCount >= mMaxCacheSize;
    }

    @Override
    public void evictOldest() {
        mEvictionCount++;

        PooledBytesEntry oldest = mPoolPriority.peek();
        if (oldest != null) {
            PooledBytes pooledBytes = mBytePool.get(oldest.getValue());
            if (pooledBytes != null) {
                int remaining = pooledBytes.evict();
                if (remaining <= 0) {
                    // Remove this from our priority as well
                    mBytePool.remove(oldest.getValue());
                    mPoolPriority.remove(oldest);
                }
            }
            mCurrentCount--;
        }
    }

    @Override
    public void newEntry() {
        mCurrentCount++;
        mMissCount++;
    }

    @Override
    public void cacheHit() {
        mHitCount++;
    }

    long getCurrentCount() {
        return mCurrentCount;
    }

    long getEvictionCount() {
        return mEvictionCount;
    }

    long getHitCount() {
        return mHitCount;
    }

    long getMissCount() {
        return mMissCount;
    }

    private void updatePriority(int length) {
        Iterator<PooledBytesEntry> iter = mPoolPriority.iterator();
        while (iter.hasNext()) {
            PooledBytesEntry entry = iter.next();
            if (entry.getValue() == length) {
                iter.remove();
            }
        }

        mPoolPriority.add(new PooledBytesEntry(System.currentTimeMillis(), length));
    }
}
