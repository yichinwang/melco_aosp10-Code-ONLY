/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.isminteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ISMA_ACALL_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ISMA_AVAL_SUBSCRIBE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ISMA_AVAL_UNSUBSCRIBE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ISMA_ECALL_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ISMA_SUBSCRIBE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ISMA_SUBSCRIBE_REAR_CAMERA_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ISMA_UNSUBSCRIBE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ISMA_UNSUBSCRIBE_REAR_CAMERA_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

import android.os.Binder;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallErrorStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IEmergencyAudioStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IRearCameraDisplayStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.common.MLog", })
@PrepareForTest({MLog.class, IInfotainmentStateManagerService.Stub.class})
public class IsmAdapterTest {

    private final RemoteException mException = new RemoteException("Msg");

    private IInfotainmentStateManagerService mIsmMock = mock(IInfotainmentStateManagerService.class);
    private ISystemStateListener mSystemStateListener = mock(ISystemStateListener.class);
    private IRearCameraDisplayStateListener mIRearCameraDisplayStateListener = mock(
            IRearCameraDisplayStateListener.class);
    private IAvailabilityChangeListener mIAvailabilityChangeListener = mock(
            IAvailabilityChangeListener.class);
    private IEmergencyAudioStatusListener mEmergencyAudioStatusListener =
            mock(IEmergencyAudioStatusListener.class);

    private IsmAdapter mIsmAdapter;

    public IsmAdapterTest() {
        final IBinder ismBinder = new Binder();

        PowerMockito.mockStatic(IInfotainmentStateManagerService.Stub.class);
        when(IInfotainmentStateManagerService.Stub.asInterface(ismBinder)).thenReturn(mIsmMock);

        mIsmAdapter = new IsmAdapter(ismBinder);
    }

    @Test (expected = NullPointerException.class)
    public void createInstanceWithNullArg0() {
        new IsmAdapter(null);
    }

    @Test
    public void subscribeSystemState() throws RemoteException {
        mIsmAdapter.subscribeSystemState(mSystemStateListener);

        verify(mIsmMock, times(1)).subscribeSystemState(mSystemStateListener);
    }

    @Test
    public void subscribeSystemStateWithException() throws RemoteException {
        PowerMockito.mockStatic(MLog.class);
        doThrow(mException).when(mIsmMock).subscribeSystemState(any());

        mIsmAdapter.subscribeSystemState(mSystemStateListener);

        MLog.w(TBM_FUNCTION_ID, ISMA_SUBSCRIBE_EXCEPTION, mException.toString());
    }

    @Test
    public void unsubscribeSystemState() throws RemoteException {
        mIsmAdapter.unsubscribeSystemState(mSystemStateListener);

        verify(mIsmMock, times(1)).unsubscribeSystemState(mSystemStateListener);
    }

    @Test
    public void unsubscribeSystemStateWithException() throws RemoteException {
        PowerMockito.mockStatic(MLog.class);
        doThrow(mException).when(mIsmMock).unsubscribeSystemState(any());

        mIsmAdapter.unsubscribeSystemState(mSystemStateListener);

        MLog.w(TBM_FUNCTION_ID, ISMA_UNSUBSCRIBE_EXCEPTION, mException.toString());
    }

    @Test
    public void subscribeRearCameraStatus() throws RemoteException {
        mIsmAdapter.subscribeRearCameraStatus(mIRearCameraDisplayStateListener);

        verify(mIsmMock, times(1)).subscribeRearCameraDisplayState(mIRearCameraDisplayStateListener);
    }

    @Test
    public void subscribeRearCameraStatusWithException() throws RemoteException {
        PowerMockito.mockStatic(MLog.class);
        doThrow(mException).when(mIsmMock).subscribeRearCameraDisplayState(any());

        mIsmAdapter.subscribeRearCameraStatus(mIRearCameraDisplayStateListener);

        MLog.w(TBM_FUNCTION_ID, ISMA_SUBSCRIBE_REAR_CAMERA_EXCEPTION, mException.toString());
    }

    @Test
    public void unsubscribeRearCameraStatus() throws RemoteException {
        mIsmAdapter.unsubscribeRearCameraStatus(mIRearCameraDisplayStateListener);

        verify(mIsmMock, times(1)).unsubscribeRearCameraDisplayState(mIRearCameraDisplayStateListener);
    }

    @Test
    public void unsubscribeRearCameraStatusWithException() throws RemoteException {
        PowerMockito.mockStatic(MLog.class);
        doThrow(mException).when(mIsmMock).unsubscribeRearCameraDisplayState(any());

        mIsmAdapter.unsubscribeRearCameraStatus(mIRearCameraDisplayStateListener);

        MLog.w(TBM_FUNCTION_ID, ISMA_UNSUBSCRIBE_REAR_CAMERA_EXCEPTION, mException.toString());
    }

    @Test
    public void aCallStateChanged() throws RemoteException {
        final EACallStatus eaCallStatus = EACallStatus.ON;

        mIsmAdapter.aCallStateChanged(eaCallStatus);

        verify(mIsmMock, times(1)).aCallStatusChanged(eaCallStatus);
    }

