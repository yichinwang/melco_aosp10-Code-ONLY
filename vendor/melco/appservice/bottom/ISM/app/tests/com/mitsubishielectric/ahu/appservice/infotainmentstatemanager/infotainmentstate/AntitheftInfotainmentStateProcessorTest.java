/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate;

import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor.IInfotainmentStateControl;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class AntitheftInfotainmentStateProcessorTest {
    @Mock private IInfotainmentStateControl mInfotainmentStateControllerMock;

    @InjectMocks private AntitheftInfotainmentStateProcessor mAntitheftInfotainmentStateProcessor;

    @Test
    public void onAntitheftStateChangedAddState() {
        mAntitheftInfotainmentStateProcessor.onAntitheftStateChanged(true);
        verify(mInfotainmentStateControllerMock).addState(EISState.AntiTheft);
    }

    @Test
    public void onAntitheftStateChangedRemoveState() {
        mAntitheftInfotainmentStateProcessor.onAntitheftStateChanged(false);
        verify(mInfotainmentStateControllerMock).removeState(EISState.AntiTheft);
    }
}
