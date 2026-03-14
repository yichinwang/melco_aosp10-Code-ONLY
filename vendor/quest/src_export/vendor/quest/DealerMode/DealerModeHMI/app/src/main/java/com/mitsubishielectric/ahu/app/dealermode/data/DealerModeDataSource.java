/**
 * @file        DealerModeDataSource.java
 * @brief       DealerModeDataSource contains all the data related to DealerMode mode.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.data;

import android.content.Context;
import android.os.Build;

import androidx.fragment.app.FragmentActivity;

import com.mitsubishielectric.ahu.app.dealermode.common.components.Util;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.app.dealermode.data.cms.ConnectivityInterfaceServiceManager;
import com.mitsubishielectric.ahu.app.dealermode.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.app.dealermode.data.constant.VehicleServiceConstants;
import com.mitsubishielectric.ahu.app.dealermode.data.navinfo.NavInfoManager;
import com.mitsubishielectric.ahu.app.dealermode.data.sam.SamManager;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModeListItem;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.IDealerModeData;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.IDealerModelNotify;
import com.mitsubishielectric.ahu.app.dealermode.ecucert.EcucertManager;
import com.mitsubishielectric.ahu.app.dealermode.siriusxm.SiriusxmServiceInterfaceManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.lib.dealermodeserviceinterface.DealerModeServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ModuleVersionInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @brief DealerModeDataSource contains all the data related to dealer mode mode.
 */
public class DealerModeDataSource implements IDealerModeData {

    /**
     * Instance of DealerModeDataSource class.
     */
    private static DealerModeDataSource sInstance = null;

