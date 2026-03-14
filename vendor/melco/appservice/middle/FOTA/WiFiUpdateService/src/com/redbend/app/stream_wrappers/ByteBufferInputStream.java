/*
 *******************************************************************************
 *
 * ByteBufferInputStream.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.app.stream_wrappers;

import java.io.IOException;
import java.nio.ByteBuffer;

public class ByteBufferInputStream extends BufferInputStream<ByteBuffer> {

	public ByteBufferInputStream(ByteBuffer buffer) {
		super(buffer);
	}

	@Override
	public int read() throws IOException {
		if (!getBuffer().hasRemaining()) {
			return -1;
		}
		return getBuffer().get() & 0xFF;
	}

	@Override
	public int read(byte[] b, int off, int len) throws IOException {
		if (!getBuffer().hasRemaining()) {
			return -1;
		}
		int length = Math.min(len, this.available());
		getBuffer().get(b, off, length);
		return length;
	}
}
