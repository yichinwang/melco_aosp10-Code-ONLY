/**
 * @file IClimateFrontBaseModelNotify.java
 * @brief This Class provides Interface details of Climate Front Base Model Class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Anila
 */

package com.mitsubishielectric.ahu.app.climate.domain.model;

/**
 * @brief IClimateFrontBaseModelNotify class provides notify interface definitions
 *          of ClimateBaseFrontModel class.
 */
public interface IClimateFrontBaseModelNotify {

    /**
     * @brief Interface to get the Climate Power status.
     */
    void onClimateStatusChanged(int climateStatus);
}
