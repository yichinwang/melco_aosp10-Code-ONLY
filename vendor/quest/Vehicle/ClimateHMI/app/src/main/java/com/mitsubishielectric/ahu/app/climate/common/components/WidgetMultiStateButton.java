/**
 * @file WidgetMultiStateButton.java
 * @brief WidgetMultiStateButton class provides multi state button, Which handel different state of a button
 *        according to the given drawables {@see setImageList()} method, According to is it sets the
 *        High mode.
 *        Handel the switch between different states of the button and changes the drawable on each click
 *        on button,
 *        It rotated the states once it reaches to high.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta.
 * */

package com.mitsubishielectric.ahu.app.climate.common.components;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;

/**
 * @brief MultiStateButton loads Relative for given Custom States properties.
 */
public class WidgetMultiStateButton extends MultiStateButton {

    /**
     * Instance for the background layout.
     */
    protected View mBackgroundView;

    /**
     * @brief Method invokes when view is created.
     * @param context : Application Context.
     */
    public WidgetMultiStateButton(Context context) {
        super(context);
    }

    /**
     * @brief Method invokes when view is created.
     * @param context : Application Context.
     * @param attrs : AttributeSet , additional information/attribute for button.
     */
    public WidgetMultiStateButton(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    /**
     * @brief Method invokes when view is created.
     * @param context : Application Context.
     * @param attrs : AttributeSet , additional information/attribute for button.
     * @param defStyle : Default button style.
     */
    public WidgetMultiStateButton(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    /**
     * @brief Method invokes when view is created.
     * @param context : Application Context.
     * @param attrs : AttributeSet , additional information/attribute for button.
     * @param defStyleRes : Default button style.
     */
    public WidgetMultiStateButton(Context context, AttributeSet attrs, int defStyleAttr,
                            int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    /**
     * @breif Method to get the heat mode controller view.
     * @return Controller view.
     */
    @Override
    protected void initSeatView() {
        View view;
        LayoutInflater inflater = (LayoutInflater) mContext.getSystemService(
                Context.LAYOUT_INFLATER_SERVICE);
        if (inflater !=  null) {
            if (mIndicatorPosition == Constants.INDICATOR_POSITION_RIGHT) {
                view = inflater.inflate(R.layout.climate_widget_seat_controler_view, null);
            } else {
                view = inflater.inflate(R.layout.climate_widget_left_seat_controller_view, null);
            }
            mHeatedSeat = view.findViewById(R.id.heated_seat);
            mIndicatorImage = view.findViewById(R.id.level_indicator);
            mSeatName = view.findViewById(R.id.seat_name);
            mLevelOne = view.findViewById(R.id.level_1);
            mLevelTwo = view.findViewById(R.id.level_2);
            mLevelThree = view.findViewById(R.id.level_3);
            mBackgroundView = view.findViewById(R.id.layout_background);

            removeAllViews();
            addView(view);
        }
    }

    /**
     * @breif Method to refresh background. Theme issue fix for  CACDF-137479
     * @param activity : Activity context.
     */
    public void refreshBackground(Context activity) {
        mBackgroundView.setBackground(
                Util.getDrawableResource(
                        activity,
                        ResourceConstants.WIDGET_MULTI_STATE_BUTTON_BG)
        );
    }
}