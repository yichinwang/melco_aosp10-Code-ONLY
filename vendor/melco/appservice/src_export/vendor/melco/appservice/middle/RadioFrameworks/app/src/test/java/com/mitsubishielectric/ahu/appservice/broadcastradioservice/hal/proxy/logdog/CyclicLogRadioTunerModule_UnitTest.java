/**
 * COPYRIGHT (C) 2018-2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog;

import android.annotation.NonNull;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;

import android.hardware.broadcastradio.melco.V1_0.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.ITunerCallbackStub;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.ITunerDiagCallbackStub;
import com.test.TestUtils;

import org.junit.Ignore;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class CyclicLogRadioTunerModule_UnitTest {

    /**
     * UnitTest_CyclicLogRadioTunerModule_1
     */
    @Test
    public void UnitTest_CyclicLogRadioTunerModule_1() throws Exception {

        Class<?> asClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog.CyclicLogRadioTunerModule");
        Constructor<?> constructor = asClass.getDeclaredConstructor();
        constructor.setAccessible(true);
        Object object = constructor.newInstance();
        CyclicLogRadioTunerModule log = (CyclicLogRadioTunerModule)object;

        assertEquals(true, log instanceof CyclicLogRadioTunerModule);
    }

    /**
     * UnitTest_tryLoadingRadioTunerModule_1
     */
    @Test
    public void UnitTest_tryLoadingRadioTunerModule_1() {
        RadioManager.ModuleProperties prop = TestUtils.getSampleModuleProperties();

        try {
            CyclicLogRadioTunerModule.tryLoadingRadioTunerModule(prop);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_openSession_1
     */
    @Test
    @Ignore("UnsatisfiedLinkError")
    public void UnitTest_openSession_1() {
        ITunerCallback cb = new ITunerCallbackStub();

        try {
            CyclicLogRadioTunerModule.openSession(cb);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_openDiagSession_1
     */
    @Test
    @Ignore("UnsatisfiedLinkError")
    public void UnitTest_openDiagSession_1() {
        ITunerDiagCallback cb = new ITunerDiagCallbackStub();

        try {
            CyclicLogRadioTunerModule.openDiagSession(cb);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_factoryReset_1
     */
    @Test
    public void UnitTest_factoryReset_1() {
        byte hwResetType = 0;

        try {
            CyclicLogRadioTunerModule.factoryReset(hwResetType);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_registerAnnouncementListener_1
     */
    @Test
    @Ignore("UnsatisfiedLinkError")
    public void UnitTest_registerAnnouncementListener_1() {
        ArrayList<Byte> hwEnabledTypes = new ArrayList<>();
        IMelcoAnnouncementListener hwListener = new IMelcoAnnouncementListener.Stub() {
            public void onListUpdated(ArrayList<t_MeAnnouncement> hwAnnouncements) {

            }
        };

        try {
            CyclicLogRadioTunerModule.registerAnnouncementListener(hwEnabledTypes, hwListener);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_onListUpdated_1
     */
    @Test
    public void UnitTest_onListUpdated_1() {
        ArrayList<t_MeAnnouncement> hwAnnouncements = new ArrayList<>();

        try {
            CyclicLogRadioTunerModule.onListUpdated(hwAnnouncements);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_close_1
     */
    @Test
    public void UnitTest_close_1() {

        try {
            CyclicLogRadioTunerModule.close();
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getAnnouncementType_1
     */
    @Test
    public void UnitTest_getAnnouncementType_1() {
        try {
            CyclicLogRadioTunerModule.getAnnouncementType();
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getAnnouncementTypeForResult_1
     */
    @Test
    public void UnitTest_getAnnouncementTypeForResult_1() {
        int[] fwEnabled = new int[1];
        fwEnabled[0] = 0;

        try {
            CyclicLogRadioTunerModule.getAnnouncementTypeForResult(fwEnabled);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_setBroadcastProperties_1
     */
    @Test
    public void UnitTest_setBroadcastProperties_1() {
        ArrayList<Integer> bands = new ArrayList<>();
        bands.add(0);

        try {
            CyclicLogRadioTunerModule.setBroadcastProperties(bands);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_setTunerProperties
     */
    @Test
    public void UnitTest_setTunerProperties() {
        ArrayList<t_MeTunerProperties> tunerProperties = new ArrayList<>();

        try {
            CyclicLogRadioTunerModule.setTunerProperties(tunerProperties);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getImage_1
     */
    @Test
    public void UnitTest_getImage_1() {
        int id = 0;

        try {
            CyclicLogRadioTunerModule.getImage(id);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_getImageForResult_1
     */
    @Test
    public void UnitTest_getImageForResult_1() {
        ArrayList<Byte> hwImage = new ArrayList<>();
        for(int i = 0; i < 64; i++) {
            hwImage.add((byte)10);
        }

        try {
            CyclicLogRadioTunerModule.getImageForResult(hwImage);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }
}
