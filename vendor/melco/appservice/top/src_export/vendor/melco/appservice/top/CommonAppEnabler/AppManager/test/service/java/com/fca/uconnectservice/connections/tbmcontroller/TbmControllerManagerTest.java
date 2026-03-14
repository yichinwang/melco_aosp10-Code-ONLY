/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.connections.tbmcontroller;

import static com.fca.uconnect.managers.ITBMController.TYPE_RESET_CLEAR_PERSONAL_DATA;
import static com.fca.uconnect.managers.ITBMController.TYPE_RESET_RESTORE_APP;
import static com.fca.uconnect.managers.ITBMController.TYPE_RESET_RESTORE_DEFAULT_SETTING;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.os.RemoteException;

import com.fca.ahu.lib.tbmcontrollerlib.TBMController;
import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.managers.ITBMController;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.ICallStateChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IErrorCallBack;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IFcaTbmControlService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest({
        IFcaTbmControlService.class,
        TBMController.class,
        ITBMController.class,
        ITBMController.FcaResetCallBack.class,
        ICallStateChangeCallback.class,
        CallStateChangeCallback.class,
        ErrorCallBack.class,
        IErrorCallBack.class,
        MLog.class,
        TbmControllerManager.class})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.fca.uconnectservice.connections.tbmcontroller.CallStateChangeCallback",
        "com.fca.uconnectservice.connections.tbmcontroller.ErrorCallBack"})
@RunWith(PowerMockRunner.class)
public class TbmControllerManagerTest {

    private IFcaTbmControlService mServiceMock;

    private TBMController mControllerMock;

    private ITBMController.FcaResetCallBack mResetCallbackMock;

    private ICallStateChangeCallback mICallStateChangeCallbackMock;

    private CallStateChangeCallback mCallStateChangeCallbackProviderMock;

    private ErrorCallBack mErrorCallBackProviderMock;

    private IErrorCallBack mIErrorCallBackMock;

    private TbmControllerManager mManager;

    @Before
    public void createInstance() throws Exception {
        mServiceMock = mock(IFcaTbmControlService.class);
        mControllerMock = mock(TBMController.class);
        mResetCallbackMock = mock(ITBMController.FcaResetCallBack.class);
        mICallStateChangeCallbackMock = mock(ICallStateChangeCallback.class);
        mCallStateChangeCallbackProviderMock = mock(CallStateChangeCallback.class);
        mICallStateChangeCallbackMock = mock(ICallStateChangeCallback.class);
        mErrorCallBackProviderMock = mock(ErrorCallBack.class);
        mockStatic(MLog.class);

        when(mCallStateChangeCallbackProviderMock.getCallback())
                .thenReturn(mICallStateChangeCallbackMock);
        whenNew(CallStateChangeCallback.class)
                .withAnyArguments()
                .thenReturn(mCallStateChangeCallbackProviderMock);
        when(mErrorCallBackProviderMock.getCallback()).thenReturn(mIErrorCallBackMock);
        whenNew(ErrorCallBack.class).withAnyArguments().thenReturn(mErrorCallBackProviderMock);

        mManager = new TbmControllerManager();
        mManager.setService(mServiceMock);
        mManager.setController(mControllerMock);
    }

    @Test
    public void REF_30798_UT_001_set_get_EcallStatusFromTbm_true() {
        mManager.setEcallStatusFromTbm(true);
        assertTrue(mManager.getEcallStatusFromTbm());
    }

    @Test
    public void REF_30798_UT_002_set_get_EcallStatusFromTbm_false() {
        mManager.setEcallStatusFromTbm(false);
        assertFalse(mManager.getEcallStatusFromTbm());
    }

    @Test
    public void REF_30798_UT_003_nulled_service_getWiFiFailSts() {
        mManager.setService(null);

        assertThrows(NullPointerException.class,
                () -> mManager.getWiFiFailSts());
    }

    @Test
    public void REF_30798_UT_004_nulled_service_getSystemFailSts() {
        mManager.setService(null);

        assertThrows(NullPointerException.class,
                () -> mManager.getSystemFailSts());
    }

    @Test
    public void REF_30798_UT_005_nulled_service_getEcallFailSts() {
        mManager.setService(null);

        assertThrows(NullPointerException.class,
                () -> mManager.getEcallFailSts());
    }

