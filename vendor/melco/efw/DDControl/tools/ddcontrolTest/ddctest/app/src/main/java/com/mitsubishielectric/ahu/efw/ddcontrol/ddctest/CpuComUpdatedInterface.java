package com.mitsubishielectric.ahu.efw.ddcontrol.ddctest;

public interface CpuComUpdatedInterface {
    void onSpeedUpdated(int speed);

    void onShiftLeverUpdated(String shiftLeverPosition);

    void onParkingBrakeUpdated(String parkingBrakeState);
}
