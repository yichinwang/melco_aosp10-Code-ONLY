/**
 * @file      DriverDistractionModelTest.java
 * @brief     Test class for DriverDistractionModel
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Roney Joseph
 */
package com.mitsubishielectric.ahu.app.fotahmi.domain.model;

import com.mitsubishielectric.ahu.app.fotahmi.common.FotaStringConstants;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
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
import java.util.HashMap;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.os.IBinder;

/**
 * @brief test class for DriverDistractionModel.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class DriverDistractionModelTest {

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of DdServiceInterface.
     */
    @Mock
    DdServiceInterface mDdServiceInterface;

    /**
     * Instance of IDriverDistractionPresenter.
     */
    @Mock
    IDriverDistractionPresenter mDriverDistractionPresenter;

    /**
     * Instance of DriverDistractionModel.
     */
    @Mock
    DriverDistractionModel driverDistractionModel;

    Field driverDistractionInterface;
    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);

        driverDistractionModel = new DriverDistractionModel(mDriverDistractionPresenter);

        driverDistractionInterface = DriverDistractionModel.class.getDeclaredField("mDdServiceInterface");
        driverDistractionInterface.setAccessible(true);
        driverDistractionInterface.set(driverDistractionModel,mock(DdServiceInterface.class));

    }

    /**
     * @brief Test Method used to initialize the services.
     */
    @Test
    public void testInitialize() throws Exception {
        driverDistractionModel.initialize(null);
    }

    /**
     * @brief TestMethod to notify HMI when vehicle starts moving.
     */
    @Test
    public void testOnVehicleMotionStateChanged() throws Exception {
        driverDistractionModel.onVehicleMotionStateChanged(new HashMap() {{
            put("String", "String");
        }});
    }

    /**
     * @brief Method to get driver distraction status.
     */
    @Test
    public void testGetDriverDistractionStatus() throws Exception {
        when(mDdServiceInterface.getVehicleJudgmentState()).thenReturn(ERestrictionState.RESTRICTED);


        int result = driverDistractionModel.getDriverDistractionStatus();
        Assert.assertEquals(0, result);
    }

    @Test
    public void testSetBinder()throws Exception{
        driverDistractionModel.setBinder(mock(IBinder.class));
    }

    @Test
    public void testOnServiceDisconnected() throws Exception{
        driverDistractionModel.onServiceDisconnected();
    }

}