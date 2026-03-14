/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    ExternalKeyManager.java
/// @brief    External input key change manager.
/// @details  Used to manage External input key and notify the listener.
/// @version 1.0
/// @author  xiaoyu-wang
/// @date    2018-07-07
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-07-07            xiaoyu-wang         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.hardkey;

import android.annotation.TargetApi;
import android.content.Context;
import android.os.Build;
import android.os.IBinder;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;

import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.NotificationManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataProvider;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.AbsNotificationController;

import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.android.internal.os.SomeArgs;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

import static com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey.SEEK_UP;
import static com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey.SEEK_DOWN;
import static com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey.TUNE_SCROLL;
import static com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey.VOICE_RECOGNITION;
import static com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey.PHONE_ANSWER;
import static com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey.PHONE_HANGUP;
import static com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey.MODE_ADVANCE;
import static com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey.PRESET;
import static com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey.BROWSE_ENTER;
import static com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey.BACK;
import static com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey.RIGHT;
import static com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey.LEFT;
import static com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey.OK;
import static com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey.PHONE;
import static com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority.PRIORITY_RESIDENT;
import static com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority.PRIORITY_INTERRUPT;
import static com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority.PRIORITY_FOREGROUND;

/**
 * External input key manager.
 */
@TargetApi(Build.VERSION_CODES.CUPCAKE)
public class HardKeyManager {
    private static final String TAG = HardKeyManager.class.getSimpleName();
    private static final boolean DEBUG = false;
    /**
     * Retry time.
     */
    private static final int RETRY_TIME = 100;

    /**
     * Context(Android App object).
     */
    private Context mContext;

    private HandlerThread mHandlerThread;

    private Handler mHandler;

    /**
     * Bind cpucomservice message for handler.
     */
    private static final int BIND_EXTERNAL_INPUT_KEY_SERVICE = 0;

    private static final int BOOLEAN_TRUE = 1;
    private static final int BOOLEAN_FAISE = 0;

    /**
     * Message subscribeKeys.
     */
    private static final int MSG_SUBSCRIBE_KEYS = 1;

    /**
     * Message unsubscribeKeys.
     */
    private static final int MSG_UNSUBSCRIBE_KEYS = 2;

    /**
     * Message updateSreenState.
     */
    private static final int MSG_UPDATE_SCREEN = 3;

    /**
     * Message updateProjectionResume.
     */
    private static final int MSG_PROJECTION_RESUME = 4;

    /**
     * Message updateChangeFocusLocked.
     */
    private static final int MSG_CHANGE_FOCUS = 5;

    /**
     * Result Success.
     */
    private static final int SUCCESS = 0;

    /**
     * Subscribe key count time.
     */
    private static final int SUBSCRIBE_KEY_TIME = 100;

    /**
     * Subscribe key count.
     */
    private static final int SUBSCRIBE_KEY_COUNT = 10;

    /**
     * HardKeyManager singleton object.
     */
    private static HardKeyManager mInstance;

    private boolean mIsSreenOn = true;

    private boolean mIsOnResume = false;

    private boolean mIsVrSubscribed = false;

    private boolean mIsProjectionSubscribed = false;

    private boolean mIsMediaFocused = false;

    private ExternalInputKeyManager mExternalInputKeyManager = null;

    private List<HardKeyListener> mHardKeyCallbacks = new ArrayList<HardKeyListener>();

    private static List<Integer> mHmiKeysList = new ArrayList<Integer>();
    private static List<Integer> mVrKeysList = new ArrayList<Integer>();

    @TargetApi(Build.VERSION_CODES.CUPCAKE)
    private HardKeyManager(Context context) {
        mContext = context;
        mHandlerThread = new HandlerThread(TAG);
        mHandlerThread.start();
        mHandler = new HardKeyHandler(mHandlerThread.getLooper());
        bindService();
    }

    /**
     * The Keys needed to subscribe or unsubscribe on media changed.
     */
    public static final int[] KEYS_LISTEN_TO_MEDIA = { SEEK_UP, SEEK_DOWN, TUNE_SCROLL };

    /**
     * The Keys needed to subscribe or unsubscribe on connection changed of Android Auto.
     */
    public static final int[] KEYS_LISTEN_TO_AAP_TORO_RENEGADE_VR = { VOICE_RECOGNITION };

    /**
     * The Keys needed to subscribe or unsubscribe on connection changed of Android Auto.
     */
    public static final int[] KEYS_LISTEN_TO_AAP_TORO_RENEGADE = { RIGHT, LEFT, OK };

    /**
     * The Keys needed to subscribe or unsubscribe on media changed.
     * For vehicleLineMode that do not need to subscribe to TUNE_SCROLL.
     * Refer to CACAQ-15750 for details.
     */
    public static final int[] KEYS_LISTEN_TO_MEDIA_WITHOUT_TUNESCROLL = { SEEK_UP, SEEK_DOWN };

    /**
     * The Keys needed to subscribe or unsubscribe on connection changed of Android Auto.
     */
    public static final int[] KEYS_LISTEN_TO_AAP = { VOICE_RECOGNITION, RIGHT, LEFT, OK };
    public static final int[] KEYS_LISTEN_TO_AAP_RU_HAVE_ALEXA = {RIGHT, LEFT, OK };
    /**
     * The Keys needed to subscribe or unsubscribe on connection changed of Android Auto.
     */
    public static final int[] KEYS_LISTEN_TO_AAP_WL = { PHONE_ANSWER };

    /**
     * The Keys needed to subscribe or unsubscribe on connection changed of Android Auto.
     */
    public static final int[] KEYS_LISTEN_TO_AA_CL_NO_NATIVENAVI_MX_598 = { VOICE_RECOGNITION };

    /**
     * The Keys needed to subscribe or unsubscribe on connection changed of CarPlay.
     */
    public static final int[] KEYS_LISTEN_TO_CP = { VOICE_RECOGNITION, PHONE_ANSWER,
        PHONE_HANGUP, RIGHT, LEFT, OK };

    /**
     * The Keys needed to subscribe or unsubscribe on telephone and siri changed of CarPlay.
     * In specification'Sys3_ProSys_SoftwareSystem-Architecture_Specification_Appendix_AQ.xlsx',
     * In "HW Buttons ControlTimingList" chapter.it should add 363 and 376 model.
     * CACAQ-16898 it should add 598 and mx model to support native vr.
     */
    public static final int[] KEYS_LISTEN_TO_CP_TORO_RENEGADE_363_376_598_MX_VR = {VOICE_RECOGNITION};

    /**
     * The Keys needed to subscribe or unsubscribe on connection changed of CarPlay.
     */
    public static final int[] KEYS_LISTEN_TO_CP_DT_HDCC_PHONEANSWER_KEY = { PHONE_ANSWER };

    /**
     * The Keys needed to subscribe or unsubscribe on connection changed of CarPlay.
     */
    public static final int[] KEYS_LISTEN_TO_CP_DT_HDCC_VOICE_RECOGNITION_KEY
            = { VOICE_RECOGNITION };

    /**
     * The Keys needed to subscribe or unsubscribe on connection changed of CarPlay.
     */
    public static final int[] KEYS_LISTEN_TO_CP_TORO_RENEGADE_363_376 = {PHONE_ANSWER,
        PHONE_HANGUP, RIGHT, LEFT, OK};

    /**
     * The Keys needed to subscribe or unsubscribe on connection changed of CarPlay.
     */
    public static final int [] KEYS_LISTEN_TO_CP_598_MX_WITH_NAVI = { PHONE_HANGUP };

    /**
     * The Keys needed to subscribe or unsubscribe on connection changed of CarPlay.
     */
    public static final int[] KEYS_LISTEN_TO_CP_WL = { VOICE_RECOGNITION, PHONE_ANSWER,
        PHONE_HANGUP };

    /**
     * The Keys needed to subscribe or unsubscribe on connection changed of CarPlay.
     */
    public static final int[] KEYS_LISTEN_TO_CP_MX_598 = { VOICE_RECOGNITION, PHONE_HANGUP };

    /**
     * The Keys needed to subscribe or unsubscribe on connection changed of CarPlay.
     */
    public static final int[] KEYS_LISTEN_TO_CP_RENEGADE_5211_WITH_NAVI = {
        PHONE_HANGUP, RIGHT, LEFT, OK };

    /**
     * The Keys needed to subscribe or unsubscribe on connection changed of CarPlay.
     */
    public static final int[] KEYS_LISTEN_TO_CP_RENEGADE_5211 = { VOICE_RECOGNITION,
        PHONE_HANGUP, RIGHT, LEFT, OK };

    /**
     * The Keys needed to subscribe or unsubscribe on telephone start or end of CarPlay.
     */
    public static final int[] KEYS_LISTEN_TO_CP_MX_WL_598_OK = { OK };

