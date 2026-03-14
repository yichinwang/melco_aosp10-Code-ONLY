/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */


package com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EVcpuUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISStateChangeListener;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.IUpdateListener;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.BDDMockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.Timer;
import java.util.TimerTask;

import static junit.framework.Assert.fail;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyLong;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ISStateChangeListener.Stub.class,
        IUpdateListener.class,
        VCPUUpdater.class,
        Context.class,
        ExtSrvManager.class,
        CpuComManager.class,
        IInfotainmentStateManagerService.Stub.class})
public class VCPUUpdaterTest {

    private IUpdateListener mListener = mock(IUpdateListener.class);;
    private ISStateChangeListener mIsmListener = mock(ISStateChangeListener.Stub.class);
    private Context mContext = mock(Context.class);;
    private VCPUUpdater mInstance = new VCPUUpdater(mListener, mContext);

    @Test
    public void startUpdate() {
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(CpuComManager.class);

        IBinder binder = mock(IBinder.class);
        ExtSrvManager esmManager = mock(ExtSrvManager.class);
        BDDMockito.given(ExtSrvManager.getInstance()).willReturn(esmManager);
        when(esmManager.getService(Const.CPU_COM_SERVICE)).thenReturn(binder);

        Whitebox.setInternalState(mInstance, "mIsmListener", mIsmListener);

        IInfotainmentStateManagerService issService = mock(IInfotainmentStateManagerService.class);

        PowerMockito.mockStatic(IInfotainmentStateManagerService.Stub.class);
        BDDMockito.given(IInfotainmentStateManagerService.Stub.asInterface(binder)).willReturn(issService);

        Field ismField = Whitebox.getField(VCPUUpdater.class, "mIsmConnection");
        Field ismServiceField = Whitebox.getField(VCPUUpdater.class, "mIsmService");
        Field esmField = Whitebox.getField(VCPUUpdater.class, "mEsmConnection");

        assertNull(Whitebox.getFieldValue(ismField, mInstance));
        assertNull(Whitebox.getFieldValue(esmField, mInstance));
        assertNull(Whitebox.getFieldValue(ismServiceField, mInstance));

        Intent intent = mock(Intent.class);
        Timer timer = mock(Timer.class);

        try {
            whenNew(Intent.class).withNoArguments().thenReturn(intent);
            whenNew(Timer.class).withNoArguments().thenReturn(timer);
        } catch (Exception e) {
            fail("Exception");
        }
        doAnswer(invocation -> {
            Whitebox.invokeMethod(mInstance, "connectToEsm");
            return null;
        }).when(timer).schedule(any(TimerTask.class), anyLong());

        try {
            mInstance.startUpdate();
            ComponentName cname = new ComponentName("", "");
            ServiceConnection tmp = (ServiceConnection)Whitebox.getFieldValue(ismField, mInstance);
            tmp.onServiceConnected(cname, binder);
            tmp = (ServiceConnection)Whitebox.getFieldValue(esmField, mInstance);
            tmp.onServiceConnected(cname, binder);
        } catch (Exception e) {
            fail("startUpdate test: fail!");
        }

        assertNotNull(Whitebox.getFieldValue(ismServiceField, mInstance));
        assertNotNull(Whitebox.getFieldValue(ismField, mInstance));
        assertNotNull(Whitebox.getFieldValue(esmField, mInstance));

        verify(intent, times(1)).setClassName(Const.ISM_PACKAGE, Const.ISM_SERVICE);
        verify(intent, times(1)).setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        verify(mContext, times(1)).bindService(intent, (ServiceConnection)Whitebox.getFieldValue(ismField, mInstance), Context.BIND_AUTO_CREATE);
        verify(mContext, times(1)).bindService(intent, (ServiceConnection)Whitebox.getFieldValue(esmField, mInstance), Context.BIND_AUTO_CREATE);

        try {
            verify(issService, times(1)).subscribeSMState(mIsmListener);
            verify(issService, times(1)).vcpuUpdateStateChanged(EVcpuUpdateState.ON);
        } catch (RemoteException e) {
            fail("RemoteException");
        }

        verify(timer, times(1)).schedule(any(TimerTask.class), anyLong());

        PowerMockito.verifyStatic(times(1));
        ExtSrvManager.setBinder(binder);

        PowerMockito.verifyStatic(times(1));
        ExtSrvManager.getInstance();

        PowerMockito.verifyStatic(times(1));
        CpuComManager.setBinder(binder);

        verify(esmManager, times(1)).getService(Const.CPU_COM_SERVICE);
        assertEquals(binder, Whitebox.getFieldValue(Whitebox.getField(VCPUUpdater.class, "mCpuBinder"), mInstance));
    }

    @Test
    public void finishUpdate() {
        CpuComManager cpuManager = mock(CpuComManager.class);
        PowerMockito.mockStatic(CpuComManager.class);
        BDDMockito.given(CpuComManager.getInstance()).willReturn(cpuManager);

        IInfotainmentStateManagerService ismService = mock(IInfotainmentStateManagerService.class);
        Whitebox.setInternalState(mInstance, "mIsmService", ismService);
        Whitebox.setInternalState(mInstance, "mVcpuUpdateResult", true);

        try {
            mInstance.finishUpdate();
        } catch (Exception e) {
            fail("finishUpdate test: fail!");
        }

        PowerMockito.verifyStatic(times(1));
        CpuComManager.getInstance();

        verify(cpuManager, times(1)).sendCmd(any(CpuCommand.class));
        try {
            verify(ismService, times(1)).vcpuUpdateStateChanged(EVcpuUpdateState.OFF);
        } catch (RemoteException e) {
            fail("Remote Exception");
        }

    }
}
