package com.mitsubishielectric.ahu.android.carplay;

import java.lang.Object;
import java.lang.String;
import com.mitsubishielectric.ahu.android.carplay.LogUtil;
import java.util.Arrays;

public class CarPlay extends Object {
    private static final String TAG = "CarPlay";

    public static final int ALREADY_CREATED  = -100;
    public static final int ALREADY_REGISTERRED = -157;
    public static final int ALREADY_STARTED  = -102;
    public static final int ALREADY_STOPPED  = -104;
    public static final String  APP_MAPS =  "maps:";
    public static final String  APP_HOME =  "home";
    public static final String  APP_MUSIC = "music:";
    public static final String  APP_NOWPLAYING = "nowplaying:";
    public static final String  APP_PHONE = "mobilephone:";
    // Specifies that the accessory supports receiving information about the telephony voice coder during stream setup
    public static final int EXTENDEDFEATURE_VOCODERINFO = BIT(0);
    // Specifies that the accessory supports enhanced Car UI requests (such as AC_BACK handling)
    public static final int EXTENDEDFEATURE_ENHANCEDREQUESTCARUI = BIT(1);
    // Specifies that the accessory supports accurate audio timestamps
    public static final int EXTENDEDFEATURE_HIGHACCURACYTIMESTAMPS = BIT(2);
    // Supports interacting via knobs.
    public static final int DISPLAYFEATURES_KNOBS = BIT(1);
    // Supports interacting via low fidelity touch.
    public static final int DISPLAYFEATURES_LOWFIDELITYTOUCH = BIT(2);
    // Supports interacting via high fidelity touch.
    public static final int DISPLAYFEATURES_HIGHFIDELITYTOUCH = BIT(3);
    // Supports interacting via touchpad.
    public static final int DISPLAYFEATURES_TOUCHPAD = BIT(4);
    public static final int APPEARANCEMODE_LIGHT = 0;
    public static final int APPEARANCEMODE_DARK = 1;
    public static final int APPEARANCESETTING_AUTOMATIC = 0;
    public static final int APPEARANCESETTING_USERCHOICE = 1;
    public static final int APPEARANCESETTING_ALWAYS = 2;
    // Supported UIContext URL
    public static final int UICONTEXT_MAPS = BIT(1);
    public static final int UICONTEXT_PHONE = BIT(2);
    public static final int UICONTEXT_MESSAGES = BIT(3);
    public static final int UICONTEXT_NOWPLAYING = BIT(4);
    // SiriTriggerZone
    public static final int SIRITRIGGERZONE_NOTAPPLICABLE = 0;
    public static final int SIRITRIGGERZONE_DRIVER = BIT(1); // 0x00000001


