package com.mitsubishielectric.ahu.android.carplay;

import java.lang.ref.WeakReference;
import java.util.HashMap;

public class CarPlayNative {

    private static final String TAG = "CarPlayNative";

    //private static CarPlayClient myClient   = new CarPlayClient(); ;
    private static HashMap< Integer, CarPlayClient> mClients = new HashMap< Integer, CarPlayClient>();
    // private static  CarPlayClient myClient = new CarPlayClient();

    private CarPlayNative() {
        System.loadLibrary("carplay_jni");
    }

    private static CarPlayNative mInstance = null;

    public static CarPlayNative getInstance() {
        if (mInstance == null) {
            mInstance = new CarPlayNative();
        }
        return mInstance;
    }


    public native int native_create();

    public native int native_init(Object thiz);

    public native int native_start(int clientId, boolean isConnectedByIap);

    public native int native_stop();

    public native int native_destroy();

    public native int native_getListenPort();

    public native String native_getPeerAddress();

    public native String native_getSourceVersion();

    public native String native_getPairingIdentity();

    public native int native_appstate(int speechMode, boolean phoneCall, boolean turnByTurn);

    public native int native_appLaunch(String carplayApp);

    public native int native_siriLaunch(int siriAction, int latencyMs);

    public native int native_siriLaunch(int siriAction, long timestamp);

    public native int native_setNightMode(boolean nightMode);

    public native int native_setUiAppearanceMode(int screenType, int inMode, int inSetting);

    public native int native_setMapAppearanceMode(int screenType, int inMode, int inSetting);

    public native int native_acquireResource(int resource, CarPlayResourceManager.ResourceChange resourceChange);

    public native int native_availableResource(int resource);

    public native int native_inputGeneric(byte[] report, int len);

    public native int native_inputKnob(int knobKey, int x, int y, int wheelMovement);

    public native int native_inputKeys(int key, boolean pressed);

    public native int native_inputTelkeys(int key, boolean pressed);

    public native int native_inputTouch(int x, int y, boolean pressed);

    public native int native_setLimitedUi(boolean enable);

    public native int native_sendIapMsg(byte[] iapMessage, int length);

    public native int native_setSurface(Object surface, int screenType);

    public native int native_showUi(int screenType, int inUrl);

    public native int native_stopUi(int screenType);

    public native int native_startAuxIn();

    public native int native_stopAuxIn();

    public native int native_changeUiContext(int contextUrl);

    public native int native_updateViewArea(int durationMs, int viewAreaIndex);

    public native int native_setAAudioDeviceId(CarPlayAudioDeviceInfo audioInfo);

    public native int native_rspAudioFocusReq(int audioType, boolean isSuccess);


    public static void onAppStateChanged(int phoneEntity, int tbtEntity, int speechEntity, int speechMode) {
        mDelegate.onAppStateChanged(mUserContext, phoneEntity, tbtEntity, speechEntity, speechMode);
    }

    public static void onDisableBluetooth(byte[] macAddress) {
        mDelegate.onDisableBluetooth(mUserContext, macAddress);
    }

    public static void onDuckAudio(int durationMsec, int volumedB) {
        mDelegate.onDuckAudio(mUserContext, durationMsec, volumedB);
    }

    public static void onPerformHapticFeedback(long inHapticFeedbackType, int inDeviceUID) {
        // TODO
    }

    public static void  onIAP2MessageReceived(byte[] iAP2Data) {
        mDelegate.onIAP2MessageReceived(mUserContext, iAP2Data);
    }
    public static void  onLauchNativeUI(String requestedUI) {
        mDelegate.onLauchNativeUI(mUserContext, requestedUI);
    }
    public static void  onNotification(int carplayNotification, int param1, int param2, int param3) {
        mDelegate.onNotification(mUserContext, carplayNotification, param1, param2, param3);
    }

    public static void onResourceChange(int screen, int audio, int permScreen, int permAudio) {
        mDelegate.onResourceChange(mUserContext, screen, audio, permScreen, permAudio);
    }

