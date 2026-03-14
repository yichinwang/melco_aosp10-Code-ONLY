/**
 * @file PhoneFragmentPresenterTest.java
 * @brief Test class for Device details
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Karthika K S
 */
package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.app.phone.PhoneMainActivity;
import com.mitsubishielectric.ahu.app.phone.PhoneMenuBarSupport;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.IPhoneModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IContactInfoCloseDialogue;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDialogDismissListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IPhoneView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IProjectionStatusChange;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;

import junit.framework.TestCase;

import org.apache.tools.ant.taskdefs.EchoXML;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief This class is a test class used to initialize device.
 */
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
@PrepareForTest({PhoneBaseModel.class, ScreenResolution.class,PhoneUtilities.class,PhoneMainActivity.class,DeviceDetailsPresenter.class, PhoneMenuBarSupport.class,ProjectionDetailsPresenter.class})
public class PhoneFragmentPresenterTest extends TestCase {

    /**
     * Instance of IContactInfoCloseDialogue
     */
    @Mock
    IContactInfoCloseDialogue contactInfoCloseDialogue;
    @Mock
    IPhoneModel mPhoneModel;
    @Mock
    IPhoneModel phoneBaseModel;
    @Mock
    IPhonePresenter iPhonePresenter;

    @Mock
    PhoneMenuBarSupport phoneMenuBarSupport;

    @Mock
    IDeviceDetailsPresenter deviceDetailsPresenter;

    List<IPhoneView> mPhoneViewList = new ArrayList<>();

    ArrayList<IDialogDismissListener> mDialogDismissListener = new ArrayList<>();

    ArrayList<IContactInfoCloseDialogue> mContactInfoCloseDialogue = new ArrayList<>();

    @Mock
    IProjectionDetailsPresenter projectionDetailsPresenter;

    @Mock
    PhoneMainActivity phoneMainActivity;

    @Mock
    ScreenResolution screenResolution;
    /**
     * View instance of Phone
     */
    @Mock
    private IPhoneView mPhoneView;
    /**
     * Context variable to get the current context
     */
    @Mock
    private Context mContext;
    /**
     * Instance of DeviceData class.
     */
    private DeviceData mDeviceData;
    /**
     * Presenter instance of Phone
     */
    private PhoneFragmentPresenter mPhoneFragmentPresenter;
    /**
     * List instance of CallData
     */
    @Mock
    private List<CallData> mCallDataList;
    /**
     * Instance of CallData
     */
    @Mock
    private CallData mCallData;
    /**
     * Instance of Intent
     */
    @Mock
    private Intent mIntent;

