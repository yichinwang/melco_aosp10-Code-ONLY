/**
 * @file IClimateModelInterface.java
 * @brief IClimateModelInterface class provides common interface definitions of ClimateModel class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Navaneeth K. R.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;

import java.util.List;

/**
 * @brief IClimateModelInterface class provides common interface definitions of ClimateModel class.
 */
public interface IClimateModelInterface<InterfaceModelT> {

    /**
     * @brief Interface to notify start of climate property observation.
     */
    void startObserving();

    /**
     * @brief Interface to notify stop of climate property observation.
     */
    void stopObserving();

    /**
     * @brief Interface to check whether climate property is supported.
     * @param propertyName Climate property name.
     */
    int isPropertySupported(int propertyName);

    /**
     * @brief Interface to get supported climate property.
     */
    List<ClimateProperty> getSupportedProperties();

    /**
     * @brief Interface to notify service connection status.
     * @param presenterListener Instance of InterfaceModel.
     */
    void addPresenterListener(InterfaceModelT presenterListener);
}