    /**
     * onResourceRequest.
     */
    public static int onResourceRequest(int carplayResource, int requestType, int sampleRate, int vocoderInfo) {
        int ret = -1;
        ret = mDelegate.onResourceRequest(mUserContext, carplayResource, requestType, sampleRate, vocoderInfo);
        return ret;
    }

    public static void onSetInputMode(int inputMode, CarPlayInputManager.InputDevice inputDevice) {
        mDelegate.onSetInputMode(mUserContext, inputMode, inputDevice);
    }

    public static void onUnDuckAudio(int durationMsec) {
        mDelegate.onUnDuckAudio(mUserContext, durationMsec);
    }

    public static void onClientMacAddrRecv(byte[] clientMac) {
        mDelegate.onClientMacAddrRecv(mUserContext, clientMac);
    }

    public static void onSupportFeaturesUpdate(int supportsFeatures) {
        mDelegate.onSupportFeaturesUpdate(mUserContext, supportsFeatures);
    }

    public static void onSuggestUi(int inUrl) {
        mDelegate.onSuggestUi(mUserContext, inUrl);
    }

    public static void onEnhancedSiriParamsUpdate(int inMode, String inLanguage) {
        mDelegate.onEnhancedSiriParamsUpdate(mUserContext, inMode, inLanguage);
    }

    public static void onUiContextChanged(int contextUrl) {
        mDelegate.onUiContextChanged(mUserContext, contextUrl);
    }

    public static void onAuxInUpdateState(int state) {
        mDelegate.onAuxInUpdateState(mUserContext, state);
    }

    public static void onScreenProcessErr() {
        mDelegate.onScreenProcessErr(mUserContext);
    }

    public static void onRequestViewArea(int viewAreaIndex) {
        mDelegate.onRequestViewArea(mUserContext, viewAreaIndex);
    }

    /**
     * onClientNotification.
     */
    public static void onClientNotification(int notification, boolean iswifi, int clientId, byte[] btMac, String name) {
        LogUtil.info(TAG, "notification :" + notification);

        CarPlayClient myClient = mClients.get(new Integer(clientId));

        if (myClient == null) {
            myClient = new CarPlayClient();
            mClients.put(new Integer(myClient.mClientId), myClient);
        }

        myClient.mType = iswifi ? CarPlay.CLIENTTYPE_WIFI : CarPlay.CLIENTTYPE_USB;
        myClient.setBluetoothMac(btMac);
        myClient.mName = name;
        myClient.mClientId = clientId;

        if (notification == 1) {
            LogUtil.info(TAG, "myClient :" + myClient + "clientID=:" + clientId);
            mDelegate.onClientNotification(mUserContext, notification, myClient, CarPlayInputManager.getInstance(), new CarPlayResourceManager());
        } else if (notification == 4) {
            mDelegate.onClientNotification(mUserContext, notification, myClient, CarPlayInputManager.getInstance(), new CarPlayResourceManager());
        } else if (notification == 2) {
            mDelegate.onClientNotification(mUserContext, notification, myClient, CarPlayInputManager.getInstance(), new CarPlayResourceManager());
        } else if (notification == 5) {
            mDelegate.onClientNotification(mUserContext, notification, myClient, CarPlayInputManager.getInstance(), new CarPlayResourceManager());
        } else if (notification == 3) {
            mDelegate.onClientNotification(mUserContext, notification, myClient, CarPlayInputManager.getInstance(), new CarPlayResourceManager());
        } else if(notification == 6) {
            mDelegate.onClientNotification(mUserContext,notification,myClient,CarPlayInputManager.getInstance(), new CarPlayResourceManager());
        }
    }

    public static CarPlay.InfoMsg onInfoRequest(int msgType) {
        return mDelegate.onInfoRequest(mUserContext, InfoMsgId.values()[msgType]);
    }

