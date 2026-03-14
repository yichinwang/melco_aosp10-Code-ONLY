// Copyright 2014 Google Inc. All Rights Reserved.

package com.google.android.projection.transport;

import android.content.Context;
import android.os.Parcelable;
import androidx.annotation.Nullable;
import com.google.android.projection.logging.Log;
import com.google.android.projection.protocol.AndroidHeadUnitLogging;
import com.google.android.projection.protocol.Transport;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * Represents object that establishes connection. It may create threads, register listeners, etc.
 * required to handle this particular way of communication. It will report connection/disconnection
 * to the callback and create {@link Transport} instances.
 */
public class TransportFactory {
  private static final String TAG = AndroidHeadUnitLogging.TAG_TRANSPORT_FACTORY;
  static final FactoryHandle DO_NOTHING_HANDLE =
      new FactoryHandle() {
        @Override
        public void interrupt() throws Exception {
          // Simple DataConnections cannot be interrupted while being established.
        }
      };
  // Need to keep this in sync with the wireless spec.
  private static final int READ_TIMEOUT_IN_MILLIS = 5000;
  // Need to keep this in sync with the wireless spec.
  private static final boolean TCP_NO_DELAY_ON = true;
  // Need to keep this in sync with the wireless spec.
  private static final int RECEIVE_SOCKET_BUFFER_SIZE = 4096 * 4;

  /**
   * Callback for reporting establish/shutdown connection. May be called on any thread including
   * during start() call.
   */
  public interface Callback {
    void onConnected(int factoryId, Transport transport);

    void onDisconnected(int factoryId);
  }

  /** Connection socket options that are set on an incoming connection for projection. */
  public static class TcpConnectionSocketOptions {
    /** Sets the time to wait for incoming data before closing */
    public int readTimeoutInMillis = READ_TIMEOUT_IN_MILLIS;
    /** Size of the receive socket buffer size */
    public int readSocketBufferSize = RECEIVE_SOCKET_BUFFER_SIZE;
    /** Disable nagle on the send side */
    public boolean enableSendNoDelay = TCP_NO_DELAY_ON;
  }

  /**
   * Allows interrupting creating a Transport. For simpler transport initialization, such as USB,
   * this does nothing.
   */
  public interface FactoryHandle {
    void interrupt() throws Exception;
  }

  interface TransportFactoryDelegate {
    @Nullable
    FactoryHandle tryOpen(Parcelable device, Callback callback) throws IOException;

    void shutdown(Parcelable device);
  }

  private boolean mIsInitialized = true;
  private List<TransportFactoryDelegate> delegates;

  // Constructor only
  private TransportFactory() {}

  /** Configures a TransportFactory to be able to provide multiple different types of Transports. */
  public static class Builder {
    private Context mContext;
    private int mTcpListenPort;
    private TcpConnectionSocketOptions mConnectionSocketOptions = new TcpConnectionSocketOptions();
    private int mFactoryId = 0;

    /** The application's context. Required. */
    public Builder setContext(Context context) {
      mContext = context;
      return this;
    }

    /**
     * The port to listen on for wireless projection. Optional - wireless connections will not be
     * supported if not provided.
     */
    public Builder setTcpListenPort(int tcpListenPort) {
      mTcpListenPort = tcpListenPort;
      return this;
    }

    /** Override the default socket options. */
    public Builder setTcpConnectionSocketOptions(TcpConnectionSocketOptions options) {
      mConnectionSocketOptions = options;
      return this;
    }

    /**
     * The factory's ID.  Required.
     */
    public Builder setFactoryId(int id) {
      mFactoryId = id;
      return this;
    }

    /**
     * Creates a new TransportFactory with the provided configuration.
     *
     * @throws IllegalArgumentException if missing a Context
     */
    public TransportFactory build() {
      if (mContext == null) {
        throw new IllegalArgumentException("Context was not provided");
      }
      TransportFactory factory = new TransportFactory();
      if (mTcpListenPort > 0) {
        factory.delegates =
            Arrays.asList(
                new UsbHostDelegate(mContext, mFactoryId),
                new UsbAccessoryDelegate(mContext, mFactoryId),
                new TcpDelegate(mTcpListenPort, mFactoryId, mConnectionSocketOptions));
      } else {
        factory.delegates =
            Arrays.asList(new UsbHostDelegate(mContext, mFactoryId), new UsbAccessoryDelegate(mContext, mFactoryId));
      }
      return factory;
    }
  }

  /** Returns a new Builder to create a TransportFactory. */
  public static Builder builder() {
    return new Builder();
  }

  /**
   * Must be called to deinitialize everything even if start was not called. GalReceiver.Transport
   * is not closed by this (i.e. Callback's implementation should take care of that). Callback if
   * was set by start will be notified.
   */
  public void shutdown(Parcelable device) {
    if (mIsInitialized) {
      Log.d(TAG, "Shutting down...");
      mIsInitialized = false;
      for (TransportFactoryDelegate delegate : delegates) {
        delegate.shutdown(device);
      }
      Log.d(TAG, "Shutdown completed.");
    }
  }

  /**
   * Start trying to open a Transport. Callback is notified about established Transport (may happen
   * asynchronously or synchronously).
   *
   * @return Handle that enables interrupting Transport establishment
   */
  @Nullable
  public FactoryHandle open(Parcelable device, Callback callback) throws IOException {
    Log.d(TAG, "Starting...");
    for (TransportFactoryDelegate delegate : delegates) {
      FactoryHandle handle = delegate.tryOpen(device, callback);
      if (handle != null) {
        Log.d(TAG, "Start sequence finished.");
        return handle;
      }
    }
    Log.w(TAG, "Unable to handle " + device);
    return null;
  }
}
