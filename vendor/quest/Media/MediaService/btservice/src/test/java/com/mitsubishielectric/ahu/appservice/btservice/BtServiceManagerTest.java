/**
 * @file BtServiceManagerTest.java
 * @brief This file contains the Junit test cases for BtServiceManagerTest class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.btservice;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothAvrcpController;
import android.bluetooth.BluetoothAvrcpPlayerSettings;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.res.AssetManager;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.support.v4.media.MediaBrowserCompat;
import android.support.v4.media.MediaDescriptionCompat;
import android.support.v4.media.session.MediaControllerCompat;
import android.support.v4.media.session.MediaSessionCompat;
import android.support.v4.media.session.PlaybackStateCompat;

import com.mitsubishielectric.ahu.lib.btserviceinterface.IBtServiceListener;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.ITbmDeviceManagerCallBacks;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants.PROFILE_A2DP;
import static com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants.PROFILE_AVRCP;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;

/**
 * @brief Class contains the JUnit test cases for BtServiceManager class.
 * All the test cases for methods in the BtServiceManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, BtBrowseLanguageSupport.class, MediaSessionCompat.Token.class,
        MediaSessionCompat.class, LogUtility.class, BluetoothAvrcpController.class, BluetoothAdapter.class,
        BluetoothAvrcpPlayerSettings.class, BtServiceListener.class, MediaControllerCompat.class})
public class BtServiceManagerTest {

    /**
     * Member variable for holding instance of BtServiceManager.
     */
    private BtServiceManager mBtServiceManager;

    /**
     * Member variable for holding instance of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Member variable for holding instance of IBtServiceListener.
     */
    @Mock
    private IBtServiceListener mIBtServiceListener;

    /**
     * Member variable for holding instance of IBtServiceListener.
     */
    private BtServiceListener mBtServiceListener;

    /**
     * Member variable for keeping settings callback listeners
     */
    @Mock
    private RemoteCallbackList<IBtServiceListener> mBtServiceCallback;

    /**
     * Member variable for keeping IDeviceManagerService
     */
    @Mock
    private IDeviceManagerService mDeviceManagerService;

    /**
     * Member variable for holding instance of BrowseContext.
     */
    @Mock
    private BrowseContext mBrowseContext;

    /**
     * Member variable for holding instance of SeekInfo.
     */
    @Mock
    private SeekInfo mSeekInfo;

    /**
     * Member variable for holding instance of mediabrowse.
     */
    @Mock
    private MediaBrowserCompat mMediaBrowser;

    /**
     * Member variable for holding instance of browseSubscriptionCallbacks.
     */
    private MediaBrowserCompat.SubscriptionCallback mSubscriptionBrowseCallback1;

    /**
     * Member variable for holding instance of BtBrowseLanguageSupport.
     */
    private BtBrowseLanguageSupport mBtBrowseLanguageSupport;

    /**
     * Member variable for holding instance of mediaController.
     */
    @Mock
    private MediaControllerCompat mMediaController;

    /**
     * Member variable for holding instance of BtServiceNotification.
     */
    @Mock
    private BtServiceNotification mBtServiceNotification;

    /**
     * Member variable for holding instance of mediaDescription.
     */
    @Mock
    private MediaDescriptionCompat mMediaDescription;

    /**
     * Member variable for holding instance of TransportControls.
     */
    @Mock
    private MediaControllerCompat.TransportControls mTransportControls;

    /**
     * Member variable for holding instance of intent.
     */
    @Mock
    private Intent mIntent;

    /**
     * Member variable for holding instance of runnable.
     */
    @Mock
    private Runnable mBrowseRunnable;
    private Runnable mBrowseRunnable1;

    /**
     * Member variable for holding instance of mediaItem.
     */
    @Mock
    private MediaBrowserCompat.MediaItem mMediaItem;

    /**
     * Member variable for holding instance of handler.
     */
    @Mock
    private Handler mHandler;

    /**
     * Member variable for holding instance of BluetoothAvrcpController.
     */
    private BluetoothAvrcpController mAvrcpController;

    /**
     * Member variable for holding instance of BluetoothDevice.
     */
    private BluetoothDevice mA2dpDevice;

    /**
     * Member variable for holding instance of BluetoothAvrcpPlayerSettings.
     */
    BluetoothAvrcpPlayerSettings mPlayerSettings;

    /**
     * Member variable for holding instance of BluetoothAdapter.
     */
    @Mock
    private BluetoothAdapter mBtAdapter;

    /**
     * Member variable for holding instance of BluetoothProfile.ServiceListener.
     */

    BluetoothProfile.ServiceListener mServiceListener;

    /**
     * Member variable for holding instance of Resources.
     */
    @Mock
    Resources mResource;

    /**
     * Member variable for holding instance of AssetManager.
     */
    @Mock
    AssetManager mAssetManager;

    /**
     * Member variable for holding instance of MediaIndexingStatus.
     */
    @Mock
    MediaIndexingStatus mMediaIndexingStatus;

    @Mock
    LogUtility mLogUtility;

    /**
     * Member variable to keep timer handler object
     */
    @Mock
    private Handler mTimerHandler;

    /**
     * Member variable to store MediaControllerName
     */
    private final String mMediaControllerName = "mMediaController";

    /**
     * Member variable to store SubscribedParentId
     */
    private String mSubscribedParentId;

    /**
     * Member variable to store RootParentId
     */
    private final String mRootParentId = "__ROOT__";

    /**
     * Member variable to store BackStackIdName
     */
    private final String mBackStackIdName = "mBackStackId";

    /**
     * Member variable to store BtBrowseLanguageSupportName
     */
    private final String mBtBrowseLanguageSupportName = "mBtBrowseLanguageSupport";

    /**
     * Member variable to store ReceivedParentId
     */
    private String mReceivedParentId;

    /**
     * Member variable to store Browse Handler Name
     */
    private final String mHandlerName = "mHandler";

    /**
     * Member variable to store Browse Runnable Name
     */
    private final String mBrowseRunnableName = "mBrowseRunnable";

    /**
     * Member variable to store Browse List handler Name
     */
    private final String mBrowseListReceivedHandlerName = "mBrowseListReceivedHandler";

    /**
     * Member variable to store SearchString
     */
    private final String mSearchString = "ak";

    /**
     * Member variable to store selected parent browse ids list
     */
    private List<String> mBackStackId;

    /**
     * Variable to store the object of mITbmDeviceManagerCallBacks.
     */
    private ITbmDeviceManagerCallBacks mITbmDeviceManagerCallBacks;

    /**
     * Variable to store the object of mMediaBrowserConnectionCallback.
     */
    private MediaBrowserCompat.ConnectionCallback mMediaBrowserConnectionCallback;

    /**
     * Variable to store the object of mDeviceManagerConnection.
     */
    private ServiceConnection mDeviceManagerConnection;

    /**
     * Variable to store the object of mMediaControlsHandler.
     */
    private Handler mMediaControlsHandler;

    /**
     * Variable to store the object of mPlayStatusRunnable.
     */
    private Runnable mPlayStatusRunnable;

    /**
     * Variable to store the object of mBrowseTimeoutRunnable.
     */
    private Runnable mBrowseTimeoutRunnable;

    /**
     * Variable to store the object of mBrowseNoItemRunnable.
     */
    private Runnable mBrowseNoItemRunnable;

    /**
     * Variable to store the object of mBrowseListReceivedRunnable.
     */
    private Runnable mBrowseListReceivedRunnable;

    /**
     * Member variable to keep browse Parcelable list
     */
    @Mock
    private CopyOnWriteArrayList<MediaBrowserCompat.MediaItem> mBtBrowseList;

    /**
     * @brief Method which initialize mocks
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Before
    public void setup() throws NoSuchFieldException,
            IllegalAccessException {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(BluetoothAdapter.class);
        PowerMockito.mockStatic(BtServiceListener.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(BtBrowseLanguageSupport.class);
        String mediaBrowserName = "mMediaBrowser";
        mSubscribedParentId = mRootParentId;
        mReceivedParentId = mRootParentId;
        mBtServiceManager = BtServiceManager.getBtServiceManager();
        mBtServiceListener = mock(BtServiceListener.class);
        mAvrcpController = PowerMockito.mock(BluetoothAvrcpController.class);
        mPlayerSettings = PowerMockito.mock(BluetoothAvrcpPlayerSettings.class);
        mBtBrowseLanguageSupport = PowerMockito.mock(BtBrowseLanguageSupport.class);
        setReflectPrivateField(mediaBrowserName).set(mBtServiceManager, mMediaBrowser);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        setReflectPrivateField("mLogUtility").set(mBtServiceManager, mLogUtility);
        Whitebox.setInternalState(mBtServiceManager, "mBtBrowseLanguageSupport", mBtBrowseLanguageSupport);
        Whitebox.setInternalState(mBtServiceManager, "mDeviceManagerService", mDeviceManagerService);
        Whitebox.setInternalState(mBtServiceManager, "mBtServiceListener", mBtServiceListener);
        Whitebox.setInternalState(mBtServiceManager, "mMediaController", mMediaController);
        PowerMockito.when(BtServiceListener.getBtServiceListener())
                .thenReturn(mBtServiceListener);
        when(mMediaController.getTransportControls()).thenReturn(mTransportControls);
        mITbmDeviceManagerCallBacks =
                Whitebox.getInternalState(mBtServiceManager, "mITbmDeviceManagerCallBacks");
        mMediaBrowserConnectionCallback =
                Whitebox.getInternalState(mBtServiceManager, "mMediaBrowserConnectionCallback");
        mDeviceManagerConnection =
                Whitebox.getInternalState(mBtServiceManager, "mDeviceManagerConnection");
        mMediaControlsHandler =
                Whitebox.getInternalState(mBtServiceManager, "mMediaControlsHandler");
        mPlayStatusRunnable =
                Whitebox.getInternalState(mBtServiceManager, "mPlayStatusRunnable");
        mBrowseTimeoutRunnable =
                Whitebox.getInternalState(mBtServiceManager, "mBrowseTimeoutRunnable");
        mBrowseNoItemRunnable =
                Whitebox.getInternalState(mBtServiceManager, "mBrowseNoItemRunnable");
        mBrowseListReceivedRunnable =
                Whitebox.getInternalState(mBtServiceManager, "mBrowseListReceivedRunnable");
        mServiceListener =
                Whitebox.getInternalState(mBtServiceManager, "mServiceListener");
        mSubscriptionBrowseCallback1 =
                Whitebox.getInternalState(mBtServiceManager, "mSubscriptionBrowseCallback");
        mBrowseRunnable1 =
                Whitebox.getInternalState(mBtServiceManager, "mBrowseRunnable");
        Handler handler = mock(Handler.class);
        Whitebox.setInternalState(mBtServiceManager, "mBrowseTimeoutHandler", handler);
        Whitebox.setInternalState(mBtServiceManager, "mBrowseNoItemHandler", handler);
        Whitebox.setInternalState(mBtServiceManager, "mTimerHandler", handler);
        Whitebox.setInternalState(mBtServiceManager, "mHandler", handler);
        Whitebox.setInternalState(mBtServiceManager, "mBrowseListReceivedHandler", handler);
        Whitebox.setInternalState(mBtServiceManager, "mBtBrowseList", mBtBrowseList);
        Whitebox.setInternalState(mBtServiceManager, "mBtServiceNotification", mBtServiceNotification);
        when(mBtBrowseList.get(anyInt()))
                .thenReturn(mMediaItem);
        MediaDescriptionCompat descriptionCompat = mock(MediaDescriptionCompat.class);
        when(descriptionCompat.getTitle())
                .thenReturn("jkjk");
        when(mMediaItem.getDescription())
                .thenReturn(descriptionCompat);
    }

    /**
     * @brief Test case for onServiceConnected method
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        Field mServiceConnection = mBtServiceManager.getClass().getDeclaredField("mServiceListener");
        mServiceConnection.setAccessible(true);
        Object obj = mServiceConnection.get(mBtServiceManager);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceConnected", int.class, BluetoothProfile.class);
        BluetoothProfile bluetoothProfile = mock(BluetoothProfile.class);
        onServiceConnected.setAccessible(true);
        onServiceConnected.invoke(obj, 2, bluetoothProfile);
    }

    /**
     * @brief Test case for onServiceDisConnected method
     */
    @Test
    public void test_onServiceDisConnected() throws Exception {
        Field mServiceConnection = mBtServiceManager.getClass().getDeclaredField("mServiceListener");
        mServiceConnection.setAccessible(true);
        Object obj = mServiceConnection.get(mBtServiceManager);
        Method onServiceDisConnected = obj.getClass().getDeclaredMethod("onServiceDisconnected", int.class);
        onServiceDisConnected.setAccessible(true);
        onServiceDisConnected.invoke(obj, 1);
    }

    /**
     * @brief Test case for onConnected method
     */
    @Test
    public void test_onConnected() {
        PowerMockito.mockStatic(MediaControllerCompat.class);
        PowerMockito.suppress(methodsDeclaredIn(MediaControllerCompat.class));
        MediaBrowserCompat.ConnectionCallback mMediaBrowserConnectionCallback
                = Whitebox.getInternalState(mBtServiceManager, "mMediaBrowserConnectionCallback");
        BluetoothProfile bluetoothProfile = mock(BluetoothProfile.class);
        when(mMediaBrowser.isConnected()).thenReturn(true);
        when(mMediaBrowser.getRoot()).thenReturn("SSS");
        MediaSessionCompat.Token token = PowerMockito.mock(MediaSessionCompat.Token.class);
        when(mMediaBrowser.getSessionToken()).thenReturn(token);
        mMediaBrowserConnectionCallback.onConnected();
    }

    /**
     * @brief Test case for onConnectionSuspended method
     */
    @Test
    public void test_onConnectionSuspended() throws Exception {
        Object obj = getObject("mMediaBrowserConnectionCallback");
        Method onConnectionSuspended = obj.getClass().getDeclaredMethod("onConnectionSuspended");
        BluetoothProfile bluetoothProfile = mock(BluetoothProfile.class);
        onConnectionSuspended.setAccessible(true);
        when(mMediaBrowser.isConnected()).thenReturn(true);
        when(mMediaBrowser.getRoot()).thenReturn("SSS");
        onConnectionSuspended.invoke(obj);
    }

    /**
     * @brief Test case for onConnectionFailed method
     */
    @Test
    public void test_onConnectionFailed() throws Exception {
        Object obj = getObject("mMediaBrowserConnectionCallback");
        Method onConnectionFailed = obj.getClass().getDeclaredMethod("onConnectionFailed");
        BluetoothProfile bluetoothProfile = mock(BluetoothProfile.class);
        onConnectionFailed.setAccessible(true);
        onConnectionFailed.invoke(obj);
    }

    /**
     * @brief Test case for mDeviceManagerConnection_onServiceConnected method
     */
    @Test
    public void test_deviceManagerConnectionOnServiceConnected() throws Exception {
        Object obj = getObject("mDeviceManagerConnection");
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        Whitebox.setInternalState(mBtServiceManager, "mBtServiceNotification", mBtServiceNotification);
        IBinder iBinder = mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        when(IDeviceManagerService.Stub.asInterface(iBinder)).thenReturn(mDeviceManagerService);
        onServiceConnected.invoke(obj, null, iBinder);
        Whitebox.setInternalState(mBtServiceManager, "mMediaBrowserConnectionReady", false);
        onServiceConnected.invoke(obj, null, iBinder);
    }

    /**
     * @brief Test case for mDeviceManagerConnection_onServiceDisconnected method
     */
    @Test
    public void test_deviceManagerConnectionOnServiceDisconnected() throws Exception {
        mDeviceManagerConnection = Whitebox.getInternalState(mBtServiceManager, "mDeviceManagerConnection");
        ComponentName componentName = mock(ComponentName.class);
        IBinder iBinder = mock(IBinder.class);
        PowerMockito.when(IDeviceManagerService.Stub.asInterface(iBinder))
                .thenReturn(mDeviceManagerService);
        mDeviceManagerConnection.onServiceDisconnected(componentName);
        IDeviceManagerService managerService = mock(IDeviceManagerService.class);
        Whitebox.setInternalState(mBtServiceManager, "mDeviceManagerService",
                managerService);
        doThrow(new RemoteException("Expected"))
                .when(mDeviceManagerService)
                .unregisterTbmDeviceManagerCallbacks(mITbmDeviceManagerCallBacks);
        mDeviceManagerConnection.onServiceDisconnected(componentName);
    }

    /**
     * @brief Test case for mDeviceManagerConnection_onServiceDisconnected method
     */
    @Test
    public void test_subscriptionBrowseCallbackOnChildrenLoaded() throws Exception {
        MediaBrowserCompat.SubscriptionCallback callback = Whitebox.getInternalState(mBtServiceManager, "mSubscriptionBrowseCallback");
        List<MediaBrowserCompat.MediaItem> children = mock(List.class);
        setReflectPrivateField("mBrowseTimeoutHandler").set(mBtServiceManager, mHandler);
        callback.onChildrenLoaded("12", children);

    }

    /**
     * @brief Test case for mMediaControlsHandlerHandleMessage method
     */
    @Test
    public void test_mMediaControlsHandlerHandleMessage() throws Exception {
        Object obj = getObject("mMediaControlsHandler");
        Method handleMessage = obj.getClass().getDeclaredMethod("handleMessage", Message.class);
        Message message = new Message();
        for (int i = 0; i < 4; i++) {
            message.what = i;
            handleMessage.invoke(obj, message);
        }
    }

    /**
     * @brief Test case for mBrowseRunnable method
     */
    @Test
    public void test_mBrowseRunnable() throws Exception {
        Object obj = getObject("mBrowseRunnable");
        Method run = obj.getClass().getDeclaredMethod("run");
        setReflectPrivateField("mReceivedParentId").set(mBtServiceManager, "ParentID");
        setReflectPrivateField("mSubscribedParentId").set(mBtServiceManager, "ParentID");
        setReflectPrivateField("mBrowseListSize").set(mBtServiceManager, 0);
        CopyOnWriteArrayList<MediaBrowserCompat.MediaItem> mBtBrowseList = new CopyOnWriteArrayList<>();
        MediaBrowserCompat.MediaItem mediaItem = mock(MediaBrowserCompat.MediaItem.class);
        when(mediaItem.getDescription()).thenReturn(mock(MediaDescriptionCompat.class));
        mBtBrowseList.add(mediaItem);
        setReflectPrivateField("mBtBrowseList").set(mBtServiceManager, mBtBrowseList);
        setReflectPrivateField("mBtServiceNotification").set(mBtServiceManager, mBtServiceNotification);
        run.invoke(obj);
    }

    /**
     * @brief Method for testing getBtServiceManager.
     */
    @Test
    public void test_getBtServiceManager() {
        BtServiceManager.getBtServiceManager();
    }

    /**
     * @brief Method for testing init.
     */
    @Test
    public void test_init() throws Exception {
        PowerMockito.mockStatic(BluetoothAdapter.class);
        PowerMockito.when(BluetoothAdapter.getDefaultAdapter())
                .thenReturn(mBtAdapter);
        Mockito.when(mContext.getResources()).thenReturn(mResource);
        Mockito.when(mResource.getAssets()).thenReturn(mAssetManager);
        Mockito.when(mAssetManager.open(Constants.LANGUAGE_XML_FILE)).thenReturn(null);
        when(BtBrowseLanguageSupport.getBtBrowseLanguageSupport()).thenReturn(mBtBrowseLanguageSupport);
        Whitebox.setInternalState(mBtServiceManager, "mLogUtility", mLogUtility);
        mBtServiceManager.init(mContext);
    }

    /**
     * @brief Method for testing registerAsyncConnection.
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_registerAsyncConnection() throws NoSuchFieldException,
            IllegalAccessException {
        setReflectPrivateField("mBtServiceCallback").set(mBtServiceManager, mBtServiceCallback);
        mBtServiceManager.registerAsyncConnection(mIBtServiceListener);
    }

    /**
     * @brief Method for testing unRegisterAsyncConnection.
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_unRegisterAsyncConnection() throws NoSuchFieldException,
            IllegalAccessException {
        setReflectPrivateField("mBtServiceCallback").set(mBtServiceManager, mBtServiceCallback);
        mBtServiceManager.unRegisterAsyncConnection(mIBtServiceListener);
        mBtServiceManager.unRegisterAsyncConnection(null);
    }

    /**
     * @brief Method for testing beginBroadcast.
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_beginBroadcast() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mBtServiceCallback").set(mBtServiceManager, mBtServiceCallback);
        setReflectPrivateField("mBroadCastConnection").set(mBtServiceManager, false);
        mBtServiceManager.beginBroadcast();
        setReflectPrivateField("mBroadCastConnection").set(mBtServiceManager, true);
        mBtServiceManager.beginBroadcast();
    }

    /**
     * @brief Method for testing finishBroadcast.
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_finishBroadcast() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mBtServiceCallback").set(mBtServiceManager, mBtServiceCallback);
        setReflectPrivateField("mBroadCastConnection").set(mBtServiceManager, true);
        mBtServiceManager.finishBroadcast();
        setReflectPrivateField("mBroadCastConnection").set(mBtServiceManager, false);
        mBtServiceManager.finishBroadcast();
    }

    /**
     * @brief Method for testing getCallbackList.
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getCallbackList() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mBtServiceCallback").set(mBtServiceManager, mBtServiceCallback);
        RemoteCallbackList<IBtServiceListener> btServiceCallback = mBtServiceManager.getCallbackList();
        assertEquals(mBtServiceCallback, btServiceCallback);
    }

    /**
     * @brief Method for testing bluetoothStateChanged.
     */
    @Test
    public void test_bluetoothStateChanged() {
        mBtServiceManager.bluetoothStateChanged(1);
        Whitebox.setInternalState(mBtServiceManager, "mDeviceManagerReady", true);
        Whitebox.setInternalState(mBtServiceManager, "mMediaBrowserConnectionReady", true);
        mBtServiceManager.bluetoothStateChanged(1);
        mBtServiceManager.bluetoothStateChanged(12);
        Whitebox.setInternalState(mBtServiceManager, "mMediaController", (Object) null);
        mBtServiceManager.bluetoothStateChanged(12);
    }

    /**
     * @brief Method for testing getCategoryListSize.
     */
    @Test
    public void test_getCategoryListSize() {
        assertEquals(0, mBtServiceManager.getCategoryListSize(new BrowseContext()));
    }

    /**
     * @brief Method for testing test_getCategoryListItems for forward browse.
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getCategoryListItems_forward_browse() throws NoSuchFieldException,
            IllegalAccessException {
        mBackStackId = new ArrayList<>();
        setReflectPrivateField(mBackStackIdName).set(mBtServiceManager, mBackStackId);
        BrowseContext browseContext = new BrowseContext(Constants.BrowseCategory.BROWSE_FOLDER_SONG,
                Constants.DEFAULT_INVALID_VALUE, Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED);
        browseContext.setItemId("itemId");
        browseContext.setMediaItemPosition(Constants.DEFAULT_INT_VALUE_ONE);
        browseContext.setBrowsingType(Constants.BrowsingType.FORWARD_BROWSING);
        BrowseFilter mBrowseFilter = new BrowseFilter(browseContext, Constants.DEFAULT_INT_VALUE_ZERO,
                Constants.DEFAULT_INT_VALUE_ZERO);
        Mockito.when(mMediaBrowser.isConnected()).thenReturn(true);
        setReflectPrivateField("mBrowseTimeoutHandler").set(mBtServiceManager, mHandler);
        List<String> mBackStackId = new ArrayList<>();
        mBackStackId.add("AAA");
        setReflectPrivateField("mBackStackId").set(mBtServiceManager, mBackStackId);
        setReflectPrivateField("mBackwardBrowseCount").set(mBtServiceManager, 0);
        setReflectPrivateField("mIsSearch").set(mBtServiceManager, false);
        setReflectPrivateField(mBrowseListReceivedHandlerName).set(mBtServiceManager, mHandler);
        setReflectPrivateField(mHandlerName).set(mBtServiceManager, mHandler);
        mBtServiceManager.getCategoryListItems(mBrowseFilter);
        Mockito.verify(mMediaBrowser, atLeastOnce()).subscribe("itemId", mSubscriptionBrowseCallback1);
    }

    /**
     * @brief Method for testing test_getCategoryListItems for backward browse.
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getCategoryListItems_backward_browse() throws NoSuchFieldException,
            IllegalAccessException {
        mBackStackId = new ArrayList<>();
        setReflectPrivateField(mBackStackIdName).set(mBtServiceManager, mBackStackId);
        BrowseContext browseContext = new BrowseContext(Constants.BrowseCategory.BROWSE_FOLDER_SONG,
                Constants.DEFAULT_INVALID_VALUE, Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED);
        browseContext.setItemId("itemId");
        browseContext.setMediaItemPosition(Constants.DEFAULT_INT_VALUE_ONE);
        browseContext.setBrowsingType(Constants.BrowsingType.BACKWARD_BROWSING);
        BrowseFilter mBrowseFilter = new BrowseFilter(browseContext, Constants.DEFAULT_INT_VALUE_ZERO,
                Constants.DEFAULT_INT_VALUE_ZERO);
        Mockito.when(mMediaBrowser.isConnected()).thenReturn(true);
        setReflectPrivateField("mBrowseTimeoutHandler").set(mBtServiceManager, mHandler);
        List<String> mBackStackId = new ArrayList<>();
        mBackStackId.add("subid");
        mBackStackId.add("subid");
        setReflectPrivateField("mBackStackId").set(mBtServiceManager, mBackStackId);
        setReflectPrivateField("mBackwardBrowseCount").set(mBtServiceManager, 0);
        setReflectPrivateField("mIsSearch").set(mBtServiceManager, false);
        setReflectPrivateField(mBrowseListReceivedHandlerName).set(mBtServiceManager, mHandler);
        setReflectPrivateField(mHandlerName).set(mBtServiceManager, mHandler);
        mBtServiceManager.getCategoryListItems(mBrowseFilter);
        Mockito.verify(mMediaBrowser, atLeastOnce()).subscribe("subid", mSubscriptionBrowseCallback1);
    }

    /**
     * @brief Method for testing test_getCategoryListItems for resubscribe browse.
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getCategoryListItems_resubscribe_browse() throws NoSuchFieldException,
            IllegalAccessException {
        mBackStackId = new ArrayList<>();
        setReflectPrivateField(mBackStackIdName).set(mBtServiceManager, mBackStackId);
        BrowseContext browseContext = new BrowseContext(Constants.BrowseCategory.BROWSE_FOLDER_SONG,
                Constants.DEFAULT_INVALID_VALUE, Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED);
        browseContext.setItemId("itemId");
        browseContext.setMediaItemPosition(Constants.DEFAULT_INT_VALUE_ONE);
        browseContext.setBrowsingType(Constants.BrowsingType.RESUBSCRIBE_BROWSE);
        BrowseFilter mBrowseFilter = new BrowseFilter(browseContext, Constants.DEFAULT_INT_VALUE_ZERO,
                Constants.DEFAULT_INT_VALUE_ZERO);
        Mockito.when(mMediaBrowser.isConnected()).thenReturn(true);
        setReflectPrivateField("mBrowseTimeoutHandler").set(mBtServiceManager, mHandler);
        List<String> mBackStackId = new ArrayList<>();
        mBackStackId.add("subid");
        mBackStackId.add("subid");
        setReflectPrivateField("mBackStackId").set(mBtServiceManager, mBackStackId);
        setReflectPrivateField("mBackwardBrowseCount").set(mBtServiceManager, 0);
        setReflectPrivateField("mIsSearch").set(mBtServiceManager, false);
        setReflectPrivateField(mBrowseListReceivedHandlerName).set(mBtServiceManager, mHandler);
        setReflectPrivateField(mHandlerName).set(mBtServiceManager, mHandler);
        mBtServiceManager.getCategoryListItems(mBrowseFilter);
        Mockito.verify(mMediaBrowser, atLeastOnce()).subscribe("subid", mSubscriptionBrowseCallback1);
    }

    /**
     * @brief Method for testing test_getCategoryListItems for resubscribe browse back press.
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getCategoryListItems_resubscribe_browse_backpress() throws NoSuchFieldException,
            IllegalAccessException {
        mBackStackId = new ArrayList<>();
        setReflectPrivateField(mBackStackIdName).set(mBtServiceManager, mBackStackId);
        BrowseContext browseContext = new BrowseContext(Constants.BrowseCategory.BROWSE_FOLDER_SONG,
                Constants.DEFAULT_INVALID_VALUE, Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED);
        browseContext.setItemId("itemId");
        browseContext.setMediaItemPosition(Constants.DEFAULT_INT_VALUE_ONE);
        browseContext.setBrowsingType(Constants.BrowsingType.BACKWARD_BROWSING);
        BrowseFilter mBrowseFilter = new BrowseFilter(browseContext, Constants.DEFAULT_INT_VALUE_ZERO,
                Constants.DEFAULT_INT_VALUE_ZERO);
        Mockito.when(mMediaBrowser.isConnected()).thenReturn(true);
        setReflectPrivateField("mBrowseTimeoutHandler").set(mBtServiceManager, mHandler);
        List<String> mBackStackId = new ArrayList<>();
        mBackStackId.add("subid");
        mBackStackId.add("subid");
        setReflectPrivateField("mIsResubscribeList").set(mBtServiceManager, Constants.CONST_TRUE);
        setReflectPrivateField("mBackStackId").set(mBtServiceManager, mBackStackId);
        setReflectPrivateField("mBackwardBrowseCount").set(mBtServiceManager, 0);
        setReflectPrivateField("mSubscribedParentId").set(mBtServiceManager,
                "id1");
        setReflectPrivateField("mResubscribeParentId").set(mBtServiceManager,
                "id1");
        setReflectPrivateField("mIsSearch").set(mBtServiceManager, false);
        setReflectPrivateField(mBrowseListReceivedHandlerName).set(mBtServiceManager, mHandler);
        setReflectPrivateField(mHandlerName).set(mBtServiceManager, mHandler);
        mBtServiceManager.getCategoryListItems(mBrowseFilter);
    }

    /**
     * @brief Method for testing getCategoryListItems for artist category.
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getCategoryListItems_Artist() throws NoSuchFieldException,
            IllegalAccessException {
        mBackStackId = new ArrayList<>();
        setReflectPrivateField(mBackStackIdName).set(mBtServiceManager, mBackStackId);
        BrowseContext browseContext = new BrowseContext(Constants.BrowseCategory.BROWSE_ARTIST,
                Constants.DEFAULT_INVALID_VALUE, Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED);
        BrowseFilter mBrowseFilter = new BrowseFilter(browseContext, Constants.DEFAULT_INT_VALUE_ZERO,
                Constants.DEFAULT_INT_VALUE_ZERO);
        Mockito.when(mMediaBrowser.isConnected()).thenReturn(true);
        Mockito.when(mMediaBrowser.getRoot()).thenReturn(mRootParentId);
        mSubscribedParentId = mRootParentId;
        mBtServiceManager.getCategoryListItems(mBrowseFilter);
    }

    /**
     * @brief Method for testing getCategoryListItems for album category.
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getCategoryListItems_Album() throws NoSuchFieldException,
            IllegalAccessException {
        mBackStackId = new ArrayList<>();
        setReflectPrivateField(mBackStackIdName).set(mBtServiceManager, mBackStackId);
        BrowseContext browseContext = new BrowseContext(Constants.BrowseCategory.BROWSE_ALBUM,
                Constants.DEFAULT_INVALID_VALUE, Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED);
        BrowseFilter mBrowseFilter = new BrowseFilter(browseContext, Constants.DEFAULT_INT_VALUE_ZERO,
                Constants.DEFAULT_INT_VALUE_ZERO);
        Mockito.when(mMediaBrowser.isConnected()).thenReturn(true);
        Mockito.when(mMediaBrowser.getRoot()).thenReturn(mRootParentId);
        mSubscribedParentId = mRootParentId;
        mBtServiceManager.getCategoryListItems(mBrowseFilter);
    }

    /**
     * @brief Method for testing getCategoryListItems for genre category.
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getCategoryListItems_Genre() throws NoSuchFieldException,
            IllegalAccessException {
        mBackStackId = new ArrayList<>();
        setReflectPrivateField(mBackStackIdName).set(mBtServiceManager, mBackStackId);
        BrowseContext browseContext = new BrowseContext(Constants.BrowseCategory.BROWSE_GENRE,
                Constants.DEFAULT_INVALID_VALUE, Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED);
        BrowseFilter mBrowseFilter = new BrowseFilter(browseContext, Constants.DEFAULT_INT_VALUE_ZERO,
                Constants.DEFAULT_INT_VALUE_ZERO);
        Mockito.when(mMediaBrowser.isConnected()).thenReturn(true);
        Mockito.when(mMediaBrowser.getRoot()).thenReturn(mRootParentId);
        mSubscribedParentId = mRootParentId;
        mBtServiceManager.getCategoryListItems(mBrowseFilter);
    }

    /**
     * @brief Method for testing getCategoryListItems for first level backward browse
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getCategoryListItems_Initial_Backward_Browse() throws NoSuchFieldException,
            IllegalAccessException {
        String mediaId1 = "mediaId1";
        String mediaId2 = "mediaId2";
        mBackStackId = new ArrayList<>();
        mBackStackId.add(mediaId1);
        mBackStackId.add(mediaId2);
        setReflectPrivateField(mBackStackIdName).set(mBtServiceManager, mBackStackId);
        BrowseContext browseContext = new BrowseContext(Constants.BrowseCategory.BROWSE_DEFAULT,
                Constants.DEFAULT_INVALID_VALUE, Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED);
        BrowseFilter mBrowseFilter = new BrowseFilter(browseContext, Constants.DEFAULT_INT_VALUE_ZERO,
                Constants.DEFAULT_INT_VALUE_ZERO);
        Mockito.when(mMediaBrowser.isConnected()).thenReturn(true);
        mBtServiceManager.getCategoryListItems(mBrowseFilter);
    }

    /**
     * @brief Method for testing getCategoryListItems for playlist category.
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getCategoryListItems_Playlists() throws NoSuchFieldException,
            IllegalAccessException {
        mBackStackId = new ArrayList<>();
        setReflectPrivateField(mBackStackIdName).set(mBtServiceManager, mBackStackId);
        BrowseContext browseContext = new BrowseContext(Constants.BrowseCategory.BROWSE_PLAYLIST,
                Constants.DEFAULT_INVALID_VALUE, Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED);
        BrowseFilter mBrowseFilter = new BrowseFilter(browseContext, Constants.DEFAULT_INT_VALUE_ZERO,
                Constants.DEFAULT_INT_VALUE_ZERO);
        Mockito.when(mMediaBrowser.isConnected()).thenReturn(true);
        Mockito.when(mMediaBrowser.getRoot()).thenReturn(mRootParentId);
        mSubscribedParentId = mRootParentId;
        mBtServiceManager.getCategoryListItems(mBrowseFilter);

    }

    /**
     * @brief Method for testing getCategoryListItems for folder.
     */
    @Test
    public void test_getCategoryListItems_Folder() {
        BrowseContext browseContext = new BrowseContext(Constants.BrowseCategory.BROWSE_BTA_FOLDER,
                Constants.DEFAULT_INVALID_VALUE, Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED);
        BrowseFilter mBrowseFilter = new BrowseFilter(browseContext, Constants.DEFAULT_INT_VALUE_ZERO,
                Constants.DEFAULT_INT_VALUE_ZERO);
        Mockito.when(mMediaBrowser.isConnected()).thenReturn(true);
        Mockito.when(mMediaBrowser.getRoot()).thenReturn(mRootParentId);
        mSubscribedParentId = mRootParentId;
        mBtServiceManager.getCategoryListItems(mBrowseFilter);
    }

    /**
     * @brief Method for testing getCategoryListItems for backward browse.
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getCategoryListItems_Backward_Browse() throws NoSuchFieldException,
            IllegalAccessException {
        String mediaId1 = "mediaId1";
        String mediaId2 = "mediaId2";
        mBackStackId = new ArrayList<>();
        mBackStackId.add(mediaId1);
        mBackStackId.add(mediaId2);
        setReflectPrivateField(mBackStackIdName).set(mBtServiceManager, mBackStackId);
        BrowseContext browseContext = new BrowseContext(Constants.BrowseCategory.BROWSE_PLAYLIST,
                Constants.DEFAULT_INVALID_VALUE, Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED);
        BrowseFilter mBrowseFilter = new BrowseFilter(browseContext, Constants.DEFAULT_INT_VALUE_ZERO,
                Constants.DEFAULT_INT_VALUE_ZERO);
        Mockito.when(mMediaBrowser.isConnected()).thenReturn(true);
        mBtServiceManager.getCategoryListItems(mBrowseFilter);
    }

    /**
     * @brief Method for testing getCategoryListItems for forward browse.
     */
    @Test
    public void test_getCategoryListItems_Selected() {
        String mediaId = "mediaid";
        BrowseContext browseContext = new BrowseContext(Constants.BrowseCategory.BROWSE_ARTIST,
                mediaId, Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED);
        BrowseFilter mBrowseFilter = new BrowseFilter(browseContext, Constants.DEFAULT_INT_VALUE_ZERO,
                Constants.DEFAULT_INT_VALUE_ZERO);
        Mockito.when(mMediaBrowser.isConnected()).thenReturn(true);
        mBtServiceManager.getCategoryListItems(mBrowseFilter);
    }

    /**
     * @brief Method for testing test_playUsingContext.
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_playUsingContext() throws NoSuchFieldException,
            IllegalAccessException {
        Mockito.when(mMediaController.getTransportControls()).thenReturn(mTransportControls);
        setReflectPrivateField(mMediaControllerName).set(mBtServiceManager, mMediaController);
        mBtServiceManager.playUsingContext(mBrowseContext);
        Whitebox.setInternalState(mBtServiceManager, "mMediaBrowser", mMediaBrowser);
        mBtServiceManager.playUsingContext(mBrowseContext);
        Whitebox.setInternalState(mBtServiceManager, "mSubscribedParentId", "mMediaBrowser");
        Whitebox.setInternalState(mBtServiceManager, "mIsNowPlaying", true);
        Whitebox.setInternalState(mBtServiceManager, "mIsSearch", true);
        mBtServiceManager.playUsingContext(mBrowseContext);
        Whitebox.setInternalState(mBtServiceManager, "mIsNowPlaying", false);
        mBtServiceManager.playUsingContext(mBrowseContext);
        Whitebox.setInternalState(mBtServiceManager, "mIsSearch", false);
        mBtServiceManager.playUsingContext(mBrowseContext);
        when(mMediaBrowser.isConnected())
                .thenReturn(true);
        mBtServiceManager.playUsingContext(mBrowseContext);
    }

    /**
     * @brief Method for testing test_getBtDeviceStatus.
     */
    @Test
    public void test_getBtDeviceStatus() {
        mBtServiceManager.getBtDeviceStatus();
    }

    /**
     * @brief Method for testing play.
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_play() throws NoSuchFieldException,
            IllegalAccessException {
        Mockito.when(mMediaController.getTransportControls()).thenReturn(mTransportControls);
        setReflectPrivateField("mConnectionStatus").set(mBtServiceManager, Constants.ConnectionStatus.CONNECTED);
        setReflectPrivateField(mMediaControllerName).set(mBtServiceManager, mMediaController);
        mBtServiceManager.play();
        setReflectPrivateField("mConnectionStatus").set(mBtServiceManager,
                Constants.ConnectionStatus.DISCONNECTED);
        mBtServiceManager.play();
        setReflectPrivateField("mConnectionStatus").set(mBtServiceManager, Constants.ConnectionStatus.CONNECTED);
        Whitebox.setInternalState(mBtServiceManager, "mMediaController", (Object) null);
        mBtServiceManager.play();
    }

    /**
     * @brief Method for testing pause.
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_pause() throws NoSuchFieldException,
            IllegalAccessException {
        Mockito.when(mMediaController.getTransportControls()).thenReturn(mTransportControls);
        setReflectPrivateField("mConnectionStatus").set(mBtServiceManager, Constants.ConnectionStatus.CONNECTED);
        setReflectPrivateField(mMediaControllerName).set(mBtServiceManager, mMediaController);
        mBtServiceManager.pause();
        Whitebox.setInternalState(mBtServiceManager, "mTimerHandler", (Object) null);
        setReflectPrivateField("mConnectionStatus").set(mBtServiceManager, Constants.ConnectionStatus.DISCONNECTED);
        mBtServiceManager.pause();
        Whitebox.setInternalState(mBtServiceManager, "mMediaController", (Object) null);
        setReflectPrivateField("mConnectionStatus").set(mBtServiceManager, Constants.ConnectionStatus.CONNECTED);
        mBtServiceManager.pause();
    }

    /**
     * @brief Method for testing skip.
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_skip() throws NoSuchFieldException,
            IllegalAccessException {
        Mockito.when(mMediaController.getTransportControls()).thenReturn(mTransportControls);
        setReflectPrivateField(mMediaControllerName).set(mBtServiceManager, mMediaController);
        mBtServiceManager.skip(Constants.SkipDirection.NEXT);
        mBtServiceManager.skip(Constants.SkipDirection.PREV);
        Whitebox.setInternalState(mBtServiceManager, "mMediaController", (Object) null);
        mBtServiceManager.skip(Constants.SkipDirection.NEXT);
        mBtServiceManager.skip(Constants.SkipDirection.PREV);
        mBtServiceManager.skip(Constants.SkipDirection.FORWARD);
        mBtServiceManager.skip(Constants.SkipDirection.FORWARD);
    }

    /**
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     * @brief Method for testing seek.
     */
    @Test
    public void test_seek() throws NoSuchFieldException,
            IllegalAccessException {
        mSeekInfo = mock(SeekInfo.class);
        Whitebox.setInternalState(mBtServiceManager, "mIsIgnOffSignalReceived", false);
        setReflectPrivateField("mMediaControlsHandler").set(mBtServiceManager, mHandler);
        setReflectPrivateField("mMediaController").set(mBtServiceManager, mMediaController);
        setReflectPrivateField("mTimerHandler").set(mBtServiceManager, mTimerHandler);
        Mockito.when(mSeekInfo.getSeekDirection()).thenReturn(Constants.SeekDirection.FAST_REWIND);
        Mockito.when(mSeekInfo.getSeekStatus()).thenReturn(Constants.SeekStatus.SEEK_START);
        mBtServiceManager.seek(mSeekInfo);
        verify(mHandler, atLeastOnce()).sendEmptyMessageDelayed(1, 1000);
        Mockito.when(mSeekInfo.getSeekDirection()).thenReturn(Constants.SeekDirection.FAST_FORWARD);
        Mockito.when(mSeekInfo.getSeekStatus()).thenReturn(Constants.SeekStatus.SEEK_STOP);
        mBtServiceManager.seek(mSeekInfo);
        Mockito.when(mSeekInfo.getSeekDirection()).thenReturn(Constants.SeekDirection.FAST_REWIND);
        Mockito.when(mSeekInfo.getSeekStatus()).thenReturn(Constants.SeekStatus.SEEK_STOP);
        mBtServiceManager.seek(mSeekInfo);
        Mockito.when(mSeekInfo.getSeekDirection()).thenReturn(Constants.SeekDirection.FAST_FORWARD);
        Mockito.when(mSeekInfo.getSeekStatus()).thenReturn(Constants.SeekStatus.SEEK_START);
        mBtServiceManager.seek(mSeekInfo);
    }

    /**
     * Method test setConnectionStatus.
     */
    @Test
    public void test_setConnectionStatus() {
        mBtServiceManager.setConnectionStatus(Constants.ConnectionStatus.DISCONNECTED,
                null, "test");
        mBtServiceManager.setConnectionStatus(Constants.ConnectionStatus.CONNECTED,
                null, "test");
    }

    /**
     * Method test getPlaybackStopStatus.
     */
    @Test
    public void test_getPlaybackStopStatus() {
        mBtServiceManager.getPlaybackStopStatus();
    }

    /**
     * Method test getCurrentAlbumArt.
     */
    @Test
    public void test_getCurrentAlbumArt() {
        mBtServiceManager.getCurrentAlbumArt();
    }

    /**
     * Method test getIndexingStatus.
     */
    @Test
    public void test_getIndexingStatus_case1() {
        mBtServiceManager.getIndexingStatus();
    }

    /**
     * Method test onDestroy.
     */
    @Test
    public void test_onDestroy() {
        mBtServiceManager.onDestroy();
    }

    /**
     * Method test subscribeBaseCategory.
     */
    @Test
    public void test_subscribeBaseCategory() throws Exception {
        Whitebox.setInternalState(mBtServiceManager, "mExitBrowse", true);
        when(mMediaItem.isBrowsable())
                .thenReturn(false);
        Whitebox.invokeMethod(mBtServiceManager, "subscribeBaseCategory", mMediaItem);
    }

    /**
     * Method test notifyNoBrowseitemsFound.
     */
    @Test
    public void test_notifyNoBrowseitemsFound() throws Exception {
        Whitebox.setInternalState(mBtServiceManager, "mExitBrowse", false);
        Whitebox.setInternalState(mBtServiceManager, "mIsResubscribeList", true);
        Whitebox.setInternalState(mBtServiceManager, "mIsNowPlaying", false);
        Whitebox.setInternalState(mBtServiceManager, "mIsSearch", false);
        Whitebox.invokeMethod(mBtServiceManager, "notifyNoBrowseitemsFound", false);
        Whitebox.setInternalState(mBtServiceManager, "mIsSearch", true);
        Whitebox.invokeMethod(mBtServiceManager, "notifyNoBrowseitemsFound", false);
        Whitebox.setInternalState(mBtServiceManager, "mExitBrowse", true);
        Whitebox.invokeMethod(mBtServiceManager, "notifyNoBrowseitemsFound", true);
    }

    /**
     * Method test jumpToPosition.
     */
    @Test
    public void test_jumpToPosition() {
        mBtServiceManager.jumpToPosition(100);
    }

    /**
     * Method test fastForward.
     */
    @Test
    public void test_fastForward() throws Exception {
        Whitebox.invokeMethod(mBtServiceManager, "fastForward", false);
    }

    /**
     * Method test checkAndNotifyBrowseItem.
     */
    @Test
    public void test_checkAndNotifyBrowseItem() throws Exception {
        List<BrowseItem> browseItem = new ArrayList<>();
        Whitebox.setInternalState(mBtServiceManager, "mSubscribedParentId", "test");
        Whitebox.setInternalState(mBtServiceManager, "mReceivedParentId", "test");
        Whitebox.setInternalState(mBtServiceManager, "mExitBrowse", false);
        Whitebox.setInternalState(mBtServiceManager, "mIsNowPlaying", false);
        Whitebox.invokeMethod(mBtServiceManager, "checkAndNotifyBrowseItem", browseItem);
        Whitebox.invokeMethod(mBtServiceManager, "checkAndNotifyBrowseItem", browseItem);
        Whitebox.setInternalState(mBtServiceManager, "mIsNowPlaying", true);
        Whitebox.invokeMethod(mBtServiceManager, "checkAndNotifyBrowseItem", browseItem);
        Whitebox.setInternalState(mBtServiceManager, "mExitBrowse", true);
        Whitebox.invokeMethod(mBtServiceManager, "checkAndNotifyBrowseItem", browseItem);
        Whitebox.setInternalState(mBtServiceManager, "mSubscribedParentId", (Object) null);
        Whitebox.invokeMethod(mBtServiceManager, "checkAndNotifyBrowseItem", browseItem);
        Whitebox.setInternalState(mBtServiceManager, "mReceivedParentId", (Object) null);
        Whitebox.invokeMethod(mBtServiceManager, "checkAndNotifyBrowseItem", browseItem);
    }

    /**
     * @brief Method for testing getCurrentTrackInfo.
     */
    @Test
    public void test_getCurrentTrackInfo() {
        try {
            setReflectPrivateField("mBtServiceListener").set(mBtServiceManager, mBtServiceListener);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        mBtServiceManager.getCurrentTrackData();
    }

    /**
     * @brief Method for testing getConnectionStatus.
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getConnectionStatus() throws NoSuchFieldException,
            IllegalAccessException, RemoteException {
        setReflectPrivateField("mDeviceManagerService").set(mBtServiceManager, mDeviceManagerService);
        mBtServiceManager.getConnectionStatus();
        ArrayList<DeviceData> deviceDatas = new ArrayList<>();
        DeviceData deviceData = mock(DeviceData.class);
        deviceDatas.add(deviceData);
        when(mDeviceManagerService.getConnectedDeviceList(anyInt()))
                .thenReturn(deviceDatas);
        mBtServiceManager.getConnectionStatus();
        when(mDeviceManagerService.getConnectedDeviceList(PROFILE_AVRCP))
                .thenReturn(null);
        mBtServiceManager.getConnectionStatus();
        when(mDeviceManagerService.getConnectedDeviceList(PROFILE_A2DP))
                .thenReturn(null);
        mBtServiceManager.getConnectionStatus();
        deviceDatas.clear();
        when(mDeviceManagerService.getConnectedDeviceList(anyInt()))
                .thenReturn(deviceDatas);
        mBtServiceManager.getConnectionStatus();
        Whitebox.setInternalState(mBtServiceManager, "mDeviceManagerService", (Object) null);
        mBtServiceManager.getConnectionStatus();
    }

    /**
     * @brief Method for testing getIndexingStatus.
     */
    @Test
    public void test_getIndexingStatus() throws Exception {
        BtServiceManager btServiceManager = mock(BtServiceManager.class);
        Mockito.when(btServiceManager.getIndexingStatus()).thenReturn(mMediaIndexingStatus);
        assertEquals(mMediaIndexingStatus, btServiceManager.getIndexingStatus());
    }

    /**
     * @brief Method for testing getPlayStatus.
     */
    @Test
    public void test_getPlayStatus() {
        mBtServiceManager.getPlayStatus();
    }

    /**
     * @brief Method for testing getErrorStatus.
     */
    @Test
    public void test_getErrorStatus() {
        when(mBtServiceManager.getErrorStatus()).thenReturn(Constants.ErrorStatus.NO_ERROR);
        int errorStatus = mBtServiceManager.getErrorStatus();
        assertEquals(Constants.ErrorStatus.NO_ERROR, errorStatus);
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mBtServiceManager = null;
    }

    /**
     * @brief Method for testing get search item size
     */
    @Test
    public void test_getSearchItemSize() {
        int size = mBtServiceManager.getSearchItemSize(mSearchString, Constants.BrowseCategory.BROWSE_DEFAULT);
        assertEquals(size, Constants.DEFAULT_INT_VALUE_ZERO);
    }

    /**
     * @brief Method for testing handle custom action result
     */
    @Test
    public void test_handleActionCustomActionResult() {
        mIntent.putExtra(Constants.A2dpActionCommands.EXTRA_CUSTOM_ACTION,
                Constants.A2dpActionCommands.CUSTOM_ACTION_SEARCH);
        mIntent.putExtra(Constants.A2dpActionCommands.EXTRA_CUSTOM_ACTION_RESULT, Constants.DEFAULT_INT_VALUE_ZERO);
        mIntent.getIntExtra(Constants.A2dpActionCommands.EXTRA_NUM_OF_ITEMS, Constants.DEFAULT_INT_VALUE_ONE);
        Mockito.when(mIntent.getStringExtra(Constants.A2dpActionCommands.EXTRA_CUSTOM_ACTION))
                .thenReturn(Constants.A2dpActionCommands.CUSTOM_ACTION_SEARCH);
        Mockito.when(mIntent.getIntExtra(Constants.A2dpActionCommands.EXTRA_CUSTOM_ACTION_RESULT,
                Constants.DEFAULT_INT_VALUE_ZERO)).thenReturn(Constants.DEFAULT_INT_VALUE_ZERO);
        Mockito.when(mIntent.getIntExtra(Constants.A2dpActionCommands.EXTRA_NUM_OF_ITEMS,
                Constants.DEFAULT_INT_VALUE_ZERO)).thenReturn(Constants.DEFAULT_INT_VALUE_ONE);
        Mockito.when(mMediaBrowser.isConnected()).thenReturn(true);
        when(mIntent.getIntExtra(Constants.A2dpActionCommands.EXTRA_CUSTOM_ACTION_RESULT,
                Constants.DEFAULT_INT_VALUE_ZERO)).thenReturn(0);
        when(mIntent.getStringExtra(Constants.A2dpActionCommands.EXTRA_CUSTOM_ACTION))
                .thenReturn(Constants.A2dpActionCommands.CUSTOM_ACTION_SEARCH);
        Mockito.when(mMediaBrowser.getRoot()).thenReturn(mRootParentId);
        mSubscribedParentId = mRootParentId;
        mBtServiceManager.handleActionCustomActionResult(mIntent);
        when(mIntent.getIntExtra(Constants.A2dpActionCommands.EXTRA_CUSTOM_ACTION_RESULT,
                Constants.DEFAULT_INT_VALUE_ZERO)).thenReturn(1);
        mBtServiceManager.handleActionCustomActionResult(mIntent);
        when(mIntent.getIntExtra(Constants.A2dpActionCommands.EXTRA_CUSTOM_ACTION_RESULT,
                Constants.DEFAULT_INT_VALUE_ZERO)).thenReturn(0);
        when(mIntent.getStringExtra(Constants.A2dpActionCommands.EXTRA_CUSTOM_ACTION))
                .thenReturn("");
        mBtServiceManager.handleActionCustomActionResult(mIntent);
    }

    /**
     * @brief Method for testing process browse list size.
     * @throws Exception : Handles unhandled exception
     */
    @Test
    public void test_processBrowseList_Size() throws Exception {
        String methodName = "processBrowseList";
        String defaultBrowseName = "mDefaultBrowse";
        boolean mDefaultBrowse;
        mDefaultBrowse = true;
        MediaBrowserCompat.MediaItem mediaItem = mock(MediaBrowserCompat.MediaItem.class);
        List<MediaBrowserCompat.MediaItem> btBrowseList = new ArrayList<>();
        btBrowseList.add(mediaItem);
        setReflectPrivateField(defaultBrowseName).set(mBtServiceManager, mDefaultBrowse);
        setReflectPrivateMethod(methodName, String.class, List.class)
                .invoke(mBtServiceManager, mReceivedParentId, btBrowseList);
    }

    /**
     * @brief Method for testing fetch available base folder for with one item
     * @throws Exception : Handles unhandled exception
     */
    @Test
    public void test_fetchAvailableBaseFolder_Size_One() throws Exception {
        String methodName = "fetchAvailableBaseFolder";
        String mediaId = "mediaId";
        Mockito.when(mMediaItem.getMediaId()).thenReturn(mediaId);
        Mockito.when(mMediaBrowser.isConnected()).thenReturn(true);
        Mockito.when(mMediaItem.isBrowsable()).thenReturn(true);
        List<MediaBrowserCompat.MediaItem> btBrowseList = new ArrayList<>();
        btBrowseList.add(mMediaItem);
        setReflectPrivateMethod(methodName, String.class, List.class)
                .invoke(mBtServiceManager, mReceivedParentId, btBrowseList);
    }

    /**
     * @brief Method for testing fetch available base folder for with two items
     * @throws Exception : Handles unhandled exception
     */
    @Test
    public void test_fetchAvailableBaseFolder_Size_Two() throws Exception {
        String fieldName = "mIsNowPlaying";
        setReflectPrivateField(fieldName).set(mBtServiceManager, false);
        String methodName = "fetchAvailableBaseFolder";
        String mediaId = "mediaId";
        int callbackDelay = 500;
        Mockito.when(mMediaItem.getMediaId()).thenReturn(mediaId);
        List<MediaBrowserCompat.MediaItem> btBrowseList = new ArrayList<>();
        btBrowseList.add(mMediaItem);
        btBrowseList.add(mMediaItem);
        setReflectPrivateField(mHandlerName).set(mBtServiceManager, mHandler);
        setReflectPrivateField(mBrowseListReceivedHandlerName).set(mBtServiceManager, mHandler);
        setReflectPrivateField(mBrowseRunnableName).set(mBtServiceManager, mBrowseRunnable);
        setReflectPrivateMethod(methodName, String.class, List.class)
                .invoke(mBtServiceManager, mReceivedParentId, btBrowseList);
    }

    /**
     * @brief Method for testing fetch available base folder for more than three items
     * @throws Exception : Handles unhandled exception
     */
    @Test
    public void test_fetchAvailableBaseFolder_Greater_Than_Three() throws Exception {
        String fieldName = "mIsNowPlaying";
        setReflectPrivateField(fieldName).set(mBtServiceManager, false);
        setReflectPrivateField("mCategoryBrowse").set(mBtServiceManager, false);
        setReflectPrivateField("mBrowseListSize").set(mBtServiceManager, Constants.DEFAULT_INT_VALUE_ONE);
        String methodName = "fetchAvailableBaseFolder";
        String mediaId = "mediaId";
        int callbackDelay = 500;
        Mockito.when(mMediaItem.getMediaId()).thenReturn(mediaId);
        List<MediaBrowserCompat.MediaItem> btBrowseList = new ArrayList<>();
        btBrowseList.add(mMediaItem);
        btBrowseList.add(mMediaItem);
        btBrowseList.add(mMediaItem);
        btBrowseList.add(mMediaItem);
        setReflectPrivateField(mHandlerName).set(mBtServiceManager, mHandler);
        setReflectPrivateField(mBrowseRunnableName).set(mBtServiceManager, mBrowseRunnable);
        setReflectPrivateField(mBrowseListReceivedHandlerName).set(mBtServiceManager, mHandler);
        setReflectPrivateMethod(methodName, String.class, List.class)
                .invoke(mBtServiceManager, mReceivedParentId, btBrowseList);
    }

    /**
     * @brief Method for testing fetch category items for resubscribe
     * @throws Exception : Handles unhandled exception
     */
    @Test
    public void test_fetchCategoryItems_resubscribe() throws Exception {
        String fieldName = "mIsNowPlaying";
        setReflectPrivateField(fieldName).set(mBtServiceManager, false);
        setReflectPrivateField("mCategoryBrowse").set(mBtServiceManager, false);
        setReflectPrivateField("mBrowseListSize").set(mBtServiceManager, Constants.DEFAULT_INT_VALUE_ONE);
        setReflectPrivateField("mIsResubscribeList").set(mBtServiceManager, Constants.CONST_TRUE);
        String methodName = "fetchCategoryItems";
        String mediaId = "mediaId";
        Mockito.when(mMediaItem.getMediaId()).thenReturn(mediaId);
        MediaDescriptionCompat compat = mock(MediaDescriptionCompat.class);
        when(mMediaItem.getDescription()).thenReturn(compat);
        when(compat.getTitle()).thenReturn("test");
        List<MediaBrowserCompat.MediaItem> btBrowseList = new ArrayList<>();
        btBrowseList.add(mMediaItem);
        btBrowseList.add(mMediaItem);
        btBrowseList.add(mMediaItem);
        btBrowseList.add(mMediaItem);
        setReflectPrivateField(mHandlerName).set(mBtServiceManager, mHandler);
        setReflectPrivateField(mBrowseRunnableName).set(mBtServiceManager, mBrowseRunnable);
        setReflectPrivateField(mBrowseListReceivedHandlerName).set(mBtServiceManager, mHandler);
        setReflectPrivateMethod(methodName, List.class)
                .invoke(mBtServiceManager, btBrowseList);
    }

    /**
     * @brief Method for testing fetch category items for resubscribe item not found
     * @throws Exception : Handles unhandled exception
     */
    @Test
    public void test_fetchCategoryItems_resubscribe_item_not_found() throws Exception {
        String fieldName = "mIsNowPlaying";
        setReflectPrivateField(fieldName).set(mBtServiceManager, false);
        setReflectPrivateField("mCategoryBrowse").set(mBtServiceManager, false);
        setReflectPrivateField("mBrowseListSize").set(mBtServiceManager, Constants.DEFAULT_INT_VALUE_ONE);
        setReflectPrivateField("mIsResubscribeList").set(mBtServiceManager, Constants.CONST_TRUE);
        setReflectPrivateField(mBtBrowseLanguageSupportName).set(mBtServiceManager, mBtBrowseLanguageSupport);
        setReflectPrivateField("mBtServiceNotification").set(mBtServiceManager, mBtServiceNotification);
        String methodName = "fetchCategoryItems";
        String mediaId = "mediaId";
        Mockito.when(mMediaItem.getMediaId()).thenReturn(mediaId);
        List<MediaBrowserCompat.MediaItem> btBrowseList = new ArrayList<>();
        setReflectPrivateField(mHandlerName).set(mBtServiceManager, mHandler);
        setReflectPrivateField(mBrowseRunnableName).set(mBtServiceManager, mBrowseRunnable);
        setReflectPrivateField(mBrowseListReceivedHandlerName).set(mBtServiceManager, mHandler);
        setReflectPrivateMethod(methodName, List.class)
                .invoke(mBtServiceManager, btBrowseList);
        mBtServiceNotification.notifyLoadInitialBrowseScreen();
        Mockito.verify(mBtServiceNotification, atLeastOnce()).notifyLoadInitialBrowseScreen();
    }

    /**
     * @brief Method for testing fetch category items for resubscribe item found
     * @throws Exception : Handles unhandled exception
     */
    @Test
    public void test_fetchCategoryItems_resubscribe_item_found() throws Exception {
        String fieldName = "mIsNowPlaying";
        setReflectPrivateField(fieldName).set(mBtServiceManager, false);
        setReflectPrivateField("mCategoryBrowse").set(mBtServiceManager, false);
        setReflectPrivateField("mBrowseListSize").set(mBtServiceManager, Constants.DEFAULT_INT_VALUE_ONE);
        setReflectPrivateField("mIsResubscribeList").set(mBtServiceManager, Constants.CONST_TRUE);
        setReflectPrivateField("mSelectedItemPosition").set(mBtServiceManager, Constants.DEFAULT_INT_VALUE_ONE);
        setReflectPrivateField(mBtBrowseLanguageSupportName).set(mBtServiceManager, mBtBrowseLanguageSupport);
        setReflectPrivateField("mBtServiceNotification").set(mBtServiceManager, mBtServiceNotification);
        setReflectPrivateField("mBrowseTimeoutHandler").set(mBtServiceManager, mHandler);
        setReflectPrivateField("mBrowseTimeoutRunnable").set(mBtServiceManager, mBrowseRunnable);
        String methodName = "fetchCategoryItems";
        String mediaId = "mediaId";
        Mockito.when(mMediaItem.getMediaId()).thenReturn(mediaId);
        Mockito.when(mMediaItem.getDescription()).thenReturn(mMediaDescription);
        List<MediaBrowserCompat.MediaItem> btBrowseList = new ArrayList<>();
        btBrowseList.add(mMediaItem);
        btBrowseList.add(mMediaItem);
        btBrowseList.add(mMediaItem);
        btBrowseList.add(mMediaItem);
        setReflectPrivateField(mHandlerName).set(mBtServiceManager, mHandler);
        setReflectPrivateField(mBrowseRunnableName).set(mBtServiceManager, mBrowseRunnable);
        setReflectPrivateField(mBrowseListReceivedHandlerName).set(mBtServiceManager, mHandler);
        setReflectPrivateMethod(methodName, List.class)
                .invoke(mBtServiceManager, btBrowseList);
    }


    /**
     * @brief Method for testing fetch available base folder for with two items with search
     * @throws Exception : Handles unhandled exception
     */
    @Test
    public void test_fetchAvailableBaseFolder_Size_Two_Withsearch() throws Exception {
        String methodName = "fetchAvailableBaseFolder";
        String fieldName = "mIsSearch";
        String mediaId = "SEARCHmediaId";
        Mockito.when(mMediaItem.getMediaId()).thenReturn(mediaId);
        Mockito.when(mMediaBrowser.isConnected()).thenReturn(true);
        Mockito.when(mMediaItem.isBrowsable()).thenReturn(true);
        List<MediaBrowserCompat.MediaItem> btBrowseList = new ArrayList<>();
        btBrowseList.add(mMediaItem);
        btBrowseList.add(mMediaItem);
        setReflectPrivateField(fieldName).set(mBtServiceManager, true);
        setReflectPrivateMethod(methodName, String.class, List.class)
                .invoke(mBtServiceManager, mReceivedParentId, btBrowseList);
    }

    /**
     * @brief Method for testing fetch available base folder for more than three items with search
     * @throws Exception : Handles unhandled exception
     */
    @Test
    public void test_fetchAvailableBaseFolder_Greater_Than_Three_Withsearch() throws Exception {
        String methodName = "fetchAvailableBaseFolder";
        String fieldName = "mIsSearch";
        String mediaId = "SEARCHmediaId";
        Mockito.when(mMediaItem.getMediaId()).thenReturn(mediaId);
        Mockito.when(mMediaBrowser.isConnected()).thenReturn(true);
        Mockito.when(mMediaItem.isBrowsable()).thenReturn(true);
        List<MediaBrowserCompat.MediaItem> btBrowseList = new ArrayList<>();
        btBrowseList.add(mMediaItem);
        btBrowseList.add(mMediaItem);
        btBrowseList.add(mMediaItem);
        btBrowseList.add(mMediaItem);
        setReflectPrivateField(fieldName).set(mBtServiceManager, true);
        setReflectPrivateMethod(methodName, String.class, List.class)
                .invoke(mBtServiceManager, mReceivedParentId, btBrowseList);
    }

    /**
     * @brief Method for testing fetch available base folder for with two items with now playing
     * @throws Exception : Handles unhandled exception
     */
    @Test
    public void test_fetchAvailableBaseFolder_Size_Two_With_Nowplaying() throws Exception {
        String methodName = "fetchAvailableBaseFolder";
        String fieldName = "mIsNowPlaying";
        String mediaId = "NOW_PLAYINGmediaId";
        Mockito.when(mMediaItem.getMediaId()).thenReturn(mediaId);
        Mockito.when(mMediaBrowser.isConnected()).thenReturn(true);
        Mockito.when(mMediaItem.isBrowsable()).thenReturn(true);
        List<MediaBrowserCompat.MediaItem> btBrowseList = new ArrayList<>();
        btBrowseList.add(mMediaItem);
        btBrowseList.add(mMediaItem);
        setReflectPrivateField(fieldName).set(mBtServiceManager, true);
        setReflectPrivateMethod(methodName, String.class, List.class)
                .invoke(mBtServiceManager, mReceivedParentId, btBrowseList);
    }

    /**
     * @brief Method for testing fetch available base folder for more than three items with now playing
     * @throws Exception : Handles unhandled exception
     */
    @Test
    public void test_fetchAvailableBaseFolder_Greater_Than_Three_Nowplaying() throws Exception {
        String methodName = "fetchAvailableBaseFolder";
        String fieldName = "mIsNowPlaying";
        String mediaId = "NOW_PLAYINGmediaId";
        Mockito.when(mMediaItem.getMediaId()).thenReturn(mediaId);
        Mockito.when(mMediaBrowser.isConnected()).thenReturn(true);
        Mockito.when(mMediaItem.isBrowsable()).thenReturn(true);
        List<MediaBrowserCompat.MediaItem> btBrowseList = new ArrayList<>();
        btBrowseList.add(mMediaItem);
        btBrowseList.add(mMediaItem);
        btBrowseList.add(mMediaItem);
        btBrowseList.add(mMediaItem);
        setReflectPrivateField(fieldName).set(mBtServiceManager, true);
        setReflectPrivateMethod(methodName, String.class, List.class)
                .invoke(mBtServiceManager, mReceivedParentId, btBrowseList);
    }

    /**
     * @brief Method for testing getCurrentTrackListItems
     * @throws NoSuchFieldException   : Handles NoSuchFieldException
     * @throws IllegalAccessException : Handles IllegalAccessException
     */
    @Test
    public void getCurrentTrackListItems() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField(mBtBrowseLanguageSupportName).set(mBtServiceManager, mBtBrowseLanguageSupport);
        Mockito.when(mMediaBrowser.isConnected()).thenReturn(true);
        mBtServiceManager.getCurrentTrackListItems(Constants.DEFAULT_INT_VALUE_ZERO, Constants.DEFAULT_INT_VALUE_ZERO);
    }

    /**
     * @brief Method for testing set browse base folder.
     * @throws Exception : Handles unhandled exception
     */
    @Test
    public void test_setBrowseBaseFolder() throws Exception {
        String mediaId = "mediaId";
        String methodName = "setBrowseBaseFolder";
        String fieldName = "mSelectedCategoryName";
        String categoryName = "Artists";
        setReflectPrivateField(mBtBrowseLanguageSupportName).set(mBtServiceManager, mBtBrowseLanguageSupport);
        setReflectPrivateField(fieldName).set(mBtServiceManager, categoryName);
        Mockito.when(mMediaItem.getMediaId()).thenReturn(mediaId);
        Mockito.when(mMediaBrowser.isConnected()).thenReturn(true);
        Mockito.when(mMediaItem.isBrowsable()).thenReturn(true);
        ArrayList<MediaBrowserCompat.MediaItem> btBrowseArrayList = new ArrayList<>();
        btBrowseArrayList.add(mMediaItem);
        List<MediaBrowserCompat.MediaItem> btBrowseList = new ArrayList<>();
        btBrowseList.add(mMediaItem);
        Mockito.when(mBtBrowseLanguageSupport.filterBrowseList(btBrowseList, categoryName))
                .thenReturn(btBrowseArrayList);
        setReflectPrivateMethod(methodName, List.class).invoke(mBtServiceManager, btBrowseList);
    }

    /**
     * @brief Method for testing fetch available base category.
     * @throws Exception : Handles unhandled exception
     */
    @Test
    public void test_fetchAvailableBaseCategory() throws Exception {
        String mediaId = "mediaId";
        String methodName = "fetchAvailableBaseCategory";
        setReflectPrivateField(mBtBrowseLanguageSupportName).set(mBtServiceManager, mBtBrowseLanguageSupport);
        Mockito.when(mMediaItem.getMediaId()).thenReturn(mediaId);
        Mockito.when(mMediaBrowser.isConnected()).thenReturn(true);
        Mockito.when(mMediaItem.isBrowsable()).thenReturn(true);
        Mockito.when(mMediaItem.getDescription()).thenReturn(mMediaDescription);
        Mockito.when(mMediaDescription.getTitle()).thenReturn(null);
        List<MediaBrowserCompat.MediaItem> btBrowseList = new ArrayList<>();
        btBrowseList.add(mMediaItem);
        setReflectPrivateMethod(methodName, List.class).invoke(mBtServiceManager, btBrowseList);
    }

    /**
     * @brief Method for testing fetch available base category with found
     * @throws Exception : Handles unhandled exception
     */
    @Test
    public void test_fetchAvailableBaseCategory_category_Found() throws Exception {
        String mediaId = "mediaId";
        String fieldName = "mCategoryFound";
        String methodName = "fetchAvailableBaseCategory";
        setReflectPrivateField(mBtBrowseLanguageSupportName).set(mBtServiceManager, mBtBrowseLanguageSupport);
        setReflectPrivateField(fieldName).set(mBtServiceManager, true);
        Mockito.when(mMediaItem.getMediaId()).thenReturn(mediaId);
        Mockito.when(mMediaBrowser.isConnected()).thenReturn(true);
        Mockito.when(mMediaItem.isBrowsable()).thenReturn(true);
        Mockito.when(mMediaItem.getDescription()).thenReturn(mMediaDescription);
        Mockito.when(mMediaDescription.getTitle()).thenReturn(null);
        List<MediaBrowserCompat.MediaItem> btBrowseList = new ArrayList<>();
        btBrowseList.add(mMediaItem);
        setReflectPrivateMethod(methodName, List.class).invoke(mBtServiceManager, btBrowseList);
    }

    /**
     * @brief Method for testing category item found for category
     * @throws Exception : Handles unhandled exception
     */
    @Test
    public void test_checkItemFound_Category() throws Exception {
        String methodName = "checkItemFound";
        String fieldName = "mSelectedCategoryName";
        String titleName = "Title";
        String mSelectedCategory = "Artists";
        setReflectPrivateField(fieldName).set(mBtServiceManager, mSelectedCategory);
        setReflectPrivateField(mBtBrowseLanguageSupportName).set(mBtServiceManager, mBtBrowseLanguageSupport);
        Mockito.when(mMediaItem.isBrowsable()).thenReturn(true);
        Mockito.when(mMediaItem.getDescription()).thenReturn(mMediaDescription);
        Mockito.when(mMediaDescription.getTitle()).thenReturn(titleName);
        List<MediaBrowserCompat.MediaItem> btBrowseList = new ArrayList<>();
        btBrowseList.add(mMediaItem);
        setReflectPrivateMethod(methodName, List.class, int.class).invoke(mBtServiceManager,
                btBrowseList, Constants.BtBrowseLevel.BROWSE_BT_CATEGORY);
    }

    /**
     * @brief Method for testing category item found for app.
     * @throws Exception : Handles unhandled exception
     */
    @Test
    public void test_checkItemFound_APP() throws Exception {
        String methodName = "checkItemFound";
        String fieldName = "mSelectedCategoryName";
        String titleName = "Title";
        String mSelectedCategory = "Artists";
        setReflectPrivateField(fieldName).set(mBtServiceManager, mSelectedCategory);
        setReflectPrivateField(mBtBrowseLanguageSupportName).set(mBtServiceManager, mBtBrowseLanguageSupport);
        Mockito.when(mMediaItem.isBrowsable()).thenReturn(true);
        Mockito.when(mMediaItem.getDescription()).thenReturn(mMediaDescription);
        Mockito.when(mMediaDescription.getTitle()).thenReturn(titleName);
        List<MediaBrowserCompat.MediaItem> btBrowseList = new ArrayList<>();
        btBrowseList.add(mMediaItem);
        setReflectPrivateMethod(methodName, List.class, int.class).invoke(mBtServiceManager,
                btBrowseList, Constants.BtBrowseLevel.BROWSE_APP);
    }

    /**
     * @brief Method for testing exit list.
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_exitList() throws NoSuchFieldException,
            IllegalAccessException {
        String mediaId1 = "mediaId1";
        String mediaId2 = "mediaId2";
        mBackStackId = new ArrayList<>();
        mBackStackId.add(mediaId1);
        mBackStackId.add(mediaId2);
        setReflectPrivateField("mBackwardBrowseCount").set(mBtServiceManager, Constants.DEFAULT_INT_VALUE_ZERO);
        setReflectPrivateField(mBackStackIdName).set(mBtServiceManager, mBackStackId);
        Mockito.when(mMediaBrowser.isConnected()).thenReturn(true);
        mBtServiceManager.exitList();
    }

    /**
     * @brief Method for testing init.
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_exitBrowse() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField(mBtBrowseLanguageSupportName).set(mBtServiceManager, mBtBrowseLanguageSupport);
        Mockito.when(mMediaBrowser.isConnected()).thenReturn(true);
        Whitebox.setInternalState(mBtServiceManager, "mBrowseNoItemHandler", mHandler);
        mBtServiceManager.exitBrowse();
    }

    /**
     * @brief Method for testing showEmergencyCallActivePopup with media.
     * @throws Exception : handles exception
     */
    @Test
    public void test_showEmergencyCallActivePopup_with_media() throws Exception {
        setReflectPrivateField("mDeviceManagerService").set(mBtServiceManager, mDeviceManagerService);
        mBtServiceManager.showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
        Mockito.verify(mDeviceManagerService, atLeastOnce()).showFunctionNotAvailablePopup(Constants.ECallModuleType.MEDIA);
        doThrow(new RemoteException("Test"))
                .when(mDeviceManagerService).showFunctionNotAvailablePopup(anyInt());
        mBtServiceManager.showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
    }

    /**
     * @brief Method for testing showEmergencyCallActivePopup with other source.
     * @throws Exception : handles exception
     */
    @Test
    public void test_showEmergencyCallActivePopup_with_othe_source() throws Exception {
        setReflectPrivateField("mDeviceManagerService").set(mBtServiceManager, mDeviceManagerService);
        mBtServiceManager.showEmergencyCallActivePopup(Constants.ECallModuleType.PHONE_WIDGET);
        verifyZeroInteractions(mDeviceManagerService);
    }

    /**
     * @brief Method for testing get emergency call status.
     * @throws Exception : handles exception
     */
    @Test
    public void test_getEmergencyCallStatus() throws Exception {
        setReflectPrivateField("mDeviceManagerService").set(mBtServiceManager, mDeviceManagerService);
        mBtServiceManager.getEmergencyCallStatus();
        Mockito.verify(mDeviceManagerService, atLeastOnce()).getECallStatus();
        Whitebox.setInternalState(mBtServiceManager, "mDeviceManagerService", (Object) null);
        mBtServiceManager.getEmergencyCallStatus();
        setReflectPrivateField("mDeviceManagerService").set(mBtServiceManager, mDeviceManagerService);
        doThrow(new RemoteException("Test"))
                .when(mDeviceManagerService).getECallStatus();
        mBtServiceManager.getEmergencyCallStatus();

    }

    /**
     * @brief Method for testing bt paired device available.
     * @throws Exception : handles exception
     */
    @Test
    public void test_isBtPairedDeviceAvailable() throws Exception {
        setReflectPrivateField("mDeviceManagerService").set(mBtServiceManager, mDeviceManagerService);
        mBtServiceManager.isBtPairedDeviceAvailable();
        Mockito.verify(mDeviceManagerService, atLeastOnce()).getBtsaSupport();
        doThrow(new RemoteException())
                .when(mDeviceManagerService).getBtsaSupport();
        mBtServiceManager.isBtPairedDeviceAvailable();
        Whitebox.setInternalState(mBtServiceManager, "mDeviceManagerService", (Object) null);
        mBtServiceManager.isBtPairedDeviceAvailable();
    }

    /**
     * @brief Method for testing search.
     * @throws Exception : Handles unhandled exception
     */
    @Test
    public void test_search() throws Exception {
        String methodName = "search";
        mBtServiceManager.getSearchItemSize(mSearchString, Constants.BrowseCategory.BROWSE_DEFAULT);
        Mockito.when(mMediaController.getTransportControls()).thenReturn(mTransportControls);
        setReflectPrivateField(mMediaControllerName).set(mBtServiceManager, mMediaController);
        setReflectPrivateMethod(methodName).invoke(mBtServiceManager);
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable : name of the declared variable
     * @return Field : object of the reflection field
     * @throws NoSuchFieldException : Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mBtServiceManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Method for reflection of private method with parameter
     * @param name           : Name of method to be used reflection
     * @param parameterTypes : Types of parameter in the method
     * @return Method : reflection of the method
     * @throws Exception : Handles unhandled exception
     */
    public Method setReflectPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mBtServiceManager.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method for reflection of getting Object
     */
    public Object getObject(String objectName) throws Exception {
        Field mMediaBrowserConnectionCallback = mBtServiceManager.getClass().getDeclaredField(objectName);
        mMediaBrowserConnectionCallback.setAccessible(true);
        Object obj = mMediaBrowserConnectionCallback.get(mBtServiceManager);
        return obj;
    }

    /**
     * @brief Method for reflection of private method with no params
     * @param name : Name of method to be used reflection
     * @return Method : reflection of the method
     * @throws Exception : Handles unhandled exception
     */
    public Method setReflectPrivateMethod_No_Param(String name) throws Exception {
        Method method = mBtServiceManager.getClass().getDeclaredMethod(name);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method for testing setShuffleStatus for on.
     */
    @Test
    public void test_setShuffleStatus_ON() throws Exception {
        int shuffleStatus = Constants.ShuffleStatus.SHUFFLE_ON;
        BluetoothAvrcpPlayerSettings setting = new BluetoothAvrcpPlayerSettings(
                BluetoothAvrcpPlayerSettings.SETTING_SHUFFLE);
        setting.addSettingValue(BluetoothAvrcpPlayerSettings.SETTING_SHUFFLE, shuffleStatus);
        PowerMockito.whenNew(BluetoothAvrcpPlayerSettings.class).withAnyArguments().thenReturn(setting);
        Whitebox.setInternalState(mBtServiceManager, "mMediaController", mMediaController);
        when(mMediaController.getTransportControls()).thenReturn(mTransportControls);
        mBtServiceManager.setShuffleStatus(shuffleStatus);
    }

    /**
     * @brief Method for testing setShuffleStatus for on.
     */
    @Test
    public void test_setShuffleStatus_controllerNull() throws Exception {
        int shuffleStatus = Constants.ShuffleStatus.SHUFFLE_ON;
        Whitebox.setInternalState(mBtServiceManager, "mMediaController", (Object) null);
        when(mMediaController.getTransportControls()).thenReturn(mTransportControls);
        mBtServiceManager.setShuffleStatus(shuffleStatus);
    }

    /**
     * @brief Method for testing setShuffleStatus for off.
     */
    @Test
    public void test_setShuffleStatus_OFF() throws Exception {
        int shuffleStatus = Constants.ShuffleStatus.SHUFFLE_OFF;
        BluetoothAvrcpPlayerSettings setting = new BluetoothAvrcpPlayerSettings(
                BluetoothAvrcpPlayerSettings.SETTING_SHUFFLE);
        setting.addSettingValue(BluetoothAvrcpPlayerSettings.SETTING_SHUFFLE, shuffleStatus);
        PowerMockito.whenNew(BluetoothAvrcpPlayerSettings.class).withAnyArguments().thenReturn(setting);
        mBtServiceManager.setShuffleStatus(shuffleStatus);

    }

    /**
     * @brief Method for testing getRepeatStatus not supported.
     */
    @Test
    public void test_getRepeatStatus_Not_supported() {
        int repeatStatus = Constants.RepeatStatus.NOT_SUPPORTED;
        Mockito.when(mMediaController.getRepeatMode()).thenReturn(repeatStatus);
        assertEquals(repeatStatus, mBtServiceManager.getRepeatStatus());
    }

    /**
     * @brief Method for testing getRepeatStatus not supported.
     */
    @Test
    public void test_getRepeatStatus_contollerNull() {
        int repeatStatus = Constants.RepeatStatus.NOT_SUPPORTED;
        Whitebox.setInternalState(mBtServiceManager, "mMediaController", (Object) null);
        Mockito.when(mMediaController.getRepeatMode()).thenReturn(repeatStatus);
        mBtServiceManager.getRepeatStatus();
    }

    /**
     * @brief Method for testing getRepeatStatus not supported.
     */
    @Test
    public void test_getActiveDeviceId() throws Exception {
        mBtServiceManager.getActiveDeviceId();
        Whitebox.setInternalState(mBtServiceManager, "mCategoryType",
                Constants.BrowseCategory.BROWSE_BTA_FOLDER);
        Whitebox.invokeMethod(mBtServiceManager, "setItemType", mMediaItem);
        Whitebox.setInternalState(mBtServiceManager, "mCategoryType",
                Constants.BrowseCategory.BROWSE_BTA_FOLDER);
        Whitebox.invokeMethod(mBtServiceManager, "setItemType", mMediaItem);
        Whitebox.setInternalState(mBtServiceManager, "mCategoryType",
                Constants.BrowseCategory.BROWSE_SONGS);
        Whitebox.invokeMethod(mBtServiceManager, "setItemType", mMediaItem);
    }

    /**
     * Method test launchDeviceManager.
     */
    @Test
    public void test_launchDeviceManager() throws RemoteException {
        mBtServiceManager.launchDeviceManager("test");
        doThrow(new RemoteException())
                .when(mDeviceManagerService).launchDeviceManager(anyString());
        mBtServiceManager.launchDeviceManager("test");
        Whitebox.setInternalState(mBtServiceManager, "mDeviceManagerService", (Object) null);
        mBtServiceManager.launchDeviceManager("test");
    }

    /**
     * Method test getBrowseSupportedStatus.
     */
    @Test
    public void test_getBrowseSupportedStatus() throws Exception {
        Whitebox.invokeMethod(mBtServiceManager, "getBrowseSupportedStatus");
    }

    /**
     * Method test verifyProfileConnection.
     */
    @Test(expected = NullPointerException.class)
    public void test_verifyProfileConnection() {
        ArrayList<DeviceData> btaDevices = new ArrayList<>();
        btaDevices.add(new DeviceData());
        Whitebox.setInternalState(mBtServiceManager, "mDeviceServiceEventListener",
                mock(DeviceMangerEventListener.class));
        mBtServiceManager.verifyProfileConnection(btaDevices, 0);
    }

    /**
     * Method test setItemType.
     */
    @Test
    public void test_setItemType() throws Exception {
        Whitebox.setInternalState(mBtServiceManager, "mCategoryType",
                Constants.BrowseCategory.BROWSE_BTA_FOLDER);
        Whitebox.invokeMethod(mBtServiceManager, "setItemType", mMediaItem);
        Whitebox.setInternalState(mBtServiceManager, "mCategoryType",
                Constants.BrowseCategory.BROWSE_BTA_FOLDER);
        Whitebox.invokeMethod(mBtServiceManager, "setItemType", mMediaItem);
        Whitebox.setInternalState(mBtServiceManager, "mCategoryType",
                Constants.BrowseCategory.BROWSE_SONGS);
        Whitebox.invokeMethod(mBtServiceManager, "setItemType", mMediaItem);
        when(mMediaItem.isBrowsable())
                .thenReturn(true);
        Whitebox.setInternalState(mBtServiceManager, "mCategoryType",
                Constants.BrowseCategory.BROWSE_BTA_FOLDER);
        Whitebox.invokeMethod(mBtServiceManager, "setItemType", mMediaItem);
        when(mMediaItem.isBrowsable())
                .thenReturn(false);
        Whitebox.invokeMethod(mBtServiceManager, "setItemType", mMediaItem);
        when(mMediaItem.isPlayable())
                .thenReturn(true);
        Whitebox.setInternalState(mBtServiceManager, "mCategoryType",
                Constants.BrowseCategory.BROWSE_GENRE);
        Whitebox.invokeMethod(mBtServiceManager, "setItemType", mMediaItem);
    }

    /**
     * @brief Method for testing getMappedBaseCagtegoryName.
     */
    @Test
    public void test_getMappedBaseCagtegoryName() throws Exception {
        Whitebox.invokeMethod(mBtServiceManager, "getMappedBaseCagtegoryName",
                Constants.BrowseCategory.BROWSE_ARTIST);
        Whitebox.invokeMethod(mBtServiceManager, "getMappedBaseCagtegoryName",
                Constants.BrowseCategory.BROWSE_ALBUM);
        Whitebox.invokeMethod(mBtServiceManager, "getMappedBaseCagtegoryName",
                Constants.BrowseCategory.BROWSE_GENRE);
        Whitebox.invokeMethod(mBtServiceManager, "getMappedBaseCagtegoryName",
                Constants.BrowseCategory.BROWSE_PLAYLIST);
        Whitebox.invokeMethod(mBtServiceManager, "getMappedBaseCagtegoryName",
                Constants.BrowseCategory.BROWSE_SONGS);
        Whitebox.invokeMethod(mBtServiceManager, "getMappedBaseCagtegoryName",
                Constants.BrowseCategory.BROWSE_BTA_FOLDER);
        Whitebox.invokeMethod(mBtServiceManager, "getMappedBaseCagtegoryName",
                Constants.BrowseCategory.BROWSE_AUDIOBOOK);
    }

    /**
     * @brief Method for testing getRepeatStatus for repeat all.
     */
    @Test
    public void test_getRepeatStatus_Repeat_All() {
        int repeatStatus = Constants.RepeatStatus.REPEAT_ALL;
        Whitebox.setInternalState(mBtServiceManager, "mMediaController", mMediaController);
        Mockito.when(mMediaController.getRepeatMode()).thenReturn(repeatStatus);
        assertEquals(repeatStatus, mBtServiceManager.getRepeatStatus());
    }

    /**
     * @brief Method for testing getRepeatStatus for repeat one.
     */
    @Test
    public void test_getRepeatStatus_Repeat_One() {
        int repeatStatus = Constants.RepeatStatus.REPEAT_ONE;
        Whitebox.setInternalState(mBtServiceManager, "mMediaController", mMediaController);
        Mockito.when(mMediaController.getRepeatMode()).thenReturn(repeatStatus);
        assertEquals(repeatStatus, mBtServiceManager.getRepeatStatus());
    }

    /**
     * @brief Method for testing getRepeatStatus for repeat off.
     */
    @Test
    public void test_getRepeatStatus_Repeat_Off() {
        int repeatStatus = Constants.RepeatStatus.REPEAT_OFF;
        Whitebox.setInternalState(mBtServiceManager, "mMediaController", mMediaController);
        Mockito.when(mMediaController.getRepeatMode()).thenReturn(repeatStatus);
        assertEquals(repeatStatus, mBtServiceManager.getRepeatStatus());
    }

    /**
     * @brief Method for testing getRepeatStatus for default.
     */
    @Test
    public void test_getRepeatStatus_Repeat_Default() {
        int repeatStatus = Constants.RepeatStatus.NOT_SUPPORTED;
        Whitebox.setInternalState(mBtServiceManager, "mMediaController", mMediaController);
        Mockito.when(mMediaController.getRepeatMode()).thenReturn(PlaybackStateCompat.REPEAT_MODE_INVALID);
        assertEquals(repeatStatus, mBtServiceManager.getRepeatStatus());
    }

    /**
     * @brief Method for testing setRepeatStatus with repeat one.
     */
    @Test
    public void test_setRepeatStatus_Repeat_One() throws Exception {
        int repeatStatus = Constants.RepeatStatus.REPEAT_ONE;
        int singleTrack = BluetoothAvrcpPlayerSettings.STATE_SINGLE_TRACK;
        BluetoothAvrcpPlayerSettings setting = new BluetoothAvrcpPlayerSettings(
                BluetoothAvrcpPlayerSettings.SETTING_REPEAT);
        setting.addSettingValue(BluetoothAvrcpPlayerSettings.SETTING_REPEAT, singleTrack);
        PowerMockito.whenNew(BluetoothAvrcpPlayerSettings.class).withAnyArguments().thenReturn(setting);
        mBtServiceManager.setRepeatStatus(repeatStatus);
    }

    /**
     * @brief Method for testing setRepeatStatus with repeat one.
     */
    @Test
    public void test_setRepeatStatus_controllerNull() throws Exception {
        Whitebox.setInternalState(mBtServiceManager, "mMediaController", (Object) null);
        int repeatStatus = Constants.RepeatStatus.REPEAT_ONE;
        mBtServiceManager.setRepeatStatus(repeatStatus);
    }

    /**
     * @brief Method for testing setRepeatStatus with repeat all.
     */
    @Test
    public void test_setRepeatStatus_Repeat_All() throws Exception {
        int repeatStatus = Constants.RepeatStatus.REPEAT_ALL;
        int singleTrack = BluetoothAvrcpPlayerSettings.STATE_ALL_TRACK;
        BluetoothAvrcpPlayerSettings setting = new BluetoothAvrcpPlayerSettings(
                BluetoothAvrcpPlayerSettings.SETTING_REPEAT);
        setting.addSettingValue(BluetoothAvrcpPlayerSettings.SETTING_REPEAT, singleTrack);
        PowerMockito.whenNew(BluetoothAvrcpPlayerSettings.class).withAnyArguments().thenReturn(setting);
        mBtServiceManager.setRepeatStatus(repeatStatus);

    }

    /**
     * @brief Method for testing setRepeatStatus with repeat off.
     */
    @Test
    public void test_setRepeatStatus_Repeat_Off() throws Exception {
        int repeatStatus = Constants.RepeatStatus.REPEAT_OFF;
        int singleTrack = BluetoothAvrcpPlayerSettings.STATE_OFF;
        BluetoothAvrcpPlayerSettings setting = new BluetoothAvrcpPlayerSettings(
                BluetoothAvrcpPlayerSettings.SETTING_REPEAT);
        setting.addSettingValue(BluetoothAvrcpPlayerSettings.SETTING_REPEAT, singleTrack);
        PowerMockito.whenNew(BluetoothAvrcpPlayerSettings.class).withAnyArguments().thenReturn(setting);
        mBtServiceManager.setRepeatStatus(repeatStatus);
    }

    /**
     * @brief Method for testing getShuffleStatus not supported.
     */
    @Test
    public void test_getShuffleStatus_Not_supported() {
        int shuffleStatus = Constants.ShuffleStatus.NOT_SUPPORTED;
        Mockito.when(mMediaController.getShuffleMode()).thenReturn(shuffleStatus);
        assertEquals(shuffleStatus, mBtServiceManager.getShuffleStatus());
    }

    /**
     * @brief Method for testing getShuffleStatus for shuffle on.
     */
    @Test
    public void test_getShuffleStatus_Shuffle_On() {
        int shuffleStatus = Constants.ShuffleStatus.SHUFFLE_ON;
        Whitebox.setInternalState(mBtServiceManager, "mMediaController", mMediaController);
        Mockito.when(mMediaController.getShuffleMode()).thenReturn(PlaybackStateCompat.SHUFFLE_MODE_ALL);
        assertEquals(shuffleStatus, mBtServiceManager.getShuffleStatus());
    }

    /**
     * @brief Method for testing getShuffleStatus for Shuffle off.
     */
    @Test
    public void test_getShuffleStatus_Shuffle_Off() {
        int shuffleStatus = Constants.ShuffleStatus.SHUFFLE_OFF;
        Mockito.when(mMediaController.getShuffleMode()).thenReturn(shuffleStatus);
        assertEquals(shuffleStatus, mBtServiceManager.getShuffleStatus());
    }

    /**
     * @brief Method for testing getShuffleStatus for Shuffle off.
     */
    @Test
    public void test_mediaControlsHandler_handleMessage() {
        Message message = new Message();
        message.what = 0;
        Whitebox.setInternalState(mBtServiceManager, "mSeekState", true);
        message.what = 0;
        Whitebox.setInternalState(mBtServiceManager, "mSeekState", false);
        mMediaControlsHandler.handleMessage(message);
        message.what = 1;
        Whitebox.setInternalState(mBtServiceManager, "mSeekState", true);
        mMediaControlsHandler.handleMessage(message);
        message.what = 1;
        Whitebox.setInternalState(mBtServiceManager, "mSeekState", false);
        mMediaControlsHandler.handleMessage(message);
    }

    /**
     * @brief Method for testing getShuffleStatus for Shuffle off.
     */
    @Test
    public void test_playStatusRunnable() {
        when(mMediaController.getPlaybackState())
                .thenReturn(new PlaybackStateCompat.Builder().build());
        Whitebox.setInternalState(mBtServiceManager, "mSeekState", false);
        mPlayStatusRunnable.run();
        Whitebox.setInternalState(mBtServiceManager, "mSeekState", true);
        mPlayStatusRunnable.run();
    }

    /**
     * @brief Method for testing getShuffleStatus for Shuffle off.
     */
    @Test
    public void test_browseTimeoutRunnable() {
        Whitebox.setInternalState(mBtServiceManager, "mBrowseTimeoutRunnable", mBrowseTimeoutRunnable);
        Whitebox.setInternalState(mBtServiceManager, "mBtServiceNotification", (Object) null);
        mBrowseTimeoutRunnable.run();
        Whitebox.setInternalState(mBtServiceManager, "mBtServiceNotification", mBtServiceNotification);
        mBrowseTimeoutRunnable.run();
    }

    /**
     * @brief Method for testing getShuffleStatus for Shuffle off.
     */
    @Test
    public void test_browseListReceivedRunnable() {
        mBrowseListReceivedRunnable.run();
        Whitebox.setInternalState(mBtServiceManager, "mReceivedParentId", "re");
        mBrowseListReceivedRunnable.run();
        Whitebox.setInternalState(mBtServiceManager, "mSubscribedParentId", "re");
        mBrowseListReceivedRunnable.run();
    }

    /**
     * @brief Method for testing getShuffleStatus for Shuffle off.
     */
    @Test
    public void test_initBtServiceCallBacks() {
        mBtServiceManager.initBtServiceCallBacks();
        Whitebox.setInternalState(mBtServiceManager, "mDeviceManagerService", (Object) null);
        Whitebox.setInternalState(mBtServiceManager, "mContext", mContext);
        mBtServiceManager.initBtServiceCallBacks();
    }

    /**
     * @brief Method for testing getShuffleStatus for Shuffle off.
     */
    @Test
    public void test_subscriptionBrowseCallback_onChildrenLoaded() {
        Whitebox.setInternalState(mBtServiceManager, "mSubscriptionBrowseCallback",
                mSubscriptionBrowseCallback1);
        MediaBrowserCompat.SubscriptionCallback callback = mSubscriptionBrowseCallback1;
        Whitebox.setInternalState(mBtServiceManager, "mForwardBrowseCount", 100);
        String parent = "parent";
        callback.onChildrenLoaded(parent, new ArrayList<MediaBrowserCompat.MediaItem>());
        Whitebox.setInternalState(mBtServiceManager, "mBackwardBrowseCount", 0);
        callback.onChildrenLoaded(parent, new ArrayList<MediaBrowserCompat.MediaItem>());
        Whitebox.setInternalState(mBtServiceManager, "mBackwardBrowseCount", 100);
        Whitebox.setInternalState(mBtServiceManager, "mForwardBrowseCount", 0);
        callback.onChildrenLoaded(parent, new ArrayList<MediaBrowserCompat.MediaItem>());
        Whitebox.setInternalState(mBtServiceManager, "mBackwardBrowseCount", 100);
        Whitebox.setInternalState(mBtServiceManager, "mForwardBrowseCount", 0);
        callback.onChildrenLoaded(parent, new ArrayList<MediaBrowserCompat.MediaItem>());
    }

    /**
     * Method test fetchCategoryItems.
     */
    @Test
    public void test_fetchCategoryItems() throws Exception {
        Whitebox.setInternalState(mBtServiceManager, "mExitBrowse", false);
        Whitebox.setInternalState(mBtServiceManager, "mCategoryBrowse", true);
        Whitebox.setInternalState(mBtServiceManager, "mCategoryFound", false);
        Whitebox.setInternalState(mBtServiceManager, "mIsSearch", false);
        Whitebox.setInternalState(mBtServiceManager, "mIsNowPlaying", false);
        Whitebox.setInternalState(mBtServiceManager, "mSelectedCategoryName", "test");
        List<MediaBrowserCompat.MediaItem> btBrowseList = new ArrayList<>();
        Whitebox.invokeMethod(mBtServiceManager, "fetchCategoryItems", btBrowseList);
        Whitebox.setInternalState(mBtServiceManager, "mExitBrowse", true);
        Whitebox.invokeMethod(mBtServiceManager, "fetchCategoryItems", btBrowseList);
    }

    /**
     * Method test handleBrowseList.
     */
    @Test
    public void test_handleBrowseList() throws Exception {
        List<MediaBrowserCompat.MediaItem> btBrowseList = new ArrayList<>();
        btBrowseList.add(mMediaItem);
        btBrowseList.add(mMediaItem);
        btBrowseList.add(mMediaItem);
        btBrowseList.add(mMediaItem);
        btBrowseList.add(mMediaItem);
        Whitebox.setInternalState(mBtServiceManager, "mIsSearch", false);
        Whitebox.setInternalState(mBtServiceManager, "mIsNowPlaying", false);
        Whitebox.invokeMethod(mBtServiceManager, "handleBrowseList", btBrowseList);
        btBrowseList.clear();
        btBrowseList.add(mMediaItem);
        Whitebox.invokeMethod(mBtServiceManager, "handleBrowseList", btBrowseList);
        btBrowseList.add(mMediaItem);
        btBrowseList.add(mMediaItem);
        btBrowseList.add(mMediaItem);
        btBrowseList.add(mMediaItem);
        Whitebox.setInternalState(mBtServiceManager, "mIsNowPlaying", true);
        Whitebox.invokeMethod(mBtServiceManager, "handleBrowseList", btBrowseList);
        Whitebox.setInternalState(mBtServiceManager, "mIsSearch", true);
        Whitebox.invokeMethod(mBtServiceManager, "handleBrowseList", btBrowseList);
    }

    /**
     * @brief Method for testing setActiveDeviceId method.
     */
    @Test
    public void test_setActiveDeviceId() {
        String test = "test";
        mBtServiceManager.setActiveDeviceId(test);
        Object deviceId = Whitebox.getInternalState(mBtServiceManager, "mActiveDeviceId");
        assertEquals(test,
                deviceId);
    }

    /**
     * @brief Method for testing iTbmDeviceManagerCallBacks method.
     */
    @Test
    public void test_iTbmDeviceManagerCallBacks() throws RemoteException {
        mITbmDeviceManagerCallBacks.notifyTbmCallStateChanged(0);
    }

    /**
     * @brief Method for testing serviceListener_connected method.
     */
    @Test
    public void test_serviceListener_connected() {
        mServiceListener.onServiceConnected(0, mock(BluetoothAvrcpController.class));
    }

    /**
     * @brief Method for testing serviceListener_disconnected method.
     */
    @Test
    public void test_serviceListener_disconnected() {
        mServiceListener.onServiceDisconnected(0);
        mServiceListener.onServiceDisconnected(0);
    }

    /**
     * @brief Method for testing connectMediaBrowser method.
     */
    @Test
    public void test_connectMediaBrowser() throws Exception {
        Whitebox.invokeMethod(mBtServiceManager, "connectMediaBrowser");
        mServiceListener.onServiceDisconnected(0);
        Whitebox.setInternalState(mBtServiceManager, "mContext", mContext);
        Whitebox.setInternalState(mBtServiceManager, "mMediaBrowserConnectionCallback", mMediaBrowserConnectionCallback);
        Whitebox.invokeMethod(mBtServiceManager, "connectMediaBrowser");
        mServiceListener.onServiceDisconnected(0);
        Whitebox.setInternalState(mBtServiceManager, "mMediaBrowser", (Object) null);
        Whitebox.invokeMethod(mBtServiceManager, "connectMediaBrowser");
    }

    /**
     * @brief Method for testing getCategoryListItems method.
     */
    @Test
    public void test_getCategoryListItems() throws Exception {
        Whitebox.setInternalState(mBtServiceManager, "mIsSearch", true);
        mBtServiceManager.getCategoryListItems(null);
    }

    /**
     * @brief Method for testing getBtBrowseListCompletionStatus method.
     */
    @Test
    public void test_getBtBrowseListCompletionStatus() throws Exception {
        Whitebox.setInternalState(mBtServiceManager, "mIsBrowseCallbackFinished", true);
        Whitebox.setInternalState(mBtServiceManager, "mIsSearch", true);
        Whitebox.setInternalState(mBtServiceManager, "mIsNowPlaying", true);
        mBtServiceManager.getBtBrowseListCompletionStatus();
        Whitebox.setInternalState(mBtServiceManager, "mIsBrowseCallbackFinished", false);
        Whitebox.setInternalState(mBtServiceManager, "mIsSearch", false);
        Whitebox.setInternalState(mBtServiceManager, "mIsNowPlaying", false);
        mBtServiceManager.getBtBrowseListCompletionStatus();
        Whitebox.setInternalState(mBtServiceManager, "mIsSearch", true);
        mBtServiceManager.getBtBrowseListCompletionStatus();
        Whitebox.setInternalState(mBtServiceManager, "mIsBrowseCallbackFinished", true);
        Whitebox.setInternalState(mBtServiceManager, "mIsSearch", false);
        Whitebox.setInternalState(mBtServiceManager, "mIsNowPlaying", false);
        mBtServiceManager.getBtBrowseListCompletionStatus();
        Whitebox.setInternalState(mBtServiceManager, "mIsNowPlaying", true);
        mBtServiceManager.getBtBrowseListCompletionStatus();
    }

    /**
     * @brief Method for testing fetch available base folder for more than three items with now playing
     * @throws Exception : Handles unhandled exception
     */
    @Test
    public void test_fetchAvailableBaseFolder() throws Exception {
        String methodName = "fetchAvailableBaseFolder";
        String fieldName = "mIsNowPlaying";
        String mediaId = "mediaId";
        Mockito.when(mMediaItem.getMediaId()).thenReturn(mediaId);
        Mockito.when(mMediaBrowser.isConnected()).thenReturn(true);
        Mockito.when(mMediaItem.isBrowsable()).thenReturn(true);
        List<MediaBrowserCompat.MediaItem> btBrowseList = new ArrayList<>();
        btBrowseList.add(mMediaItem);
        btBrowseList.add(mMediaItem);
        Whitebox.setInternalState(mBtServiceManager, fieldName, true);
        Whitebox.setInternalState(mBtServiceManager, "mIsSearch", false);
        Whitebox.setInternalState(mBtServiceManager, "mIsNowPlaying", false);
        Whitebox.invokeMethod(mBtServiceManager, methodName, mReceivedParentId, btBrowseList);
        btBrowseList.clear();
        btBrowseList.add(mMediaItem);
        Whitebox.invokeMethod(mBtServiceManager, methodName, mReceivedParentId, btBrowseList);
        Whitebox.setInternalState(mBtServiceManager, "mIsSearch", true);
        Whitebox.invokeMethod(mBtServiceManager, methodName, mReceivedParentId, btBrowseList);
        Whitebox.setInternalState(mBtServiceManager, "mIsNowPlaying", true);
        Whitebox.invokeMethod(mBtServiceManager, methodName, mReceivedParentId, btBrowseList);
        btBrowseList.add(mMediaItem);
        Whitebox.setInternalState(mBtServiceManager, "mIsSearch", false);
        Whitebox.setInternalState(mBtServiceManager, "mIsNowPlaying", false);
        Whitebox.invokeMethod(mBtServiceManager, methodName, mReceivedParentId, btBrowseList);
        Whitebox.setInternalState(mBtServiceManager, "mIsNowPlaying", true);
        Whitebox.invokeMethod(mBtServiceManager, methodName, mReceivedParentId, btBrowseList);
    }

    /**
     * Method test isBtServiceReady.
     */
    @Test
    public void test_isBtServiceReady() {
        Whitebox.setInternalState(mBtServiceManager, "mDeviceManagerReady", true);
        Whitebox.setInternalState(mBtServiceManager, "mMediaBrowserConnectionReady", true);
        mBtServiceManager.isBtServiceReady();
        Whitebox.setInternalState(mBtServiceManager, "mDeviceManagerReady", false);
        mBtServiceManager.isBtServiceReady();
        Whitebox.setInternalState(mBtServiceManager, "mMediaBrowserConnectionReady", false);
        mBtServiceManager.isBtServiceReady();
    }

    /**
     * Method test stopSeekActions.
     */
    @Test
    public void test_stopSeekActions() {
        Whitebox.setInternalState(mBtServiceManager, "mSeekInfo", mSeekInfo);
        when(mSeekInfo.getSeekStatus())
                .thenReturn(Constants.SeekStatus.SEEK_START);
        when(mSeekInfo.getSeekDirection())
                .thenReturn(Constants.SeekDirection.FAST_REWIND);
        mBtServiceManager.stopSeekActions();
        when(mSeekInfo.getSeekStatus())
                .thenReturn(Constants.SeekStatus.SEEK_STOP);
        mBtServiceManager.stopSeekActions();
        when(mSeekInfo.getSeekStatus())
                .thenReturn(Constants.SeekStatus.SEEK_START);
        when(mSeekInfo.getSeekDirection())
                .thenReturn(Constants.SeekDirection.FAST_FORWARD);
        mBtServiceManager.stopSeekActions();
        Whitebox.setInternalState(mBtServiceManager, "mSeekInfo", (Object) null);
        mBtServiceManager.stopSeekActions();
    }

    /**
     * Method test reSetTrackSpeed.
     */
    @Test
    public void test_reSetTrackSpeed() {
        Whitebox.setInternalState(mBtServiceManager, "mSeekInfo", mSeekInfo);
        when(mSeekInfo.getSeekStatus())
                .thenReturn(Constants.SeekStatus.SEEK_START);
        mBtServiceManager.reSetTrackSpeed();
        Whitebox.setInternalState(mBtServiceManager, "mSeekInfo", (Object) null);
        mBtServiceManager.reSetTrackSpeed();
        Whitebox.setInternalState(mBtServiceManager, "mSeekInfo", mSeekInfo);
        when(mSeekInfo.getSeekStatus())
                .thenReturn(Constants.SeekStatus.SEEK_STOP);
        mBtServiceManager.reSetTrackSpeed();
    }

    /**
     * Method test getShuffleStatus.
     */
    @Test
    public void test_getShuffleStatus() {
        Whitebox.setInternalState(mBtServiceManager, "mMediaController", mMediaController);
        when(mMediaController.getShuffleMode())
                .thenReturn(PlaybackStateCompat.SHUFFLE_MODE_GROUP);
        mBtServiceManager.getShuffleStatus();
        Whitebox.setInternalState(mBtServiceManager, "mMediaController", (Object) null);
        mBtServiceManager.getShuffleStatus();
    }

    /**
     * Method test findConnectionFromDeviceManager.
     */
    @Test
    public void test_findConnectionFromDeviceManager() throws Exception {
        Whitebox.invokeMethod(mBtServiceManager, "findConnectionFromDeviceManager");
        Whitebox.setInternalState(mBtServiceManager, "mDeviceManagerService", (Object) null);
        Whitebox.invokeMethod(mBtServiceManager, "findConnectionFromDeviceManager");
    }

    /**
     * Method test onDestroy.
     */
    @Test
    public void test_onDestroy_objectNull() {
        Whitebox.setInternalState(mBtServiceManager, "mMediaController", (Object) null);
        mBtServiceManager.onDestroy();
        Whitebox.setInternalState(mBtServiceManager, "mMediaBrowser", (Object) null);
        mBtServiceManager.onDestroy();
    }

    /**
     * Method test startResubscribeBrowse.
     */
    @Test
    public void test_startResubscribeBrowse() throws Exception {
        mBackStackId = new ArrayList<>();
        Whitebox.invokeMethod(mBtServiceManager, "startResubscribeBrowse");
        mBackStackId.clear();
        mBackStackId.add("test");
        mBackStackId.add("test");
        mBackStackId.add("test");
        mBackStackId.add("test");
        Whitebox.invokeMethod(mBtServiceManager, "startResubscribeBrowse");
    }

    /**
     * Method test startBackwardBrowse.
     */
    @Test
    public void test_startBackwardBrowse() throws Exception {
        Whitebox.setInternalState(mBtServiceManager, "mIsResubscribeList", false);
        Whitebox.invokeMethod(mBtServiceManager, "startBackwardBrowse");
        Whitebox.setInternalState(mBtServiceManager, "mResubscribeParentId", "test");
        Whitebox.invokeMethod(mBtServiceManager, "startBackwardBrowse");
        Whitebox.setInternalState(mBtServiceManager, "mSubscribedParentId", "");
        Whitebox.invokeMethod(mBtServiceManager, "startBackwardBrowse");
        Whitebox.setInternalState(mBtServiceManager, "mResubscribeParentId", (Object) null);
        Whitebox.invokeMethod(mBtServiceManager, "startBackwardBrowse");
        Whitebox.setInternalState(mBtServiceManager, "mSubscribedParentId", (Object) null);
        Whitebox.invokeMethod(mBtServiceManager, "startBackwardBrowse");
        Whitebox.setInternalState(mBtServiceManager, "mIsResubscribeList", true);
        Whitebox.invokeMethod(mBtServiceManager, "startBackwardBrowse");
    }

    /**
     * Method test startForwardBrowse.
     */
    @Test
    public void test_startForwardBrowse() throws Exception {
        Whitebox.invokeMethod(mBtServiceManager, "startForwardBrowse",
                String.valueOf(Constants.BrowseCategory.BROWSE_DEFAULT), 10);
    }

    /**
     * Method test processBrowseList.
     */
    @Test
    public void test_processBrowseList() throws Exception {
        String value = "test";
        mBtBrowseList = new CopyOnWriteArrayList<>();
        MediaBrowserCompat.MediaItem mediaItem = mock(MediaBrowserCompat.MediaItem.class);
        when(mediaItem.getMediaId()).thenReturn("test");
        when(mediaItem.getDescription()).thenReturn(mock(MediaDescriptionCompat.class));
        mBtBrowseList.add(mediaItem);
        Whitebox.setInternalState(mBtServiceManager, "mSubscribedParentId", value);
        Whitebox.setInternalState(mBtServiceManager, "mBtBrowseList", mBtBrowseList);
        Whitebox.setInternalState(mBtServiceManager, "mReceivedParentId", value);
        Whitebox.invokeMethod(mBtServiceManager, "processBrowseList", value, mBtBrowseList);
        Whitebox.setInternalState(mBtServiceManager, "mIsSearch", true);
        Whitebox.setInternalState(mBtServiceManager, "mIsNowPlaying", false);
        Whitebox.invokeMethod(mBtServiceManager, "processBrowseList", value, mBtBrowseList);
        Whitebox.setInternalState(mBtServiceManager, "mIsSearch", false);
        Whitebox.setInternalState(mBtServiceManager, "mIsNowPlaying", true);
        Whitebox.invokeMethod(mBtServiceManager, "processBrowseList", value, mBtBrowseList);
        Whitebox.setInternalState(mBtServiceManager, "mIsNowPlaying", false);
        Whitebox.invokeMethod(mBtServiceManager, "processBrowseList", value, mBtBrowseList);
        Whitebox.setInternalState(mBtServiceManager, "mDefaultBrowse", true);
        Whitebox.invokeMethod(mBtServiceManager, "processBrowseList", value, mBtBrowseList);
        Whitebox.setInternalState(mBtServiceManager, "mDefaultBrowse", false);
        Whitebox.invokeMethod(mBtServiceManager, "processBrowseList", value, mBtBrowseList);
    }

    /**
     * Method test checkItemFound.
     */
    @Test
    public void test_checkItemFound() throws Exception {
        mBtBrowseList = new CopyOnWriteArrayList<>();
        MediaBrowserCompat.MediaItem mediaItem = mock(MediaBrowserCompat.MediaItem.class);
        MediaDescriptionCompat descriptionCompat = mock(MediaDescriptionCompat.class);
        when(mediaItem.getDescription()).thenReturn(descriptionCompat);
        when(mediaItem.isBrowsable()).thenReturn(true);
        when(descriptionCompat.getTitle()).thenReturn("test");
        mBtBrowseList.add(mediaItem);
        MediaBrowserCompat.MediaItem mediaItem1 = mock(MediaBrowserCompat.MediaItem.class);
        mBtBrowseList.add(mediaItem1);
        when(mediaItem1.isBrowsable()).thenReturn(false);
        when(mBtBrowseLanguageSupport.searchSelectedCategory(anyString(), anyString()))
                .thenReturn(true);
        Whitebox.invokeMethod(mBtServiceManager, "checkItemFound", mBtBrowseList, Constants.BtBrowseLevel.BROWSE_BT_CATEGORY);
        when(mBtBrowseLanguageSupport.searchDefaultBtApp(anyString()))
                .thenReturn(true);
        Whitebox.invokeMethod(mBtServiceManager, "checkItemFound", mBtBrowseList, Constants.BtBrowseLevel.BROWSE_APP);
        Whitebox.invokeMethod(mBtServiceManager, "checkItemFound", mBtBrowseList, 0);
    }

    /**
     * Method test initiateCategoryItemBrowse.
     */
    @Test
    public void test_initiateCategoryItemBrowse() throws Exception {
        Whitebox.setInternalState(mBtServiceManager, "mMediaBrowser", (Object) null);
        Whitebox.invokeMethod(mBtServiceManager, "initiateCategoryItemBrowse",
                "test", 10);
    }

    /**
     * Method test playFromMediaId.
     */
    @Test
    public void test_playFromMediaId() throws Exception {
        Whitebox.setInternalState(mBtServiceManager, "mMediaController", (Object) null);
        Whitebox.invokeMethod(mBtServiceManager, "playFromMediaId", "test");
    }

    /**
     * Method test sendCustomAction.
     */
    @Test
    public void test_sendCustomAction() throws Exception {
        Whitebox.setInternalState(mBtServiceManager, "mMediaController", (Object) null);
        Whitebox.invokeMethod(mBtServiceManager, "sendCustomAction",
                "test", new Bundle());
    }

    /**
     * Method test handleSearchResp.
     */
    @Test
    public void test_handleSearchResp() throws Exception {
        Intent intent = mock(Intent.class);
        when(intent.getIntExtra(Constants.A2dpActionCommands.EXTRA_NUM_OF_ITEMS,
                Constants.DEFAULT_INT_VALUE_ZERO)).thenReturn(0);
        Whitebox.invokeMethod(mBtServiceManager, "handleSearchResp", intent);
        when(intent.getIntExtra(Constants.A2dpActionCommands.EXTRA_NUM_OF_ITEMS,
                Constants.DEFAULT_INT_VALUE_ZERO)).thenReturn(1);
        Whitebox.setInternalState(mBtServiceManager, "mIsSearch", false);
        Whitebox.invokeMethod(mBtServiceManager, "handleSearchResp", intent);
    }

    /**
     * Method test calculateBrowseDepthReached.
     */
    @Test
    public void test_calculateBrowseDepthReached() throws Exception {
        Whitebox.setInternalState(mBtServiceManager, "mCategoryBrowse", false);
        Whitebox.invokeMethod(mBtServiceManager, "calculateBrowseDepthReached");
        Whitebox.setInternalState(mBtServiceManager, "mCategoryBrowse", true);
        Whitebox.setInternalState(mBtServiceManager, "mCategoryFound", true);
        Whitebox.setInternalState(mBtServiceManager, "mBrowseCurrentDepth", 10);
        Whitebox.invokeMethod(mBtServiceManager, "calculateBrowseDepthReached");
        Whitebox.setInternalState(mBtServiceManager, "mCategoryFound", false);
        Whitebox.invokeMethod(mBtServiceManager, "calculateBrowseDepthReached");
    }

    /**
     * Method test initiateBaseCategoryBrowse.
     */
    @Test
    public void test_initiateBaseCategoryBrowse() throws Exception {
        Whitebox.setInternalState(mBtServiceManager, "mMediaBrowser", (Object) null);
        Whitebox.invokeMethod(mBtServiceManager, "initiateBaseCategoryBrowse");
        Whitebox.setInternalState(mBtServiceManager, "mMediaBrowser", mMediaBrowser);
        Whitebox.invokeMethod(mBtServiceManager, "initiateBaseCategoryBrowse");
        when(mMediaBrowser.isConnected()).thenReturn(true);
        Whitebox.invokeMethod(mBtServiceManager, "initiateBaseCategoryBrowse");
        Whitebox.setInternalState(mBtServiceManager, "mIsSearch", false);
        Whitebox.invokeMethod(mBtServiceManager, "initiateBaseCategoryBrowse");
        Whitebox.setInternalState(mBtServiceManager, "mSubscribedParentId", (Object) null);
        Whitebox.setInternalState(mBtServiceManager, "mIsSearch", true);
        Whitebox.invokeMethod(mBtServiceManager, "initiateBaseCategoryBrowse");
    }

    /**
     * @brief Method for testing forceStopService.
     */
    @Test
    public void test_forceStopService() throws Exception {
        setReflectPrivateField("mMediaBrowser").set(mBtServiceManager, mMediaBrowser);
        setReflectPrivateField("mMediaController").set(mBtServiceManager, mMediaController);
        when(mMediaBrowser.isConnected()).thenReturn(true);
        when(mMediaController.getTransportControls()).thenReturn(mTransportControls);
        BtServiceListener mBtServiceListener = mock(BtServiceListener.class);
        setReflectPrivateField("mBtServiceListener").set(mBtServiceManager, mBtServiceListener);
        mBtServiceManager.forceStopService();
        Whitebox.setInternalState(mBtServiceManager, "mMediaController", (Object) null);
        mBtServiceManager.forceStopService();
        Whitebox.setInternalState(mBtServiceManager, "mMediaController", mMediaController);
        mBtServiceManager.forceStopService();
        Whitebox.setInternalState(mBtServiceManager, "mMediaBrowser", (Object) null);
        mBtServiceManager.forceStopService();
        Whitebox.setInternalState(mBtServiceManager, "mMediaBrowser", mMediaBrowser);
        when(mMediaBrowser.isConnected()).thenReturn(true);
        mBtServiceManager.forceStopService();
    }

    /**
     * Method test storeSelectedBaseItemPosition.
     */
    @Test
    public void test_storeSelectedBaseItemPosition() throws Exception {
        ArrayList<MediaBrowserCompat.MediaItem> mBrowseInitialList = new ArrayList<>();
        mBrowseInitialList.add(mock(MediaBrowserCompat.MediaItem.class));
        mBrowseInitialList.add(mock(MediaBrowserCompat.MediaItem.class));
        mBrowseInitialList.add(mock(MediaBrowserCompat.MediaItem.class));
        mBrowseInitialList.add(mMediaItem);
        mBrowseInitialList.add(mMediaItem);
        mBrowseInitialList.add(mMediaItem);
        Whitebox.setInternalState(mBtServiceManager, "mMediaBrowser", (Object) null);
        Whitebox.invokeMethod(mBtServiceManager, "storeSelectedBaseItemPosition", mMediaItem);
        Whitebox.setInternalState(mBtServiceManager, "mMediaBrowser", mMediaBrowser);
        Whitebox.invokeMethod(mBtServiceManager, "storeSelectedBaseItemPosition", mMediaItem);
        when(mMediaBrowser.isConnected()).thenReturn(true);
        Whitebox.invokeMethod(mBtServiceManager, "storeSelectedBaseItemPosition", mMediaItem);
        Whitebox.setInternalState(mBtServiceManager, "mBrowseInitialList", mBrowseInitialList);
        Whitebox.invokeMethod(mBtServiceManager, "storeSelectedBaseItemPosition", mMediaItem);
    }

    /**
     * Method test getCurrentConnectState.
     */
    @Test
    public void test_getCurrentConnectState() {
        mBtServiceManager.getCurrentConnectState();
    }

    /**
     * Method test onServiceDisconnected.
     */
    @Test
    public void test_onServiceDisconnected() {
        Whitebox.setInternalState(mBtServiceManager, "mMediaController", (Object) null);
        mServiceListener.onServiceDisconnected(0);
    }

    /**
     * @brief Method for testing getShuffleStatus for Shuffle off.
     */
    @Test
    public void test_browseNoItemRunnable() {
        Whitebox.setInternalState(mBtServiceManager, "mBtServiceNotification", (Object) null);
        mBrowseNoItemRunnable.run();
        Whitebox.setInternalState(mBtServiceManager, "mBtServiceNotification", mBtServiceNotification);
        mBrowseNoItemRunnable.run();
        Whitebox.setInternalState(mBtServiceManager, "mExitBrowse", false);
        mBrowseNoItemRunnable.run();
        Whitebox.setInternalState(mBtServiceManager, "mExitBrowse", true);
        mBrowseNoItemRunnable.run();
        Whitebox.setInternalState(mBtServiceManager, "mIsNowPlaying", false);
        mBrowseNoItemRunnable.run();
        Whitebox.setInternalState(mBtServiceManager, "mIsNowPlaying", true);
        mBrowseNoItemRunnable.run();
    }

    /**
     * Method test mBrowseTimeoutRunnable.
     */
    @Test
    public void test_mBrowseTimeoutRunnable() {
        mBrowseTimeoutRunnable.run();
    }

    /**
     * @brief Method for testing browseRunnable.
     */
    @Test
    public void test_browseRunnable() {
        mBtBrowseList = new CopyOnWriteArrayList<>();
        mBtBrowseList = spy(mBtBrowseList);
        Whitebox.setInternalState(mBtServiceManager, "mBtBrowseList", mBtBrowseList);
        Whitebox.setInternalState(mBtServiceManager, "mBrowseListSize", 15);
        mBrowseRunnable1.run();
        Whitebox.setInternalState(mBtServiceManager, "mReceivedParentId", "re");
        mBrowseRunnable1.run();
        Whitebox.setInternalState(mBtServiceManager, "mSubscribedParentId", "re");
        for (int i = 0; i < 15; i++) {
            mBtBrowseList.add(mock(MediaBrowserCompat.MediaItem.class));
        }
        ArrayList<MediaBrowserCompat.MediaItem> mediaItems = new ArrayList<>();
        MediaBrowserCompat.MediaItem mediaItem = mock(MediaBrowserCompat.MediaItem.class);
        mediaItems.add(mediaItem);
        mediaItems.add(mediaItem);
        when(mediaItem.getMediaId()).thenReturn("SEARCH");
        when(mediaItem.getDescription()).thenReturn(mock(MediaDescriptionCompat.class));
        Whitebox.setInternalState(mBtServiceManager, "mBrowseListSize", 0);
        mBrowseRunnable1.run();
        when(mediaItem.getMediaId()).thenReturn("NOW_PLAYING");
        mBrowseRunnable1.run();
        when(mediaItem.getMediaId()).thenReturn("test");
        when(mBtBrowseList.size()).thenReturn(0);
        mBrowseRunnable1.run();
        when(mBtBrowseList.subList(anyInt(), anyInt())).thenReturn(mediaItems);
        Whitebox.setInternalState(mBtServiceManager, "mExitBrowse", false);
        mBrowseRunnable1.run();
        Whitebox.setInternalState(mBtServiceManager, "mExitBrowse", true);
        mBrowseRunnable1.run();
        Whitebox.setInternalState(mBtServiceManager, "mIsSearch", true);
        mBrowseRunnable1.run();
        Whitebox.setInternalState(mBtServiceManager, "mIsSearch", false);
        mBrowseRunnable1.run();
        Whitebox.setInternalState(mBtServiceManager, "mIsNowPlaying", true);
        mBrowseRunnable1.run();
        Whitebox.setInternalState(mBtServiceManager, "mIsNowPlaying", false);
        mBrowseRunnable1.run();
        Whitebox.setInternalState(mBtServiceManager, "mExitBrowse", false);
        Whitebox.setInternalState(mBtServiceManager, "mReceivedParentId", (Object) null);
        mBrowseRunnable1.run();
        Whitebox.setInternalState(mBtServiceManager, "mSubscribedParentId", (Object) null);
        mBrowseRunnable1.run();
    }
}