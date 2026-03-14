package com.google.android.projection.protocol;

/** Common parts for any service provided by the head unit (e.g. display, input, sensors, etc.) */
public interface CarServiceProvider extends NativeObject {
  /** Creates native instance, initializes it and prepares for servicing. */
  boolean create(int serviceId, long nativeGalReceiver);
}
