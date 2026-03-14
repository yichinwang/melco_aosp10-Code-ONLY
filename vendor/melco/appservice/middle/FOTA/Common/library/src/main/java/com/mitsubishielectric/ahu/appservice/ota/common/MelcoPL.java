/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common;

import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.SystemProperties;

import com.mitsubishielectric.ahu.appservice.ota.arbiter.ArbiterServiceManager;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.IInstallationRequestApprovalListener;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.ISystemUpdateListener;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.IUSBListener;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.UPDATE_TYPE;
import com.mitsubishielectric.ahu.appservice.ota.common.proxi.PROXINameResolverFactory;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageUnpacker;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.MCPUVersion;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.PackageVersion;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.PackageVersionFactory;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.PartNumberVersion;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.VCPUVersion;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.UAHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.util.DiagPnTableReader;
import com.mitsubishielectric.ahu.appservice.ota.common.util.DiagPnTableReader.Column;
import com.mitsubishielectric.ahu.appservice.ota.common.vin.VINResolver;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.ENetPath;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EVCPUBus;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeServiceManager;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCInt;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeServiceManager.AUTO_LOG_AFTER_UPDATE_SUCCESS_DEFAULT_VALUE;
import static com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeServiceManager.CONDITION_CHECK_DEFAULT_VALUE;
import static com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeServiceManager.NETWORK_PATH_DEFAULT_VALUE;
import static com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeServiceManager.PKG_FORMAT_VERSION_CHECK_DEFAULT_VALUE;
import static com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeServiceManager.USE_DEV_SERVER_DEFAULT_VALUE;
import static com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeServiceManager.VCPU_UPDATE_COMMUNICATION_METHOD_DEFAULT_VALUE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.CPU_COM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_CONFIG_READER_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_CONFIG_WRITER_SERVICE;

/**
 * Melco Java Porting Layer implementation
 */
public class MelcoPL {
    // Package update file name prefixes
    public static final String SW_PN_PREFIX_FCA = "FCA";
    public static final String SW_PN_PREFIX_STLA = "STLA";

    // Regular expression part resposible for parsing of package update file name prefix
    public static final String SW_PN_PREFIX_REGEX =
            "^(" +
                            SW_PN_PREFIX_FCA
                    + "|" + SW_PN_PREFIX_STLA +
                    // add new package prefix here, if needed
            ")_R1L";

    // Package update file name extension
    public static final String SW_PN_EXTENTION = "swpkg";

    private static final int VC_PROXI_BYTE_TBM_STATUS = 35;
    public static final String SW_PN_MCPU_A = "SW_PN_MCPU_A";
    public static final String SW_PN_MCPU_B = "SW_PN_MCPU_B";
    public static final String SW_PN_VCPU = "SW_PN_VCPU";
    public static final String SW_PN_FW = "SW_PN_FW";
    public static final String UPDATE_PKG_VERSION = "UPDATE_PKG_VERSION";

    // URLs for DM session
    public static final String DM_SESSION_ROW_DEV_SERVER = "https://testota.globalfota.fcagsdp.com/dm";
    public static final String DM_SESSION_ROW_RELEASE_SERVER = "https://prodota.globalfota.fcagsdp.com/dm";
    public static final String DM_SESSION_CHINA_DEV_SERVER = "https://testota.cnfota.fcachinagsdp.com/dm";
    public static final String DM_SESSION_CHINA_RELEASE_SERVER = "https://prodota.cnfota.fcachinagsdp.com/dm";

    // URLs for DP session
    public static final String DP_SESSION_ROW_PROD_SERVER = "https://prodcdn.globalfota.fcagsdp.com";
    public static final String DP_SESSION_CHINA_PROD_SERVER = "https://prodcdn.cnfota.fcachinagsdp.com";

    // Types of CAN architecture
    public static final String CAN_ARCH_ALT_LO = "AtlLo";
    public static final String CAN_ARCH_ALT_MI = "AtlMi";
    public static final String CAN_ARCH_ALT_HI = "AtlHi";
    public static final String CAN_ARCH_PNET = "PNet";
    public static final String CAN_ARCH_CUSW = "CUSW";
    private static HashMap<Integer, String> CAN_ARCHITECTURES_MAP = new HashMap<Integer, String>() {{
        put(0x00, CAN_ARCH_ALT_LO);
        put(0x01, CAN_ARCH_ALT_MI);
        put(0x02, CAN_ARCH_ALT_HI);
        put(0x03, CAN_ARCH_PNET);
        put(0x04, CAN_ARCH_CUSW);
    }};

    // Model line IDs from PROXI_VEHICLE_LINE_CONFIGURATION
    public static final int MODEL_521_ID     = 88;
    // Model line IDs from PNET_PROXI_VEHICLE_LINE
    public static final int MODEL_DT_ID      = 53; //0x35
    public static final int MODEL_HDDC_D2_ID = 31; //0x1f
    public static final int MODEL_HDDC_DJ_ID = 34; //0x22
    public static final int MODEL_DS_ID      = 29; //0x1d
    public static final int MODEL_RU_ID      = 45; //0x2d
    public static final int MODEL_WL_ID     = 101; //0x65
    public static final int MODEL_DT25_ID   = 124; //0x7c

    public static final String VEHICLE_MODEL_WL_NAME = "G.Cherokee";
    public static String DIAG_PNL_TBL_PATH = "/vendor/etc/ProjectConfig/DIAG_PN_TABLE.CSV";

    private static final String SW_UPDATE_STATUS = "SW_UPDATE_STATUS";

    // Model Code Key
    private static final String MODEL_CODE_KEY = "MODEL_CODE";

    // CSV Position
    @SuppressWarnings("unused")
    private static final int DIAG_PN_TBL_POS_MODEL_CODE        = 0;
    private static final int DIAG_PN_TBL_POS_CODEP_ECU_PN      = 1;
    private static final int DIAG_PN_TBL_POS_CODEP_SW_PN       = 2;
    private static final int DIAG_PN_TBL_POS_EBOM_ECU_PN       = 3;
    private static final int DIAG_PN_TBL_POS_EBOM_SW_PN        = 4;
    private static final int DIAG_PN_TBL_POS_CAN_ARCHI         = 5;
    private static final int DIAG_PN_TBL_POS_ME_SDARS_PRESENCE = 6;
    private static final int DIAG_PN_TBL_POS_VEHICLE_NAME      = 7;

