package com.google.android.projection.protocol;

import static java.util.concurrent.TimeUnit.MILLISECONDS;

import android.os.Handler;
import android.os.Process;
import android.os.Trace;
import android.util.Log;
import androidx.annotation.GuardedBy;
import com.google.android.projection.protocol.Transport.StopReason;
import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

/** Input/output processing for GAL. */
/* package private */ class InputOutputThreads {
  private static final String TAG = AndroidHeadUnitLogging.TAG_GAL_RECEIVER;
  private static final boolean DBG_TRACE = false;
  private static final boolean VERBOSE_LOGGING_ENABLED = false;
  private static final int MAX_FRAME_SIZE = 4 + 4 + 65536; // Header, message length, payload.
  private static final int INPUT_OUTPUT_THREAD_PRIORITY = Process.THREAD_PRIORITY_URGENT_AUDIO;
  private static final int THREAD_TEAR_DOWN_TIMEOUT_MS = 2500;
  private static final int THREAD_INTERRUPT_AWAIT_TIMEOUT_MS = 250;

  public interface FrameParser {
    int getFrameSizeToRead(byte[] header, int length);

    void enqueueIncomingFrame(byte[] frame, int length);

    int dequeueOutgoingFrame(byte[] buffer);

    void onTerminating(Runnable onQueueFlushed);

    void onThreadsTerminated(StopReason reason);
  }

  private final AtomicReference<StopReason> mStopRequested = new AtomicReference<>();
  private final AtomicBoolean mFlushingMessages = new AtomicBoolean(false);
  private final AtomicBoolean mThreadsTerminatedCalled = new AtomicBoolean();
  private final CountDownLatch mStopProgress = new CountDownLatch(2);
  private final Handler mHandler;
  private final FrameParser mFrameParser;

  private volatile ReaderThread mReaderThread;
  private volatile WriterThread mWriterThread;

  public InputOutputThreads(Handler handler, FrameParser frameParser) {
    mHandler = handler;
    mFrameParser = frameParser;
  }

  public void start(Transport transport) {
    mReaderThread = new ReaderThread(transport);
    mWriterThread = new WriterThread(transport);
    mReaderThread.start();
    mWriterThread.start();
  }

  @GuardedBy("this")
  private Runnable stopTimeout;

  private Runnable getStopTimeout() {
    synchronized (this) {
      if (stopTimeout == null) {
        stopTimeout =
            () -> {
              if (mStopProgress.getCount() != 0) {
                Log.w(TAG, "Threads did not stop in " + THREAD_TEAR_DOWN_TIMEOUT_MS + " ms");
                LogUtil.warning(TAG, "Threads did not stop in " + THREAD_TEAR_DOWN_TIMEOUT_MS + " ms");
                mFlushingMessages.set(false);
                mReaderThread.interrupt();
                mWriterThread.interrupt();
                boolean unresponsive;
                try {
                  unresponsive =
                      !mStopProgress.await(THREAD_INTERRUPT_AWAIT_TIMEOUT_MS, MILLISECONDS);
                } catch (InterruptedException e) {
                  unresponsive = true;
                }
                if (unresponsive) {
                  Log.w(TAG, "Threads unresponsive to interrupt; notifying of termination anyway");
                  LogUtil.warning(TAG,
                          "Threads unresponsive to interrupt; notifying of termination anyway");
                }
              }
              if (mThreadsTerminatedCalled.compareAndSet(false, true)) {
                mFrameParser.onThreadsTerminated(mStopRequested.get());
              }
            };
      }

      return stopTimeout;
    }
  }

  public boolean stop(final Transport.StopReason reason) {
    if (mReaderThread == null || mWriterThread == null) {
      Log.w(TAG, "Asked to stop before started");
      LogUtil.warning(TAG, "Asked to stop before started");
      return false;
    }
    if (!mStopRequested.compareAndSet(null, reason)) {
      return false;
    }
    mHandler.postDelayed(getStopTimeout(), THREAD_TEAR_DOWN_TIMEOUT_MS);

    // R05-330 If the HU receives a ByeByeRequest from the MD, the TCP server on the HU MUST
    // close its open socket only after it has sent a ByeByeResponse message.
    // We keen transport open until we flushed the queue.
    if (StopReason.MD_BYEBYE.equals(reason)) {
      mFlushingMessages.set(true);
      mFrameParser.onTerminating(
          new Runnable() {
            @Override
            public void run() {
              mReaderThread.mTransport.stopTransport(reason);
              mFlushingMessages.set(false);
            }
          });
    } else {
      mFrameParser.onTerminating(null /* no flushing*/);
    }
    return true;
  }

  private boolean isStopRequested() {
    return mStopRequested.get() != null && !mFlushingMessages.get();
  }

  private void tearDownIfAllThreadsStopped() {
    if (mStopProgress.getCount() == 0) {
      Runnable stopTimeout = getStopTimeout();
      mHandler.removeCallbacks(stopTimeout);
      mHandler.post(stopTimeout);
    }
  }

  private void threadStopped(InputOutputThread thread) {
    Log.d(TAG, thread.getName() + " is stopping");
    LogUtil.debug(TAG, thread.getName() + " is stopping");
    if (stop(Transport.StopReason.CONNECTION_TERMINATED)) {
      Log.w(TAG, thread.getName() + " exiting without stop requested; stop triggered");
      LogUtil.warning(TAG, thread.getName() + " exiting without stop requested; stop triggered");
    }
    mStopProgress.countDown();
    tearDownIfAllThreadsStopped();
  }

  private String hexdumpBuffer(byte[] buf, int len) {
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < len; i++) {
      sb.append(String.format(" %02x", buf[i]));
      if (i == 32) {
        sb.append("...");
        break;
      }
    }
    return sb.toString();
  }

  private abstract class InputOutputThread extends Thread {
    final Transport mTransport;

    InputOutputThread(String name, Transport transport) {
      super(name);
      mTransport = transport;
    }

    abstract void doIo();

    @Override
    public void run() {
      try {
        Process.setThreadPriority(INPUT_OUTPUT_THREAD_PRIORITY);
        doIo();
      } finally {
        threadStopped(this);
      }
    }
  }

  private class ReaderThread extends InputOutputThread {
    ReaderThread(Transport transport) {
      super("ReaderThread", transport);
    }

    private int read(byte[] buf, int offset, int len) {
      if (DBG_TRACE) {
        Trace.beginSection("read");
      }
      int bytesRead = 0;
      while ((bytesRead < len) && !isStopRequested()) {
        try {
          int nbytes = mTransport.read(buf, offset + bytesRead, len - bytesRead);
          if (nbytes > 0) {
            bytesRead += nbytes;
          }
        } catch (IOException e) {
          Log.e(TAG, "Caught exception on read. Exiting." + e);
          LogUtil.error(TAG, "Caught exception on read. Exiting.");
          LogUtil.error(TAG, "read Ex:" + e);
          if (!isStopRequested()) {
            InputOutputThreads.this.stop(Transport.StopReason.CONNECTION_ERROR);
          }
          break;
        }
      }
      if (DBG_TRACE) {
        Trace.endSection();
      }
      return bytesRead;
    }

    private static final int HEADER_READ_LENGTH = 4;

    @Override
    void doIo() {
      // TODO: Replace this with something more efficient.
      byte[] buf = new byte[MAX_FRAME_SIZE];
      while (!isStopRequested()) {
        if (DBG_TRACE) {
          Trace.beginSection("readerThread");
        }

        int bytesRead = read(buf, 0, HEADER_READ_LENGTH);
        if (bytesRead != HEADER_READ_LENGTH) {
          Log.e(TAG, "read returned " + bytesRead + " while expecting " + HEADER_READ_LENGTH);
          LogUtil.error(TAG, "read returned " + bytesRead + " while expecting "
              + HEADER_READ_LENGTH);
          break;
        }
        int len = mFrameParser.getFrameSizeToRead(buf, HEADER_READ_LENGTH);
        bytesRead = read(buf, HEADER_READ_LENGTH, len);
        if (bytesRead != len) {
          Log.e(TAG, "read returned " + bytesRead + " while expecting " + len);
          LogUtil.error(TAG, "read returned " + bytesRead + " while expecting " + len);
          break;
        }
        if (VERBOSE_LOGGING_ENABLED) {
          Log.i(TAG, "Got frame:" + hexdumpBuffer(buf, len + HEADER_READ_LENGTH));
          LogUtil.info(TAG, "Got frame:" + hexdumpBuffer(buf, len + HEADER_READ_LENGTH));
        }
        if (!isStopRequested()) {
          mFrameParser.enqueueIncomingFrame(buf, len + HEADER_READ_LENGTH);
        }
        if (DBG_TRACE) {
          Trace.endSection();
        }
      }
    }
  }

  private class WriterThread extends InputOutputThread {
    WriterThread(Transport transport) {
      super("WriterThread", transport);
    }

    @Override
    void doIo() {
      byte[] buf = new byte[MAX_FRAME_SIZE];
      try {
        while (!isStopRequested()) {
          if (DBG_TRACE) {
            Trace.beginSection("writerThread");
          }
          int len = mFrameParser.dequeueOutgoingFrame(buf);
          if (len == 0) {
            Log.i(TAG, "Writer thread shutting down.");
            LogUtil.info(TAG, "Writer thread shutting down.");
            break;
          }
          if (VERBOSE_LOGGING_ENABLED) {
            Log.d(TAG, "Sending frame:" + hexdumpBuffer(buf, len));
            LogUtil.debug(TAG, "Sending frame:" + hexdumpBuffer(buf, len));
          }
          if (DBG_TRACE) {
            Trace.beginSection("write");
          }
          final int RETRY_MAX = 10;
          int retryCount = 0;
          while (retryCount < RETRY_MAX && !isStopRequested()) {
            try {
              mTransport.write(buf, 0, len);
              break;
            } catch (IOException e) {
              retryCount++;
              Log.w(TAG, "IOException while writing, retryCount: " + retryCount + " " + e);
              LogUtil.warning(TAG, "IOException while writing, retryCount: " + retryCount);
              LogUtil.warning(TAG, "wirte ioEx:" + e);
            }
          }
          if (retryCount >= RETRY_MAX) {
            throw new IOException("max retry reached");
          }
          if (DBG_TRACE) {
            // for both writerThread and write
            Trace.endSection();
            Trace.endSection();
          }
        }
      } catch (IOException e) {
        Log.e(TAG, "Caught exception on write. Exiting." + e);
        LogUtil.error(TAG, "Caught exception on write. Exiting.");
        LogUtil.error(TAG, "wirte Ex:" + e);
        InputOutputThreads.this.stop(Transport.StopReason.CONNECTION_ERROR);
      }
    }
  }
}
