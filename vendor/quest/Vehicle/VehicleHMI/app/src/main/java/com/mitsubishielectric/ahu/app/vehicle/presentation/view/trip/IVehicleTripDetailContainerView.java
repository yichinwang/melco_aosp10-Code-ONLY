/**
 * @file       IVehicleTripDetailContainerView.java
 * @brief      This Class provides Interface details of VehicleTripDetailContainerFragment Class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Susmita
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.trip;

import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.TripItem;

import java.util.ArrayList;

/**
 * @brief This Class provides Interface details of VehicleTripDetailContainerFragment Class.
 *        The below interface methods will be available for other classes to update the
 *        VehicleTripDetailContainerFragment Class.
 */
public interface IVehicleTripDetailContainerView {

    /**
     * @brief Interface for updating trip header.
     * @param tripId : Trip Id.
     */
    void updateTripDetailsHeader(int tripId);

    /**
     * @brief Interface to update trip detail list.
     * @param tripList : List of trip detail.
     */
    void updateTripDetails(ArrayList<TripItem> tripList);

    /**
     * @brief Interface to update changed trip detail list.
     * @param tripList : List of trip detail.
     */
    void updateChangedTripDetails(ArrayList<TripItem> tripList);

    /**
     * @brief Interface to enable reset button.
     * @param status : button enable status.
     */
    void enableResetButton(boolean status);

    /**
     * @brief interface to show reset button.
     * @param tripId : Trip Id.
     */
    void showResetButton(int tripId);

    /**
     * @brief Interface to update reset button text.
     * @param tripId : Trip Id.
     */
    void updateResetButtonText(int tripId);

    /**
     * @brief Interface to show scroll button.
     * @param visibility : boolean.
     */
    void showScrollButton(boolean visibility);

    /**
     * @brief Method to handle tune knob enter pressed.
     */
    void onTuneKnobEnterPressed();

    /**
     * @brief Method to handle tune knob right scroll.
     */
    void onTuneKnobRightScroll();

    /**
     * @brief Method to handle tune knob left scroll.
     */
    void onTuneKnobLeftScroll();
}
