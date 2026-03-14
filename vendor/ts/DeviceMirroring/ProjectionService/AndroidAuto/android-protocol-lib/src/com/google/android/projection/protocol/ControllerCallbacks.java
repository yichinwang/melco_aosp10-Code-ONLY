package com.google.android.projection.protocol;

/** Java perspective of the {@code IControllerCallbacks} native interface. */
/* package private */ interface ControllerCallbacks extends NativeCallback {
  /** Called when service discovery request is received. */
  void serviceDiscoveryRequestCallback(
      byte[] smallIcon,
      byte[] mediumIcon,
      byte[] largeIcon,
      String label,
      String deviceName,
      String instanceId);

  /** Called when an unrecoverable error has been encountered. */
  void unrecoverableErrorCallback(int err);

  /** Called when the other end requests a bugreport. */
  void bugreportRequestCallback(long timestamp);

  /**
   * Called when a navigation focus request is received from the phone. You must respond to this by
   * calling Controller::setNavigationFocus() after stopping all native turn by turn guidance.
   */
  void navigationFocusCallback(int type);

  /**
   * Called when ByeByeRequest is received from phone. After taking necessary steps, car side should
   * send ByeByeResponse.
   *
   * @param reason The reason for the disconnection request.
   */
  void byeByeRequestCallback(int reason);

  /**
   * Called when ByeByeResponse is received from phone. Normally this is a reply for ByeByeRequest
   * message sent from car.
   */
  void byeByeResponseCallback();

  /**
   * Called when a voice session notification is received. Note that this callback only applies to
   * you if you do not always send a PTT short press to us always. If you always send PTT short
   * press to us, you should be able to ignore this call altogether.
   */
  void voiceSessionNotificationCallback(int status);

  /**
   * Called when the source wishes to acquire audio focus from JNI.
   *
   * @param request Can be one of AUDIO_FOCUS_GAIN, AUDIO_FOCUS_GAIN_TRANSIENT,
   *     AUDIO_FOCUS_GAIN_TRANSIENT_MAY_DUCK, AUDIO_FOCUS_RELEASE.
   */
  void audioFocusRequestCallback(int request);

  /**
   * Called when latencies have been above a certain threshold for the last time period. HUIG
   * defines the threshold as 200ms for 1 second, but the MD may change these values.
   */
  void highLatencyCallback(int[] latencies);

  /**
   * Called when latencies have dropped below a certain threshold for the last time period, after
   * highLatencyCallback has been called. HUIG defines the threshold as 200ms for 1 second, but the
   * MD may change these values.
   */
  void latencyBackToNormalCallback(int[] latencies);

  /**
   * Return list of mobile devices connected to the head unit to which the head unit can initiate an
   * AAP connection.
   *
   * @deprecated user switching is deprecated at GAL, HU implementors are expected to implement user
   *     switch via native UI
   */
  @Deprecated
  void carConnectedDevicesRequestCallback();

  /**
   * Called when the user wishes to terminate the current AAP connection and initiate a new
   * connection with the selected device.
   *
   * @param selectedDevice The selected device used to initiate new AAP connection.
   * @deprecated user switching is deprecated at GAL, HU implementors are expected to implement user
   *     switch via native UI
   */
  @Deprecated
  void userSwitchRequestCallback(GalReceiver.ConnectedDevice selectedDevice);

  /** Called when a battery status message is receieved. */
  void batteryStatusNotificationCallback(
      int batteryLevel, int timeRemainingS, boolean batteryCritical);
}
