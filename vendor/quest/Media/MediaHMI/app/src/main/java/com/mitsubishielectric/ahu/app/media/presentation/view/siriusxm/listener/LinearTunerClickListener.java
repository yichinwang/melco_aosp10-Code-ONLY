/**
 * @file       LinearTunerClickListener.java.
 * @brief      This file contains Siriusxm LinearTunerClickListener
 *             interface methods.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Hemen.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener;

/**
 * @brief This interface is for SiriusxmLinearTunerFragment class.
 */
@FunctionalInterface
public interface LinearTunerClickListener {

    /**
     * @brief Method for on clicking item on adapter row.
     * @param pos : Clicked item position.
     */
    void onItemClick(int pos);
}
