/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheft.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ATSERV_CANNOT_START_SERV;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ATSERV_SERV_STARTED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ATSERV_SERV_START_FAILED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({AntitheftService.class, MLog.class, ComponentName.class})
public class AntitheftServiceTest {
    private static final String PACKAGE = "com.mitsubishielectric.ahu.app.antitheft";
    private static final String CLASS = PACKAGE + ".AntiTheftService";
    private AntitheftService mAntitheftService;

    @Mock private Context mContextMock;

    @Mock private ComponentName mComponentNameMock;

    @Mock private Intent mIntentMock;

    @Before
    public void seUp() throws Exception {
        PowerMockito.mockStatic(MLog.class);
        whenNew(ComponentName.class).withArguments(PACKAGE, CLASS).thenReturn(mComponentNameMock);
        whenNew(Intent.class).withNoArguments().thenReturn(mIntentMock);
        when(mContextMock.startService(mIntentMock)).thenReturn(mComponentNameMock);
        mAntitheftService = new AntitheftService(mContextMock);
    }

    @Test(expected = NullPointerException.class)
    public void instantiate_NullContext() {
        new AntitheftService(null);
    }

    @Test
    public void showAntitheftHMI() {
        mAntitheftService.showAntitheftHMI();

        verify(mIntentMock).setComponent(mComponentNameMock);
        verify(mContextMock).startService(mIntentMock);

        PowerMockito.verifyStatic(MLog.class);
        MLog.i(ISM_FUNCTION_ID, ATSERV_SERV_STARTED);
    }

    @Test
    public void showAntitheftHMI_ServiceNotStarted() {
        when(mContextMock.startService(mIntentMock)).thenReturn(null);

        mAntitheftService.showAntitheftHMI();

        PowerMockito.verifyStatic(MLog.class);
        MLog.w(ISM_FUNCTION_ID, ATSERV_CANNOT_START_SERV);
    }

    @Test
    public void showAntitheftHMI_StartServiceException() {
        given(mContextMock.startService(mIntentMock))
                .willAnswer(
                        invocation -> {
                            throw new Exception();
                        });

        mAntitheftService.showAntitheftHMI();

        PowerMockito.verifyStatic(MLog.class);
        MLog.w(ISM_FUNCTION_ID, ATSERV_SERV_START_FAILED, Exception.class.getCanonicalName());
    }
}
