/**
 * @file       ClimateWidgetDetailsOffModel.java
 * @brief      ClimateWidgetDetailsOffModel model class manage to manage the data details.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.widget;

import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;

/**
 * @brief class to handel the data communication between the service.
 */
public class ClimateWidgetDetailsOffModel implements IClimateWidgetDetailsOffModel {

    /**
     * @brief Method to add button press status.
     * @param pressStatus Button press status.
     */
    @Override
    public void setPowerButtonStatus(int pressStatus) {
        HvacServiceInterfaceManager.getInstance().toggleClimatePower(HvacServiceInterfaceConstants
                .FeatureKind.HVAC_POWER, pressStatus);
    }
}
