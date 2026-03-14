/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcarseservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;

import com.mitsubishielectric.ahu.appservice.fcarseservice.FcaRseServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcarseserviceinterface.IFcaRseService;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class, Binder.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class FcaRseServiceTest {

    @Mock private Intent mIntentMock;

    private FcaRseService mFcaRseService;

    @Before
    public void setup() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        mockStatic(MLog.class);

        mFcaRseService = new FcaRseService();
    }

    @Test
    public void REF_13996_UT_001_onBind() {
        assertNotNull(mFcaRseService.onBind(mIntentMock));

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_ON_BIND);
    }

    @Test
    public void REF_13996_UT_002_onStartCommand() {
        assertEquals(mFcaRseService.
                onStartCommand(mIntentMock, Service.START_FLAG_RETRY, 0), Service.START_STICKY);

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_ON_START_COMMAND, Service.START_FLAG_RETRY);
    }

    @Test
    public void REF_13996_UT_003_onCreate() {
        mFcaRseService.onCreate();

        verifyStatic(MLog.class);
        MLog.initialize(FcaRseServiceLog.FUNC_ID, FcaRseServiceLog.logMessageFormats);
    }

    @Test
    public void REF_13996_UT_004_onDestroy() {
        mFcaRseService.onDestroy();

        verifyStatic(MLog.class);
        MLog.terminate(FcaRseServiceLog.FUNC_ID);
    }

    @Test
    public void REF_13996_UT_005_activateListenIn() throws Exception {
        IFcaRseService.Stub binder = (IFcaRseService.Stub)mFcaRseService.onBind(mIntentMock);

        assertFalse(binder.activateListenIn(0));

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_API_CALLED, "activateListenIn");
    }

    @Test
    public void REF_13996_UT_006_activateFPDMListenIn() throws Exception {
        IFcaRseService.Stub binder = (IFcaRseService.Stub)mFcaRseService.onBind(mIntentMock);

        assertFalse(binder.activateFPDMListenIn(0));

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_API_CALLED, "activateFPDMListenIn");
    }

    @Test
    public void REF_13996_UT_007_deactivateListenIn() throws Exception {
        IFcaRseService.Stub binder = (IFcaRseService.Stub)mFcaRseService.onBind(mIntentMock);

        assertFalse(binder.deactivateListenIn());

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_API_CALLED, "deactivateListenIn");
    }

    @Test
    public void REF_13996_UT_008_deactivateFPDMListenIn() throws Exception {
        IFcaRseService.Stub binder = (IFcaRseService.Stub)mFcaRseService.onBind(mIntentMock);

        assertFalse(binder.deactivateFPDMListenIn());

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_API_CALLED, "deactivateFPDMListenIn");
    }

    @Test
    public void REF_13996_UT_009_getCabinAudioStatus() throws Exception {
        IFcaRseService.Stub binder = (IFcaRseService.Stub)mFcaRseService.onBind(mIntentMock);

        assertEquals(binder.getCabinAudioStatus(), 0);

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_API_CALLED, "getCabinAudioStatus");
    }

    @Test
    public void REF_13996_UT_010_getFPDMAudioStatus() throws Exception {
        IFcaRseService.Stub binder = (IFcaRseService.Stub)mFcaRseService.onBind(mIntentMock);

        assertEquals(binder.getFPDMAudioStatus(), 0);

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_API_CALLED, "getFPDMAudioStatus");
    }

    @Test
    public void REF_13996_UT_011_getVideoReadbackButtonStatus() throws Exception {
        IFcaRseService.Stub binder = (IFcaRseService.Stub)mFcaRseService.onBind(mIntentMock);

        assertFalse(binder.getVideoReadbackButtonStatus());

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_API_CALLED, "getVideoReadbackButtonStatus");
    }

    @Test
    public void REF_13996_UT_012_getRearSeatNavigation() throws Exception {
        IFcaRseService.Stub binder = (IFcaRseService.Stub)mFcaRseService.onBind(mIntentMock);

        assertFalse(binder.getRearSeatNavigation());

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_API_CALLED, "getRearSeatNavigation");
    }

    @Test
    public void REF_13996_UT_013_getRearSeatNavigationStatus() throws Exception {
        IFcaRseService.Stub binder = (IFcaRseService.Stub)mFcaRseService.onBind(mIntentMock);

        assertEquals(binder.getRearSeatNavigationStatus(0), 0);

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_API_CALLED, "getRearSeatNavigationStatus");
    }

    @Test
    public void REF_13996_UT_014_getPassengerScreenUconnectTheater() throws Exception {
        IFcaRseService.Stub binder = (IFcaRseService.Stub)mFcaRseService.onBind(mIntentMock);

        assertFalse(binder.getPassengerScreenUconnectTheater());

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_API_CALLED, "getPassengerScreenUconnectTheater");
    }

    @Test
    public void REF_13996_UT_015_getFPDListenInStatus() throws Exception {
        IFcaRseService.Stub binder = (IFcaRseService.Stub)mFcaRseService.onBind(mIntentMock);

        assertFalse(binder.getFPDListenInStatus());

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_API_CALLED, "getFPDListenInStatus");
    }

    @Test
    public void REF_13996_UT_016_startRearSeatNavigation() throws Exception {
        IFcaRseService.Stub binder = (IFcaRseService.Stub)mFcaRseService.onBind(mIntentMock);

        binder.startRearSeatNavigation(0);

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_API_CALLED, "startRearSeatNavigation");
    }

    @Test
    public void REF_13996_UT_017_pauseRearSeatNavigation() throws Exception {
        IFcaRseService.Stub binder = (IFcaRseService.Stub)mFcaRseService.onBind(mIntentMock);

        binder.pauseRearSeatNavigation(0);

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_API_CALLED, "pauseRearSeatNavigation");
    }

    @Test
    public void REF_13996_UT_018_stopRearSeatNavigation() throws Exception {
        IFcaRseService.Stub binder = (IFcaRseService.Stub)mFcaRseService.onBind(mIntentMock);

        binder.stopRearSeatNavigation(0);

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_API_CALLED, "stopRearSeatNavigation");
    }

    @Test
    public void REF_13996_UT_019_playReadbackText() throws Exception {
        IFcaRseService.Stub binder = (IFcaRseService.Stub)mFcaRseService.onBind(mIntentMock);

        assertEquals(binder.playReadbackText(null), 0);

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_API_CALLED, "playReadbackText");
    }

    @Test
    public void REF_13996_UT_020_processRearSeatNavigationTouchEvents() throws Exception {
        IFcaRseService.Stub binder = (IFcaRseService.Stub)mFcaRseService.onBind(mIntentMock);

        binder.processRearSeatNavigationTouchEvents(null, 0);

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_API_CALLED, "processRearSeatNavigationTouchEvents");
    }

    @Test
    public void REF_13996_UT_021_registerCabinAudioStatusChange() throws Exception {
        IFcaRseService.Stub binder = (IFcaRseService.Stub)mFcaRseService.onBind(mIntentMock);

        assertFalse(binder.registerCabinAudioStatusChange(null));

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_API_CALLED, "registerCabinAudioStatusChange");
    }

    @Test
    public void REF_13996_UT_022_unregisterCabinAudioStatusChange() throws Exception {
        IFcaRseService.Stub binder = (IFcaRseService.Stub)mFcaRseService.onBind(mIntentMock);

        assertFalse(binder.unregisterCabinAudioStatusChange(null));

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_API_CALLED, "unregisterCabinAudioStatusChange");
    }

    @Test
    public void REF_13996_UT_023_registerFPDMAudioStatusChange() throws Exception {
        IFcaRseService.Stub binder = (IFcaRseService.Stub)mFcaRseService.onBind(mIntentMock);

        assertFalse(binder.registerFPDMAudioStatusChange(null));

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_API_CALLED, "registerFPDMAudioStatusChange");
    }

    @Test
    public void REF_13996_UT_024_unregisterFPDMAudioStatusChange() throws Exception {
        IFcaRseService.Stub binder = (IFcaRseService.Stub)mFcaRseService.onBind(mIntentMock);

        assertFalse(binder.unregisterFPDMAudioStatusChange(null));

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_API_CALLED, "unregisterFPDMAudioStatusChange");
    }

    @Test
    public void REF_13996_UT_025_registerRSESettingsChange() throws Exception {
        IFcaRseService.Stub binder = (IFcaRseService.Stub)mFcaRseService.onBind(mIntentMock);

        assertFalse(binder.registerRSESettingsChange(null));

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_API_CALLED, "registerRSESettingsChange");
    }

    @Test
    public void REF_13996_UT_026_unregisterRSESettingsChange() throws Exception {
        IFcaRseService.Stub binder = (IFcaRseService.Stub)mFcaRseService.onBind(mIntentMock);

        assertFalse(binder.unregisterRSESettingsChange(null));

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_API_CALLED, "unregisterRSESettingsChange");
    }

    @Test
    public void REF_13996_UT_027_registerFPDListenInChange() throws Exception {
        IFcaRseService.Stub binder = (IFcaRseService.Stub)mFcaRseService.onBind(mIntentMock);

        assertFalse(binder.registerFPDListenInChange(null));

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_API_CALLED, "registerFPDListenInChange");
    }

    @Test
    public void REF_13996_UT_028_unregisterFPDListenInChange() throws Exception {
        IFcaRseService.Stub binder = (IFcaRseService.Stub)mFcaRseService.onBind(mIntentMock);

        assertFalse(binder.unregisterFPDListenInChange(null));

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_API_CALLED, "unregisterFPDListenInChange");
    }

    @Test
    public void REF_13996_UT_029_registerRearSeatNavigationStatusChange() throws Exception {
        IFcaRseService.Stub binder = (IFcaRseService.Stub)mFcaRseService.onBind(mIntentMock);

        assertFalse(binder.registerRearSeatNavigationStatusChange(null, 0));

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_API_CALLED, "registerRearSeatNavigationStatusChange");
    }

    @Test
    public void REF_13996_UT_030_unregisterRearSeatNavigationStatusChange() throws Exception {
        IFcaRseService.Stub binder = (IFcaRseService.Stub)mFcaRseService.onBind(mIntentMock);

        assertFalse(binder.unregisterRearSeatNavigationStatusChange(null, 0));

        verifyStatic(MLog.class);
        MLog.i(FcaRseServiceLog.FUNC_ID,
                FcaRseServiceLog.LOG_ID_API_CALLED, "unregisterRearSeatNavigationStatusChange");
    }
}
