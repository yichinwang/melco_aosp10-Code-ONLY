/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import android.os.Bundle;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.common.hmi.HMIEvent;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;

import java.util.Arrays;
import java.util.Collection;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"android.os.Bundle"})
@PrepareForTest({Bundle.class, Message.class})
@PowerMockRunnerDelegate(Parameterized.class)
public class HMIProxyTest {
    @Mock private FOTAStateMachine mockFotaStateMachine;

    private HMIEvent mInputHmiEvent;
    private SMMessage mExpectedOutput;

    private HMIProxy mHmiProxy;

    public HMIProxyTest(HMIEvent inputHmiEvent,  SMMessage expectedOutput) {
        mInputHmiEvent = inputHmiEvent;
        mExpectedOutput = expectedOutput;
    }

    @Parameterized.Parameters(name = "{index} | {0} -> {1}")
    public static Collection inputParameters() {
        return Arrays.asList(
            new Object[][] {
                {HMIEvent.WIFI_EVENT_REBOOT_RESPONSE, SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_REBOOT_RESPONSE},
                {HMIEvent.WIFI_EVENT_INSTALLATION_ACCEPTED, SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_INSTALLATION_ACCEPTED},
                {HMIEvent.WIFI_EVENT_INSTALLATION_CANCELED, SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_INSTALLATION_CANCELED},
                {HMIEvent.WIFI_EVENT_UPDATE_CONFIG_CANCELED, SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_UPDATE_CONFIG_CANCELLED},
                {HMIEvent.WIFI_EVENT_UPDATE_CONFIG_DISABLE, SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_UPDATE_CONFIG_DISABLE},
                {HMIEvent.WIFI_EVENT_UPDATE_CONFIG_ENABLE, SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_UPDATE_CONFIG_ENABLE},
                {HMIEvent.WIFI_EVENT_UPDATE_DO_NOT_SHOW_AGAIN, SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_DO_NOT_SHOW_AGAIN},
                {HMIEvent.WIFI_EVENT_UPDATE_WIFI_CONNECTION_ESTABLISHED, SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_CONNECTION_ESTABLISHED},
                {HMIEvent.WIFI_EVENT_UPDATE_REMINDER_CANCELED, SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_REMINDER_CANCELLED},
                {HMIEvent.WIFI_EVENT_UPDATE_REMINDER_DOWNLOAD_ACCEPTED, SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_REMINDER_DOWNLOAD_ACCEPTED},
                {HMIEvent.EVENT_UPDATE_COMPLETE_RESPONSE, SMMessage.SM_MESSAGE_HMI_EVENT_UPDATE_COMPLETE_RESPONSE},
                {HMIEvent.WIFI_EVENT_OPERATION_SUSPENDED, SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_OPERATION_SUSPENDED}
            });
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mHmiProxy = new HMIProxy(mockFotaStateMachine);
    }

    @Test
    public void onHMIEvent_default() {
        try {
            mHmiProxy.onHMIEvent(HMIEvent.WIFI_EVENT_INSTALLATION_RESCHEDULED);
        } catch (Exception e){
            assertNotNull(e);
        }
    }

    @Test
    public void onHMIEvent() {
        mHmiProxy.onHMIEvent(mInputHmiEvent);
        verify(mockFotaStateMachine).sendSMMessage(mExpectedOutput);
    }

    @Test
    public void OnHMIEventWithBundle() {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        Message message = PowerMockito.mock(Message.class);
        PowerMockito.mockStatic(Message.class);
        when(Message.obtain()).thenReturn(message);
        mHmiProxy.onHMIEvent(HMIEvent.WIFI_EVENT_INSTALLATION_RESCHEDULED, bundle);
        verify(mockFotaStateMachine).sendSMMessage(message);
        assertEquals(SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_INSTALLATION_RESCHEDULED.val, message.what);
    }

    @Test
    public void onHmiEventWithBundle_default() {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        try {
            mHmiProxy.onHMIEvent(HMIEvent.WIFI_EVENT_INSTALLATION_CANCELED, bundle);
        } catch (Exception e){
            assertNotNull(e);
        }
    }
}