    @Test
    public void aCallStateChangedWithException() throws RemoteException {
        final EACallStatus eaCallStatus = EACallStatus.ON;

        PowerMockito.mockStatic(MLog.class);
        doThrow(mException).when(mIsmMock).aCallStatusChanged(any());

        mIsmAdapter.aCallStateChanged(eaCallStatus);

        MLog.w(TBM_FUNCTION_ID, ISMA_ACALL_EXCEPTION, mException.toString());
    }

    @Test
    public void eCallStateChanged() throws RemoteException {
        final EECallStatus eeCallStatus = EECallStatus.PRIVATE_ON;

        mIsmAdapter.eCallStateChanged(eeCallStatus);

        verify(mIsmMock, times(1)).eCallStatusChanged(eeCallStatus);
    }

    @Test
    public void eCallStateChangedWithException() throws RemoteException {
        final EECallStatus eeCallStatus = EECallStatus.PRIVATE_ON;

        PowerMockito.mockStatic(MLog.class);
        doThrow(mException).when(mIsmMock).eCallStatusChanged(any());

        mIsmAdapter.eCallStateChanged(eeCallStatus);

        MLog.w(TBM_FUNCTION_ID, ISMA_ECALL_EXCEPTION, mException.toString());
    }

    @Test
    public void subscribeAvailability() throws RemoteException {
        mIsmAdapter.subscribeAvailability(mIAvailabilityChangeListener);

        verify(mIsmMock, times(1)).subscribeAvailability(mIAvailabilityChangeListener);
    }

    @Test
    public void subscribeAvailabilityWithException() throws RemoteException {
        PowerMockito.mockStatic(MLog.class);
        doThrow(mException).when(mIsmMock).subscribeAvailability(any());

        mIsmAdapter.subscribeAvailability(mIAvailabilityChangeListener);

        MLog.w(TBM_FUNCTION_ID, ISMA_AVAL_SUBSCRIBE_EXCEPTION, mException.toString());
    }

    @Test
    public void unsubscribeAvailability() throws RemoteException {
        mIsmAdapter.unsubscribeAvailability(mIAvailabilityChangeListener);

        verify(mIsmMock, times(1)).unsubscribeAvailability(mIAvailabilityChangeListener);
    }

    @Test
    public void unsubscribeAvailabilityWithException() throws RemoteException {
        PowerMockito.mockStatic(MLog.class);
        doThrow(mException).when(mIsmMock).unsubscribeAvailability(any());

        mIsmAdapter.unsubscribeAvailability(mIAvailabilityChangeListener);

        MLog.w(TBM_FUNCTION_ID, ISMA_AVAL_UNSUBSCRIBE_EXCEPTION, mException.toString());
    }

    @Test
    public void eCallErrorStatusChanged() throws RemoteException {
        PowerMockito.mockStatic(MLog.class);
        final EECallErrorStatus eeCallErrorStatus = EECallErrorStatus.ON;
        when(mIsmMock.getECallErrorStatus()).thenReturn(EECallErrorStatus.OFF)
                .thenReturn(EECallErrorStatus.ON);
        mIsmAdapter.eCallErrorStatusChanged(eeCallErrorStatus);
        verify(mIsmMock, times(2)).eCallErrorStatusChanged(eeCallErrorStatus);
        verify(mIsmMock, times(2)).getECallErrorStatus();
        verifyNoMoreInteractions(mIsmMock);
    }

    @Test
    public void testSubscribeEmergencyAudioStatus() throws RemoteException {
        mIsmAdapter.subscribeEmergencyAudioStatus(mEmergencyAudioStatusListener);
        verify(mIsmMock).subscribeEmergencyAudioStatus(mEmergencyAudioStatusListener);
    }

    @Test
    public void testSubscribeEmergencyAudioStatusWithException() throws RemoteException {
        doThrow(mException).when(mIsmMock).subscribeEmergencyAudioStatus(any());
        mIsmAdapter.subscribeEmergencyAudioStatus(mEmergencyAudioStatusListener);
        verify(mIsmMock).subscribeEmergencyAudioStatus(mEmergencyAudioStatusListener);
    }

    @Test
    public void testUnsubscribeEmergencyAudioStatus() throws RemoteException {
        mIsmAdapter.unsubscribeEmergencyAudioStatus(mEmergencyAudioStatusListener);
        verify(mIsmMock).unsubscribeEmergencyAudioStatus(mEmergencyAudioStatusListener);
    }

    @Test
    public void testUnsubscribeEmergencyAudioStatusWithException() throws RemoteException {
        doThrow(mException).when(mIsmMock).unsubscribeEmergencyAudioStatus(any());
        mIsmAdapter.unsubscribeEmergencyAudioStatus(mEmergencyAudioStatusListener);
        verify(mIsmMock).unsubscribeEmergencyAudioStatus(mEmergencyAudioStatusListener);
    }
}
