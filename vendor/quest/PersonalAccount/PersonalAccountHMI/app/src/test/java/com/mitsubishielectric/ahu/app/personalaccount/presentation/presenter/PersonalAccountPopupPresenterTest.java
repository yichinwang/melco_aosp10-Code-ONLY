/**
 * @file       PersonalAccountPopupPresenterTest.java
 * @brief      test case for PersonalAccountPopupPresenter.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import android.content.Context;
import android.content.Intent;
import androidx.transition.Transition;

import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountPopupModel;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

/**
 * @brief test class for PersonalAccountPopupPresenterTest
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class PersonalAccountPopupPresenterTest {

    /**
     * Instance of PersonalAccountPopupPresenter.
     */
    private PersonalAccountPopupPresenter mPersonalAccountPopupPresenter;

    /**
     * Instance of PersonalAccountPopupPresenter.
     */
    @Mock
    private Context mContext;

    /**
     * Instance of PersonalAccountPopupPresenter.
     */
    @Mock
    private ExtPopupReqInfo mExtPopupReqInfo;

    /**
     * Instance of PersonalAccountPopupPresenter.
     */
    @Mock
    private ExtPopupNotificationListener mExtPopupNotificationListener;

    /**
     * Instance of PersonalAccountPopupPresenter.
     */
    @Mock
    private PersonalAccountPopupModel mPersonalAccountPopupModel;

    /**
     * Instance of PersonalAccountPopupPresenter.
     */
    @Mock
    private List<Intent> mList;

    /**
     * @brief Method used to test getInstance.
     */
    @Before
    public void test_getInstance() {
        mPersonalAccountPopupPresenter = PersonalAccountPopupPresenter.getInstance(mContext);
    }

    /**
     * @brief Method used to test showPopup.
     */
    @Test
    public void test_showPopup() {
        mPersonalAccountPopupPresenter.showPopup(1, mExtPopupReqInfo,
                mExtPopupNotificationListener);
        Mockito.verify(mPersonalAccountPopupModel, Mockito.atMost(1)).showPopup(1,
                mExtPopupReqInfo, mExtPopupNotificationListener);
    }

    /**
     * @brief Method used to test showPopup.
     */
    @Test
    public void test_showPopup_Invalid() {
        mPersonalAccountPopupModel.showPopup(5, mExtPopupReqInfo,
                mExtPopupNotificationListener);
        Mockito.verify(mPersonalAccountPopupModel, Mockito.times(0)).showPopup(1,
                mExtPopupReqInfo, mExtPopupNotificationListener);
    }

    /**
     * @brief Method used to test dismissPopup.
     */
    @Test
    public void test_dismissPopup() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountPopupPresenter.getClass().getDeclaredField
                ("mPersonalAccountPopupModel");
        field.setAccessible(true);
        field.set(mPersonalAccountPopupPresenter, mPersonalAccountPopupModel);
        Mockito.when(mPersonalAccountPopupModel.dismissPopup(1)).thenReturn(true);
        mPersonalAccountPopupPresenter.dismissPopup(1);
        Mockito.verify(mPersonalAccountPopupModel, Mockito.times(1)).dismissPopup(1);
    }

    /**
     * @brief Method used to test dismissPopup.
     */
    @Test
    public void test_dismissPopup_Invalid() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountPopupPresenter.getClass().getDeclaredField
                ("mPersonalAccountPopupModel");
        field.setAccessible(true);
        field.set(mPersonalAccountPopupPresenter, mPersonalAccountPopupModel);
        Mockito.when(mPersonalAccountPopupModel.dismissPopup(-5)).thenReturn(true);
        mPersonalAccountPopupPresenter.dismissPopup(-5);
        Mockito.verify(mPersonalAccountPopupModel, Mockito.times(0)).dismissPopup(1);
    }

    /**
     * @brief Method used to test dismissAllPopup.
     */
    @Test
    public void test_dismissAllPopup() {
        mPersonalAccountPopupPresenter.dismissAllPopup();
        Mockito.verify(mPersonalAccountPopupModel, Mockito.atMost(1)).dismissAllPopup();
    }

    /**
     * @brief Method to test dismiss with type
     */
    @Test
    public void test_dismissWithType() {
        mPersonalAccountPopupPresenter.dismissWithType(1);
        Mockito.verify(mPersonalAccountPopupModel, Mockito.atMost(1)).dismissWithType(1);
    }
    /**
     * @brief Method used to test registerIntent.
     */
    @Test
    public void test_registerIntent() throws IllegalAccessException, NoSuchFieldException {
        Field field = mPersonalAccountPopupPresenter.getClass().getDeclaredField
                ("mPersonalAccountPopupModel");
        field.setAccessible(true);
        field.set(mPersonalAccountPopupPresenter, mPersonalAccountPopupModel);
        mPersonalAccountPopupPresenter.registerIntent(mList, 1);
        Mockito.verify(mPersonalAccountPopupModel, Mockito.atMost(1)).registerIntent(mList, 1);
    }

    /**
     * @brief Method used to test registerIntent.
     * @throws IllegalAccessException
     * @throws NoSuchFieldException
     */
    @Test
    public void test_registerIntent_Null() throws IllegalAccessException, NoSuchFieldException {
        Field field = mPersonalAccountPopupPresenter.getClass().getDeclaredField
                ("mPersonalAccountPopupModel");
        field.setAccessible(true);
        field.set(mPersonalAccountPopupPresenter, mPersonalAccountPopupModel);
        mPersonalAccountPopupPresenter.registerIntent(null, 1);
        Mockito.verify(mPersonalAccountPopupModel, Mockito.times(0)).registerIntent(mList, 1);
    }

    /**
     * @brief Method used to test PopupServiceConnected
     */
    @Test
    public void test_isPopupServiceConnected() {
        mPersonalAccountPopupPresenter.isPopupServiceConnected();
    }

    /**
     * @brief Method used to test connectPopupService
     */
    @Test
    public void test_connectPopupService() {
        mPersonalAccountPopupPresenter.connectPopupService();
    }

    /**
     * @brief Method used to test updateReceiptNumber
     * @throws Exception
     */
    @Test
    public void test_updateReceiptNumber()throws Exception {
        Field field = mPersonalAccountPopupPresenter.getClass().getDeclaredField
                ("mPersonalAccountPopupModel");
        field.setAccessible(true);
        field.set(mPersonalAccountPopupPresenter, mPersonalAccountPopupModel);
        mPersonalAccountPopupPresenter.updateReceiptNumber(1,1);
    }

    /**
     *  @brief Method used to test getPopupDisplayStatus
     * @throws Exception
     */
    @Test
    public void test_getPopupDisplayStatus() throws Exception{
        Field field = mPersonalAccountPopupPresenter.getClass().getDeclaredField
                ("mPersonalAccountPopupModel");
        field.setAccessible(true);
        field.set(mPersonalAccountPopupPresenter, mPersonalAccountPopupModel);
        mPersonalAccountPopupPresenter.getPopupDisplayStatus(1);
    }
}