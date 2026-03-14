/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.cms;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.net.wifi.WifiManager;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;
import java.util.Arrays;
import java.util.List;

/** ConnectionManagementService constants. */
public final class Constants {

    public static final int TRUE_VALUE = 1;

    public static final int FALSE_VALUE = 0;
    /** Value indicates successful registration status for each service */
    public static final int REGISTER_SERVICE_SUCCESSFULLY = 17;

    /** Value indicates failed registration status for each service */
    public static final int REGISTER_SERVICE_FAILED = 26;
    /** Value indicates status of connected BT, USB, or Wi-Fi device */
    public static final int DEVICE_CONNECTED = 1;

    /** Value indicates status of disconnected BT, USB, or Wi-Fi device */
    public static final int DEVICE_DISCONNECTED = 0;

    /** Value indicates out of range (OOR) reason for disconnecting from a local hotspot */
    public static final int DISCONNECT_REASON_OOR = 4;

    /** Value indicates disassociation event reason for disconnecting from a local hotspot */
    public static final int DISCONNECT_REASON_DISASSOCIATION = 3;

    /** Value indicates status of connected USB device */
    public static final boolean USB_DEVICE_CONNECTED = true;

    /** Value indicates status of disconnected USB device */
    public static final boolean USB_DEVICE_DISCONNECTED = false;

    /**
     * CMS cannot done requestProjection if device capability in {@link
     * DeviceCapabilityState#DISPOSING} state.
     */
    public static final int REJECT_PROJECTION_DUE_TO_CAP_IN_DISPOSING_STATE = 14;

    /** CMS cannot done requestProjection for wireless case if Wi-Fi AP start is not permitted. */
    public static final int WIFI_AP_IS_NOT_PERMITTED = 13;

    /** CMS cannot done requestProjection for TBM */
    public static final int CANNOT_START_MTP_FOR_TBM = 12;

    /** CMS cannot begin requestProjection because of role switching for required device */
    public static final int REJECT_PROJECTION_DURING_ROLE_SWITCH = 11;

    /** CMS state machine reject invocation because onAppStop has been called. */
    public static final int ON_APP_STOP_HAS_BEEN_CALLED = 10;

    /**
     * Action cannot be performed because requested device is not present in CMS. Possible reason it
     * was removed or not created.
     */
    public static final int REQUESTED_DEVICE_IS_NULL = 9;

    /**
     * Action cannot be performed because transition table is not ready and list of action is
     * unavailable. Invocation should be done one more time later.
     */
    public static final int TRANSITION_TABLE_IS_NOT_READY = 8;

    /**
     * Value indicates requested action was rejected due to clearing action queue. It can be request
     * to CMS after onAppStop or re registering DeviceMirrorManager in CMS.
     */
    public static final int ACTION_REJECTED = 7;
    /** Value indicates error has been occurred during communication between manager and service. */
    public static final int COMMUNICATION_WITH_BINDER_ERROR = 6;

    /** Value indicates that wifi cannot be setup with requested band. */
    public static final int BAND_IS_NOT_ALLOWED = 5;

    /** Value indicates that requested action is filtered. */
    public static final int EVENT_IS_FILTERED = 4;

    /** Value indicates that CMS is not ready for using. */
    public static final int CMS_IS_NOT_READY_FOR_USING = 3;

    /** Value indicates status of failed operation due to unknown event */
    public static final int UNKNOWN_EVENT_STATUS = 2;

    /** Value indicates status of failed operation */
    public static final int FAILURE_STATUS = 1;

    /** Value indicates status of successful operation */
    public static final int SUCCESS_STATUS = 0;

    /** Value indicates that bluetooth adapter is not in connectable or discoverable mode */
    public static final int SCAN_MODE_NONE = 20;

    /** Value indicates that bluetooth adapter is in connectable mode */
    public static final int SCAN_MODE_CONNECTABLE = 21;

    /** Value indicates that bluetooth adapter is in connectable and discoverable */
    public static final int SCAN_MODE_CONNECTABLE_DISCOVERABLE = 22;

    /** Value to initialize wifiAp with 5GHz */
    public static final int WIFI_5HGZ_BAND = 0;

    /** Value to initialize wifiAp with 2GHz */
    public static final int WIFI_2HGZ_BAND = 1;

    /** Invalid device id value */
    public static final int INVALID_DEVICE_ID = -1;

    /**
     * Wi-Fi AP is currently being disabled. The state will change to {@link
     * #WIFI_AP_STATE_DISABLED} if it finishes successfully.
     */
    public static final int WIFI_AP_STATE_DISABLING = WifiManager.WIFI_AP_STATE_DISABLING;

