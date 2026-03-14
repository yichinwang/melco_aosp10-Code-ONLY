// Copyright 2014 Google Inc. All Rights Reserved.

package com.google.android.projection.protocol;

import android.os.Trace;
import android.util.Log;
import androidx.annotation.Nullable;
import com.google.android.projection.common.UsedByNative;
import com.google.android.projection.proto.Protos.DisplayType;
import com.google.android.projection.proto.Protos.KeyCode;
import com.google.android.projection.proto.Protos.MediaCodecType;
import com.google.android.projection.proto.Protos.UiConfig;
import com.google.android.projection.proto.Protos.VideoCodecResolutionType;
import com.google.android.projection.proto.Protos.VideoConfiguration;
import com.google.android.projection.proto.Protos.VideoFocusMode;
import com.google.android.projection.proto.Protos.VideoFrameRateType;
import com.google.protobuf.ExtensionRegistryLite;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

public class VideoSink implements CarServiceProvider, VideoSinkCallbacks {
  private static final int VIEWING_DISTANCE = 950;
  private static final int DEFAULT_PIXEL_ASPECT = 10000;
  private static final int VIDEO_WIDTH_1920 = 1920;
  private static final int VIDEO_HEIGHT_1080 = 1080;

  /** Callback interface for users of {@link VideoSink}. */
  public abstract static class ProjectionListener {
    /**
     * Called when there is data for a new frame.
     *
     * @param frame {@code null} to stop the projection.
     */
    public void onProjectionUpdate(VideoFrame frame) {}

    /**
     * Codec config received.
     *
     * @param data The new configuration data.
     */
    public void onCodecConfig(byte[] data) {}

    /** Source video configuration changed. */
    public void onSourceVideoConfigChanged(int width, int height, VideoConfiguration config) {}

    /** Called when sink initialization is complete and video focus can be given to MD. */
    public void onCodecSetup(int mediaCodecType) {}

    /**
     * The phone requested video focus.
     *
     * @param focus The focus mode requested.
     * @param reason The reason this focus mode is being requested. See VideoFocusReason.
     */
    public void onVideoFocusRequest(int focus, int reason) {}

    /** Video focus mode has changed. */
    public void onVideoFocusModeChange(int focusMode, int reason) {}
  }

  private static final String TAG = AndroidHeadUnitLogging.TAG_VIDEO;
  private static final boolean DBG_TRACE = false;
  private static final int MAX_UNACKED_FRAMES = 16;
  public static final int VIDEO_FOCUS_NATIVE = VideoFocusMode.VIDEO_FOCUS_NATIVE.getNumber();
  public static final int VIDEO_FOCUS_PROJECTED = VideoFocusMode.VIDEO_FOCUS_PROJECTED.getNumber();
  public static final int VIDEO_FOCUS_NATIVE_TRANSIENT =
      VideoFocusMode.VIDEO_FOCUS_NATIVE_TRANSIENT.getNumber();
  public static final int VIDEO_FOCUS_PROJECTED_NO_INPUT_FOCUS =
      VideoFocusMode.VIDEO_FOCUS_PROJECTED_NO_INPUT_FOCUS.getNumber();

  @UsedByNative private long mNativeVideoSink;

  private final ProjectionListener mProjectionListener;
  private final boolean mAutoStartProjection;
  private final int mViewingDistance;
  private final List<VideoConfiguration> mVideoConfigurations = new ArrayList<VideoConfiguration>();
  @Nullable private UiConfig mCurrentUiConfig;

  public VideoSink(ProjectionListener listener, boolean autoStartProjection, int viewingDistance) {
    mProjectionListener = listener;
    mAutoStartProjection = autoStartProjection;
    mViewingDistance = new Integer(VIEWING_DISTANCE);
  }

  @Override
  public boolean create(int id, long nativeGalReceiver) {
    if (nativeInit(id, nativeGalReceiver, mAutoStartProjection, mViewingDistance) == 0) {
      nativeSetMaxUnackedFrames(MAX_UNACKED_FRAMES);
      return true;
    }
    return false;
  }

  @Override
  public void destroy() {
    nativeShutdown();
  }

  @Override
  public long getNativeInstance() {
    return mNativeVideoSink;
  }

