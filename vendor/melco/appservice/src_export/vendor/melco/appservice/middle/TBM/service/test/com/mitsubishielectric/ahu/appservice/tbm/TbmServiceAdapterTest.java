/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.IAssistCallHandler;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.IECallHandler;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.IIVACallHandler;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.Subscriptions;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.callstate.ICallStateSubscription;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.callstate.ICurrentCallInfo;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.errorstatus.ErrorStatusSubscription;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.errorstatus.IErrorStatusInfo;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.signalstatus.ISignalStatusInfo;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.signalstatus.SignalStatusSubsctiption;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.soscallstate.SosCallStateSubscription;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.subscription.ISubscriptionStatusInfo;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.subscription.ISubscriptionStatusSubscription;
import com.mitsubishielectric.ahu.appservice.tbm.wificonnecteddeviceliststorage.WiFiConnectedDeviceListStorage;
import com.mitsubishielectric.ahu.appservice.tbm.wifipassword.IWiFiPasswordHandler;
import com.mitsubishielectric.ahu.appservice.tbm.wifissidcontrol.IWiFiSsidControl;
import com.mitsubishielectric.ahu.appservice.tbm.wifistatesubscription.WiFiStateSubscription;
import com.mitsubishielectric.ahu.appservice.tbm.wifistatushandler.IWiFiStatusHandler;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

/**
 * TBM service implementation test
 */
@RunWith(MockitoJUnitRunner.class)
public class TbmServiceAdapterTest {

    @Mock
    private ICallStateSubscription mCallSubscriptionMock;

    @Mock
    private ICurrentCallInfo mCurrentCallInfoMock;

    @Mock
    private SignalStatusSubsctiption mSignalSubscriptionMock;

    @Mock
    private ISubscriptionStatusSubscription mSubscriptionSubscriptionMock;

    @Mock
    private ISubscriptionStatusInfo mSubscriptionInfoMock;

    @Mock
    private ErrorStatusSubscription mErrorSubscriptionMock;

    @Mock
    private IErrorStatusInfo mErrorStatusInfoMock;

    @Mock
    private IAssistCallHandler mAssistCallHandlerMock;

    @Mock
    private IECallHandler mECallHandlerMock;

    @Mock
    private WiFiConnectedDeviceListStorage mWiFiConnectedDeviceInfoMock;

    @Mock
    private IWiFiSsidControl mIWiFiSsidControlMock;

    @Mock
    private WiFiStateSubscription mIWiFiStateSubscriptionMock;

    @Mock
    private IWiFiPasswordHandler mWiFiPasswordHandlerMock;

    @Mock
    private IWiFiStatusHandler mWiFiStatusHandlerMock;

    @Mock
    private ISignalStatusInfo mISignalStatusInfoMock;

    @Mock
    private IIVACallHandler mIVACallHandlerMock;

    @Mock
    private SosCallStateSubscription mSosCallStateSubscription;

    @Mock
    private Subscriptions mSubscriptions;

    private TbmServiceAdapter mServiceAdapter;

    @Before
    public void init() {
        when(mSubscriptions.getCallStateSubscription()).thenReturn(mCallSubscriptionMock);
        when(mSubscriptions.getCurrentCallInfo()).thenReturn(mCurrentCallInfoMock);
        when(mSubscriptions.getSignalStatusSubscription()).thenReturn(mSignalSubscriptionMock);
        when(mSubscriptions.getSubscriptionStatusSubscription())
                .thenReturn(mSubscriptionSubscriptionMock);
        when(mSubscriptions.getSubscriptionStatusInfo()).thenReturn(mSubscriptionInfoMock);
        when(mSubscriptions.getErrorStatusSubscription()).thenReturn(mErrorSubscriptionMock);
        when(mSubscriptions.getErrorStatusInfo()).thenReturn(mErrorStatusInfoMock);
        when(mSubscriptions.getWiFiConnectedDeviceListSubscription())
                .thenReturn(mWiFiConnectedDeviceInfoMock);
        when(mSubscriptions.getWiFiStateSubscription()).thenReturn(mIWiFiStateSubscriptionMock);
        when(mSubscriptions.getSignalStatusInfo()).thenReturn(mISignalStatusInfoMock);
        when(mSubscriptions.getSosCallStateSubscription()).thenReturn(mSosCallStateSubscription);
        when(mSubscriptions.getSosCallStateProvider()).thenReturn(mSosCallStateSubscription);
        mServiceAdapter = new TbmServiceAdapter(mSubscriptions,
                                                mAssistCallHandlerMock,
                                                mECallHandlerMock,
                                                mIWiFiSsidControlMock,
                                                mWiFiPasswordHandlerMock,
                                                mWiFiStatusHandlerMock,
                                                mIVACallHandlerMock);
    }

