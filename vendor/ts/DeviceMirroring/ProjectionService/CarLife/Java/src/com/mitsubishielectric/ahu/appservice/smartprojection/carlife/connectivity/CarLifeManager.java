///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    CarLifeManager.java
/// @brief   The module communicate with native carlife server.
/// @details The module communicate with native carlife server.
/// @version 1.0
/// @author  yinyn
/// @date    2019-01-11
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                        NAME                  DESCRIPTION
/// 2019-01-11                  yinyn                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.Parcel;
import android.view.Surface;
import java.util.Vector;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.adapter.CarLifeAudioRsAdapter;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.adapter.CarLifeMicAdapter;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.adapter.MediaInfoAdapter;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.adapter.MediaInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.adapter.TbtInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.adapter.LocationInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.ipod.IapController;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.Constant;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.StatusConst;

/**
 * CarLifeManager communicate with jni.
 */
class CarLifeManager {
    static {
        System.loadLibrary("carlifeservicejni");
        native_init();
    }

    private static final String TAG = "CarLifeManager";
    private static final int MSG_CARLIFE_CONNECT_SUCCESS = 0;
    private static final int MSG_CARLIFE_CONNECT_FAILURE = 1;
    private static final int MSG_CARLIFE_CONNECT = 2;
    private static final int MSG_CARLIFE_ONDISCONNECT = 3;
    private static final int MSG_CARLIFE_TOUCH_EVENT = 4;
    private static final int MSG_CARLIFE_VIDEO_SHOW = 5;
    private static final int MSG_CARLIFE_VIDEO_HIDE = 6;
    private static final int MSG_CARLIFE_VIDEO_INIT_DONE = 7;
    private static final int MSG_CARLIFE_DISCONNECT = 8;
    private static final int MSG_CARLIFE_APP_GO_BACKGROUND = 9;
    private static final int MSG_CARLIFE_APP_GO_FOREGROUND = 10;
    private static final int MSG_CARLIFE_APP_GO_DESKTOP = 11;
    private static final int MSG_CARLIFE_TEL_STATE = 12;
    private static final int MSG_CARLIFE_AUDIO_FOCUS_CHANGE = 13;
    private static final int MSG_CARLIFE_MODULE_STATE_CHANGED = 14;
    private static final int MSG_CARLIFE_SEND_KEY_EVENT = 15;
    private static final int MSG_CARLIFE_BT_CALL_STATE_CHANGE = 16;
    private static final int MSG_CARLIFE_BT_IDENTIFY_REQUEST = 17;
    private static final int MSG_CARLIFE_BT_HFP_CONNECTION = 18;
    private static final int MSG_CARLIFE_SEND_BT_HFP_RESPONSE = 19;
    private static final int MSG_CARLIFE_BT_HFP_INDICATION = 20;
    private static final int MSG_CARLIFE_SEND_BT_HFP_STATUS_RESPONE = 21;
    private static final int MSG_CARLIFE_BT_IDENTIFY_RESULT = 22;
    private static final int MSG_CARLIFE_CONNECT_EXCEPTION = 23;
    private static final int MSG_CARLIFE_SET_STATISTICS_INFO = 24;
    private static final int MSG_CARLIFE_DETECT_USB_DISCONNECT = 25;
    private static final int MSG_CARLIFE_SEND_MODULE_CONTROL = 26;
    private static final int MSG_CARLIFE_STOP_NAVI_EVENT = 27;
    private static final int MSG_CARLIFE_ON_VIDEO_DATA_CACHED = 28;
    private static final int MSG_CARLIFE_CONNECT_FAILED = 29;
    private static final int MSG_CARLIFE_MD_INFO = 30;
    private static final int MSG_CARLIFE_CMD_GO_TO_FOREGROUND = 31;

    // add for change media progress from s to ms
    private static final int CARLIFE_MEDIA_PROGRESS_CHANGE = 1000;
    private static CarLifeManager instance = null;

    private HandlerThread mHandlerThread;
    private static EventHandler mEventHandler;
    private CarLifeConnectListener mConnectListener;
    private Vector<CarLifeManagerListener> mListeners;
    private static int mMDWidth = 0;
    private static int mMDHeight = 0;
    private int mHuWidth = 0;
    private int mHuHeight = 0;
    private Context mContext = null;
    private static String cuid;
    private String mManufacturer;
    private String mModel;
    private String mRelease;
    private IapController mIapController;
    private StatusConst.ConnectErrorCode mErrorCode;

    private static final int SLEEP_INTERVAL = 500;

    private static boolean isShowing = false;

    // private static CarlifeHfpAdapter adapter = null;
    // private static CarLifeMicAdapter mAdapter = null;
    // private static CarLifeAudioRsAdapter sAudioRsAdapter;
    // private static CarlifeNaviAdapter sNaviAdapter;

