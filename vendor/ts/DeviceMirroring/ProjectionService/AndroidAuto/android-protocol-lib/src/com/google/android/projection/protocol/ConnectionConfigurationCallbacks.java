package com.google.android.projection.protocol;

import java.net.SocketException;

/** Callbacks to configure a connection (currently only wireless TCP connections). */
public interface ConnectionConfigurationCallbacks extends NativeCallback {
  /* Return the TCP receive buffer size. */
  int onRetrieveTcpReceiveBufferSize() throws SocketException;

  /* Return the TCP read timeout. */
  int onRetrieveTcpReadTimeout() throws SocketException;

  /* Return the TCP send buffer size. */
  int onRetrieveTcpSendBufferSize() throws SocketException;

  /* Set the TCP read timeout */
  void onApplyTcpReadTimout(int readTimeout) throws SocketException;

  /* Set the TCP send buffer size. */
  void onApplyTcpSendBufferSize(int sendBufferSize) throws SocketException;

  /* Set the TCP receive buffer size. */
  void onApplyTcpReceiveBufferSize(int receiveBufferSize) throws SocketException;
}
