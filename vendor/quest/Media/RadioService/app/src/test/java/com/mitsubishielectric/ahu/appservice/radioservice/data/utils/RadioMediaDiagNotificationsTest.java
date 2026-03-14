/*
 * @file      RadioMediaDiagNotificationsTest.java
 * @brief     This class contains the Junit test case for RadioServiceManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Harish Kumar K
 */
package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import android.os.Handler;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        RadioMediaDiagNotifications.class,
        LogUtility.class
})
@PowerMockListener(AnnotationEnabler.class)
public class RadioMediaDiagNotificationsTest {

    /**
     * Member variable for keeping the instance of Handler
     */
    @Mock
    Handler mRadioMediaDiagHandler;

    /**
     * Member variable for keeping the instance of LogUtility
     */
    LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of RadioMediaDiagNotifications
     */
    RadioMediaDiagNotifications radioMediaDiagNotifications;


    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setUp() {
        mLogUtility = mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        radioMediaDiagNotifications = new RadioMediaDiagNotifications(mRadioMediaDiagHandler);
    }

    /**
     * @brief Method to test OnDiagBandChange.
     */
    @Test
    public void test_onDiagBandChange() throws Exception {
        radioMediaDiagNotifications.onDiagBandChange(0);
    }

    /**
     * @brief Method to test OnDiagBandChange null
     */
    @Test
    public void test_onDiagBandChangeRadioMediaDiagHandlerNull() throws Exception {
        try {
            Field fieldHandler = radioMediaDiagNotifications.getClass().getDeclaredField("mRadioMediaDiagHandler");
            FieldSetter.setField(radioMediaDiagNotifications, fieldHandler, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        radioMediaDiagNotifications.onDiagBandChange(0);
    }



}
