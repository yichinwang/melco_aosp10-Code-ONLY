package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.ism;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EDisplayTempPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EGeolocationPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAbnormalDisplayTempPopupStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IRadioOffDelayListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IFullHmiDisplayStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;

import org.junit.Assert;
import org.junit.Before;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*","org.robolectric.*","android.*"})
@PrepareForTest({ LogUtility.class})
public class IsmManagerTest {

    @Rule
    public PowerMockRule powerMockRule=new PowerMockRule();
    /**
     * Variable to store object of IsmManager
     */
    @InjectMocks
    IsmManager mIsmManager;
    /**
     * Variable to store object of Context
     */
    @Mock
    Context mContext;

    /**
     * Variable to store object of IAvailabilityChangeListener.
     */
    @Mock
    IAvailabilityChangeListener mIAvailabilityChangeListener;

    /**
     * Variable to store object of ISystemStateListener.
     */
    @Mock
    ISystemStateListener mISystemStateListener;

    /**
     * Variable to store object of IFullHmiDisplayStatusListener.
     */
    @Mock
    IFullHmiDisplayStatusListener mIFullHmiDisplayStatusListener;

    /**
     * Variable to store object of IInfotainmentStateManagerService.
     */
    @Mock
    IInfotainmentStateManagerService mInfotainmentStateManagerService;

    /**
     * Variable to store object of IIsmBinderReceiver.
     */
    @Mock
    IIsmBinderReceiver ismBinderReceiver;

    /**
     * Variable to store object of IIsmBinderReceiver.
     */
    @Mock
    ServiceConnection mServiceConnection;

    @Mock
    LogUtility mLogUtility;

    @Mock
    ComponentName mcomponentName;

    @Mock
    IBinder iBinder;

