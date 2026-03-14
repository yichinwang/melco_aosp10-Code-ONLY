/**
 * @file        AlexaAdapterManagerLogId.java
 * Class used to store the values of AlexaAdapterManager logdog id constants.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

/**
 * Class used to store the values of AlexaAdapterManager logdog id constants.
 */
public class AlexaAdapterManagerLogId {

    /**
     * Logdog Id 2000050 is the function Id defined for AlexaAdapter.
     * The header 2000050 is reserved for test debug logs.
     * Alexa Adapter Manager(AAM) logdog header value range is 2000051 ~ 2000150.
     */
    public static final int ALEXA_ADAPTER_MGR_HEADER_ID_START = 2000050;

    /**
     * Log dog header for id for debug logs.
     */
    public static final int AAM_DEBUG_LOG = ALEXA_ADAPTER_MGR_HEADER_ID_START;


    //Add new header above this range
    public static final int ALEXA_ADAPTER_HEADER_ID_END
            = ALEXA_ADAPTER_MGR_HEADER_ID_START + 100;

    private AlexaAdapterManagerLogId() {
    }
}
