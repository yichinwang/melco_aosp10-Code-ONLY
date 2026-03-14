package com.siriusxm.emma.platform.audio;

import com.siriusxm.audio.chunk.ChunkDetail;

public class ChunkDetailImpl implements ChunkDetail {

    public static final int INVALID_INT = -1;
    public static final long INVALID_LONG = -1L;

    private final long mPlayerId;
    private final byte[] mData;
    private final long mChunkTime;
    private int mOffsetInBytes = 0;
    private final int mOffsetInMilliseconds;
    private final boolean mIsLastChunk;

    public ChunkDetailImpl(long playerId, byte[] data, long chunkTime, int offsetInMilliseconds,
            boolean isLastChunk) {
        mPlayerId = playerId;
        mData = data;
        mChunkTime = chunkTime;
        mOffsetInMilliseconds = offsetInMilliseconds;
        mIsLastChunk = isLastChunk;
    }

    public ChunkDetailImpl(long playerId, byte[] data, long chunkTime) {
        this(playerId, data, chunkTime, INVALID_INT, false);
    }

    public ChunkDetailImpl() {
        this(INVALID_LONG, null, INVALID_LONG, INVALID_INT, false);
    }

    @Override
    public long getPlayerId() {
        return mPlayerId;
    }

    @Override
    public byte[] getData() {
        return mData;
    }

    @Override
    public long getChunkTime() {
        return mChunkTime;
    }

    @Override
    public int getOffsetInBytes() {
        return mOffsetInBytes;
    }

    @Override
    public int getOffsetInMilliseconds() {
        return mOffsetInMilliseconds;
    }

    @Override
    public String toString() {
        return "ChunkDetail{"
                + "mPlayerId=" + mPlayerId
                + ", mData=" + (mData == null ? 0 : mData.length)
                + ", mChunkTime=" + mChunkTime
                + ", mOffsetInBytes=" + mOffsetInBytes
                + ", mOffsetInMilliseconds=" + mOffsetInMilliseconds
                + ", mIsLastChunk=" + mIsLastChunk
                + '}';
    }

    @Override
    public void setOffsetInBytes(int offsetInBytes) {
        mOffsetInBytes = offsetInBytes;
    }

    @Override
    public boolean isLastChunk() {
        return mIsLastChunk;
    }
}
