/*
 * @file      SatelliteServicesUtilTest.java
 * @brief     SiriusXM testing class file for SatelliteServicesUtil.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;

import static junit.framework.Assert.assertTrue;

import static org.powermock.api.mockito.PowerMockito.mock;

import android.content.Context;


/**
 * @brief SiriusXM testing class file for SatelliteServicesUtil.
 */
public class SatelliteServicesUtilTest {

    /**
     * @brief Method to test startSxeDl.
     */
    @Test
    public void testStartSxeDl() throws Exception {
        Context mContext = mock(Context.class);
        SatelliteServicesUtil.startSxeDl(mContext,"",null);
    }

    /**
     * @brief Method to test stopSxeDl.
     */
    @Test
    public void testStopSxeDl() throws Exception {
        Context mContext = mock(Context.class);
        SatelliteServicesUtil.stopSxeDl(mContext);    }

    /**
     * @brief Method to test forceDelete.
     */
    @Test
    public void testStateReady() {
        Constructor<SatelliteServicesUtil> constructor = null;
        try {
            constructor = SatelliteServicesUtil.class.getDeclaredConstructor();
            assertTrue(Modifier.isPrivate(constructor.getModifiers()));
            constructor.setAccessible(true);
            constructor.newInstance();
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (InstantiationException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        }

    }

    /**
     * @brief Method to test setAndroidProperty.
     */
    @Test
    public void testSetAndroidProperty() throws IOException {
        SatelliteServicesUtil.setAndroidProperty(SxmConstants.SET_PROP_SVC_RESTART);
    }
}