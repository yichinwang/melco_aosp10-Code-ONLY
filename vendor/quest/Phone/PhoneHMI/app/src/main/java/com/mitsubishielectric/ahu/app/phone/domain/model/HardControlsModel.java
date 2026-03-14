/**
 * @file        HardControlsModel.java
 * @brief       Class used to get tune knob scroll details from presenter to model and vice versa.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Aysha C N
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This is a model class used to get tune knob scroll details from presenter to
 *        model and vice versa.
 */
public class HardControlsModel implements IHardControlsModel, IHardControlsObserver {

    /**
     * Singleton instance for IHardControlsModel
     */
    private static IHardControlsModel sHardControlsModel = null;

    /**
     * Instance of PhoneCallbackManagerModel class.
     */
    private final PhoneCallbackManagerModel mPhoneCallbackManagerModel;

    /**
     * Instance of ITuneKnobScroll interface.
     */
    private ITuneKnobScroll mTuneKnobScroll;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor of HardControlsModel.
     */
    private HardControlsModel() {
        mPhoneCallbackManagerModel = PhoneCallbackManagerModel.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        setListener();
    }

    /**
     * @brief Method used to add listeners.
     */
    private void setListener() {
        TraceLog.entryLog();
        addListener();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get the singleton instance of IHardControlsModel.
     * @return sHardControlsModel : Instance of HardControlsModel.
     */
    public static synchronized IHardControlsModel getInstance() {
        TraceLog.entryLog();
        if (sHardControlsModel == null) {
            sHardControlsModel = new HardControlsModel();
        } else {
            //do nothing
        }
        TraceLog.exitLog();
        return sHardControlsModel;
    }


    /**
     * @brief Overridden function used to add listener of CallbackManager.
     */
    @Override
    public void addListener() {
        TraceLog.entryLog();
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_TUNE_KNOB_SCROLL, this);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to remove listener of CallbackManager.
     */
    @Override
    public void removeListener() {
        TraceLog.entryLog();
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_TUNE_KNOB_SCROLL, this);
        TraceLog.exitLog();
    }


    /**
     * @brief This method is used to set HardControlsPresenter listener.
     * @param tuneKnobScrolledListener : Instance of ITuneKnobScroll.
     */
    @Override
    public void setTuneKnobScrolledListener(ITuneKnobScroll tuneKnobScrolledListener) {
        TraceLog.entryLog();
        mTuneKnobScroll = tuneKnobScrolledListener;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune Knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onScrollLeft(int stepSize) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_SCROLL_LEFT_STEP_SIZE, stepSize);
        mTuneKnobScroll.onScrollLeft(stepSize);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune Knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onScrollRight(int stepSize) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_SCROLL_RIGHT_STEP_SIZE, stepSize);
        mTuneKnobScroll.onScrollRight(stepSize);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune Knob browse enter.
     */
    @Override
    public void onBrowseEnter() {
        TraceLog.entryLog();
        mTuneKnobScroll.onBrowseEnter();
        TraceLog.exitLog();
    }
}
