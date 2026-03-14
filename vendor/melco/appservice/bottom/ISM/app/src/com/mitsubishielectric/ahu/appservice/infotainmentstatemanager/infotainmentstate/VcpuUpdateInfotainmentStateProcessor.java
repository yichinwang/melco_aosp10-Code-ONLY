package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EVcpuUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor.IInfotainmentStateControl;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuupdatestate.processor.IVcpuUpdateStateProcessorListener;
import java.util.Objects;

public class VcpuUpdateInfotainmentStateProcessor implements IVcpuUpdateStateProcessorListener {
    private final IInfotainmentStateControl mInfotainmentStateControler;

    public VcpuUpdateInfotainmentStateProcessor(
            IInfotainmentStateControl infotainmentStateControler) {
        mInfotainmentStateControler =
                Objects.requireNonNull(
                        infotainmentStateControler, "IInfotainmentStateControl parameter is null");
    }

    @Override
    public void onVcpuUpdateStateChanged(EVcpuUpdateState state) {
        if (state == EVcpuUpdateState.ON) {
            mInfotainmentStateControler.addState(EISState.VcpuUpdate);
        } else {
            mInfotainmentStateControler.removeState(EISState.VcpuUpdate);
        }
    }
}
