/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice;

import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** ExtNetworkService constants. */
public final class Constants {

    public static final IReader NULL_READER = new IReader.NullReader();

    private Constants() {}

    /** Default value for not correct integer values, e.g class members of parser result */
    public static final int INT_ERROR_VALUE = -1;

    /** Plant uml prefixes. */
    public static final class PumlTags {

        /** Log tag for internal components of the ExtNetworkService */
        public static final String TAG_SERVICE = "ENServ";

        /**
         * Log tag for external components (library part) of the ExtNetworkService i.e plugins,
         * managers, remote listeners
         */
        public static final String TAG_CLIENT = "ENSClient";

        private PumlTags() {}
    }

    /**
     * AppStart, AppResume, AppRestart, AppStop intents for plugins
     *
     * @see {@link ExtNetworkService#sendVpmIntent(String)}
     */
    public static final class PluginIntents {
        public static final String INTENT_START = Const.ENS_START_ACTION_INTENT;
        public static final String INTENT_RESTART = Const.ENS_RESTART_ACTION_INTENT;
        public static final String INTENT_RESUME = Const.ENS_RESUME_ACTION_INTENT;
        public static final String INTENT_STOP = Const.ENS_STOP_ACTION_INTENT;

        private PluginIntents() {}
    }

    /** Represents userdebug build type property in Android. */
    public static final String BUILD_TYPE_USERDEBUG = "userdebug";

    /**
     * Name of the property that holds path to NativeIFPlugin XML configuration file, which is used
     * in userdebug mode.
     */
    public static final String PROP_NATIVE_IF_PLUGIN_DEBUG_CONFIG_PATH =
            "nativeif.config.userdebug.path";

    /** Path to NativeIFPlugin XML configuration file, which is used in userdebug mode. */
    public static final String NATIVE_IF_PLUGIN_DEBUG_CONFIG_PATH =
            "/data/vendor/extnetsrv/nativeifconfig.xml";

    /**
     * Name of the property that holds path to VlanPlugin XML configuration file, which is used in
     * userdebug mode.
     */
    public static final String PROP_VLAN_PLUGIN_DEBUG_CONFIG_PATH = "vlan.config.userdebug.path";

    /** Path to VlanPlugin XML configuration file, which is used in userdebug mode. */
    public static final String VLAN_PLUGIN_DEBUG_CONFIG_PATH =
            "/data/vendor/extnetsrv/vlanconfig.xml";

    /** Name of the property that holds poll delay for checking mac set operation result. */
    public static final String PROP_SET_POLL_DELAY = "set.poll.timeout";

    /** Name of the property that holds chain lock timeout for native if plugin. */
    public static final String PROP_NATIVE_IF_CHAIN_LOCK_TIMEOUT = "native.if.chain.lock.timeout";

    /** Name of the property that holds set extra data lock timeout for native if plugin. */
    public static final String PROP_NATIVE_IF_EXTRA_DATA_LOCK_TIMEOUT =
            "native.if.extra.data.lock.timeout";

    /** Poll delay for checking mac set operation result. */
    public static final int SET_POLL_DELAY = 50;

    /** Chain lock timeout for NativeIF plugin */
    public static final int NATIVE_IF_CHAIN_LOCK_TIMEOUT = 2000;

    /** ExtraData lock timeout for NativeIF plugin */
    public static final int NATIVE_IF_EXTRA_DATA_LOCK_TIMEOUT = 500;

    /**
     * Constant for creation nativeIF plugin
     *
     * @see com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginsFactory
     */
    public static final int NATIVE_IF_PLUGIN = 0x1;

    /**
     * Constant for creation vlan plugin
     *
     * @see com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginsFactory
     */
    public static final int VLAN_PLUGIN = 0x2;

    /**
     * Constants by which you can get data from the xml config file used for xml config parsing and
     * Entity ExtraData indexing
     */
    public static final class ExtraData {

        /** Vlan id stored in xml config */
        public static final String VLANPLG_VID = "vlanId";

        /** Ip prefixes stored in xml config. */
        public static final String IP_PREFIX = "ipPrefix";

        /** Ip address stored in xml config */
        public static final String IP_ADDR = "ipAddr";

        /** Entity name stored in xml config */
        public static final String ENTITY_NAME = "entityName";

        /** Bus type stored in xml config */
        public static final String BUS_TYPE = "BusType";

        /** Bus subtype stored in xml config */
        public static final String BUS_SUBTYPE = "SubType";

