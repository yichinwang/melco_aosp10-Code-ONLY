/**
 * @file       IEngModeMainView.java
 * @brief      This Class provides Interface details of EngModeMainFragment Class.
 *             The below interface methods will be available for other classes to update the
 *             EngModeMainFragment Class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.presentation.view;

/**
 * @brief This Class provides Interface details of EngModeMainFragment Class.
 *        The below interface methods will be available for other classes to update the
 *        EngModeMainFragment Class.
 */
public interface IEngModeMainView {
    /**
     * @brief Interface to update the EngMode view.
     *        Interface provided by EngModeMainFragment Class to switch the engmode view
     *        to EngModeDetailsFragment.
     */
    void updateEngModeDetailsView();

    /**
     * @brief Interface to update the EngMode view.
     *        Interface provided by EngModeMainFragment Class to switch the engmode view
     *        to EngModeListFragment.
     */
    void updateEngModeListView();

    /**
     * @brief Interface to exitEngMode.
     */
    void exitEngMode();
}