    /** Wi-Fi AP is disabled. */
    public static final int WIFI_AP_STATE_DISABLED = WifiManager.WIFI_AP_STATE_DISABLED;

    /**
     * Wi-Fi AP is currently being enabled. The state will change to {@link #WIFI_AP_STATE_ENABLED}
     * if it finishes successfully.
     */
    public static final int WIFI_AP_STATE_ENABLING = WifiManager.WIFI_AP_STATE_ENABLING;

    /** Wi-Fi AP is enabled. */
    public static final int WIFI_AP_STATE_ENABLED = WifiManager.WIFI_AP_STATE_ENABLED;

    /**
     * Wi-Fi AP is in a failed state. This state will occur when an error occurs during enabling or
     * disabling
     */
    public static final int WIFI_AP_STATE_FAILED = WifiManager.WIFI_AP_STATE_FAILED;

    /** Headset Client - HFP HF Role */
    public static final int HEADSET_CLIENT = BluetoothProfile.HEADSET_CLIENT;

    /** PBAP Client */
    public static final int PBAP_CLIENT = BluetoothProfile.PBAP_CLIENT;

    /** MAP Messaging Client Equipment (MCE) */
    public static final int MAP_CLIENT = BluetoothProfile.MAP_CLIENT;

    /** Access unknown */
    public static final int ACCESS_UNKNOWN = BluetoothDevice.ACCESS_UNKNOWN;

    /** Access allowed */
    public static final int ACCESS_ALLOWED = BluetoothDevice.ACCESS_ALLOWED;

    /** Access rejected */
    public static final int ACCESS_REJECTED = BluetoothDevice.ACCESS_REJECTED;

    /** DisconnectProfile flag for all BT devices */
    public static final int BT_PROFILE_ALL = ~0; // 0xffffffff (bitmask)

    /** DisconnectProfile flag for A2DP BT devices */
    public static final int BT_PROFILE_A2DP = 1 << 0;

    /** DisconnectProfile flag for HFP BT devices */
    public static final int BT_PROFILE_HFP = 1 << 1;

    /** Wifi band 2.4 HGz maximum value */
    public static final int WIFI_BAND_2_4_GHZ_MAX_VALUE = 14;

    /** Supported device types. */
    public static final class DeviceType {

        /** Android phone type */
        public static final String DEVICETYPE_ANDROID_PHONE = "DEVICETYPE_ANDROID_PHONE";

        /** iOS phone type */
        public static final String DEVICETYPE_IPHONE = "DEVICETYPE_IPHONE";

        /** iPOD type */
        public static final String DEVICETYPE_IPOD = "DEVICETYPE_IPOD";

        /** Any AP device type */
        public static final String DEVICETYPE_ANY_ACCESSPOINT = "DEVICETYPE_ANY_ACCESSPOINT";

        /** TCU device type */
        public static final String DEVICETYPE_TCU = "DEVICETYPE_TCU";

        /** any ECU device type */
        public static final String DEVICETYPE_ANY_ECU = "DEVICETYPE_ANY_ECU";

        /** Wireless camera device type */
        public static final String DEVICETYPE_WIRELESSCAMERA = "DEVICETYPE_WIRELESSCAMERA";

        /** Unknown device type */
        public static final String DEVICETYPE_UNKNOWN = "DEVICETYPE_UNKNOWN";

        private DeviceType() {}
    }

    /** Supported device info keys. */
    public static final class DeviceInfoKey {

        /** Bt mac address */
        public static final String BT_ADDRESS = "BT_ADDR";

        /** Wifi mac address */
        public static final String WIFI_ADDRESS = "WIFI_ADDR";

        /** Filtering for hfp events. */
        public static final String DISABLE_HFP_DETECTION = "DISABLE_HFP_DETECTION";

        /** Filtering for a2dp events. */
        public static final String DISABLE_A2DP_DETECTION = "DISABLE_A2DP_DETECTION";

        /** Usb device unique identifier */
        public static final String USB_ID = "USB_ID";

        /** USB name */
        public static final String USB_PRODUCTNAME = "usb_productname";

        /** USB idProduct */
        public static final String USB_IDPRODUCT = "idProduct";

        /** USB idVendor */
        public static final String USB_IDVENDOR = "idVendor";

        /** USB devnum */
        public static final String USB_DEVNUM = "devnum";

        /** USB busnum */
        public static final String USB_BUSNUM = "busnum";

        /** USB portnum */
        public static final String USB_PORTNUM = "portnum";

