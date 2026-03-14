/**
 * @file        IWlBasePager.java
 * @brief       Interface to be implemented by fragments which need to be displayed
 *              in the multipager.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.common.components.wl;

import androidx.viewpager.widget.PagerAdapter;

import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;

/**
 * @brief Interface to be implemented by fragments which need to be displayed in the multipager.
 */
public interface IWlBasePager extends IBasePager {
    /**
     * @brief This function will be invoked when the current fragment is selected
     *        in the Multi Page view
     */
    void onPageSelected();

    /**
     * @brief This function will be invoked when the another fragment is selected
     *        in the Multi Page view
     */
    void onPageUnSelected();

    /**
     * @brief : This function will be invoked when a tab is clicked in the Multi Pager view.tab may
     *           be in enabled or disabled state.If enabled, status-True and False otherwise.
     * @param status :Status of the tab.true-Enabled, false otherwise
     */
    default void onTabClicked(boolean status) {
    }

    /**
     * @brief : This function will be invoked when a tab is clicked in the Multi Pager view.tab may
     *           be in enabled or disabled state.If enabled, status-True and False otherwise.
     * @param tab : Tabview on which click event happened
     * @param status : Status of the tab.true-Enabled, false otherwise
     */
    default void onTabClicked(WlTabItemView tab, boolean status) {
    }

    /**
     * @brief : This call back method will be invoked when a tabs state has changed. If enabled,
     *          status-True and False otherwise.
     * @param status :Status of the tab.true-Enabled, false otherwise
     */
    default void onTabStateChanged(boolean status) {
    }

    /**
     * @brief : This function will return the position of the fragment in the Viewpager.
     * @return : int - Position of the fragment in the viewpager. POSITION_NONE if the item is no
     *           longer present in the adapter.
     */
    default int getPagePosition() {
        return PagerAdapter.POSITION_NONE;
    }

    /**
     * @brief : this method will set the position of the frgament in the viewpager.
     * @param pagePosition : Position of the fragment in the viewpager.
     */
    default void setPagePosition(int pagePosition) {

    }

    /**
     * @brief : This function will be invoked when a tab is touched in the Multi Pager view.tab may
     *           be in enabled or disabled state.If enabled, status-True and False otherwise.
     * @param tab : Tabview on which touch event happened
     * @param status : Status of the tab.true-Enabled, false otherwise
     */
    default void onTabTouched(WlTabItemView tab, boolean status) {
    }

    /**
     * @brief : This method will be called when a page in the view pager start swiping.
     */
    default  void onPageSwipeInitiated() {

    }
}
