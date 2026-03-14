/**
 * @file        IDabInfoPopup.java
 * @brief       This file contains the Dab Info popup interface methods.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Aysha
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import android.graphics.Bitmap;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;

public interface IDabInfoPopup {

    /**
     * @brief This function will be invoked when the another fragment is selected
     *        in the Multi Page view
     */
    default void onInfoClicked() {
    }

    /**
     * @brief This function will be send album art image
     * @param albumArt : Album art image
     */
    default void setAlbumArtBitmap(Bitmap albumArt) {
    }

    /**
     * @brief This function will be invoked when the another fragment is selected
     *        in the Multi Page view
     * @param mDabLinkingStatus : Store dab linking active status.
     * @param mFmLinkingStatus  : Store fm linking active status.
     * @param mDlTextStatus     : Store the dl text
     */
    default void setMetaDataInfo(MetaInfo metaDataInfo, Boolean mDabLinkingStatus,
                                 boolean mFmLinkingStatus, String mDlTextStatus) {
    }

    default void updateFailureText(String text){

    }

    /**
     * @brief This function will be change the background color of info button
     */
    default void setbackgroundIcon() {
    }
}
