/**
 * @file       EngModeMainModel.java
 * @brief      EngModeMainModel class provides data to replace the view accordingly between
 *             EngModeListFragment and EngModeDetailsFragment.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.domain.model;

import android.content.Context;

import com.mitsubishielectric.ahu.app.engmode.common.components.EngModeProperty;
import com.mitsubishielectric.ahu.app.engmode.common.components.IEngModePropertyObserver;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.data.EngModeDataSource;
import com.mitsubishielectric.ahu.app.engmode.data.fotasettingmanager.FotaSettingManager;
import com.mitsubishielectric.ahu.app.engmode.data.navinfo.NavInfoManager;
//import com.mitsubishielectric.ahu.app.engmode.domain.model.logdog.LogDogServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.engmode.domain.model.siriusxm.SiriusxmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.engmode.external.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.engmode.ism.IsmManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief EngModeMainModel class provides data to replace the view accordingly between
 *         EngModeListFragment and EngModeDetailsFragment.
 */
public class EngModeMainModel implements IEngModePropertyObserver,
        IEngModeMainModel {

    /**
     * Instance variable for BtServiceInterfaceManager.
     */
    private static BtServiceInterfaceManager sBtServiceInterfaceManager
            = BtServiceInterfaceManager.getInstance();

    /**
     * Instance variable for EngModeInterfaceManager.
     */
    private static EngModeInterfaceManager sEngModeInterfaceManager
            = EngModeInterfaceManager.getInstance();

    /**
     * Instance of RadioServiceInterfaceManager
     */
    private static RadioServiceInterfaceManager sRadioServiceInterfaceManager
            = RadioServiceInterfaceManager.getInstance();

    /**
     * Instance variable for DeviceMirrorInterfaceManager.
     */
    private static DeviceMirrorInterfaceManager sDeviceMirrorInterfaceManager
            = DeviceMirrorInterfaceManager.getInstance();
    /**
     * Instance variable for PersonalAcctInterfaceManager.
     */
    private static PersonalAcctInterfaceManager sPersonalAcctInterfaceManager
            = PersonalAcctInterfaceManager.getInstance();

    //private static LogDogServiceInterfaceManager sLogDogServiceManager =
    //LogDogServiceInterfaceManager.getInstance();

    private static SiriusxmServiceInterfaceManager sSiriusxmServiceManager =
            SiriusxmServiceInterfaceManager.getInstance();

    private static FotaSettingManager sFotaSettingManager = FotaSettingManager.getInstance();

    /**
     * Instance variable for NavInfoManager.
     */
    private static NavInfoManager sNavInfoManager = NavInfoManager.getInstance();

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Instance of EngMode property pool.
     */
    private EngModePropertyPool mEngModePropertyPool;

    /**
     * EngMode property denoting EngMode view.
     */
    private EngModeProperty mEngModeMainView;

    /**
     * Instance of EngMode  Model notify interface.
     */
    private IEngModeModelNotify mEngModeModelNotify = null;


    private EngModeDataSource mEngModeDataSource = EngModeDataSource.getInstance();

    /**
     * @brief Constructor of EngModeMainModel class.
     */
    public EngModeMainModel() {
        TraceLog.entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
        sRadioServiceInterfaceManager.addMainModelNotifyListener(EngModeMainModel.this);
        sBtServiceInterfaceManager.addMainModelNotifyListener(EngModeMainModel.this);
        sDeviceMirrorInterfaceManager.addMainModelNotifyListener(EngModeMainModel.this);
        EngModeInterfaceManager.getInstance().addMainModelNotifyListener(EngModeMainModel.this);
        mEngModePropertyPool = EngModePropertyPool.getInstance();

        //Get all observable properties for EngMode View.
        if (mEngModePropertyPool != null) {
            mEngModeMainView = mEngModePropertyPool.getObservable(EngModeHmiConstants
                    .EngModePropertyId.ENG_MODE_VIEW);
        } else {
            mLogerInstance.warn(EngModeLogIds
                            .ENG_MODE_MAIN_MODEL_ENGMODE_PROPERTY_POOL_NOT_INTITIALIZED);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method for adding Presenter Listener.
     * @param presenterListener : Object of IEngModeMainModelNotify.
     */
    public void addPresenterListener(IEngModeModelNotify presenterListener) {
        TraceLog.entryLog();
        if (presenterListener != null) {
            mEngModeModelNotify = presenterListener;
            mEngModeDataSource.addPresenterListener(presenterListener);
        } else {
            mLogerInstance.info(EngModeLogIds.ENG_MODE_MAIN_MODEL_PRESENTER_LISTENER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to start observer.
     */
    public void startObserving() {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_MAIN_MODEL_REGISTER_OBSERVER);
        mEngModeMainView.registerObserver(this);
    }

    /**
     * @brief Method used to stop observer.
     */
    public void stopObserving() {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_MAIN_MODEL_UNREGISTER_OBSERVER);
        mEngModeMainView.unRegisterObserver(this);
    }

    /**
     * @brief Method to get active EngMode view Id.
     * @return int : EngMode ID.
     */
    @Override
    public int getActiveEngModeView() {
        return mEngModeMainView.getPropertyData();
    }

    /**
     * @brief Method used to set active EngMode ViewId.
     */
    @Override
    public void setActiveEngModeId() {
        mEngModeMainView.setPropertyData(EngModeHmiConstants.EngModeViewId
                .ENG_MODE_LIST_VIEW);
    }

    /**
     * @brief Method to notify EngMode property changed.
     * @param propertyType : EngMode property type.
     * @param data : EngMode property value.
     */
    @Override
    public void notifyPropertyChange(int propertyType, int data) {
        TraceLog.entryLog();
        if (data != EngModeHmiConstants.BACK_KEY_PRESS) {
            if (propertyType == mEngModeMainView.getPropertyType()
                    && (data == EngModeHmiConstants.EngModeViewId
                    .ENG_MODE_LIST_VIEW || data == EngModeHmiConstants.EngModeViewId
                    .ENG_MODE_DETAIL_LIST_VIEW || data == EngModeHmiConstants.EngModeViewId
                    .ENG_MODE_DETAIL_SELECTION_LIST_VIEW)) {
                mEngModeModelNotify.onViewChanged(data);
            } else {
                mLogerInstance.warn(EngModeLogIds.ENG_MODE_MAIN_MODEL_INVALID_PROPERTY_TYPE);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Request to bind to the services
     * @param context : Context type
     */
    @Override
    public void initializeService(Context context) {
        TraceLog.entryLog();
        sRadioServiceInterfaceManager.bindService(context);
        sBtServiceInterfaceManager.bindService(context);
        sEngModeInterfaceManager.bindService(context);
        sDeviceMirrorInterfaceManager.bindService(context);
        //sLogDogServiceManager.bindLogDogService(context);
        sSiriusxmServiceManager.bindSiriusxmService(context);
        sFotaSettingManager.bindFotaSettingService(context);
        sNavInfoManager.bindNavInfoService(context);
        ExternalInputKeyServiceInterfaceManager.getInstance().setContext(context);
        IsmManager.getInstance().bindService(context);

        mLogerInstance.info(EngModeLogIds.ENG_MODE_MAIN_MODEL_SERVICE_BINDED_SUCCESSFULLY);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize Context
     * @param context : context
     */
    @Override
    public void deInitialize(Context context) {
        TraceLog.entryLog();
        sRadioServiceInterfaceManager.unbindService(context);
        sEngModeInterfaceManager.unbindService(context);
        sBtServiceInterfaceManager.unbindService(context);
        //sLogDogServiceManager.unBindLogdogService(context);
        sDeviceMirrorInterfaceManager.unbindService(context);
        sSiriusxmServiceManager.unBindSiriusxmService(context);
        sFotaSettingManager.unbindFotaSettingService(context);
        sNavInfoManager.unBindNavInfoService(context);
        IsmManager.getInstance().unBindService(context);
        TraceLog.exitLog();
    }

    @Override
    public void initializePerAccService(Context context) {
        sPersonalAcctInterfaceManager.bindService(context);
    }

    @Override
    public void deInitializePerAccService(Context context) {
        sPersonalAcctInterfaceManager.unbindService(context);
    }

    /**
     * @brief Method to exit Eng Mode.
     */
    @Override
    public void exitEngMode() {
        mEngModeModelNotify.exitEngMode();
    }




}
