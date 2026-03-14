///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    IpodIapPlayer.java
/// @brief   The iPod iAp player
/// @details The iPod iAp player for IpodIapService,IpodIapManager.
/// @version 1.0
/// @author  haifeng-zhang
/// @date    2018-06-25
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-21                    haifeng-zhang                          Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.ipod.service;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.aidl.IIpodIapPlayer;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.aidl.IIpodIapServiceListener;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodId3Info;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodJumpIndexInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodMediaInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.MusicList;
import com.mitsubishielectric.ahu.appservice.smartprojection.ipod.IapController;
import com.mitsubishielectric.ahu.appservice.smartprojection.ipod.IapListener;

import java.io.File;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The binder for sdk call and it call IapController.
 */
public class IpodIapPlayer extends IIpodIapPlayer.Stub {
    // For Unit test only start
    public static boolean UNITTEST = false;
    public boolean mDeinit = false;
    public boolean mPlayingTrackIndex = false;
    public boolean mGetTrackInfo = false;
    public boolean mStartPlayAudio = false;
    public boolean mStopPlayAudio = false;
    public boolean mPlayingTrackNumber = false;
    public boolean mSeek = false;
    public boolean mGetIpodDevices = false;
    public boolean mGetMediaList = false;
    public boolean mPlayCurrentSelection = false;
    // For Unit test only end

    private static final String TAG = IpodIapPlayer.class.getSimpleName();
    public static boolean DBG = false;
    private Context mContext;
    private static IpodIapPlayer mInstance;
    private static IapController mIapController;
    private static final String IPOD_EVENT_NAME = "iPod";
    private IpodId3Info mIpodId3Info;
    // private static final String ARTWORK_PATH = "/data/misc/media/album_artwork.jpg";
    private static final String ARTWORK_PATH = "/sdcard/ipod/album_artwork.jpg";
    private boolean isStartUpdate = true;

    private int mOldStart = -1;
    private int mOldCount = -1;
    private static final int MAX_NUM = 100;
    private static final Object SYNCLOCK = new Object();

    private static final int ID_SEARCH_JUMP_INDEX = 1;
    private static final int DELAY_TIME = 300;
    private static final int ID_SEARCH_DB_RECORD = 2;
    private static final int SEARCH_DB_RECORD_DELAY_TIME = 300;
    private IpodMediaInfo mDisplayMediaInfo;
    private IpodMediaInfo mMediaInfoBySearch;
    private static String[][] changeText = {
        {"Æ", "æ", "Ø", "ø", "ß", "ﾞ", "ﾟ"}, {"A", "a", "O", "o", "ss", "", ""}};

    private static final String[] ABC_JUMP = {"A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K",
        "L", "M", "N", "O", "P", "Q", "R", "S", "T", "U", "V", "W", "X", "Y", "Z", "1", "2", "3",
        "4", "5", "6", "7", "8", "9", "0"};
    private static final String[] ABC_JUMP_RU = {"А", "Б", "В", "Г", "Д", "Е", "Ё", "Ж", "З", "И", "Й",
        "К", "Л", "М", "Н", "О", "П", "Р", "С", "Т", "У", "Ф", "Х", "Ц", "Ч", "Ш", "Щ", "Ъ", "Ы", "Ь", "Э",
        "Ю", "Я"};
    private static final String[] ABC_JUMP_KO = {"ㄱ", "ㄲ", "ㄴ", "ㄷ", "ㄸ", "ㄹ", "ㅁ", "ㅂ", "ㅃ", "ㅅ",
        "ㅆ", "ㅇ", "ㅈ", "ㅉ", "ㅊ", "ㅋ", "ㅌ", "ㅍ", "ㅎ"};
    // 0x3131= ㄱ, 0x314E = ㅎ
    private static final int KOREAN_FIRST_VOICE_START = 0x3131;
    private static final int KOREAN_FIRST_VOICE_END = 0x314E;
    // 0x1100 = ᄀ   0x11FF = ᇿ
    private static final int KOREAN_FIRST_WORD_START = 0x1100;
    private static final int KOREAN_FIRST_WORD_END = 0x11FF;
    // 0xAC00 = 가   0xD7AF = 힣
    private static final int KOREAN_FIRST_PIN_START = 0xAC00;
    private static final int KOREAN_FIRST_PIN_END = 0xD7AF;

    private Map<String, List<String>> mLanguageMap = new LinkedHashMap<>();

    private Handler mSearchHandler;
    HandlerThread mSearchHandlerThread;

    private Handler mJumpHandler;
    HandlerThread mJumpHandlerThread;

    private IpodDevice mCurIpodDevice;
    private int mCurrentDeviceHandle = -1;
    private int mCurrentAudioCardId = -1;
    private Map<String, IpodDevice> mIpodDevices = new HashMap<>();
    private Map<String, Integer> mIpodAudioCardIds = new HashMap<>();
    private List<IpodDevice> mIpodDeviceList = new ArrayList<>();

    private RemoteCallbackList<IIpodIapServiceListener> mIpodIapPlayerListeners =
        new RemoteCallbackList<IIpodIapServiceListener>();
    private RemoteCallbackExecutor mCallbackExecutor =
        new RemoteCallbackExecutor(mIpodIapPlayerListeners);

    private static final int INACTIVE = 0;
    private static final int ACTIVE = 1;

    private String mAppName = null;
    private String mAppBundleid = null;

    private IpodIapPlayer(Context context) {
        mContext = context;
        mIapController = IapController.getInstance();
        mIapController.setIapListener(IPOD_EVENT_NAME, mIapListener);
        mIapController.setIpodConnectStatusListener(IPOD_EVENT_NAME, mIpodConnectStatusListener);
        configLanguagesMap();
        initThread();
    }

    private void configLanguagesMap() {
        mLanguageMap.clear();
        List<String> listEn = Arrays.asList(ABC_JUMP);
        List<String> listRu = Arrays.asList(ABC_JUMP_RU);
        List<String> listKo = Arrays.asList(ABC_JUMP_KO);
        mLanguageMap.put("en", listEn);
        mLanguageMap.put("ru", listRu);
        mLanguageMap.put("ko", listKo);
    }
    /**
     * Init thread.
     */
    public void initThread() {
        LogUtil.info(TAG, "initThread : iPodSearch & iPodJump");
        mSearchHandlerThread = new HandlerThread("iPodSearch");
        mSearchHandlerThread.start();
        mSearchHandler = new Handler(mSearchHandlerThread.getLooper()) {
            @Override
            public void handleMessage(Message msg) {
                searchHandlerMessage(msg);
            }
        };

        mJumpHandlerThread = new HandlerThread("iPodJump");
        mJumpHandlerThread.start();
        mJumpHandler = new Handler(mJumpHandlerThread.getLooper()) {
            @Override
            public void handleMessage(Message msg) {
                jumpHandleMessage(msg);
            }
        };
    }

    private void jumpHandleMessage(Message msg) {
        int id = msg.what;
        switch (id) {
            case ID_SEARCH_JUMP_INDEX:
                searchIpodJumpList();
                break;
            default:
                break;
        }
    }

    private void searchHandlerMessage(Message msg) {
        int id = msg.what;
        switch (id) {
            case ID_SEARCH_DB_RECORD:
                searchDbRecordAsync((String) msg.obj);
                break;
            default:
                break;
        }
    }

    /**
     * Quit thread.
     */
    public void quitThread() {
        LogUtil.info(TAG, "initThread : quitThread");
        if (mSearchHandlerThread != null) {
            mSearchHandlerThread.quitSafely();
        }
        if (mJumpHandlerThread != null) {
            mJumpHandlerThread.quitSafely();
        }
    }

