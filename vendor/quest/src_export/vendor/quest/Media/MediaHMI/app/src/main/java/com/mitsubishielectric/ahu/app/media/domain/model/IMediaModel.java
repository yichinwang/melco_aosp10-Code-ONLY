/**
 * @file        IMediaModel.java
 * @brief       This file contains the media model methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import android.content.Context;

/**
 * @brief   This interface is for
 *          {@link com.mitsubishielectric.ahu.app.media.domain.model.MediaModelImpl}
 */
public interface IMediaModel extends IMediaBaseModel {

    /**
     * Method to initialize MediaModel
     */
    void initialize(Context context, int applicationType);

    /**
     * Method to de-initialize MediaModel
     */
    void deInitialize();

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
     * @brief  Method to check whether siriusxm service is bound to Hmi.
     * @return boolean : Service bound status.
     */
    boolean isSiriusServiceBound();

    /**
     * @brief  Method to get top activity.
     * @return int : returning if current top activity.
     */
    int getTopActivity();

}