    // MODEL_CODE should contain 6 ASCII symbols
    private static final int DIAG_PN_TBL_MODEL_CODE_LEN   = 6;

    // DEFAULT MODEL_CODE VALUE
    private static final byte[] DEFAULT_MODEL_CODE_VALUE = {0, 0, 0, 0, 0, 0};

    // Default value is based on average installation time 13 minutes
    public static final int DEFAULT_ESTIMATED_INSTALLATION_TIME = 10;

    // Default size of the UPDATE_PKG_VERSION vehicle config parameter is 8 bytes
    private static final int DEFAULT_UPDATE_PKG_VERSION_SIZE = 8;

    private static VehicleConfigManager mVehicleConfigManager;
    private static EngModeServiceManager mEngModeServiceManager;
    private static ArbiterServiceManager mArbiterServiceManager;
    private static String mVinCode = "A123456789ABCDEFGH";
    private static boolean isRegionChina = false;

    /**
     * Minimum free space required to complete OTA update
     */
    private static final long MIN_FREE_SPACE_REQUIRED = (1690L + 1690L) * 1024L * 1024L;    // 3.3G

    /**
     * Limits for update package file size.
     */
    private static final long SWDL_PACKAGE_MAX_SIZE_BYTES = 1690L * 1024L * 1024L;   // 1.65 G
    private static final long FOTA_PACKAGE_MAX_SIZE_BYTES = 1690L * 1024L * 1024L;   // 1.65 G

    private static final String PROXI_STOP_AND_START = "PROXI_STOP_AND_START";

    private static boolean initVCManagerInternal() {
        boolean result = false;

        IBinder vehicleConfigReaderBinder = ExtSrvManager.getInstance().getService(VEHICLE_CONFIG_READER_SERVICE);
        IBinder vehicleConfigWriterBinder = ExtSrvManager.getInstance().getService(VEHICLE_CONFIG_WRITER_SERVICE);

        if (vehicleConfigReaderBinder != null && vehicleConfigWriterBinder != null) {
            VehicleConfigManager.setReaderBinder(vehicleConfigReaderBinder);
            VehicleConfigManager.setWriterBinder(vehicleConfigWriterBinder);
            mVehicleConfigManager = VehicleConfigManager.getInstance();
            result = true;
        } else {
            CommonLog.w(LibOtaCommonLog.LogID.MPL_ESM_GET_SERVICE_FAIL);
        }

        return result;
    }

    private static boolean initCpuCom() {
        IBinder cpucomBinder = ExtSrvManager.getInstance().getService(CPU_COM_SERVICE);

        if (cpucomBinder != null) {
            CpuComManager.setBinder(cpucomBinder);
            return true;
        } else {
            CommonLog.w(LibOtaCommonLog.LogID.MPL_ESM_GET_SERVICE_FAIL);
            return false;
        }
    }

    /**
     * Wrapper function around String.format then no localization is applied.
     *
     * Returns a formatted string using the specified format string and
     * arguments.
     *
     * @param  format
     *         A <a href="../util/Formatter.html#syntax">format string</a>
     *
     * @param  args
     *         Arguments referenced by the format specifiers in the format
     *         string.  If there are more arguments than format specifiers, the
     *         extra arguments are ignored.  The number of arguments is
     *         variable and may be zero.  The maximum number of arguments is
     *         limited by the maximum dimension of a Java array as defined by
     *         <cite>The Java&trade; Virtual Machine Specification</cite>.
     *         The behaviour on a
     *         {@code null} argument depends on the <a
     *         href="../util/Formatter.html#syntax">conversion</a>.
     *
     * @throws  java.util.IllegalFormatException
     *          If a format string contains an illegal syntax, a format
     *          specifier that is incompatible with the given arguments,
     *          insufficient arguments given the format string, or other
     *          illegal conditions.  For specification of all possible
     *          formatting errors, see the <a
     *          href="../util/Formatter.html#detail">Details</a> section of the
     *          formatter class specification.
     *
     * @throws  NullPointerException
     *          If the <tt>format</tt> is <tt>null</tt>
     *
     * @return  A formatted string
     */
    public static String format(String format, Object... args) {
        return String.format((Locale)null, format, args);
    }

    public static void connectEngModeService(Context context) {
        mEngModeServiceManager = new EngModeServiceManager(context);
        mEngModeServiceManager.connect();
    }

    public static void disconnectEngModeService() {
        if (mEngModeServiceManager != null) {
            mEngModeServiceManager.disconnect();
        }
    }

    public static void initArbiterService(Context context) {
        if (mArbiterServiceManager == null) {
            mArbiterServiceManager = ArbiterServiceManager.getInstance(context);
        }
    }

    public static void disconnectArbiterService() {
        if (mArbiterServiceManager != null) {
            mArbiterServiceManager.disconnect();
            mArbiterServiceManager = null;
        }
    }

    /**
     * Connect to ArbiterService from 3rd party clients
     */
    public static void connectArbiterService(ServiceConnection serviceConnection) {
        mArbiterServiceManager.connect(serviceConnection);
    }

    /**
     * Connect to ExtSrvMngService
     */
    public static void connectToESM(Intent intent, Context context) {
        if (intent.getExtras() != null && intent.getExtras().getBinder(ESM_SERVICE) != null) {
            IBinder esmBinder = intent.getExtras().getBinder(ESM_SERVICE);
            ExtSrvManager.setBinder(esmBinder);
        }
    }

    /**
     * VechicleConfig manager initialization
     */
    public static void initVCManager(Intent intent, Context context) {
        connectToESM(intent, context);

        if (!initVCManagerInternal()) {
            CommonLog.w(LibOtaCommonLog.LogID.MPL_VC_CONNECT_FAIL);
        }
    }

    public static void init(Intent intent, Context context) {
        initVCManager(intent, context);

        if (!initCpuCom()) {
            CommonLog.w(LibOtaCommonLog.LogID.MPL_CPUC_CONNECT_FAIL);
        } else {
            // Request VIN for WifiUpdateService only
            if (UAHelper.getUAType() == UAHelper.UAType.WIFI) {
                // Read VIN first time in order to save it implicitly to file.
                // Sync operation, could timed out
                VINResolver.getVIN();
            }
        }
         initArbiterService(context);
         connectEngModeService(context);
    }

