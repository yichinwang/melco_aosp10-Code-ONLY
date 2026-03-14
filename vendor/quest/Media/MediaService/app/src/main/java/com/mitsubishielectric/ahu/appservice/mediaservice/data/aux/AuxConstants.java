/**
 * @file       AuxConstants.java
 * @brief      Contains constants values for AUX service.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Abdul Haleem A
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.aux;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief Contains constants values for AUX service
 */
public class AuxConstants {

    /**
     * Constant to denote binder type.
     */
    public static final String AUX_BINDER_TYPE = "binderType";

    /**
     * String constant to denote "AuxManager"
     */
    public static final String TAG = "AuxManager";

    /**
     * Constant for keeping AUX availability status
     */
    public static final int AUX_AVAILABILITY_STATUS = 0;

    /**
     * All aux connection status constants will be added here
     */
    @IntDef({AuxConstants.VcpuConnectionStatus.CONNECTED,
            AuxConstants.VcpuConnectionStatus.DISCONNECTED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface VcpuConnectionStatus {
        int DISCONNECTED = 0;
        int CONNECTED = 1;
    }
}
