package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.controlinterfacehandler;

import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.VehicleControlServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.Mockito.*;

@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "android.*","androidx.*", "org.powermock.*"})
@PrepareForTest({ComfortSeatServiceManager.class,VehicleControlServiceManager.class})
public class ControlNotificationManagerTest {

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    ControlNotificationManager sNotificationHandler;

    NotificationHandler mHandler;

    @Mock
    LogUtility mLogUtility;
    @Mock
    ComfortSeatServiceManager mComfortManager;
    @Mock
    VehicleControlServiceManager mVehicleControlManager;

    IControlNotificationManager mIcontrolNotificationManager;

    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ComfortSeatServiceManager.class);
        PowerMockito.mockStatic(VehicleControlServiceManager.class);
        when(ComfortSeatServiceManager.getInstance()).thenReturn(mComfortManager);
        when(VehicleControlServiceManager.getInstance()).thenReturn(mVehicleControlManager);

        mIcontrolNotificationManager = ControlNotificationManager.getInstance();

       Field sNHandler= mIcontrolNotificationManager.getClass().getDeclaredField("sNotificationHandler");

        sNHandler.setAccessible(true);

        sNotificationHandler= (ControlNotificationManager)sNHandler.get(mIcontrolNotificationManager);
//        Method method =obj.getClass().getDeclaredMethod("notifyHeatedSeatStatus",int.class,int.class);
//        method.setAccessible(true);
//
//        method.invoke(obj,0,0);


    }

    @Test
    public void testGetInstance() throws Exception {
        IControlNotificationManager result = ControlNotificationManager.getInstance();
        Assert.assertNotNull(result);
    }

    @Test
    public void testGetNotifier() throws Exception {
        INotificationHandler result = ControlNotificationManager.getNotifier();
        Assert.assertNotNull(result);
    }

    @Test
    public void testRegisterListener() throws Exception {
        mIcontrolNotificationManager.registerListener(null);
    }

    @Test
    public void testUnRegisterListener() throws Exception {
        mIcontrolNotificationManager.unRegisterListener(null);
    }

    @Test
    public void testNotifyHeatedSeatStatus() throws Exception {
        when(mComfortManager.getSeatDriverSide()).thenReturn(0);
        when(mComfortManager.getHeatedSeatLevel(anyInt())).thenReturn(0);
        sNotificationHandler.notifyHeatedSeatStatus(100, 0);
    }


    @Test
    public void testNotifyVentedSeatStatus() throws Exception {
        when(mComfortManager.getSeatDriverSide()).thenReturn(0);
        when(mComfortManager.getVentedSeatLevel(anyInt())).thenReturn(0);
        sNotificationHandler.notifyVentedSeatStatus(0, 0);
    }

    @Test
    public void testNotifyVentedSeatErrorStatus() throws Exception {
        when(mComfortManager.getVentedSeatStatus(anyInt())).thenReturn(0);
        when(mComfortManager.getSeatDriverSide()).thenReturn(0);
        when(mComfortManager.getVentedSeatLevel(anyInt())).thenReturn(0);
        sNotificationHandler.notifyVentedSeatErrorStatus(0, 0);
    }

    @Test
    public void testNotifyHeatedSeatErrorStatus() throws Exception {
        when(mComfortManager.getHeatedSeatStatus(anyInt())).thenReturn(0);
        when(mComfortManager.getSeatDriverSide()).thenReturn(0);
        when(mComfortManager.getHeatedSeatLevel(anyInt())).thenReturn(0);
        sNotificationHandler.notifyHeatedSeatErrorStatus(0, 0);
    }

    @Test
    public void testNotifyHeatedSeatWorkingCondition() throws Exception {
        when(mComfortManager.getHeatedSeatStatus(anyInt())).thenReturn(0);
        when(mComfortManager.getSeatDriverSide()).thenReturn(0);
        when(mComfortManager.getHeatedSeatLevel(anyInt())).thenReturn(0);
        sNotificationHandler.notifyHeatedSeatWorkingCondition(true);
    }

    @Test
    public void testNotifyVentedSeatWorkingCondition() throws Exception {
        when(mComfortManager.getVentedSeatStatus(anyInt())).thenReturn(0);
        when(mComfortManager.getSeatDriverSide()).thenReturn(0);
        when(mComfortManager.getVentedSeatLevel(anyInt())).thenReturn(0);
        sNotificationHandler.notifyVentedSeatWorkingCondition(true);
    }

    @Test
    public void testNotifyHeatedSteeringStatus() throws Exception {
        when(mComfortManager.getSeatDriverSide()).thenReturn(0);
        when(mComfortManager.getHeatedSteeringWheelLevel()).thenReturn(0);
        sNotificationHandler.notifyHeatedSteeringStatus(0);
    }

    @Test
    public void testNotifyHeatedSteeringErrorStatus() throws Exception {
        when(mComfortManager.getHeatedSteeringStatus()).thenReturn(0);
        when(mComfortManager.getSeatDriverSide()).thenReturn(0);
        when(mComfortManager.getHeatedSteeringWheelLevel()).thenReturn(0);
        sNotificationHandler.notifyHeatedSteeringErrorStatus(0);
    }

    @Test
    public void testNotifyHeatedSteeringWorkingCondition() throws Exception {
        when(mComfortManager.getHeatedSteeringStatus()).thenReturn(0);
        when(mComfortManager.getSeatDriverSide()).thenReturn(0);
        when(mComfortManager.getHeatedSteeringWheelLevel()).thenReturn(0);
        sNotificationHandler.notifyHeatedSteeringWorkingCondition(true);
    }

    @Test
    public void testNotifyEcMirrorStatus() throws Exception {
        when(mComfortManager.getSeatDriverSide()).thenReturn(0);
        sNotificationHandler.notifyEcMirrorStatus(0);
    }

    @Test
    public void testNotifyEcMirrorWorkingStatus() throws Exception {
        when(mComfortManager.getSeatDriverSide()).thenReturn(0);
        when(mVehicleControlManager.getEcMirrorStatus()).thenReturn(0);
        sNotificationHandler.notifyEcMirrorWorkingStatus(true);
    }


    @Test
    public void testupdateVentedLeftSeat() throws Exception {
        when(mComfortManager.getSeatDriverSide()).thenReturn(0);
        when(mVehicleControlManager.getEcMirrorStatus()).thenReturn(0);

        Method method= mIcontrolNotificationManager.getClass().getDeclaredMethod("updateVentedLeftSeat",int.class);

        method.setAccessible(true);
        method.invoke(mIcontrolNotificationManager,5);
    }
}