    private void setPrivateField(String fieldName, Object value) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPhoneFragmentPresenter.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mPhoneFragmentPresenter, value);
    }

    /**
     * @brief Test function used to set PhoneFragment presenter object.
     */
    @Before
    public void setUp() {
//        MockitoAnnotations.initMocks(this);
//        suppress(methodsDeclaredIn(PhoneBaseModel.class));
        PowerMockito.mockStatic(PhoneBaseModel.class);
        PowerMockito.mockStatic(DeviceDetailsPresenter.class);
        PowerMockito.mockStatic(PhoneMenuBarSupport.class);
        PowerMockito.mockStatic(ProjectionDetailsPresenter.class);
        PowerMockito.mockStatic(PhoneMainActivity.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        PowerMockito.mockStatic(PhoneUtilities.class);

        when(PhoneBaseModel.getInstance()).thenReturn(phoneBaseModel);
        when(DeviceDetailsPresenter.getInstance()).thenReturn(deviceDetailsPresenter);
        when(PhoneMenuBarSupport.getInstance(mContext)).thenReturn(phoneMenuBarSupport);
        when(ProjectionDetailsPresenter.getInstance()).thenReturn(projectionDetailsPresenter);
        when(PhoneMainActivity.getInstance()).thenReturn(phoneMainActivity);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);

        mPhoneFragmentPresenter = (PhoneFragmentPresenter) PhoneFragmentPresenter.getInstance();
//        PhoneFragmentPresenter.getInstance();
    }

    /**
     * @brief Test function used to call the initialize of phone fragment presenter.
     */
    @Test
    public void initialize_test() throws Exception {
        mPhoneFragmentPresenter.initialize(mContext);
    }

    /**
     * @brief Test function used to test setListener
     */
    @Test
    public void test_setListener() throws Exception {
        Method method = PhoneFragmentPresenter.class.getDeclaredMethod("setListener");
        method.setAccessible(true);
        method.invoke(mPhoneFragmentPresenter);
    }

    /**
     * @brief Test function used to add objects to list.
     */
    @Test
    public void test_addView_not_null() throws Exception {
        setPrivateField("mPhoneViewList", mPhoneViewList);
        mPhoneFragmentPresenter.addView(mPhoneView);
    }

    /**
     * @brief Test function used to add null to list.
     */
    @Test
    public void test_addView_null() {

        mPhoneFragmentPresenter.addView(null);
    }


    /**
     * @brief Test function used to remove object from list.
     */
    @Test
    public void test_removeView_if() {
        mPhoneFragmentPresenter.removeView(mPhoneView);
    }

    @Test
    public void test_removeView_else() {
        mPhoneFragmentPresenter.removeView(null);
    }


    /**
     * @brief Test method used to check the device tab transition.
     * @brief Test function used to used to handle device disconnection.
     */
    @Test
    public void test_onDisconnected() {
        mPhoneFragmentPresenter.addView(mPhoneView);
        mDeviceData = new DeviceData();
        mPhoneFragmentPresenter.onDisconnected(mDeviceData.getDeviceId());
        verify(mPhoneView, atLeastOnce()).onDisconnected(mDeviceData.getDeviceId());
    }

    /**
     * @brief Test function used to used to handle device connection.
     */
    @Test
    public void test_onConnected() {
        mPhoneFragmentPresenter.addView(mPhoneView);
        mPhoneFragmentPresenter.onConnected();
        verify(mPhoneView, atLeastOnce()).onConnected();
    }

    /**
     * @brief Test function used to switch to call tab.
     */
    @Test
    public void test_switchToCallTab() throws Exception{
        List<IPhoneView> mPhoneViewList = new ArrayList<>();
        mPhoneViewList.add(mock(IPhoneView.class));
        mPhoneViewList.add(null);
        setPrivateField("mPhoneViewList", mPhoneViewList);


        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(mock(CallData.class));
        mPhoneFragmentPresenter.switchToCallTab(callDataList);
    }

    /**
     * @brief Test function used to switch to call tab.
     */
    @Test
    public void test_switchToCallTab_empty_list() {
        mPhoneFragmentPresenter.addView(mPhoneView);
        List<CallData> callDataList = new ArrayList<>();
        mPhoneFragmentPresenter.switchToCallTab(callDataList);
    }

    /**
     * @brief Test function used to switch to call tab with null value.
     */
    @Test
    public void test_switchToCallTab_null() {

        mPhoneFragmentPresenter.switchToCallTab(null);
    }

    /**
     * @brief Test function used to reset the phone tab.
     */
    @Test
    public void test_resetPhoneTab() {
        mPhoneFragmentPresenter.addView(mPhoneView);
        mPhoneFragmentPresenter.resetPhoneTab();
        verify(mPhoneView, atLeastOnce()).resetPhoneTab();
    }

    /**
     * @brief Method used to test incomingCallStatusChanged when incomingStatus is true.
     */
    @Test
    public void test_incomingCallStatusChanged_true() {
        boolean incomingStatus = true;
        mPhoneFragmentPresenter.addView(mPhoneView);
        mPhoneFragmentPresenter.incomingCallStatusChanged(mCallData, incomingStatus);
        verify(mPhoneView, atLeastOnce()).incomingCallStatusChanged(mCallData, incomingStatus);
    }

    /**
     * @brief Method used to test incomingCallStatusChanged when incomingStatus is false.
     */
    @Test
    public void test_incomingCallStatusChanged_false() {
        boolean incomingStatus = false;
        mPhoneFragmentPresenter.incomingCallStatusChanged(mCallData, incomingStatus);
    }

    /**
     * @brief Method used to test DeInitialize.
     */
    @Test
    public void testDeInitialize() throws Exception {
        mPhoneFragmentPresenter.deInitialize(null);
    }

    /**
     * @brief Method used to test AddListener.
     */
    @Test
    public void testAddListener() throws Exception {
        mPhoneFragmentPresenter.addListener();
    }

    /**
     * @brief Method used to test RemoveListener.
     */
    @Test
    public void testRemoveListener() throws Exception {
        mPhoneFragmentPresenter.removeListener();
    }

    /**
     * @brief Method used to test RegisterTuneScrollKnobKey.
     */
    @Test
    public void testRegisterTuneScrollKnobKey() throws Exception {
        mPhoneFragmentPresenter.registerTuneScrollKnobKey();
    }

    /**
     * @brief Method used to test UnregisterTuneScrollKnobKey.
     */
    @Test
    public void testUnregisterTuneScrollKnobKey() throws Exception {
        mPhoneFragmentPresenter.unregisterTuneScrollKnobKey();
    }

    /**
     * @brief Method used to test OnBindSuccess.
     */
    @Test
    public void testOnBindSuccess() throws Exception {
        List<IPhoneView> mPhoneViewList = new ArrayList<>();
        mPhoneViewList.add(mock(IPhoneView.class));
        mPhoneViewList.add(null);
        setPrivateField("mPhoneViewList", mPhoneViewList);
        mPhoneFragmentPresenter.onBindSuccess();
    }

    /**
     * @brief Method used to test OnDisconnected.
     */
    @Test
    public void testOnDisconnected() throws Exception {
        mPhoneFragmentPresenter.onDisconnected("deviceId");
    }

    /**
     * @brief Method used to test OnConnected.
     */
    @Test
    public void testOnConnected() throws Exception {
        mPhoneFragmentPresenter.onConnected();
    }

    /**
     * @brief Method used to test ResetPhoneTab.
     */

    @Test
    public void testResetPhoneTab() throws Exception {
        mPhoneFragmentPresenter.resetPhoneTab();
    }

    /**
     * @brief Method used to test IncomingCallStatusChanged.
     */
    @Test
    public void testIncomingCallStatusChanged() throws Exception {
        mPhoneFragmentPresenter.incomingCallStatusChanged(null, true);
    }

    /**
     * @brief Method used to test VoiceRecognitionStatusChanged.
     */
    @Test
    public void testVoiceRecognitionStatusChanged() throws Exception {
        mPhoneFragmentPresenter.voiceRecognitionStatusChanged(0);
    }

    /**
     * @brief Method used to test SetPopupList.
     */
    @Test
    public void testSetPopupList() throws Exception {
        mPhoneFragmentPresenter.setPopupList(new ConcurrentHashMap<Integer, Integer>() {{
            put(Integer.valueOf(0), Integer.valueOf(0));
        }});
    }

    /**
     * @brief Method used to test GetPopupList.
     */
    @Test
    public void testGetPopupList() throws Exception {
        mPhoneFragmentPresenter.getPopupList();

    }

    /**
     * @brief Method used to test ClearPopupId.
     */
    @Test
    public void testClearPopupId() throws Exception {
        mPhoneFragmentPresenter.clearPopupId(0, 0);
    }

    /**
     * @brief Method used to test onBroadcastReceived.
     */
    @Test
    public void testOnBroadcastReceived() throws Exception {

        List<IPhoneView> mPhoneViewList = new ArrayList<>();
        mPhoneViewList.add(mock(IPhoneView.class));
        mPhoneViewList.add(null);
        setPrivateField("mPhoneViewList", mPhoneViewList);
        mPhoneFragmentPresenter.onBroadcastReceived(mIntent);
    }

    /**
     * @brief Method used to test setHighlightForMenuBar
     */
    @Test
    public void test_setHighlightForMenuBar_if() throws Exception {
        mPhoneViewList.add(mock(IPhoneView.class));
        mPhoneViewList.add(null);
        setPrivateField("mPhoneViewList", mPhoneViewList);

        mPhoneFragmentPresenter.setHighlightForMenuBar("com.mea.meaa.launcher");

    }


    @Test
    public void test_setHighlightForMenuBar_else() throws Exception {
        setPrivateField("mPhoneViewList", null);
        mPhoneFragmentPresenter.setHighlightForMenuBar("com.mea.meaa.launcher");
    }

    /**
     * @brief Test function used to test dismiss dialog fragment.
     */
    @Test
    public void test_dismissDialogFragment_if() throws Exception {
        mDialogDismissListener.add(mock(IDialogDismissListener.class));
        mDialogDismissListener.add(null);
        setPrivateField("mDialogDismissListener", mDialogDismissListener);
        mPhoneFragmentPresenter.dismissDialogFragment();
    }

    /**
     * @brief Test function used to test dismiss dialog fragment.
     */
    @Test
    public void test_dismissDialogFragment_else() throws Exception {
        setPrivateField("mDialogDismissListener", null);
        mPhoneFragmentPresenter.dismissDialogFragment();
    }

    /**
     * @brief Method used to set the instance of IContactInfoCloseDialogue
     */
    @Test
    public void test_setContactListFragmentWithConstantSearch_if() {
        mPhoneFragmentPresenter.setContactListFragmentWithConstantSearch(contactInfoCloseDialogue);
    }


    @Test
    public void test_setContactListFragmentWithConstantSearch_else() {
        mPhoneFragmentPresenter.setContactListFragmentWithConstantSearch(null);
    }


    /**
     * @brief Method used to remove the instance of IContactInfoCloseDialogue
     */
    @Test
    public void test_removeContactListFragmentWithConstantSearch_if() {
        mPhoneFragmentPresenter.removeContactListFragmentWithConstantSearch(contactInfoCloseDialogue);
    }

    @Test
    public void test_removeContactListFragmentWithConstantSearch_else() {
        mPhoneFragmentPresenter.removeContactListFragmentWithConstantSearch(null);
    }

    /**
     * @brief Method used to get the instance of IContactInfoCloseDialogue
     */
    @Test
    public void test_getContactListFragmentWithConstantSearch() {
        mPhoneFragmentPresenter.getContactListFragmentWithConstantSearch();
    }

    /**
     * @brief Method used to dismiss the instance of IContactInfoCloseDialogue
     */
    @Test
    public void test_dismissContactListFragmentWithConstantSearch_if() throws Exception {
        mContactInfoCloseDialogue.add(mock(IContactInfoCloseDialogue.class));
        mContactInfoCloseDialogue.add(null);
        setPrivateField("mContactInfoCloseDialogue", mContactInfoCloseDialogue);
        mPhoneFragmentPresenter.dismissContactListFragmentWithConstantSearch();
    }

    @Test
    public void test_dismissContactListFragmentWithConstantSearch_else() throws Exception {
        setPrivateField("mContactInfoCloseDialogue", null);
        mPhoneFragmentPresenter.dismissContactListFragmentWithConstantSearch();
    }

    /**
     * @brief Method used to highlight APP menu
     */
    @Test
    public void test_highlightAppMenuBarIcon_if() {
        when(deviceDetailsPresenter.isAnyAaCpActive()).thenReturn(true);
        mPhoneFragmentPresenter.highlightAppMenuBarIcon(mContext);
    }

    @Test
    public void test_highlightAppMenuBarIcon_else() {
        when(deviceDetailsPresenter.isAnyAaCpActive()).thenReturn(false);
        mPhoneFragmentPresenter.highlightAppMenuBarIcon(mContext);
    }

    /**
     * @brief Method to set APP menu highlight status
     */
    @Test
    public void test_setAppHighlight() {
        mPhoneFragmentPresenter.setAppMenuHighlightStatus(true);
    }

    /**
     * @brief Method used to get APP menu highlight status
     */
    @Test
    public void test_isAppMenuHighlighted() {
        mPhoneFragmentPresenter.isAppMenuHighlighted();
    }

    /**
     * @brief Method used to get highlighted module package name
     */
    @Test
    public void test_isFakeHighlightSet() {
        mPhoneFragmentPresenter.isFakeHighlightSet();
    }

    /**
     * @brief Method used to store highlighted menu bar
     */
    @Test
    public void test_setFakeHighlightFlag() {
        mPhoneFragmentPresenter.setFakeHighlightFlag(true);
    }

    /**
     * @brief Method to store last module details
     */
    @Test
    public void test_storeLastModuleDetails_if() throws Exception{
        when(deviceDetailsPresenter.isAnyAaCpActive()).thenReturn(true);
        setPrivateField("mAppHighlighted",false);
        mPhoneFragmentPresenter.storeLastModuleDetails(PhoneHmiConstants.APPS_PACKAGE);
    }

    @Test
    public void test_storeLastModuleDetails_else() throws Exception{
        mPhoneFragmentPresenter.storeLastModuleDetails(PhoneHmiConstants.APPS_PACKAGE);
    }

    /**
     * @brief Method used to store highlighted menu bar
     */
    @Test
    public void test_setMenuBarHighlightPackage() {
        mPhoneFragmentPresenter.setMenuBarHighlightPackage(PhoneHmiConstants.APPS_PACKAGE);
    }

    /**
     * @brief Method used to get highlighted module package name
     */
    @Test
    public void test_getMenuBarHighlightPackage() {
        mPhoneFragmentPresenter.getMenuBarHighlightPackage();
    }

    /**
     * @brief Method used to reset APP menu highlight flags
     */
    @Test
    public void test_resetAppMenuHighlightFlags() {
        mPhoneFragmentPresenter.resetAppMenuHighlightFlags();
    }

    /**
     * @brief Method used to remove APP menu highlight
     */
    @Test
    public void test_removeAppMenuHighlight() throws Exception{
        setPrivateField("mAppHighlighted",true);
        mPhoneFragmentPresenter.removeAppMenuHighlight(mContext);
    }

    /**
     * @brief Method used to set highlighted module package name
     */
    @Test
    public void test_setHighlightedModulePackageName() {
        String packageName = "com.mitsubishielectric.ahu.app.vehicle";
        mPhoneFragmentPresenter.setHighlightedModulePackageName(packageName);
    }

    /**
     * @brief Method used to get highlighted module package name
     */
    @Test
    public void test_getHighlightedModulePackageName() {
        mPhoneFragmentPresenter.getHighlightedModulePackageName();
    }

    /**
     * @brief Method used to set back button package name
     */
    @Test
    public void test_setBackButtonLaunchPackage() {
        String packageName = "com.mitsubishielectric.ahu.app.vehicle";
        mPhoneFragmentPresenter.setBackButtonLaunchPackage(packageName);
    }

    /**
     * @brief Method used to get back button package name
     */
    @Test
    public void test_getBackButtonLaunchPackage() {
        mPhoneFragmentPresenter.getBackButtonLaunchPackage();
    }

    /**
     * @brief Method used to test highlightAppMenuBarIconForPU1274 when clicked from App drawer and
     * App icon not highlighted
     */
    @Test
    public void test_highlightAppMenuBarIconForPU1274_if() {
        mPhoneFragmentPresenter.highlightAppMenuBarIconForPU1274(mContext, PhoneHmiConstants.ProjectionLaunchAction.AA_APPDRAWER);
    }

    /**
     * @brief Method used to test highlightAppMenuBarIconForPU1274 when clicked from AA/CP Shortcut icon in Home
     */
    @Test
    public void test_highlightAppMenuBarIconForPU1274_else() {
        mPhoneFragmentPresenter.highlightAppMenuBarIconForPU1274(mContext, PhoneHmiConstants.ProjectionLaunchAction.CP_SHORTCUT);
    }

    /**
     * @brief Method used to test storeDmActiveStatusList when status is true
     */
    @Test
    public void test_storeDmActiveStatusList_status_true() {
        mPhoneFragmentPresenter.storeDmActiveStatusList(true, PhoneHmiConstants.DDF_IN_7_TAB);
    }

    /**
     * @brief Method used to test storeDmActiveStatusList when status is false
     */
    @Test
    public void test_storeDmActiveStatusList_status_false() {
        mPhoneFragmentPresenter.storeDmActiveStatusList(false, PhoneHmiConstants.DDF_IN_7_TAB);
    }

    /**
     * @brief Method used to test getDmInForegroundStatus for 8.4' variant
     */
    @Test
    public void test_getDmInForegroundStatus_if() throws Exception {
        when(PhoneMainActivity.getAppContext()).thenReturn(mContext);
        when(phoneMainActivity.isPhoneScreenShowing()).thenReturn(true);
        when(PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)).thenReturn(true);
        ArrayList<String> mDmActiveStatusList = new ArrayList<>();
        mDmActiveStatusList.add("DDF_in_8.4");
        Field field = mPhoneFragmentPresenter.getClass().getDeclaredField("mDmActiveStatusList");
        field.setAccessible(true);
        field.set(mPhoneFragmentPresenter, mDmActiveStatusList);


        mPhoneFragmentPresenter.getDmInForegroundStatus();
    }

    @Test
    public void test_getDmInForegroundStatus_else() throws Exception {
        when(PhoneMainActivity.getAppContext()).thenReturn(mContext);
        when(phoneMainActivity.isPhoneScreenShowing()).thenReturn(true);
        when(PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)).thenReturn(false);
        ArrayList<String> mDmActiveStatusList = new ArrayList<>();
        mDmActiveStatusList.add("DDF_in_8.4");
        mDmActiveStatusList.add("DDF_in_8.4");
        Field field = mPhoneFragmentPresenter.getClass().getDeclaredField("mDmActiveStatusList");
        field.setAccessible(true);
        field.set(mPhoneFragmentPresenter, mDmActiveStatusList);
