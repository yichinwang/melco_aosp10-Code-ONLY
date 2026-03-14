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

import androidx.annotation.VisibleForTesting;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

/** Keeps a static pool of free ByteBuffers. */
@UsedByNative
public class BufferPool {
  // Buffer requests under this size is taken from the small buffer pool.
  @VisibleForTesting static final int SMALL_BUFFER_SIZE = 512;
  @VisibleForTesting static final int MEDIUM_BUFFER_SIZE = 16 * 1024;
  @VisibleForTesting static final int LARGE_BUFFER_SIZE = 256 * 1024;

  private static final int MAX_CACHE_SMALL_BUFFERS = 120;
  private static final int MAX_CACHE_MEDIUM_BUFFERS = 20;
  private static final int MAX_CACHE_LARGE_BUFFERS = 10;

  private static final BufferPool instance = new BufferPool();

  // The buffer lists are treated as stacks so that the cache stays hot.
  private final List<ByteBuffer> largeBufferPool = new ArrayList<>(MAX_CACHE_LARGE_BUFFERS);
  private final List<ByteBuffer> mediumBufferPool = new ArrayList<>(MAX_CACHE_MEDIUM_BUFFERS);
  private final List<ByteBuffer> smallBufferPool = new ArrayList<>(MAX_CACHE_SMALL_BUFFERS);

  @VisibleForTesting
  BufferPool() {
    for (int i = 0; i < MAX_CACHE_LARGE_BUFFERS / 2; i++) {
      largeBufferPool.add(ByteBuffer.allocateDirect(LARGE_BUFFER_SIZE));
    }
    for (int i = 0; i < MAX_CACHE_MEDIUM_BUFFERS / 2; i++) {
      mediumBufferPool.add(ByteBuffer.allocateDirect(MEDIUM_BUFFER_SIZE));
    }
    for (int i = 0; i < MAX_CACHE_SMALL_BUFFERS / 2; i++) {
      smallBufferPool.add(ByteBuffer.allocateDirect(SMALL_BUFFER_SIZE));
    }
  }

  @UsedByNative
  public static ByteBuffer getBuffer(int size) {
    return instance.checkoutBuffer(size);
  }

  public static void returnBuffer(ByteBuffer buffer) {
    instance.returnByteBuffer(buffer);
  }

  @VisibleForTesting
  List<ByteBuffer> getLargePool() {
    return largeBufferPool;
  }

  @VisibleForTesting
  List<ByteBuffer> getMediumPool() {
    return mediumBufferPool;
  }

  @VisibleForTesting
  List<ByteBuffer> getSmallPool() {
    return smallBufferPool;
  }

  @VisibleForTesting
  ByteBuffer checkoutBuffer(int size) {
    List<ByteBuffer> bufferPool = getPoolForBufferSize(size);

    ByteBuffer res = null;
    synchronized (bufferPool) {
      if (!bufferPool.isEmpty()) {
        int last = bufferPool.size() - 1;
        ByteBuffer lastElt = bufferPool.remove(last);
        if (lastElt.capacity() >= size) {
          res = lastElt;
        } else {
          for (int i = last - 1; i >= 0; i--) {
            if (bufferPool.get(i).capacity() >= size) {
              res = bufferPool.get(i);
              bufferPool.set(i, lastElt);
              break;
            }
          }
          if (res == null) {
            bufferPool.add(lastElt);
          }
        }
      }
      if (res == null) {
        res = ByteBuffer.allocateDirect(size);
      }
    }

    res.limit(size);

    return res;
  }

  @VisibleForTesting
  void returnByteBuffer(ByteBuffer buffer) {
    int length = buffer.capacity();
    buffer.rewind();
    List<ByteBuffer> bufferPool = getPoolForBufferSize(length);
    int maxCacheSize = getCacheSizeForBufferSize(length);

    synchronized (bufferPool) {
      if (bufferPool.size() < maxCacheSize) {
        bufferPool.add(buffer);
      } else {
        // Since this buffer was used, it's probably more useful than
        // anything in the cache, so insert it pseudorandomly
        int systemHash = Math.abs(System.identityHashCode(buffer));
        bufferPool.set(systemHash % maxCacheSize, buffer);
      }
    }
  }

  private List<ByteBuffer> getPoolForBufferSize(int bufferSize) {
    if (bufferSize <= SMALL_BUFFER_SIZE) {
      return smallBufferPool;
    } else if (bufferSize <= MEDIUM_BUFFER_SIZE) {
      return mediumBufferPool;
    }
    return largeBufferPool;
  }

  private static int getCacheSizeForBufferSize(int bufferSize) {
    if (bufferSize <= SMALL_BUFFER_SIZE) {
      return MAX_CACHE_SMALL_BUFFERS;
    } else if (bufferSize <= MEDIUM_BUFFER_SIZE) {
      return MAX_CACHE_MEDIUM_BUFFERS;
    }
    return MAX_CACHE_LARGE_BUFFERS;
  }
}
