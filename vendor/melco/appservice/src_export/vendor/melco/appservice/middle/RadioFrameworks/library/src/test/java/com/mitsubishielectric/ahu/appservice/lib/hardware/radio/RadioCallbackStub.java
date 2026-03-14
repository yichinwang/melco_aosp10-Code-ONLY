package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import java.util.List;

public class RadioCallbackStub extends RadioTuner.Callback {
    @Override
    public void onCurrentProgramInfoChanged(RadioManager.ProgramInfo info) {

        System.out.println("onCurrentProgramInfoChanged is Called !!\n" + info);
    }

    @Override
    public void onTunerStateChanged(@RadioManager.TunerStatus int tunerStatus) {

        System.out.println("onTunerStateChanged is Called !!  " + tunerStatus);
    }

    @Override
    public void onScanProgress(int progress) {

        System.out.println("onScanProgress is Called !!  " + progress);
    }

    @Override
    public void onStationListUpdated() {

        System.out.println("onStationListUpdated is Called !!  ");
    }

    @Override
    public void onStationListUpdatedItem(List<RadioManager.ProgramInfo> lists) {

        System.out.println("onStationListUpdatedItem is Called !!\n  " + lists);
    }

    @Override
    public void onServiceChanged(RadioManager.ProgramInfo info) {

        System.out.println("onServiceChanged is Called !!\n  " + info);
    }

    @Override
    public void onAntennaStateChange(boolean connected) {

        System.out.println("onAntennaStateChange is Called !!  " + connected);
    }

    @Override
    public void onFailedServiceChanged() {

        System.out.println("onFailedServiceChanged is Called !!  ");
    }

}
