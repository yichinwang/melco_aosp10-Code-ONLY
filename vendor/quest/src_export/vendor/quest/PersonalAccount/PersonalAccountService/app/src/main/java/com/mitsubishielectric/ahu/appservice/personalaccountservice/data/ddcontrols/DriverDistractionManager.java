/**
 * @file        DriverDistractionManager.java
 * @brief       This class interacts with driver distraction service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Anila.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.ddcontrols;

import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.COUNTRY_CODE_HONG_KONG;

import android.os.RemoteException;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief This class interacts with driver distraction services.
 */
public class DriverDistractionManager {

    /**
     * Member variable to store static instance of DriverDistractionManager.
     */
    private static DriverDistractionManager sDriverDistractionManager = null;

    /**
     * Instance of DdJudgementListener for listening to the callbacks from Driver distraction
     * service
     */
    private final DdJudgmentListener mDdListener = new DdJudgmentListener();

    /**
     * Instance of IDriverDistractionListener
     */
    private IDriverDistractionListener mDriverDistractionListener;

    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogUtility = LogUtility
            .getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);

    /**
     * @brief Constructor of DriverDistractionManager
     */
    private DriverDistractionManager() {
    }

    /**
     * @brief Method to get instance of DriverDistractionManager class.
     *
     * @return DriverDistractionManager : Instance of DdControlManger class.
     */
    public static DriverDistractionManager getInstance() {
        if (sDriverDistractionManager == null) {
            sDriverDistractionManager = new DriverDistractionManager();
        }
        return sDriverDistractionManager;
    }

    /**
     * @brief Method to set driver distraction listener.
     * @param ddListener : Instance of IDriverDistractionListener.
     */
    public void setDriverDistractionListener(IDriverDistractionListener ddListener) {
        if (ddListener != null) {
            mDriverDistractionListener = ddListener;
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DISTRACTION_MNGR_SET_DISTRACTION_LISTENER_INSTANCE_NULL);
        }
    }

    /**
     * @brief Method to get judgement state using judgement type.
     * @param judgementType : JudgementType.
     * @return ERestrictionState : Restriction state; Not restricted 0; restricted 1.
     */
    @Nullable
    public ERestrictionState getJudgementState(EJudgmentType judgementType) {
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DISTRACTION_MNGR_GET_JUDGEMENT_STATE_ENTRY);
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DISTRACTION_MNGR_GET_JUDGEMENT_STATE, judgementType.toString());
        ERestrictionState restrictionState = null;
        try {
            DdControlServiceManager ddControlServiceManager = DdControlServiceManager.getInstance();
            if (ddControlServiceManager != null) {
                restrictionState = ddControlServiceManager.getJudgmentState(judgementType);
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_DISTRACTION_MNGR_GET_JUDGEMENT_STATE, restrictionState.toString());
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_DISTRACTION_MNGR_GET_JUDGEMENT_NULL);
            }
        } catch (RemoteException remoteException) {
            mLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_DISTRACTION_MNGR_GET_JUDGEMENT_REMOTE_EXCEPTION);
        }

        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DISTRACTION_MNGR_GET_JUDGEMENT_STATE_EXIT);
        return restrictionState;
    }

    /**
     * @brief Method to subscribe to different judgementType listener.
     */
    public void subscribe() {
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DISTRACTION_MNGR_SUBSCRIBE_ENTRY);
        int countryCode = PersonalAccountManager.getAccountManagerInstance().getCountryCode();
        try {
            DdControlServiceManager ddControlServiceManager = DdControlServiceManager.getInstance();
            if (ddControlServiceManager != null) {
                if (countryCode == COUNTRY_CODE_HONG_KONG) {
                    ddControlServiceManager.subscribe(EJudgmentType.Type1, mDdListener);
                } else {
                    ddControlServiceManager.subscribe(EJudgmentType.Type4, mDdListener);
                }
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_DISTRACTION_MNGR_SUBSCRIBE_INSTANCE_NULL);
            }
        } catch (RemoteException remoteException) {
            mLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_DISTRACTION_MNGR_SUBSCRIBE_REMOTE_EXCEPTION);
        }
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DISTRACTION_MNGR_SUBSCRIBE_EXIT);
    }

    /**
     * @brief Method to unsubscribe to different judgementType listener.
     */
    public void unsubscribe() {
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DISTRACTION_MNGR_UNSUBSCRIBE_ENTRY);
        try {
            int countryCode = PersonalAccountManager.getAccountManagerInstance().getCountryCode();
            DdControlServiceManager ddControlServiceManager = DdControlServiceManager.getInstance();
            if (ddControlServiceManager != null) {
                if (countryCode == COUNTRY_CODE_HONG_KONG) {
                    ddControlServiceManager.unsubscribe(EJudgmentType.Type1, mDdListener);
                } else {
                    ddControlServiceManager.unsubscribe(EJudgmentType.Type4, mDdListener);
                }
            } else {
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_DISTRACTION_MNGR_UNSUBSCRIBE_INSTANCE_NULL);
            }
        } catch (IllegalStateException illegalStateException) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DISTRACTION_MNGR_UNSUBSCRIBE_REMOTE_EXCEPTION);
        } catch (RemoteException remoteException) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DISTRACTION_MNGR_UNSUBSCRIBE_REMOTE_EXCEPTION);
        }
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DISTRACTION_MNGR_UNSUBSCRIBE_EXIT);
    }

    /**
     * @breif Listener interface to be implemented to notify state change of driver distraction.
     */
    public interface IDriverDistractionListener {

        /**
         * @brief Function is invoked when a driver distraction state changed.
         * @param judgementType : judgement Type of driver distraction.
         * @param restrictionState : State of Driver Distraction restricted/ non restricted.
         */
        void notifyRestrictionStateChanged(int judgementType,
                                           int restrictionState);
    }

    /**
     * @brief This listener class is used to listen driver distraction state change.
     */
    private class DdJudgmentListener extends IJudgmentListener.Stub {

        /**
         * @brief This method will called when driver distraction state change occurs.
         * @param eJudgmentType : type of vehicle status judgment.
         * @param eRestrictionState : state of restricted or non restricted.
         */
        @Override
        public void onStateChanged(EJudgmentType eJudgmentType,
                                   ERestrictionState eRestrictionState) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DISTRACTION_MNGR_ONSTATE_CHANGED_ENTRY);
            if (mDriverDistractionListener != null) {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_DISTRACTION_MNGR_ONSTATE_CHANGED_TYPE, eJudgmentType.toString());
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_DISTRACTION_MNGR_ONSTATE_CHANGED_STATE, eRestrictionState.toString());
                int restrictionState = (eRestrictionState.equals(ERestrictionState.RESTRICTED))
                        ? PersonalAccountConstants.JudgmentState.RESTRICTED :
                        PersonalAccountConstants.JudgmentState.NOT_RESTRICTED;
                int countryCode = PersonalAccountManager.getAccountManagerInstance().getCountryCode();
                if (countryCode == COUNTRY_CODE_HONG_KONG) {
                    mDriverDistractionListener
                            .notifyRestrictionStateChanged(PersonalAccountConstants.JudgmentType.TYPE_1,
                                    restrictionState);
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_DISTRACTION_MNGR_ONSTATE_CHANGED_JUDGMENT_TYPE,
                            PersonalAccountConstants.JudgmentType.TYPE_1);
                } else {
                    mDriverDistractionListener
                            .notifyRestrictionStateChanged(PersonalAccountConstants.JudgmentType.TYPE_4,
                                    restrictionState);
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_DISTRACTION_MNGR_ONSTATE_CHANGED_JUDGMENT_TYPE,
                            PersonalAccountConstants.JudgmentType.TYPE_4);
                }
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_DISTRACTION_MNGR_ONSTATE_CHNGD_LISTNER_NULL);
            }
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DISTRACTION_MNGR_ONSTATE_CHANGED_EXIT);
        }
    }
}