    public static final int INURL_INVALID = -1;
    public static final int INURL_MAP = 1;
    public static final int INURL_INSTRUCTION_CARD = 2;
    public static final int INURL_INSTRUMENT_CLUSTER = 3;
    public static final int AUDIO_CREATE_FAILED  = -9;
    public static final int AUDIO_MAIN_ALERT = 3;
    public static final int AUDIO_MAIN_DEFAULT = 1;
    public static final int AUDIO_MAIN_MEASUREMENT = 8;
    public static final int AUDIO_MAIN_MEDIA = 4;
    public static final int AUDIO_MAIN_NONE = 0;
    public static final int AUDIO_MAIN_PHONE = 5;
    public static final int AUDIO_MAIN_SIRI_RECOGNIZING = 7;
    public static final int AUDIO_MAIN_SIRI_SPEAKING = 6;
    public static final int CANCELLED = -8;
    public static final int CARPLAY_AUDIO_MAIN_DEFAULT_INPUT = 2;
    public static final int CLIENT_CONNECTED = 1;
    public static final int CLIENT_DISCONNECTED = 2;
    public static final int CLIENT_SESSION_STARTED = 4;
    public static final int CLIENT_SESSION_STOPPED = 5;
    public static final int CLIENT_STATUS_CONNECTED = 1;
    public static final int CLIENT_STATUS_DISCONNECTED = 3;
    public static final int CLIENT_STATUS_SESSION_ACTIVE = 2;
    public static final int CLIENT_UPDATE = 3;
    public static final int CLIENTTYPE_USB = 1;
    public static final int CLIENTTYPE_USB_WIFI = 3;
    public static final int CLIENTTYPE_WIFI = 2;
    public static final int FEATURE_INVALID = 0;
    public static final int FEATURE_ENHANCEDSIRI = BIT(0);
    public static final int FEATURE_VIEWAREAS = BIT(1);
    public static final int FEATURE_UICONTEXT = BIT(2);
    public static final int FEATURE_ALTSCREEN = BIT(3);
    public static final int FEATURE_CORNERMASKS = BIT(4);
    public static final int FEATURE_FOCUSTRANSFER = BIT(5);
    public static final int VOICEMODE_DISABLE = -1;
    public static final int VOICEMODE_KEYWORD = 1;
    public static final int VOICEMODE_VOICEACTIVITY = 2;
    public static final int STREAMSTATE_OFF = 0;
    public static final int STREAMSTATE_BUFFERING = 1;
    public static final int STREAMSTATE_STREAMING = 2;
    public static final int SCREEN_TYPE_MAIN = 0;
    public static final int SCREEN_TYPE_ALT1 = 1;
    public static final int SCREEN_TYPE_ALT2 = 2;
    public static final int LOCATION_STEERINGWHEEL = 0x00;
    public static final int LOCATION_CENTERCONSOLE = 0x01;
    public static final int LOCATION_UNKNOWN = 0x02;
    public static final int PRESS_DURATION_SHORT = 0x00;
    public static final int PRESS_DURATION_LONG = 0x01;
    public static final int DATA_EOF = -6;
    public static final int DEVICE_BONJOUR_FAILED = -154;
    public static final int DEVICE_IAP2_FAILED = -152;
    public static final int DEVICE_INIT_FAILED = -150;
    public static final int DEVICE_NETWORK_FAILED = -153;
    public static final int DEVICE_NOT_CONNECTED = -156;
    public static final int DEVICE_USB_MODE_FAILED = -151;

    public static final int FAILURE = -1;
    public static final int INVALID_ARGS = -3;
    public static final int INVALID_HANDLE = -2;
    public static final int NO_ENOUGH_MEMORY = -4;
    public static final int NOT_STARTED = -103;
    public static final int NOT_STOPPED = -105;
    public static final int NOTIFY_AUDIO_ALT_STARTED = 4;
    public static final int NOTIFY_AUDIO_ALT_STOPPED = 6;
    public static final int NOTIFY_AUDIO_MAIN_STARTED = 3;
    public static final int NOTIFY_AUDIO_MAIN_STOPPED = 5;
    public static final int NOTIFY_SCREEN_STARTED = 1;
    public static final int NOTIFY_SCREEN_STOPPED = 2;
    public static final int PLATFORM_INIT_FAILED = -155;
    public static final int SIRI_BTNDOWN = 2;
    public static final int SIRI_BTNUP = 3;
    public static final int SIRI_PREWARM = 1;
    public static final int SIRI_VOICEACTIVATION = 4;
    public static final int SUCCESS = 0;
    public static final int TIMEOUT  = -7;
    public static final int UNKNOWN_ERROR = -158;
    public static final int UNSUPPORTED = -5;
    public static final int MAX_ALTSCREEN_NUM = 2;

    private CarPlayNative mNative = null;

    public CarPlay() {
        mNative = CarPlayNative.getInstance();
        LogUtil.info(TAG, "CarPlay constructor");
        mNative.init();
    }

    public static final String APP_DIAL(String number) {
        String dial = "tel:" + number;
        LogUtil.info(TAG, "dial = " + dial);
        return dial;
    }

    public static final int BIT(int bits) {
        int ret = 1 << bits;
        return ret;
    }

    public int create(CarPlayDelegate delegate, Object userContext) throws java.lang.Exception {
        LogUtil.info(TAG, "CarPlay create is called");
        if (mNative != null)
            return mNative.create(delegate, userContext);
        else
            throw new Exception("mNative is null");
    }

    public int refreshClients() {
        int ret = -1;
        return ret;
    }

    public int destroy() throws java.lang.Exception {
        LogUtil.info(TAG, "destroy");
        if (mNative != null)
            return mNative.destroy();
        else
            throw new Exception("mNative is null");

    }

