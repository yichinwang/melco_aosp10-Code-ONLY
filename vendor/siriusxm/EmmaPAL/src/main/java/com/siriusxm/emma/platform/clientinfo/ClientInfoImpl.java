package com.siriusxm.emma.platform.clientinfo;

import android.content.Context;
import android.content.res.Resources;
import android.os.Build;
import androidx.annotation.NonNull;
import android.util.Log;

import com.siriusxm.emma.generated.ClientCapabilitiesType;
import com.siriusxm.emma.generated.IClientInformation;
import com.siriusxm.emma.generated.IClientInformation.SmartFavoritesSource;
import com.siriusxm.emma.generated.IClientInformation.LanguageType;
import com.siriusxm.emmapal.BuildConfig;
import com.siriusxm.emmapal.R;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ClientInfoImpl implements IClientInfo {

    public static final String TAG = ClientInfoImpl.class.getSimpleName();
    private static final int DOMAIN_RESOURCE = R.array.api_domains_values;

    public static class Options {
        protected String domain;
        protected String appRegion = "US";
        protected String deviceId = "";
        protected String clientDeviceId = "";
        protected String sxeDlServer = "127.0.0.1:8089";
        protected String sxeDlDevicePath = "";
        protected boolean loginUsingDeviceId = true;
        protected boolean defaultDomainSelected = true;
        protected boolean onDemandContinuousPlay = true;
        protected IClientInformation.TransmissionType transmissionType = IClientInformation.TransmissionType.SatAndIp;
        protected IClientInformation.UARTBaudRate baudRate = IClientInformation.UARTBaudRate.SXM_LINK_BAUD_INDEX_230400;
        protected boolean disableIpTuningWhenSatUnavailable = true;
        protected final ArrayList<String> enabledDataServices = new ArrayList<>();
        protected IClientInformation.IOManagerProfile mIOManagerProfile = IClientInformation.IOManagerProfile.SXM_IOMANAGER_SMALL_PROFILE;
        protected SmartFavoritesSource smartFavoritesSource = SmartFavoritesSource.Favorites;
        protected boolean simulatedDeviceAuthValidation = false;
        protected boolean useAntennaStatusPal = false;
        protected String oemId = "TEST_OEMID2";
        protected boolean osLevelPush = false;
        protected String pushNotificationDeviceToken = "";
        protected boolean harEnabled = false;
        protected String harOutputFilePath = "";
        protected IClientInformation.VehicleProfileType vehicleProfileType = IClientInformation.VehicleProfileType.Cloud;
        protected SatServiceLogConfig[] satServiceLogConfigs = new SatServiceLogConfig[0];
        protected IClientInformation.ClientCapabilities[] clientCapabilities = {
                IClientInformation.ClientCapabilities.ArtistRadioChannels,
                IClientInformation.ClientCapabilities.FullSeededRadioClip,
                IClientInformation.ClientCapabilities.MixChannels
        };
        protected boolean isVoiceSearchChunkedTransferEnabled = false;
        protected boolean useV2PackagesAPI = false;
        protected String defaultHarLogFileName = "/httplog.har";
        private IClientInformation.LanguageType mLanguage = IClientInformation.LanguageType.English;

        Options(Context ctx) {
            domain = ctx.getResources().getStringArray(DOMAIN_RESOURCE)[0];
            harOutputFilePath = ctx.getFilesDir().getAbsolutePath() + defaultHarLogFileName;
        }
    }
    private final Options options;

    public static class Builder {
        private Context context;
        private Options options;

        public Builder(Context ctx) {
            this.context = ctx;
            this.options = new Options(ctx);
        }

        public
        Builder domain(int index) {
            if(context != null) {
                String[] domains = context.getResources().getStringArray(DOMAIN_RESOURCE);
                if(index > 0 && index < domains.length - 1) {
                    options.domain = domains[index];
                }
            }
            return this;
        }

        public Builder domain(String value) {
            if (value != null) {
                options.domain = value;
            }
            return this;
        }

        public Builder domainType(boolean selectedDomainType) {
            options.defaultDomainSelected = selectedDomainType;
            return this;
        }

        public Builder appRegion(String appRegion) {
            if(appRegion != null) {
                options.appRegion = appRegion;
            }
            return this;
        }

        public Builder deviceId(String deviceId) {
            if(deviceId != null) {
                options.deviceId = deviceId;
            }
            return this;
        }

        public Builder clientDeviceId(String clientDeviceId) {
            if(clientDeviceId != null) {
                options.clientDeviceId = clientDeviceId;
            }
            return this;
        }

        public Builder sxeDlServer(String sxeDlServer) {
            if(sxeDlServer != null) {
                options.sxeDlServer = sxeDlServer;
            }
            return this;
        }

        public Builder sxeDlDevicePath(String sxeDlDevicePath) {
            if(sxeDlDevicePath != null) {
                options.sxeDlDevicePath = sxeDlDevicePath;
            }
            return this;
        }

        public Builder loginUsingDeviceId(boolean loginUsingDeviceId) {
            options.loginUsingDeviceId = loginUsingDeviceId;
            return this;
        }

        public Builder onDemandContinuousPlay(boolean onDemandContinuousPlay) {
            options.onDemandContinuousPlay = onDemandContinuousPlay;
            return this;
        }

        public Builder transmissionType(IClientInformation.TransmissionType transmissionType) {
            if(transmissionType != null) {
                options.transmissionType = transmissionType;
            }
            return this;
        }

        public Builder baudRate(IClientInformation.UARTBaudRate baudRate) {
            if(baudRate != null) {
                options.baudRate = baudRate;
            }
            return this;
        }

        public Builder disableIpTuningWhenSatUnavailable(boolean disableIpTuningWhenSatUnavailable) {
            options.disableIpTuningWhenSatUnavailable = disableIpTuningWhenSatUnavailable;
            return this;
        }

        public Builder enabledDataServices(@NonNull String[] enabledDataServices) {
            options.enabledDataServices.clear();
            options.enabledDataServices.addAll(Arrays.asList(enabledDataServices));
            return this;
        }

        public Builder smartFavoritesSource(SmartFavoritesSource source) {
            options.smartFavoritesSource = source;
            return this;
        }

        public Builder simulatedDeviceAuthValidation(boolean simulatedDeviceAuthValidation) {
            options.simulatedDeviceAuthValidation = simulatedDeviceAuthValidation;
            return this;
        }

        public Builder useAntennaStatusPal(boolean useAntennaStatusPal) {
            options.useAntennaStatusPal = useAntennaStatusPal;
            return this;
        }

        public Builder oemiId(String oemId) {
            options.oemId = oemId;
            return this;
        }

        public Builder osLevelPush(boolean osLevelPush) {
            options.osLevelPush = osLevelPush;
            return this;
        }

        public Builder pushNotificationDeviceToken(String pushNotificationDeviceToken) {
            options.pushNotificationDeviceToken = pushNotificationDeviceToken;
            return this;
        }

        public Builder harEnabled(boolean enabled) {
            options.harEnabled = enabled;
            return this;
        }

        public Builder harOutputFilePath(String outputFilePath) {
            options.harOutputFilePath = outputFilePath;
            return this;
        }

        public Builder vehicleProfileType(IClientInformation.VehicleProfileType vehicleProfileType) {
            options.vehicleProfileType = vehicleProfileType;
            return this;
        }

        public Builder satServiceLogConfig(SatServiceLogConfig[] satServiceLogConfig) {
            options.satServiceLogConfigs = satServiceLogConfig;
            return this;
        }

        public Builder clientCapabilities(IClientInformation.ClientCapabilities[] clientCapabilities) {
            options.clientCapabilities = clientCapabilities;
            return this;
        }

        public Builder isVoiceSearchChunkedTransferEnabled(boolean enableVoiceSearchChunkedTransfer) {
            options.isVoiceSearchChunkedTransferEnabled = enableVoiceSearchChunkedTransfer;
            return this;
        }

        public Builder useV2PackagesAPI(boolean useV2PackagesAPI) {
            options.useV2PackagesAPI = useV2PackagesAPI;
            return this;
        }

        public ClientInfoImpl build() {
            return new ClientInfoImpl(this.options);
        }
    }

    public ClientInfoImpl(@NonNull Options options) {
        this.options = options;
    }

    @Override
    public int language() {
        return options.mLanguage.swigValue();
    }

    @Override
    public void setLanguage(LanguageType languageType) {
        options.mLanguage = languageType;
    }

    @Override
    public int serviceType() {
        return IClientInformation.ServiceType.SERVICE_360L.swigValue();
    }

    @Override
    public String appRegion() {
        return options.appRegion;
    }

    @Override
    public boolean resumeSendAppRegion() {
        return true;
    }

    @Override
    public String deviceId() {
        return options.deviceId;
    }

    @Override
    public String deviceMake() {
        return Build.MANUFACTURER;
    }

    @Override
    public String deviceModel() {
        return Build.MODEL;
    }

    @Override
    public String deviceName() {
        return "";
    }

    @Override
    public String mobileCarrier() {
        return "CARRIER";   // TODO: Replace with impl
    }

    @Override
    public String oem() {
        return Build.MANUFACTURER;
    }

    @Override
    public String oemid() {
        return options.oemId;
    }

    @Override
    public void setOemid(String oemid) {
        options.oemId = oemid;
    }

    @Override
    public String oemPlatform() {
        return "Android";
    }

    @Override
    public String osVersion() {
        return "Android_" + Build.VERSION.RELEASE;
    }

    @Override
    public String appVersion() {
        return BuildConfig.VERSION_NAME;
    }

    @Override
    public int platform() {
        return IClientInformation.Platform.Android.swigValue();
    }

    @Override
    public int platformType() {
        return IClientInformation.PlatformType.Phone.swigValue();
    }

    @Override
    public int deviceScreenSizeWidth() {
        return Resources.getSystem().getDisplayMetrics().widthPixels;
    }

    @Override
    public int deviceScreenSizeHeight() {
        return Resources.getSystem().getDisplayMetrics().heightPixels;
    }

    @Override
    public int deviceScreenScale() {
        return 1;
    }

    @Override
    public String partnerCode() {
        return "PARTNER_CODE";  // TODO: Replace with impl
    }

    @Override
    public String deviceVersion() {
        return Build.VERSION.INCREMENTAL;
    }

    @Override
    public String apiDomainOverride() {
        return options.domain;
    }

    @Override
    public String sxedlServerUrl() {
        return options.sxeDlServer;
    }

    @Override
    public String sxedlDevicePath() {
        return options.sxeDlDevicePath;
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
        return "deviceProgramCode";
    }

    @Override
    public String deviceModelyear() {
        return "deviceModelyear";
    }

    @Override
    public String deviceScreenSizeInInch() {
        return "deviceScreenSizeInInch";
    }

    @Override
    public boolean shouldLoginUsingDeviceId() {
        return options.loginUsingDeviceId;
    }

    @Override
    public boolean shouldDefaultDomainSelected() {
        return options.defaultDomainSelected;
    }

    @Override
    public boolean onDemandContinuousPlay() {
        return options.onDemandContinuousPlay;
    }

    @Override
    public boolean batchFavoriteRequests() {
        return true;
    }

    @Override
    public boolean requireTempGupIdForRequests() {
        return false;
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
    public long analyticsOptionsSendFrequency() {
        return 0;
    }

    @Override
    public long analyticsOptionsBatchSize() {
        return 0;
    }

    @Override
    public String analyticsOptionsAppDAppKey() {
        return "";
    }

    @Override
    public long aodStartOverTimerInterval() {
        return 60;
    }

    @Override
    public boolean useV2PackagesAPI() {
        return options.useV2PackagesAPI;
    }

    @Override
    public boolean satOtaUpdatesSupported() {
        return true;
    }

    @Override
    public String clientDeviceId() {
        return options.clientDeviceId;
    }

    @Override
    public int transmissionType() {
        return options.transmissionType.swigValue();
    }

    @Override
    public int sxedlI2SControl() {
        return IClientInformation.I2S_Control.I2S_Master.swigValue();
    }

    @Override
    public int sxedlIOManagerProfile() {
        return options.mIOManagerProfile.swigValue();
    }

    @Override
    public long artistSongAlertLeadTime() {
        return 5000;
    }

    @Override
    public long sportsNotificationsMaxTeams() {
        return 64;
    }

    @Override
    public long showLogoStorageByteSizeLimit() {
        return 1024 * 1024 * 2; // 2MB
    }

    @Override
    public long satAlbumArtStorageImagesLimit() {
        return 1024 * 1024 * 2; // 2MB
    }

    @Override
    public int sxedlHostConfig() {
        return 1;
    }

    @Override
    public int sdkConfigBaudRate() {
        return options.baudRate.swigValue();
    }

    @Override
    public boolean disableIPTuningWhenSatUnavailable() {
        return options.disableIpTuningWhenSatUnavailable;
    }

    @Override
    public String[] enabledDataServices() {
        synchronized (options.enabledDataServices) {
            String[] ret = new String[options.enabledDataServices.size()];

            int index = 0;
            for(String dataService : options.enabledDataServices) {
                ret[index++] = dataService.toLowerCase();
            }

            return ret;
        }
    }

    @Override
    public ClientCapabilitiesType clientCapabilities() {
        return new ClientCapabilitiesType(options.clientCapabilities);
    }

    @Override
    public SmartFavoritesSource smartFavoritesSource() {
        return options.smartFavoritesSource;
    }

    @Override
    public boolean simulatedDeviceAuthValidation() {
        return options.simulatedDeviceAuthValidation;
    }

    @Override
    public boolean useAntennaStatusPal() {
        return options.useAntennaStatusPal;
    }

    @Override
    public boolean osLevelPush() {
        return options.osLevelPush;
    }

    @Override
    public String pushNotificationDeviceToken() {
        return options.pushNotificationDeviceToken;
    }

    @Override
    public boolean harEnabled() {
        return options.harEnabled;
    }

    @Override
    public String harOutputFilePath() {
        return options.harOutputFilePath;
    }

    @Override
    public int vehicleProfileType() {
        return options.vehicleProfileType.swigValue();
    }

    @Override
    public SatServiceLogConfig[] satServiceLogConfigs() {
        return options.satServiceLogConfigs;
    }

    @Override
    public boolean isVoiceSearchChunkedTransferEnabled() {
        return options.isVoiceSearchChunkedTransferEnabled;
    }

    public void setIOManagerProfile(IClientInformation.IOManagerProfile profile) {
        options.mIOManagerProfile = profile;
    }
}
