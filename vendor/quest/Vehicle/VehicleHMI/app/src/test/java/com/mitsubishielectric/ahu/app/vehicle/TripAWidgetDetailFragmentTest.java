package com.mitsubishielectric.ahu.app.vehicle;

import android.content.Context;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.widget.TripAWidgetDetailsModel;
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
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(PowerMockRunner.class)
@PrepareForTest({TripAWidgetDetailFragment.class, BaseActivity.class, ScreenResolution.class,
        Fragment.class, FragmentTransaction.class, LogUtility.class, Utils.class,
        com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment.class,
        TripServiceInterfaceManager.class, VsmServiceInterfaceManager.class,
        TripAWidgetDetailsModel.class, SystemSettingsInterfaceManager.class})
public class TripAWidgetDetailFragmentTest {
    @Mock
    LogUtility mLoggerInstance;
    @Mock
    ScreenResolution mScreenResolution;
    /**
     * Variable to store mock object of Context
     */
    @Mock
    Context mContext;
    @Mock
    TripAWidgetDetailFragment mTripAWidgetDetailFragment;


    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in Util class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mTripAWidgetDetailFragment.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mTripAWidgetDetailFragment, value);
    }


    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mTripAWidgetDetailFragment.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(TripServiceInterfaceManager.class));
        suppress(constructor(VsmServiceInterfaceManager.class));
        suppress(constructor(TripAWidgetDetailsModel.class));
        suppress(constructor(SystemSettingsInterfaceManager.class));
        PowerMockito.mockStatic(LogUtility.class);
        mTripAWidgetDetailFragment = new TripAWidgetDetailFragment();
        setPrivateField("mLoggerInstance",mLoggerInstance);

    }

    /**
     * @brief Method to test getInstance method.
     */
    @Test
    public void test_getInstance() {
        mTripAWidgetDetailFragment = new TripAWidgetDetailFragment();
        Assert.assertNotNull(mTripAWidgetDetailFragment);
    }


    @Test
    public void testOnCreateView() throws Exception {
        Class mTripAWidgetDetailFragment = TripAWidgetDetailFragment.class;
        Method method = mTripAWidgetDetailFragment.getDeclaredMethod("onCreateView", LayoutInflater.class, ViewGroup.class);
        method.setAccessible(true);
    }

    @Test
    public void testOnDestroyView() throws Exception {
        mTripAWidgetDetailFragment.onDestroyView();
    }

    @Test
    public void testOnResume() throws Exception {
        Class mTripAWidgetDetailFragment = TripAWidgetDetailFragment.class;
        Method method = mTripAWidgetDetailFragment.getDeclaredMethod("onResume");
        method.setAccessible(true);
    }

    @Test
    public void testUpdateAverageConsumption() throws Exception {
        mTripAWidgetDetailFragment.updateAverageConsumption("value");
    }

    @Test
    public void testUpdateAverageSpeed() throws Exception {
        mTripAWidgetDetailFragment.updateAverageSpeed("value");
    }

    @Test
    public void testUpdateTravelTime() throws Exception {
        mTripAWidgetDetailFragment.updateTravelTime("value");
    }

    @Test
    public void testUpdateDistance() throws Exception {
        Class mTripAWidgetDetailFragment = TripAWidgetDetailFragment.class;
        Method method = mTripAWidgetDetailFragment.getDeclaredMethod("updateDistance", String.class);
        method.setAccessible(true);
    }


    @Test
    public void testGetStringResource() throws Exception {
        Class mTripAWidgetDetailFragment = TripAWidgetDetailFragment.class;
        Method method = mTripAWidgetDetailFragment.getDeclaredMethod("getStringResource", Context.class, String.class);
        method.setAccessible(true);
    }

    @Test
    public void testOnRootViewUpdate() throws Exception {
        mTripAWidgetDetailFragment.onRootViewUpdate();
    }

    @Test
    public void testOnAttach() throws Exception {
        Class mTripAWidgetDetailFragment = TripAWidgetDetailFragment.class;
        Method method = mTripAWidgetDetailFragment.getDeclaredMethod("onAttach", Context.class);
        method.setAccessible(true);
    }

    @Test
    public void testOnClick() throws Exception {
        Class mTripAWidgetDetailFragment = TripAWidgetDetailFragment.class;
        Method method = mTripAWidgetDetailFragment.getDeclaredMethod("onClick", View.class);
        method.setAccessible(true);
    }

    @Test
    public void testUpdateResetButtonVisibility() throws Exception {
        when(mScreenResolution.getScreenSize()).thenReturn(0);
        mTripAWidgetDetailFragment.updateResetButtonVisibility(true);
    }

}

