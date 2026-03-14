/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.environment;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.net.SocketAddress;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.stream.Stream;

public class SocketStub extends Socket implements Closeable {

    private final SocketInputStream mInputStream = new SocketInputStream();
    private final SocketOutputStream mOutputStream = new SocketOutputStream();

    private boolean mConnected;
    private boolean mClosed;
    private SocketAddress mEndpoint;
    private int mTimeout;

    @Override
    public void close() throws IOException {
        if (mClosed) {
            throw new IllegalStateException(this + ": Double close()");
        }
        mInputStream.close();
        mOutputStream.close();
        mClosed = true;
    }

    public boolean isClosed() {
        return mClosed;
    }

    public void connect(SocketAddress endpoint) {
        if (mConnected) {
            throw new IllegalStateException(this + ": Double connect()");
        }
        mEndpoint = endpoint;
        mConnected = true;
    }

    public boolean isConnected() {
        return mConnected;
    }

    public void connect(SocketAddress endpoint, int timeout) {
        connect(endpoint);
    }

    public SocketAddress getEndpoint() {
        return mEndpoint;
    }

    public void setSoTimeout(int timeout) {
        mTimeout = timeout;
    }

    public int getTimeout() {
        return mTimeout;
    }

    public SocketInputStream getInputStream() {
        return mInputStream;
    }

    public SocketOutputStream getOutputStream() {
        return mOutputStream;
    }

    public static class SocketInputStream extends InputStream {
        private final Queue<Byte> mBytes = new ArrayDeque<>();

        SocketInputStream() {}

        @Override
        public synchronized int read() {
            Byte byteItem = mBytes.poll();
            int result;
            if (byteItem == null) {
                result = -1;
            } else {
                result = byteItem.intValue();
            }
            return result;
        }

        public void addBytesToRead(byte[] bytes) {
            for (byte b : bytes) {
                mBytes.add(b);
            }
        }
    }

    public static class SocketOutputStream extends OutputStream {
        private final Queue<Byte> mBytes = new ArrayDeque<>();

        SocketOutputStream() {}

        @Override
        public void write(int b) throws IOException {
            mBytes.add((byte) b);
        }

        public byte[] getWrittenBytes(int amount) {
            int length = Math.min(amount, mBytes.size());
            byte[] result = new byte[length];
            for (int pos = 0; pos < length; ++pos) {
                result[pos] = mBytes.remove();
            }
            return result;
        }

        public byte[] getWrittenBytes() {
            return getWrittenBytes(mBytes.size());
        }
    }
}
