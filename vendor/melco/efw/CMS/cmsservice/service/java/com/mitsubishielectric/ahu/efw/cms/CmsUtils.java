/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsUtilsEnum.GET_CANONICAL_PATH;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsUtilsEnum.GET_LINK_CAPABILITY_STATE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsUtilsEnum.GET_STATE_FOR_DMM_DEVICE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsUtilsEnum.LOAD_DEFAULT_WIRELESS_CONFIG_PROPERTIES;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsUtilsEnum.LOAD_WIRELESS_CONFIG_PROPERTIES;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsUtilsEnum.READFILE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsUtilsEnum.SAFE_ON_FINISH1;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsUtilsEnum.SAFE_ON_FINISH2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsUtilsEnum.SAFE_ON_FINISH3;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsUtilsEnum.UPDATE_SYSTEM_PROPERTY;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.CMS_UTILS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.COMMUNICATION_WITH_BINDER_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.FAILURE_STATUS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.SUCCESS_STATUS;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState;

import android.content.SharedPreferences;
import android.content.res.Resources;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.os.RemoteException;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.Base64;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BtSwitcherState;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionEvent;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.IWifiManager;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.IOffModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.IUsbModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class CmsUtils {

    private static final LogdogCMS mLog = new LogdogCMSImpl(CMS_UTILS);

    public static final String PROJECTION_RESTRICTED_PREF = "PROJECTION_RESTRICTED";
    public static final String LAST_AP_CAP_PREF = "last_ap_cap";
    public static final String WIFI_PRESHARED_KEY = "wifi_preshared_key";
    public static final String UCONNECT_NAME = "Uconnect";

    private static final int INCORRECT_USB_BUS = -1;
    private static final int INCORRECT_USB_DEV = -1;
    private static final String INCORRECT_USB_BUS_STR = "-1";
    private static final String INCORRECT_USB_DEV_STR = "-1";

    private static final int USB_BUS_INDEX = 4;
    private static final int USB_DEV_INDEX = 5;

    public static final int WIRELESS_MODE_CONFIG_RESOURCE = R.raw.wirelessmodeconfig;

    private static final Random mRandom = new SecureRandom();
    private static final String NUMERIC_SYMBOLS = "0123456789";
    private static final String LOWERCASE_SYMBOLS = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE_SYMBOLS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String SPECIAL_SYMBOLS = "@!?+-_;:#&$%,.()<>";
    private static final String ALLOWED_PRESHARED_KEY_SYMBOLS =
            NUMERIC_SYMBOLS + LOWERCASE_SYMBOLS + UPPERCASE_SYMBOLS + SPECIAL_SYMBOLS;
    private static final long WIFI_AP_PASSWORD_LENGTH = 32;

    public static int getLinkCapabilityState(int linkStatus) {
        int result = DeviceCapabilityState.INVALID_LINKSTATUS;
        if (linkStatus == DeviceMirrorStatus.LINK_STATUS_ACTIVATED.ordinal()
                || linkStatus == DeviceMirrorStatus.LINK_STATUS_SHOW_VIDEO.ordinal()
                || linkStatus == DeviceMirrorStatus.LINK_STATUS_AAP_FRX.ordinal()
                || linkStatus == DeviceMirrorStatus.LINK_STATUS_AAP_USERSWITCH.ordinal()) {
            result = DeviceCapabilityState.ACTIVE;
        } else if (linkStatus == DeviceMirrorStatus.LINK_STATUS_DEACTIVATED.ordinal()
                || linkStatus == DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR.ordinal()
                || linkStatus == DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED.ordinal()) {
            result = DeviceCapabilityState.DISACTIVE;
        } else if (linkStatus == DeviceMirrorStatus.LINK_STATUS_DEACTIVATING.ordinal()) {
            result = DeviceCapabilityState.DISPOSING;
        } else if (linkStatus == DeviceMirrorStatus.LINK_STATUS_ACTIVATING.ordinal()) {
            result = DeviceCapabilityState.STANDBY;
        } else {
            mLog.i(GET_LINK_CAPABILITY_STATE, "Unknown link status: " + linkStatus);
        }

        return result;
    }

    @NonNull
    public static WifiConfiguration getWifiConfiguration(
            @NonNull ICmsContext context,
            @NonNull WifiConfiguration base,
            int band,
            @NonNull String cap) {
        WifiConfiguration config = new WifiConfiguration(base);

        if (band == Constants.WIFI_2HGZ_BAND) {
            config.apBand = WifiConfiguration.AP_BAND_2GHZ;
        } else if (band == Constants.WIFI_5HGZ_BAND) {
            config.apBand = WifiConfiguration.AP_BAND_5GHZ;
        } else {
            mLog.i(GET_STATE_FOR_DMM_DEVICE, "Unknown band: " + band);
        }

        String apPassword = retrieveWifiApPassword(context);
        byte[] hash = apPassword.getBytes(Charset.defaultCharset());
        String postfix = String.format("-%02x%02x%02x%02x", hash[0], hash[1], hash[2], hash[3]);

        config.SSID = UCONNECT_NAME + postfix;

        config.allowedKeyManagement.clear();
        config.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.SAE);

        config.allowedAuthAlgorithms.clear();
        config.allowedAuthAlgorithms.set(WifiConfiguration.AuthAlgorithm.OPEN);

        config.allowedPairwiseCiphers.clear(WifiConfiguration.PairwiseCipher.TKIP);
        config.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.CCMP);

        config.preSharedKey = apPassword;
        config.apChannel = getApChannel(context, band, cap, config.apChannel);

        return config;
    }

    public static int getApChannel(
            @NonNull ICmsContext context, int band, @Nullable String cap, int defaultValue) {
        CountryCodeRecord countryRecord =
                context.getLocalService(IWifiManager.class).getCountryCodeRecord();
        int result = defaultValue;
        if ((cap != null) && (countryRecord != null)) {
            result = countryRecord.getBand(cap, band);
        }

        return result;
    }

    public static boolean isUnstableState(@NonNull BtSwitcherState state) {
        boolean result = false;
        if (BtSwitcherState.DISABLING == state || BtSwitcherState.ENABLING == state) {
            result = true;
        }

        return result;
    }

    @Nullable
    public static String getActiveCapabilityFromMirrorDevice(
            @NonNull DeviceMirrorDevice linkDevice) {
        return findTransitionEvents(linkDevice.getCurrentMode(), linkDevice.getLinkType())
                .map(TransitionEvent::getCapability)
                .findAny()
                .orElse(null);
    }

    @NonNull
    private static Stream<TransitionEvent> findTransitionEvents(int currentMode, int linkType) {
        return Arrays.stream(TransitionEvent.findEventsByDmmMode(currentMode))
                .filter(e -> e.getLinkType().ordinal() == linkType);
    }

    @Nullable
    public static TransitionState getStateForDmmDevice(
            @NonNull DeviceMirrorDevice dmmDevice, @NonNull String cap) {
        TransitionState result = null;

        switch (cap) {
            case DeviceInformation.DeviceCapability.CAP_CARPLAY:
                result = TransitionState.STARTED_CARPLAY;
                break;

            case DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO:
                result = TransitionState.STARTED_ANDROID_AUTO;
                break;

            case DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY:
                if (dmmDevice.getUsbDevice() == null) {
                    result = TransitionState.STARTED_WIFI5_CARPLAY;
                } else {
                    result = TransitionState.STARTED_WIFI5_CARPLAY_WITH_USB;
                }
                break;

            case DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO:
                if (dmmDevice.getUsbDevice() == null) {
                    result = TransitionState.STARTED_WIFI5_ANDROID_AUTO;
                } else {
                    result = TransitionState.STARTED_WIFI5_ANDROID_AUTO_WITH_USB;
                }
                break;

            case DeviceInformation.DeviceCapability.CAP_CARLIFE:
                result = TransitionState.STARTED_CARLIFE;
                break;

            default:
                mLog.i(GET_STATE_FOR_DMM_DEVICE, "Unknown cap: " + cap);
                break;
        }
        return result;
    }

    public static boolean isWifiApEnabled(@Nullable WifiManager manager) {
        boolean result = false;
        if (manager != null) {
            int apState = manager.getWifiApState();
            result =
                    apState == WifiManager.WIFI_AP_STATE_ENABLED
                            || apState == WifiManager.WIFI_AP_STATE_ENABLING;
        }
        return result;
    }

    public static boolean intToBoolean(int value) {
        return value == 1;
    }

    public static boolean isWifiApEnabled(@Nullable WifiManager manager, int band) {
        boolean result = false;
        if (manager != null) {
            WifiConfiguration config = manager.getWifiApConfiguration();
            result = isWifiApEnabled(manager) && config.apBand == band;
        }
        return result;
    }

    public static int getIntegerFromString(@Nullable String string, int defVal) {
        int result = defVal;
        try {
            if (string != null) {
                result = Integer.parseInt(string);
            }
        } catch (NumberFormatException ignored) {
            // result value is already defVal
        }

        return result;
    }

    public static int getHexIntFromString(@Nullable String string, int defVal) {
        int result = defVal;
        try {
            if (string != null) {
                result = Integer.parseInt(string, 16);
            }
        } catch (NumberFormatException ignored) {
            // result value is already defVal
        }
        return result;
    }

    @Nullable
    public static String nameForUsb(@Nullable String product, @Nullable String serial) {
        return (product != null && !product.isEmpty()) ? product : serial;
    }

    public static boolean isActionForbiddenInSuspend(@NonNull TransitionEvent action) {
        return action == TransitionEvent.EV_START_ANDROID_AUTO_FORCE
                || action == TransitionEvent.EV_START_WIFI_ANDROID_AUTO_FORCE
                || action == TransitionEvent.EV_START_WIFI_CARPLAY_FORCE
                || action == TransitionEvent.EV_START_ANDROID_AUTO_AUTO
                || action == TransitionEvent.EV_START_WIFI_ANDROID_AUTO_AUTO
                || action == TransitionEvent.EV_START_WIFI_CARPLAY_AUTO;
    }

    @Nullable
    public static WifiConfiguration parseConfig(@NonNull String apConfig) {
        WifiConfiguration result;
        InputStream inputStream = new ByteArrayInputStream(Base64.decode(apConfig, Base64.DEFAULT));

        try (DataInputStream wifiApBackupDataStream = new DataInputStream(inputStream)) {
            result = WifiConfiguration.getWifiConfigFromBackup(wifiApBackupDataStream);
        } catch (Exception e) {
            mLog.w(GET_STATE_FOR_DMM_DEVICE, e);
            result = null;
        }

        return result;
    }

    public static boolean wrongWifiApConfig(
            @NonNull WifiConfiguration preferred, @NonNull WifiConfiguration current) {
        return current.apBand != preferred.apBand
                || current.apChannel != preferred.apChannel
                || checkWifiSsid(preferred.SSID, current.SSID)
                || !current.allowedAuthAlgorithms.equals(preferred.allowedAuthAlgorithms)
                || !current.allowedKeyManagement.equals(preferred.allowedKeyManagement);
    }

    public static boolean checkWifiSsid(@NonNull String preffered, @Nullable String current) {
        String regex = "-[a-f0-9]{8}$";
        return current != null
                && !current.replaceFirst(regex, "").equals(preffered.replaceFirst(regex, ""));
    }

    @NonNull
    public static String retrieveWifiApPassword(@NonNull ICmsContext context) {
        String pwd;
        SharedPreferences wifiPref = context.getSharedPreferences();
        pwd = wifiPref.getString(WIFI_PRESHARED_KEY, null);
        if (pwd == null) {
            pwd = generateWifiApPassword();
            wifiPref.edit().putString(WIFI_PRESHARED_KEY, pwd).apply();
        }

        return pwd;
    }

    @NonNull
    public static String generateWifiApPassword() {
        List<Character> mandatorySymbols = new ArrayList<>();
        int index = mRandom.nextInt(NUMERIC_SYMBOLS.length());
        mandatorySymbols.add(NUMERIC_SYMBOLS.charAt(index));

        index = mRandom.nextInt(LOWERCASE_SYMBOLS.length());
        mandatorySymbols.add(LOWERCASE_SYMBOLS.charAt(index));

        index = mRandom.nextInt(UPPERCASE_SYMBOLS.length());
        mandatorySymbols.add(UPPERCASE_SYMBOLS.charAt(index));

        index = mRandom.nextInt(SPECIAL_SYMBOLS.length());
        mandatorySymbols.add(SPECIAL_SYMBOLS.charAt(index));

        StringBuilder pwd = new StringBuilder();
        IntStream intStream =
                mRandom.ints(
                        WIFI_AP_PASSWORD_LENGTH - mandatorySymbols.size(),
                        0,
                        ALLOWED_PRESHARED_KEY_SYMBOLS.length());
        intStream.forEach(i -> pwd.append(ALLOWED_PRESHARED_KEY_SYMBOLS.charAt(i)));

        for (Character symbol : mandatorySymbols) {
            index = mRandom.nextInt(pwd.length());
            pwd.insert(index, symbol);
        }

        return pwd.toString();
    }

    /**
     * Get USB device number on the bus
     *
     * @param usbPath is devfs USB device path
     * @return return device number
     */
    @NonNull
    public static String getUsbDevNum(@Nullable String usbPath) {
        return getUsbPathPart(usbPath, USB_DEV_INDEX, INCORRECT_USB_DEV);
    }

    /**
     * Get USB bus number
     *
     * @param usbPath is devfs USB device path
     * @return
     */
    @NonNull
    public static String getUsbBusNum(@Nullable String usbPath) {
        return getUsbPathPart(usbPath, USB_BUS_INDEX, INCORRECT_USB_BUS);
    }

    @NonNull
    private static String getUsbPathPart(
            @Nullable String usbPath, int usbBusIndex, int defaultVal) {
        int result = defaultVal;
        usbPath = nonNull(usbPath, "");

        String[] pathPats = usbPath.split("/");
        if (pathPats.length == 6) {
            result = CmsUtils.getIntegerFromString(pathPats[usbBusIndex], defaultVal);
        }
        return Integer.toString(result);
    }

    @NonNull
    public static <T> T nonNull(@Nullable T obj, @NonNull T def) {
        return obj == null ? def : obj;
    }

    public static boolean checkDevNum(
            @NonNull String busNum, @NonNull String devNum, @NonNull DeviceInformation d) {
        return !INCORRECT_USB_BUS_STR.equals(busNum)
                && !INCORRECT_USB_DEV_STR.equals(devNum)
                && busNum.equals(d.getExtraData(Constants.DeviceInfoKey.USB_BUSNUM))
                && devNum.equals(d.getExtraData(Constants.DeviceInfoKey.USB_DEVNUM));
    }

    @NonNull
    public static String getApState(int state) {
        String result;
        switch (state) {
            case WifiManager.WIFI_AP_STATE_ENABLED:
                result = "AP_ENABLED";
                break;
            case WifiManager.WIFI_AP_STATE_DISABLED:
                result = "AP_DISABLED";
                break;
            case WifiManager.WIFI_AP_STATE_FAILED:
                result = "AP_FAILED";
                break;
            case WifiManager.WIFI_AP_STATE_ENABLING:
                result = "AP_ENABLING";
                break;
            case WifiManager.WIFI_AP_STATE_DISABLING:
                result = "AP_DISABLING";
                break;
            default:
                result = "Unknown: " + state;
                break;
        }
        return result;
    }

    @NonNull
    public static String getStaState(int state) {
        String result;
        switch (state) {
            case WifiManager.WIFI_STATE_ENABLED:
                result = "STA_ENABLED";
                break;
            case WifiManager.WIFI_STATE_DISABLED:
                result = "STA_DISABLED";
                break;
            case WifiManager.WIFI_STATE_UNKNOWN:
                result = "STA_UNKNOWN";
                break;
            case WifiManager.WIFI_STATE_ENABLING:
                result = "STA_ENABLING";
                break;
            case WifiManager.WIFI_STATE_DISABLING:
                result = "STA_DISABLING";
                break;
            default:
                result = "Unknown: " + state;
                break;
        }
        return result;
    }

    @NonNull
    public static List<File> getFiles(@Nullable File entry) {
        File[] result = null;
        if (entry != null && entry.isDirectory()) {
            result = entry.listFiles();
        }

        if (result == null) {
            result = new File[0];
        }

        return Arrays.asList(result);
    }

    @NonNull
    public static <T> Map<T, AtomicInteger> dropDuplicatedEntries(@NonNull Iterable<T> queue) {
        Map<T, AtomicInteger> result = new HashMap<>();
        Iterator<T> iterator = queue.iterator();

        while (iterator.hasNext()) {
            T req = iterator.next();
            if (result.putIfAbsent(req, new AtomicInteger(0)) != null) {
                iterator.remove();
                result.get(req).incrementAndGet();
            }
        }

        return result;
    }

    public static boolean isProjectionRestricted(@NonNull ICmsContext ctx) {
        return ctx.getSharedPreferences().getInt(PROJECTION_RESTRICTED_PREF, 0) > 0;
    }

    public static int safeOnFinish(
            @Nullable IConnectionManagementServiceCallback callback, int status) {
        int result;
        mLog.i(SAFE_ON_FINISH1, "cb= " + toHashStr(callback) + ", s=" + status);
        if (callback != null) {
            try {
                callback.onFinish(status);
                result = SUCCESS_STATUS;
            } catch (RemoteException e) {
                mLog.w(SAFE_ON_FINISH1, "call cb error: " + e);
                result = COMMUNICATION_WITH_BINDER_ERROR;
            }
        } else {
            mLog.w(SAFE_ON_FINISH1, "IConnectionManagementServiceCallback is null");
            result = FAILURE_STATUS;
        }
        return result;
    }

    public static void safeOnFinish(@Nullable IOffModeCallback cb, @NonNull OffModeResult result) {
        int status;
        if (cb != null) {
            try {
                cb.onFinish(result);
                status = SUCCESS_STATUS;
            } catch (RemoteException e) {
                status = COMMUNICATION_WITH_BINDER_ERROR;
            }
        } else {
            status = FAILURE_STATUS;
        }
        mLog.i(
                SAFE_ON_FINISH3,
                "cb:" + (cb == null ? "null" : cb.hashCode()) + ", st:" + status + ", " + result);
    }

    public static int safeOnFinish(
            @Nullable IUsbModeCallback callback, @Nullable UsbModeResponse response) {
        int result;
        mLog.i(SAFE_ON_FINISH2, "cb=" + callback + ", r=" + response);
        if (callback != null) {
            try {
                callback.onFinish(response);
                result = SUCCESS_STATUS;
            } catch (RemoteException e) {
                mLog.w(SAFE_ON_FINISH2, "call cb error: " + e);
                result = COMMUNICATION_WITH_BINDER_ERROR;
            }
        } else {
            mLog.w(SAFE_ON_FINISH2, "IUsbModeCallback is null");
            result = FAILURE_STATUS;
        }
        return result;
    }

    @NonNull
    public static String getCanonicalPath(@NonNull File f) {
        String result;
        try {
            result = f.getCanonicalPath();
        } catch (IOException e) {
            mLog.w(GET_CANONICAL_PATH, "IO error: " + e);
            result = "";
        }
        return result;
    }

    @NonNull
    public static Properties loadWirelessConfigProperties(
            @NonNull Resources defaultResources, int resourceAddress, @NonNull String path) {
        mLog.i(LOAD_WIRELESS_CONFIG_PROPERTIES, path);
        Objects.requireNonNull(path);
        Properties configProperties = new Properties();
        try (InputStream input = new FileInputStream(path)) {
            configProperties.load(input);
        } catch (IOException ex) {
            mLog.w(LOAD_WIRELESS_CONFIG_PROPERTIES, ex.getMessage());
            mLog.i(LOAD_WIRELESS_CONFIG_PROPERTIES, "Falling back to raw resources");
            configProperties =
                    loadDefaultWirelessConfigProperties(defaultResources, resourceAddress);
        }
        return configProperties;
    }

    @NonNull
    private static Properties loadDefaultWirelessConfigProperties(
            @NonNull Resources defaultResources, int resourceAddress) {
        mLog.i(LOAD_DEFAULT_WIRELESS_CONFIG_PROPERTIES, "res: " + defaultResources);
        Properties configProperties = new Properties();
        try (InputStream input = defaultResources.openRawResource(resourceAddress)) {
            configProperties.load(input);
        } catch (IOException ex) {
            mLog.w(LOAD_DEFAULT_WIRELESS_CONFIG_PROPERTIES, ex.getMessage());
        }
        return configProperties;
    }

    public static void updateSystemProperty(
            @NonNull ICmsContext ctx, @NonNull String key, @NonNull String value) {
        Objects.requireNonNull(ctx);
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);

        switch (value) {
            case WirelessModeConfig.ALLOWED_VALUE:
                ctx.setSystemProperty(key, Boolean.toString(true));
                break;
            case WirelessModeConfig.DENIED_VALUE:
                ctx.setSystemProperty(key, Boolean.toString(false));
                break;
            case WirelessModeConfig.IGNORE_VALUE:
                mLog.i(UPDATE_SYSTEM_PROPERTY, "no property update required ");
                break;
            default:
                mLog.e(UPDATE_SYSTEM_PROPERTY, "Invalid property value: " + value);
                break;
        }
    }

    @Nullable
    public static String readfile(@NonNull String path) {
        String ret = null;
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            if (br.ready()) {
                ret = br.readLine();
            } else {
                mLog.i(READFILE, "Can not read " + path);
            }
        } catch (Exception e) {
            // error
        }

        return ret;
    }

    @NonNull
    public static String getObjectAsString(@Nullable Object o) {
        return o != null ? "0x" + Integer.toHexString(o.hashCode()) : "null";
    }

    private CmsUtils() {}

    public static String toHashStr(@Nullable Object o) {
        return o == null ? "null" : o.toString();
    }
}
