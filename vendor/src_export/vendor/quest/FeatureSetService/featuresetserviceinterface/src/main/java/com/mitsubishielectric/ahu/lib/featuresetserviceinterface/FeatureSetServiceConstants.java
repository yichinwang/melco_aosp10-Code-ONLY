/**
 * @file FeatureSetServiceConstants.java
 * @brief This class is for saving FeatureSetService definitions constants values used across the
 * module.
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Vivek V T
 */

package com.mitsubishielectric.ahu.lib.featuresetserviceinterface;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

public class FeatureSetServiceConstants {

    /**
     * Heated Seat Levels
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface HeatedSeatLevel {
        int ABSENT = 0;
        int LEVEL_1 = 1;
        int LEVEL_2 = 2;
        int LEVEL_3 = 3;
    }

    /**
     * Heated Steering Wheel Levels
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface HeatedSteeringWheelLevel {
        int ABSENT = 0;
        int LEVEL_1 = 1;
        int LEVEL_2 = 2;
        int LEVEL_3 = 3;
    }
}
