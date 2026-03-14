/**
 * @file NavInfoManager.java
 * @brief NavInfoManager class collect and manage
 * data of Navigation Info.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Devaraju B S
 */

package com.mitsubishielectric.ahu.app.engmode.data.navinfo;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.engmode.common.components.EngModeProperty;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.app.engmode.data.constant.EngModeServiceConstants;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeListItem;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModePropertyPool;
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
     * Instance of MapVersion
     */
    private String mMapVersion = EngModeHmiConstants.ENGMODE_DEFAULT_VALUE;

    /**
     * Instance of EngModePropertyPool.
     */
    private EngModePropertyPool mEngModePropertyPool;

    /**
     * Instance of EngModeProperty.
     */
    private EngModeProperty mChangedEngModeId;

    /**
     * Member variable to hold the instance of VehicleCfgManager.
     */
    private VehicleCfgManager mVehicleCfgManager;

    /**
     * Member variable to hold the proxi value of NAV PRESENCE
     */
    private VCByte mNavPresence = new VCByte();


    /**
     * Instance of NavInfoService.
     */
    private INavInfoService mINavInfoService = null;

    private INavInfoListener mCallback = new INavInfoListener.Stub() {
        @Override
        public void onMapVersionAvailable(String mapVersion) throws RemoteException {
            mLogUtility.debug(EngModeLogIds.ENG_MODE_NAV_INFO_MAP_VER,
                    mapVersion);
            mMapVersion = mapVersion;
            updateData(EngModeHmiConstants.EngModeMainList.MAP_DATA_BASE_VERSION, mMapVersion);
        }
    };

    /**
     * @brief Default constructor
     */
    private NavInfoManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
        mEngModePropertyPool = EngModePropertyPool.getInstance();

        //Get all observable properties for EngMode front
        if (mEngModePropertyPool != null) {
            mChangedEngModeId = mEngModePropertyPool.getObservable(EngModeHmiConstants
                    .EngModePropertyId.ENG_MODE_CHANGED_ID);
        } else {
            mLogUtility.info(EngModeLogIds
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
        mVehicleCfgManager.getByte(EngModeServiceConstants.VehicleConfigProxy
                .PROXI_NAV_PRESENCE, mNavPresence);
        int navProxiValue = mNavPresence.value;
        mLogUtility.debug(EngModeLogIds.ENG_MODE_NAV_PROXY_PRESENCE, navProxiValue + "Nav Presence");
        if ((mINavInfoService == null) && (navProxiValue == EngModeHmiConstants.PROXI_PRESENCE)) {
            Intent serviceIntent = new Intent()
                    .setComponent(new ComponentName(
                            "com.tomtom.r1navapp",
                            "com.tomtom.r1vehicleadapter.NavInfoService"));
            if (context.bindService(serviceIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                mLogUtility.debug(EngModeLogIds.ENG_MODE_NAV_INFO_SERVICE_BINDING_SUCCESSFUL,
                        "Service binding successful");
            } else {
                mLogUtility.debug(EngModeLogIds.ENG_MODE_NAV_INFO_SERVICE_BINDING_FAILED,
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
            mLogUtility.debug(EngModeLogIds.ENG_MODE_NAV_INFO_LIST_REGISTER);

        } catch (RemoteException e) {
            TraceLog.exceptionLog("INavInfoService registerListener: RemoteException", e);
            mLogUtility.debug(EngModeLogIds.ENG_MODE_NAV_INFO_LIST_REG_EX,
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
                mLogUtility.debug(EngModeLogIds.ENG_MODE_NAV_INFO_LIST_UN_REG_EX,
                        "RemoteException " + e.getMessage());
            }
            mINavInfoService = null;
            context.unbindService(this);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief method to update Data to the property pool.
     */
    private void updateData(int propertyId, String propertyValue) {
        List<EngModeListItem> detailList = mEngModePropertyPool
                .getEngModeDetailList();
        boolean isIdFound = false;
        for (int i = 0; i < detailList.size(); i++) {
            if (detailList.get(i).getPropertyId() == propertyId) {
                detailList.get(i).setPropertyValue(propertyValue);
                isIdFound = true;
                break;
            }
        }
        if (isIdFound) {
            mEngModePropertyPool.setEngModeDetailList(detailList);
            mChangedEngModeId.setPropertyData(propertyId);
        }
    }
}
