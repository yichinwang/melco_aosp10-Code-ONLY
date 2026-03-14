package com.sxm.sxedl.remote.localsocket;

import android.net.LocalSocket;
import android.net.LocalSocketAddress;

import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.BufferedInputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.Permission;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class LocalSocketConnection extends HttpURLConnection {
    private static final String HTTP_VERSION = "1.1";
    private static final int STATUS_UNDEFINED = -1;
    private LocalSocketAddress mAddress;
    private String mPathQuery;
    private LocalSocket mSock = null;
    private int mResponseCode = STATUS_UNDEFINED;
    private List<String> mHeaders = null;
    // This output may be used before establishing a connection
    private HttpRequestOutputStream mOutputStream = new HttpRequestOutputStream();

    // Automatically closes socket when both input and output streams are closed.
    private static class StreamTrackingLocalSocket extends LocalSocket {
        @Override
        public void connect(LocalSocketAddress endpoint) throws IOException {
            super.connect(endpoint);
            // overriding OutputStream.close
            mOutputStream = new FilterOutputStream(StreamTrackingLocalSocket.super.getOutputStream()) {
                @Override
                public void write(byte[] b, int off, int len) throws IOException {
                    // FilterOutputStream's implementation writes bytes one by one.
                    out.write(b, off, len);
                }
                @Override
                public void close() throws IOException {
                    // don't close stream to keep the socket open
                    StreamTrackingLocalSocket.this.shutdownOutput();
                }
            };
            // overriding OutputStream.close
            mInputStream = new BufferedInputStream(super.getInputStream()) {
                @Override
                public void close() throws IOException {
                    // don't close stream to keep the socket open
                    StreamTrackingLocalSocket.this.shutdownInput();
                }
            };
        }

        @Override
        public void shutdownInput() throws IOException {
            super.shutdownInput();
            mInputClosed = true;
            if (mOutputClosed) {
                super.close();
            }
        }

        @Override
        public boolean isInputShutdown() {
            return mInputClosed;
        }

        @Override
        public void shutdownOutput() throws IOException {
            super.shutdownOutput();
            mOutputClosed = true;
            if (mInputClosed) {
                super.close();
            }
        }

        @Override
        public boolean isOutputShutdown() {
            return mOutputClosed;
        }

        @Override
        /**
         * This stream has different "close" behavior.
         */
        public InputStream getInputStream() throws IOException {
            return mInputStream;
        }

        @Override
        /**
         * This stream has different "close" behavior.
         */
        public OutputStream getOutputStream() throws IOException {
            return mOutputStream;
        }

        private InputStream mInputStream = null;
        private OutputStream mOutputStream = null;
        private boolean mInputClosed = false;
        private boolean mOutputClosed = false;
    }

    /**
     * This output stream accumulates all the written data until flushTo method is called.
     */
    private class HttpRequestOutputStream extends OutputStream {
        private static final int BUFFER_SIZE = 4096;
        private final List<byte[]> mBuffers = new ArrayList<byte[]>();
        private long mLength = 0;
        private long mFixedLength = -1;
        private boolean mHeadersSent = false;
        private boolean mClosed = false;

        HttpRequestOutputStream() {
            mBuffers.add(new byte[BUFFER_SIZE]);
        }

        @Override
        public void write(int b) throws IOException {
            byte[] arr = new byte[1];
            arr[0] = (byte)b;
            write(arr);
        }

        @Override
        public void write(byte[] b) throws IOException {
            write(b, 0, b.length);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            if (mClosed) {
                throw new IllegalStateException("already closed");
            }
            if (connected) {
                // write to connected socket (e.g. uploading large file)
                checkHeaders();
                checkBody();
                mSock.getOutputStream().write(b, off, len);
                return;
            } // else write to the buffer
            while(len > 0) {
                byte[] currBuf = mBuffers.get(mBuffers.size() - 1);

                int leftInBuf = BUFFER_SIZE - (int)(mLength % BUFFER_SIZE);
                if (leftInBuf > 0) {
                    int toWrite = Math.min(len, leftInBuf);

                    System.arraycopy(b, off, currBuf, BUFFER_SIZE - leftInBuf, toWrite);
                    len -= toWrite;
                    off += toWrite;
                    mLength += toWrite;
                    leftInBuf -= toWrite;
                }

                if (leftInBuf == 0) {
                    mBuffers.add(new byte[BUFFER_SIZE]);
                }
            }
        }

        @Override
        public void flush() throws IOException {
            if (mClosed) {
                throw new IllegalStateException("already closed");
            }
            if (connected) {
                checkHeaders();
                checkBody();
                mSock.getOutputStream().flush();
            } // else do nothing
        }

        @Override
        public void close() throws IOException {
            if (!connected) {
                return; // not yet connected
            }
            if (mClosed) {
                return; // already closed
            }
            checkHeaders();
            checkBody();
            mClosed = true;
            mSock.getOutputStream().close();
        }

        public void setFixedLengthStreamingMode(long contentLength) {
            if (connected) {
                throw new IllegalStateException("already connected");
            }
            mFixedLength = contentLength;
        }

        private void checkHeaders() throws IOException {
            if (mHeadersSent) {
                return; // can send headers only once
            }
            String headers = formatHeaders();
            mSock.getOutputStream().write(headers.getBytes());
            mHeadersSent = true;
        }

        private void checkBody() throws IOException {
            if(mLength > 0) {
                for (int i = 0; i < mBuffers.size(); i++) {

                    byte[] currBuf = mBuffers.get(i);
                    int size = BUFFER_SIZE;
                    if (i == mBuffers.size() - 1) {
                        // last buffer
                        size = (int)(mLength % BUFFER_SIZE);
                    }
                    if (size > 0) {
                        mSock.getOutputStream().write(currBuf, 0, size);
                    }
                }

                mBuffers.clear();
                mBuffers.add(new byte[BUFFER_SIZE]);
                mLength = 0;
            }
        }

        private String formatHeaders() throws IOException {
            StringBuilder sb = new StringBuilder();
            if("POST".equals(getRequestMethod())) {
                sb.append("POST ");
            } else if("GET".equals(getRequestMethod())) {
                sb.append("GET ");
            } else {
                throw new IOException("Unsupported method " + getRequestMethod());
            }

            sb.append(mPathQuery);
            sb.append(" HTTP/1.0\r\n");
            sb.append("Host: ").append(mAddress.getName()).append("\r\n");

            if (mFixedLength != -1) {
                sb.append("Content-Length: ").append(mFixedLength).append("\r\n");
            } else {
                sb.append("Content-Length: ").append(mLength).append("\r\n");
            }

            // force server to close LocalSocket connection
            sb.append("Connection: close\r\n");
            synchronized(LocalSocketConnection.this) {
                for(Map.Entry<String,List<String>> e: mRequestProps.entrySet()) {
                    if(e.getValue().isEmpty() == false) {
                        sb.append(e.getKey());
                        sb.append(": ");
                        sb.append(e.getValue().get(0));
                        sb.append("\r\n");
                    }
                }
            }
            sb.append("\r\n");
            return sb.toString();
        }
    }

    /**
     * Constructs a URL connection to the specified local socket. A connection to
     * the object referenced by the URL is not created.
     *
     * @param address socket name.
     */
    LocalSocketConnection(LocalSocketAddress address, String pathquery) throws java.net.MalformedURLException {
        super(new URL("http", (address.getNamespace() == LocalSocketAddress.Namespace.ABSTRACT)? "@" : "" + address.getName(), pathquery));
        mAddress = address;
        mPathQuery = "/" + pathquery;
    }

    @Override
    public synchronized void connect() throws IOException {
        if(connected == false) {
            mSock = new StreamTrackingLocalSocket(); // LocalSocket.SOCKET_STREAM by default
            try{
                mSock.connect(mAddress);
            }catch (IOException e) {
                if (mAddress.getNamespace() == LocalSocketAddress.Namespace.ABSTRACT) {
                    throw new IOException("Can't connect to ANS socket '" + mAddress.getName() + "'", e);
                } else {
                    throw new IOException("Can't connect to FS socket '" + mAddress.getName() + "'", e);
                }
            }
            connected = true;
            mOutputStream.checkHeaders();
            mOutputStream.checkBody();
        } else {
            throw new IOException("Already connected");
        }
    }

    private List<String> readHeaders() throws IOException {
        Vector<String> res = new Vector<String>();
        StringBuilder sb = new StringBuilder();

        int c;
        boolean lastCr = false;
        while((c = mSock.getInputStream().read()) != -1) {
            sb.append((char)c);
            if(c == '\n' && lastCr) {
                String str = sb.toString();
                res.add(str);
                boolean thisEmptyLine = str.equals("\r\n");
                if(thisEmptyLine) {
                    break;
                }
                sb.setLength(0);
            }

            lastCr = (c == '\r');
        }
        return res;
    }

    private final static Pattern FIRST_LINE_PATTERN = Pattern.compile("HTTP/(\\d\\.\\d) (\\d\\d\\d) .+\\r\\n");

    @Override
    public synchronized InputStream getInputStream() throws IOException {
        if(!connected) {
            connect();
        }
        // send request and close output
        mOutputStream.close();
        if (mHeaders == null) {
            mHeaders = readHeaders();
            if (mHeaders.size() < 2) {   // first line + empty line
                throw new IOException("Malformed HTTP response");
            }

            for (String s : mHeaders) {
                if (mResponseCode == STATUS_UNDEFINED) {
                    Matcher m = FIRST_LINE_PATTERN.matcher(s);
                    if (m.matches() == false) {
                        throw new IOException("Malformed HTTP response " + s);
                    }
                    String ver = m.group(1);
                    String status = m.group(2);
                    if (HTTP_VERSION.equals(ver) == false) {
                        throw new IOException("Unsupported HTTP version " + ver);
                    }
                    mResponseCode = Integer.parseInt(status);
                } else {
                    // skip headers
                    break;
                }
            }
        }

        if(mResponseCode == STATUS_UNDEFINED) {
            throw new IOException("Stream format error");
        }
        return mSock.getInputStream();
    }

    @Override
    public OutputStream getOutputStream() throws IOException {
        return mOutputStream;
    }

    @Override
    public synchronized int getResponseCode() {
        try {
            getInputStream();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return mResponseCode;
    }

    @Override
    public synchronized void disconnect() {
        if(connected) {
            try {
                mSock.close();
                // keep "connected" flag because LocalSocketConnection is not re-usable.
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public boolean usingProxy() {
        return false;
    }

    @Override
    public synchronized InputStream getErrorStream() {
        try {
            return mSock.getInputStream();
        } catch (Exception e) {
            return null;
        }
    }

    private final Map<String, List<String>> mRequestProps = new HashMap<String, List<String>>();

    @Override
    public synchronized void setRequestProperty(String key, String value) {
        if(connected) {
            throw new IllegalStateException("already connected");
        }
        List<String> v = mRequestProps.get(key);
        if(v == null) {
            v = new Vector<String>();
            v.add(value);
            mRequestProps.put(key, v);
        } else {
            v.add(value);
        }
    }

    @Override
    public synchronized void addRequestProperty(String key, String value) {
        if(connected) {
            throw new IllegalStateException("already connected");
        }
        if(mRequestProps.containsKey(key)) {
            return;
        }
        this.setRequestProperty(key, value);
    }

    @Override
    public synchronized String getRequestProperty(String key) {
        if(connected) {
            throw new IllegalStateException("already connected");
        }
        List<String> v = mRequestProps.get(key);
        if(v == null || v.size() == 0) {
            return null;
        }
        return v.get(0);
    }

    @Override
    public Map<String, List<String>> getRequestProperties() {
        if(connected) {
            throw new IllegalStateException("already connected");
        }

        return Collections.unmodifiableMap(mRequestProps);
    }

    @Override
    public void setDefaultUseCaches(boolean defaultusecaches) {
        throw new UnsupportedOperationException();
    }

    // *****************************************************************************************
    // HttpURLConnection/URLConnection methods that we do not currently need/support. Stub them.
    // *****************************************************************************************
    @Override
    public String getHeaderFieldKey(int n) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setFixedLengthStreamingMode(int contentLength) {
        mOutputStream.setFixedLengthStreamingMode(contentLength);
    }

    // Appears in API 19
    public void setFixedLengthStreamingMode(long contentLength) {
        mOutputStream.setFixedLengthStreamingMode(contentLength);
    }

    @Override
    public void setChunkedStreamingMode(int chunklen) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getHeaderField(int n) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setInstanceFollowRedirects(boolean followRedirects) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getInstanceFollowRedirects() {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getResponseMessage() throws IOException {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getHeaderFieldDate(String name, long Default) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Permission getPermission() throws IOException {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getContentLength() {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getContentType() {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getContentEncoding() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getExpiration() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getDate() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getLastModified() {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getHeaderField(String name) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map<String, List<String>> getHeaderFields() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getHeaderFieldInt(String name, int Default) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Object getContent() throws IOException {
        throw new UnsupportedOperationException();
    }

    @Override
    public Object getContent(Class[] classes) throws IOException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setIfModifiedSince(long ifmodifiedsince) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getIfModifiedSince() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean getDefaultUseCaches() {
        throw new UnsupportedOperationException();
    }


}
