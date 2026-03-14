/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.configprovider;

/**
 * Interface for reading PROXI parameters
 */
public interface ITBMConfigurationProvider {
    /**
     * read Assist_Call_Button_Config parameter
     * @return assist-call button config - EACallButtonConfig
     */
    EACallButtonConfig getACallButtonConfig();

    /**
     * read TBM_Present parameter
     * @return true if TBM is Present, false otherwise
     */
    boolean isTBMPresent();

    /**
     * check PROXI parameter PROXI_USB_CONNECTION_PRESENT
     * @return true if PROXI_USB_CONNECTION_PRESENT == 1, false otherwise
     */
    boolean getUsbConnectionPresent();
}
