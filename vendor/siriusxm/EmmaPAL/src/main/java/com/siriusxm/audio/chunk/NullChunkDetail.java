package com.siriusxm.audio.chunk;

public class NullChunkDetail implements ChunkDetail {

    @Override
    public long getPlayerId() {
        return 0;
    }

    @Override
    public byte[] getData() {
        return new byte[0];
    }

    @Override
    public long getChunkTime() {
        return 0;
    }

    @Override
    public int getOffsetInBytes() {
        return 0;
    }

    @Override
    public int getOffsetInMilliseconds() {
        return 0;
    }

    @Override
    public void setOffsetInBytes(int offsetInBytes) {
        // no-op
    }

    @Override
    public boolean isLastChunk() {
        return false;
    }
}
