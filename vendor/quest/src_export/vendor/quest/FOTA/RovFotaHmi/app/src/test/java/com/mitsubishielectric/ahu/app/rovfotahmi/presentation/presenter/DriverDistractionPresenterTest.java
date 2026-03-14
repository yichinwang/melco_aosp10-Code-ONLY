/**
 * @file      DriverDistractionPresenterTest.java
 * @brief     Test class for IDriverDistractionPresenter
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Krishnendhu
 */
package com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter;
import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.DriverDistractionModel;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view.IDriverDistractionView;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.mockito.Mockito.*;

import android.os.IBinder;

/**
 * @brief test class for DriverDistractionPresenter.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({DriverDistractionPresenter.class,IDriverDistractionPresenter.class,LogUtility.class, DriverDistractionModel.class, DriverDistractionPresenter.class})
@PowerMockIgnore({"java.lang.*", "java.library.*"})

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
    private DriverDistractionPresenter driverDistractionPresenter;

    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = sInstance.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(sInstance, value);
    }
    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID)).thenReturn(mLogUtility);
        sInstance = DriverDistractionPresenter.class.newInstance();
        mDriverDistractionModel = Mockito.mock(DriverDistractionModel.class);
/*        Field privateField = driverDistractionPresenter.getClass().getDeclaredField("mDriverDistractionModel");
        privateField.setAccessible(true);
        privateField.set(driverDistractionPresenter,mDriverDistractionModel);*/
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
        IBinder binder = mock(IBinder.class);
        sInstance.setBinder(binder);
    }

    @Test
    public void testOnServiceDisconnected() throws Exception{
        sInstance.onServiceDisconnected();
    }

    /**
     * @brief Test method to add the view.
     */
    @Test
    public void testAddView1() throws Exception {
        IDriverDistractionView iDriverDistractionView = mock(IDriverDistractionView.class);
        sInstance.addView(iDriverDistractionView);
    }
    @Test
    public void testAddView2() throws Exception {
        sInstance.addView(null);
    }

    /**
     * @brief Test method to remove the view.
     */
    @Test
    public void testRemoveView1() throws Exception {
        sInstance.removeView(null);
    }

    @Test
    public void testRemoveView2() throws Exception {
        IDriverDistractionView iDriverDistractionView = mock(IDriverDistractionView.class);

        sInstance.removeView(iDriverDistractionView);
    }

    /**
     * @brief Test method to notify HMI when vehicle starts moving.
     */
    @Test
    public void testOnVehicleMotionStateChanged1() throws Exception {
        sInstance.onVehicleMotionStateChanged(ERestrictionState.RESTRICTED);
    }

    /**
     * @brief Test method to get driver distraction status.
     */
    @Test
    public void testGetDriverDistractionStatus1() throws Exception {
        when(mDriverDistractionModel.getDriverDistractionStatus()).thenReturn(0);
        setPrivateField("mDriverDistractionModel", mock(DriverDistractionModel.class));
        int result = sInstance.getDriverDistractionStatus();
        Assert.assertEquals(0, result);
    }
    @Test
    public void testGetDriverDistractionStatus2() throws Exception {
        setPrivateField("mDriverDistractionModel", null);
        int result = sInstance.getDriverDistractionStatus();
        Assert.assertEquals(0, result);
    }
}