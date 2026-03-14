/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.subscriptions;

import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.callstate.ICallStateSubscription;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.callstate.ICurrentCallInfo;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.errorstatus.IErrorStatusInfo;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.errorstatus.IErrorStatusSubscription;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.signalstatus.ISignalStatusInfo;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.signalstatus.ISignalStatusSubscription;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.subscription.ISubscriptionStatusInfo;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.subscription.ISubscriptionStatusSubscription;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateSubscriptionControlListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning.IProvisioningSubscriptionControlListener;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class SubscriptionsTest {
    private Subscriptions mSubscriptions;

    @Before
    public void TestInit() {
        mSubscriptions = new Subscriptions();
    }

    /**
     * Verifies that the function getCallStateSubscription() returns
     * valid interface ICallStateSubscription of CallStateSubscription.
     */
    @Test
    public void getCallStateSubscription_Returns_CallStateSubscription() {
        // Action
        ICallStateSubscription val = mSubscriptions.getCallStateSubscription();
        // Verification
        Assert.assertNotNull(val);
    }

    /**
     * Verifies that the function getCurrentCallInfo() returns
     * valid interface ICurrentCallInfo of CallStateSubscription.
     */
    @Test
    public void getCurrentCallInfo_Returns_CallStateSubscription() {
        // Action
        ICurrentCallInfo val = mSubscriptions.getCurrentCallInfo();
        // Verification
        Assert.assertNotNull(val);
    }

    /**
     * Verifies that the function getSignalStatusSubscription() returns
     * valid interface ISignalStatusSubscription of SignalStatusSubscription.
     */
    @Test
    public void getSignalStatusSubscription_Returns_SignalStatusSubscription() {
        // Action
        ISignalStatusSubscription val = mSubscriptions.getSignalStatusSubscription();
        // Verification
        Assert.assertNotNull(val);
    }

    /**
     * Verifies that the function getSignalStatusInfo() returns
     * valid interface ISignalStatusInfo of SignalStatusSubscription.
     */
    @Test
    public void getSignalStatusInfo_Returns_SignalStatusSubscription() {
        // Action
        ISignalStatusInfo val = mSubscriptions.getSignalStatusInfo();
        // Verification
        Assert.assertNotNull(val);
    }

    /**
     * Verifies that the function getSubscriptionStatusSubscription() returns
     * valid interface ISubscriptionStatusSubscription of SubscriptionStatusSubscription.
     */
    @Test
    public void getSubscriptionStatusSubscription_Returns_SubscriptionStatusSubscription() {
        // Action
        ISubscriptionStatusSubscription val = mSubscriptions.getSubscriptionStatusSubscription();
        // Verification
        Assert.assertNotNull(val);
    }

    /**
     * Verifies that the function getSubscriptionStatusInfo() returns
     * valid interface ISubscriptionStatusInfo of SubscriptionStatusSubscription.
     */
    @Test
    public void getSubscriptionStatusInfo_Returns_SubscriptionStatusSubscription() {
        // Action
        ISubscriptionStatusInfo val = mSubscriptions.getSubscriptionStatusInfo();
        // Verification
        Assert.assertNotNull(val);
    }

    /**
     * Verifies that the function getErrorStatusSubscription() returns
     * valid interface IErrorStatusSubscription of ErrorStatusSubscription.
     */
    @Test
    public void getErrorStatusSubscription_Returns_ErrorStatusSubscription() {
        // Action
        IErrorStatusSubscription val = mSubscriptions.getErrorStatusSubscription();
        // Verification
        Assert.assertNotNull(val);
    }

    /**
     * Verifies that the function getErrorStatusInfo() returns
     * valid interface IErrorStatusInfo of ErrorStatusSubscription.
     */
    @Test
    public void getErrorStatusInfo_Returns_ErrorStatusSubscription() {
        // Action
        IErrorStatusInfo val = mSubscriptions.getErrorStatusInfo();
        // Verification
        Assert.assertNotNull(val);
    }

    /**
     * Verifies that the function getCallStateControl() returns
     * valid interface ICallStateSubscriptionControlListener of CallStateSubscription.
     */
    @Test
    public void getCallStateControl_Returns_CallStateSubscription() {
        // Action
        ICallStateSubscriptionControlListener val = mSubscriptions.getCallStateControl();
        // Verification
        Assert.assertNotNull(val);
    }

    /**
     * Verifies that the function getProvisioningControl() returns
     * valid interface IProvisioningSubscriptionControlListener of SubscriptionStatusSubscription.
     */
    @Test
    public void getProvisioningControl_Returns_SubscriptionStatusSubscription() {
        // Action
        IProvisioningSubscriptionControlListener val = mSubscriptions.getProvisioningControl();
        // Verification
        Assert.assertNotNull(val);
    }
}
