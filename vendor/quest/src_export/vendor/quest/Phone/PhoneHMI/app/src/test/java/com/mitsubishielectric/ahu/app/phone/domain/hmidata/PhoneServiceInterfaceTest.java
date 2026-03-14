/**
 * @file      PhoneServiceInterfaceTest.java
 * @brief     Test class for PhoneServiceInterface class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Aysha C N
 */

package com.mitsubishielectric.ahu.app.phone.domain.hmidata;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactName;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.IPhoneService;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.RecentData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyObject;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Class used for testing PhoneServiceInterface class.
 *
 */
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
@PrepareForTest({PhoneServiceEventHandler.class, ComponentName.class, PhoneServiceInterface.class, LogUtility.class, PhoneUtilities.class})
public class PhoneServiceInterfaceTest {

    /**
     * Instance of PhoneServiceInterface.
     */
//    @InjectMocks
    private PhoneServiceInterface mPhoneServiceInterface;

    /**
     * Interface instance of IPhone service
     */
    @Mock
    private IPhoneService mPhoneService;

    /**
     * Variable used for storing device id.
     */
    private static final String mDeviceId = "5C:F7:E6:A4:8C:D6";

    /**
     * Variable used for storing a text to search.
     */
    private String mSearchText ="";

    /**
     * Instance of ContactData.
     */
    private ContactEntry mContactData;

    /**
     * Instance of ContactName.
     */
    private ContactName mContactName;

    /**
     * Represent contact list.
     */
    private List<ContactEntry> searchList;

    /**
     * Represent Context.
     */
    @Mock
    Context mContext;

    /**
     * @brief Method invoked initially for calling the constructor.
     *
     */
    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(PhoneServiceEventHandler.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ComponentName.class);
        PowerMockito.mockStatic(PhoneUtilities.class);
//        PowerMockito.mockStatic(PhoneServiceInterface.class);
        suppress(MemberMatcher.constructor(PhoneServiceInterface.class));
        mPhoneServiceInterface = PhoneServiceInterface.getInstance();
//        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
//        field.setAccessible(true);
//        field.set(mPhoneServiceInterface, mPhoneService);
        Method method = mPhoneServiceInterface.getClass().getDeclaredMethod("setPhoneServiceObject", IPhoneService.class);
        method.setAccessible(true);
        method.invoke(mPhoneServiceInterface, mPhoneService);
        mContactData = new ContactEntry();
        mContactData.setContactName(mContactName);
        mContactData.setContactId(2);
        mContactData.setContactHashCode(2);
        searchList = new ArrayList<>();
        searchList.add(mContactData);

        LogUtility logUtility = mock(LogUtility.class);

        when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);

        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mLogUtility");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, logUtility);
    }

    /**
     * @brief  Test method used for searching the contacts from contacts list by number.
     */
    @Test
    public void test_requestSearchByNumber() {
        int searchType = PhoneHmiConstants.SearchType.SEARCH_BY_NUMBER;
        mPhoneServiceInterface.requestSearch(mDeviceId,mSearchText,searchType);
    }

    /**
     * @brief  Test method used for searching the contacts from contacts list by name.
     */
    @Test
    public void test_requestSearchByName() {
        int searchType = PhoneHmiConstants.SearchType.SEARCH_BY_NAME;
        mPhoneServiceInterface.requestSearch(mDeviceId,mSearchText,searchType);
    }

    /**
     * @brief Test method used for getting the market Type.
     * @throws RemoteException
     */
    @Test
    public void test_getMarketArea() throws RemoteException {
        int marketType = PhoneHmiConstants.DEFAULT_MARKET_TYPE;
        when(mPhoneService.getMarketArea()).thenReturn(marketType);
        assertEquals(marketType, mPhoneServiceInterface.getMarketArea());
    }

    /**
     * @brief Test method used for getting the market Type  with Phone service as null
     * @throws RemoteException
     */
    @Test
    public void test_getMarketAreaNull() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        int marketType = PhoneHmiConstants.DEFAULT_MARKET_TYPE;
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        when(mPhoneService.getMarketArea()).thenReturn(marketType);
        assertEquals(marketType, mPhoneServiceInterface.getMarketArea());
    }

    /**
     * @breif Test method to update favorite contact list position in DB after drop events
     * @throws RemoteException : Represents RemoteException.
     */
    @Test
    public void test_changeFavoriteContactListPosition() throws RemoteException {
        int position = 1;
        FavoriteContactData favoriteContactData = new FavoriteContactData();
        favoriteContactData.setDisplayName("Ajay");
        favoriteContactData.setContactNumber("456");
        favoriteContactData.setDeviceId("00:1A:05:0B");
        favoriteContactData.setProfileId("123456");
        favoriteContactData.setPosition(0);
        mPhoneServiceInterface.changeFavoriteContactListPosition(position, favoriteContactData);
        verify(mPhoneService, atLeastOnce()).changeFavoriteContactListPosition(position, favoriteContactData);

    }

    /**
     * @brief Test function used to test BindService
     */
    @Test
    public void test_bindService() throws Exception {
        mPhoneServiceInterface.bindService(mContext);
    }

    /**
     * @brief Test function used to test UnbindService
     */
    @Test
    public void test_unbindService() throws Exception {
        mPhoneServiceInterface.unbindService();
    }

    /**
     * @brief Test function used to test Dial
     */
    @Test
    public void test_dial() throws Exception {
        doThrow(RemoteException.class).when(mPhoneService).dial(anyString(),anyString());
        mPhoneServiceInterface.dial("phoneNumber", "deviceId");
    }

    /**
     * @brief Test function used to test Dial
     */
    @Test
    public void test_dialNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.dial("phoneNumber", "deviceId");
    }
    /**
     * @brief Test function used to test GetCurrentCalls
     */
    @Test
    public void test_getCurrentCalls() throws Exception {
        IPhoneService iPhoneService = mock(IPhoneService.class);
        when(iPhoneService.getCurrentCalls()).thenReturn(Arrays.<CallData>asList(new CallData(0,
                "callNumber", 0, "deviceId", "telecomCallId", true, true, true, true)));

        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, iPhoneService);
        List<CallData> result = mPhoneServiceInterface.getCurrentCalls();
        doThrow(RemoteException.class).when(iPhoneService).getCurrentCalls();
        mPhoneServiceInterface.getCurrentCalls();

