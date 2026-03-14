/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcavariantinfoservice;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Build;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.WindowManager;

import com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.ecu.EcuList;
import com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.ecu.EcusTable;
import com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.marketconfiguration.MarketConfiguration;
import com.mitsubishielectric.ahu.appservice.fcavariantinfoserviceinterface.IFcaVariantInfoService;
import com.mitsubishielectric.ahu.appservice.fcavariantinfoserviceinterface.IFcaFOTAStateChange;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IFotaUpdateStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.IPhoneService;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EClusterDisplayType;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EEcuPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EGpsPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ENavPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ETbmPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ESwUpdateStatus;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EVehicleLine;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EWifiPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.IProxiKeyResolver;
import com.mitsubishielectric.ahu.lib.utillib.connections.ESMServiceConnector;
import com.mitsubishielectric.ahu.lib.utillib.connections.IServiceConnectionHandler;

import com.fca.uconnectservice.AppManagerConstants;

import com.fca.uconnect.managers.IVariantInfo;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Created by Andriy Khulap on 26-SEP-2019
 */
public final class FcaVariantInfoService extends Service implements IServiceConnectionHandler {

    private IPhoneService mPhoneService;
    private IInfotainmentStateManagerService mIsmService;
    private final RemoteCallbackList<IFcaFOTAStateChange> mFOTAUpdateCallbackList = new RemoteCallbackList<>();
    private CpuCommand mCpuCommand = new CpuCommand();

    /**
     * There is no need to synchronize access to this variable because
     * the writer (onReceiveCmd()) modifies it only if the reader (getVIN())
     * is blocked and waits for the result from the writer (using Condition).
     */
    private byte[] mVIN = null;

    private final ReentrantLock mGetVINCpuReqLock = new ReentrantLock();
    private CountDownLatch mGetVINCpuReqCountLatch = new CountDownLatch(1);
    private AtomicBoolean mVINReceivedAtomic = new AtomicBoolean(false);
    private AtomicReference<ESystemState> mSystemStateAtomic = new AtomicReference<>(ESystemState.UNKNOWN);

    private boolean mSamStatus;
    private boolean mSamStatusReceived;
    private Context mContext;
    private String mBuildDateProp;
    private final ESMServiceConnector mEsmConnectorVCR = new ESMServiceConnector(this,
            FcaVariantInfoService.class.getSimpleName(), this,
            new ComponentName("", Const.VEHICLE_CONFIG_READER_SERVICE));
    private final ESMServiceConnector mEsmConnectorAM = new ESMServiceConnector(this,
            FcaVariantInfoService.class.getSimpleName(), this,
            new ComponentName("", Const.AUDIO_MODE_SERVICE));
    private final ESMServiceConnector mEsmConnectorCPU = new ESMServiceConnector(this,
            FcaVariantInfoService.class.getSimpleName(), this,
            new ComponentName("", Const.CPU_COM_SERVICE));

    private static final char[] HEX_ARRAY = "0123456789ABCDEF".toCharArray();

    private static final String EMPTY_STRING = "";

    private static final int DISPLAY_INCH_SIZE_UNKNOWN = 0;
    private static final int DISPLAY_INCH_SIZE_7 = 1;
    private static final int DISPLAY_INCH_SIZE_8_4 = 2;
    private static final int DISPLAY_INCH_SIZE_10_25 = 3;
    private static final int DISPLAY_INCH_SIZE_10_1 = 4;
    private static final int DISPLAY_INCH_SIZE_10_1_P = 5;

