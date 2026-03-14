/**
 * @file        ISiriusxmMetadataView.java
 * @brief       This file contains the siriusxm tune control view interface methods.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;

/**
 * @brief This interface is for
 *        {@link SiriusxmTuneControlFragment}.
 */
public interface ISiriusxmTuneControlView extends IMediaBaseView {

    /**
     * @brief Method to load channel information.
     * @param channelInfo : Currently playing channel info.
     */
    void onNotifyCurrentChannelChange(ChannelInfo channelInfo);

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    void sxmScreenNavigationEvent(String screen);
}