    /**
     * The Keys needed to subscribe or unsubscribe on connection changed of CarPlay.
     * DT/HDCC(HDCC include DJ/D2/DD/DP/DF).
     * CACDF-137804:DS is out of Gen4 scope.
     * CACSS-11809 :Subscribe key according to "PNET_PROXI_UNIQUE_CORE_STEERING_WHEEL" is Absent(0x00) or Present(0x01).
     */
    public static final int[] KEYS_LISTEN_TO_CP_HDCC_DT_ABSENT = { PHONE_ANSWER, PHONE_HANGUP, VOICE_RECOGNITION };
    public static final int[] KEYS_LISTEN_TO_CP_HDCC_DT_PRESENT = { PHONE_ANSWER, PHONE_HANGUP };
    public static final int[] KEYS_LISTEN_TO_CP_HDCC_DJ_D2_ABSENT = { VOICE_RECOGNITION, PHONE };

    public static final int[] KEYS_LISTEN_TO_CP_HDCC_DT_ABSENT_VR = { PHONE_ANSWER, PHONE_HANGUP };
    public static final int[] KEYS_LISTEN_TO_CP_HDCC_DT_PRESENT_VR = { PHONE_HANGUP };
    public static final int[] KEYS_LISTEN_TO_CP_HDCC_DJ_D2_ABSENT_VR = { PHONE };

    public static final int[] KEYS_LISTEN_TO_CP_HDCC_DT25 = { PHONE_ANSWER, PHONE_HANGUP };
    public static final int[] KEYS_LISTEN_TO_CP_HDCC_DT25_VR = { PHONE_HANGUP };


    public static final int[] KEYS_LISTEN_TO_AA_HDCC_DT25 = { PHONE_ANSWER };
    /**
     * The Keys needed to subscribe or unsubscribe on connection changed of Android Auto.
     * DT/HDCC(HDCC include DJ/D2/DD/DP/DF).
     */
    public static final int[] KEYS_LISTEN_TO_AA_HDCC_DT_ABSENT = { VOICE_RECOGNITION };
    public static final int[] KEYS_LISTEN_TO_AA_HDCC_DT_PRESENT = { PHONE_ANSWER };

    /**
     * The Keys needed to subscribe or unsubscribe on connection changed of CarPlay.
     */
    public static final int[] KEYS_LISTEN_TO_CP_RU = { PHONE_ANSWER, VOICE_RECOGNITION,
        PHONE_HANGUP };
    public static final int[] KEYS_LISTEN_TO_CP_RU_HAVE_ALEXA = { PHONE_ANSWER, PHONE_HANGUP };

    /**
     * The Keys needed to subscribe or unsubscribe on connection changed of CarLife.
     */
    public static final int[] KEYS_LISTEN_TO_CL = { VOICE_RECOGNITION, RIGHT, LEFT, OK };
    /**
     * The Keys needed to subscribe or unsubscribe on connection changed of CarLife.
     */
    public static final int[] KEYS_LISTEN_TO_CL_MX = { PHONE_ANSWER };

    /**
     * The Keys needed to subscribe or unsubscribe on media changed.
     * Refer to CACAQ-15114 for details.
     */
    public static final int[] KEYS_LISTEN_TO_COMMON = { SEEK_UP, SEEK_DOWN, TUNE_SCROLL, RIGHT, LEFT };

    /**
     * The Keys needed to subscribe or unsubscribe on connection changed durling calling or VR.
     */
    public static final int[] KEYS_LISTEN_TO_VR_OR_CALL = { SEEK_UP, SEEK_DOWN, TUNE_SCROLL,
        MODE_ADVANCE, PRESET};

    /**
     * The Keys needed to subscribe or unsubscribe on connection changed durling calling or VR..
     * For vehicleLineMode that do not need to subscribe to TUNE_SCROLL.
     * Refer to CACAQ-15750 for details.
     */
    public static final int[] KEYS_LISTEN_TO_VR_OR_CALL_WITHOUT_TUNESCROLL = { SEEK_UP, SEEK_DOWN, MODE_ADVANCE,
        PRESET};

    /**
     * The Keys needed to subscribe or unsubscribe on connection changed durling calling or VR for MX WL 598.
     * Refer to CACAQ-15114 for details.
     */
    public static final int[] KEYS_LISTEN_TO_VR_OR_CALL_MX_WL_598 = { SEEK_UP, SEEK_DOWN, TUNE_SCROLL,
        MODE_ADVANCE, PRESET, RIGHT, LEFT };

    /**
     * The Keys needed to subscribe or unsubscribe on DeviceMirroring HMI changed durling screen on.
     */
    public static final int[] KEYS_LISTEN_TO_HMI = { BROWSE_ENTER, TUNE_SCROLL };

    /**
     * The Keys needed to subscribe or unsubscribe on DeviceMirroring HMI changed durling screen on for DS.
     */
    public static final int[] KEYS_LISTEN_TO_HMI_DS = { BROWSE_ENTER, TUNE_SCROLL, BACK };

    /**
     * The Priority of the event shall be ignored to avoid key operation durling calling or VR.
     */
    public static final int PRIORITY_DISCARD = 50;

    /**
     * The Priority of be specified for DeviceMirroringManager to subscribe calling or VR operation.
     */
    public static final int PRIORITY_CONNECTING = 110;

    /**
     * The Priority of be specified for AA/CL to subscribe calling or VR operation.
     */
    public static final int PRIORITY_CONNECTING_AA_CL = 110;

    /**
     * The Priority of be specified for CP to subscribe calling or VR operation.
     */
    public static final int PRIORITY_CONNECTING_CP = 130;

    /**
     * The Prioritys be used to subscribe Keys on media changed.
     */
    public static final int[] PRIORITYS_LISTEN_TO_MEDIA = { PRIORITY_RESIDENT,
        PRIORITY_RESIDENT, PRIORITY_RESIDENT };

    /**
     * The Prioritys be used to subscribe Keys on connection changed of Android Auto.
     */
    public static final int[] PRIORITYS_LISTEN_TO_AAP_TORO_RENEGADE_VR = { PRIORITY_CONNECTING };

    /**
     * The Prioritys be used to subscribe Keys on connection changed of Android Auto.
     */
    public static final int[] PRIORITYS_LISTEN_TO_AAP_TORO_RENEGADE = { PRIORITY_RESIDENT,
        PRIORITY_RESIDENT, PRIORITY_FOREGROUND };

    /**
     * The Prioritys be used to subscribe Keys on media changed.
     * For vehicleLineMode that do not need to subscribe to TUNE_SCROLL.
     * Refer to CACAQ-15750 for details.
     */
    public static final int[] PRIORITYS_LISTEN_TO_MEDIA_WITHOUT_TUNESCROLL = { PRIORITY_RESIDENT,
        PRIORITY_RESIDENT };

    /**
     * The Prioritys be used to subscribe Keys on connection changed of Android Auto.
     */
    public static final int[] PRIORITYS_LISTEN_TO_AAP = { PRIORITY_CONNECTING, PRIORITY_RESIDENT,
        PRIORITY_RESIDENT, PRIORITY_FOREGROUND };

    public static final int[] PRIORITYS_LISTEN_TO_AAP_RU_HAVE_ALEXA = { PRIORITY_RESIDENT,
        PRIORITY_RESIDENT, PRIORITY_FOREGROUND };
    /**
     * The Prioritys be used to subscribe Keys on connection changed of Android Auto.
     */
    public static final int[] PRIORITYS_LISTEN_TO_AAP_WL = { PRIORITY_CONNECTING_AA_CL };

    /**
     * The Prioritys be used to subscribe Keys on connection changed of Android Auto.
     */
    public static final int[] PRIORITYS_LISTEN_TO_AA_CL_NO_NATIVENAVI_MX_598 = { PRIORITY_CONNECTING };

    /**
     * The Prioritys be used to subscribe Keys on connection changed of CarPlay.
     */
    public static final int[] PRIORITYS_LISTEN_TO_CP = { PRIORITY_CONNECTING,
        PRIORITY_CONNECTING, PRIORITY_CONNECTING, PRIORITY_RESIDENT,
        PRIORITY_RESIDENT, PRIORITY_FOREGROUND };

    /**
     * The Prioritys be used to subscribe Keys on connection changed of CarPlay.
     */
    public static final int[] PRIORITYS_LISTEN_TO_CP_WL = { PRIORITY_CONNECTING,
        PRIORITY_CONNECTING_CP, PRIORITY_CONNECTING };

    /**
     * The Prioritys be used to subscribe Keys on connection changed of CarPlay.
     */
    public static final int[] PRIORITYS_LISTEN_TO_CP_MX_598 = { PRIORITY_CONNECTING,
        PRIORITY_CONNECTING };

    /**
     * The Prioritys be used to subscribe Keys on connection changed of CarPlay.
     */
    public static final int[] PRIORITYS_LISTEN_TO_CP_RENEGADE_5211_WITH_NAVI = {
        PRIORITY_CONNECTING, PRIORITY_RESIDENT,
        PRIORITY_RESIDENT, PRIORITY_FOREGROUND };

    /**
     * The Prioritys be used to subscribe Keys on connection changed of CarPlay.
     */
    public static final int[] PRIORITYS_LISTEN_TO_CP_RENEGADE_5211 = { PRIORITY_CONNECTING,
        PRIORITY_CONNECTING, PRIORITY_RESIDENT,
        PRIORITY_RESIDENT, PRIORITY_FOREGROUND };

    /**
     * The Prioritys be used to subscribe Keys on telephone start or end of CarPlay.
     */
    public static final int[] PRIORITYS_LISTEN_TO_CP_MX_WL_598_OK = { PRIORITY_FOREGROUND };