    /**
     * setAAudioDeviceId.
     * @param audioInfo  CarPlayAudioDeviceInfo class
     * @return int: result of API call
     */
    public int setAAudioDeviceId(CarPlayAudioDeviceInfo audioInfo) throws java.lang.Exception {
        LogUtil.info(TAG, "setAAudioDeviceId");
        if (mNative != null) {
            return mNative.setAAudioDeviceId(audioInfo);
        } else {
            throw new Exception("mNative is null");
        }
    }

    public int getListenPort() throws java.lang.Exception  {
        LogUtil.info(TAG, "getListenPort");
        if (mNative != null)
            return mNative.getListenPort();
        else
            throw new Exception("mNative is null");
    }

    /**
     * getPeerAddress.
     * @return String: peer Address
     */
    public String getPeerAddress() throws java.lang.Exception {
        LogUtil.info(TAG, "getPeerAddress");
        if (mNative != null) {
            return mNative.getPeerAddress();
        } else {
            throw new Exception("mNative is null");
        }
    }

    /**
     * getPairingIdentity.
     * @return String: Pairing identity string
     */
    public String getPairingIdentity() throws java.lang.Exception {
        LogUtil.info(TAG, "getPairingIdentity");
        if (mNative != null) {
            return mNative.getPairingIdentity();
        } else {
            throw new Exception("mNative is null");
        }
    }

    /**
     * getSourceVersion.
     * @return String: Device side CarPlay source version string
     */
    public String getSourceVersion() throws java.lang.Exception {
        LogUtil.info(TAG, "getSourceVersion");
        if (mNative != null) {
            return mNative.getSourceVersion();
        } else {
            throw new Exception("mNative is null");
        }
    }

    public static String notificationToString(int notification) {
        String ret = "";
        return ret;
    }

    public static final class InfoMsg extends Object {
        // [String] MAC address for the Bluetooth device which the accessory has.
        public String mbluetoothId;
        // [String] set device ID.
        public String mDeviceId;
        // [DisPlayInfo] Available displays.
        public DisPlayInfo mDisPlayInfo;
        // [int] mask of any platform-specific extended features. See ExtendedFeature_* constants.
        public int mExtendedFeature;
        // [String] Firmware revision of the accessory.
        public String mFiremwareRevision;
        // [String] Hardware revision of the accessory.
        public String mHardwareRevision;
        // [HidDevicesInfo] all supported HID devices descriptions.
        public HidDevicesInfo mHidDevicesInfo;
        // [String[]] Languages supported by the accessory's character recognizer.
        public String[] mHidLaunguages;
        // [int] mask of UI elements that are affected in limited UI mode.
        public int mLimitedUiElements;
        // [Boolean] Whether or not limited UI is enabled.
        public boolean mSupportLimitedUi;
        // [String] Manufacturer of the accessory.
        public String mManufacturer;
        // [String] Model name of the device (e.g. Device1,1).
        public String mModelName;
        // [Boolean] Indicates if it's dark outside and appearance should change to suit night time use.
        public boolean mNightMode;
        // [String] path for 104x104 pixel icon representing the accessory's logo.
        public String mOemIconPath;
        // [OemIcon[]] Array of OEM icons
        public OemIcon[] mOemIcons;
        // [String] Label text to accompony the accessory's logo.
        public String mOemIconLabel;
        // [Boolean] Whether or not to display the OEM icon.
        public boolean mOemIconVisible;
        // [String] OSInfo string: name, version and architecture (e.g. "Darwin 13.0.0 x86_64").
        public String mOsInfo;
        // [Boolean] Whether or not to use right-hand drive mode.
        public boolean mRightHandDrive;
        // [EnhancedSiriInfo] Accessoryʼs capabilities to activate Siri.
        public EnhancedSiriInfo mEnhancedSiriInfo;
        // [ButtonInfo] a description for the location(s) and press duration(s) of the car's buttons.
        public ButtonInfo mButtonInfo;
        // [int] mask for the Accessory approved features(see FEATURE_*)
        public int mEnabledFeatures;
        // [int] mask for the Accessory supported contextURLs(see UIContext_*)
        public int mEnabledUiContextUrls;
        // [int] mask of contextURLs to notify accessory when UIContext is already on screen.(see UIContext_*)
        public int mNowOnDisPlayUiContextUrls;
        // [int] mask of altScreenURLs for instrument cluster displays.(e.g. BIT(INURL_MAP) | BIT(INURL_INSTRUCTION_CARD))
        public int mAltScreenSuggestUiUrls;
        // [Dictionary] Initial modes of the accessory. Contains the same keys as the "changeModes" command parameters.
        public ModesInfo mModesInfo;

