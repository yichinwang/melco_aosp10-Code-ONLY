package com.siriusxm.audio.player;

import android.media.MediaDataSource;

import java.io.IOException;

public class Mp4DataSource extends MediaDataSource {
    private byte[] mp4Buffer;

    public Mp4DataSource(byte[] buffer){
        this.mp4Buffer = buffer;
    }

    @Override
    public int readAt(long position, byte[] buffer, int offset, int size) throws IOException {
        int length = mp4Buffer.length;
        if (position >= length) {
            return -1; // -1 indicates EOF
        }
        if (position + size > length) {
            size -= (position + size) - length;
        }
        System.arraycopy(mp4Buffer, (int)position, buffer, offset, size);
        return size;
    }

    @Override
    public long getSize() throws IOException {
        return mp4Buffer.length;
    }

    @Override
    public void close() throws IOException {

    }
}
