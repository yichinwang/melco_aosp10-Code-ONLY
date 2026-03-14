/**
 * @file SeatsShortcutMultiStateButton.java
 * @brief SeatsShortcutMultiStateButton class provides multi state button, Which handel different state of a button
 *        according to the given drawables {@see setImageList()} method, According to is it sets the
 *        High mode.
 *        Handel the switch between different states of the button and changes the drawable on each click
 *        on button,
 *        It rotated the states once it reaches to high.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Merlin Thomas.
 * */

package com.mitsubishielectric.ahu.app.climate.common.components;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;

import com.mitsubishielectric.ahu.app.climate.R;

/**
 * @brief MultiStateButton for Comfort shortcuts.
 */
public class SeatsShortcutMultiStateButton extends MultiStateButton {
    /**
     * @brief Method invokes when view is created.
     * @param context : Application Context.
     */
    public SeatsShortcutMultiStateButton(Context context) {
        super(context);
    }

    /**
     * @brief Method invokes when view is created.
     * @param context : Application Context.
     * @param attrs : AttributeSet , additional information/attribute for button.
     */
    public SeatsShortcutMultiStateButton(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    /**
     * @brief Method invokes when view is created.
     * @param context : Application Context.
     * @param attrs : AttributeSet , additional information/attribute for button.
     * @param defStyle : Default button style.
     */
    public SeatsShortcutMultiStateButton(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    /**
     * @brief Method invokes when view is created.
     * @param context : Application Context.
     * @param attrs : AttributeSet , additional information/attribute for button.
     * @param defStyleRes : Default button style.
     */
    public SeatsShortcutMultiStateButton(Context context, AttributeSet attrs, int defStyleAttr,
                                         int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    /**
     * @breif Method to get the heat mode controller view.
     * @return Controller view.
     */
    @Override
    protected void initSeatView() {
        LayoutInflater inflater = (LayoutInflater) mContext.getSystemService(
                Context.LAYOUT_INFLATER_SERVICE);
        if (inflater !=  null) {
            View view = inflater.inflate(R.layout.comfort_seats_shortcut_view, null);
            mHeatedSeat = view.findViewById(R.id.heated_seat);
            mSeatName = view.findViewById(R.id.seat_name);
            mLevelOne = view.findViewById(R.id.level_1);
            mLevelTwo = view.findViewById(R.id.level_2);
            mLevelThree = view.findViewById(R.id.level_3);

            removeAllViews();
            addView(view);
        }
    }

}
