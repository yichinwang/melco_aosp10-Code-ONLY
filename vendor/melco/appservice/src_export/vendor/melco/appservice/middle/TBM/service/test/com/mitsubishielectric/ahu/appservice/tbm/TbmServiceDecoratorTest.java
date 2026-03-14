/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.IBinder;
import android.os.RemoteException;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

/**
 * Unit tests for TbmServiceDecorator
 */
@RunWith(MockitoJUnitRunner.class)
public final class TbmServiceDecoratorTest {
    private final static String SSID = "Test SSID";
    private final static String PASSWORD = "Test PASSWORD";

    @Mock
    private ITbmService mTbmServiceMock;

    @Mock
    private IFcaSubscriptionChange mFcaSubscriptionChangeMock;

    @Mock
    private IFcaCallStateChange mFcaCallStateChangeMock;

    @Mock
    private IFcaSignalStatusChange mFcaSignalStatusChangeMock;

    @Mock
    private IErrorCallBack mErrorCallBackMock;

    @Mock
    private IFcaWiFiStateChange mFcaWiFiStateChangeMock;

    @Mock
    private IFcaDeviceListChange mFcaDeviceListChangeMock;

    @Mock
    private Context mContext;

    @Mock
    private PackageManager mPackageManager;

    private TbmServiceDecorator mTbmServiceDecorator = new TbmServiceDecorator(mContext);

    private void setUp() {
        when(mContext.getPackageManager()).thenReturn(mPackageManager);
        when(mPackageManager.getNameForUid(anyInt())).thenReturn("Unit_test");
        mTbmServiceDecorator = new TbmServiceDecorator(mContext);
        mTbmServiceDecorator.setTbmService(mTbmServiceMock);
    }