        /** Vendor id stored in xml config */
        public static final String VENDOR_ID = "VendorId";

        /** Product id stored in xml config */
        public static final String PRODUCT_ID = "ProductId";

        /** Serial number stored in xml config */
        public static final String SERIAL_NUMBER = "SerialNumber";

        /** Device modalias stored in xml config */
        public static final String MODALIAS = "Modalias";

        /** Bus number stored in xml config */
        public static final String BUS_NUMBER = "busNumber";

        /** Port number stored in xml config */
        public static final String PORT_NUMBER = "portNumber";

        /** Physical interface name/pattern stored in xml config */
        public static final String IFNAME = "IfName";

        /** Network mode stored in xml config */
        public static final String MODE = "mode";

        /** Network gateway stored in xml config */
        public static final String GATEWAY = "gateway";

        /**
         * Entity extra data key for network name Used as a key to ArrayMap collection accessing
         *
         * @see com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity#setExtraData(String
         *     key, String value)
         */
        public static final String NETWORK_NAME = "networkName";
        /**
         * Entity extra data key for network type Used as a key to ArrayMap collection accessing
         *
         * @see com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity#setExtraData(String
         *     key, String value)
         */
        public static final String NETWORK_TYPE = "networkType";

        /**
         * Entity extra data key for network sub type Used as a key to ArrayMap collection accessing
         *
         * @see com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity#setExtraData(String
         *     key, String value)
         */
        public static final String NETWORK_SUBTYPE = "networkSubType";

        /**
         * Entity extra data key for network capability Used as a key to ArrayMap collection
         * accessing
         *
         * @see com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity#setExtraData(String
         *     key, String value)
         */
        public static final String NETWORK_CAPABILITY = "networkCapability";

        /**
         * Entity extra data key for network capability Used as a key to ArrayMap collection
         * accessing
         *
         * @see com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity#setExtraData(String
         *     key, String value)
         */
        public static final String NETWORK_TRANSPORT = "networkTransport";

        /**
         * Entity extra data key for network ID Used as a key to ArrayMap collection accessing
         *
         * @see com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity#setExtraData(String
         *     key, String value)
         */
        public static final String NETWORK_ID = "netId";

        /**
         * Entity extra data key for network score Used as a key to ArrayMap collection accessing
         *
         * @see com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity#setExtraData(String
         *     key, String value)
         */
        public static final String NETWORK_SCORE = "networkScore";

        /**
         * Entity extra data key for VLAN underlying interface link (link Entity from xml) Used as a
         * key to ArrayMap collection accessing
         *
         * @see com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity#setExtraData(String
         *     key, String value)
         */
        public static final String VLAN_ROOT_LINK = "vlanRootLink";

        /**
         * Entity extra data key for VLAN underlying interface network (network name from xml) Used
         * as a key to ArrayMap collection accessing
         *
         * @see com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity#setExtraData(String
         *     key, String value)
         */
        public static final String VLAN_ROOT_NET = "vlanRootNetwork";

        /**
         * Entity extra data key for VLAN interface name
         *
         * @see com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity#setExtraData(String
         *     key, String value)
         */
        public static final String VLAN_IFNAME = "vlanIfName";

        /**
         * Entity extra data key for DNS server list
         *
         * @see com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity#setExtraData(String
         *     key, String value)
         */
        public static final String DNS_SERVERS = "dnsServerList";

        /** Indicates entity registration strategy. */
        public static final String WHEN_ADD = "whenAdd";

        /** Names of lower entities from XML configuration. */
        public static final String LOWERS = "lowers";

        /** Represents Sysfs entry of USB network device. */
        public static final String SYSFS_REAL_DEVICE = "sysFsRealDevice";

        /** Pppd options file path stored in xml config */
        public static final String PPPD_OPTIONS_FILE = "OptionsFile";

        /** Pppd chat script file path stored in xml config */
        public static final String PPPD_CHAT_SCRIPT = "ChatScript";

        /** Pppd chap secrets file path stored in xml config */
        public static final String PPPD_CHAP_SECRETS = "ChapSecrets";

        /** Pppd startup arguments stored in xml config */
        public static final String PPPD_ARGS = "Args";

        /** Pppd custom AT command stored in xml config */
        public static final String PPPD_CUSTOM_AT_COMMAND = "CustomAtCommand";

        /** Pppd startup arguments stored in xml config */
        public static final String PPPD_TTY_DEVICE_PATH = "TtyDevicePath";

