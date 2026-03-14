/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning;

import com.mitsubishielectric.ahu.appservice.tbm.ECallType;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class ProvisioningProcessorTest {
    @Mock
    private IProvisioningProcessorListener mListenerMock1;
    @Mock
    private IProvisioningProcessorListener mListenerMock2;

    private ECallType mCallType = ECallType.TYPE_CALL_SNA;

    @Test
    public void oneSubscriberTest() {
        ProvisioningProcessor uut = new ProvisioningProcessor();
        uut.subscribe(mListenerMock1);
        uut.onProvisioning(true, mCallType);
        verify(mListenerMock1, times(1)).onProvisioningChanged(true, mCallType);
    }

    @Test
    public void twoSubscribersTest() {
        ProvisioningProcessor uut = new ProvisioningProcessor();
        uut.subscribe(mListenerMock1);
        uut.subscribe(mListenerMock2);
        uut.onProvisioning(true, mCallType);
        uut.onProvisioning(false, mCallType);

        verify(mListenerMock1, times(1)).onProvisioningChanged(true, mCallType);
        verify(mListenerMock1, times(2)).onProvisioningChanged(false, mCallType);

        verify(mListenerMock2, times(1)).onProvisioningChanged(true, mCallType);
        verify(mListenerMock2, times(2)).onProvisioningChanged(false, mCallType);
    }

    @Test
    public void twoSameSubscribersTest() {
        ProvisioningProcessor uut = new ProvisioningProcessor();
        uut.subscribe(mListenerMock1);
        uut.subscribe(mListenerMock1);
        uut.onProvisioning(true, mCallType);

        verify(mListenerMock1, times(1)).onProvisioningChanged(true, mCallType);
    }

    /* Test to see if Processor would not fail if notified without subscribers */
    @Test
    public void noSubscribersTest() {
        ProvisioningProcessor uut = new ProvisioningProcessor();
        uut.onProvisioning(true, mCallType);
    }

    @Test
    public void notifyCallTypeChanged() {
        ProvisioningProcessor uut = new ProvisioningProcessor();
        uut.subscribe(mListenerMock1);

        uut.onProvisioning(false, ECallType.TYPE_CALL_ECALL);
        uut.onProvisioning(false, ECallType.TYPE_CALL_ASSIST);
        uut.onProvisioning(false, ECallType.TYPE_CALL_CONCIERGE);
        verify(mListenerMock1, times(1)).onProvisioningChanged(false, ECallType.TYPE_CALL_ECALL);
        verify(mListenerMock1, times(1)).onProvisioningChanged(false, ECallType.TYPE_CALL_ASSIST);
        verify(mListenerMock1, times(1)).onProvisioningChanged(false, ECallType.TYPE_CALL_CONCIERGE);
    }
}