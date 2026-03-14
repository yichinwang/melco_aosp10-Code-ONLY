package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.controlinterfacehandler;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.IClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ScreenConfig;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.VehicleControlServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.Mockito.*;
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "android.*","androidx.*", "org.powermock.*"})
@PrepareForTest({ComfortSeatServiceManager.class,VehicleControlServiceManager.class, ScreenConfig.class, ClimatePopupUtil.class})
public class ControlInterfaceUpdateHandlerTest {

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    IControlInterfaceUpdateHandler sIControlUpdateHandler;
    @Mock
    ComfortSeatServiceManager mComfortManager;
    @Mock
    VehicleControlServiceManager mVehicleControlManager;
    @Mock
    LogUtility mLogUtility;
    @Mock
    IClimatePopupUtil mClimatePopupUtil;

    ControlInterfaceUpdateHandler controlInterfaceUpdateHandler;

    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(ComfortSeatServiceManager.class);

        when(ComfortSeatServiceManager.getInstance()).thenReturn(mComfortManager);

        PowerMockito.mockStatic(ClimatePopupUtil.class);
        PowerMockito.mockStatic(VehicleControlServiceManager.class);
        when(ClimatePopupUtil.getInstance()).thenReturn(mClimatePopupUtil);
        when(VehicleControlServiceManager.getInstance()).thenReturn(mVehicleControlManager);
        sIControlUpdateHandler= ControlInterfaceUpdateHandler.getInstance();

        Field sNHandler=sIControlUpdateHandler.getClass().getDeclaredField("sIControlUpdateHandler");

        sNHandler.setAccessible(true);