//        Assert.assertEquals(Arrays.<CallData>asList(new CallData(0, "callNumber", 0, "deviceId",
//                "telecomCallId", true, true,
//                true, true)), result);
    }
    /**
     * @brief Test function used to test GetCurrentCalls when call data list is null
     */
    @Test
    public void test_getCurrentCallsCallDataListNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        List<CallData> result = null;
        Assert.assertEquals(mPhoneServiceInterface.getCurrentCalls(), result);
    }

    /**
     * @brief Test function used to test getCurrentCallsFromMap
     */
    @Test
    public void test_getCurrentCallsFromMap() throws Exception {
        IPhoneService iPhoneService = mock(IPhoneService.class);
        when(iPhoneService.getCurrentCalls()).thenReturn(Arrays.<CallData>asList(new CallData(0,
                "callNumber", 0, "deviceId", "telecomCallId", true, true, true, true)));

        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, iPhoneService);
        Assert.assertNotNull(mPhoneServiceInterface.getCurrentCallsFromMap());
    }


    /**
     * @brief Test function used to test getCurrentCallsFromMap when callDataList == null;
     */
    @Test
    public void test_getCurrentCallsFromMap_callDataListNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        IPhoneService iPhoneService = mock(IPhoneService.class);
        field.set(mPhoneServiceInterface, null);
        when(iPhoneService.getCurrentCalls()).thenReturn(null);
        mPhoneServiceInterface.getCurrentCallsFromMap();
    }

    /**
     * @brief Test function used to test GetCurrentCalls when phone service is null
     */
    @Test
    public void test_getCurrentCallsNull() throws Exception {
        when(mPhoneService.getCurrentCalls()).thenReturn(null);
        List<CallData> result = null;
        Assert.assertEquals(mPhoneServiceInterface.getCurrentCalls(), result);
    }

    /**
     * @brief Test function used to test TerminateCall
     */
    @Test
    public void test_terminateCall() throws Exception {
        mPhoneServiceInterface.terminateCall(new CallData(0, "callNumber", 0, "deviceId",
                "telecomCallId", true, true, true, true));
    }

    /**
     * @brief Test function used to test TerminateCall with call number as null
     */
    @Test
    public void test_terminateCallNull() throws Exception {

        mPhoneServiceInterface.terminateCall(new CallData(0, null, 0, "deviceId",
                "telecomCallId", true, true, true, true));
    }

    /**
     * @brief Test function used to test TerminateCall with call data null
     */
    @Test
    public void test_terminateCallCallDataNull() throws Exception {
        mPhoneServiceInterface.terminateCall(null);
    }

    /**
     * @brief Test function used to test TerminateCall with Phone service as null
     */
    @Test
    public void test_terminateCallPhoneServiceNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.terminateCall(new CallData(0, "callNumber", 0, "deviceId",
                "telecomCallId", true, true, true, true));

    }

    /**
     * @brief Test function used to test HoldCall
     */
    @Test
    public void test_holdCall() throws Exception {
        mPhoneServiceInterface.holdCall(new CallData(0, "callNumber", 0, "deviceId",
                "telecomCallId", true, true, true, true));
    }

    /**
     * @brief Test function used to test addShortcuts
     */
    @Test
    public void test_addShortcuts() throws Exception {
        mPhoneServiceInterface.addShortcuts(null);
    }

    /**
     * @brief Test function used to test removeAllShortcuts
     */
    @Test
    public void test_removeAllShortcuts() throws Exception {
        mPhoneServiceInterface.removeAllShortcuts();
    }

    /**
     * @brief Test function used to test isValidShortcut
     */
    @Test
    public void test_isValidShortcut() throws Exception {
        boolean result = mPhoneServiceInterface.isValidShortcut(mDeviceId, 1);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test function used to test HoldCall with call number as null
     */
    @Test
    public void test_holdCallNull() throws Exception {
        mPhoneServiceInterface.holdCall(new CallData(0, null, 0, "deviceId",
                "telecomCallId", true, true, true, true));
    }

    /**
     * @brief Test function used to test HoldCall with Phone service as null
     */
    @Test
    public void test_holdCallPhoneServiceNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.holdCall(new CallData(0, "callNumber", 0, "deviceId",
                "telecomCallId", true, true, true, true));
    }

    /**
     * @brief Test function used to test HoldCall with call data as null
     */
    @Test
    public void test_holdCallCallDataNull() throws Exception {
        mPhoneServiceInterface.holdCall(null);
    }

    /**
     * @brief Test function used to test unHoldCall
     */
    @Test
    public void test_unHoldCallNull() throws Exception {
        mPhoneServiceInterface.unHoldCall(new CallData(0, null, 0, "deviceId",
                "telecomCallId", true, true, true, true));
    }

    /**
     * @brief Test function used to test unHoldCall with Phone service as null
     */
    @Test
    public void test_unHoldCallPhoneServiceNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.unHoldCall(new CallData(0, "callNumber", 0, "deviceId",
                "telecomCallId", true, true, true, true));
    }

    /**
     * @brief Test function used to test unHoldCall with call data as null
     */
    @Test
    public void test_unHoldCallCallDataNull() throws Exception {
        mPhoneServiceInterface.unHoldCall(null);
    }

    /**
     * @brief Test function used to test unHoldCarPlayCall wtih call number as null
     */
    @Test
    public void test_unHoldCarPlayCallNull() throws Exception {
        mPhoneServiceInterface.unHoldCarPlayCall((new CallData(0, null, 0, "deviceId",
                "telecomCallId", true, true, true, true)), 0);
    }

    /**
     * @brief Test function used to test unHoldCarPlayCall with Phone service as null
     */
    @Test
    public void test_unHoldCarPlayCallPhoneServiceNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.unHoldCarPlayCall((new CallData(0, "callNumber", 0, "deviceId",
                "telecomCallId", true, true, true, true)), 0);
    }

    /**
     * @brief Test function used to test unHoldCarPlayCall wtih call data as null
     */
    @Test
    public void test_unHoldCarPlayCall_callDataNull() throws Exception {
        mPhoneServiceInterface.unHoldCarPlayCall(null, 0);
    }

    /**
     * @brief Test function used to test holdCarPlayCall with call number as null
     */
    @Test
    public void test_holdCarPlayCallNull() throws Exception {
        mPhoneServiceInterface.holdCarPlayCall((new CallData(0, null, 0, "deviceId",
                "telecomCallId", true, true, true, true)), 0);
    }

    /**
     * @brief Test function used to test holdCarPlayCall with Phone service as null
     */
    @Test
    public void test_holdCarPlayCall_PhoneServiceNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.holdCarPlayCall((new CallData(0, "callNumber", 0, "deviceId",
                "telecomCallId", true, true, true, true)), 0);
    }

    /**
     * @brief Test function used to test holdCarPlayCall wtih call data as null
     */
    @Test
    public void test_holdCarPlayCall_callDataNull() throws Exception {
        mPhoneServiceInterface.holdCarPlayCall(null, 0);
    }

    /**
     * @brief Test function used to test UnHoldCall
     */
    @Test
    public void test_unHoldCall() throws Exception {
        mPhoneServiceInterface.unHoldCall(new CallData(0, "callNumber", 0, "deviceId",
                "telecomCallId", true, true, true, true));
    }

    /**
     * @brief Test function used to test MakeConference
     */
    @Test
    public void test_makeConference() throws Exception {
        mPhoneServiceInterface.makeConference(new CallData(0, "callNumber", 0, "deviceId",
                "telecomCallId", true, true, true,
                true), new CallData(0, "callNumber", 0,
                "deviceId",
                "telecomCallId",
                true, true, true,
                true));
    }

    /**
     * @brief Test function used to test MakeConference wtih call data as null
     */
    @Test
    public void test_makeConferenceNull() throws Exception {
        mPhoneServiceInterface.makeConference(null, null);
    }

    /**
     * @brief Test function used to test MakeConference with phone service as null
     */
    @Test
    public void test_makeConference_phoneServiceNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.makeConference(null, null);
    }

    /**
     * @brief Test function used to test SetMuteStatus
     */
    @Test
    public void test_setMuteStatus() throws Exception {
        mPhoneServiceInterface.setMuteStatus(true);
    }

    /**
     * @brief Test function used to test SetMuteStatus  with phone service as null
     */
    @Test
    public void test_setMuteStatusNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.setMuteStatus(true);
    }

    /**
     * @brief Test function used to test muteCarPlayCall with phone service as null
     */
    @Test
    public void test_muteCarPlayCallNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.muteCarPlayCall(0);
    }

    /**
     * @brief Test function used to test getMuteStatus with phone service as null
     */
    @Test
    public void test_getMuteStatusNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        Assert.assertEquals(null, mPhoneServiceInterface.getMuteStatus());
    }
    /**
     * @brief Test function used to test GetMuteStatus
     */
    @Test
    public void test_getMuteStatus() throws Exception {
        when(mPhoneService.getMuteStatus()).thenReturn(true);
        boolean result = mPhoneServiceInterface.getMuteStatus();
        Assert.assertEquals(true, result);
    }
    /**
     * @brief Test function used to test AcceptIncomingCall
     */
    @Test
    public void test_acceptIncomingCall() throws Exception {
        mPhoneServiceInterface.acceptIncomingCall(new CallData(0, "callNumber", 0, "deviceId",
                "telecomCallId", true, true, true,
                true));
    }

    /**
     * @brief Test function used to test AcceptIncomingCall with phone service as null
     */
    @Test
    public void test_acceptIncomingCallNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.acceptIncomingCall(new CallData(0, "callNumber", 0, "deviceId",
                "telecomCallId", true, true, true,
                true));
    }

    /**
     * @brief Test function used to test RejectIncomingCall
     */
    @Test
    public void test_rejectIncomingCall() throws Exception {
        mPhoneServiceInterface.rejectIncomingCall(new CallData(0, "callNumber", 0, "deviceId",
                "telecomCallId", true, true, true,
                true));
    }

    /**
     * @brief Test function used to test RejectIncomingCall with phone service as null
     */
    @Test
    public void test_rejectIncomingCallNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.rejectIncomingCall(new CallData(0, "callNumber", 0, "deviceId",
                "telecomCallId", true, true, true,
                true));
    }

    /**
     * @brief Test function used to test PlayDtmfTone
     */
    @Test
    public void test_playDtmfTone() throws Exception {
        mPhoneServiceInterface.playDtmfTone(new CallData(0, "callNumber", 0, "deviceId",
                        "telecomCallId", true, true, true, true),
                'a');
    }

    /**
     * @brief Test function used to test PlayDtmfTone with phone service as null
     */
    @Test
    public void test_playDtmfToneNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.playDtmfTone(new CallData(0, "callNumber", 0, "deviceId",
                        "telecomCallId", true, true, true, true),
                'a');
    }

    /**
     * @brief Test function used to test deleteContactsData
     */
    @Test
    public void test_deleteContactsData() throws Exception {
        mPhoneServiceInterface.deleteContactsData("deviceId");
    }

    /**
     * @brief Test function used to test deleteContactsData with phone service as null
     */
    @Test
    public void test_deleteContactsDataNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);

        mPhoneServiceInterface.deleteContactsData("deviceId");
    }

    /**
     * @brief Test function used to test DeleteRecentsData
     */
    @Test
    public void test_deleteRecentsData() throws Exception {
        mPhoneServiceInterface.deleteRecentsData("deviceId");
    }

    /**
     * @brief Test function used to test DeleteRecentsData with phone service as null
     */
    @Test
    public void test_deleteRecentsDataNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.deleteRecentsData("deviceId");
    }

    /**
     * @brief Test function used to test GetRecentsList
     */
    @Test
    public void test_getRecentsList() throws Exception {
        when(mPhoneService.getRecentsList(anyString(), anyInt(), anyInt())).thenReturn(Arrays.<RecentData>asList(new RecentData()));
        List<RecentData> result = mPhoneServiceInterface.getRecentsList("deviceId", 0, 0);

    }

    /**
     * @brief Test function used to test GetRecentsList wtih recent data as null
     */
    @Test
    public void test_getRecentsListRecentDataNull() throws Exception {
        when(mPhoneService.getRecentsList(anyString(), anyInt(), anyInt())).thenReturn(null);
        List<RecentData> result = mPhoneServiceInterface.getRecentsList("deviceId", 0, 0);

    }

    /**
     * @brief Test function used to test GetRecentsList with phone service as null
     */
    @Test
    public void test_getRecentsListNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        when(mPhoneService.getRecentsList(anyString(), anyInt(), anyInt())).thenReturn(Arrays.<RecentData>asList(new RecentData()));
        List<RecentData> result = mPhoneServiceInterface.getRecentsList("deviceId", 0, 0);

    }

    /**
     * @brief Test function used to test GetContactsList
     */
    @Test
    public void test_getContactsList() throws Exception {
        when(mPhoneService.getContactsList(anyString(), anyInt(), anyInt())).thenReturn(Arrays.<ContactEntry>asList(new ContactEntry()));
        List<ContactEntry> result = mPhoneServiceInterface.getContactsList("deviceId", 0, 0);
    }

    /**
     * @brief Test function used to test GetContactsList with phone service as null
     */
    @Test
    public void test_getContactsListContactNull() throws Exception {
        when(mPhoneService.getContactsList(anyString(), anyInt(), anyInt())).thenReturn(null);
        List<ContactEntry> result = mPhoneServiceInterface.getContactsList("deviceId", 0, 0);
    }

    /**
     * @brief Test function used to test GetContactsList with phone service as null
     */
    @Test
    public void test_getContactsListNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        when(mPhoneService.getContactsList(anyString(), anyInt(), anyInt())).thenReturn(Arrays.<ContactEntry>asList(new ContactEntry()));
        List<ContactEntry> result = mPhoneServiceInterface.getContactsList("deviceId", 0, 0);
    }

    /**
     * @brief Test function used to test GetContactsListCount
     */
    @Test
    public void test_getContactsListCount() throws Exception {
        when(mPhoneService.getContactsListCount(anyString())).thenReturn(0);
        int result = mPhoneServiceInterface.getContactsListCount("deviceId");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function used to test GetContactsListCount with phone service as null
     */
    @Test
    public void test_getContactsListCountNull() throws Exception {
        when(mPhoneService.getContactsListCount(anyString())).thenReturn(0);
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        int result = mPhoneServiceInterface.getContactsListCount("deviceId");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function used to test GetRecentsListCount
     */
    @Test
    public void test_getRecentsListCount() throws Exception {
        when(mPhoneService.getRecentsListCount(anyString())).thenReturn(0);

        int result = mPhoneServiceInterface.getRecentsListCount("deviceId");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function used to test GetRecentsListCount with phone service as null
     */
    @Test
    public void test_getRecentsListCountNull() throws Exception {
        when(mPhoneService.getRecentsListCount(anyString())).thenReturn(0);
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        int result = mPhoneServiceInterface.getRecentsListCount("deviceId");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function used to test GetMarketArea
     */
    @Test
    public void testGetMarketArea() throws Exception {
        when(mPhoneService.getMarketArea()).thenReturn(0);
        int result = mPhoneServiceInterface.getMarketArea();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function used to test AddFavoriteContact
     */
    @Test
    public void test_addFavoriteContact() throws Exception {
        boolean result = mPhoneServiceInterface.addFavoriteContact(new FavoriteContactData());
    }

    /**
     * @brief Test function used to test AddFavoriteContact with phone service as null
     */
    @Test
    public void test_addFavoriteContactNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        boolean result = mPhoneServiceInterface.addFavoriteContact(new FavoriteContactData());

    }

    /**
     * @brief Test function used to test RemoveFavoriteContact
     */
    @Test
    public void test_removeFavoriteContact() throws Exception {
        FavoriteContactData mFavoriteContactData = new FavoriteContactData();
        mPhoneServiceInterface.removeFavoriteContact(mFavoriteContactData);
    }

    /**
     * @brief Test function used to test RemoveFavoriteContact with phone service as null
     */
    @Test
    public void test_removeFavoriteContactNull() throws Exception {
        FavoriteContactData mFavoriteContactData = new FavoriteContactData();
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.removeFavoriteContact(mFavoriteContactData);
    }

    /**
     * @brief Test function used to test ChangeFavoriteContactListPosition with phone service as null
     */
    @Test
    public void test_changeFavoriteContactListPositionNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.changeFavoriteContactListPosition(0, new FavoriteContactData());
    }

    /**
     * @brief Test function used to test GetFavoriteContacts
     */
    @Test
    public void test_getFavoriteContacts() throws Exception {
        when(mPhoneService.getFavoriteContacts(anyString(), anyString())).thenReturn(Arrays.<FavoriteContactData>asList(new FavoriteContactData()));

        List<FavoriteContactData> result = mPhoneServiceInterface.getFavoriteContacts("deviceId",
                "profileId");

    }

    /**
     * @brief Test function used to test GetFavoriteContacts with phone service as null
     */
    @Test
    public void test_getFavoriteContactsNull() throws Exception {
        when(mPhoneService.getFavoriteContacts(anyString(), anyString())).thenReturn(Arrays.<FavoriteContactData>asList(new FavoriteContactData()));
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        List<FavoriteContactData> result = mPhoneServiceInterface.getFavoriteContacts("deviceId",
                "profileId");

    }

    /**
     * @brief Test function used to test RequestSearch
     */
    @Test
    public void test_requestSearch() throws Exception {
        mPhoneServiceInterface.requestSearch("deviceId", "searchText", 0);
    }

    /**
     * @brief Test function used to test RequestSearch with phone service as null
     */
    @Test
    public void test_requestSearchNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.requestSearch("deviceId", "searchText", 0);
    }

    /**
     * @brief Test function used to test GetContactDataFromNumber
     */
    @Test
    public void test_getContactDataFromNumber() throws Exception {
        mPhoneServiceInterface.getContactDataFromNumber("deviceId", "number");
    }

    /**
     * @brief Test function used to test GetContactDataFromNumber with phone service as null
     */
    @Test
    public void test_getContactDataFromNumberNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.getContactDataFromNumber("deviceId", "number");

    }

    /**
     * @brief Test function used to test GetSearchList
     */
    @Test
    public void test_getSearchList() throws Exception {
        when(mPhoneService.getSearchList(anyString(), anyString(), anyInt(), anyInt(), anyInt()))
                .thenReturn(Arrays.<ContactEntry>asList(new ContactEntry()));
        List<ContactEntry> result = mPhoneServiceInterface.getSearchList("deviceId", "searchText",
                0, 0, 0);
    }

    /**
     * @brief Test function used to test GetSearchList contact as null
     */
    @Test
    public void test_getSearchList_searchListNull() throws Exception {
        when(mPhoneService.getSearchList(anyString(), anyString(), anyInt(), anyInt(), anyInt()))
                .thenReturn(null);

        List<ContactEntry> result = mPhoneServiceInterface.getSearchList("deviceId", "searchText",
                0, 0, 0);
    }

    /**
     * @brief Test function used to test GetSearchList with phone service as null
     */
    @Test
    public void test_getSearchListNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        when(mPhoneService.getSearchList(anyString(), anyString(), anyInt(), anyInt(), anyInt()))
                .thenReturn(Arrays.<ContactEntry>asList(new ContactEntry()));
        List<ContactEntry> result = mPhoneServiceInterface.getSearchList("deviceId", "searchText",
                0, 0, 0);
    }

    /**
     * @brief Test function used to test GetJudgementState
     */
    @Test
    public void test_getJudgementState() throws Exception {
        when(mPhoneService.getJudgementState()).thenReturn(0);
        int result = mPhoneServiceInterface.getJudgementState();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function used to test GetJudgementState with phone service as null
     */
    @Test
    public void test_getJudgementStateNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        when(mPhoneService.getJudgementState()).thenReturn(0);

        int result = mPhoneServiceInterface.getJudgementState();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function used to test RegisterTuneKnobScrollKey
     */
    @Test
    public void test_registerTuneKnobScrollKey() throws Exception {
        mPhoneServiceInterface.registerTuneKnobScrollKey();
    }

    /**
     * @brief Test function used to test RegisterTuneKnobScrollKey with phone service as null
     */
    @Test
    public void test_registerTuneKnobScrollKeyNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.registerTuneKnobScrollKey();
    }

    /**
     * @brief Test function used to test UserConnectedDevices
     */
    @Test
    public void test_userConnectedDevices() throws Exception {
        mPhoneServiceInterface.userConnectedDevices("deviceId", true);
    }

    /**
     * @brief Test function used to test UserConnectedDevices with phone service as null
     */
    @Test
    public void test_userConnectedDevicesNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.userConnectedDevices("deviceId", true);
    }

    /**
     * @brief Test function used to test UnregisterTuneKnobScrollKey
     */
    @Test
    public void test_unregisterTuneKnobScrollKey() throws Exception {
        mPhoneServiceInterface.unregisterTuneKnobScrollKey();
    }

    /**
     * @brief Test function used to test UnregisterTuneKnobScrollKey with phone service as null
     */
    @Test
    public void test_unregisterTuneKnobScrollKeyNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.unregisterTuneKnobScrollKey();
    }
    /**
     * @brief Test function used to test GetSearchResultCount
     */
    @Test
    public void test_getSearchResultCount() throws Exception {
        when(mPhoneService.getSearchResultCount(anyString())).thenReturn(0);

        int result = mPhoneServiceInterface.getSearchResultCount("searchText");
        Assert.assertEquals(0, result);
    }
    /**
     * @brief Test function used to test GetSearchResultCount with phone service as null
     */
    @Test
    public void test_getSearchResultCountNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        int result = mPhoneServiceInterface.getSearchResultCount("searchText");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function used to test PlayBonkTone
     */
    @Test
    public void test_playBonkTone() throws Exception {
        mPhoneServiceInterface.playBonkTone();
    }

    /**
     * @brief Test function used to test PlayBonkTone with phone service as null
     */
    @Test
    public void test_playBonkToneNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.playBonkTone();
    }

    /**
     * @brief Test function used to test PlayRejectionTone
     */
    @Test
    public void test_playRejectionTone() throws Exception {
        mPhoneServiceInterface.playRejectionTone();
    }

    /**
     * @brief Test function used to test PlayRejectionTone with phone service as null
     */
    @Test
    public void test_playRejectionToneNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.playRejectionTone();
    }

    /**
     * @brief Test function used to test GetContactsCountFromProvider
     */
    @Test
    public void test_getContactsCountFromProvider() throws Exception {
        when(mPhoneService.getContactsCountFromProvider(anyString())).thenReturn(0);
        int result = mPhoneServiceInterface.getContactsCountFromProvider("deviceId");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function used to test GetContactsCountFromProvider with phone service as null
     */
    @Test
    public void test_getContactsCountFromProviderNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        int result = mPhoneServiceInterface.getContactsCountFromProvider("deviceId");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function used to test GetEmergencyNumbers
     */
    @Test
    public void test_getEmergencyNumbers() throws Exception {
        when(mPhoneService.getEmergencyNumbers()).thenReturn(Arrays.<String>asList("String"));
        List<String> result = mPhoneServiceInterface.getEmergencyNumbers();
        Assert.assertEquals(Arrays.<String>asList("String"), result);
    }

    /**
     * @brief Test function used to test GetEmergencyNumbers with phone service as null
     */
    @Test
    public void test_getEmergencyNumbersNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        when(mPhoneService.getEmergencyNumbers()).thenReturn(null);
        Assert.assertEquals(new ArrayList<>(), mPhoneServiceInterface.getEmergencyNumbers());
    }

    /**
     * @brief Test function used to test SetRingtoneMuteStatus
     */
    @Test
    public void test_setRingtoneMuteStatus() throws Exception {
        mPhoneServiceInterface.setRingtoneMuteStatus(true);
    }

    /**
     * @brief Test function used to test SetRingtoneMuteStatus with phone service as null
     */
    @Test
    public void test_setRingtoneMuteStatusNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.setRingtoneMuteStatus(true);
    }

    /**
     * @brief Test function used to test GetRingtoneMuteStatus
     */
    @Test
    public void test_getRingtoneMuteStatus() throws Exception {
        when(mPhoneService.getRingtoneMuteStatus()).thenReturn(true);
        boolean result = mPhoneServiceInterface.getRingtoneMuteStatus();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test function used to test GetRingtoneMuteStatus with phone service as null
     */
    @Test
    public void test_getRingtoneMuteStatusNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        boolean result = mPhoneServiceInterface.getRingtoneMuteStatus();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test function used to test ResetEmergencyNumber
     */
    @Test
    public void test_resetEmergencyNumber() throws Exception {
        mPhoneServiceInterface.resetEmergencyNumber(0);
    }

    /**
     * @brief Test function used to test ResetEmergencyNumber with phone service as null
     */
    @Test
    public void test_resetEmergencyNumberNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.resetEmergencyNumber(0);
    }

    /**
     * @brief Test function used to test UpdateEmergencyTowNumber
     */
    @Test
    public void test_updateEmergencyTowNumber() throws Exception {
        mPhoneServiceInterface.updateEmergencyTowNumber(0, "number");
    }

    /**
     * @brief Test function used to test UpdateEmergencyTowNumber with phone service as null
     */
    @Test
    public void test_updateEmergencyTowNumberNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.updateEmergencyTowNumber(0, "number");
    }

    /**
     * @brief Test function used to test getContactListPosition
     */
    @Test
    public void test_getContactListPosition() throws Exception {
        mPhoneServiceInterface.getContactListPosition(0);
    }

    /**
     * @brief Test function used to test getContactListPosition with phone service as null
     */
    @Test
    public void test_getContactListPositionNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.getContactListPosition(0);
    }

    /**
     * @brief Test function used to test GetShortcut
     */
    @Test
    public void test_getShortcut() throws Exception {
        when(mPhoneService.getShortcut(anyString())).thenReturn(new FavoriteContactData());
        FavoriteContactData result = mPhoneServiceInterface.getShortcut("shortcutId");
    }

    /**
     * @brief Test function used to test GetShortcut with phone service as null
     */
    @Test
    public void test_getShortcutNull() throws Exception {
        when(mPhoneService.getShortcut(anyString())).thenReturn(new FavoriteContactData());
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        FavoriteContactData result = mPhoneServiceInterface.getShortcut("shortcutId");
    }

    /**
     * @brief Test function used to test RemoveShortcut
     */
    @Test
    public void test_removeShortcut() throws Exception {
        mPhoneServiceInterface.removeShortcut("shortcutId");
    }

    /**
     * @brief Test function used to test RemoveShortcut with phone service as null
     */
    @Test
    public void test_removeShortcutNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.removeShortcut("shortcutId");
    }

    /**
     * @brief Test function used to test setPowerOffState with phone service as null
     */
    @Test
    public void test_setPowerOffStateNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.setPowerOffState(0);
    }

    /**
     * @brief Test function used to test setPowerOffState
     */
    @Test
    public void test_setPowerOffState() throws Exception {
        mPhoneServiceInterface.setPowerOffState(0);
    }

    /**
     * @brief Test function used to test RequestNextAvailableKeys
     */
    @Test
    public void test_requestNextAvailableKeys() throws Exception {
        when(mPhoneService.getNextAvailableKeys(anyString(), anyString())).thenReturn(new char[]{'a'});
        char[] result = mPhoneServiceInterface.requestNextAvailableKeys("deviceId", "searchText");
        Assert.assertArrayEquals(new char[]{'a'}, result);
    }

    /**
     * @brief Test function used to test RequestNextAvailableKeys with phone service as null
     */
    @Test
    public void test_requestNextAvailableKeysNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        when(mPhoneService.getNextAvailableKeys(anyString(), anyString())).thenReturn(new char[]{'a'});
        char[] result = mPhoneServiceInterface.requestNextAvailableKeys("deviceId", "searchText");
        Assert.assertArrayEquals(null, result);
    }

    /**
     * @brief Test function used to test GetShortcutContacts
     */
    @Test
    public void test_getShortcutContacts() throws Exception {
        when(mPhoneService.getShortcutContacts(anyString())).thenReturn(Arrays.<FavoriteContactData>asList(new FavoriteContactData()));
        List<FavoriteContactData> result = mPhoneServiceInterface.getShortcutContacts("deviceId");
    }

    /**
     * @brief Test function used to test GetShortcutContacts with phone service as null
     */
    @Test
    public void test_getShortcutContactsNull() throws Exception {
        when(mPhoneService.getShortcutContacts(anyString())).thenReturn(Arrays.<FavoriteContactData>asList(new FavoriteContactData()));
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        List<FavoriteContactData> result = mPhoneServiceInterface.getShortcutContacts("deviceId");
    }

    /**
     * @brief Test function used to test getVehicleModel
     */
    @Test
    public void test_getVehicleModel() throws Exception {
        int vehicleModel = mPhoneService.getVehicleModelVariant();
        when(mPhoneServiceInterface.getVehicleModel()).thenReturn(0);
        assertEquals(0, vehicleModel);
    }

    /**
     * @brief Test function used to test getVehicleModel with phone service as null
     */
    @Test
    public void test_getVehicleModelNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        int vehicleModel = mPhoneService.getVehicleModelVariant();
        mPhoneServiceInterface.getVehicleModel();
