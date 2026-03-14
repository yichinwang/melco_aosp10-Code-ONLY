/**
 * @file        DdServiceEventHandlerTest.java
 * @brief       test class for DdServiceEventHandler.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Binet B
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata;

import android.os.Message;

import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.IDriverDistractionModel;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.IWiFiDetailsModel;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.util.HashMap;

import static junit.framework.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief test class for DdServiceEventHandler.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class DdServiceEventHandlerTest {


    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;
    /**
     * Instance of IWiFiDetailsModel.
     */
    @Mock
    IWiFiDetailsModel mIWiFiDetailsModel ;

    /**
     * Instance of IDriverDistractionModel.
     */
    @Mock
    IDriverDistractionModel mIIDriverDistractionModel;

    /**
     * Instance of DdServiceEventHandler.
     */
    @Mock
    DdServiceEventHandler mDdServiceEventHandler;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);
        when(LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
        mDdServiceEventHandler = new DdServiceEventHandler(mIIDriverDistractionModel);
    }

    /**
     * @brief method to test private Constructor.
     */
    @Test
    public void testDefaultConstructor() throws NoSuchMethodException, IllegalAccessException, InvocationTargetException, InstantiationException {
        Constructor<DdServiceEventHandler> constructor
                = DdServiceEventHandler.class.getDeclaredConstructor();
        assertTrue(Modifier.isPrivate(constructor.getModifiers()));
        constructor.setAccessible(true);
        constructor.newInstance();
    }

    /**
     * @brief method to test handleMessage().
     */
    @Test
    public void test_handleMessage() throws Exception {
        int type = WifiClientSettingsHmiConstants.TYPE_DRIVER_DISTRACTION_STATUS;
        HashMap hashMap = new HashMap();
        Message message = mock(Message.class);
        message.what = type;
        message.obj = hashMap;
        mDdServiceEventHandler.handleMessage(message);
        verify(mIWiFiDetailsModel, times(0)).onVehicleMotionStateChanged(hashMap);
    }

    /**
     * @brief method to test handleMessage() with WiFiDetailsModel Null.
     */
    @Test
    public void test_handleMessage_mWiFiDetailsModel_Null() throws NoSuchFieldException, IllegalAccessException {
        int type = WifiClientSettingsHmiConstants.TYPE_DRIVER_DISTRACTION_STATUS;
        HashMap hashMap = new HashMap();
        Message message = new Message();
        message.what = type;
        message.obj = hashMap;
        Field field= mDdServiceEventHandler.getClass()
                .getDeclaredField("mDriverDistractionModel");
        field.setAccessible(true);
        field.set(mDdServiceEventHandler,null);
        mDdServiceEventHandler.handleMessage(message);
    }

    /**
     * @brief method to test handleMessage() with type different.
     */
    @Test
    public void test_handleMessage_type_Different() throws NoSuchFieldException, IllegalAccessException {
        int type = 4;
        HashMap hashMap = new HashMap();
        Message message = new Message();
        message.what = type;
        message.obj = hashMap;
        mDdServiceEventHandler.handleMessage(message);
    }
}