  @Nullable
  public VideoConfiguration nearestVideoConfiguration(
      int width,
      int height,
      int dpi,
      int realDpi,
      int fps,
      int decoderAdditionalDepth,
      @Nullable Integer viewingDistance,
      @Nullable Float pixelAspectRatio) {
    VideoCodecResolutionType codecResolution = null;
    int widthMargin = 0;
    int heightMargin = 0;
    if (width > height) {
      if (width <= 800) {
        codecResolution = VideoCodecResolutionType.VIDEO_800x480;
        widthMargin = 800 - width;
        heightMargin = Math.max(0, 480 - height);
      } else if (width <= 1280) {
        codecResolution = VideoCodecResolutionType.VIDEO_1280x720;
        widthMargin = 1280 - width;
        heightMargin = Math.max(0, 720 - height);
      } else if (width <= 1920) {
        codecResolution = VideoCodecResolutionType.VIDEO_1920x1080;
        widthMargin = 1920 - width;
        heightMargin = Math.max(0, 1080 - height);
      } else {
        // Unsupported resolutions / aspect ratios
        return null;
      }
    } else {
      if (height <= 1280) {
        codecResolution = VideoCodecResolutionType.VIDEO_720x1280;
        widthMargin = Math.max(0, 720 - width);
        heightMargin = 1280 - height;
      } else if (height <= 1920) {
        codecResolution = VideoCodecResolutionType.VIDEO_1080x1920;
        widthMargin = Math.max(0, 1080 - height);
        heightMargin = 1920 - height;
      } else {
        // Unsupported resolutions / aspect ratios.
        return null;
      }
    }

    /// CACAQ-11478 Modify for Portrait mode 1200P
    /* if (height == VIDEO_HEIGHT_1080) {
      codecResolution = VideoCodecResolutionType.VIDEO_1920x1080;
      widthMargin = VIDEO_WIDTH_1920 - width;
      heightMargin = Math.max(0, VIDEO_HEIGHT_1080 - height);
    }*/
    VideoFrameRateType frameRate = VideoFrameRateType.VIDEO_FPS_30;
    if (fps >= 60) {
      frameRate = VideoFrameRateType.VIDEO_FPS_60;
    }

    VideoConfiguration.Builder builder =
        VideoConfiguration.newBuilder()
            .setCodecResolution(codecResolution)
            .setFrameRate(frameRate)
            .setWidthMargin(widthMargin)
            .setHeightMargin(heightMargin)
            .setDensity(dpi)
            .setRealDensity(realDpi)
            .setDecoderAdditionalDepth(decoderAdditionalDepth);
    if (viewingDistance != null) {
      builder.setViewingDistance(viewingDistance);
    }
    if (pixelAspectRatio != null) {
      builder.setPixelAspectRatioE4(Math.round(pixelAspectRatio * 1e4f));
    }
    return builder.build();
  }

  @Nullable
  public VideoConfiguration nearestVideoConfiguration(
      int width, int height, int dpi, int realDpi, int fps, int decoderAdditionalDepth, float pixelAspectRatio) {
    return nearestVideoConfiguration(
        width, height, dpi, realDpi, fps, decoderAdditionalDepth, new Integer(VIEWING_DISTANCE), pixelAspectRatio);
  }

  /** Must be called after init and before start. */
  public void addSupportedConfiguration(VideoConfiguration config) {
    mVideoConfigurations.add(config);
    nativeAddSupportedConfiguration(
        config.getCodecResolution().getNumber(),
        (config.getFrameRate() == VideoFrameRateType.VIDEO_FPS_60) ? 60 : 30,
        config.getWidthMargin(),
        config.getHeightMargin(),
        config.getDensity(),
        config.getRealDensity(),
        config.getDecoderAdditionalDepth(),
        config.hasPixelAspectRatioE4() ? config.getPixelAspectRatioE4()
            : DEFAULT_PIXEL_ASPECT,
        config.hasVideoCodecType()
            ? config.getVideoCodecType().getNumber()
            : MediaCodecType.MEDIA_CODEC_VIDEO_H264_BP.getNumber(),
        config.getUiConfig().toByteArray());
  }

  public void setCodecType(MediaCodecType codecType) {
    nativeSetCodecType(codecType.getNumber());
  }

  public void ackFrames(int sessionId, int numFrames) {
    if (DBG_TRACE) {
      Trace.beginSection("ackFrames");
    }
    nativeAckFrames(sessionId, numFrames);
    if (DBG_TRACE) {
      Trace.endSection();
    }
  }

  public void ackFrames(int sessionId, long[] receiveTimestampNs) {
    if (DBG_TRACE) {
      Trace.beginSection("ackFrames");
    }
    nativeAckFramesNew(sessionId, receiveTimestampNs);
    if (DBG_TRACE) {
      Trace.endSection();
    }
  }

  // The methods below get called from native code. Please make sure no exceptions are thrown
  // from these methods, bad things will happen.

  /**
   * This method is called by the native code when new data is available.
   *
   * @param sessionId The session id that should be used when acknowledging this frame.
   * @param timestamp The timestamp of this frame.
   * @param data The frame data.
   */
  @Override
  public void dataAvailableCallback(int sessionId, long timestamp, ByteBuffer data) {
    if (DBG_TRACE) {
      Trace.beginSection("dataAvailableCallback");
    }
    VideoFrame frame = new VideoFrame(sessionId, timestamp, data);
    mProjectionListener.onProjectionUpdate(frame);
    if (DBG_TRACE) {
      Trace.endSection();
    }
  }

