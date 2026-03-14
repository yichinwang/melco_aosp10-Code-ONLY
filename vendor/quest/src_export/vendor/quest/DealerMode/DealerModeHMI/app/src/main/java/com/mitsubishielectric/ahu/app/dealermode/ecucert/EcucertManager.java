/**
 * @author Devaraju B S
 * @file EcucertManager.java
 * @brief EcucertManager This class creates a connection with ECUCertDiagServiceManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.app.dealermode.ecucert;

import static com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants.EcucIntValues.INT_FOUR;
import static com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants.EcucIntValues.INT_ONE;
import static com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants.EcucIntValues.INT_THREE;
import static com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants.EcucIntValues.INT_TWO;
import static com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants.EcucIntValues.INT_ZERO;
import static com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants.EcucStringValues.FOUR_VALUE;
import static com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants.EcucStringValues.ONE_VALUE;
import static com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants.EcucStringValues.THREE_VALUE;
import static com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants.EcucStringValues.TWO_VALUE;
import static com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants.EcucStringValues.ZERO_VALUE;

import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.dealermode.common.components.DealerModeProperty;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModeListItem;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModePropertyPool;
import com.mitsubishielectric.ahu.efw.lib.ecucertdealermenumgr.ECUCertDealerMenuServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.ExportDetailErrorCode;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.IOException;
import java.util.List;

/**
 * @brief EcucertManager provides all functionality related to ECUCertDiagServiceManager.
 */
public class EcucertManager {
    /**
     * Instance variable for EcucertManager.
     */
    private static EcucertManager sInstance;

    /**
     * Instance of LogDog
     */
    private LogUtility mLogUtility;

    /**
     * Instance of DealerModePropertyPool.
     */
    private DealerModePropertyPool mDealerModePropertyPool;

    /**
     * Instance of DealerModeProperty.
     */
    private DealerModeProperty mChangedDealerModeId;

    /**
     * Member variable to hold the instance of application context.
     */
    private Context mContext;


    private ECUCertDealerMenuServiceManager mEcuCertDealerMenuManager = null;

