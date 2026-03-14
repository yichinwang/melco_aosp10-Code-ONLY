/**
        * @file      RadioMediaDabPresenceNotificationTest.java
        * @brief     This class contains the Junit test case for RadioDeviceInfoDiagEngModeHandler
        * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
        *            ALL RIGHTS RESERVED
        * @author   Althaf Ahammed
        */
package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import static org.mockito.Mockito.mock;

import android.os.Handler;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import junit.framework.TestCase;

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


@RunWith(PowerMockRunner.class)
@PrepareForTest({
        RadioMediaDabPresenceNotification.class,
        LogUtility.class
})
@PowerMockListener(AnnotationEnabler.class)
public class RadioMediaDabPresenceNotificationTest{
    /**
     * Member variable for keeping the instance of Handler
     */
    @Mock
    Handler mRadioMediaDabPresenceHandler;

    /**
     * Variable to store LogUtility instance.
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of RadioMediaDiagNotifications
     */
    RadioMediaDabPresenceNotification radioMediaDabPresenceNotification;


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
        radioMediaDabPresenceNotification = new RadioMediaDabPresenceNotification(mRadioMediaDabPresenceHandler);
    }

    /**
     * @brief Method to test OnDiagBandChange.
     */
    @Test
    public void test_onDiagBandChange() throws Exception {
        radioMediaDabPresenceNotification.onDabPresenceChange(Constants.CONST_TRUE);
    }

    /**
     * @brief Method to test OnDiagBandChange null
     */
    @Test
    public void test_onDiagBandChangeRadioMediaDiagHandlerNull() throws Exception {
        try {
            Field fieldHandler = radioMediaDabPresenceNotification.getClass().getDeclaredField("mRadioMediaDabPresenceHandler");
            FieldSetter.setField(radioMediaDabPresenceNotification, fieldHandler, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        radioMediaDabPresenceNotification.onDabPresenceChange(Constants.CONST_TRUE);
    }
}