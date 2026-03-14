/**
 * @file      DdServiceEventHandlerTest.java
 * @brief     Test class for DdServiceEventHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Krishnendhu
 */
package com.mitsubishielectric.ahu.app.rovfotahmi.domain.model;

import android.os.Message;

import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants;
import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaStringConstants;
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
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;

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
//    @InjectMocks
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
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID)).thenReturn(mLogUtility);

        Constructor<DdServiceEventHandler>  constructor = DdServiceEventHandler.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        constructor.newInstance();

        ddServiceEventHandler = new DdServiceEventHandler(mDriverDistractionModel);

    }

    /**
     * @brief test Method to invoked when handler send message.
     */
    @Test
    public void testHandleMessage() throws Exception {
        ddServiceEventHandler.handleMessage(message);
    }

    @Test
    public void testHandleMessage2() throws Exception{
        int type = RovFotaHmiConstants.TYPE_DRIVER_DISTRACTION_STATUS;

        HashMap hashMap = (HashMap) message.obj;
//        hashMap.put("Test","Test");
        ddServiceEventHandler.handleMessage(message);

    }
}
