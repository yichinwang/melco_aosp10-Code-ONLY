package com.google.android.projection.protocol;

/** Java perspective of the {@code INavigationStatusCallbacks} native interface. */
interface NavigationStatusCallbacks extends NativeCallback {
  /**
   * Called when navigation status message comes through.
   *
   * @param status navigation status (active, inactive, unavailable)
   */
  void navigationStatusCallback(int status);

  /** Called when a Navigation Next Turn message comes through. */
  void navigationNextTurnCallback(
      String road, int turnSide, int event, byte[] image, int turnAngle, int turnNumber);

  /** Called when a Navigation Next Turn Distance message comes through. */
  void navigationNextTurnDistanceCallback(
      int distanceMeters, int timeSeconds, int displayDistanceE3, int displayDistanceUnit);

  /** Called when a NavigationState message comes through. */
  void navigationStateCallback(byte[] state);

  /** Called when a NavigationCurrentPosition message comes through. */
  void navigationCurrentPositionCallback(byte[] currentPosition);
}