        /**
         * default constructor
         */
        public InfoMsg() {
            mDisPlayInfo = new DisPlayInfo();
            mHidDevicesInfo = new HidDevicesInfo();
            mEnhancedSiriInfo = new EnhancedSiriInfo();
            mButtonInfo = new ButtonInfo();
            mModesInfo = new ModesInfo();
        }

        /**
         * setHidLaunguages.
         * @param hidLaunguages array of support hidLaunguages
         */
        public void setHidLaunguages(String[] hidLaunguages) {
            LogUtil.info(TAG, "setHidLaunguages");
            mHidLaunguages = new String[hidLaunguages.length];
            for (int i = 0; i < hidLaunguages.length; ++i) {
                mHidLaunguages[i] = hidLaunguages[i];
            }
        }

        /**
         * setButtonInfo.
         * @param location  see CarPlay.LOCATION_*
         * @param duration  see CarPlay.PRESS_DURATION_*
         */
        public void setButtonInfo(int location, int duration) {
            mButtonInfo.location = location;
            mButtonInfo.pressDuration = duration;
        }
    }

    public static final class GenericHidInfo extends Object {
        public int countryCode;
        public int vendorId;
        public int productId;
        public byte[] descriptor;
    }

    public static final class TouchPadInfo extends Object {
        public int countryCode;
        public int vendorId;
        public int productId;
        public int logicalMinX;
        public int logicalMaxX;
        public int logicalMinY;
        public int logicalMaxY;
        public int heightPhysical;
        public int widthPhysical;
        public boolean gestureSupported;
        public int maxAlternatives;
    }

    public static final class TelephoneKeyInfo extends Object {
        public int countryCode;
        public int vendorId;
        public int productId;
        public int keyMask;
    }

    public static final class  PlayKeyInfo extends Object {
        public int countryCode;
        public int vendorId;
        public int productId;
        public int keyMask;
    }

    public static final class OemIcon extends Object {
        public int mHeight;
        public int mWidth;
        public boolean mPreRender;
        public String mPath;

        /**
         * default constructor.
         */
        public OemIcon() {
            mHeight = 0;
            mWidth = 0;
            mPreRender = false;
            mPath = "";
        }

        /**
         * OemIcon.
         * @param height  height of oemIcon
         * @param width  width of oemIcon
         * @param isOemIconPreRender  mask of oemIcons's background
         * @param oemIconPath  path of oemIcon
         */
        public OemIcon(int height, int width, boolean isOemIconPreRender, String oemIconPath) {
            mHeight = height;
            mWidth = width;
            mPreRender = isOemIconPreRender;
            mPath = oemIconPath;
        }

        /**
         * copyIcon.
         * @param icon  OemIcon
         */
        public void copyIcon(OemIcon icon) {
            mHeight = icon.mHeight;
            mWidth = icon.mWidth;
            mPreRender = icon.mPreRender;
            mPath = icon.mPath;
        }
    }

    public static final class KnobInfo extends Object {
        public int countryCode;
        public int vendorId;
        public int productId;
        public int min;
        public int max;
    }

    public static final class EnhancedSiriInfo extends Object {
        public boolean enhancedSiriButton;
        public boolean enhancedSiriVoice;
        // see SIRITRIGGERZONE_*
        public int siriTriggerZones;
        public String voiceModelCurrentLanguage;
        public String[] voiceModelSupportedLanguages;

        /**
         * default constructor.
         */
        public EnhancedSiriInfo() {
            enhancedSiriButton = false;
            enhancedSiriVoice = false;
            siriTriggerZones = SIRITRIGGERZONE_NOTAPPLICABLE;
        }

        /**
         * When enhancedSiriVoice is false use this constructor.
         * @param siriButton  Indicates support for instant activation on button press
         */
        public EnhancedSiriInfo(boolean siriButton) {
            enhancedSiriButton = siriButton;
            enhancedSiriVoice = false;
            siriTriggerZones = SIRITRIGGERZONE_NOTAPPLICABLE;
        }