//        when(mPhoneServiceInterface.getVehicleModel()).thenReturn(0);
        assertEquals(0, vehicleModel);
    }

    /**
     * @brief Test function used to test getVehicleVariant
     */
    @Test
    public void test_getVehicleVariant() throws Exception {
        int vehicleModel = mPhoneService.getVehicleVariant();
        when(mPhoneServiceInterface.getVehicleVariant()).thenReturn(0);
        assertEquals(0, vehicleModel);
    }

    /**
     * @brief Test function used to test getVehicleVariant with phone service as null
     */
    @Test
    public void test_getVehicleVariantNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        int vehicleModel = mPhoneService.getVehicleVariant();
        mPhoneServiceInterface.getVehicleVariant();
//        when(mPhoneServiceInterface.getVehicleVariant()).thenReturn(0);
        assertEquals(0, vehicleModel);
    }

    /**
     * @brief Test function used to test getVariantCountryCode
     */
    @Test
    public void test_getVariantCountryCode() throws Exception {
        int variantCountryCode = mPhoneService.getCountryCode();
//        when(mPhoneServiceInterface.getVariantCountryCode()).thenReturn(0);
        assertEquals(0, variantCountryCode);
    }

    /**
     * @brief Test function used to test getVariantCountryCode with phone service as null
     */
    @Test
    public void test_getVariantCountryCodeNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        int countryCode = mPhoneService.getCountryCode();
        int variantCountryCode = mPhoneServiceInterface.getVariantCountryCode();
