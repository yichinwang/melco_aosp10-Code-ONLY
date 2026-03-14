/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate;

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
public class CallStateSubscriptionControlTest {
    @Mock
    private ICallStateSubscriptionControlListener mSubscriptionMock;
    private static final List<ECallType> ASSIST_CALL_TYPES = new ArrayList<>();
    private CallStateSubscriptionControl mCallStateControl;

    static {
        ASSIST_CALL_TYPES.add(ECallType.TYPE_CALL_ASSIST);
        ASSIST_CALL_TYPES.add(ECallType.TYPE_CALL_ASSIST_1);
        ASSIST_CALL_TYPES.add(ECallType.TYPE_CALL_ASSIST_2);
        ASSIST_CALL_TYPES.add(ECallType.TYPE_CALL_ASSIST_3);
        ASSIST_CALL_TYPES.add(ECallType.TYPE_CALL_ASSIST_4);
    }

    @Before
    public void setUp() throws Exception {
        mCallStateControl = new CallStateSubscriptionControl(mSubscriptionMock);
    }

    @Test(expected = NullPointerException.class)
    public void subscriptionIsNull() {
        mCallStateControl = new CallStateSubscriptionControl(null);
    }

    @Test
    public void notifyCallStatusOnCallStateChanged() {
        for (ECallType type : ECallType.values()) {
            for (ECallStatus status : ECallStatus.values()) {
                mCallStateControl.onCallStateChanged(type, status);
                verify(mSubscriptionMock, times(1)).onCallStateChanged(type, status);
            }
        }
    }

    @Test
    public void doNotNotifyAssistCallWhenCameraIsActive() {
        IsmACallStatusHelper.updateCallState(
                ECallType.TYPE_CALL_NO_CALL, ECallStatus.STATE_CALL_IDLE);
        mCallStateControl.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);

        for (ECallType callType : ASSIST_CALL_TYPES) {
            mCallStateControl.onCallStateChanged(callType, ECallStatus.STATE_CALL_DIALING);
        }

        verifyZeroInteractions(mSubscriptionMock);
    }

    @Test
    public void notifyCachedCallStatusAfterCameraBecomesInactive() {
        mCallStateControl.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        mCallStateControl.onCallStateChanged(ECallType.TYPE_CALL_ASSIST_1, ECallStatus.STATE_CALL_DIALING);
        mCallStateControl.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);

        verify(mSubscriptionMock, times(1))
                .onCallStateChanged(ECallType.TYPE_CALL_ASSIST_1, ECallStatus.STATE_CALL_DIALING);
    }

    @Test
    public void doNotNotifyCachedCallStatusAfterCameraBecomesInactive() {
        mCallStateControl.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        mCallStateControl.onCallStateChanged(ECallType.TYPE_CALL_ASSIST, ECallStatus.STATE_CALL_DIALING);
        mCallStateControl.onCallStateChanged(ECallType.TYPE_CALL_SNA, ECallStatus.STATE_CALL_SNA);
        mCallStateControl.onRearCameraStatusChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);

        verifyZeroInteractions(mSubscriptionMock);
    }
}
