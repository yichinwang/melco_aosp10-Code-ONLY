package com.mitsubishielectric.ahu.app.vehicle.domain.model.settings;

import android.app.TaskStackListener;
import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.ControlListItem;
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

import java.lang.reflect.Method;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ScreenManager.class, ExternalInputKeyServiceInterfaceManager.class})
public class ScreenManagerTest {


    ScreenManager screenManager;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        screenManager=ScreenManager.getInstance();
    }

    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = screenManager.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }

    @Test
    public void testInit() {
        Context context = Mockito.mock(Context.class);
        screenManager.init(context);
    }

    @Test
    public void testGetTopActivityName() throws Exception {
        String result = screenManager.getTopActivityName();
        Assert.assertEquals("replaceMeWithExpectedResult", result);
    }

//    @Test
//    public void testupdateForegroundActivity() throws Exception {
//     setPrivateMethod("updateForegroundActivity",String.class).invoke(screenManager,"");
//    }
//    @Test
//    public void testScreenManager() throws Exception {
//        setPrivateMethod("ScreenManager")
//            .invoke(screenManager);
//
//    }


}

