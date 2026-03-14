package com.google.android.projection.protocol;

import java.io.IOException;
import java.net.SocketException;

/** Transport medium for GAL data transfer. */
public abstract class Transport implements ConnectionConfigurationCallbacks {
  /**
   * The original reason the Transport was stopped. This will be used to determine whether to
   * attempt to re-establish the Transport in accordance with the GAL spec.
   */
  public enum StopReason {
    /** Catch-all reason if no other reason matches. Used for HU internal errors. */
    CONNECTION_TERMINATED,
    /** MD sent ByeBye request. */
    MD_BYEBYE,
    /** HU sent ByeBye request. */
    HU_BYEBYE,
    /** User triggered switch to a different MD. */
    USER_SWITCH,
    /**
     * Ping response not received from MD before timeout: 500 ms for USB and 5 s for Wi-Fi. This may
     * also manifest as CONNECTION_ERROR if the TCP socket times out beforehand.
     */
    PING_TIMEOUT,
    /** Ping response not received from MD within 200 ms for 5 consecutive pings. */
    PING_RTT_TOO_HIGH,
    /** Physical disconnect (for example, unplugging in the case of USB). */
    CONNECTION_DISCONNECTED,
    /** Unexpected I/O error at the transport layer. */
    CONNECTION_ERROR
  }

  @Override
  public int onRetrieveTcpReceiveBufferSize() throws SocketException {
    throw new UnsupportedOperationException("Not implemented");
  }

  @Override
  public int onRetrieveTcpReadTimeout() throws SocketException {
    throw new UnsupportedOperationException("Not implemented");
  }

  @Override
  public int onRetrieveTcpSendBufferSize() throws SocketException {
    throw new UnsupportedOperationException("Not implemented");
  }

  @Override
  public void onApplyTcpReadTimout(int readTimeout) throws SocketException {
    throw new UnsupportedOperationException("Not implemented");
  }

  @Override
  public void onApplyTcpSendBufferSize(int sendBufferSize) throws SocketException {
    throw new UnsupportedOperationException("Not implemented");
  }

  @Override
  public void onApplyTcpReceiveBufferSize(int receiveBufferSize) throws SocketException {
    throw new UnsupportedOperationException("Not implemented");
  }

  /**
   * Make the Transport stop and bail out from read and write.
   *
   * @param reason the underlying reason the transport is being stopped
   */
  public abstract void stopTransport(StopReason reason);

  public abstract int read(byte[] b, int off, int len) throws IOException;

  public abstract void write(byte[] b, int off, int len) throws IOException;
}