    private CarLifeManager() {
        mHandlerThread = new HandlerThread("CarLifeManager");
        mHandlerThread.start();
        mEventHandler = new EventHandler(this, mHandlerThread.getLooper());
        mListeners = new Vector<CarLifeManagerListener>();
        native_setup();
        mErrorCode = StatusConst.ConnectErrorCode.INVALID_CODE;
    }

    protected static synchronized CarLifeManager getInstance() {
        if (instance == null) {
            instance = new CarLifeManager();
        }

        return instance;
    }

    protected void setContext(Context context) {
        LogUtil.info(TAG,"setContext:" + context);
        mContext = context;
        // adapter = new CarlifeHfpAdapter(this, mContext);
        // mAdapter= new CarLifeMicAdapter(this, mContext);
        // sAudioRsAdapter = CarLifeAudioRsAdapter.getInstance(this, mContext);
        // sNaviAdapter = CarlifeNaviAdapter.getInstance(this, mContext);
    }

    protected void setConnectListener(CarLifeConnectListener listener) {
        LogUtil.info(TAG,"setConnectListener:" + listener);
        mConnectListener = listener;
    }

    /**
     * set listener.
     *
     * @param listener callback listener
     */
    protected void setCarLifeManagerListener(CarLifeManagerListener listener) {
        LogUtil.info(TAG,"setCarLifeManagerListener:" + listener);
        if (listener != null) {
            synchronized (mListeners) {
                mListeners.add(listener);
            }
        }
    }

    protected void setCuid(String cuid) {
        LogUtil.info(TAG,"setCuid:" + cuid);
        this.cuid = cuid;
        // TODO
        // this.cuid = "601037VB3131J4200025";
    }

    /**
     * set HU info.
     *
     * @param manufacturer HU manufacturer’s name.
     * @param model HU model number.
     * @param release Release version name of HU system.
     */
    protected void setHuInfo(String manufacturer, String model, String release) {
        LogUtil.info(TAG,"setHuInfo manufacturer:" + manufacturer + " model:" + model + " release:" + release);
        mManufacturer = manufacturer;
        mModel = model;
        mRelease = release;
    }

    /**
     * remove listener.
     *
     * @param listener callback listener
     */
    protected void removeCarLifeManagerListener(CarLifeManagerListener listener) {
        LogUtil.info(TAG,"removeCarLifeManagerListener:" + listener);
        if (listener != null) {
            synchronized (mListeners) {
                mListeners.remove(listener);
            }
        }
    }

    /**
     * clear listener.
     *
     * @param listener callback listener
     */
    protected void clearCarLifeManagerListener() {
        LogUtil.info(TAG, "clearCarLifeManagerListener");
        synchronized (mListeners) {
            mListeners.clear();
        }
    }

    protected void connect(String ip) {
        LogUtil.info(TAG, "[connect]ip === " + ip);
        mErrorCode = StatusConst.ConnectErrorCode.INVALID_CODE;
        mEventHandler.obtainMessage(MSG_CARLIFE_CONNECT, -1, -1, ip)
                .sendToTarget();
    }

    protected void disconnect() {
        LogUtil.info(TAG, "[CarLifeManager][disconnect]");
        CarLifeAudioRsAdapter.getInstance().clearMediaInfo();
        mHuWidth = 0;
        mHuHeight = 0;
        mEventHandler.obtainMessage(MSG_CARLIFE_DISCONNECT, -1, -1, null)
                .sendToTarget();
        isShowing = false;
        clearCarLifeManagerListener();
    }

    protected void videoShow(Surface surface, int width, int height) {
        LogUtil.info(TAG, "[CarLifeManager][videoShow] suface === " + surface
                     + "  width === " + width
                     + "height === " + height
                     + "isShowing " + isShowing);
        mHuWidth = width;
        mHuHeight = height;
        if (surface != null && !isShowing) {
            mEventHandler.obtainMessage(MSG_CARLIFE_VIDEO_SHOW, width, height,
                                        surface).sendToTarget();
            isShowing = true;
        }
        // native_videoShow(surface, width, height);
    }

    protected void videoHide() {
        LogUtil.info(TAG, "[CarLifeManager][videoHide]");
        if (isShowing) {
            mEventHandler.obtainMessage(MSG_CARLIFE_VIDEO_HIDE, -1, -1, null)
                    .sendToTarget();
            // native_videoHide();
            isShowing = false;
        }
    }

    protected void audioFocusChange(int type, int focusChange) {
        LogUtil.info(TAG, "[CarLifeManager][audioFocusChange] type:" + type + " focusChange:"
                + focusChange);
        mEventHandler.obtainMessage(MSG_CARLIFE_AUDIO_FOCUS_CHANGE, type,
                focusChange, null).sendToTarget();
    }

