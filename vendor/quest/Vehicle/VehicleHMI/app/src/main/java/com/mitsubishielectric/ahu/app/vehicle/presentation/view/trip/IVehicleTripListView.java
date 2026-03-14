/**
 * @file       IVehicleTripListView.java
 * @brief      This Class provides Interface details of VehicleTripListFragment Class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.trip;

import java.util.ArrayList;

/**
 * @brief This Class provides Interface details of VehicleTripListFragment Class.
 *        The below interface methods will be available for other classes to update the
 *        VehicleTripListFragment Class.
 */
public interface IVehicleTripListView {

    /**
     * @brief Interface to update the trip list items.
     *        Interface provided by VehicleTripListFragment Class to update the trip list items.
     * @param tripList : List of trip items that need to added in VehicleTripListFragment.
     */
    void updateTripList(ArrayList<Integer> tripList);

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
