// Copyright 2014 Google Inc. All Rights Reserved.

package com.google.android.projection.protocol;

import android.os.SystemClock;
import android.os.Trace;
import android.util.Log;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.MotionEvent.PointerCoords;
import android.view.MotionEvent.PointerProperties;
import com.google.android.projection.common.UsedByNative;
import com.google.android.projection.proto.Protos.FeedbackEvent;
import com.google.android.projection.proto.Protos.InputReport;
import com.google.android.projection.proto.Protos.RelativeEvent.Rel;
import com.google.android.projection.proto.Protos.TouchScreenType;
import java.util.List;

/** Integration point between the platform and the protocol for InputSourceService. */
public class InputSource implements CarServiceProvider, InputSourceCallbacks {
  public static final int FEEDBACK_EVENT_SELECT = FeedbackEvent.FEEDBACK_SELECT.getNumber();
  public static final int FEEDBACK_EVENT_FOCUS_CHANGE =
      FeedbackEvent.FEEDBACK_FOCUS_CHANGE.getNumber();
  public static final int FEEDBACK_EVENT_DRAG_SELECT =
      FeedbackEvent.FEEDBACK_DRAG_SELECT.getNumber();
  public static final int FEEDBACK_EVENT_DRAG_START = FeedbackEvent.FEEDBACK_DRAG_START.getNumber();
  public static final int FEEDBACK_EVENT_DRAG_END = FeedbackEvent.FEEDBACK_DRAG_END.getNumber();

  public static final int TOUCHSCREEN_TYPE_CAPACITIVE = TouchScreenType.CAPACITIVE.getNumber();
  public static final int TOUCHSCREEN_TYPE_RESISTIVE = TouchScreenType.RESISTIVE.getNumber();

  public interface InputInjector {
    void onMotionEvent(MotionEvent event);

    void onKeyEvent(KeyEvent event);

    void onRelativeEvent(int keyCode, int delta);
  }

  public interface OnInputFeedbackListener {
    void onInputFeedback(int event);
  }

  private static final String TAG = AndroidHeadUnitLogging.TAG_INPUT;
  private static final boolean DBG_TRACE = false;
  @UsedByNative private long mNativeInputSource;
  private final InputInjector mInputInjector;

  private OnInputFeedbackListener mFeedbackListener;

  private native int nativeInit(int id, long nativeGalReceiver) throws IllegalStateException;

  private native void nativeShutdown();

  private native int nativeSendKeyEvent(long timestamp, int keycode, boolean isDown, int metastate);

  private native int nativeSendKeyLongEvent(long timestamp, int keycode, int metastate);

  private native int nativeSendTouchEvent(
      long timestamp, int[] pointerId, int[] x, int[] y, int action, int actionIndex);

  private native int nativeSendTouchPadEvent(
      long timestamp, int[] pointerId, int[] x, int[] y, int action, int actionIndex);

  private native int nativeSendAbsoluteEvent(long timestamp, int keycode, int value);

  private native int nativeSendRelativeEvent(long timestamp, int keycode, int delta);

  private native void nativeRegisterTouchScreen(int width, int height, int type);

  private native void nativeRegisterTouchPad(
      int width,
      int height,
      boolean uiNavigation,
      int physicalTouchpadWidth,
      int physicalTouchpadHeight,
      boolean uiAbsolute,
      boolean tapAsSelect);

  private native void nativeRegisterKeyCodes(int[] keycodes);

  private native void nativeRegisterFeedbackEvents(int[] feedbackEvents);

  private native void nativeSetDisplayId(int displayId);

  // Testing purposes
  private boolean mOverrideMotionEvent;

  public InputSource(InputInjector injector) {
    mInputInjector = injector;
  }

  @Override
  public boolean create(int id, long nativeGalReceiver) {
    return nativeInit(id, nativeGalReceiver) == 0;
  }

  @Override
  public void destroy() {
    nativeShutdown();
  }

  @Override
  public long getNativeInstance() {
    return mNativeInputSource;
  }

  private int translateKeycode(int keycode) {
    // TODO: Customize this.
    return keycode;
  }

  public void registerKeyCodes(int[] keycodes) {
    for (int i = 0; i < keycodes.length; i++) {
      keycodes[i] = translateKeycode(keycodes[i]);
    }
    nativeRegisterKeyCodes(keycodes);
  }

