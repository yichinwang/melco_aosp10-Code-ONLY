package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.controlinterfacehandler;

import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.FtHvacIcsStatResponseStructure;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortControlInterface;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ControlInterfaceProvider.class,IComfortControlInterface.class})
public class ControlInterfaceProviderTest {

    @Mock
    ControlInterfaceProvider mControlInterfaceProvider;

    @Mock
    IComfortControlInterface API_INTERFACE;


    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ControlInterfaceProvider.class);

        mControlInterfaceProvider=ControlInterfaceProvider.getInstance();
    }


    @Test
    public void test_getInterface(){
       // mControlInterfaceProvider = new ControlInterfaceProvider();
        mControlInterfaceProvider.getInterface();
    }

    /**
     * @brief Method to test  getControlItemStatus
     */

   /* @Test
    public void test_getControlItemStatus(){

    }*/
    /**
     * @brief Method to test  setComfortControlListener
     */
/*
    @Test
    public void test_ControlInterfaceProvider(){
        Assert.assertNotNull(mControlInterfaceProvider);

    }*/

    @Test
    public void test_setControlItemStatus() throws Exception{
        Field field = mControlInterfaceProvider.getClass().getDeclaredField("API_INTERFACE");
        field.setAccessible(true);
        Object object = field.get(mControlInterfaceProvider);
        Method method = object.getClass().getDeclaredMethod("setControlItemStatus", int.class,int.class);
        method.setAccessible(true);
        method.invoke(object,1,1);
    }

}