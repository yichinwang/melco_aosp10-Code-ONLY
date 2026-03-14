package com.mitsubishielectric.ahu.app.vehicle;

import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.InflateException;
import android.view.LayoutInflater;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import com.mitsubishielectric.ahu.hmi.common.utils.Utils;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;

import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(RobolectricTestRunner.class)
@PrepareForTest({TirePressureMonitorActivity.class, BaseActivity.class, ScreenResolution.class,
        Fragment.class, LogUtility.class, Utils.class, LayoutInflater.class})
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
public class VehicleMainActivityTest {
    @Mock
    LogUtility mLoggerInstance;
    @Mock
    LinearLayout mVehicleActivityRoot;
    @Mock
    BroadcastReceiver mThemeChangeReceiver;
    @Mock
    FrameLayout mRoot;
    @Mock
    Bundle mBundle;
    @Mock
    ArrayList<IRootUpdater> mCallbackList;
    /**
     * Variable to store mock object of Context
     */
    @Mock
    Context mContext;
    @Mock
    VehicleMainActivity vehicleMainActivity;

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in Util class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = vehicleMainActivity.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(vehicleMainActivity, value);
    }


    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = vehicleMainActivity.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(BaseActivity.class, new Class[0]));
        suppress(methodsDeclaredIn(BaseActivity.class));
        Application mApplication = RuntimeEnvironment.application;
        mContext = mApplication.getApplicationContext();
        vehicleMainActivity = Robolectric.buildActivity(VehicleMainActivity.class).get();
        setPrivateField("mVehicleActivityRoot",mVehicleActivityRoot);
        setPrivateField("mCallbackList",mCallbackList);
        setPrivateField("mLoggerInstance",mLoggerInstance);
        setPrivateField("mThemeChangeReceiver",mThemeChangeReceiver);
        setPrivateField("mRoot",mRoot);
    }

    /**
     * @brief Method to test getInstance method.
     */
    @Test
    public void test_getInstance() {
        vehicleMainActivity = new VehicleMainActivity();
        Assert.assertNotNull(vehicleMainActivity);
    }

    @Test
    public void testOnCreate() throws Exception, InflateException {
        vehicleMainActivity.onCreate(mBundle);
    }

    @Test
    public void testOnResume() throws Exception, IllegalStateException {
        Class mVehicleMainActivity = VehicleMainActivity.class;
        Method method = mVehicleMainActivity.getDeclaredMethod("onResume");
        method.setAccessible(true);

//        vehicleMainActivity.onResume();
    }

    @Test
    public void testOnNewIntent() throws Exception {
        Class mVehicleMainActivity = VehicleMainActivity.class;
        Method method = mVehicleMainActivity.getDeclaredMethod("onNewIntent", Intent.class);
        method.setAccessible(true);    }

    @Test
    public void testOnPause() throws Exception {
        Class mVehicleMainActivity = VehicleMainActivity.class;
        Method method = mVehicleMainActivity.getDeclaredMethod("onPause");
        method.setAccessible(true);    }

    @Test
    public void testOnStop() throws Exception {
        Class mVehicleMainActivity = VehicleMainActivity.class;
        Method method = mVehicleMainActivity.getDeclaredMethod("onStop");
        method.setAccessible(true);    }

    @Test
    public void testRegisterOverlayChangesReceiver() throws Exception {
        setPrivateMethod("registerOverlayChangesReceiver");
    }

    @Test
    public void testUnRegisterOverlayChangesReceiver() throws Exception {
        setPrivateMethod("unRegisterOverlayChangesReceiver");
    }

    @Test
    public void testStartRootUpdate() throws Exception {
        setPrivateMethod("startRootUpdate");
    }



    @Test
    public void testOnConfigurationChanged() throws Exception {
        Class mVehicleMainActivity = VehicleMainActivity.class;
        Method method = mVehicleMainActivity.getDeclaredMethod("onConfigurationChanged", Configuration.class);
        method.setAccessible(true);     }

    @Test
    public void testOnThemeChanged() throws Exception {
        Class mVehicleMainActivity = VehicleMainActivity.class;
        Method method = mVehicleMainActivity.getDeclaredMethod("onThemeChanged");
        method.setAccessible(true);     }

    @Test
    public void testOnDestroy() throws Exception {
        Class mVehicleMainActivity = VehicleMainActivity.class;
        Method method = mVehicleMainActivity.getDeclaredMethod("onDestroy");
        method.setAccessible(true);     }

    @Test
    public void testOnSaveInstanceState() throws Exception {
        Class mVehicleMainActivity = VehicleMainActivity.class;
        Method method = mVehicleMainActivity.getDeclaredMethod("onSaveInstanceState", Bundle.class);
        method.setAccessible(true);     }

    @Test
    public void testResetToMain() throws Exception {
        Class mVehicleMainActivity = VehicleMainActivity.class;
        Method method = mVehicleMainActivity.getDeclaredMethod("resetToMain");
        method.setAccessible(true);     }

    @Test
    public void testSetRootUpdater() throws Exception {
        Class mVehicleMainActivity = VehicleMainActivity.class;
        Method method = mVehicleMainActivity.getDeclaredMethod("setRootUpdater", IRootUpdater.class);
        method.setAccessible(true);     }

    @Test
    public void testGetScreenSize() throws Exception {
        Class mVehicleMainActivity = VehicleMainActivity.class;
        Method method = mVehicleMainActivity.getDeclaredMethod("getScreenSize");
        method.setAccessible(true);     }

    @Test
    public void testOnWindowFocusChanged() throws Exception {
        Class mVehicleMainActivity = VehicleMainActivity.class;
        Method method = mVehicleMainActivity.getDeclaredMethod("onWindowFocusChanged", boolean.class);
        method.setAccessible(true);     }

    @Test
    public void testShowHideMultiPager() throws Exception {
        Class mVehicleMainActivity = VehicleMainActivity.class;
        Method method = mVehicleMainActivity.getDeclaredMethod("showHideMultiPager", boolean.class);
        method.setAccessible(true);     }
}

