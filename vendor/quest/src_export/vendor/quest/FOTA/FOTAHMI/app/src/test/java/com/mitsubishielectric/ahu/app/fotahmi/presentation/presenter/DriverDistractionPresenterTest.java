/**
 * @file      DriverDistractionPresenterTest.java
 * @brief     Test class for IDriverDistractionPresenter
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Roney Joseph
 */
package com.mitsubishielectric.ahu.app.fotahmi.presentation.presenter;

import com.mitsubishielectric.ahu.app.fotahmi.domain.model.DdServiceInterface;
import com.mitsubishielectric.ahu.app.fotahmi.domain.model.DriverDistractionModel;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.IDriverDistractionView;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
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
import java.util.concurrent.CopyOnWriteArrayList;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.IBinder;

/**
 * @brief test class for DriverDistractionPresenter.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, DriverDistractionModel.class, ExtSrvManager.class, DdControlServiceManager.class})
public class DriverDistractionPresenterTest {

    /**
     * Instance of IDriverDistractionPresenter.
     */
    @Mock
    IDriverDistractionPresenter sInstance;

    /**
     * List of IDriverDistractionView.
     */
    @Mock
    CopyOnWriteArrayList<IDriverDistractionView> mDriverDistractionViews;

    /**
     * Instance of DriverDistractionModel.
     */
    @Mock
    DriverDistractionModel mDriverDistractionModel;

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of DriverDistractionModel.
     */
    @Mock
    DriverDistractionPresenter driverDistractionPresenter;

    @Mock
    ExtSrvManager extSrvManager;

    @Mock
    DdControlServiceManager ddControlServiceManager;
    @Before
    public void setUp() throws IllegalAccessException, InstantiationException {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(DriverDistractionModel.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(DdControlServiceManager.class);
        when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        when(DdControlServiceManager.getInstance()).thenReturn(ddControlServiceManager);
        sInstance = DriverDistractionPresenter.getInstance();
    }

    /**
     * @brief Test Method used to get instance.
     */
    @Test
    public void testGetInstance() throws Exception {
        // when(mLogUtility.getLogUtilityInstance(anyInt())).thenReturn(null);

        IDriverDistractionPresenter result = DriverDistractionPresenter.getInstance();
        Assert.assertNotEquals(null, result);
    }

    /**
     * @brief Test Method used to initialize the services.
     */
    @Test
    public void testInitialize() throws Exception {
        sInstance.initialize(null);
    }

    @Test
    public void testSetBinder() throws Exception{
        sInstance.setBinder(mock(IBinder.class));
    }

    @Test
    public void testOnServiceDisconnected() throws Exception{
        sInstance.onServiceDisconnected();
    }

    /**
     * @brief Test method to add the view.
     */
    @Test
    public void testAddView_if() throws Exception {
        sInstance.addView(mock(IDriverDistractionView.class));
    }

    @Test
    public void testAddView_else() throws Exception {
        sInstance.addView(null);
    }
    /**
     * @brief Test method to remove the view.
     */
    @Test
    public void testRemoveView_if() throws Exception {
        sInstance.removeView(mock(IDriverDistractionView.class));
    }

    @Test
    public void testRemoveView_else() throws Exception {
        sInstance.removeView(null);
    }

    /**
     * @brief Test method to notify HMI when vehicle starts moving.
     */
    @Test
    public void testOnVehicleMotionStateChanged() throws Exception {
        sInstance.onVehicleMotionStateChanged(ERestrictionState.RESTRICTED);
    }

    @Test
    public void testOnVehicleMotionStateChanged_else() throws Exception {
        CopyOnWriteArrayList<IDriverDistractionView> mDriverDistractionViews = new CopyOnWriteArrayList<>();
        mDriverDistractionViews.add(null);
        Field field = DriverDistractionPresenter.class.getDeclaredField("mDriverDistractionViews");
        field.setAccessible(true);
        field.set(sInstance, mDriverDistractionViews);
        sInstance.onVehicleMotionStateChanged(ERestrictionState.RESTRICTED);
    }

    /**
     * @brief Test method to get driver distraction status.
     */
    @Test
    public void testGetDriverDistractionStatus_if() throws Exception {
        when(mDriverDistractionModel.getDriverDistractionStatus()).thenReturn(0);
        Field driverDistractionStatus = DriverDistractionPresenter.class.getDeclaredField("mDriverDistractionModel");
        driverDistractionStatus.setAccessible(true);
        driverDistractionStatus.set(sInstance,mock(DriverDistractionModel.class));
        int result = sInstance.getDriverDistractionStatus();
        Assert.assertEquals(0, result);
    }

    @Test
    public void testGetDriverDistractionStatus_else() throws Exception {

        Field driverDistractionStatus = DriverDistractionPresenter.class.getDeclaredField("mDriverDistractionModel");
        driverDistractionStatus.setAccessible(true);
        driverDistractionStatus.set(sInstance,null);
        mDriverDistractionModel = null;

        int result = sInstance.getDriverDistractionStatus();
        Assert.assertEquals(0, result);
    }
}