  public void registerTouchScreen(int width, int height, int type) {
    nativeRegisterTouchScreen(width, height, type);
  }

  public void registerTouchPad(
      int width,
      int height,
      boolean uiNavigation,
      int physicalWidth,
      int physicalHeight,
      boolean uiAbsolute,
      boolean tapAsSelect) {
    nativeRegisterTouchPad(
        width, height, uiNavigation, physicalWidth, physicalHeight, uiAbsolute, tapAsSelect);
  }

  public void registerFeedbackEvents(
      int[] feedbackEvents, OnInputFeedbackListener feedbackListener) {
    mFeedbackListener = feedbackListener;
    nativeRegisterFeedbackEvents(feedbackEvents);
  }

  public void sendKeyEvent(KeyEvent event) {
    long timestamp = SystemClock.elapsedRealtimeNanos();
    int keycode = translateKeycode(event.getKeyCode());
    boolean down = event.getAction() == KeyEvent.ACTION_DOWN;
    nativeSendKeyEvent(timestamp, keycode, down, event.getMetaState());
  }

  public void sendKeyEvent(int keycode, boolean down) {
    long timestamp = SystemClock.elapsedRealtimeNanos();
    nativeSendKeyEvent(timestamp, keycode, down, -1);
  }

  /**
  * send keylong event.
  * @param keycode keyCode.
  */
  public void sendKeyLongEvent(int keycode) {
    long timestamp = SystemClock.elapsedRealtimeNanos();
    nativeSendKeyLongEvent(timestamp, keycode, -1);
  }

  public void sendKeyLongEvent(KeyEvent event) {
    long timestamp = SystemClock.elapsedRealtimeNanos();
    int keycode = translateKeycode(event.getKeyCode());
    nativeSendKeyLongEvent(timestamp, keycode, event.getMetaState());
  }

  public synchronized void sendTouchEvent(MotionEvent event) {
    long timestamp = SystemClock.elapsedRealtimeNanos();

    // Testing timestamp override
    if (mOverrideMotionEvent) {
      timestamp = event.getEventTime();
      mOverrideMotionEvent = false;
    }

    if (DBG_TRACE) {
      Trace.beginSection("sendTouchEvent");
      Log.d(TAG, "timestamp = " + timestamp + " deconstructing " + event);
    }

    int action = event.getActionMasked();
    if (action != MotionEvent.ACTION_DOWN
        && action != MotionEvent.ACTION_POINTER_DOWN
        && action != MotionEvent.ACTION_MOVE
        && action != MotionEvent.ACTION_POINTER_UP
        && action != MotionEvent.ACTION_UP) {
      // TODO: We might want to deal with these other cases.
      return;
    }

    int pointerCount = event.getPointerCount();
    int[] x = new int[pointerCount];
    int[] y = new int[pointerCount];
    int[] pointerId = new int[pointerCount];
    for (int i = 0; i < pointerCount; i++) {
      x[i] = (int) event.getX(i);
      y[i] = (int) event.getY(i);
      pointerId[i] = event.getPointerId(i);
    }
    int actionIndex = event.getActionIndex();
    nativeSendTouchEvent(timestamp, pointerId, x, y, action, actionIndex);
    if (DBG_TRACE) {
      Trace.endSection();
    }
  }

  public void sendTouchPadEvent(MotionEvent event) {
    long timestamp = SystemClock.elapsedRealtimeNanos();
    int action = event.getActionMasked();
    if (action != MotionEvent.ACTION_DOWN
        && action != MotionEvent.ACTION_POINTER_DOWN
        && action != MotionEvent.ACTION_MOVE
        && action != MotionEvent.ACTION_POINTER_UP
        && action != MotionEvent.ACTION_UP) {
      // TODO: We might want to deal with these other cases.
      return;
    }

    int pointerCount = event.getPointerCount();
    int[] x = new int[pointerCount];
    int[] y = new int[pointerCount];
    int[] pointerId = new int[pointerCount];
    for (int i = 0; i < pointerCount; i++) {
      x[i] = (int) event.getX(i);
      y[i] = (int) event.getY(i);
      pointerId[i] = event.getPointerId(i);
    }
    int actionIndex = event.getActionIndex();
    nativeSendTouchPadEvent(timestamp, pointerId, x, y, action, actionIndex);
  }