    private void checkIpodActiveState(int mode, Message msg) {
        if (msg == null || mode != IpodIapConst.IPODMODE
            || msg.what != IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_PLAY_STATUS) {
            return;
        }
        Bundle bundle = msg.getData();
        int deviceHandle = bundle.getInt(IpodIapConst.IAPDEVICE);
        long data1 = bundle.getLong(IpodIapConst.IAPDATA1);
        long data2 = bundle.getLong(IpodIapConst.IAPDATA2);
        if (IpodIapConst.IpodIapPlayStateEnum.IPOD_PLAY_STATUS_UNKNOWN.getVal() == data1
            || IpodIapConst.IpodIapPlayStateEnum.IPOD_PLAY_STATUS_END_FF_REW.getVal() == data1
            || IpodIapConst.IpodIapPlayStateEnum.IPOD_PLAY_STATUS_FF.getVal() == data1
            || IpodIapConst.IpodIapPlayStateEnum.IPOD_PLAY_STATUS_REW.getVal() == data1) {
            return;
        }
        int type = msg.what;
        IpodDevice ipodDevice = mIpodDevices.get(String.valueOf(deviceHandle));
        if (ipodDevice == null) {
            LogUtil.info(TAG, "checkIpodActiveState get ipodDevice failed!");
            return;
        }
        int usbPort = ipodDevice.getPortNo();
        LogUtil.info(TAG, "checkIpodActiveState handle = " + deviceHandle + " data1 = " + data1
                + " data2 = " + data2 + " type = " + type + " usbPort = " + usbPort);
        int active = INACTIVE;
        if (IpodIapConst.IpodIapPlayStateEnum.IPOD_PLAY_STATUS_PLAYING.getVal() == data1) {
            active = ACTIVE;
        }
        if (mCallbackExecutor != null) {
            mCallbackExecutor.onIpodEvent(
                IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_DEVICE_ACTIVE_STATE, usbPort,
                active);
        }
    }

    private void checkIpodMediaUpdateProgress(Message msg) {
        if (msg == null
            || msg.what != IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_MEDIA_UPDATEPROGRESS) {
            return;
        }
        Bundle bundle = msg.getData();
        int deviceHandle = bundle.getInt(IpodIapConst.IAPDEVICE);
        long data1 = bundle.getLong(IpodIapConst.IAPDATA1);
        long data2 = bundle.getLong(IpodIapConst.IAPDATA2);
        IpodDevice ipodDevice = mIpodDevices.get(String.valueOf(deviceHandle));
        if (ipodDevice == null) {
            LogUtil.info(TAG, "checkIpodMediaUpdateProgress get ipodDevice failed!");
            return;
        }
        int type = msg.what;
        int usbPort = ipodDevice.getPortNo();
        LogUtil.info(TAG, "checkIpodMediaUpdateProgress  handle = " + deviceHandle + " data1 = "
                + data1 + " data2 = " + data2 + " type = " + type + " usbPort = " + usbPort);
        if (mCallbackExecutor != null) {
            mCallbackExecutor.onMediaUpdateProgress(usbPort, (int) data1, (int) data2);
        }
    }

    /**
     * check medialib update progress of cp.
     */
    private void checkCpMediaUpdateProgress(int handle, Message msg) {
        if (msg == null
            || msg.what != IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_MEDIA_UPDATEPROGRESS) {
            return;
        }
        Bundle bundle = msg.getData();
        int deviceHandle = bundle.getInt(IpodIapConst.IAPDEVICE);
        long data1 = bundle.getLong(IpodIapConst.IAPDATA1);
        long data2 = bundle.getLong(IpodIapConst.IAPDATA2);
        int type = msg.what;
        int usbPort = -1;
        if (mIapController != null) {
            usbPort = mIapController.getPort(handle);
        }
        LogUtil.info(TAG, "checkCpMediaUpdateProgress  handle = " + deviceHandle + " data1 = "
                + data1 + " data2 = " + data2 + " type = " + type + " usbPort = " + usbPort);
        if (mCallbackExecutor != null) {
            mCallbackExecutor.onMediaUpdateProgress(usbPort, (int) data1, (int) data2);
        }
        // test code for browse
        // resetMediaList();
        // IpodMediaInfo mediaInfo = getMediaList(0,9);
        // if (mediaInfo != null && mediaInfo.getMusicList() != null) {
        //     LogUtil.info(TAG, "getMediaList return IpodMediaInfo : " + mediaInfo.toString());
        // }
        // int size = selectMediaList(4,-1);
        // mediaInfo = getMediaList(0,size);
        // if (mediaInfo != null && mediaInfo.getMusicList() != null) {
        //     LogUtil.info(TAG, "getMediaList return IpodMediaInfo : " + mediaInfo.toString());
        // }
        // playCurrentSelection(1);
    }

    /**
     * IapListener object.
     */
    private IapListener mIapListener = new IapListener() {

        @Override
        public int onIapEvent(int mode, Object data) {
            // check current event is iPod or CarPlay
            Message msg = ((Message)data);
            Bundle bundle = msg.getData();
            int deviceHandle = bundle.getInt(IpodIapConst.IAPDEVICE);
            if (mIapController.getIsCpNotify(deviceHandle)) {
                onCarPlayEvent(deviceHandle, mode, data);
            } else {
                return oniPodEvent(mode, data);
            }
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_OK.getVal();
        }
    };

