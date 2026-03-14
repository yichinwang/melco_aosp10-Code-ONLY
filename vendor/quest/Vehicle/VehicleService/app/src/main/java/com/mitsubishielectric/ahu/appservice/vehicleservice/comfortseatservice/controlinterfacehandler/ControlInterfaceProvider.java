/**
 * @file       ControlInterfaceProvider.java
 * @brief      ControlInterfaceProvider class to provide the api detail binder to the control related api and
 *             provide primary interface validation for the control input data.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.controlinterfacehandler;

import static com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants.COMFORT_SEAT_TAG;

import android.util.Log;

import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ControlItem;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortControlInterface;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortControlListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Class to handle the api related to the control details.
 */
public class ControlInterfaceProvider {

    /**
     * Binder instance
     */
    private static final IComfortControlInterface.Stub API_INTERFACE
            = new IComfortControlInterface.Stub() {

                /**
                 * @brief This interface is provide the current update status from the control page.
                 */
                @Override
                public void setControlItemStatus(int controlItemId, int controlState) {

                    TraceLog.log(Log.INFO, COMFORT_SEAT_TAG, "setControlItemStatus:" + controlItemId);

                    /*
                     * Validating the input.*/
                    if (!ControlInputValidation.isValidDetails(controlItemId, controlState)) {
                        String errorMsg = Constant.INVALID_DETAILS + Constant.INVALID_STATUS
                                + Constant.INVALID_SET_METHOD;
                        TraceLog.log(Log.INFO, COMFORT_SEAT_TAG, "errorMsg");
                    } else {

                        /*
                         * Updating the details*/
                        ControlInterfaceUpdateHandler.getInstance()
                                .updateControlItemStatus(controlItemId, controlItemId);
                    }
                }

                /**
                 * @brief This interface is provide the data update listener.
                 */
                @Override
               public void setComfortControlListener(IComfortControlListener listener) {
                    /*
                     * Validating the input reference.*/
                    if (!ControlInputValidation.isValidListener(listener)) {
                        TraceLog.log(Log.INFO, COMFORT_SEAT_TAG, "Given Listener is Null");
                    } else {
                        ControlNotificationManager.getInstance().registerListener(listener);
                    }
                }

                /**
                * @brief This interface is used to get current status details from the control item.
                * @return ComfortFeature : Current status..
                */
                @Override
               public ControlItem getControlItemStatus(int controlItemId) {

                    ControlItem controlItem = null;
                    /*
                     * Validating the id.*/
                    if (!ControlInputValidation.isValidControlItemId(controlItemId)) {
                        String errorMsg = Constant.INVALID_DETAILS + Constant.INVALID_GET_METHOD;
                        TraceLog.log(Log.INFO, COMFORT_SEAT_TAG, "errorMsg");
                    } else {
                        TraceLog.log(Log.INFO, "getControlItemStatus", "getControlItemDetails");
                        /*
                         * Returning the details*/
                        controlItem = ControlCurrentStatus.getInstance().getControlItemDetails(controlItemId);

                    }
                    return controlItem;
                }
            };

    /**
     * @breif Class instance.
     */
    private static ControlInterfaceProvider sControlApiProvider;

    /**
     * @brief Default constructor.
     */
    private ControlInterfaceProvider() {

    }

    /**
     * @breif Single tone method to provide the reference.
     * @return Class reference.
     */
    public static synchronized ControlInterfaceProvider getInstance() {
        if (sControlApiProvider == null) {
            sControlApiProvider = new ControlInterfaceProvider();
        }
        return sControlApiProvider;
    }

    /**
     * @breif Method to provide the api Binder objecr.
     * @return Binder object.
     */
    public IComfortControlInterface getInterface() {
        return API_INTERFACE;
    }
}
