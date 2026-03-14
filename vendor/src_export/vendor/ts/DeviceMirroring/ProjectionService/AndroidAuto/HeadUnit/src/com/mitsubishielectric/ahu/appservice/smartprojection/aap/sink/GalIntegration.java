/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    GalIntegration.java
/// @brief    GalIntegration.
/// @details  GalIntegration init GalReceiver.
/// @version 1.0
/// @author  zhangshuo
/// @date    2018-06-08
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-08               zhangshuo         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.aap.sink;

import android.os.Handler;
import android.view.KeyEvent;
import android.view.MotionEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import com.google.android.projection.proto.Protos;
import com.google.android.projection.proto.Protos.DisplayType;
import com.google.android.projection.proto.Protos.EvConnectorType;
import com.google.android.projection.proto.Protos.FuelType;
import com.google.android.projection.proto.Protos.KeyCode;
import com.google.android.projection.proto.Protos.MediaCodecType;
import com.google.android.projection.proto.Protos.NavigationStatusService;
import com.google.android.projection.protocol.AudioSink;
import com.google.android.projection.protocol.AudioSource;
import com.google.android.projection.protocol.BluetoothEndpoint;
import com.google.android.projection.protocol.CarWifi;
import com.google.android.projection.protocol.GalReceiver;
import com.google.android.projection.protocol.GalVerificationVendorExtension;
import com.google.android.projection.protocol.InputSource;
import com.google.android.projection.protocol.InputSource.InputInjector;
import com.google.android.projection.protocol.MediaBrowser;
import com.google.android.projection.protocol.MediaPlaybackStatus;
import com.google.android.projection.protocol.NavigationStatus;
import com.google.android.projection.protocol.PhoneStatus;
import com.google.android.projection.protocol.Radio;
import com.google.android.projection.protocol.RadioEndpoint;
import com.google.android.projection.protocol.SensorSource;
import com.google.android.projection.protocol.Transport;
import com.google.android.projection.protocol.VideoSink;
import com.google.android.projection.protocol.WifiProjectionEndpoint;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.audiofocus.AapAudioFocusManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataProvider;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

/**
 * Contains GAL initialization and car-specific and application-specific assumptions.
 */
public class GalIntegration {
    private static final String TAG = GalIntegration.class.getSimpleName();
    public static final int NUM_AUDIO_SINKS = 4;
    public static final int AUDIO_SINK_INDEX_MEDIA_PCM = 0;
    public static final int AUDIO_SINK_INDEX_TTS_PCM = 1;
    public static final int AUDIO_SINK_INDEX_MEDIA_AAC = 2;
    public static final int AUDIO_SINK_INDEX_TTS_AAC = 3;

    private static final int RADIO_SERVICE_ID = 1;
    private static final int WIFI_PROJECTION_SERVICE_ID = 2;
    private static final int SENSOR_SERVICE_ID = 3;
    private static final int AUDIO_SERVICE_MEDIA_ID = 4;
    private static final int AUDIO_SERVICE_TTS_ID = 5;
    private static final int AUDIO_SERVICE_SYSTEM_ID = 6;
    private static final int AUDIO_SOURCE_SERVICE_ID = 7;
    private static final int BLUETOOTH_SERVICE_ID = 8;
    private static final int NAVIGATION_STATUS_SERVICE_ID = 9;
    private static final int MEDIA_PLAYBACK_STATUS_SERVICE_ID = 10;
    private static final int MEDIA_BROWSE_SERVICE_ID = 11;
    private static final int PHONE_STATUS_SERVICE_ID = 12;
    private static final int GAL_VERIFICATION_VENDOR_EXTENSION_SERVICE_ID = 13;
    private static final int ECHO_VENDOR_EXTENSION_SERVICE_ID = 14;
    private static final int AUDIO_SERVICE_MEDIA_PCM_ID = 15;
    private static final int AUDIO_SERVICE_TTS_PCM_ID = 16;
    private static final int AUDIO_SERVICE_MEDIA_AAC_ID = 17;
    private static final int AUDIO_SERVICE_TTS_AAC_ID = 18;
    private static final int DISPLAY_SERVICE_ID = 19;
    // Due multi-display, we can have multiple video and input services.
    // New service should add their SERVICE_ID above, and update the service ID below accordingly.
    private AtomicInteger nextDisplayServiceId;