        controlInterfaceUpdateHandler= (ControlInterfaceUpdateHandler)sNHandler.get(sIControlUpdateHandler);
//
    }

    @Test
    public void testGetInstance() throws Exception {

        IControlInterfaceUpdateHandler result = ControlInterfaceUpdateHandler.getInstance();
        Assert.assertNotNull( result);
    }

    @Test
    public void testUpdateControlItemStatus() throws Exception {

        when(mComfortManager.getHeatedSeatWorkingCondition()).thenReturn(true);
        when(mComfortManager.getVentedSeatWorkingCondition()).thenReturn(true);
        when(mComfortManager.getHeatedSeatWorkingCondition()).thenReturn(true);
        when(mComfortManager.getVentedSeatWorkingCondition()).thenReturn(true);

        for(int i=0;i<=7;i++) {
            try {
                controlInterfaceUpdateHandler.updateControlItemStatus(i, 0);
            }
            catch (Exception ex){

            }
        }
    }

    @Test
    public void test_run_DVS() throws Exception{
        Field field = controlInterfaceUpdateHandler.getClass().getDeclaredField("mButtonPressRunnable");
        field.setAccessible(true);
        Object object = field.get(controlInterfaceUpdateHandler);
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        Whitebox.setInternalState(controlInterfaceUpdateHandler,"mBtnPressItem","DVS");
        method.invoke(object);
    }

    @Test
    public void test_run_DHS() throws Exception{
        Field field = controlInterfaceUpdateHandler.getClass().getDeclaredField("mButtonPressRunnable");
        field.setAccessible(true);
        Object object = field.get(controlInterfaceUpdateHandler);
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        Whitebox.setInternalState(controlInterfaceUpdateHandler,"mBtnPressItem","DHS");
        method.invoke(object);
    }

    @Test
    public void test_run_HSW() throws Exception{
        Field field = controlInterfaceUpdateHandler.getClass().getDeclaredField("mButtonPressRunnable");
        field.setAccessible(true);
        Object object = field.get(controlInterfaceUpdateHandler);
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        Whitebox.setInternalState(controlInterfaceUpdateHandler,"mBtnPressItem","HSW");
        method.invoke(object);
    }

    @Test
    public void test_run_PVS() throws Exception{
        Field field = controlInterfaceUpdateHandler.getClass().getDeclaredField("mButtonPressRunnable");
        field.setAccessible(true);
        Object object = field.get(controlInterfaceUpdateHandler);
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        Whitebox.setInternalState(controlInterfaceUpdateHandler,"mBtnPressItem","PVS");
        method.invoke(object);
    }

    @Test
    public void test_run_PHS() throws Exception{
        Field field = controlInterfaceUpdateHandler.getClass().getDeclaredField("mButtonPressRunnable");
        field.setAccessible(true);
        Object object = field.get(controlInterfaceUpdateHandler);
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        Whitebox.setInternalState(controlInterfaceUpdateHandler,"mBtnPressItem","PHS");
        method.invoke(object);
    }

    @Test
    public void test_run_default() throws Exception{
        Field field = controlInterfaceUpdateHandler.getClass().getDeclaredField("mButtonPressRunnable");
        field.setAccessible(true);
        Object object = field.get(controlInterfaceUpdateHandler);
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        Whitebox.setInternalState(controlInterfaceUpdateHandler,"mBtnPressItem","default");
        method.invoke(object);
    }

    @Test
    public void test_getNextHeatedWheelLevel() throws Exception{
        Method method = controlInterfaceUpdateHandler.getClass().getDeclaredMethod("getNextHeatedWheelLevel");
        method.setAccessible(true);
        method.invoke(controlInterfaceUpdateHandler);
    }

    @Test
    public void test_getNextHeatedLevel() throws Exception{
        Method method = controlInterfaceUpdateHandler.getClass().getDeclaredMethod("getNextHeatedLevel", int.class, int.class);
        method.setAccessible(true);
        method.invoke(controlInterfaceUpdateHandler,1,1);
    }

    @Test
    public void test_getNextVentedLevel() throws Exception{
        Method method = controlInterfaceUpdateHandler.getClass().getDeclaredMethod("getNextVentedLevel",int.class,int.class);
        method.setAccessible(true);
        method.invoke(controlInterfaceUpdateHandler,1,1);
    }

    @Test
    public void test_handleHeatedSteeringWheelUpdate_if() throws Exception{
        ScreenConfig screenConfig = mock(ScreenConfig.class);
        PowerMockito.mockStatic(ScreenConfig.class);
        when(ScreenConfig.getInstance()).thenReturn(screenConfig);
        when(screenConfig.isGChreokeeVehicle()).thenReturn(true);
        when(mComfortManager.getHeatedSeatWorkingCondition()).thenReturn(true);
        Whitebox.setInternalState(controlInterfaceUpdateHandler,"mComfortManager",mComfortManager);
        Method method = controlInterfaceUpdateHandler.getClass().getDeclaredMethod("handleHeatedSteeringWheelUpdate");
        method.setAccessible(true);
        method.invoke(controlInterfaceUpdateHandler);
    }

    @Test
    public void test_handleHeatedSteeringWheelUpdate_elseIf() throws Exception{
        Util util = mock(Util.class);
        PowerMockito.mockStatic(ScreenConfig.class);
        ScreenConfig screenConfig = mock(ScreenConfig.class);
        when(ScreenConfig.getInstance()).thenReturn(screenConfig);
        when(screenConfig.isGChreokeeVehicle()).thenReturn(false);
        when(util.isPNetArchitecture()).thenReturn(true);
        Whitebox.setInternalState(controlInterfaceUpdateHandler,"mUtil",util);
        when(mComfortManager.getHeatedSeatWorkingCondition()).thenReturn(true);
        Whitebox.setInternalState(controlInterfaceUpdateHandler,"mComfortManager",mComfortManager);
        Method method = controlInterfaceUpdateHandler.getClass().getDeclaredMethod("handleHeatedSteeringWheelUpdate");
        method.setAccessible(true);
        method.invoke(controlInterfaceUpdateHandler);
    }

    @Test
    public void test_handleHeatedSteeringWheelUpdate_else() throws Exception{
        Util util = mock(Util.class);
        PowerMockito.mockStatic(ScreenConfig.class);
        ScreenConfig screenConfig = mock(ScreenConfig.class);
        when(ScreenConfig.getInstance()).thenReturn(screenConfig);
        when(screenConfig.isGChreokeeVehicle()).thenReturn(false);
        when(util.isPNetArchitecture()).thenReturn(false);
        Whitebox.setInternalState(controlInterfaceUpdateHandler,"mUtil",util);
        when(mComfortManager.getHeatedSeatWorkingCondition()).thenReturn(true);
        Whitebox.setInternalState(controlInterfaceUpdateHandler,"mComfortManager",mComfortManager);
        Method method = controlInterfaceUpdateHandler.getClass().getDeclaredMethod("handleHeatedSteeringWheelUpdate");
        method.setAccessible(true);
        method.invoke(controlInterfaceUpdateHandler);
    }
}