    protected void stopCarlifeNavi(int state) {
        LogUtil.info(TAG, "[CarLifeManager][stopCarlifeNavi] state:" + state);
        mEventHandler.obtainMessage(MSG_CARLIFE_STOP_NAVI_EVENT, state,
                -1, null).sendToTarget();
    }

    protected void btCallStateChange(int state) {
        LogUtil.info(TAG, "[CarLifeManager][btCallStateChange] state:" + state);
        mEventHandler.obtainMessage(MSG_CARLIFE_BT_CALL_STATE_CHANGE, state,
                -1, null).sendToTarget();
    }

    protected void sendTouchEvent(int action, int x, int y) {
        LogUtil.info(TAG, "[CarLifeManager][sendTouchEvent] action:" + action + "  x === " + x + " "
                + " y " + "===" + y);
        if (mHuWidth != 0 && mHuHeight != 0) {
            int x1 = (int) (x * mMDWidth / mHuWidth);
            int y1 = (int) (y * mMDHeight / mHuHeight);
            mEventHandler
                    .obtainMessage(MSG_CARLIFE_TOUCH_EVENT, x1, y1, action)
                    .sendToTarget();
            // native_sendTouchEvent(action, x, y);
        }
    }

    protected void sendKeyEvent(int keyCode) {
        LogUtil.info(TAG, "[CarLifeManager][sendKeyEvent] keyCode === " + keyCode);
        mEventHandler.obtainMessage(MSG_CARLIFE_SEND_KEY_EVENT,
                                    keyCode,
                                    -1,
                                    null).sendToTarget();
    }

    protected void sendModuleControl(int moduleId, int statusId) {
        LogUtil.info(TAG, "[CarLifeManager][sendModuleControl][ moduleId ===" + moduleId
                     + "  statusId === " + statusId + "]");
        mEventHandler.obtainMessage(MSG_CARLIFE_SEND_MODULE_CONTROL,
                                    moduleId,
                                    statusId,
                                    null).sendToTarget();
    }

    protected void cmdGoToForeground() {
        LogUtil.info(TAG,"cmdGoToForeground");
        mEventHandler.obtainMessage(MSG_CARLIFE_CMD_GO_TO_FOREGROUND,null).sendToTarget();
    }

    protected void sendBtIdentifyRequest(String address, String name) {
        // try {
        //     Thread.sleep(SLEEP_INTERVAL);
        // } catch (InterruptedException exception) {
        //     exception.printStackTrace();
        // }
        // LogUtil.info(TAG, "[CarLifeManager][sendBtIdentifyRequest] address : " + address + ",name :"
        //              + name);
        // Parcel parcel = Parcel.obtain();
        // parcel.writeString(address);
        // parcel.writeString(name);
        // mEventHandler.obtainMessage(MSG_CARLIFE_BT_IDENTIFY_REQUEST, parcel).sendToTarget();
        //native_sendBtIdentifyRequest(address, name);
    }

    protected void sendBtHfpConnection(int state, String address, String name) {
        // LogUtil.info(TAG, "[CarLifeManager][sendBtHfpConnection] state === "
        //              + state + ",address === "
        //              + address + "  name === " + name);
        // Parcel parcel = Parcel.obtain();
        // parcel.writeInt(state);
        // parcel.writeString(address);
        // parcel.writeString(name);
        // mEventHandler.obtainMessage(MSG_CARLIFE_BT_HFP_CONNECTION, parcel).sendToTarget();
        //native_sendBtHfpConnection(state, address, name);
    }

    protected void sendBtHfpResponse(int status, int command, int dtmfCode) {
        // LogUtil.info(TAG, "[CarLifeManager][sendBtHfpResponse] status === "
        //              + status + ",command === "
        //              + command + "  dtmfCode === " + dtmfCode);
        // Parcel parcel = Parcel.obtain();
        // parcel.writeInt(status);
        // parcel.writeInt(command);
        // parcel.writeInt(dtmfCode);
        // mEventHandler.obtainMessage(MSG_CARLIFE_SEND_BT_HFP_RESPONSE, parcel).sendToTarget();
        //natvie_sendBtHfpResponse(status, command, dtmfCode);
    }

    protected void sendBtHfpIndication(int state, String phoneNum,
            String phoneName, String address) {
        // LogUtil.info(TAG, "[CarLifeManager][sendBtHfpIndication] state === " + state + " phoneNum:"
        //     + phoneNum + " phoneName === " + phoneName + ", address === " + address);
        // Parcel parcel = Parcel.obtain();
        // parcel.writeInt(state);
        // parcel.writeString(phoneNum);
        // parcel.writeString(phoneName);
        // parcel.writeString(address);
        // mEventHandler.obtainMessage(MSG_CARLIFE_BT_HFP_INDICATION, parcel).sendToTarget();
        //native_sendBtHfpIndication(state, phoneNum, phoneName, address);
    }

