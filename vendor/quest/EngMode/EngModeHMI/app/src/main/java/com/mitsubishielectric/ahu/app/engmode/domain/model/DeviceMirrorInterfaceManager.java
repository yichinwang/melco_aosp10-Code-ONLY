/**
 * @file       DeviceMirrorInterfaceManager.java
 * @brief      DeviceMirrorInterfaceManager This class creates a connection with DeviceMirrorManager
 *             service class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.domain.model;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.engmode.common.components.EngModeProperty;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorListener;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorManager;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief   DeviceMirrorInterfaceManager This class creates a connection with DeviceMirrorManager
 *          service class
 */
public class DeviceMirrorInterfaceManager implements ServiceConnection {

    /**
     * Instance variable for DeviceMirrorInterfaceManager.
     */
    private static DeviceMirrorInterfaceManager sInstance
            = new DeviceMirrorInterfaceManager();
    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Instance of EngModePropertyPool.
     */
    private EngModePropertyPool mEngModePropertyPool;

    /**
     * Instance of EngModeProperty.
     */
    private EngModeProperty mChangedEngModeId;

    /**
     * Instance of DeviceMirrorManager.
     */
    private DeviceMirrorManager mDeviceMirrorManager;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Member variable for service bound check
     */
    private boolean mIsBound = false;

    /**
     * Instance of DeviceMirrorListener.
     */
    private DeviceMirrorListener mDeviceMirrorListener = new DeviceMirrorListener() {

        @Override
        public void onStatusChanged(DeviceMirrorDevice linkDevice, int linkStatus, int errorCode) {
            TraceLog.entryLog();
            String projectionModeStatus;
            if (linkDevice == null) {
                projectionModeStatus = EngModeHmiConstants.NO_CONNECTED_DEVICE;
            } else {
                projectionModeStatus = EngModeHmiConstants.ENGMODE_STATUS_CONNECTED;
            }
            updateData(EngModeHmiConstants.EngModeMainList.PROJECTION_MODE_STATUS,
                    projectionModeStatus);
            TraceLog.exitLog();

        }

        @Override
        public void onVideoFocusStatusChanged(int requestType) {
        }

        @Override
        public void startingSwitchMode(DeviceMirrorDevice device, int mode) {
        }

        @Override
        public void roleSwitchFinished(DeviceMirrorDevice device, boolean result) {
        }

        @Override
        public void startingResetUsbBus(DeviceMirrorDevice device) {
        }

        @Override
        public void resetUsbFinished(DeviceMirrorDevice device) {
        }

        @Override
        public void onDeviceNameUpdated(DeviceMirrorDevice device) {
        }

        @Override
        public void notifyCarLifeProgressChange(int progress) {
        }

        /**
         * @brief method to update Data to the property pool.
         */
        private void updateData(int propertyName, String propertyValue) {
            List<EngModeListItem> detailList = mEngModePropertyPool
                    .getEngModeDetailList();
            for (int i = 0; i < detailList.size(); i++) {
                if (detailList.get(i).getPropertyId() == propertyName) {
                    detailList.get(i).setPropertyValue(propertyValue);
                    break;
                }
            }
            mEngModePropertyPool.setEngModeDetailList(detailList);
            mChangedEngModeId.setPropertyData(propertyName);
        }


    };

