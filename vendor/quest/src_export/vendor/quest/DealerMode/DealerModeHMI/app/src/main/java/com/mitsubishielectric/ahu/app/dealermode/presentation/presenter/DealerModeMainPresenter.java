/**
 * @file       DealerModeMainPresenter.java
 * @brief      DealerModeMainPresenter class act as a interface between DealerModeMainFragment
 *             and DealerModeMainModel.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */


package com.mitsubishielectric.ahu.app.dealermode.presentation.presenter;

import android.content.Context;

import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModeMainModel;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.IDealerModelNotify;
import com.mitsubishielectric.ahu.app.dealermode.presentation.view.IDealerModeMainView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief DealerModeMainPresenter class act as a interface between DealerModeMainFragment and
 *        DealerModeMainModel.
 */
public class DealerModeMainPresenter implements IDealerModeMainPresenter,
        IDealerModelNotify {

    /**
     * Instance of DealerModeMainView interface.
     */
    private IDealerModeMainView mDealerModeMainView;

    /**
     * Instance of DealerModeMainModel class.
     */
    private DealerModeMainModel mDealerModeMainModel;

    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * @brief Constructor of DealerModeMainPresenter.
     * @param dealerModeMainView : Instance of IDealerModeMainView.
     */
    public DealerModeMainPresenter(IDealerModeMainView dealerModeMainView) {
        TraceLog.entryLog();

        mDealerModeMainView = dealerModeMainView;
        mDealerModeMainModel = new DealerModeMainModel();
        mDealerModeMainModel.addPresenterListener(DealerModeMainPresenter.this);
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
        TraceLog.exitLog();

    }

    /**
     * @brief loadDealerModeListView function will load the dealerMode list items
     *        based on required activeView.
     */
    @Override
    public void loadDealerModeListView() {
        TraceLog.entryLog();
        int activeView = mDealerModeMainModel.getActiveDealerModeView();
        if (activeView == DealerModeHmiConstants.DealerModeViewId.DEALER_MODE_LIST_VIEW) {
            mDealerModeMainView.updateDealerModeListView();
        } else if (activeView
                == DealerModeHmiConstants.DealerModeViewId.DEALER_MODE_DETAIL_LIST_VIEW) {
            mDealerModeMainView.updateDealerModeDetailsView();
        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_LOAD_DEALER_MODE_LIST_VIEW, activeView);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to call to start observing the property change.
     */
    @Override
    public void startObserver() {
        mDealerModeMainModel.startObserving();
    }

    /**
     * @brief Method to call to stop observing the property change.
     */
    @Override
    public void stopObserver() {
        mDealerModeMainModel.stopObserving();
    }

    /**
     * @brief Method to reset the screen to main list.
     */
    @Override
    public void resetScreenToMainList() {
        mDealerModeMainModel.setActiveDealerModeId();
    }

    /**
     * @brief Method to call when DealerMode view is changed.
     * @param id : View Id.
     */
    @Override
    public void onViewChanged(int id) {
        TraceLog.entryLog();
        if (id == DealerModeHmiConstants.DealerModeViewId.DEALER_MODE_LIST_VIEW) {
            mDealerModeMainView.updateDealerModeListView();
        } else if (id == DealerModeHmiConstants.DealerModeViewId.DEALER_MODE_DETAIL_LIST_VIEW) {
            mDealerModeMainView.updateDealerModeDetailsView();
        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_MAIN_PRESENTER_ON_VIEW_CHANGED, id);
        }
        TraceLog.exitLog();
    }

    @Override
    public void initialize(Context context) {
        TraceLog.entryLog();
        mDealerModeMainModel.initializeService(context);
        TraceLog.exitLog();
    }

    @Override
    public void onDealerModeServiceConnected() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Request for unbinding Service
     * @param context : Context of current class
     */
    @Override
    public void unBindService(Context context) {
        mDealerModeMainModel.deInitialize(context);
    }

    /**
     * @brief Method to exit Dealer Mode.
     */
    @Override
    public void exitDealerMode() {
        mDealerModeMainView.exitDealerMode();
    }



}