        /**
         * When enhancedSiriVoice is true use this constructor.
         * @param siriButton  Indicates support for instant activation on button press
         * @param triggerZones  Bitmask describing the location in the vehicle the keyword was detected
         * @param curLanguage  Currently set language of the voice model,
         * @param supportLanguages  Array of languages supported by the voice trigger model in the accessory
         */
        public EnhancedSiriInfo(boolean siriButton, int triggerZones, String curLanguage, String[] supportLanguages) {
            enhancedSiriButton = siriButton;
            enhancedSiriVoice = true;
            siriTriggerZones = triggerZones;
            voiceModelCurrentLanguage = curLanguage;
            voiceModelSupportedLanguages = new String[supportLanguages.length];
            for (int i = 0; i < supportLanguages.length; ++i) {
                voiceModelSupportedLanguages[i] = supportLanguages[i];
            }
        }
    }

    public static final class ButtonInfo extends Object {
        public int location;
        public int pressDuration;
    }

    public static final class ViewArea extends Object {
        public int widthPixel;
        public int heightPixel;
        public int originX;
        public int originY;
    }

    public static final class AccessoryInfo extends Object {
        public String mbtId;
        public String mName;
        public String mModel;
        public String mFwRevision;
        public String mHwRevision;
        public String mManufacturer;
        public String mSerialNo;
        public String mUniqueId;
        public String mOsInfo;
    }

    public static final class OemInfo extends Object {
        public boolean isEnabled;
        public String  lable;
        public String path;
    }

    public static final class DisPlayInfo extends Object {
        // mask for the Accessory supported DisPlay features. See DisplayFeatures_*
        public int mDisplayFeatures;
        // mask for the Accessory supported features. See FEATURE_*
        public int mEnabledFeatures;
        public ScreenInfo mScreenInfo;
        public AltScreenInfo[] mAltScreenInfo;
        public ViewAreaInfo mViewAreaInfo;

        /**
         * default constructor.
         */
        public DisPlayInfo() {
            mScreenInfo = new ScreenInfo();
            mViewAreaInfo = new ViewAreaInfo();
        }

        /**
         * setScreenInfo.
         * @param heightPixel  heightPixel of main screen
         * @param widthPixel  widthPixel  of main screen
         * @param heightPhysical  heightPhysical of main screen
         * @param widthPhysical  widthPhysical of main screen
         * @param framesPerSecond  fps of main screen
         * @param appearanceMode  appearanceMode of main screen
         */
        public void setScreenInfo(int heightPixel, int widthPixel, int heightPhysical,
            int widthPhysical, int framesPerSecond, String uuid, AppearanceMode appearanceMode) {
            LogUtil.info(TAG, "DisPlayInfo setScreenInfo");
            mScreenInfo.heightPhysical = heightPhysical;
            mScreenInfo.widthPhysical = widthPhysical;
            mScreenInfo.heightPixel = heightPixel;
            mScreenInfo.widthPixel = widthPixel;
            mScreenInfo.framesPerSecond = framesPerSecond;
            mScreenInfo.uuid = uuid;
            mScreenInfo.mAppearanceMode = new AppearanceMode(appearanceMode);
        }

        /**
         * setAltScreenInfo.
         * @param altScreenInfo  array of AltScreenInfo(max size of altScreen is two）
         */
        public void setAltScreenInfo(AltScreenInfo[] altScreenInfo) {
            LogUtil.info(TAG, "DisPlayInfo setAltScreenInfo");
            if (null == altScreenInfo || altScreenInfo.length == 0) {
                LogUtil.error(TAG, "altScreenInfo is NULL or length is 0");
                return;
            }
            int length = altScreenInfo.length > MAX_ALTSCREEN_NUM ? MAX_ALTSCREEN_NUM : altScreenInfo.length;
            mAltScreenInfo = new AltScreenInfo[length];
            for (int i = 0; i < length; i++) {
                mAltScreenInfo[i] = new AltScreenInfo(altScreenInfo[i]);
            }
        }