    private static final int MIN_INTERVAL_MS = 500;
    private static final  int NAVI_STATUS_HEIGHT = 480;
    private static final int NAVI_STATUS_WIDTH = 480;
    private static final int COLOUR_DEPTH_BITS = 16;

    public static final String USB_DISCONNECT_INTENT = "usb-disconnect";
    private static GalIntegration mGal;
    // Not very OO, but makes calls look nicer.
    public GalReceiver galReceiver;
    public AudioSink[] audioSinks;
    public AudioSource audioSource;
    public InputSource mainDisplayInputSource;
    public BluetoothEndpoint bluetooth;
    public WifiProjectionEndpoint wifiProjEndpoint;
    public SensorSource sensors;
    public VideoSink mainDisplayVideoSink;
    public Display mainDisplay;
    public NavigationStatus navigationStatus;
    public MediaPlaybackStatus mediaPlaybackStatus;
    public PhoneStatus phoneStatus;
    public GalVerificationVendorExtension galVerificationVendorExtension;
    public RadioEndpoint radioEndpoint;
    public Map<Integer, Display> displayIdDisplayMap = new HashMap<>();
    // MAIN display must have display ID 0;
    public static final int MAIN_DISPLAY_ID = 0;
    // Each display's VideoSink and InputSource services require a matching display ID.
    // After adding a display, this ID will be incremented for the next display.
    private final AtomicInteger currentDisplayId = new AtomicInteger(1);
    private CarWifi mCarWifi;
    private String mCarWifiBssid;
    private boolean mIsWireConnect = true;
    private String mVehicleMode = "invalid";


    /**
     * Singleton function.
     * @return GalIntegration.
     */
    public static synchronized GalIntegration getInstance() {
        if (mGal == null) {
            mGal = new GalIntegration();
        }
        return mGal;
    }

