package com.siriusxm.emma.platform.clientinfo;

import com.siriusxm.emma.generated.ClientCapabilitiesType;
import com.siriusxm.emma.generated.IClientInformation;
import com.siriusxm.emma.generated.IClientInformation.SmartFavoritesSource;
import com.siriusxm.emma.generated.IClientInformation.LanguageType;
import com.siriusxm.emma.platform.log.CclLogger;

@SuppressWarnings("unused")
public enum ClientInfo {
    INSTANCE;

    public void printImpl(String tag) {
        CclLogger.INSTANCE.log(CclLogger.PRIORITY_INFO,
                "PAL".getBytes(),
                tag.getBytes(),
                "printImpl".getBytes(),
                -1,
                mClientInfo.getClass().getCanonicalName().getBytes());
    }

    private native void initNative();
    private native void teardownNative();
    private native void nativeUpdate(long nativePtr);

    private IClientInfo mClientInfo = new NullClientInfoImpl();
    public void setImpl(IClientInfo clientInfo) {
        mClientInfo = clientInfo;
    }

    public void init() {
        initNative();
    }

    public void teardown() {
        teardownNative();
    }

    public int language() {
        return mClientInfo.language();
    }

    public void setLanguage(LanguageType language) {
        mClientInfo.setLanguage(language);
    }

    public String appRegion() {
        return mClientInfo.appRegion();
    }

    public boolean resumeSendAppRegion() {
        return mClientInfo.resumeSendAppRegion();
    }

    public String deviceId() {
        return mClientInfo.deviceId();
    }

    public String deviceMake() {
        return mClientInfo.deviceMake();
    }

    public String deviceModel() {
        return mClientInfo.deviceModel();
    }

    public String deviceName() {
        return mClientInfo.deviceName();
    }

    public String mobileCarrier() {
        return mClientInfo.mobileCarrier();
    }

    public String oemid() {
        return mClientInfo.oemid();
    }

    public void setOemid(String oemid) {
	mClientInfo.setOemid(oemid);
    }

    public String oem() {
        return mClientInfo.oem();
    }

    public String oemPlatform() {
        return mClientInfo.oemPlatform();
    }

    public String osVersion() {
        return mClientInfo.osVersion();
    }

    public String appVersion() {
        return mClientInfo.appVersion();
    }

    public boolean osLevelPush() {
        return mClientInfo.osLevelPush();
    }

    public String pushNotificationDeviceToken() {
        return mClientInfo.pushNotificationDeviceToken();
    }

    public boolean harEnabled() {
        return mClientInfo.harEnabled();
    }

    public String harOutputFilePath() {
        return mClientInfo.harOutputFilePath();
    }
    public int platform() {
        return mClientInfo.platform();
    }

    public int platformType() {
        return mClientInfo.platformType();
    }

    public int deviceScreenSizeWidth() {
        return mClientInfo.deviceScreenSizeWidth();
    }

    public int deviceScreenSizeHeight() {
        return mClientInfo.deviceScreenSizeHeight();
    }

    public int deviceScreenScale() {
        return mClientInfo.deviceScreenScale();
    }

    public String partnerCode() {
        return mClientInfo.partnerCode();
    }

    public String deviceVersion() {
        return mClientInfo.deviceVersion();
    }

    public String apiDomainOverride() {
        return mClientInfo.apiDomainOverride();
    }

    public String sxedlServerUrl() {
        return mClientInfo.sxedlServerUrl();
    }

    public String sxedlDevicePath() {
        return mClientInfo.sxedlDevicePath();
    }

    public String sxedlBaseDir() {
        return mClientInfo.sxedlBaseDir();
    }

    public String sxedlTempDir() {
        return mClientInfo.sxedlTempDir();
    }

    public String sxedlServerPort() {
        return mClientInfo.sxedlServerPort();
    }

    public String deviceProgramCode() {
        return mClientInfo.deviceProgramCode();
    }

    public String deviceModelyear() {
        return mClientInfo.deviceModelyear();
    }

    public String deviceScreenSizeInInch() {
        return mClientInfo.deviceScreenSizeInInch();
    }

    public boolean shouldLoginUsingDeviceId() {
        return mClientInfo.shouldLoginUsingDeviceId();
    }

