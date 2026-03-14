/**
 * @file        HardControlsPresenter.java
 * @brief       Presenter class used to pass tune knob scroll details.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Aysha C N
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.domain.model.HardControlsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IHardControlsModel;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IHardControlsView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @brief This is a presenter class used to pass tune knob scroll details.
 */
public class HardControlsPresenter implements IHardControlsPresenter, IHardControlsModel.ITuneKnobScroll {

    /**
     * IHardControlsPresenter instance.
     */
    private static IHardControlsPresenter sInstance;

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * List of IHardControlsView.
     */
    private final CopyOnWriteArrayList<IHardControlsView> mHardControlsView;

    /**
     * IHardControlsModel instance
     */
    private IHardControlsModel mHardControlsModel;

    /**
     * @brief Constructor used to set HardControlsPresenter object.
     */
    private HardControlsPresenter() {
        mHardControlsModel = HardControlsModel.getInstance();
        mHardControlsView = new CopyOnWriteArrayList<>();
        setListener();
    }

    /**
     * @brief Method used to set Listener.
     */
    private void setListener() {
        TraceLog.entryLog();
        mHardControlsModel.setTuneKnobScrolledListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief To get the instance of HardControlsPresenter.
     * @return sInstance : HardControlsPresenter instance.
     */
    public static IHardControlsPresenter getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            synchronized (HardControlsPresenter.class) {
                sInstance = new HardControlsPresenter();
            }
        } else {
            //do nothing
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Overridden function used to add listener of CallbackManager.
     */
    @Override
    public void addListener() {
        TraceLog.entryLog();
        mHardControlsModel.addListener();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to remove listener of CallbackManager.
     */
    @Override
    public void removeListener() {
        TraceLog.entryLog();
        mHardControlsModel.removeListener();
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to add the view.
     * @param hardControlsView : View class reference
     */
    @Override
    public void addHardControlsStateChangeListener(IHardControlsView hardControlsView) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "addHardControlsStateChangeListener");
        sLogUtility.info(PhoneHmiLogIds.HARD_CONTROL_PRESENTER_ADD_LISTENER);
        if (hardControlsView != null) {
            if (!mHardControlsView.contains(hardControlsView)) {
                mHardControlsView.add(hardControlsView);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Instance already exist");
                sLogUtility.info(PhoneHmiLogIds
                                .HARD_CONTROL_PRESENTER_ADD_LISTENER_INSTANCE_INSTANCE_EXIST,
                        "addHardControlsStateChangeListener Instance already exist",
                        "addHardControlsStateChangeListener Instance already exist");
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "View is null");
            sLogUtility.warn(PhoneHmiLogIds.HCP_AHCSCL_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to remove the view
     * @param hardControlsView : View class object to be removed.
     */
    @Override
    public void removeHardControlsStateChangeListener(IHardControlsView hardControlsView) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "removeHardControlsStateChangeListener");
        sLogUtility.info(PhoneHmiLogIds.HARD_CONTROL_PRESENTER_REMOVE_LISTENER);
        if (hardControlsView != null) {
            mHardControlsView.remove(hardControlsView);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "View is null");
            sLogUtility.warn(PhoneHmiLogIds.HCP_RHCSCL_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle hard key scroll left event.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onScrollLeft(int stepSize) {
        TraceLog.entryLog();
        for (IHardControlsView hardControlsView : mHardControlsView) {
            if (hardControlsView != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onScrollLeft:" + stepSize);
                sLogUtility.info(PhoneHmiLogIds.HARD_CONTROL_PRESENTER_ON_SCROLL_LEFT_STEP_SIZE,
                        stepSize, "onScrollLeft:" + stepSize);
                hardControlsView.onScrollLeft(stepSize);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceDetailsView is null");
                sLogUtility.warn(PhoneHmiLogIds.HCP_OSL_HARD_CONTROLS_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle hard key scroll right event.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onScrollRight(int stepSize) {
        TraceLog.entryLog();
        for (IHardControlsView hardControlsView : mHardControlsView) {
            if (hardControlsView != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onScrollRight:" + stepSize);
                sLogUtility.info(PhoneHmiLogIds.HARD_CONTROL_PRESENTER_ON_SCROLL_RIGHT_STEP_SIZE,
                        stepSize, "onScrollReft:" + stepSize);
                hardControlsView.onScrollRight(stepSize);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "hardControlsView is null");
                sLogUtility.warn(PhoneHmiLogIds.HCP_OSR_HARD_CONTROLS_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle hard key browse enter press event.
     */
    @Override
    public void onBrowseEnter() {
        TraceLog.entryLog();
        for (IHardControlsView hardControlsView : mHardControlsView) {
            if (hardControlsView != null) {
                hardControlsView.onBrowseEnter();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "hardControlsView is null");
                sLogUtility.warn(PhoneHmiLogIds.HCP_OBE_HARD_CONTROLS_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

}