        /**
         * setViewAreaInfo.
         * @param viewAreaCount  Count of ViewAreas
         * @param initViewAreaIndex Index of ViewAreas
         * @param needSafeAreas  true: need SafeArea; false: no need SafeArea
         * @param viewAreas  array of ViewAreas
         * @param safeAreas  array of SafeAreas
         */
        public void setViewAreaInfo(int viewAreaCount, int initViewAreaIndex, boolean needSafeAreas,
                                    ViewArea[] viewAreas, ViewArea[] safeAreas) {
            LogUtil.info(TAG, "DisPlayInfo setViewAreaInfo");
            mViewAreaInfo.viewAreaCount = viewAreaCount;
            mViewAreaInfo.initViewAreaIndex = initViewAreaIndex;
            mViewAreaInfo.needSafeAreas = needSafeAreas;
            if (needSafeAreas && viewAreaCount != 0) {
                if (safeAreas.length != viewAreas.length) {
                    LogUtil.error(TAG, "DisPlayInfo safeAreas.length(" + safeAreas.length
                            + ") != viewAreas.length(" + viewAreas.length + ") return");
                    return;
                }
            }
            mViewAreaInfo.viewAreas = new ViewArea[viewAreas.length];
            mViewAreaInfo.safeAreas = new ViewArea[viewAreas.length];
            for (int i = 0; i < viewAreaCount; i++) {
                mViewAreaInfo.viewAreas[i] = viewAreas[i];
                if (needSafeAreas) {
                    mViewAreaInfo.safeAreas[i] = safeAreas[i];
                }
            }
        }
    }

    public static final class ModesInfo extends Object {
        public boolean mPhoneActive;
        public boolean mTurnByTurnActive;
        public int mSpeechMode;
        CarPlayResourceManager.ResourceChange mAudioResource;
        CarPlayResourceManager.ResourceChange mScreenResource;
        CarPlayResourceManager.PermanentResource mPermAudioResource;
        CarPlayResourceManager.PermanentResource mPermScreenResource;

        /**
         * default constructor.
         */
        public ModesInfo() {
            mAudioResource = new CarPlayResourceManager.ResourceChange();
            mScreenResource = new CarPlayResourceManager.ResourceChange();
            mPermAudioResource = new CarPlayResourceManager.PermanentResource();
            mPermScreenResource = new CarPlayResourceManager.PermanentResource();
        }

        /**
         * ModesInfo.
         * @param phoneActive  phonecall state
         * @param turnByturnActive  turnByTurn state
         * @param speechMode  see CarPlayResourceManager.SPEECH_*
         * @param audioResource  resource of audio
         * @param screenResource  resource of screen
         * @param permAudioResource  resource of PermanentAudio
         * @param permScreenResource  resource of PermanentScreen
         */
        public ModesInfo(boolean phoneActive, boolean turnByturnActive, int speechMode,
                         CarPlayResourceManager.ResourceChange audioResource,
                         CarPlayResourceManager.ResourceChange screenResource,
                         CarPlayResourceManager.PermanentResource permAudioResource,
                         CarPlayResourceManager.PermanentResource permScreenResource) {
            mPhoneActive = phoneActive;
            mTurnByTurnActive = turnByturnActive;
            mSpeechMode = speechMode;
            mAudioResource = new CarPlayResourceManager.ResourceChange(audioResource);
            mScreenResource = new CarPlayResourceManager.ResourceChange(screenResource);
            mPermAudioResource = new CarPlayResourceManager.PermanentResource(permAudioResource);
            mPermScreenResource = new CarPlayResourceManager.PermanentResource(permScreenResource);
        }

        /**
         * setAppState.
         * @param phoneActive  phonecall state
         * @param turnByturnActive  turnByTurn state
         * @param speechMode  see CarPlayResourceManager.SPEECH_*
         */
        public void setAppState(boolean phoneActive, boolean turnByturnActive, int speechMode) {
            mPhoneActive = phoneActive;
            mTurnByTurnActive = turnByturnActive;
            mSpeechMode = speechMode;
        }

        /**
         * initialModeChange.
         * @param audioResource  Audio Resource
         * @param screenResource  Screen Resource
         */
        public void initialModeChange(CarPlayResourceManager.ResourceChange audioResource,
                                 CarPlayResourceManager.ResourceChange screenResource) {
            mAudioResource = new CarPlayResourceManager.ResourceChange(audioResource);
            mScreenResource = new CarPlayResourceManager.ResourceChange(screenResource);
        }

        /**
         * initialPermanentResource.
         * @param permAudioResource  Permanent Audio Resource
         * @param permScreenResource  Permanent Screen Resource
         */
        public void initialPermanentResource(CarPlayResourceManager.PermanentResource permAudioResource,
                                        CarPlayResourceManager.PermanentResource permScreenResource) {
            mPermAudioResource = new CarPlayResourceManager.PermanentResource(permAudioResource);
            mPermScreenResource = new CarPlayResourceManager.PermanentResource(permScreenResource);
        }
    }

