/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.epmd;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.IEpmDaemon;
import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.IEpmdCallback;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.api.support.membermodification.MemberModifier;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({IEpmDaemon.class, MLog.class, IEpmdCallback.class})
public class EpmDaemonAdapterTest {
    private final IEpmdCallback mCallbackMock;

    private final IEpmDaemon mEpmDaemonMock;

    private EpmDaemonAdapter mEpmDaemonAdapter;

    public EpmDaemonAdapterTest() throws RemoteException {
        MemberModifier.suppress(MemberMatcher.everythingDeclaredIn(MLog.class));
        MemberModifier.suppress(MemberMatcher.everythingDeclaredIn(IEpmdCallback.class));
        PowerMockito.mockStatic(IEpmDaemon.class);

        mCallbackMock = mock(IEpmdCallback.class);
        mEpmDaemonMock = mock(IEpmDaemon.class);

        when(IEpmDaemon.getService()).thenReturn(mEpmDaemonMock);
        mEpmDaemonAdapter = new EpmDaemonAdapter(mCallbackMock);
    }

    @Test
    public void connectToEpmdFailed() throws Exception {
        when(IEpmDaemon.getService()).thenReturn(null);

        mEpmDaemonAdapter = new EpmDaemonAdapter(mCallbackMock);
    }

    @Test
    public void connectToEpmdRemoteException() throws Exception {
        when(IEpmDaemon.getService()).thenThrow(new RemoteException());

        mEpmDaemonAdapter = new EpmDaemonAdapter(mCallbackMock);
    }

    @Test
    public void enableEndpointSuccess() {
        assertTrue(mEpmDaemonAdapter.enableEndpoint());
    }

    @Test
    public void enableEndpointFailed() throws RemoteException {
        doThrow(new RemoteException()).when(mEpmDaemonMock).enableEndpoint();

        assertFalse(mEpmDaemonAdapter.enableEndpoint());
    }

    @Test
    public void disableEndpointSuccess() {
        assertTrue(mEpmDaemonAdapter.disableEndpoint());
    }

    @Test
    public void disableEndpointFailed() throws RemoteException {
        doThrow(new RemoteException()).when(mEpmDaemonMock).disableEndpoint();

        assertFalse(mEpmDaemonAdapter.disableEndpoint());
    }

    @Test
    public void hwResetSuccess() {
        assertTrue(mEpmDaemonAdapter.hwReset());
    }

    @Test
    public void hwResetFailed() throws RemoteException {
        doThrow(new RemoteException()).when(mEpmDaemonMock).hwReset();

        assertFalse(mEpmDaemonAdapter.hwReset());
    }

    @Test
    public void connectSuccess() {
        assertFalse(mEpmDaemonAdapter.connect("ANY_STRING"));
    }

    @Test
    public void connectFailed() throws RemoteException {
        doThrow(new RemoteException()).when(mEpmDaemonMock).connect(anyString(), any());

        assertFalse(mEpmDaemonAdapter.connect("ANY_STRING"));
    }

    @Test
    public void disconnectSuccess() {
        assertTrue(mEpmDaemonAdapter.disconnect());
    }

    @Test
    public void disconnectFailed() throws RemoteException {
        doThrow(new RemoteException()).when(mEpmDaemonMock).disconnect();

        assertFalse(mEpmDaemonAdapter.disconnect());
    }

    @Test
    public void checkStartupSuccess() {
        assertTrue(mEpmDaemonAdapter.checkStartup());
    }

    @Test
    public void checkStartupFailed() throws RemoteException {
        doThrow(new RemoteException()).when(mEpmDaemonMock).checkStartup();

        assertFalse(mEpmDaemonAdapter.checkStartup());
    }

    @Test
    public void startHealthCheckSuccess() {
        assertTrue(mEpmDaemonAdapter.startHealthCheck());
    }

