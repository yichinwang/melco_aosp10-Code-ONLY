/**
 * @file      PersonalAccountServiceEventListenerTest.java
 * @brief     Test class for PersonalAccountServiceEventListener class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chinchu Jose A
 */
package com.mitsubishielectric.ahu.app.phone.domain.hmidata;

import android.os.Message;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.HashMap;

import static org.mockito.Mockito.*;
/*
 *@brief   This class is for JUNIT testcases of  PersonalAccountServiceEventListener.
 */
@Config(manifest= Config.NONE)
@RunWith(RobolectricTestRunner.class)
public class PersonalAccountServiceEventListenerTest {

    /**
     * Instance of PersonalAccountServiceEventListener class.
     */
    PersonalAccountServiceEventListener personalAccountServiceEventListener;

    @Mock
    PersonalAccountServiceEventHandler mPersonalAccountServiceEventHandler;

    /**
     * @brief method used to set all object
     */
    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException {
        MockitoAnnotations.initMocks(this);
        personalAccountServiceEventListener = Whitebox.newInstance(
                PersonalAccountServiceEventListener.class);
        Field field = personalAccountServiceEventListener.getClass()
                .getDeclaredField("mLogUtility");
        field.setAccessible(true);
        field.set(personalAccountServiceEventListener, mock(LogUtility.class));

        Field field2 = personalAccountServiceEventListener.getClass()
                .getDeclaredField("mPersonalAccountServiceEventHandler");
        field2.setAccessible(true);
        field2.set(personalAccountServiceEventListener, mPersonalAccountServiceEventHandler);
    }

    /**
     * @brief Test function used to test NotifyPersonalAccountChange
     */
    @Test
    public void testNotifyPersonalAccountChange_INVALID() throws Exception {
        int updateStatus = -1;
        personalAccountServiceEventListener.notifyPersonalAccountChange(updateStatus);

        verifyNoInteractions(mPersonalAccountServiceEventHandler);
    }

    /**
     * @brief Test function used to test NotifyPersonalAccountChange
     */
    @Test
    public void testNotifyPersonalAccountChange_ACCOUNT_CHANGING() throws Exception {
        int updateStatus = PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGING;
        personalAccountServiceEventListener.notifyPersonalAccountChange(updateStatus);

        verifyNoInteractions(mPersonalAccountServiceEventHandler);
    }

    /**
     * @brief Test function used to test NotifyPersonalAccountChange
     */
    @Test
    public void testNotifyPersonalAccountChange_ACCOUNT_LOADED() throws Exception {
        int updateStatus = PersonalAccountListenerConstants.OperationStatus.ACCOUNT_LOADED;
        personalAccountServiceEventListener.notifyPersonalAccountChange(updateStatus);

        verify(mPersonalAccountServiceEventHandler, times(1))
                .sendMessage(getMessage(updateStatus));
    }

    private Message getMessage(int updateStatus) {
        HashMap<String, Integer> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_PERSONAL_ACT_UPDATE_STATUS, updateStatus);
        return mPersonalAccountServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_PERSONAL_ACCOUNT_CHANGE, hashMap);
    }

}