    public static String getCodeSigningRootCertPath() {
        String certificatePath;
        if (MelcoPL.getUseDevServer()) {
            certificatePath = MelcoSecurityPL.getFCACodeSigningRootCertPathFromAppResources();
        } else {
            certificatePath = MelcoSecurityPL.getFCACodeSigningRootCertPath();
        }
        CommonLog.d(LibOtaCommonLog.LogID.MPL_GET_ROOT_CERTIFICATE_PATH, certificatePath);
        return certificatePath;
    }

    /**
     * Get relative path to the keystore which contains ECU Identity RootCA certificate
     *
     * @return keystore relative file path
     */
    public static String getECUIdentityKeystorePath() {
        String keystorePath;
        if (MelcoPL.getUseDevServer()) {
            keystorePath = MelcoSecurityPL.getFCAECUIdentityKeystorePathFromAppResources();
        } else {
            keystorePath = MelcoSecurityPL.getFCAECUIdentityKeystorePath();
        }
        CommonLog.d(LibOtaCommonLog.LogID.MPL_GET_ROOT_CERTIFICATE_PATH, keystorePath);
        return keystorePath;
    }

    /**
     * Getter for vehicle model from VehicleConfig
     *
     * @return vehicle model
     */
    public static String getDevModel() {
        String value = getDevModelInternal();
        CommonLog.d(LibOtaCommonLog.LogID.MPL_GET_DEV_MODEL, value);
        return value;
    }

    /**
     * ECU node address getter
     * According to the RedBend manual there are a lot of synonyms are available.
     * All of them have same meaning
     * 1. ECU node address
     * 2. HW node Address
     * 3. HW ID
     * 4. comp_id
     * 5. HW Address
     * 5. comp_address
     *
     * @return ECU node address
     */
    public static String getECUNodeAddress() {
        String value = getECUNodeAddressInternal();
        CommonLog.d(LibOtaCommonLog.LogID.MPL_GET_ECU_NODE_ADDRESS, value);
        return value;
    }

    /**
     * Getter for CAN arch from VehicleConfig
     *
     * @return CAN architecture
     */
    public static String getCANArchitecture() {
        final String result = getCANArchitectureInternal();
        CommonLog.d(LibOtaCommonLog.LogID.MPL_GET_CAN_ARCHI, result);
        return result;
    }

    /**
     * Getter for Model Code from VehicleConfig
     *
     * @return Model Code, 6 symbols ASCII
     */
    public static String getModelCode() {
        String result = getModelCodeInternal();
        CommonLog.d(LibOtaCommonLog.LogID.MPL_GET_MODEL_CODE, result);
        return result;
    }

    /**
     * Checker is HU belongs to Gen5
     *
     * @return true/false
     */
    public static boolean isGen5() {
        String modelCode = getModelCode();
        boolean result = isGen5Internal(getModelCode(), DIAG_PNL_TBL_PATH);
        CommonLog.d(LibOtaCommonLog.LogID.MPL_GENERAL, "is Gen5 (" + modelCode + "): " + result);
        return result;
    }

    /**
     * Getter for CAN arch from DiagPNTable using MODEL_CODE from VehicleConfig as key
     * 1. Model code
     * 2. DiagPNTable file name (with path)
     *
     * @return CAN architecture
     */
    public static String getCANArchitecture(String modelCode, String PNTableFileName) {
        String result = getCANArchitectureInternal(modelCode, PNTableFileName);
        CommonLog.d(LibOtaCommonLog.LogID.MPL_GET_CAN_ARCHI_BY_MODEL, "(" + modelCode + "): " + result);
        return result;
    }

    /**
     * Getter for HW number from VehicleConfig
     *
     * @return HW number
     */
    public static String getHWNumber() {
        String result = getHWNumberInternal().trim();
        CommonLog.d(LibOtaCommonLog.LogID.MPL_GET_HW_NUMBER, result);
        return result;
    }

    /**
     * Getter for vehicle manufacturer from VehicleConfig
     *
     * @return vehicle manufacturer
     */
    public static String getManufacturer() {
        String value = getManufacturerInternal();
        CommonLog.d(LibOtaCommonLog.LogID.MPL_GET_MANUFACTURER, value);
        return value;
    }

    /**
     * Getter for ECU serial number
     *
     * @return ECU SN
     */
    public static String getECUSN() {
        String value = getECUSNInternal();
        CommonLog.d(LibOtaCommonLog.LogID.MPL_GET_ECUSN, value);
        return value;
    }

    /**
     Getter for vehicle firmware id from VehicleConfig
     *
     * @return current firmware id
     */
    @Deprecated
    public static String getFwId() {
        String value = getScomoID();
        CommonLog.d(LibOtaCommonLog.LogID.MPL_GET_FW_ID, value);
        return value;
    }

    /**
     Getter for vehicle firmware id from VehicleConfig
     *
     * @return current firmware id
     */
    public static String[] getFwIdData() {
        String[] value = new String[]{getScomoID(), "", ""};
        CommonLog.d(LibOtaCommonLog.LogID.MPL_GET_FW_ID, Arrays.toString(value));
        return value;
    }

    /**
     * Getter for current firmware version
     *
     * @return string with current firmware version
     */
    @Deprecated
    public static String getFwVersion() {
        final String value = readPackageVersion().getDisplayableString();
        CommonLog.d(LibOtaCommonLog.LogID.MPL_GET_FW_VERSION, value);
        return value;
    }

    /**
     * Getter for current firmware version
     *
     * @return string with current firmware version
     */
    public static String[] getFwVersionData() {
        final String[] value = new String[]{readPackageVersion().getDisplayableString(), "", ""};
        CommonLog.d(LibOtaCommonLog.LogID.MPL_GET_FW_VERSION, Arrays.toString(value));
        return value;
    }

    /**
     * Getter for current firmware version
     *
     * @return string with current firmware version for inventory
     */
    public static String getFwVersionForInventory() {
        final String value = readPackageVersion().getDisplayableStringForInventory();
        CommonLog.d(LibOtaCommonLog.LogID.MPL_GET_FW_VERSION, value);
        return value;
    }

