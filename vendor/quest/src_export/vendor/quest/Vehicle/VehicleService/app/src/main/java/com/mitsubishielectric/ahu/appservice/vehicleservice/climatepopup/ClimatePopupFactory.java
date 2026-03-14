/**
 * @file      ClimatePopupFactory.java
 * @brief     This class ClimatePopupFactory to get the all the related to the pop up and view update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.BlowerNavModePopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.BlowerNavSpeedPopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateAlternateRearBlowerPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateNavAutoPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateNavDefrostPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateNavOffOnPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateNavTempPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.DriverNavComfortPopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.PassengerNavComfortPopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusDrvPsgTempSeatOffPopUp;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusDrvPsgTempSeatPopUp;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusDrvPsgTempSyncedPopUp;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusDrvTempAndSeatPopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusDrvTempPopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusPsgTempAndSeatPopUp;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusPsgTempPopUp;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl.BlowerNavModeWlPopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl.BlowerNavSpeedWlPopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl.ClimateNavAutoWlPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl.ClimateNavDefrostWlPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl.ClimateNavOffOnWlPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl.ClimateNavTempWlPopupBuilder;

/**
 * @brief Class to provide the driver and passenger details driver temp.
 */
public class ClimatePopupFactory {

    /**
     * Default constructor.*/
    private ClimatePopupFactory() {

    }

    /**
     * @brief Class to provide the Builder class to manage the details.
     */
    public static class Builder {

        /**
         * @brief Method to get the driver passenger temprecture pop up.
         * @param context Current context instance.
         * @return StatusDrvPsgTempSyncedPopUp view class instance.
         */
        public static StatusDrvPsgTempSyncedPopUp.Builder createDrvPsgSyncedTemp(Context context) {
            return StatusDrvPsgTempSyncedPopUp.Builder.newInstance(context);
        }

        /**
         * @brief Method to get the driver passenger seat temperature pop up.
         * @param context Current context instance.
         * @return StatusDrvPsgTempSeatPopUp view class instance.
         */
        public static StatusDrvPsgTempSeatPopUp.Builder createDriverPassengerTempSeat(Context context) {
            return StatusDrvPsgTempSeatPopUp.Builder.newInstance(context);
        }

        /**
         * @brief Method to get the driver seat temprecture pop up.
         * @param context Current context instance.
         * @return StatusDrvTempAndSeatPopUpBuilder view class instance.
         */
        public static StatusDrvTempAndSeatPopUpBuilder.Builder createDriverTemSeat(Context context) {
            return StatusDrvTempAndSeatPopUpBuilder.Builder.newInstance(context);
        }

        /**
         * @brief Method to get the passenger seat temp pop up.
         * @param context Current context instance.
         * @return StatusPsgTempAndSeatPopUp view class instance.
         */
        public static StatusPsgTempAndSeatPopUp.Builder createPsgTemSeat(Context context) {
            return StatusPsgTempAndSeatPopUp.Builder.newInstance(context);
        }

        /**
         * @brief Method to get the driver seat temprecture pop up.
         * @param context Current context instance.
         * @return StatusDrvTempAndSeatPopUpBuilder view class instance.
         */
        public static StatusDrvPsgTempSeatOffPopUp.Builder createDriverPassengerTempSeatOff(Context context) {
            return StatusDrvPsgTempSeatOffPopUp.Builder.newInstance(context);
        }

        /**
         * @brief Method to get the driver temp pop up.
         * @param context Current context instance.
         * @return StatusDrvTempAndSeatPopUpBuilder view class instance.
         */
        public static StatusDrvTempPopUpBuilder.Builder createDriverTemp(Context context) {
            return StatusDrvTempPopUpBuilder.Builder.newInstance(context);
        }

        /**
         * @brief Method to get the psg seat temp pop up.
         * @param context Current context instance.
         * @return StatusDrvTempAndSeatPopUpBuilder view class instance.
         */
        public static StatusPsgTempPopUp.Builder createPassengerTemp(Context context) {
            return StatusPsgTempPopUp.Builder.newInstance(context);
        }

        /**
         * @brief Method to get the climate off pop up.
         * @param context Current context instance.
         * @return ClimateNavOffOnPopupBuilder view class instance.
         */
        public static ClimateNavOffOnPopupBuilder.Builder createClimateNavOff(Context context) {
            return ClimateNavOffOnPopupBuilder.Builder.newInstance(context);
        }

        /**
         * @brief Method to get the climate auto pop up.
         * @param context Current context instance.
         * @return ClimateNavAutoPopupBuilder view class instance.
         */
        public static ClimateNavAutoPopupBuilder.Builder createClimateNavAuto(Context context) {
            return ClimateNavAutoPopupBuilder.Builder.newInstance(context);
        }

        /**
         * @brief Method to get the climate temp pop up.
         * @param context Current context instance.
         * @return ClimateNavTempPopupBuilder view class instance.
         */
        public static ClimateNavTempPopupBuilder.Builder createClimateNavTemp(Context context) {
            return ClimateNavTempPopupBuilder.Builder.newInstance(context);
        }