    /**
     * @brief Constructor of DeviceMirrorInterfaceManager class.
     */
    private DeviceMirrorInterfaceManager() {
        TraceLog.entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
        mEngModePropertyPool = EngModePropertyPool.getInstance();

        //Get all observable properties for EngMode front
        if (mEngModePropertyPool != null) {
            mChangedEngModeId = mEngModePropertyPool.getObservable(EngModeHmiConstants
                    .EngModePropertyId.ENG_MODE_CHANGED_ID);
        } else {
            mLogerInstance.info(EngModeLogIds
                    .RADIOSERVICE_INTERFACE_MANAGER_PROPERTYPOOL_NOT_INITIALIZED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To get the Instance of DeviceMirrorInterfaceManager.
     * @return Instance of DeviceMirrorInterfaceManager.
     */
    public static DeviceMirrorInterfaceManager getInstance() {
        return sInstance;
    }


    /**
     * @brief Method to get the Status of engmode.
     * @param  engModeMainModel : EngModeMainModel - engModeMainModel
     */
    public void addMainModelNotifyListener(EngModeMainModel engModeMainModel) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Status of engmode.
     * @param  engModeDetailModel : EngModeMainModel - engModeMainModel
     */
    public void addMainDetailNotifyListener(EngModeDetailModel engModeDetailModel) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Bind with device service through intent.
     * @param context : Context type.
     */
    public void bindService(Context context) {
        TraceLog.entryLog();
        if (!mIsBound) {
            mContext = context;
            Intent deviceMirrorIntent = new Intent();
            deviceMirrorIntent.setClassName(EngModeHmiConstants.DEVICE_MIRROR_PACKAGE_NAME,
                    EngModeHmiConstants.DEVICE_MIRROR_SERVICE_NAME);
            deviceMirrorIntent.putExtra(EngModeHmiConstants.ENG_MODE_BINDER_TYPE,
                    EngModeHmiConstants.DEFAULT_BUNDLE_INT_VALUE);
            if (context.bindService(deviceMirrorIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                mIsBound = true;
                mLogerInstance.info(EngModeLogIds
                        .ENG_MODE_DEVICEMIRROR_INTERFACE_MANAGER_SERVICE_BINDING_SUCCESSFUL);
            } else {
                mLogerInstance.info(EngModeLogIds
                        .ENG_MODE_DEVICEMIRROR_INTERFACE_MANAGER_SERVICE_BINDING_FAILED);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method invokes when service is connected.
     * @param name : Component name.
     * @param service : Service object.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        TraceLog.entryLog();
        String componentName = "component_name " + name + "-" + service;
        mLogerInstance.info(EngModeLogIds
                        .ENG_MODE_DEVICEMIRROR_INTERFACE_MANAGER_ONSERVICECONNECTED_COMPONENTNAME_SERVICE,
                componentName);
        if (mIsBound) {
            DeviceMirrorManager.setBinder(service);
            mDeviceMirrorManager = DeviceMirrorManager.getInstance();
            if (mDeviceMirrorManager != null) {
                mDeviceMirrorManager.init(mContext);
                mDeviceMirrorManager.registerListener(mDeviceMirrorListener);
                TraceLog.exitLog();
            }
        }
    }

    /**
     * @brief Method get Projection Mode Software version.
     */
    public String getProjectionModeSwversion() {
        TraceLog.entryLog();
        String swVersion = EngModeHmiConstants.ENGMODE_DEFAULT_VALUE;
        if (mDeviceMirrorManager != null) {
            if (mDeviceMirrorManager.getSoftwareVersion() != null) {
                swVersion = mDeviceMirrorManager.getSoftwareVersion();
                mLogerInstance.info(EngModeLogIds
                        .ENG_MODE_DEVICEMIRROR_INTERFACE_MANAGER_PROJECTIONMODE_SWVERSION, swVersion);
            } else {
                swVersion = EngModeHmiConstants.NO_CONNECTED_DEVICE;
                mLogerInstance.info(EngModeLogIds
                        .ENG_MODE_DEVICEMIRROR_INTERFACE_MANAGER_PROJECTIONMODE_SWVERSION_NULL);
            }
        }
        return swVersion;
    }

    /**
     * @brief Method get Projection Mode Status.
     */
    public String getProjectionModeStatus() {
        TraceLog.entryLog();
        String projectionModeStatus = EngModeHmiConstants.ENGMODE_DEFAULT_VALUE;
        if (mDeviceMirrorManager != null) {
            if (mDeviceMirrorManager.getConnectedDevice() != null) {
                projectionModeStatus = EngModeHmiConstants.ENGMODE_STATUS_CONNECTED;
                mLogerInstance.info(EngModeLogIds
                        .ENG_MODE_DEVICEMIRROR_INTERFACE_MANAGER_PROJECTIONMODESTATUS, projectionModeStatus);
            } else {
                projectionModeStatus = EngModeHmiConstants.NO_CONNECTED_DEVICE;
                mLogerInstance.info(EngModeLogIds
                        .ENG_MODE_DEVICEMIRROR_INTERFACE_MANAGER_PROJECTIONMODESTATUS_NULL);
            }
        }
        return projectionModeStatus;
    }

    /**
     * @brief Method invokes when service is disconnected.
     * @param name : Component Name.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        TraceLog.entryLog();
        mDeviceMirrorManager = null;
        mLogerInstance.debug(EngModeLogIds
                        .ENG_MODE_DEVICEMIRROR_INTERFACE_MANAGER_ONSERVICE_DISCONNECTED);
        TraceLog.exitLog();
    }


    /**
     * @brief Method to set the vehicle proxy byte array.
     * @param context : Context of current Activity/Fragment.
     */
    public void unbindService(Context context) {
        TraceLog.entryLog();
        if (mIsBound) {
            if (mDeviceMirrorManager != null) {
                mDeviceMirrorManager.unregisterListener(mDeviceMirrorListener);
            }
            mDeviceMirrorManager = null;
            context.unbindService(this);
            mIsBound = false;
        }
        TraceLog.exitLog();
    }

}
