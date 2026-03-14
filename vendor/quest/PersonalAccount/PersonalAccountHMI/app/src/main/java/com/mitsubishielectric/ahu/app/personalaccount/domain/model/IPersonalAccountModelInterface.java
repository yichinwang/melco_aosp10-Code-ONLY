/**
 * @file        IProfileModelInterface.java
 * @brief       IProfileModelInterface class provides common
 *              interface definitions of ProfileModel class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan.
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

/**
 * @brief IProfileModelInterface class provides common interface definitions of Profile Model class.
 */
public interface IPersonalAccountModelInterface<T> {

    /**
     * @brief Interface to notify start of profile property observation.
     */
    void startObserving();

    /**
     * @brief Interface to notify stop of profile property observation.
     */
    void stopObserving();

    /**
     * @brief Interface to notify service connection status.
     * @param presenterListener : Instance of InterfaceModel.
     */
    void addPresenterListener(T presenterListener);

}

