/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    AudioModeResourceManager.java
/// @brief   AudioModeResourceManager.
/// @details AudioModeResourceManager.
/// @version 1.0
/// @author  fengdening
/// @date    2018-06-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-09-05               zhangshuo         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.media.AudioSystem;
import android.os.RemoteException;
import android.os.Handler;
import android.os.Message;
import android.os.Looper;
import android.os.SystemClock;
import android.telephony.TelephonyManager;
import android.telephony.PhoneStateListener;
import android.media.AudioAttributes;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.hardkey.HardKeyManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.MediaNotificationController;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataProvider;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaServiceCallback;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothConst;

import java.util.List;
import java.util.Vector;
import java.util.Arrays;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Set;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.io.BufferedInputStream;

/**
 * Projection application call ResourceManager to communicate with
 * audio system and video system.
 */
public class FeaturesResourceManager {
    private static final String TAG = FeaturesResourceManager.class.getSimpleName();
    private static final String CONFIG_DATA_AA_VR_FILE = "SSE_AA_VR.scd";
    private static final String CONFIG_DATA_CP_SIRI_FILE = "SSE_CP_Siri.scd";
    private static final String CONFIG_DATA_CP_TEL_NB_8K_FILE = "SSE_CP_Tel_NB.scd";
    private static final String CONFIG_DATA_CP_TEL_NB_16K_FILE = "SSE_CP_Tel_NB_16k.scd";
    private static final String CONFIG_DATA_CP_TEL_WB_16K_FILE = "SSE_CP_Tel_WB.scd";
    private static final String CONFIG_DATA_CP_TEL_NB_24K_FILE = "SSE_CP_Tel_NB_24k.scd";
    private static final String CONFIG_DATA_CP_TEL_WB_24K_FILE = "SSE_CP_Tel_WB_24k.scd";
    private static final String CONFIG_DATA_CP_TEL_FT_24K_FILE = "SSE_CP_FT.scd";
    private static final String CONFIG_DATA_CP_TEL_NB_32K_FILE = "SSE_CP_Tel_NB_32k.scd";
    private static final String CONFIG_DATA_CP_TEL_WB_32K_FILE = "SSE_CP_Tel_WB_32k.scd";
    private static final String CONFIG_DATA_CP_TEL_FT_32K_FILE = "SSE_CP_FT_32k.scd";
    private static final String CONFIG_DATA_CP_TEL_SWB_32K_FILE = "SSE_CP_Tel_SWB.scd";
    private static final String CONFIG_DATA_CP_TEL_NB_48K_FILE = "SSE_CP_Tel_NB_48k.scd";
    private static final String CONFIG_DATA_CP_TEL_WB_48K_FILE = "SSE_CP_Tel_WB_48k.scd";
    private static final String CONFIG_DATA_CP_TEL_FT_48K_FILE = "SSE_CP_FT_48k.scd";
    private static final String CONFIG_DATA_CP_TEL_SWB_48K_FILE = "SSE_CP_Tel_SWB_48k.scd";
    private static final String CONFIG_DATA_CP_TEL_FBS_48K_FILE = "SSE_CP_Tel_FB.scd";

    private static final int READ_BUFFER_SIZE = 1024;
    private static final int RETRY_TIME = 100;
    private static final long REQUEST_WAIT_TIME_MS = 1000;
    private static final long RETRY_GET_MANAGER_MAX_TIME = 50;
    private static final int FADE_TIME = 100;
    private static final int FADE_VOLUME = -10;
    private static final int RETRY_GET_LAST_AUIDO = 1;
    private static final int RETRY_GET_LAST_AUIDO_TIME = 500;

    private static final int TEMP_USECASE_MIC_ONLY = 2;

    public static final int CARPLAY_TELEPHONY_NONE   = 0;
    public static final int CARPLAY_TELEPHONY_8K_8K   = 1;
    public static final int CARPLAY_TELEPHONY_8K_16K  = 2;
    public static final int CARPLAY_TELEPHONY_16K_16K = 3;
    public static final int CARPLAY_TELEPHONY_8K_24K = 4;
    public static final int CARPLAY_TELEPHONY_16K_24K = 5;
    public static final int CARPLAY_TELEPHONY_24K_24K = 6;
    public static final int CARPLAY_TELEPHONY_8K_32K = 7;
    public static final int CARPLAY_TELEPHONY_16K_32K = 8;
    public static final int CARPLAY_TELEPHONY_24K_32K = 9;
    public static final int CARPLAY_TELEPHONY_32K_32K = 10;
    public static final int CARPLAY_TELEPHONY_8K_48K = 11;
    public static final int CARPLAY_TELEPHONY_16K_48K = 12;
    public static final int CARPLAY_TELEPHONY_24K_48K = 13;
    public static final int CARPLAY_TELEPHONY_32K_48K = 14;
    public static final int CARPLAY_TELEPHONY_48K_48K = 15;
    public static int mCarPlayPhoneType = CARPLAY_TELEPHONY_NONE;

    public static final int NATIVE_MEDIA_NONE        = -1;
    public static final int NATIVE_MEDIA_AM          =  0;
    public static final int NATIVE_MEDIA_FM          =  1;
    public static final int NATIVE_MEDIA_USB1        =  2;
    public static final int NATIVE_MEDIA_USB2        =  3;
    public static final int NATIVE_MEDIA_BTA         =  4;
    public static final int NATIVE_MEDIA_AUX         =  5;
    public static final int NATIVE_MEDIA_SIRIUS_XM    =  6;
    public static final int NATIVE_MEDIA_ALEXA_MUSIC  =  7;

    private static final int MUTE_STATE_OFF = 0;
    private static final int MUTE_STATE_ON  = 1;
    private static final int IGNORE_STATE_OFF = 0x00;
    private static final int IGNORE_STATE_ON = 0x01;
    private static final int VOLUME_GROUP_ENTERTAINMENT = 0x00;

    private Semaphore mMediaRequestSemaphore = new Semaphore(0);
    private final Semaphore mInterruptRequestSemaphore = new Semaphore(0);
    private final Semaphore mMicSemaphore = new Semaphore(0);

    private int mMediaRequestResult = ResourceConst.AudioFocusReqResult
            .AUDIOFOCUS_REQUEST_GRANTED.ordinal();
    private int mInterruptRequestResult = ResourceConst.AudioFocusReqResult
            .AUDIOFOCUS_REQUEST_GRANTED.ordinal();
    private int mRequestMicResult = ResourceConst.MicFocusReqResult
            .MICFOCUS_REQUEST_GRANTED.ordinal();
    private BluetoothConst.BtPhoneStatus mBtPhoneStatus
        = BluetoothConst.BtPhoneStatus.PHONE_STATUS_IDLE;

    private boolean mIsSelfReqestMic = false;
    private boolean mIsMediaPauseByMirrorId = false;
    private boolean mIsInterruptPauseByMirrorId = false;
    private boolean mIsInterruptRequestTimeout = false;
    private boolean mIsMicRequestTimeout = false;
    private boolean mIsMediaPauseByInterrupt = false;
    private boolean mIsCpLastAudioMode = false;
    private boolean mIsAudioSourceChange = false;
    private boolean mIsPasuedBeforeActived = false;
    private boolean mIsTaAudioStarted = false;
    private boolean mIsAudioSignalServiceStarted = false;

    /**
     * InfotainmentStateService package name.
     */
    private static final String MS_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.appservice.mediaservice";

    /**
     * InfotainmentStateService service name.
     */
    private static final String MS_SERVICE_NAME
            = "com.mitsubishielectric.ahu.appservice.mediaservice.MediaService";

    private  ResourceConst.AudioId mMediaPauseCauseAudioId = ResourceConst.AudioId.NO_APP;

    protected Context mContext;
    private AudioModeManager mAudioModeManager;
    private AudioMicManager mAudioMicManager;
    private IMediaServiceCallback mIMediaServiceCallback;
    private AudioSignalProcessingService mAudioSingnalProcessService = null;
    private PhoneState mPhoneState;
    private List<ResourceChangeNotify> mResourceChangeNotifyList;
    private List<MirrorOnAudioSourceStateListener> mMirrorOnAudioSourceStateListenerList;
    private int mCurAppStateChangeId = 0;
    private int mNativeMediaId = -1;
    private int mRetryCount = 0;
    private int mConnectMode = -1;
    private int mConnectState = -1;
    private MirrorOnMicEventListener mMicEventListener = null;
    private int mCurMicId = -1;
    private EntertainmentActionListener mEntertainmentListener = null;
    private InformationActionListener mInformationListener = null;
    private EntertainmentMuteStateListener mEntertainmentMuteStateListener = null;
    private MirrorOnAudioSourceStateListener mMirrorOnAudioSourceStateListener = null;
    private LastAudioNotify mLastAudioNotify = null;
    private Set<Integer> mAudioFocusRequestSet = new HashSet<Integer>();
    private HashMap<Integer, Boolean> mLastAudioFocusMap = new HashMap<Integer, Boolean>();
    private int mCurrentMuteState = MUTE_STATE_OFF;
    private int mLastMuteState = MUTE_STATE_OFF;
    private int mCallbackMuteState = -1;
    private boolean mIsMuteOnCalled = false;
    private boolean mIsIgnoreVolumeChangeCalled = false;
    private boolean mIsForConnect = false;

    private int mHighPriorityAudioResourceId = -1;

    private static final int WAIT_CP_MEDIA_AUDIO_FOCUS_RESULT = 1;
    private static final int WAIT_CP_INFO_AUDIO_FOCUS_RESULT  = 2;
    private Handler mWaitAudioFocusResultHandler = null;

    private int [] mMediaId = {
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IP_RADIO,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD_2,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD_OUT,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_MTP,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_MTP_2,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_OWNERSMANUAL,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_AM,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_DAB,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_HD_AM,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_HD_FM,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_SIRIUS,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_TI,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_NEWS,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_SPORTS,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_OTHER,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_TRAFFIC,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_ALARM,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_ROAD_TRAFFIC_FLASH,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_TRANSPORT_FLASH,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_WARNING_AND_SERVICE,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_NEWS_FLASH,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_AREA_WEATHER_FLASH,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_EVENT_ANNOUNCEMENTS,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_SPECIAL_EVENT,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_PROGRAM_INFORMATION,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_SPORT_REPORT,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_OTHER,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_HDRADIO_TRANSPORTATION,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_AM_TRAFFIC_INFORMATION,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_SIRIUS_TRAFFIC_JUMP,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_ALARM,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_NEWS,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_SPORTS,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_WEATHER,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_OTHER,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_TRAFFIC,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_ALARM,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_ROAD_TRAFFIC_FLASH,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_TRANSPORT_FLASH,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_WARNING_AND_SERVICE,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_NEWS_FLASH,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_AREA_WEATHER_FLASH,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_EVENT_ANNOUNCEMENTS,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_SPECIAL_EVENT,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_PROGRAM_INFORMATION,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_SPORT_REPORT,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_FINANCIAL_REPORT,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_OTHER,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_HDRADIO_TRANSPORTATION,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_AM_TRAFFIC_INFORMATION,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_SIRIUS_TRAFFIC_JUMP,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_3RD_ENT_GAIN,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ALEXA_MUSIC,
    };

    private int [] mHighPriorityId = {
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU_MULTI,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_TEL,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_GAIN ,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_MAYDUCK,
    };

    private int [] mInterruptId = {
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_APP_TTS,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_ENT_TRANSIENT,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_ENT_MAYDUCK,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_GAIN,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_TRANSIENT,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_MAYDUCK,
    };

    private int [] mMirrorId = {
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_DUCK,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_TRANSIENT,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_UI_DUCK,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_TRANSIENT,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_VOICE_DUCK,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_LEGACYINCALL,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_DEFAULT,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_NODUCK,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB,
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARLIFE_MEDIA,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_DUCK,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR,
    };

    private int [] mCarLifeMirrirId = {
        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARLIFE_MEDIA,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_DUCK,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR,
    };

    private int [] mMirrorInforId = {
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_DUCK,
        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR,
    };

    private FeaturesResourceManager() {
        mMicEventListener = new MirrorOnMicEventListener();
        mEntertainmentListener = new EntertainmentActionListener();
        mInformationListener = new InformationActionListener();
        mEntertainmentMuteStateListener = new EntertainmentMuteStateListener();
        mMirrorOnAudioSourceStateListener = new MirrorOnAudioSourceStateListener();
    }

    /**
     * Register notification for projection application.
     *
     * @param notify
     *         notification sent to projection application.
     */
    public void registerResourceNotify(ResourceChangeNotify notify) {
        LogUtil.debug(TAG, "Register ResourceNotify start");
        if (notify != null) {
            synchronized (mResourceChangeNotifyList) {
                if (!mResourceChangeNotifyList.contains(notify)) {
                    mResourceChangeNotifyList.add(notify);
                }
            }
        }
        LogUtil.debug(TAG, "Register ResourceNotify end");
    }

    /**
     * Unregister notification for projection application.
     *
     * @param notify
     *         notification sent to projection application.
     */
    public void unregisterResourceNotify(ResourceChangeNotify notify) {
        LogUtil.debug(TAG, "Unregister ResourceNotify");
        if (notify != null) {
            synchronized (mResourceChangeNotifyList) {
                if (mResourceChangeNotifyList.contains(notify)) {
                    mResourceChangeNotifyList.remove(notify);
                }
            }
        }
    }

    private static class ResourceManagerHolder {
        private static final FeaturesResourceManager INSTANCE = new FeaturesResourceManager();
    }

    public static final FeaturesResourceManager getInstance() {
        return ResourceManagerHolder.INSTANCE;
    }

    private boolean isFromHfpCall(int sourceId) {
        if (sourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL
            || sourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU_MULTI
            || sourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_HU
            || sourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_TEL) {
            return true;
        }
        return false;
    }

    /**
     * Bind media service.
     */
    public boolean bindMediaService() {
        LogUtil.info(TAG, "bindService --- bind MediaService");
        if (mContext != null) {
            LogUtil.info(TAG, "mContext is not null");
            Intent intent = new Intent();
            intent.setClassName(MS_PACKAGE_NAME, MS_SERVICE_NAME);
            mContext.bindService(intent, mMsConnection, Context.BIND_AUTO_CREATE);
            return true;
        }
        return false;
    }

    /**
     * Unbind InfotainmentStateService.
     */
    public void deinit() {
        LogUtil.info(TAG, "deinit");

        if (mAudioModeManager != null) {
            // release holded projection interrupt audio
            List<AudioModeManager.AudioSourceStateInfo> stateInfoList
                = mAudioModeManager.getAudioSourceStateInfo();
            if ((stateInfoList != null) && (stateInfoList.size() > 0)) {
                for (AudioModeManager.AudioSourceStateInfo stateInfo : stateInfoList) {
                    if (stateInfo != null && stateInfo.audioSourceState
                        == AudioModeManager.AUDIOSOURCE_STATE_PLAY
                        && stateInfo.audioSourceType
                        == AudioModeManager.AUDIOSOURCE_TYPE_INFORMATION) {
                        LogUtil.info(TAG, "deinit play interrupt audio is "
                            + stateInfo.audioSourceId);
                        if (Arrays.binarySearch(mMirrorInforId, stateInfo.audioSourceId) > 0) {
                            try {
                                LogUtil.debug(TAG, "request interrpt stop audioId: "
                                    + stateInfo.audioSourceId);
                                mAudioModeManager.stopInterrupt(stateInfo.audioSourceId,
                                    mInformationListener);
                            } catch (IllegalStateException ilexception) {
                                LogUtil.debug(TAG, "stopInterrupt exception:" + ilexception);
                            }
                        }
                    }
                }
            }
        }

        mContext.unbindService(mMsConnection);

        if (mAudioModeManager != null) {
            mAudioModeManager.unregisterOnAudioSourceStateListener(
                mMirrorOnAudioSourceStateListener);

            mAudioModeManager.unregisterOnEntertainmentMuteStateChangeListener(
                mEntertainmentMuteStateListener);
        }
    }