    @Test
    public void REF_30798_UT_006_nulled_service_registerCallChange() {
        mManager.setService(null);

        assertThrows(NullPointerException.class,
                () -> mManager.registerCallChange());
    }

    @Test
    public void REF_30798_UT_007_nulled_service_registerErrorChange() {
        mManager.setService(null);

        assertThrows(NullPointerException.class,
                () -> mManager.registerErrorChange());
    }

    @Test
    public void REF_30798_UT_008_nulled_service_unregisterCallChange() {
        mManager.setService(null);

        assertThrows(NullPointerException.class,
                () -> mManager.unregisterCallChange());
    }

    @Test
    public void REF_30798_UT_009_nulled_service_unregisterErrorChange() {
        mManager.setService(null);

        assertThrows(NullPointerException.class,
                () -> mManager.unregisterErrorChange());
    }

    @Test
    public void REF_30798_UT_010_setController_isConnected_true() {
        assertTrue(mManager.isConnected());
    }

    @Test
    public void REF_30798_UT_011_setController_isConnected_false() {
        mManager.setController(null);

        assertFalse(mManager.isConnected());
    }

    @Test
    public void REF_30798_UT_012_getCurrentECallStatus_false()
            throws SecurityException, RemoteException {
        when(mServiceMock.getCallState()).thenReturn(ITBMController.STATE_CALL_IDLE);
        when(mServiceMock.getCallType()).thenReturn(ITBMController.TYPE_CALL_NoCall);

        assertFalse(mManager.getCurrentECallStatus());
    }

    @Test
    public void REF_30798_UT_013_getCurrentECallStatus_true()
            throws SecurityException, RemoteException {
        when(mServiceMock.getCallState()).thenReturn(ITBMController.STATE_CALL_NOT_AVAILABLE);
        when(mServiceMock.getCallType()).thenReturn(ITBMController.TYPE_CALL_ECall);

        assertTrue(mManager.getCurrentECallStatus());
    }

    @Test
    public void REF_30798_UT_014_getCurrentECallStatus_getCallType_remoteExeption()
            throws SecurityException, RemoteException {
        when(mServiceMock.getCallType()).thenThrow(RemoteException.class);

        assertFalse(mManager.getCurrentECallStatus());
    }

    @Test
    public void REF_30798_UT_015_getCurrentECallStatus_getCallState_remoteExeption()
            throws SecurityException, RemoteException {
        when(mServiceMock.getCallState()).thenThrow(RemoteException.class);

        assertFalse(mManager.getCurrentECallStatus());
    }

    @Test
    public void REF_30798_UT_016_getCurrentECallStatus_getCallType_securityException()
            throws SecurityException, RemoteException {
        when(mServiceMock.getCallType()).thenThrow(SecurityException.class);

        assertFalse(mManager.getCurrentECallStatus());
    }

    @Test
    public void REF_30798_UT_017_getCurrentECallStatus_getCallState_securityException()
            throws SecurityException, RemoteException {
        when(mServiceMock.getCallState()).thenThrow(SecurityException.class);

        assertFalse(mManager.getCurrentECallStatus());
    }

    @Test
    public void REF_30798_UT_018_getCurrentECallStatus_service_null()
            throws SecurityException, RemoteException {
        mManager.setService(null);

        assertFalse(mManager.getCurrentECallStatus());
        verify(mServiceMock, never()).getCallState();
        verify(mServiceMock, never()).getCallType();
    }

    @Test
    public void REF_30798_UT_019_getWiFiFailSts_true()
            throws SecurityException, RemoteException {
        when(mServiceMock.getWiFiFailSts()).thenReturn(true);

        assertTrue(mManager.getWiFiFailSts());
    }

    @Test
    public void REF_30798_UT_020_getWiFiFailSts_false()
            throws SecurityException, RemoteException {
        when(mServiceMock.getWiFiFailSts()).thenReturn(false);

        assertFalse(mManager.getWiFiFailSts());
    }

    @Test
    public void REF_30798_UT_021_getSystemFailSts_true()
            throws SecurityException, RemoteException {
        when(mServiceMock.getSystemFailSts()).thenReturn(true);

        assertTrue(mManager.getSystemFailSts());
    }

    @Test
    public void REF_30798_UT_022_getSystemFailSts_false()
            throws SecurityException, RemoteException {
        when(mServiceMock.getSystemFailSts()).thenReturn(false);

        assertFalse(mManager.getSystemFailSts());
    }

