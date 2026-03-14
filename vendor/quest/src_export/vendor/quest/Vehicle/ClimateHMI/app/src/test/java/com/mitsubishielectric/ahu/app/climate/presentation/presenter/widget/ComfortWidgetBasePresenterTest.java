/**
 * @file       ComfortWidgetBasePresenterTest.java
 * @brief      This file contains test implementation of ComfortWidgetBasePresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget;

import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.Context;

import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ClimateSeatServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.climate.domain.model.widget.IComfortWidgetModel;
import com.mitsubishielectric.ahu.app.climate.presentation.view.widget.IComfortWidgetFragment;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortSeatServiceInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

/**
 * @brief Class to do the unit testing of the class ComfortWidgetBasePresenter.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimateSeatServiceInterfaceManager.class})
public class ComfortWidgetBasePresenterTest {

    /**
     * Instance of the IComfortWidgetFragment.
     */
    @Mock
    IComfortWidgetFragment mComfortWidgetFragment;

    /**
     * Instance of  IComfortWidgetModel.
     */
    @Mock
    IComfortWidgetModel mComfortWidgetBaseModel;

    /**
     * Instance of the ComfortWidgetBasePresenter.
     */
    @Mock
    ComfortWidgetBasePresenter mComfortWidgetBasePresenter;

    /**
     * Instance of the IComfortSeatServiceInterface.
     */
    @Mock
    IComfortSeatServiceInterface mIComfortSeatServiceInterface;

    /**
     * Instance of  ClimateSeatServiceInterfaceManager.
     */
    ClimateSeatServiceInterfaceManager mClimateSeatServiceInterfaceManager;

    /**
     * Instance of the LogUtility.
     */
    @Mock
    LogUtility  mLogUtility;

    /**
     * Instance of the Context.
     */
    @Mock
    Context mContext;

    /**
     * @brief Method to do initial set up.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(ClimateSeatServiceInterfaceManager.class));
        mComfortWidgetBasePresenter = new ComfortWidgetBasePresenter(mComfortWidgetFragment,mContext);
    }

    /**
     * @brief Private Method used to initialize the data members in ComfortWidgetBasePresenter class
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(Object classObject, String fieldName, Object value) throws Exception {
        Field privateField = classObject.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(classObject, value);
    }

    /**
     * @brief Method to test getInstance() method.
     */
    @Test
    public void test_getInstance() {
        ComfortWidgetBasePresenter result = new ComfortWidgetBasePresenter(mComfortWidgetFragment,mContext);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to check the onServiceConnectionError method.
     */
    @Test
    public void test_updateWidgetVisibilityChanged() throws Exception  {
        mClimateSeatServiceInterfaceManager = ClimateSeatServiceInterfaceManager.getInstance();
        setPrivateField(mClimateSeatServiceInterfaceManager, "mIComfortSeatServiceInterface", mIComfortSeatServiceInterface);
        setPrivateField(mClimateSeatServiceInterfaceManager, "mLogUtility", mLogUtility);
        mComfortWidgetBasePresenter.updateWidgetVisibilityChanged(true);
    }

    /**
     * @brief Method to check the UpdateServiceConnection method.
     */
    @Test
    public void test_updateServiceConnection() throws Exception {
        setPrivateField(mComfortWidgetBasePresenter,"mComfortWidgetBaseModel", mComfortWidgetBaseModel);
        mComfortWidgetBasePresenter.updateServiceConnection();
    }

    /**
     * @brief Method to check the RegisterObserver method.
     */
    @Test
    public void test_registerObserver()  {
        mComfortWidgetBasePresenter.registerObserver();
    }

    /**
     * @brief Method to check the UnRegisterObserver method.
     */
    @Test
    public void test_unRegisterObserver() {
        mComfortWidgetBasePresenter.unRegisterObserver();
    }

    /**
     * @brief Method to check the UnBindServiceConnection method.
     */
    @Test
    public void test_unBindServiceConnection() throws Exception {
        setPrivateField(mComfortWidgetBasePresenter, "mComfortWidgetBaseModel", mComfortWidgetBaseModel);
        mComfortWidgetBasePresenter.unBindServiceConnection();
    }

    /**
     * @brief Method to check the OnServiceConnected method.
     */
    @Test
    public void test_onServiceConnected() {
        mComfortWidgetBasePresenter.onServiceConnected();
    }

    /**
     * @brief Method to check the onServiceConnectionError method.
     */
    @Test
    public void test_onServiceConnectionError() {
        mComfortWidgetBasePresenter.onServiceConnectionError();
    }
}