/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.connections.tbmcontroller;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.os.Binder;
import android.os.RemoteException;

import com.fca.uconnect.managers.ITBMController;
import com.fca.uconnectservice.applicationmanager.ApplicationManager;
import com.fca.uconnectservice.connections.ism.InfortaimentStateManager;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.ICallStateChangeCallback;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

// The fully qualified names are required for preparation for testing
// the internal anonymous class in the CallStateChangeCallback class.
@PrepareForTest(fullyQualifiedNames = {
        "com.fca.uconnectservice.connections.tbmcontroller.CallStateChangeCallback*",
        "com.fca.uconnectservice.connections.tbmcontroller.TbmControllerManager",
        "com.fca.uconnectservice.connections.ism.InfortaimentStateManager",
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.fca.uconnectservice.applicationmanager.ApplicationManager",
        "android.os.Binder"})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
@RunWith(PowerMockRunner.class)
public class CallStateChangeCallbackTest {

    private ICallStateChangeCallback mICallStateChangeCallback;

    private InfortaimentStateManager mIsmManagerMock;

    private TbmControllerManager mTbmManagerMock;

    private ApplicationManager mApplicationManagerMock;

    private static final int[] CALL_TYPES = new int[] {
            ITBMController.TYPE_CALL_NoCall,
            ITBMController.TYPE_CALL_ASSIST,
            ITBMController.TYPE_CALL_Concierge,
            ITBMController.TYPE_CALL_ECall,
            ITBMController.TYPE_CALL_Callback,
            ITBMController.TYPE_CALL_ACNCall,
            ITBMController.TYPE_CALL_ASSIST_1,
            ITBMController.TYPE_CALL_ASSIST_2,
            ITBMController.TYPE_CALL_ASSIST_3,
            ITBMController.TYPE_CALL_ASSIST_4,
            ITBMController.TYPE_CALL_SNA,
            ITBMController.TYPE_CALL_IVA,
            Integer.MIN_VALUE,
            Integer.MAX_VALUE,
    };

    private static final int[] CALL_STATES = new int[] {
            ITBMController.STATE_CALL_NOT_AVAILABLE,
            ITBMController.STATE_CALL_IDLE,
            ITBMController.STATE_CALL_DIALING,
            ITBMController.STATE_CALL_ATTEMPT_FAIL,
            ITBMController.STATE_CALL_CALL_ESTABLISHED,
            ITBMController.STATE_CALL_FAIL,
            ITBMController.STATE_CALL_ENDED,
            ITBMController.STATE_CALL_CALLBACK_WAIT,
            ITBMController.STATE_CALL_INCOMING_CALL,
            ITBMController.STATE_CALL_LOADING,
            ITBMController.STATE_CALL_MENU,
            ITBMController.STATE_CALL_AUTO_BCALL_LOADING,
            ITBMController.STATE_CALL_CALL_UPGRADE,
            ITBMController.STATE_CALL_SNA,
            Integer.MIN_VALUE,
            Integer.MAX_VALUE,
    };

    private static final int[] CALL_TERMINATE_REASONS = new int[] {
            0,
            1,
            Integer.MIN_VALUE,
            Integer.MAX_VALUE,
    };

    @Before
    public void createInstance() throws Exception {
        mockStatic(MLog.class);

        mockStatic(ApplicationManager.class);
        mApplicationManagerMock = mock(ApplicationManager.class);
        when(ApplicationManager.getInstance()).thenReturn(mApplicationManagerMock);

        mIsmManagerMock = mock(InfortaimentStateManager.class);
        whenNew(InfortaimentStateManager.class).withNoArguments().thenReturn(mIsmManagerMock);

        mTbmManagerMock = mock(TbmControllerManager.class);
        whenNew(TbmControllerManager.class).withNoArguments().thenReturn(mTbmManagerMock);

        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        mICallStateChangeCallback = new CallStateChangeCallback().getCallback();
    }

