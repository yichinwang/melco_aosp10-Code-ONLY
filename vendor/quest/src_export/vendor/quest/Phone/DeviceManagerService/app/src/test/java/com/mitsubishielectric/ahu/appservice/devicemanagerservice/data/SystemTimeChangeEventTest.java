package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import static org.mockito.ArgumentMatchers.anyInt;

import android.app.Application;
import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RuntimeEnvironment;

import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

import java.lang.reflect.Field;
import java.util.Collections;

/**
 * @brief This class is for JUNIT testcases of SystemTimeChangeEventT
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, ISystemTimeChangeEventListener.class})
public class SystemTimeChangeEventTest {

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of context
     */
    @Mock
    Context context;

    /**
     * Instance of ISystemTimeChangeEventListener
     */
    @Mock
    ISystemTimeChangeEventListener sSystemTimeChangeEventListener;

    @InjectMocks
    SystemTimeChangeEvent msystemTimeChangeEvent;

    @Before
    public void setup() throws NoSuchFieldException, IllegalAccessException {
        MockitoAnnotations.initMocks(this);
        mock(LogUtility.class);

        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
//        Application application = RuntimeEnvironment.application;
//        when(context.getApplicationContext()).thenReturn(context);        //        suppress(constructor(SystemTimeChangeEvent.class));
        msystemTimeChangeEvent = new SystemTimeChangeEvent(sSystemTimeChangeEventListener);
        Field field = msystemTimeChangeEvent.getClass().getDeclaredField("sSystemTimeChangeEventListener");
        field.setAccessible(true);
        field.set(sSystemTimeChangeEventListener, sSystemTimeChangeEventListener);

        Field field1 = msystemTimeChangeEvent.getClass().getDeclaredField("sLogUtility");
        field1.setAccessible(true);
        field1.set(msystemTimeChangeEvent, mLogUtility);

    }


    /**
     * @brief Test case for Default constructor
     */
    @Test
    public void test_defaultConstructor() {
        new SystemTimeChangeEvent();
    }

    /**
     * @brief Test case for onReceive NullParams
     */
    @Test
    public void test_onReceive_NullParams() {
        msystemTimeChangeEvent.onReceive(null, null);
    }

    /**
     * @brief Test case for onReceive
     */
    @Test
    public void test_onReceive() {
        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn(DeviceServiceConstants.ACTION_TIME_SET);
        msystemTimeChangeEvent.onReceive(mock(Context.class), intent);
    }

    /**
     * @brief Test case for onReceive else case
     */
    @Test
    public void test_onReceive_else() {
        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("ACTION_TIME_SET");
        msystemTimeChangeEvent.onReceive(mock(Context.class), intent);
    }

}
