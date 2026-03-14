package com.siriusxm.emma.platform.clientinfo;

import com.siriusxm.emma.generated.ClientCapabilitiesType;
import com.siriusxm.emma.generated.IClientInformation;
import com.siriusxm.emma.generated.IClientInformation.SmartFavoritesSource;
import com.siriusxm.emma.generated.IClientInformation.LanguageType;

public interface IClientInfo {
    enum VehicleProfileType {
        Unknown,
        Local,
        Cloud,
    }

    enum DataService {
        FUEL,
        CANFUEL,
        EV,
        PARKING,
        MOVIES,
        SPORTS,
        PHONETICS,
        APGTRAFFIC,
        WXTAB,
        STOCKS,
        WXAGW,
        WXMA,
        SAFETY,
        WXALERTS,
        V2V,
        V2VCRL,
        WBMD,
        IVSM,
        CCLOGO,
        BCATIMAGE,
        GD,
        SPORTSLOGO,
        PROMO,
        FISHMAP,
    }

    public static final DataService[] DEFAULT_DATA_SERVICES = {
            DataService.PHONETICS,
            DataService.WBMD,
            DataService.IVSM,
            DataService.CCLOGO,
            DataService.BCATIMAGE,
            DataService.GD,
            DataService.SPORTSLOGO
    };

    // debug areas -- each value corresponds to a bit number.
    public static enum SxmDebugArea {
        /* Top-level API */
        API,

        /* Extra debug area which can be used
         * by the SXe SDK user as required
         */
        USR,

        /* Request processing */
        REQ,

        /* Extraction processing */
        EXT,

        /* Packet/protocol processing */
        PKT,

        /* RFD-style updates proceccing */
        UPD,

        /* Database/baseline processing */
        DBF,

        /* Low-level interface (LLI) processing */
        LLI,

        /* Internal utilities */
        UTL,

        /* Baselines generator (sdkfiles) */
        SDK
    }

    /* Debug Types (debug message types or reasons).
     * Each value corresponds to a bit number (index).
     */
    public static enum SxmDebugType {
        /* Entry to and exit from the SXe SDK routines
         * as well as top-level calllbacks invocation.
         */
        CALL,

        /* Indication of major data processing events
         * such as completion of protocol data assembling
         * or data availability/expiration.
         */
        EVENT,

        /* Details of the processing */
        DEBUG,

        /* All errors including system call errors,
         * logic errors, and protocol violation errors.
         */
        ERROR,

        /* Warnings when module operates normally but not optimally.
         * Example: unsupported or excess data detected.
         */
        WARN,

        /* Contents of various data structures
         * printed in hexadecimal representation
         */
        DUMP,

        /* Production error log */
        PLOG,
    }


    // Data service / data service categories configurable in logging configuration --
    // wbmdAudio currently affects cclogo, sportslogo, bcatimages, audio, and other services
    // if started by WBMD.
    public static enum LogConfigDataService {
        SATFWUMANAGER,
        WBMDAUDIO,
        IVSM,
        PHONETICS,
        DL,
    }

    public static class SatServiceLogConfig {
        public LogConfigDataService serviceName;
        public int logDebugArea;
        public int logDebugType;
    }

    int language();
    void setLanguage(LanguageType languageType);
    String appRegion();
    boolean resumeSendAppRegion();
    String deviceId();
    String deviceMake();
    String deviceModel();
    String deviceName();
    String mobileCarrier();
    String oem();
    String oemid();
    void setOemid(String oemid);
    String oemPlatform();
    String osVersion();
    String appVersion();
    boolean osLevelPush();
    String pushNotificationDeviceToken();
    boolean harEnabled();
    String harOutputFilePath();
    int platform();
    int platformType();
    int deviceScreenSizeWidth();
    int deviceScreenSizeHeight();
    int deviceScreenScale();
    String partnerCode();
    String deviceVersion();
    String apiDomainOverride();
    String sxedlServerUrl();
    String sxedlDevicePath();
    String sxedlBaseDir();
    String sxedlTempDir();
    String sxedlServerPort();
    boolean copySatImagesToLocalStorage();
    String deviceProgramCode();
    String deviceModelyear();
    String deviceScreenSizeInInch();
    boolean shouldLoginUsingDeviceId();  // return true to have CCL use the deviceId() returned from this interface for authentication
    boolean shouldDefaultDomainSelected();
    boolean onDemandContinuousPlay();
    String clientDeviceId();
    int serviceType();
    boolean batchFavoriteRequests();
    boolean requireTempGupIdForRequests();
    int transmissionType();
    boolean satOtaUpdatesSupported();
    /**
     * @return Slave = 0, Master = 1 (Default = Master)
     */
    int sxedlI2SControl();
    /**
     * @return SXM_IOMANAGER_POWER_DOWN_PROFILE = 0,
     *         SXM_IOMANAGER_IMMEDIATE_PROFILE = 1,
     *         SXM_IOMANAGER_SMALL_PROFILE = 2,
     *         SXM_IOMANAGER_MEDIUM_PROFILE = 3,
     *         SXM_IOMANAGER_LARGE_PROFILE = 4
     */
    int sxedlIOManagerProfile();
    /**
     * @return Unknown = 0, Local = 1, Cloud = 2
     */
    int vehicleProfileType();

    long showLogoStorageByteSizeLimit();
    long satAlbumArtStorageImagesLimit();

    int sxedlHostConfig();
    long artistSongAlertLeadTime();
    boolean disableIPTuningWhenSatUnavailable();
    long sportsNotificationsMaxTeams();
    long analyticsOptionsMaxEventCount();
    long analyticsOptionsActionLifeTime();
    long analyticsOptionsSendFrequency();
    long analyticsOptionsBatchSize();
    String analyticsOptionsAppDAppKey();
    long aodStartOverTimerInterval();
    boolean useV2PackagesAPI();
    int sdkConfigBaudRate();
    String[] enabledDataServices();
    ClientCapabilitiesType clientCapabilities();
    SatServiceLogConfig[] satServiceLogConfigs();
    SmartFavoritesSource smartFavoritesSource();

    boolean simulatedDeviceAuthValidation();
    boolean useAntennaStatusPal();
    boolean isVoiceSearchChunkedTransferEnabled();
}