    protected void sendBtHfpStatusRespone(int status, int type) {
        LogUtil.info(TAG, "[CarLifeManager][sendBtHfpStatusRespone]");
        mEventHandler.obtainMessage(MSG_CARLIFE_SEND_BT_HFP_STATUS_RESPONE, status,
                type, null).sendToTarget();
        //native_sendBtHfpStatusRespone(status, type);
    }

    protected void detectUsbDisconnect() {
        LogUtil.info(TAG, "[CarLifeManager][detectUsbDisconnect]");
        mEventHandler.obtainMessage(MSG_CARLIFE_DETECT_USB_DISCONNECT, -1, -1, null).sendToTarget();
    }

    protected void notifyConnectFailed() {
        LogUtil.info(TAG, "[CarLifeManager][notifyConnectFailed]");
        mEventHandler.obtainMessage(MSG_CARLIFE_CONNECT_FAILURE, -1, -1, null)
                .sendToTarget();
    }

    protected int getCarLifeState() {
        return native_getCarLifeState();
    }

    /**
     * resetUsbDevice.
     *
     * @param deviceName deviceName
     */
    // protected void resetUsbDevice(String deviceName) {
    //     if (deviceName == null
    //             || deviceName.length() == 0
    //             || deviceName.equals("")) {
    //         LogUtil.info("input deviceName is empty return");
    //         return;
    //     }

    //     native_resetUsbDevice(deviceName);
    // }

    // @Override
    // protected void finalize() {
    //     native_finalize();
    // }

    protected static void onConnectSuccess() {
        mEventHandler.obtainMessage(MSG_CARLIFE_CONNECT_SUCCESS, -1, -1, null)
                .sendToTarget();
    }

    protected static void onConnectFailure() {
        mEventHandler.obtainMessage(MSG_CARLIFE_CONNECT_FAILURE, -1, -1, null)
                .sendToTarget();
    }

    protected static void onConnectException(int exception) {

    }

    protected static void onDisconnect() {
        LogUtil.info(TAG, "[CarLifeManager][onDisconnect]");
        mEventHandler.obtainMessage(MSG_CARLIFE_ONDISCONNECT).sendToTarget();

    }

    protected static void onAppGoBackground() {
        mEventHandler
                .obtainMessage(MSG_CARLIFE_APP_GO_BACKGROUND, -1, -1, null)
                .sendToTarget();
    }

    protected static void onAppGoForeground() {
        mEventHandler
                .obtainMessage(MSG_CARLIFE_APP_GO_FOREGROUND, -1, -1, null)
                .sendToTarget();
    }

    protected static void onGoToDesktop() {
        mEventHandler.obtainMessage(MSG_CARLIFE_APP_GO_DESKTOP, -1, -1, null)
                .sendToTarget();
    }

    protected static void onModuleStateChanged(int module, int state) {
        mEventHandler.obtainMessage(MSG_CARLIFE_MODULE_STATE_CHANGED, module, state)
                .sendToTarget();
    }

    protected static void onBtIdentifyResultInd(int status, String address) {
        // if (adapter != null) {
        //     adapter.onBtIdentifyResultInd(status, address);
        // }
        // Parcel parcel = Parcel.obtain();
        // parcel.writeInt(status);
        // parcel.writeString(address);
        // mEventHandler.obtainMessage(MSG_CARLIFE_BT_IDENTIFY_RESULT, parcel).sendToTarget();
    }

    protected static void onFeatureConfigureFinish() {

    }

    protected static void onStartBtAutoPairRequest(int ostype, String mdaddress) {

    }

    // protected static void onMdBtPairInfo(String btAdress,
    //                                      String passKey,
    //                                      String hash,
    //                                      String randomizer,
    //                                      String uuid,
    //                                      String name,
    //                                      int status) {
    // }

    protected static void onMediaProgressChanged(int progress) {
        progress = progress / CARLIFE_MEDIA_PROGRESS_CHANGE;
        // LogUtil.info(TAG, "onMediaProgressChanged " + progress);
        MediaInfoAdapter.getInstance().setProgress(progress);
        MediaInfoAdapter.getInstance().notifyMediaProgressChanged();
    }

    protected static void onMediaInfoChanged(MediaInfo mediaInfo) {
        // LogUtil.info(TAG, "onMediaInfoChanged "
        // + "source " + mediaInfo.getSource()
        // + " song " + mediaInfo.getSong()
        // + " artist " + mediaInfo.getArtist()
        // + " album " + mediaInfo.getAlbum()
        // + " albumArt " + mediaInfo.getAlbumArt()
        // + " songId " + mediaInfo.getSongId()
        // + " duration " + mediaInfo.getDuration()
        // + " playlistNum " + mediaInfo.getPlaylistNum()
        // + " mode " + mediaInfo.getMode());
        CarLifeAudioRsAdapter.getInstance().setMediaInfo(mediaInfo);
        MediaInfoAdapter.getInstance().setMediaInfo(mediaInfo);
        MediaInfoAdapter.getInstance().notifyMediaMetadataChange();
    }

