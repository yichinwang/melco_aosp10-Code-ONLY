package com.mitsubishielectric.ahu.android.carplay;

import  java.lang.Object;


public interface CarPlayDelegate {
    public void onAppStateChanged(Object userContext, int phoneEntity, int tbtEntity, int speechEntity, int speechMode);
    public void onClientNotification(Object userContext, int notification, CarPlayClient client, CarPlayInputManager inputManager, CarPlayResourceManager resourceManager);
    public void onDisableBluetooth(Object userContext, byte[] macAddress);
    public void onDuckAudio(Object userContext, int durationMsec, int volumedB);
    public void onIAP2MessageReceived(Object userContext, byte[] iAP2Data);
    public void onLauchNativeUI(Object userContext, String requestedUI);
    public void onNotification(Object userContext, int carplayNotification, int param1, int param2, int param3);

    public void onResourceChange(Object userContext, int screen, int audio, int permScreen, int permAudio);
    public int  onResourceRequest(Object userContext, int carplayResource, int requestType, int sampleRate, int vocoderInfo);
    public void onSetInputMode(Object userContext, int inputMode, CarPlayInputManager.InputDevice inputDevice);
    public void onUnDuckAudio(Object userContext, int durationMsec);
    public void onClientMacAddrRecv(Object userContext, byte[] clientMac);

    public void onSupportFeaturesUpdate(Object userContext, int supportsFeatures);

    public void onSuggestUi(Object userContext, int inUrl);

    public void onEnhancedSiriParamsUpdate(Object userContext, int inMode, String inLanguage);

    public void onUiContextChanged(Object userContext, int contextUrl);

    public void onAuxInUpdateState(Object userContext, int state);

    public void onScreenProcessErr(Object userContext);

    public void onRequestViewArea(Object userContext, int viewAreaIndex);

    public CarPlay.InfoMsg onInfoRequest(Object userContext, InfoMsgId msgType);
}