    private ServiceConnection mMsConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            mIMediaServiceCallback = IMediaServiceCallback
                        .Stub.asInterface(service);
            LogUtil.info(TAG, "onServiceConnected mIMediaServiceCallback: "
                + mIMediaServiceCallback);
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            LogUtil.info(TAG, "onServiceDisconnected after bind MS");
        }
    };

    private void startRetryThread() {
        Thread retryThread = new Thread(new Runnable() {
            boolean retryFlag = true;
            @Override
            public void run() {
                LogUtil.info(TAG, "startRetryThread is invoke");
                while (retryFlag) {
                    SystemClock.sleep(RETRY_TIME);

                    try {
                        if (ExtSrvManager.getInstance() != null) {
                            if (mAudioModeManager == null) {
                                IBinder binder = ExtSrvManager.getInstance()
                                    .getService(Const.AUDIO_MODE_SERVICE);
                                LogUtil.info(TAG, "get AudioModeManager iBinder : " + binder);
                                if (binder != null) {
                                    AudioModeManager.setBinder(binder);
                                    mAudioModeManager = AudioModeManager.getInstance();
                                }
                            }
                            if (mAudioMicManager == null) {
                                IBinder binderMic = ExtSrvManager.getInstance()
                                    .getService(Const.AUDIO_MIC_SERVICE);
                                LogUtil.info(TAG, "get AudioMicManager iBinder : " + binderMic);
                                if (binderMic != null) {
                                    AudioMicManager.setBinder(binderMic);
                                    mAudioMicManager = AudioMicManager.getInstance();
                                }
                            }
                            if (mAudioSingnalProcessService == null) {
                                IBinder binderSignal = ExtSrvManager.getInstance()
                                    .getService(Const.AUDIO_SIGNAL_PROCESSING_SERVICE);
                                if (binderSignal != null) {
                                    AudioSignalProcessingService.setBinder(binderSignal);
                                    mAudioSingnalProcessService
                                        = AudioSignalProcessingService.getInstance();
                                    LogUtil.info(TAG, "AudioSignalProcessingService getInstance:"
                                        + mAudioSingnalProcessService);
                                }
                            }
                        }
                    } catch (Exception exception) {
                        LogUtil.info(TAG, "startRetryThread  exception: "
                            + exception.toString());
                    }


                    if (mAudioModeManager != null && mAudioMicManager != null
                        && mAudioSingnalProcessService != null) {
                        LogUtil.info(TAG, "get AudioMicManager and AudioModeManager break");
                        requestLastAudio();
                        registerOnAudioSourceStateListener(
                            mMirrorOnAudioSourceStateListener);
                        mAudioModeManager.registerOnEntertainmentMuteStateChangeListener(
                            mEntertainmentMuteStateListener);
                        getCurrentAudioId();
                        // mRetryCount = 0;
                        retryFlag = false;
                        break;
                    }
                    // mRetryCount ++;
                }
            }
        });
        retryThread.start();
    }

    /**
     * play reject tone.
     *
     */
    public void playConfirmationTone() {
        LogUtil.info(TAG, "playConfirmationTone mAudioModeManager" + mAudioModeManager);
        if (mAudioModeManager != null) {
            mAudioModeManager.playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_2);
        }
    }
    /**
     * get last media audio Id.
     *
     */
    private void getCurrentAudioId() {
        List<AudioModeManager.AudioSourceStateInfo> stateInfo
            = mAudioModeManager.getAudioSourceStateInfo();
        if ((stateInfo != null) && (stateInfo.size() > 0)) {
            AudioModeManager.AudioSourceStateInfo mediaId = stateInfo.get(0);
            if (mediaId.audioSourceId >= 0) {
                int result = mediaId.audioSourceId - 4;
                switchNativeSource(result);
            }
        }
    }

    public void setLastAudioNotify(LastAudioNotify lastAudioNotify) {
        mLastAudioNotify = lastAudioNotify;
    }

    /**
     * request last audio, get last audio Id.
     *
     */
    private void requestLastAudio() {
        LogUtil.debug(TAG, "requestLastAudio is invoke");
        if (mAudioModeManager != null) {
            mAudioModeManager.requestLastAudio(new AudioModeManager.Callback<Integer>() {
                @Override
                public void onResponse(Throwable throwable, Integer integer) {
                    if (throwable == null) {
                        if (isMirrorId(integer)) {
                            LogUtil.debug(TAG, "requestLastAudio mirror id" + integer);

                            if (integer == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA) {
                                LogUtil.debug(TAG, "last audio mode is carplay");
                                mIsCpLastAudioMode = true;

                                // CACDF-26644.
                                // Set last audio source value to cp module.
                                initLocalLastAudioSource(ResourceConst.AudioId.PROJECTION_CARPLAY_MEDIA, false);
                            } else {
                                mIsCpLastAudioMode = false;

                                // CACDF-26644.
                                // Set last audio source value to cp module.
                                initLocalLastAudioSource(ResourceConst.AudioId.NATIVE_MEDIA, false);
                            }

                            // setLastAudioFocusState(integer, true);
                            requestAudioFocusById(integer, false);
                        } else {
                            LogUtil.debug(TAG, "last audio is not mirror " + integer);
                        }
                    } else {
                        LogUtil.debug(TAG, "requestLastAudio callback : "
                               + throwable.getMessage());
                    }
                }
            });
        }
    }

    /**
     * request last audio, get last audio Id.
     *
     */
    public void requestCpLastAudio(boolean isForConnect) {
        LogUtil.debug(TAG, "requestCpLastAudio is invoke isForConnect = " + isForConnect);
        mIsForConnect = isForConnect;
        if (mAudioModeManager != null) {
            mAudioModeManager.requestLastAudio(new AudioModeManager.Callback<Integer>() {
                @Override
                public void onResponse(Throwable throwable, Integer integer) {
                    if (throwable == null) {
                        if (isMirrorId(integer)) {
                            LogUtil.debug(TAG, "requestCpLastAudio mirror id" + integer);
                            if (!isForConnect) {
                                if (mLastAudioNotify != null) {
                                    mLastAudioNotify.lastAudioMirrorId(conversionSourceId(integer));
                                }
                            }
                            if (integer == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA) {
                                LogUtil.debug(TAG, "last audio mode is carplay");
                                mIsCpLastAudioMode = true;

                                initLocalLastAudioSource(ResourceConst.AudioId.PROJECTION_CARPLAY_MEDIA, isForConnect);

                                if (isForConnect) {
                                    LogUtil.debug(TAG, "This is first connection, subscribe media hard key");
                                    subscribeKeys(
                                        HardKeyManager.KEYS_LISTEN_TO_MEDIA,
                                        HardKeyManager.PRIORITYS_LISTEN_TO_MEDIA);

                                    try {
                                        new Thread(new Runnable() {
                                            @Override
                                            public void run() {
                                                requestAudioFocusById(
                                                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA, false);
                                            }
                                        }).start();
                                    } catch (Exception ex) {
                                        LogUtil.info(TAG, "requestAudioFocusById Exception");
                                    }
                                }
                            } else {
                                mIsCpLastAudioMode = false;

                                initLocalLastAudioSource(ResourceConst.AudioId.NATIVE_MEDIA, isForConnect);
                            }

                            if (integer == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA) {
                                LogUtil.debug(TAG, "requestCpLastAudio AA last audio");
                                try {
                                    new Thread(new Runnable() {
                                        @Override
                                        public void run() {
                                            requestAudioFocusById(integer, false);
                                        }
                                    }).start();
                                } catch (Exception ex) {
                                    LogUtil.info(TAG, "requestAudioFocusById Exception");
                                }
                            }
                        } else {
                            LogUtil.debug(TAG, "last audio is not mirror " + integer);
                            // CACDF-35419, need clear cp last audio value.
                            initLocalLastAudioSource(ResourceConst.AudioId.NATIVE_MEDIA, isForConnect);
                        }
                        removeMessage(RETRY_GET_LAST_AUIDO);
                    } else {
                        LogUtil.debug(TAG, "requestCpLastAudio callback : "
                               + throwable.getMessage());
                        removeMessage(RETRY_GET_LAST_AUIDO);
                        Message message = new Message();
                        message.what = RETRY_GET_LAST_AUIDO;
                        sendMessageDelayed(message, RETRY_GET_LAST_AUIDO_TIME);
                    }
                }
            });
        }
    }

    private Handler mHander = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            if (msg != null) {
                int what = msg.what;
                LogUtil.info(TAG,"requestLastAudio retry mIsForConnect:"
                    + mIsForConnect
                    + " what:" + what);
                if (what == RETRY_GET_LAST_AUIDO) {
                    requestCpLastAudio(mIsForConnect);
                }
            }
        }
    };

    private void sendMessageDelayed(Message message, long delayTime) {
        if (mHander != null && message != null) {
            mHander.sendMessageDelayed(message, delayTime);
        }
    }

    private void removeMessage(int what) {
        LogUtil.info(TAG,"removeMessage what:" + what);
        if (mHander != null) {
            if (mHander.hasMessages(what)) {
                mHander.removeMessages(what);
            }
        }
    }

    /**
     * Called by linkcontroller to change vehicle power mode.
     *
     * @param powerMode  power mode.
     */
    public void vehiclePowerModeChanged(boolean powerMode) {
        LogUtil.debug(TAG, "vehiclePowerModeChanged mIsSleepOrStandby = " + powerMode);
        if (!powerMode) {
            requestEntertainmentMuteState();

            // CACDF-26126.
            // after ign on, request last audio source, and set it to cp module.
            requestCpLastAudio(false);
        }
    }

    /**
     * request last audio, get last audio Id.
     *
     */
    private void requestEntertainmentMuteState() {
        LogUtil.debug(TAG, "requestEntertainmentMuteState is invoke");
        if (mAudioModeManager != null) {
            mAudioModeManager.requestEntertainmentMuteState(new AudioModeManager.Callback<Integer>() {
                @Override
                public void onResponse(Throwable throwable, Integer integer) {
                    if (throwable == null) {
                        LogUtil.debug(TAG, "mute state is " + integer);
                        mCurrentMuteState = integer;
                    } else {
                        LogUtil.debug(TAG, "requestEntertainmentMuteState callback : "
                               + throwable.getMessage());
                    }
                }
            });
        }
    }

    /**
     * request last audio, get last audio mode.
     *
     */
    public boolean checkCarPlayLastAudioMode() {
        LogUtil.debug(TAG, "checkCarPlayLastAudioMode is "
            + mIsCpLastAudioMode);
        return mIsCpLastAudioMode;
    }

    /**
     * Initialization function.
     *
     * @param context Context object.
     */
    public void init(Context context) {
        this.mContext = context;
        mResourceChangeNotifyList = new Vector<ResourceChangeNotify>();
        mMirrorOnAudioSourceStateListenerList =
            new Vector<MirrorOnAudioSourceStateListener>();
        Arrays.sort(mMediaId);
        Arrays.sort(mMirrorId);
        Arrays.sort(mCarLifeMirrirId);
        Arrays.sort(mHighPriorityId);
        Arrays.sort(mInterruptId);
        registerPhoneStateListener(context);
        startRetryThread();
        startWaitAudioFocusResultThread();
        mIsInterruptRequestTimeout = false;
        mIsMicRequestTimeout = false;
    }

    /**
     * register telephonymanager phone state.
     */
    private void registerPhoneStateListener(Context context) {
        LogUtil.debug(TAG, "registerPhoneStateListener is invoke");
        TelephonyManager telephonyManager = (TelephonyManager)context.getSystemService(
            Context.TELEPHONY_SERVICE);
        mPhoneState = new PhoneState();
        if (telephonyManager != null) {
            telephonyManager.listen(mPhoneState, PhoneStateListener.LISTEN_CALL_STATE);
        }
    }

    /**
     * unregister telephonymanager phone state.
     */
    private void unRegisterPhoneStateListener() {
        LogUtil.debug(TAG, "unregisterPhoneStateListener is invoke");
        TelephonyManager telephonyManager = (TelephonyManager)mContext.getSystemService(
            Context.TELEPHONY_SERVICE);
        if (mPhoneState != null && telephonyManager != null) {
            telephonyManager.listen(mPhoneState, PhoneStateListener.LISTEN_NONE);
            mPhoneState = null;
        }
    }

    /**
     * register OnAudioSourceState Listener.
     *
     */
    public void registerOnAudioSourceStateListener(
        MirrorOnAudioSourceStateListener audioSourceStateListener) {
        LogUtil.debug(TAG, "Register MirrorOnAudioSourceStateListener");
        if (audioSourceStateListener != null) {
            synchronized (mMirrorOnAudioSourceStateListenerList) {
                if (mMirrorOnAudioSourceStateListenerList.contains(audioSourceStateListener)) {
                    return;
                }
                mMirrorOnAudioSourceStateListenerList.add(audioSourceStateListener);
                if (mAudioModeManager != null) {
                    mAudioModeManager.registerOnAudioSourceStateListener(
                        audioSourceStateListener);
                }
            }
        }
    }

    /**
     * unregister OnAudioSourceState Listener.
     *
     */
    public void unregisterOnAudioSourceStateListener(
        MirrorOnAudioSourceStateListener audioSourceStateListener) {
        LogUtil.debug(TAG, "Unregister MirrorOnAudioSourceStateListener");
        if (audioSourceStateListener != null) {
            synchronized (mMirrorOnAudioSourceStateListenerList) {
                if (mMirrorOnAudioSourceStateListenerList.contains(audioSourceStateListener)) {
                    mMirrorOnAudioSourceStateListenerList.remove(audioSourceStateListener);
                }
                if (mAudioModeManager != null) {
                    mAudioModeManager.unregisterOnAudioSourceStateListener(
                        audioSourceStateListener);
                }
            }
        }
    }

    /**
     * Called by projection application to request audio focus.
     *
     * @param requestType  type of audio focus.
     * @return int 0,failed; 1, success.
     */
    public synchronized int requestAudioFocus(
        ResourceConst.AudioFocusRequest requestType) {
        LogUtil.debug(TAG, "requestAudioFocus --- requestType: " + requestType);
        mIsInterruptRequestTimeout = false;

        int result
            = ResourceConst.AudioFocusReqResult.AUDIOFOCUS_REQUEST_FAILED.ordinal();

        if (requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_MEDIA) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA, false);
        } else if (requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_MEDIA_RELEASE) {
            return ResourceConst.AudioFocusReqResult
                .AUDIOFOCUS_REQUEST_GRANTED.ordinal();
        } else if (requestType == ResourceConst.AudioFocusRequest
                .AUDIOFOCUS_NAVI_RELEASE) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT, true);
        } else if (requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_VR_RELEASE) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE, true);
        } else if (requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_MEDIA_GAIN) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA, false);
        } else if (requestType
                    == ResourceConst.AudioFocusRequest.AUDIOFOCUS_NAVI_GAIN) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT, false);
        } else if (requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_VR_GAIN) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE, false);
        } else if (requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_MEDIA_RELEASE) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA, true);
        } else if (requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_DEFAULT) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_DEFAULT, false);
        } else if (requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_TELEPHONY) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY, false);
        } else if (requestType == ResourceConst.AudioFocusRequest
            .AUDIOFOCUS_CARPLAY_TELEPHONY_RELEASE) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY, true);
        } else if (requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_TELEPHONY_NB) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB, false);
        } else if (requestType == ResourceConst.AudioFocusRequest
            .AUDIOFOCUS_CARPLAY_TELEPHONY_NB_RELEASE) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB, true);
        } else if (requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_TELEPHONY_SWB) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB, false);
        } else if (requestType == ResourceConst.AudioFocusRequest
            .AUDIOFOCUS_CARPLAY_TELEPHONY_SWB_RELEASE) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB, true);
        } else if (requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_TELEPHONY_FB) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB, false);
        } else if (requestType == ResourceConst.AudioFocusRequest
            .AUDIOFOCUS_CARPLAY_TELEPHONY_FB_RELEASE) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB, true);
        } else if (requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_FACETIME) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME, false);
        } else if (requestType == ResourceConst.AudioFocusRequest
            .AUDIOFOCUS_CARPLAY_FACETIME_RELEASE) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME, true);
        } else if (requestType == ResourceConst.AudioFocusRequest
            .AUDIOFOCUS_CARPLAY_SPEECHRECOGNITION) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION, false);
        } else if (requestType == ResourceConst.AudioFocusRequest
            .AUDIOFOCUS_CARPLAY_SPEECHRECOGNITION_RELEASE) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION, true);
        } else if (requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_ALERT) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT, false);
        } else if (requestType == ResourceConst.AudioFocusRequest
            .AUDIOFOCUS_CARPLAY_ALERT_RELEASE) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT, true);
        } else if (requestType == ResourceConst.AudioFocusRequest
            .AUDIOFOCUS_CARPLAY_ALTERNATE_DUCK) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK, false);
        } else if (requestType == ResourceConst.AudioFocusRequest
            .AUDIOFOCUS_CARPLAY_ALTERNATE_DUCK_RELEASE) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK, true);
        } else if (requestType == ResourceConst.AudioFocusRequest
            .AUDIOFOCUS_CARPLAY_ALTERNATE_NODUCK) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_NODUCK, false);
        } else if (requestType == ResourceConst.AudioFocusRequest
            .AUDIOFOCUS_CARPLAY_ALTERNATE_NODUCK_RELEASE) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_NODUCK, true);
        } else if (requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARLIFE_MEDIA_GAIN) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARLIFE_MEDIA, false);
        } else if (requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARLIFE_NAVI_GAIN) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_DUCK, false);
        } else if (requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARLIFE_VR_GAIN) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR, false);
        } else if (requestType
                    == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARLIFE_MEDIA_RELEASE) {
            return ResourceConst.AudioFocusReqResult.AUDIOFOCUS_REQUEST_GRANTED.ordinal();
        } else if (requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARLIFE_NAVI_RELEASE) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_DUCK, true);
        } else if (requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARLIFE_VR_RELEASE) {
            result = requestAudioFocusById(
                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR, true);
        }
        LogUtil.debug(TAG, "requestAudioFocus ------ result: " + result);
        return result;
    }

    /**
     * request audio by audio id.
     *
     * @param audioID  request audio focus type.
     * @param isRelease release or request focus.
     * @return int 0,failed; 1, success, 2 delayed.
     */
    private synchronized int requestAudioFocusById(int audioId, boolean isRelease) {
        LogUtil.debug(TAG, "requestInterruptAudioFocusById ------ audioId: " + audioId
            + " isRelease:" + isRelease);
        if (mAudioModeManager != null) {
            if (audioId == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA
                || audioId == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARLIFE_MEDIA) {
                LogUtil.debug(TAG, "requestInterruptAudioFocusById media------ audioId: "
                    + audioId);
                if(isRelease) {
                    LogUtil.info(TAG, "ready to switchSource");
                    if (mIMediaServiceCallback != null) {
                        try {
                            if (mIMediaServiceCallback.getMediaDiagInterface() != null) {
                                mIMediaServiceCallback.getMediaDiagInterface()
                                    .switchSource(mNativeMediaId);
                            }
                            LogUtil.info(TAG,
                                "release media audio focus by switchSource mNativeMediaId : "
                                + mNativeMediaId);
                        } catch (Exception ex) {
                            LogUtil.info(TAG, "switchSource fail");
                        }
                    }
                    return ResourceConst.AudioFocusReqResult
                        .AUDIOFOCUS_REQUEST_GRANTED.ordinal();
                }
                if (getLastAudioFocusState(audioId)) {
                    LogUtil.debug(TAG, "requestInterruptAudioFocusById has media focus return");
                    if (mIsAudioSourceChange) {
                        setAudioSourceStateChange(false);
                    }
                    return ResourceConst.AudioFocusReqResult
                        .AUDIOFOCUS_REQUEST_GRANTED.ordinal();
                }
                mAudioFocusRequestSet.add(audioId);
                mAudioModeManager.requestSourceChangeStart(audioId, mEntertainmentListener);
                return audioFocusRequestResult(true);
            } else if ((audioId == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA)) {
                if (isRelease) {
                    LogUtil.info(TAG, "ready to switchSource");
                    if (mIMediaServiceCallback != null) {
                        try {
                            if (mNativeMediaId == NATIVE_MEDIA_ALEXA_MUSIC) {
                                ResourceManager.getInstance().changeAudioSource();
                            } else {
                                if (mIMediaServiceCallback.getMediaDiagInterface() != null) {
                                    mIMediaServiceCallback.getMediaDiagInterface()
                                            .switchSource(mNativeMediaId);
                                }
                            }
                            LogUtil.info(TAG,
                                "release media audio focus by switchSource mNativeMediaId : "
                                + mNativeMediaId);
                        } catch (Exception ex) {
                            LogUtil.info(TAG, "switchSource fail");
                        }
                    }
                    return ResourceConst.AudioFocusReqResult
                        .AUDIOFOCUS_REQUEST_GRANTED.ordinal();
                }

                if (getLastAudioFocusState(audioId)) {
                    LogUtil.debug(TAG, "requestAudioFocusById has media focus return");
                    return ResourceConst.AudioFocusReqResult
                        .AUDIOFOCUS_REQUEST_GRANTED.ordinal();
                }

                mAudioFocusRequestSet.add(audioId);
                mAudioModeManager.requestSourceChangeStart(audioId, mEntertainmentListener);

                mWaitAudioFocusResultHandler.sendEmptyMessage(WAIT_CP_MEDIA_AUDIO_FOCUS_RESULT);

                return ResourceConst.AudioFocusReqResult
                    .AUDIOFOCUS_REQUEST_DELAYED.ordinal();
            }  else if ((audioId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT)
                || (audioId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK)) {

                if (isRelease) {
                    try {
                        LogUtil.debug(TAG, "request interrpt stop audioId: "
                            + audioId);
                        mAudioModeManager.stopInterrupt(audioId, mInformationListener);
                    } catch (IllegalStateException ilexception) {
                        LogUtil.debug(TAG, "stopInterrupt exception:" + ilexception);
                    }
                    if (audioId != AudioSourceIdConstants
                        .AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT
                        && audioId != AudioSourceIdConstants
                        .AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK) {
                        unsubscribeKeys(HardKeyManager.KEYS_LISTEN_TO_VR_OR_CALL);
                    }
                    LogUtil.debug(TAG, "requestAudioFocusById release return true");
                    return ResourceConst.AudioFocusReqResult
                        .AUDIOFOCUS_REQUEST_GRANTED.ordinal();
                } else {
                    mAudioFocusRequestSet.add(audioId);
                    mAudioModeManager.startInterrupt(audioId, mInformationListener);

                    mWaitAudioFocusResultHandler.sendEmptyMessage(WAIT_CP_INFO_AUDIO_FOCUS_RESULT);
                    return ResourceConst.AudioFocusReqResult
                        .AUDIOFOCUS_REQUEST_DELAYED.ordinal();
                }
            } else {
                if (isRelease) {
                    try {
                        LogUtil.debug(TAG, "request interrpt stop audioId: "
                            + audioId);
                        mAudioModeManager.stopInterrupt(audioId, mInformationListener);
                    } catch (IllegalStateException ilexception) {
                        LogUtil.debug(TAG, "stopInterrupt exception:" + ilexception);
                    }
                    if (audioId != AudioSourceIdConstants
                        .AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT
                        && audioId != AudioSourceIdConstants
                        .AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK) {
                        unsubscribeKeys(HardKeyManager.KEYS_LISTEN_TO_VR_OR_CALL);
                    }
                    LogUtil.debug(TAG, "requestAudioFocusById release return true");
                    return ResourceConst.AudioFocusReqResult
                        .AUDIOFOCUS_REQUEST_GRANTED.ordinal();
                } else {
                    LogUtil.debug(TAG, "request interrpt start audioId: "
                        + audioId);
                    mAudioFocusRequestSet.add(audioId);
                    mAudioModeManager.startInterrupt(audioId, mInformationListener);
                    return audioFocusRequestResult(false);
                }
            }
        } else {
            return ResourceConst.AudioFocusReqResult
                .AUDIOFOCUS_REQUEST_GRANTED.ordinal();
        }
    }

    /**
     * audio focus request result.
     *
     * @param isMedia media or interrupt result.
     * @return int 0,failed; 1, success, 2 delayed.
     */
    private int audioFocusRequestResult(boolean isMedia) {
        LogUtil.debug(TAG, "audioFocusRequestResult isMedia :" + isMedia);
        if (isMedia) {
            try {
                LogUtil.debug(TAG, "audioRequestResult media start wait");
                mMediaRequestSemaphore = new Semaphore(0);
                if (mMediaRequestSemaphore.tryAcquire(
                    REQUEST_WAIT_TIME_MS, TimeUnit.MILLISECONDS)) {
                    LogUtil.debug(TAG, "audioRequestResult media return mMediaRequestResult:"
                        + mMediaRequestResult);
                    return mMediaRequestResult;
                } else {
                    LogUtil.debug(TAG, "audioRequestResult media tryAcquire timeout");
                    return ResourceConst.AudioFocusReqResult
                        .AUDIOFOCUS_REQUEST_FAILED.ordinal();
                }
            } catch (InterruptedException exception) {
                LogUtil.error(TAG, "req media exception:" + exception.toString());
                Thread.currentThread().interrupt();
                return ResourceConst.AudioFocusReqResult
                    .AUDIOFOCUS_REQUEST_FAILED.ordinal();
            }
        } else {
            try {
                LogUtil.debug(TAG, "audioRequestResult interrupt start wait");
                if (mInterruptRequestSemaphore.tryAcquire(
                    REQUEST_WAIT_TIME_MS, TimeUnit.MILLISECONDS)) {
                    LogUtil.debug(TAG, "audioRequestResult return mInterruptRequestResult:"
                        + mInterruptRequestResult);
                    return mInterruptRequestResult;
                } else {
                    LogUtil.debug(TAG, "audioRequestResult interrupt tryAcquire timeout");
                    mIsInterruptRequestTimeout = true;
                    return ResourceConst.AudioFocusReqResult
                        .AUDIOFOCUS_REQUEST_FAILED.ordinal();
                }
            } catch (InterruptedException exception) {
                LogUtil.error(TAG, "req interrupt exception:" + exception.toString());
                Thread.currentThread().interrupt();
                return ResourceConst.AudioFocusReqResult
                    .AUDIOFOCUS_REQUEST_FAILED.ordinal();
            }
        }
    }

    /**
     * Called by CarPlay to notify system current CarPlay state.
     *
     * @param appType  phone, siri, navigation.
     * @param appState  active, none.
     * @param appValue  speech, recognizing, none.
     * @return int 0,failed; 1, success.
     */
    public int appChangedNotify(int appType, int appState, int appValue) {
        return 0;
    }

    /**
     * Called by projection application to request MIC focus.
     *
     * @param micId  current MIC.
     * @return int 0,failed; 1, success.
     */
    public int requestMicFocus(ResourceConst.MicFocusRequest micId) {
        LogUtil.debug(TAG, "requestMicFocus1 --- micId: " + micId);
        mIsMicRequestTimeout = false;

        int result
            = ResourceConst.AudioFocusReqResult.AUDIOFOCUS_REQUEST_FAILED.ordinal();
        switch (micId) {
            case MICFOCUS_REQUEST_ANDROIDAUTO_VR:
                result = requestMicFocusById(AudioSourceIdConstants
                    .AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE, false);
                break;
            case MICFOCUS_REQUEST_CARPLAY_SPEECHRECOGNITION:
                result = requestMicFocusById(AudioSourceIdConstants
                    .AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION, false);
                break;
            case MICFOCUS_REQUEST_CARPLAY_TELEPHONY_NB:
                result = requestMicFocusById(AudioSourceIdConstants
                    .AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB, false);
                break;
            case MICFOCUS_REQUEST_CARPLAY_TELEPHONY:
                result = requestMicFocusById(AudioSourceIdConstants
                    .AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY, false);
                break;
            case MICFOCUS_REQUEST_CARPLAY_FACETIME:
                result = requestMicFocusById(AudioSourceIdConstants
                    .AUDIOSOURCE_ID_INF_CARPLAY_FACETIME, false);
                break;
            case MICFOCUS_REQUEST_CARPLAY_TELEPHONY_SWB:
                result = requestMicFocusById(AudioSourceIdConstants
                    .AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB, false);
                break;
            case MICFOCUS_REQUEST_CARPLAY_TELEPHONY_FB:
                result = requestMicFocusById(AudioSourceIdConstants
                    .AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB, false);
                break;
            case MICFOCUS_RELEASE_ANDROIDAUTO_VR:
                result = requestMicFocusById(AudioSourceIdConstants
                    .AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE, true);
                break;
            case MICFOCUS_RELEASE_CARPLAY_SPEECHRECOGNITION:
                result = requestMicFocusById(AudioSourceIdConstants
                    .AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION, true);
                break;
            case MICFOCUS_RELEASE_CARPLAY_TELEPHONY_NB:
                result = requestMicFocusById(AudioSourceIdConstants
                    .AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB, true);
                break;
            case MICFOCUS_RELEASE_CARPLAY_TELEPHONY:
                result = requestMicFocusById(AudioSourceIdConstants
                    .AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY, true);
                break;
            case MICFOCUS_RELEASE_CARPLAY_FACETIME:
                result = requestMicFocusById(AudioSourceIdConstants
                    .AUDIOSOURCE_ID_INF_CARPLAY_FACETIME, true);
                break;
            case MICFOCUS_RELEASE_CARPLAY_TELEPHONY_SWB:
                result = requestMicFocusById(AudioSourceIdConstants
                    .AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB, true);
                break;
            case MICFOCUS_RELEASE_CARPLAY_TELEPHONY_FB:
                result = requestMicFocusById(AudioSourceIdConstants
                    .AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB, true);
                break;
            case MICFOCUS_REQUEST_CARLIFE_VR:
                result = requestMicFocusById(AudioSourceIdConstants
                    .AUDIOSOURCE_ID_INF_CARLIFE_VR, false);
                break;
            case MICFOCUS_RELEASE_CARLIFE_VR:
                result = requestMicFocusById(AudioSourceIdConstants
                    .AUDIOSOURCE_ID_INF_CARLIFE_VR, true);
                break;
            default:
                break;
        }
        LogUtil.debug(TAG, "requestMicFocus --- result: " + result);

        return result;
    }

    /**
     * Called by projection application to request MIC focus.
     *
     * @param micId  current MIC.
     * @return int 0,failed; 1, success.
     */
    public int requestMicFocus(ResourceConst.MicFocusRequest micId , int phoneType) {
        LogUtil.debug(TAG, "requestMicFocus --- micId: " + micId + " , phoneType : " + phoneType);
        int result
            = ResourceConst.AudioFocusReqResult.AUDIOFOCUS_REQUEST_FAILED.ordinal();
        mCarPlayPhoneType = phoneType;
        return requestMicFocus(micId);
    }

    /**
     * Called by projection application to request MIC focus asynchronous by id.
     *
     * @param micId  current MIC.
     * @param isRelease release or request focus.
     * @return int 0,failed; 1, success.
     */
    private int requestMicFocusAsyncById(int micId, boolean isRelease) {
        LogUtil.debug(TAG, "requestMicFocusAsyncById --- micId: " + micId
            + " isRelease:" + isRelease);
        int result
            = ResourceConst.AudioFocusReqResult.AUDIOFOCUS_REQUEST_FAILED.ordinal();
        if (mAudioMicManager != null) {
            try {
                if (isRelease) {
                    mAudioMicManager.releaseMic(micId, mMicEventListener);
                    result = ResourceConst.MicFocusReqResult
                        .MICFOCUS_REQUEST_GRANTED.ordinal();
                    handleMicEvent(result, null);
                    mCurMicId = -1;
                } else {
                    mIsSelfReqestMic = true;
                    mCurMicId = micId;
                    mAudioMicManager.requestMic(micId, mMicEventListener);
                    result = ResourceConst.MicFocusReqResult
                        .MICFOCUS_REQUEST_GRANTED.ordinal();
                }
            } catch (IllegalStateException ilexception) {
                LogUtil.debug(TAG, "requestMicFocus --- ilexception " + ilexception);
            }
        } else {
            LogUtil.debug(TAG, "requestMicFocus --- mAudioMicManager is null ");
            result = ResourceConst.MicFocusReqResult
                .MICFOCUS_REQUEST_FAILED.ordinal();
        }
        return result;
    }

    /**
     * Called by projection application to request MIC focus by id.
     *
     * @param micId  current MIC.
     * @param isRelease release or request focus.
     * @return int 0,failed; 1, success.
     */
    private int requestMicFocusById(int micId, boolean isRelease) {
        LogUtil.debug(TAG, "requestMicFocusById --- micId: " + micId
            + " isRelease:" + isRelease);
        int result
            = ResourceConst.AudioFocusReqResult.AUDIOFOCUS_REQUEST_FAILED.ordinal();
        if (mAudioMicManager != null) {
            try {
                if (isRelease) {
                    mAudioMicManager.releaseMic(micId, mMicEventListener);
                    result = ResourceConst.MicFocusReqResult
                        .MICFOCUS_REQUEST_GRANTED.ordinal();
                    if (!mIsMicRequestTimeout) {
                        if ((micId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY)
                            || (micId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME)) {
                            mIsSelfReqestMic = false;
                        }
                        handleMicEvent(result, null);
                    } else {
                        LogUtil.debug(TAG, "requestMicFocusById skip handleMicEvent");
                    }
                    mCurMicId = -1;
                } else {
                    mIsSelfReqestMic = true;
                    mCurMicId = micId;
                    mAudioMicManager.requestMic(micId, mMicEventListener);

                    // for cp phone, need response to cp module after mic focus require started.
                    if ((micId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB)
                        || (micId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY)
                        || (micId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME)
                        || (micId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB)
                        || (micId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB)) {
                        return ResourceConst.MicFocusReqResult
                            .MICFOCUS_REQUEST_GRANTED.ordinal();
                    }

                    try {
                        if (mMicSemaphore.tryAcquire(
                            REQUEST_WAIT_TIME_MS, TimeUnit.MILLISECONDS)) {
                            result = mRequestMicResult;
                        } else {
                            mIsSelfReqestMic = false;
                            LogUtil.debug(TAG, "requestMicFocus --- tryAcquire timeout ");
                            mIsMicRequestTimeout = true;
                            result = ResourceConst.MicFocusReqResult
                                .MICFOCUS_REQUEST_FAILED.ordinal();
                        }
                    } catch (InterruptedException exception) {
                        LogUtil.error(TAG, "req mic exception:" + exception.toString());
                        Thread.currentThread().interrupt();
                    }
                }
            } catch (IllegalStateException ilexception) {
                LogUtil.debug(TAG, "requestMicFocus --- ilexception " + ilexception);
            }
        } else {
            LogUtil.debug(TAG, "requestMicFocus --- mAudioMicManager is null ");
            result = ResourceConst.MicFocusReqResult
                .MICFOCUS_REQUEST_FAILED.ordinal();
        }
        return result;
    }

    /**
     * check whether the id is mirror id.
     *
     * @param sourceId  sourceId.
     * @return boolean  true yes, false no.
     */
    private boolean isMirrorId(int sourceId) {
        LogUtil.info(TAG, "isMirrorId sourceId:" + sourceId);
        int result = Arrays.binarySearch(mMirrorId, sourceId);
        LogUtil.info(TAG, "isMirrorId result:" + result);
        if (result >= 0) {
            return true;
        } else {
            return false;
        }
    }

    private void switchNativeSource(int mediaId) {
        LogUtil.info(TAG, "switchnativeSource  mediaId : " + mediaId);
        if (mediaId == ResourceConst.NONE) {
            mNativeMediaId = NATIVE_MEDIA_NONE;
        } else if ((mediaId == ResourceConst.USB1) || (mediaId == ResourceConst.IPOD)
                || (mediaId == ResourceConst.MTP)) {
            mNativeMediaId = NATIVE_MEDIA_USB1;
        } else if ((mediaId == ResourceConst.USB2) || (mediaId == ResourceConst.IPOD2)
                || (mediaId == ResourceConst.MTP2)) {
            mNativeMediaId = NATIVE_MEDIA_USB2;
        } else if (mediaId == ResourceConst.BTA) {
            mNativeMediaId = NATIVE_MEDIA_BTA;
        } else if (mediaId == ResourceConst.AUX) {
            mNativeMediaId = NATIVE_MEDIA_AUX;
        } else if (mediaId == ResourceConst.RADIO_AM) {
            mNativeMediaId = NATIVE_MEDIA_AM;
        } else if (mediaId == ResourceConst.RADIO_FM) {
            mNativeMediaId = NATIVE_MEDIA_FM;
        } else if (mediaId == ResourceConst.SXM) {
            mNativeMediaId = NATIVE_MEDIA_SIRIUS_XM;
        } else if (mediaId == ResourceConst.ALEXA_MUSIC) {
            mNativeMediaId = NATIVE_MEDIA_ALEXA_MUSIC;
        } else {
            // do nothing
        }
    }

    /**
     * check whether the id is CarLife mirror id.
     *
     * @param sourceId  sourceId.
     * @return boolean  true yes, false no.
     */
    private boolean isCarLifeMirrorId(int sourceId) {
        LogUtil.info(TAG, "isCarLifeMirrorId sourceId:" + sourceId);
        int result = Arrays.binarySearch(mCarLifeMirrirId, sourceId);
        LogUtil.info(TAG, "isCarLifeMirrorId result:" + result);
        if (result >= 0) {
            return true;
        } else {
            return false;
        }
    }

    private void actionWaitReleaseInterruptFocus(int sourceId) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                LogUtil.info(TAG, "actionWaitReleaseInterruptFocus sourceId: " + sourceId);
                if (sourceId != AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME
                    && sourceId != AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY
                    && sourceId != AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT
                    && sourceId != AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB
                    && sourceId != AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB
                    && sourceId != AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB) {
                    requestAudioFocusById(sourceId, true);
                } else {
                    LogUtil.info(TAG, "actionWaitReleaseInterruptFocus not release CP TEL and FT");
                }
            }
        }).start();
    }

    private ResourceConst.AudioId changeHighPrioritySourceId(int sourceId) {
        ResourceConst.AudioId audioId = ResourceConst.AudioId.NO_APP;
        switch (sourceId) {
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_ENT_TRANSIENT:
                audioId = ResourceConst.AudioId.PROJECTION_3RD_ENT_TRANSIENT;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_GAIN:
                audioId = ResourceConst.AudioId.PROJECTION_3RD_NAVI_GAIN;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_NAVI_TRANSIENT:
                audioId = ResourceConst.AudioId.PROJECTION_3RD_NAVI_TRANSIENT;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_GAIN:
                audioId = ResourceConst.AudioId.PROJECTION_3RD_TEL_GAIN;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_TRANSIENT:
                audioId = ResourceConst.AudioId.PROJECTION_3RD_TEL_TRANSIENT;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_3RD_TEL_MAYDUCK:
                audioId = ResourceConst.AudioId.PROJECTION_3RD_TEL_MAYDUCK;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR:
                audioId = ResourceConst.AudioId.PROJECTION_ALEXA_VR;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_INCOMING_RINGTONE:
                audioId = ResourceConst.AudioId.PROJECTION_ALEXA_INCOMING_RINGTONE;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_CALL:
                audioId = ResourceConst.AudioId.PROJECTION_ALEXA_CALL;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_OUTGOING_TONE:
                audioId = ResourceConst.AudioId.PROJECTION_ALEXA_OUTGOING_TONE;
                break;
            default:
                break;
        }
        LogUtil.info(TAG, "ResourceConst.AudioId.NATIVE_HIGHPRIORITY audioId=" + audioId);
        return audioId;
    }
    /**
     * conversion SourceId  to mirror id.
     *
     * @param sourceId  sourceId.
     * @return ResourceConst.AudioId  ResourceConst.AudioId.
     */
    private ResourceConst.AudioId conversionSourceId(int sourceId) {
        // LogUtil.info(TAG, "conversionSourceId sourceId:" + sourceId);
        ResourceConst.AudioId audioId = ResourceConst.AudioId.NO_APP;
        int result = 0;
        result = Arrays.binarySearch(mMediaId, sourceId);
        // LogUtil.info(TAG, "conversionSourceId native media result:" + result);
        if (result >= 0) {
            audioId = ResourceConst.AudioId.NATIVE_MEDIA;
            switchNativeSource(result);
            return audioId;
        }
        result = Arrays.binarySearch(mHighPriorityId, sourceId);
        // LogUtil.info(TAG, "conversionSourceId native high result:" + result);
        if (result >= 0) {
            audioId = ResourceConst.AudioId.NATIVE_HIGHPRIORITY;
            return audioId;
        }
        result = Arrays.binarySearch(mInterruptId, sourceId);
        // LogUtil.info(TAG, "conversionSourceId native interrupt result:" + result);
        if (result >= 0) {
            audioId = ResourceConst.AudioId.NATIVE_INTERRUPT;
            return audioId;
        }
        switch (sourceId) {
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA:
                audioId = ResourceConst.AudioId.PROJECTION_AAP_MEDIA;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT:
                audioId = ResourceConst.AudioId.PROJECTION_AAP_NAVI;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE:
                audioId = ResourceConst.AudioId.PROJECTION_AAP_VR;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA:
                audioId = ResourceConst.AudioId.PROJECTION_CARPLAY_MEDIA;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_DEFAULT:
                audioId = ResourceConst.AudioId.PROJECTION_CARPLAY_DEFAULT;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY:
                audioId = ResourceConst.AudioId.PROJECTION_CARPLAY_TELEPHONY;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB:
                audioId = ResourceConst.AudioId.PROJECTION_CARPLAY_TELEPHONY_NB;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME:
                audioId = ResourceConst.AudioId.PROJECTION_CARPLAY_FACETIME;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB:
                audioId = ResourceConst.AudioId.PROJECTION_CARPLAY_TELEPHONY_SWB;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB:
                audioId = ResourceConst.AudioId.PROJECTION_CARPLAY_TELEPHONY_FB;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION:
                audioId = ResourceConst.AudioId.PROJECTION_CARPLAY_SPEECHRECOGNITION;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT:
                audioId = ResourceConst.AudioId.PROJECTION_CARPLAY_ALERT;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_NODUCK:
                audioId = ResourceConst.AudioId.PROJECTION_CARPLAY_ALTERNATE_NODUCK;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK:
                audioId = ResourceConst.AudioId.PROJECTION_CARPLAY_ALTERNATE_DUCK;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARLIFE_MEDIA:
                audioId = ResourceConst.AudioId.PROJECTION_CARLIFE_MEDIA;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR:
                audioId = ResourceConst.AudioId.PROJECTION_CARLIFE_VR;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_DUCK:
                audioId = ResourceConst.AudioId.PROJECTION_CARLIFE_NAVI;
                break;
            default:
                audioId = ResourceConst.AudioId.NO_APP;
                break;
        }

        // LogUtil.info(TAG, "conversionSourceId audioId:" + audioId);
        return audioId;
    }

    /**
     * MirrorOnAudioSourceStateListener.
     */
    class MirrorOnAudioSourceStateListener implements
        AudioModeManager.OnAudioSourceStateListener {
        @Override
        public void onAudioSourceStateChanged(
            List<AudioModeManager.AudioSourceStateInfo> stateInfoList) {
            AudioModeManager.AudioSourceStateInfo stateInfo = null;
            if (stateInfoList != null && !stateInfoList.isEmpty()) {
                for (AudioModeManager.AudioSourceStateInfo playingStateInfo : stateInfoList) {
                    if (playingStateInfo != null) {
                        LogUtil.info(TAG, "onAudioSourceStateChanged source Id:"
                            + playingStateInfo.audioSourceId
                            + " state:" + playingStateInfo.audioSourceState
                            + " type:" + playingStateInfo.audioSourceType
                            + " reason:" + playingStateInfo.reason
                            + " priorityType:" + playingStateInfo.priorityType
                            + " isTA:" + playingStateInfo.isTA);
                        //CACAQ-10712
                        //when audio source changed to other audio meaning TA audio stopped,
                        //if the last audio is TA, DMM should cancel popup
                        //and change the audio source state
                        LogUtil.debug(TAG, "TA mIsTaAudioStarted:" + mIsTaAudioStarted);
                        if (mIsTaAudioStarted) {
                            audioSourceStateChanged(ResourceConst.AudioId.NATIVE_INFO_AUDIO,
                                AudioModeManager.AUDIOSOURCE_STATE_PAUSE, true);
                            mIsTaAudioStarted = false;
                        }
                        LogUtil.debug(TAG, "mHighPriorityAudioResourceId:" + mHighPriorityAudioResourceId);
                        if (mHighPriorityAudioResourceId != -1
                                && playingStateInfo.audioSourceId != mHighPriorityAudioResourceId) {
                            // audiosource changed.
                            // reset mHighPriorityAudioResourceId to -1
                            LogUtil.debug(TAG, "NativeTempMedia stopped:mHighPriorityAudioResourceId = :"
                                    + mHighPriorityAudioResourceId);
                            audioSourceStateChanged(changeHighPrioritySourceId(mHighPriorityAudioResourceId),
                                    AudioModeManager.AUDIOSOURCE_STATE_PAUSE, false);
                            mHighPriorityAudioResourceId = -1;

                        }
                        if (playingStateInfo.audioSourceState == AudioModeManager.AUDIOSOURCE_STATE_PLAY
                            && playingStateInfo.audioSourceType == AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT) {
                            stateInfo = playingStateInfo;
                            if (stateInfo != null) {
                                LogUtil.info(TAG, "onAudioSourceStateChanged ENTERTAINMENT:"
                                    + " mIsMediaPauseByInterrupt:" + mIsMediaPauseByInterrupt
                                    + " mIsTaAudioStarted:" + mIsTaAudioStarted);
                                if (mCurAppStateChangeId == stateInfo.audioSourceId) {
                                    LogUtil.info(TAG, "onAudioSourceStateChanged same source id return :"
                                        + mCurAppStateChangeId);
                                    continue;
                                }
                                if (mCurAppStateChangeId
                                            == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA
                                            && mIsMediaPauseByInterrupt) {
                                    LogUtil.debug(TAG, "AAP audio focus loss in native interrupt:"
                                        + stateInfo.audioSourceId);
                                    mIsMediaPauseByInterrupt = false;
                                    setLastAudioFocusState(
                                            AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA,
                                            false);
                                    ResourceConst.AudioId causeAudioId =
                                            conversionSourceId(stateInfo.audioSourceId);
                                    audioFocusChangedTo(ResourceConst.AudioId.PROJECTION_AAP_MEDIA,
                                        causeAudioId, ResourceConst.AudioFocusNotify.AUDIOFOCUS_LOSS,
                                        isFromHfpCall(stateInfo.audioSourceId));
                                }

                                if (mCurAppStateChangeId == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA) {
                                    appStateChanged(ResourceConst.AppType.NATIVE_BTA,
                                        ResourceConst.AppState.APP_OFF);
                                } else {
                                    if (stateInfo.audioSourceId
                                        == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA) {
                                        appStateChanged(ResourceConst.AppType.NATIVE_BTA,
                                            ResourceConst.AppState.APP_ON);
                                    }
                                }

                                if (stateInfo.audioSourceId
                                    == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD_2) {
                                    appStateChanged(ResourceConst.AppType.NATIVE_IPOD,
                                        ResourceConst.AppState.APP_ON);
                                }

                                mCurAppStateChangeId = stateInfo.audioSourceId;

                                if (stateInfo != null) {
                                    ResourceConst.AudioId audioId = conversionSourceId(mCurAppStateChangeId);
                                    audioSourceStateChanged(audioId, stateInfo.audioSourceState, stateInfo.isTA);
                                }
                            }
                        }
                        if (playingStateInfo.isTA) {
                            LogUtil.debug(TAG, "Receice TA native interrupt");
                            audioSourceStateChanged(ResourceConst.AudioId.NATIVE_INFO_AUDIO,
                                playingStateInfo.audioSourceState, true);
                            mIsTaAudioStarted = true;
                        }

                        ResourceConst.AudioId audioId = changeHighPrioritySourceId(playingStateInfo.audioSourceId);
                        if (audioId != ResourceConst.AudioId.NO_APP) {
                            LogUtil.info(TAG, "change to NATIVE_HIGHPRIORITY audioid=" + audioId);
                            if (playingStateInfo.audioSourceState == AudioModeManager.AUDIOSOURCE_STATE_PLAY) {
                                mHighPriorityAudioResourceId = playingStateInfo.audioSourceId;
                                audioSourceStateChanged(audioId,
                                        AudioModeManager.AUDIOSOURCE_STATE_PLAY, false);
                            } else {
                                LogUtil.info(TAG, "change to NATIVE_HIGHPRIORITY pause");
                            }
                        } else {
                            LogUtil.info(TAG, "not NATIVE_HIGHPRIORITY");
                        }

                        if (playingStateInfo.audioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR) {
                            LogUtil.debug(TAG, "Receice ALEXA VR playState:" + playingStateInfo.audioSourceState);
                            if (playingStateInfo.audioSourceState == AudioModeManager.AUDIOSOURCE_STATE_PLAY) {
                                audioSourceStateChanged(ResourceConst.AudioId.NATIVE_ALEXA_VR,
                                        AudioModeManager.AUDIOSOURCE_STATE_PLAY, false);
                            } else {
                                audioSourceStateChanged(ResourceConst.AudioId.NATIVE_ALEXA_VR,
                                        AudioModeManager.AUDIOSOURCE_STATE_PAUSE, false);
                            }
                        }
                        if (playingStateInfo.audioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_VR) {
                            LogUtil.debug(TAG, "Receice TOMTOM VR playState:" + playingStateInfo.audioSourceState);
                            if (playingStateInfo.audioSourceState == AudioModeManager.AUDIOSOURCE_STATE_PLAY) {
                                audioSourceStateChanged(ResourceConst.AudioId.NATIVE_TOMTOM_VR,
                                    AudioModeManager.AUDIOSOURCE_STATE_PLAY, false);
                            } else {
                                audioSourceStateChanged(ResourceConst.AudioId.NATIVE_TOMTOM_VR,
                                    AudioModeManager.AUDIOSOURCE_STATE_PAUSE, false);
                            }
                        }
                        if (playingStateInfo.audioSourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_TOMTOM_NAVI) {
                            LogUtil.debug(TAG, "Receice TOMTOM Navi playState:" + playingStateInfo.audioSourceState);
                            if (playingStateInfo.audioSourceState == AudioModeManager.AUDIOSOURCE_STATE_PLAY) {
                                audioSourceStateChanged(ResourceConst.AudioId.NATIVE_TOMTOM_NAVI,
                                    AudioModeManager.AUDIOSOURCE_STATE_PLAY, false);
                            } else {
                                audioSourceStateChanged(ResourceConst.AudioId.NATIVE_TOMTOM_NAVI,
                                    AudioModeManager.AUDIOSOURCE_STATE_PAUSE, false);
                            }
                        }
                    }
                }
            } else {
                LogUtil.info(TAG, "onAudioSourceStateChanged stateInfoList is null or empty");
            }
        }
    }

    private boolean isProjectionSourceType(int sourceId) {
        if ((sourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY)
            || (sourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME)
            || (sourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB)
            || (sourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB)
            || (sourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB)
            || (sourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION)
            || (sourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT)
            || (sourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK)) {
            return true;
        }
        return false;
    }
    private void onStopStateChange(int sourceId,
        ResourceConst.AudioId selfAudioId, ResourceConst.AudioId causeAudioId,
        AudioModeManager.ReasonInfo reasonInfo, boolean isHfpCall) {
        LogUtil.info(TAG, "onStopStateChange sourceId:" + sourceId
            + "causeAudioId:" + causeAudioId + " selfAudioId:" + selfAudioId);
        LogUtil.info(TAG, "onStopStateChange isHfpCall:" + isHfpCall);
        setLastAudioFocusState(sourceId, false);
        unsubscribeKeys(HardKeyManager.KEYS_LISTEN_TO_MEDIA);
        if (isMirrorId(sourceId)) {
            LogUtil.info(TAG, "onStopStateChange ACTION_STOP reason:"
                + reasonInfo.reason);
            MediaNotificationController.getInstance().hideMediaNotification();
            if (mIsMediaPauseByMirrorId) {
                LogUtil.debug(TAG, "reset media paused by VR flag");
                mIsMediaPauseByMirrorId = false;
            }
            if (mIsMediaPauseByInterrupt) {
                LogUtil.debug(TAG, "reset media paused by native interrupt flag");
                mIsMediaPauseByInterrupt = false;
            }
            LogUtil.debug(TAG, "ACTION_STOP --- AUDIOFOCUS_LOSS start");
            setAudioSourceStateChange(true);
            audioFocusChangedTo(selfAudioId, causeAudioId,
                ResourceConst.AudioFocusNotify.AUDIOFOCUS_LOSS, isHfpCall);
            LogUtil.debug(TAG, "ACTION_STOP --- AUDIOFOCUS_LOSS end");
        }
        new Thread() {
            public void run() {
                LogUtil.info(TAG, "onStopStateChange start call checkCurrentConnectState");
                checkCurrentConnectState(sourceId, false);
            }
        }.start();
        LogUtil.info(TAG, "onStopStateChange end");
    }

    private void onPauseStateChange(int sourceId,
        ResourceConst.AudioId selfAudioId, ResourceConst.AudioId causeAudioId,
        AudioModeManager.ReasonInfo reasonInfo, boolean isHfpCall) {
        LogUtil.info(TAG, "onPauseStateChange sourceId:" + sourceId
            + "causeAudioId:" + causeAudioId + " selfAudioId:" + selfAudioId);
        LogUtil.info(TAG, "onPauseStateChange isHfpCall:" + isHfpCall);
        // CACDF-71289 DMM should not request AudioFocus during PAUSE state
        // setLastAudioFocusState(sourceId, false);
        unsubscribeKeys(HardKeyManager.KEYS_LISTEN_TO_MEDIA);
        if (isMirrorId(sourceId)) {
            LogUtil.info(TAG, "onPauseStateChange ACTION_PAUSE reason:"
                + reasonInfo.reason);
            if (reasonInfo.activeInformations != null
                && reasonInfo.activeInformations.length > 0) {
                if (isSeizedByProjectionAudio(reasonInfo.activeInformations[0])
                    && reasonInfo.reason != AudioModeManager.REASON_SOURCE_CHANGE
                    && !isCarLifeMirrorId(reasonInfo.activeInformations[0])) {
                    LogUtil.info(TAG, "Audio focus is seized by projection audio.");
                    mIsMediaPauseByMirrorId = true;
                    return;
                }
                LogUtil.info(TAG, "Media pause by native interrupt.");
                mIsMediaPauseByInterrupt = true;
            }
            if (reasonInfo.reason == AudioModeManager.REASON_AUDIOMODE) {
                causeAudioId = ResourceConst.AudioId.NATIVE_POWER_CHANGE;
            }
            LogUtil.debug(TAG, "ACTION_STOP --- REASON_INTERRUPT start");
            audioFocusChangedTo(selfAudioId, causeAudioId,
                ResourceConst.AudioFocusNotify.AUDIOFOCUS_LOSS_TRANSIENT, isHfpCall);
            LogUtil.debug(TAG, "ACTION_STOP --- REASON_INTERRUPT end");
        }
    }

    private void onStartStateChange(int sourceId,
        ResourceConst.AudioId selfAudioId,
        ResourceConst.AudioId causeAudioId,
        AudioModeManager.ReasonInfo reasonInfo) {
        LogUtil.info(TAG, "onStartStateChange is in requset list");
        setLastAudioFocusState(sourceId, true);
        subscribeKeys(
            HardKeyManager.KEYS_LISTEN_TO_MEDIA,
            HardKeyManager.PRIORITYS_LISTEN_TO_MEDIA);
        if ((causeAudioId == ResourceConst.AudioId.PROJECTION_CARPLAY_MEDIA)) {
            cpAudioFocusGained(causeAudioId);
        }

        if (mIsAudioSourceChange) {
            setAudioSourceStateChange(false);
        }
        mMediaRequestResult = ResourceConst.AudioFocusReqResult
        .AUDIOFOCUS_REQUEST_GRANTED.ordinal();
        mMediaRequestSemaphore.release();
        if (mAudioFocusRequestSet.contains(sourceId)) {
            mAudioFocusRequestSet.remove(sourceId);
        }
        MediaNotificationController.getInstance().showMediaNotification();
        new Thread() {
            public void run() {
                LogUtil.info(TAG, "onStartStateChange set mIsIgnoreVolumeChangeCalled true");
                // Do workaround for AMM CACDF-86375
                mIsIgnoreVolumeChangeCalled = true;
                checkCurrentConnectState(sourceId, true);
            }
        }.start();
        LogUtil.info(TAG, "onStartStateChange end");
    }

    private void onResumeStateChange(int sourceId,
         ResourceConst.AudioId selfAudioId,
         ResourceConst.AudioId causeAudioId,
         AudioModeManager.ReasonInfo reasonInfo,
         boolean isHfpCall) {
        LogUtil.info(TAG, "onResumeStateChange imIsPasuedBeforeActived:"
            + mIsPasuedBeforeActived);
        setLastAudioFocusState(sourceId, true);
        subscribeKeys(
            HardKeyManager.KEYS_LISTEN_TO_MEDIA,
            HardKeyManager.PRIORITYS_LISTEN_TO_MEDIA);
        if (isMirrorId(sourceId)) {
            if (mIsMediaPauseByMirrorId) {
                mIsMediaPauseByMirrorId = false;
                LogUtil.info(TAG, "Audio focus is resume by projection audio.");
                return;
            }
            if (mIsMediaPauseByInterrupt) {
                mIsMediaPauseByInterrupt = false;
                LogUtil.info(TAG, "Audio focus is resume after interrupt end.");
            }
            MediaNotificationController.getInstance().showMediaNotification();
            LogUtil.debug(TAG, "ACTION_START --- AUDIOFOCUS_GAIN start");
            if (mIsAudioSourceChange) {
                setAudioSourceStateChange(false);
            }
            if (reasonInfo.reason == AudioModeManager.REASON_AUDIOMODE) {
                causeAudioId = ResourceConst.AudioId.NATIVE_POWER_CHANGE;
            }
            audioFocusChangedTo(selfAudioId, causeAudioId,
                ResourceConst.AudioFocusNotify.AUDIOFOCUS_GAIN, isHfpCall);
            LogUtil.debug(TAG, "ACTION_START --- AUDIOFOCUS_GAIN end");
            if (mIsPasuedBeforeActived) {
                new Thread() {
                    public void run() {
                        mIsPasuedBeforeActived = false;
                        checkCurrentConnectState(sourceId, true);
                    }
                }.start();
            }
        }
    }

    /**
     * Mute state change listener for projection application.
     */
    class EntertainmentMuteStateListener implements
        AudioModeManager.OnEntertainmentMuteStateListener {
        @Override
        public void onEntertainmentMuteStateChanged(int muteState) {
            LogUtil.info(TAG, "onEntertainmentMuteStateChanged muteState:" + muteState
                + " mCallbackMuteState:" + mCallbackMuteState);
            mCurrentMuteState = muteState;
            if (mCallbackMuteState != muteState) {
                mCallbackMuteState = muteState;
                entertainmentMuteStateChangedTo(muteState);
            }
        }
    }

    /**
     * Audio focus change listener for projection application.
     */
    class EntertainmentActionListener implements
        AudioModeManager.OnEntertainmentActionListener {
        @Override
        public void onRequestEntertainmentAction(
            int sourceId, int action, AudioModeManager.ReasonInfo reasonInfo) {
            LogUtil.info(TAG, "onRequestEntertainmentAction sourceId:" + sourceId
                + " action:" + action + " reasonInfo:" + (reasonInfo != null)
                + " MediaPause:" + mIsMediaPauseByInterrupt );
            // LogUtil.info(TAG, "onRequestEntertainmentAction mIsMediaPauseByMirrorId:"
            //     + mIsMediaPauseByMirrorId
            //    + " mIsMediaPauseByInterrupt:" + mIsMediaPauseByInterrupt);
            ResourceConst.AudioId causeAudioId = ResourceConst.AudioId.NO_APP;
            ResourceConst.AudioId selfAudioId = conversionSourceId(sourceId);
            boolean isFromHfp = false;
            if (reasonInfo != null) {
                LogUtil.info(TAG, "onRequestEntertainmentAction reasonInfo id:"
                    + reasonInfo.activeEntertainment
                    + " reasonInfo reason:" + reasonInfo.reason);
                if (reasonInfo.activeInformations != null
                    && reasonInfo.activeInformations.length > 0) {
                    for (int id : reasonInfo.activeInformations) {
                        LogUtil.info(TAG, "reasonInfo activeInformations id:" + id);
                        // id = 72
                        if (id == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL
                            && mBtPhoneStatus == BluetoothConst.BtPhoneStatus.PHONE_STATUS_ACTIVE) {
                            isFromHfp = isFromHfpCall(id);
                            break;
                        }
                    }
                } else {
                    isFromHfp = isFromHfpCall(reasonInfo.activeEntertainment);
                }
                causeAudioId = conversionSourceId(reasonInfo.activeEntertainment);
                LogUtil.info(TAG, "onEntertainment causeAudioId:"
                    + causeAudioId + " selfAudioId:" + selfAudioId
                    + " reason:" + reasonInfo.reason
                    + " isFromHfp:" + isFromHfp);
                if (action == AudioModeManager.ACTION_STOP) {
                    onStopStateChange(sourceId, selfAudioId, causeAudioId, reasonInfo,
                        isFromHfp);
                } else if (action == AudioModeManager.ACTION_PAUSE) {
                    if (reasonInfo.activeInformations != null
                        && reasonInfo.activeInformations.length > 0) {
                        causeAudioId = conversionSourceId(reasonInfo.activeInformations[0]);
                        isFromHfp = isFromHfpCall(reasonInfo.activeInformations[0]);
                        mMediaPauseCauseAudioId = causeAudioId;
                    }
                    onPauseStateChange(sourceId, selfAudioId, causeAudioId, reasonInfo,
                        isFromHfp);
                } else if (action == AudioModeManager.ACTION_START) {
                    onStartStateChange(sourceId, selfAudioId, causeAudioId, reasonInfo);
                } else if (action == AudioModeManager.ACTION_RESUME) {
                    if (reasonInfo.activeInformations != null
                        && reasonInfo.activeInformations.length > 0) {
                        causeAudioId = conversionSourceId(reasonInfo.activeInformations[0]);
                        isFromHfp = isFromHfpCall(reasonInfo.activeInformations[0]);
                    }
                    onResumeStateChange(sourceId, selfAudioId,
                        mMediaPauseCauseAudioId, reasonInfo,
                        isFromHfp);
                } else if (action == AudioModeManager.ACTION_DENY) {
                    LogUtil.debug(TAG, "action is ACTION_DENY");
                    if (mAudioFocusRequestSet.contains(sourceId)) {
                        LogUtil.debug(TAG, "action is ACTION_DENY in request list");
                        mMediaRequestResult = ResourceConst.AudioFocusReqResult
                            .AUDIOFOCUS_REQUEST_FAILED.ordinal();
                        mMediaRequestSemaphore.release();
                        mAudioFocusRequestSet.remove(sourceId);
                    }
                    //CACDF-162377,request cp media failed,retry after 100ms
                    if (sourceId == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA) {
                        onDenyStateChange();
                    }
                } else if (action == AudioModeManager.ACTION_WAIT) {
                    LogUtil.debug(TAG, "action is ACTION_WAIT");
                    if (reasonInfo.activeInformations != null
                        && reasonInfo.activeInformations.length > 0) {
                        for (int id : reasonInfo.activeInformations) {
                            LogUtil.info(TAG, "ACTION_WAIT activeInformations id:" + id);
                            if (id == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE) {
                                if (mAudioFocusRequestSet.contains(sourceId)) {
                                    LogUtil.debug(TAG, "action is ACTION_WAIT in request list");
                                    mMediaRequestResult = ResourceConst.AudioFocusReqResult
                                        .AUDIOFOCUS_REQUEST_GRANTED.ordinal();
                                    mMediaRequestSemaphore.release();
                                    mAudioFocusRequestSet.remove(sourceId);
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    class InformationActionListener implements
        AudioModeManager.OnInformationActionListener {
        @Override
        public void onRequestInformationAction(
            int sourceId, int action, AudioModeManager.ReasonInfo reasonInfo) {
            LogUtil.info(TAG, "onRequestInformationAction sourceId:" + sourceId
                + " action:" + action + " reasonInfo:" + (reasonInfo != null));
            ResourceConst.AudioId causeAudioId = ResourceConst.AudioId.NO_APP;
            if (reasonInfo != null) {
                LogUtil.info(TAG, "onRequestInformationAction reasonInfo id:"
                    + reasonInfo.activeEntertainment);
                LogUtil.info(TAG, "onRequestInformationAction reasonInfo reason:"
                    + reasonInfo.reason);
                boolean isFromHfp = false;
                if (reasonInfo.activeInformations != null
                    && reasonInfo.activeInformations.length > 0) {
                    LogUtil.info(TAG, "onRequestInformationAction reasonInfo size:"
                        + reasonInfo.activeInformations.length);
                    for (int id : reasonInfo.activeInformations) {
                        LogUtil.info(TAG, "reasonInfo activeInformations id:" + id);
                        // id = 72
                        if ((id == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_CALL
                            || id == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_HFT_INCOMINGCALL_TEL)
                            && mBtPhoneStatus == BluetoothConst.BtPhoneStatus.PHONE_STATUS_ACTIVE) {
                            isFromHfp = isFromHfpCall(id);
                            causeAudioId = conversionSourceId(id);
                            break;
                        } else {
                            causeAudioId = conversionSourceId(reasonInfo.activeEntertainment);
                        }
                    }
                } else {
                    isFromHfp = isFromHfpCall(reasonInfo.activeEntertainment);
                    causeAudioId = conversionSourceId(reasonInfo.activeEntertainment);
                }
                ResourceConst.AudioId selfAudioId = conversionSourceId(sourceId);
                if (action == AudioModeManager.ACTION_STOP) {
                    onInformationStop(sourceId, selfAudioId, causeAudioId, isFromHfp);
                } else if (action == AudioModeManager.ACTION_PAUSE) {
                    onInformationPause(sourceId, selfAudioId, causeAudioId, isFromHfp);
                } else if (action == AudioModeManager.ACTION_START) {
                    onInformationStart(sourceId, selfAudioId, causeAudioId, isFromHfp);
                } else if (action == AudioModeManager.ACTION_RESUME) {
                    onInformationResume(sourceId, selfAudioId, causeAudioId, isFromHfp);
                } else if (action == AudioModeManager.ACTION_DENY) {
                    LogUtil.debug(TAG, "action is ACTION_DENY start");
                    mInterruptRequestResult = ResourceConst.AudioFocusReqResult
                        .AUDIOFOCUS_REQUEST_FAILED.ordinal();
                    mInterruptRequestSemaphore.release();
                    mAudioFocusRequestSet.remove(sourceId);
                    LogUtil.debug(TAG, "action is ACTION_DENY end");
                } else if (action == AudioModeManager.ACTION_WAIT) {
                    LogUtil.debug(TAG, "action is ACTION_WAIT start");
                    mInterruptRequestResult = ResourceConst.AudioFocusReqResult
                        .AUDIOFOCUS_REQUEST_FAILED.ordinal();
                    mInterruptRequestSemaphore.release();
                    mAudioFocusRequestSet.remove(sourceId);
                    actionWaitReleaseInterruptFocus(sourceId);
                    LogUtil.debug(TAG, "action is ACTION_WAIT end");
                }
            }
        }
    }

    private void subscribeVrKey(int sourceId) {
        if (sourceId != AudioSourceIdConstants
            .AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT
            && sourceId != AudioSourceIdConstants
            .AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK
            && sourceId != AudioSourceIdConstants
            .AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE) {
            subscribeKeys(HardKeyManager.KEYS_LISTEN_TO_VR_OR_CALL,
                HardKeyManager.PRIORITYS_LISTEN_TO_VR_OR_CALL);
        }
    }

    private void unsubscribeVrKey(int sourceId) {
        if (sourceId != AudioSourceIdConstants
            .AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT
            && sourceId != AudioSourceIdConstants
            .AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK
            && sourceId != AudioSourceIdConstants
            .AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE) {
            unsubscribeKeys(HardKeyManager.KEYS_LISTEN_TO_VR_OR_CALL);
        }
    }

    private boolean checkRequestInList(int sourceId) {
        boolean isIn = false;
        if (mAudioFocusRequestSet != null) {
            isIn = mAudioFocusRequestSet.contains(sourceId);
        }
        LogUtil.info(TAG, "checkRequestInList sourceId:"
            + sourceId + " isIn:" + isIn);
        return isIn;
    }

    private void onInformationStart(int sourceId,
        ResourceConst.AudioId selfAudioId,
        ResourceConst.AudioId causeAudioId,
        boolean isFromHfp) {
        LogUtil.info(TAG, "onInformationStart sourceId:" + sourceId
            + "causeAudioId:" + causeAudioId + " selfAudioId:" + selfAudioId);
        LogUtil.info(TAG, "onInformationStart isHfpCall:" + isFromHfp);
        LogUtil.info(TAG, "onInformationStart size:" + mAudioFocusRequestSet.size());
        subscribeVrKey(sourceId);
        if (checkRequestInList(sourceId)) {
            if (selfAudioId == ResourceConst.AudioId.PROJECTION_CARPLAY_ALERT) {
                cpAudioFocusGained(selfAudioId);
            }
            LogUtil.debug(TAG, "ACTION_Start request in list mIsInterruptRequestTimeout:"
                + mIsInterruptRequestTimeout);
            mInterruptRequestResult = ResourceConst.AudioFocusReqResult
                .AUDIOFOCUS_REQUEST_GRANTED.ordinal();
            mInterruptRequestSemaphore.release();
            mAudioFocusRequestSet.remove(sourceId);
            if (mIsInterruptRequestTimeout) {
                LogUtil.info(TAG, "Interrupt Request Timeout release focus");
                mIsInterruptRequestTimeout = false;
                requestAudioFocusById(sourceId, true);
            }
        }
    }

    private void onInformationResume(int sourceId,
        ResourceConst.AudioId selfAudioId,
        ResourceConst.AudioId causeAudioId, boolean isFromHfp) {
        LogUtil.info(TAG, "onInformationResume sourceId:" + sourceId
            + "causeAudioId:" + causeAudioId + " selfAudioId:" + selfAudioId);
        LogUtil.info(TAG, "onInformationResume isFromHfp:" + isFromHfp);
        subscribeVrKey(sourceId);
        LogUtil.debug(TAG, "action is ACTION_RESUME start");
        audioFocusChangedTo(selfAudioId, causeAudioId,
            ResourceConst.AudioFocusNotify.AUDIOFOCUS_GAIN,
            isFromHfp);
        LogUtil.debug(TAG, "action is ACTION_RESUME end");
    }

    private void onInformationStop(int sourceId,
        ResourceConst.AudioId selfAudioId,
        ResourceConst.AudioId causeAudioId,
        boolean isFromHfp) {
        LogUtil.info(TAG, "onInformationStop sourceId:" + sourceId
            + "causeAudioId:" + causeAudioId + " selfAudioId:" + selfAudioId);
        LogUtil.info(TAG, "onInformationStop isFromHfp:" + isFromHfp);
        unsubscribeVrKey(sourceId);
        if (checkRequestInList(sourceId)) {
            LogUtil.debug(TAG, "ACTION_STOP request in list");
            mInterruptRequestResult = ResourceConst.AudioFocusReqResult
                .AUDIOFOCUS_REQUEST_FAILED.ordinal();
            mInterruptRequestSemaphore.release();
            mAudioFocusRequestSet.remove(sourceId);
        } else {
            LogUtil.debug(TAG, "action is ACTION_STOP start");
            if (selfAudioId == ResourceConst.AudioId.PROJECTION_AAP_VR) {
                LogUtil.debug(TAG, "ACTION_STOP selfAudioId is VR, information channel loss");
                audioFocusChangedTo(selfAudioId, causeAudioId,
                    ResourceConst.AudioFocusNotify.AUDIOFOCUS_INFORMATION_LOSS,
                    isFromHfp);
            } else {
                audioFocusChangedTo(selfAudioId, causeAudioId,
                    ResourceConst.AudioFocusNotify.AUDIOFOCUS_LOSS,
                    isFromHfp);
            }
            LogUtil.debug(TAG, "action is ACTION_STOP end");
        }
    }

    private void onInformationPause(int sourceId,
        ResourceConst.AudioId selfAudioId,
        ResourceConst.AudioId causeAudioId,
        boolean isFromHfp) {
        LogUtil.info(TAG, "onInformationPause sourceId:" + sourceId
            + "causeAudioId:" + causeAudioId + " selfAudioId:" + selfAudioId);
        LogUtil.info(TAG, "onInformationPause isFromHfp:" + isFromHfp);
        unsubscribeVrKey(sourceId);
        if (checkRequestInList(sourceId)) {
            LogUtil.debug(TAG, "ACTION_PAUSE request in list");
            mInterruptRequestResult = ResourceConst.AudioFocusReqResult
                .AUDIOFOCUS_REQUEST_FAILED.ordinal();
            mInterruptRequestSemaphore.release();
            mAudioFocusRequestSet.remove(sourceId);
        } else {
            LogUtil.debug(TAG, "action is ACTION_PAUSE start");
            audioFocusChangedTo(selfAudioId, causeAudioId,
                ResourceConst.AudioFocusNotify.AUDIOFOCUS_LOSS_TRANSIENT,
                isFromHfp);
            LogUtil.debug(TAG, "action is ACTION_PAUSE end");
        }
    }

    class MirrorOnMicEventListener implements
        AudioMicManager.OnMicEventListener {

        @Override
        public void onMicEvent(int micChange) {
            LogUtil.info(TAG, "MirrorOnMicEventListener onMicEvent:" + micChange);
            switch (micChange) {
                case AudioMicManager.EVENT_NOT_GRANTED:
                    handleMicEvent(ResourceConst.MicFocusReqResult
                            .MICFOCUS_REQUEST_FAILED.ordinal(),
                            ResourceConst.MicChangeEvent.EVENT_NOT_GRANTED);
                    break;
                case AudioMicManager.EVENT_GRANTED:
                    handleMicEvent(ResourceConst.MicFocusReqResult
                            .MICFOCUS_REQUEST_GRANTED.ordinal(),
                            ResourceConst.MicChangeEvent.EVENT_GRANTED);
                    break;
                case AudioMicManager.EVENT_RELEASE_NOTIFICATION:
                    handleMicEvent(ResourceConst.MicFocusReqResult
                            .MICFOCUS_REQUEST_FAILED.ordinal(),
                            ResourceConst.MicChangeEvent.EVENT_RELEASE_NOTIFICATION);
                    break;
                case AudioMicManager.EVENT_ERROR:
                    handleMicEvent(ResourceConst.MicFocusReqResult
                            .MICFOCUS_REQUEST_FAILED.ordinal(),
                            ResourceConst.MicChangeEvent.EVENT_ERROR);
                    break;
                default:
                    break;
            }
        }
    }


    /**
     * handle mic event to aap/cp.
     *
     * @param micEvent  ResourceConst.MicChangeEvent.
     */
    private void handleMicEvent(int result,
        ResourceConst.MicChangeEvent micEvent) {
        LogUtil.info(TAG, "onMicEvent micEvent:" + micEvent);
        if (mIsSelfReqestMic) {
            mRequestMicResult = result;
            mIsSelfReqestMic = false;
            if (mIsMicRequestTimeout) {
                LogUtil.info(TAG, "onMicEvent MicRequestTimeout mCurMicId:" + mCurMicId);
                requestMicFocusById(mCurMicId, true);
                mIsMicRequestTimeout = false;
                return;
            }
            if (result == ResourceConst.MicFocusReqResult
                            .MICFOCUS_REQUEST_GRANTED.ordinal()) {
                int samplingRate;
                String configData = null;
                LogUtil.info(TAG, "onMicEvent mCurMicId:" + mCurMicId);
                if (mCurMicId == AudioSourceIdConstants
                        .AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE) {
                    // LogUtil.info(TAG, "AAP VR mic id and set SAMPLING_16000");
                    samplingRate = AudioSignalProcessingService.SAMPLING_16000;
                    configData = CONFIG_DATA_AA_VR_FILE;
                } else if ((mCurMicId == AudioSourceIdConstants
                        .AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB)
                        || (mCurMicId == AudioSourceIdConstants
                        .AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY)
                        || (mCurMicId == AudioSourceIdConstants
                        .AUDIOSOURCE_ID_INF_CARPLAY_FACETIME)
                        || (mCurMicId == AudioSourceIdConstants
                        .AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB)
                        || (mCurMicId == AudioSourceIdConstants
                        .AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB)) {
                    LogUtil.info(TAG, "mCarPlayPhoneType : " + mCarPlayPhoneType);
                    if (mCarPlayPhoneType == CARPLAY_TELEPHONY_8K_8K) {
                        mCarPlayPhoneType = CARPLAY_TELEPHONY_NONE;
                        // LogUtil.info(TAG, "CP telephony mic id and set SAMPLING_8000");
                        samplingRate = AudioSignalProcessingService.SAMPLING_8000;
                        configData = CONFIG_DATA_CP_TEL_NB_8K_FILE;
                    } else if (mCarPlayPhoneType == CARPLAY_TELEPHONY_8K_16K) {
                        mCarPlayPhoneType = CARPLAY_TELEPHONY_NONE;
                        // LogUtil.info(TAG, "CP telephony mic id and set SAMPLING_16000");
                        samplingRate = AudioSignalProcessingService.SAMPLING_16000;
                        configData = CONFIG_DATA_CP_TEL_NB_16K_FILE;
                    } else if (mCarPlayPhoneType == CARPLAY_TELEPHONY_16K_16K) {
                        mCarPlayPhoneType = CARPLAY_TELEPHONY_NONE;
                        // LogUtil.info(TAG, "CP telephony mic id and set SAMPLING_16000");
                        samplingRate = AudioSignalProcessingService.SAMPLING_16000;
                        configData = CONFIG_DATA_CP_TEL_WB_16K_FILE;
                    } else if (mCarPlayPhoneType == CARPLAY_TELEPHONY_8K_24K) {
                        mCarPlayPhoneType = CARPLAY_TELEPHONY_NONE;
                        // LogUtil.info(TAG, "CP telephony mic id and set SAMPLING_24000");
                        samplingRate = AudioSignalProcessingService.SAMPLING_24000;
                        configData = CONFIG_DATA_CP_TEL_NB_24K_FILE;
                    } else if (mCarPlayPhoneType == CARPLAY_TELEPHONY_16K_24K) {
                        mCarPlayPhoneType = CARPLAY_TELEPHONY_NONE;
                        // LogUtil.info(TAG, "CP telephony mic id and set SAMPLING_24000");
                        samplingRate = AudioSignalProcessingService.SAMPLING_24000;
                        configData = CONFIG_DATA_CP_TEL_WB_24K_FILE;
                    } else if (mCarPlayPhoneType == CARPLAY_TELEPHONY_24K_24K) {
                        mCarPlayPhoneType = CARPLAY_TELEPHONY_NONE;
                        // LogUtil.info(TAG, "CP telephony mic id and set SAMPLING_24000");
                        samplingRate = AudioSignalProcessingService.SAMPLING_24000;
                        configData = CONFIG_DATA_CP_TEL_FT_24K_FILE;
                    } else if (mCarPlayPhoneType == CARPLAY_TELEPHONY_8K_32K) {
                        mCarPlayPhoneType = CARPLAY_TELEPHONY_NONE;
                        // LogUtil.info(TAG, "CP telephony mic id and set SAMPLING_32000");
                        samplingRate = AudioSignalProcessingService.SAMPLING_32000;
                        configData = CONFIG_DATA_CP_TEL_NB_32K_FILE;
                    } else if (mCarPlayPhoneType == CARPLAY_TELEPHONY_16K_32K) {
                        mCarPlayPhoneType = CARPLAY_TELEPHONY_NONE;
                        // LogUtil.info(TAG, "CP telephony mic id and set SAMPLING_32000");
                        samplingRate = AudioSignalProcessingService.SAMPLING_32000;
                        configData = CONFIG_DATA_CP_TEL_WB_32K_FILE;
                    } else if (mCarPlayPhoneType == CARPLAY_TELEPHONY_24K_32K) {
                        mCarPlayPhoneType = CARPLAY_TELEPHONY_NONE;
                        // LogUtil.info(TAG, "CP telephony mic id and set SAMPLING_32000");
                        samplingRate = AudioSignalProcessingService.SAMPLING_32000;
                        configData = CONFIG_DATA_CP_TEL_FT_32K_FILE;
                    } else if (mCarPlayPhoneType == CARPLAY_TELEPHONY_32K_32K) {
                        mCarPlayPhoneType = CARPLAY_TELEPHONY_NONE;
                        // LogUtil.info(TAG, "CP telephony mic id and set SAMPLING_32000");
                        samplingRate = AudioSignalProcessingService.SAMPLING_32000;
                        configData = CONFIG_DATA_CP_TEL_SWB_32K_FILE;
                    } else if (mCarPlayPhoneType == CARPLAY_TELEPHONY_8K_48K) {
                        mCarPlayPhoneType = CARPLAY_TELEPHONY_NONE;
                        // LogUtil.info(TAG, "CP telephony mic id and set SAMPLING_48000");
                        samplingRate = AudioSignalProcessingService.SAMPLING_48000;
                        configData = CONFIG_DATA_CP_TEL_NB_48K_FILE;
                    } else if (mCarPlayPhoneType == CARPLAY_TELEPHONY_16K_48K) {
                        mCarPlayPhoneType = CARPLAY_TELEPHONY_NONE;
                        // LogUtil.info(TAG, "CP telephony mic id and set SAMPLING_48000");
                        samplingRate = AudioSignalProcessingService.SAMPLING_48000;
                        configData = CONFIG_DATA_CP_TEL_WB_48K_FILE;
                    } else if (mCarPlayPhoneType == CARPLAY_TELEPHONY_24K_48K) {
                        mCarPlayPhoneType = CARPLAY_TELEPHONY_NONE;
                        // LogUtil.info(TAG, "CP telephony mic id and set SAMPLING_48000");
                        samplingRate = AudioSignalProcessingService.SAMPLING_48000;
                        configData = CONFIG_DATA_CP_TEL_FT_48K_FILE;
                    } else if (mCarPlayPhoneType == CARPLAY_TELEPHONY_32K_48K) {
                        mCarPlayPhoneType = CARPLAY_TELEPHONY_NONE;
                        // LogUtil.info(TAG, "CP telephony mic id and set SAMPLING_48000");
                        samplingRate = AudioSignalProcessingService.SAMPLING_48000;
                        configData = CONFIG_DATA_CP_TEL_SWB_48K_FILE;
                    } else if (mCarPlayPhoneType == CARPLAY_TELEPHONY_48K_48K) {
                        mCarPlayPhoneType = CARPLAY_TELEPHONY_NONE;
                        // LogUtil.info(TAG, "CP telephony mic id and set SAMPLING_48000");
                        samplingRate = AudioSignalProcessingService.SAMPLING_48000;
                        configData = CONFIG_DATA_CP_TEL_FBS_48K_FILE;
                    } else {
                        mCarPlayPhoneType = CARPLAY_TELEPHONY_NONE;
                        // LogUtil.info(TAG, "CP telephony mic id and set new SAMPLING_16000");
                        samplingRate = AudioSignalProcessingService.SAMPLING_16000;
                        configData = CONFIG_DATA_CP_TEL_WB_16K_FILE;
                    }
                } else if (mCurMicId == AudioSourceIdConstants
                        .AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION) {
                    // LogUtil.info(TAG, "CP siri mic id and set SAMPLING_24000");
                    samplingRate = AudioSignalProcessingService.SAMPLING_24000;
                    configData = CONFIG_DATA_CP_SIRI_FILE;
                } else if (mCurMicId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR) {
                    // TODO use AA config temporary
                    LogUtil.info(TAG, "CL VR mic id and set SAMPLING_16000");
                    samplingRate = AudioSignalProcessingService.SAMPLING_16000;
                    configData = CONFIG_DATA_AA_VR_FILE;
                } else {
                    // LogUtil.info(TAG, "Unknown mic id and set SAMPLING_16000");
                    samplingRate = AudioSignalProcessingService.SAMPLING_16000;
                }
                LogUtil.info(TAG, "onMicEvent samplingRate:" + samplingRate);

                if (mCurMicId == AudioSourceIdConstants
                    .AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE) {
                    LogUtil.debug(TAG, "AA will call EC internal");
                } else {
                    if ((mCurMicId == AudioSourceIdConstants
                            .AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION)
                        || (mCurMicId == AudioSourceIdConstants
                            .AUDIOSOURCE_ID_INF_CARLIFE_VR)) {
                        // LogUtil.info(TAG, "set USECASE_MIC_ONLY for siri and aap vr");
                        // setMode(AudioSignalProcessingService.USECASE_MIC_ONLY, samplingRate);
                        setMode(TEMP_USECASE_MIC_ONLY, samplingRate);
                    } else {
                        // LogUtil.info(TAG, "set USECASE_CARPLAY for other audios");
                        setMode(AudioSignalProcessingService.USECASE_CARPLAY, samplingRate);
                    }

                    if (configData != null) {
                        setConfigData(configData);
                    }
                    audioSignalServiceStart();
                }
            }

            if ((mCurMicId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY)
                || (mCurMicId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME)
                || (mCurMicId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB)
                || (mCurMicId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB)
                || (mCurMicId == AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB)) {
                cpMicFocusChangedTo(micEvent,
                    ResourceConst.MicFocusRequest.MICFOCUS_REQUEST_CARPLAY_TELEPHONY);
            } else {
                mMicSemaphore.release();
            }
        } else {
            audioSignalServiceStop();
        }
        if (micEvent != null) {
            micFocusChangedTo(micEvent);
        }
    }

    private void startWaitAudioFocusResultThread() {
        new Thread() {
            public void run() {
                Looper.myLooper().prepare();
                mWaitAudioFocusResultHandler = new Handler() {
                    @Override
                    public void handleMessage(Message msg) {
                        super.handleMessage(msg);
                            switch (msg.what) {
                                case WAIT_CP_MEDIA_AUDIO_FOCUS_RESULT:
                                    audioFocusRequestResult(true);
                                    break;
                                case WAIT_CP_INFO_AUDIO_FOCUS_RESULT:
                                    audioFocusRequestResult(false);
                                    break;
                                default:
                                    break;
                            }
                    }
                };
                Looper.myLooper().loop();
            }
        }.start();
    }

    /**
     * set last audio focus state aap/cp.
     *
     * @param audioId int:AudioId from AudioModeManager.
     * @param boolean: true :get audio false:loss audio focus.
     */
    private void setLastAudioFocusState(int audioId, boolean isGet) {
        // LogUtil.debug(TAG, "setLastAudioFocusState audioId:" + audioId
        //    + "isGet:" + isGet);
        if (mLastAudioFocusMap != null) {
            mLastAudioFocusMap.put(audioId, isGet);
        }
    }

    /**
     * Get last audio focus state.
     *
     * @return boolean  true yes, false no.
     */
    public boolean getLastAudioFocusState(int audioId) {
        LogUtil.debug(TAG, "getLastAudioFocusState audioId:" + audioId);
        boolean hasAudioFocus = false;
        if (mLastAudioFocusMap != null
            && mLastAudioFocusMap.containsKey(audioId)) {
            hasAudioFocus = mLastAudioFocusMap.get(audioId);
        }
        LogUtil.info(TAG, "getLastAudioFocusState " + hasAudioFocus);
        return hasAudioFocus;
    }

    /**
     * judge audio source focus state change.
     *
     * @return boolean  true yes, false no.
     */
    public boolean isAudioSourceStateChange() {
        return mIsAudioSourceChange;
    }

    /**
     * set audio source focus state change.
     *
     */
    public void setAudioSourceStateChange(boolean isChange) {
        mIsAudioSourceChange = isChange;
    }

    /**
     * Audio focus is seized by projection audio except phone call.
     *
     * @return boolean  true yes, false no.
     */
    private boolean isSeizedByProjectionAudio(int sourceId) {
        return isMirrorId(sourceId);
    }

    /**
     * send audioFocusChangedTo aap/cp.
     *
     * @param audioId  ResourceConst.AudioId.
     * @param focusChange  ResourceConst.AudioFocusNotify.
     */
    private void audioFocusChangedTo(ResourceConst.AudioId selfAudioId,
            ResourceConst.AudioId causeAudioId,
            ResourceConst.AudioFocusNotify focusChange,
            boolean isFromHfp) {
        if (mResourceChangeNotifyList != null && !mResourceChangeNotifyList.isEmpty()) {
            for (ResourceChangeNotify resourceChangeNotify : mResourceChangeNotifyList) {
                if (resourceChangeNotify != null) {
                    resourceChangeNotify.audioFocusChangedTo(
                        selfAudioId, causeAudioId, focusChange, isFromHfp);
                }
            }
        }
    }

    private void onDenyStateChange() {
        if (mResourceChangeNotifyList != null && !mResourceChangeNotifyList.isEmpty()) {
            for (ResourceChangeNotify resourceChangeNotify : mResourceChangeNotifyList) {
                if (resourceChangeNotify != null) {
                    resourceChangeNotify.onDenyStateChange();
                }
            }
        }
    }

    private void initLocalLastAudioSource(ResourceConst.AudioId causeAudioId,
        boolean isForConnect) {
        if (mResourceChangeNotifyList != null && !mResourceChangeNotifyList.isEmpty()) {
            for (ResourceChangeNotify resourceChangeNotify : mResourceChangeNotifyList) {
                if (resourceChangeNotify != null) {
                    resourceChangeNotify.initLocalLastAudioSource(causeAudioId, isForConnect);
                }
            }
        }
    }


    private void cpAudioFocusGained(ResourceConst.AudioId causeAudioId) {
        if (mResourceChangeNotifyList != null && !mResourceChangeNotifyList.isEmpty()) {
            for (ResourceChangeNotify resourceChangeNotify : mResourceChangeNotifyList) {
                if (resourceChangeNotify != null) {
                    resourceChangeNotify.cpAudioFocusGained(causeAudioId);
                }
            }
        }
    }

    private void entertainmentMuteStateChangedTo(int muteState) {
        if (mResourceChangeNotifyList != null && !mResourceChangeNotifyList.isEmpty()) {
            for (ResourceChangeNotify resourceChangeNotify : mResourceChangeNotifyList) {
                if (resourceChangeNotify != null) {
                    resourceChangeNotify.entertainmentMuteStateChangedTo(muteState);
                }
            }
        }
    }

    /**
     * send micFocusChangedTo aap/cp.
     *
     * @param audioId  ResourceConst.MicChangeEvent.
     */
    private void micFocusChangedTo(ResourceConst.MicChangeEvent event) {
        if (mResourceChangeNotifyList != null && !mResourceChangeNotifyList.isEmpty()) {
            for (ResourceChangeNotify resourceChangeNotify : mResourceChangeNotifyList) {
                if (resourceChangeNotify != null) {
                    resourceChangeNotify.micFocusChangedTo(event);
                }
            }
        }
    }

    /**
     * send micFocusChangedTo cp.
     *
     * @param audioId  ResourceConst.MicChangeEvent.
     */
    private void cpMicFocusChangedTo(ResourceConst.MicChangeEvent event,
        ResourceConst.MicFocusRequest micId) {
        if (mResourceChangeNotifyList != null && !mResourceChangeNotifyList.isEmpty()) {
            for (ResourceChangeNotify resourceChangeNotify : mResourceChangeNotifyList) {
                if (resourceChangeNotify != null) {
                    resourceChangeNotify.cpMicFocusChangedTo(event, micId);
                }
            }
        }
    }

    /**
     * send audioSourceStateChanged aap/cp.
     *
     * @param id sourceId.
     */
    private void audioSourceStateChanged(
        ResourceConst.AudioId sourceId, int audioSourceState, boolean isTaAudio) {
        if (mResourceChangeNotifyList != null && !mResourceChangeNotifyList.isEmpty()) {
            for (ResourceChangeNotify resourceChangeNotify : mResourceChangeNotifyList) {
                if (resourceChangeNotify != null) {
                    resourceChangeNotify.audioSourceStateChanged(sourceId, audioSourceState, isTaAudio);
                }
            }
        }
    }

    /**
     * Audio Mic input Stream Check.
     *
     */
    public boolean inputStreamCheck() {
        LogUtil.debug(TAG, "inputStreamCheck is invoke!");
        boolean result = false;
        try {
            if (mAudioMicManager != null) {
                result = mAudioMicManager.inputStreamCheck();
            }
        } catch (InterruptedException exception) {
            LogUtil.debug(TAG, "inputStreamCheck exception:" + exception.toString());
            Thread.currentThread().interrupt();
        }
        LogUtil.debug(TAG, "inputStreamCheck is result:" + result);
        return result;
    }

    /**
     * Blocking some keys for AA VR session.
     */
    public void blockKeysDuringAaVr() {
        subscribeKeys(HardKeyManager.KEYS_LISTEN_TO_VR_OR_CALL,
            HardKeyManager.PRIORITYS_LISTEN_TO_VR_OR_CALL);
    }

    /**
     * Unblocking some keys for AA VR session.
     */
    public void unblockKeysDuringAaVr() {
        unsubscribeKeys(HardKeyManager.KEYS_LISTEN_TO_VR_OR_CALL);
    }

    /**
     * subscribeKeys for hard key.
     *
     * @param keys needed to subscribe.
     * @param prioritys prioritys of subscribe.
     */
    private void subscribeKeys(int[] keys, int[] prioritys) {
        if (VehicleDataProvider.getInstance(mContext).checkSubscribeLeftRightKey()) {
            if (keys == HardKeyManager.KEYS_LISTEN_TO_MEDIA) {
                keys = HardKeyManager.KEYS_LISTEN_TO_COMMON;
                prioritys = HardKeyManager.PRIORITYS_LISTEN_TO_COMMON;
                HardKeyManager.getInstance(mContext).subscribeKeys(keys, prioritys);
            } else if (keys == HardKeyManager.KEYS_LISTEN_TO_VR_OR_CALL) {
                keys = HardKeyManager.KEYS_LISTEN_TO_VR_OR_CALL_MX_WL_598;
                prioritys = HardKeyManager.PRIORITYS_LISTEN_TO_VR_OR_CALL_MX_WL_598;
                HardKeyManager.getInstance(mContext).subscribeKeys(keys, prioritys);
            } else {
                HardKeyManager.getInstance(mContext).subscribeKeys(keys, prioritys);
            }
        } else if (VehicleDataProvider.getInstance(mContext).checkIsNotSubscribeTuneScrollKey()) {
            if (keys == HardKeyManager.KEYS_LISTEN_TO_MEDIA) {
                keys = HardKeyManager.KEYS_LISTEN_TO_MEDIA_WITHOUT_TUNESCROLL;
                prioritys = HardKeyManager.PRIORITYS_LISTEN_TO_MEDIA_WITHOUT_TUNESCROLL;
                HardKeyManager.getInstance(mContext).subscribeKeys(keys, prioritys);
            } else if (keys == HardKeyManager.KEYS_LISTEN_TO_VR_OR_CALL) {
                keys = HardKeyManager.KEYS_LISTEN_TO_VR_OR_CALL_WITHOUT_TUNESCROLL;
                prioritys = HardKeyManager.PRIORITYS_LISTEN_TO_VR_OR_CALL_WITHOUE_TUNESCROLL;
                HardKeyManager.getInstance(mContext).subscribeKeys(keys, prioritys);
            } else {
                HardKeyManager.getInstance(mContext).subscribeKeys(keys, prioritys);
            }
        } else {
            HardKeyManager.getInstance(mContext).subscribeKeys(keys, prioritys);
        }
    }

    /**
     * unsubscribeKeys for hard key.
     *
     * @param keys needed to unsubscribe.
     */
    private void unsubscribeKeys(int[] keys) {
        if (VehicleDataProvider.getInstance(mContext).checkSubscribeLeftRightKey()) {
            if (keys == HardKeyManager.KEYS_LISTEN_TO_MEDIA) {
                keys = HardKeyManager.KEYS_LISTEN_TO_COMMON;
                HardKeyManager.getInstance(mContext).unsubscribeKeys(keys);
            } else if (keys == HardKeyManager.KEYS_LISTEN_TO_VR_OR_CALL) {
                keys = HardKeyManager.KEYS_LISTEN_TO_VR_OR_CALL_MX_WL_598;
                HardKeyManager.getInstance(mContext).unsubscribeKeys(keys);
            } else {
                HardKeyManager.getInstance(mContext).unsubscribeKeys(keys);
            }
        } else if (VehicleDataProvider.getInstance(mContext).checkIsNotSubscribeTuneScrollKey()) {
            if (keys == HardKeyManager.KEYS_LISTEN_TO_MEDIA) {
                keys = HardKeyManager.KEYS_LISTEN_TO_MEDIA_WITHOUT_TUNESCROLL;
                HardKeyManager.getInstance(mContext).unsubscribeKeys(keys);
            } else if (keys == HardKeyManager.KEYS_LISTEN_TO_VR_OR_CALL) {
                keys = HardKeyManager.KEYS_LISTEN_TO_VR_OR_CALL_WITHOUT_TUNESCROLL;
                HardKeyManager.getInstance(mContext).unsubscribeKeys(keys);
            } else {
                HardKeyManager.getInstance(mContext).unsubscribeKeys(keys);
            }
        } else {
            HardKeyManager.getInstance(mContext).unsubscribeKeys(keys);
        }
    }

    /**
     * send audioSourceStateChanged aap/cp.
     *
     * @param id sourceId.
     */
    private void appStateChanged(
        ResourceConst.AppType appType, ResourceConst.AppState appState) {
        if (mResourceChangeNotifyList != null && !mResourceChangeNotifyList.isEmpty()) {
            for (ResourceChangeNotify resourceChangeNotify : mResourceChangeNotifyList) {
                if (resourceChangeNotify != null) {
                    resourceChangeNotify.appStateChangedTo(appType, appState, -1);
                }
            }
        }
    }

    /**
     * Get current Mute state.
     *
     */
    public int getCurrentMuteState() {
        return mCurrentMuteState;
    }

    /**
     * reset Mute on called state and last mute state, use to AA only.
     *
     */
    public void resetInternalMuteState() {
        mIsMuteOnCalled = true;
        mLastMuteState = MUTE_STATE_OFF;
    }

    /**
     * Mute on/off.
     *
     * @param muteState  Must on/off.
     */
    public void requestChangeEntertainmentMute(int muteState) {
        LogUtil.info(TAG, "requestChangeEntertainmentMute muteState:" + muteState
            + " mLastMuteState:" + mLastMuteState
            + " mCurrentMuteState:" + mCurrentMuteState
            + " mIsMuteOnCalled:" + mIsMuteOnCalled);

        // this judge is for avoid native mute on be off.
        if ((muteState == MUTE_STATE_OFF) && (mLastMuteState == MUTE_STATE_ON)) {
            LogUtil.info(TAG, "requestChangeEntertainmentMute do nothing");
            return;
        }

        // this judge is for mute on/off not paired.
        if ((muteState == MUTE_STATE_OFF) && !mIsMuteOnCalled) {
            LogUtil.info(TAG, "requestChangeEntertainmentMute cannot executed");
            return;
        }

        if ((muteState == MUTE_STATE_ON) && mIsMuteOnCalled) {
            LogUtil.info(TAG, "requestChangeEntertainmentMute DVM don't set twice");
            return;
        }

        // this judge is for mute on/off not paired.
        if (muteState == MUTE_STATE_ON) {
            mIsMuteOnCalled = true;
        } else {
            mIsMuteOnCalled = false;
        }

        mLastMuteState = mCurrentMuteState;

        if (mAudioModeManager != null) {
            mAudioModeManager.requestChangeEntertainmentMute(muteState);
        }
    }

    /**
     * request ignore volum change.
     *
     * @param ignoreState  ignore on/off.
     * @param volumeGroup  volume group.
     */
    public void requestIgnoringVolumeChange(int ignoreState, int volumeGroup) {
        LogUtil.debug(TAG, "requestIgnoringVolumeChange is invoke ignoreState : " + ignoreState
            + " mIsIgnoreVolumeChangeCalled : " + mIsIgnoreVolumeChangeCalled);

        if ((ignoreState == IGNORE_STATE_OFF) && !mIsIgnoreVolumeChangeCalled) {
            LogUtil.debug(TAG, "requestIgnoringVolumeChange On is not called, ignore the off");
            return;
        }

        if (ignoreState == IGNORE_STATE_ON) {
            mIsIgnoreVolumeChangeCalled = true;
        } else {
            mIsIgnoreVolumeChangeCalled = false;
        }

        if (mAudioModeManager != null) {
            mAudioModeManager.requestIgnoringVolumeChange(ignoreState, volumeGroup,
                new AudioModeManager.Callback<AudioModeManager.ResultIgnoringVolumeChange>() {
                    @Override
                    public void onResponse(Throwable throwable,
                        AudioModeManager.ResultIgnoringVolumeChange ignoringVolumeChange) {
                        if (throwable == null) {
                            LogUtil.debug(TAG, "requestIgnoringVolumeChange throwable null");
                        } else {
                            LogUtil.debug(TAG, "requestIgnoringVolumeChange callback :"
                                + throwable.getMessage());
                        }
                    }
                });
        }
    }

    /**
     * Set mode and Connect state.
     *
     * @param mode AA/CP/CL.
     * @param state  connect state.
     */
    public synchronized void setModeAndConnectState(int mode, int state) {
        LogUtil.debug(TAG, "setModeAndConnectState mode : " + mode + " state : " + state
            + " mIsMediaPauseByInterrupt:" + mIsMediaPauseByInterrupt);
        mConnectMode = mode;
        mConnectState = state;
        if (state == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATED.ordinal()) {
            if (mode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
                boolean isCpHasFocus = getLastAudioFocusState(
                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA);
                LogUtil.debug(TAG, "setModeAndConnectState DEACTIVATED isCpHasFocus : " + isCpHasFocus);
                if (isCpHasFocus) {
                    requestIgnoringVolumeChange(IGNORE_STATE_ON, VOLUME_GROUP_ENTERTAINMENT);
                }
            } else if (mode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
                boolean isAaHasFocus = getLastAudioFocusState(
                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA);
                LogUtil.debug(TAG, "setModeAndConnectState DEACTIVATED isAaHasFocus : " + isAaHasFocus);
                if (isAaHasFocus) {
                    requestIgnoringVolumeChange(IGNORE_STATE_ON, VOLUME_GROUP_ENTERTAINMENT);
                }
            } else if (mode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                boolean isClHasFocus = getLastAudioFocusState(
                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARLIFE_MEDIA);
                LogUtil.debug(TAG, "setModeAndConnectState DEACTIVATED isClHasFocus : " + isClHasFocus);
                if (isClHasFocus) {
                    requestIgnoringVolumeChange(IGNORE_STATE_ON, VOLUME_GROUP_ENTERTAINMENT);
                }
            }
        } else if (state == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED.ordinal()) {
            if (mIsMediaPauseByInterrupt) {
                LogUtil.debug(TAG, "setModeAndConnectState  media is paused before ACTIVATED");
                mIsPasuedBeforeActived = true;
            }
            if (mode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
                boolean isCpHasFocus = getLastAudioFocusState(
                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA);
                LogUtil.debug(TAG, "setModeAndConnectState ACTIVATED isCpHasFocus : " + isCpHasFocus);
                if (isCpHasFocus) {
                    requestIgnoringVolumeChange(IGNORE_STATE_OFF, VOLUME_GROUP_ENTERTAINMENT);
                }
            } else if (mode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
                boolean isAaHasFocus = getLastAudioFocusState(
                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA);
                LogUtil.debug(TAG, "setModeAndConnectState ACTIVATED isAaHasFocus : " + isAaHasFocus);
                if (isAaHasFocus) {
                    requestIgnoringVolumeChange(IGNORE_STATE_OFF, VOLUME_GROUP_ENTERTAINMENT);
                }
            } else if (mode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                boolean isClHasFocus = getLastAudioFocusState(
                    AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARLIFE_MEDIA);
                LogUtil.debug(TAG, "setModeAndConnectState ACTIVATED isClHasFocus : " + isClHasFocus);
                if (isClHasFocus) {
                    requestIgnoringVolumeChange(IGNORE_STATE_OFF, VOLUME_GROUP_ENTERTAINMENT);
                }
            }
        }
    }

    /**
     * Check current connect State.
     *
     * @param audio id AA/CP/CL id.
     * @param isGetFocus  true:false.
     */
    private synchronized void checkCurrentConnectState(int audioId, boolean isGetFocus) {
        LogUtil.debug(TAG, "checkCurrentConnectState audioId : " + audioId + " isGetFocus:" + isGetFocus
            + " mConnectMode:" + mConnectMode + " mConnectState:" + mConnectState);
        if (audioId == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA) {
            if (mConnectState == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED.ordinal()) {
                if (mConnectMode != DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
                    if (isGetFocus) {
                        requestIgnoringVolumeChange(IGNORE_STATE_ON, VOLUME_GROUP_ENTERTAINMENT);
                    } else {
                        requestIgnoringVolumeChange(IGNORE_STATE_OFF, VOLUME_GROUP_ENTERTAINMENT);
                    }
                } else {
                    if (isGetFocus) {
                        requestIgnoringVolumeChange(IGNORE_STATE_OFF, VOLUME_GROUP_ENTERTAINMENT);
                    }
                }
            } else {
                if (isGetFocus) {
                    requestIgnoringVolumeChange(IGNORE_STATE_ON, VOLUME_GROUP_ENTERTAINMENT);
                } else {
                    requestIgnoringVolumeChange(IGNORE_STATE_OFF, VOLUME_GROUP_ENTERTAINMENT);
                }
            }
        } else if (audioId == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA) {
            if (mConnectState == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED.ordinal()) {
                if (mConnectMode != DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
                    if (isGetFocus) {
                        requestIgnoringVolumeChange(IGNORE_STATE_ON, VOLUME_GROUP_ENTERTAINMENT);
                    } else {
                        requestIgnoringVolumeChange(IGNORE_STATE_OFF, VOLUME_GROUP_ENTERTAINMENT);
                    }
                } else {
                    if (isGetFocus) {
                        requestIgnoringVolumeChange(IGNORE_STATE_OFF, VOLUME_GROUP_ENTERTAINMENT);
                    }
                }
            } else {
                if (isGetFocus) {
                    requestIgnoringVolumeChange(IGNORE_STATE_ON, VOLUME_GROUP_ENTERTAINMENT);
                } else {
                    requestIgnoringVolumeChange(IGNORE_STATE_OFF, VOLUME_GROUP_ENTERTAINMENT);
                }
            }
        } else if (audioId == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARLIFE_MEDIA) {
            if (mConnectState == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED.ordinal()) {
                if (mConnectMode != DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                    if (isGetFocus) {
                        requestIgnoringVolumeChange(IGNORE_STATE_ON, VOLUME_GROUP_ENTERTAINMENT);
                    } else {
                        requestIgnoringVolumeChange(IGNORE_STATE_OFF, VOLUME_GROUP_ENTERTAINMENT);
                    }
                } else {
                    if (isGetFocus) {
                        requestIgnoringVolumeChange(IGNORE_STATE_OFF, VOLUME_GROUP_ENTERTAINMENT);
                    }
                }
            } else {
                if (isGetFocus) {
                    requestIgnoringVolumeChange(IGNORE_STATE_ON, VOLUME_GROUP_ENTERTAINMENT);
                } else {
                    requestIgnoringVolumeChange(IGNORE_STATE_OFF, VOLUME_GROUP_ENTERTAINMENT);
                }
            }
        } else if (mConnectMode == -1 && mConnectState == -1) {
            if (isGetFocus) {
                requestIgnoringVolumeChange(IGNORE_STATE_ON, VOLUME_GROUP_ENTERTAINMENT);
            } else {
                requestIgnoringVolumeChange(IGNORE_STATE_OFF, VOLUME_GROUP_ENTERTAINMENT);
            }
        }
        LogUtil.debug(TAG, "checkCurrentConnectState is end");
    }

    private class PhoneState extends PhoneStateListener {
        @Override
        public void onCallStateChanged(int state, String incomingNumber) {
            switch (state) {
                case TelephonyManager.CALL_STATE_RINGING:
                case TelephonyManager.CALL_STATE_OFFHOOK:
                    LogUtil.info(TAG, "TelephonyManager onCallStateChanged"
                        + " CALL_STATE_OFFHOOK or RINGING");
                    // TODO: send appStateChangedTo to carplay
                    break;
                case TelephonyManager.CALL_STATE_IDLE:
                    LogUtil.info(TAG, "TelephonyManager onCallStateChanged"
                        + " CALL_STATE_IDLE");
                    break;
                default:
                    break;
            }
        }
    }

    /**
     * Duck audio when Projection NAVI is playing with HU media audio.
     *
     * @return int success or not
     */
    public synchronized int duckAudio(int audioMode) {
        return duckAudio(audioMode, FADE_TIME, FADE_VOLUME);
    }

    /**
     * Duck audio when Projection NAVI is playing with HU media audio.
     *
     * @return int success or not
     */
    public synchronized int duckAudio(int audioMode, int fadeTime, int volume) {
        LogUtil.debug(TAG, "duckAudio --- start");
        VehicleDataProvider.getInstance(mContext).sendDuckAudioRequest(
            true, audioMode, fadeTime, volume);
        LogUtil.debug(TAG, "duckAudio --- end");
        return ResourceConst.DuckReqResult.DUCK_REQUEST_FAILED.ordinal();
    }

    /**
     * UnDuck audio when Projection NAVI is playing with HU media audio.
     *
     * @return int success or not
     */
    public synchronized int unDuckAudio(int audioMode) {
        return unDuckAudio(audioMode, FADE_TIME);
    }

    /**
     * UnDuck audio when Projection NAVI is playing with HU media audio.
     *
     * @return int success or not
     */
    public synchronized int unDuckAudio(int audioMode, int fadeTime) {
        LogUtil.debug(TAG, "unDuckAudio --- start");
        VehicleDataProvider.getInstance(mContext).sendDuckAudioRequest(
            false, audioMode, fadeTime, 0);
        LogUtil.debug(TAG, "unDuckAudio --- end");
        return ResourceConst.DuckReqResult.DUCK_REQUEST_FAILED.ordinal();
    }

    /**
     * Need check current audio when aa is connected.
     * if current is BTA, DMM needs request audio.
     *
     */
    public void checkAndRequestAaAudio() {
        if (mAudioModeManager != null) {
            mAudioModeManager.requestLastAudio(new AudioModeManager.Callback<Integer>() {
                @Override
                public void onResponse(Throwable throwable, Integer integer) {
                    if (throwable == null) {
                        LogUtil.debug(TAG, "checkAndRequestAaAudio  id: " + integer);
                        if (integer == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA) {
                            LogUtil.debug(TAG, "checkAndRequestAaAudio  start request AA audio");
                            lastAudioBta();
                            requestAudioFocusById(AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA, false);
                        }
                    } else {
                        LogUtil.debug(TAG, "checkAndRequestAaAudio callback : "
                               + throwable.getMessage());
                    }
                }
            });
        }
    }

    /**
     * if last Audio id is BTA, reset meta data for AA.
     */
    private void lastAudioBta() {
        if (mResourceChangeNotifyList != null && !mResourceChangeNotifyList.isEmpty()) {
            for (ResourceChangeNotify resourceChangeNotify : mResourceChangeNotifyList) {
                if (resourceChangeNotify != null) {
                    resourceChangeNotify.lastAudioBta();
                }
            }
        }
    }

    /**
     * Set Phone status change.
     *
     * @param status Phone status.
     */
    public void setBtPhoneStatus(BluetoothConst.BtPhoneStatus status) {
        mBtPhoneStatus = status;
    }

    /**
     * Set Mode for ECNR.
     *
     * @param useCase cp/aap.
     * @param samplingRate 16k.
     */
    private void setMode(int useCase, int samplingRate) {
        // LogUtil.debug(TAG, "setMode useCase:" + useCase
        //    + " samplingRate:" + samplingRate);
        if (mAudioSingnalProcessService != null) {
            mAudioSingnalProcessService.setMode(useCase, samplingRate);
        }
    }

    /**
     * Set Config Data for ECNR.
     *
     * @param configData byte array of config data.
     * @param configDataSize config size.
     */
    private void setConfigData(String id) {
        LogUtil.debug(TAG, "setConfigData id:" + id);
        if (mAudioSingnalProcessService != null) {
            mAudioSingnalProcessService.setConfigData(id);
        }
    }

    /**
     * start audio signal service.
     *
     */
    private void audioSignalServiceStart() {
        LogUtil.debug(TAG, "audioSignalServiceStart is invoke:" + mIsAudioSignalServiceStarted);
        if ((mAudioSingnalProcessService != null)
            && (!mIsAudioSignalServiceStarted)) {
            mIsAudioSignalServiceStarted = true;
            mAudioSingnalProcessService.start();
        }
        LogUtil.debug(TAG, "audioSignalServiceStart end!");
    }

    /**
     * stop audio signal service.
     *
     */
    private void audioSignalServiceStop() {
        LogUtil.debug(TAG, "audioSignalServiceStop is invoke:" + mIsAudioSignalServiceStarted);
        if (mAudioSingnalProcessService != null) {
            try {
                if (mIsAudioSignalServiceStarted) {
                    mIsAudioSignalServiceStarted = false;
                    mAudioSingnalProcessService.stop();
                }
            } catch (Exception ex) {
                LogUtil.error(TAG, "audioSignalServiceStop Exception:" + ex);
            }
        }
    }

    /**
     * stop audio signal service.
     *
     */
    public void audioSignalProcessServiceStop() {
        audioSignalServiceStop();
    }

    /**
     * start call AA EC NR processing.
     *
     */
    public void callAaEcNrProcessing() {
        int samplingRate = AudioSignalProcessingService.SAMPLING_16000;
        String configData = CONFIG_DATA_AA_VR_FILE;
        LogUtil.debug(TAG, "callAaEcNrProcessing samplingRate:" + samplingRate
            + " configData is null:" + (configData == null));
        setMode(TEMP_USECASE_MIC_ONLY, samplingRate);
        if (configData != null) {
            setConfigData(configData);
        }
        audioSignalServiceStart();
    }

    /**
     * Get audio signal service start state.
     */
    public boolean getSignalStartState() {
        LogUtil.debug(TAG, "getSignalStartState mIsStarted:" + mIsAudioSignalServiceStarted);
        return mIsAudioSignalServiceStarted;
    }

    /**
     *  Get Audio Attributes.
     *
     * @return Audio Attributes
     */
    public synchronized AudioAttributes getAudioAttributes(
        ResourceConst.AudioId audioId) {
        LogUtil.debug(TAG, "getAudioAttributes --- audioId:" + audioId);
        AudioAttributes audioAttributes = null;
        switch (audioId) {
            case PROJECTION_AAP_MEDIA:
                if (mAudioModeManager != null) {
                    audioAttributes = mAudioModeManager.getAudioAttributes(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA);
                }
                break;
            case PROJECTION_AAP_VR:
                if (mAudioModeManager != null) {
                    audioAttributes = mAudioModeManager.getAudioAttributes(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE);
                }
                break;
            case PROJECTION_AAP_VR_48k:
                if (mAudioModeManager != null) {
                    audioAttributes = mAudioModeManager.getAudioAttributes(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MEDIA_VR);
                }
                break;
            case PROJECTION_AAP_NAVI:
                if (mAudioModeManager != null) {
                    audioAttributes = mAudioModeManager.getAudioAttributes(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_GUIDANCE_TRANSIENT);
                }
                break;
            case PROJECTION_CARPLAY_MEDIA:
                if (mAudioModeManager != null) {
                    audioAttributes = mAudioModeManager.getAudioAttributes(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA);
                }
                break;
            case PROJECTION_CARPLAY_DEFAULT:
                if (mAudioModeManager != null) {
                    audioAttributes = mAudioModeManager.getAudioAttributes(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_DEFAULT);
                }
                break;
            case PROJECTION_CARPLAY_TELEPHONY:
                if (mAudioModeManager != null) {
                    audioAttributes = mAudioModeManager.getAudioAttributes(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY);
                }
                break;
            case PROJECTION_CARPLAY_TELEPHONY_NB:
                if (mAudioModeManager != null) {
                    audioAttributes = mAudioModeManager.getAudioAttributes(
                            AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_NB);
                }
                break;
            case PROJECTION_CARPLAY_FACETIME:
                if (mAudioModeManager != null) {
                    audioAttributes = mAudioModeManager.getAudioAttributes(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_FACETIME);
                }
                break;
            case PROJECTION_CARPLAY_TELEPHONY_SWB:
                if (mAudioModeManager != null) {
                    audioAttributes = mAudioModeManager.getAudioAttributes(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_SWB);
                }
                break;
            case PROJECTION_CARPLAY_TELEPHONY_FB:
                if (mAudioModeManager != null) {
                    audioAttributes = mAudioModeManager.getAudioAttributes(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY_FB);
                }
                break;
            case PROJECTION_CARPLAY_SPEECHRECOGNITION:
                if (mAudioModeManager != null) {
                    audioAttributes = mAudioModeManager.getAudioAttributes(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_SPEECHRECOGNITION);
                }
                break;
            case PROJECTION_CARPLAY_ALERT:
                if (mAudioModeManager != null) {
                    audioAttributes = mAudioModeManager.getAudioAttributes(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALERT);
                }
                break;
            case PROJECTION_CARPLAY_ALTERNATE_NODUCK:
                if (mAudioModeManager != null) {
                    audioAttributes = mAudioModeManager.getAudioAttributes(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_NODUCK);
                }
                break;
            case PROJECTION_CARPLAY_ALTERNATE_DUCK:
                if (mAudioModeManager != null) {
                    audioAttributes = mAudioModeManager.getAudioAttributes(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_ALTERNATE_DUCK);
                }
                break;
            case PROJECTION_CARLIFE_MEDIA:
                if (mAudioModeManager != null) {
                    audioAttributes = mAudioModeManager.getAudioAttributes(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARLIFE_MEDIA);
                }
                break;
            case PROJECTION_CARLIFE_VR:
                if (mAudioModeManager != null) {
                    audioAttributes = mAudioModeManager.getAudioAttributes(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_VR);
                }
                break;
            case PROJECTION_CARLIFE_NAVI:
                if (mAudioModeManager != null) {
                    audioAttributes = mAudioModeManager.getAudioAttributes(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARLIFE_NAVI_TTS_DUCK);
                }
                break;
            default:
                break;
        }
        return audioAttributes;
    }

    /**
     * Cancel Interrupt.
     *
     */
    public void cancelInterrupt() {
        LogUtil.debug(TAG, "cancelInterrupt is invoke!");
        if (mAudioModeManager != null) {
            mAudioModeManager.cancelInterrupt(AudioModeManager.PRIORITY_TYPE_NAV);
        }
    }

    /**
     * read data from file.
     *
     * @param filename.
     * @return byte[].
     * @throws IOException IOException.
     */
    public byte[] readFile(String filename) {
        File file = new File(filename);
        if (!file.exists()) {
            LogUtil.warning(TAG, "filename:" + filename
                + " is not exist return");
            return null;
        }

        ByteArrayOutputStream bos = new ByteArrayOutputStream((int) file.length());
        BufferedInputStream in = null;
        try {
            in = new BufferedInputStream(new FileInputStream(file));
            byte[] buffer = new byte[READ_BUFFER_SIZE];
            int len = 0;
            while (-1 != (len = in.read(buffer, 0, READ_BUFFER_SIZE))) {
                bos.write(buffer, 0, len);
            }
            return bos.toByteArray();
        } catch (IOException ioException) {
            LogUtil.warning(TAG, "read ioException :" + ioException.toString());
            return null;
        } finally {
            try {
                if (in != null) {
                    in.close();
                }
                if (bos != null) {
                    bos.close();
                }
            } catch (IOException ioException) {
                LogUtil.warning(TAG, "in ioException :" + ioException.toString());
            }
        }
    }
}