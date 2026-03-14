/**
 * @file        IRecyclerViewClickListener.java
 * @brief       This file contains recyclerview the click event methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sridharan N
 */


package com.mitsubishielectric.ahu.app.media.presentation.view.listener;

import android.view.View;

public interface IRecyclerViewClickListener {

    /**
     * @brief Onclick listener
     * @param view : object of View
     * @param position : of Item
     */
    void onClick(View view, int position);

    /**
     * @brief onLong listener
     * @param view     : object of View
     * @param position : of Item
     */
    default void onLongClick(View view, int position) {

    }

    /**
     * @brief onTouch listener
     * @param highlightPosition : of Highlight item
     */
    default void onTouch(int highlightPosition) {

    }
}
