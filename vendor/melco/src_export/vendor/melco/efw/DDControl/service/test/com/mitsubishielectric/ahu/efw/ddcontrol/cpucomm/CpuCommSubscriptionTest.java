/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.CPU_COM_SERVICE;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest(CpuComServiceErrorListener.class)
public class CpuCommSubscriptionTest {

    @Mock private CpuCommandAbstractHandler mListener;
    @Mock private CpuComManager mCpuComManager;
    @Mock private CpuComServiceErrorListener mErrorListener;

    private CpuCommSubscription mCpuCommSubscription;

    private CpuCommand[] commands1 = {
        new CpuCommand(0x00, 0x01, new byte[] {0x00, 0x01}),
        new CpuCommand(0x00, 0x02, new byte[] {0x00, 0x02}),
    };

    private CpuCommand[] commands2 = {
        new CpuCommand(0x01, 0x01, new byte[] {0x00, 0x01}),
        new CpuCommand(0x01, 0x02, new byte[] {0x00, 0x02}),
    };

    private List<CpuCommand> subscriptionList = Arrays.asList(commands1);
    private List<CpuCommand> requestList = Arrays.asList(commands2);

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);

        mCpuCommSubscription = new CpuCommSubscription(mListener, mCpuComManager, mErrorListener);

        when(mListener.getSubscriptionList()).thenReturn(subscriptionList);
        when(mListener.getRequestList()).thenReturn(requestList);
    }

    @Test(expected = NullPointerException.class)
    public void CpuCommSubscriptionNullArg1() {
        // when
        new CpuCommSubscription(null, mCpuComManager, mErrorListener);
    }

    @Test(expected = NullPointerException.class)
    public void CpuCommSubscriptionNullArg2() {
        // when
        new CpuCommSubscription(mListener, null, mErrorListener);
    }

    @Test(expected = NullPointerException.class)
    public void CpuCommSubscriptionNullArg3() {
        // when
        new CpuCommSubscription(mListener, mCpuComManager, null);
    }

    @Test
    public void registerCpuCommandCallbacks() {
        mCpuCommSubscription.registerCpuCommandCallbacks();

        verify(mCpuComManager, times(1)).subscribeListCB(subscriptionList, mListener);

        verify(mListener, times(1)).getSubscriptionList();
        verify(mListener, times(1)).getRequestList();

        for (CpuCommand cmd : requestList) {
            verify(mCpuComManager, times(1)).sendCmd(cmd);
        }

        verifyNoMoreInteractions(mCpuComManager);
        verifyNoMoreInteractions(mListener);
    }

    @Test
    public void unregisterCpuCommandCallbacks() {
        mCpuCommSubscription.unregisterCpuCommandCallbacks();

        verify(mListener, times(1)).getSubscriptionList();

        for (CpuCommand cmd : subscriptionList) {
            verify(mCpuComManager, times(1)).unsubscribeCB(cmd, mListener);
        }

        verifyNoMoreInteractions(mCpuComManager);
        verifyNoMoreInteractions(mListener);
    }

    @Test
    public void registerErrorCallback() {
        mCpuCommSubscription.registerErrorCallback();

        verify(mCpuComManager, times(1)).subscribeErrorCB(mErrorListener);
        verifyZeroInteractions(mCpuComManager);
    }

    @Test
    public void unregisterErrorCallback() {
        mCpuCommSubscription.unregisterErrorCallback();

        verify(mCpuComManager, times(1)).unsubscribeErrorCB(mErrorListener);
        verifyZeroInteractions(mCpuComManager);
    }

    @Test
    public void onFwServiceRestarted_serviceNameCpuCom() {
        mCpuCommSubscription = spy(mCpuCommSubscription);

        mCpuCommSubscription.onFwServiceRestarted(CPU_COM_SERVICE, mock(IBinder.class));

        verify(mCpuCommSubscription).registerCpuCommandCallbacks();
        verify(mCpuCommSubscription).registerErrorCallback();
        verify(mCpuCommSubscription).onFwServiceRestarted(any(), any());
        verifyNoMoreInteractions(mCpuCommSubscription);
    }

    @Test
    public void onFwServiceRestarted_serviceNameAnother() {
        mCpuCommSubscription = spy(mCpuCommSubscription);

        mCpuCommSubscription.onFwServiceRestarted("", mock(IBinder.class));

        verify(mCpuCommSubscription, times(0)).registerCpuCommandCallbacks();
        verify(mCpuCommSubscription, times(0)).registerErrorCallback();
        verify(mCpuCommSubscription).onFwServiceRestarted(any(), any());
        verifyNoMoreInteractions(mCpuCommSubscription);
    }
}