    @Test
    public void makeECall_returnFalse() {
        when(mECallHandlerMock.makeECall()).thenReturn(false);

        boolean thenResult = mServiceAdapter.makeECall();

        assertFalse(thenResult);

        verify(mECallHandlerMock, times(1)).makeECall();
        verifyNoMoreInteractions(mECallHandlerMock);
    }

    @Test
    public void makeECall_returnTrue() {
        when(mECallHandlerMock.makeECall()).thenReturn(true);

        boolean thenResult = mServiceAdapter.makeECall();

        assertTrue(thenResult);

        verify(mECallHandlerMock, times(1)).makeECall();
        verifyNoMoreInteractions(mECallHandlerMock);
    }

    @Test
    public void cancelECall_returnFalse() {
        when(mECallHandlerMock.cancelECall()).thenReturn(false);

        boolean thenResult = mServiceAdapter.cancelECall();

        assertFalse(thenResult);

        verify(mECallHandlerMock, times(1)).cancelECall();
        verifyNoMoreInteractions(mECallHandlerMock);
    }

    @Test
    public void cancelECall_returnTrue() {
        when(mECallHandlerMock.cancelECall()).thenReturn(true);

        boolean thenResult = mServiceAdapter.cancelECall();

        assertTrue(thenResult);

        verify(mECallHandlerMock, times(1)).cancelECall();
        verifyNoMoreInteractions(mECallHandlerMock);
    }

    @Test
    public void terminateECall_returnFalse() {
        when(mECallHandlerMock.terminateECall()).thenReturn(false);

        boolean thenResult = mServiceAdapter.terminateECall();

        assertFalse(thenResult);

        verify(mECallHandlerMock, times(1)).terminateECall();
        verifyNoMoreInteractions(mECallHandlerMock);
    }

    @Test
    public void terminateECall_returnTrue() {
        when(mECallHandlerMock.terminateECall()).thenReturn(true);

        boolean thenResult = mServiceAdapter.terminateECall();

        assertTrue(thenResult);

        verify(mECallHandlerMock, times(1)).terminateECall();
        verifyNoMoreInteractions(mECallHandlerMock);
    }

    @Test
    public void makeAssistCall_returnFalse() {
        for (ECallType givenCallType : ECallType.values()) {
            when(mAssistCallHandlerMock.makeAssistCall(any(ECallType.class))).thenReturn(false);

            assertFalse(mServiceAdapter.makeAssistCall(givenCallType));

            verify(mAssistCallHandlerMock, times(1)).makeAssistCall(givenCallType);
            verifyNoMoreInteractions(mAssistCallHandlerMock);
        }
    }

    @Test
    public void makeAssistCall_returnTrue() {
        for (ECallType givenCallType : ECallType.values()) {
            when(mAssistCallHandlerMock.makeAssistCall(any(ECallType.class))).thenReturn(true);

            assertTrue(mServiceAdapter.makeAssistCall(givenCallType));

            verify(mAssistCallHandlerMock, times(1)).makeAssistCall(givenCallType);
            verifyNoMoreInteractions(mAssistCallHandlerMock);
        }
    }

    @Test
    public void startAssistCall_returnFalse() {
        when(mAssistCallHandlerMock.startAssistCall()).thenReturn(false);

        assertFalse(mServiceAdapter.startAssistCall());

        verify(mAssistCallHandlerMock, times(1)).startAssistCall();
        verifyNoMoreInteractions(mAssistCallHandlerMock);
    }