    /**
     * The Prioritys be used to subscribe Keys on telephone or siri changed of CarPlay.
     */
    public static final int[] PRIORITYS_LISTEN_TO_CP_TORO_RENEGADE_363_376_598_MX_VR = {
        PRIORITY_CONNECTING};

    /**
     * The Prioritys be used to subscribe Keys on telephone or siri changed of CarPlay.
     */
    public static final int[] PRIORITYS_LISTEN_TO_CP_DT_HDCC_ALEXA = {
        PRIORITY_CONNECTING};

    /**
     * The Prioritys be used to subscribe Keys on connection changed of CarPlay.
     */
    public static final int[] PRIORITYS_LISTEN_TO_CP_TORO_RENEGADE_363_376 = {
        PRIORITY_CONNECTING_CP, PRIORITY_CONNECTING, PRIORITY_RESIDENT,
        PRIORITY_RESIDENT, PRIORITY_FOREGROUND };

    /**
     * The Prioritys be used to subscribe Keys on connection changed of CarPlay.
     */
    public static final int[] PRIORITYS_LISTEN_TO_CP_598_MX_WITH_NAVI = {
        PRIORITY_CONNECTING };

    /**
     * The Prioritys be used to subscribe Keys on connection changed of CarLife.
     */
    public static final int[] PRIORITYS_LISTEN_TO_CL = { PRIORITY_CONNECTING, PRIORITY_RESIDENT,
        PRIORITY_RESIDENT, PRIORITY_FOREGROUND };

    /**
     * The Prioritys be used to subscribe Keys on connection changed of CarLife.
     */
    public static final int[] PRIORITYS_LISTEN_TO_CL_MX = { PRIORITY_CONNECTING_AA_CL };

    /**
     * The Prioritys be used to subscribe Keys on VR or call changed.
     */
    public static final int[] PRIORITYS_LISTEN_TO_VR_OR_CALL = { PRIORITY_INTERRUPT,
        PRIORITY_INTERRUPT, PRIORITY_DISCARD, PRIORITY_INTERRUPT, PRIORITY_INTERRUPT};

    /**
     * The Prioritys be used to subscribe Keys on VR or call changed.
     * For vehicleLineMode that do not need to subscribe to TUNE_SCROLL.
     * Refer to CACAQ-15750 for details.
     */
    public static final int[] PRIORITYS_LISTEN_TO_VR_OR_CALL_WITHOUE_TUNESCROLL = { PRIORITY_INTERRUPT,
        PRIORITY_INTERRUPT, PRIORITY_INTERRUPT, PRIORITY_INTERRUPT};

    /**
     * The Prioritys be used to subscribe Keys on VR or call changed for MX WL 598.
     * Refer to CACAQ-15114 for details.
     */
    public static final int[] PRIORITYS_LISTEN_TO_VR_OR_CALL_MX_WL_598 = { PRIORITY_INTERRUPT,
        PRIORITY_INTERRUPT, PRIORITY_DISCARD, PRIORITY_INTERRUPT, PRIORITY_INTERRUPT,
        PRIORITY_FOREGROUND, PRIORITY_FOREGROUND };

    /**
     * The Prioritys be used to subscribe Keys on connection changed of CarPlay.
     * HDCC include DJ/D2/DD/DP/DF.
     * CACDF-137804:DS is out of Gen4 scope.
     */
    public static final int[] PRIORITYS_LISTEN_TO_CP_HDCC_DT_ABSENT = { PRIORITY_CONNECTING, PRIORITY_CONNECTING,
        PRIORITY_CONNECTING };
    public static final int[] PRIORITYS_LISTEN_TO_CP_HDCC_DT_PRESENT = { PRIORITY_CONNECTING,
        PRIORITY_CONNECTING };
    public static final int[] PRIORITYS_LISTEN_TO_CP_HDCC_DJ_D2_ABSENT = { PRIORITY_CONNECTING,
        PRIORITY_CONNECTING };

    public static final int[] PRIORITYS_LISTEN_TO_CP_HDCC_DT_ABSENT_VR = { PRIORITY_CONNECTING,
        PRIORITY_CONNECTING };
    public static final int[] PRIORITYS_LISTEN_TO_CP_HDCC_DT_PRESENT_VR = { PRIORITY_CONNECTING };
    public static final int[] PRIORITYS_LISTEN_TO_CP_HDCC_DJ_D2_ABSENT_VR = { PRIORITY_CONNECTING };

    public static final int[] PRIORITYS_LISTEN_TO_CP_HDCC_DT25 = { PRIORITY_CONNECTING, PRIORITY_CONNECTING };
    public static final int[] PRIORITYS_LISTEN_TO_CP_HDCC_DT25_VR = { PRIORITY_CONNECTING };

    public static final int[] PRIORITYS_LISTEN_TO_AA_HDCC_DT25 = { PRIORITY_CONNECTING };

    /*
     * The Prioritys be used to subscribe Keys on connection changed of Android Auto.
     * HDCC include DJ/D2/DD/DP/DF.
     */
    public static final int[] PRIORITYS_LISTEN_TO_AA_HDCC_DT_ABSENT = { PRIORITY_CONNECTING };
    public static final int[] PRIORITYS_LISTEN_TO_AA_HDCC_DT_PRESENT = { PRIORITY_CONNECTING };

    /**
     * The Prioritys be used to subscribe Keys on connection changed of CarPlay.
     */
    public static final int[] PRIORITYS_LISTEN_TO_CP_RU = { PRIORITY_CONNECTING,
        PRIORITY_CONNECTING, PRIORITY_CONNECTING };
    public static final int[] PRIORITYS_LISTEN_TO_CP_RU_HAVE_ALEXA = { PRIORITY_CONNECTING,
        PRIORITY_CONNECTING };

    /**
     * The Prioritys be used to subscribe Keys on media changed.
     */
    public static final int[] PRIORITYS_LISTEN_TO_COMMON = { PRIORITY_RESIDENT,
        PRIORITY_RESIDENT, PRIORITY_RESIDENT , PRIORITY_RESIDENT, PRIORITY_RESIDENT };

    /**
     * The Prioritys be used to subscribe Keys on DeviceMirroring HMI changed durling screen on.
     */
    public static final int[] PRIORITYS_LISTEN_TO_HMI = { PRIORITY_FOREGROUND,
        PRIORITY_FOREGROUND };

    /**
     * The Prioritys be used to subscribe Keys on DeviceMirroring HMI changed durling screen on for DS.
     */
    public static final int[] PRIORITYS_LISTEN_TO_HMI_DS = { PRIORITY_FOREGROUND,
        PRIORITY_FOREGROUND, PRIORITY_FOREGROUND };

    /**
     * The Keys needed to subscribe or unsubscribe on tune_scroll.
     */
    public static final int[] KEYS_LISTEN_TO_SCROLL = { TUNE_SCROLL };

    /**
     * The Prioritys be used to subscribe Keys to tune_scroll.
     */
    public static final int[] PRIORITYS_LISTEN_TO_SCROLL = { PRIORITY_RESIDENT };


    static {
        mHmiKeysList.add(BROWSE_ENTER);
        mHmiKeysList.add(TUNE_SCROLL);

        mVrKeysList.add(SEEK_UP);
        mVrKeysList.add(SEEK_DOWN);
        mVrKeysList.add(MODE_ADVANCE);
        mVrKeysList.add(PRESET);
    }

    private Object mLock = new Object();

    private Set<Integer> mKeySet  = new HashSet<Integer>();

