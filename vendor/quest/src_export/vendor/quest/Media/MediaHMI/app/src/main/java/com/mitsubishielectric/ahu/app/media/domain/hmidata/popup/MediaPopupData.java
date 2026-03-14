/**
 * @file        MediaPopupData.java
 * @brief       This class is responsible for storing popup properties.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jimmy Venattu
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.popup;

/**
 * @brief Class for storing popup properties.
 */
public class MediaPopupData {

    /**
     * Variable to store popup call back
     */
    protected IMediaPopupCallback mMediaPopupCallback;
    /**
     * Variable to store popup info
     */
    protected MediaPopupInfo mMediaPopupInfo;

    /**
     * Constructor
     */
    public MediaPopupData() {
        /**
         * Empty constructor
         */
    }
}
