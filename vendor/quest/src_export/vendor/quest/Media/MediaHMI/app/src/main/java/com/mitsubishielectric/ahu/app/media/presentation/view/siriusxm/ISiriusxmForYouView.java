/**
 * @file      ISiriusxmForYouView.java
 * @brief     Interface between SiriusxmForYouFragment and its presenter
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Richu
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ForYouInfo;

import java.util.List;

/**
 * @brief This interface is for
 *        {@link SiriusxmForYouFragment}.
 */
public interface ISiriusxmForYouView extends IMediaBaseView {

    /**
     * @brief To notify forYou list to the view.
     * @param forYouInfoList : List of For you channel info.
     */
    void onNotifyForYouList(List<ForYouInfo> forYouInfoList);

    /**
     * @brief To notify adapter change.
     */
    void onNotifyAdapterChange();
}