    @Test
    public void testECallSequenceNoService() {
        try {
            boolean result = mTbmServiceDecorator.makeECall();
            verify(mTbmServiceMock, times(0)).makeECall();
            assertFalse(result);

            result = mTbmServiceDecorator.cancelECall();
            verify(mTbmServiceMock, times(0)).cancelECall();
            assertFalse(result);

            result = mTbmServiceDecorator.terminateECall();
            verify(mTbmServiceMock, times(0)).terminateECall();
            assertFalse(result);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testECallSequenceWithService() {
        setUp();
        try {
            mTbmServiceDecorator.makeECall();
            verify(mTbmServiceMock, times(1)).makeECall();

            mTbmServiceDecorator.cancelECall();
            verify(mTbmServiceMock, times(1)).cancelECall();

            mTbmServiceDecorator.terminateECall();
            verify(mTbmServiceMock, times(1)).terminateECall();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testAssistCallSequenceNoService() {
        try {
            boolean result = mTbmServiceDecorator.makeAssistCall(ECallType.TYPE_CALL_ASSIST_1);
            verify(mTbmServiceMock, times(0))
                    .makeAssistCall(any(ECallType.class));
            assertFalse(result);

            result = mTbmServiceDecorator.startAssistCall();
            verify(mTbmServiceMock, times(0)).startAssistCall();
            assertFalse(result);

            result = mTbmServiceDecorator.cancelAssistCall();
            verify(mTbmServiceMock, times(0)).cancelAssistCall();
            assertFalse(result);

            result = mTbmServiceDecorator.terminateAssistCall();
            verify(mTbmServiceMock, times(0)).terminateAssistCall();
            assertFalse(result);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testAssistCallSequenceWithService() {
        setUp();
        try {
            mTbmServiceDecorator.makeAssistCall(ECallType.TYPE_CALL_ASSIST_1);
            verify(mTbmServiceMock, times(1))
                    .makeAssistCall(ECallType.TYPE_CALL_ASSIST_1);

            mTbmServiceDecorator.startAssistCall();
            verify(mTbmServiceMock, times(1)).startAssistCall();

            mTbmServiceDecorator.cancelAssistCall();
            verify(mTbmServiceMock, times(1)).cancelAssistCall();

            mTbmServiceDecorator.terminateAssistCall();
            verify(mTbmServiceMock, times(1)).terminateAssistCall();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testIVACallSequenceNoService() {
        try {
            boolean result = mTbmServiceDecorator.makeIVACall();
            verify(mTbmServiceMock, times(0)).makeIVACall();
            assertFalse(result);

            result = mTbmServiceDecorator.startIVACall();
            verify(mTbmServiceMock, times(0)).startIVACall();
            assertFalse(result);

            result = mTbmServiceDecorator.cancelIVACall();
            verify(mTbmServiceMock, times(0)).cancelIVACall();
            assertFalse(result);

            result = mTbmServiceDecorator.terminateIVACall();
            verify(mTbmServiceMock, times(0)).terminateIVACall();
            assertFalse(result);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testIVACallSequenceWithService() {
        setUp();
        try {
            mTbmServiceDecorator.makeIVACall();
            verify(mTbmServiceMock, times(1)).makeIVACall();

            mTbmServiceDecorator.startIVACall();
            verify(mTbmServiceMock, times(1)).startIVACall();

            mTbmServiceDecorator.cancelIVACall();
            verify(mTbmServiceMock, times(1)).cancelIVACall();

            mTbmServiceDecorator.terminateIVACall();
            verify(mTbmServiceMock, times(1)).terminateIVACall();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testGetCallStateNoService() {
        try {
            final ECallStatus status = mTbmServiceDecorator.getCallState();
            verify(mTbmServiceMock, times(0)).getCallState();
            assertEquals(status, ECallStatus.STATE_CALL_SNA);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testGetCallStateWithService() {
        setUp();
        try {
            mTbmServiceDecorator.getCallState();
            verify(mTbmServiceMock, times(1)).getCallState();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testGetCallTypeNoService() {
        try {
            final ECallType callType = mTbmServiceDecorator.getCallType();
            verify(mTbmServiceMock, times(0)).getCallType();
            assertEquals(callType, ECallType.TYPE_CALL_SNA);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testGetCallTypeWithService() {
        setUp();
        try {
            mTbmServiceDecorator.getCallType();
            verify(mTbmServiceMock, times(1)).getCallType();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testGetLTEStatusNoService() {
        try {
            final ELTEStatus status = mTbmServiceDecorator.getLTESts();
            verify(mTbmServiceMock, times(0)).getLTESts();
            assertEquals(status, ELTEStatus.STATE_LTE_UNKNOWN);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testGetLTEStatusWithService() {
        setUp();
        try {
            mTbmServiceDecorator.getLTESts();
            verify(mTbmServiceMock, times(1)).getLTESts();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testGetSigStatNoService() {
        try {
            final ESignalStrength signalStrength = mTbmServiceDecorator.getSigStat();
            verify(mTbmServiceMock, times(0)).getSigStat();
            assertEquals(signalStrength, ESignalStrength.SIGNAL_STRENGTH_LEVEL_SNA);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testGetSigStatWithService() {
        setUp();
        try {
            mTbmServiceDecorator.getSigStat();
            verify(mTbmServiceMock, times(1)).getSigStat();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testGetCallProvisioningEnabledNoService() {
        try {
            final boolean enabled = mTbmServiceDecorator
                                        .getCallProvisioningEnabled(ECallType.TYPE_CALL_ECALL);
            verify(mTbmServiceMock, times(0))
                    .getCallProvisioningEnabled(ECallType.TYPE_CALL_ECALL);
            assertFalse(enabled);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testGetCallProvisioningEnabledWithService() {
        setUp();
        try {
            mTbmServiceDecorator.getCallProvisioningEnabled(ECallType.TYPE_CALL_ECALL);
            verify(mTbmServiceMock, times(1))
                    .getCallProvisioningEnabled(ECallType.TYPE_CALL_ECALL);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testRegisterSubscriptionChangeNoService() {
        try {
            boolean result = mTbmServiceDecorator.registerSubscriptionChange(mFcaSubscriptionChangeMock);
            verify(mTbmServiceMock, times(0))
                    .registerSubscriptionChange(any(IFcaSubscriptionChange.class));
            assertFalse(result);

            result = mTbmServiceDecorator.unregisterSubscriptionChange(mFcaSubscriptionChangeMock);
            verify(mTbmServiceMock, times(0))
                    .unregisterSubscriptionChange(any(IFcaSubscriptionChange.class));
            assertFalse(result);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testRegisterSubscriptionChangeWithService() {
        setUp();
        try {
            mTbmServiceDecorator.registerSubscriptionChange(mFcaSubscriptionChangeMock);
            verify(mTbmServiceMock, times(1))
                    .registerSubscriptionChange(mFcaSubscriptionChangeMock);

            mTbmServiceDecorator.unregisterSubscriptionChange(mFcaSubscriptionChangeMock);
            verify(mTbmServiceMock, times(1))
                    .unregisterSubscriptionChange(mFcaSubscriptionChangeMock);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testRegisterCallChangeNoService() {
        try {
            boolean result = mTbmServiceDecorator.registerCallChange(mFcaCallStateChangeMock);
            verify(mTbmServiceMock, times(0))
                    .registerCallChange(any(IFcaCallStateChange.class));
            assertFalse(result);

            result = mTbmServiceDecorator.unregisterCallChange(mFcaCallStateChangeMock);
            verify(mTbmServiceMock, times(0))
                    .unregisterCallChange(any(IFcaCallStateChange.class));
            assertFalse(result);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testRegisterCallChangeWithService() {
        setUp();
        try {
            mTbmServiceDecorator.registerCallChange(mFcaCallStateChangeMock);
            verify(mTbmServiceMock, times(1))
                    .registerCallChange(mFcaCallStateChangeMock);

            mTbmServiceDecorator.unregisterCallChange(mFcaCallStateChangeMock);
            verify(mTbmServiceMock, times(1))
                    .unregisterCallChange(mFcaCallStateChangeMock);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testRegisterSignalStatusChangeNoService() {
        try {
            boolean result = mTbmServiceDecorator.registerSignalStatusChange(mFcaSignalStatusChangeMock);
            verify(mTbmServiceMock, times(0))
                    .registerSignalStatusChange(mFcaSignalStatusChangeMock);
            assertFalse(result);

            result = mTbmServiceDecorator.unregisterSignalStatusChange(mFcaSignalStatusChangeMock);
            verify(mTbmServiceMock, times(0))
                    .unregisterSignalStatusChange(mFcaSignalStatusChangeMock);
            assertFalse(result);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testRegisterSignalStatusChangeWithService() {
        setUp();
        try {
            mTbmServiceDecorator.registerSignalStatusChange(mFcaSignalStatusChangeMock);
            verify(mTbmServiceMock, times(1))
                    .registerSignalStatusChange(mFcaSignalStatusChangeMock);

            mTbmServiceDecorator.unregisterSignalStatusChange(mFcaSignalStatusChangeMock);
            verify(mTbmServiceMock, times(1))
                    .unregisterSignalStatusChange(mFcaSignalStatusChangeMock);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testRegisterErrorChangeNoService() {
        try {
            boolean result = mTbmServiceDecorator.registerErrorChange(mErrorCallBackMock);
            verify(mTbmServiceMock, times(0))
                    .registerErrorChange(any(IErrorCallBack.class));
            assertFalse(result);

            result = mTbmServiceDecorator.unregisterErrorChange(mErrorCallBackMock);
            verify(mTbmServiceMock, times(0))
                    .unregisterErrorChange(any(IErrorCallBack.class));
            assertFalse(result);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testRegisterErrorChangeWithService() {
        setUp();
        try {
            mTbmServiceDecorator.registerErrorChange(mErrorCallBackMock);
            verify(mTbmServiceMock, times(1))
                    .registerErrorChange(mErrorCallBackMock);

            mTbmServiceDecorator.unregisterErrorChange(mErrorCallBackMock);
            verify(mTbmServiceMock, times(1))
                    .unregisterErrorChange(mErrorCallBackMock);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testWifiSSIDNoService() {
        try {
            final boolean result = mTbmServiceDecorator.setWifiSSID(SSID);
            verify(mTbmServiceMock, times(0)).setWifiSSID(SSID);
            assertFalse(result);

            final String ssid = mTbmServiceDecorator.getWifiSSID();
            verify(mTbmServiceMock, times(0)).getWifiSSID();
            assertNotEquals(SSID, ssid);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testWifiSSIDWithService() {
        setUp();
        try {
            mTbmServiceDecorator.setWifiSSID(SSID);
            verify(mTbmServiceMock, times(1)).setWifiSSID(SSID);

            when(mTbmServiceMock.getWifiSSID()).thenReturn(SSID);
            final String ssid = mTbmServiceDecorator.getWifiSSID();
            verify(mTbmServiceMock, times(1)).getWifiSSID();
            assertEquals(SSID, ssid);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testRegisterWiFiStateChangeNoService() {
        try {
            boolean result = mTbmServiceDecorator.registerWiFiStateChange(mFcaWiFiStateChangeMock);
            verify(mTbmServiceMock, times(0))
                    .registerWiFiStateChange(any(IFcaWiFiStateChange.class));
            assertFalse(result);

            result = mTbmServiceDecorator.unregisterWiFiStateChange(mFcaWiFiStateChangeMock);
            verify(mTbmServiceMock, times(0))
                    .unregisterWiFiStateChange(any(IFcaWiFiStateChange.class));
            assertFalse(result);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testRegisterWiFiStateChangeWithService() {
        setUp();
        try {
            mTbmServiceDecorator.registerWiFiStateChange(mFcaWiFiStateChangeMock);
            verify(mTbmServiceMock, times(1))
                    .registerWiFiStateChange(mFcaWiFiStateChangeMock);

            mTbmServiceDecorator.unregisterWiFiStateChange(mFcaWiFiStateChangeMock);
            verify(mTbmServiceMock, times(1))
                    .unregisterWiFiStateChange(mFcaWiFiStateChangeMock);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testWifiPasswordNoService() {
        try {
            final boolean result = mTbmServiceDecorator.setWifiPassword(PASSWORD);
            verify(mTbmServiceMock, times(0)).setWifiPassword(PASSWORD);
            assertFalse(result);

            final String password = mTbmServiceDecorator.getWifiPassword();
            verify(mTbmServiceMock, times(0)).getWifiPassword();
            assertNotEquals(PASSWORD, password);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testWifiPasswordWithService() {
        setUp();
        try {
            mTbmServiceDecorator.setWifiPassword(PASSWORD);
            verify(mTbmServiceMock, times(1)).setWifiPassword(PASSWORD);

            when(mTbmServiceMock.getWifiPassword()).thenReturn(PASSWORD);
            final String password = mTbmServiceDecorator.getWifiPassword();
            verify(mTbmServiceMock, times(1)).getWifiPassword();
            assertEquals(PASSWORD, password);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testGetWifiConnectedDeviceListNoService() {
        try {
            final String[] result = mTbmServiceDecorator.getWifiConnectedDeviceList();
            verify(mTbmServiceMock, times(0)).getWifiConnectedDeviceList();
            assertEquals(result.length, 0);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testGetWifiConnectedDeviceListWithService() {
        setUp();
        try {
            mTbmServiceDecorator.getWifiConnectedDeviceList();
            verify(mTbmServiceMock, times(1)).getWifiConnectedDeviceList();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testRegisterDeviceListChangeNoService() {
        try {
            boolean result = mTbmServiceDecorator.registerDeviceListChange(mFcaDeviceListChangeMock);
            verify(mTbmServiceMock, times(0))
                    .registerDeviceListChange(any(IFcaDeviceListChange.class));
            assertFalse(result);

            result = mTbmServiceDecorator.unregisterDeviceListChange(mFcaDeviceListChangeMock);
            verify(mTbmServiceMock, times(0))
                    .unregisterDeviceListChange(any(IFcaDeviceListChange.class));
            assertFalse(result);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testRegisterDeviceListChangeWithService() {
        setUp();
        try {
            mTbmServiceDecorator.registerDeviceListChange(mFcaDeviceListChangeMock);
            verify(mTbmServiceMock, times(1))
                    .registerDeviceListChange(mFcaDeviceListChangeMock);

            mTbmServiceDecorator.unregisterDeviceListChange(mFcaDeviceListChangeMock);
            verify(mTbmServiceMock, times(1))
                    .unregisterDeviceListChange(mFcaDeviceListChangeMock);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testGetWiFiStsNoService() {
        try {
            final EWifiStatus status = mTbmServiceDecorator.getWiFiSts();
            verify(mTbmServiceMock, times(0)).getWiFiSts();
            assertEquals(status, EWifiStatus.WIFI_STS_SNA);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testGetWiFiStsWithService() {
        setUp();
        try {
            mTbmServiceDecorator.getWiFiSts();
            verify(mTbmServiceMock, times(1)).getWiFiSts();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testGetWiFiFailStsNoService() {
        try {
            final EFailStatus status = mTbmServiceDecorator.getWiFiFailSts();
            verify(mTbmServiceMock, times(0)).getWiFiFailSts();
            assertEquals(status, EFailStatus.DEFAULT);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testGetWiFiFailStsWithService() {
        setUp();
        try {
            mTbmServiceDecorator.getWiFiFailSts();
            verify(mTbmServiceMock, times(1)).getWiFiFailSts();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testGetGPSFailStsNoService() {
        try {
            final EFailStatus status = mTbmServiceDecorator.getGPSFailSts();
            verify(mTbmServiceMock, times(0)).getGPSFailSts();
            assertEquals(status, EFailStatus.DEFAULT);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testGetGPSFailStsWithService() {
        setUp();
        try {
            mTbmServiceDecorator.getGPSFailSts();
            verify(mTbmServiceMock, times(1)).getGPSFailSts();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testGetEcallFailStsNoService() {
        try {
            final EFailStatus status = mTbmServiceDecorator.getEcallFailSts();
            verify(mTbmServiceMock, times(0)).getEcallFailSts();
            assertEquals(status, EFailStatus.DEFAULT);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testGetEcallFailStsWithService() {
        setUp();
        try {
            mTbmServiceDecorator.getEcallFailSts();
            verify(mTbmServiceMock, times(1)).getEcallFailSts();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testGetSystemFailStsNoService() {
        try {
            final EFailStatus status = mTbmServiceDecorator.getSystemFailSts();
            verify(mTbmServiceMock, times(0)).getSystemFailSts();
            assertEquals(status, EFailStatus.DEFAULT);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testGetSystemFailStsWithService() {
        setUp();
        try {
            mTbmServiceDecorator.getSystemFailSts();
            verify(mTbmServiceMock, times(1)).getSystemFailSts();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testBUBFailStsNoService() {
        try {
            final EBUBFailStatus status = mTbmServiceDecorator.getBUBFailSts();
            verify(mTbmServiceMock, times(0)).getBUBFailSts();
            assertEquals(status, EBUBFailStatus.BUB_FAIL_STATUS_DEFAULT);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testBUBFailStsWithService() {
        setUp();
        try {
            mTbmServiceDecorator.getBUBFailSts();
            verify(mTbmServiceMock, times(1)).getBUBFailSts();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testBinderAlwaysNotNull() {
        IBinder binder = mTbmServiceDecorator.asBinder();
        assertNotNull(binder);

        setUp();

        binder = mTbmServiceDecorator.asBinder();
        assertNotNull(binder);
    }

    @Test
    public void testSetWifiOnOff() throws RemoteException {
        setUp();
        mTbmServiceDecorator.setWiFiOnOff(true);
        verify(mTbmServiceMock, times(1)).setWiFiOnOff(true);

        mTbmServiceDecorator.setTbmService(null);
        Assert.assertFalse(mTbmServiceDecorator.setWiFiOnOff(true));
    }

    @Test
    public void testGetSosCallType() throws RemoteException {
        setUp();
        when(mTbmServiceMock.getSOSCallType()).thenReturn(SOSCallType.TYPE_SOSCALL_SNA);
        mTbmServiceDecorator.getSOSCallType();
        verify(mTbmServiceMock).getSOSCallType();

        mTbmServiceDecorator.setTbmService(null);
        Assert.assertEquals(SOSCallType.TYPE_SOSCALL_SNA, mTbmServiceDecorator.getSOSCallType());
    }

    @Test
    public void testGetSosCallStatus() throws RemoteException {
        setUp();
        when(mTbmServiceMock.getSOSCallStatus()).thenReturn(SOSCallStatus.STATE_SOSCALL_SNA);
        mTbmServiceDecorator.getSOSCallStatus();
        verify(mTbmServiceMock).getSOSCallStatus();

        mTbmServiceDecorator.setTbmService(null);
        Assert.assertEquals(
                SOSCallStatus.STATE_SOSCALL_SNA, mTbmServiceDecorator.getSOSCallStatus());
    }

    @Test
    public void testRegisterSosCallStateChange() throws RemoteException {
        setUp();
        mTbmServiceDecorator.registerSOSCallChange(null);
        verify(mTbmServiceMock).registerSOSCallChange(null);

        mTbmServiceDecorator.setTbmService(null);
        Assert.assertFalse(mTbmServiceDecorator.registerSOSCallChange(null));
    }

    @Test
    public void testUnregisterSosCallStateChange() throws RemoteException {
        setUp();
        mTbmServiceDecorator.unregisterSOSCallChange(null);
        verify(mTbmServiceMock).unregisterSOSCallChange(null);

        mTbmServiceDecorator.setTbmService(null);
        Assert.assertFalse(mTbmServiceDecorator.unregisterSOSCallChange(null));
    }
}
