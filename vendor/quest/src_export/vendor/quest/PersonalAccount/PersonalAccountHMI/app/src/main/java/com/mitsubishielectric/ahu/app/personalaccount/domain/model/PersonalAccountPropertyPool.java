/**
 * @file        PersonalAccountPropertyPool.java
 * @brief       PersonalAccountPropertyPool class keep all the profile properties
 *              and broadcast the changes to all observer classes.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC.
 *              CORPORATION ALL RIGHTS RESERVED
 * @author      Rohith Krishnan.
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import android.util.Log;

import com.mitsubishielectric.ahu.app.personalaccount.common.components.PersonalAccountProperty;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief PersonalAccountPropertyPool class keep all the profile properties
 *        and broadcast the changes to all observer classes
 */
public class PersonalAccountPropertyPool {

    /**
     * Instance of PersonalAccountPropertyPool Class.
     */
    private static PersonalAccountPropertyPool sInstance;

    /**
     * Profile property denoting Service connection.
     */
    private PersonalAccountProperty mServiceConnection;

    /**
     * Profile property denoting Driver Distraction.
     */
    private PersonalAccountProperty mDriverDistraction;

    /**
     * Profile property denoting scroll action.
     */
    private PersonalAccountProperty mTuneKnobEnter;

    /**
     * Profile property denoting scroll action.
     */
    private PersonalAccountProperty mTuneKnobLeft;

    /**
     * Profile property denoting scroll action.
     */
    private PersonalAccountProperty mTuneKnobRight;

    /**
     * Profile property denoting screen off action.
     */
    private PersonalAccountProperty mScreenOff;

    /**
     * Profile property denoting account related actions.
     */
    private PersonalAccountProperty mAccountDelete;
    private PersonalAccountProperty mAccountSWitching;
    private PersonalAccountProperty mAccountSwitchCompleted;
    private PersonalAccountProperty mValetModeStatusChange;
    private PersonalAccountProperty mRvcStateChanged;
    private PersonalAccountProperty mRestrictTabView;
    private PersonalAccountProperty mClearPersonalData;
    private PersonalAccountProperty mFinishProfileHmi;
    private PersonalAccountProperty mCancelProfileCreation;
    private PersonalAccountProperty mClearAllPopup;
    private PersonalAccountProperty mEventCpaConnected;
    private PersonalAccountProperty mMayBeLater;
    private PersonalAccountProperty mUpdateHmi;
    private PersonalAccountProperty mBlackScreen;


    /**
     * Profile property denoting initiated memory recall related ui changes.
     */
    private PersonalAccountProperty mInitiatedMemoryRecallUiChange;

    /**
     * Profile property denoting back button action.
     */
    private PersonalAccountProperty mBackPress;

    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * @brief Constructor of PersonalAccountPropertyPool Class.
     */
    private PersonalAccountPropertyPool() {
        // Initialize all profile properties
        mDriverDistraction = new PersonalAccountProperty(PersonalAccountConstants.Property.DRIVER_DISTRACTION);
        mServiceConnection = new PersonalAccountProperty(PersonalAccountConstants.Property
                .PROFILE_SERVICE_CONNECTION);
        mTuneKnobEnter = new PersonalAccountProperty(PersonalAccountConstants.Property.TUNE_KNOB_BROWSE_ENTER);
        mTuneKnobLeft = new PersonalAccountProperty(PersonalAccountConstants.Property.TUNE_KNOB_SCROLL_LEFT);
        mTuneKnobRight = new PersonalAccountProperty(PersonalAccountConstants.Property.TUNE_KNOB_SCROLL_RIGHT);
        mScreenOff = new PersonalAccountProperty(PersonalAccountConstants.Property.SCREEN_OFF);
        mAccountDelete = new PersonalAccountProperty(PersonalAccountConstants.Property.ACCOUNT_DELETING);
        mAccountSWitching = new PersonalAccountProperty(PersonalAccountConstants.Property.ACCOUNT_SWITCHING);
        mAccountSwitchCompleted = new PersonalAccountProperty(PersonalAccountConstants.Property
                .ACCOUNT_SWITCH_COMPLETED);
        mValetModeStatusChange = new PersonalAccountProperty(PersonalAccountConstants.Property
                .VALET_MODE_STATUS_CHANGES);
        mRvcStateChanged = new PersonalAccountProperty(PersonalAccountConstants.Property.RVC_STATE_CHANGED);
        mRestrictTabView = new PersonalAccountProperty(PersonalAccountConstants.Property.TAB_RESTRICTION_STATE_CHANGE);
        mClearPersonalData = new PersonalAccountProperty(PersonalAccountConstants.Property.CLEAR_PERSONAL_DATA);
        mFinishProfileHmi = new PersonalAccountProperty(PersonalAccountConstants.Property.FINISH_PROFILE_HMI);
        mCancelProfileCreation = new PersonalAccountProperty(PersonalAccountConstants.Property.CANCEL_PROFILE_SETUP);
        mEventCpaConnected =  new PersonalAccountProperty(PersonalAccountConstants.Property.EVENT_CPA);
        mMayBeLater =  new PersonalAccountProperty(PersonalAccountConstants.Property.MAYBE_LATER);
        mUpdateHmi = new PersonalAccountProperty(PersonalAccountConstants.Property.UPDATE_HMI);
        mBlackScreen = new PersonalAccountProperty(PersonalAccountConstants.Property.BLACK_SCREEN);


        mClearAllPopup = new PersonalAccountProperty(PersonalAccountConstants.Property.ACTION_CLEAR_POPUP);
        mInitiatedMemoryRecallUiChange = new PersonalAccountProperty(PersonalAccountConstants
                .Property.INITIATED_MEMORY_RECALL_UI_CHANGE);
        mBackPress = new PersonalAccountProperty(PersonalAccountConstants.Property.BACK_BUTTON);
        // Set default values.
        mServiceConnection.setData(UiConstants.SERVICE_CONNECTION_FAILED);
        mDriverDistraction.setData(PersonalAccountConstants.JudgmentState.NOT_RESTRICTED);
    }