    /**
     * Init Gal.
     * @param galInitParameter GalInitParameter.
     * @return boolean.
     */
    public boolean init(GalInitParameter galInitParameter, boolean isWireConnect,
        VehicleDataProvider vehicleDataProvider) {
        nextDisplayServiceId = new AtomicInteger(DISPLAY_SERVICE_ID);
        LogUtil.info(TAG, "init nextDisplayServiceId:" + nextDisplayServiceId);
        if (vehicleDataProvider != null) {
            mVehicleMode = vehicleDataProvider.getVehicleMode();
            LogUtil.info(TAG, "init mVehicleMode:" + mVehicleMode);
        }
        mIsWireConnect = isWireConnect;
        galReceiver = new GalReceiver(
                galInitParameter.getAppMessageListener(),
                galInitParameter.getAudioFocusListener(),
                galInitParameter.getProjectedModeIconReceiver(),
                galInitParameter.getByeByeHandler(),
                galInitParameter.getHandler(),
                galInitParameter.getCarInfo(),
                galInitParameter.getRootCert(),
                galInitParameter.getClientCert(),
                galInitParameter.getPrivateKey());

        mainDisplayInputSource = new InputSource(new DefaultInputInjector(MAIN_DISPLAY_ID));
        sensors = new SensorSource(galInitParameter.getSupportedSensors(),
                SensorSource.LOCATION_CHARACTERIZATION_DEAD_RECKONED,
                galInitParameter.getSupportedFuelTypes(),
                galInitParameter.getSupporteConnectorTypes());
                mainDisplayVideoSink = new VideoSink(galInitParameter.getProjectionListener(),
                galInitParameter.isAutoStartProjection(), 0);
        mainDisplay =
            new Display(
                DisplayType.DISPLAY_TYPE_MAIN,
                mainDisplayVideoSink,
                mainDisplayInputSource,
                MAIN_DISPLAY_ID);
        displayIdDisplayMap.put(MAIN_DISPLAY_ID, mainDisplay);
        for (Display display : displayIdDisplayMap.values()) {
            galReceiver.registerCarService(
                nextDisplayServiceId.getAndIncrement(), display.getVideoSink());
            galReceiver.registerCarService(
                nextDisplayServiceId.getAndIncrement(), display.getInputSource());
        }
        AudioSink.AudioListener[] audioListeners = galInitParameter.getAudioListeners();
        audioSinks = new AudioSink[NUM_AUDIO_SINKS];
        LogUtil.info(TAG,"audioSinks size:" + audioSinks.length);

        for (int i = 0; i < audioSinks.length; i++) {
            audioSinks[i] = new AudioSink(audioListeners[i]);
            LogUtil.info(TAG,"audioSinks audioSinks[i]:" + audioSinks[i]);
        }
        audioSource = new AudioSource(MediaCodecType.MEDIA_CODEC_AUDIO_PCM,
                galInitParameter.getAudioSourceListener());
        bluetooth = new BluetoothEndpoint(galInitParameter.getBluetoothEventListener(),
                galInitParameter.getCarBluetoothAddress(),
                galInitParameter.getSupportedBluetoothPairingMethods());
        /*
        if (mVehicleMode != null && (mVehicleMode.equals(VehicleConst.ARGOX_363)
            || mVehicleMode.equals(VehicleConst.BUV_376)
            || mVehicleMode.equals(VehicleConst.DUV_598))) {
            navigationStatus = new NavigationStatus(
                    galInitParameter.getInstrumentClusterListener(),
                    MIN_INTERVAL_MS, NavigationStatusService.InstrumentClusterType.ENUM,
                    NAVI_STATUS_HEIGHT, NAVI_STATUS_WIDTH, COLOUR_DEPTH_BITS);
        } else {
            navigationStatus = null;
            LogUtil.info(TAG,"init Do not register navigationStatus");
        }
        */
        navigationStatus = null;
        LogUtil.info(TAG,"init Do not register navigationStatus");
        mediaPlaybackStatus = new MediaPlaybackStatus(
                galInitParameter.getInstrumentClusterListener());
        phoneStatus = new PhoneStatus(galInitParameter.getInstrumentClusterListener());
        // galVerificationVendorExtension =
        //     new GalVerificationVendorExtension(
        //         sensors, mainDisplayVideoSink, mainDisplayInputSource, surfaceView, audioFocusManager);
        mCarWifi = galInitParameter.getCarWifi();
        mCarWifiBssid = galInitParameter.getCarWifiBssid();
        return true;
    }

    /**
     * Gal registerCarService.
     */
    public void registerCarService() {
        if (galReceiver != null) {
            galReceiver.registerCarService(SENSOR_SERVICE_ID, sensors);
            galReceiver.registerCarService(BLUETOOTH_SERVICE_ID, bluetooth);
            LogUtil.info(TAG,"registerCarService mIsWireConnect:" + mIsWireConnect);
            galReceiver.registerCarService(AUDIO_SERVICE_MEDIA_PCM_ID,
                audioSinks[AUDIO_SINK_INDEX_MEDIA_PCM]);
            galReceiver.registerCarService(AUDIO_SERVICE_TTS_PCM_ID,
                audioSinks[AUDIO_SINK_INDEX_TTS_PCM]);
            galReceiver.registerCarService(AUDIO_SERVICE_MEDIA_AAC_ID,
                audioSinks[AUDIO_SINK_INDEX_MEDIA_AAC]);
            galReceiver.registerCarService(AUDIO_SERVICE_TTS_AAC_ID,
                audioSinks[AUDIO_SINK_INDEX_TTS_AAC]);
            galReceiver.registerCarService(AUDIO_SOURCE_SERVICE_ID, audioSource); //mic
            if (navigationStatus != null) {
                galReceiver.registerCarService(NAVIGATION_STATUS_SERVICE_ID, navigationStatus);
            } else {
                LogUtil.info(TAG,"registerCarService navigationStatus is null");
            }
            galReceiver.registerCarService(MEDIA_PLAYBACK_STATUS_SERVICE_ID, mediaPlaybackStatus);
            galReceiver.registerCarService(PHONE_STATUS_SERVICE_ID, phoneStatus);
            // Only initialize WifiProjectionEndpoint if wifi is available in this car.
            if (mCarWifiBssid != null) {
                wifiProjEndpoint = new WifiProjectionEndpoint(mCarWifiBssid, mCarWifi);
                galReceiver.registerCarService(WIFI_PROJECTION_SERVICE_ID, wifiProjEndpoint);
            }
        }
    }