    @Test
    public void startAssistCall_returnTrue() {
        when(mAssistCallHandlerMock.startAssistCall()).thenReturn(true);

        assertTrue(mServiceAdapter.startAssistCall());

        verify(mAssistCallHandlerMock, times(1)).startAssistCall();
        verifyNoMoreInteractions(mAssistCallHandlerMock);
    }

    @Test
    public void cancelAssistCall_returnFalse() {
        when(mAssistCallHandlerMock.cancelAssistCall()).thenReturn(false);

        assertFalse(mServiceAdapter.cancelAssistCall());

        verify(mAssistCallHandlerMock, times(1)).cancelAssistCall();
        verifyNoMoreInteractions(mAssistCallHandlerMock);
    }

    @Test
    public void cancelAssistCall_returnTrue() {
        when(mAssistCallHandlerMock.cancelAssistCall()).thenReturn(true);

        assertTrue(mServiceAdapter.cancelAssistCall());

        verify(mAssistCallHandlerMock, times(1)).cancelAssistCall();
    }

    @Test
    public void terminateAssistCall_returnFalse() {
        when(mAssistCallHandlerMock.terminateAssistCall()).thenReturn(false);

        assertFalse(mServiceAdapter.terminateAssistCall());

        verify(mAssistCallHandlerMock, times(1)).terminateAssistCall();
        verifyNoMoreInteractions(mAssistCallHandlerMock);
    }

    @Test
    public void makeIVACall_returnTrue() {
        when(mIVACallHandlerMock.makeIVACall()).thenReturn(true);
        assertTrue(mServiceAdapter.makeIVACall());

        verify(mIVACallHandlerMock, times(1)).makeIVACall();
        verifyNoMoreInteractions(mAssistCallHandlerMock);
    }

    @Test
    public void makeIVACall_returnFalse() {
        when(mIVACallHandlerMock.makeIVACall()).thenReturn(false);
        assertFalse(mServiceAdapter.makeIVACall());

        verify(mIVACallHandlerMock, times(1)).makeIVACall();
        verifyNoMoreInteractions(mAssistCallHandlerMock);
    }

    @Test
    public void startIVACall_returnTrue() {
        when(mIVACallHandlerMock.startIVACall()).thenReturn(true);
        assertTrue(mServiceAdapter.startIVACall());

        verify(mIVACallHandlerMock, times(1)).startIVACall();
        verifyNoMoreInteractions(mAssistCallHandlerMock);
    }

    @Test
    public void startIVACall_returnFalse() {
        when(mIVACallHandlerMock.startIVACall()).thenReturn(false);
        assertFalse(mServiceAdapter.startIVACall());

        verify(mIVACallHandlerMock, times(1)).startIVACall();
        verifyNoMoreInteractions(mAssistCallHandlerMock);
    }

    @Test
    public void cancelIVACall_returnTrue() {
        when(mIVACallHandlerMock.cancelIVACall()).thenReturn(true);
        assertTrue(mServiceAdapter.cancelIVACall());

        verify(mIVACallHandlerMock, times(1)).cancelIVACall();
        verifyNoMoreInteractions(mAssistCallHandlerMock);
    }

    @Test
    public void cancelIVACall_returnFalse() {
        when(mIVACallHandlerMock.cancelIVACall()).thenReturn(false);
        assertFalse(mServiceAdapter.cancelIVACall());

        verify(mIVACallHandlerMock, times(1)).cancelIVACall();
        verifyNoMoreInteractions(mAssistCallHandlerMock);
    }

    @Test
    public void terminateIVACall_returnTrue() {
        when(mIVACallHandlerMock.terminateIVACall()).thenReturn(true);
        assertTrue(mServiceAdapter.terminateIVACall());

        verify(mIVACallHandlerMock, times(1)).terminateIVACall();
        verifyNoMoreInteractions(mAssistCallHandlerMock);
    }


