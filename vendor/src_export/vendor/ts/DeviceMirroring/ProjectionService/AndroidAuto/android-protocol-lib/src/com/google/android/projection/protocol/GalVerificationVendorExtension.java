// Copyright 2014 Google Inc. All Rights Reserved.

package com.google.android.projection.protocol;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.util.Log;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import com.google.android.projection.common.UsedByNative;
import com.google.android.projection.proto.Protos.GalVerificationAudioFocus;
import com.google.android.projection.proto.Protos.GalVerificationDisplayInformationResponse;
import com.google.android.projection.proto.Protos.GalVerificationInjectInput;
import com.google.android.projection.proto.Protos.GalVerificationScreenCaptureResponse;
import com.google.android.projection.proto.Protos.GalVerificationSetSensor;
import com.google.android.projection.proto.Protos.GalVerificationVideoFocus;
import com.google.android.projection.proto.Protos.MessageStatus;
import com.google.protobuf.ByteString;
import com.google.protobuf.InvalidProtocolBufferException;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/** GAL Verification vendor extension for test purposes. */
public class GalVerificationVendorExtension
    implements CarServiceProvider, GalVerificationVendorExtensionCallbacks {
  private static final String TAG = AndroidHeadUnitLogging.TAG_GVVE;

  public interface AudioFocusManager {
    void setTransientLossState(int state);

    void disablePhoneFocus();

    void enablePhoneFocus();
  }

  @UsedByNative private long mNativeGalVerificationVendorExtension;
  private final SensorSource mSensorSource;
  private final VideoSink mVideoSink;
  private final InputSource mInputSource;
  private final SurfaceView mSurfaceView;
  private final AudioFocusManager mAudioFocusManager;

  private int mSurfaceWidth;
  private int mSurfaceHeight;

  public GalVerificationVendorExtension(
      SensorSource sensorSource,
      VideoSink videoSink,
      InputSource inputSource,
      SurfaceView surfaceView,
      AudioFocusManager audioFocusManager) {
    // TODO: Pass in whatever else is needed for debugging.
    mSensorSource = sensorSource;
    mVideoSink = videoSink;
    mInputSource = inputSource;
    mSurfaceView = surfaceView;
    mAudioFocusManager = audioFocusManager;
  }

  @Override
  public boolean create(int serviceId, long nativeGalReceiver) {
    if (nativeInit(serviceId, nativeGalReceiver) == 0 && mSurfaceView != null) {
      mSurfaceView.getHolder().addCallback(mSurfaceCallback);
      mSurfaceWidth = mSurfaceView.getWidth();
      mSurfaceHeight = mSurfaceView.getHeight();
      return true;
    }
    return false;
  }

  @Override
  public void destroy() {
    if (mSurfaceView != null) {
      mSurfaceView.getHolder().removeCallback(mSurfaceCallback);
    }
    nativeShutdown();
  }

  @Override
  public long getNativeInstance() {
    return mNativeGalVerificationVendorExtension;
  }

  public void closeChannel() {
    nativeCloseChannel();
  }

  @Override
  public int injectSensorDataCallback(byte[] sensorData) {
    try {
      GalVerificationSetSensor parsedSensorData = GalVerificationSetSensor.parseFrom(sensorData);
      mSensorSource.injectForTest(parsedSensorData.getSensors());
    } catch (InvalidProtocolBufferException e) {
      Log.w(TAG, "Error parsing sensor data of length: " + sensorData.length);
      return MessageStatus.STATUS_INVALID_INPUT.getNumber();
    }
    return MessageStatus.STATUS_SUCCESS.getNumber();
  }

  public void overrideNightMode(Boolean isNight) {
    mSensorSource.overrideNightModeData(isNight);
  }

  @Override
  public int setVideoFocusCallback(byte[] videoFocus) {
    try {
      GalVerificationVideoFocus parsedVideoFocus = GalVerificationVideoFocus.parseFrom(videoFocus);
      mVideoSink.setVideoFocus(parsedVideoFocus.getVideoFocusMode().getNumber(), -1, true);
    } catch (InvalidProtocolBufferException e) {
      Log.w(TAG, "Error parsing sensor data of length: " + videoFocus.length);
      return MessageStatus.STATUS_INVALID_INPUT.getNumber();
    }

    return MessageStatus.STATUS_SUCCESS.getNumber();
  }

  @Override
  public int injectInputCallback(byte[] inputData) {
    try {
      GalVerificationInjectInput parsedInputData = GalVerificationInjectInput.parseFrom(inputData);
      mInputSource.injectForTest(parsedInputData.getInput());
    } catch (InvalidProtocolBufferException e) {
      Log.w(TAG, "Error parsing input data of length: " + inputData.length);
      return MessageStatus.STATUS_INVALID_INPUT.getNumber();
    }

    return MessageStatus.STATUS_SUCCESS.getNumber();
  }

  @Override
  public int requestScreenCaptureCallback() {
    requestScreenCapture();
    return MessageStatus.STATUS_SUCCESS.getNumber();
  }

  public void requestScreenCapture() {
    // Take a screen capture of the current display and send it back
    View v = mSurfaceView;

    if (v == null) {
      Log.e(TAG, "Error taking screen capture. The SurfaceView is null.");
      return;
    }

    // TODO: The below method only draws transparent pixels to the bitmap.
    // None of the existing SurfaceView APIs will work because of how incoming video
    // is being directly rendered to the surface using OpenGL. Taking a screenshot is
    // doable, it will just take some more effort.
    Bitmap bitmap = Bitmap.createBitmap(v.getWidth(), v.getHeight(), Bitmap.Config.ARGB_8888);
    Canvas canvas = new Canvas(bitmap);
    v.draw(canvas);

    ByteArrayOutputStream outStream = new ByteArrayOutputStream();
    bitmap.compress(Bitmap.CompressFormat.PNG, 100, outStream);
    try {
      outStream.flush();
      outStream.close();
    } catch (IOException e) {
      Log.w(TAG, "Error flushing or closing screen capture output stream.");
    }
    ByteString outArray = ByteString.copyFrom(outStream.toByteArray());

    GalVerificationScreenCaptureResponse screenCaptureResponse =
        GalVerificationScreenCaptureResponse.newBuilder().setScreenCapture(outArray).build();
    nativeSend(screenCaptureResponse.toByteArray());
  }

  // Just need to get the width and height of the surface whenever there is a change
  private final SurfaceHolder.Callback mSurfaceCallback =
      new SurfaceHolder.Callback() {
        @Override
        public void surfaceCreated(SurfaceHolder holder) {
          // ignore
        }

        @Override
        public synchronized void surfaceChanged(
            SurfaceHolder holder, int format, int width, int height) {
          mSurfaceWidth = width;
          mSurfaceHeight = height;
        }

        @Override
        public void surfaceDestroyed(SurfaceHolder holder) {
          // ignore
        }
      };

  @Override
  public int requestDisplayInformationCallback() {
    GalVerificationDisplayInformationResponse displayInfoResponse =
        GalVerificationDisplayInformationResponse.newBuilder()
            .setNativeWidth(mSurfaceWidth)
            .setNativeHeight(mSurfaceHeight)
            .build();
    nativeSend(displayInfoResponse.toByteArray());

    return MessageStatus.STATUS_SUCCESS.getNumber();
  }

  // Force the phone into a specified audio focus state.
  // AudioManager.OnAudioFocusChangeListener only sends the following focus types:
  // AUDIOFOCUS_GAIN, AUDIOFOCUS_LOSS, AUDIOFOCUS_LOSS_TRANSIENT and
  // AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK
  @Override
  public int requestAudioFocusChangeCallback(byte[] inputData) {
    try {
      GalVerificationAudioFocus audioFocus = GalVerificationAudioFocus.parseFrom(inputData);

      if (mAudioFocusManager != null) {
        int state = audioFocus.getAudioFocusState().getNumber();
        if (state == GalReceiver.AUDIO_FOCUS_STATE_LOSS_TRANSIENT
            || state == GalReceiver.AUDIO_FOCUS_STATE_LOSS_TRANSIENT_CAN_DUCK) {
          // Transient loss states
          mAudioFocusManager.setTransientLossState(state);
        } else if (state == GalReceiver.AUDIO_FOCUS_STATE_LOSS) {
          mAudioFocusManager.disablePhoneFocus();
        } else if (state == GalReceiver.AUDIO_FOCUS_GAIN) {
          mAudioFocusManager.enablePhoneFocus();
        } else {
          Log.e(
              TAG,
              String.format(
                  "Unknown Audio focus state requested through debug " + "channel: %d", state));
          return MessageStatus.STATUS_INVALID_INPUT.getNumber();
        }
      } else {
        Log.w(TAG, "No AudioFocusManager, cannot force phone focus.");
      }
    } catch (InvalidProtocolBufferException e) {
      Log.w(TAG, "Error parsing input data of length: " + inputData.length);
      return MessageStatus.STATUS_INVALID_INPUT.getNumber();
    }

    return MessageStatus.STATUS_SUCCESS.getNumber();
  }

  private native int nativeInit(int id, long nativeGalReceiver) throws IllegalStateException;

  private native void nativeShutdown();

  private native void nativeSend(byte[] data);

  private native boolean nativeCloseChannel();
}