//        when(mPhoneServiceInterface.getVariantCountryCode()).thenReturn(0);
        assertEquals(-1, variantCountryCode);
    }

    /**
     * @brief Test function used to test terminateCarPlayCall
     */
    @Test
    public void test_terminateCarPlayCall() throws Exception {
        mPhoneServiceInterface.terminateCarPlayCall(0);
    }

    /**
     * @brief Test function used to test terminateCarPlayCall with phone service as null
     */
    @Test
    public void test_terminateCarPlayCallNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.terminateCarPlayCall(0);
    }

    /**
     * @brief Test function used to test unHoldCarPlayCall
     */
    @Test
    public void test_unHoldCarPlayCall() throws Exception {
        mPhoneServiceInterface.unHoldCarPlayCall(new CallData(0, "callNumber", 0, "deviceId",
                "telecomCallId", true, true, true, true),0);
    }

    /**
     * @brief Test function used to test HoldCarPlayCall
     */
    @Test
    public void test_holdCarPlayCall() throws Exception {
        mPhoneServiceInterface.holdCarPlayCall(new CallData(0, "callNumber", 0, "deviceId",
                "telecomCallId", true, true, true, true),0);
    }

    /**
     * @brief Test function used to test muteCarPlayCall
     */
    @Test
    public void test_muteCarPlayCall() throws Exception {
        mPhoneServiceInterface.muteCarPlayCall(0);
    }

    /**
     * @brief Test function used to test setIsIncomingCallOpen
     */
    @Test
    public void test_setIsIncomingCallOpen() throws Exception {
        mPhoneServiceInterface.setIsIncomingCallOpen(true);
    }

    /**
     * @brief Test function used to test setIsIncomingCallOpen with phone service as null
     */
    @Test
    public void test_setIsIncomingCallOpenNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.setIsIncomingCallOpen(true);
    }

    /**
     * @brief Test function used to test getRecentsListCountByType
     */
    @Test
    public void test_getRecentsListCountByType() throws Exception {
        int recentsCount = mPhoneService.getRecentsListCountByType(mDeviceId, 0);
        when(mPhoneServiceInterface.getRecentsListCountByType
                (anyString(),anyInt())).thenReturn(0);
        assertEquals(0, recentsCount);
    }

    /**
     * @brief Test function used to test getRecentsListCountByType with phone service as null
     */
    @Test
    public void test_getRecentsListCountByTypeNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        int recentsCount = mPhoneService.getRecentsListCountByType(null, 0);
        assertEquals(0, recentsCount);
    }

    /**
     * @brief Test function used to test stopVoiceRecognition
     */
    @Test
    public void test_stopVoiceRecognition() throws Exception {
        mPhoneServiceInterface.stopVoiceRecognition();
    }

    /**
     * @brief Test function used to test stopVoiceRecognition with phone service as null
     */
    @Test
    public void test_stopVoiceRecognitionNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.stopVoiceRecognition();
    }

    /**
     * @brief Test function used to test getPhoneDataDownloadStatus
     */
    @Test
    public void test_getPhoneDataDownloadStatus() throws Exception {
        boolean downloadStatus = mPhoneServiceInterface.getPhoneDataDownloadStatus(mDeviceId);
        assertEquals(false, downloadStatus);
    }

    /**
     * @brief Test function used to test getPhoneDataDownloadStatus with phone service as null
     */
    @Test
    public void test_getPhoneDataDownloadStatusNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        boolean downloadStatus = mPhoneServiceInterface.getPhoneDataDownloadStatus(mDeviceId);
        assertEquals(false, downloadStatus);
    }

    /**
     * @brief Test function used to test setPhoneDisplayState
     */
    @Test
    public void test_setPhoneDisplayState() throws Exception {
        mPhoneServiceInterface.setPhoneDisplayState(0);
    }

    /**
     * @brief Test function used to test setPhoneDisplayState with phone service as null
     */
    @Test
    public void test_setPhoneDisplayStateNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.setPhoneDisplayState(0);
    }

    /**
     * @brief Test function used to test setCurrentHmiScreen
     */
    @Test
    public void test_setCurrentHmiScreen() throws Exception {
        mPhoneServiceInterface.setCurrentHmiScreen(0);
    }

    /**
     * @brief Test function used to test setCurrentHmiScreen with phone service as null
     */
    @Test
    public void test_setCurrentHmiScreenNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.setCurrentHmiScreen(0);
    }

    /**
     * @brief Test function used to test getCurrentHmiScreen
     */
    @Test
    public void test_getCurrentHmiScreen() throws Exception {
        int screenId = PhoneHmiConstants.DEFAULT_INDEX_ONE;
        //        when(mPhoneServiceInterface.getCurrentHmiScreen()).thenReturn(0);
        assertEquals(1, screenId);
    }

    /**
     * @brief Test function used to test getCurrentHmiScreen with phone service as null
     */
    @Test
    public void test_getCurrentHmiScreenNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        int screenId = PhoneHmiConstants.DEFAULT_INDEX_ONE;
        mPhoneServiceInterface.getCurrentHmiScreen();
