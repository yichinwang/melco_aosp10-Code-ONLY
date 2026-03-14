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
import com.test.TestUtils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class CyclicLogRadioAnnouncementTransporter_UnitTest {

    /**
     * UnitTest_CyclicLogRadioAnnouncementTransporter_1
     */
    @Test
    public void UnitTest_CyclicLogRadioAnnouncementTransporter_1() throws Exception {

        Class<?> asClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog.CyclicLogRadioAnnouncementTransporter");
        Constructor<?> constructor = asClass.getDeclaredConstructor();
        constructor.setAccessible(true);
        Object object = constructor.newInstance();
        CyclicLogRadioAnnouncementTransporter log = (CyclicLogRadioAnnouncementTransporter)object;

        assertEquals(true, log instanceof CyclicLogRadioAnnouncementTransporter);
    }

    /**
     * UnitTest_onAnnouncementUpdated_1
     */
    @Test
    public void UnitTest_onAnnouncementUpdated_1() {
        try {
            CyclicLogRadioAnnouncementTransporter.onAnnouncementUpdated();
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_watchRadioTunerModule_1
     */
    @Test
    public void UnitTest_watchRadioTunerModule_1() {
        RadioManager.ModuleProperties properties = TestUtils.getSampleModuleProperties();
        int[] enabledTypes = new int[1];
        enabledTypes[0] = 1;

        try {
            CyclicLogRadioAnnouncementTransporter.watchRadioTunerModule(properties, enabledTypes);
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
            CyclicLogRadioAnnouncementTransporter.close();
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_binderDied_1
     */
    @Test
    public void UnitTest_binderDied_1() {
        try {
            CyclicLogRadioAnnouncementTransporter.binderDied();
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_onAnnouncementUpdatedForWatcher_1
     */
    @Test
    public void UnitTest_onAnnouncementUpdatedForWatcher_1() {
        ArrayList<RadioAnnouncement> actives = new ArrayList<>();

        try {
            CyclicLogRadioAnnouncementTransporter.onAnnouncementUpdatedForWatcher(actives);
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_setCloseHandleForWatcher_1
     */
    @Test
    public void UnitTest_setCloseHandleForWatcher_1() {
        try {
            CyclicLogRadioAnnouncementTransporter.setCloseHandleForWatcher();
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    /**
     * UnitTest_closeForWatcher_1
     */
    @Test
    public void UnitTest_closeForWatcher_1() {
        try {
            CyclicLogRadioAnnouncementTransporter.closeForWatcher();
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }
}