    @Test
    public void REF_30798_UT_023_getEcallFailSts_true() throws SecurityException, RemoteException {
        when(mServiceMock.getEcallFailSts()).thenReturn(true);

        assertTrue(mManager.getEcallFailSts());
    }

    @Test
    public void REF_30798_UT_024_getEcallFailSts_false()
            throws SecurityException, RemoteException {
        when(mServiceMock.getEcallFailSts()).thenReturn(false);

        assertFalse(mManager.getEcallFailSts());
    }

    @Test
    public void REF_30798_UT_025_isEcallOngoing_all_combinations()
            throws SecurityException, RemoteException {
        for (EcallTypeStateDataSet.Entry entry : EcallTypeStateDataSet.getData()) {
            boolean result = mManager.isEcallOngoing(entry.getCallType(), entry.getCallState());

            String assertMsg =
                    "callState:" + entry.getCallState() +
                    " callType:" + entry.getCallType();
            if (entry.isIsEcallOngoing()) {
                assertTrue(assertMsg, result);
            } else {
                assertFalse(assertMsg, result);
            }
        }
    }

    @Test
    public void REF_30798_UT_026_registerResetCallback_false() throws PropertyNotSupported {
        when(mControllerMock.registerResetCallback(any())).thenReturn(false);

        assertFalse(mManager.registerResetCallback(mResetCallbackMock));
    }

    @Test
    public void REF_30798_UT_027_registerResetCallback_true() throws PropertyNotSupported {
        when(mControllerMock.registerResetCallback(any())).thenReturn(true);

        assertTrue(mManager.registerResetCallback(mResetCallbackMock));
    }

    @Test
    public void REF_30798_UT_028_registerResetCallback_argument_does_not_change()
            throws PropertyNotSupported {
        when(mControllerMock.registerResetCallback(any())).thenReturn(true);

        mManager.registerResetCallback(mResetCallbackMock);

        verify(mControllerMock, times(1)).registerResetCallback(mResetCallbackMock);
    }

    @Test
    public void REF_30798_UT_029_registerResetCallback_nulled_controller()
            throws PropertyNotSupported {
        mManager.setController(null);

        assertThrows(NullPointerException.class,
                () -> mManager.registerResetCallback(mResetCallbackMock));
    }

    @Test
    public void REF_30798_UT_030_unregisterResetCallback_false() throws PropertyNotSupported {
        when(mControllerMock.unregisterResetCallback(any())).thenReturn(false);

        assertFalse(mManager.unregisterResetCallback(mResetCallbackMock));
    }

    @Test
    public void REF_30798_UT_031_unregisterResetCallback_true() throws PropertyNotSupported {
        when(mControllerMock.unregisterResetCallback(any())).thenReturn(true);

        assertTrue(mManager.unregisterResetCallback(mResetCallbackMock));
    }

    @Test
    public void REF_30798_UT_032_unregisterResetCallback_argument_does_not_change()
            throws PropertyNotSupported {
        when(mControllerMock.unregisterResetCallback(any())).thenReturn(true);

        mManager.unregisterResetCallback(mResetCallbackMock);

        verify(mControllerMock, times(1)).unregisterResetCallback(mResetCallbackMock);
    }

    @Test
    public void REF_30798_UT_033_unregisterResetCallback_nulled_controller()
            throws PropertyNotSupported {
        mManager.setController(null);

        assertThrows(NullPointerException.class,
                () -> mManager.unregisterResetCallback(mResetCallbackMock));
    }

    @Test
    public void REF_30798_UT_034_tbmReset_false() throws PropertyNotSupported {
        when(mControllerMock.tbmReset(anyInt())).thenReturn(false);

        assertFalse(mManager.tbmReset(42));
    }

    @Test
    public void REF_30798_UT_035_tbmReset_true() throws PropertyNotSupported {
        when(mControllerMock.tbmReset(anyInt())).thenReturn(true);

        assertTrue(mManager.tbmReset(42));
    }

    @Test
    public void REF_30798_UT_036_tbmReset_argument_does_not_change() throws PropertyNotSupported {
        when(mControllerMock.tbmReset(anyInt())).thenReturn(true);

        mManager.tbmReset(42);

        verify(mControllerMock, times(1)).tbmReset(42);
    }

    @Test
    public void REF_30798_UT_037_tbmReset_nulled_controller() throws PropertyNotSupported {
        mManager.setController(null);

        assertThrows(NullPointerException.class,
                () -> mManager.tbmReset(42));
    }

