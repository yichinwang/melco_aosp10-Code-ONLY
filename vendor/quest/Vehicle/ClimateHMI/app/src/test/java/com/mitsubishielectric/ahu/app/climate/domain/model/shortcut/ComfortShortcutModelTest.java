/**
 * @file       ComfortShortcutModelTest.java
 * @brief      This file contains test implementation of ComfortShortcutModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jyothi Anna Johny
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.shortcut;

import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Message;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.components.IUtil;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ClimateSeatServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ClimateSeatServiceListener;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ComfortServiceInitialState;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.shortcut.ComfortShortcutPresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.shortcut.IComfortShortcutPresenter;
import com.mitsubishielectric.ahu.app.climate.presentation.view.shortcut.ComfortShortcutFragment;
import com.mitsubishielectric.ahu.app.climate.presentation.view.shortcut.ComfortShortcutListItem;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortShortcutOption;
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
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Test class for ComfortShortcutModel.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ ClimateSeatServiceInterfaceManager.class, ClimateSeatServiceListener.class,
        ExternalInputKeyServiceInterfaceManager.class, Bundle.class, Message.class, ScreenConfig.class})
public class ComfortShortcutModelTest {

    /**
     * Variable to store mock object of ClimateSeatServiceInterfaceManager
     */
   ClimateSeatServiceInterfaceManager mClimateSeatServiceInterfaceManager;

    /**
     * Instance of ComfortServiceInitialState.
     */
    @Mock
    ComfortServiceInitialState mComfortServiceInitialState;

    /**
     * Instance of ExternalInputKeyServiceInterfaceManager.
     */
    @Mock
    ExternalInputKeyServiceInterfaceManager mExternalInputKeyServiceInterfaceManager;

    /**
     * Variable to list of climate properties
     */
    @Mock
    ArrayList<ClimateProperty> mFeatureListData;

    /**
     * Instance of IComfortShortcutPresenter.
     */
    @Mock
    IComfortShortcutPresenter mComfortShortcutPresenter;

    /**
     * Instance of Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of IUtil.
     */
    @Mock
    IUtil mUtil;

    /**
     * Variable to store mock object of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of ComfortShortcutModel.
     */
    @Mock
    ComfortShortcutModel mComfortShortcutModel;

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

    /**
     * Instance of Message.
     */
    @Mock
    Resources mResources;

    /**
     * Instance of Intent.
     */
    @Mock
    Intent mIntent;

    /**
     * Instance of ScreenConfig.
     */
    @Mock
    ScreenConfig mScreenConfig;

    /**
     * @brief setUp method to initialize all objects.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(ClimateSeatServiceListener.class));
        suppress(constructor(ComfortServiceInitialState.class));
        suppress(constructor(ClimateSeatServiceInterfaceManager.class));
        mComfortShortcutModel = new ComfortShortcutModel();
        mClimateSeatServiceInterfaceManager = ClimateSeatServiceInterfaceManager.getInstance();
        PowerMockito.whenNew(ExternalInputKeyServiceInterfaceManager.class).withNoArguments()
                .thenReturn(mExternalInputKeyServiceInterfaceManager);

        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(mBundle);
        PowerMockito.whenNew(Intent.class).withNoArguments().thenReturn(mIntent);
        PowerMockito.when(mContext.getApplicationContext()).thenReturn(mContext);
        PowerMockito.whenNew(Message.class).withNoArguments().thenReturn(mMessage);

        when(mContext.getResources()).thenReturn(mResources);

        setPrivateField(mComfortShortcutModel,"mComfortShortcutPresenter", mComfortShortcutPresenter);
        setPrivateField(mComfortShortcutModel,"mSeatServiceManager", mClimateSeatServiceInterfaceManager);
        setPrivateField(mComfortShortcutModel,"mLoggerInstance", mLogUtility);
        setPrivateField(mComfortShortcutModel,"mUtil", mUtil);
        setPrivateField(mComfortShortcutModel, "mContext", mContext);

        setPrivateField(mClimateSeatServiceInterfaceManager, "mComfortServiceInitialState", mComfortServiceInitialState);
        setPrivateField(mClimateSeatServiceInterfaceManager, "mLogUtility", mLogUtility);

    }

    /**
     * @brief Private Method used to initialize the data members in ComfortShortcutModel class.
     * @param classObject : name of the data member
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(Object classObject, String fieldName, Object value) throws Exception {
        Field privateField = classObject.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(classObject, value);
    }

    /**
     * @brief test case to run initializeService method.
     */
    @Test
    public void test_initializeService() {
        mComfortShortcutModel.initializeService(mContext);
    }

    /**
     * @brief test case to run addComfortShortcutPresenter method.
     */
    @Test
    public void test_addComfortShortcutPresenter() {
        mComfortShortcutModel.addComfortShortcutPresenter(mComfortShortcutPresenter);
    }

    /**
     * @brief test case to run saveComfortShortCut method.
     */
    @Test
    public void test_saveComfortShortCut() {
        mComfortShortcutModel.saveComfortShortCut(0, 0);
    }

    /**
     * @brief test case to run getAllCurrentStatus method.
     */
    @Test
    public void test_getAllCurrentStatus() throws Exception {
        mComfortServiceInitialState.updateCurrentState(mFeatureListData);
        mComfortShortcutModel.getAllCurrentStatus();
    }

    /**
     * @brief test case to run getCurrentComfortStatus method.
     */
    @Test
    public void test_getCurrentComfortStatus() {
        for(int i=2000;i<2008;i++) {
            mComfortShortcutModel.getCurrentComfortStatus(i);
        }
    }

    /**
     * @brief test case to run unbindService method.
     */
    @Test
    public void test_unbindService() {
        mComfortShortcutModel.unbindService();
    }

    /**
     * @brief test case to run onComfortServiceConnected method.
     */
    @Test
    public void test_onComfortServiceConnected() {
        mComfortShortcutModel.onComfortServiceConnected();
    }

    /**
     * @brief test case to run getComfortShortcutItems method.
     */
    @Test
    public void test_getComfortShortcutItems() throws Exception  {
        setPrivateField(mComfortShortcutModel, "mSeatServiceManager", mClimateSeatServiceInterfaceManager);
        for(int i=2000;i<2005;i++) {
            mComfortShortcutModel.getComfortShortcutItems();
        }

        setPrivateField(mComfortShortcutModel, "mSeatServiceManager", null);
        for(int i=2000;i<2005;i++) {
            mComfortShortcutModel.getComfortShortcutItems();
        }
    }

    /**
     * @brief test case to run getScreenTitle method.
     */
    @Test
    public void test_getScreenTitle()  {
        mComfortShortcutModel.getScreenTitle();
    }

    /**
     * @brief test case to run setShortcutScreenVisible method.
     */
    @Test
    public void test_setShortcutScreenVisible() {
        mComfortShortcutModel.setShortcutScreenVisible(true);
    }

    /**
     * @brief test case to run onBackButtonPressed method.
     */
    @Test
    public void test_onBackButtonPressed() {
        mComfortShortcutModel.onBackButtonPressed();
    }

    /**
     * @brief test case to run subscribeBackButtonHk method.
     */
    @Test
    public void test_subscribeBackButtonHk() {
        mComfortShortcutModel.subscribeBackButtonHk();
    }

    /**
     * @brief test case to run unSubscribeBackButtonHk method.
     */
    @Test
    public void test_unSubscribeBackButtonHk() {
        mComfortShortcutModel.unSubscribeBackButtonHk();
    }

    /**
     * @brief test case to run startObserving method.
     */
    @Test
    public void test_startObserving() {
        mComfortShortcutModel.startObserving();
    }

    /**
     * @brief test case to run stopObserving method.
     */
    @Test
    public void test_stopObserving() {
        mComfortShortcutModel.stopObserving();
    }

    /**
     * @brief test case to run isWheelAvailable method.
     */
    @Test
    public void test_isWheelAvailable() throws Exception {
        ComfortShortcutListItem comfortShortcutListItem = new ComfortShortcutListItem(
                ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL,
                "title", 1, true, 1,1,"7");
        ArrayList<ComfortShortcutListItem> shortcutListItems = new ArrayList<>();
        shortcutListItems.add(comfortShortcutListItem);

        Method privateMethod = mComfortShortcutModel.getClass()
                .getDeclaredMethod("isWheelAvailable", ArrayList.class);
        privateMethod.setAccessible(true);
        boolean result = (boolean) privateMethod.invoke(mComfortShortcutModel,shortcutListItems);
        Assert.assertTrue(result);
    }


    /**
     * @brief test case to run mComfortShortcutOption method.
     */
    @Test
    public void test_getShortcutComfortItems() throws Exception {
        ArrayList<ComfortShortcutOption> shortcutListItems = new ArrayList<>();
        Method privateMethod = mComfortShortcutModel.getClass()
                .getDeclaredMethod("getShortcutComfortItems", List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mComfortShortcutModel, shortcutListItems);
    }

    /**
     * @brief test case to run notifyPropertyChange method.
     */
    @Test
    public void test_notifyPropertyChange() {
        int[] propertyType = {600, 2005, 2006, 2008, 2010};
        PowerMockito.mockStatic(ScreenConfig.class);
        when(ScreenConfig.getInstance()).thenReturn(mScreenConfig);
        when(mScreenConfig.isBackHkAllowed()).thenReturn(true);
        for (int j:propertyType) {
            mComfortShortcutModel.notifyPropertyChange(j, 0);
        }
        for (int j:propertyType) {
            mComfortShortcutModel.notifyPropertyChange(j, 1);
        }
    }

    /**
     * @brief test case to run getDriverDistractionStatus method.
     */
    @Test
    public void test_getDriverDistractionStatus() {
        mComfortShortcutModel.getDriverDistractionStatus();
    }
}