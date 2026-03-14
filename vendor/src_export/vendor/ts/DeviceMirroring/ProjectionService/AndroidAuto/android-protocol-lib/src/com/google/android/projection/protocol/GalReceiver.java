// Copyright 2014 Google Inc. All Rights Reserved.

package com.google.android.projection.protocol;

import android.os.Build;
import android.os.Handler;
import android.util.Log;
import android.util.SparseArray;
import androidx.annotation.Nullable;
import com.google.android.projection.common.UsedByNative;
import com.google.android.projection.proto.Protos.AudioFocusRequestType;
import com.google.android.projection.proto.Protos.AudioFocusStateType;
import com.google.android.projection.proto.Protos.MessageStatus;
import com.google.android.projection.proto.Protos.NavFocusType;
import com.google.android.projection.proto.Protos.VoiceSessionStatus;
import com.google.android.projection.transport.net.TcpTransport;
import com.google.android.projection.protocol.Transport.StopReason;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

/** Fundamental class for GAL protocol. */
public class GalReceiver implements NativeObject, ControllerCallbacks {
  public interface AudioFocusListener {
    void onAudioFocusRequest(int request);
  }

  public interface AppMessageListener {
    void onNavigationFocusRequest(int focusType);

    /**
     * Voice session state notification from phone.
     *
     * @param state should be either {@link #VOICE_RECOGNITION_STATE_STARTED} or {@link
     *     #VOICE_RECOGNITION_STATE_ENDED}.
     */
    void onVoiceSessionNotification(int state);

    /** Battery level notification from phone. */
    void onBatteryStatusNotification(int batteryLevel, int timeRemainingS, boolean batteryCritical);

    /** The receiver library encountered an unrecoverable error. */
    void onUnrecoverableError(MessageStatus err);

    void onDisconnected(@Nullable StopReason stopReason);

    /** The ping RTT between the HU and the MD has exceeded 200 ms for 5 consecutive pings. */
    void onPoorWirelessNetworkConnectivity();
  }

  /** Listener {@link UserSwitchListener} */
  public interface UserSwitchListener {
    /** Called when head unit receives CarConnectedDevicesRequest from mobile devices. */
    void onCarConnectedDevicesRequest();

    /** Called when head unit receives UserSwitchRequest from mobile devices. */
    void onUserSwitchRequest(ConnectedDevice selectedDevice);
  }

  public interface ProjectedModeIconReceiver {
    void setProjectedModeIcon(byte[] iconArray, String label);
  }

  public interface ByeByeHandler {
    void onByeByeRequest(int reason);

    void onByeByeResponse();
  }

  public static class CarInfo {
    @UsedByNative public String manufacturer;
    @UsedByNative public String model;
    @UsedByNative public String modelYear;
    @UsedByNative public String vehicleId;
    @UsedByNative public int driverPosition;
    @UsedByNative public String headUnitMake;
    @UsedByNative public String headUnitModel;
    @UsedByNative public String headUnitSoftwareBuild;
    @UsedByNative public String headUnitSoftwareVersion;
    @UsedByNative public boolean canPlayNativeMediaDuringVr;
    @UsedByNative public int sessionConfiguration;
    @UsedByNative public String displayName;

    public CarInfo(
        String manufacturer,
        String model,
        String modelYear,
        String vehicleId,
        int driverPosition,
        String headUnitMake,
        String headUnitModel,
        String headUnitSoftwareBuild,
        String headUnitSoftwareVersion,
        boolean canPlayNativeMediaDuringVr,
        int sessionConfiguration,
        String displayName) {
      this.manufacturer = manufacturer;
      this.model = model;
      this.modelYear = modelYear;
      this.vehicleId = vehicleId;
      this.driverPosition = driverPosition;
      this.headUnitMake = headUnitMake;
      this.headUnitModel = headUnitModel;
      this.headUnitSoftwareBuild = headUnitSoftwareBuild;
      this.headUnitSoftwareVersion = headUnitSoftwareVersion;
      this.canPlayNativeMediaDuringVr = canPlayNativeMediaDuringVr;
      this.sessionConfiguration = sessionConfiguration;
      this.displayName = displayName;
    }
  }