        /** USB hubportnum */
        public static final String USB_HUBPORTNUM = "hubportnum";

        /** USB modalias */
        public static final String USB_MODALIAS = "modalias";

        /** Device id which was destination to merge current */
        public static final String MERGED_TO = "merged_to";

        /** Device id which was source to merge into current */
        public static final String MERGED_FROM = "merged_from";

        /** Projection starting */
        public static final String PROJECTION_START = "PROJECTION_START";

        /** Projection stopping */
        public static final String PROJECTION_STOP = "PROJECTION_STOP";

        /** Firewall rule applied */
        public static final String FIREWALL_RULE = "FW_RULE";

        /**
         * Group of the USB ports where device is attached
         *
         * @see MediaHubDescriptor.Usb
         */
        public static final String USB_GROUP = "USB_GROUP";

        /**
         * Location of the USB port where device is attached
         *
         * @see MediaHubDescriptor.Location
         */
        public static final String USB_LOC = "USB_LOC";

        /**
         * Group mode of USB port where device is attached
         *
         * @see MediaHubDescriptor.GroupMode
         */
        public static final String USB_GROUP_MODE = "USB_GROUP_MODE";

        /** Link status of onStatusChanged notification */
        public static final String ON_STATUS_CHANGED_LINK_STATUS = "OSC_LINK_STATUS";

        /** Error code of onStatusChanged notification */
        public static final String ON_STATUS_CHANGED_ERROR_CODE = "OSC_ERROR_CODE";

        /** Interface name for Carplay NCM device */
        public static final String USB_NCM_IFNAME = "USB_NCM_IFNAME";

        /** USB sysfs entry for the device */
        public static final String USB_SYSFS_ENT = "USB_SYSFS_ENT";

        /** USB real sysfs entry for the device (updated by NCM attach) */
        public static final String REAL_SYSFS_ENT = "REAL_SYSFS_ENT";

        /** USB port num of real device (updated by NCM attach) */
        public static final String REAL_USB_HUBPORT_NUM = "REAL_USB_HUBPORT_NUM";

        /** HW USB port num of connected device */
        public static final String HW_USB_PORT_NUM = "HW_USB_PORT_NUM";

        public static final String USB_CLASS = "USB_CLASS";

        /** Get device information keys which can be saved in storage */
        @NonNull
        public static List<String> getRuntimeKeys() {
            return Arrays.asList(
                    DISABLE_A2DP_DETECTION,
                    DISABLE_A2DP_DETECTION,
                    PROJECTION_START,
                    PROJECTION_STOP,
                    FIREWALL_RULE);
        }

        private DeviceInfoKey() {}
    }

    /**
     * Supported connection methods
     *
     * @see {@link DeviceInformation#setConnected(String)}
     * @see {@link DeviceInformation#unsetConnected(String)}
     */
    public static final class ConnectionMethodKey {

        /** Bluetooth connection */
        public static final String CONN_BT = "CONN_BT";

        /** Bluetooth A2DP connection */
        public static final String CONN_A2DP = "CONN_A2DP";

        /** Bluetooth HFP connection */
        public static final String CONN_HFP = "CONN_HFP";

        /** WIFI connection */
        public static final String CONN_WIFI = "CONN_WIFI";

        /** USB connection */
        public static final String CONN_USB = "CONN_USB";

        /** ETHERNET connection */
        public static final String CONN_ETHERNET = "CONN_ETHER";

        private ConnectionMethodKey() {}
    }

    /** The reasons for changed device status */
    public static final class ChangedStatusReason {

        /** Notification for changed capability */
        public static final int NOTIFY_CHANGED_CAPABILITY = 1;

        /** Notification for changed active capability */
        public static final int NOTIFY_CHANGED_ACTIVE_CAPABILITY = 1 << 1;

        /** Notification for changing connection status */
        public static final int NOTIFY_CONNECTION_STATUS_CHANGED = 1 << 2;

        /** Notification for changed active capability */
        public static final int NOTIFY_CHANGED_NAME = 1 << 3;

        /** Notification for new created device */
        public static final int DEVICE_CREATED = 1 << 4;

        /** Notification for merged device into another one */
        public static final int DEVICE_MERGED = 1 << 5;

        /** Notification for removed device */
        public static final int DEVICE_REMOVED = 1 << 6;

        private ChangedStatusReason() {}
    }

    /** Supported system events */
    public static final class Events {

        /** Constant describes invalid force mode */
        public static final int EV_INVALID_FORCE = -1;

        /** Starting CarPlay in force mode (user action) */
        public static final int EV_START_CARPLAY_FORCE = 2;

