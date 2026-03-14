package com.mitsubishielectric.ahu.app.vehicle;

import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.mitsubishielectric.ahu.hmi.common.utils.Utils;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.TripBWidgetPresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;

@RunWith(RobolectricTestRunner.class)
@PrepareForTest({TripBWidgetFragment.class, BaseActivity.class, ScreenResolution.class,
        Fragment.class, FragmentTransaction.class, LogUtility.class, Utils.class,
        com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment.class})
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
public class TripBWidgetFragmentTest {
    @Mock
    LogUtility mLoggerInstance;
    /**
     * Variable to store mock object of Context
     */
    @Mock
    Context mContext;
    @InjectMocks
    TripBWidgetFragment tripBWidgetFragment;

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in Util class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = tripBWidgetFragment.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(tripBWidgetFragment, value);
    }

    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = tripBWidgetFragment.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        Application mApplication = RuntimeEnvironment.application;
        mContext = mApplication.getApplicationContext();
        tripBWidgetFragment = new TripBWidgetFragment();
        setPrivateField("mLoggerInstance",mLoggerInstance);

    }

    @Test
    public void testOnCreateView() throws Exception {
        Class mTripBWidgetFragment = TripBWidgetFragment.class;
        Method method = mTripBWidgetFragment.getDeclaredMethod("onCreateView", LayoutInflater.class, ViewGroup.class);
        method.setAccessible(true);
    }

    @Test
    public void testOnResume() throws Exception {
        tripBWidgetFragment.onResume();
    }

    @Test
    public void testAddBaseFragment() throws Exception {
        Class mTripBWidgetFragment = TripBWidgetFragment.class;
        Method method = mTripBWidgetFragment.getDeclaredMethod("addBaseFragment");
        method.setAccessible(true);    }

    @Test
    public void testOnFullScreenMode() throws Exception {
        Class mTripBWidgetFragment = TripBWidgetFragment.class;
        Method method = mTripBWidgetFragment.getDeclaredMethod("onFullScreenMode");
        method.setAccessible(true);    }

    @Test
    public void testIsFullScreenSupported() throws Exception {
        boolean result = tripBWidgetFragment.isFullScreenSupported();
        Assert.assertEquals(true, result);
    }

    @Test
    public void testOnAttach() throws Exception {
        tripBWidgetFragment.onAttach(null);
    }

    @Test
    public void testOnRootViewUpdate() throws Exception {
        tripBWidgetFragment.onRootViewUpdate();
    }

}

