/**
 * @file ExternalInputKeyServiceHandlerTest.java
 * @brief Test class for ExternalInputKeyServiceHandler.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Shimly Ramesh
 */
package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.externalinputkey;

import android.content.Context;
import android.os.Handler;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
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

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_FORTEEN;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ONE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_TWO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ZERO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.INVALID_DATA_VALUE;

/**
 * @brief Junit Test class for ExternalInputKeyEventListener.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ExternalInputKeyEventListener.class, LogUtility.class})
public class ExternalInputKeysEventListenerTest {
    /**
     * Instance of Context
     */
    @Mock
    Context mContext;

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of EAvailabilityType
     */
    EAvailabilityType eAvailabilityType;

    /**
     * Instance of ExternalInputKeyEventListener
     */
    @InjectMocks
    private ExternalInputKeyEventListener externalInputKeyEventListener;
    /**
     * Instance of Handler
     */
    @Mock
    Handler mExternalInputKeyHandler;
    /**
     * Instance of ExternalInputKeyServiceManager
     */
    @Mock
    ExternalInputKeyServiceManager mExtInputKeyServiceManager;

    /**
     * @brief Method to set up the instances
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
    }


    /**
     * @brief Method to test externalInputKeyEventListener
     */
    @Test
    public void testexternalInputKeyEventListener() throws Exception {
        externalInputKeyEventListener.getInfotainmentServiceListener();
    }

    /**
     * @brief Method to test getIsStateChangeListener
     */
    @Test
    public void testgetIsStateChangeListener() throws Exception {
        externalInputKeyEventListener.getIsStateChangeListener();
    }

    /**
     * @brief Method to test getIsWindowChangeListener
     */
    @Test
    public void testgetIsWindowChangeListener() throws Exception {
        externalInputKeyEventListener.getIsWindowChangeListener();
    }

    /**
     * @brief Method to test getExternalInputKeyServiceListener
     */
    @Test
    public void testgetExternalInputKeyServiceListener() throws Exception {
        externalInputKeyEventListener.getExternalInputKeyServiceListener();
    }


    /**
     * @brief Method to test mAvailabilityChangeListener
     */
    @Test
    public void test_mAvailabilityChangeListener() throws Exception {
        Field privateField = externalInputKeyEventListener.getClass().getDeclaredField("mAvailabilityChangeListener");
        privateField.setAccessible(true);
        Object object = privateField.get(externalInputKeyEventListener);
        Method method = object.getClass().getDeclaredMethod("onAvailabilityChange", EAvailabilityType.class, boolean.class);
        method.setAccessible(true);
        method.invoke(object, EAvailabilityType.ScreenOnOff, false);
    }


    /**
     * @brief Method to test mAvailabilityChangeListener true
     */
    @Test
    public void test_mAvailabilityChangeListenertrue() throws Exception {
        Field privateField = externalInputKeyEventListener.getClass().getDeclaredField("mAvailabilityChangeListener");
        privateField.setAccessible(true);
        Object object = privateField.get(externalInputKeyEventListener);
        Method method = object.getClass().getDeclaredMethod("onAvailabilityChange", EAvailabilityType.class, boolean.class);
        method.setAccessible(true);
        method.invoke(object, EAvailabilityType.ScreenOnOff, true);
    }

    /**
     * @brief Method to test mExternalInputKeyServiceListener
     */
    @Test
    public void testmExternalInputKeyServiceListener() throws Exception {
        Field privateField = externalInputKeyEventListener.getClass().getDeclaredField("mExternalInputKeyServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(externalInputKeyEventListener);

        Method method = object.getClass().getDeclaredMethod("onKeyShortPressCB", int.class);
        method.setAccessible(true);
        method.invoke(object, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test onKeyCB
     */
    @Test
    public void testonKeyCB() throws Exception {
        Field privateField = externalInputKeyEventListener.getClass().getDeclaredField("mExternalInputKeyServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(externalInputKeyEventListener);
        Method method = object.getClass().getDeclaredMethod("onKeyCB", int.class,int.class,int.class);
        method.setAccessible(true);
        method.invoke(object, DATA_VALUE_ZERO,DATA_VALUE_ZERO,DATA_VALUE_ZERO);
    }
    /**
     * @brief Method to test onKeyCB
     */
    @Test
    public void testonKeyCBtwo() throws Exception {
        Field privateField = externalInputKeyEventListener.getClass().getDeclaredField("mExternalInputKeyServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(externalInputKeyEventListener);
        Method method = object.getClass().getDeclaredMethod("onKeyCB", int.class,int.class,int.class);
        method.setAccessible(true);
        method.invoke(object, DATA_VALUE_TWO,DATA_VALUE_ZERO,DATA_VALUE_ZERO);
    }

    /**
     * @brief Method to test onKeyCB
     */
    @Test
    public void testonKeyCBforteen() throws Exception {
        Field privateField = externalInputKeyEventListener.getClass().getDeclaredField("mExternalInputKeyServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(externalInputKeyEventListener);
        Method method = object.getClass().getDeclaredMethod("onKeyCB", int.class,int.class,int.class);
        method.setAccessible(true);
        method.invoke(object, DATA_VALUE_FORTEEN,DATA_VALUE_ZERO,DATA_VALUE_ZERO);
    }

    /**
     * @brief Method to test onKeyCB default
     */
    @Test
    public void testonKeyCB_default() throws Exception {
        Field privateField = externalInputKeyEventListener.getClass().getDeclaredField("mExternalInputKeyServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(externalInputKeyEventListener);
        Method method = object.getClass().getDeclaredMethod("onKeyCB", int.class,int.class,int.class);
        method.setAccessible(true);
        method.invoke(object, DATA_VALUE_ONE,DATA_VALUE_ZERO,DATA_VALUE_ZERO);
    }

    /**
     * @brief Method to test onKeyLongPressCB default
     */
    @Test
    public void test_onKeyLongPressCB_default() throws Exception {
        Field privateField = externalInputKeyEventListener.getClass().getDeclaredField("mExternalInputKeyServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(externalInputKeyEventListener);
        Method method = object.getClass().getDeclaredMethod("onKeyLongPressCB", int.class);
        method.setAccessible(true);
        method.invoke(object, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test handleTuneKnobScrollEvent
     */
    @Test
    public void test_handleTuneKnobScrollEvent() throws Exception {
        Field privateField = externalInputKeyEventListener.getClass().getDeclaredField("mExternalInputKeyServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(externalInputKeyEventListener);
        Method method = object.getClass().getDeclaredMethod("handleTuneKnobScrollEvent", int.class);
        method.setAccessible(true);
        method.invoke(object, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test handleTuneKnobScrollEvent invalid
     */
    @Test
    public void test_handleTuneKnobScrollEventinvalid() throws Exception {
        Field privateField = externalInputKeyEventListener.getClass().getDeclaredField("mExternalInputKeyServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(externalInputKeyEventListener);
        Method method = object.getClass().getDeclaredMethod("handleTuneKnobScrollEvent", int.class);
        method.setAccessible(true);
        method.invoke(object, INVALID_DATA_VALUE);
    }

    /**
     * @brief Method to test handleTuneKnobBrowseEnterEvent
     */
    @Test
    public void test_handleTuneKnobBrowseEnterEvent() throws Exception {
        Field privateField = externalInputKeyEventListener.getClass().getDeclaredField("mExternalInputKeyServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(externalInputKeyEventListener);
        Method method = object.getClass().getDeclaredMethod("handleTuneKnobBrowseEnterEvent", int.class);
        method.setAccessible(true);
        method.invoke(object, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test handleTuneKnobBrowseEnterEvent
     */
    @Test
    public void test_handleBackButtonEvent() throws Exception {
        Field privateField = externalInputKeyEventListener.getClass().getDeclaredField("mExternalInputKeyServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(externalInputKeyEventListener);
        Method method = object.getClass().getDeclaredMethod("handleBackButtonEvent", int.class);
        method.setAccessible(true);
        method.invoke(object, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test showHmi
     */
    @Test
    public void test_showHmi() throws Exception {
        Field privateField = externalInputKeyEventListener.getClass().getDeclaredField("mIsWindowChangeListener");
        privateField.setAccessible(true);
        Object object = privateField.get(externalInputKeyEventListener);
        Method method = object.getClass().getDeclaredMethod("showHmi", long.class);
        method.setAccessible(true);
        method.invoke(object, DATA_VALUE_ONE);
    }

    /**
     * @brief Method to test showHmi else
     */
    @Test
    public void test_showHmielse() throws Exception {
        Field privateField = externalInputKeyEventListener.getClass().getDeclaredField("mIsWindowChangeListener");
        privateField.setAccessible(true);
        Object object = privateField.get(externalInputKeyEventListener);
        Method method = object.getClass().getDeclaredMethod("showHmi", long.class);
        method.setAccessible(true);
        method.invoke(object, DATA_VALUE_ZERO);
    }

    /**
     * @brief Method to test onISStateChange
     */
    @Test
    public void test_onISStateChange() throws Exception {
        Field privateField = externalInputKeyEventListener.getClass().getDeclaredField("mIsStateChangeListener");
        privateField.setAccessible(true);
        Object object = privateField.get(externalInputKeyEventListener);
        Method method = object.getClass().getDeclaredMethod("onISStateChange", EISState.class);
        method.setAccessible(true);
        method.invoke(object, EISState.CameraRear);
    }

    /**
     * @brief Method to test onISStateChange
     */
    @Test
    public void test_onISStateChangeelse() throws Exception {
        Field privateField = externalInputKeyEventListener.getClass().getDeclaredField("mIsStateChangeListener");
        privateField.setAccessible(true);
        Object object = privateField.get(externalInputKeyEventListener);
        Method method = object.getClass().getDeclaredMethod("onISStateChange", EISState.class);
        method.setAccessible(true);
        method.invoke(object, EISState.Splash);
    }

    /**
     * @brief Method to test onISStateChange mRvcState
     */
    @Test
    public void test_onISStateChangemRvcState() throws Exception {

        Field fieldContext = externalInputKeyEventListener.getClass().getDeclaredField("mRvcState");
        fieldContext.setAccessible(true);
        fieldContext.set(externalInputKeyEventListener, true);

        Field privateField = externalInputKeyEventListener.getClass().getDeclaredField("mIsStateChangeListener");
        privateField.setAccessible(true);
        Object object = privateField.get(externalInputKeyEventListener);
        Method method = object.getClass().getDeclaredMethod("onISStateChange", EISState.class);
        method.setAccessible(true);
        method.invoke(object, EISState.Splash);
    }

    /**
     * @brief Method to test onISStateChange mExtInputKeyServiceManager null
     */
    @Test
    public void test_onISStateChangenull() throws Exception {

        Field fieldContext = externalInputKeyEventListener.getClass().getDeclaredField("mExtInputKeyServiceManager");
        fieldContext.setAccessible(true);
        fieldContext.set(externalInputKeyEventListener, null);

        Field privateField = externalInputKeyEventListener.getClass().getDeclaredField("mIsStateChangeListener");
        privateField.setAccessible(true);
        Object object = privateField.get(externalInputKeyEventListener);
        Method method = object.getClass().getDeclaredMethod("onISStateChange", EISState.class);
        method.setAccessible(true);
        method.invoke(object, EISState.Splash);
    }

    /**
     * @brief Method to test mAvailabilityChangeListener null
     */
    @Test
    public void test_mAvailabilityChangeListenernull() throws Exception {
        Field fieldContext = externalInputKeyEventListener.getClass().getDeclaredField("mExtInputKeyServiceManager");
        fieldContext.setAccessible(true);
        fieldContext.set(externalInputKeyEventListener, null);

        Field privateField = externalInputKeyEventListener.getClass().getDeclaredField("mAvailabilityChangeListener");
        privateField.setAccessible(true);
        Object object = privateField.get(externalInputKeyEventListener);
        Method method = object.getClass().getDeclaredMethod("onAvailabilityChange", EAvailabilityType.class, boolean.class);
        method.setAccessible(true);
        method.invoke(object, EAvailabilityType.ScreenOnOff, true);
    }
}
