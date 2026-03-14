package com.mitsubishielectric.ahu.appservice.ota.rb.cpucom;

public interface IEngineRPMListener {
    int EngineRPM_SNA = 0xFFFF;
    int SPEED_INITIAL = 0;
    void onSpeedChanged(final int speed);
}
