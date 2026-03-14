package com.siriusxm.emma.platform.clientinfo;

import com.siriusxm.emma.generated.ClientCapabilitiesType;
import com.siriusxm.emma.generated.IClientInformation;
import com.siriusxm.emma.generated.IClientInformation.SmartFavoritesSource;
import com.siriusxm.emma.generated.IClientInformation.LanguageType;

public class NullClientInfoImpl implements IClientInfo {
    @Override
    public int language() {
        return 0;
    }

    @Override
    public void setLanguage(LanguageType languageType) {
    }

    @Override
    public String appRegion() {
        return "";
    }

    @Override
    public boolean resumeSendAppRegion() {
        return false;
    }

    @Override
    public String deviceId() {
        return "";
    }

    @Override
    public String deviceMake() {
        return "";
    }

    @Override
    public String deviceModel() {
        return "";
    }

    @Override
    public String deviceName() {
        return "";
    }

    @Override
    public String mobileCarrier() {
        return "";
    }

    @Override
    public String oemid() {
        return "";
    }

    @Override
    public void setOemid(String oemid) {
    }

    @Override
    public String oem() {
        return "";
    }

    @Override
    public String oemPlatform() {
        return "";
    }

    @Override
    public String osVersion() {
        return "";
    }

    @Override
    public String appVersion() {
        return "";
    }

    @Override
    public boolean osLevelPush() {
        return false;
    }

    @Override
    public String pushNotificationDeviceToken() {
        return "";
    }

    @Override
    public boolean harEnabled() {
        return false;
    }

    @Override
    public String harOutputFilePath() {
        return "";
    }

    @Override
    public int platform() {
        return 0;
    }

    @Override
    public int platformType() {
        return 0;
    }

    @Override
    public int deviceScreenSizeWidth() {
        return 0;
    }

    @Override
    public int deviceScreenSizeHeight() {
        return 0;
    }

    @Override
    public int deviceScreenScale() {
        return 0;
    }

    @Override
    public String partnerCode() {
        return "";
    }

    @Override
    public String deviceVersion() {
        return "";
    }

    @Override
    public String apiDomainOverride() {
        return "";
    }

    @Override
    public String sxedlServerUrl() {
        return "";
    }

    @Override
    public String sxedlDevicePath() {
        return "";
    }

    @Override
    public String sxedlBaseDir() {
        return "";
    }

    @Override
    public String sxedlTempDir() {
        return "";
    }

    @Override
    public String sxedlServerPort() {
        return "";
    }

    @Override
    public boolean copySatImagesToLocalStorage() {
        return false;
    }

    @Override
    public String deviceProgramCode() {
        return "";
    }

    @Override
    public String deviceModelyear() {
        return "";
    }

    @Override
    public String deviceScreenSizeInInch() {
        return "";
    }

    @Override
    public boolean shouldLoginUsingDeviceId() {
        return false;
    }

    @Override
    public boolean shouldDefaultDomainSelected() {
        return true;
    }

    @Override
    public boolean onDemandContinuousPlay() {
        return false;
    }

    @Override
    public String clientDeviceId() {
        return "";
    }

    @Override
    public long showLogoStorageByteSizeLimit() {
        return 2 * 1024 * 1024; // 2 MB
    }

    @Override
    public long satAlbumArtStorageImagesLimit() {
        return 100;
    }

    @Override
    public int sxedlHostConfig() {
        return 0;
    }

    @Override
    public long artistSongAlertLeadTime() {
        return 0;
    }

    @Override
    public boolean disableIPTuningWhenSatUnavailable() {
        return false;
    }

    @Override
    public long sportsNotificationsMaxTeams() {
        return 0;
    }

    @Override
    public long analyticsOptionsMaxEventCount() {
        return 0;
    }

    @Override
    public long analyticsOptionsActionLifeTime() {
        return 0;
    }

    @Override
    public long analyticsOptionsSendFrequency() { return 0; }

    @Override
    public long analyticsOptionsBatchSize() { return 0; }

    @Override
    public String analyticsOptionsAppDAppKey() {
        return "";
    }

    @Override
    public long aodStartOverTimerInterval() {
        return 0;
    }

    @Override
    public boolean useV2PackagesAPI() {
        return false;
    }

    @Override
    public int sdkConfigBaudRate() {
        return -1; // Invalid rate index
    }

    @Override
    public int serviceType() {
        return 0;
    }

    @Override
    public boolean batchFavoriteRequests() {
        return false;
    }

    @Override
    public boolean requireTempGupIdForRequests() {
        return false;
    }

    @Override
    public int transmissionType() {
        return 0;
    }

    @Override
    public boolean satOtaUpdatesSupported() {
        return false;
    }

    @Override
    public int sxedlI2SControl() {
        return 1;
    }

    @Override
    public int sxedlIOManagerProfile() { return 0; }

    @Override
    public int vehicleProfileType() {
        return 0;
    }

    @Override
    public String[] enabledDataServices() {
        return new String[0];
    }

    @Override
    public ClientCapabilitiesType clientCapabilities() {
        return new ClientCapabilitiesType();
    }

    @Override
    public IClientInfo.SatServiceLogConfig[] satServiceLogConfigs() { return new SatServiceLogConfig[] {}; }

    @Override
    public SmartFavoritesSource smartFavoritesSource() { return SmartFavoritesSource.Favorites; }

    @Override
    public boolean simulatedDeviceAuthValidation() {
        return false;
    }

    @Override
    public boolean useAntennaStatusPal() {
        return false;
    }

    @Override
    public boolean isVoiceSearchChunkedTransferEnabled() { return false; }
}
