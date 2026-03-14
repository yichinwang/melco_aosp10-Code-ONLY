/**
 * @file       IComfortWidgetModelNotifier.java
 * @brief      IComfortWidgetModelNotifier class to manage the communication between the model
 *             class and the presenter.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.widget;

/**
 * @brief Class to provide the interface between model and presenter class.
 */
public interface IComfortWidgetModelNotifier {

    /**
     * @breif Method gets called on service connection.
     */
    void onServiceConnected();

    /**
     * @breif Method gets called on service disconnection.
     */
    void onServiceConnectionError();
}