        /** Starting CarLife in force mode (user action) */
        public static final int EV_START_CARLIFE_FORCE = 3;

        /** Starting Android auto in force mode (user action) */
        public static final int EV_START_ANDROID_AUTO_FORCE = 4;

        /** Starting CarPlay over wifi in force mode (user action) */
        public static final int EV_START_WIFI_CARPLAY_FORCE = 5;

        /** Starting CarLife over wifi in force mode (user action) */
        public static final int EV_START_WIFI_CARLIFE_FORCE = 6;

        /** Starting Android auto over wifi in force mode (user action) */
        public static final int EV_START_WIFI_ANDROID_AUTO_FORCE = 7;

        /** Starting iPod projection in force mode */
        public static final int EV_START_IPOD_FORCE = 8;

        /** Stopping CarPlay in force mode */
        public static final int EV_STOP_CARPLAY_FORCE = 10;

        /** Stopping CarLige over in force mode */
        public static final int EV_STOP_CARLIFE_FORCE = 11;

        /** Stopping Android auto in force mode */
        public static final int EV_STOP_ANDROID_AUTO_FORCE = 12;

        /** Stopping CarPlay over wifi in force mode */
        public static final int EV_STOP_WIFI_CARPLAY_FORCE = 13;

        /** Stopping CarLife over wifi in force mode */
        public static final int EV_STOP_WIFI_CARLIFE_FORCE = 14;

        /** Stopping Android auto over wifi in force mode */
        public static final int EV_STOP_WIFI_ANDROID_AUTO_FORCE = 15;
        /** Stopping iPod projection in force mode */
        public static final int EV_STOP_IPOD_FORCE = 16;

        /** Starting CarPlay (connect or last mode projection) */
        public static final int EV_START_CARPLAY_AUTO = 17;

        /** Starting CarLife (connect or last mode projection) */
        public static final int EV_START_CARLIFE_AUTO = 18;

        /** Starting Android auto (connect or last mode projection) */
        public static final int EV_START_ANDROID_AUTO_AUTO = 19;

        /** Starting CarPlay over wifi (connect or last mode projection) */
        public static final int EV_START_WIFI_CARPLAY_AUTO = 20;

        /** Starting CarLife over wifi (connect or last mode projection) */
        public static final int EV_START_WIFI_CARLIFE_AUTO = 21;

        /** Starting Android auto over wifi (connect or last mode projection) */
        public static final int EV_START_WIFI_ANDROID_AUTO_AUTO = 22;

        /** Stop current projection */
        public static final int EV_TERM_PROJECTION = 23;

        /** Start MTP mode */
        public static final int EV_START_MTP_FORCE = 24;

        /** Stop MTP mode */
        public static final int EV_STOP_MTP_FORCE = 25;

        /** Start Wireless Android Auto by Device request */
        public static final int EV_START_WIFI_ANDROID_AUTO_MD = 26;

        private Events() {}
    }

    /**
     * Used as incoming arguments in IConnectionManagementServiceCallback
     *
     * @see {@link
     *     ConnectionManagementServiceManager#turnOffWireless(IConnectionManagementServiceCallback)}
     * @see {@link
     *     ConnectionManagementServiceManager#turnOnWireless(IConnectionManagementServiceCallback)}
     */
    public static final class WirelessSwitcherEvent {

        /** WiFi adapter disabled event */
        public static final int WIFI_ADAPTER_DISABLED = 0;

        /** WiFi AP disabled event */
        public static final int WIFI_AP_DISABLED = 1;

        /** Bluetooth adapter disabled event */
        public static final int BT_ADAPTER_DISABLED = 2;

        /** Wifi adapter enabled event */
        public static final int WIFI_ADAPTER_ENABLED = 3;

        /** Wifi AP enabled event */
        public static final int WIFI_AP_ENABLED = 4;

        /** Bluetooth adapter enabled event */
        public static final int BT_ADAPTER_ENABLED = 5;

        /** Action couldn't be completed for WiFi */
        public static final int WIFI_ACTION_ERROR = 6;

        /** Action couldn't be completed for WiFi AP */
        public static final int WIFI_AP_ACTION_ERROR = 7;

        /** Action couldn't be completed for bluetooth */
        public static final int BT_ACTION_ERROR = 8;

        /** Bluetooth action was skipped */
        public static final int BT_ACTION_SKIPPED = 9;

        /** WiFi action was skipped */
        public static final int WIFI_ACTION_SKIPPED = 10;

        /** WiFi AP action was skipped */
        public static final int WIFI_AP_ACTION_SKIPPED = 11;

