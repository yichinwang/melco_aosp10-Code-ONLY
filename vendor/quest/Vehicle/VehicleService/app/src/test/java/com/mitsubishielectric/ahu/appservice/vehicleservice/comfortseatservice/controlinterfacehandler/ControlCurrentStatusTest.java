package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.controlinterfacehandler;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.IClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.VehicleControlServiceManager;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ControlItem;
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

import static org.mockito.Mockito.*;
@RunWith(PowerMockRunner.class)
@PrepareForTest({ComfortSeatServiceManager.class,VehicleControlServiceManager.class, ClimatePopupUtil.class})

public class ControlCurrentStatusTest {

    IControlCurrentStatus sControlCurrentStatus;
    @Mock
    ComfortSeatServiceManager mComfortManager;
    @Mock
    VehicleControlServiceManager mVehicleControlManager;
    @Mock
    LogUtility mLogUtility;
    @Mock
    IClimatePopupUtil mClimatePopupUtil;

    ControlCurrentStatus controlCurrentStatus;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ComfortSeatServiceManager.class);

        when(ComfortSeatServiceManager.getInstance()).thenReturn(mComfortManager);

        PowerMockito.mockStatic(ClimatePopupUtil.class);
        PowerMockito.mockStatic(VehicleControlServiceManager.class);
        when(ClimatePopupUtil.getInstance()).thenReturn(mClimatePopupUtil);
        when(VehicleControlServiceManager.getInstance()).thenReturn(mVehicleControlManager);
        sControlCurrentStatus=ControlCurrentStatus.getInstance();

        Field sNHandler=sControlCurrentStatus.getClass().getDeclaredField("sControlCurrentStatus");

        sNHandler.setAccessible(true);

        controlCurrentStatus= (ControlCurrentStatus)sNHandler.get(sControlCurrentStatus);

    }

    @Test
    public void testGetInstance() throws Exception {

        IControlCurrentStatus result = ControlCurrentStatus.getInstance();
        Assert.assertNotNull( result);
    }

    @Test
    public void testGetControlItemDetails() throws Exception {
        when(mComfortManager.getHeatedSeatStatus(anyInt())).thenReturn(0);
        when(mComfortManager.getVentedSeatStatus(anyInt())).thenReturn(0);
        when(mComfortManager.getHeatedSteeringStatus()).thenReturn(0);
        when(mComfortManager.getSeatDriverSide()).thenReturn(0);
        when(mComfortManager.getHeatedSeatLevel(anyInt())).thenReturn(0);
        when(mComfortManager.getVentedSeatLevel(anyInt())).thenReturn(0);
        when(mComfortManager.getHeatedSteeringWheelLevel()).thenReturn(0);
        when(mVehicleControlManager.getEcMirrorStatus()).thenReturn(0);
        when(mClimatePopupUtil.getDrvHeatedSeatConstant()).thenReturn(0);
        when(mClimatePopupUtil.getDrvVentedSeatConstant()).thenReturn(0);
        when(mClimatePopupUtil.getPsgHeatedSeatConstant()).thenReturn(0);
        when(mClimatePopupUtil.getPsgVentedSeatConstant()).thenReturn(0);
        when(mClimatePopupUtil.getDriverHeatedSeatErrorConstant()).thenReturn(0);
        when(mClimatePopupUtil.getDriverVentedSeatErrorConstant()).thenReturn(0);
        when(mClimatePopupUtil.getPassengerHeatedSeatErrorConstant()).thenReturn(0);
        when(mClimatePopupUtil.getPassengerVentedSeatErrorConstant()).thenReturn(0);

        for(int i=0;i<10;i++) {
            try {
                ControlItem result = controlCurrentStatus.getControlItemDetails(i);
            }
            catch (Exception ex){

            }
        }

    }
}
