/**
 * @file        AlexaManagerTest.java
 * @brief       This file contains the Junit test cases for AlexaManager class.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sarath C G
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.alexa;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.IBinder;
import android.os.SharedMemory;
import android.system.ErrnoException;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.ControlType;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.Controller;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.MediaMetadata;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.AppRestoreManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.IServiceConnection;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.ISourceNotifications;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaCommonData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

import static android.app.UiModeManager.MODE_NIGHT_NO;
import static android.app.UiModeManager.MODE_NIGHT_YES;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Class contains the JUnit test cases for AlexaManager class.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({AlexaAdapterManager.class, LogUtility.class, PersonalAccountManager.class,
        AppRestoreManager.class, MediaServiceManager.class, MediaCommonData.class})
public class AlexaManagerTest {

    /**
     * Variable to keep AlexaManager object
     */
    private AlexaManager mAlexaManager;

    /**
     * Variable to keep Context
     */
    @Mock
    private Context mContext;

    /**
     * Variable store mock object of IServiceConnection
     */
    @Mock
    private IServiceConnection mIServiceConnection;

    /**
     * Member variable for keeping instance of AlexaAdapterManager class
     */
    AlexaAdapterManager mAlexaAdapterManager;

    /**
     * Variable to store the object of ISourceNotifications.
     */
    @Mock
    private ISourceNotifications mSourceNotifications;

    /**
     * Variable to store the object of SourceStateInfo.
     */
    @Mock
    private SourceStateInfo mSourceStateInfo;

    /**
     * Variable to store the object of IServiceConnection.
     */
    @Mock
    private IServiceConnection mServiceConnection;

    /**
     * Variable to store the object of MediaMetadata.
     */
    @Mock
    private MediaMetadata mMediaMetadata;

    /**
     * Variable to store the instance of shared memory.
     */
    @Mock
    private SharedMemory mSharedMemory;

    /**
     * Variable to store the instance of controllerList
     */
    private List<Controller> mController;

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(MediaCommonData.class);
        PowerMockito.mockStatic(PersonalAccountManager.class);
        PowerMockito.mockStatic(AppRestoreManager.class);
        LogUtility logUtility = mock(LogUtility.class);
        AppRestoreManager restoreManager = mock(AppRestoreManager.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PersonalAccountManager accountManager = mock(PersonalAccountManager.class);
        Whitebox.setInternalState(PersonalAccountManager.class, "sInstance", accountManager);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID)).thenReturn(logUtility);
        Whitebox.setInternalState(AppRestoreManager.class, "sInstance", restoreManager);
        PowerMockito.when(AppRestoreManager.getInstance()).thenReturn(restoreManager);
        MockitoAnnotations.initMocks(this);
        mAlexaAdapterManager = mock(AlexaAdapterManager.class);
        PowerMockito.mockStatic(AlexaAdapterManager.class);
        when(AlexaAdapterManager.getInstance()).thenReturn(mAlexaAdapterManager);
        initAlexaManager();
        mController = new ArrayList<>();
        Controller mock = mock(Controller.class);
        when(mock.getControlType()).thenReturn(ControlType.LOOP);
        mController.add(mock);
        Whitebox.setInternalState(mAlexaManager, "mLogUtility", logUtility);
        Whitebox.setInternalState(mAlexaManager, "mContext", mContext);
        when(PersonalAccountManager.getInstance())
                .thenReturn(accountManager);
        PowerMockito.when(MediaCommonData.getMediaCommonData())
                .thenReturn(mock(MediaCommonData.class));
    }

    /**
     * @brief Method to initialize AlexaManager
     */
    private void initAlexaManager() throws Exception {
        mAlexaManager = new AlexaManager(Constants.SourceType.ALEXA, Constants.ServiceType.ALEXA);
        setFields("mSourceStateInfo", mSourceStateInfo);
        setFields("mSourceNotifications", mSourceNotifications);
        setFields("mServiceConnection", mServiceConnection);
        setFields("mAlexaAdapter", mAlexaAdapterManager);
        AlexaManager.getInstance();
    }

    /**
     * @brief Method to set fields to private variables.
     * @param field  : field name to set.
     * @param object : object to set.
     * @throws NoSuchFieldException : NoSuchFieldException
     */
    private void setFields(String field, Object object) throws Exception {
        Field dataMember = AlexaManager.class.getDeclaredField(field);
        dataMember.setAccessible(true);
        dataMember.set(mAlexaManager, object);
    }

    /**
     * @brief Method to test getCurrentSource
     */
    @Test
    public void test_getCurrentSource() {
        Assert.assertEquals(Constants.SourceType.ALEXA, mAlexaManager.getCurrentSource());
    }

    /**
     * @brief Method to test getCurrentSource other source values
     */
    @Test
    public void test_getCurrentSourceOther() {
        Assert.assertEquals(Constants.SourceType.ALEXA, mAlexaManager.getCurrentSource());
    }

    /**
     * @brief Method to test restoreCallback when AlexaAdapter not already bound
     */
    @Test
    public void test_restoreCallbackBinderFalse() throws PackageManager.NameNotFoundException {
        PackageManager packageManager = mock(PackageManager.class);
        when(mContext.getPackageManager())
                .thenReturn(packageManager);
        AppRestoreManager.IRestoreCallback mRestoreCallback
                = Whitebox.getInternalState(mAlexaManager, "mRestoreCallback");
        mRestoreCallback.onAppManagerRestoreComplete(true);
        when(packageManager.getPackageInfo(anyString(), anyInt()))
                .thenReturn(mock(PackageInfo.class));
        when(AlexaAdapterManager.isSetBinder()).thenReturn(false);
        mRestoreCallback.onAppManagerRestoreComplete(true);
        mRestoreCallback.onAppManagerRestoreComplete(false);
    }

    /**
     * @brief Method to test restoreCallback when AlexaAdapter is already bound
     */
    @Test
    public void test_restoreCallbackBinderTrue() throws Exception {
        PackageManager packageManager = mock(PackageManager.class);
        when(mContext.getPackageManager())
                .thenReturn(packageManager);
        AppRestoreManager.IRestoreCallback mRestoreCallback
                = Whitebox.getInternalState(mAlexaManager, "mRestoreCallback");
        mRestoreCallback.onAppManagerRestoreComplete(true);
        when(packageManager.getPackageInfo(anyString(), anyInt()))
                .thenReturn(mock(PackageInfo.class));
        when(AlexaAdapterManager.isSetBinder()).thenReturn(true);
        setFields("mAlexaAdapter", null);
        mRestoreCallback.onAppManagerRestoreComplete(true);
    }

    /**
     * @brief Method to test start Alexa
     */
    @Test
    public void test_start() {
        Whitebox.setInternalState(mAlexaManager, "mSourceNotifications",
                mSourceNotifications);
        mAlexaManager.start(mSourceNotifications);
        Whitebox.setInternalState(mAlexaManager, "mSourceNotifications",
                (Object) null);
        mAlexaManager.start(mSourceNotifications);
    }

    /**
     * @brief Method to test init
     * @throws NoSuchFieldException:   Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test
    public void test_init() throws NoSuchFieldException, IllegalAccessException {
        mAlexaManager.init(mContext, mIServiceConnection);
    }

    /**
     * @brief Test case for onServiceConnected method
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        ServiceConnection mAlexaAdapterServiceConnection
                = Whitebox.getInternalState(mAlexaManager, "mAlexaAdapterConnection");
        AlexaAdapterListener alexaAdapterListener = mock(AlexaAdapterListener.class);
        Method onServiceConnected = Whitebox.invokeMethod(mAlexaAdapterServiceConnection,
                "onServiceConnected", mock(ComponentName.class), mock(IBinder.class));
        IBinder iBinder = mock(IBinder.class);
        ComponentName componentName = mock(ComponentName.class);
        mAlexaAdapterServiceConnection.onServiceConnected(componentName, iBinder);
    }

    /**
     * @brief Test case for onServiceDisConnected method
     */
    @Test
    public void test_onServiceDisConnected() throws Exception {
        ServiceConnection mAlexaAdapterServiceConnection
                = Whitebox.getInternalState(mAlexaManager, "mAlexaAdapterConnection");
        ComponentName componentName = mock(ComponentName.class);
        mAlexaAdapterServiceConnection.onServiceDisconnected(componentName);
    }

    /**
     * @brief Method to test destroy
     */
    @Test
    public void test_destroy() throws NoSuchFieldException, IllegalAccessException {
        mAlexaManager.destroy();
        Whitebox.setInternalState(mAlexaManager,
                "mContext", (Object) null);
        mAlexaManager.destroy();
        Whitebox.setInternalState(mAlexaManager,
                "mIsAlexaAdapterBinded", true);
        mAlexaManager.destroy();
        setReflectPrivateFinalField("mContext").set(mAlexaManager, mContext);
        mAlexaManager.destroy();
        Whitebox.setInternalState(mAlexaManager,
                "mServiceConnection", (Object) null);
        mAlexaManager.destroy();
    }

    /**
     * @brief Method to play
     */
    @Test
    public void test_play() {
        mAlexaManager.play();
        verify(mAlexaAdapterManager).play();
        Whitebox.setInternalState(mAlexaManager, "mAlexaAdapter",
                (Object) null);
        mAlexaManager.play();
    }

    /**
     * @brief Method to pause
     */
    @Test
    public void test_pause() {
        mAlexaManager.pause();
        verify(mAlexaAdapterManager).pause();
        Whitebox.setInternalState(mAlexaManager, "mAlexaAdapter",
                (Object) null);
        mAlexaManager.pause();
    }

    /**
     * @brief Function to skip to next
     */
    @Test
    public void test_skip_next() {
        mAlexaManager.skip(Constants.SkipDirection.NEXT, Constants.DEFAULT_INT_VALUE_ZERO);
        Whitebox.setInternalState(mAlexaManager, "mAlexaAdapter",
                (Object) null);
        mAlexaManager.skip(Constants.SkipDirection.NEXT, Constants.DEFAULT_INT_VALUE_ZERO);
    }

    /**
     * @brief Function to skip to prev
     */
    @Test
    public void test_skip_prev() {
        mAlexaManager.skip(Constants.SkipDirection.PREV, Constants.DEFAULT_INT_VALUE_ZERO);
        Whitebox.setInternalState(mAlexaManager, "mAlexaAdapter",
                (Object) null);
        mAlexaManager.skip(Constants.SkipDirection.PREV, Constants.DEFAULT_INT_VALUE_ZERO);
    }

    /**
     * @brief Method to test setShuffleStatus off method action in AlexaManager.
     */
    @Test
    public void test_setShuffleStatusOff() {
        mAlexaManager.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
    }

    /**
     * @brief Method to test bindAlexaAdapter method action in AlexaManager.
     */
    @Test
    public void test_bindAlexaAdapter() throws Exception {
        Whitebox.invokeMethod(mAlexaManager, "bindAlexaAdapter",
                (Object) null);
    }

    /**
     * @brief Method to test serviceConnectionInitialize method action in AlexaManager.
     */
    @Test
    public void test_serviceConnectionInitialize() throws Exception {
        Whitebox.setInternalState(mAlexaManager, "mServiceConnection", (Object) null);
        Whitebox.invokeMethod(mAlexaManager, "serviceConnectionInitialize");
    }

    /**
     * @brief Method to test notifySourceState in AlexaManager.
     */
    @Test
    public void test_notifySourceState() throws Exception {
        Whitebox.setInternalState(mAlexaManager, "mSourceNotifications", (Object) null);
        Whitebox.invokeMethod(mAlexaManager, "notifySourceState");
    }

    /**
     * @brief Method to test startAlexa.
     */
    @Test
    public void test_startAlexa() throws Exception {
        Whitebox.setInternalState(mAlexaManager, "mAlexaAdapter", (Object) null);
        Whitebox.invokeMethod(mAlexaManager, "startAlexa");
    }

    /**
     * @brief Method to test setShuffleStatus on method action in AlexaManager.
     */
    @Test
    public void test_setShuffleStatusOn() {
        mAlexaManager.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON);
    }

    /**
     * @brief Method to test setRepeatStatus off method action in AlexaManager.
     */
    @Test
    public void test_setRepeatStatusOff() {
        mAlexaManager.setRepeatStatus(Constants.RepeatStatus.REPEAT_OFF);
    }

    /**
     * @brief Method to test setRepeatStatus one method action in AlexaManager.
     */
    @Test
    public void test_setRepeatStatusOne() {
        mAlexaManager.setRepeatStatus(Constants.RepeatStatus.REPEAT_ONE);
    }

    /**
     * @brief Method to test setThumbDownState false method action in AlexaManager.
     */
    @Test
    public void test_setThumbDownStateFalse() {
        mAlexaManager.setThumbDownState(Constants.CONST_FALSE);
    }

    /**
     * @brief Method to test setThumbDownState true method action in AlexaManager.
     */
    @Test
    public void test_setThumbDownStateTrue() {
        mAlexaManager.setThumbDownState(Constants.CONST_TRUE);
    }

    /**
     * @brief Method to test setThumbUpState false method action in AlexaManager.
     */
    @Test
    public void test_setThumbUpStateFalse() {
        mAlexaManager.setThumbUpState(Constants.CONST_FALSE);
    }

    /**
     * @brief Method to test setThumbUpState true method action in AlexaManager.
     */
    @Test
    public void test_setThumbUpStateTrue() {
        mAlexaManager.setThumbUpState(Constants.CONST_TRUE);
    }

    /**
     * @brief Method to test getShuffleStatus method action in AlexaManager.
     */
    @Test
    public void test_getShuffleStatus() throws Exception {
        int shuffleStatus = Constants.ShuffleStatus.NOT_SUPPORTED;
        setFields("mShuffleStatus", shuffleStatus);
        int status = mAlexaManager.getShuffleStatus();
        assertEquals(status, shuffleStatus);
    }

    /**
     * @brief Method to test getRepeatStatus method action in AlexaManager.
     */
    @Test
    public void test_getRepeatStatus() throws Exception {
        int repeatStatus = Constants.RepeatStatus.NOT_SUPPORTED;
        setFields("mRepeatStatus", repeatStatus);
        int status = mAlexaManager.getRepeatStatus();
        assertEquals(status, repeatStatus);
    }

    /**
     * @brief Method to test getThumbDownState method action in AlexaManager.
     */
    @Test
    public void test_getThumbDownState() throws Exception {
        boolean thumbDownState = Constants.CONST_FALSE;
        setFields("mThumbDownState", thumbDownState);
        boolean state = mAlexaManager.getThumbDownState();
        assertEquals(state, thumbDownState);
    }

    /**
     * @brief Method to test getThumbUpState method action in AlexaManager.
     */
    @Test
    public void test_getThumbUpState() throws Exception {
        boolean thumbUpState = Constants.CONST_FALSE;
        setFields("mThumbUpState", thumbUpState);
        boolean state = mAlexaManager.getThumbUpState();
        assertEquals(state, thumbUpState);
    }

    /**
     * @brief Method to test getCurrentTrackInfo method action in AlexaManager.
     */
    @Test
    public void test_getCurrentTrackInfo() throws Exception {
        String expected = "Castle of Glass";
        MediaMetaData metadata = mock(MediaMetaData.class);
        Whitebox.setInternalState(mAlexaManager, "mMediaMetaData", metadata);
        when(metadata.getAlbumSongName()).thenReturn(expected);
        TrackInfo trackInfo = mAlexaManager.getCurrentTrackInfo();
        assertEquals(trackInfo.getMediaMetaData().getAlbumSongName(), expected);
    }

    /**
     * @brief Method to test getSourceStateInfo method action in AlexaManager.
     */
    @Test
    public void test_getSourceStateInfo() {
        SourceStateInfo sourceStateInfo = mAlexaManager.getSourceStateInfo();
        assertEquals(sourceStateInfo, mSourceStateInfo);
    }

    /**
     * @brief Method to test getCurrentAlbumArt method action in AlexaManager.
     */
    @Test
    public void test_getCurrentAlbumArt() throws Exception {
        String albumArtPath = "Alexa";
        setFields("mAlbumArtPath", albumArtPath);
        String currentAlbumArt = mAlexaManager.getCurrentAlbumArt();
        assertEquals(currentAlbumArt, albumArtPath);
    }

    /**
     * @brief Method to test getCurrentMspLogo method action in AlexaManager.
     */
    @Test
    public void test_getCurrentMspLogo() throws Exception {
        String mspLogoPath = "Alexa";
        setFields("mMspLogoDayPath", mspLogoPath);
        setFields("mMspLogoNightPath", mspLogoPath);
        String currentMspLogo = mAlexaManager.getCurrentMspLogo();
        assertEquals(currentMspLogo, mspLogoPath);
    }

    /**
     * @brief Method to test getPlayStatus method action in AlexaManager.
     */
    @Test
    public void test_getPlayStatus() throws Exception {
        setFields("mPlayStatus", Constants.PlayStatus.PLAY);
        boolean status = mAlexaManager.getPlayStatus();
        assertTrue(status);
    }

    /**
     * @brief Method invoked on Alexa source stops
     */
    @Test
    public void test_stop() {
        mAlexaManager.stop();
        Whitebox.setInternalState(mAlexaManager, "mAlexaAdapter",
                (Object) null);
        mAlexaManager.stop();
    }

    /**
     * @brief Method to register Alexa adapter listener
     */
    @Test
    public void test_registerAlexaAdapterListener() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = mAlexaManager.getClass().getDeclaredMethod("registerAlexaAdapterListener");
        method.setAccessible(true);
        method.invoke(mAlexaManager);
        Whitebox.setInternalState(mAlexaManager, "mAlexaAdapter",
                (Object) null);
        method.invoke(mAlexaManager);
    }

    /**
     * @brief Method to unregister Alexa adapter listener
     */
    @Test
    public void test_unRegisterAlexaAdapterListener() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = mAlexaManager.getClass().getDeclaredMethod("unRegisterAlexaAdapterListener");
        method.setAccessible(true);
        method.invoke(mAlexaManager);
        Whitebox.setInternalState(mAlexaManager, "mAlexaAdapter",
                (Object) null);
        method.invoke(mAlexaManager);
    }

    /**
     * @brief Method to test requestAuthState method.
     */
    @Test
    public void test_requestAuthState() {
        mAlexaManager.requestAuthState();
        Whitebox.setInternalState(mAlexaManager, "mAlexaAdapter",
                (Object) null);
        mAlexaManager.requestAuthState();
    }

    /**
     * @brief Method to notify the Alexa getStarted button click
     */
    @Test
    public void test_getStartedButtonActivated() {
        mAlexaManager.getStartedButtonActivated();
        Whitebox.setInternalState(mAlexaManager, "mAlexaAdapter",
                (Object) null);
        mAlexaManager.getStartedButtonActivated();
    }

    /**
     * @brief Method to notify the Alexa session button click
     */
    @Test
    public void test_alexaButtonActivated() {
        mAlexaManager.alexaButtonActivated();
        Whitebox.setInternalState(mAlexaManager, "mAlexaAdapter",
                (Object) null);
        mAlexaManager.alexaButtonActivated();
    }

    /**
     * @brief Method to test onThumbDownChanged
     */
    @Test
    public void test_onThumbDownChanged() {
        mAlexaManager.onThumbDownChanged(Constants.CONST_TRUE);
        Whitebox.setInternalState(mAlexaManager, "mSourceNotifications",
                (Object) null);
        mAlexaManager.onThumbDownChanged(Constants.CONST_TRUE);
    }

    /**
     * @brief Method to test onThumbUpChanged
     */
    @Test
    public void test_onThumbUpChanged() {
        mAlexaManager.onThumbUpChanged(Constants.CONST_TRUE);
        Whitebox.setInternalState(mAlexaManager, "mSourceNotifications",
                (Object) null);
        mAlexaManager.onThumbUpChanged(Constants.CONST_TRUE);
    }

    /**
     * @brief Method to test onShuffleModeChanged
     */
    @Test
    public void test_onShuffleModeChanged() {
        mAlexaManager.onShuffleModeChanged(Constants.CONST_TRUE);
        mAlexaManager.onShuffleModeChanged(Constants.CONST_FALSE);
        Whitebox.setInternalState(mAlexaManager, "mSourceNotifications",
                (Object) null);
        mAlexaManager.onShuffleModeChanged(Constants.CONST_TRUE);
    }

    /**
     * @brief Method to test onLoopModeChanged
     */
    @Test
    public void test_onLoopModeChanged() {
        mAlexaManager.onLoopModeChanged(Constants.CONST_TRUE);
        mAlexaManager.onLoopModeChanged(Constants.CONST_FALSE);
        Whitebox.setInternalState(mAlexaManager, "mSourceNotifications",
                (Object) null);
        mAlexaManager.onLoopModeChanged(Constants.CONST_TRUE);
    }

    /**
     * @brief Method to test onPlayStateChanged_statePlaying
     */
    @Test
    public void test_onPlayStateChanged_statePlaying() {
        mAlexaManager.onPlayStateChanged(AlexaAdapterManager.STATE_PLAYING);
        mAlexaManager.onPlayStateChanged(AlexaAdapterManager.STATE_PAUSED);
        mAlexaManager.onPlayStateChanged(AlexaAdapterManager.STATE_STOPPED);
        mAlexaManager.onPlayStateChanged(AlexaAdapterManager.STATE_BUFFERING);
        Whitebox.setInternalState(mAlexaManager, "mAlexaAdapter",
                (Object) null);
        Whitebox.setInternalState(mAlexaManager, "mSourceNotifications",
                (Object) null);
        mAlexaManager.onPlayStateChanged(AlexaAdapterManager.STATE_PLAYING);
    }

    /**
     * @brief Method to test onPlayStateChanged_statePaused
     */
    @Test
    public void test_onPlayStateChanged_statePaused() {
        mAlexaManager.onPlayStateChanged(AlexaAdapterManager.STATE_PAUSED);
        Whitebox.setInternalState(mAlexaManager, "mAlexaAdapter",
                (Object) null);
        mAlexaManager.onPlayStateChanged(AlexaAdapterManager.STATE_PAUSED);
    }

    /**
     * @brief Method to test onPlayStateChanged_stateStopped
     */
    @Test
    public void test_onPlayStateChanged_stateStopped() {
        Whitebox.setInternalState(MediaServiceManager.class, "MEDIA_SERVICE_MANAGER",
                mock(MediaServiceManager.class));
        mAlexaManager.onPlayStateChanged(AlexaAdapterManager.STATE_STOPPED);
    }

    /**
     * @brief Method to test onAuthStateChanged method with true.
     */
    @Test
    public void test_onAuthStateChanged_true() {
        mAlexaManager.onAuthStateChanged(true);
        Whitebox.setInternalState(mAlexaManager, "mAlexaAdapter",
                (Object) null);
        mAlexaManager.onAuthStateChanged(true);
    }

    /**
     * @brief Method to test onAuthStateChanged method with false.
     */
    @Test
    public void test_onAuthStateChanged_false() {
        mAlexaManager.onAuthStateChanged(false);
        Whitebox.setInternalState(mAlexaManager, "mAlexaAdapter",
                (Object) null);
        mAlexaManager.onAuthStateChanged(false);
    }

    /**
     * @brief Method to test onPlaybackTimeChanged
     */
    @Test
    public void test_onPlaybackTimeChanged() {
        mAlexaManager.onPlaybackTimeChanged(100);
        Whitebox.setInternalState(mAlexaManager, "mSourceNotifications",
                (Object) null);
        mAlexaManager.onPlaybackTimeChanged(100);
    }

    /**
     * @brief Method to test onAlbumCoverArtChanged
     */
    @Test
    public void test_onAlbumCoverArtChanged() throws ErrnoException {
        when(mSharedMemory.mapReadWrite()).thenReturn(mock(ByteBuffer.class));
        mAlexaManager.onAlbumCoverArtChanged(mSharedMemory);
        mAlexaManager.onAlbumCoverArtChanged(null);
        Whitebox.setInternalState(mAlexaManager, "mSourceNotifications",
                (Object) null);
        mAlexaManager.onAlbumCoverArtChanged(mSharedMemory);
    }

    /**
     * @brief Method to test onMspLogoChanged
     */
    @Test
    public void test_onMspLogoChanged() throws ErrnoException {
        when(mSharedMemory.mapReadWrite()).thenReturn(mock(ByteBuffer.class));
        mAlexaManager.onMspLogoChanged(mSharedMemory, mSharedMemory);
        Whitebox.setInternalState(mAlexaManager, "mSourceNotifications",
                (Object) null);
        mAlexaManager.onMspLogoChanged(mSharedMemory, mSharedMemory);
        MediaCommonData commonData = MediaCommonData.getMediaCommonData();
        when(commonData.getThemeModeValue())
                .thenReturn(MODE_NIGHT_YES);
        Whitebox.setInternalState(mAlexaManager, "mSourceNotifications",
                mSourceNotifications);
        mAlexaManager.onMspLogoChanged(mSharedMemory, mSharedMemory);
        when(commonData.getThemeModeValue())
                .thenReturn(MODE_NIGHT_NO);
        mAlexaManager.onMspLogoChanged(mSharedMemory, mSharedMemory);
        mAlexaManager.onMspLogoChanged(null, null);
    }

    /**
     * @brief Method to test onMetadataChanged
     */
    @Test
    public void test_onMetadataChanged() throws Exception {
        MediaMetadata mMediaMetadata = PowerMockito.mock(MediaMetadata.class);
        mAlexaManager.onMetadataChanged(mMediaMetadata);
        verify(mSourceNotifications).notifyTrackChange(any(TrackInfo.class));
        mAlexaManager.onMetadataChanged(null);
        Whitebox.setInternalState(mAlexaManager, "mSourceNotifications", (Object) null);
        mAlexaManager.onMetadataChanged(mMediaMetadata);
    }

    /**
     * @brief Method to test onControllerChanged_alexaLinked
     */
    @Test
    public void test_onControllerChanged_alexaLinked() throws Exception {
        Whitebox.setInternalState(mAlexaManager, "mAuthState", true);
        mAlexaManager.onControllerChanged(mController);
        verify(mSourceNotifications).notifyControllerChanged(any(ControllerList.class));
        Whitebox.setInternalState(mAlexaManager, "mAuthState", true);
        Whitebox.setInternalState(mAlexaManager, "mSourceNotifications", (Object) null);
        mAlexaManager.onControllerChanged(mController);
        Whitebox.setInternalState(mAlexaManager, "mAuthState", false);
        Whitebox.setInternalState(mAlexaManager, "mSourceNotifications", mSourceNotifications);
        mAlexaManager.onControllerChanged(mController);
    }

    /**
     * @brief Method to test onControllerChanged_alexaLinked
     */
    @Test
    public void test_onControllerChanged_allControllers() throws Exception {
        Whitebox.setInternalState(mAlexaManager, "mAuthState", true);
        mController.add(new Controller(ControlType.PLAY_PAUSE,
                true, true));
        mController.add(new Controller(ControlType.NEXT,
                true, true));
        mController.add(new Controller(ControlType.PREVIOUS,
                true, true));
        mController.add(new Controller(ControlType.SHUFFLE,
                true, true));
        mController.add(new Controller(ControlType.SHUFFLE,
                true, false));
        mController.add(new Controller(ControlType.LOOP,
                true, true));
        mController.add(new Controller(ControlType.THUMBS_UP,
                true, true));
        mController.add(new Controller(ControlType.THUMBS_DOWN,
                true, true));
        mController.add(new Controller(ControlType.PROGRESS_BAR,
                true, true));
        mAlexaManager.onControllerChanged(mController);
    }

    /**
     * @brief Method to test onControllerChanged_alexaNotLinked
     */
    @Test
    public void test_onControllerChanged_alexaNotLinked() throws Exception {
        Whitebox.setInternalState(mAlexaManager, "mAuthState", true);
        mAlexaManager.onControllerChanged(mController);
        verify(mSourceNotifications).notifyControllerChanged(any(ControllerList.class));
        Whitebox.setInternalState(mAlexaManager, "mAuthState", false);
    }

    /**
     * @brief Method to test isAlexaLinked method with true.
     */
    @Test
    public void test_isAlexaLinked_true() {
        assertFalse(mAlexaManager.isAlexaLinked());
    }

    /**
     * @brief Method to test isAlexaLinked method with false.
     */
    @Test
    public void test_isAlexaLinked_false() {
        assertFalse(mAlexaManager.isAlexaLinked());
    }

    /**
     * @brief Method to test changeAudioSource method.
     */
    @Test
    public void test_changeAudioSource() {
        mAlexaManager.changeAudioSource();
        Whitebox.setInternalState(mAlexaManager, "mAlexaAdapter",
                (Object) null);
        mAlexaManager.changeAudioSource();
    }

    /**
     * @brief Method to test changeMspLogoOnTheme method.
     */
    @Test
    public void test_changeMspLogoOnTheme() {
        mAlexaManager.changeMspLogoOnTheme(0);
        mAlexaManager.changeMspLogoOnTheme(1);
        Whitebox.setInternalState(mAlexaManager, "mSourceNotifications",
                (Object) null);
        mAlexaManager.changeMspLogoOnTheme(0);
    }

    /**
     * @brief Method to test changeMspLogoOnTheme method.
     */
    @Test
    public void test_getAlbumArtUriPath() throws Exception {
        Whitebox.invokeMethod(mAlexaManager, "getAlbumArtUriPath", mContext, Uri.EMPTY);
    }

    /**
     * @brief Method to test forceChangeAudioSource method.
     */
    @Test
    public void test_forceChangeAudioSource() {
        mAlexaManager.forceChangeAudioSource();
        Whitebox.setInternalState(mAlexaManager, "mAlexaAdapter",
                (Object) null);
        mAlexaManager.forceChangeAudioSource();
    }

    /**
     * @brief Method to test_getControllerList method.
     */
    @Test
    public void test_getControllerList() {
        mAlexaManager.getControllerList();
    }

    /**
     * @brief Method to test_extractController_thumbsUp_true method.
     */
    @Test
    public void test_extractController_thumbsUp_true() throws Exception {
        List<Controller> controllerList = new ArrayList<>();
        controllerList.add(new Controller(ControlType.THUMBS_UP, true, true));
        Whitebox.invokeMethod(mAlexaManager, "extractController", controllerList);
    }

    /**
     * @brief Method to test_extractController_thumbsDown_true method.
     */
    @Test
    public void test_extractController_thumbsDown_true() throws Exception {
        List<Controller> controllerList = new ArrayList<>();
        controllerList.add(new Controller(ControlType.THUMBS_DOWN, true, true));
        Whitebox.invokeMethod(mAlexaManager, "extractController", controllerList);
    }

    /**
     * @brief Method to test_extractController_thumbsUp_false method.
     */
    @Test
    public void test_extractController_thumbsUp_false() throws Exception {
        List<Controller> controllerList = new ArrayList<>();
        controllerList.add(new Controller(ControlType.THUMBS_UP, true, false));
        Whitebox.invokeMethod(mAlexaManager, "extractController", controllerList);
    }

    /**
     * @brief Method to test_extractController_thumbsDown_false method.
     */
    @Test
    public void test_extractController_thumbsDown_false() throws Exception {
        List<Controller> controllerList = new ArrayList<>();
        controllerList.add(new Controller(ControlType.THUMBS_DOWN, true, false));
        Whitebox.invokeMethod(mAlexaManager, "extractController", controllerList);
    }

    /**
     * @brief Method for reflection of private variable
     * @param declarable : name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mAlexaManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Method for reflection of private final variable
     * @param declarable : name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateFinalField(String declarable)
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mAlexaManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.set(field, field.getModifiers() & ~Modifier.FINAL);
        return field;
    }
}