    /**
     * Set current connection status.
     */
    public static void setFOTAServerConnectionStatus(boolean connected) {
        try {
            mEngModeServiceManager.setFOTAServerConnectionStatus(connected);
        } catch (RemoteException e) {
            CommonLog.w(LibOtaCommonLog.LogID.MPL_EXCEPTION_IS, e.toString());
        }
    }

    /**
     * Add/update existing download history. Download history stored in persistent store.
     */
    public static void updateDownloadHistory(String value) {
        try {
            mEngModeServiceManager.updateDownloadHistory(value);
        } catch (RemoteException e) {
            CommonLog.w(LibOtaCommonLog.LogID.MPL_EXCEPTION_IS, e.toString());
        }
    }

    /**
    /**
     * Get current value saved by setAutoLogAfterUpdateSuccess().
     * Default value is false.
     */
    public static boolean getAutoLogAfterUpdateSuccess() {
        boolean result = AUTO_LOG_AFTER_UPDATE_SUCCESS_DEFAULT_VALUE;

        try {
            result = mEngModeServiceManager.getAutoLogAfterUpdateSuccess();
        } catch (RemoteException e) {
            CommonLog.w(LibOtaCommonLog.LogID.MPL_EXCEPTION_IS, e.toString());
        }

        return result;
    }

    /**
     * Get current value saved by setPkgFormatVerCheck().
     * Default value is true.
     */
    public static boolean getPkgFormatVerCheck() {
        boolean result = PKG_FORMAT_VERSION_CHECK_DEFAULT_VALUE;

        try {
            result = mEngModeServiceManager.getPkgFormatVerCheck();
        } catch (RemoteException e) {
            CommonLog.w(LibOtaCommonLog.LogID.MPL_EXCEPTION_IS, e.toString());
        }
        return result;
    }

    /**
     * Return value saved by setConditionCheck().
     * Default is true.
     */
    public static boolean getConditionCheck() {
        boolean result = CONDITION_CHECK_DEFAULT_VALUE;

        try {
            result = mEngModeServiceManager.getConditionCheck();
        } catch (RemoteException e) {
            CommonLog.w(LibOtaCommonLog.LogID.MPL_EXCEPTION_IS, e.toString());
        }
        return result;
    }

    /**
     * Return value saved by setUseDevServer().
     * Default is false.
     */
    public static boolean getUseDevServer() {
        boolean result = USE_DEV_SERVER_DEFAULT_VALUE;

        try {
            result = mEngModeServiceManager.getUseDevServer();
        } catch (RemoteException e) {
            CommonLog.w(LibOtaCommonLog.LogID.MPL_EXCEPTION_IS, e.toString());
        }
        return result;
    }

    /**
     * Get current value saved by setVcpuUpdateCommunicationMethod().
     * Default value is UART.
     */
    public static EVCPUBus getVcpuUpdateCommunicationMethod() {
        EVCPUBus result = VCPU_UPDATE_COMMUNICATION_METHOD_DEFAULT_VALUE;

        try {
            result = mEngModeServiceManager.getVcpuUpdateCommunicationMethod();
        } catch (RemoteException e) {
            CommonLog.w(LibOtaCommonLog.LogID.MPL_EXCEPTION_IS, e.toString());
        }
        return result;
    }

    /**
     * Return value saved by setNetworkPath().
     * Default is NONE.
     */
    public static ENetPath getNetworkPath() {
        ENetPath result = NETWORK_PATH_DEFAULT_VALUE;

        try {
            result = mEngModeServiceManager.getNetworkPath();
        } catch (RemoteException e) {
            CommonLog.w(LibOtaCommonLog.LogID.MPL_EXCEPTION_IS, e.toString());
        }
        return result;
    }

    /**
     * Get RB BL client version.
     */
    public static String getFOTAClientVersion() {
        String result = "";

        try {
            result = mEngModeServiceManager.getFOTAClientVersion();
        } catch (RemoteException e) {
            CommonLog.w(LibOtaCommonLog.LogID.MPL_EXCEPTION_IS, e.toString());
        }

        return result;
    }

    /**
     * Get WiFi connection status connected/disconnected.
     */
    public static boolean getFOTAServerConnectionStatus() {
        boolean result = false;

        try {
            result = mEngModeServiceManager.getFOTAServerConnectionStatus();
        } catch (RemoteException e) {
            CommonLog.w(LibOtaCommonLog.LogID.MPL_EXCEPTION_IS, e.toString());
        }

        return result;
    }

    /**
     * Get download history date/time and update Success/Failure.
     * Default value is null.
     */
    public static String getDownloadHistory() {
        String result = null;

        try {
            result = mEngModeServiceManager.getDownloadHistory();
        } catch (RemoteException e) {
            CommonLog.w(LibOtaCommonLog.LogID.MPL_EXCEPTION_IS, e.toString());
        }

        return result;
    }

    /**
     * Subscribe {@link IUSBListener} for notifying it
     * about system events: USB attached/detached
     *
     * @param type {@link UPDATE_TYPE}
     * @param listener of {@link IUSBListener}
     */
    public static void setUSBListener(UPDATE_TYPE type, IUSBListener listener) {
        try {
            mArbiterServiceManager.setUSBListener(type, listener);
        } catch (RemoteException e) {
            CommonLog.w(LibOtaCommonLog.LogID.MPL_EXCEPTION_IS, e.toString());
        }
    }

    /**
     * Subscribe {@link IInstallationRequestApprovalListener} for notifying it
     * about installation approval granted/denied
     *
     * @param type {@link UPDATE_TYPE}
     * @param listener of {@link IInstallationRequestApprovalListener}
     */
    public static boolean installationRequest(UPDATE_TYPE type, IInstallationRequestApprovalListener listener) {
        boolean result = false;

        try {
            result = mArbiterServiceManager.installationRequest(type, listener);
        } catch (RemoteException e) {
            CommonLog.w(LibOtaCommonLog.LogID.MPL_EXCEPTION_IS, e.toString());
        }
        return result;
    }

    /**
     * Check value at PROXI_STOP_AND_START.byte.
     * 1 - present, other value - absent
     */
    public static boolean isStopAndStartPresent() {
        boolean isStopAndStartPresent =
                getVehicleConfigByteInternal(PROXI_STOP_AND_START) == 0x01;
        CommonLog.w(LibOtaCommonLog.LogID.GENERAL_STRING, "isStopAndStartPresent: " + isStopAndStartPresent);
        return isStopAndStartPresent;
    }

