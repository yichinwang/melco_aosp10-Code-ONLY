/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.subscriptions.subscription;

import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaSubscriptionChange;

import android.os.RemoteCallbackList;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyZeroInteractions;

@RunWith(MockitoJUnitRunner.class)
public class SubscriptionStatusSubscriptionTest {

    private SubscriptionStatusSubscription mSubscriptionStatusSubscription;
    private ECallType mCallType = ECallType.TYPE_CALL_SNA;

    @Mock
    RemoteCallbackList<IFcaSubscriptionChange> mListenersMock;

    @Mock
    IFcaSubscriptionChange mSubscriptionStatusListenerMock;

    @Before
    public void CreateSubscriptionStatusSubscription() {
        mSubscriptionStatusSubscription = new SubscriptionStatusSubscription(mListenersMock);
    }

    /**
     * Verifies that the listener can be subscribed.
     */
    @Test
    public void RegisterCall() {
        // Action
        mSubscriptionStatusSubscription.subscribe(mSubscriptionStatusListenerMock);

        // Verification
        verify(mListenersMock, times(1)).register(mSubscriptionStatusListenerMock);
    }

    /**
     * Verifies that the null listener cannot be subscribed.
     */
    @Test
    public void RegisterNoCall() {
        // Action
        mSubscriptionStatusSubscription.subscribe(null);

        // Verification
        verifyZeroInteractions(mListenersMock);
    }

    /**
     * Verifies that the listener can be unsubscribed.
     */
    @Test
    public void UnregisterCall() {
        // Action
        mSubscriptionStatusSubscription.unsubscribe(mSubscriptionStatusListenerMock);

        // Verification
        verify(mListenersMock, times(1)).unregister(mSubscriptionStatusListenerMock);
    }

    /**
     * Verifies that the null listener cannot be unsubscribed.
     */
    @Test
    public void UnregisterNoCall() {
        // Action
        mSubscriptionStatusSubscription.unsubscribe(null);

        // Verification
        verifyZeroInteractions(mListenersMock);
    }

    /**
     * Verifies that the listener calls onCallProvisioningStatusChanged() function
     * when Provisioning status changed.
     */
    @Test
    public void onCallProvisioningStatusChangedCall() {
        // Arrangements
        when(mListenersMock.beginBroadcast()).thenReturn(1);
        when(mListenersMock.getBroadcastItem(0)).thenReturn(mSubscriptionStatusListenerMock);

        //Action
        mSubscriptionStatusSubscription.onProvisioningChanged(true, mCallType);

        //Verification
        try {
            verify(mSubscriptionStatusListenerMock, times(1)).onCallProvisioningChanged(true);
        }
        catch (Exception e) {
            Assert.assertTrue(e.getMessage() == null);
        }
    }

    /**
     * Verifies that the SubscriptionStatusSubscription module will not be created
     * and no interface functions will be called if any pointer is null
     */
    @Test(expected = NullPointerException.class)
    public void moduleCreationFail() {
        // Action
        SubscriptionStatusSubscription subscriptionStatusSubscription =
                new SubscriptionStatusSubscription(null);
    }

    /**
     * Verifies that no interface functions will be called
     * if listener's list is empty.
     */
    @Test
    public void interfaceFunctionsNoCall() {
        //Action
        mSubscriptionStatusSubscription.onProvisioningChanged(false, mCallType);

        // Verification
        verifyZeroInteractions(mSubscriptionStatusListenerMock);
    }

    @Test
    public void ignoreCallType() {
        for (ECallType callType : ECallType.values()) {
            mSubscriptionStatusSubscription.onProvisioningChanged(false, callType);
        }
        verifyZeroInteractions(mSubscriptionStatusListenerMock);
    }

    @Test
    public void getDefaultProvisioningStatus() {
        for (ECallType callType : ECallType.values()) {
            assertFalse(mSubscriptionStatusSubscription.getCallProvisioningEnabled(callType));
        }
    }

    @Test
    public void getProvisioningStatus() {
        for (ECallType callType : ECallType.values()) {
            mSubscriptionStatusSubscription.onProvisioningChanged(true, callType);
            assertTrue(mSubscriptionStatusSubscription.getCallProvisioningEnabled(callType));
        }
    }

}
