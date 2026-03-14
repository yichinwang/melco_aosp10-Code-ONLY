/**
 * @file ExternalInputKeyServiceHandlerTest.java
 * @brief Test class for ExternalInputKeyServiceHandler.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.externalinputkey;

import android.os.Message;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common
        .PersonalAccountServiceConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountKeyCallback;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ONE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ZERO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.HUNDRED;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Junit Test class for ExternalInputKeyService.
 */
@RunWith(MockitoJUnitRunner.class)
public class ExternalInputKeyServiceHandlerTest {

    /**
     * instance of ExternalInputKeyServiceManager
     */
    @Mock
    private WeakReference<ExternalInputKeyServiceManager> mExternalInputKeyService;

    /**
     * Member variable for keeping the instance of ExternalInputKeyServiceManager.
     */
    @Mock
    private ExternalInputKeyServiceManager mExternalInputKeyServiceManager;

    /**
     * Member variable for keeping the instance of ExternalInputKeyServiceHandler.
     */
    @InjectMocks
    private ExternalInputKeyServiceHandler mExternalInputKeyServiceHandler;

    /**
     * Member variable for keeping the instance of WeakReference for ExternalInputKeyServiceManager.
     */
    @Mock
    private WeakReference<ExternalInputKeyServiceManager> mExternalInputKeyServiceInstance;

    /**
     * Member variable for keeping the instance of Message.
     */
    @Mock
    private Message mMessage;
    /**
     * instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of IPersonalAccountKeyCallback.
     */
    @Mock
    private IPersonalAccountKeyCallback mIPersonalAccountKeyCallback;

    /**
     * @brief Method to set up the handler.
     */
    @Before
    public void setup() throws NoSuchFieldException, IllegalAccessException {
        mExternalInputKeyServiceHandler = new ExternalInputKeyServiceHandler
                (mExternalInputKeyServiceManager);
        Field fieldContext = mExternalInputKeyServiceHandler.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(mExternalInputKeyServiceHandler, mLogUtility);
    }

    /**
     * @brief Method to test broadcast count zero.
     */
    @Test
    public void test_externalinputkeyServiceManager_null() {
        mExternalInputKeyServiceManager = null;
        mMessage.what = PersonalAccountServiceConstants.ExternalInputKeys.TUNE_KNOB_SCROLL_LEFT;
        mExternalInputKeyServiceHandler.handleMessage(mMessage);
    }

    /**
     * @brief Method to test broadcast count zero.
     */
    @Test(expected = NullPointerException.class)
    public void test_beginBroadcast_zero() throws NoSuchFieldException, IllegalAccessException {
        Field field = mExternalInputKeyServiceHandler.getClass().getDeclaredField
                ("mExternalInputKeyService");
        field.setAccessible(true);
        field.set(mExternalInputKeyServiceHandler, mExternalInputKeyService);
        when(mExternalInputKeyService.get()).thenReturn(mExternalInputKeyServiceManager);
        when(mExternalInputKeyServiceManager.beginBroadcast()).thenReturn(DATA_VALUE_ONE);
        mMessage.what = PersonalAccountServiceConstants.ExternalInputKeys.TUNE_KNOB_BROWSE_ENTER;
        mExternalInputKeyServiceHandler.handleMessage(mMessage);
        verify(mExternalInputKeyServiceManager, times(DATA_VALUE_ONE))
                .getExternalInputKeyCallbackList();
    }

    /**
     * @brief Method to test broadcast count Four.
     */
    @Test(expected = NullPointerException.class)
    public void test_beginBroadcast_EisStateChange() throws NoSuchFieldException, IllegalAccessException {
        Field field = mExternalInputKeyServiceHandler.getClass().getDeclaredField
                ("mExternalInputKeyService");
        field.setAccessible(true);
        field.set(mExternalInputKeyServiceHandler, mExternalInputKeyService);
        when(mExternalInputKeyService.get()).thenReturn(mExternalInputKeyServiceManager);
        when(mExternalInputKeyServiceManager.beginBroadcast()).thenReturn(DATA_VALUE_ONE);
        mMessage.what = PersonalAccountServiceConstants.ExternalInputKeys.EIS_STATE_CHANGE;
        mExternalInputKeyServiceHandler.handleMessage(mMessage);
        verify(mExternalInputKeyServiceManager, times(DATA_VALUE_ONE))
                .getExternalInputKeyCallbackList();
    }

