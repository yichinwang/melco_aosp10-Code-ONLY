/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.location.Criteria;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Binder;
import android.os.Bundle;
import android.os.HandlerThread;

import com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioServiceLog;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.AospAdapter;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.Before;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.reflect.Whitebox;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.InterruptedException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import java.util.TimeZone;

@RunWith(PowerMockRunner.class)
@PrepareForTest({AospAdapter.class, MLog.class, Bundle.class, Binder.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class AospAdapterTest {

    private final String LOCATION_MANAGER_FIELD = "mLocationManager";
    private final String LOCATION_REQUEST_LOCK_FIELD = "mLocationRequestLock";
    private final String LAST_REQUESTED_LOCATION_FIELD = "mLastRequestedLocation";
    private final String LOCATION_REQUEST_COMPLETED_FIELD = "mLocationRequestCompleted";
    private final String HANDLER_THREAD_FIELD = "mHandlerThread";
    private final String LOCATION_LISTENER_FIELD = "mLocationListener";
    private final String SOME_STRING = "string";

    private final int SOME_INT = 10;
    private final long LOCATION_REQUEST_MAX_WAITING_TIME_MS = 2000;  // 2 seconds
    private final long NOT_ALLOWED_LOCATION_AGE_MS = 1200000;  // 20 minutes

    @Mock LocationManager mLocationManagerMock;
    @Mock Location mLocationMock;
    @Mock Criteria mCriteriaMock;
    @Mock HandlerThread mHandlerThreadMock;
    @Mock ReentrantLock mReentrantLockMock;
    @Mock Condition mConditionMock;
    @Mock Bundle mBundleMock;

    private AospAdapter mAospAdapter;

    @Before
    public void setup() {
        mockStatic(Binder.class);
        mockStatic(MLog.class);

        mAospAdapter = AospAdapter.getInstance();
    }

    private void setupGetCurrentLocation() {
        Whitebox.setInternalState(mAospAdapter, LOCATION_MANAGER_FIELD, mLocationManagerMock);
        Whitebox.setInternalState(mAospAdapter, LOCATION_REQUEST_LOCK_FIELD, mReentrantLockMock);
        Whitebox.setInternalState(mAospAdapter, LOCATION_REQUEST_COMPLETED_FIELD, mConditionMock);
        Whitebox.setInternalState(mAospAdapter, LAST_REQUESTED_LOCATION_FIELD, mLocationMock);
    }

    @Test
    public void REF_13983_UT_001_AospAdapter_getInstance() {
        assertNotNull(AospAdapter.getInstance());
    }

    @Test
    public void REF_13983_UT_002_AospAdapter_initializeConnectionAdapterNotInit() throws Exception {
        Whitebox.setInternalState(mAospAdapter, LOCATION_MANAGER_FIELD, (LocationManager)null);
        whenNew(Criteria.class).withNoArguments().thenReturn(mCriteriaMock);
        whenNew(HandlerThread.class).withAnyArguments().thenReturn(mHandlerThreadMock);

        assertTrue(mAospAdapter.initializeConnection(mLocationManagerMock));
        verify(mHandlerThreadMock, never()).quit();
    }

    @Test
    public void REF_13983_UT_003_AospAdapter_initializeConnectionAdapterAlreadyInit()
            throws Exception {
        Whitebox.setInternalState(mAospAdapter, LOCATION_MANAGER_FIELD, mLocationManagerMock);
        Whitebox.setInternalState(mAospAdapter, HANDLER_THREAD_FIELD, mHandlerThreadMock);

        whenNew(Criteria.class).withNoArguments().thenReturn(mCriteriaMock);
        whenNew(HandlerThread.class).withAnyArguments().thenReturn(mHandlerThreadMock);

        assertTrue(mAospAdapter.initializeConnection(mLocationManagerMock));
        verify(mHandlerThreadMock).quit();
    }

    @Test
    public void REF_13983_UT_004_AospAdapter_terminateConnectionAdapterNotInit() throws Exception {
        Whitebox.setInternalState(mAospAdapter, LOCATION_MANAGER_FIELD, (LocationManager)null);

        assertTrue(mAospAdapter.terminateConnection());
        verify(mHandlerThreadMock, never()).quit();
    }

    @Test
    public void REF_13983_UT_005_AospAdapter_getCurrentUnixTime() {
        assertNotEquals(mAospAdapter.getCurrentUnixTime(), 0);
    }

    @Test
    public void REF_13983_UT_006_AospAdapter_getCurrentTimezone() {
        assertFalse(mAospAdapter.getCurrentTimezone().isEmpty());
    }

    @Test
    public void REF_13983_UT_007_AospAdapter_getCurrentLocation() throws Exception {
        setupGetCurrentLocation();

        when(mLocationManagerMock.isLocationEnabled()).thenReturn(true);
        when(mLocationManagerMock.getBestProvider(any(), eq(true))).thenReturn(SOME_STRING);
        when(mLocationManagerMock.getLastKnownLocation(SOME_STRING)).thenReturn(mLocationMock);
        when(mReentrantLockMock.hasWaiters(any())).thenReturn(false);
        when(mLocationMock.getTime()).thenReturn((long)SOME_INT);
        when(mConditionMock.await(LOCATION_REQUEST_MAX_WAITING_TIME_MS,
                TimeUnit.MILLISECONDS)).thenReturn(true);

        assertEquals(mAospAdapter.getCurrentLocation(NOT_ALLOWED_LOCATION_AGE_MS), mLocationMock);
        verifyStatic(MLog.class);
        MLog.d(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_LOCATION_REQUEST_SUBMITTED);
    }

    @Test
    public void REF_13983_UT_008_AospAdapter_getCurrentLocation_fixIsObtainedFromSystemCache()
            throws Exception {
        setupGetCurrentLocation();

        when(mLocationManagerMock.isLocationEnabled()).thenReturn(true);
        when(mLocationManagerMock.getBestProvider(any(), eq(true))).thenReturn(SOME_STRING);
        when(mLocationManagerMock.getLastKnownLocation(SOME_STRING)).thenReturn(mLocationMock);

        assertEquals(mAospAdapter.getCurrentLocation(SOME_INT), mLocationMock);
        verifyStatic(MLog.class);
        MLog.d(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_LOCATION_FIX_IS_OBTAINED_FROM_SYSTEM_CACHE);
    }

    @Test
    public void REF_13983_UT_009_AospAdapter_getCurrentLocation_requestTimeoutElapsed()
            throws Exception {
        setupGetCurrentLocation();

        when(mLocationManagerMock.isLocationEnabled()).thenReturn(true);
        when(mLocationManagerMock.getBestProvider(any(), eq(true))).thenReturn(SOME_STRING);
        when(mLocationManagerMock.getLastKnownLocation(SOME_STRING)).thenReturn(mLocationMock);
        when(mReentrantLockMock.hasWaiters(any())).thenReturn(true);
        when(mLocationMock.getTime()).thenReturn((long)SOME_INT);
        when(mConditionMock.await(LOCATION_REQUEST_MAX_WAITING_TIME_MS,
                TimeUnit.MILLISECONDS)).thenReturn(false);

        assertEquals(mAospAdapter.getCurrentLocation(NOT_ALLOWED_LOCATION_AGE_MS), mLocationMock);
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_LOCATION_REQUEST_TIMEOUT_ELAPSED);
    }

    @Test
    public void REF_13983_UT_010_AospAdapter_getCurrentLocation_requestReturnedNull()
            throws Exception {
        Whitebox.setInternalState(mAospAdapter, LOCATION_MANAGER_FIELD, mLocationManagerMock);
        Whitebox.setInternalState(mAospAdapter, LOCATION_REQUEST_LOCK_FIELD, mReentrantLockMock);
        Whitebox.setInternalState(mAospAdapter, LOCATION_REQUEST_COMPLETED_FIELD, mConditionMock);
        Whitebox.setInternalState(mAospAdapter, LAST_REQUESTED_LOCATION_FIELD, (Location)null);

        when(mLocationManagerMock.isLocationEnabled()).thenReturn(true);
        when(mLocationManagerMock.getBestProvider(any(), eq(true))).thenReturn(SOME_STRING);
        when(mLocationManagerMock.getLastKnownLocation(SOME_STRING)).thenReturn(mLocationMock);
        when(mReentrantLockMock.hasWaiters(any())).thenReturn(true);
        when(mLocationMock.getTime()).thenReturn((long)SOME_INT);
        when(mConditionMock.await(LOCATION_REQUEST_MAX_WAITING_TIME_MS,
                TimeUnit.MILLISECONDS)).thenReturn(true);

        assertEquals(mAospAdapter.getCurrentLocation(NOT_ALLOWED_LOCATION_AGE_MS), mLocationMock);
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_LOCATION_REQUEST_RETURNED_NULL);
    }

    @Test
    public void REF_13983_UT_011_AospAdapter_getCurrentLocation_requestIsInterrupted()
            throws Exception {
        setupGetCurrentLocation();

        when(mLocationManagerMock.isLocationEnabled()).thenReturn(true);
        when(mLocationManagerMock.getBestProvider(any(), eq(true))).thenReturn(SOME_STRING);
        when(mLocationManagerMock.getLastKnownLocation(SOME_STRING)).thenReturn(mLocationMock);
        when(mReentrantLockMock.hasWaiters(any())).thenReturn(true);
        when(mLocationMock.getTime()).thenReturn((long)SOME_INT);
        doThrow(InterruptedException.class).when(mConditionMock).await(
                LOCATION_REQUEST_MAX_WAITING_TIME_MS, TimeUnit.MILLISECONDS);

        assertEquals(mAospAdapter.getCurrentLocation(NOT_ALLOWED_LOCATION_AGE_MS), mLocationMock);
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_LOCATION_REQUEST_IS_INTERRUPTED);
    }

    @Test
    public void REF_13983_UT_012_AospAdapter_getCurrentLocation_adapterNotInit()
            throws Exception {
        Whitebox.setInternalState(mAospAdapter, LOCATION_MANAGER_FIELD, (LocationManager)null);

        assertNull(mAospAdapter.getCurrentLocation(NOT_ALLOWED_LOCATION_AGE_MS));
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_AOSP_ADAPTER_IS_NOT_INITIALIZED);
    }

    @Test
    public void REF_13983_UT_013_AospAdapter_getCurrentLocation_locationDisabled()
            throws Exception {
        setupGetCurrentLocation();

        when(mLocationManagerMock.isLocationEnabled()).thenReturn(false);

        assertNull(mAospAdapter.getCurrentLocation(NOT_ALLOWED_LOCATION_AGE_MS));
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_LOCATION_MANAGER_IS_DISABLED);
    }

    @Test
    public void REF_13983_UT_014_AospAdapter_getCurrentLocation_noActiveLocationProvidersAvailable()
            throws Exception {
        setupGetCurrentLocation();

        when(mLocationManagerMock.isLocationEnabled()).thenReturn(true);
        when(mLocationManagerMock.getBestProvider(any(), eq(true))).thenReturn(null);

        assertNull(mAospAdapter.getCurrentLocation(NOT_ALLOWED_LOCATION_AGE_MS));
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_NO_ACTIVE_LOCATION_PROVIDERS_AVAILABLE);
    }

    @Test
    public void REF_13983_UT_015_AospAdapter_getCurrentLocation_lastKnownLocationIsNull()
            throws Exception {
        setupGetCurrentLocation();

        when(mLocationManagerMock.isLocationEnabled()).thenReturn(true);
        when(mLocationManagerMock.getBestProvider(any(), eq(true))).thenReturn(SOME_STRING);
        when(mLocationManagerMock.getLastKnownLocation(SOME_STRING)).thenReturn(null);
        when(mReentrantLockMock.hasWaiters(any())).thenReturn(true);
        when(mLocationMock.getTime()).thenReturn((long)SOME_INT);
        when(mConditionMock.await(LOCATION_REQUEST_MAX_WAITING_TIME_MS,
                TimeUnit.MILLISECONDS)).thenReturn(false);

        assertNull(mAospAdapter.getCurrentLocation(NOT_ALLOWED_LOCATION_AGE_MS));
        verifyStatic(MLog.class);
        MLog.w(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_LOCATION_REQUEST_TIMEOUT_ELAPSED);
    }

    @Test
    public void REF_13983_UT_016_AospAdapter_onLocationChanged() throws Exception {
        LocationListener listener =
                Whitebox.getInternalState(mAospAdapter, LOCATION_LISTENER_FIELD);

        listener.onLocationChanged(mLocationMock);

        verifyStatic(MLog.class);
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_PROVIDED_LOCATION_FIX);
    }

    @Test
    public void REF_13983_UT_017_AospAdapter_onProviderEnabled() throws Exception {
        LocationListener listener =
                Whitebox.getInternalState(mAospAdapter, LOCATION_LISTENER_FIELD);

        listener.onProviderEnabled(SOME_STRING);
    }

    @Test
    public void REF_13983_UT_018_AospAdapter_onProviderDisabled() throws Exception {
        LocationListener listener =
                Whitebox.getInternalState(mAospAdapter, LOCATION_LISTENER_FIELD);

        listener.onProviderDisabled(SOME_STRING);
    }

    @Test
    public void REF_13983_UT_019_AospAdapter_onStatusChanged() throws Exception {
        LocationListener listener =
                Whitebox.getInternalState(mAospAdapter, LOCATION_LISTENER_FIELD);

        listener.onStatusChanged(SOME_STRING, SOME_INT, mBundleMock);
    }

    @Test
    public void REF_13983_UT_020_AospAdapter_getCurrentLocation_requestIsInterrupted_ilegalStExcep()
            throws Exception {
        setupGetCurrentLocation();

        when(mLocationManagerMock.isLocationEnabled()).thenReturn(true);
        when(mLocationManagerMock.getBestProvider(any(), eq(true))).thenReturn(SOME_STRING);
        when(mLocationManagerMock.getLastKnownLocation(SOME_STRING)).thenReturn(mLocationMock);
        when(mReentrantLockMock.hasWaiters(any())).thenReturn(true);
        when(mLocationMock.getTime()).thenReturn((long)SOME_INT);
        doThrow(InterruptedException.class).when(mConditionMock).await(
                LOCATION_REQUEST_MAX_WAITING_TIME_MS, TimeUnit.MILLISECONDS);

        PowerMockito.doThrow(new IllegalStateException()).when(Binder.class);
        Binder.getCallingUidOrThrow();

        assertEquals(mAospAdapter.getCurrentLocation(NOT_ALLOWED_LOCATION_AGE_MS), mLocationMock);
    }
}
