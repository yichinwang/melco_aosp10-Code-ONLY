/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcausercomfortservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.doNothing;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.RemoteCallbackList;

import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.managers.IUserComfortManager.LumbarInOutStatus;
import com.fca.uconnect.managers.IUserComfortManager.LumbarUpDownStatus;
import com.fca.uconnect.managers.IUserComfortManager.BolsterBackStatus;
import com.fca.uconnect.managers.IUserComfortManager.BolsterThighStatus;
import com.fca.uconnect.managers.IUserComfortManager.CurrentMassageStatus;
import com.mitsubishielectric.ahu.appservice.fcausercomfortservice.FcaUserComfortServiceLog;
import com.mitsubishielectric.ahu.appservice.fcausercomfortservice.FcaUserComfortServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcausercomfortserviceinterface.IFcaUserComfortService;
import com.mitsubishielectric.ahu.appservice.fcausercomfortserviceinterface.IFCAIUserComfortCallback;
import com.mitsubishielectric.ahu.appservice.fcausercomfortservice.FcaUserComfortService;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.Before;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.mockito.Mock;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class, FcaUserComfortServiceLog.class, Binder.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class FcaUserComfortServiceTest {

    private IFCAIUserComfortCallback mFcaUserComfortCallback_aidl = null;

    private FcaUserComfortService mService = null;
    private IFcaUserComfortService.Stub mBinder = null;

    @Before
    public void bindToServiceAidl() throws Exception {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        // should be initialized after suppressing Binder
        mFcaUserComfortCallback_aidl = new IFCAIUserComfortCallback.Stub() {

            @Override
            public void onLumbarInOutRequestChange(boolean isDriver,
                    int lumbarInOutStatus_ordinal) {}

            @Override
            public void onLumbarUpDownRequestChange(boolean isDriver,
                    int lumbarUpDownStatus_ordinal) {}

            @Override
            public void onBolsterBackRequestChange(boolean isDriver,
                    int bolsterBackStatus_ordinal) {}

            @Override
            public void onBolsterThighRequestChange(boolean isDriver, int
                    bolsterThighStatus_ordinal) {}

            @Override
            public void onMassageRequestChange(boolean isDriver, int massageControlStatus_ordinal,
                    int massageType_ordinal, int massageIntensity_ordinal,
                    int massageControl_ordinal) {}
            };

        // mock static entities of external dependency
        mockStatic(FcaUserComfortServiceLog.class);
        mockStatic(MLog.class);

        mService = new FcaUserComfortService();
        mBinder = (IFcaUserComfortService.Stub) mService.onBind(new Intent());
    }

    @Test
    public void REF_19458_UT_001_verifyThatBinderIsNotNull() {
        // verify static
        verifyStatic(MLog.class);
        MLog.i(FcaUserComfortServiceLog.FUNC_ID, FcaUserComfortServiceLog.LOG_ID_ON_BIND);

        assertNotNull("Service shall return valid (not null)" +
                " binder on successfull binding completion", mBinder);
    }

    @Test
    public void REF_19458_UT_002_verifyLifecycleMethods() {
        mService.onCreate();

        verifyStatic(MLog.class);
        MLog.i(FcaUserComfortServiceLog.FUNC_ID, FcaUserComfortServiceLog.LOG_ID_ON_CREATE);

        mService.onDestroy();

        verifyStatic(MLog.class);
        MLog.i(FcaUserComfortServiceLog.FUNC_ID, FcaUserComfortServiceLog.LOG_ID_ON_DESTROY);

        int launchSemantic = mService.onStartCommand(new Intent(), Service.START_FLAG_RETRY, 0);

        verifyStatic(MLog.class);
        MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                FcaUserComfortServiceLog.LOG_ID_ON_START_COMMAND, Service.START_FLAG_RETRY);

        assertEquals("Launch semantic returned from onStartCommand()" +
                " should be equal to START_STICKY", Service.START_STICKY, launchSemantic);
    }

    @Test
    public void REF_19458_UT_003_binderGetLumbarInOutRequestStatusShouldReturnDefaultValue()
            throws Exception {
        int res = mBinder.getLumbarInOutRequestStatus(true);

        verifyStatic(MLog.class);
        MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                FcaUserComfortServiceLog.LOG_ID_GET_LUMBAR_IN_OUT_REQUEST_STATUS, 1);
        assertEquals("This method should return the default value that corresponds " +
                "to the ordinal representation of the enum's value by index 0",
                LumbarInOutStatus.values()[0].ordinal(), res);

        res = mBinder.getLumbarInOutRequestStatus(false);

        verifyStatic(MLog.class);
        MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                FcaUserComfortServiceLog.LOG_ID_GET_LUMBAR_IN_OUT_REQUEST_STATUS, 0);
        assertEquals("This method should return the default value that corresponds " +
                "to the ordinal representation of the enum's value by index 0",
                LumbarInOutStatus.values()[0].ordinal(), res);
    }

    @Test
    public void REF_19458_UT_004_binderGetLumbarUpDownRequestStatusShouldReturnDefaultValue()
            throws Exception {
        int res = mBinder.getLumbarUpDownRequestStatus(true);

        verifyStatic(MLog.class);
        MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                FcaUserComfortServiceLog.LOG_ID_GET_LUMBAR_UP_DOWN_REQUEST_STATUS, 1);
        assertEquals("This method should return the default value that corresponds " +
                "to the ordinal representation of the enum's value by index 0",
                LumbarUpDownStatus.values()[0].ordinal(), res);

        res = mBinder.getLumbarUpDownRequestStatus(false);

        verifyStatic(MLog.class);
        MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                FcaUserComfortServiceLog.LOG_ID_GET_LUMBAR_UP_DOWN_REQUEST_STATUS, 0);
        assertEquals("This method should return the default value that corresponds " +
                "to the ordinal representation of the enum's value by index 0",
                LumbarUpDownStatus.values()[0].ordinal(), res);
    }

    @Test
    public void REF_19458_UT_005_binderGetBolsterBackRequestStatusShouldReturnDefaultValue()
            throws Exception {
        int res = mBinder.getBolsterBackRequestStatus(true);

        verifyStatic(MLog.class);
        MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                FcaUserComfortServiceLog.LOG_ID_GET_BOLSTER_BACK_REQUEST_STATUS, 1);
        assertEquals("This method should return the default value that corresponds " +
                "to the ordinal representation of the enum's value by index 0",
                BolsterBackStatus.values()[0].ordinal(), res);

        res = mBinder.getBolsterBackRequestStatus(false);

        verifyStatic(MLog.class);
        MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                FcaUserComfortServiceLog.LOG_ID_GET_BOLSTER_BACK_REQUEST_STATUS, 0);
        assertEquals("This method should return the default value that corresponds " +
                "to the ordinal representation of the enum's value by index 0",
                BolsterBackStatus.values()[0].ordinal(), res);
    }

    @Test
    public void REF_19458_UT_006_binderGetBolsterThighRequestStatusShouldReturnDefaultValue()
            throws Exception {
        int res = mBinder.getBolsterThighRequestStatus(true);

        verifyStatic(MLog.class);
        MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                FcaUserComfortServiceLog.LOG_ID_GET_BOLSTER_THIGH_REQUEST_STATUS, 1);
        assertEquals("This method should return the default value that corresponds " +
                "to the ordinal representation of the enum's value by index 0",
                BolsterThighStatus.values()[0].ordinal(), res);

        res = mBinder.getBolsterThighRequestStatus(false);

        verifyStatic(MLog.class);
        MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                FcaUserComfortServiceLog.LOG_ID_GET_BOLSTER_THIGH_REQUEST_STATUS, 0);
        assertEquals("This method should return the default value that corresponds " +
                "to the ordinal representation of the enum's value by index 0",
                BolsterThighStatus.values()[0].ordinal(), res);
    }

    @Test
    public void REF_19458_UT_007_binderGetMassageStatusPassInvalidMessageControlOrdinalAndCauseArrayIndexOutOfBoundsException() throws Exception {
        int inInvalidMassageControlVal = -1;
        CurrentMassageStatus outMassageStatus = mBinder.getMassageStatus(
                true, inInvalidMassageControlVal);

        verifyStatic(MLog.class);
        MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                FcaUserComfortServiceLog.LOG_ID_GET_MASSAGE_STATUS, 1, inInvalidMassageControlVal);
        verifyStatic(MLog.class);
        MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                FcaUserComfortServiceLog.LOG_ID_CURRENT_MASSAGE_STATUS_INVALID,
                inInvalidMassageControlVal);

        inInvalidMassageControlVal = 100;
        outMassageStatus = mBinder.getMassageStatus(false, inInvalidMassageControlVal);

        verifyStatic(MLog.class);
        MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                FcaUserComfortServiceLog.LOG_ID_GET_MASSAGE_STATUS, 0, inInvalidMassageControlVal);
        verifyStatic(MLog.class);
        MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                FcaUserComfortServiceLog.LOG_ID_CURRENT_MASSAGE_STATUS_INVALID,
                inInvalidMassageControlVal);
    }

    @Test
    public void REF_19458_UT_008_binderGetMassageStatusPassValidMessageControlOrdinal()
            throws Exception {
        int inValidMassageControlVal = 0;
        CurrentMassageStatus outMassageStatus = mBinder.getMassageStatus(
                true, inValidMassageControlVal);

        verifyStatic(MLog.class);
        MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                FcaUserComfortServiceLog.LOG_ID_GET_MASSAGE_STATUS, 1, inValidMassageControlVal);
        verifyStatic(MLog.class, never());
        MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                FcaUserComfortServiceLog.LOG_ID_CURRENT_MASSAGE_STATUS_INVALID,
                inValidMassageControlVal);

        inValidMassageControlVal = 1;
        outMassageStatus = mBinder.getMassageStatus(false, inValidMassageControlVal);

        verifyStatic(MLog.class);
        MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                FcaUserComfortServiceLog.LOG_ID_GET_MASSAGE_STATUS, 0, inValidMassageControlVal);
        verifyStatic(MLog.class, never());
        MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                FcaUserComfortServiceLog.LOG_ID_CURRENT_MASSAGE_STATUS_INVALID,
                inValidMassageControlVal);
    }

    @Test
    public void REF_19458_UT_009_binderRegisterUserComfortCallbackPassNullCallback()
            throws Exception {
        boolean status = mBinder.registerUserComfortCallback(null);

        verifyStatic(MLog.class);
        MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                FcaUserComfortServiceLog.LOG_ID_REGISTER_USER_COMFORT_CALLBACK);
        assertFalse("The operation should be cancelled if null callback has been passed," +
                " so false should be returned", status);
    }

    @Test
    public void REF_19458_UT_010_binderRegisterUserComfortCallbackPassValidCallback()
            throws Exception {
        RemoteCallbackList<IFCAIUserComfortCallback> remoteCallbackListMock =
                mock(RemoteCallbackList.class);
        Whitebox.setInternalState(mService, "mFcaUserComfortCallbacks", remoteCallbackListMock);
        when(remoteCallbackListMock.register(any())).thenReturn(true);

        boolean status = mBinder.registerUserComfortCallback(mFcaUserComfortCallback_aidl);

        verifyStatic(MLog.class);
        MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                FcaUserComfortServiceLog.LOG_ID_REGISTER_USER_COMFORT_CALLBACK);
        assertTrue("The operation should be successfull if valid callback has been passed, " +
                "so true should be returned", status);
    }

    @Test
    public void REF_19458_UT_011_binderUnregisterUserComfortCallbackPassNullCallback()
            throws Exception {
        boolean status = mBinder.unregisterUserComfortCallback(null);

        verifyStatic(MLog.class);
        MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                FcaUserComfortServiceLog.LOG_ID_UNREGISTER_USER_COMFORT_CALLBACK);
        assertFalse("The operation should be cancelled if null callback has been passed," +
                " so false should be returned", status);
    }

    @Test
    public void REF_19458_UT_012_binderUnregisterUserComfortCallbackPassValidCallback()
            throws Exception {
        RemoteCallbackList<IFCAIUserComfortCallback> remoteCallbackListMock =
                mock(RemoteCallbackList.class);
        Whitebox.setInternalState(mService, "mFcaUserComfortCallbacks", remoteCallbackListMock);
        when(remoteCallbackListMock.unregister(any())).thenReturn(true);

        boolean status = mBinder.unregisterUserComfortCallback(mFcaUserComfortCallback_aidl);

        verifyStatic(MLog.class);
        MLog.i(FcaUserComfortServiceLog.FUNC_ID,
                FcaUserComfortServiceLog.LOG_ID_UNREGISTER_USER_COMFORT_CALLBACK);
        assertTrue("The operation should be successfull if valid callback has been passed, " +
                "so true should be returned", status);
    }
}