    /**
     * Notify ArbiterService about installation finished
     *
     * @param type {@link UPDATE_TYPE}
     */
    public static void installationFinished(UPDATE_TYPE type) {
        try {
            mArbiterServiceManager.installationFinished(type);
        } catch (RemoteException e) {
            CommonLog.w(LibOtaCommonLog.LogID.MPL_EXCEPTION_IS, e.toString());
        }
    }

    /**
     * Notify previosly subscribed ISystemUpdateListener about system update started
     *
     * @param type {@link UPDATE_TYPE}
     */
    public static void startSystemUpdate(UPDATE_TYPE type) {
        try {
            mArbiterServiceManager.startSystemUpdate(type);
        } catch (RemoteException e) {
            CommonLog.w(LibOtaCommonLog.LogID.MPL_EXCEPTION_IS, e.toString());
        }
    }

    /**
     * Notify previosly subscribed ISystemUpdateListener about system update finished
     *
     * @param type {@link UPDATE_TYPE}
     */
    public static void finishSystemUpdate(UPDATE_TYPE type) {
        try {
            mArbiterServiceManager.finishSystemUpdate(type);
        } catch (RemoteException e) {
            CommonLog.w(LibOtaCommonLog.LogID.MPL_EXCEPTION_IS, e.toString());
        }
    }

    /**
     * Subscribe {@link ISystemUpdateListener} for notifying it
     * about system update USB_SYSTEM/OTA_SYSTEM started/finished
     *
     * @param listener of {@link ISystemUpdateListener}
     */
    public static void addSystemUpdateListener(ISystemUpdateListener listener) {
        try {
            mArbiterServiceManager.addSystemUpdateListener(listener);
        } catch (RemoteException e) {
            CommonLog.w(LibOtaCommonLog.LogID.MPL_EXCEPTION_IS, e.toString());
        }
    }

    /**
     * Getter for vehicle VIN code received from VCPU, from vin.txt file, or
     * or default {@value "A123456789ABCDEFGH"}
     *
     * For debugging purposes, VIN can be used from file in {@code /data/vendor/ota/vin.txt},
     * if exist
     *
     * @return VIN code string
     */
    public static String getVin() {
        String vin = "A123456789ABCDEFGH";
        String fileName = "/data/vendor/ota/vin.txt";
        File file = new File(fileName);
        if (file.exists()) {
            try {
                vin = new String(Files.readAllBytes(Paths.get(fileName)));
            } catch (IOException x) {
                CommonLog.w(LibOtaCommonLog.LogID.MPL_GET_VIN_READ_ERROR, fileName + ": " + x);
            }

        } else {
            vin = getVinInternal();
        }

        vin = normalizeVIN(vin);

        CommonLog.d(LibOtaCommonLog.LogID.MPL_GET_VIN, vin);

        return vin;
    }

    /**
     * Modify VIN number in order to meet server requirements.
     * Requirement is that HU's VIN must be ended with '#' symbol
     */
    private static String normalizeVIN(String vin) {
        return vin + "#";
    }

    /**
     * TODO Use vehicle config to get that information
     */
    public static String getBearer() {
        String s = "1";
        CommonLog.d(LibOtaCommonLog.LogID.MPL_GET_BEARER, s);
        return s;
    }

    public static int getVehicleLineId() {
        int vehicleLineIdInternal = getVehicleLineIdInternal();
        CommonLog.d(LibOtaCommonLog.LogID.MPL_GET_VEHICLE_LINE_ID, vehicleLineIdInternal);
        return vehicleLineIdInternal;
    }

    public static String getVehicleModelName() {
        String vehicleModelNameInternal = getVehicleModelNameInternal();
        CommonLog.d(LibOtaCommonLog.LogID.MPL_GET_VEHICLE_MODEL_NAME, vehicleModelNameInternal);
        return vehicleModelNameInternal;
    }

    public static boolean isVehicleModelSupportsEndpointUpdate() {
        boolean result = false;
        int vehicleLine = getVehicleLineId();
        if (vehicleLine == MODEL_DT25_ID
                || VEHICLE_MODEL_WL_NAME.equals(getVehicleModelName())) {
            result = true;
        }
        return result;
    }

    /**
     * Location of the Client's config files and temporary files
     */
    public static File getFilesDir(Context context) {
        return new File(UAHelper.getUpdateDir());
    }

    /**
     * Read software version string from the vehicle config
     *
     * @return PartNumberVersion object
     */
    public static PartNumberVersion readSoftwareVersion(String key) {
        String withDots = "";
        byte[] bytes = getVehicleConfigBytesInternal(key);

        PartNumberVersion pnv;
        if (key.equals(SW_PN_MCPU_A)) {
            pnv = new MCPUVersion(bytes);
        } else if (key.equals(SW_PN_MCPU_B)) {
            pnv = new MCPUVersion(bytes);
        } else {
            pnv = new VCPUVersion(bytes);
        }

        CommonLog.d(LibOtaCommonLog.LogID.MPL_GET_SW_VERSION, key + " success: " + pnv.getDisplayableString());

        return pnv;
    }

    /**
     * Checks package version byte array size from the vehicle config
     *
     * @return is requested from vehicle config size equals to
     * {@code DEFAULT_UPDATE_PKG_VERSION_SIZE}
     */
    public static boolean isValidSizeOfPackageVersion() {
        return getVehicleConfigBytesSizeInternal(UPDATE_PKG_VERSION) == DEFAULT_UPDATE_PKG_VERSION_SIZE;
    }

    /**
     * Read package version byte array from the vehicle config
     *
     * @return PackageVersion object
     */
    public static PackageVersion readPackageVersion() {
        String key = UPDATE_PKG_VERSION;
        byte[] bytes  = getVehicleConfigBytesInternal(key);

        PackageVersion pv = PackageVersionFactory.getInstance(bytes);

        CommonLog.d(LibOtaCommonLog.LogID.MPL_GET_PKG_VERSION, key + " success: " + pv.getDisplayableString());

        return pv;
    }

    /**
     * Read from the vehicle config is automatic USB update enabled
     */
    public static boolean isAutoUpdateEnabled() {
        byte autoUpdateEnabled = 1;
        boolean result = false;

        if (getAutoUpdateFlag() == autoUpdateEnabled) {
            CommonLog.d(LibOtaCommonLog.LogID.MPL_AUTO_UPDATE_STATUS);
            result = true;
        }

        return result;
    }

