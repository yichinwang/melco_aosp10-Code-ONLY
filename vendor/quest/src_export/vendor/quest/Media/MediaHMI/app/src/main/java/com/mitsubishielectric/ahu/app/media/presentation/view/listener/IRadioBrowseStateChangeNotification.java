/**
 * @file        IRecyclerViewClickListener.java
 * @brief       This file contains recyclerview the click event methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sridharan N
 */


package com.mitsubishielectric.ahu.app.media.presentation.view.listener;

public interface IRadioBrowseStateChangeNotification {

    /**
     * @brief Method to switch tab.
     * @param position : Tab position to switch
     */
    void switchTab(int position);

    /**
     * @brief Method to notify removing scan fragment from stack
     * @param fragmentId        : Id of fragment to remove from stack
     * @param clickedPosition   : Clicked position
     */
    void popFragment(int fragmentId, int clickedPosition);

    /**
     * @brief Method to notify removing scan fragment from stack
     */
    default void popScanFragment(){}
}
