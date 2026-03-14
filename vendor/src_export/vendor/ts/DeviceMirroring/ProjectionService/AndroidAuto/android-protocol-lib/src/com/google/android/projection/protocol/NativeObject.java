package com.google.android.projection.protocol;

/** Represents native object for manual memory management. */
interface NativeObject {
  /** Returns native reference to the instance. */
  long getNativeInstance();
  /** Destroys native instance. */
  void destroy();
}
