package com.mitsubishielectric.ahu.app.climate.presentation.presenter.seat;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ClimateSeatBaseModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ClimateSeatMessageHandler;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ClimateSeatServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ClimateSeatServiceListener;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ComfortServiceInitialState;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.IClimateSeatBaseModelInterface;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.IClimateSeatBaseModelNotify;
import com.mitsubishielectric.ahu.app.climate.presentation.view.seat.IClimateSeatBaseView;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.IHvacServiceInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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

/**
 * @brief Test class for ClimateSeatBasePresenter.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimateSeatBaseModel.class,
        ClimateSeatServiceInterfaceManager.class, ClimateSeatServiceListener.class,
        ComfortServiceInitialState.class, HvacServiceInterfaceManager.class, Bundle.class, LogUtility.class})
public class ClimateSeatBasePresenterTest {

    /**
     * Instance of IClimateSeatBaseView.
     */
    @Mock
    IClimateSeatBaseView mClimateSeatBaseView;

    /**
     * Instance of ClimateSeatServiceInterfaceManager.
     */
    ClimateSeatServiceInterfaceManager mClimateSeatServiceInterfaceManager;

    /**
     * Instance of IClimateSeatBaseModelInterface.
     */
    @Mock
    IClimateSeatBaseModelInterface mIClimateSeatBaseModel;

    /**
     * Instance of Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of ClimateSeatBasePresenter.
     */
    @Mock
    ClimateSeatBasePresenter mClimateSeatBasePresenter;

    /**
     * Instance of ClimateSeatMessageHandler.
     */
    @Mock
    ClimateSeatMessageHandler mClimateSeatMessageHandler;

    /**
     * Instance for the  Climate seat base model notify.
     */
    @Mock
    IClimateSeatBaseModelNotify mClimateSeatBaseModelNotify;

    /**
     * Instance of ComfortServiceInitialState.
     */
    @Mock
    ComfortServiceInitialState mComfortServiceInitialState;

    /**
     * Instance of IClimateServiceInterface.
     */
    @Mock
    IHvacServiceInterface mHvacServiceInterface;

    /**
     * Instance of ComfortServiceInitialState.
     */
    HvacServiceInterfaceManager mHvacServiceInterfaceManager;

    /**
     * Instance of Intent.
     */
    @Mock
    Intent mIntent;

    /**
     * Instance of Intent.
     */
    @Mock
    Bundle mBundle;

    /**
     * Instance of the LogUtility
     */
    @Mock
    LogUtility mLogUtility;


    Object mClimateSeatBaseModelNotifyObject;

    /**
     * @brief setUp method to initialize all objects.
     */
    @Before
    public void setUp()throws Exception{
        MockitoAnnotations.initMocks(this);
        suppress(constructor(ClimateSeatServiceListener.class));
        suppress(constructor(ComfortServiceInitialState.class));
        suppress(constructor(ClimateSeatServiceInterfaceManager.class));
        suppress(constructor(HvacServiceInterfaceManager.class));
        PowerMockito.whenNew(ClimateSeatMessageHandler.class).withArguments
                (IClimateSeatBaseModelNotify.class).thenReturn(mClimateSeatMessageHandler);
        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(mBundle);

        mHvacServiceInterfaceManager = HvacServiceInterfaceManager.getInstance();
        mClimateSeatServiceInterfaceManager = ClimateSeatServiceInterfaceManager.getInstance();
        mClimateSeatBasePresenter = new ClimateSeatBasePresenter(mClimateSeatBaseView);
        mClimateSeatBaseModelNotifyObject = setField();


        setPrivateField(mHvacServiceInterfaceManager, "mLogUtility", mLogUtility);
        setPrivateField(mClimateSeatServiceInterfaceManager, "mLogUtility", mLogUtility);
        setPrivateField(mHvacServiceInterfaceManager, "mHvacServiceInterface", mHvacServiceInterface);
        setPrivateField(mClimateSeatServiceInterfaceManager, "mComfortServiceInitialState", mComfortServiceInitialState);
    }

    /**
     * @brief Private Method used to initialize the data members in Util class
     * @param fieldName : name of the data member
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(Object objectClass, String fieldName, Object value) throws Exception {
        Field privateField = objectClass.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(objectClass, value);
    }

    /**
     * @brief Private Method used to initialize the data members in Util class
     */
    private Object setField() throws Exception {
        Field privateField = mClimateSeatBasePresenter.getClass().getDeclaredField("mClimateSeatBaseModelNotify");
        privateField.setAccessible(true);
        return privateField.get(mClimateSeatBasePresenter);
    }

    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mClimateSeatBaseModelNotifyObject.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief test case to run loadView method.
     */
    @Test
    public void test_loadView() throws Exception {
        PowerMockito.whenNew(Intent.class).withNoArguments().thenReturn(mIntent);
        PowerMockito.when(mContext.getApplicationContext()).thenReturn(mContext);
        mClimateSeatBasePresenter.loadView(mContext);
    }

    /**
     * @brief test case to run deActivePage method.
     */
    @Test
    public void test_deActivePage() {
        mClimateSeatBasePresenter.deActivePage(null);
    }

    /**
     * @brief test case to run onServiceConnected method.
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        Method method = setPrivateMethod("onServiceConnected");
        method.invoke(mClimateSeatBaseModelNotifyObject);
    }

    /**
     * @brief test case to run onServiceConnectionError method.
     */
    @Test
    public void test_onServiceConnectionError() throws Exception {
        Method method = setPrivateMethod("onServiceConnectionError");
        method.invoke(mClimateSeatBaseModelNotifyObject);
    }

    /**
     * @brief test case to run statusUpdateCompleted method.
     */
    @Test
    public void test_statusUpdateCompleted_left() throws Exception {
        Method method = setPrivateMethod("statusUpdateCompleted", int.class);
        method.invoke(mClimateSeatBaseModelNotifyObject, 0);

    }

    /**
     * @brief test case to run updateInitialState method.
     */
    @Test
    public void test_updateInitialState() {
        mClimateSeatBasePresenter.updateInitialState();
    }

    /**
     * @brief test case to run startObserving method.
     */
    @Test
    public void test_startObserving() {
        mClimateSeatBasePresenter.startObserving();
    }

    /**
     * @brief test case to run stopObserving method.
     */
    @Test
    public void test_stopObserving() {
        mClimateSeatBasePresenter.stopObserving();
    }

    /**
     * @brief test case to run setClimateVisibility method.
     */
    @Test
    public void test_setClimateVisibility() {
        mClimateSeatBasePresenter.setClimateVisibility(true);
    }
}