    @Test
    public void terminateIVACall_returnFalse() {
        when(mIVACallHandlerMock.terminateIVACall()).thenReturn(false);
        assertFalse(mServiceAdapter.terminateIVACall());

        verify(mIVACallHandlerMock, times(1)).terminateIVACall();
        verifyNoMoreInteractions(mAssistCallHandlerMock);
    }

    @Test
    public void getProvisioningStatus() {
        when(mSubscriptionInfoMock.getCallProvisioningEnabled(any(ECallType.class))).thenReturn(true);
        assertTrue(mServiceAdapter.getCallProvisioningEnabled(ECallType.TYPE_CALL_SNA));
        verify(mSubscriptionInfoMock, times(1)).getCallProvisioningEnabled(any(ECallType.class));
    }


    @Test
    public void getCallState() {
        for (ECallStatus givenECallStatus : ECallStatus.values()) {
            when(mCurrentCallInfoMock.getCallStatus()).thenReturn(givenECallStatus);

            ECallStatus thenECallStatus = mServiceAdapter.getCallState();

            assertEquals(givenECallStatus, thenECallStatus);
        }

        verify(mCurrentCallInfoMock, times(ECallStatus.values().length)).getCallStatus();
    }

    @Test
    public void getCallType() {
        for (ECallType givenECallType: ECallType.values()) {
            when(mCurrentCallInfoMock.getCallType()).thenReturn(givenECallType);

            ECallType thenECallType = mServiceAdapter.getCallType();

            assertEquals(givenECallType, thenECallType);
        }

        verify(mCurrentCallInfoMock, times(ECallType.values().length)).getCallType();
        verifyNoMoreInteractions(mCurrentCallInfoMock);
    }

    @Test
    public void getLTESts() {
        for (ELTEStatus givenELTEStatus : ELTEStatus.values()) {
            when(mISignalStatusInfoMock.getLteStatus()).thenReturn(givenELTEStatus);

            ELTEStatus thenELTEStatus = mServiceAdapter.getLTESts();

            assertEquals(givenELTEStatus, thenELTEStatus);
        }

        verify(mISignalStatusInfoMock, times(ELTEStatus.values().length)).getLteStatus();
        verifyNoMoreInteractions(mISignalStatusInfoMock);
    }

    @Test
    public void getSigStat() {
        for (ESignalStrength givenESignalStrength : ESignalStrength.values()) {
            when(mISignalStatusInfoMock.getSignalStrengthStatus()).thenReturn(givenESignalStrength);

            ESignalStrength thenESignalStrength = mServiceAdapter.getSigStat();

            assertEquals(givenESignalStrength, thenESignalStrength);
        }

        verify(mISignalStatusInfoMock, times(ESignalStrength.values().length)).
                getSignalStrengthStatus();
        verifyNoMoreInteractions(mISignalStatusInfoMock);
    }

    @Test
    public void getProvisioningStatusEnabled_returnFalse() {
        when(mSubscriptionInfoMock.getCallProvisioningEnabled(any(ECallType.class))).
                thenReturn(false);

        for (ECallType callType : ECallType.values()) {
            assertFalse(mServiceAdapter.getCallProvisioningEnabled(callType));

            verify(mSubscriptionInfoMock, times(1)).getCallProvisioningEnabled(callType);
        }
    }

    @Test
    public void getProvisioningStatusEnabled_returnTrue() {
        when(mSubscriptionInfoMock.getCallProvisioningEnabled(any(ECallType.class))).
                thenReturn(true);

        for (ECallType callType : ECallType.values()) {
            assertTrue(mServiceAdapter.getCallProvisioningEnabled(callType));

            verify(mSubscriptionInfoMock, times(1)).getCallProvisioningEnabled(callType);
        }
    }

    @Test
    public void registerSubscriptionChange_returnTrue() {
        IFcaSubscriptionChange listener = mock(IFcaSubscriptionChange.class);

        assertTrue(mServiceAdapter.registerSubscriptionChange(listener));

        verify(mSubscriptionSubscriptionMock, times(1)).subscribe(listener);
        verifyNoMoreInteractions(listener);
    }