    public static final class HidDevicesInfo extends Object {
        public int keyMask;
        public TouchScreenInfo mTouchScreenInfo;
        public KnobInfo mKnobInfo;
        public PlayKeyInfo mPlayKeyInfo;
        public TelephoneKeyInfo mTelKeyInfo;
        public TouchPadInfo mTouchPadInfo;

        /**
         * default Constructor.
         */
        public HidDevicesInfo() {
            mTouchScreenInfo = new TouchScreenInfo();
            mKnobInfo = new KnobInfo();
            mPlayKeyInfo = new PlayKeyInfo();
            mTelKeyInfo = new TelephoneKeyInfo();
            mTouchPadInfo = new TouchPadInfo();
        }

        /**
         * setTouchScreenInfo.
         */
        public void setTouchScreenInfo(int countryCode, int vendorId, int productId, int logicalMinX,
                                int logicalMaxX, int logicalMinY, int logicalMaxY) {
            LogUtil.info(TAG, "setTouchScreenInfo");
            mTouchScreenInfo.countryCode = countryCode;
            mTouchScreenInfo.productId = productId;
            mTouchScreenInfo.vendorId = vendorId;
            mTouchScreenInfo.logicalMinX = logicalMinX;
            mTouchScreenInfo.logicalMaxX = logicalMaxX;
            mTouchScreenInfo.logicalMinY = logicalMinY;
            mTouchScreenInfo.logicalMaxY = logicalMaxY;
        }

        /**
         * setKnobInfo.
         */
        public void setKnobInfo(int countryCode, int vendorId, int productId, int min, int max) {
            LogUtil.info(TAG, "setKnobInfo");
            mKnobInfo.countryCode = countryCode;
            mKnobInfo.vendorId = vendorId;
            mKnobInfo.productId = productId;
            mKnobInfo.max = max;
            mKnobInfo.min = min;
        }

        /**
         * setPlayKeyInfo.
         * @param countryCode  int
         * @param vendorId  int
         * @param productId  int
         * @param keyMask  keyMask of PlayKey(See CarPlayPlayKey.KEY_*)
         */
        public void setPlayKeyInfo(int countryCode, int vendorId, int productId, int keyMask) {
            LogUtil.info(TAG, "setPlayKeyInfo");
            mPlayKeyInfo.countryCode = countryCode;
            mPlayKeyInfo.vendorId = vendorId;
            mPlayKeyInfo.productId = productId;
            mPlayKeyInfo.keyMask = keyMask;
        }

        /**
         * setTelephoneKeyInfo.
         * @param countryCode  int
         * @param vendorId  int
         * @param productId  int
         * @param keyMask  keyMask of telphone(See CarPlayTelephoneKey.KEY_*)
         */
        public void setTelephoneKeyInfo(int countryCode, int vendorId, int productId, int keyMask) {
            LogUtil.info(TAG, "setTelephoneKeyInfo");
            mTelKeyInfo.countryCode = countryCode;
            mTelKeyInfo.vendorId = vendorId;
            mTelKeyInfo.productId = productId;
            mTelKeyInfo.keyMask = keyMask;
        }

        /**
         * setTouchPadInfo.
         */
        public void setTouchPadInfo(int countryCode, int vendorId, int productId, int logicalMinX,
                                    int logicalMaxX, int logicalMinY, int logicalMaxY, int heightPhysical,
                                    int widthPhysical, boolean gestureSupported, int maxAlternatives) {
            LogUtil.info(TAG, "setTouchPadInfo");
            mTouchPadInfo.countryCode = countryCode;
            mTouchPadInfo.vendorId = vendorId;
            mTouchPadInfo.productId = productId;
            mTouchPadInfo.logicalMaxX = logicalMaxX;
            mTouchPadInfo.logicalMaxY = logicalMaxY;
            mTouchPadInfo.logicalMinX = logicalMinX;
            mTouchPadInfo.logicalMinY = logicalMinY;
            mTouchPadInfo.heightPhysical = heightPhysical;
            mTouchPadInfo.widthPhysical = widthPhysical;
            mTouchPadInfo.gestureSupported = gestureSupported;
            mTouchPadInfo.maxAlternatives = maxAlternatives;
        }
    }

