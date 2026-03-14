package com.mitsubishielectric.ahu.appservice.ota.rb.cpucom;

public interface IIgnitionStateListener {
    // AtlLo,AеlMi,AеlHi Data2 values
    int IGNITION_INITIAL = 0;
    int IGNITION_OFF_WithoutKey = 1;
    int IGNITION_OFF = 2;
    int IGNITION_ACC = 3;
    int IGNITION_ON = 4;
    int IGNITION_PRE_START = 5;
    int IGNITION_START = 6;
    int IGNITION_CRANKING = 7;
    int IGNITION_ON_ENG_ON = 8;
    int IGNITION_PRE_ACC = 9;
    int IGNITION_PRE_OFF = 10;
    int IGNITION_SNA = 15;

    // PNet Data2 values
    int IGN_LK = 0;
    int IGN_ACC = 3;
    int IGN_RUN = 4;
    int IGN_START = 5;
    int SNA = 7;

    void onIgnition(final int state);
}
