package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheft.processor;

/**
 * Serve for interaction AntitheftStateReceiver with AnthitheftProcessor to transmit AntitheftState
 */
public interface IAntitheftProcessorListener {
    /**
     * Transmit AntitheftState
     *
     * @param antitheftState AntitheftState (false - OFF; true - ON)
     */
    void onAntitheftStateChanged(boolean antitheftState);
}