    protected static void onTbtInfoChanged(TbtInfo tbtInfo) {
        // LogUtil.info(TAG, "onTbtInfoChanged "
        //     + "roadName " + tbtInfo.getRoadName()
        //     + " action " + tbtInfo.getAction()
        //     + " nextTurn " + tbtInfo.getNextTurn()
        //     + " totalDistance " + tbtInfo.getTotalDistance()
        //     + " remainDistance " + tbtInfo.getRemainDistance()
        //     + " time " + tbtInfo.getTime());
    }

    protected static void onMdInfo(String mdBtAddr) {
        // LogUtil.info(TAG, "onMdInfo mdBtAddr = " + mdBtAddr);
        mEventHandler.obtainMessage(MSG_CARLIFE_MD_INFO, -1, -1, mdBtAddr).sendToTarget();
    }

    protected static void onMediaPlayStatusChanged(int status) {
        // LogUtil.info(TAG, "onMediaPlayStatusChanged " + progress);
        MediaInfoAdapter.getInstance().setMediaPlayStatus(status);
        MediaInfoAdapter.getInstance().updateMediaPlayStatus();
    }

    protected static void onBtHfpRequest(int command, String phoneNum, int dtmfCode) {
        // if (adapter != null) {
        //     adapter.onBtHfpRequest(command, phoneNum, dtmfCode);
        // }
    }

    protected static void doBtHfpRequest(int command) {
        LogUtil.info(TAG, "[CarLifeManager][doBtHfpRequest] command === " + command);
        // if (adapter != null) {
        //     adapter.doBtHfpRequest(command);
        // }
    }

    protected static void onBtHfpStatusRequest(int type) {
        // if (adapter != null) {
        //     adapter.onBtHfpStatusRequest(type);
        // }
    }

    protected static void onTelState(int state) {
        mEventHandler.obtainMessage(MSG_CARLIFE_TEL_STATE,
                                    state,
                                    -1,
                                    null).sendToTarget();
    }

    protected static int onInputStreamCheck() {
        if (CarLifeMicAdapter.getInstance().inputStreamCheck()) {
            return 0;
        } else {
            return -1;
        }
    }

    protected static int onRequestAudioFocus(int type) {
        return CarLifeAudioRsAdapter.getInstance().requestAudioFocus(type);
    }

    protected static int onAbondomAudioFocus(int type) {
        return CarLifeAudioRsAdapter.getInstance().abondomAudioFocus(type);
    }

    protected static int onRequestMicResource() {
        // mAdapter.NotifyVREnable(false);
        LogUtil.debug(TAG, "onRequestMicResource");
        return CarLifeMicAdapter.getInstance().requestMicFocus();
    }

    protected static int onAbandonMicResource() {
        // mAdapter.NotifyVREnable(true);
        LogUtil.debug(TAG, "onAbandonMicResource");
        return CarLifeMicAdapter.getInstance().abondomMicFocus();
    }

    protected static void onCarlifeServerDied() {
        mEventHandler.obtainMessage(MSG_CARLIFE_CONNECT_FAILURE, -1, -1, null)
                .sendToTarget();
    }

    protected static void onMdDisplay(int w, int h, int f) {
        LogUtil.info(TAG, "onMdDisplay width = " + w + ", height =" + h);
        mMDWidth = w;
        mMDHeight = h;
        mEventHandler.obtainMessage(MSG_CARLIFE_VIDEO_INIT_DONE, -1, -1, null)
                .sendToTarget();
    }

    protected static void onVideoDataReceiveTimeout() {
        LogUtil.info(TAG, "onVideoDataReceiveTimeout");
        mEventHandler.obtainMessage(MSG_CARLIFE_CONNECT_EXCEPTION, -1, -1, null)
                .sendToTarget();
    }

    protected static void onVideoDataCached() {
        LogUtil.info(TAG, "onVideoDataCached");
        mEventHandler.obtainMessage(MSG_CARLIFE_ON_VIDEO_DATA_CACHED, -1, -1, null)
                .sendToTarget();
    }

    private class EventHandler extends Handler {
        private CarLifeManager mCarLifeManager;