    /**
     * Instance of Cyclic Log
     */
    private static LogUtility sLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);

    /**
     * ArrayList object of DealerModeListItem for detail list
     */
    private ArrayList<DealerModeListItem> mDealerModeDetailsList = new ArrayList<>();

    /**
     * Member variable to hold the value of HW Part Number
     */
    private String mPartNumber = DealerModeHmiConstants.DEALER_MODE_DEFAULT_VALUE;

    /**
     * Member variable to hold the value of Serial Number
     */
    private String mSerialNum = DealerModeHmiConstants.DEALER_MODE_DEFAULT_VALUE;

    /**
     * Member variable to hold the value of EQ Version
     */
    private String mEqVersion = DealerModeHmiConstants.DEALER_MODE_DEFAULT_VALUE;

    /**
     * Member variable to hold the value of Software Version Number
     */
    private String mSoftwareVersionNumber = DealerModeHmiConstants.DEALER_MODE_DEFAULT_VALUE;

    /**
     * Instance of DealerMode  Model notify interface.
     */
    private IDealerModelNotify mDealerModeModelNotify = null;

    /**
     * Instance of SiriusxmServiceInterfaceManager.
     */
    private SiriusxmServiceInterfaceManager mSiriusxmServiceInterfaceManager;

    /**
     * Member variable to hold the instance of VehicleCfgManager.
     */
    private VehicleCfgManager mVehicleCfgManager;

    /**
     * Member variable to hold the instance of NavInfoManager.
     */
    private NavInfoManager mNavInfoManager;

    /**
     * Instance variable for EcucertManager.
     */
    private EcucertManager mEcucertManager;

    private Util mUtil = new Util();

    /**
     * Member variable to hold the proxi value of SDAR Presence
     */
    private VCByte mSdarPresence = new VCByte();

    private Map<Integer, String> mSdarValues;


    /**
     * @brief Constructor for DealerModeDataSource class.
     */
    public DealerModeDataSource() {
        TraceLog.entryLog();
        mSiriusxmServiceInterfaceManager = SiriusxmServiceInterfaceManager.getInstance();
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        mNavInfoManager = NavInfoManager.getInstance();
        mEcucertManager = EcucertManager.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get dealer mode sadr info list.
     * @return ArrayList : DealerModeListItem.
     */
    private ArrayList<DealerModeListItem> getSadrInfo() {
        TraceLog.entryLog();
        String hardwareVersion;
        String firmwareVersion;
        String radioId;
        int proxiPresenceValue;
        mVehicleCfgManager.getSdarProxiValue(mSdarPresence);
        proxiPresenceValue = mSdarPresence.value;
        sLogerInstance.info(DealerModeLogIds
                .DEALER_MODE_SDAR_PROXY_PRESENCE_VALUES, proxiPresenceValue);
        mSdarValues = mSiriusxmServiceInterfaceManager.getSdarValueMap(proxiPresenceValue);
        if (proxiPresenceValue == DealerModeHmiConstants.PROXI_PRESENCE
                || proxiPresenceValue == DealerModeHmiConstants.PROXI_PRESENCE_2) {
            mSiriusxmServiceInterfaceManager.startEngMode();
            ModuleVersionInfo moduleVersionInfo = mSiriusxmServiceInterfaceManager.getModuleVersionInfo();
            if (moduleVersionInfo != null) {
                hardwareVersion = moduleVersionInfo.getModHwRev();
                firmwareVersion = moduleVersionInfo.getModSwRev();
                sLogerInstance.info(DealerModeLogIds.DEALER_MODE_SERVICE_MODULE_SDAR_INFO_VALUES,
                        hardwareVersion + "and" + firmwareVersion);

                if (hardwareVersion == null || hardwareVersion.isEmpty()) {
                    hardwareVersion = DealerModeHmiConstants.DEALER_MODE_DEFAULT_VALUE;
                }
                if (firmwareVersion == null || firmwareVersion.isEmpty()) {
                    firmwareVersion = DealerModeHmiConstants.DEALER_MODE_DEFAULT_VALUE;
                }
            } else {
                hardwareVersion = DealerModeHmiConstants.DEALER_MODE_DEFAULT_VALUE;
                firmwareVersion = DealerModeHmiConstants.DEALER_MODE_DEFAULT_VALUE;
                sLogerInstance.info(DealerModeLogIds.DEALER_MODE_SERVICE_MODULE_VERSION_INFO_INSTANCE_NULL);
            }
            radioId = mSiriusxmServiceInterfaceManager.getRadioId();
        } else {
            hardwareVersion = DealerModeHmiConstants.DEALER_MODE_NOT_PRESENT_VALUE;
            firmwareVersion = DealerModeHmiConstants.DEALER_MODE_NOT_PRESENT_VALUE;
            radioId = DealerModeHmiConstants.DEALER_MODE_NOT_PRESENT_VALUE;

        }

        ArrayList<DealerModeListItem> dealerModeDetailsList = new ArrayList<>();
        DealerModeListItem dealerModeListItem;
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants.DealerModeMainList.SDAR_HARDWARE_VER_X40,
                DealerModeHmiConstants.DealerModeMainList.SYSTEM_INFO_SDAR_INFORMATION,
                hardwareVersion,
                DealerModeHmiConstants.Units.INVALID);
        dealerModeDetailsList.add(dealerModeListItem);

        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants.DealerModeMainList.SDAR_FIRMWARE_VER_X40,
                DealerModeHmiConstants.DealerModeMainList.SYSTEM_INFO_SDAR_INFORMATION,
                firmwareVersion,
                DealerModeHmiConstants.Units.INVALID);
        dealerModeDetailsList.add(dealerModeListItem);

        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants.DealerModeMainList.SDAR_COP_FIRMWARE_VER_X28,
                DealerModeHmiConstants.DealerModeMainList.SYSTEM_INFO_SDAR_INFORMATION,
                mSdarValues.get(DealerModeHmiConstants.DealerModeMainList.SDAR_COP_FIRMWARE_VER_X28),
                DealerModeHmiConstants.Units.INVALID);
        dealerModeDetailsList.add(dealerModeListItem);

        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants.DealerModeMainList.SDAR_CAP_FIRMWARE_VER_X28,
                DealerModeHmiConstants.DealerModeMainList.SYSTEM_INFO_SDAR_INFORMATION,
                mSdarValues.get(DealerModeHmiConstants.DealerModeMainList.SDAR_CAP_FIRMWARE_VER_X28),
                DealerModeHmiConstants.Units.INVALID);
        dealerModeDetailsList.add(dealerModeListItem);

        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants.DealerModeMainList.SDAR_INFO_AU_TR_DATA,
                DealerModeHmiConstants.DealerModeMainList.SYSTEM_INFO_SDAR_INFORMATION,
                radioId, DealerModeHmiConstants.Units.INVALID);
        dealerModeDetailsList.add(dealerModeListItem);


        return dealerModeDetailsList;
    }

    /**
     * @brief Method to get dealer mode settings list.
     * @return ArrayList : DealerModeListItem.
     */
    private ArrayList<DealerModeListItem> getDealerModeSettings() {
        TraceLog.entryLog();
        ArrayList dealerModeDetailsList = new ArrayList<>();
        DealerModeListItem dealerModeListItem;

        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants.DealerModeMainList
                .SETTINGS_USERDATA, null);

        dealerModeDetailsList.add(dealerModeListItem);
        TraceLog.exitLog();
        return dealerModeDetailsList;
    }

    /**
     * @brief Method to get dealer mode sw information list.
     * @return ArrayList : DealerModeListItem.
     */
    private ArrayList<DealerModeListItem> getDealerModeSystemInformation(Context context) {
        TraceLog.entryLog();
        ArrayList dealerModeDetailsList = new ArrayList<>();
        DealerModeListItem dealerModeListItem;
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SYSTEM_INFO_RADIO_PART_INFORMATION, null);
        dealerModeDetailsList.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SYSTEM_INFO_SDAR_INFORMATION, null);
        dealerModeDetailsList.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants.DealerModeMainList
                .SWINFO_SWVERSION_FLASH_LOADER, getFlashLoaderVersion());
        dealerModeDetailsList.add(dealerModeListItem);
        TraceLog.exitLog();
        VCByte navPresence = new VCByte();
        mVehicleCfgManager.getByte(VehicleServiceConstants.PROXI_NAV_PRESENCE, navPresence);
        int navProxiValue = navPresence.value;
        sLogerInstance.info(DealerModeLogIds.DEALER_MODE_NAV_PROXY_PRESENCE_VALUES, navProxiValue);
        if (navProxiValue == DealerModeHmiConstants.PROXI_PRESENCE) {
            mNavInfoManager.bindNavInfoService(context);
            dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants.DealerModeMainList
                    .MAP_DATA_BASE_VERSION, mNavInfoManager.getMapVersion());
            dealerModeDetailsList.add(dealerModeListItem);
        }
        return dealerModeDetailsList;
    }

    /**
     * @brief Method to get dealer mode hw information list.
     * @return ArrayList : DealerModeListItem.
     */
    private ArrayList<DealerModeListItem> getDealerModeRadioPartInformation() {
        TraceLog.entryLog();
        ArrayList<DealerModeListItem> dealerModeDetailsList = new ArrayList<>();
        DealerModeListItem dealerModeListItem;

        dealerModeListItem = new DealerModeListItem(
                DealerModeHmiConstants.DealerModeMainList.HWINFO_HU_HARDWARE_PART_NUMBER,
                mPartNumber);
        dealerModeDetailsList.add(dealerModeListItem);

        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants.DealerModeMainList
                .HWINFO_HU_SOFTWARE_VERSION_NUMBER, mSoftwareVersionNumber);
        dealerModeDetailsList.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(
                DealerModeHmiConstants.DealerModeMainList.HWINFO_HU_SERIAL_NUMBER, mSerialNum);
        dealerModeDetailsList.add(dealerModeListItem);

        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants.DealerModeMainList
                .HWINFO_HU_EQ_VERSION, mEqVersion);
        dealerModeDetailsList.add(dealerModeListItem);

        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants.DealerModeMainList
                .HWINFO_HU_ANDROID_VERSION, getAndroidVersion());

        dealerModeDetailsList.add(dealerModeListItem);

        String securitySerialNo = getSecuritySerialNo();
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants.DealerModeMainList
                .HW_SECURITY_SERIAL_NUMBER, securitySerialNo);

        dealerModeDetailsList.add(dealerModeListItem);

        VCString vcCodepEcuPn = new VCString();
        mVehicleCfgManager.getString(VehicleServiceConstants.PROXI_CODEP_ECU_PN, vcCodepEcuPn);
        String codepEcuPn = vcCodepEcuPn.value;
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants.DealerModeMainList
                .CODEP_ECU_PN, codepEcuPn);
        dealerModeDetailsList.add(dealerModeListItem);

        VCString vcCodepSwPn = new VCString();
        mVehicleCfgManager.getString(VehicleServiceConstants.PROXI_CODEP_SW_PN, vcCodepSwPn);
        String codepSwPn = vcCodepSwPn.value;
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants.DealerModeMainList
                .CODEP_SW_PN, codepSwPn);
        dealerModeDetailsList.add(dealerModeListItem);

        VCString vcEbomEcuPn = new VCString();
        mVehicleCfgManager.getString(VehicleServiceConstants.PROXI_EBOM_ECU_PN, vcEbomEcuPn);
        String ebomEcuPn = vcEbomEcuPn.value;
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants.DealerModeMainList
                .EBOM_ECU_PN, ebomEcuPn);
        dealerModeDetailsList.add(dealerModeListItem);

        VCString vcEbomSwPn = new VCString();
        mVehicleCfgManager.getString(VehicleServiceConstants.PROXI_EBOM_SW_PN, vcEbomSwPn);
        String ebomSwn = vcEbomSwPn.value;
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants.DealerModeMainList
                .EBOM_SW_PN, ebomSwn);
        dealerModeDetailsList.add(dealerModeListItem);

        sLogerInstance.info(DealerModeLogIds.DEALER_MODE_CODEP_AND_EBOM_PARTS_NUMBER_STR_VALUES, "codepEcuPn : "
                + codepEcuPn + " codepSwPn : " + codepSwPn + " ebomEcuPn : " + ebomEcuPn + " ebomSwn : " + ebomSwn);

        TraceLog.exitLog();
        return dealerModeDetailsList;
    }

    /**
     * @brief Method to get dealer mode main list.
     * @return ArrayList : DealerModeListItem.
     */
    @Override
    public ArrayList<DealerModeListItem> getDealerModeMainList() {
        TraceLog.entryLog();
        ArrayList dealerModeLists = new ArrayList<>();
        DealerModeListItem dealerModeListItems;
        dealerModeListItems = new DealerModeListItem(
                DealerModeHmiConstants.DealerModeMainList.SYSTEM_INFORMATION, null);
        dealerModeLists.add(dealerModeListItems);
        dealerModeListItems = new DealerModeListItem(
                DealerModeHmiConstants.DealerModeMainList.SETTINGS_USERDATA_COPY_USER_DATA,
                null);
        dealerModeLists.add(dealerModeListItems);
        dealerModeListItems = new DealerModeListItem(
                DealerModeHmiConstants.DealerModeMainList.SETTINGS_USERDATA_RESTORE_USER_DATA,
                null);
        dealerModeLists.add(dealerModeListItems);
        dealerModeListItems = new DealerModeListItem(DealerModeHmiConstants.DealerModeMainList
                .SETTINGS_USERDATA_DOWNLOAD_EQ_SETTINGS, null);
        dealerModeLists.add(dealerModeListItems);
        SamManager mSamManager = SamManager.getInstance();
        int status = mSamManager.getSamStatus();
        if (status ==  DealerModeServiceInterfaceConstants.SamStatus.PRESENT) {
            dealerModeListItems = new DealerModeListItem(DealerModeHmiConstants.DealerModeMainList
                    .SUPPLIER_SPECIFIC, null);
            dealerModeLists.add(dealerModeListItems);
        }
        dealerModeListItems = new DealerModeListItem(DealerModeHmiConstants.DealerModeMainList
                .ECU_ID_CERTIFICATE_MANAGEMENT, null);
        dealerModeLists.add(dealerModeListItems);

        TraceLog.exitLog();
        return dealerModeLists;
    }

    /**
     * @brief Method to get dealer mode detail list.
     * @return ArrayList : DealerModeListItem.
     */
    @Override
    public ArrayList<DealerModeListItem> getDealerModeDetailList(int propertyId, FragmentActivity mContext) {
        TraceLog.entryLog();
        ArrayList<DealerModeListItem> dealerModeDetailsList;

        switch (propertyId) {
            case DealerModeHmiConstants.DealerModeMainList.SYSTEM_INFORMATION:
                dealerModeDetailsList = getDealerModeSystemInformation(mContext);
                break;
            case DealerModeHmiConstants.DealerModeMainList.SYSTEM_INFO_RADIO_PART_INFORMATION:
                dealerModeDetailsList = getDealerModeRadioPartInformation();
                break;
            case DealerModeHmiConstants.DealerModeMainList.SETTINGS:
                dealerModeDetailsList = getDealerModeSettings();
                break;
            case DealerModeHmiConstants.DealerModeMainList.SYSTEM_INFO_SDAR_INFORMATION:
                dealerModeDetailsList = getSadrInfo();
                break;
            case DealerModeHmiConstants.DealerModeMainList.SUPPLIER_SPECIFIC:
                dealerModeDetailsList = getSupplierSpecific();
                break;
            case DealerModeHmiConstants.DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING:
                dealerModeDetailsList = getWifiChannelSettings(mContext);
                break;
            case DealerModeHmiConstants.DealerModeMainList.ECU_ID_CERTIFICATE_MANAGEMENT:
                dealerModeDetailsList = getEcuIdCertificateList();
                break;

            default:
                dealerModeDetailsList = null;
                break;
        }
        TraceLog.exitLog();
        return dealerModeDetailsList;
    }

    /**
     * @brief Method to get dealer mode detail ECU ID Certificate list.
     * @return ArrayList : DealerModeListItem.
     */
    private ArrayList<DealerModeListItem> getEcuIdCertificateList() {
        TraceLog.entryLog();
        ArrayList<DealerModeListItem> dealerModeDetailsList = new ArrayList<>();
        DealerModeListItem dealerModeListItem;
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.EXPORT_ECU_ID_CER_TO_USB, null);
        dealerModeDetailsList.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.IMPORT_ECU_ID_CER_FROM_USB, null);
        dealerModeDetailsList.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.DOWNLOAD_ECU_ID_CER_FROM_SERVER, null);
        dealerModeDetailsList.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.ECU_ID_CER_STATUS, mEcucertManager.getEcuCertStatus());
        dealerModeDetailsList.add(dealerModeListItem);
        return dealerModeDetailsList;
    }



    private ArrayList<DealerModeListItem> getWifiChannelSettings(Context context) {
        /**
         * Instance of IUtil class.
         */
        TraceLog.entryLog();
        List<DealerModeListItem> dealerModeDetailsList = new ArrayList<>();
        DealerModeListItem dealerModeListItem;
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_1, "0");
        dealerModeDetailsList.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_6, "0");
        dealerModeDetailsList.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_11, "0");
        dealerModeDetailsList.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_36, "0");
        dealerModeDetailsList.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_40, "0");
        dealerModeDetailsList.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_44, "0");
        dealerModeDetailsList.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_48, "0");
        dealerModeDetailsList.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_149, "0");
        dealerModeDetailsList.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_153, "0");
        dealerModeDetailsList.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_157, "0");
        dealerModeDetailsList.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_161, "0");
        dealerModeDetailsList.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_165, "0");
        dealerModeDetailsList.add(dealerModeListItem);

        ArrayList<DealerModeListItem> wifiUpdatedList = new ArrayList<>();
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_DEFAULT, "0");
        wifiUpdatedList.add(dealerModeListItem);

        for (int i = 0; i < dealerModeDetailsList.size(); i++) {
            String value = context.getResources().getString(mUtil.propertyToString(dealerModeDetailsList.get(i)
                    .getPropertyId()));
            if (ConnectivityInterfaceServiceManager.getInstance().isCommon(Integer.valueOf(value))) {
                wifiUpdatedList.add(dealerModeDetailsList.get(i));
            }
        }
        String channel = ConnectivityInterfaceServiceManager.getInstance()
                .getSelectedChannel(context.getApplicationContext());
        return enableSelectedChannels(wifiUpdatedList, channel, context);
    }

    private ArrayList<DealerModeListItem> enableSelectedChannels(
            ArrayList<DealerModeListItem> channelListItems, String channelSelected, Context context) {
        if (channelSelected.equals(DealerModeHmiConstants.DEFAULT_KEY)) {
            channelListItems.get(0).setPropertyValue(String.valueOf(DealerModeHmiConstants
                    .ToggleSelection.CHECKED));
        } else {
            for (int listIndex = 0; listIndex < channelListItems.size(); listIndex++) {
                if (listIndex == 0 && channelSelected.equals(DealerModeHmiConstants.DEFAULT_CHANNEL)) {
                    channelListItems.get(listIndex).setPropertyValue(String.valueOf(DealerModeHmiConstants
                            .ToggleSelection.CHECKED));
                } else {
                    if (context.getResources().getString(mUtil.propertyToString(channelListItems.get(listIndex)
                            .getPropertyId())).equals(channelSelected)) {
                        channelListItems.get(listIndex).setPropertyValue(String.valueOf(DealerModeHmiConstants
                                .ToggleSelection.CHECKED));
                    }
                }
            }
        }
        return channelListItems;
    }


    private ArrayList<DealerModeListItem> getSupplierSpecific() {
        TraceLog.entryLog();
        ArrayList dealerModeDetailsList = new ArrayList<>();
        DealerModeListItem dealerModeListItem;
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants.DealerModeMainList
                .SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING,
                DealerModeHmiConstants.DEALER_MODE_VALUE_NOT_AVAILABLE);
        dealerModeDetailsList.add(dealerModeListItem);
        TraceLog.exitLog();
        return dealerModeDetailsList;
    }

    /**
     * @brief Method to get android version.
     * @return String : android version.
     */
    private String getAndroidVersion() {
        TraceLog.entryLog();
        String androidVersion = Build.VERSION.RELEASE;
        TraceLog.exitLog();
        return androidVersion;
    }

    /**
     * @brief Method to get Flash_Loader version.
     * @return String : Flash Loader version.
     */
    private String getFlashLoaderVersion() {
        TraceLog.entryLog();
        String flashLoaderVersion = Build.BOOTLOADER;
        if (flashLoaderVersion == null) {
            flashLoaderVersion = DealerModeHmiConstants.DEALER_MODE_DEFAULT_VALUE;
        }
        TraceLog.exitLog();
        return flashLoaderVersion;
    }

    /**
     * @brief Method to set huPartNumber.
     * @param huPartNumber : huPartNumber Value
     */
    public void setHuPartNumber(String huPartNumber) {
        TraceLog.entryLog();
        if (huPartNumber != null) {
            sLogerInstance.debug(DealerModeLogIds.DEALER_MODE_SET_HU_PART_NUM, huPartNumber);
            if (huPartNumber.equals(DealerModeServiceInterfaceConstants.INVALID_VALUE)) {
                this.mPartNumber = DealerModeHmiConstants.DEALER_MODE_DEFAULT_VALUE;
            } else {
                this.mPartNumber = huPartNumber;
            }
        } else {
            sLogerInstance.debug(DealerModeLogIds.DEALER_MODE_SET_HU_PART_NUM_NULL);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Serial Number.
     * @param serialNum : SerialNum Value
     */
    public void setSerialNum(String serialNum) {
        TraceLog.entryLog();
        if (serialNum != null) {
            sLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DATA_SET_SERIAL_NUM, serialNum);
            if (serialNum.equals(DealerModeServiceInterfaceConstants.INVALID_VALUE)) {
                this.mSerialNum = DealerModeHmiConstants.DEALER_MODE_DEFAULT_VALUE;
            } else {
                this.mSerialNum = serialNum;
            }
        } else {
            sLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DATA_SERIAL_NUM_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set EQ Version.
     * @param eqVersion : eqVersion Value
     */
    public void setEqVersion(String eqVersion) {
        TraceLog.entryLog();
        if (eqVersion != null) {
            sLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DATA_SET_EQ_VER, eqVersion);
            if (eqVersion.equals(DealerModeServiceInterfaceConstants.INVALID_VALUE)) {
                this.mEqVersion = DealerModeHmiConstants.DEALER_MODE_DEFAULT_VALUE;
            } else {
                this.mEqVersion = eqVersion;
            }
        } else {
            sLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DATA_EQ_VER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Software version Number.
     * @param softwareVersionNumber : Software version Number Value
     */
    public void setSoftwareVersionNumber(String softwareVersionNumber) {
        TraceLog.entryLog();
        if (softwareVersionNumber != null) {
            this.mSoftwareVersionNumber = softwareVersionNumber;
        } else {
            sLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DATA_SOFTWARE_VER_NUM_NULL);
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Method to set AM Signal Strength.
     * @param kind : propertyId
     * @param value : propertyValue
     */
    public void setDealerModeStatus(int kind, String value) {
        TraceLog.entryLog();
        for (int i = 0; i < mDealerModeDetailsList.size(); i++) {
            if (mDealerModeDetailsList.get(i).getPropertyId() == kind) {
                mDealerModeDetailsList.get(i).setPropertyValue(value);
                break;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Get instance of DealerModeDataSource Stub
     * @return DealerModeDataSource instance
     */
    public static DealerModeDataSource getInstance() {
        TraceLog.entryLog();
        DealerModeDataSource localInstance = sInstance;
        if (localInstance == null) {
            synchronized (DealerModeDataSource.class) {
                localInstance = sInstance;
                if (localInstance == null) {
                    sInstance = localInstance = new DealerModeDataSource();
                }
            }
        } else {
            sLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DATA_SOURCE_INSTANCE_NOT_NULL);
        }

        TraceLog.exitLog();
        return localInstance;
    }

    /**
     * @brief Method to be invoked when DealerMode Service is connected.
     */
    @Override
    public void onDealerModeServiceConnected() {
        TraceLog.entryLog();
        mDealerModeModelNotify.onDealerModeServiceConnected();
        TraceLog.exitLog();
    }



    /**
     * @brief Method for adding Presenter Listener.
     * @param presenterListener : Object of IDealerModelNotify.
     */
    public void addPresenterListener(IDealerModelNotify presenterListener) {
        TraceLog.entryLog();
        mDealerModeModelNotify = presenterListener;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Security Serial Number.
     * @return List of String : Security Serial Number.
     */
    private String getSecuritySerialNo() {
        TraceLog.entryLog();
        String seqSerialNo = DealerModeHmiConstants.DEALER_MODE_DEFAULT_VALUE;
        File serialFile = new File(DealerModeHmiConstants.SECURITY_SERIAL_FILE_PATH);
        StringBuilder stringBuilder = new StringBuilder();
        int ret;

        if (serialFile.exists()) {
            try (InputStream inputStream = new FileInputStream(serialFile)) {
                byte[] readBuff = new byte[255];
                while ((ret = inputStream.read(readBuff, 0, 255)) != -1) {
                    String string = new String(readBuff, 0, ret);
                    stringBuilder.append(string);
                }
                if (stringBuilder.length() != 0) {
                    seqSerialNo = stringBuilder.toString();
                    sLogerInstance.debug(DealerModeLogIds.DEALER_MODE_SECURITY_SERIAL_FILE_DATA, seqSerialNo);

                } else {
                    sLogerInstance.debug(DealerModeLogIds.DEALER_MODE_SECURITY_SERIAL_FILE_EMPTY_DATA);
                }
            } catch (IOException e) {
                sLogerInstance.debug(DealerModeLogIds.DEALER_MODE_SECURITY_SERIAL_FILE_READ_IO_EXCEPTION,
                        e.getMessage());
                TraceLog.exceptionLog("Security file read error : ", e);
            }
        } else {
            sLogerInstance.debug(DealerModeLogIds.DEALER_MODE_SECURITY_SERIAL_FILE_NOT_FOUND);
        }

        TraceLog.exitLog();
        return seqSerialNo;
    }
}
