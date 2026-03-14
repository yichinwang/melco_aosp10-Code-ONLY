/**
 * @file        IPresetPopupPagerListClickListener.java
 * @brief       This file contains the preset popup click listener interface methods
 *              fragment of dab browse fragments
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana VG
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

public interface IPresetPopupPagerListClickListener {

    void onClick(Object item, int position);

    void onLongClick(Object item, int position);
}