        protected EventHandler(CarLifeManager cm, Looper looper) {
            super(looper);
            mCarLifeManager = cm;
        }

        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case MSG_CARLIFE_CONNECT_SUCCESS:
                    if (mConnectListener != null) {
                        mConnectListener.onConnectSuccess();
                        // adapter.onCarlifeConnectSuccess();
                    }
                    break;
                case MSG_CARLIFE_CONNECT_FAILURE:
                    if (mConnectListener != null) {
                        mConnectListener.onConnectFailure(MSG_CARLIFE_CONNECT_FAILED);
                    }
                    break;
                case MSG_CARLIFE_CONNECT:
                    //todo vehicle unique id
                    // cuid = "601037VB3131J4200025";
                    // android.diagnosis.DiagManager dm = (android.diagnosis.DiagManager) mContext
                    //         .getSystemService(Context.DIAGNOS_SERVICE);
                    // //avoid get_Production_Infomation is not ready when system is just started
                    // try {
                    //     byte[] info = dm.get_Production_Infomation();
                    //     android.diagnosis.function.MonitorConfig.ProductionInfo pi = new android
                    //             .diagnosis.function.MonitorConfig.ProductionInfo();
                    //     pi.decode(info);
                    //     cuid = pi.vSNVersionGet();
                    // } catch (NullPointerException ex) {
                    //     LogUtils.e(TAG, "NullPointerException:" + ex.toString());
                    //     cuid = "00000000";
                    // }
                    // LogUtil.info(TAG, "cuid:" + cuid);
                    mCarLifeManager.native_setHuInfo(mManufacturer, mModel, mRelease);
                    int ret = mCarLifeManager.native_connect((String) msg.obj, cuid);

                    LogUtil.info(TAG, "CarLife connect ret === " + ret);
                    if ((ret == 0) && (mConnectListener != null)) {
                        mConnectListener.onConnectSuccess();
                        // adapter.onCarlifeConnectSuccess();
                    } else if (mConnectListener != null) {
                        MediaInfoAdapter.getInstance().clearMediaStateAndMetaData();
                        if (ret == Constant.PROTOCOL_NEGOTIATION_LOWER_THAN_ANDROID_5) {
                            LogUtil.info(TAG, "PROTOCOL_NEGOTIATION_LOWER_THAN_ANDROID_5");
                            mConnectListener.onConnectFailure(
                                Constant.PROTOCOL_NEGOTIATION_LOWER_THAN_ANDROID_5);
                        } else {
                            LogUtil.info(TAG, "native_connect error " + ret);
                            if (mErrorCode != StatusConst.ConnectErrorCode.WIRE_CONNECT_TIMEOUT) {
                                mConnectListener.onConnectFailure(ret);
                            } else {
                                LogUtil.info(TAG, "WIRE_CONNECT_TIMEOUT do nothing!");
                            }
                        }
                    }

