package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor.IInfotainmentStateControl;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IInfotainmentStateProcessor;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class InfotainmentStateVcpuInputProcessor
        implements IInfotainmentStateProcessor, IInfotainmentStateVcpuInputUpdater {
    private final IInfotainmentStateControl mInfotainmentStateControler;
    private List<EISState> mPreviousStates;

    public InfotainmentStateVcpuInputProcessor(
            IInfotainmentStateControl infotainmentStateControler) {
        mInfotainmentStateControler =
                Objects.requireNonNull(
                        infotainmentStateControler, "IInfotainmentStateControl parameter is null");
    }

    @Override
    public synchronized void deactivateState(EISState infotainmentState) {
        final boolean isStateRemoved = mPreviousStates.remove(infotainmentState);
        if (isStateRemoved) {
            mInfotainmentStateControler.removeState(infotainmentState);
        }
    }

    @Override
    public synchronized void onInfotainmentState(List<EISState> states) {
        List<EISState> inputStatesBackup = new ArrayList<>(states);
        List<EISState> newStates = new ArrayList<>(states);
        List<EISState> nonExistentStates = mPreviousStates;

        if (mPreviousStates != null) {
            newStates.removeAll(mPreviousStates);
            nonExistentStates.removeAll(inputStatesBackup);
            for (EISState state : nonExistentStates) {
                mInfotainmentStateControler.removeState(state);
            }
        }
        for (EISState state : newStates) {
            mInfotainmentStateControler.addState(state);
        }
        mPreviousStates = inputStatesBackup;
    }
}
