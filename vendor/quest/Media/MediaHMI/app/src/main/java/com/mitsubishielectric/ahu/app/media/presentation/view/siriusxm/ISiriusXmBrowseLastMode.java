/**
 * @file      ISiriusXmBrowseLastMode.java
 * @brief     Interface for SiriusxmBrowseFragment lastMode selected
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Richu
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

/**
 * @brief This interface is for
 *        {@link SiriusxmBrowseFragment}.
 */
public interface ISiriusXmBrowseLastMode {

    /**
     * @brief Method to set Sirius browse last fragment.
     * @param lastFragment : Last fragment.
     */
    void setSiriusBrowseLastMode(int lastFragment);

    /**
     * @brief  Method to get Sirius browse last fragment.
     * @return int : Last fragment.
     */
    int getSiriusBrowseLastMode();
}