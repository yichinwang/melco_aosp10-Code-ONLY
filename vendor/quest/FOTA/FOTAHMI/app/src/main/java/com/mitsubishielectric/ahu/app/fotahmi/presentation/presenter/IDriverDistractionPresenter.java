/**
 * @file      IDriverDistractionPresenter.java
 * @brief     Interface class for DriverDistractionPresenter
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Nimitha
 */

package com.mitsubishielectric.ahu.app.fotahmi.presentation.presenter;

import android.content.Context;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.IDriverDistractionView;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;

/**
 * @brief Interface class for DriverDistractionPresenter
 */
public interface IDriverDistractionPresenter {

    /**
     * @brief Method used to initialize the services.
     * @param context : Instance of Context.
     */
    void initialize(Context context);

    /**
     * @brief The function is to add the view.
     * @param driverDistractionView : View class reference
     */
    void addView(IDriverDistractionView driverDistractionView);

    /**
     * @brief The function is to remove the view.
     * @param driverDistractionView : View class object to be removed
     */
    void removeView(IDriverDistractionView driverDistractionView);

    /**
     * @brief Method to notify HMI when vehicle starts moving.
     * @param state : state of DriverDistraction RESTRICTED/NOT_RESTRICTED
     */
    void onVehicleMotionStateChanged(ERestrictionState state);

    /**
     * @brief Method to get driver distraction status.
     * @return int : Restriction state RESTRICTED/NOT_RESTRICTED
     */
    int getDriverDistractionStatus();

    /**
     * @brief Method used to set binder.
     * @param service : Instance of IBinder.
     */
    void setBinder(IBinder service);

    void onServiceDisconnected();

}
