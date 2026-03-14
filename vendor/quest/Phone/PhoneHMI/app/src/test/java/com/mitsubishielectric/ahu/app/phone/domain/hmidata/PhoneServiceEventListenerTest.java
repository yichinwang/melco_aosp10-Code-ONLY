/**
 * @file      PhoneServiceEventListenerTest.java
 * @brief     Test class for PhoneServiceEventListener class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Aysha C N
 */

package com.mitsubishielectric.ahu.app.phone.domain.hmidata;


import android.os.IBinder;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.INotifyHMI;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.robolectric.RobolectricTestRunner;

import java.util.Arrays;

/**
 * @brief Class used for testing PhoneServiceEventListener class.
 *
 */
@RunWith(RobolectricTestRunner.class)
public class PhoneServiceEventListenerTest {

    /**
     * Instance of PhoneServiceEventListener.
     */
    @InjectMocks
    PhoneServiceEventListener mPhoneServiceEventListener;

    /**
     * Variable to store object of PhoneServiceEventHandler
     */
    @Mock
    private PhoneServiceEventHandler mPhoneServiceEventHandler;

    /**
     * Variable used for storing device id.
     */
    private static final String mDeviceId = "5C:F7:E6:A4:8C:D6";

    /**
     * Variable used for storing a text to search.
     */
    private String mSearchText ="";

    /**
     * @brief Method invoked initially for calling the constructor.
     *
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mPhoneServiceEventListener = new PhoneServiceEventListener(mPhoneServiceEventHandler);

    }

    /**
     * @brief Method for notifying search finished status.
     */
    @Test
    public void test_notifySearchFinished() {
        int searchResultCount = PhoneHmiConstants.DEFAULT_INDEX_ONE;
        int searchType = PhoneHmiConstants.SearchType.SEARCH_BY_NAME;
        mPhoneServiceEventListener.notifySearchFinished(mDeviceId, mSearchText, searchResultCount, searchType);
    }

    /**
     * @brief Method for test NotifyCallStatusChanged .
     */
    @Test
    public void test_notifyCallStatusChanged() throws Exception {
        mPhoneServiceEventListener.notifyCallStatusChanged(Arrays.<CallData>asList(new CallData(0,
                                                                                               "callNumber", 0, "deviceId", "telecomCallId", true, true, true, true)));
    }

    /**
     * @brief Method for test notifyCallStatusAppRestarted .
     */
    @Test
    public void test_notifyCallStatusAppRestarted() throws Exception {
        mPhoneServiceEventListener.notifyCallStatusAppRestarted(Arrays.<CallData>asList(new CallData(0,
                "callNumber", 0, "deviceId", "telecomCallId", true, true, true, true)));
    }

    /**
     * @brief Method for test NotifyCallDurationChanged .
     */
    @Test
    public void test_notifyCallDurationChanged() throws Exception {
        mPhoneServiceEventListener.notifyCallDurationChanged(0, 0L);
    }
    /**
     * @brief Method for  test NotifyMuteStatusChanged.
     */
    @Test
    public void test_notifyMuteStatusChanged() throws Exception {
        mPhoneServiceEventListener.notifyMuteStatusChanged();
    }
    /**
     * @brief Method for  test NotifyContactsListSizeChanged.
     */
    @Test
    public void test_notifyContactsListSizeChanged() throws Exception {
        mPhoneServiceEventListener.notifyContactsListSizeChanged("deviceId", 0);
    }
    /**
     * @brief Method for test NotifyRecentsListSizeChanged.
     */
    @Test
    public void test_notifyRecentsListSizeChanged() throws Exception {
        mPhoneServiceEventListener.notifyRecentsListSizeChanged("deviceId", 0);
    }
    /**
     * @brief Method for test NotifyVoiceRecognitionStatusChange .
     */
    @Test
    public void test_notifyVoiceRecognitionStatusChange() throws Exception {
        mPhoneServiceEventListener.notifyVoiceRecognitionStatusChange(0);
    }
    /**
     * @brief Method for test NotifyFavoriteUpdated .
     */
    @Test
    public void test_notifyFavoriteUpdated() throws Exception {
        mPhoneServiceEventListener.notifyFavoriteUpdated("deviceId", Arrays
                .<FavoriteContactData>asList(new FavoriteContactData()));
    }

    /**
     * @brief Method for test NotifyFavoriteUpdated .
     */
    @Test
    public void test_notifyFavoriteUpdatedNull() throws Exception {
        mPhoneServiceEventListener.notifyFavoriteUpdated("deviceId", null);
    }