  /** Information about mobile devices connected to the head unit. */
  @UsedByNative
  public static class ConnectedDevice {
    @UsedByNative public final String deviceName;
    @UsedByNative public final int deviceId;

    @UsedByNative
    public ConnectedDevice(String deviceName, int deviceId) {
      this.deviceName = deviceName;
      this.deviceId = deviceId;
    }
  }

  public static final int AUDIO_FOCUS_STATE_GAIN =
      AudioFocusStateType.AUDIO_FOCUS_STATE_GAIN.getNumber();
  public static final int AUDIO_FOCUS_STATE_LOSS =
      AudioFocusStateType.AUDIO_FOCUS_STATE_LOSS.getNumber();
  public static final int AUDIO_FOCUS_STATE_LOSS_TRANSIENT_CAN_DUCK =
      AudioFocusStateType.AUDIO_FOCUS_STATE_LOSS_TRANSIENT_CAN_DUCK.getNumber();
  public static final int AUDIO_FOCUS_STATE_LOSS_TRANSIENT =
      AudioFocusStateType.AUDIO_FOCUS_STATE_LOSS_TRANSIENT.getNumber();
  public static final int AUDIO_FOCUS_STATE_GAIN_TRANSIENT =
      AudioFocusStateType.AUDIO_FOCUS_STATE_GAIN_TRANSIENT.getNumber();
  public static final int AUDIO_FOCUS_STATE_GAIN_MEDIA_ONLY =
      AudioFocusStateType.AUDIO_FOCUS_STATE_GAIN_MEDIA_ONLY.getNumber();
  public static final int AUDIO_FOCUS_STATE_GAIN_TRANSIENT_GUIDANCE_ONLY =
      AudioFocusStateType.AUDIO_FOCUS_STATE_GAIN_TRANSIENT_GUIDANCE_ONLY.getNumber();

  /** Phone is releasing audio focus. Car still needs to send denyAudioFocus to take away focus. */
  public static final int AUDIO_FOCUS_RELEASE =
      AudioFocusRequestType.AUDIO_FOCUS_RELEASE.getNumber();

  /** audio focus request from phone */
  public static final int AUDIO_FOCUS_GAIN = AudioFocusRequestType.AUDIO_FOCUS_GAIN.getNumber();

  public static final int AUDIO_FOCUS_GAIN_TRANSIENT =
      AudioFocusRequestType.AUDIO_FOCUS_GAIN_TRANSIENT.getNumber();
  public static final int AUDIO_FOCUS_GAIN_TRANSIENT_MAY_DUCK =
      AudioFocusRequestType.AUDIO_FOCUS_GAIN_TRANSIENT_MAY_DUCK.getNumber();

  public static final int VOICE_RECOGNITION_STATE_STARTED =
      VoiceSessionStatus.VOICE_SESSION_START.getNumber();
  public static final int VOICE_RECOGNITION_STATE_ENDED =
      VoiceSessionStatus.VOICE_SESSION_END.getNumber();

  public static final int NAVIGATION_FOCUS_STATE_NATIVE = NavFocusType.NAV_FOCUS_NATIVE.getNumber();
  public static final int NAVIGATION_FOCUS_STATE_PROJECTED =
      NavFocusType.NAV_FOCUS_PROJECTED.getNumber();

  public static final int DRIVER_SIDE_LEFT = 0;
  public static final int DRIVER_SIDE_RIGHT = 1;
  public static final int DRIVER_SIDE_CENTER = 2;

  public static final int BYEBYE_REASON_USER_SELECTION = 1;
  public static final int BYEBYE_REASON_DEVICE_SWITCH = 2;
  public static final int BYEBYE_REASON_NOT_SUPPORTED = 3;
  public static final int BYEBYE_REASON_NOT_CURRENTLY_SUPPORTED = 4;

  private static final String TAG = AndroidHeadUnitLogging.TAG_GAL_RECEIVER;
  private static final boolean VERBOSE_LOGGING_ENABLED = false;