    /**
     * Set automatic USB update disabled in the vehicle config
     */
    public static void disableAutoUpdate() {
        byte autoUpdateDisabled = 0;

        CommonLog.d(LibOtaCommonLog.LogID.MPL_AUTO_UPDATE_DISABLED);
        setVehicleConfigByteInternal("AUTO_UPDATE_FLAG", autoUpdateDisabled);
    }

    /**
     * Write down update status in the vehicle config
     */
    public static void setUpdateStatus(UpdateStatus status) {
        byte value = (byte) status.ordinal();

        CommonLog.w(LibOtaCommonLog.LogID.MPL_SET_UPDATE_STATUS, status.ordinal());
        setVehicleConfigByteInternal(SW_UPDATE_STATUS, value);
    }

    /**
     * Get update status from the vehicle config
     */
    public static UpdateStatus getUpdateStatus() {
        byte value = getVehicleConfigByteInternal(SW_UPDATE_STATUS);
        UpdateStatus updateStatus = UpdateStatus.fromInteger(value);
        CommonLog.w(LibOtaCommonLog.LogID.GENERAL_STRING, "MelcoPL: Update status is: " + updateStatus);
        return updateStatus;
    }

    /**
     * Write down software version to the vehicle config.
     */
    public static int writeSoftwareVersion(String key, PartNumberVersion av) {
        if (!av.verifyVersion()) {
            CommonLog.d(LibOtaCommonLog.LogID.MPL_SET_SW_VERSION_ERROR, av.getDisplayableString());
            return Error.ERR_INVALID_PARAM;
        }

        return setVehicleConfigBytesInternal(key, av.getBytes());
    }

    /**
     * Write down package version to the vehicle configuration
     */
    public static int writePackageVersion(PackageVersion av) {
        if (!av.verifyVersion()) {
            CommonLog.d(LibOtaCommonLog.LogID.MPL_SET_PKG_VERSION_ERROR, av.getDisplayableString());
            return Error.ERR_INVALID_PARAM;
        }

        return setVehicleConfigBytesInternal(UPDATE_PKG_VERSION, av.getBytes());
    }

    /**
     * Read byte value from the vehicle config
     */
    private static byte getVehicleConfigByteInternal(String k) {
        VCByte value = new VCByte();
        String key = PROXINameResolverFactory.getInstance(MelcoPL.getCANArchitecture()).resolveName(k);

        if (mVehicleConfigManager == null) {
            vehicleConfigManagerNotInitialized();
        } else {
            int result = mVehicleConfigManager.getByte(key, value);

            if (result != Error.ERR_SUCCESS) {
                CommonLog.w(LibOtaCommonLog.LogID.MPL_GET_VC_BYTE_FAIL, key, result);
            } else {
                CommonLog.w(LibOtaCommonLog.LogID.MPL_GET_VC_BYTE_SUCCESS, key, result);
            }
        }

        return value.value;
    }

    /**
     * Get byte array size from the vehicle config
     *
     * @return size of array from VehicleConfig or -1 in case of error
     */
    private static int getVehicleConfigBytesSizeInternal(String key) {
        int result = -1;

        if (mVehicleConfigManager == null) {
            vehicleConfigManagerNotInitialized();
        } else {
            VCInt size = new VCInt();
            if (mVehicleConfigManager.getValueSizeInBytes(key, size) == Error.ERR_SUCCESS) {
                if (size.value == 0) {
                    CommonLog.w(LibOtaCommonLog.LogID.GENERAL_STRING, "Current " + key + " parameter size equals zero");
                }

                result = size.value;

            } else {
                CommonLog.w(LibOtaCommonLog.LogID.MPL_GET_VC_BYTES_SIZE_FAIL, key);
            }
        }
        return result;
    }

    /**
     * Read byte array from the vehicle config or null otherwise
     */
    private static byte[] getVehicleConfigBytesInternal(String k) {
        byte[] result = null;
        String key = PROXINameResolverFactory.getInstance(MelcoPL.getCANArchitecture()).resolveName(k);

        if (mVehicleConfigManager == null) {
            vehicleConfigManagerNotInitialized();
        } else {
            VCInt size = new VCInt();
            if (mVehicleConfigManager.getValueSizeInBytes(key, size) == Error.ERR_SUCCESS) {
                if (size.value == 0) {
                    CommonLog.w(LibOtaCommonLog.LogID.GENERAL_STRING, "Current " + key + " parameter size equals zero");
                }
                result = new byte[size.value];

                int res = mVehicleConfigManager.getByteArray(key, result);

                if (res != Error.ERR_SUCCESS) {
                    CommonLog.w(LibOtaCommonLog.LogID.MPL_GET_VC_BYTES_FAIL, key, res);
                }
            } else {
                CommonLog.w(LibOtaCommonLog.LogID.MPL_GET_VC_BYTES_SIZE_FAIL, key);
            }
        }
        return result;
    }

    /**
     * Read string value from the vehicle config
     */
    private static String getVehicleConfigStringInternal(String k) {
        VCString value = new VCString();
        String key = PROXINameResolverFactory.getInstance(MelcoPL.getCANArchitecture()).resolveName(k);

        if (mVehicleConfigManager == null) {
            vehicleConfigManagerNotInitialized();
        } else {
            int result = mVehicleConfigManager.getString(key, value);

            if (result != Error.ERR_SUCCESS) {
                CommonLog.w(LibOtaCommonLog.LogID.MPL_GET_VC_STRING_FAIL, key, result);
            } else {
                CommonLog.w(LibOtaCommonLog.LogID.MPL_GET_VC_STRING_SUCCESS, key, result);
            }
        }

        return value.value;
    }

    /**
     * Write byte value to vehicle config
     *
     * @param key
     * @param value byte
     */
    private static int setVehicleConfigByteInternal(String k, byte value) {
        int ret = Error.ERR_FAILED;
        String key = PROXINameResolverFactory.getInstance(MelcoPL.getCANArchitecture()).resolveName(k);

        if (mVehicleConfigManager == null) {
            vehicleConfigManagerNotInitialized();
        } else {
            ret = mVehicleConfigManager.setByte(key, value);
        }
        return ret;
    }

