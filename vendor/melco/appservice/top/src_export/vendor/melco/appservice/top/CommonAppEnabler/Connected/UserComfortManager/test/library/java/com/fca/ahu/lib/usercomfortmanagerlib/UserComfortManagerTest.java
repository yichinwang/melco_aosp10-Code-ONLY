/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.usercomfortmanagerlib;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyBoolean;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.times;

import android.os.Binder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.fcausercomfortserviceinterface.IFcaUserComfortService;
import com.mitsubishielectric.ahu.appservice.fcausercomfortserviceinterface.IFCAIUserComfortCallback;
import com.mitsubishielectric.ahu.appservice.fcausercomfortserviceinterface.IFCAIUserComfortCallback.Stub;
import com.mitsubishielectric.ahu.appservice.fcausercomfortserviceinterface.ParcelCurrentMassageStatus;
import com.fca.ahu.lib.usercomfortmanagerlib.UserComfortManager;
import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.managers.IUserComfortManager;
import com.fca.uconnect.managers.IUserComfortManager.FCAIUserComfortCallback;
import com.fca.uconnect.managers.IUserComfortManager.LumbarInOutStatus;
import com.fca.uconnect.managers.IUserComfortManager.LumbarUpDownStatus;
import com.fca.uconnect.managers.IUserComfortManager.BolsterBackStatus;
import com.fca.uconnect.managers.IUserComfortManager.BolsterThighStatus;
import com.fca.uconnect.managers.IUserComfortManager.MassageControlStatus;
import com.fca.uconnect.managers.IUserComfortManager.MassageType;
import com.fca.uconnect.managers.IUserComfortManager.MassageIntensity;
import com.fca.uconnect.managers.IUserComfortManager.MassageControl;
import com.fca.uconnect.managers.IUserComfortManager.CurrentMassageStatus;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.Before;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.mockito.Mock;

import java.util.Set;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ParcelCurrentMassageStatus.class, Binder.class})
public class UserComfortManagerTest {

    private class FCACallbackMock implements FCAIUserComfortCallback {
        public void onLumbarInOutRequestChange(
                boolean isDriver, LumbarInOutStatus lumbarInOutStatus) {}

        public void onLumbarUpDownRequestChange(
                boolean isDriver, LumbarUpDownStatus lumbarUpDownStatus) {}

        public void onBolsterBackRequestChange(
                boolean isDriver, BolsterBackStatus bolsterBackStatus) {}

        public void onBolsterThighRequestChange(
                boolean isDriver, BolsterThighStatus bolsterThighStatus) {}

        public void onMassageRequestChange(boolean isDriver,
                MassageControlStatus massageControlStatus, MassageType massageType,
                MassageIntensity massageIntensity, MassageControl massageControl) {}
    };

    @Mock
    private IFcaUserComfortService mServiceMock;

    private UserComfortManager mManager = null;

    private final String API_VERSION = IUserComfortManager.version;
    private final String USER_COMFORT_CALLBACK_AIDL = "mFcaUserComfortCallback_aidl";
    private final String USER_COMFORT_CALLBACKS = "mFcaUserComfortCallbacks";

    private static final int INVALID_VALUE = 100;
    private static final int INVALID_NEGATIVE_VALUE = -1;

