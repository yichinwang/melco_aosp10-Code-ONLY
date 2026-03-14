/*
 *******************************************************************************
 *
 * BufferInputStream.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.app.stream_wrappers;

import java.io.IOException;
import java.io.InputStream;
import java.nio.Buffer;

public abstract class BufferInputStream<T extends Buffer> extends InputStream {
	private T mBuffer;

	public BufferInputStream(T buffer) {
		if (buffer == null) {
			throw new NullPointerException("Null buffer");
		}
		mBuffer = buffer;
		mBuffer.clear();
	}

	protected T getBuffer() {
		return mBuffer;
	}

	@Override
	public int available() throws IOException {
		return mBuffer.remaining();
	}

	@Override
	public void close() throws IOException {
		mBuffer.clear();
		mBuffer = null;
		super.close();
	}

	@Override
	public boolean markSupported() {
		return true;
	}

	@Override
	public synchronized void mark(int readLimit) {
		mBuffer.mark();
	}

	@Override
	public synchronized void reset() throws IOException {
		mBuffer.reset();
	}
}
