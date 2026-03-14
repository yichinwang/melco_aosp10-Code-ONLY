/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.ELTEStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ESignalStrength;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaSignalStatusChange;
import com.mitsubishielectric.ahu.appservice.tbm.ITbmService;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.environment.TbmEnvironment;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;

import org.junit.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class REF_10225_SignalStatusSubscriptionTest extends TbmEnvironment {

    private static final ELTEStatus LTE_STATUS = ELTEStatus.STATE_LTE_H_PLUS;
    private static final ESignalStrength SIGNAL_STRENGTH = ESignalStrength.SIGNAL_STRENGTH_LEVEL_4;

    private ICpuComServiceListener mTbmNotificationHandler;

    @Override
    public void setExternalInteractions() throws RemoteException {
        notifyAppStartWithDelay(100);
        setVehicleParameters(EArchitectureType.ATL_MI, EVehicleModel.R1L_MX);

        doAnswer(invocation -> {
            mTbmNotificationHandler = invocation.getArgument(1);
            return null;
        }).when(mCpuComService).subscribeListCB(anyList(), any(ICpuComServiceListener.class));
    }

    @Test
    public void testOnSignalStatChanged() throws RemoteException {
        CpuCommand command = new CpuCommand(0x40, 0x81, new byte[17]);
        command.data[6] = 5;
        command.data[10] = 4;
        testOnSignalStatChangedGeneric(command);

        command = new CpuCommand(0x40, 0x82, new byte[33]);
        command.data[21] = 5;
        command.data[27] = 4;
        restartTbmService(() -> setVehicle(EArchitectureType.ATL_HI, EVehicleModel.R1L_WL));
        testOnSignalStatChangedGeneric(command);

        command = new CpuCommand(0x40, 0x94, new byte[10]);
        command.data[3] = 2;
        command.data[6] = 4;
        restartTbmService(() -> setVehicle(EArchitectureType.PNET, EVehicleModel.R1L_HDCC22));
        testOnSignalStatChangedGeneric(command);
    }

    private void testOnSignalStatChangedGeneric(CpuCommand command) throws RemoteException {
        waitNotifyStartComplete();

        IFcaSignalStatusChange signalStatusChange = mock(IFcaSignalStatusChange.class);
        ITbmService tbmService = getTbmService();
        tbmService.registerSignalStatusChange(signalStatusChange);
        mTbmNotificationHandler.onReceiveCmd(command);

        verify(signalStatusChange).onLTEStatusChanged(LTE_STATUS);
        verify(signalStatusChange).onSigStatChanged(SIGNAL_STRENGTH);
    }
}