        /** Pppd startup arguments stored in xml config */
        public static final String PPPD_TTY_CONTROL_DEVICE_PATH = "TtyControlDevicePath";

        /** Pppd process ID */
        public static final String PPPD_PID = "PppPid";

        /** Ppp device vendor id stored in xml config */
        public static final String PPP_VENDOR_ID = "PppVendorId";
        /** Ppp Product id stored in xml config */
        public static final String PPP_PRODUCT_ID = "PppProductId";

        /** Username for ppp authentication */
        public static final String CHAP_USERNAME = "ChapUsername";

        /** Password for ppp authentication */
        public static final String CHAP_PASSWORD = "ChapPassword";

        /** Server name for ppp authentication */
        public static final String CHAP_SERVER = "ChapServer";

        /** IP address for ppp authentication */
        public static final String CHAP_IP_ADDRESS = "ChapIpAddress";

        /** Default restriction policy value for Path Entity. */
        public static final String DEFAULT_POLICY = "defaultPolicy";

        /** Usb bus number stored in NativeIfPlugin */
        public static final String NIFPLG_USB_BUS_NUMBER = "NIFPlg_BusNumber";

        /** Usb port number stored in NativeIfPlugin */
        public static final String NIFPLG_USB_PORT_NUMBER = "NIFPlg_PortNumber";

        /** Usb serial number stored in NativeIfPlugin */
        public static final String NIFPLG_USB_SERIAL_NUMBER = "NIFPlg_SerialNumber";

        /** Usb product id stored in NativeIfPlugin */
        public static final String NIFPLG_USB_PRODUCT_ID = "NIFPlg_ProductId";

        /** Usb vendor id stored in NativeIfPlugin */
        public static final String NIFPLG_USB_VENDOR_ID = "NIFPlg_VendorId";

        /** Usb modalias stored in NativeIfPlugin */
        public static final String NIFPLG_MODALIAS = "NIFPlg_Modalias";

        /** Device modalias stored in NativeIfPlugin */
        public static final String NIFPLG_IFNAME = "NIFPlg_IfName";

        /** Interface mac address */
        public static final String MAC_ADDRESS = "MacAddress";

        /** Interface MTU */
        public static final String MTU = "MTU";

        private ExtraData() {}
    }

    /**
     * Index entries for Entity ExtraData boolean flags
     *
     * @see com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity#setFlag(String, boolean)
     */
    public static final class ExtraDataFlags {
        /**
         * Set if network is in roaming
         *
         * @see com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity#setFlag(String flag,
         *     boolean addNotRemove)
         */
        public static final String NETWORK_ROAMING = "networkRoaming";

        public static final String ENTITY_READY = "entityReady";

        public static final String USE_CUSTOM_AT_COMMAND = "useCustomAtCommand";

        public static final String MODEM_CTL_DTR = "!mctl.dtr";
        public static final String MODEM_CTL_RTS = "!mctl.rts";
        public static final String MODEM_CTL_CAR = "!mctl.car";
        public static final String MODEM_CTL_DSR = "!mctl.dsr";

        public static final String SYNC_MODEM_FLAGS = "!mctl.sync";
        public static final String MODEM_DTR = "m.dtr";
        public static final String MODEM_RTS = "m.rts";
        public static final String MODEM_CAR = "m.car";
        public static final String MODEM_DSR = "m.dsr";

        public static final String USE_CHAP_AUTH = "useChapAuth";

        private ExtraDataFlags() {}
    }

    /** Network type definitions, duplicates AOSP's ConnectivityManager constants */
    public static final class NetworkType {

        public static final int TYPE_MOBILE = 0;
        public static final int TYPE_WIFI = 1;
        public static final int TYPE_MOBILE_MMS = 2;
        public static final int TYPE_MOBILE_SUPL = 3;
        public static final int TYPE_MOBILE_DUN = 4;
        public static final int TYPE_MOBILE_HIPRI = 5;
        public static final int TYPE_WIMAX = 6;
        public static final int TYPE_BLUETOOTH = 7;
        public static final int TYPE_DUMMY = 8;
        public static final int TYPE_ETHERNET = 9;
        public static final int TYPE_MOBILE_FOTA = 10;
        public static final int TYPE_MOBILE_IMS = 11;
        public static final int TYPE_MOBILE_CBS = 12;
        public static final int TYPE_WIFI_P2P = 13;
        public static final int TYPE_MOBILE_IA = 14;
        public static final int TYPE_MOBILE_EMERGENCY = 15;
        public static final int TYPE_PROXY = 16;
        public static final int TYPE_VPN = 17;
        public static final int TYPE_TCU = 18;
        public static final int TYPE_LUF = 20;

