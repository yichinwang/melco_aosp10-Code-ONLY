/**
 * @file       EngModeMainPresenter.java
 * @brief      EngModeMainPresenter class act as a interface between EngModeMainFragment
 *             and EngModeMainModel.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.presentation.presenter;

import android.content.Context;

import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeMainModel;
import com.mitsubishielectric.ahu.app.engmode.domain.model.IEngModeModelNotify;
import com.mitsubishielectric.ahu.app.engmode.presentation.view.IEngModeMainView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief EngModeMainPresenter class act as a interface between EngModeMainFragment and
 *        EngModeMainModel.
 */
public class EngModeMainPresenter implements IEngModeMainPresenter,
        IEngModeModelNotify {

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Instance of EngModeMainView interface.
     */
    private IEngModeMainView mEngModeMainView;

    /**
     * Instance of EngModeMainModel class.
     */
    private EngModeMainModel mEngModeMainModel;



    /**
     * @brief Constructor of EngModeMainPresenter.
     * @param engModeMainView : Instance of IEngModeMainView.
     */
    public EngModeMainPresenter(IEngModeMainView engModeMainView) {
        TraceLog.entryLog();

        mEngModeMainView = engModeMainView;
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
        mEngModeMainModel = new EngModeMainModel();
        mEngModeMainModel.addPresenterListener(EngModeMainPresenter.this);
        TraceLog.exitLog();

    }

    /**
     * @brief loadEngModeListView function will load the engMode list items based on
     *        required activeView.
     */
    @Override
    public void loadEngModeListView() {
        TraceLog.entryLog();

        int activeView = mEngModeMainModel.getActiveEngModeView();
        if (activeView == EngModeHmiConstants.EngModeViewId.ENG_MODE_LIST_VIEW) {
            mEngModeMainView.updateEngModeListView();
        } else if (activeView == EngModeHmiConstants.EngModeViewId.ENG_MODE_DETAIL_LIST_VIEW) {
            mEngModeMainView.updateEngModeDetailsView();
        } else {
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_MAIN_PRESENTER_INVALID_VIEW);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to call to start observing the property change.
     */
    @Override
    public void startObserver() {
        mEngModeMainModel.startObserving();
    }

    /**
     * @brief Method to call to stop observing the property change.
     */
    @Override
    public void stopObserver() {
        mEngModeMainModel.stopObserving();
    }

    /**
     * @brief Method to reset the screen to main list.
     */
    @Override
    public void resetScreenToMainList() {
        mEngModeMainModel.setActiveEngModeId();
    }

    @Override
    public void initialize(Context context) {
        mEngModeMainModel.initializeService(context);
    }

    /**
     * @brief Method to call when EngMode view is changed.
     * @param id : View Id.
     */
    @Override
    public void onViewChanged(int id) {
        TraceLog.entryLog();

        if (id == EngModeHmiConstants.EngModeViewId.ENG_MODE_LIST_VIEW) {
            mEngModeMainView.updateEngModeListView();
        } else if (id == EngModeHmiConstants.EngModeViewId.ENG_MODE_DETAIL_LIST_VIEW) {
            mEngModeMainView.updateEngModeDetailsView();
        } else {
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_MAIN_PRESENTER_ON_VIEW_CHANGED_INVALID_VIEW);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to exit Eng Mode.
     */
    @Override
    public void exitEngMode() {
        mEngModeMainView.exitEngMode();
    }

    /**
     * @brief Request for unbinding Service
     * @param context : Context of current class
     */
    @Override
    public void unBindService(Context context) {
        mEngModeMainModel.deInitialize(context);
    }

    @Override
    public void initializePerAccService(Context context) {
        mEngModeMainModel.initializePerAccService(context);
    }

    @Override
    public void deInitializePerAccService(Context context) {
        mEngModeMainModel.deInitializePerAccService(context);
    }
}

