/**
 * @file       EtServiceTest.java
 * @brief      This file contains the Junit test cases for EtService class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.etservice;

import android.app.Service;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacServiceManager;
import com.mitsubishielectric.ahu.lib.etserviceinterface.EtServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.etserviceinterface.IEtServiceInterface;
import com.mitsubishielectric.ahu.lib.etserviceinterface.IEtServiceListener;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.IHvacServiceListener;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.Mockito.*;

/**
 * Test for EtService class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({EtServiceManager.class, LogUtility.class})
public class EtServiceTest {

    /**
     * Variable to store object of EtServiceManager
     */
    @Mock
    EtServiceManager mEtServiceManager;

    /**
     * Variable to store object of EtService
     */
    EtService etService = null;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(EtServiceManager.class);
        PowerMockito.when(EtServiceManager.getInstance()).thenReturn(mEtServiceManager);

        etService = Whitebox.newInstance(EtService.class);
    }

    /**
     * @brief Method to test onCreate
     */
    @Test
    public void testOnCreate() throws Exception {
        etService.onCreate();
    }

    /**
     * @brief Method to test onStartCommand
     */
    @Test
    public void testOnStartCommand() throws Exception {
        LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        Field stepExprField = etService.getClass().getDeclaredField("mLoggerInstance");
        FieldSetter.setField(etService, stepExprField, logUtility);

        int result = etService.onStartCommand(null, 0, 0);
        Assert.assertEquals(Service.START_STICKY, result);
    }

    /**
     * @brief Method to test onBind
     */
    @Test
    public void testOnBind() throws Exception {
        Field stepExprField = etService.getClass().getDeclaredField("mCallback");

        IBinder result = etService.onBind(null);
    }

    /**
     * @brief Method to test EtServiceInterface
     */
    @Test
    public void testIEtServiceInterface() throws Exception {

        IEtServiceListener listener = mock(IEtServiceListener.class);
//        etService.onCreate();
        etService = new EtService();
        Field field = etService.getClass()
                .getDeclaredField("mCallback");
        field.setAccessible(true);
        Object privateField = field.get(etService);

        Method method = privateField.getClass()
                .getDeclaredMethod("subscribe", IEtServiceListener.class);
        method.setAccessible(true);
        method.invoke(privateField, listener);

        method = privateField.getClass()
                .getDeclaredMethod("unsubscribe", IEtServiceListener.class);
        method.setAccessible(true);
        method.invoke(privateField, listener);

        method = privateField.getClass()
                .getDeclaredMethod("getStatus", int.class);
        method.setAccessible(true);
        method.invoke(privateField, 0);

    }
}