    Object mIsmConnectionobject;
    /**
     * @brief Private Method used to initialize the data members in TripBWidgetModel class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mIsmManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mIsmManager, value);

    }
    private Object setField(String fieldName) throws Exception {
        Field privateField = mIsmManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        return privateField.get(mIsmManager);
    }
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        suppress(constructor(LogUtility.class));
        suppress(methodsDeclaredIn(LogUtility.class));
        mIsmManager = IsmManager.getInstance();
        mIsmConnectionobject =setField("mIsmConnection");
    }

    /**
     * @brief Method to test getInstance method.
     */
    @Test
    public void test_getInstance() {
        IsmManager result = mIsmManager.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test setContext method.
     */
    @Test
    public void test_onServiceConnected1() throws Exception{

        Whitebox.invokeMethod(mIsmConnectionobject,"onServiceConnected",mcomponentName,iBinder);

    }

    /**
     * @brief Method to test setContext method.
     */
    @Test
    public void test_setContext() {
        mIsmManager.setContext(mContext);

    }

    /**
     * @brief Method to test bindService method.
     */
    @Test
    public void test_bindService() {
        mIsmManager.bindService(mContext);


    }

    /**
     * @brief Method to test subscribeSystemState method.
     */
    @Test
    public void test_subscribeSystemState() throws Exception{
        setPrivateField("mInfotainmentStateManagerService",mInfotainmentStateManagerService);
        mIsmManager.subscribeSystemState(mISystemStateListener);
    }

    /**
     * @brief Method to test unSubscribeSystemState method.
     */
    @Test
    public void test_unSubscribeSystemState() throws Exception{
        setPrivateField("mInfotainmentStateManagerService",mInfotainmentStateManagerService);
        mIsmManager.unSubscribeSystemState(mISystemStateListener);
    }

    /**
     * @brief Method to test subscribeScreenOff method.
     */
    @Test
    public void test_subscribeScreenOff() throws Exception{
        setPrivateField("mInfotainmentStateManagerService",mInfotainmentStateManagerService);
        mIsmManager.subscribeScreenOff(mIAvailabilityChangeListener);
    }
    /**
     * @brief Method to test unSubscribeScreenOff method.
     */
    @Test
    public void test_unSubscribeScreenOff() throws Exception{
        setPrivateField("mInfotainmentStateManagerService",mInfotainmentStateManagerService);
        mIsmManager.unSubscribeScreenOff(mIAvailabilityChangeListener);
    }


    /**
     * @brief Method to test subscribeFullHmiDisplayStatus method.
     */
    @Test
    public void test_subscribeFullHmiDisplayStatus() throws Exception{
        setPrivateField("mInfotainmentStateManagerService",mInfotainmentStateManagerService);
        mIsmManager.subscribeFullHmiDisplayStatus(mIFullHmiDisplayStatusListener);
    }
    /**
     * @brief Method to test unSubscribeFullHmiDisplayStatus method.
     */
    @Test
    public void test_unSubscribeFullHmiDisplayStatus() throws Exception{
        setPrivateField("mInfotainmentStateManagerService",mInfotainmentStateManagerService);
        mIsmManager.unSubscribeFullHmiDisplayStatus(mIFullHmiDisplayStatusListener);
    }

    /**
     * @brief Method to test notifyIsmBinderReceived method.
     */
    @Test
    public void test_notifyIsmBinderReceived() {
        mIsmManager.notifyIsmBinderReceived();

    }

    /**
     * @brief Method to test registerIsmBinderListener method.
     */
    @Test
    public void test_registerIsmBinderListener() throws Exception {
        mIsmManager.registerIsmBinderListener(ismBinderReceiver);

    }

    /**
     * @brief Method to test onServiceConnected method.
     */
    @Test
    public void test_onServiceConnected() throws Exception{
        setPrivateField("mIsmConnection",mServiceConnection);
        mServiceConnection.onServiceConnected(null,null);

    }
    /**
     * @brief Method to test onServiceDisconnected method.
     */
    @Test
    public void test_onServiceDisconnected() throws Exception{
        setPrivateField("mIsmConnection",mServiceConnection);
        mServiceConnection.onServiceDisconnected(null);

    }

  /**
   * @brief Method to test getFullHmiDisplayStatus method.
 */
    @Test
    public void test_getFullHmiDisplayStatus() throws Exception {
        boolean result = mIsmManager.getFullHmiDisplayStatus();
        assertFalse(result);

    }

    /**
     * @brief Method to test null getFullHmiDisplayStatus method.
     */
    @Test
    public void test_true_getFullHmiDisplayStatus() throws Exception {
        setPrivateField("mInfotainmentStateManagerService", mInfotainmentStateManagerService);
        when(mInfotainmentStateManagerService.getFullHmiDisplayStatus()).thenReturn(true);
        boolean result = mIsmManager.getFullHmiDisplayStatus();
        assertTrue(result);

    }

    /**
     * @brief Method to test getSystemState method.
     */
    @Test
    public void test_getSystemState() throws Exception{
        ESystemState result = mIsmManager.getSystemState();
        assertEquals(ESystemState.UNKNOWN,result);
    }


    /**
     * @brief Method to test null getSystemState method.
     */
    @Test
    public void test_Null_getSystemState() throws Exception {
        IInfotainmentStateManagerService mockValue = PowerMockito.mock(IInfotainmentStateManagerService.class);
        ESystemState  eSystemState =PowerMockito.mock(ESystemState.class);
        Field privateField = mIsmManager.getClass().getDeclaredField("mInfotainmentStateManagerService");
        privateField.setAccessible(true);
        privateField.set(mIsmManager, mockValue);
        when(mockValue.getSystemState()).thenReturn(eSystemState);
        ESystemState result= mIsmManager.getSystemState();
        assertEquals(eSystemState,result);
    }

        /**
         * @brief Method to test geolocationPopupStatusChanged method.
         */
    @Test
    public void test_geolocationPopupStatusChanged() throws Exception {
        IInfotainmentStateManagerService mockValue = PowerMockito.mock(IInfotainmentStateManagerService.class);
        EGeolocationPopupStatus eGeolocationPopupStatus = PowerMockito.mock(EGeolocationPopupStatus.class);
        Field privateField = mIsmManager.getClass().getDeclaredField("mInfotainmentStateManagerService");
        privateField.setAccessible(true);
        privateField.set(mIsmManager,mockValue );
        mIsmManager.geolocationPopupStatusChanged(eGeolocationPopupStatus);
    }

    /**
     * @brief Method to test onServiceDisconnected method.
     */
    @Test
    public void catch_geolocationPopupStatusChanged() throws Exception {
        EGeolocationPopupStatus eGeolocationPopupStatus = PowerMockito.mock(EGeolocationPopupStatus.class);

        mIsmManager.geolocationPopupStatusChanged(eGeolocationPopupStatus);
    }

   /**
     * @brief Method to test subscribeAbnormalDisplayTempPopupStatus method.
     */
    @Test
    public void test_subscribeAbnormalDisplayTempPopupStatus() throws Exception {
        IAbnormalDisplayTempPopupStatusListener abnormalDisplayTempPopupStatusListener = PowerMockito.mock(IAbnormalDisplayTempPopupStatusListener.class);
        mIsmManager.subscribeAbnormalDisplayTempPopupStatus(abnormalDisplayTempPopupStatusListener);
    }

    /**
     * @brief Method to test unsubscribeAbnormalDisplayTempPopupStatus method.
     */
    @Test
    public void test_unsubscribeAbnormalDisplayTempPopupStatus() throws Exception {
        IAbnormalDisplayTempPopupStatusListener abnormalDisplayTempPopupStatusListener = PowerMockito.mock(IAbnormalDisplayTempPopupStatusListener.class);
        mIsmManager.unsubscribeAbnormalDisplayTempPopupStatus(abnormalDisplayTempPopupStatusListener);
    }
    /**
     * @brief Method to test subscribeRadioOffDelay method.
     */
    @Test
    public void test_subscribeRadioOffDelay() throws Exception {
        IRadioOffDelayListener radioOffDelayListener = PowerMockito.mock(IRadioOffDelayListener.class);
        mIsmManager.subscribeRadioOffDelay(radioOffDelayListener);
    }

    /**
     * @brief Method to test getAbnormalDispalyTempPopUpStatus method.
     */
    @Test
    public void test_getAbnormalDisplayTempPopupStatus() throws Exception {
        IInfotainmentStateManagerService mockValue = PowerMockito.mock(IInfotainmentStateManagerService.class);
        Field privateField = mIsmManager.getClass().getDeclaredField("mInfotainmentStateManagerService");
        privateField.setAccessible(true);
        privateField.set(mIsmManager, mockValue);
       EDisplayTempPopupStatus result= mIsmManager.getAbnormalDisplayTempPopupStatus();
        assertNull(result);

    }

    /**
     * @brief Method to test getAbnormalDispalyTempPopUpStatus method.
     */
    @Test
    public void test_notNull_getAbnormalDisplayTempPopupStatus() throws Exception {
        IInfotainmentStateManagerService mockValue = PowerMockito.mock(IInfotainmentStateManagerService.class);
        EDisplayTempPopupStatus eDisplayTempPopupStatus = PowerMockito.mock(EDisplayTempPopupStatus.class);
        Field privateField = mIsmManager.getClass().getDeclaredField("mInfotainmentStateManagerService");
        privateField.setAccessible(true);
        privateField.set(mIsmManager, mockValue);
        when(mockValue.getAbnormalDisplayTempPopupStatus()).thenReturn(eDisplayTempPopupStatus);
        EDisplayTempPopupStatus result= mIsmManager.getAbnormalDisplayTempPopupStatus();
        assertEquals(eDisplayTempPopupStatus,result);

    }

    /**
     * @brief Method to test getRadioOffDelay method.
     */
    @Test
    public void test_getRadioOffDelay() throws Exception {
        IInfotainmentStateManagerService mockValue = PowerMockito.mock(IInfotainmentStateManagerService.class);
        Field privateField = mIsmManager.getClass().getDeclaredField("mInfotainmentStateManagerService");
        privateField.setAccessible(true);
        privateField.set(mIsmManager, mockValue);
        int result= mIsmManager.getRadioOffDelay();
        assertEquals(0,result);

    }

    /**
     * @brief Method to test getSystemState method.
     */
    @Test
    public void test_setswitchOffTimeoutSettingValueChanged() throws Exception{
       mIsmManager.setswitchOffTimeoutSettingValueChanged(0);
    }



}