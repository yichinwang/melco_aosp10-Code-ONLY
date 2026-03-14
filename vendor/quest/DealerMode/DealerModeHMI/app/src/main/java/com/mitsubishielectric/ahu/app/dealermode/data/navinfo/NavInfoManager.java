/**
 * @file NavInfoManager.java
 * @brief NavInfoManager class collect and manage
 * data of Navigation Info.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.data.navinfo;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.dealermode.common.components.DealerModeProperty;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.app.dealermode.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.app.dealermode.data.constant.VehicleServiceConstants;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModeListItem;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModePropertyPool;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.tomtom.navinfo.INavInfoListener;
import com.tomtom.navinfo.INavInfoService;

import java.util.List;

/**
 * @brief NavInfoManager class collect and manage data of Navigation Info.
 */
public class NavInfoManager implements ServiceConnection {

    /**
     * Member variable for keeping the instance of NavInfoManager
     */
    private static NavInfoManager sNavInfoManager;

    /**
     * Instance of Cyclic Log
     */
    private final LogUtility mLogUtility;

    /**
     * Instance of DealerModePropertyPool.
     */
    private DealerModePropertyPool mDealerModePropertyPool;

    /**
     * Instance of DealerModeProperty.
     */
    private DealerModeProperty mChangedDealerModeId;

    /**
     * Instance of MapVersion
     */
    private String mMapVersion = DealerModeHmiConstants.DEALER_MODE_DEFAULT_VALUE;

    private INavInfoService mINavInfoService = null;

    /**
     * Member variable to hold the instance of VehicleCfgManager.
     */
    private VehicleCfgManager mVehicleCfgManager;

    /**
     * Member variable to hold the proxi value of NAV PRESENCE
     */
    private VCByte mNavPresence = new VCByte();

    private INavInfoListener mCallback = new INavInfoListener.Stub() {
        @Override
        public void onMapVersionAvailable(String mapVersion) throws RemoteException {
            mLogUtility.debug(DealerModeLogIds.DEALER_MODE_NAV_INFO_MAP_VER, mapVersion);
            mMapVersion = mapVersion;
            updateData(DealerModeHmiConstants.DealerModeMainList.MAP_DATA_BASE_VERSION, mMapVersion);
        }
    };

    /**
     * @brief Default constructor
     */
    private NavInfoManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
        mDealerModePropertyPool = DealerModePropertyPool.getInstance();

        //Get all observable properties for DealerMode front
        if (mDealerModePropertyPool != null) {
            mChangedDealerModeId = mDealerModePropertyPool.getObservable(DealerModeHmiConstants
                    .DealerModePropertyId.DEALER_MODE_CHANGED_ID);
        } else {
            mLogUtility.info(DealerModeLogIds
                    .NAV_INFO_MANAGER_PROPERTYPOOL_NOT_INITIALIZED);
        }
    }


    /**
     * @brief To get the Instance of NavInfoManager.
     * @return Instance of NavInfoManager.
     */
    public static synchronized NavInfoManager getInstance() {
        if (sNavInfoManager == null) {
            sNavInfoManager = new NavInfoManager();
        }
        return sNavInfoManager;
    }


    /**
     * @brief Method to Bind with nav info service through intent.
     * @param context : Context type.
     */
    public void bindNavInfoService(Context context) {
        TraceLog.entryLog();
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        mVehicleCfgManager.getByte(VehicleServiceConstants.PROXI_NAV_PRESENCE, mNavPresence);
        int navProxiValue = mNavPresence.value;
        mLogUtility.debug(DealerModeLogIds.DEALER_MODE_NAV_PROXY_PRESENCE, navProxiValue + "Nav Presence");
        if ((mINavInfoService == null) && (navProxiValue == DealerModeHmiConstants.PROXI_PRESENCE)) {
            Intent serviceIntent = new Intent()
                    .setComponent(new ComponentName(
                            "com.tomtom.r1navapp",
                            "com.tomtom.r1vehicleadapter.NavInfoService"));
            if (context.bindService(serviceIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                mLogUtility.debug(DealerModeLogIds.DEALER_MODE_NAV_INFO_SERVICE_BINDING_SUCCESSFUL,
                        "Service binding successful");
            } else {
                mLogUtility.debug(DealerModeLogIds.DEALER_MODE_NAV_INFO_SERVICE_BINDING_FAILED,
                        "Service binding failed");
            }
        }

        TraceLog.exitLog();
    }

    @Override
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        mINavInfoService = INavInfoService.Stub.asInterface(iBinder);
        try {
            mINavInfoService.registerListener(mCallback);
            mLogUtility.debug(DealerModeLogIds.DEALER_MODE_NAV_INFO_LIST_REGISTER);

        } catch (RemoteException e) {
            TraceLog.exceptionLog("INavInfoService registerListener: RemoteException", e);
            mLogUtility.debug(DealerModeLogIds.DEALER_MODE_NAV_INFO_LIST_REG_EX,
                    "RemoteException " + e.getMessage());

        }

    }

    @Override
    public void onServiceDisconnected(ComponentName componentName) {
        mINavInfoService = null;
    }

    /**
     * @brief Method to get map version value .
     */
    public String getMapVersion() {
        return mMapVersion;
    }

    /**
     * @brief Method to Unbind NavInfo Service .
     * @param context : Context type.
     */
    public void unBindNavInfoService(Context context) {
        TraceLog.entryLog();
        if (mINavInfoService != null) {
            try {
                mINavInfoService.unregisterListener(mCallback);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("INavInfoService unregisterListener: RemoteException", e);
                mLogUtility.debug(DealerModeLogIds.DEALER_MODE_NAV_INFO_LIST_UN_REG_EX,
                        "RemoteException " + e.getMessage());
            }
            mINavInfoService = null;
            context.unbindService(this);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief method to update Data to the property pool.
     * @param propertyId : property Id
     * @param propertyValue : property Value
     */
    private void updateData(int propertyId, String propertyValue) {
        boolean isIdFound = false;
        List<DealerModeListItem> detailList = mDealerModePropertyPool
                .getDealerModeDetailList();
        for (int i = 0; i < detailList.size(); i++) {
            if (detailList.get(i).getPropertyId() == propertyId) {
                detailList.get(i).setPropertyValue(propertyValue);
                isIdFound = true;
                break;
            }
        }
        if (isIdFound) {
            mDealerModePropertyPool.setDealerModeDetailList(detailList);
            mChangedDealerModeId.setPropertyData(propertyId);
        }
    }
}
