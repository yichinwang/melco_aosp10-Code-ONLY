package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.IClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ScreenConfig;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.ClimatePopUpController;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.VehicleControlServiceManager;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;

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
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Method;

import static org.mockito.Mockito.*;

@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "android.*","androidx.*", "org.powermock.*"})
@PrepareForTest({ClimatePopUpController.class,ScreenConfig.class})
public class ComfortShortcutEventHandlerTest {

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    /**
     * Variable to store object of ComfortSeatServiceManager
     */
    @Mock
    ComfortSeatServiceManager mComfortSeatServiceManager;

    /**
     * Variable to store object of IClimatePopupUtil
     */
    @Mock
    IClimatePopupUtil mClimatePopupUtil;

    /**
     * Variable to store object of Util
     */
    @Mock
    Util mUtil;

    /**
     * Variable to store object of ComfortShortcutEventHandler
     */
    ComfortShortcutEventHandler comfortShortcutEventHandler;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ClimatePopUpController.class);
        when(ClimatePopUpController.getInstance()).thenReturn(mock(ClimatePopUpController.class));
        comfortShortcutEventHandler = ComfortShortcutEventHandler.getInstance();
    }

    /**
     * @throws Exception : exception
     * @brief Method to test handleComfortShortCutClick.
     */
    @Test
    public void test_handleComfortShortCutClick() throws Exception {
        for (int i = 2000; i < 2006; i++) {
            try {
                comfortShortcutEventHandler.handleComfortShortCutClick(i);
            } catch (Exception ex) {

            }
        }

    }



    /**
     * @brief Method to test getLevelOneNextMode if
     */

    @Test
    public void test_getLevelOneNextMode_if() throws Exception{
        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("getLevelOneNextMode",int.class);
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler,-1);
    }
    /**
     * @brief Method to test getLevelOneNextMode else
     */

    @Test
    public void test_getLevelOneNextMode_else() throws Exception{
        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("getLevelOneNextMode",int.class);
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler,1);
    }
    /**
     * @brief Method to test getLevelTwoNextMode if
     */

    @Test
    public void test_getLevelTwoNextMode() throws Exception{
        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("getLevelTwoNextMode",int.class);
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler,-1);
    }
    /**
     * @brief Method to test getLevelTwoNextMode elseif
     */
    @Test
    public void test_getLevelTwoNextMode_one() throws Exception{
        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("getLevelTwoNextMode",int.class);
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler,3);
    }
    /**
     * @brief Method to test getLevelTwoNextMode else
     */
    @Test
    public void test_getLevelTwoNextMode_two() throws Exception{
        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("getLevelTwoNextMode",int.class);
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler,4);
    }
    /**
     * @brief Method to test getNextHeatedWheelLevel_ifIf
     */

    @Test
    public void test_getNextHeatedWheelLevel_ifIf() throws Exception{
        when(mComfortSeatServiceManager.getHeatedSteeringWheelLevel()).thenReturn(1);
        when(mComfortSeatServiceManager.getHeatedSteeringErrorStatus()).thenReturn(0);
        when(mComfortSeatServiceManager.getHeatedSteeringWorkingCondition()).thenReturn(true);

        Whitebox.setInternalState(comfortShortcutEventHandler,"mComfortSeatServiceManager",mComfortSeatServiceManager);

        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("getNextHeatedWheelLevel");
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler);
    }

    /**
     * @brief Method to test getNextHeatedWheelLevel_ifElse
     */
    @Test
    public void test_getNextHeatedWheelLevel_ifElse() throws Exception{
        when(mComfortSeatServiceManager.getHeatedSteeringWheelLevel()).thenReturn(0);
        when(mComfortSeatServiceManager.getHeatedSteeringErrorStatus()).thenReturn(0);
        when(mComfortSeatServiceManager.getHeatedSteeringWorkingCondition()).thenReturn(true);

        Whitebox.setInternalState(comfortShortcutEventHandler,"mComfortSeatServiceManager",mComfortSeatServiceManager);

        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("getNextHeatedWheelLevel");
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler);
    }
    /**
     * @brief Method to test getNextHeatedWheelLevel_else
     */

    @Test
    public void test_getNextHeatedWheelLevel_else() throws Exception{
        when(mComfortSeatServiceManager.getHeatedSteeringWorkingCondition()).thenReturn(false);

        Whitebox.setInternalState(comfortShortcutEventHandler,"mComfortSeatServiceManager",mComfortSeatServiceManager);


        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("getNextHeatedWheelLevel");
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler);
    }

    /**
     * @brief Method to test sendHeatedWheelRequest_if
     */

    @Test
    public void test_sendHeatedWheelRequest_if() throws Exception{
        Whitebox.setInternalState(comfortShortcutEventHandler,"mComfortSeatServiceManager",mComfortSeatServiceManager);
        PowerMockito.mockStatic(ScreenConfig.class);
        ScreenConfig screenConfig = mock(ScreenConfig.class);
        when(ScreenConfig.getInstance()).thenReturn(screenConfig);
        when(screenConfig.isGChreokeeVehicle()).thenReturn(true);
        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("sendHeatedWheelRequest");
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler);
    }
    /**
     * @brief Method to test sendHeatedWheelRequest_elseif
     */
    @Test
    public void test_sendHeatedWheelRequest_elseIf() throws Exception{
        when(mUtil.isPNetArchitecture()).thenReturn(true);
        Whitebox.setInternalState(comfortShortcutEventHandler,"mUtil",mUtil);

        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("sendHeatedWheelRequest");
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler);
    }
    /**
     * @brief Method to test sendHeatedWheelRequest_elseif
     */
    @Test
    public void test_sendHeatedWheelRequest_else() throws Exception{
        when(mUtil.isPNetArchitecture()).thenReturn(false);
        Whitebox.setInternalState(comfortShortcutEventHandler,"mUtil",mUtil);

        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("sendHeatedWheelRequest");
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler);
    }

    /**
     * @brief Method to test getNextMode
     */

    @Test
    public void test_getNextMode() throws Exception{
        when(mComfortSeatServiceManager.getHeatedSteeringWheelLevel()).thenReturn(1);
        when(mComfortSeatServiceManager.getHeatedSteeringErrorStatus()).thenReturn(0);
        when(mComfortSeatServiceManager.getHeatedSteeringWorkingCondition()).thenReturn(true);

        Whitebox.setInternalState(comfortShortcutEventHandler,"mComfortSeatServiceManager",mComfortSeatServiceManager);

        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("getNextHeatedWheelLevel");
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler);
    }
    /**
     * @brief Method to test getNextHeatedWheelLevel_ifIf
     */

    @Test
    public void test_getNextHeatedLevel_ifIf() throws Exception{
        when(mComfortSeatServiceManager.getHeatedSteeringWheelLevel()).thenReturn(1);
        when(mComfortSeatServiceManager.getHeatedSteeringErrorStatus()).thenReturn(0);
        when(mComfortSeatServiceManager.getHeatedSteeringWorkingCondition()).thenReturn(true);

        Whitebox.setInternalState(comfortShortcutEventHandler,"mComfortSeatServiceManager",mComfortSeatServiceManager);

        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("getNextHeatedLevel",int.class,int.class,int.class);
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler,1,1,1);
    }
    /**
     * @brief Method to test getNextHeatedLevel
     */
    @Test
    public void test_getNextHeatedLevel_ifElse() throws Exception{
        when(mComfortSeatServiceManager.getHeatedSteeringWheelLevel()).thenReturn(0);
        when(mComfortSeatServiceManager.getHeatedSteeringErrorStatus()).thenReturn(0);
        when(mComfortSeatServiceManager.getHeatedSteeringWorkingCondition()).thenReturn(true);

        Whitebox.setInternalState(comfortShortcutEventHandler,"mComfortSeatServiceManager",mComfortSeatServiceManager);

        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("getNextHeatedLevel",int.class,int.class,int.class);
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler,1,1,1);
    }
    /**
     * @brief Method to test getNextHeatedWheelLevel_else
     */

    @Test
    public void test_getNextHeatedLevel_else() throws Exception{
        when(mComfortSeatServiceManager.getHeatedSteeringWorkingCondition()).thenReturn(false);
        Whitebox.setInternalState(comfortShortcutEventHandler,"mComfortSeatServiceManager",mComfortSeatServiceManager);
        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("getNextHeatedLevel",int.class,int.class,int.class);
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler,1,1,1);
    }

    @Test
    public void test_getNextHeatedLevel_iff() throws Exception{
        when(mComfortSeatServiceManager.getHeatedSeatWorkingCondition()).thenReturn(true);
        when(mComfortSeatServiceManager.getHeatedSeatLevel(anyInt())).thenReturn(3);
        when( mComfortSeatServiceManager.getHeatedSeatErrorStatus(anyInt())).thenReturn(0);
        Whitebox.setInternalState(comfortShortcutEventHandler,"mComfortSeatServiceManager",mComfortSeatServiceManager);
        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("getNextHeatedLevel",int.class,int.class,int.class);
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler,1,1,1);
    }

    @Test
    public void test_getNextHeatedLevel_if_elseif() throws Exception{
        when(mComfortSeatServiceManager.getHeatedSeatWorkingCondition()).thenReturn(true);
        when(mComfortSeatServiceManager.getHeatedSeatLevel(anyInt())).thenReturn(2);
        when( mComfortSeatServiceManager.getHeatedSeatErrorStatus(anyInt())).thenReturn(0);
        Whitebox.setInternalState(comfortShortcutEventHandler,"mComfortSeatServiceManager",mComfortSeatServiceManager);
        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("getNextHeatedLevel",int.class,int.class,int.class);
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler,1,1,1);
    }

    @Test
    public void test_getNextHeatedLevel_if_else() throws Exception{
        when(mComfortSeatServiceManager.getHeatedSeatWorkingCondition()).thenReturn(true);
        when(mComfortSeatServiceManager.getHeatedSeatLevel(anyInt())).thenReturn(1);
        when( mComfortSeatServiceManager.getHeatedSeatErrorStatus(anyInt())).thenReturn(0);
        Whitebox.setInternalState(comfortShortcutEventHandler,"mComfortSeatServiceManager",mComfortSeatServiceManager);
        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("getNextHeatedLevel",int.class,int.class,int.class);
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler,1,1,1);
    }
    /**
     * @brief Method to test sendPsgVentedSeatRequest_ifIf
     */

    @Test
    public void test_sendPsgVentedSeatRequest_ifIf() throws Exception{
        when(mClimatePopupUtil.getPsgHeatedSeatConstant()).thenReturn(1);
        when(mClimatePopupUtil.getPassengerHeatedSeatErrorConstant()).thenReturn(0);
        //when(mComfortSeatServiceManager.getHeatedSteeringWorkingCondition()).thenReturn(true);

        Whitebox.setInternalState(comfortShortcutEventHandler,"mClimatePopupUtil",mClimatePopupUtil);

        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("sendPsgVentedSeatRequest");
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler);
    }

    /**
     * @brief Method to test sendPsgVentedSeatRequest_ifElse
     */
    @Test
    public void test_sendPsgVentedSeatRequest_ifElse() throws Exception{
        when(mClimatePopupUtil.getPsgHeatedSeatConstant()).thenReturn(1);
        when(mClimatePopupUtil.getPassengerHeatedSeatErrorConstant()).thenReturn(0);

        Whitebox.setInternalState(comfortShortcutEventHandler,"mClimatePopupUtil",mClimatePopupUtil);
        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("sendPsgVentedSeatRequest");
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler);
    }
    /**
     * @brief Method to test sendPsgVentedSeatRequest_else
     */

    @Test
    public void test_sendPsgVentedSeatRequest_else() throws Exception{
        Whitebox.setInternalState(comfortShortcutEventHandler,"mClimatePopupUtil",mClimatePopupUtil);
        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("sendPsgVentedSeatRequest");
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler);
    }
    /**
     * @brief Method to test getNextMode if
     */

    @Test
    public void test_getNextMode1_if() throws Exception{
        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("getNextMode",int.class,int.class);
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler,0,0);
    }
    /**
     * @brief Method to test getNextMode else
     */

    @Test
    public void test_getNextMode1_else() throws Exception{
        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("getNextMode",int.class,int.class);
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler,1,1);
    }
    /**
     * @brief Method to test sendPsgHeatedSeatRequest
     */

    @Test
    public void test_sendPsgHeatedSeatRequest_if() throws Exception{
        PowerMockito.mockStatic(ScreenConfig.class);
        ScreenConfig screenConfig = mock(ScreenConfig.class);
        when(ScreenConfig.getInstance()).thenReturn(screenConfig);
        when(screenConfig.isBevVehicle()).thenReturn(true);
        when(mComfortSeatServiceManager
                .getHeatedSeatLevel(anyInt())).thenReturn(1);
        Whitebox.setInternalState(comfortShortcutEventHandler,"mComfortSeatServiceManager",mComfortSeatServiceManager);
        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("sendPsgHeatedSeatRequest");
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler);

    }

    @Test
    public void test_sendPsgHeatedSeatRequest_elseIf() throws Exception{
        PowerMockito.mockStatic(ScreenConfig.class);
        ScreenConfig screenConfig = mock(ScreenConfig.class);
        when(ScreenConfig.getInstance()).thenReturn(screenConfig);
        when(screenConfig.isGChreokeeVehicle()).thenReturn(true);
        when(mComfortSeatServiceManager
                .getHeatedSeatLevel(anyInt())).thenReturn(1);
        Whitebox.setInternalState(comfortShortcutEventHandler,"mComfortSeatServiceManager",mComfortSeatServiceManager);
        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("sendPsgHeatedSeatRequest");
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler);

    }


    @Test
    public void test_sendPsgHeatedSeatRequest_else() throws Exception{
        PowerMockito.mockStatic(ScreenConfig.class);
        ScreenConfig screenConfig = mock(ScreenConfig.class);
        when(ScreenConfig.getInstance()).thenReturn(screenConfig);
        when(mUtil.isPNetArchitecture()).thenReturn(true);
        Whitebox.setInternalState(comfortShortcutEventHandler,"mUtil",mUtil);
        when(mComfortSeatServiceManager
                .getHeatedSeatLevel(anyInt())).thenReturn(1);
        Whitebox.setInternalState(comfortShortcutEventHandler,"mComfortSeatServiceManager",mComfortSeatServiceManager);
        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("sendPsgHeatedSeatRequest");
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler);

    }

    /**
     * @brief Method to test sendDrvHeatedSeatRequest
     */

    @Test
    public void test_sendDrvHeatedSeatRequest_if() throws Exception{
        PowerMockito.mockStatic(ScreenConfig.class);
        ScreenConfig screenConfig = mock(ScreenConfig.class);
        when(ScreenConfig.getInstance()).thenReturn(screenConfig);
        when(screenConfig.isBevVehicle()).thenReturn(true);
        when(mComfortSeatServiceManager
                .getHeatedSeatLevel(anyInt())).thenReturn(1);
        Whitebox.setInternalState(comfortShortcutEventHandler,"mComfortSeatServiceManager",mComfortSeatServiceManager);
        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("sendDrvHeatedSeatRequest");
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler);

    }

    @Test
    public void test_sendDrvHeatedSeatRequest_elseIf() throws Exception{
        PowerMockito.mockStatic(ScreenConfig.class);
        ScreenConfig screenConfig = mock(ScreenConfig.class);
        when(ScreenConfig.getInstance()).thenReturn(screenConfig);
        when(screenConfig.isGChreokeeVehicle()).thenReturn(true);
        when(mComfortSeatServiceManager
                .getHeatedSeatLevel(anyInt())).thenReturn(1);
        Whitebox.setInternalState(comfortShortcutEventHandler,"mComfortSeatServiceManager",mComfortSeatServiceManager);
        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("sendDrvHeatedSeatRequest");
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler);

    }


    @Test
    public void test_sendDrvHeatedSeatRequest_else() throws Exception{
        PowerMockito.mockStatic(ScreenConfig.class);
        ScreenConfig screenConfig = mock(ScreenConfig.class);
        when(ScreenConfig.getInstance()).thenReturn(screenConfig);
        when(mUtil.isPNetArchitecture()).thenReturn(true);
        Whitebox.setInternalState(comfortShortcutEventHandler,"mUtil",mUtil);
        when(mComfortSeatServiceManager
                .getHeatedSeatLevel(anyInt())).thenReturn(1);
        Whitebox.setInternalState(comfortShortcutEventHandler,"mComfortSeatServiceManager",mComfortSeatServiceManager);
        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("sendDrvHeatedSeatRequest");
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler);

    }
    /**
     * @brief Method to test sendDrvVentedSeatRequest
     */
    @Test
    public void test_sendDrvVentedSeatRequest_If() throws Exception{
        PowerMockito.mockStatic(ScreenConfig.class);
        ScreenConfig screenConfig = mock(ScreenConfig.class);
        when(ScreenConfig.getInstance()).thenReturn(screenConfig);
        when(screenConfig.isGChreokeeVehicle()).thenReturn(true);
        when(mComfortSeatServiceManager
                .getHeatedSeatLevel(anyInt())).thenReturn(1);
        Whitebox.setInternalState(comfortShortcutEventHandler,"mComfortSeatServiceManager",mComfortSeatServiceManager);
        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("sendDrvVentedSeatRequest");
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler);

    }


    @Test
    public void test_sendDrvVentedSeatRequest_elseif() throws Exception{
        PowerMockito.mockStatic(ScreenConfig.class);
        ScreenConfig screenConfig = mock(ScreenConfig.class);
        when(ScreenConfig.getInstance()).thenReturn(screenConfig);
        when(mUtil.isPNetArchitecture()).thenReturn(true);
        Whitebox.setInternalState(comfortShortcutEventHandler,"mUtil",mUtil);
        when(mComfortSeatServiceManager
                .getHeatedSeatLevel(anyInt())).thenReturn(1);
        Whitebox.setInternalState(comfortShortcutEventHandler,"mComfortSeatServiceManager",mComfortSeatServiceManager);
        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("sendDrvVentedSeatRequest");
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler);

    }
    @Test
    public void test_sendDrvVentedSeatRequest_else() throws Exception{
        PowerMockito.mockStatic(ScreenConfig.class);
        ScreenConfig screenConfig = mock(ScreenConfig.class);
        when(ScreenConfig.getInstance()).thenReturn(screenConfig);
//        when(mUtil.isPNetArchitecture()).thenReturn(true);
//        Whitebox.setInternalState(comfortShortcutEventHandler,"mUtil",mUtil);
//        when(mComfortSeatServiceManager
//                .getHeatedSeatLevel(anyInt())).thenReturn(1);
        Whitebox.setInternalState(comfortShortcutEventHandler,"mComfortSeatServiceManager",mComfortSeatServiceManager);
        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("sendDrvVentedSeatRequest");
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler);

    }
    /**
     * @brief Method to test sendPsgVentedSeatRequest
     */
    @Test
    public void test_sendPsgVentedSeatRequest_If() throws Exception{
        PowerMockito.mockStatic(ScreenConfig.class);
        ScreenConfig screenConfig = mock(ScreenConfig.class);
        when(ScreenConfig.getInstance()).thenReturn(screenConfig);
        when(screenConfig.isGChreokeeVehicle()).thenReturn(true);
        when(mComfortSeatServiceManager
                .getHeatedSeatLevel(anyInt())).thenReturn(1);
        Whitebox.setInternalState(comfortShortcutEventHandler,"mComfortSeatServiceManager",mComfortSeatServiceManager);
        Method method = comfortShortcutEventHandler.getClass().getDeclaredMethod("sendPsgVentedSeatRequest");
        method.setAccessible(true);
        method.invoke(comfortShortcutEventHandler);

    }



}