    @Test
    public void REF_30798_UT_037_unregisterResetCallback_nulled_argument_false()
            throws PropertyNotSupported {
        when(mControllerMock.unregisterResetCallback(any())).thenReturn(false);

        assertFalse(mManager.unregisterResetCallback(null));
    }

    @Test
    public void REF_30798_UT_038_unregisterResetCallback_nulled_argument_true()
            throws PropertyNotSupported {
        when(mControllerMock.unregisterResetCallback(any())).thenReturn(true);

        assertTrue(mManager.unregisterResetCallback(null));
    }

    @Test
    public void REF_30798_UT_039_registerResetCallback_nulled_argument_false()
            throws PropertyNotSupported {
        when(mControllerMock.registerResetCallback(any())).thenReturn(false);

        assertFalse(mManager.registerResetCallback(null));
    }

    @Test
    public void REF_30798_UT_040_registerResetCallback_nulled_argument_true()
            throws PropertyNotSupported {
        when(mControllerMock.registerResetCallback(any())).thenReturn(true);

        assertTrue(mManager.registerResetCallback(null));
    }

    @Test
    public void REF_30798_UT_041_tbmReset_TYPE_RESET_RESTORE_APP() throws PropertyNotSupported {
        when(mControllerMock.tbmReset(TYPE_RESET_RESTORE_APP)).thenReturn(true);

        assertTrue(mManager.tbmReset(TYPE_RESET_RESTORE_APP));
    }

    @Test
    public void REF_30798_UT_042_tbmReset_TYPE_RESET_CLEAR_PERSONAL_DATA()
            throws PropertyNotSupported {
        when(mControllerMock.tbmReset(TYPE_RESET_CLEAR_PERSONAL_DATA)).thenReturn(true);

        assertTrue(mManager.tbmReset(TYPE_RESET_CLEAR_PERSONAL_DATA));
    }

    @Test
    public void REF_30798_UT_043_tbmReset_TYPE_RESET_RESTORE_DEFAULT_SETTING()
            throws PropertyNotSupported {
        when(mControllerMock.tbmReset(TYPE_RESET_RESTORE_DEFAULT_SETTING)).thenReturn(true);

        assertTrue(mManager.tbmReset(TYPE_RESET_RESTORE_DEFAULT_SETTING));
    }

    @Test
    public void REF_30798_UT_044_registerCallChange_right_callback()
            throws SecurityException, RemoteException {
        mManager.registerCallChange();

        verify(mServiceMock).registerCallChange(mICallStateChangeCallbackMock);
    }

    @Test
    public void REF_30798_UT_045_registerCallChange_true()
            throws SecurityException, RemoteException {
        when(mServiceMock.registerCallChange(any())).thenReturn(true);

        assertTrue(mManager.registerCallChange());
    }

    @Test
    public void REF_30798_UT_046_registerCallChange_false()
            throws SecurityException, RemoteException {
        when(mServiceMock.registerCallChange(any())).thenReturn(false);

        assertFalse(mManager.registerCallChange());
    }

    @Test
    public void REF_30798_UT_047_registerErrorChange_right_callback()
            throws SecurityException, RemoteException {
        mManager.registerErrorChange();

        verify(mServiceMock).registerErrorChange(mIErrorCallBackMock);
    }

    @Test
    public void REF_30798_UT_048_registerErrorChange_true()
            throws SecurityException, RemoteException {
        when(mServiceMock.registerErrorChange(any())).thenReturn(true);

        assertTrue(mManager.registerErrorChange());
    }

    @Test
    public void REF_30798_UT_049_registerErrorChange_false()
            throws SecurityException, RemoteException {
        when(mServiceMock.registerErrorChange(any())).thenReturn(false);

        assertFalse(mManager.registerErrorChange());
    }

    @Test
    public void REF_30798_UT_050_unregisterCallChange_right_callback()
            throws SecurityException, RemoteException {
        mManager.unregisterCallChange();

        verify(mServiceMock).unregisterCallChange(mICallStateChangeCallbackMock);
    }

    @Test
    public void REF_30798_UT_050_unregisterErrorChange_right_callback()
            throws SecurityException, RemoteException {
        mManager.unregisterErrorChange();

        verify(mServiceMock).unregisterErrorChange(mIErrorCallBackMock);
    }

}