        /** Action could not be done due to off mode */
        public static final int REJECT_DUE_TO_OFF_MODE = 12;

        /** Action is delayed due to off mode */
        public static final int STATUS_ONHOLD_DUE_TO_OFF_MODE = 13;

        /** Action is rejected due to wired projection is active */
        public static final int REJECT_AP_ON_DURING_WIRED_PROJECTION = 14;

        /** Action is rejected due to no device with wireless capability */
        public static final int REJECT_AP_ON_DUE_TO_NO_WIRELESS_CAPABILITY = 15;

        private WirelessSwitcherEvent() {}
    }

    /** Enumeration of the device's Wi-Fi connection possible states */
    public static final class WifiDeviceConnectionState {

        public static final int DISCONNECTED = 0;

        public static final int CONNECTED = 1;

        private WifiDeviceConnectionState() {}
    }

    private Constants() {}

    /** Enumeration of interacting services */
    public static final class InteractionServiceIdentificator {
        /** Device id of Device Mirror Manager */
        public static final int DEVICE_MIRROR_MANAGER = 1;
        /** Device id of Device Manager */
        public static final int DEVICE_MANAGER = 2;

        private InteractionServiceIdentificator() {}
    }

    /** LogCat tags */
    public static final class LogCatTags {
        public static final String TAG_GLOBAL = "CMServ";
        public static final String TAG_CMSPUBLIC = "CMSClient";
    }

    /** Country Code Table special values */
    public static final class CountryCodeTableSpecialValues {
        /** WiFi AP not supported */
        public static final int MODE_NOT_SUPPORTED = -1;
        /** WiFi AP */
        public static final int MODE_2GHZ = -2;

        private CountryCodeTableSpecialValues() {}
    }

    /** Return values for getSupportedWirelessModesList */
    public static final class WifiModes {
        public static final int WIFI_MODE_NONE = 0;
        public static final int WIFI_ANDROID_AUTO_5GHZ = 1;
        public static final int WIFI_ANDROID_AUTO_2_4_GHZ = 2;
        public static final int WIFI_CARPLAY_5GHZ = 4;
        public static final int WIFI_CARPLAY_2_4GHZ = 8;
        public static final int WIFI_CARLIFE_5GHZ = 16;
        public static final int WIFI_CARLIFE_2_4GHZ = 32;

        private WifiModes() {}
    }

    /**
     * Status of IConnectionManagementService#removeDevice operation. All values lower that 0
     * identify errors.
     */
    public static final class RemoveDeviceStatus {

        /** Device removed from ConnectionManager's list */
        public static final int REMOVED = 0;

        /**
         * Device cannot be removed right now and will be removed later. Reason to remove device
         * with delay is role switch, device should be removed only after role switch flag is
         * cleared CACAQ-6899
         */
        public static final int REMOVE_LATER = 1;

        /** Device cannot be removed because it does not exist */
        public static final int ERROR = -1;

        private RemoveDeviceStatus() {}
    }

    /** Status of USB Port Usage. */
    public static final class USBPortUsageEnum {

        /** Valid USB device connected */
        public static final int DATA_TRANSFER = 1;

        /** Invalid USB device connected */
        public static final int CHARGE_ONLY = 2;

        /** No device connected */
        public static final int UNUSED = 3;

        private USBPortUsageEnum() {}
    }

    public static final int ROLE_SWITCH_WATCHDOG_DELAY_MS = 30000;

    /**
     * Constant for the internal network management service, not really a Context service.
     *
     * @hide
     */
    public static final String NETWORK_INTERFACE_WLAN = "wlan0";

    public static final String COUNTRY_CODE_TABLE_ROOT_PATH_KEY = "COUNTRY_CODE_TABLE_PATH";
    public static final String DEFAULT_COUNTRY_CODE_TABLE_ROOT_PATH =
            "/data/data/com.mitsubishielectric.ahu.efw.cms/files/";
    public static final String SUBSTITUTE_COUNTRY_CODE_TABLE_NAME = "country-code-table";
    public static final String WIRELESS_MODE_CONFIG_PATH =
            "/data/vendor/cms/wirelessmodeconfig.properties";

    /** Constant for clearing port. Incorrect port number. */
    public static final int INCORRECT_PORT_NUM = -1;

    /** A permission that grants access to APIs of IConnectionManagementService */
    public static final String ACCESS_MELCO_CMS_WIFI =
            "com.mitsubishielectric.ahu.efw.cms.permission.ACCESS_MELCO_CMS_WIFI";
}
