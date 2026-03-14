/**
 * @file IClimateWidgetDetailsOffInterface.java
 * @brief IClimateWidgetDetailsOffInterface class manage  structure of the Climate widget
 *        off view class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.widget;

import android.view.View;

/**
 * @brief Interface class to provide the Climate off view class structure
 */
public interface IClimateWidgetDetailsOffInterface {

    /**
     * @breif Method to init the fragment view details.
     * @param view Current fragment view instance.
     */
    void initView(View view);

    /**
     * @brief Method to handle the view press status.
     * @param id Current press view id.
     * @param pressStatus Button press status value.
     */
    void onViewTouchEvent(int id, int pressStatus);

}
