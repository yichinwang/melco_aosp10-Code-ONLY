package com.siriusxm.audio.chunk;

public interface ChunkDetail {
    long getPlayerId();

    byte[] getData();

    long getChunkTime();

    int getOffsetInBytes();

    int getOffsetInMilliseconds();

    void setOffsetInBytes(int offsetInBytes);

    boolean isLastChunk();
}