    @Test
    public void startHealthCheckFailed() throws RemoteException {
        doThrow(new RemoteException()).when(mEpmDaemonMock).startHealthCheck();

        assertFalse(mEpmDaemonAdapter.startHealthCheck());
    }

    @Test
    public void stopHealthCheckSuccess() {
        assertTrue(mEpmDaemonAdapter.stopHealthCheck());
    }

    @Test
    public void stopHealthCheckFailed() throws RemoteException {
        doThrow(new RemoteException()).when(mEpmDaemonMock).stopHealthCheck();

        assertFalse(mEpmDaemonAdapter.stopHealthCheck());
    }

    @Test
    public void startDiagReadSuccess() {
        assertTrue(mEpmDaemonAdapter.startDiagRead());
    }

    @Test
    public void startDiagReadFailed() throws RemoteException {
        doThrow(new RemoteException()).when(mEpmDaemonMock).startDiagRead();

        assertFalse(mEpmDaemonAdapter.startDiagRead());
    }

    @Test
    public void stopDiagReadSuccess() {
        assertTrue(mEpmDaemonAdapter.stopDiagRead());
    }

    @Test
    public void stopDiagReadFailed() throws RemoteException {
        doThrow(new RemoteException()).when(mEpmDaemonMock).stopDiagRead();

        assertFalse(mEpmDaemonAdapter.stopDiagRead());
    }

    @Test
    public void startAudioStreamSuccess() {
        assertTrue(mEpmDaemonAdapter.startAudioStream());
    }

    @Test
    public void startAudioStreamFailed() throws RemoteException {
        doThrow(new RemoteException()).when(mEpmDaemonMock).startAudioStream();

        assertFalse(mEpmDaemonAdapter.startAudioStream());
    }

    @Test
    public void stopAudioStreamSuccess() {
        assertTrue(mEpmDaemonAdapter.stopAudioStream());
    }

    @Test
    public void stopAudioStreamFailed() throws RemoteException {
        doThrow(new RemoteException()).when(mEpmDaemonMock).stopAudioStream();

        assertFalse(mEpmDaemonAdapter.stopAudioStream());
    }

    @Test
    public void startUpdateSuccess() {
        assertTrue(mEpmDaemonAdapter.startUpdate("ANY_PATH"));
    }

    @Test
    public void startUpdateFailed() throws RemoteException {
        doThrow(new RemoteException()).when(mEpmDaemonMock).startUpdate("ANY_PATH");

        assertFalse(mEpmDaemonAdapter.startUpdate("ANY_PATH"));
    }

    @Test
    public void continueUpdateSuccess() {
        assertTrue(mEpmDaemonAdapter.continueUpdate());
    }

    @Test
    public void continueUpdateFailed() throws RemoteException {
        doThrow(new RemoteException()).when(mEpmDaemonMock).continueUpdate();

        assertFalse(mEpmDaemonAdapter.continueUpdate());
    }

    @Test
    public void stopUpdateSuccess() {
        assertTrue(mEpmDaemonAdapter.stopUpdate());
    }

    @Test
    public void stopUpdateFailed() throws RemoteException {
        doThrow(new RemoteException()).when(mEpmDaemonMock).stopUpdate();

        assertFalse(mEpmDaemonAdapter.stopUpdate());
    }

    @Test
    public void requestVersionSuccess() {
        assertTrue(mEpmDaemonAdapter.requestVersion());
    }

    @Test
    public void requestVersion() throws RemoteException {
        doThrow(new RemoteException()).when(mEpmDaemonMock).requestVersion();

        assertFalse(mEpmDaemonAdapter.requestVersion());
    }

    @Test
    public void usbConnectionTimeoutSuccess() {
        assertTrue(mEpmDaemonAdapter.usbConnectionTimeout());
    }

    @Test
    public void usbConnectionTimeoutFailed() throws RemoteException {
        doThrow(new RemoteException()).when(mEpmDaemonMock).usbConnectionTimeout();

        assertFalse((mEpmDaemonAdapter.usbConnectionTimeout()));
    }
}
