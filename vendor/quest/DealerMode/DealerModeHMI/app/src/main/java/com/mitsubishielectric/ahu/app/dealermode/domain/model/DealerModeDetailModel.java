/**
 * @file        DealerModeDetailModel.java
 * @brief       DealerModeDetailModel This class provides data to DealerModeDetailsFragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.domain.model;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Bundle;
import android.os.Message;
import android.os.RemoteException;
import androidx.fragment.app.FragmentActivity;

import com.mitsubishielectric.ahu.app.dealermode.common.components.DealerModeProperty;
import com.mitsubishielectric.ahu.app.dealermode.common.components.IDealerModePropertyObserver;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;

import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.app.dealermode.data.DealerModeDataSource;

import com.mitsubishielectric.ahu.app.dealermode.data.cms.ConnectivityInterfaceServiceManager;
import com.mitsubishielectric.ahu.app.dealermode.external.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.dealermode.ism.IsmManager;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.ArrayList;

/**
 * @brief DealerModeDetailModel class provides data to DealerModeDetailsFragment.
 */
public class DealerModeDetailModel implements IDealerModePropertyObserver,
        IDealerModeDetailModel {

    /**
     * Instance of DealerMode property pool.
     */
    private DealerModePropertyPool mDealerModePropertyPool;

    /**
     * Instance of DealerProperty denoting DealerMode View.
     */
    private DealerModeProperty mDealerModeView;

    /**
     * Instance of DealerModeProperty denoting DealerMode ID.
     */
    private DealerModeProperty mDealerModeId;

    /**
     * Instance of DealerModeProperty denoting Changed DealerMode ID.
     */
    private DealerModeProperty mChangedDealerModeId;

    /**
     * Instance of DealerMode Container Model notify interface.
     */
    private IDealerModeDetailModelNotify mDealerModeDetailPresenter;
    /**
     * Instance of DealerModeDataStub.
     */
    private DealerModeDataSource mDealerModeDataStub;

    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Instance of DealerModeDetailModelHandler
     */
    private DealerModeDetailModelHandler mDealerModeDetailModelHandler;

    /**
     * @brief Listener class for notifying aidl broadcast from infotainment service.
    This will notify screen off / on notifications.
     */
    private IAvailabilityChangeListener mAvailabilityChangeListener = new IAvailabilityChangeListener
            .Stub() {
        /**
         * @brief     Listener method for getting screen on / off notifications.
         * @param     eAvailabilityType : Key event type.
         * @param     action : Key action.
         * @exception RemoteException : Throws when binder remote-invocation fails.
         */
        @Override
        public void onAvailabilityChange(EAvailabilityType eAvailabilityType, boolean action)
                throws RemoteException {
            entryLog();

            mLogerInstance.info(DealerModeLogIds.EXT_INPUT_LISTENER_AVAILABILITY_CHANGE, action);
            if (eAvailabilityType == EAvailabilityType.ScreenOnOff) {
                if (action) {
                    ExternalInputKeyServiceInterfaceManager.getInstance().subscribeExternalKeyPress();
                } else {
                    ExternalInputKeyServiceInterfaceManager.getInstance().unSubscribeExternalKeyPress();
                }
            } else {
                mLogerInstance.warn(DealerModeLogIds.EXT_INPUT_KEY_HANDLER_NULL);
            }
            exitLog();
        }
    };


    /**
     * @brief Constructor of DealerModeDetailModel class.
     */

    public DealerModeDetailModel() {
        TraceLog.entryLog();
        mDealerModePropertyPool = DealerModePropertyPool.getInstance();
        mDealerModeDataStub = DealerModeDataSource.getInstance();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
        //Get all observable properties for DealerMode front
        if (mDealerModePropertyPool != null) {
            mDealerModeView = mDealerModePropertyPool.getObservable(
                    DealerModeHmiConstants.DealerModePropertyId.DEALER_MODE_VIEW);
            mDealerModeId = mDealerModePropertyPool.getObservable(
                    DealerModeHmiConstants.DealerModePropertyId.DEALER_MODE_ID);
            mChangedDealerModeId = mDealerModePropertyPool.getObservable(
                    DealerModeHmiConstants.DealerModePropertyId.DEALER_MODE_CHANGED_ID);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to startObserver observer.
     */
    public void startObserving() {
        TraceLog.entryLog();
        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DETAIL_MODEL_START_OBSERVING);
        mChangedDealerModeId.registerObserver(this);
        ExternalInputKeyServiceInterfaceManager.getInstance().subscribeExternalKeyPress();
        IsmManager.getInstance().subscribeScreenOff(mAvailabilityChangeListener);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to stopObserver observer.
     */
    public void stopObserving() {
        TraceLog.entryLog();
        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DETAIL_MODEL_STOP_OBSERVING);
        mChangedDealerModeId.unRegisterObserver(this);
        ExternalInputKeyServiceInterfaceManager.getInstance().unSubscribeExternalKeyPress();
        IsmManager.getInstance().unSubscribeScreenOff(mAvailabilityChangeListener);
        TraceLog.exitLog();
    }

    @Override
    public void notifyBaselineResetComplete(boolean status) {
        mDealerModeDetailPresenter.notifyBaselineResetComplete(status);
    }

    @Override
    public void notifyResetIvsm(boolean status) {
        mDealerModeDetailPresenter.notifyResetIvsm(status);
    }

    /**
     * @brief Method for adding Presenter Listener.
     * @param presenterListener : object of IDealerModeDetailModelNotify.
     */
    public void addPresenterListener(IDealerModeDetailModelNotify presenterListener) {
        TraceLog.entryLog();
        if (presenterListener != null) {
            mDealerModeDetailPresenter = presenterListener;
            mDealerModeDetailModelHandler = new DealerModeDetailModelHandler(presenterListener);
        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DETAIL_MODEL_NOTIFY_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get DealerMode detail list.
     * @param propertyId : DealerMode Property Id
     * @param context : Context of FragmentActivity
     * @return ArrayList : dealerModeDetailListItem.
     */
    @Override
    public ArrayList<DealerModeListItem> getDealerModeDetailList(int propertyId, FragmentActivity context) {
        TraceLog.entryLog();
        /**
         * Variable to hold context of FragmentActivity.
         */
        FragmentActivity fragmentActivity = context;

        ArrayList<DealerModeListItem> dealerModeListItems
                = mDealerModeDataStub.getDealerModeDetailList(propertyId, fragmentActivity);
        if (dealerModeListItems != null) {
            mDealerModePropertyPool.setDealerModeDetailList(dealerModeListItems);
        }
        TraceLog.exitLog();
        return dealerModeListItems;
    }

    /**
     * @brief Method to get active DealerMode Id.
     * @return int: DealerMode Id.
     */
    @Override
    public int getActiveDealerModeDetailId() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mDealerModeId.getPropertyData();
    }

    /**
     * @brief Method to notify DealerMode property change.
     * @param propertyType : DealerMode property type.
     * @param data         : DealerMode property value.
     */
    @Override
    public void notifyPropertyChange(int propertyType, int data) {
        TraceLog.entryLog();
        if (propertyType == mChangedDealerModeId.getPropertyType()) {
            if (mDealerModeDetailModelHandler != null) {
                Bundle bundle = new Bundle();
                bundle.putInt("Data", data);
                Message msg = new Message();
                msg.setData(bundle);
                mDealerModeDetailModelHandler.sendMessage(msg);
            }
        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DETAIL_MODEL_NOTIFY_PROP_CHANGE,
                    new Integer[]{propertyType, data});
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set DealerMode Data.
     * @param propertyId : Property ID.
     */
    public void setDealerModeData(int propertyId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mDealerModeId.setPropertyData(propertyId);
    }

    /**
     * @brief Method to get Active view Id.
     * @return int: Property Id.
     */
    public int getActiveViewId() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mDealerModeView.getPropertyData();
    }

    /**
     * @brief Method to set dealer mode wifi channels.
     * @param defaultChannel : Channel.
     * @param propertyId : property Id.
     */
    public void setDealerModeWifiChannelStatus(String defaultChannel, int propertyId) {
        TraceLog.entryLog();
        ConnectivityInterfaceServiceManager.getInstance().setProjectionChannel(
                Integer.parseInt(defaultChannel), propertyId);
        TraceLog.exitLog();
    }

    /**
     * @brief This Class provides implementation details of EndModeDetailModelHandler class.
     */
    private static class DealerModeDetailModelHandler extends android.os.Handler {

        /**
         * Weak reference object
         */
        private WeakReference<IDealerModeDetailModelNotify> mPresenterInstance;

        /**
         * @param presenter : Object of IEngModeDetailModelNotify interface
         * @brief Parameterized constructor for EndModeDetailModelHandler.
         */
        public DealerModeDetailModelHandler(IDealerModeDetailModelNotify presenter) {
            mPresenterInstance = new WeakReference<>(presenter);
        }

        /**
         * @param msg : Message from handler
         * @brief Message handler method
         */
        @Override
        public void handleMessage(Message msg) {
            Bundle bundle = msg.getData();
            int data = bundle.getInt("Data");
            IDealerModeDetailModelNotify presenterInstance = mPresenterInstance.get();
            if (data == DealerModeHmiConstants.BACK_KEY_PRESS) {
                presenterInstance.onExternalInputKeyObserved(data);
            } else {
                presenterInstance.onDealerModePropertyChanged(DealerModePropertyPool
                        .getInstance().getDealerModeDetailList());
            }
        }
    }

}