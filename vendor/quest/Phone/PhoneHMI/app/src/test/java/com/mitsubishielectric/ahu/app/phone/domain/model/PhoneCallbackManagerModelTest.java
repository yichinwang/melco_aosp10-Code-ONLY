/**
 * @file      PhoneCallbackManagerModelTest.java
 * @brief     Test class for PhoneCallbackManagerModel
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Karthika K S
 */
package com.mitsubishielectric.ahu.app.phone.domain.model;

import com.mitsubishielectric.ahu.app.phone.PhoneShortcutManager;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceEventHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.PhoneHMIManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.IPhoneService;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief This class is a test class used for PhoneCallbackManagerModel.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PhoneBaseModel.class, PhoneShortcutManager.class, DeviceServiceEventHandler.class})
@Config(manifest = Config.NONE)
public class PhoneCallbackManagerModelTest {

    /**
     * Key for holding default value.
     */
    private static final int DEFAULT_VALUE = 0;

    /**
     * Key for holding normal pair-code value.
     */
    private static final int PAIR_CODE_NORMAL = 652899;

    /**
     * Variable used for storing device id.
     */
    private static final String mDeviceId = "5C:F7:E6:A4:8C:D6";

    /**
     * Instance of DeviceData class.
     */
    private DeviceData mDeviceData;

    /**
     * Instance of IPhoneBaseObserver
     */
    @Mock
    private IPhoneBaseObserver mStatusObserver;

    /**
     * Instance of IPhoneService
     */
    @Mock
    private IPhoneService mIPhoneService;

    /**
     * Instance of IPairingStatusObserver
     */
    @Mock
    private IPairingStatusObserver mPairingStatusObserver;

    /**
     * Instance of IDndStatusObserver
     */
    @Mock
    private IDndStatusObserver mDndStatusObserver;

    /**
     * Instance of IFavoriteStatusObserver
     */
    @Mock
    private IFavoriteStatusObserver mFavoriteStatusObserver;

    /**
     * Instance of ISortedDeviceStatusObserver
     */
    @Mock
    private ISortedDeviceStatusObserver mSortedDeviceStatusObserver;

    /**
     * Instance of IMultiPhoneStatusObserver
     */
    @Mock
    private IMultiPhoneStatusObserver mMultiPhoneStatusObserver;

    /**
     * Instance of IMultiPhoneStatusObserver
     */
    @Mock
    private IPhoneModel.IInitializeFinished mInitializeFinished;

    /**
     * Instance of ICallStatusObserver
     */
    @Mock
    private ICallStatusObserver mCallStatusObserver;

    /**
     * Instance of PhoneCallbackManagerModel
     */
//    @InjectMocks
    private PhoneCallbackManagerModel mPhoneCallbackManagerModel;

    /**
     * Instance of IDeviceDataStatusObserver
     */
    @Mock
    IDeviceDataStatusObserver mConnectionStatusObserver;

    /**
     * Instance of IContactsDataObserver
     */
    @Mock
    private IContactsDataObserver mContactsObserver;

    /**
     * Instance of IRecentsDataObserver
     */
    @Mock
    private IRecentsDataObserver mRecentsObserver;

    /**
     * Instance of IVrStatusObserver
     */
    @Mock
    private IVrStatusObserver mVrStatusObserver;

    /**
     * Instance of IDeviceDataStatusObserver
     */
    @Mock
    private IDeviceDataStatusObserver mDeviceDataStatusObserver;

    /**
     * Instance of IFavoritesChangeObserver
     */
    @Mock
    private IFavoritesChangeObserver mFavoriteContactsObserver;

    /**
     * Instance of IProjectionStatusObserver
     */
    @Mock
    private IProjectionStatusObserver mProjectionStatusObserver;

    /**
     * Instance of ICpWidgetDataChangeObserver
     */
    @Mock
    private ICpWidgetDataChangeObserver mCpDataChangeStatusObserver;

    /**
     * Instance of IDdStatusObserver
     */
    @Mock
    private IDdStatusObserver mDdStatusObserver;

    /**
     * Instance of IHardControlsObserver
     */
    @Mock
    private IHardControlsObserver mHardControlsObserver;

    /**
     * Instance of IPersonalAccountObserver
     */
    @Mock
    private IPersonalAccountObserver mPersonalActObserver;

    /**
     * Instance of IAddDeviceButtonStatusObserver
     */
    @Mock
    private IAddDeviceButtonStatusObserver mAddDeviceButtonStatusObserver;

    /**
     * Instance of IMissedCallAlertObserver
     */
    @Mock
    private IMissedCallAlertObserver mMissedCallAlertObserver;

    /**
     * Instance of IServiceLifeCycleStatusObserver
     */
    @Mock
    private IServiceLifeCycleStatusObserver mServiceLifeCycleStatusObserver;

    /**
     * Instance of IProjectionScreenShowingObserver
     */
    @Mock
    private IProjectionScreenShowingObserver mProjectionScreenObserver;

    /**
     * Instance of IGlobalDndOnPerDeviceObserver
     */
    @Mock
    private IGlobalDndOnPerDeviceObserver mGlobalDndOnPerDeviceObserver;

    /**
     * Instance of IMarketTypeChangeObserver
     */
    @Mock
    private IMarketTypeChangeObserver mMarketTypeChangeObserver;

    /**
     * Used for storing the type
     */
    private int mType;