//        when(mPhoneModel.getLastViewedTab()).thenReturn(3);
        mPhoneFragmentPresenter.setLastViewedTab(3);
        when(mPhoneFragmentPresenter.getLastViewedTab()).thenReturn(3);
        mPhoneFragmentPresenter.getDmInForegroundStatus();
    }

    /**
     * @brief Method used to test getDmInForegroundStatus for 7' variant
     */
    @Test
    public void test_getDmInForegroundStatus_seven() throws Exception {
        when(PhoneUtilities.isEightPointFourOrTenPointOneVariant(PhoneMainActivity.getAppContext())).thenReturn(false);
        when(PhoneMainActivity.getInstance().isPhoneScreenShowing()).thenReturn(true);
        ArrayList<String> mDmActiveStatusList = new ArrayList<>();
        mDmActiveStatusList.add("DDF_in_7_Tab");
        mDmActiveStatusList.add("DDF_in_7_Popup");
        Field field = mPhoneFragmentPresenter.getClass().getDeclaredField("mDmActiveStatusList");
        field.setAccessible(true);
        field.set(mPhoneFragmentPresenter, mDmActiveStatusList);
        mPhoneFragmentPresenter.getDmInForegroundStatus();
    }

    /**
     * @brief Method used to test notifyDmInForegroundStatus
     */
    @Test
    public void test_notifyDmInForegroundStatus_if() throws Exception {
        List<IPhoneView> mPhoneViewList = new ArrayList<>();
        mPhoneViewList.add(mock(IPhoneView.class));
        mPhoneViewList.add(null);
        setPrivateField("mPhoneViewList", mPhoneViewList);

        Method method = PhoneFragmentPresenter.class.getDeclaredMethod("notifyDmInForegroundStatus", boolean.class);
        method.setAccessible(true);
        method.invoke(mPhoneFragmentPresenter, true);
    }


    @Test
    public void test_notifyDmInForegroundStatus_else() throws Exception {
        setPrivateField("mPhoneViewList", null);

        Method method = PhoneFragmentPresenter.class.getDeclaredMethod("notifyDmInForegroundStatus", boolean.class);
        method.setAccessible(true);
        method.invoke(mPhoneFragmentPresenter, true);
    }

    @Test
    public void test_stopVoiceRecognition() throws Exception {
        mPhoneFragmentPresenter.stopVoiceRecognition();
    }

    @Test
    public void test_onPhoneScreenVisible() throws Exception {
        mPhoneFragmentPresenter.onPhoneScreenVisible();
    }

    @Test
    public void test_setPhoneModuleActiveStatus() throws Exception {
        mPhoneFragmentPresenter.setPhoneModuleActiveStatus(true);
    }

    @Test
    public void test_getPhoneModuleActiveStatus() throws Exception {
        mPhoneFragmentPresenter.getPhoneModuleActiveStatus();

    }

    @Test
    public void test_setDmScreenActiveStatus() throws Exception {
        mPhoneFragmentPresenter.setDmScreenActiveStatus(true);
    }

    @Test
    public void test_getDmScreenActiveStatus() throws Exception {
        mPhoneFragmentPresenter.getDmScreenActiveStatus();

    }

    @Test
    public void test_onPhoneScreenHidden() {
        mPhoneFragmentPresenter.onPhoneScreenHidden();
    }

    @Test
    public void test_showDeviceManager_if() throws Exception {
        List<IPhoneView> mPhoneViewList = new ArrayList<>();
        mPhoneViewList.add(mock(IPhoneView.class));
        setPrivateField("mPhoneViewList", mPhoneViewList);
        mPhoneFragmentPresenter.showDeviceManager();
    }

    @Test
    public void test_showDeviceManager_else() throws Exception {
        List<IPhoneView> mPhoneViewList = new ArrayList<>();
        mPhoneViewList.add(null);
        setPrivateField("mPhoneViewList", mPhoneViewList);
        mPhoneFragmentPresenter.showDeviceManager();
    }

    @Test
    public void test_setLastViewedTab() throws Exception {
        mPhoneFragmentPresenter.setLastViewedTab(1);
    }

    @Test
    public void test_getLastViewedTab() throws Exception {
        mPhoneFragmentPresenter.getLastViewedTab();
    }

    @Test
    public void test_addProjectionStatusChangedListener() throws Exception {
        mPhoneFragmentPresenter.addProjectionStatusChangedListener(mock(IProjectionStatusChange.class));
    }

    @Test
    public void test_getIsModuleSwitch() throws Exception {
        mPhoneFragmentPresenter.getIsModuleSwitch();
    }

    @Test
    public void test_getShortcutActivityStatus() throws Exception {
        mPhoneFragmentPresenter.getShortcutActivityStatus();
    }

    @Test
    public void test_setShortcutActivityStatus() throws Exception {
        mPhoneFragmentPresenter.setShortcutActivityStatus(true);
    }

    @Test
    public void test_onRebindSuccess_if() throws Exception{
        List<IPhoneView> mPhoneViewList = new ArrayList<>();
        mPhoneViewList.add(mock(IPhoneView.class));
        mPhoneViewList.add(null);
        setPrivateField("mPhoneViewList", mPhoneViewList);
        mPhoneFragmentPresenter.onRebindSuccess();
    }

    @Test
    public void test_onRebindSuccess_else() throws Exception{
        setPrivateField("mPhoneViewList", null);
        mPhoneFragmentPresenter.onRebindSuccess();
    }

    @Test
    public void test_changeTabEnableStatus() throws Exception{
        List<IPhoneView> mPhoneViewList = new ArrayList<>();
        mPhoneViewList.add(mock(IPhoneView.class));
        mPhoneViewList.add(null);
        setPrivateField("mPhoneViewList", mPhoneViewList);
        mPhoneFragmentPresenter.changeTabEnableStatus();
    }

    @Test
    public void test_onProjectionConnectionStatusChanged() throws Exception{
        mPhoneFragmentPresenter.onProjectionConnectionStatusChanged("test",1,1);
    }

    @Test
    public void test_isShortcutEnable() throws Exception{
        List<IPhoneView> mPhoneViewList = new ArrayList<>();
        mPhoneViewList.add(mock(IPhoneView.class));
        mPhoneViewList.add(null);
        setPrivateField("mPhoneViewList", mPhoneViewList);
        mPhoneFragmentPresenter.isShortcutEnable("test");
    }

    @Test
    public void test_resetAutoConnection() throws Exception{
        List<IPhoneView> mPhoneViewList = new ArrayList<>();
        mPhoneViewList.add(mock(IPhoneView.class));
        mPhoneViewList.add(null);
        setPrivateField("mPhoneViewList", mPhoneViewList);
        mPhoneFragmentPresenter.resetAutoConnection();
    }

    @Test
    public void test_handleDeviceManagerPopup() throws Exception{
        List<IPhoneView> mPhoneViewList = new ArrayList<>();
        mPhoneViewList.add(mock(IPhoneView.class));
        mPhoneViewList.add(null);
        setPrivateField("mPhoneViewList", mPhoneViewList);
        Method method = mPhoneFragmentPresenter.getClass().getDeclaredMethod("handleDeviceManagerPopup", boolean.class);
        method.setAccessible(true);
        method.invoke(mPhoneFragmentPresenter,true);
    }

    @Test
    public void test_setDialogDismissListener_if() throws Exception{
        setPrivateField("mDialogDismissListener", mDialogDismissListener);
        mPhoneFragmentPresenter.setDialogDismissListener(mock(IDialogDismissListener.class));
    }

    @Test
    public void test_setDialogDismissListener_else() throws Exception{
        setPrivateField("mDialogDismissListener", null);
        mPhoneFragmentPresenter.setDialogDismissListener(mock(IDialogDismissListener.class));
    }

    @Test
    public void test_removeDialogDismissListener_if() throws Exception{
        setPrivateField("mDialogDismissListener",mDialogDismissListener);
        mPhoneFragmentPresenter.removeDialogDismissListener(mock(IDialogDismissListener.class));
    }

    @Test
    public void test_removeDialogDismissListener_else() throws Exception{
        setPrivateField("mDialogDismissListener",null);
        mPhoneFragmentPresenter.removeDialogDismissListener(mock(IDialogDismissListener.class));
    }

    @Test
    public  void test_getDialogDismissListener() throws Exception{
        setPrivateField("mDialogDismissListener",mDialogDismissListener);
        mPhoneFragmentPresenter.getDialogDismissListener();
    }
}