    /**
     * Write byte array to vehicle config
     *
     * @param key
     * @param array byte[]
     */
    private static int setVehicleConfigBytesInternal(String k, byte[] array) {
        int ret = Error.ERR_FAILED;
        String key = PROXINameResolverFactory.getInstance(MelcoPL.getCANArchitecture()).resolveName(k);

        if (mVehicleConfigManager == null) {
            vehicleConfigManagerNotInitialized();
        } else {
            VCInt size = new VCInt();
            if (mVehicleConfigManager.getValueSizeInBytes(key, size) == Error.ERR_SUCCESS) {
                if (size.value == 0) {
                    CommonLog.w(LibOtaCommonLog.LogID.GENERAL_STRING, "Current " + key + " parameter size equals zero");
                }
                // If vehicle config UPDATE_PKG_VERSION parameter has zero sized length for some
                // reasons then mVehicleConfigManager.setByteArray() method will write zero bytes
                // again to the vehicle config without any error (so nothing will change).
                // In this case size.value=0 is not an acceptablle size and should be changed to
                // default UPDATE_PKG_VERSION size - 8 bytes
                if (size.value == 0 && UPDATE_PKG_VERSION.equals(key)) {
                    CommonLog.w(LibOtaCommonLog.LogID.GENERAL_STRING, "UPDATE_PKG_VERSION parameter size was fixed.");
                    size.value = DEFAULT_UPDATE_PKG_VERSION_SIZE;
                }
                byte[] arr = Arrays.copyOf(array, size.value);
                ret = mVehicleConfigManager.setByteArray(key, arr);
            }
        }
        return ret;
    }

    /**
     * Write string value to vehicle config
     *
     * @param key
     * @param value string
     */
    private static int setVehicleConfigStringInternal(String k, String value) {
        int ret = Error.ERR_FAILED;
        String key = PROXINameResolverFactory.getInstance(MelcoPL.getCANArchitecture()).resolveName(k);

        if (mVehicleConfigManager == null) {
            vehicleConfigManagerNotInitialized();
        } else {
            ret = mVehicleConfigManager.setString(key, value);
        }
        return ret;
    }

    private static byte getAutoUpdateFlag() {
        return getVehicleConfigByteInternal("AUTO_UPDATE_FLAG");
    }

    /**
     * Internal getter for vehicle model, not HU model
     *
     * @return  'NewClientECU' value. The 'Vehicles with new clients' value is no more used
     *          because its deprecated.
     */
    private static String getDevModelInternal() {
        return "NewClientECU";
    }

   /**
    * Internal getter for ECU node address
    * @return  hardcoded value 'CAN00x87'
    */
    private static String getECUNodeAddressInternal() {
        return "CAN00x87";
    }

    private static String getVinInternal() {
        return VINResolver.getVIN().string();
    }

    /**
     * Internal getter for vehicle manufacturer, not HU manufacture
     * @return vehicle manufacturer code as string, stored in VehicleConfig i.e. for Fiat code
     * equals "1". If no config present, "0" returned;
     */
    private static String getManufacturerInternal() {
        int uValue = getVehicleConfigByteInternal("PROXI_BRAND_CONFIGURATION_2") & 0xFF;
        return Integer.toString(uValue);
    }

    /**
     * Get CAN architecture method should not use any helpers in its body
     * in order to prevent recursive key resolving
     */
    private static String getCANArchitectureInternal() {
        VCByte value = new VCByte();
        String key = "CAN_ARCHI";
        String result = "Invalid";

        if (mVehicleConfigManager == null) {
            CommonLog.w(LibOtaCommonLog.LogID.MPL_VC_MANAGER_NULL);
        } else {
            int res = mVehicleConfigManager.getByte(key, value);

            if (res != Error.ERR_SUCCESS) {
                CommonLog.w(LibOtaCommonLog.LogID.MPL_GET_VC_BYTE_FAIL, key, res);
            } else {
                CommonLog.d(LibOtaCommonLog.LogID.MPL_GET_VC_BYTE_SUCCESS, key, res);
                final int uValue = value.value & 0xFF;
                result = CAN_ARCHITECTURES_MAP.get(uValue);
                if (result == null) {
                    result = "Invalid";
                }
            }
        }
        return result;
    }

    private static boolean isGen5Internal(String modelCode, String tableFileName) {
        String vehicleName = DiagPnTableReader.getInstance(tableFileName).getValueForGivenModelCode(modelCode, Column.VEHICLE_NAME);
        return vehicleName != null && vehicleName.contains("GEN5");
    }

    private static String getCANArchitectureInternal(String modelCode, String tableFileName) {
        return DiagPnTableReader.getInstance(tableFileName).getValueForGivenModelCode(modelCode, Column.CAN_ARCHI);
    }

    private static void printCallStack() {
        CommonLog.e(LibOtaCommonLog.LogID.MPL_CALL_STACK);
        Exception ex = new Exception();
        Arrays.asList(ex.getStackTrace()).forEach(e -> {
            String stackEntry = new String(e.getClassName() + "::" + e.getMethodName() +
                    " (" + e.getFileName() + ": " + e.getLineNumber() + ")");
            CommonLog.e(LibOtaCommonLog.LogID.MPL_CALL_STACK_ENTRY, stackEntry);
        });
    }

    private static void vehicleConfigManagerNotInitialized() {
        CommonLog.w(LibOtaCommonLog.LogID.MPL_VC_MANAGER_NULL);
        printCallStack();
    }

    private static String getModelCodeInternal() {
        String ret = null;
        byte[] bytesModelCode = getVehicleConfigBytesInternal(MODEL_CODE_KEY);
        if (bytesModelCode != null && bytesModelCode.length == DIAG_PN_TBL_MODEL_CODE_LEN) {
            ret = Arrays.equals(bytesModelCode, DEFAULT_MODEL_CODE_VALUE)
                    ? new String()
                    : new String(bytesModelCode, StandardCharsets.US_ASCII);
        }
        return ret;
    }

    private static String getHWNumberInternal() {
        return getVehicleConfigStringInternal("ECU_HARDWARE_NUMBER");
    }

    private static String getHUManufactureInternal() {
        return getVehicleConfigStringInternal("HU_MANUFACTURE");
    }