    /**
     * @brief Method to get instance of PersonalAccountPropertyPool Class.
     * @return PersonalAccountPropertyPool.
     */
    public static PersonalAccountPropertyPool getInstance() {
        if (sInstance == null) {
            sInstance = new PersonalAccountPropertyPool();
        } else {
            TraceLog.log(Log.WARN, UiConstants.TAG, "Instance already exist");
        }
        return sInstance;
    }

    /**
     * @brief Method to get the profile observable property object.
     * @param propertyType : profile property type.
     * @return PersonalAccountProperty object.
     */
    public PersonalAccountProperty getObservable(int propertyType) {
        mLogUtility.info(LogUtilityConstants.PA_PROPERTY_POOL_GET_OBSERVABLE_PROPERTY_TYPE, propertyType);
        return getProfileProperty(propertyType);
    }

    /**
     * @brief Method will be accessed by getObservable() methods.
     * @param propertyType : profile property type.
     * @return PersonalAccountProperty object.
     */
    private PersonalAccountProperty getProfileProperty(int propertyType) {
        mLogUtility.info(LogUtilityConstants.PA_PROPERTY_POOL_PROPERTY_TYPE, propertyType);
        PersonalAccountProperty property = null;
        switch (propertyType) {

            case PersonalAccountConstants.Property.TUNE_KNOB_BROWSE_ENTER:
                property = mTuneKnobEnter;
                break;

            case PersonalAccountConstants.Property.TUNE_KNOB_SCROLL_LEFT:
                property = mTuneKnobLeft;
                break;

            case PersonalAccountConstants.Property.TUNE_KNOB_SCROLL_RIGHT:
                property = mTuneKnobRight;
                break;

            case PersonalAccountConstants.Property.DRIVER_DISTRACTION:
                property = mDriverDistraction;
                break;

            case PersonalAccountConstants.Property.PROFILE_SERVICE_CONNECTION:
                property = mServiceConnection;
                break;
            case PersonalAccountConstants.Property.ACCOUNT_DELETING:
                property = mAccountDelete;
                break;

            case PersonalAccountConstants.Property.SCREEN_OFF:
                property = mScreenOff;
                break;

            case PersonalAccountConstants.Property.ACCOUNT_SWITCHING:
                property = mAccountSWitching;
                break;

            case PersonalAccountConstants.Property.ACCOUNT_SWITCH_COMPLETED:
                property = mAccountSwitchCompleted;
                break;

            case PersonalAccountConstants.Property.VALET_MODE_STATUS_CHANGES:
                property = mValetModeStatusChange;
                break;

            case PersonalAccountConstants.Property.RVC_STATE_CHANGED:
                property = mRvcStateChanged;
                break;
            case PersonalAccountConstants.Property.TAB_RESTRICTION_STATE_CHANGE:
                property = mRestrictTabView;
                break;

            case PersonalAccountConstants.Property.CLEAR_PERSONAL_DATA:
                property = mClearPersonalData;
                break;

            case PersonalAccountConstants.Property.INITIATED_MEMORY_RECALL_UI_CHANGE:
                property = mInitiatedMemoryRecallUiChange;
                break;

            case PersonalAccountConstants.Property.FINISH_PROFILE_HMI:
                property = mFinishProfileHmi;
                break;

            case PersonalAccountConstants.Property.CANCEL_PROFILE_SETUP:
                property = mCancelProfileCreation;
                break;

            case PersonalAccountConstants.Property.BACK_BUTTON:
                property = mBackPress;
                break;

            case PersonalAccountConstants.Property.ACTION_CLEAR_POPUP:
                property = mClearAllPopup;
                break;

            case PersonalAccountConstants.Property.EVENT_CPA:
                property = mEventCpaConnected;
                break;

            case PersonalAccountConstants.Property.MAYBE_LATER:
                property = mMayBeLater;
                break;

            case PersonalAccountConstants.Property.UPDATE_HMI:
                property = mUpdateHmi;
                break;

            case PersonalAccountConstants.Property.BLACK_SCREEN:
                property = mBlackScreen;
                break;

            default:
                mLogUtility.info(LogUtilityConstants.PA_PROPERTY_POOL_GET_PROFILE_PROPERTY_NOT_SUPPORTED, propertyType);
                break;
        }
        return property;
    }
}