                    break;
                case MSG_CARLIFE_DISCONNECT:
                    mCarLifeManager.native_disconnect();
                    // if (sAudioRsAdapter != null) {
                    //     sAudioRsAdapter.carlifeDisconnect();
                    // }
                    break;
                case MSG_CARLIFE_ONDISCONNECT:
                    // if (sAudioRsAdapter != null) {
                    //     sAudioRsAdapter.carlifeDisconnect();
                    // }
                    // if (adapter != null) {
                    //     adapter.onCarlifeDisconnect();
                    // }
                    if (mConnectListener != null) {
                        mConnectListener.onDisconnect();
                    }
                    break;
                case MSG_CARLIFE_VIDEO_INIT_DONE: {
                    if (mListeners != null) {
                        synchronized (mListeners) {
                            for (final CarLifeManagerListener listener : mListeners) {
                                listener.onVideoInitDone();
                            }
                        }
                    }
                }
                break;
                case MSG_CARLIFE_APP_GO_BACKGROUND: {
                    if (mListeners != null) {
                        synchronized (mListeners) {
                            for (final CarLifeManagerListener listener : mListeners) {
                                listener.onAppGoBackground();
                            }
                        }
                    }
                }
                break;
                case MSG_CARLIFE_APP_GO_FOREGROUND: {
                    if (mListeners != null) {
                        synchronized (mListeners) {
                            for (final CarLifeManagerListener listener : mListeners) {
                                listener.onAppGoForeground();
                            }
                        }
                    }
                }
                break;
                case MSG_CARLIFE_APP_GO_DESKTOP: {
                    if (mListeners != null) {
                        synchronized (mListeners) {
                            for (final CarLifeManagerListener listener : mListeners) {
                                listener.onGoToDesktop();
                            }
                        }
                    }
                }
                break;
                case MSG_CARLIFE_MODULE_STATE_CHANGED: {
                    if (mListeners != null) {
                        synchronized (mListeners) {
                            for (final CarLifeManagerListener listener : mListeners) {
                                listener.onModuleStateChanged(msg.arg1, msg.arg2);
                            }
                        }
                    }
                    // if (sNaviAdapter != null) {
                    //     sNaviAdapter.onModuleStateChanged(msg.arg1, msg.arg2);
                    // }
                }
                break;
                case MSG_CARLIFE_TEL_STATE: {
                    if (mListeners != null) {
                        synchronized (mListeners) {
                            for (final CarLifeManagerListener listener : mListeners) {
                                listener.onTelState(msg.arg1);
                            }
                        }
                    }
                }
                break;
                case MSG_CARLIFE_TOUCH_EVENT:
                    int touchX = msg.arg1;
                    int touchY = msg.arg2;
                    int action = (Integer) msg.obj;
                    mCarLifeManager.native_sendTouchEvent(action, touchX, touchY);
                    break;
                case MSG_CARLIFE_VIDEO_SHOW:
                    mCarLifeManager.native_videoShow((Surface) msg.obj, msg.arg1,
                            msg.arg2);
                    break;
                case MSG_CARLIFE_VIDEO_HIDE:
                    mCarLifeManager.native_videoHide();
                    break;
                case MSG_CARLIFE_AUDIO_FOCUS_CHANGE:
                    mCarLifeManager.native_onAudioFocusChange(msg.arg1, msg.arg2);
                    break;
                case MSG_CARLIFE_BT_CALL_STATE_CHANGE:
                    mCarLifeManager.native_onBtCallStateChange(msg.arg1);
                    break;
                case MSG_CARLIFE_SEND_KEY_EVENT:
                    mCarLifeManager.native_sendKeyEvent(msg.arg1);
                    break;
                case MSG_CARLIFE_BT_IDENTIFY_REQUEST:
                    if (msg.obj instanceof Parcel) {
                        Parcel parcel = (Parcel) msg.obj;
                        parcel.setDataPosition(0);
                        String address = parcel.readString();
                        String name = parcel.readString();
                        parcel.recycle();
                        mCarLifeManager.native_sendBtIdentifyRequest(address, name);
                    }
                    break;
                case MSG_CARLIFE_BT_HFP_CONNECTION:
                    if (msg.obj instanceof Parcel) {
                        Parcel parcel = (Parcel) msg.obj;
                        parcel.setDataPosition(0);
                        int state = parcel.readInt();
                        String address = parcel.readString();
                        String name = parcel.readString();
                        parcel.recycle();
                        mCarLifeManager.native_sendBtHfpConnection(state, address, name);
                    }
                    break;
                case MSG_CARLIFE_SEND_BT_HFP_RESPONSE:
                    if (msg.obj instanceof Parcel) {
                        Parcel parcel = (Parcel) msg.obj;
                        parcel.setDataPosition(0);
                        int status = parcel.readInt();
                        int command = parcel.readInt();
                        int dtmfCode = parcel.readInt();
                        parcel.recycle();
                        mCarLifeManager.natvie_sendBtHfpResponse(status, command, dtmfCode);
                    }
                    break;
                case MSG_CARLIFE_BT_HFP_INDICATION:
                    if (msg.obj instanceof Parcel) {
                        Parcel parcel = (Parcel) msg.obj;
                        parcel.setDataPosition(0);
                        int state = parcel.readInt();
                        String phoneNum = parcel.readString();
                        String phoneName = parcel.readString();
                        String address = parcel.readString();
                        parcel.recycle();
                        mCarLifeManager.native_sendBtHfpIndication(state, phoneNum, phoneName,
                                address);
                    }
                    break;
                case MSG_CARLIFE_SEND_BT_HFP_STATUS_RESPONE:
                    mCarLifeManager.native_sendBtHfpStatusRespone(msg.arg1, msg.arg2);
                    break;
                case MSG_CARLIFE_BT_IDENTIFY_RESULT:
                    if (mListeners != null) {
                        synchronized (mListeners) {
                            if (msg.obj instanceof Parcel) {
                                Parcel parcel = (Parcel) msg.obj;
                                parcel.setDataPosition(0);
                                int status = parcel.readInt();
                                String address = parcel.readString();
                                for (final CarLifeManagerListener listener : mListeners) {
                                    listener.onBtIdentifyResultInd(status, address);
                                }
                                parcel.recycle();
                            }
                        }
                    }
                    break;
                case MSG_CARLIFE_CONNECT_EXCEPTION:
                    if (mConnectListener != null) {
                        mConnectListener.onConnectException(0);
                    }
                    break;
                case MSG_CARLIFE_DETECT_USB_DISCONNECT:
                    mCarLifeManager.native_detectUsbDisconnect();
                    break;
                case MSG_CARLIFE_SEND_MODULE_CONTROL:
                    mCarLifeManager.native_sendModuleControl(msg.arg1, msg.arg2);
                    break;
                case MSG_CARLIFE_STOP_NAVI_EVENT:
                    mCarLifeManager.native_stopCarlifeNavi(msg.arg1);
                    break;
                case MSG_CARLIFE_ON_VIDEO_DATA_CACHED:
                    if (mListeners != null) {
                        synchronized (mListeners) {
                            for (final CarLifeManagerListener listener : mListeners) {
                                listener.onVideoDataCached();
                            }
                        }
                    }
                    break;
                case MSG_CARLIFE_MD_INFO:
                    if (mConnectListener != null) {
                        mConnectListener.onMdBtAddress((String)msg.obj);
                    }
                    break;
                case MSG_CARLIFE_CMD_GO_TO_FOREGROUND:
                    native_cmdGoToForeground();
                    break;
                default:
                    LogUtil.info(TAG, "Unknown message type " + msg.what);
                    break;
            }
        }
    }

    protected void sendVehicleGear(int gear) {
        // LogUtil.info(TAG,"sendVehicleGear:" + gear);
        native_sendVehicleGear(gear);
    }

    protected void sendVehicleGps(LocationInfo locationInfo) {
        // LogUtil.info(TAG, "sendVehicleGps:");
        native_sendVehicleGps(locationInfo);
    }

    protected void sendVehicleVelocity(int velocity) {
        // LogUtil.info(TAG,"sendVehicleVelocity:" + velocity);
        native_sendVehicleVelocity(velocity);
    }

    protected void sendVehicleAcceleration(
        float accelerationX,
        float accelerationY,
        float accelerationZ
    ) {
        // LogUtil.info(TAG, "sendVehicleAcceleration:"
        //              + accelerationX
        //              + accelerationY
        //              + accelerationZ);
        native_sendVehicleAcceleration(
            accelerationX,
            accelerationY,
            accelerationZ
        );
    }

    protected void sendVehicleGyroscope(
        int gyroType,
        float gyroX,
        float gyroY,
        float gyroZ
    ) {
        // LogUtil.info(TAG, "sendVehicleGyroscope:"
        //              + gyroType + " "
        //              + gyroX + " "
        //              + gyroY + " "
        //              + gyroZ);
        native_sendVehicleGyroscope(
            gyroType,
            gyroX,
            gyroY,
            gyroZ
        );
    }

    protected void launchMode(int mode) {
        LogUtil.info(TAG,"launchMode mode " + mode);
        native_launchMode(mode);
    }

    public void notifyDisconnectErrorCode(StatusConst.ConnectErrorCode errorCode) {
        LogUtil.info(TAG,"notifyDisconnectErrorCode errorCode is:" + errorCode);
        mErrorCode = errorCode;
        native_notifyDisconnectErrorCode(errorCode.ordinal());
    }

    protected interface CarLifeConnectListener {
        void onConnectSuccess();

        void onConnectFailure(int code);

        void onConnectException(int code);

        void onDisconnect();

        void onMdBtAddress(String address);
    }

    protected interface CarLifeManagerListener {
        void onAppGoBackground();

        void onAppGoForeground();

        void onGoToDesktop();

        void onModuleStateChanged(int module, int state);

        void onTelState(int state);

        void onVideoInitDone();

        void onBtIdentifyResultInd(int status, String address);

        void onVideoDataCached();

    }

    protected void requestAppLaunch(int deviceHandle, String appBundId, int appLaunchMethod) {
        LogUtil.info(TAG,"requestAppLaunch ");
        mIapController = IapController.getInstance();
        mIapController.iap_RequestAppLaunch(deviceHandle, appBundId, appLaunchMethod);
    }

    private static native void native_init();

    private native void native_setup();

    private native void native_createChannelsSocket();

    private native void native_destroyChannelsSocket();

    private native int native_connect(String ip, String cuid);

    private native void native_resetUsbDevice(String deviceName);

    private native void native_disconnect();

    private native void native_videoShow(Surface msurface, int width, int height);

    private native void native_videoHide();

    private native void native_onAudioFocusChange(int type, int focusChange);

    private native void native_onBtCallStateChange(int state);

    private native void native_stopCarlifeNavi(int state);

    private native void native_sendTouchEvent(int action, int x, int y);

    private native void native_sendKeyEvent(int keyCode);

    private native void native_sendModuleControl(int moduleId, int statusId);

    private native void native_sendBtIdentifyRequest(String address, String name);

    private native void native_sendHuBtPairInfo(String address,
                                                String uuid,
                                                String name,
                                                int status);

    private native void native_sendBtHfpConnection(int state, String address, String name);

    private native void natvie_sendBtHfpResponse(int status, int command,
            int dtmfCode);

    private native void native_sendBtHfpIndication(int state, String phoneNum,
            String phoneName, String address);

    private native void native_sendBtHfpStatusRespone(int status, int type);

    private native void native_detectUsbDisconnect();

    private native int native_getCarLifeState();

    private native void native_finalize();

    private native void native_sendVehicleGear(int gear);

    private native void native_sendVehicleGps(LocationInfo locationInfo);

    private native void native_sendVehicleVelocity(int velocity);

    private native void native_sendVehicleAcceleration(
        float accelerationX,
        float accelerationY,
        float accelerationZ
    );

    private native void native_sendVehicleGyroscope(
        int gyroType,
        float gyroX,
        float gyroY,
        float gyroZ
    );

    private native void native_launchMode(int mode);

    private native void native_cmdGoToForeground();

    private native void native_setHuInfo(String manufacturer, String model, String release);

    private native void native_notifyDisconnectErrorCode(int errorCode);

}