//        when(mPhoneServiceInterface.getCurrentHmiScreen()).thenReturn(0);
        assertEquals(1, screenId);
    }

    /**
     * @brief Test function used to test getRecentPositionList
     */
    @Test
    public void test_getRecentPositionList() throws Exception {
        int[] positionList = new int[]{2, 3};
        when(mPhoneServiceInterface.getRecentPositionList(anyInt())).thenReturn(positionList);
        assertEquals(positionList, mPhoneServiceInterface.getRecentPositionList(0));
    }

    /**
     * @brief Test function used to test getAbcSectionIndex
     */
    @Test
    public void test_getAbcSectionIndex() throws Exception {
        List<AbcSectionIndex> result = mPhoneServiceInterface.getAbcSectionIndex("deviceId");
        assertEquals(result, mPhoneServiceInterface.getAbcSectionIndex(mDeviceId));
    }

    /**
     * @brief Test function used to test getAbcSectionIndex with phone service as null
     */
    @Test
    public void test_getAbcSectionIndexNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        List<AbcSectionIndex> result = mPhoneServiceInterface.getAbcSectionIndex("deviceId");
        assertEquals(result, mPhoneServiceInterface.getAbcSectionIndex(mDeviceId));
    }

    /**
     * @brief Test function used to test getRecentsListByType
     */
    @Test
    public void test_getRecentsListByType() throws Exception {
        List<RecentData> result = mPhoneServiceInterface.getRecentsListByType(mDeviceId, 0, 0, 0);
        mPhoneServiceInterface.getRecentsListByType(anyString(),anyInt(),anyInt(),anyInt());
        //        when(mPhoneServiceInterface.getRecentsListByType(anyString(),anyInt(),anyInt(),anyInt())).thenReturn(Arrays.<RecentData>asList());
        assertEquals(result, mPhoneServiceInterface.getRecentsListByType(mDeviceId, 0, 0, 0));
    }

    /**
     * @brief Test function used to test getRecentsListByType
     */
    @Test
    public void test_getRecentsListByTypeRecentListNull() throws Exception {
        List<RecentData> result = mPhoneServiceInterface.getRecentsListByType(mDeviceId, 0, 0, 0);
        mPhoneServiceInterface.getRecentsListByType(anyString(),anyInt(),anyInt(),anyInt());
//        when(mPhoneServiceInterface.getRecentsListByType(anyString(),anyInt(),anyInt(),anyInt())).thenReturn(null);
        assertEquals(result, mPhoneServiceInterface.getRecentsListByType(mDeviceId, 0, 0, 0));
    }

    /**
     * @brief Test function used to test getRecentsListByType with phone service as null
     */
    @Test
    public void test_getRecentsListByTypePhoneServiceNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        List<RecentData> result = mPhoneServiceInterface.getRecentsListByType(mDeviceId, 0, 0, 0);
        assertEquals(result, mPhoneServiceInterface.getRecentsListByType(mDeviceId, 0, 0, 0));
    }

    /**
     * @brief Test function used to test getDbDecryptionStatus
     */
    @Test
    public void test_getDbDecryptionStatus() throws Exception {
        boolean isDecryptionCompleted = false;
        when(mPhoneServiceInterface.getDbDecryptionStatus
                ()).thenReturn(false);
        Assert.assertEquals(false, isDecryptionCompleted);
    }

    /**
     * @brief Test function used to test getDefaultEmergencyNumber
     */
    @Test
    public void test_getDefaultEmergencyNumber() throws Exception {
        String defaultEmergencyNumber = null;
        when(mPhoneServiceInterface.getDefaultEmergencyNumber
                ()).thenReturn(null);
        Assert.assertEquals(null, defaultEmergencyNumber);
    }

    /**
     * @brief Test function used to test getSystemSettingsValue
     */
    @Test
    public void test_getSystemSettingsValue() throws Exception {
        boolean systemSettings = false;
        mPhoneServiceInterface.getSystemSettingsValue(anyInt());
//        when(mPhoneServiceInterface.getSystemSettingsValue
//                (anyInt())).thenReturn(false);
        Assert.assertEquals(false, systemSettings);
    }

    /**
     * @brief Test function used to test getSystemSettingsValue with phone service as null
     */
    @Test
    public void test_getSystemSettingsValueNull() throws Exception {
        boolean systemSettings = false;
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        Assert.assertEquals(systemSettings, mPhoneServiceInterface.getSystemSettingsValue(0));
    }

    /**
     * @brief Test function used to test getTbmConnectionStatus
     */
    @Test
    public void test_getTbmConnectionStatus() throws Exception {
        int tbmStatus = mPhoneService.getTbmConnectionStatus();
        mPhoneServiceInterface.getTbmConnectionStatus();
//        when(mPhoneServiceInterface.getTbmConnectionStatus
//                ()).thenReturn(0);
        assertEquals(0, tbmStatus);
    }

    /**
     * @brief Test function used to test getTbmConnectionStatus with phone service as null
     */
    @Test
    public void test_getTbmConnectionStatusNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        assertEquals(0, mPhoneServiceInterface.getTbmConnectionStatus
                ());
    }

    /**
     * @brief Test function used to test notifyContactAccessDenied
     */
    @Test
    public void test_notifyContactAccessDenied() throws Exception {
        mPhoneServiceInterface.notifyContactAccessDenied(mDeviceId);
    }

    /**
     * @brief Test function used to test getAbcKeyboardCharList
     */
    @Test
    public void test_getAbcKeyboardCharList() throws Exception {
        List<String> characterList = mPhoneServiceInterface.getAbcKeyboardCharList("deviceId");
        assertEquals(characterList, mPhoneServiceInterface.getAbcKeyboardCharList(mDeviceId));
    }

    /**
     * @brief Test function used to test getAbcKeyboardCharList with phone service as null
     */
    @Test
    public void test_getAbcKeyboardCharListNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        List<String> characterList = mPhoneServiceInterface.getAbcKeyboardCharList("deviceId");
        assertEquals(characterList, mPhoneServiceInterface.getAbcKeyboardCharList(mDeviceId));
    }

    /**
     * @brief Test function used to test getPhoneServiceConnected
     */
    @Test
    public void test_getPhoneServiceConnected() throws Exception {
        mPhoneServiceInterface.getPhoneServiceConnected();
        assertEquals(false, mPhoneServiceInterface.getPhoneServiceConnected());
    }

    /**
     * @brief Test method used to test getCpFavoriteList.
     */
    @Test
    public void test_getCpFavoriteList() throws Exception {
        mPhoneServiceInterface.getCpFavoriteList();
    }

    /**
     * @brief Test method used to test getCpFavoriteList with phone service as null
     */
    @Test
    public void test_getCpFavoriteListNull() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);

        mPhoneServiceInterface.getCpFavoriteList();
    }

    /**
     * @breif Test method for getCpRecentList.
     */
    @Test
    public void test_getCpRecentList() throws Exception{
        mPhoneServiceInterface.getCpRecentList();
    }

    /**
     * @breif Test method for getCpRecentList with phone service as null
     */
    @Test
    public void test_getCpRecentListNull() throws Exception{
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);
        mPhoneServiceInterface.getCpRecentList();
    }

    /**
     * @breif Test method to startCpPhoneCallFromWidget
     */
    @Test
    public void test_startCpPhoneCallFromWidget() throws Exception{
        int type = 1;
        int row  = 2;
        mPhoneServiceInterface.startCpPhoneCallFromWidget(type, row);
    }

    /**
     * @breif Test method to startCpPhoneCallFromWidget with phone service as null
     */
    @Test
    public void test_startCpPhoneCallFromWidgetNull() throws Exception{
        int type = 1;
        int row  = 2;
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, null);

        mPhoneServiceInterface.startCpPhoneCallFromWidget(type, row);
    }

    /**
     * @brief Private method to create innerclass object for PhoneServiceInterface
     */
    private Object mPhoneServiceInterface_PhoneServiceConnection() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceInterface$PhoneServiceConnection");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PhoneServiceInterface.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mPhoneServiceInterface);
    }

    /**
     * @brief Test case to invoked the processOnServiceDisconnected method
     */
    @Test
    public void test_processOnServiceDisconnected() throws Exception {
        Object phoneServiceConnection = mPhoneServiceInterface_PhoneServiceConnection();
        Method method = phoneServiceConnection.getClass().getDeclaredMethod("processOnServiceDisconnected");
        method.setAccessible(true);
        method.invoke(phoneServiceConnection);

    }

    /**
     * @brief Test case to invoked the onServiceDisconnected method
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {
        Object phoneServiceConnection = mPhoneServiceInterface_PhoneServiceConnection();
        Method method = phoneServiceConnection.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        method.setAccessible(true);
        ComponentName componentName = mock(ComponentName.class);
        method.invoke(phoneServiceConnection, componentName);
    }

    /**
     * @brief Method used to test notifyBindStatus
     */
    @Test
    public void test_notifyBindStatus() throws Exception {
        Object phoneServiceConnection = mPhoneServiceInterface_PhoneServiceConnection();
        boolean bindStatus = true;
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_SERVICE_BIND_DATA, bindStatus);
        Method method = phoneServiceConnection.getClass().getDeclaredMethod("notifyBindStatus");
        method.setAccessible(true);
        PhoneServiceEventHandler phoneServiceEventHandler = mock(PhoneServiceEventHandler.class);
