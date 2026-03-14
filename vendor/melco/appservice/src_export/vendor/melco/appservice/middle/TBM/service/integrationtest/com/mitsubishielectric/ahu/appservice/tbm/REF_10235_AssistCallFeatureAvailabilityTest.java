/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.tbm.environment.assistcall.CallSendCmdEnvironment;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;

import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;

public class REF_10235_AssistCallFeatureAvailabilityTest extends CallSendCmdEnvironment {

    @Test
    public void testAssistCallFeatureAvailability() throws RemoteException {
        waitNotifyStartComplete();
        Assert.assertTrue(getTbmService().makeAssistCall(ECallType.TYPE_CALL_ASSIST));

        mSystemStateListener.onSystemStateChange(ESystemState.STANDBY);
        Assert.assertFalse(getTbmService().makeAssistCall(ECallType.TYPE_CALL_ASSIST));

        mSystemStateListener.onSystemStateChange(ESystemState.TIMED);
        setTbmPresence(false);
        Assert.assertFalse(getTbmService().makeAssistCall(ECallType.TYPE_CALL_ASSIST));

        setTbmPresence(true);
        setACallButtonPresence(false);
        Assert.assertFalse(getTbmService().makeAssistCall(ECallType.TYPE_CALL_ASSIST));

        setACallButtonPresence(true);
        Assert.assertTrue(getTbmService().makeAssistCall(ECallType.TYPE_CALL_ASSIST));
    }

    private void setTbmPresence(boolean isPresent) throws RemoteException {
        Mockito.doAnswer(invocation -> {
            VCByte vcByte = invocation.getArgument(1);
            vcByte.value = (byte) (isPresent ? 1 : 0);
            return 0;
        }).when(mVehicleConfigServiceReader).getByte(eq(TBM_PRESENT_KEY), any(VCByte.class));
    }

    private void setACallButtonPresence(boolean isPresent) throws RemoteException {
        Mockito.doAnswer(invocation -> {
            VCByte vcByte = invocation.getArgument(1);
            vcByte.value = (byte) (isPresent ? 1 : 0);
            return 0;
        }).when(mVehicleConfigServiceReader)
                .getByte(eq(ACALL_BUTTON_CONFIG_KEY), any(VCByte.class));
    }
}
