package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAutoSwitchOnMode;

public interface IAutoSwitchOnSettingReqStateProcessor {
    void onAutoSwitchOnSettingReqStateNotification(EAutoSwitchOnMode eAutoSwitchOnMode);
}
