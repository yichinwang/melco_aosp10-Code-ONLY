/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol;

public interface JudgmentDisableInterface {
    /**
     * This method disables Driver Distraction restrictions.
     *
     * @param disable: boolean flag sets disable to on
     */
    void toggleDisable(boolean disable);

    /**
     * This method returns the current Driver Distraction state.
     *
     * @return boolean flag of DDC state
     */
    boolean isDdControlEnabled();
}