        private static final int MIN_NETWORK_TYPE = TYPE_MOBILE;
        private static final int MAX_NETWORK_TYPE = TYPE_LUF;

        private NetworkType() {}

        public static int fromString(String netTypeString) {
            int networkType = TYPE_ETHERNET;
            if (!TextUtils.isEmpty(netTypeString)) {
                for (int type = MIN_NETWORK_TYPE; type <= MAX_NETWORK_TYPE; type++) {
                    String connectivityType = ConnectivityManager.getNetworkTypeName(type);
                    if (netTypeString.equals(connectivityType)) {
                        networkType = type;
                        break;
                    }
                }
            }
            return networkType;
        }
    }

    /**
     * Flags for network subtype mask definition. Defined in xml configuration, used in
     * NetworkAgentProvider
     */
    public enum NetworkSubtypeFlags {

        /** Don't restrict network access Bit 0 of subtype mask */
        UNRESTRICTED(0x00, 0),

        /** Restrict network access Bit 0 of subtype mask */
        RESTRICTED(0x01, 0),

        /** Used device: TCU bits 1-7 of subtype mask */
        DEVICE_TCU(0x00, 1),

        /** Used device: Phone bits 1-7 of subtype mask */
        DEVICE_PHONE(0x01, 1),

        /** The purpose of the I/F: Internet bits 8-11 of subtype mask */
        PURPOSE_INTERNET(0x00, 8),

        /** The purpose of the I/F: Private bits 8-11 of subtype mask */
        PURPOSE_PRIVATE(0x01, 8),

        /** The purpose of the I/F: Direct bits 8-11 of subtype mask */
        PURPOSE_DIRECT(0x01, 9),

        /** Used physical I/F: Ethernet bits 12-15 of subtype mask */
        IF_PHY_ETHERNET(0x00, 12),

        /** Used physical I/F: USB_NCM bits 12-15 of subtype mask */
        IF_PHY_USB_NCM(0x01, 12),

        /** Used logical I/F: Ethernet bits 16-19 of subtype mask */
        IF_LOG_VLAN(0x00, 16),

        /** Used logical I/F: Ethernet bits 16-19 of subtype mask */
        IF_LOG_RAW(0x01, 16),

        /** Invalid condition value */
        INVALID_VALUE(-1, 0),

        /** Reserved range of bit mask, not used yet */
        RESERVED_MASK(0xFFF00000, 0);

        NetworkSubtypeFlags(int value, int offset) {
            mMask = value << offset;
            mValue = value;
            mOffset = offset;
        }

        public int getMask() {
            return mMask;
        }

        public int getValue() {
            return mValue;
        }

        public int getOffset() {
            return mOffset;
        }

        /**
         * Expects the sequence of enum values, converts them to int mask
         *
         * @param valueSequence the string that contains the series of enum values, e.g:
         *     UNRESTRICTED DEVICE_TCU IF_PHY_ETHERNET
         * @return int mask that corresponds to the input expression
         */
        public static int fromString(String valueSequence) {
            int result = 0;
            if (TextUtils.isEmpty(valueSequence)) {
                throw new IllegalArgumentException(
                        "Subtype conversion failed," + " input string is empty or null");
            } else {
                final String[] valueArr = valueSequence.toUpperCase(Locale.ENGLISH).split("\\s");
                for (String str : valueArr) {
                    result |= NetworkSubtypeFlags.valueOf(str).getMask();
                }
            }
            return result | NetworkSubtypeFlags.RESTRICTED.getMask();
        }

        private final int mMask;
        private final int mValue;
        private final int mOffset;
    }

    /**
     * Flags for network capabilities mask definition. Defined in xml configuration, used in
     * NetworkAgentProvider
     */
    public enum NetworkCapabilitiesFlags {
        NET_CAPABILITY_INTERNET(NetworkCapabilities.NET_CAPABILITY_INTERNET),

        NET_CAPABILITY_TCU(NetworkCapabilities.NET_CAPABILITY_TCU),

        NET_CAPABILITY_MELCOEXT(NetworkCapabilities.NET_CAPABILITY_MELCOEXT),

        NET_CAPABILITY_PRIVATE(NetworkCapabilities.NET_CAPABILITY_PRIVATE);

