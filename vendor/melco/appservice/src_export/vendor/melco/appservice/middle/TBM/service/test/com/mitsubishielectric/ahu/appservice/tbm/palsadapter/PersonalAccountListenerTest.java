/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.palsadapter;

import com.mitsubishielectric.ahu.appservice.tbm.wifipassword.IWiFiPasswordHandler;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class PersonalAccountListenerTest {

    @Mock
    private IWiFiPasswordHandler mWiFiPasswordHandler;

    private PersonalAccountListener mListener;

    @Before
    public void setUp() {
        mListener = new PersonalAccountListener(mWiFiPasswordHandler);
    }

    @Test
    public void testClearPersonalDataReceived() {
        mListener.notifyPersonalAccountChange(
                PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_DELETE_ALL);
        Mockito.verify(mWiFiPasswordHandler).resetPassword();
    }

    @Test
    public void testUnsupportedUpdateStatus() {
        mListener.notifyPersonalAccountChange(
                PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_MEMORY_SEAT);
        Mockito.verifyZeroInteractions(mWiFiPasswordHandler);
    }
}
