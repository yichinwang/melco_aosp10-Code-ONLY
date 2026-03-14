/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESwitchOffTimeout;

public interface ISwitchOffTimeoutSettingProcessor {

    /**
     * This method to be called when switchOffTimeoutSetting changed with enum value
     *
     * <p>Do not remove - this method still uses by some services
     *
     * @param switchOffTimeout, new switchOffTimeout value - ESwitchOffTimeout
     */
    void onSwitchOffTimeoutSettingNotification(ESwitchOffTimeout switchOffTimeout);

    /**
     * This method to be called when switchOffTimeoutSetting changed with integer value
     *
     * @param switchOffTimeout, new switchOffTimeout value - int from 0 to 65334
     */
    boolean onSwitchOffTimeoutSettingNotification(int switchOffTimeout);
}