    @Test
    public void REF_30796_UT_001_isEcallOngoing_true_isECallFromIsm_true() throws RemoteException {
        when(mTbmManagerMock.isEcallOngoing(anyInt(), anyInt())).thenReturn(true);
        when(mIsmManagerMock.isECallFromIsm()).thenReturn(true);

        for (int callType : CALL_TYPES) {
            for (int callState : CALL_STATES) {
                for (int callTerminateReason : CALL_TERMINATE_REASONS) {
                    mICallStateChangeCallback.onCallStateChanged(callType, callState,
                            callTerminateReason);
                }
            }
        }

        verify(mApplicationManagerMock,
                times(CALL_TYPES.length * CALL_STATES.length * CALL_TERMINATE_REASONS.length))
                .setECALL_ACTIVE(true);
    }

    @Test
    public void REF_30796_UT_002_isEcallOngoing_false_isECallFromIsm_false() throws RemoteException {
        when(mTbmManagerMock.isEcallOngoing(anyInt(), anyInt())).thenReturn(false);
        when(mIsmManagerMock.isECallFromIsm()).thenReturn(false);

        for (int callType : CALL_TYPES) {
            for (int callState : CALL_STATES) {
                for (int callTerminateReason : CALL_TERMINATE_REASONS) {
                    mICallStateChangeCallback.onCallStateChanged(callType, callState,
                            callTerminateReason);
                }
            }
        }

        verify(mApplicationManagerMock,
                times(CALL_TYPES.length * CALL_STATES.length * CALL_TERMINATE_REASONS.length))
                .setECALL_ACTIVE(false);
    }

    @Test
    public void REF_30796_UT_003_isEcallOngoing_false_isECallFromIsm_true() throws RemoteException {
        when(mTbmManagerMock.isEcallOngoing(anyInt(), anyInt())).thenReturn(false);
        when(mIsmManagerMock.isECallFromIsm()).thenReturn(true);

        for (int callType : CALL_TYPES) {
            for (int callState : CALL_STATES) {
                for (int callTerminateReason : CALL_TERMINATE_REASONS) {
                    mICallStateChangeCallback.onCallStateChanged(callType, callState,
                            callTerminateReason);
                }
            }
        }

        verify(mApplicationManagerMock,
                times(CALL_TYPES.length * CALL_STATES.length * CALL_TERMINATE_REASONS.length))
                .setECALL_ACTIVE(true);
    }

    @Test
    public void REF_30796_UT_004_isEcallOngoing_true_isECallFromIsm_false() throws RemoteException {
        when(mTbmManagerMock.isEcallOngoing(anyInt(), anyInt())).thenReturn(false);
        when(mIsmManagerMock.isECallFromIsm()).thenReturn(true);

        for (int callType : CALL_TYPES) {
            for (int callState : CALL_STATES) {
                for (int callTerminateReason : CALL_TERMINATE_REASONS) {
                    mICallStateChangeCallback.onCallStateChanged(callType, callState,
                            callTerminateReason);
                }
            }
        }

        verify(mApplicationManagerMock,
                times(CALL_TYPES.length * CALL_STATES.length * CALL_TERMINATE_REASONS.length))
                .setECALL_ACTIVE(true);
    }

    @Test
    public void REF_30796_UT_005_arg_of_setEcallStatusFromTbm_is_true() throws RemoteException {
        when(mTbmManagerMock.isEcallOngoing(anyInt(), anyInt())).thenReturn(true);

        for (int callType : CALL_TYPES) {
            for (int callState : CALL_STATES) {
                for (int callTerminateReason : CALL_TERMINATE_REASONS) {
                    mICallStateChangeCallback.onCallStateChanged(callType, callState,
                            callTerminateReason);
                }
            }
        }

        verify(mTbmManagerMock,
                times(CALL_TYPES.length * CALL_STATES.length * CALL_TERMINATE_REASONS.length))
                .setEcallStatusFromTbm(true);
    }

    @Test
    public void REF_30796_UT_006_arg_of_setEcallStatusFromTbm_is_false() throws RemoteException {
        when(mTbmManagerMock.isEcallOngoing(anyInt(), anyInt())).thenReturn(false);

        for (int callType : CALL_TYPES) {
            for (int callState : CALL_STATES) {
                for (int callTerminateReason : CALL_TERMINATE_REASONS) {
                    mICallStateChangeCallback.onCallStateChanged(callType, callState,
                            callTerminateReason);
                }
            }
        }

        verify(mTbmManagerMock,
                times(CALL_TYPES.length * CALL_STATES.length * CALL_TERMINATE_REASONS.length))
                .setEcallStatusFromTbm(false);
    }

}
