package com.mitsubishielectric.ahu.app.vehicle;

import android.content.Context;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.hmi.common.utils.Utils;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.TripBWidgetDetailPresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(PowerMockRunner.class)
@PrepareForTest({TripBWidgetDetailFragment.class, BaseActivity.class, ScreenResolution.class,
        Fragment.class, FragmentTransaction.class, LogUtility.class, Utils.class,
        com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment.class,
        TripBWidgetDetailPresenter.class})
public class TripBWidgetDetailFragmentTest {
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
    TripBWidgetDetailFragment mTripBWidgetDetailFragment;


    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in Util class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mTripBWidgetDetailFragment.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mTripBWidgetDetailFragment, value);
    }


    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mTripBWidgetDetailFragment.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation -> mLoggerInstance);
        suppress(constructor(TripBWidgetDetailPresenter.class));
        mTripBWidgetDetailFragment = new TripBWidgetDetailFragment();
        setPrivateField("mLoggerInstance",mLoggerInstance);
    }

    @Test
    public void testOnAttach() throws Exception {
        mTripBWidgetDetailFragment.onAttach(null);
    }

    @Test
    public void testOnCreateView() throws Exception {
        Class mTripBWidgetDetailFragment = TripBWidgetDetailFragment.class;
        Method method = mTripBWidgetDetailFragment.getDeclaredMethod("onCreateView", LayoutInflater.class, ViewGroup.class);
        method.setAccessible(true);
    }

    @Test
    public void testOnDestroyView() throws Exception {
        mTripBWidgetDetailFragment.onDestroyView();
    }

    @Test
    public void testOnClick() throws Exception {
        Class mTripBWidgetDetailFragment = TripBWidgetDetailFragment.class;
        Method method = mTripBWidgetDetailFragment.getDeclaredMethod("onClick", View.class);
        method.setAccessible(true);    }

    @Test
    public void testUpdateResetButtonVisibility() throws Exception {
        when(mScreenResolution.getScreenSize()).thenReturn(0);

        mTripBWidgetDetailFragment.updateResetButtonVisibility(true);
    }

    @Test
    public void testUpdateAverageConsumption() throws Exception {
        mTripBWidgetDetailFragment.updateAverageConsumption("value");
    }

    @Test
    public void testUpdateAverageSpeed() throws Exception {
        mTripBWidgetDetailFragment.updateAverageSpeed("value");
    }

    @Test
    public void testOnRootViewUpdate() throws Exception {
        mTripBWidgetDetailFragment.onRootViewUpdate();
    }

    @Test
    public void testUpdateTravelTime() throws Exception {
        Class mTripBWidgetDetailFragment = TripBWidgetDetailFragment.class;
        Method method = mTripBWidgetDetailFragment.getDeclaredMethod("updateTravelTime", String.class);
        method.setAccessible(true);    }

    @Test
    public void testUpdateDistance() throws Exception {
        mTripBWidgetDetailFragment.updateDistance("value");
    }

    @Test
    public void testShowWidgetView() throws Exception {
        mTripBWidgetDetailFragment.showWidgetView();
    }

    @Test
    public void testOnResume() throws Exception {
        Class mTripBWidgetDetailFragment = TripBWidgetDetailFragment.class;
        Method method = mTripBWidgetDetailFragment.getDeclaredMethod("onResume");
        method.setAccessible(true);
    }

    @Test
    public void testGetStringResource() throws Exception {
        Class mTripBWidgetDetailFragment = TripBWidgetDetailFragment.class;
        Method method = mTripBWidgetDetailFragment.getDeclaredMethod("getStringResource", Context.class, String.class);
        method.setAccessible(true);
    }
}