    private static Object mUserContext;
    private static CarPlayDelegate mDelegate;

    /**
     * create.
     */
    public int create(CarPlayDelegate delegate, Object userContext) {
        mDelegate = delegate;
        mUserContext = userContext;
        return native_create();
    }

    public int init() {
        return native_init(new WeakReference<CarPlayNative>(this));
    }

    public int start(int clientId, boolean isConnectedByIap) {
        return native_start(clientId, isConnectedByIap);
    }

    public int stop() {
        return native_stop();
    }

    public int destroy() {
        return native_destroy();
    }

    public int getListenPort() {
        return native_getListenPort();
    }

    public String getPeerAddress() {
        return native_getPeerAddress();
    }

    public String getSourceVersion() {
        return native_getSourceVersion();
    }

    public String getPairingIdentity() {
        return native_getPairingIdentity();
    }

    public int appstate(int app, int speechMode, boolean enable) {
        // return native_appstate(app, speechMode, enable);
        return 1;
    }

    public int changeAppState(int speechMode, boolean phoneCall, boolean turnByTurn) {
        return native_appstate(speechMode, phoneCall, turnByTurn);
    }

    public int appLaunch(String carplayApp, CommandCompletionCallback callback) {
        return native_appLaunch(carplayApp);
    }

    public int siriLaunch(int siriAction, int latencyMs) {
        return native_siriLaunch(siriAction, latencyMs);
    }

    public int siriLaunch(int siriAction, long timestamp) {
        return native_siriLaunch(siriAction, timestamp);
    }

    public int setNightMode(boolean nightMode) {
        return native_setNightMode(nightMode);
    }

    public int setUiAppearanceMode(int screenType, int inMode, int inSetting) {
        return native_setUiAppearanceMode(screenType, inMode, inSetting);
    }

    public int setMapAppearanceMode(int screenType, int inMode, int inSetting) {
        return native_setMapAppearanceMode(screenType, inMode, inSetting);
    }

    public int acquireResource(int resource, CarPlayResourceManager.ResourceChange resourceChange) {
        return native_acquireResource(resource, resourceChange);
    }

    public int availableResource(int resource) {
        return native_availableResource(resource);
    }

    public int inputGeneric(byte[] report) {
        return native_inputGeneric(report, report.length);
    }

    public int inputKnob(int knobKey, int x, int y, int wheelMovement) {
        return native_inputKnob(knobKey, x, y, wheelMovement);
    }

    public int inputKeys(int key, boolean pressed) {
        return native_inputKeys(key, pressed);
    }

    public int inputTelKeys(int key, boolean pressed) {
        return native_inputTelkeys(key, pressed);
    }

    public int rspAudioFocusReq(int audioType, boolean isSuccess) {
        return native_rspAudioFocusReq(audioType, isSuccess);
    }

    public int inputTouch(int x, int y, boolean pressed) {
        return native_inputTouch(x, y, pressed);
    }

    public int setSurface(Object surface, int screenType) {
        return native_setSurface(surface, screenType);
    }

    public int showUi(int screenType, int inUrl) {
        return native_showUi(screenType, inUrl);
    }

    public int stopUi(int screenType) {
        return native_stopUi(screenType);
    }

    public int startAuxIn() {
        return native_startAuxIn();
    }

    public int stopAuxIn() {
        return native_stopAuxIn();
    }

    public int changeUiContext(int contextUrl) {
        return native_changeUiContext(contextUrl);
    }

    public int updateViewArea(int durationMs, int viewAreaIndex) {
        return native_updateViewArea(durationMs, viewAreaIndex);
    }

    public int setAAudioDeviceId(CarPlayAudioDeviceInfo audioInfo) {
        return native_setAAudioDeviceId(audioInfo);
    }

    public int setLimitedUi(boolean enable) {
        return native_setLimitedUi(enable);
    }

    public int sendIapMsg(byte[] iapMessage, int length) {
        return native_sendIapMsg(iapMessage, length);
    }


}
