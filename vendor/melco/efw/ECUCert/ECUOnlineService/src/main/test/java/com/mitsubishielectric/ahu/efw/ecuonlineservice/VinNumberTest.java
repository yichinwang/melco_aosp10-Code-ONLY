/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.CPU_COM_SERVICE;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.powermock.api.mockito.PowerMockito.doAnswer;
import static org.powermock.api.mockito.PowerMockito.doNothing;
import static org.powermock.api.mockito.PowerMockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    VinNumber.class,
    ICpuComServiceListener.Stub.class,
    ExtSrvManager.class,
    CpuComManager.class
})
public class VinNumberTest {
    @Mock ExtSrvManager mExtSrvManager;
    @Mock IBinder mIBinder;
    @Mock CpuComManager mCpuComManager;
    @Mock CpuCommand mCpuCommand;

    VinNumber mVinNumber;

    private static final int waitServiceConnectionMs = 30000;

    @Before
    public void init() {
        mockStatic(ExtSrvManager.class);
        mockStatic(CpuComManager.class);
        mockStatic(VinNumber.class);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        when(mExtSrvManager.getService(CPU_COM_SERVICE)).thenReturn(mIBinder);
        when(CpuComManager.getInstance()).thenReturn(mCpuComManager);
        doNothing().when(mCpuComManager).subscribeCB(any(), any());
        suppress(constructor(ICpuComServiceListener.Stub.class));
        mVinNumber = spy(new VinNumber());
    }

    @Test
    public void getVinNumberNull() {
        assertEquals(null, mVinNumber.getVinNumber());
    }

    @Test
    public void getVinNumberNotNull() throws Exception {
        byte[] vin = "test".getBytes();
        Whitebox.invokeMethod(mVinNumber, "setVin", vin);
        assertArrayEquals(vin, mVinNumber.getVinNumber().getBytes());
    }

    @Test
    public void getVinNumber() throws Exception {
        byte[] vin = "test".getBytes();
        assertEquals(true, mVinNumber.initCpuComServiceConnection());
        doAnswer(
                        new Answer<Object>() {
                            @Override
                            public Object answer(InvocationOnMock a) throws Throwable {
                                Whitebox.invokeMethod(mVinNumber, "setVin", vin);
                                return null;
                            }
                        })
                .when(mVinNumber)
                .wait(waitServiceConnectionMs);
        assertArrayEquals(vin, mVinNumber.getVinNumber().getBytes());
    }

    @Test
    public void getVinNumberException() throws Exception {
        assertEquals(true, mVinNumber.initCpuComServiceConnection());
        doThrow(new InterruptedException()).when(mVinNumber).wait(waitServiceConnectionMs);
        assertEquals(null, mVinNumber.getVinNumber());
    }

    @Test
    public void initCpuComServiceConnection() {
        assertEquals(true, mVinNumber.initCpuComServiceConnection());
    }

    @Test
    public void initCpuComServiceConnectionCanNotGetCPUBinder() {
        when(mExtSrvManager.getService(CPU_COM_SERVICE)).thenReturn(null);
        assertEquals(false, mVinNumber.initCpuComServiceConnection());
    }

    @Test
    public void onReceiveCmd() throws RemoteException {
        ICpuComServiceListener mICpuComServiceListener =
                Whitebox.getInternalState(mVinNumber, "mListener");
        CpuCommand mTest = new CpuCommand(1, 1, "TF331112162876011".getBytes());
        mICpuComServiceListener.onReceiveCmd(mTest);
    }
}
