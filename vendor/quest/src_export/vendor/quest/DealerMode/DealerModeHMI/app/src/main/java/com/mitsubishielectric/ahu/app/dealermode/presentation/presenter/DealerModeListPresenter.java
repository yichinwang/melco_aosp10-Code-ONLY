/**
 * @file        DealerModeListPresenter.java
 * @brief       DealerModeListPresenter class act as a interface between
 *              DealerModeListFragment and  DealerModeListPresenterModeListModel.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.presentation.presenter;

import androidx.fragment.app.FragmentActivity;

import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModeListItem;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModeListModel;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.IDealerModeListModelNotify;
import com.mitsubishielectric.ahu.app.dealermode.presentation.view.IDealerModeListView;
import com.mitsubishielectric.ahu.lib.dealermodeserviceinterface.DealerModeServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief DealerModeListPresenter class act as a interface between
 *        DealerModeListFragment and  DealerModeListModel.
 */
public class DealerModeListPresenter implements IDealerModeListPresenter, IDealerModeListModelNotify {


    /**
     * Instance of dealerModeListView interface.
     */
    private IDealerModeListView mDealerModeListView;

    /**
     * Instance of DealerModeListModel.
     */
    private DealerModeListModel mDealerModeListModel;

    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * @brief Constructor of DealerModeListPresenter.
     * @param dealerModeListView : Instance of IDealerModeListView.
     */
    public DealerModeListPresenter(IDealerModeListView dealerModeListView) {
        TraceLog.entryLog();
        this.mDealerModeListView = dealerModeListView;
        mDealerModeListModel = new DealerModeListModel();
        mDealerModeListModel.addPresenterListener(DealerModeListPresenter.this);
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to load DealerMode list.
     */
    @Override
    public void loadDealerModeList(FragmentActivity context) {
        TraceLog.entryLog();
        /**
         * Instance of DealerModeListItem arraylist.
         */
        ArrayList<DealerModeListItem> dealerModeListItems = mDealerModeListModel.getDealerModeMainList(context);
        if (dealerModeListItems != null) {
            mDealerModeListView.updateDealerModeList(dealerModeListItems);
        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_LOAD_DEALER_LIST_ITEM);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to load DealerMode Selected.
     * @param position : index of DealerMode main list
     */
    @Override
    public void loadDealerModeDetails(int position) {
        TraceLog.entryLog();
        mDealerModeListModel.updateDealerModeDetails(position);
        TraceLog.exitLog();
    }

    @Override
    public void startObserver() {
        mDealerModeListModel.startObserving();
    }

    @Override
    public void stopObserver() {
        mDealerModeListModel.stopObserving();
    }


    /**
     * @brief Method to call Download option.
     */
    public void sendDownloadCmd(int propId) {
        TraceLog.entryLog();
        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_SEND_DOWNLOAD_CMD, propId);
        if (propId == DealerModeHmiConstants.DealerModeMainList.SETTINGS_USERDATA_DOWNLOAD_EQ_SETTINGS) {
            mDealerModeListView.showProgressBar();
            mDealerModeListModel.sendDownloadEqCommand();
        } else if (propId == DealerModeHmiConstants.DealerModeMainList.SETTINGS_USERDATA_COPY_USER_DATA) {
            mDealerModeListView.showProgressBar();
            mDealerModeListModel.createFileForUserProfileData();
        } else if (propId == DealerModeHmiConstants.DealerModeMainList.SETTINGS_USERDATA_RESTORE_USER_DATA) {
            mDealerModeListView.showProgressBar();
            mDealerModeListModel.restoreUserData();
        }  else {
            mLogerInstance.info(DealerModeLogIds.DEALER_MODE_PROP_ID, propId);
        }
        TraceLog.entryLog();

    }

    @Override
    public void onDealerModePropertyChanged(List<DealerModeListItem> dealerModeDetailListItems) {
        TraceLog.entryLog();
        //Set clickable false for current DealerMode Id.
        if (mDealerModeListModel.getActiveViewId() == DealerModeHmiConstants.DealerModeViewId
                .DEALER_MODE_DETAIL_LIST_VIEW) {
            mDealerModeListView.updateChangedDealerModeDetails(dealerModeDetailListItems);
        }
        TraceLog.exitLog();
    }

    @Override
    public void notifyResult(int kind, String message) {
        TraceLog.entryLog();
        if (kind == DealerModeServiceInterfaceConstants.DealerModeKindId.EQ_SETTING_DATA_COUNT) {
            mDealerModeListView.notifyResultCountToProgress(Integer.parseInt(message));
        } else {
            mDealerModeListView.dismissProgressBar(message);
        }
        TraceLog.exitLog();
    }
}

