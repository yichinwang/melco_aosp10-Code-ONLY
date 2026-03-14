/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.applicationmanager;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

import com.fca.uconnectservice.AppManagerConstants;
import com.fca.uconnectservice.installconditions.InstallConditions;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;
import java.util.Map;

@PrepareForTest(InstallConditions.class)
@RunWith(PowerMockRunner.class)
public class ApplicationTest {

    private static class WhoIsApp {

        public final boolean isECaller;

        public final boolean isErorrCaller;

        public WhoIsApp(boolean isECaller, boolean isErorrCaller) {
            this.isECaller = isECaller;
            this.isErorrCaller = isErorrCaller;
        }

    }

    private static final int DEF_INT_VALUE = 0;

    private static final String PACKAGE_NAME = "package.name";

    private static final WhoIsApp APP_IS_ECALLER = new WhoIsApp(true, false);

    private static final WhoIsApp APP_IS_ERROR_CALLER = new WhoIsApp(false, true);

    private static final WhoIsApp APP_IS_REGULAR = new WhoIsApp(false, false);

    private static final Map<String, WhoIsApp> TEST_DATA = new HashMap<String, WhoIsApp>() {{
        put("com.fca.uconnect.aota", APP_IS_REGULAR);
        put("com.fca.uconnect.aotaupdater", APP_IS_REGULAR);
        put("com.fca.uconnect.assist", APP_IS_ECALLER);
        put("com.fca.uconnect.batteryvehicle", APP_IS_REGULAR);
        put("com.fca.uconnect.connectedprofile", APP_IS_REGULAR);
        put("com.fca.uconnect.ecocoaching", APP_IS_REGULAR);
        put("com.fca.uconnect.iva", APP_IS_REGULAR);
        put("com.fca.uconnect.ivm", APP_IS_REGULAR);
        put("com.fca.uconnect.sos", APP_IS_ERROR_CALLER);
        put("com.fca.uconnect.tc", APP_IS_REGULAR);
        put("com.fca.uconnect.tutorials", APP_IS_REGULAR);
        put("com.fca.uconnect.wifihotspot", APP_IS_REGULAR);
        put("com.fca.ada", APP_IS_REGULAR);
        put("com.fca.uconnect.AlexaInVehicleVoiceAssistantLow", APP_IS_REGULAR);
        put("", APP_IS_REGULAR);
        put("some.package.name", APP_IS_REGULAR);
    }};

    @Before
    public void before() {
        PowerMockito.mockStatic(InstallConditions.class);
    }

    @Test
    public void REF_30256_UT_001_getTbmPresent_false() {
        when(InstallConditions.isTbmPresenceRequired(PACKAGE_NAME)).thenReturn(false);

        assertFalse(new Application(PACKAGE_NAME).getmTbmPresent());
    }

    @Test
    public void REF_30256_UT_002_getTbmPresent_true() {
        when(InstallConditions.isTbmPresenceRequired(PACKAGE_NAME)).thenReturn(true);

        assertTrue(new Application(PACKAGE_NAME).getmTbmPresent());
    }

    @Test
    public void REF_30256_UT_003_getErrorStatus_default() {
        assertEquals(DEF_INT_VALUE, new Application(PACKAGE_NAME).getmErrorStatus());
    }

    @Test
    public void REF_30256_UT_004_getSet_errorStatus() {
        final int[] testData = {-2, 42, 0, Integer.MIN_VALUE, Integer.MAX_VALUE};
        Application app = new Application(PACKAGE_NAME);

        for (int testVal : testData) {
            app.setmErrorStatus(testVal);

            assertEquals(testVal, app.getmErrorStatus());
        }
    }

    @Test
    public void REF_30256_UT_005_who_is_app() {
        for (Map.Entry<String, WhoIsApp> testEntry : TEST_DATA.entrySet()) {
            Application app = new Application(testEntry.getKey());

            assertEquals(testEntry.getValue().isECaller, app.getmECaller());
            assertEquals(testEntry.getValue().isErorrCaller, app.getmErrorCaller());
        }
    }

}
