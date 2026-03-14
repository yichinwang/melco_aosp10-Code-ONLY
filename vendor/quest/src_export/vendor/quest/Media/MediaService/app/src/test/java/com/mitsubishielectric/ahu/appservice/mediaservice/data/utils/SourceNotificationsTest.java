/**
 * @file        SourceNotificationsTest.java
 * @brief       This file contains the Junit test cases for SourceNotificationsTest class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi T M
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import android.os.Message;

import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.aux.AuxManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.driverdistraction.DriverDistractionManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.factory.SourceFactory;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount.PersonalAccountListener;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Class contains the JUnit test cases for SourceNotifications class.
 * All the test cases for methods in the SourceNotifications is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PowerMockRunnerDelegate(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({LogUtility.class, AuxManager.class, MediaServiceManager.class,
        MediaUtils.class, ICpuComServiceListener.Stub.class, SourceFactory.class,
        DriverDistractionManager.class, MediaInfotainmentStateManager.class, LogUtility.class,
        IVehiclePowerServiceListener.class, IVehiclePowerServiceListener.Stub.class,
        IExternalInputKeyServiceListener.Stub.class, PersonalAccountManager.class})
@Config(manifest = Config.NONE)
public class SourceNotificationsTest {

    /**
     * Variable to store instance of SourceNotifications class.
     */
    @Mock
    private SourceNotifications mSourceNotifications;

    /**
     * Mock of SourceStateInfo class.
     */
    @Mock
    private SourceStateInfo mSourceStateInfo;

    /**
     * Mock of TrackInfo class.
     */
    @Mock
    private TrackInfo mTrackInfo;

    /**
     * Mock of android.os.Handler class.
     */
    @Mock
    private android.os.Handler mHandler;

    /**
     * Mock of list of BrowseItem items .
     */
    @Mock
    private BrowseList mBrowseList;

    /**
     * Mock of IndexingStatus class.
     */
    @Mock
    private MediaIndexingStatus mMediaIndexingStatus;

    /**
     * Mock of DeviceConnectionInfo class.
     */
    @Mock
    private DeviceConnectionInfo mDeviceConnectionInfo;

    /**
     * Mock of Message class.
     */
    @Mock
    private Message mMessage;

    @Rule
    public PowerMockRule mPowerMockRule = new PowerMockRule();

    /**
     * Mock Instance of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Mock Instance of PersonalAccountManager
     */
    @Mock
    PersonalAccountManager personalAccountManager;

    /**
     * @brief Constructor
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(PersonalAccountManager.class);
        PowerMockito.mockStatic(MediaServiceManager.class);
        PowerMockito.mockStatic(DriverDistractionManager.class);
        PowerMockito.mockStatic(MediaInfotainmentStateManager.class);
        PowerMockito.mockStatic(IVehiclePowerServiceListener.class);
        PowerMockito.mockStatic(IVehiclePowerServiceListener.Stub.class);
        PowerMockito.mockStatic(IPersonalAccountListener.Stub.class);
        PowerMockito.mockStatic(PersonalAccountListener.class);
        PowerMockito.mockStatic(VehiclePowerServiceListener.class);
        PowerMockito.mockStatic(ExternalInputKeyServiceListener.class);
        PowerMockito.mockStatic(IExternalInputKeyServiceListener.Stub.class);
        suppress(constructor(IVehiclePowerServiceListener.Stub.class));
        suppress(constructor(VehiclePowerServiceListener.class));
        suppress(constructor(ExternalInputKeyServiceListener.class));
        suppress(constructor(IPersonalAccountListener.Stub.class));
        suppress(methodsDeclaredIn(IVehiclePowerServiceListener.Stub.class));
        suppress(methodsDeclaredIn(IPersonalAccountListener.Stub.class));
        MockitoAnnotations.initMocks(this);
        setPrivateField(mLogUtility, "mLogUtility");

        when(PersonalAccountManager.getInstance()).thenReturn(personalAccountManager);
        mSourceNotifications = new SourceNotifications();
    }

    /**
     * @brief Method to test notify source state info
     */
    @Test
    public void test_notifySourceStateInfo() {
        mSourceNotifications.notifySourceStateInfo(mSourceStateInfo);
    }

    /**
     * @brief Method to test notify changed favorites
     */
    @Test
    public void test_notifyFavoriteChange() {
        int[] array = {1, 2, 3};
        mSourceNotifications.notifyFavoriteChange(array);
    }

    /**
     * @brief Method to test notify HMI that Database writing has failed
     */
    @Test
    public void test_notifyDbError() {
        mSourceNotifications.notifyDbError();
    }

    /**
     * @brief Method to test notify track list items
     */
    @Test
    public void test_notifyCurrentTrackListItems() {
        mSourceNotifications.notifyCurrentTrackListItems(mBrowseList);
    }

    /**
     * @brief Method to test notify cover art path update
     */
    @Test
    public void test_notifyArtWorkChange() {
        mSourceNotifications.notifyArtWorkChange("");
    }

    /**
     * @brief Method to test notify function which will be invoked when there is a account switched
     */
    @Test
    public void test_notifyPersonalAccountChange() {
        mSourceNotifications.notifyPersonalAccountChange(1);
    }

    /**
     * @brief Method to test notify the Category List Size
     */
    @Test
    public void test_notifyBrowseCategoryListSize() {
        mSourceNotifications.notifyBrowseCategoryListSize(1);
    }

    /**
     * @brief Method to test notify mute state
     */
    @Test
    public void test_notifyMuteState() {
        mSourceNotifications.notifyMuteState(1);
    }

    /**
     * @brief Method to test notify the camera state
     */
    @Test
    public void test_notifyCameraStatus() {
        mSourceNotifications.notifyCameraStatus(1);
    }

    /**
     * @brief Method to test notify the volume change state
     */
    @Test
    public void test_notifyVolumeChange() {
        mSourceNotifications.notifyVolumeChange(1, 1);
    }

    /**
     * @brief Method to test notify the projection source activated status
     */
    @Test
    public void test_notifyProjectionSourceActivated() {
        mSourceNotifications.notifyProjectionSourceActivated(true);
    }

    /**
     * @brief Method to test the function to notify the available character candidates
     */
    @Test
    public void test_notifyAvailSearchCandicates() {
        mSourceNotifications.notifyAvailSearchCandicates("");
    }

    /**
     * @brief Method to test the function to notify top activity change
     */
    @Test
    public void test_notifyTopActivity() {
        mSourceNotifications.notifyTopActivity("");
    }

    /**
     * @brief Method to test to notify that the current play list is changed
     */
    @Test
    public void test_notifyCurrentPlayListChanged() {
        mSourceNotifications.notifyCurrentPlayListChanged();
    }

    /**
     * @brief Method to test to notify shortcut source switch source
     */
    @Test
    public void test_notifyShortcutSourceSwitch() {
        mSourceNotifications.notifyShortcutSourceSwitch(1);
    }

    /**
     * @brief Method to test to notify the a2dp status
     */
    @Test
    public void test_notifyA2dpChange() {
        mSourceNotifications.notifyA2dpChange(1, 1);
    }

    /**
     * @brief Method to test to notify language change to HMI
     */
    @Test
    public void test_notifyLanguageChange() {
        mSourceNotifications.notifyLanguageChange();
    }

    /**
     * @brief Method to test to notify Alexa authentication state
     */
    @Test
    public void test_notifyAuthStateChange() {
        mSourceNotifications.notifyAuthStateChange(true);
    }

    /**
     * @brief Method to test to notify Alexa presence change
     */
    @Test
    public void test_notifyAlexaPresenceChange() {
        mSourceNotifications.notifyAlexaPresenceChange(1);
    }

    /**
     * @brief Method to test to notify msp logo path update
     */
    @Test
    public void test_notifyMspLogoChange() {
        mSourceNotifications.notifyMspLogoChange("");
    }

    /**
     * @brief Method to test to notify thumbs down button state
     */
    @Test
    public void test_notifyThumbDownState() {
        mSourceNotifications.notifyThumbDownState(true);
    }

    /**
     * @brief Method to test to notify thumbs up button state
     */
    @Test
    public void test_notifyThumbUpState() {
        mSourceNotifications.notifyThumbUpState(false);
    }

    /**
     * @brief Method to test to notify configuration change
     */
    @Test
    public void test_notifyConfigurationChange() {
        mSourceNotifications.notifyConfigurationChange();
    }

    /**
     * @brief Method to test to notify to check if MediaHmi is Live
     */
    @Test
    public void test_isMediaHmiAlive() {
        mSourceNotifications.isMediaHmiAlive();
    }

    /**
     * @brief Method to test to notify the KeySense Volume Limit Status
     */
    @Test
    public void test_notifyKeySenseVolumeLimitStatus() {
        mSourceNotifications.notifyKeySenseVolumeLimitStatus(1, 1);
    }

    /**
     * @brief Method to test to notify that the KeySense Entertainment Mute status have changed
     */
    @Test
    public void test_notifyKeySenseEntertainmentMuteStatus() {
        mSourceNotifications.notifyKeySenseEntertainmentMuteStatus(1, 1);
    }

    /**
     * @brief Method to test notify play status
     */
    @Test
    public void test_notifyPlayStatus() {
        mSourceNotifications.notifyPlayStatus(1);
    }

    /**
     * @brief Method to test notify track change.
     */
    @Test
    public void test_notifyTrackChange_TrackInfo() {
        mSourceNotifications.notifyTrackChange(mTrackInfo);
    }

    /**
     * @brief Method to test notify track change.
     */
    @Test
    public void test_notifyTrackChange_NullArgument() {
        mSourceNotifications.notifyTrackChange(null);
    }

    /**
     * @brief Method to test notify device connection.
     */
    @Test
    public void test_notifyDeviceConnection() {
        mSourceNotifications.notifyDeviceConnection(mDeviceConnectionInfo);
    }

    /**
     * @brief Method to test notify progress update.
     */
    @Test
    public void test_notifyProgressUpdate() {
        mSourceNotifications.notifyProgressUpdate(10, 7);
    }

    /**
     * @brief Method to test notify track list availability.
     */
    @Test
    public void test_notifyTrackListAvailability() {
        mSourceNotifications.notifyTrackListAvailability(true);
    }

    /**
     * @brief Method to test notify track number.
     */
    @Test
    public void test_notifyTrackNumber() {
        mSourceNotifications.notifyTrackNumber(2, 7);
    }

    /**
     * @brief Method to test notify error status.
     */
    @Test
    public void test_notifyErrorStatus() {
        mSourceNotifications.notifyError(-1);
    }

    /**
     * @brief Method to test notify shuffle status.
     */
    @Test
    public void test_notifyShuffleStatus() {
        mSourceNotifications.notifyShuffleStatus(1);
    }

    /**
     * @brief Method to test notify repeat status.
     */
    @Test
    public void test_notifyRepeatStatus() {
        mSourceNotifications.notifyRepeatStatus(1);
    }

    /**
     * @brief Method to test notify repeat status.
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     */
    @Test
    public void test_notifyIndexingStatus() throws NoSuchFieldException, IllegalAccessException {
        Field field = SourceNotifications.class.getDeclaredField("mMediaHandler");
        field.setAccessible(true);
        field.set(mSourceNotifications, mHandler);
        Mockito.when(mHandler.obtainMessage(Constants.AIDL_NOTIFY_INDEXING_STATUS,
                mMediaIndexingStatus)).thenReturn(mMessage);
        mSourceNotifications.notifyIndexingStatus(mMediaIndexingStatus);
        mHandler.sendMessage(mMessage);
        Mockito.verify(mHandler, atLeastOnce()).sendMessage(mMessage);
    }

    /**
     * @brief Method to test notify category list items
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     */
    @Test
    public void test_notifyCategoryListItems() throws IllegalAccessException, NoSuchFieldException {
        Field field = SourceNotifications.class.getDeclaredField("mMediaHandler");
        field.setAccessible(true);
        field.set(mSourceNotifications, mHandler);
        mSourceNotifications.notifyCategoryListItems(mBrowseList);
        mHandler.sendMessage(mHandler.obtainMessage(Constants
                .AIDL_NOTIFY_CATEGORY_LIST_ITEMS, mBrowseList));
        Mockito.verify(mHandler, atLeastOnce()).sendMessage(mHandler.obtainMessage(Constants
                .AIDL_NOTIFY_CATEGORY_LIST_ITEMS, mBrowseList));
    }

    /**
     * @brief Method to test notify folder list items
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     */
    @Test
    public void test_notifyFolderListItems() throws IllegalAccessException, NoSuchFieldException {
        Field field = SourceNotifications.class.getDeclaredField("mMediaHandler");
        field.setAccessible(true);
        field.set(mSourceNotifications, mHandler);
        mSourceNotifications.notifyFolderListItems(mBrowseList);
        mHandler.sendMessage(mHandler.obtainMessage(Constants
                .AIDL_NOTIFY_FOLDER_LIST_ITEMS, mBrowseList));
        Mockito.verify(mHandler, atLeastOnce()).sendMessage(mHandler.obtainMessage(Constants
                .AIDL_NOTIFY_FOLDER_LIST_ITEMS, mBrowseList));
    }

    /**
     * @brief Method to test notifyLoadInitialBrowseScreen
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     */
    @Test
    public void test_notifyLoadInitialBrowseScreen() throws IllegalAccessException, NoSuchFieldException {
        Field field = SourceNotifications.class.getDeclaredField("mMediaHandler");
        field.setAccessible(true);
        field.set(mSourceNotifications, mHandler);
        mSourceNotifications.notifyLoadInitialBrowseScreen();
        mHandler.obtainMessage(Constants
                .AIDL_NOTIFY_LOAD_INITIAL_BROWSE_SCREEN);
        Mockito.verify(mHandler, atLeastOnce()).sendMessage(mHandler.obtainMessage(Constants
                .AIDL_NOTIFY_LOAD_INITIAL_BROWSE_SCREEN));
    }

    /**
     * @brief Function is invoked when Driver Distraction restriction state changed
     */
    @Test
    public void test_notifyERestrictionStateChanged() {
        mSourceNotifications.notifyERestrictionStateChanged(Constants.JudgmentType.TYPE_4
                , 0);
    }

    /**
     * @brief Function to notify Bt Now playing changed.
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     */
    @Test
    public void notifyBtNowPlayingChange() throws IllegalAccessException, NoSuchFieldException {
        Field field = SourceNotifications.class.getDeclaredField("mMediaHandler");
        field.setAccessible(true);
        field.set(mSourceNotifications, mHandler);
        mSourceNotifications.notifyBtNowPlayingChange();
        mHandler.sendMessage(mHandler.obtainMessage(Constants
                .AIDL_NOTIFY_BT_NOW_PLAYING_CHANGE));
        Mockito.verify(mHandler, atLeastOnce()).sendMessage(mHandler.obtainMessage(Constants
                .AIDL_NOTIFY_BT_NOW_PLAYING_CHANGE));
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mSourceNotifications = null;
    }

    /**
     * @brief Private Method to set private data member.
     */
    private void setPrivateField(Object field, String fieldname) throws Exception {
        Field privateField = SourceNotifications.class.getDeclaredField(fieldname);
        privateField.setAccessible(true);
        privateField.set(mSourceNotifications, field);
    }

}