  private final SparseArray<CarServiceProvider> mRegisteredServices = new SparseArray<>();
  private final AudioFocusListener mAudioFocusListener;
  private final AppMessageListener mAppMessageListener;
  private final ProjectedModeIconReceiver mProjectedModeIconReceiver;
  private ByeByeHandler mByeByeHandler;
  private final InputOutputThreads mGalio;
  private final Handler mHandler;
  @UsedByNative private long mNativeGalReceiver;
  private final AtomicBoolean mStopping = new AtomicBoolean();

  private boolean mIsWirelessConnection = false;

  public GalReceiver(
      AppMessageListener appMessageListener,
      AudioFocusListener audioFocusListener,
      ProjectedModeIconReceiver projectedModeIconReceiver,
      ByeByeHandler byeByeHandler,
      Handler handler,
      CarInfo carInfo,
      String rootCert,
      String clientCert,
      String privateKey) {
    mAppMessageListener = appMessageListener;
    mAudioFocusListener = audioFocusListener;
    mProjectedModeIconReceiver = projectedModeIconReceiver;
    mByeByeHandler = byeByeHandler;
    mHandler = handler;
    mGalio = new InputOutputThreads(handler, new FrameParser(this));

    nativeInit();
    if (!nativeSetCreds(rootCert, clientCert, privateKey)) {
      throw new RuntimeException("SSL initialization failed");
    }
    nativeSetCarInfo(carInfo);
  }

  @Override
  public synchronized long getNativeInstance() {
    return mNativeGalReceiver;
  }

  @Override
  public synchronized void destroy() {
    mStopping.set(true);
    destroyCarServices();
    nativeShutdown();
    mByeByeHandler = null;
  }

  public synchronized void start(Transport transport) {
    if (mStopping.get()) {
      throw new RuntimeException("can't be started after teardown");
    }

    mIsWirelessConnection = transport instanceof TcpTransport ? true : false;
    LogUtil.info(TAG, "start mIsWirelessConnection: " + mIsWirelessConnection);
    startCarServices();
    nativeSetTransportConfigurationListener(transport);
    nativeStart();
    // Start I/O.
    mGalio.start(transport);
  }

  public synchronized void stop(Transport.StopReason reason) {
    // Stop I/O.
    mStopping.set(true);
    mGalio.stop(reason);
  }

  public synchronized boolean registerCarService(int serviceId, CarServiceProvider service) {
    if (mStopping.get()) {
      throw new RuntimeException("can't register services after teardown");
    }
    if (mRegisteredServices.get(serviceId) != null) {
      throw new IllegalArgumentException("this service ID is already taken");
    }
    mRegisteredServices.put(serviceId, service);
    if (!service.create(serviceId, mNativeGalReceiver)) {
      LogUtil.error(TAG, "Service " + serviceId + " failed to init.");
      return false;
    }
    return true;
  }

  @Override
  public void unrecoverableErrorCallback(int err) {
    mHandler.post(new Runnable() {
        @Override
        public void run() {
          LogUtil.info(TAG, "Encountered unrecoverable error!");
          if (err == MessageStatus.STATUS_PING_TIMEOUT.getNumber()) {
            stop(StopReason.PING_TIMEOUT);
          } else {
            mAppMessageListener.onUnrecoverableError(MessageStatus.forNumber(err));
          }
        }
    });
  }

  @Override
  public void serviceDiscoveryRequestCallback(
      byte[] smallIcon,
      byte[] mediumIcon,
      byte[] largeIcon,
      String label,
      String deviceName,
      String instanceId) {
    mProjectedModeIconReceiver.setProjectedModeIcon(mediumIcon, label);
  }

  @Override
  public void bugreportRequestCallback(long timestamp) {
    if (VERBOSE_LOGGING_ENABLED) {
      LogUtil.info(TAG, "Received a bugreport request. Remote timestamp=" + timestamp);
    }
  }

  /**
   * Send navigation focus state to phone.
   *
   * @param state should be {@link #NAVIGATION_FOCUS_STATE_NATIVE} or {@link
   *     #NAVIGATION_FOCUS_STATE_PROJECTED}.
   */
  public synchronized void sendNavigationFocusState(int state) {
    nativeSetNavFocus(state);
  }

