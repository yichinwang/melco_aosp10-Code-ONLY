/**
 * @file        IProfileModelInterface.java
 * @brief       IProfileModelInterface class provides common
 *              interface definitions of ProfileModel class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan.
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.keysense;

/**
 * @brief IProfileModelInterface class provides common interface definitions of Profile Model class.
 */
public interface IKeySenseModelInterface<T> {

    /**
     * @brief Interface to notify service connection status.
     * @param presenterListener : Instance of InterfaceModel.
     */
    void addPresenterListener(T presenterListener);

}

