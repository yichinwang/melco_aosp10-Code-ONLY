package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor.IInfotainmentStateControl;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.rearcamera.processor.IRearCameraDisplayStateProcessorListener;
import java.util.Objects;

public class RearViewCameraInfotainmentStateProcessor
        implements IRearCameraDisplayStateProcessorListener {
    private final IInfotainmentStateControl mInfotainmentStateControler;

    public RearViewCameraInfotainmentStateProcessor(
            IInfotainmentStateControl infotainmentStateControler) {
        mInfotainmentStateControler =
                Objects.requireNonNull(
                        infotainmentStateControler, "IInfotainmentStateControl parameter is null");
    }

    @Override
    public void onRearCameraDisplayStateChanged(ERearCameraDisplayState cameraDisplayState) {
        if (cameraDisplayState == ERearCameraDisplayState.REAR_CAMERA_DISPLAYED) {
            mInfotainmentStateControler.addState(EISState.CameraRear);
        } else {
            mInfotainmentStateControler.removeState(EISState.CameraRear);
        }
    }
}