  @Override
  public void navigationFocusCallback(int focusType) {
    LogUtil.info(TAG, "navigation focus request from phone");
    mAppMessageListener.onNavigationFocusRequest(focusType);
  }

  @Override
  public void byeByeRequestCallback(int reason) {
    LogUtil.info(TAG, "ByeByeRequest from phone, reason:" + reason);
    if (mByeByeHandler != null) {
      mByeByeHandler.onByeByeRequest(reason);
    }
  }

  @Override
  public void byeByeResponseCallback() {
    LogUtil.info(TAG, "ByeByeResponse from phone");
    if (mByeByeHandler != null) {
      mByeByeHandler.onByeByeResponse();
    }
  }

  @Override
  public void voiceSessionNotificationCallback(int status) {
    LogUtil.info(TAG, "Voice session notification, status = " + status);
    mAppMessageListener.onVoiceSessionNotification(status);
  }

  // TODO: move ByeBye handling into this class
  // add callback to shut down GAL (not send any more messages)
  // after sending ByeByeResponse, only send the remaining queued frames before closing transport
  public synchronized void sendByeByeRequest(int code) {
    nativeSendByeByeRequest(code);
  }

  public synchronized void sendByeByeResponse() {
    nativeSendByeByeResponse();
  }

  /**
   * @deprecated The user switching APIs previously documented in HUIG v2.3.1 should be considered
   *     experimental and not included in production HU (R05-575).
   */
  @Deprecated
  public synchronized void sendCarConnectedDevices(
      List<ConnectedDevice> connectedDevices, boolean unsolicited, boolean finalList) {
    nativeSendCarConnectedDevices(connectedDevices, unsolicited, finalList);
  }

  public synchronized void sendUserSwitchResponse(int status, ConnectedDevice connectedDevice) {
    nativeSendUserSwitchResponse(status, connectedDevice);
  }

  @Override
  public void carConnectedDevicesRequestCallback() {
    LogUtil.info(TAG, "carConnectedDevicesRequestCallback: user switch is not support, ignored.");
  }

  @Override
  public void userSwitchRequestCallback(ConnectedDevice selectedDevice) {
    LogUtil.info(TAG, "userSwitchRequestCallback: user switch is not support, ignored.");
  }

  @Override
  public void batteryStatusNotificationCallback(
      int batteryLevel, int timeRemainingS, boolean batteryCritical) {
    mAppMessageListener.onBatteryStatusNotification(batteryLevel, timeRemainingS, batteryCritical);
  }

  /**
   * Give or take away focus.
   *
   * @param focusState one of {@link GalReceiver#AUDIO_FOCUS_STATE_GAIN}, {@link
   *     GalReceiver#AUDIO_FOCUS_STATE_LOSS}, or {@link
   *     GalReceiver#AUDIO_FOCUS_STATE_LOSS_TRANSIENT}.
   * @param unsolicited whether this is a reply to phone (false) or coming from car (true)
   */
  public synchronized void setAudioFocus(int focusState, boolean unsolicited) {
    nativeSetAudioFocus(focusState, unsolicited);
  }

  /**
   * Sends phone call availability status to MD.
   *
   * @param callAvailable Whether phone call via HFP is avAccessPointTypeailable.
   */
  public synchronized void setCallAvailability(boolean callAvailable) {
    nativeSetCallAvailability(callAvailable);
  }

  @Override
  public void audioFocusRequestCallback(int request) {
    mAudioFocusListener.onAudioFocusRequest(request);
  }

  @Override
  public void highLatencyCallback(int[] latencies) {
    mHandler.post(
        new Runnable() {
          @Override
          public void run() {
            mAppMessageListener.onPoorWirelessNetworkConnectivity();
          }
        });
  }

  @Override
  public void latencyBackToNormalCallback(int[] latencies) {}

  private boolean startCarServices() {
    int failedCount = 0;
    for (int i = 0; i < mRegisteredServices.size(); ++i) {
      int serviceId = mRegisteredServices.keyAt(i);
      CarServiceProvider service = mRegisteredServices.get(serviceId);
      if (!nativeRegister(service.getNativeInstance())) {
        LogUtil.error(TAG, "Service " + serviceId + " failed to register.");
        ++failedCount;
      }
    }
    return failedCount < mRegisteredServices.size();
  }

