/**
 * @file       StatusNotificationHandler.java
 * @brief      StatusNotificationHandler class provides all functionality related
 *             to status bar handler.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.statusbar;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.ClimatePopUpController;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacServiceManager;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Class to provide the data handler of the status notification.
 */
public class StatusNotificationHandler extends Handler {

    /*
     * Instance of the Handler*/
    private static Handler sHandler = null;

    /**
     * @breif Default constructor
     */
    private StatusNotificationHandler() {

    }

    /**
     * @breif Method to get the sHandler instance.
     * @return Handler.
     */
    static Handler getStatusUpdater() {
        if (sHandler == null) {
            sHandler = new StatusNotificationHandler();
        }
        return sHandler;
    }

    /**
     * @brief Method to handle the message and data details.
     * @param msg Current message.
     */
    @Override
    public void handleMessage(Message msg) {
        super.handleMessage(msg);

        if (msg != null) {
            Bundle bundle = msg.getData();
            int actionId = bundle.getInt(ClimatePopUpConstant.StatusIntentDetails
                    .CLIMATE_STATUS_DATA);
            ClimatePopUpController.getInstance().setStatusbarActionId(actionId);
            int status = HvacServiceManager.getInstance()
                    .getHvacPowerStatus(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER);
            if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.OFF) {
                if (ComfortSeatServiceManager.getInstance().getDrvAvailability()
                        && ComfortSeatServiceManager.getInstance().getPsgAvailability()) {
                    ClimatePopUpController.getInstance().openStatusClimateOffPopUp(actionId);
                } else {
                    //No need to show
                }
            } else {
                manageStatusPopup(actionId);
            }
        }
    }

    /**
     * @breif Method to handle the action created front the status bar from the
     *        comfort icon.
     * @param actionId Current action id.
     */
    private void manageStatusPopup(int actionId) {
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "actionId : " + actionId);
        ComfortSeatServiceManager comfortSeatServiceManager = ComfortSeatServiceManager.getInstance();
        switch (actionId) {
            case ClimatePopUpConstant.StatusBarActionType.DRIVER_TEMP:
                if (comfortSeatServiceManager.getTempDriverSide()
                        == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                    if (comfortSeatServiceManager.getDrvAvailability()) {
                        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, " MSP DT openComfortDetailsPager");
                        ClimatePopUpController.getInstance()
                                .openComfortDetailsPager(HvacServiceInterfaceConstants.TempZone.DRIVER);

                    } else {
                        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "MSP DT openClimateTempView");
                        ClimatePopUpController.getInstance()
                                .openClimateTempView(HvacServiceInterfaceConstants.TempZone.DRIVER, false);
                    }
                } else {
                    if (comfortSeatServiceManager.getPsgAvailability()) {
                        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, " MSP DT openComfortDetailsPager RHD");
                        ClimatePopUpController.getInstance()
                                .openComfortDetailsPager(HvacServiceInterfaceConstants.TempZone.PASSENGER);

                    } else {
                        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "MSP DT openClimateTempView");
                        ClimatePopUpController.getInstance()
                                .openClimateTempView(HvacServiceInterfaceConstants.TempZone.DRIVER, false);
                    }
                }
                break;

            case ClimatePopUpConstant.StatusBarActionType.PASSENGER_TEMP:
                if (comfortSeatServiceManager.getTempDriverSide()
                        == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                    if (comfortSeatServiceManager.getPsgAvailability()) {
                        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, " MSP PT openComfortDetailsPager");
                        ClimatePopUpController.getInstance()
                                    .openComfortDetailsPager(HvacServiceInterfaceConstants.TempZone.PASSENGER);
                    } else {
                        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, " MSP PT openClimateTempView");
                        ClimatePopUpController.getInstance()
                                .openClimateTempView(HvacServiceInterfaceConstants.TempZone.PASSENGER, false);
                    }
                } else {
                    if (comfortSeatServiceManager.getDrvAvailability()) {
                        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, " MSP PT openComfortDetailsPager RHD");
                        ClimatePopUpController.getInstance()
                                    .openComfortDetailsPager(HvacServiceInterfaceConstants.TempZone.DRIVER);
                    } else {
                        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, " MSP PT openClimateTempView");
                        ClimatePopUpController.getInstance()
                                .openClimateTempView(HvacServiceInterfaceConstants.TempZone.PASSENGER, false);
                    }
                }
                break;

            case ClimatePopUpConstant.StatusBarActionType.DRIVER_COMFORT:
                ClimatePopUpController.getInstance()
                        .openComfortDetailsPager(HvacServiceInterfaceConstants.TempZone.DRIVER);
                break;

            case ClimatePopUpConstant.StatusBarActionType.PASSENGER_COMFORT:
                ClimatePopUpController.getInstance()
                        .openComfortDetailsPager(HvacServiceInterfaceConstants.TempZone.PASSENGER);
                break;

            case  ClimatePopUpConstant.StatusBarActionType.STARING_COMFORT:
                if (comfortSeatServiceManager.getSeatDriverSide()
                        == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                    TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, " MSP SW openComfortDetailsPager");
                    ClimatePopUpController.getInstance()
                            .openComfortDetailsPager(HvacServiceInterfaceConstants.TempZone.DRIVER);
                } else {
                    TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, " MSP SW openComfortDetailsPager");
                    ClimatePopUpController.getInstance()
                            .openComfortDetailsPager(HvacServiceInterfaceConstants.TempZone.PASSENGER);
                }
                break;

            default:
                TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG,
                        "Action not supported : " + actionId);
        }
    }
}
