/**
 * @file      ISiriusBrowseSelectorListener.java
 * @brief     Interface for SiriusBrowseSelector Listener
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Richu
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

/**
 * @brief This interface is for
 *        {@link SiriusxmBrowseFragment}.
 */
public interface ISiriusBrowseSelectorListener {

    /**
     * @brief Method to notify Music click.
     */
    void siriusMusicSelected();

    /**
     * @brief Method to notify Sports click.
     */
    void siriusSportsSelected();

    /**
     * @brief Method to notify News click.
     */
    void siriusNewsSelected();

    /**
     * @brief Method to notify Talk click.
     */
    void siriusTalkSelected();

}
