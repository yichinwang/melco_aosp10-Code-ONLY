/**
 * @file        DealerModeDetailPresenter.java
 * @brief       DealerModeDetailPresenter This class act as a interface between
 *              DealerModeDetailFragment and  DealerModeDetailModel.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.presentation.presenter;

import androidx.fragment.app.FragmentActivity;

import com.mitsubishielectric.ahu.app.dealermode.common.components.Util;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModeDetailModel;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModeListItem;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.IDealerModeDetailModelNotify;
import com.mitsubishielectric.ahu.app.dealermode.presentation.view.IDealerModeDetailView;

import com.mitsubishielectric.ahu.lib.dealermodeserviceinterface.DealerModeServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief DealerModeDetailPresenter class act as a interface between
 *        DealerModeDetailFragment and  DealerModeDetailModel.
 */
public class DealerModeDetailPresenter implements IDealerModeDetailPresenter,
        IDealerModeDetailModelNotify {

    /**
     * Instance of DealerModeDetailView interface.
     */
    private IDealerModeDetailView mDealerModeDetailView;

    /**
     * Instance of DealerModeDetailModel class.
     */
    private DealerModeDetailModel mDealerModeDetailModel;

    /**
     * Instance of DealerModeListItem arraylist.
     */
    private ArrayList<DealerModeListItem> mDealerModeDetailListItems = new ArrayList<>();

    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Instance of Util
     */
    private Util mUtil = new Util();

    /**
     * @brief Constructor of DealerModeDetailPresenter.
     * @param dealerModeDetailView : Instance of IDealerModeDetailView.
     */
    public DealerModeDetailPresenter(IDealerModeDetailView dealerModeDetailView) {
        TraceLog.entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
        this.mDealerModeDetailView = dealerModeDetailView;
        mDealerModeDetailModel = new DealerModeDetailModel();
        mDealerModeDetailModel.addPresenterListener(DealerModeDetailPresenter.this);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to load DealerMode details list.
     */
    @Override
    public void loadDealerModeDetailList(FragmentActivity context) {
        TraceLog.entryLog();
        int propertyId = mDealerModeDetailModel.getActiveDealerModeDetailId();
        if (propertyId >= 0) {
            mDealerModeDetailListItems = mDealerModeDetailModel.getDealerModeDetailList(propertyId, context);
            mDealerModeDetailView.updateDealerModeDetailList(mDealerModeDetailListItems);

        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_LOAD_DEALER_MODE_DETAIL_LIST, propertyId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start observer to listen for  property change.
     */
    @Override
    public void startObserver() {
        mDealerModeDetailModel.startObserving();
    }

    /**
     * @brief Method to stop observer to listen for  property change.
     */
    @Override
    public void stopObserver() {
        mDealerModeDetailModel.stopObserving();
    }


    /**
     * @brief Method to invoke when property is changed.
     * @param dealerModeDetailListItems : ArrayList dealerMode Detail List.
     */
    @Override
    public void onDealerModePropertyChanged(List<DealerModeListItem>
                                                    dealerModeDetailListItems) {
        TraceLog.entryLog();
        //Set clickable false for current DealerMode Id.
        if (mDealerModeDetailModel.getActiveViewId() == DealerModeHmiConstants.DealerModeViewId
                .DEALER_MODE_DETAIL_LIST_VIEW) {
            mDealerModeDetailView.updateChangedDealerModeDetails(dealerModeDetailListItems);
        }
        TraceLog.exitLog();
    }

    @Override
    public void notifyResult(int kind, String message) {
        TraceLog.entryLog();
        if (kind == DealerModeServiceInterfaceConstants.DealerModeKindId.EQ_SETTING_DATA_COUNT) {
            mDealerModeDetailView.notifyResultCountToProgress(Integer.parseInt(message));
        } else {
            mDealerModeDetailView.dismissProgressBar(message);
        }
        TraceLog.exitLog();
    }

    @Override
    public void onExternalInputKeyObserved(int externalInputKeyValue) {
        mDealerModeDetailView.onBackButtonPressed();
    }

    @Override
    public void notifyResetIvsm(boolean status) {
        showToast(status, "IVSM");
    }

    @Override
    public void notifyBaselineResetComplete(boolean status) {
        showToast(status, "Baseline");
    }

    /**
     * @brief Method to notify the callback Ivsm reset
     * @param status : boolean value of success or failure
     * @param key    : String information
     */
    private void showToast(boolean status, String key) {
        //dismissSetup();
        //if (status) {
        //mEngModeDetailView.displayToast(key + " Reset Successful");
        //} else {
        //mEngModeDetailView.displayToast(key + " Reset Failed");
        //}
        TraceLog.entryLog();
        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_LOAD_DEALER_MODE_DETAILS_TOAST_STATUS, status);

    }

    /**
     * @brief Method to load detail sub list of DealerMode.
     * @param position : index of DealerMode main list.
     */
    public boolean loadDealerModeDetailSubList(int position, FragmentActivity context) {
        TraceLog.entryLog();
        boolean isLoaded = false;
        if (mDealerModeDetailListItems != null) {
            int selectedId = mDealerModeDetailListItems.get(position).getPropertyId();
            ArrayList<DealerModeListItem> tempDealerModeDetailsList = mDealerModeDetailModel
                    .getDealerModeDetailList(selectedId, context);
            if (tempDealerModeDetailsList != null) {
                mDealerModeDetailListItems = tempDealerModeDetailsList;
                mDealerModeDetailView.updateListDetails(mDealerModeDetailListItems);
                isLoaded = true;
            }
        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_LOAD_DEALER_MODE_DETAILS_SUB_LIST, position);
        }
        TraceLog.exitLog();
        return isLoaded;
    }

    /**
     * @brief Method to load detail sub list of DealerMode when user click the back button.
     * @param context : Context of FragmentActivity
     */
    public void loadDealerModeSubList(FragmentActivity context) {
        TraceLog.entryLog();
        int propertyId = mDealerModeDetailModel.getActiveDealerModeDetailId();
        if (propertyId >= 0) {
            mDealerModeDetailListItems = mDealerModeDetailModel.getDealerModeDetailList(propertyId, context);
            mDealerModeDetailView.updateListDetails(mDealerModeDetailListItems);
        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_LOAD_DEALER_MODE_SUB_LIST, propertyId);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to load detail toggle list of DealerMode when user click the toggle button.
     * @param position : adapter position
     * @param context : Context of FragmentActivity
     */
    public void loadDealerModeDetailListToggle(int position, FragmentActivity context) {
        TraceLog.entryLog();
        if (mDealerModeDetailListItems != null) {
            DealerModeListItem localSettingItem = mDealerModeDetailListItems.get(position);
            for (int count = DealerModeHmiConstants.RECYCLERVIEW_ZERO_INDEX; count < mDealerModeDetailListItems
                    .size(); count++) {
                if (position == count) {
                    mDealerModeDetailListItems.get(count).setPropertyValue(String.valueOf(DealerModeHmiConstants
                            .ToggleSelection.CHECKED));
                } else {
                    mDealerModeDetailListItems.get(count).setPropertyValue(String.valueOf(DealerModeHmiConstants
                            .ToggleSelection.NOT_CHECKED));
                }
            }
            if (localSettingItem.getPropertyId() == DealerModeHmiConstants.DealerModeMainList
                    .SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_DEFAULT) {
                mDealerModeDetailModel.setDealerModeWifiChannelStatus(DealerModeHmiConstants.DEFAULT_CHANNEL,
                        mDealerModeDetailListItems.get(position).getPropertyId());
            } else {
                mDealerModeDetailModel.setDealerModeWifiChannelStatus(context.getResources()
                                .getString(mUtil.propertyToString(localSettingItem.getPropertyId())),
                        mDealerModeDetailListItems.get(position).getPropertyId());
            }
            mDealerModeDetailView.updateChangedDealerModeDetails(mDealerModeDetailListItems);
        }  else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_LOAD_DEALER_MODE_DETAILS_SUB_LIST, position);
        }
    }
}
