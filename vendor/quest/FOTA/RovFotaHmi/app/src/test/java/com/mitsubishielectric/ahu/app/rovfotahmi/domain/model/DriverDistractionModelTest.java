/**
 * @file      DriverDistractionModelTest.java
 * @brief     Test class for DriverDistractionModel
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Krishnendhu
 */
package com.mitsubishielectric.ahu.app.rovfotahmi.domain.model;

import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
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
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import android.os.Binder;
import android.os.IBinder;

/**
 * @brief test class for DriverDistractionModel.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PopupManager.class, ExtSrvManager.class,DdControlServiceManager.class, LogUtility.class, DdServiceInterface.class})
public class DriverDistractionModelTest {

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    @Mock
    DdControlServiceManager mDdControlServiceManager;
    /**
     * Instance of DdServiceInterface.
     */
    @Mock
    DdServiceInterface mDdServiceInterface;

    @Mock
    IBinder binder;
    /**
     * Instance of IDriverDistractionPresenter.
     */
    @Mock
    IDriverDistractionPresenter mDriverDistractionPresenter;

    @Mock
    IDriverDistractionModel iDriverDistractionModel;

    @Mock
    ExtSrvManager mExtSrvManager;
    /**
     * Instance of DriverDistractionModel.
     */
//    @InjectMocks
    DriverDistractionModel driverDistractionModel;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(DdControlServiceManager.class);

        PowerMockito.when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID)).thenReturn(mLogUtility);

        driverDistractionModel = new DriverDistractionModel(mDriverDistractionPresenter);
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        mDdServiceInterface = new DdServiceInterface(iDriverDistractionModel);
        Field privateField = driverDistractionModel.getClass().getDeclaredField("mDdServiceInterface");
        privateField.setAccessible(true);
        privateField.set(driverDistractionModel,mDdServiceInterface);

        PowerMockito.when(DdControlServiceManager.getInstance()).thenReturn(mDdControlServiceManager);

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
        when(mDdServiceInterface.getVehicleJudgmentState()).thenReturn(ERestrictionState.NOT_RESTRICTED);
        int result = driverDistractionModel.getDriverDistractionStatus();
        Assert.assertEquals(0, result);
    }


    @Test
    public void testSetBinder() throws Exception{
        driverDistractionModel.setBinder(binder);
    }

    @Test
    public void testOnServiceDisconnected() throws Exception{
        driverDistractionModel.onServiceDisconnected();
    }
    @Test
    public void testOnServiceDisconnected2() throws Exception{
        mDdServiceInterface = null;
        driverDistractionModel.onServiceDisconnected();
    }

    @Test
    public void testonVehicleStateChanged1() throws Exception{
        Map map = new HashMap();
        driverDistractionModel.onVehicleMotionStateChanged(map);
    }

    @Test
    public void testonVehicleStateChanged2() throws Exception{
        Map map = new HashMap();
        map.put("test","test");

        driverDistractionModel.onVehicleMotionStateChanged(map);
    }
/*    @Test
    public void testonVehicleStateChanged3() throws Exception{
        DriverDistractionInformation driverDistractionInformation = new DriverDistractionInformation();
        driverDistractionInformation.setJudgementType(EJudgmentType.Type4);
        DriverDistractionPresenter driverDistractionPresenter = mock(DriverDistractionPresenter.class);
        Map map = new HashMap();
        map.put("Test","test");
        driverDistractionModel.onVehicleMotionStateChanged(map);
    }
    @Test
    public void testonVehicleStateChanged4() throws Exception{
        DriverDistractionInformation driverDistractionInformation = new DriverDistractionInformation();
        driverDistractionInformation.setJudgementType(EJudgmentType.Type2);
        Map map = new HashMap();
        driverDistractionModel.onVehicleMotionStateChanged(map);
    }*/
}