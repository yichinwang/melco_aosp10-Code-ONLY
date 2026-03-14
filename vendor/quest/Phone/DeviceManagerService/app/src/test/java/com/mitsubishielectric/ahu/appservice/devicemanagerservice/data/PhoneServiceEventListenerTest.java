/**
 * @file        DeviceManagerServiceTest.java
 * @brief       This file is for JUNIT testcases of DeviceManagerService
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sumesh S S
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.TbmServiceManager;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.INotifyHMI;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief This class is for JUNIT testcases of PhoneServiceEventListener
 *
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, PhoneServiceEventHandler.class, PhoneServiceEventListener.class})
public class PhoneServiceEventListenerTest {

    /**
     * Instance of PhoneCallbackManagerModel
     */
    @Mock
    PhoneCallbackManagerModel mPhoneCallbackManagerModel;

    /**
     * Instance of PhoneServiceEventHandler
     */
    PhoneServiceEventHandler mPhoneServiceEventHandler;

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of PhoneServiceEventListener
     */
    PhoneServiceEventListener phoneServiceEventListener;

    /**
     * @brief This method will run to
     *         initialise the member variables berfore running test
     */
    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(PhoneServiceEventHandler.class));
        suppress(constructor(PhoneServiceEventListener.class));
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
       // mLogUtility = mock(LogUtility.class);
       // setPrivateField("mLogUtility",mLogUtility);
        mPhoneServiceEventHandler = new PhoneServiceEventHandler(mPhoneCallbackManagerModel);
        phoneServiceEventListener = new PhoneServiceEventListener(mPhoneServiceEventHandler);
    }

    /**
     * @brief Test case for NotifyCallDurationChanged method
     */
    @Test
    public void test_notifyCallDurationChanged() throws Exception {
        phoneServiceEventListener.notifyCallDurationChanged(0, 0L);
    }

    /**
     * @brief Test case for otifyMuteStatusChanged
     */
    @Test
    public void test_notifyMuteStatusChanged() throws Exception {
        phoneServiceEventListener.notifyMuteStatusChanged();
    }

    /**
     * @brief Test case for NotifyContactsListSizeChanged
     */
    @Test
    public void test_notifyContactsListSizeChanged() throws Exception {
        phoneServiceEventListener.notifyContactsListSizeChanged("deviceId", 0);
    }

    /**
     * @brief Test case for NotifyRecentsListSizeChanged
     */
    @Test
    public void test_notifyRecentsListSizeChanged() throws Exception {
        phoneServiceEventListener.notifyRecentsListSizeChanged("deviceId", 0);
    }

    /**
     * @brief Test case for notifyVoiceRecognitionStatusChange
     */
    @Test
    public void test_notifyVoiceRecognitionStatusChange() throws Exception {
        phoneServiceEventListener.notifyVoiceRecognitionStatusChange(0);
    }

    /**
     * @brief Test case for notifyFavoriteUpdated
     */
    @Test
    public void test_notifyFavoriteUpdated() throws Exception {
        phoneServiceEventListener.notifyFavoriteUpdated("deviceId", Arrays.asList(new FavoriteContactData()));
    }

    /**
     * @brief Test case for notifySearchFinished
     */
    @Test
    public void test_notifySearchFinished() throws Exception {
        phoneServiceEventListener.notifySearchFinished("deviceId", "searchText", 0, 0);
    }

    /**
     * @brief Test case for notifyERestrictionStateChanged
     */
    @Test
    public void test_notifyERestrictionStateChanged() throws Exception {
        phoneServiceEventListener.notifyERestrictionStateChanged(0, 0);
    }

    /**
     * @brief Test case for notifyTuneKnobScrollRight
     */
    @Test
    public void test_notifyTuneKnobScrollRight() throws Exception {
        phoneServiceEventListener.notifyTuneKnobScrollRight(0);
    }

    /**
     * @brief Test case for notifyTuneKnobScrollLeft
     */
    @Test
    public void test_notifyTuneKnobScrollLeft() throws Exception {
        phoneServiceEventListener.notifyTuneKnobScrollLeft(0);
    }

    /**
     * @brief Test case for notifyTuneKnobBrowseEnter
     */
    @Test
    public void test_notifyTuneKnobBrowseEnter() throws Exception {
        phoneServiceEventListener.notifyTuneKnobBrowseEnter();
    }

    /**
     * @brief Test case for notifyVehiclePowerStatus
     */
    @Test
    public void test_notifyVehiclePowerStatus() throws Exception {
        phoneServiceEventListener.notifyVehiclePowerStatus(0);
    }

    /**
     * @brief Test case for notifyZeroRecentList
     */
    @Test
    public void test_notifyZeroRecentList() throws Exception {
        phoneServiceEventListener.notifyZeroRecentList("deviceId");
    }

    /**
     * @brief Test case for notifyEmergencyNumberChanged
     */
    @Test
    public void test_notifyEmergencyNumberChanged() throws Exception {
        phoneServiceEventListener.notifyEmergencyNumberChanged(Arrays.asList("String"));
    }

    /**
     * @brief Test case for notifyMissedCallsMessageStatus
     */
    @Test
    public void test_notifyMissedCallsMessageStatus() throws Exception {
        phoneServiceEventListener.notifyMissedCallsMessageStatus(true);
    }

    /**
     * @brief Test case for notifyCpRecentListChanged
     */
    @Test
    public void test_notifyCpRecentListChanged() throws Exception {
        phoneServiceEventListener.notifyCpRecentListChanged();
    }

    /**
     * @brief Test case for notifyCpFavoriteListChanged
     */
    @Test
    public void test_notifyCpFavoriteListChanged() throws Exception {
        phoneServiceEventListener.notifyCpFavoriteListChanged();
    }

    /**
     * @brief Test case for notifyScreenOffStatus
     */
    @Test
    public void test_notifyScreenOffStatus() throws Exception {
        phoneServiceEventListener.notifyScreenOffStatus(1);
    }

    /**
     * @brief Test case for notifyMicMuteStatusChanged
     */
    @Test
    public void test_notifyMicMuteStatusChanged() throws Exception {
        phoneServiceEventListener.notifyMicMuteStatusChanged(1);
    }

    /**
     * @brief Test case for notifyMarketTypeChanged
     */
    @Test
    public void test_notifyMarketTypeChanged() throws Exception {
        phoneServiceEventListener.notifyMarketTypeChanged(1);
    }

    /**
     * @brief Test case for notifyCallStatusAppRestarted
     */
    @Test
    public void test_notifyCallStatusAppRestarted() throws Exception {
        List<CallData>  callDataList = new ArrayList<>();
        phoneServiceEventListener.notifyCallStatusAppRestarted(callDataList);
    }

    /**
     * @brief Method to set value to private fields in PhoneServiceEventListener}
     * @param fieldName: Name of the field
     * @param value: Value for the field
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = phoneServiceEventListener.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(phoneServiceEventListener, value);
    }
}