    @Test
    public void unregisterSubscriptionChange_returnTrue() {
        IFcaSubscriptionChange listener = mock(IFcaSubscriptionChange.class);

        assertTrue(mServiceAdapter.unregisterSubscriptionChange(listener));

        verify(mSubscriptionSubscriptionMock, times(1)).unsubscribe(listener);
        verifyNoMoreInteractions(listener);
    }

    @Test
    public void registerCallChange_returnTrue() {
        IFcaCallStateChange listener = mock(IFcaCallStateChange.class);

        assertTrue(mServiceAdapter.registerCallChange(listener));

        verify(mCallSubscriptionMock, times(1)).subscribe(listener);
        verifyNoMoreInteractions(listener);
    }

    @Test
    public void unregisterCallChange_returnTrue() {
        IFcaCallStateChange listener = mock(IFcaCallStateChange.class);

        assertTrue(mServiceAdapter.unregisterCallChange(listener));

        verify(mCallSubscriptionMock, times(1)).unsubscribe(listener);
        verifyNoMoreInteractions(listener);
    }

    @Test
    public void registerSignalStatusChange_returnTrue() {
        IFcaSignalStatusChange callback = mock(IFcaSignalStatusChange.class);

        assertTrue(mServiceAdapter.registerSignalStatusChange(callback));

        verify(mSignalSubscriptionMock, times(1)).subscribe(callback);
        verifyNoMoreInteractions(callback);
    }

    @Test
    public void unregisterSignalStatusChange_returnTrue() {
        IFcaSignalStatusChange callback = mock(IFcaSignalStatusChange.class);

        assertTrue(mServiceAdapter.unregisterSignalStatusChange(callback));

        verify(mSignalSubscriptionMock,times(1)).unsubscribe(callback);
        verifyNoMoreInteractions(callback);
    }

    @Test
    public void registerErrorChange_returnTrue() {
        IErrorCallBack callback = mock(IErrorCallBack.class);

        assertTrue(mServiceAdapter.registerErrorChange(callback));

        verify(mErrorSubscriptionMock, times(1)).subscribe(callback);
        verifyNoMoreInteractions(callback);
    }

    @Test
    public void unregisterErrorChange_returnTrue() {
        IErrorCallBack callback = mock(IErrorCallBack.class);

        assertTrue(mServiceAdapter.unregisterErrorChange(callback));

        verify(mErrorSubscriptionMock,times(1)).unsubscribe(callback);
        verifyNoMoreInteractions(callback);
    }

    @Test
    public void getWifiSSID() {
        String givenSSID = "TEST";

        when(mIWiFiSsidControlMock.getWifiSSID()).thenReturn(givenSSID);

        assertEquals(givenSSID, mServiceAdapter.getWifiSSID());

        verify(mIWiFiSsidControlMock, times(1)).getWifiSSID();
        verifyNoMoreInteractions(mIWiFiSsidControlMock);
    }

    @Test
    public void setWifiSSID() {
        String givenSSID = "TEST";

        when(mIWiFiSsidControlMock.setWifiSSID(givenSSID)).thenReturn(true);

        assertTrue(mServiceAdapter.setWifiSSID(givenSSID));

        verify(mIWiFiSsidControlMock, times(1)).setWifiSSID(givenSSID);
        verifyNoMoreInteractions(mIWiFiSsidControlMock);
    }

    @Test
    public void registerWiFiStateChange_returnFalse() {
        IFcaWiFiStateChange stateChange = mock(IFcaWiFiStateChange.class);

        when(mIWiFiStateSubscriptionMock.subscribe(any())).thenReturn(false);

        assertFalse(mServiceAdapter.registerWiFiStateChange(stateChange));

        verify(mIWiFiStateSubscriptionMock, times(1)).subscribe(stateChange);
        verifyNoMoreInteractions(stateChange);
        verifyNoMoreInteractions(mIWiFiStateSubscriptionMock);
    }

    @Test
    public void registerWiFiStateChange_returnTrue() {
        IFcaWiFiStateChange stateChange = mock(IFcaWiFiStateChange.class);

        when(mIWiFiStateSubscriptionMock.subscribe(any())).thenReturn(true);

        assertTrue(mServiceAdapter.registerWiFiStateChange(stateChange));

        verify(mIWiFiStateSubscriptionMock, times(1)).subscribe(stateChange);
        verifyNoMoreInteractions(stateChange);
        verifyNoMoreInteractions(mIWiFiStateSubscriptionMock);
    }