  public void sendRelativeEvent(int keycode, int delta) {
    long timestamp = SystemClock.elapsedRealtimeNanos();
    nativeSendRelativeEvent(timestamp, keycode, delta);
  }

  public void sendAbsoluteEvent(int keycode, int value) {
    long timestamp = SystemClock.elapsedRealtimeNanos();
    int res = nativeSendAbsoluteEvent(timestamp, keycode, value);
  }

  public void sendBackEvent() {
    int keycode = translateKeycode(KeyEvent.KEYCODE_BACK);
    // Do a keydown + keyup here.
    nativeSendKeyEvent(SystemClock.elapsedRealtimeNanos(), keycode, true, 0);
    nativeSendKeyEvent(SystemClock.elapsedRealtimeNanos(), keycode, false, 0);
  }

  public void injectForTest(InputReport input) {
    Log.d(TAG, "Received an input report");

    if (input.getTouchEvent().getPointerDataCount() > 0) {
      // Convert from TouchEvent to MotionEvent
      int action = input.getTouchEvent().getAction().getNumber();
      int actionIndex = input.getTouchEvent().getActionIndex();
      int pointerCount = input.getTouchEvent().getPointerDataCount();
      PointerCoords[] coords = new PointerCoords[pointerCount];
      PointerProperties[] pointerProperties = new PointerProperties[pointerCount];

      for (int i = 0; i < pointerCount; i++) {
        PointerCoords coord = new PointerCoords();
        coord.x = input.getTouchEvent().getPointerData(i).getX();
        coord.y = input.getTouchEvent().getPointerData(i).getY();
        coords[i] = coord;

        PointerProperties properties = new PointerProperties();
        if (input.getTouchEvent().getPointerData(i).hasPointerId()) {
          properties.id = input.getTouchEvent().getPointerData(i).getPointerId();
        }
        pointerProperties[i] = properties;
      }

      MotionEvent fakeEvent =
          MotionEvent.obtain(
              input.getTimestamp(),
              input.getTimestamp(),
              (actionIndex << MotionEvent.ACTION_POINTER_INDEX_SHIFT) + action,
              pointerCount,
              pointerProperties,
              coords,
              0, // meta state
              0, // button state
              1.0f, // x precision
              1.0f, // y precision
              0, // device id
              0, // edge flags
              InputDevice.SOURCE_TOUCHSCREEN, // source
              0); // flags

      synchronized (this) {
        // Inject the MotionEvent into the Surface
        mOverrideMotionEvent = true; // So that we can test timestamps in sendTouchEvent
        mInputInjector.onMotionEvent(fakeEvent);
      }

      fakeEvent.recycle();
    }

    if (input.getKeyEvent().getKeysCount() > 0) {
      // The Key is repeatable in a KeyEvent but the android head unit doesn't support it.
      // Currently, use to test back events.
      if (input.getKeyEvent().getKeysCount() > 1) {
        // Testing the back event works correctly
        mInputInjector.onKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK));
        return;
      }

      com.google.android.projection.proto.Protos.KeyEvent.Key k = input.getKeyEvent().getKeys(0);

      int action = KeyEvent.ACTION_UP;
      if (k.getDown()) action = KeyEvent.ACTION_DOWN;

      // Some arguments are unused by the GAL proto
      KeyEvent keyEvent =
          new KeyEvent(
              SystemClock.elapsedRealtimeNanos(),
              SystemClock.elapsedRealtimeNanos(),
              action,
              k.getKeycode(),
              0,
              k.getMetastate());

      // Inject the KeyEvent
      mInputInjector.onKeyEvent(keyEvent);
    }

    if (input.getRelativeEvent().getDataCount() > 0) {
      List<Rel> allEventData = input.getRelativeEvent().getDataList();
      for (Rel eventData : allEventData) {
        int keyCode = eventData.getKeycode();
        int delta = eventData.getDelta();
        mInputInjector.onRelativeEvent(keyCode, delta);
      }
    }

    if (input.getAbsoluteEvent().getDataCount() > 0) {
      // TODO: Wait for implementation
    }
  }

  @Override
  public void onInputFeedback(int event) {
    if (mFeedbackListener != null) {
      mFeedbackListener.onInputFeedback(event);
    }
  }

  public void setDisplayId(int displayId) {
    nativeSetDisplayId(displayId);
  }
}
