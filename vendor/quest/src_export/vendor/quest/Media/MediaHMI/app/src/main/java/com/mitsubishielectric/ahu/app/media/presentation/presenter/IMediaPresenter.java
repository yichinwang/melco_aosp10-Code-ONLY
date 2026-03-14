/**
 * @file        IMediaPresenter.java
 * @brief       This file contains the media presenter methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import android.content.Context;

import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;

/**
 * @brief   This interface is for
 * {@link com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaPresenterImpl}
 */
public interface IMediaPresenter extends IMediaBasePresenter {
    /**
     * Method to initialize media presenter
     */
    void initialize(Context context, int applicationType);

    /**
     * Method to de-initialize media presenter
     */
    void deInitialize();

    /**
     * Method to notify media initialize
     */
    void onMediaInitialize(boolean status);

    /**
     * Method to notify when media module in resume state.
     */
    void onMediaResume();

    /**
     * Method to notify when media module in pause state.
     */
    void onMediaPause();

    /**
     * @brief  Method to check whether radio service is bound to Hmi.
     * @return boolean : Service bound status.
     */
    boolean isRadioServiceBound();

    /**
     * @brief Method to notify wave band change.
     * @param sourceStateInfo : source state info.
     */
    void onWaveBandChanged(SourceStateInfo sourceStateInfo);

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    void sxmScreenNavigationEvent(String screen);

    /**
     * @brief  Method to check whether siriusxm service is bound to Hmi.
     * @return boolean : Service bound status.
     */
    boolean isSiriusServiceBound();

    /**
     * @brief  Method to get top activity.
     * @return int : returning if current top activity.
     */
    int getTopActivity();

    /**
     * @brief Method to notify ui mode change
     */
    void onNotifyConfigurationChanged();
}
