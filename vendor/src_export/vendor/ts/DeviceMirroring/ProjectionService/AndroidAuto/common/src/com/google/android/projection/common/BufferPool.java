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

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

/** Keeps a static pool of free ByteBuffers. */
@UsedByNative
public class BufferPool {
  // Buffer requests under this size is taken from the small buffer pool.
  // @VisibleForTesting - should be marked, but this file can't use Android deps
  static final int SMALL_BUFFER_SIZE = 512;
  // @VisibleForTesting - should be marked, but this file can't use Android deps
  static final int MEDIUM_BUFFER_SIZE = 16 * 1024;
  // @VisibleForTesting - should be marked, but this file can't use Android deps
  static final int LARGE_BUFFER_SIZE = 256 * 1024;

  private static final int MAX_CACHE_SMALL_BUFFERS = 120;
  private static final int MAX_CACHE_MEDIUM_BUFFERS = 20;
  private static final int MAX_CACHE_LARGE_BUFFERS = 10;

  private static BufferPool instance;

  private final boolean usePooledBuffers;

  // The buffer lists are treated as stacks so that the cache stays hot, courtesy of rni@
  private final List<ByteBuffer> largeBufferPool = new ArrayList<>(MAX_CACHE_LARGE_BUFFERS);
  private final List<ByteBuffer> mediumBufferPool = new ArrayList<>(MAX_CACHE_MEDIUM_BUFFERS);
  private final List<ByteBuffer> smallBufferPool = new ArrayList<>(MAX_CACHE_SMALL_BUFFERS);

  private BufferPool(boolean usePooledBuffers) {
    this.usePooledBuffers = usePooledBuffers;
    if (usePooledBuffers) {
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
  }

  static {
    initializePooledBuffers(true);
  }

  /**
   * Configures the BufferPool to run using an actual pool or simply returning new buffers and using
   * the garbage collector to collect the unused data.
   *
   * <p>Changing from pooled to non-pooled MUST be done before the singleton instance has been
   * created an initialized. Trying to change the pooled mode after the singleton has been created
   * will result in an {@link IllegalStateException} to be thrown.
   */
  public static void initializePooledBuffers(boolean usePooledBuffers) {
    instance = new BufferPool(usePooledBuffers);
  }

  /** Returns the singleton initializing it if it wasn't already created. */
  public static BufferPool get() {
    return instance;
  }

  // @VisibleForTesting - should be marked, but this file can't use Android deps
  static void setInstance(BufferPool newInstance) {
    instance = newInstance;
  }

  /** @deprecated use the singleton instance instead. */
  @Deprecated
  @UsedByNative
  public static ByteBuffer getBuffer(int size) {
    return get().checkoutBuffer(size);
  }

  /** @deprecated use the singleton instance instead. */
  @Deprecated
  public static ByteBuffer getDeepCopyOfBuffer(ByteBuffer buffer) {
    return get().deepCloneBuffer(buffer);
  }

  /** @deprecated use the singleton instance instead. */
  @Deprecated
  public static void returnBuffer(ByteBuffer buffer) {
    get().returnByteBuffer(buffer);
  }

  /**
   * When running in pooled-mode, this method returns a {@link ByteBuffer} from the pool
   *
   * @param size
   * @return
   */
  public ByteBuffer checkoutBuffer(int size) {
    if (usePooledBuffers) {
      return checkoutPooledBuffer(size);
    }

    return ByteBuffer.allocate(size);
  }

  /**
   * Returns a clone of the passed {@link ByteBuffer}. The initial state of the new buffer will be
   * the same as the state of the original buffer (limit, position and order).
   *
   * <p>The backing array for the buffer is not shared, instead we make a deep copy of it into a new
   * array.
   */
  public ByteBuffer deepCloneBuffer(ByteBuffer buffer) {
    ByteBuffer clone;
    int capacity = buffer.capacity();
    if (usePooledBuffers) {
      clone = checkoutBuffer(capacity);
    } else {
      clone = ByteBuffer.allocate(capacity);
    }

    return cloneByteBuffer(buffer, clone);
  }

  /**
   * Returns the buffer back to the pool.
   *
   * <p>If the BufferPool is running in non-pooled mode this method does nothing and simply returns
   * given that the buffer was never part of the pool.
   */
  public void returnByteBuffer(ByteBuffer buffer) {
    if (usePooledBuffers) {
      returnPooledBuffer(buffer);
    }
  }

  // @VisibleForTesting - should be marked, but this file can't use Android deps
  public boolean isInPool(ByteBuffer buffer) {
    return smallBufferPool.contains(buffer)
        || mediumBufferPool.contains(buffer)
        || largeBufferPool.contains(buffer);
  }

  // @VisibleForTesting - should be marked, but this file can't use Android deps
  List<ByteBuffer> getLargePool() {
    return largeBufferPool;
  }

  // @VisibleForTesting - should be marked, but this file can't use Android deps
  List<ByteBuffer> getMediumPool() {
    return mediumBufferPool;
  }

  // @VisibleForTesting - should be marked, but this file can't use Android deps
  List<ByteBuffer> getSmallPool() {
    return smallBufferPool;
  }

  // @VisibleForTesting - should be marked, but this file can't use Android deps
  static boolean getUsePooledBuffers() {
    return instance.usePooledBuffers;
  }

  private ByteBuffer checkoutPooledBuffer(int size) {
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

  private ByteBuffer cloneByteBuffer(ByteBuffer srcBuffer, ByteBuffer dstBuffer) {
    // store these to restore the input buffer's state at the end of the method
    int position = srcBuffer.position();
    int limit = srcBuffer.limit();

    try {
      // copy the entire contents of the input buffer
      srcBuffer.position(0);
      srcBuffer.limit(srcBuffer.capacity());

      // sets the bytes and byte ordering of the copy to the same as the input buffer
      dstBuffer.put(srcBuffer);
      dstBuffer.order(srcBuffer.order());

      // sets the position and limit to the same as the input buffer
      dstBuffer.position(position);
      dstBuffer.limit(limit);
    } finally {
      // restore the input buffer's state
      srcBuffer.position(position);
      srcBuffer.limit(limit);
    }

    return dstBuffer;
  }

  private void returnPooledBuffer(ByteBuffer buffer) {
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