    @Test
    public void unregisterWiFiStateChange_returnFalse() {
        IFcaWiFiStateChange stateChange = mock(IFcaWiFiStateChange.class);

        when(mIWiFiStateSubscriptionMock.unsubscribe(any())).thenReturn(false);

        assertFalse(mServiceAdapter.unregisterWiFiStateChange(stateChange));

        verify(mIWiFiStateSubscriptionMock, times(1)).unsubscribe(stateChange);
        verifyNoMoreInteractions(stateChange);
        verifyNoMoreInteractions(mIWiFiStateSubscriptionMock);
    }

    @Test
    public void unregisterWiFiStateChange_returnTrue() {
        IFcaWiFiStateChange stateChange = mock(IFcaWiFiStateChange.class);

        when(mIWiFiStateSubscriptionMock.unsubscribe(any())).thenReturn(true);

        assertTrue(mServiceAdapter.unregisterWiFiStateChange(stateChange));

        verify(mIWiFiStateSubscriptionMock, times(1)).unsubscribe(stateChange);
        verifyNoMoreInteractions(stateChange);
        verifyNoMoreInteractions(mIWiFiStateSubscriptionMock);
    }

    @Test
    public void getWifiPassword() {
        String givenPassword = "TEST";

        when(mWiFiPasswordHandlerMock.getPassword()).thenReturn(givenPassword);

        assertEquals(givenPassword, mServiceAdapter.getWifiPassword());

        verify(mWiFiPasswordHandlerMock, times(1)).getPassword();
        verifyNoMoreInteractions(mWiFiPasswordHandlerMock);
    }

    @Test
    public void setWifiPassword_returnFalse() {
        String givenPassword = "TEST";

        when(mWiFiPasswordHandlerMock.setPassword(givenPassword)).thenReturn(false);

        assertFalse(mServiceAdapter.setWifiPassword(givenPassword));

        verify(mWiFiPasswordHandlerMock, times(1)).setPassword(givenPassword);
        verifyNoMoreInteractions(mWiFiPasswordHandlerMock);
    }

    @Test
    public void setWifiPassword_returnTrue() {
        String givenPassword = "TEST";

        when(mWiFiPasswordHandlerMock.setPassword(givenPassword)).thenReturn(true);

        assertTrue(mServiceAdapter.setWifiPassword(givenPassword));

        verify(mWiFiPasswordHandlerMock, times(1)).setPassword(givenPassword);
        verifyNoMoreInteractions(mWiFiPasswordHandlerMock);
    }

    @Test
    public void getWifiConnectedDeviceList() {
        String[] givenDevices = {"Device1", "Device2"};

        when(mWiFiConnectedDeviceInfoMock.getWifiConnectedDeviceList()).thenReturn(givenDevices);

        assertArrayEquals(givenDevices, mServiceAdapter.getWifiConnectedDeviceList());

        verify(mWiFiConnectedDeviceInfoMock, times(1)).getWifiConnectedDeviceList();
        verifyNoMoreInteractions(mWiFiConnectedDeviceInfoMock);
    }

    @Test
    public void registerDeviceListChange_returnFalse() {
        IFcaDeviceListChange givenChange = mock(IFcaDeviceListChange.class);

        when(mWiFiConnectedDeviceInfoMock.subscribe(givenChange)).thenReturn(false);

        assertFalse(mServiceAdapter.registerDeviceListChange(givenChange));

        verify(mWiFiConnectedDeviceInfoMock, times(1)).subscribe(givenChange);
        verifyNoMoreInteractions(givenChange);
        verifyNoMoreInteractions(mWiFiConnectedDeviceInfoMock);
    }

