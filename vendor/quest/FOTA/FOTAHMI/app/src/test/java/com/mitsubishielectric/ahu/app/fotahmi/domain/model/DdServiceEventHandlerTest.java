/**
 * @file      DdServiceEventHandlerTest.java
 * @brief     Test class for DdServiceEventHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Roney Joseph
 */
package com.mitsubishielectric.ahu.app.fotahmi.domain.model;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.Message;

import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

/**
 * @brief test class for DdServiceEventHandler.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({DdServiceEventHandler.class, LogUtility.class})
public class DdServiceEventHandlerTest {

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of IDriverDistractionModel.
     */
    @Mock
    IDriverDistractionModel mDriverDistractionModel;

    /**
     * Instance of DdServiceEventHandler.
     */
    @Mock
    DdServiceEventHandler ddServiceEventHandler;


    /**
     * Instance of Message.
     */
    @Mock
    Message message;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws IllegalAccessException, InstantiationException {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);

//        when(DdServiceEventHandler.class.newInstance()).thenReturn(ddServiceEventHandler);
        ddServiceEventHandler = new DdServiceEventHandler(mDriverDistractionModel);

    }

    /**
     * @brief test Method to invoked when handler send message.
     */
    @Test
    public void testHandleMessage_ifIf() throws Exception {

        Field field = ddServiceEventHandler.getClass().getDeclaredField("mDriverDistractionModel");
        field.setAccessible(true);
        field.set(ddServiceEventHandler,mock(DriverDistractionModel.class));
        message.what = FotaHmiConstants.TYPE_DRIVER_DISTRACTION_STATUS;
        ddServiceEventHandler.handleMessage(message);
    }

    @Test
    public void testHandleMessage_ifElse() throws Exception {

        Field field = ddServiceEventHandler.getClass().getDeclaredField("mDriverDistractionModel");
        field.setAccessible(true);
        field.set(ddServiceEventHandler,null);
        message.what = FotaHmiConstants.TYPE_DRIVER_DISTRACTION_STATUS;
        ddServiceEventHandler.handleMessage(message);
    }

    @Test
    public void testHandleMessage_else() throws Exception {
        message.what = 2;
        ddServiceEventHandler.handleMessage(message);
    }
}
