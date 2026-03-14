package com.google.android.projection.protocol;

/** Java perspective of the {@code IInputSourceCallbacks} native interface. */
/* package private */ interface InputSourceCallbacks extends NativeCallback {
  /** Gets invoked when the MD sends an input feedback event. */
  void onInputFeedback(int event);
}
