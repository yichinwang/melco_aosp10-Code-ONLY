/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.isminteraction.IsmACallStatusHelper;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

@RunWith(MockitoJUnitRunner.class)
public class ProvisioningSubscriptionControlTest {
    @Mock
    private IProvisioningSubscriptionControlListener mSubscriptionMock;
    private static final List<ECallType> ASSIST_CALL_TYPES = new ArrayList<>();
    private ProvisioningSubscriptionControl mProvisioningControl;

    static {
        ASSIST_CALL_TYPES.add(ECallType.TYPE_CALL_ASSIST);
        ASSIST_CALL_TYPES.add(ECallType.TYPE_CALL_ASSIST_1);
        ASSIST_CALL_TYPES.add(ECallType.TYPE_CALL_ASSIST_2);
        ASSIST_CALL_TYPES.add(ECallType.TYPE_CALL_ASSIST_3);
        ASSIST_CALL_TYPES.add(ECallType.TYPE_CALL_ASSIST_4);
    }

    @Before
    public void setUp() throws Exception {
        mProvisioningControl = new ProvisioningSubscriptionControl(mSubscriptionMock);
        IsmACallStatusHelper.updateCallState(
                ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
    }

    @Test(expected = NullPointerException.class)
    public void subscriptionIsNull() {
        mProvisioningControl = new ProvisioningSubscriptionControl(null);
    }

    @Test
    public void notifyProvisioningStatusOnProvisioningChanged() {
        for (ECallType type : ECallType.values()) {
            mProvisioningControl.onProvisioningChanged(true, type);
            mProvisioningControl.onProvisioningChanged(false, type);
            verify(mSubscriptionMock, times(1)).onProvisioningChanged(true, type);
            verify(mSubscriptionMock, times(1)).onProvisioningChanged(false, type);
        }
    }

    @Test
    public void doNotNotifyAssistCallProvisioningWhenCameraIsActive() {
        mProvisioningControl.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);

        for (ECallType callType : ASSIST_CALL_TYPES) {
            mProvisioningControl.onProvisioningChanged(true, callType);
            mProvisioningControl.onProvisioningChanged(false, callType);
        }

        verifyZeroInteractions(mSubscriptionMock);
    }

    @Test
    public void notifyCachedProvisioningStatusAfterCameraBecomesInactive() {
        mProvisioningControl.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        mProvisioningControl.onProvisioningChanged(true, ECallType.TYPE_CALL_ASSIST_1);
        mProvisioningControl.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);

        verify(mSubscriptionMock, times(1))
                .onProvisioningChanged(true, ECallType.TYPE_CALL_ASSIST_1);
    }

    @Test
    public void doNotNotifyCachedProvisioningStatusAfterCameraBecomesInactive() {
        mProvisioningControl.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        mProvisioningControl.onProvisioningChanged(true, ECallType.TYPE_CALL_ASSIST);
        mProvisioningControl.onProvisioningChanged(false, ECallType.TYPE_CALL_SNA);
        mProvisioningControl.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);

        verifyZeroInteractions(mSubscriptionMock);
    }

    @Test
    public void notifyNotAssistCallProvisioningWhenCameraIsActive() {
        mProvisioningControl.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);

        for (ECallType type : ECallType.values()) {
            if (!ASSIST_CALL_TYPES.contains(type)) {
                mProvisioningControl.onProvisioningChanged(true, type);
                mProvisioningControl.onProvisioningChanged(false, type);

                verify(mSubscriptionMock, times(1)).onProvisioningChanged(true, type);
                verify(mSubscriptionMock, times(1)).onProvisioningChanged(false, type);
            }
        }
    }
}