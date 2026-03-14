/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class LoadShedInfotainmentStateProcessorTest {

    @Mock private IInfotainmentStateVcpuInputUpdater mIInfotainmentStateControlMock;

    private LoadShedInfotainmentStateProcessor mLoadShedInfotainmentStateProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mLoadShedInfotainmentStateProcessor =
                new LoadShedInfotainmentStateProcessor(mIInfotainmentStateControlMock);
    }

    @Test
    public void onAppStop() {
        mLoadShedInfotainmentStateProcessor.onAppStop();

        verify(mIInfotainmentStateControlMock, times(1)).deactivateState(EISState.LoadShed);
        verifyNoMoreInteractions(mIInfotainmentStateControlMock);
    }

    @Test
    public void onAppStart() {
        mLoadShedInfotainmentStateProcessor.onAppStart();

        verifyZeroInteractions(mIInfotainmentStateControlMock);
    }

    @Test
    public void onAppRestart() {
        mLoadShedInfotainmentStateProcessor.onAppRestart();

        verifyZeroInteractions(mIInfotainmentStateControlMock);
    }

    @Test
    public void onAppResume() {
        mLoadShedInfotainmentStateProcessor.onAppResume();

        verifyZeroInteractions(mIInfotainmentStateControlMock);
    }
}
