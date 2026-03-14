// Copyright 2014 Google Inc. All Rights Reserved.

package com.google.android.projection.protocol;

import android.util.Log;
import com.google.android.projection.common.UsedByNative;
import com.google.android.projection.proto.Protos.NavigationCurrentPosition;
import com.google.android.projection.proto.Protos.NavigationNextTurnDistanceEvent.DistanceUnits;
import com.google.android.projection.proto.Protos.NavigationState;
import com.google.android.projection.proto.Protos.NavigationStatusService.InstrumentClusterType;
import com.google.protobuf.ExtensionRegistryLite;
import com.google.protobuf.InvalidProtocolBufferException;

/** Controls messages to be displayed in the cars instrument cluster. */
public class NavigationStatus implements CarServiceProvider, NavigationStatusCallbacks {
  private static final String TAG = AndroidHeadUnitLogging.TAG_NAVIGATION;

  public static final int DISPLAY_DISTANCE_METERS = DistanceUnits.METERS.getNumber();
  public static final int DISPLAY_DISTANCE_KILOMETERS = DistanceUnits.KILOMETERS.getNumber();
  public static final int DISPLAY_DISTANCE_KILOMETERS_P1 = DistanceUnits.KILOMETERS_P1.getNumber();
  public static final int DISPLAY_DISTANCE_MILES_P1 = DistanceUnits.MILES_P1.getNumber();
  public static final int DISPLAY_DISTANCE_FEET = DistanceUnits.FEET.getNumber();
  public static final int DISPLAY_DISTANCE_YARDS = DistanceUnits.YARDS.getNumber();

  private final NavigationStatusListener mListener;
  private final int mMinIntervalMs;
  private final int mInstrumentClusterType;
  private final int mHeight;
  private final int mWidth;
  private final int mColorDepthBits;
  @UsedByNative private long mNativeNavigationStatus;

  public interface NavigationStatusListener {
    void onStatus(int status);

    void onNextTurn(
        String road, int turnSide, int event, byte[] image, int turnAngle, int turnNumber);

    void onNextTurnDistance(
        int distanceMeters, int timeSeconds, int displayDistanceE3, int displayDistanceUnits);

    void onNavigationState(NavigationState navigationState);

    void onNavigationCurrentPosition(NavigationCurrentPosition navigationCurrentPosition);
  }

  public NavigationStatus(
      NavigationStatusListener listener,
      int minIntervalMs,
      InstrumentClusterType type,
      int height,
      int width,
      int colourDepthBits) {
    mListener = listener;
    mMinIntervalMs = minIntervalMs;
    mInstrumentClusterType = type.getNumber();
    mHeight = height;
    mWidth = width;
    mColorDepthBits = colourDepthBits;
  }

  @Override
  public boolean create(int id, long nativeGalReceiver) {
    if (nativeInit(
            id,
            nativeGalReceiver,
            mMinIntervalMs,
            mInstrumentClusterType,
            mHeight,
            mWidth,
            mColorDepthBits)
        == 0) {
      nativeStart();
      return true;
    }
    return false;
  }

  public void start() {
    nativeStart();
  }

  @Override
  public void destroy() {
    nativeStop();
  }

  @Override
  public long getNativeInstance() {
    return mNativeNavigationStatus;
  }

  @Override
  public void navigationStatusCallback(int status) {
    mListener.onStatus(status);
  }

  @Override
  public void navigationNextTurnCallback(
      String road, int turnSide, int event, byte[] image, int turnAngle, int turnNumber) {
    mListener.onNextTurn(road, turnSide, event, image, turnAngle, turnNumber);
  }

  @Override
  public void navigationNextTurnDistanceCallback(
      int distanceMeters, int timeSeconds, int displayDistanceE3, int displayDistanceUnit) {
    mListener.onNextTurnDistance(
        distanceMeters, timeSeconds, displayDistanceE3, displayDistanceUnit);
  }

  @Override
  public void navigationStateCallback(byte[] state) {
    NavigationState navigationState;
    try {
      navigationState = NavigationState.parseFrom(state, ExtensionRegistryLite.getEmptyRegistry());
    } catch (InvalidProtocolBufferException e) {
      Log.e(TAG, "Error parsing protocol buffer in callback", e);
      throw new IllegalArgumentException("Error parsing protocol buffer in callback: ", e);
    }
    mListener.onNavigationState(navigationState);
  }

  @Override
  public void navigationCurrentPositionCallback(byte[] position) {
    NavigationCurrentPosition navigationCurrentPosition;
    try {
      navigationCurrentPosition =
          NavigationCurrentPosition.parseFrom(position, ExtensionRegistryLite.getEmptyRegistry());
    } catch (InvalidProtocolBufferException e) {
      Log.e(TAG, "Error parsing protocol buffer in callback", e);
      throw new IllegalArgumentException("Error parsing protocol buffer in callback", e);
    }
    mListener.onNavigationCurrentPosition(navigationCurrentPosition);
  }

  private native int nativeInit(
      int id,
      long nativeGalReceiver,
      int minIntervalMs,
      int type,
      int height,
      int width,
      int colourDepthBits);

  private native void nativeStart();

  private native void nativeStop();
}
