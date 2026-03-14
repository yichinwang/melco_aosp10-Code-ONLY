/**
 * @file        DealerModeMainModel.java
 * @brief       DealerModeMainModel class provides data to replace the view accordingly between
 *              DealerModeListFragment and DealerModeDetailsFragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.domain.model;

import android.content.Context;

import com.mitsubishielectric.ahu.app.dealermode.common.components.DealerModeProperty;
import com.mitsubishielectric.ahu.app.dealermode.common.components.IDealerModePropertyObserver;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.app.dealermode.data.DealerModeDataSource;
import com.mitsubishielectric.ahu.app.dealermode.data.navinfo.NavInfoManager;
import com.mitsubishielectric.ahu.app.dealermode.ecucert.EcucertManager;
import com.mitsubishielectric.ahu.app.dealermode.external.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.dealermode.ism.IsmManager;
import com.mitsubishielectric.ahu.app.dealermode.siriusxm.SiriusxmServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief DealerModeMainModel class provides data to replace the view accordingly between
 *         DealerModeListFragment and DealerModeDetailsFragment.
 */
public class DealerModeMainModel implements IDealerModePropertyObserver,
        IDealerModeMainModel {

    /**
     * Instance variable for PersonalAccountInterfaceManager.
     */
    private static PersonalAccountInterfaceManager sPersonalAccountInterfaceManager =
            PersonalAccountInterfaceManager.getInstance();

    /**
     * Instance variable for DealerModeInterfaceManager.
     */
    private static DealerModeInterfaceManager sDealerModeInterfaceManager =
            DealerModeInterfaceManager.getInstance();

    /**
     * Instance variable for SiriusxmServiceInterfaceManager.
     */
    private static SiriusxmServiceInterfaceManager sSiriusxmServiceManager =
            SiriusxmServiceInterfaceManager.getInstance();

    /**
     * Instance variable for NavInfoManager.
     */
    private static NavInfoManager sNavInfoManager = NavInfoManager.getInstance();

    /**
     * Instance variable for EcucertManager.
     */
    private static EcucertManager sEcucertManager = EcucertManager.getInstance();

    /**
     * Instance variable for IsmManager.
     */
    private static IsmManager sIsmManager = IsmManager.getInstance();

    /**
     * Instance of DealerMode property pool.
     */
    private DealerModePropertyPool mDealerModePropertyPool;

    /**
     * DealerMode property denoting DealerMode view.
     */
    private DealerModeProperty mDealerModeMainView;

    /**
     * Instance of DealerMode  Model notify interface.
     */
    private IDealerModelNotify mDealerModelNotify = null;

    /**
     * Instance of DealerMode  Model DealerMode DataSource interface.
     */
    private DealerModeDataSource mDealerModeDataSource = DealerModeDataSource.getInstance();

    /* Instance of Cyclic Log
     */
    private LogUtility mLogerInstance;


    /**
     * @brief Constructor of DealerModeMainModel class.
     */
    public DealerModeMainModel() {
        TraceLog.entryLog();
        mDealerModePropertyPool = DealerModePropertyPool.getInstance();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
        DealerModeInterfaceManager.getInstance().addMainModelNotifyListener(DealerModeMainModel.this);
        //Get all observable properties for DealerMode View.
        if (mDealerModePropertyPool != null) {
            mDealerModeMainView = mDealerModePropertyPool.getObservable(
                    DealerModeHmiConstants.DealerModePropertyId.DEALER_MODE_VIEW);
        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_MAIN_MODEL_CONSTRUCTOR);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for adding Presenter Listener.
     * @param presenterListener : Object of IDealerModelNotify.
     */
    public void addPresenterListener(IDealerModelNotify presenterListener) {
        TraceLog.entryLog();
        if (presenterListener != null) {
            mDealerModelNotify = presenterListener;
            mDealerModeDataSource.addPresenterListener(presenterListener);
        } else {
            mLogerInstance.debug(DealerModeLogIds.MAIN_MODEL_PRESENTER_LISTENER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to start observer.
     */
    public void startObserving() {
        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_MAIN_MODEL_START_OBSERVING);
        mDealerModeMainView.registerObserver(this);
    }

    /**
     * @brief Method used to stop observer.
     */
    public void stopObserving() {
        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_MAIN_MODEL_STOP_OBSERVING);
        mDealerModeMainView.unRegisterObserver(this);
    }

    /**
     * @brief Method to get active DealerMode view Id.
     * @return int: DealerMode ID.
     */
    @Override
    public int getActiveDealerModeView() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mDealerModeMainView.getPropertyData();
    }

    /**
     * @brief Method used to set active DealerMode ViewId.
     */
    @Override
    public void setActiveDealerModeId() {
        TraceLog.entryLog();
        mDealerModeMainView.setPropertyData(DealerModeHmiConstants.DealerModeViewId
                .DEALER_MODE_LIST_VIEW);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify DealerMode property changed.
     * @param propertyType : DealerMode property type.
     * @param data : DealerMode property value.
     */
    @Override
    public void notifyPropertyChange(int propertyType, int data) {
        TraceLog.entryLog();
        if (data != DealerModeHmiConstants.BACK_KEY_PRESS) {
            if (propertyType == mDealerModeMainView.getPropertyType()
                    && (data == DealerModeHmiConstants.DealerModeViewId
                    .DEALER_MODE_LIST_VIEW || data == DealerModeHmiConstants.DealerModeViewId
                    .DEALER_MODE_DETAIL_LIST_VIEW || data == DealerModeHmiConstants.DealerModeViewId
                    .DEALER_MODE_DETAIL_SELECTION_LIST_VIEW)) {
                mDealerModelNotify.onViewChanged(data);
            } else {
                mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_MAIN_MODEL_NOTIFY_PROPERTY_CHANGE,
                        new Integer[]{propertyType, data});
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
        sPersonalAccountInterfaceManager.bindService(context);
        sDealerModeInterfaceManager.bindService(context);
        sSiriusxmServiceManager.bindSiriusxmService(context);
        sNavInfoManager.bindNavInfoService(context);
        //sEcucertManager.bindService(context);
        ExternalInputKeyServiceInterfaceManager.getInstance().setContext(context);
        sIsmManager.bindService(context);
        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_MAIN_MODEL_INITIALIZE_SERVICE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize Context
     * @param context : context
     */
    @Override
    public void deInitialize(Context context) {
        TraceLog.entryLog();
        sPersonalAccountInterfaceManager.unbindService(context);
        sDealerModeInterfaceManager.unbindService(context);
        sSiriusxmServiceManager.unBindSiriusxmService(context);
        sNavInfoManager.unBindNavInfoService(context);
        ExternalInputKeyServiceInterfaceManager.getInstance().unSubscribeExternalKeyPress();
        //sEcucertManager.unbindService();
        sIsmManager.unBindService(context);
        TraceLog.exitLog();
    }


    /**
     * @brief Method to exit DealerMode.
     */
    @Override
    public void exitDealerMode() {
        mDealerModelNotify.exitDealerMode();
    }

}