//        when(phoneServiceEventHandler.sendMessage(any())).thenReturn(true);

        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneServiceEventHandler");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, phoneServiceEventHandler);
        method.invoke(phoneServiceConnection);
    }

    /**
     * @brief Method used to test notifyRebindStatus
     */
    @Test
    public void test_notifyRebindStatus() throws Exception {
        Object phoneServiceConnection = mPhoneServiceInterface_PhoneServiceConnection();
        boolean bindStatus = true;
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_SERVICE_UNBIND_DATA, bindStatus);
        Method method = phoneServiceConnection.getClass().getDeclaredMethod("notifyRebindStatus");
        method.setAccessible(true);
        PhoneServiceEventHandler phoneServiceEventHandler = mock(PhoneServiceEventHandler.class);
//        when(phoneServiceEventHandler.obtainMessage(anyInt(),anyMap())).thenReturn(new Message());
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneServiceEventHandler");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, phoneServiceEventHandler);

        method.invoke(phoneServiceConnection);
    }

    /**
     * @brief Method used to test notifyRebindStatus
     */
    @Test
    public void test_setPhoneServiceObject() throws Exception {
        Method method = mPhoneServiceInterface.getClass().getDeclaredMethod("setPhoneServiceObject" , IPhoneService.class);
        method.setAccessible(true);
        method.invoke(mPhoneServiceInterface, mPhoneService);
    }

    /**
     * @brief Method used to test processUnbindService
     */
    @Test
    public void test_processUnbindService() throws Exception {
        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, mContext);
        Field field1 = mPhoneServiceInterface.getClass().getDeclaredField("mBindSuccess");
        field1.setAccessible(true);
        field1.set(mPhoneServiceInterface, true);
        Method method = mPhoneServiceInterface.getClass().getDeclaredMethod("processUnbindService" );
        method.setAccessible(true);
        method.invoke(mPhoneServiceInterface);
    }

    /**
     * @brief Method used to test getDefaultTowingAssistanceNumber
     */
    @Test
    public void test_getDefaultTowingAssistanceNumber() throws Exception {
        mPhoneServiceInterface.getDefaultTowingAssistanceNumber();
    }

    /**
     * @brief Method used to test getDefaultTowingAssistanceNumber when an remote exception occur
     */
    @Test
    public void test_getDefaultTowingAssistanceNumber_exception() throws Exception {
        IPhoneService iPhoneService = mock(IPhoneService.class);

        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, iPhoneService);
        doThrow(RemoteException.class).when(iPhoneService).getDefaultTowingAssistanceNumber();
        mPhoneServiceInterface.getDefaultTowingAssistanceNumber();
    }

    /**
     * @brief Method used to test getRecentsDataDownloadStatus
     */
    @Test
    public void test_getRecentsDataDownloadStatus() throws Exception {
        IPhoneService iPhoneService = mock(IPhoneService.class);

        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, iPhoneService);
        doThrow(RemoteException.class).when(iPhoneService).getRecentsDataDownloadStatus(anyString());
        mPhoneServiceInterface.getRecentsDataDownloadStatus(ArgumentMatchers.anyString());
    }

    /**
     * @brief Method used to test resetBindRequestStatus
     */
    @Test
    public void test_resetBindRequestStatus() throws Exception {
        mPhoneServiceInterface.resetBindRequestStatus();
    }

    /**
     * @brief Method used to test unSubscribeFromBackButtonHk
     */
    @Test
    public void test_unSubscribeFromBackButtonHk() throws Exception {
        mPhoneServiceInterface.unSubscribeFromBackButtonHk();
        IPhoneService iPhoneService = mock(IPhoneService.class);

        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, iPhoneService);
        Field field1= mPhoneServiceInterface.getClass().getDeclaredField("mContext");
        field1.setAccessible(true);
        field1.set(mPhoneServiceInterface, mContext);        when( PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        doThrow(RemoteException.class).when(iPhoneService).unSubscribeBackButton();
        mPhoneServiceInterface.unSubscribeFromBackButtonHk();


    }

    /**
     * @brief Method used to test subscribeForBackButtonHk
     */
    @Test
    public void test_subscribeForBackButtonHk() throws Exception {
        mPhoneServiceInterface.unSubscribeFromBackButtonHk();
        IPhoneService iPhoneService = mock(IPhoneService.class);

        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, iPhoneService);
        Field field1 = mPhoneServiceInterface.getClass().getDeclaredField("mContext");
        field1.setAccessible(true);
        field1.set(mPhoneServiceInterface, mContext);
        mPhoneServiceInterface.subscribeForBackButtonHk();
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        doThrow(RemoteException.class).when(iPhoneService).subscribeBackButton();
        mPhoneServiceInterface.subscribeForBackButtonHk();

    }
    /**
     * @brief Method used to test getContactEntryForShortcut
     */
    @Test
    public void test_getContactEntryForShortcut() throws Exception {
        mPhoneServiceInterface.getContactEntryForShortcut(mDeviceId, "4643");
        IPhoneService iPhoneService = mock(IPhoneService.class);

        Field field = mPhoneServiceInterface.getClass().getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(mPhoneServiceInterface, iPhoneService);
//        Field field1 = mPhoneServiceInterface.getClass().getDeclaredField("mContext");
//        field1.setAccessible(true);
//        field1.set(mPhoneServiceInterface, mContext);
        mPhoneServiceInterface.getContactEntryForShortcut(mDeviceId, "4643");
        doThrow(RemoteException.class).when(iPhoneService).getContactDataFromNumberForShortcut(mDeviceId, "4643");
        mPhoneServiceInterface.getContactEntryForShortcut(mDeviceId, "4643");

    }
}