    private static int getVehicleLineIdInternal() {
        return getVehicleConfigByteInternal("PROXI_VEHICLE_LINE_CONFIGURATION");
    }

    private static String getVehicleModelNameInternal() {
        return getVehicleConfigStringInternal("VEHICLE_MODEL");
    }

   private static String getHUModelInternal() {
        return getVehicleConfigStringInternal("HU_MODEL");
    }

    private static String getECUSNInternal() {
        return getVehicleConfigStringInternal("ECUSERIALNUMBER");
    }

    public static boolean isTBMAvailable() {
        boolean result = false;
        byte byteTBM = getVehicleConfigByteInternal("PROXI_CAN_NODE_35");
        if (byteTBM == 0x01) {
           result = true;
        }

        return result;
    }

    /**
     * Returns <code>true</code> if we have to apply forced update
     * and skip rollback protection feature
     */
    public static boolean isForcedUpdate() {
        return isUserDebugBuild();
    }

    /**
     * Returns <code>true</code> if we are not aware for battery check
     * for current software
     */
    public static boolean isSkipBatteryCheck() {
        return isUserDebugBuild();
    }

    public static boolean isUserDebugBuild() {
        return android.os.Build.TYPE.equals("userdebug");
    }

    public static boolean isUserBuild() {
        return android.os.Build.TYPE.equals("user");
    }

    /**
     * Check whether PRODUCT_ENABLED build time parameter was set.
     * This could be checked in runtime using Android property ro.vendor.build.product
     *
     * @return <code>true</code> if ro.vendor.product.enabled = true
     */
    public static boolean isProductEnabled() {
        return new Boolean(SystemProperties.get("ro.vendor.build.product"));
    }

    /**
     * Check whether enough free space is available for OTA process
     *
     * @return <code>true</code> if enough space available, <code>false</code> otherwise
     */
    public static boolean isEnoughFreeSpaceAvailable() {
        long freeSpace = getFreeSpace();
        CommonLog.w(LibOtaCommonLog.LogID.MPL_GENERAL, "isEnoughFreeSpaceAvailable: " +
                "MIN_FREE_SPACE: " + MIN_FREE_SPACE_REQUIRED +  " freeSpace: " + freeSpace);
        return freeSpace > MIN_FREE_SPACE_REQUIRED;
    }

    public static boolean isSDWLPackageSizeAcceptable(long size) {
        CommonLog.w(LibOtaCommonLog.LogID.MPL_GENERAL, "isSDWLPackageSizeAcceptable: " +
                "MAX_SIZE_BYTES: " + SWDL_PACKAGE_MAX_SIZE_BYTES +  " size: " + size);
        return size > 0 && size < SWDL_PACKAGE_MAX_SIZE_BYTES;
    }

    public static boolean isFOTAPackageSizeAcceptable(long size) {
        CommonLog.w(LibOtaCommonLog.LogID.MPL_GENERAL, "isFOTAPackageSizeAcceptable: " +
                "MAX_SIZE_BYTES: " + FOTA_PACKAGE_MAX_SIZE_BYTES +  " size: " + size);
        return size > 0 && size < FOTA_PACKAGE_MAX_SIZE_BYTES;
    }


    /**
     * Get free space size for OTA temporary folder
     */
    public static long getFreeSpace() {
        String updatePath = UAHelper.getUpdateDir();
        File part = new File(updatePath);
        long freeSpace = 0L;

        try {
            freeSpace = part.getFreeSpace();
        } catch (SecurityException e) {
            CommonLog.w(LibOtaCommonLog.LogID.MPL_GET_FREE_SPACE_FAIL, e.toString());
        }
        CommonLog.d(LibOtaCommonLog.LogID.MPL_FREE_SPACE_AVAIL, String.valueOf(freeSpace));
        return freeSpace;
    }

    /**
     * Delete all temporary files were generated in working directory
     */
    public static void deleteTempSWDLArtifacts() {
        // List of temporary files names to be deleted
        List<String> updateFileList = new ArrayList<>(PackageUnpacker.getUnpackFileNameWhitelist());

        updateFileList.add(UAHelper.DWL_UPDATE_PACKAGE_NAME);
        deleteTempFile(updateFileList);
    }

    /**
     * Delete all temporary files were generated in working directory
     *
     * @param status if equals {@link UpdateStatus#SUCCESSFUL} don't remove update package file
     */
    public static void deleteTempFOTAArtifacts(UpdateStatus status) {
        // List of temporary files names to be deleted
        List<String> updateFileList = new ArrayList<>(PackageUnpacker.getUnpackFileNameWhitelist());

        if (status != UpdateStatus.SUCCESSFUL) {
            updateFileList.add(UAHelper.DWL_UPDATE_PACKAGE_NAME);
        }
        deleteTempFile(updateFileList);
    }

    /**
     * Delete all temporary files in the specified list in working directory
     *
     * @param updateFileList of files that need to be removed
     */
    private static void deleteTempFile(List<String> updateFileList) {
        String updateDir = UAHelper.getUpdateDir();
        for (String fileName : updateFileList) {
            deleteTempFile(updateDir + File.separator + fileName);
        }
    }

    public static void deleteTempFile(String fullPathToFile) {
        File file = new File(fullPathToFile);
        if (file.exists()) {
            boolean result = file.delete();
            CommonLog.d(LibOtaCommonLog.LogID.MPL_DELETE_TEMP_ARTIFACTS,
                    file.getAbsolutePath(),
                    Objects.toString(result));
        }
    }

    public static boolean IsRegionChina() {
        return isRegionChina;
    }

    public static void setIsRegionChina(boolean isRegionChina) {
        MelcoPL.isRegionChina = isRegionChina;
    }

    public static String getScomoID() {
        String SCOMO_ID ="R1L_" + MelcoPL.getCANArchitecture() + "_"
                + (IsRegionChina() ? "China" : "ROW");
        CommonLog.d(LibOtaCommonLog.LogID.SCOMO_ID, "SCOMO_ID: " + SCOMO_ID);
        return SCOMO_ID;
    }

    public static String convertToString(GregorianCalendar calendar) {
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy/MMM/dd/ H:mm");
        fmt.setCalendar(calendar);
        return fmt.format(calendar.getTime());
    }

    public static String byteToHexadecimalSTR(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(MelcoPL.format("%02X ", b));
        }
        return sb.toString();
    }
}
