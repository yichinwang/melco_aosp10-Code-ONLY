/**
 * @file        ISiriusxmSetNotificationView.java
 * @brief       This file contains the siriusxm set notification view interface methods.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anisha
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;

/**
 * @brief This interface is for
 *        {@link SiriusxmSetArtistNotificationFragment}.
 */
public interface ISiriusxmSetNotificationView extends IMediaBaseView {

    /**
     * @brief Method to load channel information.
     * @param channelInfo : Object of channel info.
     */
    void onNotifyChannelChange(ChannelInfo channelInfo);

}