        /**
         * @brief Method to get the climate blower pop up.
         * @param context Current context instance.
         * @return BlowerNavSpeedPopUpBuilder view class instance.
         */
        public static BlowerNavSpeedPopUpBuilder.Builder createClimateNavBlowerSpeed(Context context) {
            return BlowerNavSpeedPopUpBuilder.Builder.newInstance(context);
        }

        /**
         * @brief Method to get the climate blower mode pop up.
         * @param context Current context instance.
         * @return BlowerNavSpeedPopUpBuilder view class instance.
         */
        public static BlowerNavModePopUpBuilder.Builder createClimateNavBlowerMode(Context context) {
            return BlowerNavModePopUpBuilder.Builder.newInstance(context);
        }

        /**
         * @brief Method to get the climate blower mode pop up.
         * @param context Current context instance.
         * @return BlowerNavSpeedPopUpBuilder view class instance.
         */
        public static ClimateNavDefrostPopupBuilder.Builder createClimateNavDefMode(Context context) {
            return ClimateNavDefrostPopupBuilder.Builder.newInstance(context);
        }

        /*Wl vehicle pop up*/
        /**
         * @brief Method to get the climate blower mode pop up.
         * @param context Current context instance.
         * @return BlowerNavSpeedPopUpBuilder view class instance.
         */
        public static BlowerNavModeWlPopUpBuilder.Builder createClimateNavBlowerWlMode(Context context) {
            return BlowerNavModeWlPopUpBuilder.Builder.newInstance(context);
        }

        /**
         * @brief Method to get the climate auto pop up.
         * @param context Current context instance.
         * @return ClimateNavAutoPopupBuilder view class instance.
         */
        public static ClimateNavAutoWlPopupBuilder.Builder createClimateNavWlAuto(Context context) {
            return ClimateNavAutoWlPopupBuilder.Builder.newInstance(context);
        }

        /**
         * @brief Method to get the climate off pop up.
         * @param context Current context instance.
         * @return ClimateNavOffOnPopupBuilder view class instance.
         */
        public static ClimateNavOffOnWlPopupBuilder.Builder createClimateWlNavOff(Context context) {
            return ClimateNavOffOnWlPopupBuilder.Builder.newInstance(context);
        }

        /**
         * @brief Method to get the climate auto pop up.
         * @param context Current context instance.
         * @return ClimateNavAutoPopupBuilder view class instance.
         */
        public static ClimateNavAutoWlPopupBuilder.Builder createClimateWlNavAuto(Context context) {
            return ClimateNavAutoWlPopupBuilder.Builder.newInstance(context);
        }

        /**
         * @brief Method to get the climate blower mode pop up.
         * @param context Current context instance.
         * @return BlowerNavSpeedPopUpBuilder view class instance.
         */
        public static ClimateNavDefrostWlPopupBuilder.Builder createClimateWlNavDefMode(Context context) {
            return ClimateNavDefrostWlPopupBuilder.Builder.newInstance(context);
        }

        /**
         * @brief Method to get the climate temp pop up.
         * @param context Current context instance.
         * @return ClimateNavTempPopupBuilder view class instance.
         */
        public static ClimateNavTempWlPopupBuilder.Builder createClimateWlNavTemp(Context context) {
            return ClimateNavTempWlPopupBuilder.Builder.newInstance(context);
        }

        /**
         * @brief Method to get the climate temp pop up.
         * @param context Current context instance.
         * @return ClimateNavTempPopupBuilder view class instance.
         */
        public static DriverNavComfortPopUpBuilder.Builder createComfortDrvPopup(Context context) {
            return DriverNavComfortPopUpBuilder.Builder.newInstance(context);
        }

        /**
         * @brief Method to get the climate temp pop up.
         * @param context Current context instance.
         * @return ClimateNavTempPopupBuilder view class instance.
         */
        public static PassengerNavComfortPopUpBuilder.Builder createComfortPsgPopup(Context context) {
            return PassengerNavComfortPopUpBuilder.Builder.newInstance(context);
        }

        /**
         * @brief Method to get the climate blower pop up for bottom menu bar.
         * @param context Current context instance.
         * @return BlowerNavSpeedPopUpBuilder view class instance.
         */
        public static BlowerNavSpeedWlPopUpBuilder.Builder createClimateWlNavBlowerSpeed(Context context) {
            return BlowerNavSpeedWlPopUpBuilder.Builder.newInstance(context);
        }

        /**
         * @brief Method to get the climate alternate rear blower warning popup.
         * @param context Current context instance.
         * @return ClimateNavOffOnPopupBuilder view class instance.
         */
        public static ClimateAlternateRearBlowerPopupBuilder.Builder
            createClimateAlternateRearWarningPopup(Context context) {
            return ClimateAlternateRearBlowerPopupBuilder.Builder.newInstance(context);
        }
    }
}