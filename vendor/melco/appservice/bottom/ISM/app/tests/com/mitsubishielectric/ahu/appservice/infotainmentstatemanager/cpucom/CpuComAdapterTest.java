package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
})
@PrepareForTest({CpuComServiceErrorListener.class, MLog.class})
public class CpuComAdapterTest {
    @Mock CpuComManager mCpuComManagerMock;

    @Mock private CpuComServiceErrorListener mCpuComServiceErrorListener;

    private CpuComAdapter uut;

    CpuCommand mFakeCommand1 = new CpuCommand();
    ICpuComServiceListener mFakeListener =
            new ICpuComServiceListener() {
                @Override
                public void onReceiveCmd(CpuCommand cpuCommand) throws RemoteException {}

                @Override
                public IBinder asBinder() {
                    return null;
                }
            };

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        uut = new CpuComAdapter(mCpuComManagerMock, mCpuComServiceErrorListener);
    }

    @Test
    public void sendCommand() {
        uut.sendCommand(mFakeCommand1);
        verify(mCpuComManagerMock, times(1)).sendCmd(mFakeCommand1);
    }

    @Test
    public void subscribeListener() {
        uut.subscribeListener(mFakeCommand1, mFakeListener);

        verify(mCpuComManagerMock, times(1)).subscribeCB(mFakeCommand1, mFakeListener);
    }

    @Test
    public void subscribeListenerCommandList() {
        List<CpuCommand> fakeList = new ArrayList<>();
        uut.subscribeListenerCommandList(fakeList, mFakeListener);
        verify(mCpuComManagerMock, times(1)).subscribeListCB(fakeList, mFakeListener);
    }

    @Test
    public void unsubscribeListener() {
        uut.unsubscribeListener(mFakeCommand1, mFakeListener);

        verify(mCpuComManagerMock, times(1)).unsubscribeCB(mFakeCommand1, mFakeListener);
    }

    @Test
    public void subscribeErrorListener() {
        uut.subscribeErrorListener();

        verify(mCpuComManagerMock, times(1)).subscribeErrorCB(mCpuComServiceErrorListener);
        verifyNoMoreInteractions(mCpuComManagerMock);
    }

    @Test
    public void unsubscribeErrorListener() {
        uut.unsubscribeErrorListener();

        verify(mCpuComManagerMock, times(1)).unsubscribeErrorCB(mCpuComServiceErrorListener);
        verifyNoMoreInteractions(mCpuComManagerMock);
    }
}