    /**
     * Start connect GalReceiver.
     * @param transport Transport.
     */
    public void start(Transport transport) {
        if (galReceiver != null) {
            galReceiver.start(transport);
        }
    }

    /**
     * Stop GalReceiver.
     * @param reason Transport.StopReason .
     */
    public void stop(Transport.StopReason reason) {
        if (galReceiver != null) {
            galReceiver.stop(reason);
        }
    }

    /**
     * Destory GalReceiver.
     */
    public void destroy() {
        if (galReceiver != null) {
            LogUtil.info(TAG, "GalReceiver is destory, reset  galReceiver");
            galReceiver.destroy();
            galReceiver = null;
        }
    }

    public int getCurrentDisplayId() {
        return currentDisplayId.get();
    }

    /**
     * This method should only be called from {@link
     * com.google.android.car.tests.carservice.CarEmulator#addDisplay}.
     */
    public InputInjector createDefaultInputInjector() {
        return new DefaultInputInjector(currentDisplayId.get());
    }

    /** All non-Main displays have to be added before calling {@link #init} */
    public void addDisplay(DisplayType displayType, VideoSink videoSink, InputSource inputSource) {
        Display display =
            new Display(displayType, videoSink, inputSource, currentDisplayId.getAndIncrement());
        displayIdDisplayMap.put(display.getDisplayId(), display);
    }

    /** Class to hold the display's necessary information. */
    public static class Display {
        private final int displayId;
        private final VideoSink videoSink;
        private final InputSource inputSource;
        private final DisplayType displayType;
        private KeyCode keyCode;

        public Display(
            DisplayType displayType, VideoSink videoSink, InputSource inputSource, int displayId) {
            this.displayId = displayId;
            this.displayType = displayType;
            this.videoSink = videoSink;
            this.inputSource = inputSource;
        }

        public void setUpVideoSinkProperties() {
            videoSink.setCodecType(MediaCodecType.MEDIA_CODEC_VIDEO_H264_BP);
            LogUtil.info(TAG,"setUpVideoSinkProperties  displayId:" + displayId
                + " displayType:" + displayType);
            videoSink.setDisplayIdAndType(displayId, displayType);
            if (keyCode != null) {
                videoSink.setInitialContentKeyCode(keyCode);
            }
        }

        public void setUpInputSourceProperties() {
            inputSource.setDisplayId(displayId);
        }

        public void setInitialContentKeyCode(KeyCode keyCode) {
            this.keyCode = keyCode;
        }

        public DisplayType getDisplayType() {
            return displayType;
        }

        public int getDisplayId() {
            return displayId;
        }

        public InputSource getInputSource() {
            return inputSource;
        }

        public VideoSink getVideoSink() {
            return videoSink;
        }
    }

    private class DefaultInputInjector implements InputSource.InputInjector {
        private final int displayIndex;

        public DefaultInputInjector(int displayIndex) {
            this.displayIndex = displayIndex;
        }

        @Override
        public void onMotionEvent(MotionEvent event) {
            // mSurfaceView.dispatchTouchEvent(event);
        }

        @Override
        public void onKeyEvent(KeyEvent event) {
            // mSurfaceView.dispatchKeyEvent(event);
        }

        @Override
        public void onRelativeEvent(int keyCode, int delta) {
            displayIdDisplayMap.get(displayIndex).getInputSource().sendRelativeEvent(keyCode, delta);
        }
    }

    /**
     * Sends phone call availability status to MD.
     *
     */
    public void setCallAvailability(boolean callAvailable) {
        if (galReceiver != null) {
            galReceiver.setCallAvailability(callAvailable);
        }
    }

}