    /**
     * Constructor of PhoneCallbackManagerModelTest
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        IPhoneBaseObserver statusObserver = mock(IDeviceDataStatusObserver.class);
        CopyOnWriteArrayList<IDeviceDataStatusObserver> deviceDataStatusObserver =
                new CopyOnWriteArrayList<>();
        deviceDataStatusObserver.add((IDeviceDataStatusObserver) statusObserver);
        Field field = PhoneCallbackManagerModel.class.getDeclaredField("mDeviceDataStatusObserver");
        field.setAccessible(true);
        PowerMockito.mockStatic(DeviceServiceEventHandler.class);
        PowerMockito.mockStatic(PhoneShortcutManager.class);
        PowerMockito.suppress(constructor(PhoneShortcutManager.class));
        PhoneShortcutManager phoneShortcutManager = mock(PhoneShortcutManager.class);
        when(PhoneShortcutManager.getInstance()).thenReturn(phoneShortcutManager);
        mPhoneCallbackManagerModel = PhoneCallbackManagerModel.getInstance();
        field.set(mPhoneCallbackManagerModel, deviceDataStatusObserver);

    }

    /**
     * @brief Method used to check register process of pairing status observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_registerObserver_typePairingStatus() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_PAIRING_STATUS;
        mPhoneCallbackManagerModel.registerObserver(mType, mPairingStatusObserver);
    }

    /**
     * @brief Test method used to check register process of SSP pairing observer
     * @exception ClassCastException: this method throws ClassCastException
     */
    @Test
    public void test_registerObserver_typePairingSspCode() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_PAIRING_SSP_CODE;
        mPhoneCallbackManagerModel.registerObserver(mType, mPairingStatusObserver);
    }

    /**
     * @brief Test method used to check register process of call status observer
     * @exception ClassCastException: this method throws ClassCastException
     */
    @Test
    public void test_registerObserver_typeCallStatus() throws ClassCastException {
        int type = PhoneHmiConstants.TYPE_CALL_STATUS;
        mPhoneCallbackManagerModel.registerObserver(type, mCallStatusObserver);
    }

    /**
     * @brief Test method used to check register process of call mute status observer
     * @exception ClassCastException: this method throws ClassCastException
     */
    @Test
    public void test_registerObserver_typeCallMuteStatus() throws ClassCastException {
        int type = PhoneHmiConstants.TYPE_CALL_MUTE_STATUS;
        mPhoneCallbackManagerModel.registerObserver(type, mCallStatusObserver);
    }

    /**
     * @brief Test method used to check register process of audio transfer status observer
     * @exception ClassCastException: this method throws ClassCastException
     */
    @Test
    public void test_registerObserver_typeCallAudioTransferStatus() throws ClassCastException {
        int type = PhoneHmiConstants.TYPE_CALL_TRANSFER_STATUS;
        mPhoneCallbackManagerModel.registerObserver(type, mCallStatusObserver);
    }

    /**
     * @brief Test method used to check register process of call duration observer
     * @exception ClassCastException: this method throws ClassCastException
     */
    @Test
    public void test_registerObserver_typeCallDuration() throws ClassCastException {
        int type = PhoneHmiConstants.TYPE_CALL_DURATION;
        mPhoneCallbackManagerModel.registerObserver(type, mCallStatusObserver);
    }

    /**
     * @brief Method used to check register process of favorite devices list status observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_registerObserver_typeFavoriteDevicesListStatus() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_FAVORITE_DEVICE_LIST_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(mType, mFavoriteStatusObserver);
    }

    /**
     * @brief Method used to check register process of sorted devices list status observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_registerObserver_typeSortedDeviceListStatus() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_SORTED_DEVICE_LIST_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(mType, mSortedDeviceStatusObserver);
    }

    /**
     * @brief Method used to check register process of multi phone status observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_registerObserver_typeMultiPhoneStatus() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_MULTI_PHONE_SUPPORT_STATUS;
        mPhoneCallbackManagerModel.registerObserver(mType, mMultiPhoneStatusObserver);
    }

    /**
     * @brief Method used to check register process of service bind status observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_registerObserver_typeServiceBindStatus() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_SERVICE_BIND_STATUS;
        mPhoneCallbackManagerModel.registerObserver(mType, mInitializeFinished);
    }

    /**
     * @brief Method used to check register process of global dnd upon per device status observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_registerObserver_typeGlobalDndUponPerDevice() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_GLOBAL_DND_UPON_PER_DEVICE;
        mPhoneCallbackManagerModel.registerObserver(mType, mGlobalDndOnPerDeviceObserver);
    }

    /**
     * @brief Method used to check register process of market type changed upon per device status observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_registerObserver_typeMarkettypeChanged() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_MARKET_TYPE_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(mType, mMarketTypeChangeObserver);
    }

    /**
     * @brief Method used to check register observer default case.
     *
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_registerObserver_default() throws ClassCastException {
        mPhoneCallbackManagerModel.registerObserver(DEFAULT_VALUE, mPairingStatusObserver);
        mType = DEFAULT_VALUE;
        mPhoneCallbackManagerModel.registerObserver(mType, mPairingStatusObserver);
    }

    /**
     * @brief Test Method is used to unregister the pairing status observer.
     */
    @Test
    public void test_unRegisterObserver_typePairingStatus() throws Exception {
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_PAIRING_STATUS, mStatusObserver);
        mType = PhoneHmiConstants.TYPE_PAIRING_STATUS;
        mPhoneCallbackManagerModel.unRegisterObserver(mType, mStatusObserver);
    }

    /**
     * @brief Test method used to unregister SSP pairing observer
     */
    @Test
    public void test_unRegisterObserver_typePairingSspCode() throws Exception {
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_PAIRING_SSP_CODE, mStatusObserver);
        mType = PhoneHmiConstants.TYPE_PAIRING_SSP_CODE;
        mPhoneCallbackManagerModel.unRegisterObserver(mType, mStatusObserver);
    }

    /**
     * @brief Test method used to unregister call status observer
     */
    @Test
    public void test_unRegisterObserver_typeCallStatusCode() throws Exception {
        int type = PhoneHmiConstants.TYPE_CALL_STATUS;
        mPhoneCallbackManagerModel.unRegisterObserver(type, mCallStatusObserver);
    }

    /**
     * @brief Test method used to unregister call mute status observer
     */
    @Test
    public void test_unRegisterObserver_typeCallMuteStatus() throws Exception {
        int type = PhoneHmiConstants.TYPE_CALL_MUTE_STATUS;
        mPhoneCallbackManagerModel.unRegisterObserver(type, mCallStatusObserver);
    }

    /**
     * @brief Test method used to unregister call audio transfer status observer
     */
    @Test
    public void test_unRegisterObserver_typeCallAudioTransferStatus() throws Exception {
        int type = PhoneHmiConstants.TYPE_CALL_TRANSFER_STATUS;
        mPhoneCallbackManagerModel.unRegisterObserver(type, mCallStatusObserver);
    }

    /**
     * @brief Test method used to unregister call duration observer
     */
    @Test
    public void test_unRegisterObserver_typeCallDurationCode() throws Exception {
        int type = PhoneHmiConstants.TYPE_CALL_DURATION;
        mPhoneCallbackManagerModel.unRegisterObserver(type, mCallStatusObserver);
    }

    /**
     * @brief Method used to check unregister favorite devices list status observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_unRegisterObserver_typeFavoriteDevicesListStatus() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_FAVORITE_DEVICE_LIST_CHANGED;
        mPhoneCallbackManagerModel.unRegisterObserver(mType, mFavoriteStatusObserver);
    }

    /**
     * @brief Method used to check unregister sorted devices list status observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_unRegisterObserver_typeSortedDeviceListStatus() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_SORTED_DEVICE_LIST_CHANGED;
        mPhoneCallbackManagerModel.unRegisterObserver(mType, mSortedDeviceStatusObserver);
    }

    /**
     * @brief Method used to check unregister multi phone status observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_unRegisterObserver_typeMultiPhoneStatus() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_MULTI_PHONE_SUPPORT_STATUS;
        mPhoneCallbackManagerModel.unRegisterObserver(mType, mMultiPhoneStatusObserver);
    }

    /**
     * @brief Method used to check unregister contact observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_unRegisterObserver_contactsObserver() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_CONTACTS_DATA_CHANGED;
        mPhoneCallbackManagerModel.unRegisterObserver(mType, mContactsObserver);
    }


    /**
     * @brief Method used to check unregister service bind status observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_unRegisterObserver_typeServiceBindStatus() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_SERVICE_BIND_STATUS;
        mPhoneCallbackManagerModel.unRegisterObserver(mType, mInitializeFinished);
    }

    /**
     * @brief Method used to check unregister process of global dnd upon per device status observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_unRegisterObserver_typeGlobalDndUponPerDevice() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_GLOBAL_DND_UPON_PER_DEVICE;
        mPhoneCallbackManagerModel.unRegisterObserver(mType, mGlobalDndOnPerDeviceObserver);
    }

    /**
     * @brief Method used to check unregister process of Market type changed upon per device status observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_unRegisterObserver_typeMarkettypeChanged() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_MARKET_TYPE_CHANGED;
        mPhoneCallbackManagerModel.unRegisterObserver(mType, mMarketTypeChangeObserver);
    }


    /**
     * @brief Test Method used to unregister the observer in default case.
     */
    @Test
    public void test_unRegisterObserver_default() throws Exception {
        mPhoneCallbackManagerModel.unRegisterObserver(DEFAULT_VALUE, mStatusObserver);
        mType = DEFAULT_VALUE;
        mPhoneCallbackManagerModel.unRegisterObserver(mType, mStatusObserver);
    }

    /**
     * @brief Test method is used to check the instance of PhoneCallbackManagerModel
     */
    @Test
    public void test_instancePhoneCallbackManagerModel() throws Exception {
        PhoneCallbackManagerModel.getInstance();
    }

    /**
     * @brief Test method is used to check pairing status
     */
    @Test
    public void test_notify_pairingStatus() throws Exception {
        mType = PhoneHmiConstants.TYPE_PAIRING_STATUS;
        mPhoneCallbackManagerModel.registerObserver(mType, mPairingStatusObserver);
        PhoneData phoneData = new PhoneData();
        int pairStatus = 2;
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("12132DDSG");
        phoneData.setPairingDetails(pairStatus, deviceData);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_PAIRING_DATA, phoneData);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to check pairing status with null value
     */
    @Test
    public void test_notify_pairingStatus_phoneData_null() throws Exception {
        mType = PhoneHmiConstants.TYPE_PAIRING_STATUS;
        mPhoneCallbackManagerModel.registerObserver(mType, mPairingStatusObserver);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_PAIRING_DATA, null);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to request SSP pairing screen.
     */
    @Test
    public void test_notify_sspPairingRequest() throws Exception {
        mType = PhoneHmiConstants.TYPE_PAIRING_SSP_CODE;
        mPhoneCallbackManagerModel.registerObserver(mType, mPairingStatusObserver);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        PhoneData phoneData = new PhoneData();
        int pairCode = 1111;
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("12132DDSG");
        phoneData.setPairingRequestDetails(pairCode, deviceData);
        hashMap.put(PhoneHmiConstants.KEY_CODE, phoneData);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to request SSP pairing screen with null value.
     */
    @Test
    public void test_notify_sspPairingRequest_phoneData_null() throws Exception {
        mType = PhoneHmiConstants.TYPE_PAIRING_SSP_CODE;
        mPhoneCallbackManagerModel.registerObserver(mType, mPairingStatusObserver);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_CODE, null);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to check call status.
     */
    @Test
    public void test_notifyStatus_callStatus() throws Exception {
        int type = PhoneHmiConstants.TYPE_CALL_STATUS;
        mPhoneCallbackManagerModel.registerObserver(type, mCallStatusObserver);
        HashMap<String, List<CallData>> hashMap = new HashMap<>();
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData();
        callData.setCallId(0);
        callData.setCallNumber("1232354654");
        callDataList.add(callData);
        hashMap.put(PhoneHmiConstants.KEY_CALL_STATUS_DATA, callDataList);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check call status with null value.
     */
    @Test
    public void test_notifyStatus_callStatus_callList_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_CALL_STATUS;
        mPhoneCallbackManagerModel.registerObserver(type, mCallStatusObserver);
        HashMap<String, List<CallData>> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_CALL_STATUS_DATA, null);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check call status with hashMap as null.
     */
    @Test
    public void test_notifyStatus_callStatus_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_CALL_STATUS;
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check call duration.
     */
    @Test
    public void test_notifyStatus_callDuration() throws Exception {
        int type = PhoneHmiConstants.TYPE_CALL_DURATION;
        mPhoneCallbackManagerModel.registerObserver(type, mCallStatusObserver);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        PhoneData phoneData = new PhoneData();
        long callDuration = 3590000;
        int callId = 0;
        phoneData.setCallDurationDetails(callId, callDuration);
        hashMap.put(PhoneHmiConstants.KEY_CALL_DURATION_DATA, phoneData);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check call duration with null value.
     */
    @Test
    public void test_notifyStatus_callDuration_phoneData_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_CALL_DURATION;
        mPhoneCallbackManagerModel.registerObserver(type, mCallStatusObserver);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_CALL_DURATION_DATA, null);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check call duration with hashMap as null.
     */
    @Test
    public void test_notifyStatus_callDuration_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_CALL_DURATION;
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check call mute status.
     */
    @Test
    public void test_notifyStatus_callMuteStatus() throws Exception {
        int type = PhoneHmiConstants.TYPE_CALL_MUTE_STATUS;
        mPhoneCallbackManagerModel.registerObserver(type, mCallStatusObserver);
        HashMap<String, Integer> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_CALL_MUTE_DATA, PhoneHmiConstants.TYPE_CALL_MUTE_STATUS);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }


    /**
     * @brief Test method is used to check call audio transfer status.
     */
    @Test
    public void test_notifyStatus_callAudioTransferStatus() throws Exception {
        int type = PhoneHmiConstants.TYPE_CALL_TRANSFER_STATUS;
        mPhoneCallbackManagerModel.registerObserver(type, mCallStatusObserver);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        PhoneData phoneData = new PhoneData();
        String deviceId = "ABCDE";
        int state = 0;
        phoneData.setCallAudioTransferDetails(deviceId, state);
        hashMap.put(PhoneHmiConstants.KEY_CALL_TRANSFER_DATA, phoneData);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check rebindSuccessn.
     */
    @Test
    public void test_notifyStatus_rebindSuccess() throws Exception {
        int type = PhoneHmiConstants.TYPE_SERVICE_REBIND_COMPLETE;
        mPhoneCallbackManagerModel.registerObserver(type, mCallStatusObserver);
        HashMap<String, Integer> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_SERVICE_UNBIND_DATA, PhoneHmiConstants.TYPE_SERVICE_REBIND_COMPLETE);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check call duration with hashMap as null.
     */
    @Test
    public void test_notifyStatus_rebindSuccess_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_SERVICE_REBIND_COMPLETE;
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to notify projection screen showing.
     */
    @Test
    public void test_notifyStatus_notifyCpFavoriteListChanged() throws Exception {
        mType = PhoneHmiConstants.TYPE_CP_FAVORITE_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(mType, mCpDataChangeStatusObserver);
        HashMap hashMap = new HashMap();
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to notify power status change.
     */
    @Test
    public void test_notifyStatus_notifyPowerStatusChange() throws Exception {
        mType = PhoneHmiConstants.TYPE_POWER_STATUS_CHANGED;
        HashMap hashMap = new HashMap();
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to notify HU name
     */
    @Test
    public void test_notifyStatus_notifyHeadUnitName() throws Exception {
        mType = PhoneHmiConstants.TYPE_HU_NAME;
        HashMap hashMap = new HashMap();
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Method used to check unregister procedure of Cp Data Change Status observer.
     */
    @Test
    public void test_unRegisterObserver_typeCPFavoriteChanged() throws Exception {
        mType = PhoneHmiConstants.TYPE_CP_FAVORITE_CHANGED;
        mPhoneCallbackManagerModel.unRegisterObserver(mType, mCpDataChangeStatusObserver);
    }
    /**
     * @brief Method used to check register process of Cp Data Change Status observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_registerObserver_cpFavoriteChanged() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_CP_FAVORITE_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(mType, mCpDataChangeStatusObserver);
    }

    /**
     * @brief Test method is used to check call audio transfer status with hashMap as null.
     */
    @Test
    public void test_notifyStatus_callAudioTransferStatus_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_CALL_TRANSFER_STATUS;
        mPhoneCallbackManagerModel.notifyStatus(type, new HashMap() {{put("String", "String");}});
    }

    /**
     * @brief Test method is used to check service bind status.
     */
    @Test
    public void test_notifyStatus_serviceBindStatus() throws Exception {
        int type = PhoneHmiConstants.TYPE_SERVICE_BIND_STATUS;
        mPhoneCallbackManagerModel.registerObserver(type, mInitializeFinished);
        HashMap<String, Integer> hashMap = new HashMap<>();
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check service bind status with null value.
     */
    @Test
    public void test_notifyStatus_serviceBindStatus_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_SERVICE_BIND_STATUS;
        mPhoneCallbackManagerModel.notifyStatus(type, new HashMap() {{put("String", "String");}});
    }

    /**
     * @brief Test method is used to check global DND status change.
     */
    @Test
    public void test_notifyStatus_GlobalDndStatus() throws Exception {
        int type = PhoneHmiConstants.TYPE_GLOBAL_DND_STATUS;
        mPhoneCallbackManagerModel.registerObserver(type, mDndStatusObserver);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        PhoneData phoneData = new PhoneData();
        phoneData.setGlobalDndStatus(true);
        hashMap.put(PhoneHmiConstants.KEY_GLOBAL_DND_STATUS, phoneData);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check global DND status change with null phoneData.
     */
    @Test
    public void test_notifyStatus_GlobalDndStatus_phoneData_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_GLOBAL_DND_STATUS;
        mPhoneCallbackManagerModel.registerObserver(type, mDndStatusObserver);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_GLOBAL_DND_STATUS, null);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check global DND status change with null hashMap.
     */
    @Test
    public void test_notifyStatus_GlobalDndStatus_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_GLOBAL_DND_STATUS;
        mPhoneCallbackManagerModel.notifyStatus(type, new HashMap() {{put("String", "String");}});
    }

    /**
     * @brief Test method is used to check favorite device list change.
     */
    @Test
    public void test_notifyStatus_FavoriteListStatus() throws Exception {
        int type = PhoneHmiConstants.TYPE_FAVORITE_DEVICE_LIST_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(type, mFavoriteStatusObserver);
        HashMap<String, List<String>> hashMap = new HashMap<>();
        List<String> favoriteList = new ArrayList<>();
        favoriteList.add("abcd");
        hashMap.put(PhoneHmiConstants.KEY_FAVORITE_DEVICE_LIST, favoriteList);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check favorite device list change with null list.
     */
    @Test
    public void test_notifyStatus_FavoriteListStatus_device_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_FAVORITE_DEVICE_LIST_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(type, mFavoriteStatusObserver);
        HashMap<String, List<String>> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_FAVORITE_DEVICE_LIST, null);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check favorite device list change with null hashMap.
     */
    @Test
    public void test_notifyStatus_FavoriteListStatus_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_FAVORITE_DEVICE_LIST_CHANGED;
        mPhoneCallbackManagerModel.notifyStatus(type, new HashMap() {{put("String", "String");}});
    }

    /**
     * @brief Test method is used to check sorted device list change.
     */
    @Test
    public void test_notifyStatus_SortedListStatus() throws Exception {
        int type = PhoneHmiConstants.TYPE_SORTED_DEVICE_LIST_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(type, mSortedDeviceStatusObserver);
        HashMap<String, List<String>> hashMap = new HashMap<>();
        List<String> sortedDevicesList = new ArrayList<>();
        sortedDevicesList.add("abcd");
        hashMap.put(PhoneHmiConstants.KEY_SORTED_DEVICE_LIST, sortedDevicesList);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check sorted device list change with null list.
     */
    @Test
    public void test_notifyStatus_SortedListStatus_device_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_SORTED_DEVICE_LIST_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(type, mSortedDeviceStatusObserver);
        HashMap<String, List<String>> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_SORTED_DEVICE_LIST, null);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check sorted device list change with null hashMap.
     */
    @Test
    public void test_notifyStatus_SortedListStatus_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_SORTED_DEVICE_LIST_CHANGED;
        mPhoneCallbackManagerModel.notifyStatus(type, new HashMap() {{put("String", "String");}});
    }

    /**
     * @brief Test method is used to check Multi phone support status change.
     */
    @Test
    public void test_notifyStatus_MultiPhoneSupportStatus() throws Exception {
        int type = PhoneHmiConstants.TYPE_MULTI_PHONE_SUPPORT_STATUS;
        mPhoneCallbackManagerModel.registerObserver(type, mMultiPhoneStatusObserver);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        PhoneData phoneData = new PhoneData();
        phoneData.setMultiPhoneSupportStatus(true);
        hashMap.put(PhoneHmiConstants.KEY_MULTI_PHONE_SUPPORT_STATUS, phoneData);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check Multi phone support status change with null value.
     */
    @Test
    public void test_notifyStatus_MultiPhoneSupportStatus_phoneData_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_MULTI_PHONE_SUPPORT_STATUS;
        mPhoneCallbackManagerModel.registerObserver(type, mMultiPhoneStatusObserver);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_MULTI_PHONE_SUPPORT_STATUS, null);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check Multi phone support status change with null hashMap.
     */
    @Test
    public void test_notifyStatus_MultiPhoneSupportStatus_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_MULTI_PHONE_SUPPORT_STATUS;
        mPhoneCallbackManagerModel.notifyStatus(type, new HashMap() {{put("String", "String");}});
    }

    /**
     * @brief Test method is used to check projection Usb Attached change.
     */
    @Test
    public void test_notifyStatus_projectionUsbAttached() throws Exception {
        mType = PhoneHmiConstants.TYPE_PROJECTION_USB_ATTACHED;
        mPhoneCallbackManagerModel.registerObserver(mType, mProjectionStatusObserver);
        HashMap<String, DeviceData> hashMap = new HashMap<>();
        DeviceData deviceData = new DeviceData();
        deviceData.setUsbSerialNumber("a12");
        hashMap.put(PhoneHmiConstants.KEY_DEVICE_DATA, deviceData);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to check projection Usb Attached change with null value.
     */
    @Test
    public void test_notifyStatus_projectionUsbAttached_deviceData_null() throws Exception {
        mType = PhoneHmiConstants.TYPE_PROJECTION_USB_ATTACHED;
        mPhoneCallbackManagerModel.registerObserver(mType, mProjectionStatusObserver);
        HashMap<String, DeviceData> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_DEVICE_DATA, null);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to check projection Usb detached.
     */
    @Test
    public void test_notifyStatus_projectionUsbdetached() throws Exception {
        mType = PhoneHmiConstants.TYPE_PROJECTION_USB_DETACHED;
        mPhoneCallbackManagerModel.registerObserver(mType, mProjectionStatusObserver);
        HashMap<String, DeviceData> hashMap = new HashMap<>();
        DeviceData deviceData = new DeviceData();
        deviceData.setUsbSerialNumber("123456");
        hashMap.put(PhoneHmiConstants.KEY_DEVICE_DATA, deviceData);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to check projection Usb detached with null value.
     */
    @Test
    public void test_notifyStatus_projectionUsbdetached_deviceData_null() throws Exception {
        mType = PhoneHmiConstants.TYPE_PROJECTION_USB_DETACHED;
        mPhoneCallbackManagerModel.registerObserver(mType, mProjectionStatusObserver);
        HashMap<String, DeviceData> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_DEVICE_DATA, null);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to check search finished.
     */
    @Test
    public void test_notifyStatus_notifySearchFinished() throws Exception {
        int type = PhoneHmiConstants.TYPE_SEARCH_FINISHED;
        mPhoneCallbackManagerModel.registerObserver(type, mContactsObserver);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        PhoneData phoneData = new PhoneData();
        phoneData.setSearchDetails(mDeviceId, "abc", 0, 1);
        hashMap.put(PhoneHmiConstants.KEY_SEARCH_DATA, phoneData);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check  notify search finished with null value.
     */
    @Test
    public void test_notifyStatus_notifySearchFinished_phoneData_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_SEARCH_FINISHED;
        mPhoneCallbackManagerModel.registerObserver(type, mContactsObserver);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_SEARCH_DATA, null);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check search finished change with null hashMap.
     */
    @Test
    public void test_notifyStatus_notifySearchFinished_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_SEARCH_FINISHED;
        mPhoneCallbackManagerModel.notifyStatus(type, new HashMap() {{put("String", "String");}});
    }

    /**
     * @brief Test method is used to check audio gateway state change.
     */
    @Test
    public void test_notifyStatus_deviceDetailChanged() throws Exception {
        mType = PhoneHmiConstants.TYPE_DEVICE_DETAILS_CHANGE;
        mPhoneCallbackManagerModel.registerObserver(mType, mDeviceDataStatusObserver);
        HashMap<String, DeviceData> hashMap = new HashMap<>();
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("1235465Df");
        hashMap.put(PhoneHmiConstants.KEY_DEVICE_DETAILS, deviceData);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to check audio gateway state change with null value.
     */
    @Test
    public void test_notifyStatus_deviceDetailChanged_deviceData_null() throws Exception {
        mType = PhoneHmiConstants.TYPE_DEVICE_DETAILS_CHANGE;
        mPhoneCallbackManagerModel.registerObserver(mType, mDeviceDataStatusObserver);
        HashMap<String, DeviceData> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_DEVICE_DETAILS, null);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to tune knob scroll left.
     */
    @Test
    public void test_notifyStatus_onTuneKnobScrollLeft() throws Exception {
        mType = PhoneHmiConstants.TYPE_KNOB_SCROLL_LEFT;
        mPhoneCallbackManagerModel.registerObserver(mType, mHardControlsObserver);
        Integer stepSize = 0;
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_KNOB_SCROLL_LEFT, stepSize);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to tune knob scroll left with null value.
     */
    @Test
    public void test_notifyStatus_onTuneKnobScrollLeft_null() throws Exception {
        mType = PhoneHmiConstants.TYPE_KNOB_SCROLL_LEFT;
        mPhoneCallbackManagerModel.registerObserver(mType, mHardControlsObserver);
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_KNOB_SCROLL_LEFT, null);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to tune knob scroll right.
     */
    @Test
    public void test_notifyStatus_onTuneKnobScrollRight() throws Exception {
        mType = PhoneHmiConstants.TYPE_KNOB_SCROLL_RIGHT;
        mPhoneCallbackManagerModel.registerObserver(mType, mHardControlsObserver);
        Integer stepSize = 0;
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_KNOB_SCROLL_RIGHT, stepSize);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to tune knob scroll right with null value.
     */
    @Test
    public void test_notifyStatus_onTuneKnobScrollRight_null() throws Exception {
        mType = PhoneHmiConstants.TYPE_KNOB_SCROLL_RIGHT;
        mPhoneCallbackManagerModel.registerObserver(mType, mHardControlsObserver);
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_KNOB_SCROLL_RIGHT, null);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to notify personal account change.
     */
    @Test
    public void test_notifyStatus_notifyPersonalAccountChange() throws Exception {
        mType = PhoneHmiConstants.TYPE_PERSONAL_ACCOUNT_CHANGE;
        mPhoneCallbackManagerModel.registerObserver(mType, mPersonalActObserver);
        Integer updateStatus = 0;
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_PERSONAL_ACT_UPDATE_STATUS, updateStatus);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to tune knob browse enter.
     */
    @Test
    public void test_notifyStatus_onTuneKnobBrowseEnter() throws Exception {
        mType = PhoneHmiConstants.TYPE_KNOB_BROWSE_ENTER;
        mPhoneCallbackManagerModel.registerObserver(mType, mHardControlsObserver);
        Boolean isEnter = false;
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_KNOB_BROWSE_ENTER, isEnter);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to tune knob browse enter with null value.
     */
    @Test
    public void test_notifyStatus_onTuneKnobBrowseEnter_null() throws Exception {
        mType = PhoneHmiConstants.TYPE_KNOB_BROWSE_ENTER;
        mPhoneCallbackManagerModel.registerObserver(mType, mHardControlsObserver);
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_KNOB_BROWSE_ENTER, null);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to notify zero recent list.
     */
    @Test
    public void test_notifyStatus_notifyZeroRecentList() throws Exception {
        mType = PhoneHmiConstants.TYPE_ZERO_RECENT_LIST;
        mPhoneCallbackManagerModel.registerObserver(mType, mRecentsObserver);
        String deviceId = "5C:F7:E6:A4:8C:D6";
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_DEVICE_ID, deviceId);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to notify zero recent list with null value.
     */
    @Test
    public void test_notifyStatus_notifyZeroRecentList_null() throws Exception {
        mType = PhoneHmiConstants.TYPE_ZERO_RECENT_LIST;
        mPhoneCallbackManagerModel.registerObserver(mType, mRecentsObserver);
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_DEVICE_ID, null);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to notify emergency numbers list change.
     */
    @Test
    public void test_notifyStatus_notifyEmergencyNumbers() throws Exception {
        int type = PhoneHmiConstants.TYPE_PHONE_EMERGENCY_NUMBER;
        mPhoneCallbackManagerModel.registerObserver(type, mContactsObserver);
        HashMap<String, List<String>> hashMap = new HashMap<>();
        List<String> emergencyNumber = new ArrayList<>();
        emergencyNumber.add("abcd");
        hashMap.put(PhoneHmiConstants.KEY_EMERGENCY_AND_TOW, emergencyNumber);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to notify emergency numbers list change with null list.
     */
    @Test
    public void test_notifyStatus_notifyEmergencyNumbers_device_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_PHONE_EMERGENCY_NUMBER;
        mPhoneCallbackManagerModel.registerObserver(type, mContactsObserver);
        HashMap<String, List<String>> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_EMERGENCY_AND_TOW, null);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to notify emergency numbers list change with null hashMap.
     */
    @Test
    public void test_notifyStatus_notifyEmergencyNumbers_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_PHONE_EMERGENCY_NUMBER;
        mPhoneCallbackManagerModel.notifyStatus(type, new HashMap() {{put("String", "String");}});
    }

    /**
     * @brief Test method is used to notify device delete.
     */
    @Test
    public void test_notifyStatus_notifyDeviceDelete() throws Exception {
        int type = PhoneHmiConstants.TYPE_DELETE_DEVICE;
        mPhoneCallbackManagerModel.registerObserver(type, mDeviceDataStatusObserver);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        PhoneData phoneData = new PhoneData();
        phoneData.setDeletedDeviceDetails(mDeviceId, false, mDeviceData);
        hashMap.put(PhoneHmiConstants.KEY_DELETED_DEVICE_DETAILS, phoneData);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to notify device delete with null value.
     */
    @Test
    public void test_notifyStatus_notifyDeviceDelete_phoneData_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_DELETE_DEVICE;
        mPhoneCallbackManagerModel.registerObserver(type, mDeviceDataStatusObserver);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_DELETED_DEVICE_DETAILS, null);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to notify device delete change with null hashMap.
     */
    @Test
    public void test_notifyStatus_notifyDeviceDelete_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_DELETE_DEVICE;
        mPhoneCallbackManagerModel.notifyStatus(type, new HashMap() {{put("String", "String");}});
    }

    /**
     * @brief Test method is used to notify add device button state changed.
     */
    @Test
    public void test_notifyStatus_notifyAddDeviceButtonStateChanged() throws Exception {
        mType = PhoneHmiConstants.TYPE_ADD_DEVICE_BUTTON_STATE_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(mType, mAddDeviceButtonStatusObserver);
        Boolean enableStatus = false;
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_ADD_DEVICE_BUTTON_STATE, enableStatus);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to notify OnAppStop Status.
     */
    @Test
    public void test_notifyStatus_notifyOnAppStopStatus() throws Exception {
        mType = PhoneHmiConstants.TYPE_ON_APP_STOP_STATUS;
        mPhoneCallbackManagerModel.registerObserver(mType, mServiceLifeCycleStatusObserver);
        Boolean stopStatus = false;
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_ON_APP_STOP_STATUS, stopStatus);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to notify projection screen showing.
     */
    @Test
    public void test_notifyStatus_notifyProjectionScreenShowing() throws Exception {
        mType = PhoneHmiConstants.TYPE_PROJECTION_SCREEN_SHOWING;
        mPhoneCallbackManagerModel.registerObserver(mType, mProjectionScreenObserver);
        Boolean isShowing = false;
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_IS_PROJECTION_SHOWING, isShowing);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to notify package name on top activity change.
     */
    @Test
    public void test_notifyStatus_notifyPackageNameOnTopActivityChange() throws Exception {
        mType = PhoneHmiConstants.TYPE_TOP_ACTIVITY_PACKAGE_NAME;
        mPhoneCallbackManagerModel.registerObserver(mType, mProjectionScreenObserver);
        String packageName = PhoneHmiConstants.MEDIA_PACKAGE;
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_TOP_ACTIVITY_PACKAGE_NAME, packageName);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to notify missed calls message status.
     */
    @Test
    public void test_notifyStatus_notifyMissedCallsMessageStatus() throws Exception {
        mType = PhoneHmiConstants.TYPE_MISSED_CALL_MESSAGE_STATUS;
        mPhoneCallbackManagerModel.registerObserver(mType, mDndStatusObserver);
        Boolean isShowing = false;
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_MISSED_CALL_STATUS, isShowing);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to notify missed calls message status with null value.
     */
    @Test
    public void test_notifyStatus_notifyMissedCallsMessageStatus_null() throws Exception {
        mType = PhoneHmiConstants.TYPE_MISSED_CALL_MESSAGE_STATUS;
        mPhoneCallbackManagerModel.registerObserver(mType, mDndStatusObserver);
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_MISSED_CALL_STATUS, true);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to notify screen off message status.
     */
    @Test
    public void test_notifyStatus_notifyScreenOffStatusChanged() throws Exception {
        mType = PhoneHmiConstants.TYPE_SCREEN_OFF_STATUS_CHANGE;
        mPhoneCallbackManagerModel.registerObserver(mType, mDndStatusObserver);
        Boolean isShowing = false;
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_SCREEN_OFF_STATUS, 0);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to notify screen off status with null value.
     */
    @Test
    public void test_notifyStatus_notifyScreenOffStatusChanged_null() throws Exception {
        mType = PhoneHmiConstants.TYPE_SCREEN_OFF_STATUS_CHANGE;
        mPhoneCallbackManagerModel.registerObserver(mType, mDndStatusObserver);
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_SCREEN_OFF_STATUS, 0);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to check contacts data changed.
     */
    @Test
    public void test_notifyStatus_contactsDataChanged() throws Exception {
        int type = PhoneHmiConstants.TYPE_CONTACTS_DATA_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(type, mContactsObserver);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        PhoneData phoneData = new PhoneData();
        phoneData.setContactsListDetails(mDeviceId, 0);
        hashMap.put(PhoneHmiConstants.KEY_CONTACTS_DATA, phoneData);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check contacts data changed with null value.
     */
    @Test
    public void test_notifyStatus_contactsDataChanged_phoneData_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_CONTACTS_DATA_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(type, mContactsObserver);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_CONTACTS_DATA, null);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check contacts data changed with null hashMap.
     */
    @Test
    public void test_notifyStatus_contactsDataChanged_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_CONTACTS_DATA_CHANGED;
        mPhoneCallbackManagerModel.notifyStatus(type, new HashMap() {{put("String", "String");}});
    }

    /**
     * @brief Test method is used to check recents data changed.
     */
    @Test
    public void test_notifyStatus_RecentsDataChanged() throws Exception {
        int type = PhoneHmiConstants.TYPE_RECENTS_DATA_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(type, mRecentsObserver);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        PhoneData phoneData = new PhoneData();
        phoneData.setRecentsListDetails(mDeviceId, 0);
        hashMap.put(PhoneHmiConstants.KEY_RECENTS_DATA, phoneData);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check recents data changed with null value.
     */
    @Test
    public void test_notifyStatus_RecentsDataChanged_phoneData_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_RECENTS_DATA_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(type, mRecentsObserver);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_RECENTS_DATA, null);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check recents data changed with null hashMap.
     */
    @Test
    public void test_notifyStatus_RecentsDataChanged_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_RECENTS_DATA_CHANGED;
        mPhoneCallbackManagerModel.notifyStatus(type, new HashMap() {{put("String", "String");}});
    }
    /**
     * @brief Test method is used to check active phone changed.
     */
    @Test
    public void test_notifyStatus_ActivePhoneChanged() throws Exception {
        int type = PhoneHmiConstants.TYPE_ACTIVE_PHONE_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(type, mDeviceDataStatusObserver);
        HashMap<String, String> hashMap = new HashMap<>();
        String deviceId = new String();
        deviceId.equals(mDeviceId);
        hashMap.put(PhoneHmiConstants.KEY_DEVICE_ID, deviceId);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check active phone changed with null value.
     */
    @Test
    public void test_notifyStatus_ActivePhoneChanged_phoneData_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_ACTIVE_PHONE_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(type, mDeviceDataStatusObserver);
        HashMap<String, String> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_DEVICE_ID, null);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check active phone changed with null hashMap.
     */
    @Test
    public void test_notifyStatus_ActivePhoneChanged_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_ACTIVE_PHONE_CHANGED;
        mPhoneCallbackManagerModel.notifyStatus(type, new HashMap() {{put("String", "String");}});
    }

    /**
     * @brief Test method is used to check voice recognition status.
     */
    @Test
    public void test_notifyStatus_typeVoiceRecognitionStatus() throws Exception {
        int type = PhoneHmiConstants.TYPE_VOICE_RECOGNITION_STATUS_CHANGE;
        mPhoneCallbackManagerModel.registerObserver(type, mVrStatusObserver);
        HashMap<String, Integer> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_VOICE_RECOGNITION_STATUS, PhoneHmiConstants.TYPE_VOICE_RECOGNITION_STATUS_CHANGE);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check voice recognition status with null value.
     */
    @Test
    public void test_notifyStatus_typeVoiceRecognitionStatus_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_VOICE_RECOGNITION_STATUS_CHANGE;
        mPhoneCallbackManagerModel.registerObserver(type, mVrStatusObserver);
        HashMap<String, String> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_VOICE_RECOGNITION_STATUS, null);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check profile connection status change
     */
    @Test
    public void test_notifyStatus_profileConnectionStatus() throws Exception {
        int type = PhoneHmiConstants.TYPE_PROFILE_CONNECTION_STATUS_CHANGE;
        mPhoneCallbackManagerModel.registerObserver(type, mDeviceDataStatusObserver);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        PhoneData phoneData = new PhoneData();
        phoneData.setPairingDetails(0, mDeviceData);
        hashMap.put(PhoneHmiConstants.KEY_PROFILE_CONNECTION_STATUS_CHANGED, phoneData);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check  profile connection status change with null value.
     */
    @Test
    public void test_notifyStatus_profileConnectionStatus_phoneData_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_PROFILE_CONNECTION_STATUS_CHANGE;
        mPhoneCallbackManagerModel.registerObserver(type, mDeviceDataStatusObserver);
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_PROFILE_CONNECTION_STATUS_CHANGED, null);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check profile connection status change with null hashMap.
     */
    @Test
    public void test_notifyStatus_profileConnectionStatus_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_PROFILE_CONNECTION_STATUS_CHANGE;
        mPhoneCallbackManagerModel.notifyStatus(type, new HashMap() {{put("String", "String");}});
    }

    /**
     * @brief Test method is used to notify supported profile list change
     */
    @Test
    public void test_notifyStatus_notifySupportedProfileListChange() throws Exception {
        mType = PhoneHmiConstants.TYPE_SUPPORTED_PROFILES_LIST_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(mType, mDeviceDataStatusObserver);
        HashMap<String, DeviceData> hashMap = new HashMap<>();
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("1235465Df");
        hashMap.put(PhoneHmiConstants.KEY_DEVICE_DATA, deviceData);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to notifySupportedProfileListChang with null value.
     */
    @Test
    public void test_notifyStatus_notifySupportedProfileListChange_null() throws Exception {
        mType = PhoneHmiConstants.TYPE_SUPPORTED_PROFILES_LIST_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(mType, mDeviceDataStatusObserver);
        HashMap<String, DeviceData> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_DEVICE_DATA, null);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to notifySupportedProfileListChang with null hashMap.
     */
    @Test
    public void test_notifyStatus_notifySupportedProfileListChange_devicedata_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_PROFILE_CONNECTION_STATUS_CHANGE;
        mPhoneCallbackManagerModel.notifyStatus(type, new HashMap() {{put("String", "String");}});
    }

    /**
     * @brief Test method is used to check favorite contacts list changed
     */
    @Test
    public void test_notifyStatus_favoriteContactsListChanged() throws Exception {
        int type = PhoneHmiConstants.TYPE_SERVICE_FAVORITES_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(type, mFavoriteContactsObserver);
        HashMap<String, ArrayList<FavoriteContactData>> hashMap = new HashMap<>();
        ArrayList<FavoriteContactData> favoritesList = new ArrayList<>();
        FavoriteContactData favoriteContactData = new FavoriteContactData();
        favoritesList.add(favoriteContactData);
        hashMap.put(PhoneHmiConstants.KEY_FAVORITE_LIST_DATA, favoritesList);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check favorite contacts list changed with null value.
     */
    @Test
    public void test_notifyStatus_favoriteContactsListChanged_deviceData_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_SERVICE_FAVORITES_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(type, mFavoriteContactsObserver);
        HashMap<String, List<FavoriteContactData>> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_FAVORITE_LIST_DATA, null);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check favorite contacts list changed with hashMap as null.
     */
    @Test
    public void test_notifyStatus_FavoriteContactsListChanged_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_SERVICE_FAVORITES_CHANGED;
        HashMap<String, List<FavoriteContactData>> hashMap = new HashMap<>();
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }


    /**
     * @brief Test method is used to check bluetooth discovery finished.
     */
    @Test
    public void test_notifyStatus_notifyBluetoothDiscoveryFinished() throws Exception {
        mType = PhoneHmiConstants.TYPE_FINISHED_BLUETOOTH_DEVICE_SEARCH;
        mPhoneCallbackManagerModel.registerObserver(mType, mPairingStatusObserver);
        List<DeviceData> deviceDataList = new ArrayList<>();
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_FOUND_DEVICE_LIST, deviceDataList);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to check bluetooth discovery finished with device data null.
     */
    @Test
    public void test_notifyStatus_notifyBluetoothDiscoveryFinished_deviceData_null() throws Exception {
        mType = PhoneHmiConstants.TYPE_FINISHED_BLUETOOTH_DEVICE_SEARCH;
        mPhoneCallbackManagerModel.registerObserver(mType, mPairingStatusObserver);
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_FOUND_DEVICE_LIST, null);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to notify bluetooth discovery found.
     */
    @Test
    public void test_notifyStatus_notifyBluetoothDiscoveryFound() throws Exception {
        mType = PhoneHmiConstants.TYPE_FOUND_BLUETOOTH_DEVICE_SEARCH;
        mPhoneCallbackManagerModel.registerObserver(mType, mPairingStatusObserver);
        List<DeviceData> deviceDataList = new ArrayList<>();
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_FOUND_DEVICE_LIST, deviceDataList);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to notify bluetooth discovery found with device data null.
     */
    @Test
    public void test_notifyStatus_notifyBluetoothDiscoveryFound_deviceData_null() throws Exception {
        mType = PhoneHmiConstants.TYPE_FOUND_BLUETOOTH_DEVICE_SEARCH;
        mPhoneCallbackManagerModel.registerObserver(mType, mPairingStatusObserver);
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_FOUND_DEVICE_LIST, null);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to check Bt device capabilities changed.
     */
    @Test
    public void test_notifyStatus_onBtDeviceCapabilitiesChanged() throws Exception {
        int type = PhoneHmiConstants.TYPE_BT_DEVICE_CAPABILITY_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(type, mDeviceDataStatusObserver);
        HashMap<String, String> hashMap = new HashMap<>();
        String deviceId = new String();
        deviceId.equals(mDeviceId);
        hashMap.put(PhoneHmiConstants.KEY_DEVICE_ID, deviceId);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to check Bt device capabilities changed with null value.
     */
    @Test
    public void test_notifyStatus_onBtDeviceCapabilitiesChanged_phoneData_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_BT_DEVICE_CAPABILITY_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(type, mDeviceDataStatusObserver);
        HashMap<String, String> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_DEVICE_ID, null);
        mPhoneCallbackManagerModel.notifyStatus(type, hashMap);
    }

    /**
     * @brief Test method is used to notify Tbm call status changed.
     */
    @Test
    public void test_notifyStatus_notifyTbmCallStatusChanged() throws Exception {
        mType = PhoneHmiConstants.TYPE_DEVICE_MANAGER_TBM_CALL_STATUS;
        mPhoneCallbackManagerModel.registerObserver(mType, mDeviceDataStatusObserver);
        int eCallStatus = 0;
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_E_CALL_DATA, eCallStatus);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to notify Tbm call status changed.
     */
    @Test
    public void test_notifyStatus_notifyTbmCallStatusChanged_null() throws Exception {
        mType = PhoneHmiConstants.TYPE_DEVICE_MANAGER_TBM_CALL_STATUS;
        mPhoneCallbackManagerModel.registerObserver(mType, mDeviceDataStatusObserver);
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_E_CALL_DATA, 0);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to notify market type changed.
     */
    @Test
    public void test_notifyStatus_notifyMarketTypeChanged() throws Exception {
        mType = PhoneHmiConstants.TYPE_MARKET_STATUS_CHANGE;
        mPhoneCallbackManagerModel.registerObserver(mType, mContactsObserver);
        int marketType = 0;
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_MARKET_TYPE, marketType);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to notify market type changed with null.
     */
    @Test
    public void test_notifyStatus_notifyMarketTypeChanged_null() throws Exception {
        mType = PhoneHmiConstants.TYPE_MARKET_STATUS_CHANGE;
        mPhoneCallbackManagerModel.registerObserver(mType, mContactsObserver);
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_MARKET_TYPE, 0);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to notify the default case
     */
    @Test
    public void test_notify_default() throws Exception {
        mType = DEFAULT_VALUE;
        HashMap<String, Integer> hashMap = new HashMap<>();
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to notify All_Cases.
     */
    @Test
    public void test_notify_allCases() throws Exception {
//        PowerMockito.mockStatic(PhoneShortcutManager.class);
//        PowerMockito.mockStatic(PhoneBaseModel.class);
        PhoneBaseModel phoneBaseModel = mock(PhoneBaseModel.class);
        when(PhoneBaseModel.getInstance()).thenReturn(phoneBaseModel);
        when(PhoneBaseModel.getInstance().getVariantCountryCode()).thenReturn(22);
        PhoneShortcutManager phoneShortcutManager = mock(PhoneShortcutManager.class);
        when(PhoneShortcutManager.getInstance()).thenReturn(phoneShortcutManager);

        mType = DEFAULT_VALUE;
        HashMap<String, Integer> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_CALL_MUTE_DATA,1);
        for(int i=0;i<=40;i++)
            mPhoneCallbackManagerModel.notifyStatus(i, hashMap);
    }

    /**
     * @brief Method used to check register procedure of connection status observer.
     */
    @Test
    public void test_registerObserver_typeConnectionStatus() throws Exception {
        mType = PhoneHmiConstants.TYPE_DEVICE_DATA_STATUS_CHANGE;
        mPhoneCallbackManagerModel.registerObserver(mType, mConnectionStatusObserver);
    }

    /**
     * @brief Method used to check unregister procedure of connection status observer.
     */
    @Test
    public void test_unRegisterObserver_typeConnectionStatus()throws Exception {
        mType = PhoneHmiConstants.TYPE_DEVICE_DATA_STATUS_CHANGE;
        mPhoneCallbackManagerModel.unRegisterObserver(mType, mConnectionStatusObserver);
    }

    /**
     * @brief Method used to check unregister procedure of Dnd Status observer.
     */
    @Test
    public void test_unRegisterObserver_dndStatus() throws Exception {
        mType = PhoneHmiConstants.TYPE_GLOBAL_DND_STATUS;
        mPhoneCallbackManagerModel.unRegisterObserver(mType, mDndStatusObserver);
    }

    /**
     * @brief Method used to check unregister procedure of recent data changed observer.
     */
    @Test
    public void test_unRegisterObserver_recentsDataChanged() throws Exception {
        mType = PhoneHmiConstants.TYPE_RECENTS_DATA_CHANGED;
        mPhoneCallbackManagerModel.unRegisterObserver(mType, mRecentsObserver);
    }

    /**
     * @brief Method used to check unregister procedure of missed call alert observer.
     */
    @Test
    public void test_unRegisterObserver_missedCallAlert() throws Exception {
        mType = PhoneHmiConstants.TYPE_MISSED_CALL_COUNT_CHANGED;
        mPhoneCallbackManagerModel.unRegisterObserver(mType, mMissedCallAlertObserver);
    }

    /**
     * @brief Method used to check unregister procedure of projection status observer.
     */
    @Test
    public void test_unRegisterObserver_projectionStatus() throws Exception {
        mType = PhoneHmiConstants.TYPE_PROJECTION_STATUS_OBSERVER;
        mPhoneCallbackManagerModel.unRegisterObserver(mType, mProjectionStatusObserver);
    }

    /**
     * @brief Method used to check unregister procedure of type tune knob scroll observer.
     */
    @Test
    public void test_unRegisterObserver_typeTuneKnobScroll() throws Exception {
        mType = PhoneHmiConstants.TYPE_TUNE_KNOB_SCROLL;
        mPhoneCallbackManagerModel.unRegisterObserver(mType, mHardControlsObserver);
    }

    /**
     * @brief Method used to check unregister procedure of personal act observer.
     */
    @Test
    public void test_unRegisterObserver_typePersonalAccountChange() throws Exception {
        mType = PhoneHmiConstants.TYPE_PERSONAL_ACCOUNT_CHANGE;
        mPhoneCallbackManagerModel.unRegisterObserver(mType, mPersonalActObserver);
    }

    /**
     * @brief Method used to check unregister procedure of projection screen observer.
     */
    @Test
    public void test_unRegisterObserver_typeProjectionScreenShowing() throws Exception {
        mType = PhoneHmiConstants.TYPE_PROJECTION_SCREEN_SHOWING;
        mPhoneCallbackManagerModel.unRegisterObserver(mType, mProjectionScreenObserver);
    }

    /**
     * @brief Method used to check unregister procedure of connection status observer.
     */
    @Test
    public void test_unRegisterObserver_AllCases() throws Exception {
        for(int i=14;i<=40;i+=2) {
            if(i==28) {
                i=38;
            }
            mPhoneCallbackManagerModel.unRegisterObserver(i, mConnectionStatusObserver);
        }
        mPhoneCallbackManagerModel.unRegisterObserver(500, mConnectionStatusObserver);
        mPhoneCallbackManagerModel.unRegisterObserver(501, mConnectionStatusObserver);
    }

    /**
     * @brief Test method is used to check device data status change.
     */
    @Test
    public void test_notifyStatus_typeDeviceDataStatusChanged() throws Exception {
        mType = PhoneHmiConstants.TYPE_DEVICE_DATA_STATUS_CHANGE;
        mPhoneCallbackManagerModel.registerObserver(mType, mConnectionStatusObserver);
        HashMap<String, DeviceData> hashMap = new HashMap<>();
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("1235465Df");
        hashMap.put(PhoneHmiConstants.KEY_DEVICE_DATA, deviceData);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to check device data status change.
     */
    @Test
    public void test_notifyStatus_typeDeviceDataStatusChanged_deviceData_null() throws Exception {
        mType = PhoneHmiConstants.TYPE_DEVICE_DATA_STATUS_CHANGE;
        mPhoneCallbackManagerModel.registerObserver(mType, mConnectionStatusObserver);
        HashMap<String, DeviceData> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_DEVICE_DATA, null);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method used to check register process of paired device list change status observer.
     * @exception ClassCastException: this method throws ClassCastException
     */
    @Test
    public void test_registerObserver_typePairedListStatusChanged() throws ClassCastException {
        int type = PhoneHmiConstants.TYPE_PAIRED_DEVICE_LIST_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(type, mCallStatusObserver);
    }

    /**
     * @brief Method used to check unregister Paired List status observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_unRegisterObserver_typePairedListStatusChanged() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_PAIRED_DEVICE_LIST_CHANGED;
        mPhoneCallbackManagerModel.unRegisterObserver(mType, mCallStatusObserver);
    }

    /**
     * @brief Method used to check register process of call status observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_registerObserver_callStatus() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_CALL_STATUS_OBSERVER;
        mPhoneCallbackManagerModel.registerObserver(mType, mCallStatusObserver);
    }

    /**
     * @brief Method used to check register process of pairing status observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_registerObserver_pairingStatus() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_PAIRING_STATUS_OBSERVER;
        mPhoneCallbackManagerModel.registerObserver(mType, mPairingStatusObserver);
    }

    /**
     * @brief Method used to check register process of contacts observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_registerObserver_contactsObserver() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_CONTACTS_DATA_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(mType, mContactsObserver);
    }

    /**
     * @brief Method used to check register process of recents data observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_registerObserver_recentsDataChanged() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_RECENTS_DATA_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(mType, mRecentsObserver);
    }

    /**
     * @brief Method used to check register process of voice recognition status observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_registerObserver_voiceRecognitionStatusChange() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_VOICE_RECOGNITION_STATUS_CHANGE;
        mPhoneCallbackManagerModel.registerObserver(mType, mVrStatusObserver);
    }

    /**
     * @brief Method used to check register process of service favorites changed observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_registerObserver_serviceFavoritesChanged() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_SERVICE_FAVORITES_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(mType, mFavoriteContactsObserver);
    }

    /**
     * @brief Method used to check register process of projection status observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_registerObserver_projectionStatus() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_PROJECTION_STATUS_OBSERVER;
        mPhoneCallbackManagerModel.registerObserver(mType, mProjectionStatusObserver);
    }

    /**
     * @brief Test method is used to check dd Status Change.
     */
    @Test
    public void test_registerObserver_ddStatusChange() throws Exception {
        mType = PhoneHmiConstants.TYPE_DD_STATUS_CHANGE;
        mPhoneCallbackManagerModel.registerObserver(mType, mDdStatusObserver);
        HashMap hashMap = new HashMap<>();
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("1235465Df");
        hashMap.put(PhoneHmiConstants.KEY_DD_TYPE, 1);
        hashMap.put(PhoneHmiConstants.KEY_DD_STATUS, 1);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to check dd Status Change change with null value.
     */
    @Test
    public void test_registerObserver_ddStatusChange_null() throws Exception {
        mType = PhoneHmiConstants.TYPE_DD_STATUS_CHANGE;
        mPhoneCallbackManagerModel.registerObserver(mType, mDdStatusObserver);
        HashMap hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_DD_TYPE, 1);
        hashMap.put(PhoneHmiConstants.KEY_DD_STATUS, 1);
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Method used to check register process of tune knob scroll observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_registerObserver_tuneKnobScroll() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_TUNE_KNOB_SCROLL;
        mPhoneCallbackManagerModel.registerObserver(mType, mHardControlsObserver);
    }

    /**
     * @brief Method used to check register process of personal account observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_registerObserver_personalAccountChange() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_PERSONAL_ACCOUNT_CHANGE;
        mPhoneCallbackManagerModel.registerObserver(mType, mPersonalActObserver);
    }

    /**
     * @brief Method used to check register process of add device button state observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_registerObserver_addDeviceButtonStateChanged() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_ADD_DEVICE_BUTTON_STATE_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(mType, mAddDeviceButtonStatusObserver);
    }

    /**
     * @brief Method used to check register process of missed call count observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_registerObserver_missedCallCountChanged() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_MISSED_CALL_COUNT_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(mType, mMissedCallAlertObserver);
    }

    /**
     * @brief Method used to check register process of Service Life Cycle Status observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_registerObserver_serviceLifeCycleStatus() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_ON_APP_STOP_STATUS;
        mPhoneCallbackManagerModel.registerObserver(mType, mServiceLifeCycleStatusObserver);
    }

    /**
     * @brief Method used to check register process of projection Screen observer
     * @exception ClassCastException: Method throws ClassCastException
     */
    @Test
    public void test_registerObserver_projectionScreen() throws ClassCastException {
        mType = PhoneHmiConstants.TYPE_PROJECTION_SCREEN_SHOWING;
        mPhoneCallbackManagerModel.registerObserver(mType, mProjectionScreenObserver);
    }

    /**
     * @brief Test method is used to check paired device list status changes.
     */
    @Test
    public void test_notifyStatus_typePairedListStatusChanged() throws Exception {
        mType = PhoneHmiConstants.TYPE_PAIRED_DEVICE_LIST_CHANGED;
        mPhoneCallbackManagerModel.registerObserver(mType, mCallStatusObserver);
        HashMap<String, Integer> hashMap = new HashMap<>();
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @brief Test method is used to check Paired List status with null value.
     */
    @Test
    public void test_notifyStatus_typePairedListStatusChanged_null() throws Exception {
        int type = PhoneHmiConstants.TYPE_PAIRED_DEVICE_LIST_CHANGED;
        mPhoneCallbackManagerModel.notifyStatus(type, new HashMap() {{put("String", "String");}});
    }

    /**
     * @brief Method used to test RegisterObserver
     */
    @Test
    public void test_registerObserver() throws Exception {
        mPhoneCallbackManagerModel.registerObserver(0, null);
    }

    /**
     * @brief Method used to test UnRegisterObserver
     */
    @Test
    public void test_unRegisterObserver() throws Exception {
        mPhoneCallbackManagerModel.unRegisterObserver(0, null);
    }

    /**
     * @brief Method used to test GetInstance
     */
    @Test
    public void test_getInstance() throws Exception {
        PhoneCallbackManagerModel result = PhoneCallbackManagerModel.getInstance();
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Method used to test NotifyStatus
     */
    @Test
    public void test_notifyStatus() throws Exception {
        mPhoneCallbackManagerModel.notifyStatus(0, new HashMap() {{put("String", "String");}});
    }

    /**
     * @brief Method used to test notifyMissedCallsMessageStatus
     */
    @Test
    public void test_notifyMissedCallsMessageStatus() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_MISSED_CALL_STATUS,true);

        Method method = PhoneCallbackManagerModel.class.getDeclaredMethod("notifyMissedCallsMessageStatus",
                HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifyScreenOffStatusChanged
     */
    @Test
    public void test_notifyScreenOffStatusChanged() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_SCREEN_OFF_STATUS, 0);
        Method method = PhoneCallbackManagerModel.class.getDeclaredMethod("notifyScreenOffStatusChanged",
                HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifyProjectionScreenShowing
     */
    @Test
    public void test_notifyProjectionScreenShowing() throws Exception {
        HashMap hashMap= new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_IS_PROJECTION_SHOWING, true);
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyProjectionScreenShowing", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test top activity change
     */
    @Test
    public void test_notifyPackageNameOnTopActivityChange() throws Exception {
        HashMap hashMap= new HashMap();
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyPackageNameOnTopActivityChange", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifyDeviceDelete
     */
    @Test
    public void test_notifyDeviceDelete() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_DELETED_DEVICE_DETAILS, mock(PhoneData.class));
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyDeviceDelete", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifyEmergencyNumbers
     */
    @Test
    public void test_notifyEmergencyNumbers() throws Exception {
        HashMap hashMap = null;
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyEmergencyNumbers", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifyPairingStatus
     */
    @Test
    public void test_notifyPairingStatus() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_PAIRING_DATA, mock(PhoneData.class));
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyPairingStatus", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifySspPairingRequest
     */
    @Test
    public void test_notifySspPairingRequest() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_CODE, mock(PhoneData.class));
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifySspPairingRequest", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifyCallStatus
     */
    @Test
    public void test_notifyCallStatus() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_CALL_STATUS_DATA, mock(List.class));
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyCallStatus", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifyCallDuration
     */
    @Test
    public void test_notifyCallDuration() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_CALL_DURATION_DATA, mock(PhoneData.class));
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyCallDuration", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifyCallMuteStatusChange
     */
    @Test
    public void test_notifyCallMuteStatusChange() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_CALL_MUTE_DATA, 1);
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyCallMuteStatusChange", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel,hashMap);
    }

    /**
     * @brief Method used to test notifyDeviceDataStatusChange
     */
    @Test
    public void test_notifyDeviceDataStatusChange() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_DEVICE_DETAILS, new DeviceData("", "", null));
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyDeviceDataStatusChange", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifyCallTransferStatusChange
     */
    @Test
    public void test_notifyCallTransferStatusChange() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_CALL_TRANSFER_DATA, mock(PhoneData.class));
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyCallTransferStatusChange", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifyBindStatus
     */
    @Test
    public void test_notifyBindStatus() throws Exception {
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyBindStatus");
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel);
    }

    /**
     * @brief Method used to test notifyPairedDeviceListChanged
     */
    @Test
    public void test_notifyPairedDeviceListChanged() throws Exception {
        HashMap hashMap = null;
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyPairedDeviceListChanged");
        method.setAccessible(true);
//        PowerMockito.mockStatic(PhoneShortcutManager.class);
        PhoneShortcutManager phoneShortcutManager = mock(PhoneShortcutManager.class);
        when(PhoneShortcutManager.getInstance()).thenReturn(phoneShortcutManager);
        PhoneShortcutManager.getInstance().onPairedListChanged();

        method.invoke(mPhoneCallbackManagerModel);
    }

    /**
     * @brief Method used to test notifyBluetoothDiscoveryFinished
     */
    @Test
    public void test_notifyBluetoothDiscoveryFinished() throws Exception {
        List<DeviceData> deviceDataList = new ArrayList<>();
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_FOUND_DEVICE_LIST, deviceDataList);
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyBluetoothDiscoveryFinished", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifyBluetoothDiscoveryFound
     */
    @Test
    public void test_notifyBluetoothDiscoveryFound() throws Exception {
        List<DeviceData> deviceDataList = new ArrayList<>();
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_FOUND_DEVICE_LIST, deviceDataList);
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyBluetoothDiscoveryFound", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifyGlobalDndStatusChange
     */
    @Test
    public void test_notifyGlobalDndStatusChange() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_GLOBAL_DND_STATUS, mock(PhoneData.class));
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyGlobalDndStatusChange", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifyMultiPhoneSupportChanged
     */
    @Test
    public void test_notifyMultiPhoneSupportChanged() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_MULTI_PHONE_SUPPORT_STATUS, mock(PhoneData.class));
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyMultiPhoneSupportChanged", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifyAudioGatewayStateChanged
     */
    @Test
    public void test_notifyAudioGatewayStateChanged() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_DEVICE_DETAILS, new DeviceData("","",null));
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyAudioGatewayStateChanged", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifyActivePhoneChanged
     */
    @Test
    public void test_notifyActivePhoneChanged() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_DEVICE_DETAILS, new DeviceData("","",null ));
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyActivePhoneChanged", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifySortedDeviceListChange
     */
    @Test
    public void test_notifySortedDeviceListChange() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_SORTED_DEVICE_LIST, mock(List.class));
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifySortedDeviceListChange", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }


    /**
     * @brief Method used to test notifyContactsListChanged
     */
    @Test
    public void test_notifyContactsListChanged() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_CONTACTS_DATA, mock(PhoneData.class));
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyContactsListChanged", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }


    /**
     * @brief Method used to test notifyRecentsListChanged
     */
    @Test
    public void test_notifyRecentsListChanged() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_RECENTS_DATA, mock(PhoneData.class));
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyRecentsListChanged", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }


    /**
     * @brief Method used to test notifyOnAppStopStatus
     */
    @Test
    public void test_notifyOnAppStopStatus() throws Exception {
        HashMap hashMap = null;
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyOnAppStopStatus", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test voiceRecognitionStatusChanged
     */
    @Test
    public void test_voiceRecognitionStatusChanged() throws Exception {
        HashMap hashMap = new HashMap();
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("voiceRecognitionStatusChanged", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifyAddDeviceButtonStateChanged
     */
    @Test
    public void test_notifyAddDeviceButtonStateChanged() throws Exception {
        HashMap hashMap = null;
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyAddDeviceButtonStateChanged", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifyProfileConnectionStatusChange
     */
    @Test
    public void test_notifyProfileConnectionStatusChange() throws Exception {
        HashMap hashMap1 = new HashMap();
        hashMap1.put(PhoneHmiConstants.KEY_PROFILE_CONNECTION_STATUS_CHANGED, mock(PhoneData.class));

        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyProfileConnectionStatusChange", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap1);
    }

    /**
     * @brief Method used to test notifySupportedProfileListChange
     */
    @Test
    public void test_notifySupportedProfileListChange() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_DEVICE_DATA, new DeviceData("", "", null));
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifySupportedProfileListChange", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifyUsbDeviceAttached
     */
    @Test
    public void test_notifyUsbDeviceAttached() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_DEVICE_DATA, new DeviceData(" ", " ", null));
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyUsbDeviceAttached", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifyUsbDeviceDetached
     */
    @Test
    public void test_notifyUsbDeviceDetached() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_DEVICE_DATA, new DeviceData("", " ", null ));
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyUsbDeviceDetached", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifyFavoriteContactsListChanged
     */
    @Test
    public void test_notifyFavoriteContactsListChanged() throws Exception {
        HashMap hashMap = null;
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyFavoriteContactsListChanged", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifySearchFinished
     */
    @Test
    public void test_notifySearchFinished() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_SEARCH_DATA, mock(PhoneData.class));
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifySearchFinished", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifyERestrictionStateChanged
     */
    @Test
    public void test_notifyERestrictionStateChanged() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_DD_TYPE, 1);
        hashMap.put(PhoneHmiConstants.KEY_DD_STATUS, 1);

        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyERestrictionStateChanged", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test onTuneKnobBrowseEnter
     */
    @Test
    public void test_onTuneKnobBrowseEnter() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_KNOB_BROWSE_ENTER, true);
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("onTuneKnobBrowseEnter", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test onTuneKnobScrollRight
     */
    @Test
    public void test_onTuneKnobScrollRight() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_KNOB_SCROLL_RIGHT, 1);
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("onTuneKnobScrollRight", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifyPersonalAccountChange
     */
    @Test
    public void test_notifyPersonalAccountChange() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_PERSONAL_ACT_UPDATE_STATUS, 1);
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyPersonalAccountChange", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test onTuneKnobScrollLeft
     */
    @Test
    public void test_onTuneKnobScrollLeft() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_KNOB_SCROLL_LEFT, 1);
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("onTuneKnobScrollLeft", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifyZeroRecentList
     */
    @Test
    public void test_notifyZeroRecentList() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_DEVICE_ID, "DevID");
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyZeroRecentList", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test onBtDeviceCapabilitiesChanged
     */
    @Test
    public void test_onBtDeviceCapabilitiesChanged() throws Exception {
        HashMap hashMap = null;
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("onBtDeviceCapabilitiesChanged", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test NotifyMissedCallCounterChanged
     */
    @Test
    public void test_notifyMissedCallCounterChanged() throws Exception {
        mPhoneCallbackManagerModel.notifyMissedCallCounterChanged(1,"device");
    }

    /**
     * @brief Method used to test notifyCallStatusForce
     */
    @Test
    public void test_notifyCallStatusForce() throws Exception {
        List<CallData> callDataList=new ArrayList<>();
        CallData callData = new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        callDataList.add(callData);
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyCallStatusForce", List.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel,callDataList);
    }

    /**
     * @brief Method used to test rebindSuccess
     */
    @Test
    public void test_rebindSuccess() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_SERVICE_UNBIND_DATA, 1);
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("rebindSuccess", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel,hashMap);
    }

    /**
     * @brief Method used to test NotifyDndStatusChanged
     */
    @Test
    public void test_notifyDndStatusChanged() throws Exception {
        mPhoneCallbackManagerModel.notifyDndStatusChanged(true,"device");
    }

    /**
     * @brief Method used to test notifyTbmCallStatusChanged
     */
    @Test
    public void test_notifyTbmCallStatusChanged() throws Exception {
        HashMap hashMap = null;
        Method method = PhoneCallbackManagerModel.class.getDeclaredMethod("notifyTbmCallStatusChanged",
                HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }


    /**
     * @brief Method used to test notifyMarketTypeChanged
     */
    @Test
    public void test_notifyMarketTypeChanged() throws Exception {
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_MARKET_TYPE, 0);
        Method method = PhoneCallbackManagerModel.class.getDeclaredMethod("notifyMarketTypeChanged",
                HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @breif Test method to notifyCpRecentListChanged
     */
    @Test
    public void test_notifyCpRecentListChanged() throws Exception{
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyCpRecentListChanged");
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel);
    }

    /**
     * @breif Test method to notifyCpFavoriteListChanged
     */
    @Test
    public void test_notifyCpFavoriteListChanged() throws Exception{
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyCpFavoriteListChanged");
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel);
    }

    /**
     * @breif Test method is used to notify power status change.
     */
    @Test
    public void test_notifyPowerStatusChange() throws Exception{
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_POWER_STATE, 0);
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyPowerStatusChange", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @breif Test method is used to notify HU name
     */
    @Test
    public void test_notifyHeadUnitName() throws Exception{
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_HU_NAME, "Uconnect-123456");
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyHeadUnitName", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Test method is used to notify Menubar highlight
     */
    @Test
    public void test_notifyStatus_notifyMenuBarHighlight() throws Exception {
        mType = PhoneHmiConstants.TYPE_MENUBAR_HIGHLIGHT_PACKAGE;
        HashMap hashMap = new HashMap();
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @breif Test method is used to Menubar highlight
     */
    @Test
    public void test_notifyMenuBarHighlight() throws Exception{
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_MENUBAR_HIGHLIGHT_PACKAGE_NAME, "com.mea.meaa.launcher");
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyMenuBarHighlight", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Test method is used to set Global DND status upon per device dnd changes
     */
    @Test
    public void test_notifyStatus_notifyGlobalDndUponPerDeviceChange() throws Exception {
        mType = PhoneHmiConstants.TYPE_GLOBAL_DND_UPON_PER_DEVICE;
        HashMap hashMap = new HashMap();
        mPhoneCallbackManagerModel.notifyStatus(mType, hashMap);
    }

    /**
     * @breif Test method is used to set Global DND status upon per device dnd changes
     */
    @Test
    public void test_notifyGlobalDndUponPerDeviceChange() throws Exception{
        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyGlobalDndUponPerDeviceChange");
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel);
    }

    /**
     * @breif Test method is used to notify the carlife connecting screen showing notification.
     */
    @Test
    public void test_notifyCarLifeConnectingScreenShowing() throws Exception {
        HashMap hashMap =  new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_IS_CL_CONNECTING_SHOWING, true);

        Method method = PhoneCallbackManagerModel.class
                .getDeclaredMethod("notifyCarLifeConnectingScreenShowing", HashMap.class);
        method.setAccessible(true);
        method.invoke(mPhoneCallbackManagerModel, hashMap);
    }

    /**
     * @brief Method used to test notifyProfileConnectionStatusChange cases
     */
    @Test
    public void test_notifyProfileConnectionStatusChange_cases() throws Exception {
        IPhoneBaseObserver statusObserver = mock(IDeviceDataStatusObserver.class);
        CopyOnWriteArrayList<IDeviceDataStatusObserver> deviceDataStatusObserver =
                new CopyOnWriteArrayList<>();
        deviceDataStatusObserver.add((IDeviceDataStatusObserver) statusObserver);
        Field field = PhoneCallbackManagerModel.class.getDeclaredField("mDeviceDataStatusObserver");
        field.setAccessible(true);
        field.set(mPhoneCallbackManagerModel, deviceDataStatusObserver);

        for (int i = 0; i <= 10; i++) {
            PhoneData phoneData = new PhoneData();
            phoneData.setProfileStatus("devID", i, 0);
            phoneData.setPairingDetails(1, new DeviceData("", "", null));
            HashMap hashMap1 = new HashMap();
            hashMap1.put(PhoneHmiConstants.KEY_PROFILE_CONNECTION_STATUS_CHANGED, phoneData);

            Method method = PhoneCallbackManagerModel.class
                    .getDeclaredMethod("notifyProfileConnectionStatusChange", HashMap.class);
            method.setAccessible(true);
            method.invoke(mPhoneCallbackManagerModel, hashMap1);
        }
    }



}