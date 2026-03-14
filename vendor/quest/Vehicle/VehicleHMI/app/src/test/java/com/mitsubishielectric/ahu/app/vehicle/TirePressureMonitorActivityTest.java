package com.mitsubishielectric.ahu.app.vehicle;

import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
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
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;

import static org.junit.Assert.*;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(PowerMockRunner.class)
@PrepareForTest({TirePressureMonitorActivity.class, ScreenResolution.class,LogUtility.class})
public class TirePressureMonitorActivityTest {
    /**
     * Variable to store TirePressureMonitorActivity
     */
    @InjectMocks
    TirePressureMonitorActivity mTirePressureMonitorActivity;
    /**
     * Variable to store mock object of ScreenResolution
     */
    @Mock
    ScreenResolution mScreenResolution;
    /**
     * Variable to store mock object of Context
     */
    @Mock
    Context mContext;
    /**
     * Variable to store mock object of IRootUpdater
     */
    @Mock
    IRootUpdater mIRootUpdater;
    /**
     * Variable to store mock object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;
    /**
     * Variable to store mock object of ArrayList
     */
    @Mock
    ArrayList<IRootUpdater> mCallbackList = new ArrayList<>();
    /**
     * Variable to store mock object of BroadcastReceiver
     */
    @Mock
    private BroadcastReceiver mThemeChangeReceiver;

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in Util class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mTirePressureMonitorActivity.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mTirePressureMonitorActivity, value);
    }


    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mTirePressureMonitorActivity.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        Application mApplication = RuntimeEnvironment.application;
        PowerMockito.mockStatic(LogUtility.class);
        mTirePressureMonitorActivity = new TirePressureMonitorActivity();
        setPrivateField("mCallbackList",mCallbackList);
        setPrivateField("mLoggerInstance",mLoggerInstance);

    }
    /**
     * @brief Method to test getInstance method.
     */
    @Test
    public void test_getInstance() {
        TirePressureMonitorActivity  result = new TirePressureMonitorActivity();
        Assert.assertNotNull(result);
    }
    /**
     * @brief Method to test getScreenSize method.
     */
    @Test
    public void test_getScreenSize_Context() {
        mTirePressureMonitorActivity.getScreenSize(mContext);
    }
    /**
     * @brief Method to test setRootUpdater method.
     */
    @Test
    public void test_setRootUpdater() throws Exception {
        mTirePressureMonitorActivity.setRootUpdater(mIRootUpdater);
    }

    /**
     * @brief Method to test registerOverlayChangesReceiver method.
     */
    @Test
    public void test_registerOverlayChangesReceiver() throws Exception {
        setPrivateMethod("registerOverlayChangesReceiver").invoke(mTirePressureMonitorActivity);
    }

    /**
     * @brief Method to test removeRootUpdater method.
     */
    @Test
    public void test_removeRootUpdater() throws Exception {
        mTirePressureMonitorActivity.removeRootUpdater(mIRootUpdater);
    }

    /**
     * @brief Method to test getScreenSize method.
     */
    @Test
    public void test_getScreenSize() throws Exception {
        when(mScreenResolution.getScreenSize()).thenReturn(3);
        mTirePressureMonitorActivity.getScreenSize();
    }
}