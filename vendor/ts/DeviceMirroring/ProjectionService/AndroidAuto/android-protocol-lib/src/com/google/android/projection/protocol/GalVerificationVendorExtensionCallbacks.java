package com.google.android.projection.protocol;

/** Java perspective of the {@code IGalVerificationVendorExtensionCallbacks} native interface. */
/* package private */ interface GalVerificationVendorExtensionCallbacks extends NativeCallback {
  /**
   * Gets called when test sensor data should be injected into the sink.
   *
   * @param sensor A reference to a serialized GalVerificationSetSensor protocol buffer.
   * @return STATUS_SUCCESS on success, an appropriate error otherwise.
   */
  int injectSensorDataCallback(byte[] sensor);

  /**
   * Gets called when forcing the sink to chance video focus.
   *
   * @param videoFocus A reference to a serialized GalVerificationVideoFocus protocol buffer.
   * @return STATUS_SUCCESS on success, an appropriate error otherwise.
   */
  int setVideoFocusCallback(byte[] videoFocus);

  /**
   * Gets called when test input data should be injected into the sink.
   *
   * @param input A reference to a serialized GalVerificationInjectInput protocol buffer.
   * @return STATUS_SUCCESS on success, an appropriate error otherwise.
   */
  int injectInputCallback(byte[] input);

  /**
   * Gets called when requesting a screen capture from the head unit.
   *
   * @return STATUS_SUCCESS on success, an appropriate error otherwise.
   */
  int requestScreenCaptureCallback();

  /**
   * Gets called when requesting display information from the head unit.
   *
   * @return STATUS_SUCCESS on success, an appropriate error otherwise.
   */
  int requestDisplayInformationCallback();

  /**
   * Gets called to tell phone it has either gained or lost Audio focus.
   *
   * @param request A reference to a serialized GalVerificationAudioFocus protocol buffer.
   * @return STATUS_SUCCESS on success, an appropriate error otherwise.
   */
  int requestAudioFocusChangeCallback(byte[] request);
}
