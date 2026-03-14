/**
 * @file       PersonalAccountPopupModelTest.java
 * @brief      test case for PersonalAccountPopupModel.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */
package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountPopupModel;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.mock;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, PopupManager.class, PersonalAccountPopupModel.PopupServiceConnection.class})
public class PersonalAccountPopupModelTest {

    /**
     * Instance of PersonalAccountPopupModel.
     */
    @InjectMocks
    private PersonalAccountPopupModel mPersonalAccountPopupModel;

    /**
     * Instance of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Instance of ExtPopupReqInfo.
     */
    @Mock
    private ExtPopupReqInfo mExtPopupReqInfo;

    /**
     * Instance of ExtPopupNotificationListener.
     */
    @Mock
    private ExtPopupNotificationListener mExtPopupNotificationListener;

    /**
     * Instance of ComponentName.
     */
    @Mock
    private ComponentName mComponentName;

    /**
     * Instance of IBinder.
     */
    @Mock
    private IBinder mIBinder;

    private boolean mBindStatus = true;

    @Mock
    LogUtility logUtility;

    @Mock
    PopupManager popupManager;

    @Mock
    List<Intent> intentList;


    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method used to test getInstance.
     */
    @Test
    public void test_getInstance() {
        mPersonalAccountPopupModel = PersonalAccountPopupModel.getInstance(mContext);
    }

    /**
     * @brief Method used to test getInstance.
     */
    @Test
    public void test_getInstance_Null() {
        mPersonalAccountPopupModel = PersonalAccountPopupModel.getInstance(null);
    }

    /**
     * @brief Method used to test showPopup.
     */
    @Test
    public void test_showPopup_Binding() {
        mPersonalAccountPopupModel.showPopup(1, mExtPopupReqInfo, mExtPopupNotificationListener);
    }