    /**
     * @brief Constructor of EcucertManager class.
     */
    private EcucertManager() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
        mDealerModePropertyPool = DealerModePropertyPool.getInstance();
        //Get all observable properties for DealerMode front
        if (mDealerModePropertyPool != null) {
            mChangedDealerModeId = mDealerModePropertyPool.getObservable(DealerModeHmiConstants
                    .DealerModePropertyId.DEALER_MODE_CHANGED_ID);
        } else {
            mLogUtility.info(DealerModeLogIds
                    .ECU_CER_SER_MANAGER_PROPERTYPOOL_NOT_INITIALIZED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To get the Instance of EcucertManager.
     * @return Instance of EcucertManager.
     */
    public static synchronized EcucertManager getInstance() {
        if (sInstance == null) {
            sInstance = new EcucertManager();
        }
        return sInstance;
    }

    /**
     * @param context : instance of Context
     * @brief Method to set application context.
     */
    public void setContext(Context context) {
        this.mContext = context;
    }

    /**
     * @brief Method to get ECUCertStatus.
     * @return ECUCertStatus: ECUCertStatus.
     */
    public String getEcuCertStatus() {
        int intEcuValue = 0;
        String strEcuValues = DealerModeHmiConstants.DEALER_MODE_DEFAULT_VALUE;

        try {
            if (mEcuCertDealerMenuManager != null) {
                intEcuValue = mEcuCertDealerMenuManager.getECUCertStatus();
                mLogUtility.info(DealerModeLogIds.ECU_CER_STATUS_INT_VALUE, intEcuValue);
                strEcuValues = convertEcuValue(intEcuValue);
                mLogUtility.info(DealerModeLogIds.ECU_CER_STATUS_STRING_VALUE, strEcuValues);
            }
        } catch (RemoteException e) {
            mLogUtility.error(DealerModeLogIds.DEALER_MODE_ECUR_REMOTE_EX,
                    e.toString());
        } catch (IOException e) {
            mLogUtility.error(DealerModeLogIds.DEALER_MODE_ECUR_IO_EX,
                    e.toString());
        }
        return strEcuValues;
    }

    /**
     * @brief Method to get ECUCertExportStatus.
     * @return ECUCertStatus: ECUCertExportStatus.
     */
    public ExportDetailErrorCode exportCertificateToUsb() {
        ExportDetailErrorCode exportDetailErrorCode = null;
        try {
            if (mEcuCertDealerMenuManager != null) {
                exportDetailErrorCode = mEcuCertDealerMenuManager.exportCertificate();
                mLogUtility.info(DealerModeLogIds.ECU_EXPORT_CER,
                        String.valueOf(exportDetailErrorCode));
            }
        } catch (RemoteException e) {
            mLogUtility.error(DealerModeLogIds.ECU_EXPORT_CER_EXCEPTION,
                    e.toString());
        }
        return exportDetailErrorCode;
    }

    /**
     * @brief Method to get ECUCertImportStatus.
     * @return ECUCertStatus: ECUCertImportStatus.
     */
    public DetailErrorCode importCertificateFromUsb() {
        DetailErrorCode importDetailErrorCode = null;
        try {
            if (mEcuCertDealerMenuManager != null) {
                importDetailErrorCode = mEcuCertDealerMenuManager.importCertificate();
                mLogUtility.info(DealerModeLogIds.ECU_IMPORT_CER,
                        String.valueOf(importDetailErrorCode));
            }
        } catch (RemoteException e) {
            mLogUtility.error(DealerModeLogIds.ECU_IMPORT_CER_EXCEPTION,
                    e.toString());
        }
        return importDetailErrorCode;
    }

    /**
     * @brief Method to get ECUCertDownloadStatus.
     */
    public DetailErrorCode downloadCertificate() {
        DetailErrorCode detailErrorCodeDownload = null;
        try {
            if (mEcuCertDealerMenuManager != null) {
                detailErrorCodeDownload = mEcuCertDealerMenuManager.startDownloading();
                mLogUtility.info(DealerModeLogIds.ECU_START_DOWNLOAD_CER,
                        String.valueOf(detailErrorCodeDownload));
            }
        } catch (RemoteException e) {
            mLogUtility.error(DealerModeLogIds.ECU_START_DOWNLOAD_CER_EXCEPTION,
                    e.toString());
        }
        return detailErrorCodeDownload;
    }

    /**
     * @brief Method to convert the int ECUCertStatus value to String values.
     * @return ECUCertStatus: ECUCertStatus.
     */
    private String convertEcuValue(int intEcuValue) {
        String returnValue;
        switch (intEcuValue) {
            case INT_ZERO:
                returnValue = ZERO_VALUE;
                break;
            case INT_ONE:
                returnValue = ONE_VALUE;
                break;
            case INT_TWO:
                returnValue = TWO_VALUE;
                break;
            case INT_THREE:
                returnValue = THREE_VALUE;
                break;
            case INT_FOUR:
                returnValue = FOUR_VALUE;
                break;
            default:
                returnValue = DealerModeHmiConstants.DEALER_MODE_DEFAULT_VALUE;

        }
        return returnValue;
    }

    /**
     * @brief method to update Data to the property pool.
     */
    private void updateBitErrorList(String value) {
        List<DealerModeListItem> detailList = mDealerModePropertyPool.getDealerModeDetailList();
        TraceLog.entryLog();
        if (detailList.get(0).getPropertyId() == DealerModeHmiConstants.DealerModeMainList.EXPORT_ECU_ID_CER_TO_USB) {
            for (int i = 0; i < detailList.size(); i++) {
                if (detailList.get(i).getPropertyId()
                        == DealerModeHmiConstants.DealerModeMainList.ECU_ID_CER_STATUS) {
                    detailList.get(i).setPropertyValue(value);
                }
            }
            mDealerModePropertyPool.setDealerModeDetailList(detailList);
            mChangedDealerModeId.setPropertyData(DealerModeHmiConstants.DealerModeMainList.ECU_ID_CER_STATUS);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief  Method to set EcuBinder.
     * @param ecuServiceBinder : Ecu service binder
     */
    public void setEcuBinder(IBinder ecuServiceBinder) {
        if (ecuServiceBinder != null) {
            try {
                mEcuCertDealerMenuManager = null;
                ECUCertDealerMenuServiceManager.setBinder(ecuServiceBinder);
                mEcuCertDealerMenuManager = ECUCertDealerMenuServiceManager.getInstance();
            } catch (NoClassDefFoundError error) {
               mLogUtility.info(DealerModeLogIds.ECUCERTMANAGER_SET_ECU_BINDER_NULL);
            }
            mLogUtility.info(DealerModeLogIds.ECUCERTMANAGER_SET_ECU_BINDER);
        } else {
            mLogUtility.info(DealerModeLogIds.ECUCERTMANAGER_SET_ECU_BINDER_NULL);

        }
    }

    public void unRegisterListener() {
    }

}
