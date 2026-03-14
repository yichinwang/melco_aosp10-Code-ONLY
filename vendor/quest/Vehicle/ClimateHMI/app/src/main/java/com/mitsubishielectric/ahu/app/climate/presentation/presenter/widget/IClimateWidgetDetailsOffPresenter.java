/**
 * @file       IClimateWidgetDetailsOffPresenter.java
 * @brief      IClimateWidgetDetailsOffPresenter Presenter interface structure class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget;

/**
 * @brief Interface structure class for the Presenter class.
 */
public interface IClimateWidgetDetailsOffPresenter {

    /**
     * @breif Method to update the Power Button press status.
     * @param pressStatus Button press status.
     */
    void setClimatePowerStatus(int pressStatus);

    /**
     * @brief Method for detecting the touch event.
     */
    void onViewTouchEvent(int viewId, boolean isPressed);
}
