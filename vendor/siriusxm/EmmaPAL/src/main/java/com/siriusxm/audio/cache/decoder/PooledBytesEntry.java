package com.siriusxm.audio.cache.decoder;

public class PooledBytesEntry implements Comparable<PooledBytesEntry> {
    private final long mTime;
    private final int mValue;

    public PooledBytesEntry(long time, int value) {
        mTime = time;
        mValue = value;
    }

    public long getTime() {
        return mTime;
    }

    public int getValue() {
        return mValue;
    }

    @Override
    public int compareTo(PooledBytesEntry another) {
        return (int) (mTime - another.mTime);
    }
}
