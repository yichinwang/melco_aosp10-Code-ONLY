package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

public class RadioDiagCallbackStub extends RadioTunerDiag.Callback {

    @Override
    public void onCurrentProgramInfoChanged(RadioManager.ProgramInfo info) {

        System.out.println("Diag onCurrentProgramInfoChanged is Called!! " + info);
    }

    @Override
    public void onTunerStateChanged(@RadioManager.TunerStatus int tunerStatus) {

        System.out.println("Diag onTunerStateChanged is Called!! " + tunerStatus);
    }
}