    /**
     * Get the method of the singleton object. For thread safety, so it needs to be synchronized.
     *
     * @param context
     *         context
     *
     * @return HardKeyManager
     */
    public static synchronized HardKeyManager getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new HardKeyManager(context);
        }
        return mInstance;
    }

    private void bindService() {
        if (DEBUG) {
            LogUtil.info(TAG, "Start to bind ExternalInputKey service");
        }
        mHandler.sendEmptyMessage(BIND_EXTERNAL_INPUT_KEY_SERVICE);
    }

    private IBinder getBinder(String name) {
        IBinder binder = null;
        try {
            binder = ExtSrvManager.getInstance().getService(name);
        } catch (Exception ex) {
            if (DEBUG) {
                ex.printStackTrace();
                LogUtil.info(TAG, "Get " + name + "binder failed!");
            }
        }
        return binder;
    }

    class HardKeyHandler extends Handler {

        public HardKeyHandler(Looper looper) {
            super(looper);
        }

        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case BIND_EXTERNAL_INPUT_KEY_SERVICE:
                    if (mExternalInputKeyManager == null) {
                        IBinder binder = getBinder(Const.EXTERNAL_INPUT_KEY_SERVICE);
                        if (DEBUG) {
                            LogUtil.info(TAG, "ExternalInputKeyService iBinder : " + binder);
                        }
                        if (binder != null) {
                            ExternalInputKeyManager.setBinder(binder);
                            mExternalInputKeyManager = ExternalInputKeyManager.getInstance();
                        }
                    }
                    if (mExternalInputKeyManager == null) {
                        mHandler.sendEmptyMessageDelayed(
                                BIND_EXTERNAL_INPUT_KEY_SERVICE, RETRY_TIME);
                    }
                    break;
                case MSG_SUBSCRIBE_KEYS:
                    synchronized (mLock) {
                        SomeArgs args = (SomeArgs) msg.obj;
                        int[] keys = (int[]) args.arg1;
                        int[] prioritys = (int[]) args.arg2;
                        LogUtil.info(TAG,"subscribe Keys: " + Arrays.toString(keys)
                                + ", prioritys: " + Arrays.toString(prioritys));
                        if (null == mExternalInputKeyManager || null == keys
                            || keys.length != prioritys.length) {
                            LogUtil.info(TAG,"subscribe Keys Illegal parameters or null.");
                            return;
                        }
                        if (KEYS_LISTEN_TO_MEDIA == keys
                                || KEYS_LISTEN_TO_COMMON == keys
                                || KEYS_LISTEN_TO_MEDIA_WITHOUT_TUNESCROLL == keys) {
                            mIsMediaFocused = true;
                        } else if (KEYS_LISTEN_TO_VR_OR_CALL == keys
                                || KEYS_LISTEN_TO_VR_OR_CALL_MX_WL_598 == keys
                                || KEYS_LISTEN_TO_VR_OR_CALL_WITHOUT_TUNESCROLL == keys) {
                            mIsVrSubscribed = true;
                        }
                        KeyPriorityPair priorityPair = null;
                        for (int i = 0; i < keys.length; i++) {
                            if (TUNE_SCROLL == keys[i] && (PRIORITY_RESIDENT == prioritys[i]
                                || PRIORITY_DISCARD == prioritys[i])
                                    && mIsProjectionSubscribed) {
                                LogUtil.info(TAG,"Do not subscribe due to others occupied,"
                                    + " keys[i]:" + keys[i] + " prioritys[i]:" + prioritys[i]);
                                continue;
                            }
                            if (mKeySet.contains(keys[i])) {
                                LogUtil.info(TAG,"Key has subscribed! key:" + keys[i]);
                                mExternalInputKeyManager
                                    .unsubscribeKeyPress(keys[i], mExternalInputKeyServiceListener);
                            }
                            priorityPair = new KeyPriorityPair();
                            priorityPair.setKeyCode(keys[i]);
                            priorityPair.setKeyPrio(prioritys[i]);
                            try {
                                int count = 0;
                                while (count < SUBSCRIBE_KEY_COUNT) {
                                    int result = mExternalInputKeyManager.subscribeKeyPress(priorityPair,
                                        mExternalInputKeyServiceListener);
                                    LogUtil.info(TAG,"subscribeKeyPress result:" + result + " count:" + count);
                                    if (result == SUCCESS) {
                                        break;
                                    }
                                    count++;
                                    SystemClock.sleep(SUBSCRIBE_KEY_TIME);
                                }
                            } catch (Exception ex) {
                                LogUtil.error(TAG,"subscribeKeyPress Failed");
                            }
                            mKeySet.add(keys[i]);
                        }
                        LogUtil.info(TAG,"subscribe Keys end");
                    }
                    break;
                case MSG_UNSUBSCRIBE_KEYS:
                    synchronized (mLock) {
                        SomeArgs args = (SomeArgs) msg.obj;
                        int[] keys = (int[]) args.arg1;
                        LogUtil.info(TAG,"unsubscribe Keys: " + Arrays.toString(keys));
                        if (null == mExternalInputKeyManager || null == keys) {
                            LogUtil.info(TAG,"ExternalInputKeyManager is null.");
                            return;
                        }
                        if (KEYS_LISTEN_TO_MEDIA == keys
                                || KEYS_LISTEN_TO_COMMON == keys
                                || KEYS_LISTEN_TO_MEDIA_WITHOUT_TUNESCROLL == keys) {
                            mIsMediaFocused = false;
                        } else if (KEYS_LISTEN_TO_VR_OR_CALL == keys
                                || KEYS_LISTEN_TO_VR_OR_CALL_MX_WL_598 == keys
                                || KEYS_LISTEN_TO_VR_OR_CALL_WITHOUT_TUNESCROLL == keys) {
                            mIsVrSubscribed = false;
                        }
                        for (int keyCode : keys) {
                            if (!mKeySet.contains(keyCode)) {
                                LogUtil.info(TAG,"Key has unsubscribed! key:" + keyCode);
                                continue;
                            }
                            if ((mIsProjectionSubscribed
                                    && mHmiKeysList.contains(keyCode))
                                || (mIsVrSubscribed
                                    && mVrKeysList.contains(keyCode))) {
                                LogUtil.info(TAG,"Do not unsubscribe due to others occupied,"
                                    + " keyCode:" + keyCode);
                                continue;
                            }
                            try {
                                mExternalInputKeyManager.unsubscribeKeyPress(keyCode,
                                    mExternalInputKeyServiceListener);
                            } catch (Exception ex) {
                                LogUtil.error(TAG,"unsubscribeKeyPress Failed");
                            }
                            if (mIsVrSubscribed && keyCode == TUNE_SCROLL) {
                                try {
                                    KeyPriorityPair pair = new KeyPriorityPair();
                                    pair.setKeyCode(keyCode);
                                    pair.setKeyPrio(PRIORITY_DISCARD);
                                    mExternalInputKeyManager.subscribeKeyPress(pair,
                                        mExternalInputKeyServiceListener);
                                    LogUtil.info(TAG,"unsubscribeKeyPress, resubscribeKey TUNE_SCROLL");
                                } catch (Exception ex) {
                                    LogUtil.error(TAG,"subscribeKeyPress Failed");
                                }
                            } else {
                                mKeySet.remove(keyCode);
                            }
                        }
                        LogUtil.info(TAG,"unsubscribe Keys end");
                    }
                    break;
                case MSG_UPDATE_SCREEN:
                    boolean screenOn = (msg.arg1 == BOOLEAN_TRUE);
                    synchronized (mLock) {
                        LogUtil.info(TAG,"updateSreenState " + screenOn);
                        mIsSreenOn = screenOn;
                        updateChangeFocusLocked();
                    }
                    break;
                case MSG_PROJECTION_RESUME:
                    boolean resume = (msg.arg1 == BOOLEAN_TRUE);
                    synchronized (mLock) {
                        LogUtil.info(TAG,"updateProjectionResume " + resume);
                        mIsOnResume = resume;
                        updateChangeFocusLocked();
                    }
                    break;
                case MSG_CHANGE_FOCUS:
                    synchronized (mLock) {
                        if (mIsOnResume && mIsSreenOn && !mIsProjectionSubscribed) {
                            mIsProjectionSubscribed = true;
                            if (!VehicleDataProvider.getInstance(mContext).checkIsNotSubscribeTuneScrollKey()) {
                                if (VehicleDataProvider.getInstance(mContext).checkIsSubscribeBackKey()) {
                                    subscribeKeys(KEYS_LISTEN_TO_HMI_DS, PRIORITYS_LISTEN_TO_HMI_DS);
                                } else {
                                    subscribeKeys(KEYS_LISTEN_TO_HMI, PRIORITYS_LISTEN_TO_HMI);
                                }
                            }
                        } else if ((!mIsOnResume || !mIsSreenOn) && mIsProjectionSubscribed) {
                            mIsProjectionSubscribed = false;
                            if (!VehicleDataProvider.getInstance(mContext).checkIsNotSubscribeTuneScrollKey()) {
                                if (VehicleDataProvider.getInstance(mContext).checkIsSubscribeBackKey()) {
                                    unsubscribeKeys(KEYS_LISTEN_TO_HMI_DS);
                                } else {
                                    unsubscribeKeys(KEYS_LISTEN_TO_HMI);
                                }
                                if (mIsMediaFocused) {
                                    subscribeKeys(KEYS_LISTEN_TO_SCROLL, PRIORITYS_LISTEN_TO_SCROLL);
                                }
                            }
                        }
                    }
                    break;
                default:
                    break;
            }
        }

    };

    /**
     * The method of update Sreen State.
     *
     * @param screenOn is screen on.
     */
    public void updateSreenState(boolean screenOn) {
        Message msg = mHandler.obtainMessage(MSG_UPDATE_SCREEN,
                screenOn ? BOOLEAN_TRUE : BOOLEAN_FAISE, 0);
        mHandler.sendMessage(msg);

    }

    /**
     * The method of update projection resume.
     *
     * @param resume projection is resume.
     */

    public void updateProjectionResume(boolean resume) {
        Message msg = mHandler.obtainMessage(MSG_PROJECTION_RESUME,
                resume ? BOOLEAN_TRUE : BOOLEAN_FAISE, 0);
        mHandler.sendMessage(msg);

    }

    /**
     * The method of unsubscribe Keys for HMI.
     *
     * @param keys needed to unsubscribe.
     */
    private void updateChangeFocusLocked() {
        mHandler.sendEmptyMessage(MSG_CHANGE_FOCUS);
    }

    /**
     * The method of subscribe Keys when SmartProjection connected.
     *
     * @param linkDevice  needed to subscribe device.
     */
    public void subscribeSmartProjectionKeys(DeviceMirrorDevice linkDevice) {
        String vehicleMode = VehicleDataProvider.getInstance(mContext).getVehicleMode();
        String vehicleYear = VehicleDataProvider.getInstance(mContext).getYear();
        boolean isHasNativeNaviPresent = VehicleDataProvider.getInstance(mContext).isNativeVrPresent();
        LogUtil.info(TAG, "subscribeSmartProjectionKeys vehicleMode:" + vehicleMode
            + " vehicleYear " + vehicleYear
            + " isHasNativeNaviPresent " + isHasNativeNaviPresent);
        int[] keysActivated = null;
        int[] prioritys = null;
        int mediaState = 0;
        if (linkDevice != null) {
            // CACDF-88870/CACDF-87809 For 598 model, NativeVr may be not supported.
            // CACAQ-16898 for MX model group, NativeVr is supported in M1 model.
            // So check whether support NativeVr only by PROXI:NAV_Presence in MX model group.
            // CACDF-17763 the 5211 model only has hyblid button(PhoneAnswer+VR key) too.
            // For 598/mx without nativeVr,the button is hyblid button,
            // the vr key(8) should be subscribed only.
            if (vehicleMode != null && vehicleMode.equals(VehicleConst.WL)) {
                if (linkDevice.isAapMode()) {
                    keysActivated = KEYS_LISTEN_TO_AAP_WL;
                    prioritys = PRIORITYS_LISTEN_TO_AAP_WL;
                    mediaState = AbsNotificationController.STATUS_CONNECTION_AAP;
                } else if (linkDevice.isCarPlayMode()) {
                    keysActivated = KEYS_LISTEN_TO_CP_WL;
                    prioritys = PRIORITYS_LISTEN_TO_CP_WL;
                    mediaState = AbsNotificationController.STATUS_CONNECTION_CP;
                } else if (linkDevice.isCarLifeMode()) {
                    keysActivated = KEYS_LISTEN_TO_CL_MX;
                    prioritys = PRIORITYS_LISTEN_TO_CL_MX;
                    mediaState = AbsNotificationController.STATUS_CONNECTION_CARLIFE;
                }
            } else if (vehicleMode != null && (vehicleMode.equals(VehicleConst.MX)
                || vehicleMode.equals(VehicleConst.DUV_598))
                && !isHasNativeNaviPresent) {
                if (linkDevice.isAapMode()) {
                    keysActivated = KEYS_LISTEN_TO_AA_CL_NO_NATIVENAVI_MX_598;
                    prioritys = PRIORITYS_LISTEN_TO_AA_CL_NO_NATIVENAVI_MX_598;
                    mediaState = AbsNotificationController.STATUS_CONNECTION_AAP;
                } else if (linkDevice.isCarPlayMode()) {
                    keysActivated = KEYS_LISTEN_TO_CP_MX_598;
                    prioritys = PRIORITYS_LISTEN_TO_CP_MX_598;
                    mediaState = AbsNotificationController.STATUS_CONNECTION_CP;
                } else if (linkDevice.isCarLifeMode()) {
                    keysActivated = KEYS_LISTEN_TO_AA_CL_NO_NATIVENAVI_MX_598;
                    prioritys = PRIORITYS_LISTEN_TO_AA_CL_NO_NATIVENAVI_MX_598;
                    mediaState = AbsNotificationController.STATUS_CONNECTION_CARLIFE;
                }
            } else if (vehicleMode != null && (vehicleMode.equals(VehicleConst.RENEGADE_521)
                && (Integer.parseInt(vehicleYear) >= VehicleConst.VEHICLE_YEAR_2022))
                && isHasNativeNaviPresent) {
                if (linkDevice.isAapMode()) {
                    keysActivated = KEYS_LISTEN_TO_AAP_TORO_RENEGADE;
                    prioritys = PRIORITYS_LISTEN_TO_AAP_TORO_RENEGADE;
                    mediaState = AbsNotificationController.STATUS_CONNECTION_AAP;
                } else if (linkDevice.isCarPlayMode()) {
                    keysActivated = KEYS_LISTEN_TO_CP_RENEGADE_5211_WITH_NAVI;
                    prioritys = PRIORITYS_LISTEN_TO_CP_RENEGADE_5211_WITH_NAVI;
                    mediaState = AbsNotificationController.STATUS_CONNECTION_CP;
                } else if (linkDevice.isCarLifeMode()) {
                    keysActivated = KEYS_LISTEN_TO_CL;
                    prioritys = PRIORITYS_LISTEN_TO_CL;
                    mediaState = AbsNotificationController.STATUS_CONNECTION_CARLIFE;
                }
            } else if (vehicleMode != null && (vehicleMode.equals(VehicleConst.RENEGADE_521)
                && (Integer.parseInt(vehicleYear) >= VehicleConst.VEHICLE_YEAR_2022))
                && !isHasNativeNaviPresent) {
                if (linkDevice.isAapMode()) {
                    keysActivated = KEYS_LISTEN_TO_AAP;
                    prioritys = PRIORITYS_LISTEN_TO_AAP;
                    mediaState = AbsNotificationController.STATUS_CONNECTION_AAP;
                } else if (linkDevice.isCarPlayMode()) {
                    keysActivated = KEYS_LISTEN_TO_CP_RENEGADE_5211;
                    prioritys = PRIORITYS_LISTEN_TO_CP_RENEGADE_5211;
                    mediaState = AbsNotificationController.STATUS_CONNECTION_CP;
                } else if (linkDevice.isCarLifeMode()) {
                    keysActivated = KEYS_LISTEN_TO_CL;
                    prioritys = PRIORITYS_LISTEN_TO_CL;
                    mediaState = AbsNotificationController.STATUS_CONNECTION_CARLIFE;
                }
            } else if (vehicleMode != null && (vehicleMode.equals(VehicleConst.TORO_226)
                || vehicleMode.equals(VehicleConst.RENEGADE_521)
                || vehicleMode.equals(VehicleConst.ARGOX_363)
                || vehicleMode.equals(VehicleConst.BUV_376))
                && isHasNativeNaviPresent) {
                if (linkDevice.isAapMode()) {
                    keysActivated = KEYS_LISTEN_TO_AAP_TORO_RENEGADE;
                    prioritys = PRIORITYS_LISTEN_TO_AAP_TORO_RENEGADE;
                    mediaState = AbsNotificationController.STATUS_CONNECTION_AAP;
                } else if (linkDevice.isCarPlayMode()) {
                    keysActivated = KEYS_LISTEN_TO_CP_TORO_RENEGADE_363_376;
                    prioritys = PRIORITYS_LISTEN_TO_CP_TORO_RENEGADE_363_376;
                    mediaState = AbsNotificationController.STATUS_CONNECTION_CP;
                } else if (linkDevice.isCarLifeMode()) {
                    keysActivated = KEYS_LISTEN_TO_CL;
                    prioritys = PRIORITYS_LISTEN_TO_CL;
                    mediaState = AbsNotificationController.STATUS_CONNECTION_CARLIFE;
                }
            } else if (vehicleMode != null && (vehicleMode.equals(VehicleConst.DUV_598)
                || vehicleMode.equals(VehicleConst.MX))
                && isHasNativeNaviPresent) {
                if (linkDevice.isAapMode()) {
                    // No need to subscribe key.
                    mediaState = AbsNotificationController.STATUS_CONNECTION_AAP;
                } else if (linkDevice.isCarPlayMode()) {
                    keysActivated = KEYS_LISTEN_TO_CP_598_MX_WITH_NAVI;
                    prioritys = PRIORITYS_LISTEN_TO_CP_598_MX_WITH_NAVI;
                    mediaState = AbsNotificationController.STATUS_CONNECTION_CP;
                } else if (linkDevice.isCarLifeMode()) {
                    // No need to subscribe key.
                    mediaState = AbsNotificationController.STATUS_CONNECTION_CARLIFE;
                }
            } else if ((vehicleMode != null) && (vehicleMode.equals(VehicleConst.DJ)
                || vehicleMode.equals(VehicleConst.D2)
                || vehicleMode.equals(VehicleConst.DD)
                || vehicleMode.equals(VehicleConst.DP)
                || vehicleMode.equals(VehicleConst.DF)
                || vehicleMode.equals(VehicleConst.DT))) {
                int isUniqueCoreSteeringWheel
                    = VehicleDataProvider.getInstance(mContext).getUniqueCoreSteeringWheelStatus();
                if (linkDevice.isAapMode()) {
                    mediaState = AbsNotificationController.STATUS_CONNECTION_AAP;
                    if (!isHasNativeNaviPresent) {
                        if (isUniqueCoreSteeringWheel == VehicleConst.ABSENT) {
                            keysActivated = KEYS_LISTEN_TO_AA_HDCC_DT_ABSENT;
                            prioritys = PRIORITYS_LISTEN_TO_AA_HDCC_DT_ABSENT;
                        } else if (isUniqueCoreSteeringWheel == VehicleConst.PRESENT) {
                            keysActivated = KEYS_LISTEN_TO_AA_HDCC_DT_PRESENT;
                            prioritys = PRIORITYS_LISTEN_TO_AA_HDCC_DT_PRESENT;
                        }
                    } else {
                        LogUtil.info(TAG, "have nativeVR, subscribed when in VR start");
                    }
                } else if (linkDevice.isCarPlayMode()) {
                    if (!isHasNativeNaviPresent) {
                        if (isUniqueCoreSteeringWheel == VehicleConst.ABSENT) {
                            LogUtil.info(TAG, "HDCC_DT_ABSENT subscribe!!!");
                            if (!vehicleMode.equals(VehicleConst.DT)) {
                                keysActivated = KEYS_LISTEN_TO_CP_HDCC_DJ_D2_ABSENT;
                                prioritys = PRIORITYS_LISTEN_TO_CP_HDCC_DJ_D2_ABSENT;
                            } else {
                                keysActivated = KEYS_LISTEN_TO_CP_HDCC_DT_ABSENT;
                                prioritys = PRIORITYS_LISTEN_TO_CP_HDCC_DT_ABSENT;
                            }
                            mediaState = AbsNotificationController.STATUS_CONNECTION_CP;
                        } else if (isUniqueCoreSteeringWheel == VehicleConst.PRESENT) {
                            LogUtil.info(TAG, "HDCC_DT_PRESENT subscribe!!!");
                            keysActivated = KEYS_LISTEN_TO_CP_HDCC_DT_PRESENT;
                            prioritys = PRIORITYS_LISTEN_TO_CP_HDCC_DT_PRESENT;
                            mediaState = AbsNotificationController.STATUS_CONNECTION_CP;
                        }
                    } else {
                        LogUtil.info(TAG, "have nativeVR");
                        if (isUniqueCoreSteeringWheel == VehicleConst.ABSENT) {
                            LogUtil.info(TAG, "HDCC_DT_ABSENT subscribe!!!");
                            if (!vehicleMode.equals(VehicleConst.DT)) {
                                keysActivated = KEYS_LISTEN_TO_CP_HDCC_DJ_D2_ABSENT_VR;
                                prioritys = PRIORITYS_LISTEN_TO_CP_HDCC_DJ_D2_ABSENT_VR;
                            } else {
                                keysActivated = KEYS_LISTEN_TO_CP_HDCC_DT_ABSENT_VR;
                                prioritys = PRIORITYS_LISTEN_TO_CP_HDCC_DT_ABSENT_VR;
                            }
                            mediaState = AbsNotificationController.STATUS_CONNECTION_CP;
                        } else if (isUniqueCoreSteeringWheel == VehicleConst.PRESENT) {
                            LogUtil.info(TAG, "HDCC_DT_PRESENT subscribe!!!");
                            keysActivated = KEYS_LISTEN_TO_CP_HDCC_DT_PRESENT_VR;
                            prioritys = PRIORITYS_LISTEN_TO_CP_HDCC_DT_PRESENT_VR;
                            mediaState = AbsNotificationController.STATUS_CONNECTION_CP;
                        }
                    }
                }
            } else if ((vehicleMode != null) && vehicleMode.equals(VehicleConst.PROMASTER_637)
                && linkDevice.isCarPlayMode()) {
                keysActivated = KEYS_LISTEN_TO_CP_RU;
                prioritys = PRIORITYS_LISTEN_TO_CP_RU;
                mediaState = AbsNotificationController.STATUS_CONNECTION_CP;
            } else if ((vehicleMode != null) && vehicleMode.equals(VehicleConst.RU)
                    && linkDevice.isCarPlayMode()) {
                if (!isHasNativeNaviPresent) {
                    keysActivated = KEYS_LISTEN_TO_CP_RU;
                    prioritys = PRIORITYS_LISTEN_TO_CP_RU;
                } else {
                    keysActivated = KEYS_LISTEN_TO_CP_RU_HAVE_ALEXA;
                    prioritys = PRIORITYS_LISTEN_TO_CP_RU_HAVE_ALEXA;
                }
                mediaState = AbsNotificationController.STATUS_CONNECTION_CP;
            } else if ((vehicleMode != null) && vehicleMode.equals(VehicleConst.RU)
                    && linkDevice.isAapMode()) {
                if (isHasNativeNaviPresent) {
                    keysActivated = KEYS_LISTEN_TO_AAP_RU_HAVE_ALEXA;
                    prioritys = PRIORITYS_LISTEN_TO_AAP_RU_HAVE_ALEXA;
                } else {
                    keysActivated = KEYS_LISTEN_TO_AAP;
                    prioritys = PRIORITYS_LISTEN_TO_AAP;
                }
                mediaState = AbsNotificationController.STATUS_CONNECTION_AAP;
            } else if ((vehicleMode != null) && (vehicleMode.equals(VehicleConst.DT25))) {
                if (linkDevice.isAapMode()) {
                    mediaState = AbsNotificationController.STATUS_CONNECTION_AAP;
                    if (!isHasNativeNaviPresent) {
                        LogUtil.info(TAG, "HDCC_DT25 no naitve vr subscribe!!!");
                        keysActivated = KEYS_LISTEN_TO_AA_HDCC_DT25;
                        prioritys = PRIORITYS_LISTEN_TO_AA_HDCC_DT25;
                    } else {
                        LogUtil.info(TAG, "HDCC_DT25 have nativeVR,subscribed when in VR start");
                    }
                } else if (linkDevice.isCarPlayMode()) {
                    if (!isHasNativeNaviPresent) {
                        LogUtil.info(TAG, "HDCC_DT25 no naitve vr subscribe!!!");
                        keysActivated = KEYS_LISTEN_TO_CP_HDCC_DT25;
                        prioritys = PRIORITYS_LISTEN_TO_CP_HDCC_DT25;
                        mediaState = AbsNotificationController.STATUS_CONNECTION_CP;
                    } else {
                        LogUtil.info(TAG, "HDCC_DT25 have nativeVR");
                        keysActivated = KEYS_LISTEN_TO_CP_HDCC_DT25_VR;
                        prioritys = PRIORITYS_LISTEN_TO_CP_HDCC_DT25_VR;
                        mediaState = AbsNotificationController.STATUS_CONNECTION_CP;
                    }
                }
            } else {
                if (linkDevice.isAapMode()) {
                    keysActivated = KEYS_LISTEN_TO_AAP;
                    prioritys = PRIORITYS_LISTEN_TO_AAP;
                    mediaState = AbsNotificationController.STATUS_CONNECTION_AAP;
                } else if (linkDevice.isCarPlayMode()) {
                    keysActivated = KEYS_LISTEN_TO_CP;
                    prioritys = PRIORITYS_LISTEN_TO_CP;
                    mediaState = AbsNotificationController.STATUS_CONNECTION_CP;
                } else if (linkDevice.isCarLifeMode()) {
                    keysActivated = KEYS_LISTEN_TO_CL;
                    prioritys = PRIORITYS_LISTEN_TO_CL;
                    mediaState = AbsNotificationController.STATUS_CONNECTION_CARLIFE;
                }
            }
            LogUtil.info(TAG, "subscribeSmartProjectionKeys keysActivated:" + Arrays.toString(keysActivated)
                + " prioritys:" + Arrays.toString(prioritys));
            subscribeKeys(keysActivated, prioritys);
            NotificationManager.getInstance(mContext)
                    .updateManufacturerInfo(mediaState);
        }
    }

     /**
      * The method of unsubscribe Keys when SmartProjection connected.
      *
      * @param linkDevice  needed to subscribe device.
      */
    public void unsubscribeSmartProjectionKeys(DeviceMirrorDevice linkDevice) {
        String vehicleMode = VehicleDataProvider.getInstance(mContext).getVehicleMode();
        String vehicleYear = VehicleDataProvider.getInstance(mContext).getYear();
        boolean isHasNativeNaviPresent = VehicleDataProvider.getInstance(mContext).isNativeVrPresent();
        LogUtil.info(TAG, "unsubscribeSmartProjectionKeys vehicleMode:" + vehicleMode
            + " vehicleYear " + vehicleYear
            + " isHasNativeNaviPresent " + isHasNativeNaviPresent);
        int[] keysActivated = null;
        if (linkDevice != null) {
            if (vehicleMode != null && vehicleMode.equals(VehicleConst.WL)) {
                if (linkDevice.isAapMode()) {
                    keysActivated = KEYS_LISTEN_TO_AAP_WL;
                } else if (linkDevice.isCarPlayMode()) {
                    keysActivated = KEYS_LISTEN_TO_CP_WL;
                } else if (linkDevice.isCarLifeMode()) {
                    keysActivated = KEYS_LISTEN_TO_CL_MX;
                }
            } else if (vehicleMode != null && (vehicleMode.equals(VehicleConst.MX)
                || vehicleMode.equals(VehicleConst.DUV_598))
                && !isHasNativeNaviPresent) {
                if (linkDevice.isAapMode()) {
                    keysActivated = KEYS_LISTEN_TO_AA_CL_NO_NATIVENAVI_MX_598;
                } else if (linkDevice.isCarPlayMode()) {
                    keysActivated = KEYS_LISTEN_TO_CP_MX_598;
                } else if (linkDevice.isCarLifeMode()) {
                    keysActivated = KEYS_LISTEN_TO_AA_CL_NO_NATIVENAVI_MX_598;
                }
            } else if (vehicleMode != null && (vehicleMode.equals(VehicleConst.RENEGADE_521)
                && (Integer.parseInt(vehicleYear) >= VehicleConst.VEHICLE_YEAR_2022))
                && isHasNativeNaviPresent) {
                if (linkDevice.isAapMode()) {
                    keysActivated = KEYS_LISTEN_TO_AAP_TORO_RENEGADE;
                } else if (linkDevice.isCarPlayMode()) {
                    keysActivated = KEYS_LISTEN_TO_CP_RENEGADE_5211_WITH_NAVI;
                } else if (linkDevice.isCarLifeMode()) {
                    keysActivated = KEYS_LISTEN_TO_CL;
                }
            } else if (vehicleMode != null && (vehicleMode.equals(VehicleConst.RENEGADE_521)
                && (Integer.parseInt(vehicleYear) >= VehicleConst.VEHICLE_YEAR_2022))
                && !isHasNativeNaviPresent) {
                if (linkDevice.isAapMode()) {
                    keysActivated = KEYS_LISTEN_TO_AAP;
                } else if (linkDevice.isCarPlayMode()) {
                    keysActivated = KEYS_LISTEN_TO_CP_RENEGADE_5211;
                } else if (linkDevice.isCarLifeMode()) {
                    keysActivated = KEYS_LISTEN_TO_CL;
                }
            } else if (vehicleMode != null && (vehicleMode.equals(VehicleConst.TORO_226)
                || vehicleMode.equals(VehicleConst.RENEGADE_521)
                || vehicleMode.equals(VehicleConst.ARGOX_363)
                || vehicleMode.equals(VehicleConst.BUV_376))
                && isHasNativeNaviPresent) {
                if (linkDevice.isAapMode()) {
                    keysActivated = KEYS_LISTEN_TO_AAP_TORO_RENEGADE;
                } else if (linkDevice.isCarPlayMode()) {
                    keysActivated = KEYS_LISTEN_TO_CP_TORO_RENEGADE_363_376;
                } else if (linkDevice.isCarLifeMode()) {
                    keysActivated = KEYS_LISTEN_TO_CL;
                }
            } else if (vehicleMode != null && (vehicleMode.equals(VehicleConst.DUV_598)
                || vehicleMode.equals(VehicleConst.MX))
                && isHasNativeNaviPresent) {
                if (linkDevice.isAapMode()) {
                    // No need to unsubscribe key.
                } else if (linkDevice.isCarPlayMode()) {
                    keysActivated = KEYS_LISTEN_TO_CP_598_MX_WITH_NAVI;
                } else if (linkDevice.isCarLifeMode()) {
                    // No need to unsubscribe key.
                }
            } else if ((vehicleMode != null) && (vehicleMode.equals(VehicleConst.DJ)
                || vehicleMode.equals(VehicleConst.D2)
                || vehicleMode.equals(VehicleConst.DD)
                || vehicleMode.equals(VehicleConst.DP)
                || vehicleMode.equals(VehicleConst.DF)
                || vehicleMode.equals(VehicleConst.DT))) {
                int isUniqueCoreSteeringWheel
                    = VehicleDataProvider.getInstance(mContext).getUniqueCoreSteeringWheelStatus();
                if (linkDevice.isAapMode()) {
                    if (!isHasNativeNaviPresent) {
                        if (isUniqueCoreSteeringWheel == VehicleConst.ABSENT) {
                            keysActivated = KEYS_LISTEN_TO_AA_HDCC_DT_ABSENT;
                        } else if (isUniqueCoreSteeringWheel == VehicleConst.PRESENT) {
                            keysActivated = KEYS_LISTEN_TO_AA_HDCC_DT_PRESENT;
                        }
                    } else {
                        LogUtil.info(TAG, "have nativeVR, unsubscribed when in VR end");
                    }
                } else if (linkDevice.isCarPlayMode()) {
                    if (!isHasNativeNaviPresent) {
                        LogUtil.info(TAG, "not have nativeVR");
                        if (isUniqueCoreSteeringWheel == VehicleConst.ABSENT) {
                            LogUtil.info(TAG, "HDCC_DT_ABSENT Unsubscribe!!!");
                            if (!vehicleMode.equals(VehicleConst.DT)) {
                                keysActivated = KEYS_LISTEN_TO_CP_HDCC_DJ_D2_ABSENT;
                            } else {
                                keysActivated = KEYS_LISTEN_TO_CP_HDCC_DT_ABSENT;
                            }
                        } else if (isUniqueCoreSteeringWheel == VehicleConst.PRESENT) {
                            LogUtil.info(TAG, "HDCC_DT_PRESENT Unsubscribe!!!");
                            keysActivated = KEYS_LISTEN_TO_CP_HDCC_DT_PRESENT;
                        }
                    } else {
                        LogUtil.info(TAG, "have nativeVR");
                        if (isUniqueCoreSteeringWheel == VehicleConst.ABSENT) {
                            LogUtil.info(TAG, "HDCC_DT_ABSENT Unsubscribe!!!");
                            if (!vehicleMode.equals(VehicleConst.DT)) {
                                keysActivated = KEYS_LISTEN_TO_CP_HDCC_DJ_D2_ABSENT_VR;
                            } else {
                                keysActivated = KEYS_LISTEN_TO_CP_HDCC_DT_ABSENT_VR;
                            }
                        } else if (isUniqueCoreSteeringWheel == VehicleConst.PRESENT) {
                            LogUtil.info(TAG, "HDCC_DT_PRESENT Unsubscribe!!!");
                            keysActivated = KEYS_LISTEN_TO_CP_HDCC_DT_PRESENT_VR;
                        }
                    }
                }
            } else if ((vehicleMode != null) && vehicleMode.equals(VehicleConst.PROMASTER_637)
                && linkDevice.isCarPlayMode()) {
                keysActivated = KEYS_LISTEN_TO_CP_RU;
            } else if ((vehicleMode != null) && vehicleMode.equals(VehicleConst.RU)
                    && linkDevice.isCarPlayMode()) {
                if (!isHasNativeNaviPresent) {
                    keysActivated = KEYS_LISTEN_TO_CP_RU;
                } else {
                    keysActivated = KEYS_LISTEN_TO_CP_RU_HAVE_ALEXA;
                }
            } else if ((vehicleMode != null) && vehicleMode.equals(VehicleConst.RU)
                    && linkDevice.isAapMode()) {
                if (isHasNativeNaviPresent) {
                    keysActivated = KEYS_LISTEN_TO_AAP_RU_HAVE_ALEXA;
                } else {
                    keysActivated = KEYS_LISTEN_TO_AAP;
                }
            } else if ((vehicleMode != null) && (vehicleMode.equals(VehicleConst.DT25))) {
                if (linkDevice.isAapMode()) {
                    if (!isHasNativeNaviPresent) {
                        LogUtil.info(TAG, "HDCC_DT25 no naitve vr subscribe!!!");
                        keysActivated = KEYS_LISTEN_TO_AA_HDCC_DT25;
                    } else {
                        LogUtil.info(TAG, "HDCC_DT25 have nativeVR,unsubscribed when in VR end");
                    }
                } else if (linkDevice.isCarPlayMode()) {
                    if (!isHasNativeNaviPresent) {
                        LogUtil.info(TAG, "HDCC_DT25 no naitve vr unsubscribe!!!");
                        keysActivated = KEYS_LISTEN_TO_CP_HDCC_DT25;
                    } else {
                        LogUtil.info(TAG, "have nativeVR unsubscribe!!!");
                        keysActivated = KEYS_LISTEN_TO_CP_HDCC_DT25_VR;
                    }
                }
            } else {
                if (linkDevice.isAapMode()) {
                    keysActivated = KEYS_LISTEN_TO_AAP;
                } else if (linkDevice.isCarPlayMode()) {
                    keysActivated = KEYS_LISTEN_TO_CP;
                } else if (linkDevice.isCarLifeMode()) {
                    keysActivated = KEYS_LISTEN_TO_CL;
                }
            }
            updateProjectionResume(false);
            unsubscribeKeys(keysActivated);
            NotificationManager.getInstance(mContext).updateManufacturerInfo(
                AbsNotificationController.STATUS_CONNECTION_NO_DEVICE);
        }
    }

    /**
      * AndroidAuto subscribe vr key.
      *
      */
    public void subscribeAndroidAutoVrKey() {
        String vehicleMode = VehicleDataProvider.getInstance(mContext).getVehicleMode();
        LogUtil.info(TAG, "subscribeAndroidAutoVrKey vehicleMode: " + vehicleMode);
        if (vehicleMode != null) {
            int[] keysActivated = KEYS_LISTEN_TO_AAP_TORO_RENEGADE_VR;
            int[] prioritys = PRIORITYS_LISTEN_TO_AAP_TORO_RENEGADE_VR;
            subscribeKeys(keysActivated, prioritys);
        }
    }

    /**
      * AndroidAuto unsubscribe vr key.
      *
      */
    public void unsubscribeAndroidAutoVrKey() {
        String vehicleMode = VehicleDataProvider.getInstance(mContext).getVehicleMode();
        LogUtil.info(TAG, "unsubscribeAndroidAutoVrKey vehicleMode: " + vehicleMode);
        if (vehicleMode != null) {
            int[] keysActivated = KEYS_LISTEN_TO_AAP_TORO_RENEGADE_VR;
            unsubscribeKeys(keysActivated);
        }
    }

    /**
     * carplay subscribe vr key.
     * When cp siri/phone started, for carlines supporting TomTom
     * cp module will call the api.
     * TomTom carlines: 521/226MCA/363/376/598/MX
     * CACAQ-16898 add 598 and mx model to support tomtom by vr key.
     */
    public void subscribeCarPlayVrKey() {
        LogUtil.info(TAG, "subscribeCarPlayVrKey");
        int[] keysActivated = KEYS_LISTEN_TO_CP_TORO_RENEGADE_363_376_598_MX_VR;
        int[] prioritys = PRIORITYS_LISTEN_TO_CP_TORO_RENEGADE_363_376_598_MX_VR;

        subscribeKeys(keysActivated, prioritys);
    }

    /**
     * carplay unsubscribe vr key.
     *
     */
    public void unsubscribeCarPlayVrKey() {
        LogUtil.info(TAG, "unsubscribeCarPlayVrKey");
        int[] keysActivated = KEYS_LISTEN_TO_CP_TORO_RENEGADE_363_376_598_MX_VR;

        unsubscribeKeys(keysActivated);
    }

    /**
     *  subscribe HDCC/DT absent carplay key.
     *
     */
    public void subscribePhoneAnswerKey() {
        int[] keysActivated = KEYS_LISTEN_TO_CP_DT_HDCC_PHONEANSWER_KEY;
        int[] prioritys = PRIORITYS_LISTEN_TO_CP_DT_HDCC_ALEXA;
        subscribeKeys(keysActivated, prioritys);
    }

    /**
    *  unsubscribe HDCC/DT absent carplay key.
    *
    */
    public void unsubscribePhoneAnswerKey() {
        int[] keysActivated = KEYS_LISTEN_TO_CP_DT_HDCC_PHONEANSWER_KEY;
        unsubscribeKeys(keysActivated);
    }

    /**
     *  subscribe HDCC/DT present carplay key.
     *
     */
    public void subscribeVoiceKey() {
        int[] keysActivated = KEYS_LISTEN_TO_CP_DT_HDCC_VOICE_RECOGNITION_KEY;
        int[] prioritys = PRIORITYS_LISTEN_TO_CP_DT_HDCC_ALEXA;
        subscribeKeys(keysActivated, prioritys);
    }

    /**
     *  unsubscribe HDCC/DT absent carplay key.
     *
     */
    public void unsubscribeVoiceKey() {
        int[] keysActivated = KEYS_LISTEN_TO_CP_DT_HDCC_VOICE_RECOGNITION_KEY;
        unsubscribeKeys(keysActivated);
    }

    /**
     * carplay subscribe ok key.
     *
     */
    public void subscribeCarPlayOkKey() {
        // CACAQ-18065, Do nothing for WL/598/MX
        /* String vehicleMode = VehicleDataProvider.getInstance(mContext).getVehicleMode();
        if (vehicleMode != null && (vehicleMode.equals(VehicleConst.MX)
            || vehicleMode.equals(VehicleConst.WL)
            || vehicleMode.equals(VehicleConst.DUV_598))) {
            LogUtil.info(TAG, "subscribeCarPlayOkKey");
            int[] keysActivated = KEYS_LISTEN_TO_CP_MX_WL_598_OK;
            int[] prioritys = PRIORITYS_LISTEN_TO_CP_MX_WL_598_OK;

            subscribeKeys(keysActivated, prioritys);
        } */
    }

    /**
      * carplay unsubscribe ok key.
      *
      */
    public void unsubscribeCarPlayOkKey() {
        // CACAQ-18065, Do nothing for WL/598/MX
        /* String vehicleMode = VehicleDataProvider.getInstance(mContext).getVehicleMode();
        if (vehicleMode != null && (vehicleMode.equals(VehicleConst.MX)
            || vehicleMode.equals(VehicleConst.WL)
            || vehicleMode.equals(VehicleConst.DUV_598))) {
            LogUtil.info(TAG, "unsubscribeCarPlayOkKey");
            int[] keysActivated = KEYS_LISTEN_TO_CP_MX_WL_598_OK;

            unsubscribeKeys(keysActivated);
        } */
    }

    /**
     * The method of subscribe Keys.
     *
     * @param keys needed to subscribe.
     */
    public void subscribeKeys(int[] keys, int[] prioritys) {
        SomeArgs args = SomeArgs.obtain();
        args.arg1 = keys;
        args.arg2 = prioritys;
        mHandler.obtainMessage(MSG_SUBSCRIBE_KEYS, args).sendToTarget();

    }

    /**
     * The method of unsubscribe Keys.
     *
     * @param keys needed to unsubscribe.
     */
    public void unsubscribeKeys(int[] keys) {
        SomeArgs args = SomeArgs.obtain();
        args.arg1 = keys;
        mHandler.obtainMessage(MSG_UNSUBSCRIBE_KEYS, args).sendToTarget();
        if (KEYS_LISTEN_TO_VR_OR_CALL == keys
            || KEYS_LISTEN_TO_VR_OR_CALL_MX_WL_598 == keys
            || KEYS_LISTEN_TO_VR_OR_CALL_WITHOUT_TUNESCROLL == keys) {
            synchronized (mLock) {
                if (mIsOnResume) {
                    SomeArgs argsHmi = SomeArgs.obtain();
                    if (!VehicleDataProvider.getInstance(mContext).checkIsNotSubscribeTuneScrollKey()) {
                        if (VehicleDataProvider.getInstance(mContext).checkIsSubscribeBackKey()) {
                            argsHmi.arg1 = KEYS_LISTEN_TO_HMI_DS;
                            argsHmi.arg2 = PRIORITYS_LISTEN_TO_HMI_DS;
                        } else {
                            argsHmi.arg1 = KEYS_LISTEN_TO_HMI;
                            argsHmi.arg2 = PRIORITYS_LISTEN_TO_HMI;
                        }
                    }
                    mIsProjectionSubscribed = true;
                    mHandler.obtainMessage(MSG_SUBSCRIBE_KEYS, argsHmi).sendToTarget();
                }
                if (mIsMediaFocused) {
                    SomeArgs argsMedia = SomeArgs.obtain();
                    if (VehicleDataProvider.getInstance(mContext).checkSubscribeLeftRightKey()) {
                        argsMedia.arg1 = KEYS_LISTEN_TO_COMMON;
                        argsMedia.arg2 = PRIORITYS_LISTEN_TO_COMMON;
                    } else if (VehicleDataProvider.getInstance(mContext).checkIsNotSubscribeTuneScrollKey()) {
                        argsMedia.arg1 = KEYS_LISTEN_TO_MEDIA_WITHOUT_TUNESCROLL;
                        argsMedia.arg2 = PRIORITYS_LISTEN_TO_MEDIA_WITHOUT_TUNESCROLL;
                    } else {
                        argsMedia.arg1 = KEYS_LISTEN_TO_MEDIA;
                        argsMedia.arg2 = PRIORITYS_LISTEN_TO_MEDIA;
                    }
                    mHandler.obtainMessage(MSG_SUBSCRIBE_KEYS, argsMedia).sendToTarget();
                }
            }
        }
    }

    /**
     * The interface of call Android Auto or CarPlay.
     */
    public interface HardKeyListener {
        /**
         * The callback method of hardKey operation.
         *
         */
        public void onHardKeyEvent(int key, int value, int priority);
    }

    /**
     * Register callback.
     *
     * @param hardKeyListener callback of hardKey operation.
     */
    public void registerHardKeyListener(HardKeyListener hardKeyListener) {
        if (null == hardKeyListener || mHardKeyCallbacks.contains(hardKeyListener)) {
            LogUtil.info(TAG,"hardKeyListener has registered or hardKeyListener is null.");
            return;
        }
        mHardKeyCallbacks.add(hardKeyListener);
    }

    /**
     * Unregister callback.
     *
     * @param hardKeyListener callback of hardKey operation.
     */
    public void unregisterHardKeyListener(HardKeyListener hardKeyListener) {
        if (null == hardKeyListener || !mHardKeyCallbacks.contains(hardKeyListener)) {
            LogUtil.info(TAG,"hardKeyListener has not registered or hardKeyListener is null.");
            return;
        }
        mHardKeyCallbacks.remove(hardKeyListener);
    }

    private IExternalInputKeyServiceListener.Stub mExternalInputKeyServiceListener =
            new IExternalInputKeyServiceListener.Stub() {

        @Override
        public void onKeyCB(int key, int value, int priority) {
            LogUtil.info(TAG,"onKeyCB, key:" + key + ", value:" + value + ", priority:" + priority);
            if (PRIORITY_DISCARD == priority) {
                LogUtil.info(TAG,"Ignore key:" + key + " operation due to priority:" + priority);
                return;
            }
            for (HardKeyListener callback : mHardKeyCallbacks) {
                callback.onHardKeyEvent(key, value, priority);
            }
        }

        @Override
        public void onKeyLongPressCB(int key) {
            LogUtil.info(TAG,"onKeyLongPressCb, key:" + key);
        }

        @Override
        public void onKeyShortPressCB(int key) {
            LogUtil.info(TAG,"onKeyLongPressCb, key:" + key);
        }

    };
}