    @Before
    public void createManagerInstance() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        reset(mServiceMock);
        mManager = new UserComfortManager(mServiceMock);
    }

    @Test
    public void REF_19459_UT_001_getManagerVersion() {
        assertEquals("API version of UserComfortManager is expected to be " + API_VERSION,
                API_VERSION, mManager.getManagerVersion());
    }

    @Test
    public void REF_19459_UT_002_getLumbarInOutRequestStatusCauseRemoteException()
            throws Exception {
        when(mServiceMock.getLumbarInOutRequestStatus(true)).thenThrow(RemoteException.class);
        try {
            mManager.getLumbarInOutRequestStatus(true);
            fail("getLumbarInOutRequestStatus should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }
    }

    @Test
    public void REF_19459_UT_003_getLumbarInOutRequestStatusCauseOnotherException()
            throws Exception {
        when(mServiceMock.getLumbarInOutRequestStatus(true)).thenThrow(RuntimeException.class);
        try {
            mManager.getLumbarInOutRequestStatus(true);
            fail("getLumbarInOutRequestStatus should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }
    }

    @Test
    public void REF_19459_UT_004_getLumbarInOutRequestStatusCauseArrayIndexOutOfBoundsException()
            throws Exception {
        when(mServiceMock.getLumbarInOutRequestStatus(true)).thenReturn(INVALID_NEGATIVE_VALUE);
        try {
            mManager.getLumbarInOutRequestStatus(true);
            fail("getLumbarInOutRequestStatus should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }
    }

    @Test
    public void REF_19459_UT_005_getLumbarInOutRequestStatusReturnValidDataFromService()
            throws Exception {
        when(mServiceMock.getLumbarInOutRequestStatus(true)).thenReturn(
                LumbarInOutStatus.NO_REQUEST_IN_OUT.ordinal());

        try {
            mManager.getLumbarInOutRequestStatus(true);
            fail("getLumbarInOutRequestStatus should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }
    }

    @Test
    public void REF_19459_UT_006_getLumbarUpDownRequestStatusCauseRemoteException()
            throws Exception {
        when(mServiceMock.getLumbarUpDownRequestStatus(true)).thenThrow(RemoteException.class);
        try {
            mManager.getLumbarUpDownRequestStatus(true);
            fail("getLumbarUpDownRequestStatus should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }
    }

    @Test
    public void REF_19459_UT_007_getLumbarUpDownRequestStatusCauseOnotherException()
            throws Exception {
        when(mServiceMock.getLumbarUpDownRequestStatus(true)).thenThrow(RuntimeException.class);
        try {
            mManager.getLumbarUpDownRequestStatus(true);
            fail("getLumbarUpDownRequestStatus should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }
    }

    @Test
    public void REF_19459_UT_008_getLumbarUpDownRequestStatusCauseArrayIndexOutOfBoundsException()
            throws Exception {
        when(mServiceMock.getLumbarUpDownRequestStatus(true)).thenReturn(INVALID_VALUE);
        try {
            mManager.getLumbarUpDownRequestStatus(true);
            fail("getLumbarUpDownRequestStatus should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }
    }

    @Test
    public void REF_19459_UT_009_getLumbarUpDownRequestStatusReturnValidDataFromService()
            throws Exception {
        when(mServiceMock.getLumbarUpDownRequestStatus(true)).thenReturn(
                LumbarUpDownStatus.LUMBAR_UP.ordinal());
        try {
            mManager.getLumbarUpDownRequestStatus(true);
            fail("getLumbarUpDownRequestStatus should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }
    }

    @Test
    public void REF_19459_UT_010_getBolsterBackRequestStatusCauseRemoteException()
            throws Exception {
        when(mServiceMock.getBolsterBackRequestStatus(true)).thenThrow(RemoteException.class);
        try {
            mManager.getBolsterBackRequestStatus(true);
            fail("getBolsterBackRequestStatus should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }
    }

    @Test
    public void REF_19459_UT_011_getBolsterBackRequestStatusCauseRemoteExceptionAnotherException()
            throws Exception {
        when(mServiceMock.getBolsterBackRequestStatus(true)).thenThrow(RuntimeException.class);
        try {
            mManager.getBolsterBackRequestStatus(true);
            fail("getBolsterBackRequestStatus should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }
    }

    @Test
    public void REF_19459_UT_012_getBolsterBackRequestStatusCauseArrayIndexOutOfBoundsException()
            throws Exception {
        when(mServiceMock.getBolsterBackRequestStatus(true)).thenReturn(INVALID_NEGATIVE_VALUE);
        try {
            mManager.getBolsterBackRequestStatus(true);
            fail("getBolsterBackRequestStatus should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }
    }

    @Test
    public void REF_19459_UT_013_getBolsterBackRequestStatusReturnValidDataFromService()
            throws Exception {
        when(mServiceMock.getBolsterBackRequestStatus(true)).thenReturn(
                BolsterBackStatus.SNA_BACK.ordinal());
        try {
            mManager.getBolsterBackRequestStatus(true);
            fail("getBolsterBackRequestStatus should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }
    }

    @Test
    public void REF_19459_UT_014_getBolsterThighRequestStatusCauseRemoteException()
            throws Exception {
        when(mServiceMock.getBolsterThighRequestStatus(true)).thenThrow(RemoteException.class);
        try {
            mManager.getBolsterThighRequestStatus(true);
            fail("getBolsterThighRequestStatus should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }
    }

    @Test
    public void REF_19459_UT_015_getBolsterThighRequestStatusCauseArrayIndexOutOfBoundsException()
            throws Exception {
        when(mServiceMock.getBolsterThighRequestStatus(false)).thenReturn(INVALID_NEGATIVE_VALUE);
        try {
            mManager.getBolsterThighRequestStatus(false);
            fail("getBolsterThighRequestStatus should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }
    }

    @Test
    public void REF_19459_UT_016_getBolsterThighRequestStatusCauseAnotherException()
            throws Exception {
        when(mServiceMock.getBolsterThighRequestStatus(false)).thenThrow(RuntimeException.class);
        try {
            mManager.getBolsterThighRequestStatus(false);
            fail("getBolsterThighRequestStatus should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }
    }

    @Test
    public void REF_19459_UT_017_getBolsterThighRequestStatusReturnValidDataFromService()
            throws Exception {
        when(mServiceMock.getBolsterThighRequestStatus(true)).thenReturn(
                BolsterThighStatus.NO_REQUEST_THIGH.ordinal());
        try {
            mManager.getBolsterThighRequestStatus(true);
            fail("getBolsterThighRequestStatus should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }
    }

    @Test
    public void REF_19459_UT_018_getMassageStatusCauseRemoteException() throws Exception {
        when(mServiceMock.getMassageStatus(true, MassageControl.GENERIC_REQ.ordinal())).thenThrow(
                RemoteException.class);
        try {
            mManager.getMassageStatus(true, MassageControl.GENERIC_REQ);
            fail("getMassageStatus should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }

        verify(mServiceMock, times(1)).getMassageStatus(true, MassageControl.GENERIC_REQ.ordinal());
    }

    @Test
    public void REF_19459_UT_019_getMassageStatusCauseRuntimeException() throws Exception {
        when(mServiceMock.getMassageStatus(true, MassageControl.GENERIC_REQ.ordinal())).thenThrow(
                RuntimeException.class);
        try {
            mManager.getMassageStatus(true, MassageControl.GENERIC_REQ);
            fail("getMassageStatus should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }

        verify(mServiceMock, times(1)).getMassageStatus(true, MassageControl.GENERIC_REQ.ordinal());
    }

    @Test
    public void REF_19459_UT_020_getMassageStatusPassNull() throws Exception {
        ParcelCurrentMassageStatus currentMassageStatusAidl = spy(new ParcelCurrentMassageStatus());
        when(mServiceMock.getMassageStatus(anyBoolean(), anyInt())).thenReturn(
                currentMassageStatusAidl);
        try {
            mManager.getMassageStatus(true, null);
            fail("getMassageStatus should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }

        verifyZeroInteractions(mServiceMock);
    }

    @Test
    public void REF_19459_UT_021_getMassageStatusReturnValidDataFromService() throws Exception {
        when(mServiceMock.getMassageStatus(true, MassageControl.UPPERBACK_MASSAGE_REQ.ordinal())).
                thenReturn(new ParcelCurrentMassageStatus());
        try {
            mManager.getMassageStatus(true, MassageControl.UPPERBACK_MASSAGE_REQ);
            fail("getMassageStatus should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }
        verify(mServiceMock, times(1)).getMassageStatus(true,
                MassageControl.UPPERBACK_MASSAGE_REQ.ordinal());
    }

    @Test
    public void REF_19459_UT_022_registerUserComfortCallbackCallbackNull() throws Exception {
        try {
            mManager.registerUserComfortCallback(null);
            fail("registerUserComfortCallback should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }
        verifyZeroInteractions(mServiceMock);
    }

    @Test
    public void REF_19459_UT_023_registerUserComfortCallbackCauseRemoteException()
            throws Exception {
        Set<FCAIUserComfortCallback> fcaCallbackList =
                Whitebox.getInternalState(mManager, USER_COMFORT_CALLBACKS);
        FCAIUserComfortCallback fcaCallbackMock = mock(FCACallbackMock.class);
        IFCAIUserComfortCallback aidlCallback =
                Whitebox.getInternalState(mManager, USER_COMFORT_CALLBACK_AIDL);

        when(mServiceMock.registerUserComfortCallback(aidlCallback)).thenThrow(
            RemoteException.class);
        try {
            mManager.registerUserComfortCallback(fcaCallbackMock);
            fail("registerUserComfortCallback should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }

        // but aidl method should be invoked, because callback that has been passed is valid
        verify(mServiceMock, times(1)).registerUserComfortCallback(aidlCallback);

        assertEquals("When RemoteException is thrown, fca callback should not be registered",
                0, fcaCallbackList.size());
    }

    @Test
    public void REF_19459_UT_024_registerUserComfortCallbackFailAidlCallbackRegistration()
            throws Exception {
        Set<FCAIUserComfortCallback> fcaCallbackList =
                Whitebox.getInternalState(mManager, USER_COMFORT_CALLBACKS);
        FCAIUserComfortCallback fcaCallbackMock = mock(FCACallbackMock.class);
        IFCAIUserComfortCallback aidlCallback =
                Whitebox.getInternalState(mManager, USER_COMFORT_CALLBACK_AIDL);

        when(mServiceMock.registerUserComfortCallback(aidlCallback)).thenReturn(false);
        try {
            mManager.registerUserComfortCallback(fcaCallbackMock);
            fail("registerUserComfortCallback should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }
        // but aidl method should be invoked, because callback that has been passed is valid
        verify(mServiceMock, times(1)).registerUserComfortCallback(aidlCallback);

        assertEquals("When registration of aidl callback fails, fca callback should " +
                "not be registered", 0, fcaCallbackList.size());
    }

    @Test
    public void REF_19459_UT_025_registerUserComfortCallbackSuccessfullyRegisterAidlCallback()
            throws Exception {
        Set<FCAIUserComfortCallback> fcaCallbackList =
                Whitebox.getInternalState(mManager, USER_COMFORT_CALLBACKS);
        FCAIUserComfortCallback fcaCallbackMock = mock(FCACallbackMock.class);
        IFCAIUserComfortCallback aidlCallback =
                Whitebox.getInternalState(mManager, USER_COMFORT_CALLBACK_AIDL);

        when(mServiceMock.registerUserComfortCallback(aidlCallback)).thenReturn(true);
        try {
            mManager.registerUserComfortCallback(fcaCallbackMock);
            fail("registerUserComfortCallback should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }

        verify(mServiceMock, times(1)).registerUserComfortCallback(aidlCallback);

        assertEquals("When registration of aidl callback is successfull, fca callback should " +
                "be registered as well", 1, fcaCallbackList.size());
    }

    @Test
    public void REF_19459_UT_026_unregisterUserComfortCallbackPassNull() throws Exception {
        reset(mServiceMock);

        assertFalse("Whenn null is passed, operation should be cancelled and false returned",
                mManager.unregisterUserComfortCallback(null));
        verifyZeroInteractions(mServiceMock);
    }

    @Test
    public void REF_19459_UT_027_unregisterUserComfortCallbackAttemptToRemoveTheSameCallbackMultipleTimes() throws Exception {
        Set<FCAIUserComfortCallback> fcaCallbackList =
                Whitebox.getInternalState(mManager, USER_COMFORT_CALLBACKS);
        FCAIUserComfortCallback fcaCallbackMock = mock(FCACallbackMock.class);
        IFCAIUserComfortCallback aidlCallback =
                Whitebox.getInternalState(mManager, USER_COMFORT_CALLBACK_AIDL);

        when(mServiceMock.registerUserComfortCallback(aidlCallback)).thenReturn(true);
        try {
            mManager.registerUserComfortCallback(fcaCallbackMock);
            fail("registerUserComfortCallback should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }

        reset(mServiceMock);
        when(mServiceMock.unregisterUserComfortCallback(aidlCallback)).thenReturn(true);
        boolean status = mManager.unregisterUserComfortCallback(fcaCallbackMock);

        assertTrue("Unregistration of the previously added fca callback should be successfull",
                status);

        // aidl method should be invoked for the first time if removal is successfull
        verify(mServiceMock, times(1)).unregisterUserComfortCallback(aidlCallback);

        reset(mServiceMock);
        when(mServiceMock.unregisterUserComfortCallback(aidlCallback)).thenReturn(true);

        boolean status2 = mManager.unregisterUserComfortCallback(fcaCallbackMock);
        status2 |= mManager.unregisterUserComfortCallback(fcaCallbackMock);

        // aidl method should not be invoked for the next times when the previously removed
        // callback is attempted to be removed again
        verifyZeroInteractions(mServiceMock);

        assertEquals("The registered callback has been unregistered, so any fca callbacks should "
                + "not be registered anymore", 0, fcaCallbackList.size());
        assertFalse("Attempts of removing the previously removed fca callback should fail",
                status2);
    }

    @Test
    public void REF_19459_UT_028_unregisterUserComfortCallbackAttemptToRemoveTheSameCallbackMultipleTimesHavingRegisteredAdditionalOne() throws Exception {
        Set<FCAIUserComfortCallback> fcaCallbackList =
                Whitebox.getInternalState(mManager, USER_COMFORT_CALLBACKS);
        FCAIUserComfortCallback fcaCallbackMock = mock(FCACallbackMock.class);
        FCAIUserComfortCallback fcaCallbackMock2 = mock(FCACallbackMock.class);
        IFCAIUserComfortCallback aidlCallback =
                Whitebox.getInternalState(mManager, USER_COMFORT_CALLBACK_AIDL);

        when(mServiceMock.registerUserComfortCallback(aidlCallback)).thenReturn(true);

        try {
            mManager.registerUserComfortCallback(fcaCallbackMock);
            fail("registerUserComfortCallback should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }

        try {
            mManager.registerUserComfortCallback(fcaCallbackMock2);
            fail("registerUserComfortCallback should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }


        reset(mServiceMock);
        when(mServiceMock.unregisterUserComfortCallback(aidlCallback)).thenReturn(true);
        boolean status = mManager.unregisterUserComfortCallback(fcaCallbackMock);

        assertTrue("Unregistration of the previously added fca callback should be successfull",
                status);

        // aidl method should not be invoked, because one more fca callback left
        verifyZeroInteractions(mServiceMock);

        reset(mServiceMock);
        when(mServiceMock.unregisterUserComfortCallback(aidlCallback)).thenReturn(true);

        boolean status2 = mManager.unregisterUserComfortCallback(fcaCallbackMock);
        status2 |= mManager.unregisterUserComfortCallback(fcaCallbackMock);

        // aidl method should not be invoked for the next times when the previously removed
        // callback is attempted to be removed again
        verifyZeroInteractions(mServiceMock);

        assertEquals("The registered callback has been unregistered, so only one additional" +
                " callback should be registered", 1, fcaCallbackList.size());
        assertFalse("Attempts of removing the previously removed fca callback should fail",
                status2);
    }

    @Test
    public void REF_19459_UT_029_unregisterUserComfortCallbackCauseRemoteException()
            throws Exception {
        Set<FCAIUserComfortCallback> fcaCallbackList =
                Whitebox.getInternalState(mManager, USER_COMFORT_CALLBACKS);
        FCAIUserComfortCallback fcaCallbackMock = mock(FCACallbackMock.class);
        FCAIUserComfortCallback fcaCallbackMock2 = mock(FCACallbackMock.class);
        IFCAIUserComfortCallback aidlCallback =
                Whitebox.getInternalState(mManager, USER_COMFORT_CALLBACK_AIDL);

        when(mServiceMock.registerUserComfortCallback(aidlCallback)).thenReturn(true);

        try {
            mManager.registerUserComfortCallback(fcaCallbackMock);
            fail("registerUserComfortCallback should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }

        try {
            mManager.registerUserComfortCallback(fcaCallbackMock2);
            fail("registerUserComfortCallback should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }

        reset(mServiceMock);
        when(mServiceMock.unregisterUserComfortCallback(aidlCallback)).thenReturn(true);
        boolean status = mManager.unregisterUserComfortCallback(fcaCallbackMock);

        assertTrue("Unregistration of the previously added fca callback should be successfull",
                status);

        // aidl method should not be invoked, because one more fca callback left
        verifyZeroInteractions(mServiceMock);

        reset(mServiceMock);
        when(mServiceMock.unregisterUserComfortCallback(aidlCallback)).thenThrow(
                RemoteException.class);

        boolean status2 = mManager.unregisterUserComfortCallback(fcaCallbackMock2);

        // aidl method should not be invoked, because an attempt to remove the last
        // fca callback has been taken
        verify(mServiceMock, times(1)).unregisterUserComfortCallback(aidlCallback);

        assertEquals("The RemoteException has been thrown during unregistering of the last" +
                " fca callback, so this callback should be still registered",
                1, fcaCallbackList.size());
        assertFalse("Unregistration of the last fca callback failed due to RemoteException, " +
                "so operation should be cancelled and false returned", status2);
    }
}
