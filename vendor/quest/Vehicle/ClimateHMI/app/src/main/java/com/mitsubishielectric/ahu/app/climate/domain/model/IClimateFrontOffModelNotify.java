/**
 * @file IClimateFrontModelNotify.java
 * @brief IClimateFrontModelNotify class provides notify interface definitions
 * of ClimateFrontModel class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Nagarjuna.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model;

/**
 * @brief IClimateFrontModelNotify class provides notify interface definitions
 *        of ClimateFrontModel class.
 */
public interface IClimateFrontOffModelNotify {

    /**
     * @brief Interface to notify change in max defrost status.
     * @param maxDefrostStatus : Changed max defrost status.
     */
    void onMaxDefrostChanged(int maxDefrostStatus);

    /**
     * @brief Interface to notify change in front defrost status.
     * @param frontDefrostStatus : Changed front defrost status.
     */
    void onFrontDefrostChanged(int frontDefrostStatus);

    /**
     * @brief Interface to notify change in rear defrost status.
     * @param rearDefrostStatus : Changed rear defrost status.
     */
    void onRearDefrostChanged(int rearDefrostStatus);
}
