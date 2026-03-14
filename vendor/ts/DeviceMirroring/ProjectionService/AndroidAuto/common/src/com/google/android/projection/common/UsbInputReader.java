/*
 * Copyright (C) 2013 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.android.projection.common;

import java.io.IOException;

/**
 * InputStream that handles USB reads properly.
 */
public class UsbInputReader {

    private final int mMinBufferLength;
    private final byte[] mBufferFragment;
    private int mFragBufferEndPosition = 0;
    private int mFragBufferStartPosition = 0;
    private final RawUsbInputReader mUsbInputReader;

    public interface RawUsbInputReader {
        public int read(byte[] buffer, int byteOffset, int byteCount) throws IOException;
    }

    public UsbInputReader(RawUsbInputReader usbInputReader, int minReadLength) {
        mUsbInputReader = usbInputReader;
        mMinBufferLength = minReadLength;
        mBufferFragment = new byte[2 * minReadLength];
    }

    public int read(byte[] buffer, int byteOffset, int byteCount) throws IOException {
        int leftInBuffer = mFragBufferEndPosition - mFragBufferStartPosition;
        int leftToRead = byteCount;
        // We have some bytes in the frag buffer, read from there first.
        if (leftInBuffer > 0) {
            System.arraycopy(
                    mBufferFragment, mFragBufferStartPosition, buffer, byteOffset,
                    Math.min(byteCount, leftInBuffer));
            if (leftInBuffer >= byteCount) {
                // Frag buffer was enough to fulfill this read, update start
                // position and return.
                mFragBufferStartPosition += byteCount;
                return byteCount;
            }
            leftToRead -= leftInBuffer;
            byteOffset += leftInBuffer;
        }
        mFragBufferEndPosition = 0;
        mFragBufferStartPosition = 0;
        Thread currentThread = Thread.currentThread();
        // If we need more than mMinBufferLength, just read directly into the
        // output buffer.
        while (leftToRead > mMinBufferLength) {
            if (currentThread.isInterrupted()) {
                // tear down
                throw new IOException("interrupted");
            }
            int read = mUsbInputReader.read(buffer, byteOffset, leftToRead);
            if (read > 0) {
                byteOffset += read;
                leftToRead -= read;
            } else if (read < 0) {
                throw new IOException("read failed " + read);
            }
        }
        // Read the rest of what we need into mBufferFragment
        while (leftToRead > mFragBufferEndPosition) {
            if (currentThread.isInterrupted()) {
                // tear down
                throw new IOException("interrupted");
            }
            int read = mUsbInputReader.read(mBufferFragment, mFragBufferEndPosition,
                    mMinBufferLength);
            if (read > 0) {
                mFragBufferEndPosition += read;
            }  else if (read < 0) {
                throw new IOException("read failed " + read);
            }
        }
        System.arraycopy(mBufferFragment, 0, buffer, byteOffset, leftToRead);
        mFragBufferStartPosition += leftToRead;
        return byteCount;
    }
}