    private int oniPodEvent(int mode, Object data) {
        checkIpodActiveState(mode, (Message) data);
        if (!isStartUpdate) {
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        Message msg = ((Message) data);
        Bundle bundle = msg.getData();
        int deviceHandle = bundle.getInt(IpodIapConst.IAPDEVICE);
        // LogUtil.info(TAG, "===================onIpodEvent"
        //        + " mode : " + mode
        //        + " msg.what : " + msg.what
        //        + " Data : " + bundle.getString(IpodIapConst.IAPDATA)
        //        + " Data1 : " + bundle.getLong(IpodIapConst.IAPDATA1)
        //        + " Data2 : " + bundle.getLong(IpodIapConst.IAPDATA2)
        //        + " deviceHandle : " + deviceHandle);
        if (mode != IpodIapConst.IPODMODE) {
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }

        if (msg.what == IpodIapConst.IpodIapNotifyInfoType.IPOD_INFO_TYPE_BT_CONNECTIONUPDATE) {
            IpodDevice ipodDevice = mIpodDevices.get(String.valueOf(deviceHandle));
            if (ipodDevice != null) {
                // int usbPort = ipodDevice.getUsbPort().getVal();
                int usbPort = ipodDevice.getPortNo();
                LogUtil.info(TAG, "IPOD_INFO_TYPE_BT_CONNECTIONUPDATE usbPort : " + usbPort);
                mCallbackExecutor.onBtConnectionUpdate(
                    (int) (bundle.getLong(IpodIapConst.IAPDATA1)), usbPort);
                LogUtil.info(TAG, "IPOD_INFO_TYPE_BT_CONNECTIONUPDATE "
                        + " Data : " + bundle.getString(IpodIapConst.IAPDATA) + " Data1 : "
                        + bundle.getLong(IpodIapConst.IAPDATA1) + " Data2 : "
                        + bundle.getLong(IpodIapConst.IAPDATA2));
            } else {
                LogUtil.info(TAG, "IPOD_INFO_TYPE_BT_CONNECTIONUPDATE ipodDevice : null");
            }
        } else if (msg.what == IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_CONNECTED_FOR_IPOD) {
            LogUtil.info(TAG, "IAP_INFO_TYPE_CONNECTED_FOR_IPOD deviceHandle = " + deviceHandle
                                    + " mCurrentDeviceHandle : " + mCurrentDeviceHandle);
            if (mCurrentDeviceHandle == -1) {
                mCurrentDeviceHandle = deviceHandle;
            }
        }
        checkIpodMediaUpdateProgress(msg);
        if (mCurrentDeviceHandle != deviceHandle) {
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }

        switch (msg.what) {
            case IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_ARTWORK_COMPLETE:
                mCallbackExecutor.onIpodArtworkChanged(bundle.getString(IpodIapConst.IAPDATA));
                break;
            case IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_POSITION_MS:
                mCallbackExecutor.onTrackMsOffsetChanged(bundle.getLong(IpodIapConst.IAPDATA1));
                break;
            case IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_TRACK_INDEX:
                mCallbackExecutor.onTrackIndexChanged();
                getTrackInfo();
                break;
            case IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_TRACK_DURATION:
                mCallbackExecutor.onTrackMsDuration(bundle.getLong(IpodIapConst.IAPDATA1));
                break;
            case IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_PLAY_STATUS:
                mCallbackExecutor.onPlayStatusChanged(
                    (int) (bundle.getLong(IpodIapConst.IAPDATA1)));
                LogUtil.info(TAG, "onPlayStatusChanged");
                break;
            case IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_SHUFFLE:
                mCallbackExecutor.onShuffleModeChanged(
                    (int) (bundle.getLong(IpodIapConst.IAPDATA1)));
                break;
            case IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_REPEAT:
                mCallbackExecutor.onRepeatModeChanged(
                    (int) (bundle.getLong(IpodIapConst.IAPDATA1)));
                break;
            case IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_TRACK_NUM:
                mCallbackExecutor.onTracksNumChanged(
                    (int) (bundle.getLong(IpodIapConst.IAPDATA1)));
                LogUtil.info(
                    TAG, "onTracksNumChanged data : " + bundle.getLong(IpodIapConst.IAPDATA1));
                break;
            // case IpodIapConst.IpodIapNotifyInfoType.IPOD_INFO_TYPE_BT_CONNECTIONUPDATE:
            //    mCallbackExecutor.onBtConnectionUpdate((int) (bundle
            //            .getLong(IpodIapConst.IAPDATA1)), (int) (bundle
            //            .getLong(IpodIapConst.IAPDATA2)));
            //    LogUtil.info(TAG, "IPOD_INFO_TYPE_BT_CONNECTIONUPDATE "
            //            + " Data : " + bundle.getString(IpodIapConst.IAPDATA)
            //            + " Data1 : " + bundle.getLong(IpodIapConst.IAPDATA1)
            //            + " Data2 : " + bundle.getLong(IpodIapConst.IAPDATA2));
            //    break;
            // case IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_MEDIA_UPDATEPROGRESS:
            //     mCallbackExecutor.onMediaUpdateProgress(
            //         (int) (bundle.getLong(IpodIapConst.IAPDATA1)),
            //         (int) (bundle.getLong(IpodIapConst.IAPDATA2)));
            //     LogUtil.info(TAG, "onMediaUpdateProgress progress : "
            //             + bundle.getLong(IpodIapConst.IAPDATA1) + " count : "
            //             + bundle.getLong(IpodIapConst.IAPDATA2));
            //     break;
            case IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_SET_ELAPSED_TIME_AVAIL:
                mCallbackExecutor.onElapsedTimeAvailable(
                    (int) (bundle.getLong(IpodIapConst.IAPDATA1)));
                LogUtil.info(TAG,
                    "onElapsedTimeAvailable data : " + bundle.getLong(IpodIapConst.IAPDATA1));
                break;
            case IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_IAP_NAME:
                mCallbackExecutor.onIpodEvent(msg.what,
                    (int) (bundle.getLong(IpodIapConst.IAPDATA1)),
                    (int) (bundle.getLong(IpodIapConst.IAPDATA2)));
                LogUtil.info(TAG, "IAP_INFO_TYPE_IAP_NAME");
                break;
            case IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_PB_UPDATE:
                mCallbackExecutor.onIpodEvent(msg.what,
                    (int) (bundle.getLong(IpodIapConst.IAPDATA1)),
                    (int) (bundle.getLong(IpodIapConst.IAPDATA2)));
                LogUtil.info(TAG, "IAP_INFO_TYPE_PB_UPDATE");
                break;
            default:
                break;
        }
        return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_OK.getVal();
    }

    private int onCarPlayEvent(int deviceHandle, int mode, Object data) {
        LogUtil.info(TAG, "onIapEvent cp");
        Message msg = ((Message) data);
        Bundle bundle = msg.getData();
        checkCpMediaUpdateProgress(deviceHandle, msg);
        switch (msg.what) {
            case IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_TRACK_NUM:
                mCallbackExecutor.onTracksNumChanged(
                    (int) (bundle.getLong(IpodIapConst.IAPDATA1)));
                LogUtil.info(TAG, "onTracksNumChanged cp data : " + bundle.getLong(IpodIapConst.IAPDATA1));
                break;
            case IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_PB_UPDATE:
                mCallbackExecutor.onIpodEvent(msg.what,
                    (int) (bundle.getLong(IpodIapConst.IAPDATA1)),
                    (int) (bundle.getLong(IpodIapConst.IAPDATA2)));
                LogUtil.info(TAG, "IAP_INFO_TYPE_PB_UPDATE cp data : "
                    + bundle.getLong(IpodIapConst.IAPDATA1));
                break;
            case IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_NOWPLAY_PLAYBACK_LIST_UPDATE:
                LogUtil.info(TAG, "IAP_INFO_TYPE_NOWPLAY_PLAYBACK_LIST_UPDATE cp data: "
                    + bundle.getLong(IpodIapConst.IAPDATA1));
                if ((int) (bundle.getLong(IpodIapConst.IAPDATA1)) != 0) {
                    mCallbackExecutor.onIpodEvent(
                        IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_PB_UPDATE, 1,
                        (int) (bundle.getLong(IpodIapConst.IAPDATA2)));
                    LogUtil.info(TAG, "IAP_INFO_TYPE_PB_UPDATE cp 1");
                    // long index = getNowPlayingTrackIndex();
                    // LogUtil.info(TAG, "getNowPlayingTrackIndex cp index: " + index);
                    // long nums = getNumPlayingTracks();
                    // LogUtil.info(TAG, "getNumPlayingTracks cp nums: " + nums);
                    // IpodMediaInfo mediaInfo =
                    //     getCurPlayingList(0, (int) (bundle.getLong(IpodIapConst.IAPDATA1)));
                    // if (mediaInfo != null && mediaInfo.getMusicList() != null) {
                    //     LogUtil.info(TAG, "getCurPlayingList return IpodMediaInfo : "
                    //         + mediaInfo.toString());
                    // }
                }
                break;
            case IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_TRACK_INDEX:
                LogUtil.info(TAG, "CP IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_TRACK_INDEX");
                mCallbackExecutor.onTrackIndexChanged();
                getTrackInfo();
                break;
            default:
                break;
        }
        return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_OK.getVal();
    }

    /**
     * IapListener object.
     */
    private IpodConnectStatusListener mIpodConnectStatusListener = new IpodConnectStatusListener() {
        @Override
        public int onIpodConnectEvent(int mode, Object data) {
            // CACDF-30138 No report link status during stopNowPlayingUpdates
            // if (!isStartUpdate) {
            //     return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
            // }
            Message msg = ((Message) data);
            int audioCardId = msg.arg1;
            Bundle bundle = msg.getData();
            int connectStatus = (int) bundle.getLong(IpodIapConst.IAPDATA1);
            int deviceHandle = bundle.getInt(IpodIapConst.IAPDEVICE);
            IpodDevice ipodDevice = (IpodDevice) msg.obj;
            LogUtil.info(TAG, "===================onIpodConnectEvent"
                    + " mode : " + mode + " msg.what : " + msg.what + " Data : "
                    + bundle.getString(IpodIapConst.IAPDATA) + " Data1 : "
                    + bundle.getLong(IpodIapConst.IAPDATA1) + " Data2 : "
                    + bundle.getLong(IpodIapConst.IAPDATA2) + " deviceHandle : " + deviceHandle
                    + " audioCardId : " + audioCardId + " ipodDevice : " + ipodDevice);
            if (mode != IpodIapConst.IPODMODE) {
                return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
            }
            switch (msg.what) {
                case IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_INIT_STATUS:
                    LogUtil.info(TAG, "IAP_INFO_TYPE_INIT ipodDevice UsbDevice : "
                            + ipodDevice.getUsbDevice() + " mIpodDevices size : "
                            + mIpodDevices.size());
                    LogUtil.info(TAG, "IAP_INFO_TYPE_INIT PortNo:" + ipodDevice.getPortNo());
                    if (connectStatus == IpodIapConst.IpodConnectStatus.CONNECTED
                        || connectStatus == IpodIapConst.IpodConnectStatus.CONNECTED_DB_EMPTY) {
                        if (mIpodDevices.size() == 0) {
                            mCurIpodDevice = ipodDevice;
                            mCurrentDeviceHandle = deviceHandle;
                            mCurrentAudioCardId = audioCardId;
                        }

                        mIpodDevices.put(String.valueOf(deviceHandle), ipodDevice);
                        mIpodAudioCardIds.put(String.valueOf(deviceHandle), audioCardId);
                    }
                    mCallbackExecutor.onConnectStatusChanged(
                        (int) (bundle.getLong(IpodIapConst.IAPDATA1)), ipodDevice);
                    break;
                case IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_DEINIT_STATUS:
                    LogUtil.info(
                        TAG, "IAP_INFO_TYPE_DEINIT_STATUS ipodDevice handler: " + deviceHandle);
                    if (mIpodDevices.containsKey(String.valueOf(deviceHandle))) {
                        mIpodDevices.remove(String.valueOf(deviceHandle));
                    }
                    if (mIpodAudioCardIds.containsKey(String.valueOf(deviceHandle))) {
                        mIpodAudioCardIds.remove(String.valueOf(deviceHandle));
                    }

                    LogUtil.info(TAG, "IAP_INFO_TYPE_DEINIT_STATUS mIpodDevices size : "
                            + mIpodDevices.size() + " mCurrentDeviceHandle : "
                            + mCurrentDeviceHandle);
                    // When pull out current play iPod device，automatic switch iPod.
                    if (ipodDevice != null) {
                        if (ipodDevice.equals(mCurIpodDevice)) {
                            mCurIpodDevice = null;
                            mCurrentDeviceHandle = -1;
                            mAppName = null;
                            mAppBundleid = null;
                            mIapController.setIpodActiveStatus(false);
                            for (Map.Entry<String, IpodDevice> entry : mIpodDevices.entrySet()) {
                                if (entry.getValue() != null) {
                                    mCurrentDeviceHandle = Integer.valueOf(entry.getKey());
                                    mIapController.setIpodActiveStatus(true);
                                    mCurIpodDevice = entry.getValue();
                                    break;
                                }
                            }
                            mCurrentAudioCardId = -1;
                            for (Map.Entry<String, Integer> entry : mIpodAudioCardIds.entrySet()) {
                                if (mCurrentDeviceHandle == Integer.valueOf(entry.getKey())) {
                                    mCurrentAudioCardId = entry.getValue();
                                    break;
                                }
                            }
                        }
                    }
                    mCallbackExecutor.onConnectStatusChanged(
                        IpodIapConst.IpodConnectStatus.DISCONNECT, ipodDevice);
                    break;
                default:
                    break;
            }
            LogUtil.info(TAG, "onIpodConnectEvent mCurrentDeviceHandle : " + mCurrentDeviceHandle
                    + " mCurrentAudioCardId : " + mCurrentAudioCardId + " mIpodDevices size : "
                    + mIpodDevices.size() + " mIpodAudioCardIds size : "
                    + mIpodAudioCardIds.size());
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_OK.getVal();
        }

        @Override
        public void onDeleteDeviceFromList(int handle) {
            deleteDevice(handle);
        }
    };

    /**
     * Get IpodIapPlayer instance.
     * @param context The context object.
     * @return mInstance IpodIapPlayer instance.
     */
    public static synchronized IpodIapPlayer getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new IpodIapPlayer(context);
        }
        return mInstance;
    }

    @Override
    public int init() {
        // LogUtil.info(TAG, "init");
        // return mIapController.iap_init();
        return 0;
    }

    @Override
    public int deinit() {
        if (UNITTEST) {
            // For Unit Test only
            mDeinit = true;
        }
        mCallbackExecutor.quit();
        // return mIapController.iap_deinit("/dev/hidraw0");
        return 0;
    }

    @Override
    public int play() {
        LogUtil.info(TAG, "play");
        return mIapController.iap_playControl(
            mCurrentDeviceHandle, IpodIapConst.IpodIapKeyTypeEnum.IPOD_KEY_PLAY.getVal());
    }

    @Override
    public int pause() {
        LogUtil.info(TAG, "pause");
        return mIapController.iap_playControl(
            mCurrentDeviceHandle, IpodIapConst.IpodIapKeyTypeEnum.IPOD_KEY_PAUSE.getVal());
    }

    @Override
    public int playOrPause() {
        LogUtil.info(TAG, "playOrPause");
        return mIapController.iap_playControl(
            mCurrentDeviceHandle, IpodIapConst.IpodIapKeyTypeEnum.IPOD_KEY_PLAY_PAUSE.getVal());
    }

    @Override
    public int previous() {
        LogUtil.info(TAG, "previous");
        return mIapController.iap_playControl(
            mCurrentDeviceHandle, IpodIapConst.IpodIapKeyTypeEnum.IPOD_KEY_PREV_TRACK.getVal());
    }

    @Override
    public int next() {
        LogUtil.info(TAG, "next");
        return mIapController.iap_playControl(
            mCurrentDeviceHandle, IpodIapConst.IpodIapKeyTypeEnum.IPOD_KEY_NEXT_TRACK.getVal());
    }

    @Override
    public int repeat() {
        LogUtil.info(TAG, "repeat");
        return mIapController.iap_setRepeat(mCurrentDeviceHandle,
            IpodIapConst.IpodIapPlayModeRepeatEnum.IPOD_PLAY_MODE_REPEAT_ONE_TRACK.getVal());
    }

    @Override
    public int shuffle() {
        LogUtil.info(TAG, "shuffle");
        return mIapController.iap_setShuffle(mCurrentDeviceHandle,
            IpodIapConst.IPodIapPlayModeShuffleEnum.IPOD_PLAY_MODE_SHUFFLE_TRACKS.getVal());
    }

    @Override
    public int releaseKey() {
        LogUtil.info(TAG, "releaseKey");
        return mIapController.iap_playControl(
            mCurrentDeviceHandle, IpodIapConst.IpodIapKeyTypeEnum.IPOD_KEY_RELEASE.getVal());
    }

    @Override
    public int startFastForward() {
        LogUtil.info(TAG, "startFastForward");
        return mIapController.iap_playControl(
            mCurrentDeviceHandle, IpodIapConst.IpodIapKeyTypeEnum.IPOD_KEY_FF.getVal());
    }

    @Override
    public int startRewind() {
        LogUtil.info(TAG, "startRewind");
        return mIapController.iap_playControl(
            mCurrentDeviceHandle, IpodIapConst.IpodIapKeyTypeEnum.IPOD_KEY_REW.getVal());
    }

    @Override
    public int stopFastForwardOrRewind() {
        LogUtil.info(TAG, "stopFastForwardOrRewind");
        return mIapController.iap_playControl(
            mCurrentDeviceHandle, IpodIapConst.IpodIapKeyTypeEnum.IPOD_KEY_END_FF_REW.getVal());
    }

    @Override
    public int playCurrentSelection(int index) {
        if (UNITTEST) {
            // For Unit Test only
            mPlayCurrentSelection = true;
            return -1;
        }
        int res = mIapController.iap_selectMediaList(getCurrentDeviceHandle(), index, -1);
        return res > 0 ? IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_OK.getVal()
                       : IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
    }

    @Override
    public boolean startPlayAudio() {
        if (UNITTEST) {
            // For Unit Test only
            mStartPlayAudio = true;
            return false;
        }
        int res;
        LogUtil.info(TAG, "startPlayAudio"
                + " mCurrentDeviceHandle : " + mCurrentDeviceHandle + " mCurrentAudioCardId : "
                + mCurrentAudioCardId);
        res = mIapController.iap_StartIpodAudio(mCurrentDeviceHandle, mCurrentAudioCardId);
        LogUtil.info(TAG, "startPlayAudio"
                + " res : " + res);
        if (res == 0) {
            return true;
        }
        return false;
    }

    @Override
    public boolean stopPlayAudio() {
        if (UNITTEST) {
            // For Unit Test only
            mStopPlayAudio = true;
            return false;
        }
        mIapController.setIpodActiveStatus(false);
        int res;
        res = mIapController.iap_StopIpodAudio(mCurrentDeviceHandle);
        LogUtil.info(TAG, "stopPlayAudio"
                + " res : " + res);
        if (res == 0) {
            return true;
        }
        return false;
    }

    @Override
    public boolean startNowPlayingUpdates() {
        isStartUpdate = true;
        return true;
    }

    @Override
    public boolean stopNowPlayingUpdates() {
        isStartUpdate = false;
        return true;
    }

    @Override
    public boolean switchIpodDevice(IpodDevice device) {
        LogUtil.info(TAG, "switchIpodDevice device : " + device);
        if (device == null) {
            LogUtil.info(TAG, "switchIpodDevice device : null");
            return false;
        }
        mCurIpodDevice = device;
        String key;
        IpodDevice value;
        for (Map.Entry<String, IpodDevice> entry : mIpodDevices.entrySet()) {
            key = entry.getKey();
            value = entry.getValue();
            LogUtil.info(TAG, "switchIpodDevice key : " + key + " value : " + value);
            LogUtil.info(
                TAG, "switchIpodDevice mCurIpodDevice : " + mCurIpodDevice + " value : " + value);
            LogUtil.info(TAG,
                "switchIpodDevice mCurIpodDevice.equals(value) : " + mCurIpodDevice.equals(value));

            if (mCurIpodDevice.equals(value)) {
                mIapController.setIpodActiveStatus(true);
                setCurPlayDevice(Integer.parseInt(key));
                setCurAudioId(key);
                break;
            }
        }

        LogUtil.info(TAG, "switchIpodDevice mCurrentDeviceHandle : " + mCurrentDeviceHandle);
        return true;
    }

    /**
     * set current play device .
     *
     * @param handle current device handle.
     * @return boolean.
     */
    public boolean setCurPlayDevice(int handle) {
        LogUtil.info(TAG, "setCurPlayDevice handle : " + handle);
        mCurrentDeviceHandle = handle;
        LogUtil.info(TAG, "setCurPlayDevice mCurrentDeviceHandle : " + mCurrentDeviceHandle);
        return true;
    }

    /**
     * set current play audio card id .
     *
     * @param key current device handle.
     * @return boolean.
     */
    public boolean setCurAudioId(String key) {
        LogUtil.info(TAG, "setCurAudioId key : " + key);
        if (!mIpodAudioCardIds.containsKey(key)) {
            LogUtil.info(TAG, "setCurAudioId mIpodAudioCardIds not include key");
            return false;
        }
        mCurrentAudioCardId = mIpodAudioCardIds.get(key);
        LogUtil.info(TAG, "setCurAudioId mCurrentAudioCardId : " + mCurrentAudioCardId);
        return true;
    }

    @Override
    public void getTrackInfo() {
        if (UNITTEST) {
            // For Unit Test only
            mGetTrackInfo = true;
            return;
        }
        LogUtil.info(TAG, "getTrackInfo");
        mIpodId3Info = mIapController.iap_getTrackInfo(getCurrentDeviceHandle(), 0);
        if (mIpodId3Info != null) {
            LogUtil.info(TAG, "getTrackInfo mIpodId3Info : " + mIpodId3Info.toString());
        } else {
            LogUtil.info(TAG, "getTrackInfo mIpodId3Info : null");
        }
        mCallbackExecutor.onGettingTrackInfoSuccess(mIpodId3Info);
        if (mIpodId3Info == null) {
            mAppName = null;
            mAppBundleid = null;
            mCallbackExecutor.onIpodAppInfoChanged(mAppName, mAppBundleid);
        } else {
            LogUtil.info(TAG, "getTrackInfo getAppName : " + mIpodId3Info.getAppName());
            LogUtil.info(TAG, "getTrackInfo getAppBundleID : " + mIpodId3Info.getAppBundleid());
            if (mAppName == null || !mAppName.equals(mIpodId3Info.getAppName())
                || mAppBundleid == null || !mAppBundleid.equals(mIpodId3Info.getAppBundleid())) {
                LogUtil.info(TAG, "getTrackInfo app info changed.");
                mAppName = mIpodId3Info.getAppName();
                mAppBundleid = mIpodId3Info.getAppBundleid();
                mCallbackExecutor.onIpodAppInfoChanged(mAppName, mAppBundleid);
            }
        }
    }

    @Override
    public int getPlayStatus() {
        return mIapController.iap_getPlayStatus(mCurrentDeviceHandle);
    }

    @Override
    public void seek(long milliseconds) {
        LogUtil.info(TAG, "seek milliseconds : " + milliseconds);
        if (UNITTEST) {
            // For Unit Test only
            if (milliseconds == -1) {
                mSeek = true;
            }
        }
        mIapController.iap_setPlayPosition(mCurrentDeviceHandle, milliseconds);
    }

    @Override
    public long getCurTrackDuration() {
        return mIapController.iap_getSongDuration(mCurrentDeviceHandle);
    }

    @Override
    public int getShuffleMode() {
        int res;
        res = mIapController.iap_getShuffle(mCurrentDeviceHandle);
        LogUtil.info(TAG, "getShuffleMode res : " + res);
        return res;
    }

    @Override
    public int getRepeatMode() {
        int res;
        res = mIapController.iap_getRepeat(mCurrentDeviceHandle);
        LogUtil.info(TAG, "getRepeatMode res : " + res);
        return res;
    }

    /**
     * Smart to find key word.
     *
     * @param keyword key.
     * @return Candidate chars.
     */
    @Override
    public List<String> findCategoryKeywordSearchCharacterCandidates(String keyword) {
        LogUtil.info(TAG, "findCategoryKeywordSearchCharacterCandidates keyword : " + keyword
            + " keyword hashcode:" + keyword.hashCode());
        String normalizeKeyword = normalizerString(keyword).toUpperCase();
        LogUtil.info(TAG,
            "findCategoryKeywordSearchCharacterCandidates normalizeKeyword : " + normalizeKeyword);
        Set<String> candidateChars = new HashSet<>();
        IpodMediaInfo tmpMediaInfo = new IpodMediaInfo();
        synchronized (SYNCLOCK) {
            if (mDisplayMediaInfo == null) {
                LogUtil.info(TAG, "findCategoryKeywordSearchCharacterCandidates "
                        + "return mDisplayMediaInfo : null");
                return null;
            }
            copyIpodMediaInfo(tmpMediaInfo, mDisplayMediaInfo);
        }
        for (MusicList list : tmpMediaInfo.getMusicList()) {
            String title = list.getName();
            // LogUtil.info(TAG, "findCategoryKeywordSearchCharacterCandidates"
            //         + " title : " + title);
            String normalizeTitle = normalizerString(title).toUpperCase();
            // LogUtil.info(TAG, "findCategoryKeywordSearchCharacterCandidates"
            //         + " normalizeTitle : " + normalizeTitle);

            int index = normalizeTitle.indexOf(normalizeKeyword);
            // LogUtil.info(TAG, "findCategoryKeywordSearchCharacterCandidates"
            //         + " normalizeTitle indexOf index : " + index);
            if (index == -1) {
                continue;
            }
            int matchEndIndex = index + normalizeKeyword.length();
            if (matchEndIndex >= normalizeTitle.length()) {
                continue;
            }
            candidateChars.add(normalizeTitle.substring(matchEndIndex, matchEndIndex + 1));

            while (true) {
                index = normalizeTitle.indexOf(normalizeKeyword, index + 1);
                if (index == -1) {
                    break;
                }
                matchEndIndex = index + normalizeKeyword.length();
                if (matchEndIndex >= normalizeTitle.length()) {
                    break;
                }
                candidateChars.add(normalizeTitle.substring(matchEndIndex, matchEndIndex + 1));
            }
        }
        LogUtil.info(TAG, "findCategoryKeywordSearchCharacterCandidates candidateChars size : "
                + candidateChars.size());
        // for (String str : candidateChars) {
        //     LogUtil.info(
        //         TAG, "findCategoryKeywordSearchCharacterCandidates candidateChars : " + str);
        // }
        List<String> candidateCharList = new ArrayList<>(candidateChars);
        return candidateCharList;
    }

    @Override
    public int searchDbRecord(String searchKey) {
        LogUtil.info(TAG, "SearchDBRecord");
        if (searchKey == null) {
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        LogUtil.info(TAG, "SearchDBRecord searchKey:" + searchKey
            + " hashCode:" + searchKey.hashCode());
        mSearchHandler.removeMessages(ID_SEARCH_DB_RECORD);
        Message msg = Message.obtain();
        msg.what = ID_SEARCH_DB_RECORD;
        msg.obj = searchKey;
        mSearchHandler.sendMessageDelayed(msg, SEARCH_DB_RECORD_DELAY_TIME);
        return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_OK.getVal();
    }

    private void searchDbRecordAsync(String searchKey) {
        if (mMediaInfoBySearch == null) {
            mMediaInfoBySearch = new IpodMediaInfo();
        }
        synchronized (SYNCLOCK) {
            copyIpodMediaInfo(mMediaInfoBySearch, mDisplayMediaInfo);
        }
        int locale = mIapController.getCurrentLanguage();
        LogUtil.info(TAG, "======SearchDBRecord mMediaInfoBySearch before size ====== : "
            + mMediaInfoBySearch.getMusicList().size() + " locale language = " + locale);
        ArrayList<MusicList> list = new ArrayList<>();
        Pattern searchPattern = KoreanSearcher.buildKeywordPattern(searchKey);
        for (int i = 0; i < mMediaInfoBySearch.getMusicList().size(); i++) {
            String name = mMediaInfoBySearch.getMusicList().get(i).getName();
            // LogUtil.info(TAG, "SearchDBRecord music name before : " + name);
            String searchMusicName = normalizerString(name);
            // LogUtil.info(TAG, "SearchDBRecord music name after : " + searchMusicName);
            if (locale == IapController.CHINESE_LANGUAGE) {
                String sort = mMediaInfoBySearch.getMusicList().get(i).getInitial();
                if (checkKey(searchKey, searchMusicName) || checkKey(searchKey, sort)) {
                    list.add(mMediaInfoBySearch.getMusicList().get(i));
                    if (list.size() >= MAX_NUM) {
                        LogUtil.info(TAG, "SearchDBRecord list >= MAX_NUM ");
                        break;
                    }
                }
            } else if (locale == IapController.KOREAN_LANGUAGE) {
                String searchKoreanMusicName = KoreanSearcher.constructSearchString(name);
                if (checkKoreanKey(searchPattern, searchKoreanMusicName)) {
                    list.add(mMediaInfoBySearch.getMusicList().get(i));
                    if (list.size() >= MAX_NUM) {
                        LogUtil.info(TAG, "SearchDBRecord list >= MAX_NUM ");
                        break;
                    }
                }
            } else {
                if (checkKey(searchKey, searchMusicName)) {
                    list.add(mMediaInfoBySearch.getMusicList().get(i));
                    if (list.size() >= MAX_NUM) {
                        LogUtil.info(TAG, "SearchDBRecord list >= MAX_NUM ");
                        break;
                    }
                }
            }
        }
        mMediaInfoBySearch.setMusicList(list);
        LogUtil.info(TAG, "======SearchDBRecord mMediaInfoBySearch after size ====== : "
                 + mMediaInfoBySearch.getMusicList().size());
        mMediaInfoBySearch.setSize(list.size());
        if (list.size() == 0) {
            mMediaInfoBySearch.setEndIndex(list.size());
        } else {
            mMediaInfoBySearch.setEndIndex(list.size() - 1);
        }
        mCallbackExecutor.onGettingSearchListSuccess(mMediaInfoBySearch);
    }

    @Override
    public int searchTrackDbRecord(String searchKey, IpodMediaInfo ipodMediaInfo) {
        LogUtil.info(TAG, "searchTrackDbRecord for sub searchKey : " + searchKey);
        LogUtil.info(TAG, "searchTrackDbRecord for sub ipodMediaInfo : " + ipodMediaInfo);
        if (searchKey == null || ipodMediaInfo == null) {
            LogUtil.info(TAG, "searchTrackDbRecord for sub searchKey ： null"
                    + "OR ipodMediaInfo : null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        if (ipodMediaInfo.getMusicList() == null) {
            LogUtil.info(TAG, "searchTrackDbRecord for sub ipodMediaInfo.getMusicList: null");
            return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_FAILED.getVal();
        }
        mSearchHandler.post(() -> {
            LogUtil.info(TAG, "searchTrackDbRecord searchKey before : " + searchKey);
            String searchText = normalizerString(searchKey);
            LogUtil.info(TAG, "searchTrackDbRecord searchText after : " + searchText);
            if (mMediaInfoBySearch == null) {
                mMediaInfoBySearch = new IpodMediaInfo();
            }
            copyIpodMediaInfo(mMediaInfoBySearch, ipodMediaInfo);
            int locale = mIapController.getCurrentLanguage();
            boolean isChineseSupport = locale == IapController.CHINESE_LANGUAGE ? true : false;
            LogUtil.info(TAG, "======searchTrackDbRecord mMediaInfoBySearch before size ====== :"
                + mMediaInfoBySearch.getMusicList().size() + " locale language = " + locale);
            ArrayList<MusicList> list = new ArrayList<>();
            Pattern searchPattern = KoreanSearcher.buildKeywordPattern(searchKey);
            for (int i = 0; i < ipodMediaInfo.getMusicList().size(); i++) {
                String name = ipodMediaInfo.getMusicList().get(i).getName();
                // LogUtil.info(TAG, "searchTrackDbRecord music name before : " + name);
                String searchMusicName = normalizerString(name);
                // LogUtil.info(TAG, "searchTrackDbRecord music name after : " + searchMusicName);
                if (locale == IapController.CHINESE_LANGUAGE) {
                    String sort = ipodMediaInfo.getMusicList().get(i).getInitial();
                    if (checkKey(searchText, searchMusicName) || checkKey(searchText, sort)) {
                        list.add(ipodMediaInfo.getMusicList().get(i));
                        if (list.size() >= MAX_NUM) {
                            LogUtil.info(TAG, "searchTrackDbRecord list >= MAX_NUM ");
                            break;
                        }
                    }
                } else if (locale == IapController.KOREAN_LANGUAGE) {
                    String searchKoreanMusicName = KoreanSearcher.constructSearchString(name);
                    if (checkKoreanKey(searchPattern, searchKoreanMusicName)) {
                        list.add(mMediaInfoBySearch.getMusicList().get(i));
                        if (list.size() >= MAX_NUM) {
                            LogUtil.info(TAG, "searchTrackDbRecord list >= MAX_NUM ");
                            break;
                        }
                    }
                } else {
                    if (checkKey(searchText, searchMusicName)) {
                        list.add(ipodMediaInfo.getMusicList().get(i));
                        if (list.size() >= MAX_NUM) {
                            LogUtil.info(TAG, "searchTrackDbRecord list >= MAX_NUM ");
                            break;
                        }
                    }
                }
            }
            mMediaInfoBySearch.setMusicList(list);
            LogUtil.info(TAG, "======searchTrackDbRecord mMediaInfoBySearch after size====== : "
                    + mMediaInfoBySearch.getMusicList().size());
            mMediaInfoBySearch.setSize(list.size());
            if (list.size() == 0) {
                mMediaInfoBySearch.setEndIndex(list.size());
            } else {
                mMediaInfoBySearch.setEndIndex(list.size() - 1);
            }
            mCallbackExecutor.onGettingSearchListSuccess(mMediaInfoBySearch);
        });
        return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_OK.getVal();
    }

    /**
     * Check if the string contains searchKey.
     * @param key key string.
     * @param str string.
     */
    private boolean checkKey(String key, String str) {
        // LogUtil.info(TAG, "checkKey key : " + key + " str : " + str);
        // String regex = key + ".*";
        // // Pattern pattern = Pattern.compile(regex);
        // Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        // Matcher matcher = pattern.matcher(str);
        // boolean rs = matcher.find();
        // LogUtil.info(TAG, "checkSearchKey rs : " + rs);
        boolean rs = str.toUpperCase().contains(key.toUpperCase());
        return rs;
    }

    /**
     * Check if the string contains korean searchKey.
     * @param keywordPattern key word pattern.
     * @param str string.
     */
    private boolean checkKoreanKey(Pattern keywordPattern, String str) {
        // LogUtil.info(TAG, "checkKoreanKey str : " + str);
        boolean ret = false;
        if (keywordPattern.matcher(str).find()) {
            ret = true;
        }
        // LogUtil.info(TAG, "checkKoreanKey ret : " + ret);
        return ret;
    }

    private boolean checkKoKey(boolean isKorean, String key, String str) {
        return isKorean ? (key.charAt(0) ==  str.charAt(0)) : (str.toUpperCase().contains(key.toUpperCase()));
    }

    /**
     * Normalizer string.
     * @param str string.
     */
    private String normalizerString(String str) {
        StringBuilder strBui = new StringBuilder();
        String strTmp = "";
        for (int i = 0; i < str.length(); i++) {
            strBui.setLength(0);
            strBui.append(strTmp);
            String text = str.substring(i, (i + 1));
            strBui.append(normalizerAction(text));
            strTmp = strBui.toString();
        }
        return strTmp;
    }

    /**
     * Normalizer string for search.
     * @param inputText search string.
     */
    public String normalizerAction(String inputText) {
        /* The characters that cannot support in Normalizer is converted by a table */
        for (int i = 0; i < changeText[0].length; i++) {
            if (inputText.equals(changeText[0][i])) {
                return (changeText[1][i]);
            }
        }
        String outputText;
        /* Execute the Conversion */
        String outputTmp = Normalizer.normalize(inputText, Normalizer.Form.NFKD);
        Character firstChar = new Character(outputTmp.charAt(0));
        if ((firstChar.hashCode() >= KOREAN_FIRST_VOICE_START
            && firstChar.hashCode() <= KOREAN_FIRST_VOICE_END)
            || (firstChar.hashCode() >= KOREAN_FIRST_WORD_START
            && firstChar.hashCode() <= KOREAN_FIRST_WORD_END)
            || (firstChar.hashCode() >= KOREAN_FIRST_PIN_START
            && firstChar.hashCode() <= KOREAN_FIRST_PIN_END)) {
            outputText = outputTmp;
        } else {
            outputText = inputText;
        }

        /* Delete the specific font */
        if (outputText.length() > 1) {
            outputText = outputText.substring(0, 1);
        }

        return (outputText);
    }

    /**
     * Check artwork exist.
     * @param path Artwork patch.
     */
    private boolean isFileExists(String path) {
        LogUtil.info(TAG, " isFileExists --- path == " + path);
        boolean isFile = false;
        if (!TextUtils.isEmpty(path)) {
            try {
                File file = new File(path);
                isFile = file.exists();
                LogUtil.info(TAG, " isFileExists --- isFile == " + isFile);
            } catch (Exception excp) {
                LogUtil.error(TAG, " isFileExists --- e == " + excp.toString());
            }
        }
        return isFile;
    }

    @Override
    public List<IpodDevice> getIpodDevices() throws RemoteException {
        LogUtil.info(TAG, "getIpodDevices");
        if (UNITTEST) {
            // For Unit Test only
            mGetIpodDevices = true;
        }
        mIpodDeviceList.clear();
        for (IpodDevice ipodDevice : mIpodDevices.values()) {
            mIpodDeviceList.add(ipodDevice);
        }
        // mIpodDeviceList = new ArrayList<>(mIpodDevices.values());
        LogUtil.info(TAG, "getIpodDevices mIpodDeviceList size : " + mIpodDeviceList.size());
        for (int i = 0; i < mIpodDeviceList.size(); i++) {
            LogUtil.info(TAG, "getIpodDevices mIpodDeviceList:[" + i + "]");
            LogUtil.info(TAG, "USB Device:" + mIpodDeviceList.get(i).getUsbDevice() + " PortNo:"
                    + mIpodDeviceList.get(i).getPortNo());
        }
        return mIpodDeviceList;
    }

    @Override
    public void getArtworkData() throws RemoteException {
        LogUtil.info(TAG, "getArtworkData");
        long size = mIapController.iap_getArtworkSize(mCurrentDeviceHandle);
        LogUtil.info(TAG, "getArtworkData size : " + size);
        if (isFileExists(ARTWORK_PATH)) {
            mCallbackExecutor.onGettingArtworkDataSuccess(ARTWORK_PATH);
        } else {
            mCallbackExecutor.onGettingArtworkDataSuccess(null);
        }
    }

    @Override
    public int resetMediaList() {
        LogUtil.info(TAG, "resetMediaList");
        int size = mIapController.iap_resetMediaList(getCurrentDeviceHandle());
        LogUtil.info(TAG, "resetMediaList return size : " + size);
        synchronized (SYNCLOCK) {
            mDisplayMediaInfo = null;
        }
        return size;
    }

    @Override
    public int selectMediaList(int index, int level) {
        LogUtil.info(TAG, "selectMediaList index : " + index + " level : " + level);
        int size = mIapController.iap_selectMediaList(getCurrentDeviceHandle(), index, level);
        LogUtil.info(TAG, "selectMediaList return size : " + size);
        return size;
    }

    @Override
    public IpodMediaInfo getMediaList(int start, int count) {
        if (UNITTEST) {
            // For Unit Test only
            mGetMediaList = true;
        }
        LogUtil.info(TAG, "getMediaList start : " + start + " count : " + count);

        IpodMediaInfo mediaInfo =
            mIapController.iap_getMediaList(getCurrentDeviceHandle(), start, count);

        if (mediaInfo == null) {
            LogUtil.info(TAG, "getMediaList return IpodMediaInfo : null");
            return null;
        }
        if (mediaInfo.getMusicList() == null) {
            LogUtil.info(TAG, "getMediaList return IpodMediaInfo MusicList : null");
            return null;
        }
        LogUtil.info(
            TAG, "getMediaList ------ mediaInfo list size : " + mediaInfo.getMusicList().size());
        synchronized (SYNCLOCK) {
            if (mDisplayMediaInfo == null) {
                mDisplayMediaInfo = new IpodMediaInfo();
                LogUtil.info(TAG, "getMediaList mDisplayMediaInfo is null,and add first!");
                copyIpodMediaInfo(mDisplayMediaInfo, mediaInfo);
                mOldStart = start;
                mOldCount = count;
                return mediaInfo;
            }
            LogUtil.info(TAG, "getMediaList mOldStart : " + mOldStart + " start : " + start
                    + " mOldCount : " + mOldCount + " count : " + count);
            if (mDisplayMediaInfo.getCategoryType() != mediaInfo.getCategoryType()) {
                copyIpodMediaInfo(mDisplayMediaInfo, mediaInfo);
            } else if (mOldStart != start) {
                LogUtil.info(TAG, "getMediaList mOldStart != start mOldStart : " + mOldStart
                        + " start : " + start);
                ArrayList<MusicList> tmp = mDisplayMediaInfo.getMusicList();
                tmp.addAll(mediaInfo.getMusicList());
                // mDisplayMediaInfo.setMusicList(tmp);
                int size = mDisplayMediaInfo.getSize();
                size += mediaInfo.getSize();
                mDisplayMediaInfo.setSize(size);
                mDisplayMediaInfo.setEndIndex(mediaInfo.getEndIndex());
                mOldStart = start;
                mOldCount = count;
            }
        }
        LogUtil.info(TAG, "getMediaList ok! return IpodMediaInfo mediaInfo list size : "
                + mediaInfo.getMusicList().size());
        return mediaInfo;
    }

    @Override
    public IpodMediaInfo getCurPlayingList(int start, int count) {
        if (UNITTEST) {
            // For Unit Test only
            mGetMediaList = true;
        }
        LogUtil.info(TAG, "getCurPlayingList start : " + start + " count : " + count);
        IpodMediaInfo mediaInfo = mIapController.iap_getNowPlayingList(getCurrentDeviceHandle(),
                start, count);
        return mediaInfo;
    }

    @Override
    public int playSongByTrackIndex(int index) {
        LogUtil.info(TAG, "playSongByTrackIndex "
                + " index : " + index);
        int res = mIapController.iap_playSong(getCurrentDeviceHandle(), index);
        LogUtil.info(TAG, "playSongByTrackIndex res : " + res);
        return res;
    }

    @Override
    public boolean getIpodConnectStatus() {
        LogUtil.info(TAG, "getIpodConnectStatus");
        return mIapController.getIpodConnectStatus();
    }

    @Override
    public long getNowPlayingTrackIndex() {
        if (UNITTEST) {
            mPlayingTrackIndex = true;
            return -1;
        }
        LogUtil.info(TAG, "getNowPlayingTrackIndex");
        long trackIndex = mIapController.iap_getNowPlayingTrackIndex(getCurrentDeviceHandle());
        LogUtil.info(TAG, "getNowPlayingTrackIndex trackIndex : " + trackIndex);
        return trackIndex;
    }

    @Override
    public long getNumPlayingTracks() {
        if (UNITTEST) {
            mPlayingTrackNumber = true;
            return -1;
        }
        LogUtil.info(TAG, "getNumPlayingTracks");
        long total = mIapController.iap_getNumPlayingTracks(getCurrentDeviceHandle());
        LogUtil.info(TAG, "getNumPlayingTracks total : " + total);
        return total;
    }

    /**
     * Get current active device handle.
     * @param null.
     */
    public int getCurrentDeviceHandle() {
        if (!mIapController.getIpodActiveStatus()) {
            LogUtil.info(TAG, "getCurrentDeviceHandle return cp deviceHandle : "
                + mIapController.getCurrentCpDeviceHandle());
            return mIapController.getCurrentCpDeviceHandle();
        } else {
            LogUtil.info(TAG, "getCurrentDeviceHandle return ipod deviceHandle : "
                + mCurrentDeviceHandle);
            return mCurrentDeviceHandle;
        }
    }

    private List<IpodJumpIndexInfo> ipodJumpIndexList = new ArrayList<>();

    @Override
    public int getIpodJumpList() {
        LogUtil.info(TAG, "getIpodJumpList");
        mJumpHandler.removeMessages(ID_SEARCH_JUMP_INDEX);
        mJumpHandler.sendEmptyMessageDelayed(ID_SEARCH_JUMP_INDEX, DELAY_TIME);
        return IpodIapConst.IpodIapReturnTypeEnum.IAP_RET_OK.getVal();
    }

    private void copyIpodMediaInfo(IpodMediaInfo dec, IpodMediaInfo src) {
        dec.setSize(src.getSize());
        dec.setStartIndex(src.getStartIndex());
        dec.setCategoryType(src.getCategoryType());
        dec.setEndIndex(src.getEndIndex());
        dec.setLevel(src.getLevel());
        dec.setSubCount(src.getSubCount());
        dec.setTotalCount(src.getTotalCount());
        ArrayList<MusicList> musicLists = new ArrayList<>();
        musicLists.addAll(src.getMusicList());
        dec.setMusicList(musicLists);
    }

    private void searchIpodJumpList() {
        ipodJumpIndexList.clear();
        IpodMediaInfo tmpMediaInfo = new IpodMediaInfo();
        synchronized (SYNCLOCK) {
            if (mDisplayMediaInfo == null) {
                return;
            }
            copyIpodMediaInfo(tmpMediaInfo, mDisplayMediaInfo);
        }
        int count = tmpMediaInfo.getMusicList().size();

        String language;
        boolean isKorean = false;
        for (Map.Entry<String, List<String>> entry : mLanguageMap.entrySet()) {
            language = entry.getKey();
            for (int i = 0; i < entry.getValue().size(); i++) {
                for (int j = 0; j < count; j++) {
                    String initial = tmpMediaInfo.getMusicList().get(j).getInitial();
                    if (language.equals("ko")) {
                        initial = tmpMediaInfo.getMusicList().get(j).getKoName();
                        isKorean = true;
                    } else {
                        isKorean = false;
                    }
                    String jumpText = normalizerAction(initial);
                    if (checkKoKey(isKorean, entry.getValue().get(i), jumpText)) {
                        IpodJumpIndexInfo jumpIndexInfo = new IpodJumpIndexInfo();
                        jumpIndexInfo.setJumpIndex(tmpMediaInfo.getMusicList().get(j).getIndex());
                        jumpIndexInfo.setJumpSection(entry.getValue().get(i));
                        ipodJumpIndexList.add(jumpIndexInfo);
                        break;
                    }
                }
            }
        }
        for (int i = 0; i < ipodJumpIndexList.size(); i++) {
            LogUtil.info(TAG, "getIpodJumpList "
                    + "ipodJumpIndexList JumpSection : " + ipodJumpIndexList.get(i).getJumpSection()
                    + " ipodJumpIndexList JumpIndex : " + ipodJumpIndexList.get(i).getJumpIndex());
        }

        if (mCallbackExecutor != null && ipodJumpIndexList.size() > 0) {
            mCallbackExecutor.onGettingIpodJumpSuccess(ipodJumpIndexList);
        }
    }

    @Override
    public int playSongList(int trackIndex, String[] pidlist) throws RemoteException {
        LogUtil.info(TAG, "playSongList "
                + " trackIndex : " + trackIndex + " pidlist : " + Arrays.toString(pidlist));
        int res = mIapController.iap_playSongList(mCurrentDeviceHandle, trackIndex, pidlist);
        LogUtil.info(TAG, "playSongList res : " + res);
        return res;
    }

    @Override
    public int playCurrentAllSongs(int bchangeMode) throws RemoteException {
        LogUtil.info(TAG, "playCurrentAllSongs "
                + " bchangeMode : " + bchangeMode);
        int res = mIapController.iap_playCurrentAllSongs(mCurrentDeviceHandle, bchangeMode);
        LogUtil.info(TAG, "playCurrentAllSongs res : " + res);
        return res;
    }

    @Override
    public int shufflePlayCurrentAllSongs(int bchangeMode) throws RemoteException {
        LogUtil.info(TAG, "shufflePlayCurrentAllSongs "
                + " bchangeMode : " + bchangeMode);
        int res = mIapController.iap_shufflePlayCurrentAllSongs(mCurrentDeviceHandle, bchangeMode);
        LogUtil.info(TAG, "shufflePlayCurrentAllSongs res : " + res);
        return res;
    }

    @Override
    public IpodMediaInfo getSubContentsAllMediaItems(int startIndex, int count)
        throws RemoteException {
        LogUtil.info(TAG, "getSubContentsAllMediaItems "
                + " startIndex : " + startIndex + " count : " + count);
        IpodMediaInfo ipodMediaInfo =
            mIapController.iap_getSubContentsAllMediaItems(mCurrentDeviceHandle, startIndex, count);
        LogUtil.info(TAG, "getSubContentsAllMediaItems ipodMediaInfo : " + ipodMediaInfo);
        return ipodMediaInfo;
    }

    @Override
    public int playSongByPid(int trackPid) throws RemoteException {
        LogUtil.info(TAG, "playSongByPid "
                + " trackPid : " + trackPid);
        int res = mIapController.iap_playSong(mCurrentDeviceHandle, trackPid);
        LogUtil.info(TAG, "playSongByPid res : " + res);
        return res;
    }

    @Override
    public String getDeviceName() throws RemoteException {
        LogUtil.info(TAG, "playSongByPid ");
        String res = mIapController.iap_getDeviceName(mCurrentDeviceHandle);
        LogUtil.info(TAG, "playSongByPid string : " + res);
        return res;
    }

    @Override
    public void startBtConnectionUpdates() {}

    @Override
    public void stopBtConnectionUpdates() {}

    @Override
    public void registerIpodIapServiceListener(IIpodIapServiceListener listener) {
        if (listener != null) {
            mIpodIapPlayerListeners.register(listener);
        }
    }

    @Override
    public void unregisterIpodIapServiceListener(IIpodIapServiceListener listener) {
        if (listener != null) {
            mIpodIapPlayerListeners.unregister(listener);
        }
    }

    /**
     * Delete device via handle
     * @param null.
     */
    public void deleteDevice(int handle) {
        if (mIpodDevices.containsKey(String.valueOf(handle))) {
            mIpodDevices.remove(String.valueOf(handle));
        }
    }
}