    /**
     * @brief Method for test NotifyERestrictionStateChanged .
     */
    @Test
    public void test_notifyERestrictionStateChanged() throws Exception {
        mPhoneServiceEventListener.notifyERestrictionStateChanged(0, 0);
    }

    /**
     * @brief Method for test NotifyTuneKnobScrollRight.
     */
    @Test
    public void test_notifyTuneKnobScrollRight() throws Exception {
        mPhoneServiceEventListener.notifyTuneKnobScrollRight(0);
    }

    /**
     * @brief Method for test NotifyTuneKnobScrollLeft .
     */
    @Test
    public void test_notifyTuneKnobScrollLeft() throws Exception {
        mPhoneServiceEventListener.notifyTuneKnobScrollLeft(0);
    }

    /**
     * @brief Method for test NotifyTuneKnobBrowseEnter.
     */
    @Test
    public void test_notifyTuneKnobBrowseEnter() throws Exception {
        mPhoneServiceEventListener.notifyTuneKnobBrowseEnter();
    }

    /**
     * @brief Method for test NotifyVehiclePowerStatus.
     */
    @Test
    public void test_notifyVehiclePowerStatus() throws Exception {
        mPhoneServiceEventListener.notifyVehiclePowerStatus(0);
    }

    /**
     * @brief Method for test NotifyZeroRecentList.
     */
    @Test
    public void test_notifyZeroRecentList() throws Exception {
        mPhoneServiceEventListener.notifyZeroRecentList("deviceId");
    }

    /**
     * @brief Method for test NotifyEmergencyNumberChanged.
     */
    @Test
    public void test_notifyEmergencyNumberChanged() throws Exception {
        mPhoneServiceEventListener.notifyEmergencyNumberChanged(Arrays.<String>asList("String"));
    }

    /**
     * @brief Method for test AsInterface.
     */
    @Test
    public void test_asInterface() throws Exception {
        INotifyHMI result = PhoneServiceEventListener.asInterface(null);
    }

    /**
     * @brief Method for test OnTransact.
     */
    @Test
    public void test_asBinder() throws Exception {
        IBinder result = mPhoneServiceEventListener.asBinder();

    }
    /**
     * @brief Method for test OnTransact.
     */
    @Test
    public void test_onTransact() throws Exception {
        boolean result = mPhoneServiceEventListener.onTransact(0, null, null, 0);

    }
    /**
     * @brief Method for test AsInterface .
     */
    @Test
    public void test_asInterfaceFalse() throws Exception {
        INotifyHMI result = PhoneServiceEventListener.asInterface(null);

    }
    /**
     * @brief Method for test AsBinder .
     */
    @Test
    public void test_asBinderFalse() throws Exception {
        IBinder result = mPhoneServiceEventListener.asBinder();

    }

    /**
     * @brief Method for  test OnTransactFalse.
     */
    @Test
    public void test_onTransactFalse() throws Exception {
        boolean result = mPhoneServiceEventListener.onTransact(0, null, null, 0);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method for test notifyMissedCallsMessageStatus.
     */
    @Test
    public void test_notifyMissedCallsMessageStatus() throws Exception {
        mPhoneServiceEventListener.notifyMissedCallsMessageStatus(true);
    }

    /**
     * @brief Method for test notifyMicMuteStatusChanged.
     */
    @Test
    public void test_notifyMicMuteStatusChanged() throws Exception {
        mPhoneServiceEventListener.notifyMicMuteStatusChanged(0);
    }

    /**
     * @brief Method for test notifyMarketTypeChanged.
     */
    @Test
    public void test_notifyMarketTypeChanged() throws Exception {
        mPhoneServiceEventListener.notifyMarketTypeChanged(0);
    }

    /**
     * @brief Method for test notifyCpRecentListChanged.
     */
    @Test
    public void test_notifyCpRecentListChanged() throws Exception {
        mPhoneServiceEventListener.notifyCpRecentListChanged();
    }

    /**
     * @brief Method for test notifyCpFavoriteListChanged.
     */
    @Test
    public void test_notifyCpFavoriteListChanged() throws Exception {
        mPhoneServiceEventListener.notifyCpFavoriteListChanged();
    }

    /**
     * @brief Method for test notifyScreenOffStatus.
     */
    @Test
    public void test_notifyScreenOffStatus() throws Exception {
        mPhoneServiceEventListener.notifyScreenOffStatus(0);
    }
}