        NetworkCapabilitiesFlags(int bitPosition) {
            mBitPosition = bitPosition;
        }

        private final int mBitPosition;

        public int getBitPosition() {
            return mBitPosition;
        }
    }

    /**
     * Flags for network transport mask definition. Defined in xml configuration, used in
     * NetworkAgentProvider
     */
    public enum NetworkTransportFlags {
        TRANSPORT_ETHERNET(NetworkCapabilities.TRANSPORT_ETHERNET),

        TRANSPORT_PPP(NetworkCapabilities.TRANSPORT_PPP),

        TRANSPORT_NCM(NetworkCapabilities.TRANSPORT_NCM),

        TRANSPORT_VLAN(NetworkCapabilities.TRANSPORT_VLAN);

        NetworkTransportFlags(int bitPosition) {
            mBitPosition = bitPosition;
        }

        private final int mBitPosition;

        public int getBitPosition() {
            return mBitPosition;
        }
    }

    public static final class Ppp {
        public enum ModemFlag {
            TIOCM_DTR(ExtraDataFlags.MODEM_CTL_DTR, ExtraDataFlags.MODEM_DTR, 0x002),
            TIOCM_RTS(ExtraDataFlags.MODEM_CTL_RTS, ExtraDataFlags.MODEM_RTS, 0x004),
            TIOCM_CAR(ExtraDataFlags.MODEM_CTL_CAR, ExtraDataFlags.MODEM_CAR, 0x040),
            TIOCM_DSR(ExtraDataFlags.MODEM_CTL_DSR, ExtraDataFlags.MODEM_DSR, 0x100);

            private final String mCtrlFlag;
            private final String mSyncFlag;
            private final int mMask;

            ModemFlag(String ctrlFlag, String syncFlag, int mask) {
                mCtrlFlag = ctrlFlag;
                mSyncFlag = syncFlag;
                mMask = mask;
            }

            public String getCtrlFlag() {
                return mCtrlFlag;
            }

            public String getSyncFlag() {
                return mSyncFlag;
            }

            public int getMask() {
                return mMask;
            }

            public static ModemFlag fromControlFlagString(String ctrlFlag) {
                return Arrays.stream(ModemFlag.values())
                        .filter(f -> f.mCtrlFlag.equals(ctrlFlag))
                        .findFirst()
                        .orElse(null);
            }

            public static List<ModemFlag> fromSyncFlagString(String syncFlag) {
                List<ModemFlag> result;
                if (ExtraDataFlags.SYNC_MODEM_FLAGS.equals(syncFlag)) {
                    result = Arrays.asList(ModemFlag.values());
                } else {
                    result =
                            Arrays.stream(ModemFlag.values())
                                    .filter(f -> f.mSyncFlag.equals(syncFlag))
                                    .collect(Collectors.toList());
                }
                return result;
            }
        }

        public static final String DEFAULT_PATH_TO_CUSTOM_CHAT_FILE =
                "/data/vendor/ppp/chat_custom.txt";
        public static final String DEFAULT_PATH_TO_CUSTOM_CHAP_SECRETS_FILE =
                "/data/vendor/ppp/chap-secrets";
        public static final String DEFAULT_PATH_TO_RESOLV_CONF_FILE_FORMAT =
                "/data/vendor/ppp/%s-resolv.conf";
    }

    /** A permission that grants access to APIs of IExtNetworkService excluding registerPlugin */
    public static final String MELCO_ENS_ACCESS =
            "com.mitsubishielectric.ahu.efw.extnetservice.permission.MELCO_ENS_ACCESS";

    /**
     * A permission that grants access to IExtNetworkServiceBinder.registerPlugin and APIs of
     * IExtNetworkController
     */
    public static final String MELCO_ENS_CONTROL =
            "com.mitsubishielectric.ahu.efw.extnetservice.permission.MELCO_ENS_CONTROL";

    /** A permission that grants access to IExtnetworkControllerBinder addPPP() and removePPP() */
    public static final String MELCO_ENS_PPP_CONTROL =
            "com.mitsubishielectric.ahu.efw.extnetservice.permission.MELCO_ENS_PPP_CONTROL";

    /** A permission that grants access to IExtnetworkControllerBinder addVlan() and removeVlan */
    public static final String MELCO_ENS_VLAN_CONTROL =
            "com.mitsubishielectric.ahu.efw.extnetservice.permission.MELCO_ENS_VLAN_CONTROL";
}
