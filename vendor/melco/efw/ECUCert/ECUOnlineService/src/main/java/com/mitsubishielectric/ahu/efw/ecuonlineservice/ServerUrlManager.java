/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.APAC_NOTHING_TO_DO;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.ECU_ONLINE_SERVICE_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.GEOGRAPHIC_REGION_ID;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.MARKET_AREA_ID;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.SUM_COULD_NOT_GET_VEHICLE_LINE_BYTE;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.SUM_INIT_VCS_FAILED;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.SUM_NAFTA_URL;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.SUM_VCS_BINDER_NOT_AVAILABLE;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.SUM_VEHICLE_LINE_BYTE;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.UNEXPECTED_MARKET;

import android.os.IBinder;
import android.os.SystemProperties;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

class ServerUrlManager implements IServerUrlManager {

    // From Sys3_ProSys_SoftwareSystem-Architecture_Specification_Appendix_AF.xlsx
    // Page FeatureSet List (5.12), Feature Name - "Market Area":
    //    0 = NAFTA
    //    1 = EMEA
    //    2 = LATAM
    //    3 = APAC

    private static final int naftaAreaId = 0;
    private static final int apacAreaId = 3;
    private static final int chinaRegionId = 11;
    private static final byte mpVehicleLineConfiguration = 0x5D;
    private static final byte ruVehicleLineConfiguration = 0x2D;
    private static final byte dsVehicleLineConfiguration = 0x1D;
    private static final String proxiVehicleLineConfiguration = "PROXI_VEHICLE_LINE_CONFIGURATION";
    private static final String pnetProxiVehicleLineConfiguration = "PNET_PROXI_VEHICLE_LINE";
    private static final String serverUrlPrefix = "https://certmanager.";
    private static final String serverUrlPostfix = ".com/";
    private static final String serverUrlStagePart = "stage.";
    private static final Map<Integer, String> mMap = new HashMap<>();

    static {
        mMap.put(0, "nafta.fcagsdp");
        mMap.put(1, "emea.fcagsdp");
        mMap.put(2, "latam.fcagsdp");
        mMap.put(3, "fcachinagsdp");
    }

    private static final String mpStageUrl = "https://hvgw.5a54bda602.cv300-telematics.net/";
    private static final String mpProdUrl = "https://hvgw.5a54bda602.uconnectservice.car/";
    // This link should be valid atm:
    // https://certmanager.stage.emea.fcagsdp.com/api/v1/certificates/TF2461779S01350
    private static final String getRequestPathDefault = "api/v1/certificates/";
    private static final String postRequestPrefixPathDefault = "api/certificate/";
    private static final String getRequestPathMp = "v1/device/certificate/";
    private static final String postRequestPrefixPathMp = "v1/certificate/";
    private static final String postRequestSuffixPathCommon = "/error/";
    private static final String prodPropertyName = "ro.vendor.build.product";
    private static boolean isBuildProduct = false;
    private FeatureSetServiceWrapper mFeatureSetServiceWrapper;
    private String mUrl;

    private IBinder mVehicleConfigServiceBinder = null;

    ServerUrlManager(FeatureSetServiceWrapper wrapper) {
        mFeatureSetServiceWrapper = wrapper;
        setIsBuildProduct();
    }

    private static void setIsBuildProduct() {
        isBuildProduct = SystemProperties.getBoolean(prodPropertyName, false);
    }

    private static String serverUrlExtendedPrefix() {
        return serverUrlPrefix + (isBuildProduct ? "" : serverUrlStagePart);
    }

    @Override
    public boolean initVehicleConfigServiceBinder() {
        boolean retVal = false;
        mVehicleConfigServiceBinder =
                ExtSrvManager.getInstance().getService(Const.VEHICLE_CONFIG_READER_SERVICE);
        if (mVehicleConfigServiceBinder != null) {
            VehicleConfigManager.setReaderBinder(mVehicleConfigServiceBinder);
            retVal = true;
        } else {
            MLog.w(ECU_ONLINE_SERVICE_FUNCTION_ID, SUM_INIT_VCS_FAILED);
        }
        return retVal;
    }

    @Override
    public boolean isNaftaSxmServersUsageRequested() {
        boolean mUseSxmServer = false;
        if (mVehicleConfigServiceBinder != null) {
            boolean pnetProxiVehicleLine = getPnetProxiVehicleLineConfiguration();
            if (true == pnetProxiVehicleLine) {
                mUseSxmServer = true;
            }
        } else {
            // if the binder is not available, let's use the default servers
            MLog.i(ECU_ONLINE_SERVICE_FUNCTION_ID, SUM_VCS_BINDER_NOT_AVAILABLE);
        }
        return mUseSxmServer;
    }

