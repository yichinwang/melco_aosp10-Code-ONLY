package com.mitsubishielectric.ahu.app.climate.presentation.presenter.rear;

import android.content.Context;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacPageTouchHandler;
import com.mitsubishielectric.ahu.app.climate.domain.model.ITouchUpdater;
import com.mitsubishielectric.ahu.app.climate.domain.model.rear.RearOffModel;
import com.mitsubishielectric.ahu.app.climate.presentation.view.rear.IClimateRearOffPage;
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

import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.util.ArrayList;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimateRearOffPresenter.class, RearOffModel.class, LogUtility.class, Bundle.class, Message.class})
public class ClimateRearOffPresenterTest {
    /**
     * Instance of the ClimateRearOffPresenter.
     */
    ClimateRearOffPresenter mClimateRearOffPresenter;

    /**
     * Instance of the Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of Message.
     */
    @Mock
    Message msg;

    /**
     * Instance of Bundle.
     */
    @Mock
    Bundle mBundle;

    /**
     * @breif Instance of the interface.
     */
    @Mock
    IClimateRearOffPage mIClimateRearOffPage;

    /**
     * Variable to store instance of HvacPageTouchHandler.
     */
    @Mock
    HvacPageTouchHandler mHvacPageTouchHandler;

    /**
     * @breif Instance of the RearOffModel.
     */
    @Mock
    RearOffModel mRearOffModel;

    /**
     * @breif Instance of the interface.
     */
    @Mock
    ITouchUpdater mITouchUpdater;

    /**
     * @breif Instance of the interface.
     */
    @Mock
    IClimateRearOffPage mViewNotifier;

    /**
     * Instance of Resources.
     */
    @Mock
    Resources resources;

    /**
     * Instance of ClimateProperty.
     */
    @Mock
    ClimateProperty mProperty;

    /**
     * Instance of the handler
     */
    @Mock
    Handler mHandler;

    /**
     * Variable to store list of ClimateProperties
     */
    ArrayList<ClimateProperty> mFeatures;

    /**
     * Variable to store list of ClimateProperties
     */
    int[] mStatuses = {-99, 0, 1, 2, 3 };

    /**
     * @brief setUp method to initialize all objects.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.whenNew(RearOffModel.class).withNoArguments()
                .thenReturn(mRearOffModel);
        PowerMockito.whenNew(HvacPageTouchHandler.class).withArguments(ITouchUpdater.class)
                .thenReturn(mHvacPageTouchHandler);
        suppress(constructor(LogUtility.class));
        mViewNotifier = mock(IClimateRearOffPage.class);
        mClimateRearOffPresenter = new ClimateRearOffPresenter(mContext, mIClimateRearOffPage, mITouchUpdater);
        when(mContext.getResources()).thenReturn(resources);
        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(mBundle);
        PowerMockito.whenNew(Message.class).withNoArguments().thenReturn(msg);

    }

    /**
     * @brief Method to test getInstance() method.
     */
    @Test
    public void test_getInstance() {
        ClimateRearOffPresenter result = new ClimateRearOffPresenter(mContext, mIClimateRearOffPage, mITouchUpdater);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test initRearModel() method.
     */
    @Test
    public void test_initRearModel() {
        mClimateRearOffPresenter.initRearModel();
    }

    /**
     * @brief method to test get all the initial property.
     */
    @Test
    public void test_updateInitialStatus() {
        mClimateRearOffPresenter.updateInitialStatus();
    }

    /**
     * @brief method to test the start method.
     */
    @Test
    public void test_start() {
        mClimateRearOffPresenter.start();
    }

    /**
     * @brief method to test  the setMaxDefrostViewChanged method.
     */
    @Test
    public void test_setMaxDefrostViewChanged() {
        mClimateRearOffPresenter.setMaxDefrostViewChanged(10);
    }

    /**
     * @brief method to test  the setRearDefrostViewChanged method.
     */
    @Test
    public void test_setRearDefrostViewChanged() {
        mClimateRearOffPresenter.setRearDefrostViewChanged(10);
    }

    /**
     * @brief method to test  the setClimateStatusViewChanged method.
     */
    @Test
    public void test_setClimateStatusViewChanged() {
        mClimateRearOffPresenter.setClimateStatusViewChanged(10);
    }

    /**
     * @brief method to test  the stop method.
     */
    @Test
    public void test_stop()
    {
        mClimateRearOffPresenter.stop();
    }

    /**
     * @brief method to test  the collectWlDetails method.
     */
    @Test
    public void test_collectWlDetails() {
        int[] features = {0, 4, 5, 29, 53};
        for (int i : features) {
            mFeatures = new ArrayList<>();
            mProperty = new ClimateProperty(i);
            mFeatures.add(mProperty);
            PowerMockito.when(mRearOffModel.getWlPropertyDetails()).thenReturn(mFeatures);
            mClimateRearOffPresenter.collectWlDetails();
        }
    }

    /**
     * @brief method to test  the onMaxDefrostChanged method.
     */
    @Test
    public void test_onMaxDefrostChanged() {
        for (int j : mStatuses) {
            mClimateRearOffPresenter.onMaxDefrostChanged(j);
        }
    }

    /**
     * @brief method to test  the onRearDefrostChanged method.
     */
    @Test
    public void test_onRearDefrostChanged_notAvailable() {
        for (int j : mStatuses) {
            mClimateRearOffPresenter.onRearDefrostChanged(j);
        }
    }

    /**
     * @brief method to test  the onRearDefrostChanged method.
     */
    @Test
    public void test_onRearDefrostChanged () {
        for (int j : mStatuses) {
            mClimateRearOffPresenter.onRearDefrostChanged(j);
        }
    }

    /**
     * @brief method to test  the getLeftTempState method.
     */
    @Test
    public void test_getLeftTempState() {
        mClimateRearOffPresenter.getLeftTempState();
    }

    /**
     * @brief method to test  the getRightTempState method.
     */
    @Test
    public void test_getRightTempState() {
        mClimateRearOffPresenter.getRightTempState();
    }

    /**
     * @brief method to test  the onRearLockStateChanged method.
     */
    @Test
    public void test_onRearLockStateChanged() {
        for (int j : mStatuses) {
            mClimateRearOffPresenter.onRearLockStateChanged(j);
        }
    }

    /**
     * @brief method to test  the setLockState method.
     */
    @Test
    public void test_setLockState() {
        for (int j : mStatuses) {
            mClimateRearOffPresenter.setLockState(j);
        }
    }

    /**
     * @brief method to test  the onViewTouchEvent method.
     */
    @Test
    public void test_onViewTouchEvent() throws Exception {
        Field privateField = mClimateRearOffPresenter.getClass().getDeclaredField("mHandler");
        privateField.setAccessible(true);
        privateField.set(mClimateRearOffPresenter, mHandler);
        setPrivateField("mHandler", mHandler);

        mClimateRearOffPresenter.onViewTouchEvent(0,true);
    }

    /**
     * @brief method to test  the onViewTouchEvent method.
     */
    @Test
    public void test_onViewTouchEvent_null() throws Exception {
        setPrivateField("mHandler",  null);
        mClimateRearOffPresenter.onViewTouchEvent(0,true);
    }

    /**
     * @brief Private Method used to initialize the data members.
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mClimateRearOffPresenter.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mClimateRearOffPresenter, value);
    }
}