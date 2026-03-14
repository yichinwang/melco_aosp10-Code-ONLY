/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EACallButtonConfig;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.ITBMConfigurationProvider;
import com.mitsubishielectric.ahu.appservice.tbm.isminteraction.ISystemStateProcessorListener;

import java.util.Objects;

/**
 * Class which implements check for the possibility of making the A-Call
 */
public final class ACallEnableControl implements IACallEnableControl,
                                                 ISystemStateProcessorListener {
    private ESystemState mSystemState = ESystemState.UNKNOWN;
    private ITBMConfigurationProvider mConfigurationProvider;

    public ACallEnableControl(ITBMConfigurationProvider configurationProvider) {
        mConfigurationProvider = Objects.requireNonNull(configurationProvider,
                                                        "ConfigProvider can't be null");
    }

    @Override
    public boolean isACallEnabled() {
        return (isACallButtonEnabled() && isACallButtonPresent());
    }

    @Override
    public void onSystemStateChanged(ESystemState systemState) {
        mSystemState = systemState;
    }

    private boolean isACallButtonEnabled() {
        if (!mConfigurationProvider.isTBMPresent()) return false;

        boolean enabled = false;
        switch (mConfigurationProvider.getACallButtonConfig()) {
            case HARD_WIRED_TBM_DIRECT:
            case HARD_WIRED_HU_SELECTION:
            case REMOTE_TBM_DIRECT:
            case REMOTE_HU_SELECTION:
                enabled = true;
                break;
            case ABSENT:
            case NOT_USED:
            default:
                break;
        }

        return enabled;
    }

    private boolean isACallButtonPresent() {
        boolean present = false;

        switch (mSystemState) {
            case IDLE:
            case TIMED:
            case FULL:
            case PARTIAL:
                present = true;
                break;
            default:
                break;
        }

        return present;
    }
}