    /**
     * @brief Method to test handlemessage on onTuneKnobScrollLeft.
     */
    @Test(expected = NullPointerException.class)
    public void test_handleMessage_onTuneKnobScrollLeft() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mExternalInputKeyServiceHandler.getClass().getDeclaredField
                ("mExternalInputKeyService");
        field.setAccessible(true);
        field.set(mExternalInputKeyServiceHandler, mExternalInputKeyService);
        when(mExternalInputKeyService.get()).thenReturn(mExternalInputKeyServiceManager);
        when(mExternalInputKeyServiceManager.beginBroadcast()).thenReturn(DATA_VALUE_ONE);
        mMessage.what = PersonalAccountServiceConstants.ExternalInputKeys.TUNE_KNOB_SCROLL_LEFT;
        mExternalInputKeyServiceHandler.handleMessage(mMessage);
        verify(mExternalInputKeyServiceManager, times(DATA_VALUE_ONE))
                .getExternalInputKeyCallbackList();
    }

    /**
     * @brief Method to test handlemessage on onTuneKnobScrollRight.
     */
    @Test(expected = NullPointerException.class)
    public void test_handleMessage_onTuneKnobScrollRight() throws NoSuchFieldException,
            IllegalAccessException {
        Field fieldContext = mExternalInputKeyServiceHandler.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(mExternalInputKeyServiceHandler, mLogUtility);

        Field field = mExternalInputKeyServiceHandler.getClass().getDeclaredField
                ("mExternalInputKeyService");
        field.setAccessible(true);
        field.set(mExternalInputKeyServiceHandler, mExternalInputKeyService);
        when(mExternalInputKeyService.get()).thenReturn(mExternalInputKeyServiceManager);
        when(mExternalInputKeyServiceManager.beginBroadcast()).thenReturn(DATA_VALUE_ONE);
        mMessage.what = PersonalAccountServiceConstants.ExternalInputKeys.TUNE_KNOB_SCROLL_RIGHT;
        mExternalInputKeyServiceHandler.handleMessage(mMessage);
        verify(mExternalInputKeyServiceManager, times(DATA_VALUE_ONE))
                .getExternalInputKeyCallbackList();
    }
    /**
     * @brief Method to test handlemessage on onTuneKnobBrowseEnter.
     */
    @Test(expected = NullPointerException.class)
    public void test_beginBroadcast_BACK_BUTTON() throws NoSuchFieldException, IllegalAccessException {
        Field field = mExternalInputKeyServiceHandler.getClass().getDeclaredField
                ("mExternalInputKeyService");
        field.setAccessible(true);
        field.set(mExternalInputKeyServiceHandler, mExternalInputKeyService);
        when(mExternalInputKeyService.get()).thenReturn(mExternalInputKeyServiceManager);
        when(mExternalInputKeyServiceManager.beginBroadcast()).thenReturn(DATA_VALUE_ONE);
        mMessage.what = PersonalAccountServiceConstants.ExternalInputKeys.BACK_BUTTON;
        mExternalInputKeyServiceHandler.handleMessage(mMessage);
        verify(mExternalInputKeyServiceManager, times(DATA_VALUE_ONE))
                .getExternalInputKeyCallbackList();
    }
    /**
     * @brief Method to test handlemessage on onTuneKnobBrowseEnter.
     */
    @Test(expected = NullPointerException.class)
    public void test_beginBroadcast_BLACK_SCREEN() throws NoSuchFieldException, IllegalAccessException {
        Field field = mExternalInputKeyServiceHandler.getClass().getDeclaredField
                ("mExternalInputKeyService");
        field.setAccessible(true);
        field.set(mExternalInputKeyServiceHandler, mExternalInputKeyService);
        when(mExternalInputKeyService.get()).thenReturn(mExternalInputKeyServiceManager);
        when(mExternalInputKeyServiceManager.beginBroadcast()).thenReturn(DATA_VALUE_ONE);
        mMessage.what = PersonalAccountServiceConstants.ExternalInputKeys.BLACK_SCREEN;
        mExternalInputKeyServiceHandler.handleMessage(mMessage);
        verify(mExternalInputKeyServiceManager, times(DATA_VALUE_ONE))
                .getExternalInputKeyCallbackList();
    }

    /**
     * @brief Method to test handlemessage on onTuneKnobBrowseEnter.
     */
    @Test(expected = NullPointerException.class)
    public void test_handleMessage_onTuneKnobBrowseEnter() {
        when(mExternalInputKeyServiceManager.beginBroadcast()).thenReturn(DATA_VALUE_ONE);
        mMessage.what = PersonalAccountServiceConstants.ExternalInputKeys.TUNE_KNOB_BROWSE_ENTER;
        mExternalInputKeyServiceHandler.handleMessage(mMessage);
        verify(mExternalInputKeyServiceManager, times(DATA_VALUE_ZERO))
                .getExternalInputKeyCallbackList();
    }

    /**
     * @brief Method to test handlemessage on default condition.
     */
    @Test
    public void test_handleMessage_default() {
        when(mExternalInputKeyServiceManager.beginBroadcast()).thenReturn(DATA_VALUE_ONE);
        mMessage.what = HUNDRED;
        mExternalInputKeyServiceHandler.handleMessage(mMessage);
        verify(mExternalInputKeyServiceManager, times(DATA_VALUE_ZERO))
                .getExternalInputKeyCallbackList();
    }

    /**
     * @brief Method called when releasing an object.
     */
    @After
    public void releaseObj() {
        mExternalInputKeyServiceHandler = null;
    }
}