    private BroadcastReceiver mSamStatusReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null) {
                if (intent.hasExtra(AppManagerConstants.EXTRA_SAM)) {
                    mSamStatus = intent.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false);
                    mSamStatusReceived = true;
                    MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
                        mSamStatus ? FcaVariantInfoServiceLog.LOG_ID_SAM_ENABLED
                        : FcaVariantInfoServiceLog.LOG_ID_SAM_DISABLED);
                }
            }
        }
    };

    private void registerIntentReceiver() {
        this.registerReceiver(mSamStatusReceiver, new IntentFilter(AppManagerConstants.ACTION_SEND_SAM),
                AppManagerConstants.PERMISSION_SAM_STATUS, null);
    }

    private void requestSamStatus() {
        if (!mSamStatusReceived) {
            if(mContext != null) {
                Intent intent = new Intent(AppManagerConstants.ACTION_CHECK_SAM);
                intent.setPackage(AppManagerConstants.PACKAGE_APP_MANAGER);
                intent.putExtra(AppManagerConstants.EXTRA_PACKAGE_NAME, mContext.getPackageName());
                this.sendBroadcast(intent);
            }
        }
    }

    private void checkPermission(String permission, String message) {
        if (!mSamStatus) {
            enforceCallingPermission(permission, message);
        }
    }

    private String getProperty(String name, String defaultValue) {
        ArrayList<String> parseList = new ArrayList<String>();
        String line;
        Pattern parsePattern = Pattern.compile("\\[(.+)\\]: \\[(.+)\\]");
        Matcher parseMatcher;

        try {
            Process propProc = Runtime.getRuntime().exec("getprop");
            BufferedReader input = new BufferedReader(new InputStreamReader(propProc.getInputStream()));
            while ((line = input.readLine()) != null) {
                parseList.add(line);
                parseMatcher = parsePattern.matcher(line);
                if (parseMatcher.find()) {
                    java.util.regex.MatchResult result = parseMatcher.toMatchResult();
                    if(result.group(1).equals(name))
                        return result.group(2);
                }
            }
            input.close();
        } catch (Exception err) {
            MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
                FcaVariantInfoServiceLog.LOG_ID_EXCEPTION,
                err.getMessage().substring(0, Math.min(err.getMessage().length(), 128)));
        }

        return defaultValue;
    }

    public int readFOTAUpdateState() {
        int res = IVariantInfo.VALUE_FOTA_STATE_UPDATE_SUCCESSFUL;

        ESwUpdateStatus swUpdateStatus =
                VehicleConfigManagerAdapter.getInstance().getSwUpdateStatus().getNow();

        if (swUpdateStatus != null) {
            switch (swUpdateStatus) {
                case FAILED:
                    res = IVariantInfo.VALUE_FOTA_STATE_UPDATE_FAILED;
                    break;
                case RUNNING:
                    res = IVariantInfo.VALUE_FOTA_STATE_UPDATE_RUNNING;
                    break;
                default:
            }
        }

        return res;
    }

    private ICpuComServiceListener mCpuComGetVINListener = new ICpuComServiceListener.Stub() {
        @Override
        public void onReceiveCmd(final CpuCommand cpuCommand) {
            if (isDefaultVIN(cpuCommand.data)) {
                MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
                       FcaVariantInfoServiceLog.LOG_ID_DEFAULT_VIN_RECEIVED);
                mVIN = null;
                mVINReceivedAtomic.set(false);
            } else {
                mVIN = new byte[17];
                System.arraycopy(cpuCommand.data, 0, mVIN, 0, 17);
                mVINReceivedAtomic.set(true);

                String stringVIN = new String(mVIN);
                MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
                        FcaVariantInfoServiceLog.LOG_ID_RECEIVED_VIN,
                        stringVIN);
            }

            // notify a thread that is waiting for a response from the CpuCom
            mGetVINCpuReqCountLatch.countDown();
        }
    };

    private boolean isDefaultVIN(byte[] data) {
        for (byte b : data) {
            if ((b & 0xFF) != 0xFF) {
                return false;
            }
        }
        return true;
    }

    private IFotaUpdateStateListener mIFotaUpdateStateListener = new IFotaUpdateStateListener.Stub() {

        @Override
        public void onFotaUpdateStateChanged(EFotaUpdateState fotaUpdateState) {
            int state = readFOTAUpdateState();
            int i = mFOTAUpdateCallbackList.beginBroadcast();
            while (i > 0) {
                i--;
                try {
                    mFOTAUpdateCallbackList.getBroadcastItem(i).onFOTAStateChanged(state);
                } catch (RemoteException e) {
                }
            }
            mFOTAUpdateCallbackList.finishBroadcast();
        }
    };

    private final ISystemStateListener mSystemStateListener = new ISystemStateListener.Stub() {
        @Override
        public void onSystemStateChange(ESystemState state) {
            mSystemStateAtomic.set(state);
        }
    };

    private final IFcaVariantInfoService.Stub mBinder = new IFcaVariantInfoService.Stub() {

      /**
         * Gets the CAN architecture type from the vehicle.
         * @return VALUE_CAN_TYPE_*
         */
        @Override
        public int getCANArchitectureType() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW",
                "getCANArchitectureType()");

            int res = Integer.MAX_VALUE;

            ECanArchi canArchi =
                    VehicleConfigManagerAdapter.getInstance().getCanArchi().getNow();

            if (canArchi != null) {
                switch (canArchi) {
                    case PNET:
                        res = IVariantInfo.VALUE_CAN_TYPE_CORE_PNET;
                        break;
                    case PNET2:
                        res = IVariantInfo.VALUE_CAN_TYPE_CORE_PNET2;
                        break;
                    case ATL_M:
                        res = IVariantInfo.VALUE_CAN_TYPE_CORE_ATLANTIS_MID;
                        break;
                    case ATL_H:
                        res = IVariantInfo.VALUE_CAN_TYPE_CORE_ATLANTIS_HIGH;
                        break;
                    default:
                }
            }

            return res;
        }

        /**
           * Gets a list of available ECUs from the vehicle.
           * @return String of ECU names (acronyms).
           */
        @Override
        public String[] getAvailableECUs() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW",
                "getAvailableECUs()");

            int canArchitecture = getCANArchitectureType();
            EVehicleLine vehicleLineEnumVal =
                    VehicleConfigManagerAdapter.getInstance().getVehicleLine().getNow();
            if (vehicleLineEnumVal == null || canArchitecture == Integer.MAX_VALUE) {
                // TODO: add log
                return new String[0];
            }

            VIByte signalByte = new VIByte();
            List<String> ecuList = new ArrayList<String>();
            EcusTable.setVehLine(canArchitecture, vehicleLineEnumVal.PROXI_VAL);
            int ecusCount = EcusTable.getCount();

            for (int i = 0; i < ecusCount; i++) {
                EcuList.EcuItem ecuItem = EcusTable.getItem(i);
                String ecuName = ecuItem.getEcuName();
                int ecuType = ecuItem.getEcuSourceType();

                if (ecuType == EcuList.EcuItemSource.ECU_ITEM_SOURCE_ALWAYS_AVAILABLE) {
                    ecuList.add(ecuName);
                } else if (ecuType == EcuList.EcuItemSource.ECU_ITEM_SOURCE_PROXY) {
                    EcuList.EcuItemSourceProxi ecuItemSourceProxy = (EcuList.EcuItemSourceProxi)ecuItem.getEcuSource();
                    String proxyKey = ecuItemSourceProxy.getProxiKey();
                    EEcuPresence ecuPresence = VehicleConfigManagerAdapter.getInstance().
                            getEcuKeyPresence(proxyKey).getNow();

                        if (ecuPresence != null && ecuPresence == EEcuPresence.PRESENT) {
                            ecuList.add(ecuName);
                        }
                } else if (ecuType == EcuList.EcuItemSource.ECU_ITEM_SOURCE_CAN) {
                    EcuList.EcuItemSourceCan ecuItemSourceCan = (EcuList.EcuItemSourceCan)ecuItem.getEcuSource();
                    String channelName = ecuItemSourceCan.getChannelName();
                    String frameName = ecuItemSourceCan.getFrameName();
                    String signalName = ecuItemSourceCan.getSignalName();

                    int res = readCanSignalByte(channelName, frameName, signalName, signalByte);

                    if (res != NATIVE_REQUEST_STATUS_VID_UNAVAILABLE) {
                        // check the response of the VID
                        if (res != NATIVE_REQUEST_STATUS_VID_RESPONSE_SUCCESS)  {
                            MLog.w(FcaVariantInfoServiceLog.FUNC_ID,
                                FcaVariantInfoServiceLog.LOG_ID_VID_ERR, res, signalName, frameName, channelName);
                        } else {
                            // if EECU item is available, then add it to the list
                            if (signalByte.value == 1) {
                                ecuList.add(ecuName);
                            }
                        }
                    } else {
                        MLog.w(FcaVariantInfoServiceLog.FUNC_ID,
                                FcaVariantInfoServiceLog.LOG_ID_VID_IS_NOT_BINDED);
                    }
                }
            }

            return ecuList.toArray(new String[0]);
        }

        /**
           * Gets the Display variant from the vehicle.
           * @return a supplier defined string indicating the display size (informational).
           */
        @Override
        public String getDisplayVariant() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW",
                "getDisplayVariant()");

            String result = "";
            int canArch = getCANArchitectureType();

            switch (canArch) {
                case IVariantInfo.VALUE_CAN_TYPE_CORE_ATLANTIS_MID:
                case IVariantInfo.VALUE_CAN_TYPE_CORE_ATLANTIS_HIGH:
                    result = getDisplayVariantAtl();
                    break;
                case IVariantInfo.VALUE_CAN_TYPE_CORE_PNET:
                case IVariantInfo.VALUE_CAN_TYPE_CORE_PNET2:
                    result = getDisplayVariantPnet();
                    break;
                default:
                    break;
            }

            return result;
        }

        private String getDisplayVariantAtl() {
            String result = "";

            EClusterDisplayType clusterDisplayType =
                    VehicleConfigManagerAdapter.getInstance().getClusterDisplayType().getNow();

            if (clusterDisplayType != null) {
                switch (clusterDisplayType) {
                    case NO_AVAILABLE:
                        result = "No Display Available";
                        break;
                    case BASE:
                        result = "Base Display";
                        break;
                    case MEDIUM:
                        result = "Medium Display";
                        break;
                    case HIGH:
                        result = "High Display";
                        break;
                    case TFT_B_W:
                        result = "TFT B/W Display";
                        break;
                    case TFT_COLOR:
                        result = "TFT Color display";
                        break;
                    default:
                        result = "Not Used";
                }
            }

            return result;
        }

        private String getDisplayVariantPnet() {
            String result = "";
            int displayInchSize = DISPLAY_INCH_SIZE_UNKNOWN;

            WindowManager window = (WindowManager)getSystemService(Context.WINDOW_SERVICE);
            Display display = window.getDefaultDisplay();
            DisplayMetrics metrics = new DisplayMetrics();
            display.getRealMetrics(metrics);
            int displayWidth = metrics.widthPixels;
            int displayHeight = metrics.heightPixels;

            if ((displayWidth == 1280) && (displayHeight == 768)) {
                displayInchSize = DISPLAY_INCH_SIZE_7;
            } else if ((displayWidth == 1024) && (displayHeight == 768)) {
                displayInchSize = DISPLAY_INCH_SIZE_8_4;
            } else if ((displayWidth == 1920) && (displayHeight == 720)) {
                displayInchSize = DISPLAY_INCH_SIZE_10_25;
            } else if ((displayWidth == 1920) && (displayHeight == 1200)) {
                displayInchSize = DISPLAY_INCH_SIZE_10_1;
            } else if ((displayWidth == 1200) && (displayHeight == 1920)) {
                displayInchSize = DISPLAY_INCH_SIZE_10_1_P;
            }

            switch (displayInchSize) {
                case DISPLAY_INCH_SIZE_7:
                    result = "TFT Color display 7\"";
                    break;
                case DISPLAY_INCH_SIZE_8_4:
                    result = "TFT Color display 8.4\"";
                    break;
                case DISPLAY_INCH_SIZE_10_25:
                    result = "TFT Color display 10.25\"";
                    break;
                case DISPLAY_INCH_SIZE_10_1:
                    result = "TFT Color display 10.1\"";
                    break;
                case DISPLAY_INCH_SIZE_10_1_P:
                    result = "TFT Color display 10.1P\"";
                    break;
                default:
                    result = "TFT Color display";
                    break;
            }

            return result;
        }

        /**
         * Get the E Call phone number from the Market Config table.
         * @return String value for the Ecall field in Market Config.
         */
        @Override
        public String getECallPhoneNumber() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW",
                "getECallPhoneNumber()");

            String res = "";
            String msg = "";

            if (mPhoneService == null) {
                MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
                      FcaVariantInfoServiceLog.LOG_ID_GET_ECALL_PHONE_NUMBER,
                      "Phone Service is not available");
                return res;
            }

            try {
                msg = "Number not found";
                List<String> eNumbers = mPhoneService.getEmergencyNumbers();
                if(eNumbers.size() > 0) {
                    res = eNumbers.get(0);
                    MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
                            FcaVariantInfoServiceLog.LOG_ID_GET_ECALL_PHONE_NUMBER,
                            res);
                    return res;
                }
            } catch (RemoteException e) {
                msg = "RemoteException";
            }

            MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
                  FcaVariantInfoServiceLog.LOG_ID_GET_ECALL_PHONE_NUMBER,
                  msg);

            return res;
        }

        /**
           * Gets the HU Part Number from the vehicle based on requested type.
           *
           * @param numType
           *      1 = CODEP (Atlantis/CUSW)
           *      2 = EBOM (PNET)
           *      3 = SUPPLIER determined (DEFAULT)
           * @return part number based on the requested type. Null if no number is available.
           */
        @Override
        public String getHUPartNumber(int numType) {
            checkPermission("com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW",
                "getHUPartNumber()");
            String res = EMPTY_STRING;

            int canArch = getCANArchitectureType();
            EVehicleLine vehicleLineEnumVal =
                    VehicleConfigManagerAdapter.getInstance().getVehicleLine().getNow();

            Integer countryCode = VehicleConfigManagerAdapter.getInstance().
                    getCountryCode().getNow();

            if (canArch != Integer.MAX_VALUE && vehicleLineEnumVal != null && countryCode != null) {
                MarketConfiguration.setVehLine(vehicleLineEnumVal.PROXI_VAL);
                MarketConfiguration marketConfiguration =
                        getMarketByCanArchiAndCode(canArch, countryCode);
                if (marketConfiguration != null) {
                    String regionName = marketConfiguration.getRegionName();

                    res = VehicleConfigManagerAdapter.getInstance().
                            getEcuPartNumber(regionName).getNow();
                }
            }

            return res == null ? EMPTY_STRING : res;
        }

        private MarketConfiguration getMarketByCanArchiAndCode(int canArch, int code) {
            switch (canArch) {
                case IVariantInfo.VALUE_CAN_TYPE_CORE_ATLANTIS_MID:
                case IVariantInfo.VALUE_CAN_TYPE_CORE_ATLANTIS_HIGH:
                    return MarketConfiguration.getByCountryCode(code);
                case IVariantInfo.VALUE_CAN_TYPE_CORE_PNET:
                case IVariantInfo.VALUE_CAN_TYPE_CORE_PNET2:
                    return MarketConfiguration.getByDestinationCode(code);
                default:
                    return null;
            }
        }

        /**
         * Gets the HU serial number.
         *
         * @return HU serial number.
         * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
         */
        @Override
        public String getHUSerialNumber() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW",
                "getHUSerialNumber()");

            String res = VehicleConfigManagerAdapter.getInstance().getEcuSerialNumber().getNow();

            return res == null ? EMPTY_STRING : res;
        }
        /**
           * Gets the OS version from the vehicle.
           * @return  supplier defined string indicating the operating system version (informational).
           */
        @Override
        public String getOSVersion() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW",
                "getOSVersion()");

            return "Android_" + Build.VERSION.RELEASE;
        }

        /**
           * Gets the Platform Variant from the vehicle.
           * @return a supplier defined delimited string such as "[region]:[country]:[HU]:[supplier]". For example,
           * NA:USA:R1:Harman where NA is the region, USA is the country, R1 is the radio model, and
           * Harman is the manufacturer (informational).
           */
        @Override
        public String getPlatformVariant() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW",
                "getPlatformVariant()");
            MarketConfiguration marketConfiguration = null;
            int canArch = getCANArchitectureType();
            EVehicleLine vehicleLineEnumVal =
                    VehicleConfigManagerAdapter.getInstance().getVehicleLine().getNow();

            Integer countryCode = VehicleConfigManagerAdapter.getInstance().
                    getCountryCode().getNow();

            if (canArch != Integer.MAX_VALUE && vehicleLineEnumVal != null && countryCode != null) {
                MarketConfiguration.setVehLine(vehicleLineEnumVal.PROXI_VAL);
                marketConfiguration = getMarketByCanArchiAndCode(canArch, countryCode);
            }

            return marketConfiguration == null ? EMPTY_STRING : String.format("%s:%s:R1L:MELCO",
                    marketConfiguration.getRegionName(), marketConfiguration.getCountryName());
        }

        /**
           * Gets the Platform Version from the vehicle.
           * @return supplier defined string indicating the platform or firmware version (informational).
           */
        @Override
        public String getPlatformVersion() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW",
                "getPlatformVersion()");

            DateFormat dateFormat = new SimpleDateFormat("yyMMdd");
            if(mBuildDateProp == null) {
                mBuildDateProp = getProperty("ro.build.date.utc", "0");
            }
            Date buildDate = new Date(Long.parseLong(mBuildDateProp + "000"));

            byte[] pkgVersion =
                    VehicleConfigManagerAdapter.getInstance().getPackageVersion().getNow();

            return pkgVersion == null ? EMPTY_STRING : String.format("MEL.R1L.%s.%s",
                    PackageVersionParser.getSWVersion(pkgVersion), dateFormat.format(buildDate));
        }

        /**
           * Gets the SW Branch from the vehicle. Software branch is used if the firmware has been branched.
           *
           * @return supplier defined string indicating the software branch for the firmware (informational).
           */
        @Override
        public String getSWBranch() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW",
                "getSWBranch()");

            byte[] pkgVersion =
                    VehicleConfigManagerAdapter.getInstance().getPackageVersion().getNow();

            return pkgVersion == null ? EMPTY_STRING : bytesToHex(pkgVersion);
        }

        private String bytesToHex(byte[] bytes) {
            char[] hexChars = new char[bytes.length * 2];
            for (int j = 0; j < bytes.length; j++) {
                int v = bytes[j] & 0xFF;
                hexChars[j * 2] = HEX_ARRAY[v >>> 4];
                hexChars[j * 2 + 1] = HEX_ARRAY[v & 0x0F];
            }
            return new String(hexChars);
        }

        /**
           * Gets if the TBM is present from the vehicle.
           * @return VALUE_STATE_*
           */
        @Override
        public int getTBMPresent() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW",
                "getTBMPresent()");

            int res = IVariantInfo.VALUE_STATE_SNA;

            ETbmPresence tbmPresence =
                    VehicleConfigManagerAdapter.getInstance().getTbmPresence().getNow();

            if (tbmPresence != null) {
                switch (tbmPresence) {
                    case OFF:
                        res = IVariantInfo.VALUE_STATE_OFF;
                        break;
                    case ON:
                        res = IVariantInfo.VALUE_STATE_ON;
                        break;
                    default:
                }
            }

            return res;
        }

        /**
           * Gets if GPS is present from the vehicle.
           * @return VALUE_STATE_*
           */
        @Override
        public int getGPSPresent() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW",
                "getGPSPresent()");

            int res = IVariantInfo.VALUE_STATE_SNA;

            EGpsPresence gpsPresence =
                    VehicleConfigManagerAdapter.getInstance().getGpsPresence().getNow();

            if (gpsPresence != null) {
                switch (gpsPresence) {
                    case OFF:
                        res = IVariantInfo.VALUE_STATE_OFF;
                        break;
                    case ON:
                        res = IVariantInfo.VALUE_STATE_ON;
                        break;
                    default:
                }
            }

            return res;
        }

        /**
         * Get the FOTA update state.
         *
         * @return the update state.
         * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
         */
        @Override
        public int getFOTAUpdateState() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW",
              "getFOTAUpdateState()");

            return readFOTAUpdateState();
        }

        /**
        * Checks if navigation is present and active on the HU.
        *
        * @return true if navigation is present and active (not disabled).
        * @throws PropertyNotSupported when requested information is not available on the current architecture.
        * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
        */
        @Override
        public boolean isNavPresent() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW",
                "isNavPresent()");

            boolean isValidCanArchi = false;
            boolean res = false;

            switch (getCANArchitectureType()) {
                case IVariantInfo.VALUE_CAN_TYPE_CORE_ATLANTIS_MID:
                case IVariantInfo.VALUE_CAN_TYPE_CORE_ATLANTIS_HIGH:
                    isValidCanArchi = true;
                    break;
                default:
                    isValidCanArchi = false;
            }

            if (isValidCanArchi) {
                ENavPresence updStat =
                        VehicleConfigManagerAdapter.getInstance().getNavPresence().getNow();
                if(updStat != null && updStat.PROXI_VAL == 1) {
                    res = true;
                }
            }

            MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
                    FcaVariantInfoServiceLog.LOG_ID_NAV_PRESENT, Boolean.toString(res));

            return res;
        }

        /**
         * Get the VIN, Vehicle Identification Number.
         *
         * Note: the implementation should get the VIN from the platform via the VIN signal on first
         * request and cache the value for servicing future requests.
         *
         * @return the VIN as a string.
         */
        @Override
        public String getVIN() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_MEDIUM",
                "getVIN()");

            MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
                    FcaVariantInfoServiceLog.LOG_ID_GET_VIN_REQUESTED);

            MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
                    FcaVariantInfoServiceLog.LOG_ID_SYSTEM_STATE,
                    mSystemStateAtomic.toString());

            // if the initialization process has not been completed
            // (ISM is not connected and the current SystemState is not received),
            // then skip the request because the system's state is unknown.
            if (mSystemStateAtomic.get() == ESystemState.UNKNOWN) {
                return null;
            }

            String res;
            if ((!mVINReceivedAtomic.get()) && (mSystemStateAtomic.get() != ESystemState.STANDBY)) {
                try {
                    // only one thread is allowed to request cpuComm
                    mGetVINCpuReqLock.lock();
                    // when a thread is unblocked, check the condition again and skip
                    // if the cpu request is no more needed
                    if ((!mVINReceivedAtomic.get()) && (mSystemStateAtomic.get() != ESystemState.STANDBY)
                         && mEsmConnectorCPU.isConnectionValid()) {
                        CpuComManager.getInstance().sendCmd(mCpuCommand);
                        boolean result = mGetVINCpuReqCountLatch.await(5L, TimeUnit.SECONDS);

                        // reset CountDownLatch. This operation is a thread safe
                        // because it is executed in the locked scope
                        mGetVINCpuReqCountLatch = new CountDownLatch(1);

                        if (result) {
                            MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
                                    FcaVariantInfoServiceLog.LOG_ID_TIMER_FINISHED_BEFORE_EXPIRED);
                        } else {
                            MLog.w(FcaVariantInfoServiceLog.FUNC_ID,
                                    FcaVariantInfoServiceLog.LOG_ID_TIMER_EXPIRED);
                        }
                    }
                } catch (InterruptedException e) {
                        MLog.e(FcaVariantInfoServiceLog.FUNC_ID,
                               FcaVariantInfoServiceLog.LOG_ID_THREAD_INTERRUPTED);
                        Thread.currentThread().interrupt();
                } finally {
                    mGetVINCpuReqLock.unlock();
                }
            }

            if (mVIN == null) {
                MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
                        FcaVariantInfoServiceLog.LOG_ID_NULL_VIN_RETURNED);
                return null;
            }

            res = new String(mVIN);

            MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
                    FcaVariantInfoServiceLog.LOG_ID_GET_VIN,
                    res);

            return res;
        }

        /**
         * Plays the requested system tone.
         *
         * @param tone to play.
         * @return true for success otherwise false.
         * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
         */
        @Override
        public boolean playTone(int tone) {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW",
                "playTone()");

            if (mEsmConnectorAM.isConnectionValid() == false) {
                return false;
            }
            int beep;
            switch(tone){
              case IVariantInfo.VALUE_TONE_SYSTEM_NORMAL:
                  beep = com.mitsubishielectric.ahu.efw.lib.internal.Const.BEEP1;
                  break;
              case IVariantInfo.VALUE_TONE_SYSTEM_REJECTION:
                  beep = com.mitsubishielectric.ahu.efw.lib.internal.Const.BEEP3;
                  break;
              default:
                  return false;
            }

            AudioModeManager.getInstance().playConfirmationTone(beep);
            MLog.i(FcaVariantInfoServiceLog.FUNC_ID, FcaVariantInfoServiceLog.LOG_ID_PLAY_TONE);
            return true;
        }

        /**
         * Registers the callback for FOTA update state.
         *
         * @param callBack for state change.
         * @return true for success.
         * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
         */
        @Override
        public boolean registerFOTAStateChange(IFcaFOTAStateChange callBack) {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW",
                "registerFOTAStateChange()");
            return mFOTAUpdateCallbackList.register(callBack);
        }

        /**
         * Unregisters the callback for FOTA update state.
         *
         * @param callBack for state change.
         * @return true for success.
         * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW)
         */
        @Override
        public boolean unregisterFOTAStateChange(IFcaFOTAStateChange callBack) {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_VARIANTINFO_READ_LOW",
                "unregisterFOTAStateChange()");
            return mFOTAUpdateCallbackList.unregister(callBack);
        }
    };

    private boolean updateBinder(@NonNull String className, IBinder binder) {
        boolean result = true;
        if (Const.VEHICLE_CONFIG_READER_SERVICE.equals(className)) {
            if (binder != null) {
                VehicleConfigManager.setReaderBinder(binder);
                VehicleConfigManagerAdapter.getInstance()
                        .initializeConnection(VehicleConfigManager.getInstance());
            } else {
                VehicleConfigManagerAdapter.getInstance().terminateConnection();
            }
        } else if (Const.AUDIO_MODE_SERVICE.equals(className)) {
            if (binder != null) {
                AudioModeManager.setBinder(binder);
            }
        } else if (Const.CPU_COM_SERVICE.equals(className)) {
            if (binder != null) {
                CpuComManager.setBinder(binder);
                mCpuCommand.cmd = 0x85;
                mCpuCommand.subCmd = 0x8a;
                CpuComManager.getInstance().subscribeCB(mCpuCommand, mCpuComGetVINListener);
                mCpuCommand.subCmd = 0x0a;
            }
        } else {
            MLog.w(FcaVariantInfoServiceLog.FUNC_ID,
                    FcaVariantInfoServiceLog.LOG_ID_UPDATE_BINDER_UNKNOWN_CLASS_NAME,
                    className);
            result = false;
        }
        return result;
    }

    @Override
    public boolean initManager(@NonNull ComponentName service, @NonNull IBinder binder) {
        final String className = service.getClassName();
        MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
                FcaVariantInfoServiceLog.LOG_ID_INIT_MANAGER, className);
        return updateBinder(className, binder);
    }

    @Override
    public boolean uninitManager(@NonNull ComponentName service) {
        final String className = service.getClassName();
        MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
                FcaVariantInfoServiceLog.LOG_ID_UNINIT_MANAGER, className);
        return updateBinder(className, null);
    }

    /**
     * Establishes connection to Phone Service
     */
    private void ConnectToPhoneService() {
        ComponentName phoneComponentName = new ComponentName(
                com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants.PACKAGE_NAME,
                com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants.CLASS_NAME);
        Intent phoneIntent = new Intent();
        phoneIntent.setComponent(phoneComponentName);

        if(!bindService(phoneIntent, mPhoneServiceConnection, this.BIND_AUTO_CREATE)) {
            MLog.e(FcaVariantInfoServiceLog.FUNC_ID,
                    FcaVariantInfoServiceLog.LOG_ID_PHONESERVICE_BIND_FAILED);
        }
    }

    private final ServiceConnection mPhoneServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder binder) {
            if (binder == null) {
                MLog.e(FcaVariantInfoServiceLog.FUNC_ID,
                      FcaVariantInfoServiceLog.LOG_ID_PHONESERVICE_CONNECTED_NULL);
                return;
            }

            MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
                  FcaVariantInfoServiceLog.LOG_ID_PHONESERVICE_CONNECTED);

            mPhoneService = IPhoneService.Stub.asInterface(binder);
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
        }
    };


    /**
     * Establishes connection to ISM Service
     */
    private void ConnectToISMService() {
        ComponentName componentName = new ComponentName(
                com.mitsubishielectric.ahu.efw.lib.common.Const.ISM_PACKAGE,
                com.mitsubishielectric.ahu.efw.lib.common.Const.ISM_SERVICE);
        Intent ismIntent = new Intent();
        ismIntent.setComponent(componentName);

        if(!bindService(ismIntent, mIsmServiceConnection, this.BIND_AUTO_CREATE)) {
            MLog.e(FcaVariantInfoServiceLog.FUNC_ID,
                    FcaVariantInfoServiceLog.LOG_ID_ISMSERVICE_BIND_FAILED);
        }
    }

    private final ServiceConnection mIsmServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder binder) {
            if (binder == null) {
                MLog.i(FcaVariantInfoServiceLog.FUNC_ID, FcaVariantInfoServiceLog.LOG_ID_ISMSERVICE_CONNECTED_NULL);
                return;
            }

            MLog.i(FcaVariantInfoServiceLog.FUNC_ID, FcaVariantInfoServiceLog.LOG_ID_ISMSERVICE_CONNECTED);

            mIsmService = IInfotainmentStateManagerService.Stub.asInterface(binder);
            try {
                // get the current value
                mSystemStateAtomic.set(mIsmService.getSystemState());
                // subscribe for updates
                mIsmService.subscribeSystemState(mSystemStateListener);
                mIsmService.subscribeFotaUpdateState(mIFotaUpdateStateListener);
            } catch (RemoteException e) {
                MLog.i(FcaVariantInfoServiceLog.FUNC_ID, FcaVariantInfoServiceLog.LOG_ID_ISMSERVICE_CANNOT_SUBSCRIBE);
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
        }

        @Override
        public void onBindingDied(ComponentName name) {
        }
    };

    /**
     * onBind request handler.
     *
     * @param  intent intent that was used to bind to this service, as given to bindService()
     * @return        IBinder through which clients can use this service
     */
    @Override
    public IBinder onBind(Intent intent) {
        MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
               FcaVariantInfoServiceLog.LOG_ID_ON_BIND);

        requestSamStatus();
        return mBinder;
    }

    /**
     * Start service handler.
     *
     * @param intent  Intent supplied to Context.startService()
     * @param flags   additional data about this start request
     * @param startId an unique integer representing this specific request to start
     * @return        value indicates what semantics the system should use for the service's
     *                current started state. Always returns START_STICKY
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
               FcaVariantInfoServiceLog.LOG_ID_ON_START_COMMAND,
               flags);

        super.onStartCommand(intent, flags, startId);

        return START_STICKY;
    }

    /**
     * Service creation handler.
     */
    @Override
    public void onCreate() {
        MLog.initialize(FcaVariantInfoServiceLog.FUNC_ID, FcaVariantInfoServiceLog.logMessageFormats);
        MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
               FcaVariantInfoServiceLog.LOG_ID_ON_CREATE);

        mContext = this;
        super.onCreate();
        registerIntentReceiver();
        mEsmConnectorVCR.connectToService();
        mEsmConnectorAM.connectToService();
        mEsmConnectorCPU.connectToService();
        ConnectToPhoneService();
        ConnectToISMService();
    }

    /**
     * Service destruction handler.
     */
    @Override
    public void onDestroy() {
        MLog.i(FcaVariantInfoServiceLog.FUNC_ID,
               FcaVariantInfoServiceLog.LOG_ID_ON_DESTROY);
        MLog.terminate(FcaVariantInfoServiceLog.FUNC_ID);

        VehicleConfigManagerAdapter.getInstance().terminateConnection();

        this.unregisterReceiver(mSamStatusReceiver);
        mEsmConnectorCPU.disconnectFromService();
        mEsmConnectorAM.disconnectFromService();
        mEsmConnectorVCR.disconnectFromService();
        super.onDestroy();
    }

    static {
        System.loadLibrary("FcaVariantInfoJni");
    }

    private static final int NATIVE_REQUEST_STATUS_VID_RESPONSE_SUCCESS = 0;
    private static final int NATIVE_REQUEST_STATUS_VID_UNAVAILABLE = -1;

    private final class VIByte {
        public byte value;

        public VIByte() {

        }
    }

    private native int readCanSignalByte(String channelName, String frameName, String signalName, VIByte value);
}