    /**
     * @brief Method used to test showPopup_handle_popupDisplay
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_showPopup_handle_popupDisplay() throws Exception {
        Field field = mPersonalAccountPopupModel.getClass()
                .getDeclaredField("mBindStatus");
        field.setAccessible(true);
        field.set(mPersonalAccountPopupModel, mBindStatus);
        mPersonalAccountPopupModel.showPopup(1, mExtPopupReqInfo, mExtPopupNotificationListener);
    }

    /**
     * @brief Method used to test showPopup_handle_popupDisplay_CancelWelcome
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_showPopup_handle_popupDisplay_CancelWelcome() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountPopupModel.getClass()
                .getDeclaredField("mBindStatus");
        field.setAccessible(true);
        field.set(mPersonalAccountPopupModel, mBindStatus);
        mPersonalAccountPopupModel.showPopup(UiConstants.POPUP_TYPE_CANCEL_WELCOME, mExtPopupReqInfo, mExtPopupNotificationListener);
    }

    /**
     * @brief Method used to test showPopup_handle_popupDisplay_ConfirmCancel
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_showPopup_handle_popupDisplay_ConfirmCancel() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountPopupModel.getClass()
                .getDeclaredField("mBindStatus");
        field.setAccessible(true);
        field.set(mPersonalAccountPopupModel, mBindStatus);
        mPersonalAccountPopupModel.showPopup(UiConstants.POPUP_TYPE_CONFIRM_CANCEL, mExtPopupReqInfo, mExtPopupNotificationListener);
    }

    /**
     * @brief Method used to test showPopup_handle_popupDisplay_ValetModeEntry
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_showPopup_handle_popupDisplay_ValetModeEntry() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountPopupModel.getClass()
                .getDeclaredField("mBindStatus");
        field.setAccessible(true);
        field.set(mPersonalAccountPopupModel, mBindStatus);
        mPersonalAccountPopupModel.showPopup(UiConstants.POPUP_TYPE_VALET_MODE_ENTRY, mExtPopupReqInfo, mExtPopupNotificationListener);
    }

    /**
     * @brief Method used to test showPopup_handle_popupDisplay_ValetModeNotActivated
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_showPopup_handle_popupDisplay_ValetModeNotActivated() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountPopupModel.getClass()
                .getDeclaredField("mBindStatus");
        field.setAccessible(true);
        field.set(mPersonalAccountPopupModel, mBindStatus);
        mPersonalAccountPopupModel.showPopup(UiConstants.POPUP_TYPE_VALET_MODE_NOT_ACTIVATED, mExtPopupReqInfo, mExtPopupNotificationListener);
    }

    /**
     * @brief Method used to test showPopup_handle_popupDisplay_ValetModePinCondition
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_showPopup_handle_popupDisplay_ValetModePinCondition() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountPopupModel.getClass()
                .getDeclaredField("mBindStatus");
        field.setAccessible(true);
        field.set(mPersonalAccountPopupModel, mBindStatus);
        mPersonalAccountPopupModel.showPopup(UiConstants.POPUP_TYPE_VALET_MODE_PIN_CONDITION, mExtPopupReqInfo, mExtPopupNotificationListener);
    }

    /**
     * @brief Method used to test showPopup_handle_popupDisplay_ValetModeActivated
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_showPopup_handle_popupDisplay_ValetModeActivated() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountPopupModel.getClass()
                .getDeclaredField("mBindStatus");
        field.setAccessible(true);
        field.set(mPersonalAccountPopupModel, mBindStatus);
        mPersonalAccountPopupModel.showPopup(UiConstants.POPUP_TYPE_VALET_MODE_ACTIVATED, mExtPopupReqInfo, mExtPopupNotificationListener);
    }

    /**
     * @brief Method used to test showPopup_handle_popupDisplay_ValetModeDeActivated
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_showPopup_handle_popupDisplay_ValetModeDeActivated() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountPopupModel.getClass()
                .getDeclaredField("mBindStatus");
        field.setAccessible(true);
        field.set(mPersonalAccountPopupModel, mBindStatus);
        mPersonalAccountPopupModel.showPopup(UiConstants.POPUP_TYPE_VALET_MODE_DEACTIVATED, mExtPopupReqInfo, mExtPopupNotificationListener);
    }

    /**
     * @brief Method used to test showPopup_handle_popupDisplay_Default
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_showPopup_handle_popupDisplay_Default() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountPopupModel.getClass()
                .getDeclaredField("mBindStatus");
        field.setAccessible(true);
        field.set(mPersonalAccountPopupModel, mBindStatus);
        mPersonalAccountPopupModel.showPopup(100, mExtPopupReqInfo, mExtPopupNotificationListener);
    }
    /**
     * @brief Method used to test registerIntent.
     */
    @Test
    public void test_registerIntent() {
        List<Intent> list = Mockito.mock(List.class);
        mPersonalAccountPopupModel.registerIntent(list, 1);
    }

    /**
     * @brief Method used to test dismissPopup.
     */
    @Test
    public void test_dismissPopup() throws Exception {
        Field field = mPersonalAccountPopupModel.getClass()
                .getDeclaredField("mBindStatus");
        field.setAccessible(true);
        field.set(mPersonalAccountPopupModel, mBindStatus);
        mPersonalAccountPopupModel.dismissPopup(1);
    }

    /**
     * @brief Method used to test dismissAllPopup.
     */
    @Test
    public void test_dismissAllPopup() {
        mPersonalAccountPopupModel.dismissAllPopup();
    }

    /**
     * @brief Method used to test dismissWithType
     */
    @Test
    public void test_dismissWithType() {
        mPersonalAccountPopupModel.dismissWithType(1);
    }

    /**
     * @brief Method used to test getPopupDisplayStatus
     */
    @Test
    public void test_getPopupDisplayStatus() {
        mPersonalAccountPopupModel.getPopupDisplayStatus(1);
    }

    /**
     * @brief Method used to test removePopupStatus
     */
    @Test
    public void test_removePopupStatus() {
        mPersonalAccountPopupModel.removePopupStatus(1);
    }

    /**
     * @brief Method used to test updateReceiptNumber
     */
    @Test
    public void test_updateReceiptNumber() {
        mPersonalAccountPopupModel.updateReceiptNumber(1, 1);
    }

    /**
     * @brief Method used to test isPopupServiceConnected
     */
    @Test
    public void test_isPopupServiceConnected() {
        mPersonalAccountPopupModel.isPopupServiceConnected();
    }

}