  private void destroyCarServices() {
    for (int i = 0; i < mRegisteredServices.size(); ++i) {
      int serviceId = mRegisteredServices.keyAt(i);
      CarServiceProvider service = mRegisteredServices.get(serviceId);
      service.destroy();
    }
    mRegisteredServices.clear();
  }

  private static class FrameParser implements InputOutputThreads.FrameParser {

    private final GalReceiver galReceiver;

    private Runnable mOnQueueFlushed;

    public FrameParser(GalReceiver galReceiver) {
      this.galReceiver = galReceiver;
    }

    @Override
    public void onTerminating(@Nullable Runnable onQueueFlushedAction) {
      galReceiver.mStopping.set(true);

      if (onQueueFlushedAction != null) {
        LogUtil.info(TAG, "onTerminating, flushing controller queue");
        mOnQueueFlushed = onQueueFlushedAction;
        galReceiver.nativeFlushControllerChannelQueue();
      } else {
        LogUtil.info(TAG, "onTerminating, prepare shutdown");
        galReceiver.nativePrepareShutdown();
      }
    }

    @Override
    public void onThreadsTerminated(@Nullable Transport.StopReason stopReason) {
      galReceiver.mAppMessageListener.onDisconnected(stopReason);
    }

    @Override
    public int getFrameSizeToRead(byte[] header, int length) {
      return galReceiver.nativeGetAdditionalBytesToRead(header);
    }

    @Override
    public void enqueueIncomingFrame(byte[] frame, int length) {
      galReceiver.nativeQueueIncoming(frame, length);
    }

    @Override
    public int dequeueOutgoingFrame(byte[] buffer) {
      int len = galReceiver.nativeGetEncodedFrame(buffer);
      if (len == 0 && galReceiver.mStopping.get() && mOnQueueFlushed != null) {
        galReceiver.nativePrepareShutdown();
        // We requested to stop and queue is now flushed. We can safely close socket.
        LogUtil.info(TAG, "Controller queue is empty");
        mOnQueueFlushed.run();
      }
      return len;
    }
  }

  private native void nativeInit(GalReceiver this);

  private native void nativeStart();

  private native void nativeFlushControllerChannelQueue();

  private native void nativePrepareShutdown();

  private native void nativeShutdown();

  private native int nativeGetAdditionalBytesToRead(byte[] buf);

  private native int nativeQueueIncoming(byte[] buf, int len);

  private native int nativeGetEncodedFrame(byte[] buf);

  private native boolean nativeRegister(long nativeProtocolEndpoint);

  private native boolean nativeSetTransportConfigurationListener(
      ConnectionConfigurationCallbacks connectionConfigurationCallbacks);

  private native void nativeSetIdentityInfo(String make, String model, String year, String id);

  private native void nativeSetHeadUnitInfo(
      String make, String model, String build, String version);

  private native void nativeSetCarInfo(GalReceiver this, CarInfo info);

  private native void nativePing(long timestamp, boolean bugReport);

  private native boolean nativeSetCreds(
      GalReceiver this, String rootCert, String clientCert, String privKey);

  private native void nativeSetNavFocus(int type);

  private native void nativeSendByeByeRequest(int code);

  private native void nativeSendByeByeResponse();

  private native void nativeSetAudioFocus(int focusState, boolean unsolicited);

  private native void nativeSendCarConnectedDevices(
      List<ConnectedDevice> connectedDevices, boolean unsolicited, boolean finalList);

  private native void nativeSendUserSwitchResponse(int status, ConnectedDevice connectedDevice);

  private native void nativeSetCallAvailability(boolean callAvailable);

  static {
    // JNI doesn't work under Robolectric, so skip trying to load the library there.
    // Tests will be able to use constants defined on this class, and any non-native methods,
    // but they will fail if they hit a JNI call.
    if (!"robolectric".equals(Build.FINGERPRINT)) {
      System.loadLibrary("autoreceiver_jni");
    }
  }
}