    @Test
    public void registerDeviceListChange_returnTrue() {
        IFcaDeviceListChange givenChange = mock(IFcaDeviceListChange.class);

        when(mWiFiConnectedDeviceInfoMock.subscribe(givenChange)).thenReturn(true);

        assertTrue(mServiceAdapter.registerDeviceListChange(givenChange));

        verify(mWiFiConnectedDeviceInfoMock, times(1)).subscribe(givenChange);
        verifyNoMoreInteractions(givenChange);
        verifyNoMoreInteractions(mWiFiConnectedDeviceInfoMock);
    }

    @Test
    public void unregisterDeviceListChange_returnFalse() {
        IFcaDeviceListChange givenChange = mock(IFcaDeviceListChange.class);

        when(mWiFiConnectedDeviceInfoMock.unsubscribe(givenChange)).thenReturn(false);

        assertFalse(mServiceAdapter.unregisterDeviceListChange(givenChange));

        verify(mWiFiConnectedDeviceInfoMock, times(1)).unsubscribe(givenChange);
        verifyNoMoreInteractions(givenChange);
        verifyNoMoreInteractions(mWiFiConnectedDeviceInfoMock);
    }

    @Test
    public void unregisterDeviceListChange_returnTrue() {
        IFcaDeviceListChange givenChange = mock(IFcaDeviceListChange.class);

        when(mWiFiConnectedDeviceInfoMock.unsubscribe(givenChange)).thenReturn(true);

        assertTrue(mServiceAdapter.unregisterDeviceListChange(givenChange));

        verify(mWiFiConnectedDeviceInfoMock, times(1)).unsubscribe(givenChange);
        verifyNoMoreInteractions(givenChange);
        verifyNoMoreInteractions(mWiFiConnectedDeviceInfoMock);
    }

    @Test
    public void getWiFiSts() {
        for (EWifiStatus givenEWifiStatus : EWifiStatus.values()) {
            when(mWiFiStatusHandlerMock.getWifiStatus()).thenReturn(givenEWifiStatus);

            assertEquals(givenEWifiStatus, mServiceAdapter.getWiFiSts());
        }

        verify(mWiFiStatusHandlerMock, times(EWifiStatus.values().length)).getWifiStatus();
        verifyNoMoreInteractions(mWiFiStatusHandlerMock);
    }

    @Test
    public void setWiFiOnOff_on_returnFalse() {
        when(mWiFiStatusHandlerMock.setWiFiOnOff(true)).thenReturn(false);

        assertFalse(mServiceAdapter.setWiFiOnOff(true));

        verify(mWiFiStatusHandlerMock, times(1)).setWiFiOnOff(true);
        verifyNoMoreInteractions(mWiFiStatusHandlerMock);
    }

    @Test
    public void setWiFiOnOff_off_returnFalse() {
        when(mWiFiStatusHandlerMock.setWiFiOnOff(false)).thenReturn(false);

        assertFalse(mServiceAdapter.setWiFiOnOff(false));

        verify(mWiFiStatusHandlerMock, times(1)).setWiFiOnOff(false);
        verifyNoMoreInteractions(mWiFiStatusHandlerMock);
    }

    @Test
    public void setWiFiOnOff_on_returnTrue() {
        when(mWiFiStatusHandlerMock.setWiFiOnOff(true)).thenReturn(true);

        assertTrue(mServiceAdapter.setWiFiOnOff(true));

        verify(mWiFiStatusHandlerMock, times(1)).setWiFiOnOff(true);
        verifyNoMoreInteractions(mWiFiStatusHandlerMock);
    }

    @Test
    public void setWiFiOnOff_off_returnTrue() {
        when(mWiFiStatusHandlerMock.setWiFiOnOff(false)).thenReturn(true);

        assertTrue(mServiceAdapter.setWiFiOnOff(false));

        verify(mWiFiStatusHandlerMock, times(1)).setWiFiOnOff(false);
        verifyNoMoreInteractions(mWiFiStatusHandlerMock);
    }

    @Test
    public void getWiFiFailSts() {
        for (EFailStatus givenEFailStatus : EFailStatus.values()) {
            when(mErrorStatusInfoMock.getWiFiFailSts()).thenReturn(givenEFailStatus);

            assertEquals(givenEFailStatus, mServiceAdapter.getWiFiFailSts());
        }
        verify(mErrorStatusInfoMock, times(EFailStatus.values().length)).getWiFiFailSts();
        verifyNoMoreInteractions(mErrorStatusInfoMock);
    }

