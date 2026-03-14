package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.bootdaemonfinish;

import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.MainHuStatusRequestCommand;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EScreenProgress;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class HuStatusRequestTest {

    private HuStatusRequest huStatusRequest;

    @Mock private ICpuComSender mCpuComSender;
    @Mock private ICpuCommandFactory mCpuComFactory;

    @Before
    public void init() {
        huStatusRequest = new HuStatusRequest(mCpuComSender, mCpuComFactory);
    }

    @Test
    public void bootDaemonFinished() {
        when(mCpuComFactory.createMainHuStatusRequestCommand())
                .thenReturn(new MainHuStatusRequestCommand());
        huStatusRequest.bootDaemonFinished(EScreenProgress.BLACK_SCREEN);
        verify(mCpuComFactory, times(1)).createMainHuStatusRequestCommand();
        verify(mCpuComSender, times(1)).sendCommand(isA(MainHuStatusRequestCommand.class));
    }
}
