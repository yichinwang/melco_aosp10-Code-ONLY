/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcasettingsservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;

import com.mitsubishielectric.ahu.appservice.fcasettingsserviceinterface.IFcaSettingsService;
import com.mitsubishielectric.ahu.appservice.fcasettingsservice.FcaSettingsService;
import com.mitsubishielectric.ahu.appservice.fcasettingsservice.FcaSettingsServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.Before;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class, Binder.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class FcaSettingsServiceTest {

    @Mock private Intent mIntentMock;

    private FcaSettingsService mFcaSettingsService;

    @Before
    public void setup() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        mockStatic(MLog.class);

        mFcaSettingsService = new FcaSettingsService();
    }

    @Test
    public void REF_13964_UT_001_onBind() {
        assertNotNull(mFcaSettingsService.onBind(mIntentMock));

        verifyStatic(MLog.class);
        MLog.i(FcaSettingsServiceLog.FUNC_ID,
               FcaSettingsServiceLog.LOG_ID_ON_BIND);
    }

    @Test
    public void REF_13964_UT_002_onStartCommand() {
        assertEquals(mFcaSettingsService.onStartCommand(mIntentMock, Service.START_FLAG_RETRY, 0),
                Service.START_STICKY);

        verifyStatic(MLog.class);
        MLog.i(FcaSettingsServiceLog.FUNC_ID,
               FcaSettingsServiceLog.LOG_ID_ON_START_COMMAND, Service.START_FLAG_RETRY);
    }

    @Test
    public void REF_13964_UT_003_onCreate() {
        mFcaSettingsService.onCreate();

        verifyStatic(MLog.class);
        MLog.i(FcaSettingsServiceLog.FUNC_ID,
               FcaSettingsServiceLog.LOG_ID_ON_CREATE);
    }

    @Test
    public void REF_13964_UT_004_onDestroy() {
        mFcaSettingsService.onDestroy();

        verifyStatic(MLog.class);
        MLog.i(FcaSettingsServiceLog.FUNC_ID,
               FcaSettingsServiceLog.LOG_ID_ON_DESTROY);
    }

    @Test
    public void REF_13964_UT_005_getDriveModeTransitionPopups() throws Exception {
        IFcaSettingsService.Stub binder =
                (IFcaSettingsService.Stub)mFcaSettingsService.onBind(mIntentMock);

        assertFalse(binder.getDriveModeTransitionPopups());

        verifyStatic(MLog.class);
        MLog.i(FcaSettingsServiceLog.FUNC_ID,
                FcaSettingsServiceLog.LOG_ID_GET_DRIVE_MODE);
    }

    @Test
    public void REF_13964_UT_006_registerSettingsManagerCallback() throws Exception {
        IFcaSettingsService.Stub binder =
                (IFcaSettingsService.Stub)mFcaSettingsService.onBind(mIntentMock);

        binder.registerSettingsManagerCallback(null);

        verifyStatic(MLog.class);
        MLog.i(FcaSettingsServiceLog.FUNC_ID,
                FcaSettingsServiceLog.LOG_ID_REG_CALLBACK);
    }

    @Test
    public void REF_13964_UT_007_unregisterSettingsManagerCallback() throws Exception {
        IFcaSettingsService.Stub binder =
                (IFcaSettingsService.Stub)mFcaSettingsService.onBind(mIntentMock);

        binder.unregisterSettingsManagerCallback(null);

        verifyStatic(MLog.class);
        MLog.i(FcaSettingsServiceLog.FUNC_ID,
                FcaSettingsServiceLog.LOG_ID_UNREG_CALLBACK);
    }
}
