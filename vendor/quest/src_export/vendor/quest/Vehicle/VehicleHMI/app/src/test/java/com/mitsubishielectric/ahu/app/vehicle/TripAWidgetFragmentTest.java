package com.mitsubishielectric.ahu.app.vehicle;

import android.content.Context;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.app.vehicle.domain.model.widget.TripServiceInterfaceManager;
import com.mitsubishielectric.ahu.hmi.common.utils.Utils;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;


import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(PowerMockRunner.class)
@PrepareForTest({TripAWidgetFragment.class, BaseActivity.class, ScreenResolution.class,
        Fragment.class, FragmentTransaction.class, LogUtility.class, Utils.class,
        com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment.class,
        TripServiceInterfaceManager.class})
public class TripAWidgetFragmentTest {

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLoggerInstance;
    /**
     * Variable to store mock object of Context
     */
    @Mock
    Context mContext;

    /**
     * Instance of TripAWidgetFragment.
     */
    @Mock
    TripAWidgetFragment mTripAWidgetFragment;

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in Util class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mTripAWidgetFragment.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mTripAWidgetFragment, value);
    }


    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mTripAWidgetFragment.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief: Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(TripServiceInterfaceManager.class));
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation -> mLoggerInstance);
        mTripAWidgetFragment = new TripAWidgetFragment();
    }

    @Test
    public void test_onCreateView() throws Exception {
        Class mTripAWidgetFragment = TripAWidgetFragment.class;
        Method method = mTripAWidgetFragment.getDeclaredMethod("onCreateView", LayoutInflater.class, ViewGroup.class);
        method.setAccessible(true);
    }

    @Test
    public void test_onResume() throws Exception {
        mTripAWidgetFragment.onResume();
    }

    @Test
    public void test_addBaseFragment() throws Exception {
        Class mTripAWidgetFragment = TripAWidgetFragment.class;
        Method method = mTripAWidgetFragment.getDeclaredMethod("addBaseFragment");
        method.setAccessible(true);    }

    @Test
    public void test_onFullScreenModee() throws Exception {
        Class mTripAWidgetFragment = TripAWidgetFragment.class;
        Method method = mTripAWidgetFragment.getDeclaredMethod("onFullScreenMode");
        method.setAccessible(true);    }

    @Test
    public void test_isFullScreenSupported() throws Exception {
        Class mTripAWidgetFragment = TripAWidgetFragment.class;
        Method method = mTripAWidgetFragment.getDeclaredMethod("isFullScreenSupported");
        method.setAccessible(true);
    }

    /**
     * @brief Method to test onAttach method.
     */
    @Test
    public void test_onAttach() throws Exception {
        mTripAWidgetFragment.onAttach(null);
    }

    /**
     * @brief Method to test onRootViewUpdate method.
     */
    @Test
    public void test_onRootViewUpdate() throws Exception {
        Class mTripAWidgetFragment = TripAWidgetFragment.class;
        Method method = mTripAWidgetFragment.getDeclaredMethod("onRootViewUpdate");
        method.setAccessible(true);    }

}