  /**
   * This method is called by the native code when new codec configuration data is available.
   *
   * @param data The new codec configuration data.
   * @return 0 on success, an error code otherwise.
   */
  @Override
  public int codecConfigCallback(byte[] data) {
    mProjectionListener.onCodecConfig(data);
    return 0;
  }

  /**
   * Called when a setup message is received by the native layer. This callback informs the java
   * layer about the codec to use.
   *
   * @param mediaCodecType The codec to use.
   * @return 0 on success, an error code otherwise.
   */
  @Override
  public int setupCallback(int mediaCodecType) {
    mProjectionListener.onCodecSetup(mediaCodecType);
    return 0;
  }

  @Override
  public void playbackStartCallback(int sessionId) {
    // TODO
  }

  @Override
  public void playbackStopCallback(int sessionId) {
    // TODO
  }

  @Override
  public void sourceVideoConfigCallback(int index) {
    VideoConfiguration config = mVideoConfigurations.get(index);
    int codecWidth = 800;
    int codecHeight = 480;

    switch (config.getCodecResolution()) {
      case VIDEO_1280x720:
        codecWidth = 1280;
        codecHeight = 720;
        break;
      case VIDEO_1920x1080:
        codecWidth = 1920;
        codecHeight = 1080;
        break;
      case VIDEO_720x1280:
        codecWidth = 720;
        codecHeight = 1280;
        break;
      case VIDEO_1080x1920:
        codecWidth = 1080;
        codecHeight = 1920;
        break;
      case VIDEO_800x480:
      case VIDEO_2560x1440:
      case VIDEO_3840x2160:
      case VIDEO_1440x2560:
      case VIDEO_2160x3840:
        codecWidth = 800;
        codecHeight = 480;
        break;
    }

    mProjectionListener.onSourceVideoConfigChanged(codecWidth, codecHeight, config);
  }

  /**
   * @param focusMode Requested focus mode
   * @param reason Reason for request, -1 if not set.
   * @param unsolicited True if request is unsolicited.
   */
  public void setVideoFocus(int focusMode, int reason, boolean unsolicited) {
    mProjectionListener.onVideoFocusModeChange(focusMode, reason);
    nativeSetVideoFocus(focusMode, unsolicited);
  }

  @Override
  public void videoFocusCallback(int focus, int reason) {
    mProjectionListener.onVideoFocusRequest(focus, reason);
  }

  @Override
  public void updateUiConfigReplyCallback(byte[] uiConfig) {
    try {
      mCurrentUiConfig = UiConfig.parseFrom(uiConfig, ExtensionRegistryLite.getEmptyRegistry());
    } catch (Exception x) {
      mCurrentUiConfig = null;
      Log.e(TAG, "Failed to decode uiConfig!");
      throw new RuntimeException("Failed to decode uiConfig");
    }
  }

  @Nullable
  public UiConfig getCurrentUiConfig() {
    return mCurrentUiConfig;
  }

  /**
   * Send a RequestUpdateUiConfig message to the MD.
   *
   * @param uiConfig new ui configuration
   */
  public void updateUiConfig(UiConfig uiConfig) {
    nativeUpdateUiConfig(uiConfig.toByteArray());
  }

  public void setDisplayIdAndType(int displayId, DisplayType displayType) {
    nativeSetDisplayIdAndType(displayId, displayType.getNumber());
  }

  // This method can only be used for displays with Auxiliary display type.
  public void setInitialContentKeyCode(KeyCode keyCode) {
    nativeSetInitialContentKeyCode(keyCode.getNumber());
  }

  private native int nativeInit(
      int id, long nativeGalReceiver, boolean autoStart, int viewingDistance)
      throws IllegalStateException;

  private native void nativeShutdown();

  private native void nativeSetMaxUnackedFrames(int maxUnackedFrames);

  private native void nativeAckFrames(int sessionId, int numFrames);

  private native void nativeAckFramesNew(int sessionId, long[] receiveTimestampNs);

  private native void nativeAddSupportedConfiguration(
      int codecResolution,
      int fps,
      int widthMargin,
      int heightMargin,
      int density,
      int realDensity,
      int decoderAdditionalDepth,
      int pixelAspectRatio,
      int mediaCodecType,
      byte[] uiConfig);

  private native void nativeMaxUnackedFrames(int maxUnacked);

  private native void nativeSetVideoFocus(int focusMode, boolean unsolicited);

  private native void nativeSetCodecType(int codecType);

  private native void nativeUpdateUiConfig(byte[] uiConfig /* UiConfig Proto */);

  private native void nativeSetDisplayIdAndType(int displayId, int displayType);

  private native void nativeSetInitialContentKeyCode(int keyCode);
}