    public boolean onDemandContinuousPlay() {
        return mClientInfo.onDemandContinuousPlay();
    }

    public String clientDeviceId() {
        return mClientInfo.clientDeviceId();
    }

    public int serviceType() {
        return mClientInfo.serviceType();
    }

    public boolean batchFavoriteRequests() {
        return mClientInfo.batchFavoriteRequests();
    }

    public boolean requireTempGupIdForRequests() {
        return mClientInfo.requireTempGupIdForRequests();
    }

    public int transmissionType() {
        return mClientInfo.transmissionType();
    }

    public boolean satOtaUpdatesSupported() {
        return mClientInfo.satOtaUpdatesSupported();
    }

    public int sxedlI2SControl() {
        return mClientInfo.sxedlI2SControl();
    }

    public int sxedlIOManagerProfile() { return mClientInfo.sxedlIOManagerProfile(); }

    public int vehicleProfileType() {
        return mClientInfo.vehicleProfileType();
    }

    public long showLogoStorageByteSizeLimit() {
        return mClientInfo.showLogoStorageByteSizeLimit();
    }

    public long satAlbumArtStorageImagesLimit() {
        return mClientInfo.satAlbumArtStorageImagesLimit();
    }

    public int sxedlHostConfig() {
        return mClientInfo.sxedlHostConfig();
    }

    public long artistSongAlertLeadTime() {
        return mClientInfo.artistSongAlertLeadTime();
    }

    public boolean disableIPTuningWhenSatUnavailable() {
        return mClientInfo.disableIPTuningWhenSatUnavailable();
    }

    public boolean copySatImagesToLocalStorage() {
        return mClientInfo.copySatImagesToLocalStorage();
    }

    public long sportsNotificationsMaxTeams() {
        return mClientInfo.sportsNotificationsMaxTeams();
    }

    public long analyticsOptionsMaxEventCount() {
        return mClientInfo.analyticsOptionsMaxEventCount();
    }

    public long analyticsOptionsActionLifeTime() {
        return mClientInfo.analyticsOptionsActionLifeTime();
    }

    public long analyticsOptionsSendFrequency() {
        return mClientInfo.analyticsOptionsSendFrequency();
    }

    public long analyticsOptionsBatchSize() {
        return mClientInfo.analyticsOptionsBatchSize();
    }

    public String analyticsOptionsAppDAppKey() {
        return mClientInfo.analyticsOptionsAppDAppKey();
    }

    public long aodStartOverTimerInterval() {
        return mClientInfo.aodStartOverTimerInterval();
    }

    public boolean useV2PackagesAPI() {
        return mClientInfo.useV2PackagesAPI();
    }

    public int sdkConfigBaudRate() {
        return mClientInfo.sdkConfigBaudRate();
    }

    public String[] enabledDataServices() {
        return mClientInfo.enabledDataServices();
    }

    public long[] clientCapabilities() {
        ClientCapabilitiesType clientCapabilities = mClientInfo.clientCapabilities();
        long[] ret = new long[clientCapabilities.size()];

        int index = 0;
        for(IClientInformation.ClientCapabilities capability : clientCapabilities) {
            ret[index++] = capability.swigValue();
        }

        return ret;
    }

    public IClientInfo.SatServiceLogConfig[] satServiceLogConfigs() {
        return mClientInfo.satServiceLogConfigs();
    }

    public int smartFavoritesSource() { return mClientInfo.smartFavoritesSource().swigValue(); }

    public boolean simulatedDeviceAuthValidation() {
        return mClientInfo.simulatedDeviceAuthValidation();
    }

    public boolean useAntennaStatusPal() {
        return mClientInfo.useAntennaStatusPal();
    }

    public boolean isVoiceSearchChunkedTransferEnabled() {
        return mClientInfo.isVoiceSearchChunkedTransferEnabled();
    }

    // region Native Listener
    private static final long INVALID_NATIVE_PTR = -1L;
    private long mNativePtr = INVALID_NATIVE_PTR;
    private boolean isNativeValid() {
        return mNativePtr != INVALID_NATIVE_PTR;
    }
    public void setClientInformationListener(long nativePtr) {
        mNativePtr = nativePtr;
    }
    public void update() {
        if(isNativeValid()) {
            nativeUpdate(mNativePtr);
        }
    }
    // endregion
}