    public static final class AppearanceMode extends Object {
        public int mUiMode;
        public int mUiSetting;
        public boolean mIsSupportMap;
        public int mMapMode;
        public int mMapSetting;

        /**
         * AppearanceMode.
         * @param uiMode  use CarPlay.APPEARANCEMODE_*
         * @param uiSetting  use CarPlay.APPEARANCESETTING_*
         */
        public AppearanceMode(int uiMode, int uiSetting) {
            mUiMode = uiMode;
            mUiSetting = uiSetting;
            mIsSupportMap = false;
        }

        /**
         * AppearanceMode.
         * @param uiMode  use CarPlay.APPEARANCEMODE_*
         * @param uiSetting  use CarPlay.APPEARANCESETTING_*
         * @param mapMode  use CarPlay.APPEARANCEMODE_*
         * @param mapSetting  use CarPlay.APPEARANCESETTING_*
         */
        public AppearanceMode(int uiMode, int uiSetting, int mapMode, int mapSetting) {
            mUiMode = uiMode;
            mUiSetting = uiSetting;
            mIsSupportMap = true;
            mMapMode = mapMode;
            mMapSetting = mapSetting;
        }

        /**
         * Copy constructor.
         * @param that  AppearanceMode
         */
        public AppearanceMode(AppearanceMode that) {
            this.mUiMode = that.mUiMode;
            this.mUiSetting = that.mUiSetting;
            this.mIsSupportMap = that.mIsSupportMap;
            this.mMapMode = that.mMapMode;
            this.mMapSetting = that.mMapSetting;
        }
    }

    public static final class ScreenInfo extends Object {
        public AppearanceMode mAppearanceMode;
        public int heightPixel;
        public int widthPixel;
        public int heightPhysical;
        public int widthPhysical;
        public int framesPerSecond;
        public String uuid;

        /**
         * default Constructor.
         */
        public ScreenInfo() {}

        /**
         * Constructor(main screen).
         */
        public ScreenInfo(int heightPixel, int widthPixel, int heightPhysical, int widthPhysical,
            int fps, String uuid, AppearanceMode appearance) {
            this.heightPixel = heightPixel;
            this.widthPixel = widthPixel;
            this.heightPhysical = heightPhysical;
            this.widthPhysical = widthPhysical;
            this.uuid = uuid;
            framesPerSecond = fps;
            mAppearanceMode = new AppearanceMode(appearance);
        }
    }

    public static final class AltScreenInfo extends Object {
        public AppearanceMode mAppearanceMode;
        public int heightPixel;
        public int widthPixel;
        public int heightPhysical;
        public int widthPhysical;
        public int framesPerSecond;
        public int inUrl;
        public String uuid;

        /**
         * Constructor(AltScreen).
         */
        public AltScreenInfo(int heightPixel, int widthPixel, int heightPhysical, int widthPhysical,
            int fps, int inUrl, String uuid, AppearanceMode appearanceMode) {
            this.heightPixel = heightPixel;
            this.widthPixel = widthPixel;
            this.heightPhysical = heightPhysical;
            this.widthPhysical = widthPhysical;
            framesPerSecond = fps;
            this.inUrl = inUrl;
            this.uuid = uuid;
            mAppearanceMode = new AppearanceMode(appearanceMode);
        }

        /**
         * Copy constructor.
         */
        public AltScreenInfo(AltScreenInfo that) {
            this.heightPixel = that.heightPixel;
            this.widthPixel = that.widthPixel;
            this.heightPhysical = that.heightPhysical;
            this.widthPhysical = that.widthPhysical;
            this.framesPerSecond = that.framesPerSecond;
            this.inUrl = that.inUrl;
            this.uuid = that.uuid;
        }
    }

    public static final class ViewAreaInfo extends Object {
        public int viewAreaCount;
        public int initViewAreaIndex;
        public boolean needSafeAreas;
        public ViewArea[] viewAreas;
        public ViewArea[] safeAreas;
    }

    public static final class TouchScreenInfo extends Object {
        public int countryCode;
        public int vendorId;
        public int productId;
        public int logicalMinX;
        public int logicalMaxX;
        public int logicalMinY;
        public int logicalMaxY;
    }
}