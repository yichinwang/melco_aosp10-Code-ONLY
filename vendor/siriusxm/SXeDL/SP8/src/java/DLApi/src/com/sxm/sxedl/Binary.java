package com.sxm.sxedl;

import java.io.InputStream;

@com.fasterxml.jackson.databind.annotation.JsonSerialize(using = BinarySerializer.class)
public class Binary {
    private InputStream mInputStream;
    private long mSize = -1;

    /**
     * Set input stream of an unknown size. Data is read till the end.
     * @param is
     */
    public void setInputStream(InputStream is) {
        mInputStream = is;
        mSize = -1;
    }

    /**
     * Set input stream of a known size.
     * Setting data size in advance helps avoiding extra buffering for IPC.
     * Data is read till the end and the stream must provide exactly expected amount of data,
     * otherwise IOException will be thrown during an attempt to send this object over IPC.
     * @param is input stream
     * @param size size of the input stream
     */
    public void setInputStream(InputStream is, long size) {
        mInputStream = is;
        mSize = size;
    }

    public InputStream getInputStream() {
        return mInputStream;
    }

    /**
     * @return data size or -1.
     */
    public long getSize() {
        return mSize;
    }
}
