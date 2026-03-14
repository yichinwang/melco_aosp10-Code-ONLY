package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.switchoffdoor.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESwitchOffDoorMode;

public interface ISwitchOffDoorStateProcessorListener {
    void onSwitchOffDoorStateChanged(ESwitchOffDoorMode eSwitchOffDoorMode);
}
