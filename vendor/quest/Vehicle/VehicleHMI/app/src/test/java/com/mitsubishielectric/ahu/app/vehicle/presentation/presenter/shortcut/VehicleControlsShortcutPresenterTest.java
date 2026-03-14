/**
 * @file       VehicleControlsShortcutPresenterTest.java
 * @brief      This file contains test implementation of VehicleControlsShortcutPresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Rosmy Mohan
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.shortcut;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleControlsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.shortcut.VehicleControlsShortcutModel;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.shortcut.IVehicleControlsShortcutView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.shortcut.ShortcutControlListItem;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.IVehicleControlsServiceListener;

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
import java.util.ArrayList;
import java.util.Arrays;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for VehicleControlsShortcutPresenter class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleControlsShortcutPresenter.class, IVehicleControlsServiceListener.Stub.class,
        VehicleControlsInterfaceManager.class, LogUtility.class})
public class VehicleControlsShortcutPresenterTest {
    @Mock
    LogUtility mLoggerInstance;

    /**
     * variable to store mock object of IVehicleControlsShortcutView.
     */
    @Mock
    IVehicleControlsShortcutView mVehicleControlsShortcutView;

    /**
     * variable to store mock object of VehicleControlsShortcutModel.
     */

    VehicleControlsShortcutModel mVehicleControlsShortcutModel;

    /**
     * variable to store mock object of ShortcutControlListItem.
     */
    @Mock
    ArrayList<ShortcutControlListItem> mShortcutControlItems;

    /**
     * variable to store mock object of VehicleControlsShortcutPresenter.
     */

    VehicleControlsShortcutPresenter mVehicleControlsShortcutPresenter;

    /**
     * Instance of Context.
     */
    @Mock
    public Context mContext;

    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mVehicleControlsShortcutPresenter.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     *  @brief Private Method used to initialize the data members in Util class.
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleControlsShortcutPresenter.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVehicleControlsShortcutPresenter, value);
    }

    /**
     *  @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(IVehicleControlsServiceListener.Stub.class));
        suppress(constructor(IExternalInputKeyServiceListener.Stub.class));
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation -> mLoggerInstance);
        mVehicleControlsShortcutModel=mock(VehicleControlsShortcutModel.class);
        whenNew(VehicleControlsShortcutModel.class).withNoArguments().thenReturn(mVehicleControlsShortcutModel);
        mVehicleControlsShortcutPresenter = new VehicleControlsShortcutPresenter(mVehicleControlsShortcutView);
    }

    /**
     *  @brief Method to test initialize() method.
     */
    @Test
    public void test_Initialize() throws Exception {
        mVehicleControlsShortcutPresenter.initialize(mContext);
    }

    /**
     *  @brief Method to test LoadControlsItemList() method.
     */
    @Test
    public void test_LoadShortcutControlsItemList() throws Exception {
        when(mVehicleControlsShortcutModel.getShortcutControlItemsList(mContext)).thenReturn(new ArrayList<ShortcutControlListItem>(Arrays.asList(new ShortcutControlListItem(0, 0, "drawableId", "title", true, 0))));
        mVehicleControlsShortcutPresenter.loadShortcutControlsItemList(mContext);
    }

    /**
     *  @brief Method to test AddShortcut() method.
     */
    @Test
    public void test_AddShortcut() throws Exception {
        mVehicleControlsShortcutPresenter.addShortcut(new ShortcutControlListItem(0, 0, "drawableId", "title", true, 0));
    }

    /**
     *  @brief Method to test SaveShortCutOnClick() method.
     */
    @Test
    public void test_SaveShortCutOnClick() throws Exception {
        mVehicleControlsShortcutPresenter.saveShortCutOnClick(0, 0);
    }

    /**
     *  @brief Method to test DeleteShortCut() method.
     */
    @Test
    public void test_DeleteShortCut() throws Exception {
        mVehicleControlsShortcutPresenter.deleteShortCut(0, 0);
    }

    /**
     * @brief Method to test UnbindService() method.
     */
    @Test
    public void test_UnbindService() throws Exception {
        mVehicleControlsShortcutPresenter.unbindService();
    }

    /**
     *  @brief Method to test GetShortcutControlItems() method.
     */
    @Test
    public void test_GetShortcutControlItems() throws Exception {
        when(mVehicleControlsShortcutModel.getShortcutControlItemsList(mContext)).thenReturn(new ArrayList<ShortcutControlListItem>(Arrays.asList(new ShortcutControlListItem(0, 0, "drawableId", "title", true, 0))));
        ArrayList<ShortcutControlListItem> result = mVehicleControlsShortcutPresenter.getShortcutControlItems(mContext);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test closeDdPopupInShortcut() method.
     */
    @Test
    public void test_closeDdPopupInShortcut() {
        mVehicleControlsShortcutPresenter.closeDdPopupInShortcut();
    }

    /**
     * @brief Method to test showDdPopupInShortcut() method.
     */
    @Test
    public void test_showDdPopupInShortcut() {
        mVehicleControlsShortcutPresenter.showDdPopupInShortcut(12, 1);
    }

    /**
     * @brief Method to test updateDdChangeInShortcut() method.
     */
    @Test
    public void test_updateDdChangeInShortcut()  {
        mVehicleControlsShortcutPresenter.updateDdChangeInShortcut();
    }

    /**
     * @brief Method to test updateDdChangeInShortcut() method with
     * VehicleControlsShortcutView null.
     */
    @Test
    public void test_updateDdChangeInShortcut_vehicleControlsShortcutViewNull()
            throws Exception {
        setPrivateField("mVehicleControlsShortcutView", null);
        mVehicleControlsShortcutPresenter.updateDdChangeInShortcut();
    }

    /**
     * @brief Method to test onBackButtonPressed() method.
     */
    @Test
    public void test_onBackButtonPressed()  {
        mVehicleControlsShortcutPresenter.onBackButtonPressed();
    }

    /**
     * @brief Method to test stopObserver() method.
     */
    @Test
    public void test_stopObserver()  {
        mVehicleControlsShortcutPresenter.stopObserver();
    }

    /**
     * @brief Method to test startObserver() method.
     */
    @Test
    public void test_startObserver()  {
        mVehicleControlsShortcutPresenter.startObserver();
    }

    /**
     * @brief Method to test unSubscribeBackKeyPress() method.
     */
    @Test
    public void test_unSubscribeBackKeyPress()  {
        mVehicleControlsShortcutPresenter.unSubscribeBackKeyPress();
    }

    /**
     * @brief Method to test subscribeBackKeyPress() method.
     */
    @Test
    public void test_subscribeBackKeyPress()  {
        mVehicleControlsShortcutPresenter.subscribeBackKeyPress();
    }

    @Test
    public void test_dismissDdPopupInShortcut()  {
        mVehicleControlsShortcutPresenter.dismissDdPopupInShortcut(0,0);
    }

}

