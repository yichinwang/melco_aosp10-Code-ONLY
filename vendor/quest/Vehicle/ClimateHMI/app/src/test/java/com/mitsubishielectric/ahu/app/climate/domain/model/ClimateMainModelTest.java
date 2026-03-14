package com.mitsubishielectric.ahu.app.climate.domain.model;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Message;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.components.IClimatePropertyObserver;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.ClimateMainPresenter;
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

import java.lang.reflect.Field;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimateMainModel.class, HvacServiceInterfaceManager.class,
        HvacServiceListener.class, Bundle.class, Message.class})
public class ClimateMainModelTest {

    /**
     * Instance of the ClimateMainModel.
     */
    ClimateMainModel mClimateMainModel;

    /**
     * Instance of the ClimateMainPresenter.
     */
    @Mock
    ClimateMainPresenter mClimateMainPresenter;

    /**
     * Instance of the IClimateMainModelNotify.
     */
    @Mock
    IClimateMainModelNotify mIClimateMainModelNotify;

    /**
     * Instance of the IClimateFrontBaseModelNotify.
     */
    HvacServiceInterfaceManager mHvacServiceInterfaceManager;

    /**
     * Instance of the HvacServiceInitialState.
     */
    @Mock
    HvacServiceInitialState mHvacServiceInitialState;

    /**
     * Denote property climate feature availability complete.
     */
    @Mock
    ClimateProperty mHvacAvailabilityComplete;

    /**
     * Denote property climate rear hvac.
     */
    @Mock
    ClimateProperty mFeatureCollectionStatus;

    /**
     * Instance of the IClimatePropertyObserver.
     */
    @Mock
    IClimatePropertyObserver mIClimatePropertyObserver;

    /**
     * Instance of the LogUtility.
     */
    @Mock
    LogUtility mLogUtility;
    
    /**
     * Instance of the Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of Intent.
     */
    @Mock
    Intent mIntent;

    /**
     * Instance of Bundle.
     */
    @Mock
    Bundle mBundle;

    /**
     * Instance of Message.
     */
    @Mock
    Message mMessage;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(HvacServiceListener.class));
        suppress(constructor(HvacServiceInterfaceManager.class));
        suppress(constructor(LogUtility.class));

        mClimateMainModel = new ClimateMainModel();
        mHvacServiceInterfaceManager = HvacServiceInterfaceManager.getInstance();

        setPrivateField(mClimateMainModel, "mClimateMainPresenter", mClimateMainPresenter);
        setPrivateField(mHvacServiceInterfaceManager, "mLogUtility", mLogUtility);
        setPrivateField(mHvacServiceInterfaceManager, "mHvacServiceInitialState", mHvacServiceInitialState);
    }

    /**
     * @brief Private Method used to initialize the data members in Util class
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(Object className, String fieldName, Object value) throws Exception {
        Field privateField = className.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(className, value);
    }

    /**
     * @brief Method to test getInstance() method.
     */
    @Test
    public void test_getInstance() {
        ClimateMainModel result = new ClimateMainModel();
        Assert.assertNotNull(result);
    }
    /**
     * @brief Method to test addPresenterListener() method.
     */
    @Test
    public void test_addPresenterListener() {
        mClimateMainModel.addPresenterListener(mIClimateMainModelNotify);
    }

    /**
     * @brief Method to test startObserving() method.
     */
    @Test
    public void test_startObserving() throws Exception {
        mHvacAvailabilityComplete.registerObserver(mIClimatePropertyObserver);
        mFeatureCollectionStatus.registerObserver(mIClimatePropertyObserver);
        mClimateMainModel.startObserving();

    }
    /**
     * @brief Method to test stopObserving() method.
     */
    @Test
    public void test_stopObserving() {
        mHvacAvailabilityComplete.unRegisterObserver(mIClimatePropertyObserver);
        mFeatureCollectionStatus.unRegisterObserver(mIClimatePropertyObserver);
        mClimateMainModel.stopObserving();
    }

    /**
     * Method to test UnbindService service.
     */
    @Test
    public void test_UnbindService() throws Exception{
        mClimateMainModel.unBindClimateService(mContext);
    }

    /**
     * Method to test initialize service.
     */
    @Test
    public void test_initialize() throws Exception{
        PowerMockito.whenNew(Intent.class).withNoArguments().thenReturn(mIntent);
        mClimateMainModel.initialize(mContext);
    }

    /**
     * Method to test isRearTabAvailable service.
     */
    @Test
    public void test_isRearTabAvailable() {
        mClimateMainModel.isRearTabAvailable();
    }

    /**
     * Method to test getFrontHvacPowerStatus service.
     */
    @Test
    public void test_getFrontHvacPowerStatus() {
        mClimateMainModel.getFrontHvacPowerStatus();
    }

    /**
     * Method to test isSeatTabAvailable service.
     */
    @Test
    public void test_isSeatTabAvailable() {
        mClimateMainModel.isSeatTabAvailable();
    }

    /**
     * Method to test setClimateVisibility service.
     */
    @Test
    public void test_setClimateVisibility() {
        mClimateMainModel.setClimateVisibility(false);
    }

    /**
     * Method to test updateHvacAvailabilityComplete service.
     */
    @Test
    public void test_updateHvacAvailabilityComplete() {
        mClimateMainModel.updateHvacAvailabilityComplete();
    }

    /**
     * Method to test updatePageIndex service.
     */
    @Test
    public void test_updatePageIndex() {
        mClimateMainModel.updatePageIndex(0);
    }

    /**
     * Method to test isRearBlowerTabAvailable service.
     */
    @Test
    public void test_isRearBlowerTabAvailable() {
        mClimateMainModel.isRearBlowerTabAvailable();
    }

    /**
     * Method to test isServiceConnected service.
     */
    @Test
    public void test_isServiceConnected() {
        mClimateMainModel.isServiceConnected();
    }

    /**
     * @brief Method to check the AddNotifierListener method.
     */
    @Test
    public void test_notifyPropertyChange() throws Exception {
        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(mBundle);
        PowerMockito.whenNew(Message.class).withNoArguments().thenReturn(mMessage);
        int[] property = {57, 3003, 11, 0};
        for (int j:property) {
            mClimateMainModel.notifyPropertyChange(j, 0);
        }
        for (int j:property) {
            mClimateMainModel.notifyPropertyChange(j, 1);
        }
    }
}