    @Test
    public void getGPSFailSts() {
        for (EFailStatus givenEFailStatus : EFailStatus.values()) {
            when(mErrorStatusInfoMock.getGPSFailSts()).thenReturn(givenEFailStatus);

            assertEquals(givenEFailStatus, mServiceAdapter.getGPSFailSts());
        }
        verify(mErrorStatusInfoMock, times(EFailStatus.values().length)).getGPSFailSts();
        verifyNoMoreInteractions(mErrorStatusInfoMock);
    }

    @Test
    public void getEcallFailSts() {
        for (EFailStatus givenEFailStatus : EFailStatus.values()) {
            when(mErrorStatusInfoMock.getEcallFailSts()).thenReturn(givenEFailStatus);

            assertEquals(givenEFailStatus, mServiceAdapter.getEcallFailSts());
        }
        verify(mErrorStatusInfoMock, times(EFailStatus.values().length)).getEcallFailSts();
        verifyNoMoreInteractions(mErrorStatusInfoMock);
    }

    @Test
    public void getSystemFailSts() {
        for (EFailStatus givenEFailStatus : EFailStatus.values()) {
            when(mErrorStatusInfoMock.getSystemFailSts()).thenReturn(givenEFailStatus);

            assertEquals(givenEFailStatus, mServiceAdapter.getSystemFailSts());
        }
        verify(mErrorStatusInfoMock, times(EFailStatus.values().length)).getSystemFailSts();
        verifyNoMoreInteractions(mErrorStatusInfoMock);
    }

    @Test
    public void getBUBFailSts() {
        for (EBUBFailStatus givenEBUBFailStatus : EBUBFailStatus.values()) {
            when(mErrorStatusInfoMock.getBUBFailSts()).thenReturn(givenEBUBFailStatus);

            assertEquals(givenEBUBFailStatus, mServiceAdapter.getBUBFailSts());
        }
        verify(mErrorStatusInfoMock, times(EBUBFailStatus.values().length)).getBUBFailSts();
        verifyNoMoreInteractions(mErrorStatusInfoMock);
    }

    @Test
    public void testGetSosCallType() {
        for (SOSCallType type : SOSCallType.values()) {
            when(mSosCallStateSubscription.getSosCallType()).thenReturn(type);
            assertEquals(type, mServiceAdapter.getSOSCallType());
        }
        verify(mSosCallStateSubscription, times(SOSCallType.values().length)).getSosCallType();
        verifyNoMoreInteractions(mSosCallStateSubscription);
    }

    @Test
    public void testGetSosCallStatus() {
        for (SOSCallStatus status : SOSCallStatus.values()) {
            when(mSosCallStateSubscription.getSosCallStatus()).thenReturn(status);
            assertEquals(status, mServiceAdapter.getSOSCallStatus());
        }
        verify(mSosCallStateSubscription, times(SOSCallStatus.values().length)).getSosCallStatus();
        verifyNoMoreInteractions(mSosCallStateSubscription);
    }

    @Test
    public void testRegisterSosCallChange() {
        ISosCallStateChange listener = mock(ISosCallStateChange.class);
        when(mSosCallStateSubscription.subscribe(listener)).thenReturn(true);

        assertTrue(mServiceAdapter.registerSOSCallChange(listener));
        verify(mSosCallStateSubscription).subscribe(listener);
        verifyNoMoreInteractions(mSosCallStateSubscription);
    }

    @Test
    public void testUnregisterSosCallChange() {
        ISosCallStateChange listener = mock(ISosCallStateChange.class);
        when(mSosCallStateSubscription.unsubscribe(listener)).thenReturn(true);

        assertTrue(mServiceAdapter.unregisterSOSCallChange(listener));
        verify(mSosCallStateSubscription).unsubscribe(listener);
        verifyNoMoreInteractions(mSosCallStateSubscription);
    }
}