    private boolean getPnetProxiVehicleLineConfiguration() {
        VCByte vehicleLineByte = new VCByte();
        boolean res = false;
        int getByteError =
                VehicleConfigManager.getInstance()
                        .getByte(pnetProxiVehicleLineConfiguration, vehicleLineByte);
        if (getByteError == Error.ERR_SUCCESS) {
            int logdogBytes = vehicleLineByte.value;
            MLog.w(ECU_ONLINE_SERVICE_FUNCTION_ID, SUM_VEHICLE_LINE_BYTE, logdogBytes);
            if (vehicleLineByte.value == ruVehicleLineConfiguration) {
                res = true;
            }
        } else {
            MLog.w(
                    ECU_ONLINE_SERVICE_FUNCTION_ID,
                    SUM_COULD_NOT_GET_VEHICLE_LINE_BYTE,
                    getByteError);
        }
        return res;
    }

    private void processApacUrl() {
        int geographicRegion = mFeatureSetServiceWrapper.getGeographicalRegion();
        MLog.d(ECU_ONLINE_SERVICE_FUNCTION_ID, GEOGRAPHIC_REGION_ID, geographicRegion);
        if (geographicRegion == chinaRegionId) {
            mUrl = serverUrlExtendedPrefix() + mMap.get(apacAreaId) + serverUrlPostfix;
        } else {
            mUrl = null;
            MLog.d(ECU_ONLINE_SERVICE_FUNCTION_ID, APAC_NOTHING_TO_DO);
        }
        MLog.d(ECU_ONLINE_SERVICE_FUNCTION_ID, SUM_NAFTA_URL, (mUrl != null) ? mUrl : "<nil>");
    }

    private void processNaftaUrl() {
        if (isNaftaSxmServersUsageRequested()) {
            mUrl = isBuildProduct ? mpProdUrl : mpStageUrl;
        } else {
            mUrl = serverUrlExtendedPrefix() + mMap.get(naftaAreaId) + serverUrlPostfix;
        }
        MLog.d(ECU_ONLINE_SERVICE_FUNCTION_ID, SUM_NAFTA_URL, mUrl);
    }

    private String formServerUrl(int marketArea) {
        if (mUrl == null) {
            String marketUrlPart = mMap.get(marketArea);
            if (marketUrlPart == null) {
                MLog.w(ECU_ONLINE_SERVICE_FUNCTION_ID, UNEXPECTED_MARKET, marketArea);
            } else if (marketArea == naftaAreaId) {
                processNaftaUrl();
            } else if (marketArea == apacAreaId) {
                processApacUrl();
            } else {
                mUrl = serverUrlExtendedPrefix() + marketUrlPart + serverUrlPostfix;
                MLog.d(ECU_ONLINE_SERVICE_FUNCTION_ID, MARKET_AREA_ID, marketArea, mUrl);
            }
        }
        return mUrl;
    }

    private String formGetRequestPath(int marketArea) {
        String retVal = getRequestPathDefault;
        if (marketArea == naftaAreaId && isNaftaSxmServersUsageRequested()) {
            retVal = getRequestPathMp;
        }
        return retVal;
    }

    private String formPostRequestPathPrefix(int marketArea) {
        String retVal = postRequestPrefixPathDefault;
        if (marketArea == naftaAreaId && isNaftaSxmServersUsageRequested()) {
            retVal = postRequestPrefixPathMp;
        }
        return retVal;
    }

    @Override
    public URL formGetRequestUrl(String serialNumber) throws MalformedURLException {
        URL retVal = null;
        int marketArea = mFeatureSetServiceWrapper.getMarketArea();
        String serverUrl = formServerUrl(marketArea);
        if (serverUrl != null) {
            retVal = new URL(serverUrl + formGetRequestPath(marketArea) + serialNumber);
        }
        return retVal;
    }

    @Override
    public URL formPostRequestUrl(String serialNumber, String errorId)
            throws MalformedURLException {
        URL retVal = null;
        int marketArea = mFeatureSetServiceWrapper.getMarketArea();
        String serverUrl = formServerUrl(marketArea);
        if (serverUrl != null) {
            // Chapter 5.1.3.3 of the document CS.00183 aka
            // "Global Service Delivery Platform Certificate RESTful API"
            // + CACAQ-13648
            retVal =
                    new URL(
                            serverUrl
                                    + formPostRequestPathPrefix(marketArea)
                                    + serialNumber
                                    + postRequestSuffixPathCommon
                                    + errorId);
        }
        return retVal;
    }
}
