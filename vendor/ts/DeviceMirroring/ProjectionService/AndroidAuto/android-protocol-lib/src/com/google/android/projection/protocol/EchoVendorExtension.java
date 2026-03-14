// Copyright 2014 Google Inc. All Rights Reserved.

package com.google.android.projection.protocol;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Process;
import java.util.Objects;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/** Simple vendor extension that echos anything that is sent to it. */
public class EchoVendorExtension extends VendorExtensionBase {
  private static final String SERVICE_NAME =
      "com.example.android.projection.protocol.EchoVendorExtension";
  private static final String[] SERVICE_WHITELIST = {
    "com.example.echovendor",
  };

  private static final int ECHO_DATA = 1;
  private LooperThread mEchoThread;
  private Handler mHandler;

  @Override
  public boolean create(int serviceId, long nativeGalReceiver) {
    mEchoThread = new LooperThread("echo");
    mEchoThread.start();
    mHandler = new EchoHandler(mEchoThread.getLooper());
    return super.create(serviceId, nativeGalReceiver);
  }

  @Override
  public void destroy() {
    Objects.requireNonNull(mEchoThread).stopThread();
    super.destroy();
  }

  @Override
  protected int onMessage(byte[] data) {
    Handler localHandler = Objects.requireNonNull(mHandler);
    final Message echoMessage = localHandler.obtainMessage(ECHO_DATA, data);

    localHandler.sendMessage(echoMessage);
    return data == null ? 0 : data.length;
  }

  @Override
  protected String getServiceName() {
    return SERVICE_NAME;
  }

  @Override
  protected String[] getPackageWhitelist() {
    return SERVICE_WHITELIST;
  }

  class EchoHandler extends Handler {
    public EchoHandler(Looper looper) {
      super(looper);
    }

    @Override
    public void handleMessage(Message msg) {
      switch (msg.what) {
        case ECHO_DATA:
          final byte[] data = (byte[]) msg.obj;
          sendData(data);
          break;
        default:
          super.handleMessage(msg);
          break;
      }
    }
  }

  static class LooperThread extends Thread {
    private Looper mLooper;
    private final Semaphore mInitWaitSemaphore = new Semaphore(0);
    private final int mThreadPriority;

    public LooperThread(String name) {
      super(name);
      mThreadPriority = Process.THREAD_PRIORITY_DEFAULT;
    }

    public LooperThread(String name, int priority) {
      super(name);
      mThreadPriority = priority;
    }

    @Override
    public void start() {
      super.start();
      try {
        if (!mInitWaitSemaphore.tryAcquire(5, TimeUnit.SECONDS)) {
          throw new RuntimeException("LooperThread init timeout");
        }
      } catch (InterruptedException e) {
        throw new RuntimeException(e);
      }
    }

    public void stopThread() {
      Objects.requireNonNull(mLooper).quit();
    }

    @Override
    public void run() {
      Process.setThreadPriority(mThreadPriority);
      Looper.prepare();
      mLooper = Objects.requireNonNull(Looper.myLooper());
      mInitWaitSemaphore.release();
      Looper.loop();
    }

    public Looper getLooper() {
      return Objects.requireNonNull(mLooper);
    }
  }
}
