/**
 * @file ExternalInputKeyServiceManagerTest.java
 * @brief This file contains the Junit test cases for ExternalInputKeyServiceManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Sandeep CG
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.externalinputkey;

import android.content.Context;
import android.os.RemoteCallbackList;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountKeyCallback;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@RunWith(PowerMockRunner.class)
@PrepareForTest({ExternalInputKeyServiceManager.class, ExternalInputKeyManager.class,
        IPersonalAccountKeyCallback.class, LogUtility.class, IPersonalAccountKeyCallback.class,
        IExternalInputKeyServiceListener.class,
        IExternalInputKeyServiceListener.class, KeyPriorityPair.class,
        IAvailabilityChangeListener.class, ExternalInputKeyEventListener.class,
        PersonalAccountManager.class})
@PowerMockListener(AnnotationEnabler.class)
public class ExternalInputKeyServiceManagerTest {

    /**
     * Member variable for keeping the instance of ExternalInputKeyServiceManager.
     */
    @Mock
    private ExternalInputKeyServiceManager mExternalInputKeyServiceManager;

    /**
     * instance of PersonalAccountInfotainmentStateManager
     */
    @Mock
    PersonalAccountInfotainmentStateManager.IPersonalAccountInfotainmentStateManagerListener listener;
    /**
     * instance of PersonalAccountInfotainmentStateManager
     */
    @Mock
    private IExternalInputKeyServiceListener iExternalInputKeyServiceListener;
    /**
     * instance of Context
     */
    @Mock
    Context mContext;
    /**
     * instance of IPersonalAccountKeyCallback
     */
    @Mock
    IPersonalAccountKeyCallback mIPersonalAccountKeyCallback;
    /**
     * instance of PersonalAccountInfotainmentStateManager
     */@Mock
    PersonalAccountInfotainmentStateManager personalAccountInfotainmentStateManager;
    /**
     * Variable to store object of ExternalInputKeyManager.
     */
    @Mock
    private ExternalInputKeyManager mExtKeyManager;
    /**
     * Member variable for keeping array of callback listeners.
     */

    private RemoteCallbackList<IPersonalAccountKeyCallback> mCallbackList = new RemoteCallbackList<>();

    /**
     * Variable to store object of IExternalInputKeyServiceListener.
     */
    @Mock
    private IExternalInputKeyServiceListener mExtRadioInputKeyServiceListener;
    /**
     * Member variable for keeping the instance of IAvailabilityChangeListener.
     */
    @Mock
    private IAvailabilityChangeListener mAvailabilityChangeListener;

    /**
     * Member variable for keeping the instance of ExternalInputKeyEventListener.
     */
    @Mock
    private ExternalInputKeyEventListener mExternalInputKeyEventListener;

    /**
     * instance of KeyPriorityPair
     */
    @Mock
    KeyPriorityPair mKeyPriorityPair;

    /**
     * instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * @brief Method to set up the instances
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(PersonalAccountManager.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(IPersonalAccountKeyCallback.class);
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        PowerMockito.mockStatic(KeyPriorityPair.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID)).thenReturn(mLogUtility);

        PowerMockito.whenNew(ExternalInputKeyEventListener.class)
                .withArguments(any(ExternalInputKeyServiceHandler.class), any(ExternalInputKeyServiceManager.class))
                .thenReturn(mExternalInputKeyEventListener);
        when(mExternalInputKeyEventListener.getExternalInputKeyServiceListener()).thenReturn(mExtRadioInputKeyServiceListener);
        when(mExternalInputKeyEventListener.getInfotainmentServiceListener()).thenReturn(mAvailabilityChangeListener);

        Mockito.when(ExternalInputKeyManager.getInstance()).thenReturn(mExtKeyManager);

        KeyPriorityPair keyPriorityPair = mock(KeyPriorityPair.class);
        PowerMockito.whenNew(KeyPriorityPair.class).withNoArguments().thenReturn(keyPriorityPair);
    }

    /**
     * @brief Test case for getInstance method
     */
    @Test
    public void testGetInstance() throws Exception {
        ExternalInputKeyServiceManager externalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();
        Assert.assertNotNull(null, externalInputKeyServiceManager);
    }

    /**
     * @brief Test case for subscribeAvailability
     */
    @Test
    public void test_setExternalInputKeyListener() throws Exception {
        ExternalInputKeyServiceManager externalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();
        Field fieldContext = externalInputKeyServiceManager.getClass().getDeclaredField("mContext");
        fieldContext.setAccessible(true);
        fieldContext.set(externalInputKeyServiceManager, mContext);
        externalInputKeyServiceManager.setExternalInputKeyListener();
        verify(personalAccountInfotainmentStateManager, never())
                .init(mContext, listener);
        personalAccountInfotainmentStateManager.subscribeAvailability(mAvailabilityChangeListener);
    }

    /**
     * @brief Method to test setContext
     */
    @Test
    public void test_setContext() throws Exception {
        ExternalInputKeyServiceManager externalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();
        externalInputKeyServiceManager.setContext(mContext);
    }

    /**
     * @brief Method to test setExternalInputKeyListener
     */
    @Test
    public void test_beginBroadCast() throws Exception {
        ExternalInputKeyServiceManager externalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();
        externalInputKeyServiceManager.setExternalInputKeyListener();
    }
    /**
     * @brief Method to test registeringExternalKeyInputService
     */
    @Test
    public void test_registeringExternalKeyInputService() throws NoSuchFieldException, IllegalAccessException {
        ExternalInputKeyServiceManager externalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();

        Field fieldContext = externalInputKeyServiceManager.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(externalInputKeyServiceManager, mLogUtility);

        Field fieldContext1 = externalInputKeyServiceManager.getClass().getDeclaredField("mInputKeyEventListener");
        fieldContext1.setAccessible(true);
        fieldContext1.set(externalInputKeyServiceManager, iExternalInputKeyServiceListener);

        Field mExtKeyManager1 = externalInputKeyServiceManager.getClass().getDeclaredField("mExtKeyManager");
        mExtKeyManager1.setAccessible(true);
        mExtKeyManager1.set(externalInputKeyServiceManager, mExtKeyManager);
        externalInputKeyServiceManager.registeringExternalKeyInputService();
        verify(mExtKeyManager, never()).subscribeKeyPress(null,
                iExternalInputKeyServiceListener);
    }
    /**
     * @brief Method to test registeringExternalKeyInputService
     */
    @Test
    public void test_registeringExternalKeyInputService_null() throws NoSuchFieldException, IllegalAccessException {
        ExternalInputKeyServiceManager externalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();

        Field fieldContext = externalInputKeyServiceManager.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(externalInputKeyServiceManager, mLogUtility);

        Field fieldContext1 = externalInputKeyServiceManager.getClass().getDeclaredField("mInputKeyEventListener");
        fieldContext1.setAccessible(true);
        fieldContext1.set(externalInputKeyServiceManager, iExternalInputKeyServiceListener);

        Field mExtKeyManager1 = externalInputKeyServiceManager.getClass().getDeclaredField("mExtKeyManager");
        mExtKeyManager1.setAccessible(true);
        mExtKeyManager1.set(externalInputKeyServiceManager, null);
        externalInputKeyServiceManager.registeringExternalKeyInputService();
        verify(mExtKeyManager, never()).subscribeKeyPress(null,
                iExternalInputKeyServiceListener);
    }
    /**
     * @brief Method to test unRegisteringExternalKeyInputService
     */
    @Test
    public void test_UnRegisteringExternalKeyInputService() throws NoSuchFieldException, IllegalAccessException {
        ExternalInputKeyServiceManager externalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();

        Field fieldContext = externalInputKeyServiceManager.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(externalInputKeyServiceManager, mLogUtility);

        Field fieldContext1 = externalInputKeyServiceManager.getClass().getDeclaredField("mInputKeyEventListener");
        fieldContext1.setAccessible(true);
        fieldContext1.set(externalInputKeyServiceManager, iExternalInputKeyServiceListener);
        Field mExtKeyManager1 = externalInputKeyServiceManager.getClass().getDeclaredField("mExtKeyManager");
        mExtKeyManager1.setAccessible(true);
        mExtKeyManager1.set(externalInputKeyServiceManager, mExtKeyManager);
        externalInputKeyServiceManager.unRegisteringExternalKeyInputService();
        verify(mExtKeyManager, never()).unsubscribeKeyLongPress(0,
                iExternalInputKeyServiceListener);
    }
    /**
     * @brief Method to test unRegisteringExternalKeyInputService
     */
    @Test
    public void test_UnRegisteringExternalKeyInputService_null() throws NoSuchFieldException, IllegalAccessException {
        ExternalInputKeyServiceManager externalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();

        Field fieldContext = externalInputKeyServiceManager.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(externalInputKeyServiceManager, mLogUtility);

        Field fieldContext1 = externalInputKeyServiceManager.getClass().getDeclaredField("mInputKeyEventListener");
        fieldContext1.setAccessible(true);
        fieldContext1.set(externalInputKeyServiceManager, iExternalInputKeyServiceListener);
        Field mExtKeyManager1 = externalInputKeyServiceManager.getClass().getDeclaredField("mExtKeyManager");
        mExtKeyManager1.setAccessible(true);
        mExtKeyManager1.set(externalInputKeyServiceManager, null);
        externalInputKeyServiceManager.unRegisteringExternalKeyInputService();
        verify(mExtKeyManager, never()).unsubscribeKeyLongPress(0,
                iExternalInputKeyServiceListener);
    }
    /**
     * @brief Method to test registerAsyncExternalInputKeyCallBack
     */
    @Test
    public void test_registerAsyncExternalInputKeyCallBack() throws Exception {
        ExternalInputKeyServiceManager externalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();
        externalInputKeyServiceManager.registerAsyncExternalInputKeyCallBack(mIPersonalAccountKeyCallback);
    }
    /**
     * @brief Method to test getInunregisterAsyncExternalInputKeyCallBackstance
     */
    @Test
    public void test_unRegisterAsyncExternalInputKeyCallBack() throws Exception {
        ExternalInputKeyServiceManager externalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();

        externalInputKeyServiceManager.unregisterAsyncExternalInputKeyCallBack(mIPersonalAccountKeyCallback);
    }
    /**
     * @brief Method to test unregisterAsyncExternalInputKeyCallBack
     */
    @Test
    public void test_unRegisterAsyncExternalInputKeyCallBack_null() throws Exception {
        ExternalInputKeyServiceManager externalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();
        externalInputKeyServiceManager.unregisterAsyncExternalInputKeyCallBack(null);
    }
    /**
     * @brief Method to test beginBroadcast
     */
    @Test
    public void test_beginBroadcast() throws Exception {
        ExternalInputKeyServiceManager externalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();
        externalInputKeyServiceManager.beginBroadcast();
    }

    /**
     * @brief Method to test finishBroadcast
     */
    @Test
    public void test_finishBroadcast() throws Exception {
        ExternalInputKeyServiceManager externalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();

        externalInputKeyServiceManager.finishBroadcast();
    }
    /**
     * @brief Method to test getInstance
     */
    @Test
    public void test_getExternalInputKeyCallbackList() throws Exception {
        ExternalInputKeyServiceManager externalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();

        Assert.assertNotNull(externalInputKeyServiceManager.getExternalInputKeyCallbackList());
    }
    /**
     * @brief Method to test setPersonalAccountHmiStatus
     */
    @Test
    public void test_setHMIStatus() throws Exception {
        ExternalInputKeyServiceManager externalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();

        externalInputKeyServiceManager.setPersonalAccountHmiStatus(true);

        Field fieldContext1 = externalInputKeyServiceManager.getClass().getDeclaredField("mIsPersonalAccountHmiVisible");
        fieldContext1.setAccessible(true);
        Object value = fieldContext1.get(externalInputKeyServiceManager);
        boolean status = (boolean) value;
        Assert.assertSame(true, status);

    }
    /**
     * @brief Method to test onScreenOffEvent
     */
    @Test
    public void test_onScreenOffEvent() throws Exception {
        ExternalInputKeyServiceManager externalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();
        externalInputKeyServiceManager.setPersonalAccountHmiStatus(true);
        Field field = externalInputKeyServiceManager.getClass().getDeclaredField("mIsBackKeySubscribed");
        field.setAccessible(true);
        field.set(externalInputKeyServiceManager, true);

        externalInputKeyServiceManager.onScreenOffEvent();
        verify(mExternalInputKeyServiceManager, never()).unRegisteringExternalKeyInputService();
    }
    /**
     * @brief Method to test onScreenOffEvent
     */
    @Test
    public void test_onScreenOffEvent_false() throws Exception {
        ExternalInputKeyServiceManager externalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();
        externalInputKeyServiceManager.setPersonalAccountHmiStatus(true);
        Field field = externalInputKeyServiceManager.getClass().getDeclaredField("mIsBackKeySubscribed");
        field.setAccessible(true);
        field.set(externalInputKeyServiceManager, false);

        externalInputKeyServiceManager.onScreenOffEvent();
        verify(mExternalInputKeyServiceManager, never()).unRegisteringExternalKeyInputService();
    }
    /**
     * @brief Method to test registeringExternalKeyInputService
     */
    @Test
    public void test_onScreenOnEvent() throws Exception {
        ExternalInputKeyServiceManager externalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();
        externalInputKeyServiceManager.setPersonalAccountHmiStatus(true);

        Field field = externalInputKeyServiceManager.getClass().getDeclaredField("mShouldSubscribeBackKey");
        field.setAccessible(true);
        field.set(externalInputKeyServiceManager, true);


        externalInputKeyServiceManager.onScreenOnEvent();
        verify(mExternalInputKeyServiceManager, never()).registeringExternalKeyInputService();
    }
    /**
     * @brief Method to test registeringExternalKeyInputService
     */
    @Test
    public void test_onScreenOnEventfalse() throws Exception {
        ExternalInputKeyServiceManager externalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();
        externalInputKeyServiceManager.setPersonalAccountHmiStatus(true);

        Field field = externalInputKeyServiceManager.getClass().getDeclaredField("mShouldSubscribeBackKey");
        field.setAccessible(true);
        field.set(externalInputKeyServiceManager, false);


        externalInputKeyServiceManager.onScreenOnEvent();
        verify(mExternalInputKeyServiceManager, never()).registeringExternalKeyInputService();
    }

    /**
     * @brief Method to test registeringBackKeyInputService
     */
    @Test
    public void test_registeringBackKeyInputService() throws Exception {
        ExternalInputKeyServiceManager externalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();

        Field fieldContext = externalInputKeyServiceManager.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(externalInputKeyServiceManager, mLogUtility);

        Field fieldContext1 = externalInputKeyServiceManager.getClass().getDeclaredField("mInputKeyEventListener");
        fieldContext1.setAccessible(true);
        fieldContext1.set(externalInputKeyServiceManager, iExternalInputKeyServiceListener);

        Field mExtKeyManager1 = externalInputKeyServiceManager.getClass().getDeclaredField("mExtKeyManager");
        mExtKeyManager1.setAccessible(true);
        mExtKeyManager1.set(externalInputKeyServiceManager, mExtKeyManager);
        externalInputKeyServiceManager.registeringBackKeyInputService();
        verify(mExtKeyManager, never()).subscribeKeyPress(null,
                iExternalInputKeyServiceListener);
    }
    /**
     * @brief Method to test registeringBackKeyInputService
     */
    @Test
    public void test_registeringBackKeyInputService_null() throws Exception {
        ExternalInputKeyServiceManager externalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();

        Field fieldContext = externalInputKeyServiceManager.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(externalInputKeyServiceManager, mLogUtility);

        Field fieldContext1 = externalInputKeyServiceManager.getClass().getDeclaredField("mInputKeyEventListener");
        fieldContext1.setAccessible(true);
        fieldContext1.set(externalInputKeyServiceManager, iExternalInputKeyServiceListener);

        Field mExtKeyManager1 = externalInputKeyServiceManager.getClass().getDeclaredField("mExtKeyManager");
        mExtKeyManager1.setAccessible(true);
        mExtKeyManager1.set(externalInputKeyServiceManager, null);
        externalInputKeyServiceManager.registeringBackKeyInputService();
        verify(mExtKeyManager, never()).subscribeKeyPress(null,
                iExternalInputKeyServiceListener);
    }
    /**
     * @brief Method to test unRegisteringBackKeyInputService
     */
    @Test
    public void test_unRegisteringBackKeyInputService() throws Exception {
        ExternalInputKeyServiceManager externalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();

        Field fieldContext = externalInputKeyServiceManager.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(externalInputKeyServiceManager, mLogUtility);

        Field fieldContext1 = externalInputKeyServiceManager.getClass().getDeclaredField("mInputKeyEventListener");
        fieldContext1.setAccessible(true);
        fieldContext1.set(externalInputKeyServiceManager, iExternalInputKeyServiceListener);

        Field mExtKeyManager1 = externalInputKeyServiceManager.getClass().getDeclaredField("mExtKeyManager");
        mExtKeyManager1.setAccessible(true);
        mExtKeyManager1.set(externalInputKeyServiceManager, mExtKeyManager);
        externalInputKeyServiceManager.unRegisteringBackKeyInputService();
        verify(mExtKeyManager, never()).subscribeKeyPress(null,
                iExternalInputKeyServiceListener);
    }
    /**
     * @brief Method to test unRegisteringBackKeyInputService
     */
    @Test
    public void test_unRegisteringBackKeyInputService_null() throws Exception {
        ExternalInputKeyServiceManager externalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();

        Field fieldContext = externalInputKeyServiceManager.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(externalInputKeyServiceManager, mLogUtility);

        Field fieldContext1 = externalInputKeyServiceManager.getClass().getDeclaredField("mInputKeyEventListener");
        fieldContext1.setAccessible(true);
        fieldContext1.set(externalInputKeyServiceManager, iExternalInputKeyServiceListener);

        Field mExtKeyManager1 = externalInputKeyServiceManager.getClass().getDeclaredField("mExtKeyManager");
        mExtKeyManager1.setAccessible(true);
        mExtKeyManager1.set(externalInputKeyServiceManager, null);
        externalInputKeyServiceManager.unRegisteringBackKeyInputService();
        verify(mExtKeyManager, never()).subscribeKeyPress(null,
                iExternalInputKeyServiceListener);
    }


}
