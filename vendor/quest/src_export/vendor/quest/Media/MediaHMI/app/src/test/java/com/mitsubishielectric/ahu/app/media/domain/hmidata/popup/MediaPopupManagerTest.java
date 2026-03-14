/**
 * @file MediaPopupManagerTest.java
 * @brief This file contains test implementation of MediaBrowseListPresenterImpl class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Sreekanth
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.popup;

import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.os.IBinder;
import android.os.RemoteException;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.View;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.media.MediaMenuBarSupportManager;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;

/**
 * @brief Test for MediaPopupManager class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MediaPopupManager.class, PopupManager.class, MediaUtils.class, LogUtility.class,
        TextUtils.class, MediaMenuBarSupportManager.class, RemoteViews.class, Resources.class})

public class MediaPopupManagerTest {

    /**
     * Variable to store the object of mPopupManager.
     **/

    @Mock
    PopupManager mPopupManager;

    /**
     * Variable to store the object of MediaPopupInfo.
     **/
    @Mock
    MediaPopupInfo mMediaPopupInfo;

    /**
     * Variable to store the object of IMediaPopupCallback.
     **/
    @Mock
    IMediaPopupCallback mMediaPopupCallback;

    /**
     * Variable to store the object of mContext.
     **/
    @Mock
    Context mContext;

    /**
     * Variable to store the object of mContext.
     **/
    @Mock
    Intent mIntent;

    /**
     * Variable to store the object of mPopupIdReceiptNoMap.
     **/
    @Mock
    HashMap<Integer, Integer> mPopupIdReceiptNoMap;

    /**
     * Variable to store the object of mPopupServiceEventListener.
     **/
    @Mock
    ExtPopupNotificationListener mPopupServiceEventListener;

    /**
     * Variable to store the object of mediaPopupManager.
     **/
    MediaPopupManager mediaPopupManager;

    /**
     * Variable to store the object of mediaPopupManager.
     **/
    @Mock
    IMediaPopupCallback mediaPopupListener;
    private MediaPopupInfo mediaPopupInfo;
    private MediaMenuBarSupportManager menuBarSupportManager;
    private Resources resources;

    @Mock
    ServiceInterfaceManager serviceInterfaceManager;
    private MediaPopupData mediaPopupData;

    /**
     * @throws Exception: Handle unhandled exception
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(PopupManager.class);
        PowerMockito.mockStatic(MediaUtils.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(TextUtils.class);
        PowerMockito.mockStatic(MediaMenuBarSupportManager.class);
        PowerMockito.mockStatic(RemoteViews.class);
        PowerMockito.mockStatic(Resources.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mediaPopupManager = MediaPopupManager.getInstance();
        mPopupServiceEventListener = Whitebox.getInternalState(mediaPopupManager,
                "mPopupServiceEventListener");
        Whitebox.setInternalState(mediaPopupManager,
                "mPopupManager",
                mPopupManager);
        Whitebox.setInternalState(mediaPopupManager,
                "mContext", mContext);
        menuBarSupportManager = mock(MediaMenuBarSupportManager.class);
        mediaPopupInfo = mock(MediaPopupInfo.class);
        when(MediaMenuBarSupportManager.getInstance(mContext)).thenReturn(menuBarSupportManager);
    }

    /**
     * Method to test HandleBroadcastEvent.
     **/
    @Test
    public void test_onListViewGetView() throws Exception {
        mPopupServiceEventListener.onListViewGetView(1, 0, 1);


    }


    /**
     * Method to onSeekBarProgressChanged.
     **/
    @Test
    public void test_onSeekBarProgressChanged() throws Exception {
        mPopupServiceEventListener.onSeekBarProgressChanged(1, 0, 1);


    }


    /**
     * Method to test onStateChanged.
     **/
    @Test
    public void test_onStateChanged() throws Exception {
        Whitebox.setInternalState(mediaPopupManager,
                "mPopupServiceEventListener",
                mPopupServiceEventListener);
        mPopupServiceEventListener.onStateChanged(1, 2, 3);
        HashMap<Integer, Integer> mPopupIdReceiptNoMap = new HashMap<>();
        mPopupIdReceiptNoMap.put(1,1);
        Whitebox.setInternalState(mediaPopupManager,"mPopupIdReceiptNoMap",mPopupIdReceiptNoMap);
        mPopupServiceEventListener.onStateChanged(2, 1, 1);
    }


    /**
     * Method to test GetInstance.
     **/
    @Test
    public void testGetInstance() throws Exception {
        PowerMockito.mockStatic(MediaPopupManager.class);
        PowerMockito.when(MediaPopupManager.getInstance()).thenReturn(mediaPopupManager);
        MediaPopupManager result = MediaPopupManager.getInstance();
        Assert.assertEquals(mediaPopupManager, result);
    }

    /**
     * Method to test Init.
     **/
    @Test
    public void testInit() throws Exception {
        PowerMockito.suppress(methodsDeclaredIn(PopupManager.class));
        PowerMockito.suppress(methodsDeclaredIn(MediaUtils.class));
        mediaPopupManager.init(mContext);
    }

    /**
     * Method to test init.
     **/
    @Test
    public void test_Init() throws Exception {
        mediaPopupManager.init(mContext);
    }

    /**
     * Method to test HidePopup.
     **/
    @Test
    public void testHidePopup() throws Exception {
        HashMap<Integer, Integer> hashMap = new HashMap<>();
        hashMap.put(0,0);
        Whitebox.setInternalState(mediaPopupManager, "mPopupIdReceiptNoMap", mPopupIdReceiptNoMap);
        when(mPopupIdReceiptNoMap.containsKey(0)).thenReturn(true);
        when(mPopupIdReceiptNoMap.get(0)).thenReturn(1);
        mediaPopupManager.hidePopup(0);

        doThrow(RemoteException.class).when(mPopupManager).cancel(anyInt(), anyBoolean());
        mediaPopupManager.hidePopup(0);

        when(mPopupIdReceiptNoMap.containsKey(0)).thenReturn(false);
        mediaPopupManager.hidePopup(0);

    }

    /**
     * Method to test showTwoButtonPopup.
     **/
    @Test
    public void test_showTwoButtonPopup() throws Exception {
        String[] buttonText = new String[]{"Button1", "Button2", "Button3"};
        when(mMediaPopupInfo.getButtonText()).thenReturn(buttonText);
        when(mMediaPopupInfo.getPriority()).thenReturn(0);
        when(mPopupManager.createIntent()).thenReturn(mock(Intent.class));
        mediaPopupManager.showTwoButtonPopup(mMediaPopupInfo, mMediaPopupCallback);


        when(mPopupIdReceiptNoMap.containsKey(1)).thenReturn(true);
        mediaPopupManager.showTwoButtonPopup(mMediaPopupInfo, mMediaPopupCallback);
        mediaPopupManager.showTwoButtonPopup(mMediaPopupInfo, mMediaPopupCallback);
    }

    /**
     * Method to test showOneButtonPopup.
     **/
    @Test
    public void test_showOneButtonPopup() throws Exception {
        String[] buttonText = new String[]{"Button1", "Button2", "Button3"};
        when(mMediaPopupInfo.getButtonText()).thenReturn(buttonText);
        when(mMediaPopupInfo.getPriority()).thenReturn(0);
        when(mPopupManager.createIntent()).thenReturn(mock(Intent.class));
        mediaPopupManager.showOneButtonPopup(mMediaPopupInfo, mMediaPopupCallback);

        doThrow(IllegalArgumentException.class).when(mPopupManager).update(anyInt(), any());
        mediaPopupManager.showOneButtonPopup(mMediaPopupInfo, mMediaPopupCallback);
    }

    /**
     * Method to test showOneButtonPopup null.
     **/
    @Test
    public void test_showOneButtonPopupNull() throws Exception {
        String[] buttonText = new String[]{"Button1", "Button2", "Button3"};
        when(mPopupManager.createIntent()).thenReturn(mock(Intent.class));
        when(mMediaPopupInfo.getPopupId()).thenReturn(MediaConstants.MediaPopupId.DRIVER_DISTRACTION);
        when(mMediaPopupInfo.getPopupTitle()).thenReturn(null);
        when(mMediaPopupInfo.getButtonText()).thenReturn(buttonText);
        when(MediaUtils.isSeven(mContext)).thenReturn(true);
        mediaPopupManager.showOneButtonPopup(mMediaPopupInfo, mMediaPopupCallback);
    }

    /**
     * Method to test showOneButtonPopup empty.
     **/
    @Test
    public void test_showOneButtonPopupEmpty() throws Exception {
        String[] buttonText = new String[]{"Button1", "Button2", "Button3"};
        when(mPopupManager.createIntent()).thenReturn(mock(Intent.class));
        when(mMediaPopupInfo.getPopupId()).thenReturn(MediaConstants.MediaPopupId.DRIVER_DISTRACTION);
        when(mMediaPopupInfo.getButtonText()).thenReturn(buttonText);
        when(MediaUtils.isSeven(mContext)).thenReturn(true);
        when(mMediaPopupInfo.getPopupTitle()).thenReturn("");
        mediaPopupManager.showOneButtonPopup(mMediaPopupInfo, mMediaPopupCallback);
    }

    /**
     * Method to test showOneButtonPopup null ten.
     **/
    @Test
    public void test_showOneButtonPopupNullTen() throws Exception {
        String[] buttonText = new String[]{"Button1", "Button2", "Button3"};
        when(mPopupManager.createIntent()).thenReturn(mock(Intent.class));
        when(mMediaPopupInfo.getPopupId()).thenReturn(MediaConstants.MediaPopupId.DRIVER_DISTRACTION);
        when(mMediaPopupInfo.getPopupTitle()).thenReturn(null);
        when(mMediaPopupInfo.getButtonText()).thenReturn(buttonText);
        when(MediaUtils.isTenPointTwoFive(mContext)).thenReturn(true);
        mediaPopupManager.showOneButtonPopup(mMediaPopupInfo, mMediaPopupCallback);
    }

    /**
     * Method to test showOneButtonPopup empty ten.
     **/
    @Test
    public void test_showOneButtonPopupEmptyTen() throws Exception {
        String[] buttonText = new String[]{"Button1", "Button2", "Button3"};
        when(mPopupManager.createIntent()).thenReturn(mock(Intent.class));
        when(mMediaPopupInfo.getPopupId()).thenReturn(MediaConstants.MediaPopupId.DRIVER_DISTRACTION);
        when(mMediaPopupInfo.getButtonText()).thenReturn(buttonText);
        when(MediaUtils.isTenPointTwoFive(mContext)).thenReturn(true);
        when(mMediaPopupInfo.getPopupTitle()).thenReturn("");
        mediaPopupManager.showOneButtonPopup(mMediaPopupInfo, mMediaPopupCallback);
    }

    /**
     * Method to test showOneButtonPopup null false.
     **/
    @Test
    public void test_showOneButtonPopupFalse() throws Exception {
        String[] buttonText = new String[]{"Button1", "Button2", "Button3"};
        when(mPopupManager.createIntent()).thenReturn(mock(Intent.class));
        when(mMediaPopupInfo.getPopupId()).thenReturn(MediaConstants.MediaPopupId.DRIVER_DISTRACTION);
        when(mMediaPopupInfo.getPopupTitle()).thenReturn(null);
        when(mMediaPopupInfo.getButtonText()).thenReturn(buttonText);
        when(MediaUtils.isSeven(mContext)).thenReturn(false);
        mediaPopupManager.showOneButtonPopup(mMediaPopupInfo, mMediaPopupCallback);
    }

    /**
     * Method to test showOneButtonPopup empty false.
     **/
    @Test
    public void test_showOneButtonPopupEmptyFalse() throws Exception {
        String[] buttonText = new String[]{"Button1", "Button2", "Button3"};
        when(mPopupManager.createIntent()).thenReturn(mock(Intent.class));
        when(mMediaPopupInfo.getPopupId()).thenReturn(MediaConstants.MediaPopupId.DRIVER_DISTRACTION);
        when(mMediaPopupInfo.getButtonText()).thenReturn(buttonText);
        when(MediaUtils.isSeven(mContext)).thenReturn(false);
        when(mMediaPopupInfo.getPopupTitle()).thenReturn("");
        mediaPopupManager.showOneButtonPopup(mMediaPopupInfo, mMediaPopupCallback);
    }

    /**
     * Method to test showOneButtonPopup null tenpoint  false.
     **/
    @Test
    public void test_showOneButtonPopupFalseTen() throws Exception {
        String[] buttonText = new String[]{"Button1", "Button2", "Button3"};
        when(mPopupManager.createIntent()).thenReturn(mock(Intent.class));
        when(mMediaPopupInfo.getPopupId()).thenReturn(MediaConstants.MediaPopupId.DRIVER_DISTRACTION);
        when(mMediaPopupInfo.getPopupTitle()).thenReturn(null);
        when(mMediaPopupInfo.getButtonText()).thenReturn(buttonText);
        when(MediaUtils.isTenPointTwoFive(mContext)).thenReturn(false);
        mediaPopupManager.showOneButtonPopup(mMediaPopupInfo, mMediaPopupCallback);
    }

    /**
     * Method to test showOneButtonPopup empty false.
     **/
    @Test
    public void test_showOneButtonPopupEmptyTenFalse() throws Exception {
        String[] buttonText = new String[]{"Button1", "Button2", "Button3"};
        when(mPopupManager.createIntent()).thenReturn(mock(Intent.class));
        when(mMediaPopupInfo.getPopupId()).thenReturn(MediaConstants.MediaPopupId.DRIVER_DISTRACTION);
        when(mMediaPopupInfo.getButtonText()).thenReturn(buttonText);
        when(MediaUtils.isTenPointTwoFive(mContext)).thenReturn(false);
        when(mMediaPopupInfo.getPopupTitle()).thenReturn("");
        mediaPopupManager.showOneButtonPopup(mMediaPopupInfo, mMediaPopupCallback);
    }

    /**
     * Method to test showOneButtonPopup.
     **/
    @Test
    public void test_showSourcePopup() throws Exception {
        when(mPopupManager.createIntent()).thenReturn(mock(Intent.class));
        when(mContext.getResources()).thenReturn(mock(Resources.class));
        when(MediaUtils.isTenPointOneL(mContext)).thenReturn(true);
        int[] list = {1,2,3,4,5};
        mediaPopupInfo = mock(MediaPopupInfo.class);
        when(mediaPopupInfo.getRecentList()).thenReturn(list);
        mediaPopupInfo.setPopupId(1);
        mPopupIdReceiptNoMap.put(1, 1);
        Whitebox.setInternalState(mediaPopupManager,"mPopupIdReceiptNoMap",mPopupIdReceiptNoMap);

        mediaPopupManager.showSourcePopup(mediaPopupInfo, mock(IMediaPopupCallback.class));
    }

    @Test
    public void test_registerReceiver() throws Exception {
        try {
            Method method = mediaPopupManager.getClass()
                    .getDeclaredMethod("registerReceiver");
            method.setAccessible(true);
            method.invoke(mediaPopupManager);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }
    }


    @Test
    public void test_getSourceIcon() throws Exception {
        when(mContext.getResources()).thenReturn(mock(Resources.class));
        Whitebox.invokeMethod(mediaPopupManager, "getSourceIcon", Constants.SourceType.DAB);
        Whitebox.invokeMethod(mediaPopupManager, "getSourceIcon", Constants.SourceType.AUX);
        Whitebox.invokeMethod(mediaPopupManager, "getSourceIcon", Constants.SourceType.RADIO_AM);
        Whitebox.invokeMethod(mediaPopupManager, "getSourceIcon", Constants.SourceType.RADIO_FM);
        Whitebox.invokeMethod(mediaPopupManager, "getSourceIcon", Constants.SourceType.SIRIUS_XM);
        Whitebox.invokeMethod(mediaPopupManager, "getSourceIcon", Constants.SourceType.AA_PROJECTION);
        Whitebox.invokeMethod(mediaPopupManager, "getSourceIcon", Constants.SourceType.CP_PROJECTION);
        Whitebox.invokeMethod(mediaPopupManager, "getSourceIcon", Constants.SourceType.CL_PROJECTION);
        Whitebox.invokeMethod(mediaPopupManager, "getSourceIcon", Constants.SourceType.ALEXA);
        Whitebox.invokeMethod(mediaPopupManager, "getSourceIcon", Constants.SourceType.USB1);
        Whitebox.invokeMethod(mediaPopupManager, "getSourceIcon", -1);

    }

    /**
     * @brief Method to test showButtonPopup.
     **/
    @Test
    public void test_showButtonPopup_ONE_BUTTON() {
        when(mPopupManager.createIntent()).thenReturn(mock(Intent.class));
        when(mContext.getResources()).thenReturn(mock(Resources.class));
        when(mMediaPopupInfo.getPopupType()).thenReturn(1);
        when(mMediaPopupInfo.getButtonText()).thenReturn(new String[3]);
        mediaPopupManager.showPopup(mMediaPopupInfo, mediaPopupListener);

        when(mMediaPopupInfo.getCloseableStatus()).thenReturn(MediaConstants.MediaPopupCloseableStatus.NOT_CLOSEABLE);
        mediaPopupManager.showPopup(mMediaPopupInfo, mediaPopupListener);
    }

    /**
     * @brief Method to test showButtonPopup.
     **/
    @Test
    public void test_showButtonPopup_TWO_BUTTON() {
        when(mPopupManager.createIntent()).thenReturn(mock(Intent.class));
        when(mContext.getResources()).thenReturn(mock(Resources.class));
        mMediaPopupInfo.setPopupType(MediaConstants.MediaPopupType.TWO_BUTTON);
        mediaPopupManager.showPopup(mMediaPopupInfo, mediaPopupListener);
    }

    /**
     * @brief Method to test showButtonPopup.
     **/
    @Test
    public void test_showButtonPopup_SOURCE_POPUP() {
        when(mPopupManager.createIntent()).thenReturn(mock(Intent.class));
        when(mContext.getResources()).thenReturn(mock(Resources.class));
        mMediaPopupInfo.setPopupType(MediaConstants.MediaPopupType.SOURCE_POPUP);
        mediaPopupManager.showPopup(mMediaPopupInfo, mediaPopupListener);
    }


    /**
     * @brief Method to test showButtonPopup.
     **/
    @Test
    public void test_showButtonPopup_INFO_POPUP() {
        when(mPopupManager.createIntent()).thenReturn(mock(Intent.class));
        when(mContext.getResources()).thenReturn(mock(Resources.class));
        mMediaPopupInfo.setPopupType(MediaConstants.MediaPopupType.INFO_POPUP);
        mediaPopupManager.showPopup(mMediaPopupInfo, mediaPopupListener);
    }


    /**
     * Method to test HandleBroadcastEvent.
     **/
    @Test
    public void test_HandleBroadcastEventClose() {
        when(mIntent.getAction()).thenReturn(MediaConstants.MediaPopupAction.BUTTON_CLOSE);
        mediaPopupManager.handleBroadcastEvent(mIntent);
        when(mIntent.getAction()).thenReturn(MediaConstants.MediaPopupAction.BUTTON_CLICK);
        mediaPopupManager.handleBroadcastEvent(mIntent);
        when(mIntent.getAction()).thenReturn(MediaConstants.MediaPopupAction.BUTTON1_CLICK);
        mediaPopupManager.handleBroadcastEvent(mIntent);
        when(mIntent.getAction()).thenReturn(MediaConstants.MediaPopupAction.BUTTON2_CLICK);
        mediaPopupManager.handleBroadcastEvent(mIntent);
        when(mIntent.getAction()).thenReturn(MediaConstants.MediaPopupAction.SOURCE_BUTTON1_CLICK);
        mediaPopupManager.handleBroadcastEvent(mIntent);
        when(mIntent.getAction()).thenReturn(MediaConstants.MediaPopupAction.SOURCE_BUTTON2_CLICK);
        mediaPopupManager.handleBroadcastEvent(mIntent);
        when(mIntent.getAction()).thenReturn(MediaConstants.MediaPopupAction.SOURCE_BUTTON3_CLICK);
        mediaPopupManager.handleBroadcastEvent(mIntent);
        when(mIntent.getAction()).thenReturn(MediaConstants.MediaPopupAction.SOURCE_BUTTON4_CLICK);
        mediaPopupManager.handleBroadcastEvent(mIntent);
        when(mIntent.getAction()).thenReturn(MediaConstants.MediaPopupAction.SOURCE_BUTTON5_CLICK);
        mediaPopupManager.handleBroadcastEvent(mIntent);
        when(mIntent.getAction()).thenReturn(MediaConstants.MediaPopupAction.SOURCE_BUTTON6_CLICK);
        mediaPopupManager.handleBroadcastEvent(mIntent);
        when(mIntent.getAction()).thenReturn(String.valueOf(0));
        mediaPopupManager.handleBroadcastEvent(mIntent);
    }


    @Test
    public void test_isPopupVisible() throws Exception {
        mPopupIdReceiptNoMap.put(1, 1);
        mPopupIdReceiptNoMap.put(2, 0);
        try {
            setPrivateField(mPopupIdReceiptNoMap, "mPopupIdReceiptNoMap");
        } catch (Exception e) {
            e.printStackTrace();
        }
        boolean isVisible = mPopupIdReceiptNoMap.containsKey(1);
        Assert.assertEquals(isVisible, mediaPopupManager.isPopupVisible(1));
    }

    @Test
    public void test_init() {
        mediaPopupManager.init(mContext);
    }

    /**
     * @brief Private Method to set private data member.
     */
    private void setPrivateField(Object field, String fieldname) throws Exception {
        Field privateField = mediaPopupManager.getClass().getDeclaredField(fieldname);
        privateField.setAccessible(true);
        privateField.set(field, field);
    }


    /**
     * Method to registerPopup.
     **/
    @Test
    public void test_registerPopup() throws Exception {
        Whitebox.invokeMethod(mediaPopupManager, "registerPopup", 1, 1);

        Whitebox.invokeMethod(mediaPopupManager, "registerPopup", -1, null, null);
    }

    /**
     * Method to getPopupId.
     **/
    @Test
    public void test_getPopupId() throws Exception {
        Whitebox.invokeMethod(mediaPopupManager, "getPopupId", 1);
    }

    /**
     * Method to unregisterPopup.
     **/
    @Test
    public void test_unregisterPopup() throws Exception {
        Whitebox.invokeMethod(mediaPopupManager, "unregisterPopup", 1);
    }

    /**
     * Method to setPopupPosition.
     **/
    @Test
    public void test_setPopupPosition() throws Exception {
        Whitebox.invokeMethod(mediaPopupManager, "setPopupPosition", 1, 1);
    }

    /**
     * Method to getSourceName.
     **/
    @Test
    public void test_getSourceName() throws Exception {
        for (int i = -1; i <= 10; i++) {
            Whitebox.invokeMethod(mediaPopupManager, "getSourceName", i);
        }
        Whitebox.invokeMethod(mediaPopupManager, "getSourceName", Constants.SourceType.DAB);
    }

    /**
     * Method to isWiredProjectionDeviceConnected.
     **/
    @Test
    public void test_isWiredProjectionDeviceConnected() throws Exception {
        Whitebox.invokeMethod(mediaPopupManager, "isWiredProjectionDeviceConnected", 1, 1, 1);
    }

    @Test
    public void test_updateMetadataString() throws Exception {
        Whitebox.invokeMethod(mediaPopupManager, "updateMetadataString", "testData");

        when(TextUtils.isEmpty("testData")).thenReturn(true);
        Whitebox.invokeMethod(mediaPopupManager, "updateMetadataString", "testData");
    }

    /**
     * Method to setPopupServiceBinder.
     **/
    @Test
    public void test_setPopupServiceBinder() throws Exception {
        IBinder binder = mock(IBinder.class);
        mediaPopupManager.setPopupServiceBinder(binder, mContext);

        mediaPopupManager.setPopupServiceBinder(null, mContext);
    }

    @Test
    public void test_getBtSourceIcon() throws Exception {
        Whitebox.invokeMethod(mediaPopupManager, "getBtSourceIcon");

        MediaHmiData mediaHmiData = mock(MediaHmiData.class);
        when(mediaHmiData.getEmergencyCallStatus()).thenReturn(0);
        Whitebox.invokeMethod(mediaPopupManager, "getBtSourceIcon");

        when(mediaHmiData.getEmergencyCallStatus()).thenReturn(Constants.EPhoneCallStatus.STARTED);
        Whitebox.invokeMethod(mediaPopupManager, "getBtSourceIcon");
    }

    /**
     * Method to test showMediaInfo.
     **/
    @Test
    public void test_showMediaInfo() throws Exception {
        resources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(resources);
        when(mediaPopupInfo.getMediaMetaData()).thenReturn(mock(MediaMetaData.class));
        mediaPopupManager.showMediaInfo(mediaPopupInfo, mMediaPopupCallback);


        when(mediaPopupInfo.getMediaMetaData()).thenReturn(null);
        mediaPopupManager.showMediaInfo(mediaPopupInfo, mMediaPopupCallback);

        when(mediaPopupInfo.getDeviceType()).thenReturn(Constants.DeviceType.PROJECTION_WIRED_CL);
        mediaPopupManager.showMediaInfo(mediaPopupInfo, mMediaPopupCallback);

        when(mediaPopupInfo.getDeviceType()).thenReturn(Constants.DeviceType.IPOD);
        mediaPopupManager.showMediaInfo(mediaPopupInfo, mMediaPopupCallback);

        when(mMediaPopupInfo.getPopupId()).thenReturn(1);
        when(mPopupIdReceiptNoMap.containsKey(1)).thenReturn(false);
        mediaPopupManager.showMediaInfo(mMediaPopupInfo, mMediaPopupCallback);

    }

    /**
     * Method to test showInfoWithImageWithoutButton.
     **/
    @Test
    public void test_showInfoWithImageWithoutButton() throws Exception {
        resources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(resources);
        mediaPopupManager.showInfoWithImageWithoutButton(mediaPopupInfo, mMediaPopupCallback);

        when(mediaPopupInfo.getPopupId()).thenReturn(MediaConstants.MediaPopupId.KEY_SENSE_VOL_LIMIT);
        mediaPopupManager.showInfoWithImageWithoutButton(mediaPopupInfo, mMediaPopupCallback);

        when(mPopupIdReceiptNoMap.containsKey(anyInt())).thenReturn(true);
        mediaPopupManager.showInfoWithImageWithoutButton(mediaPopupInfo, mMediaPopupCallback);

        when(mMediaPopupInfo.getPopupId()).thenReturn(16);
        when(mPopupIdReceiptNoMap.containsKey(16)).thenReturn(true);
        mediaPopupManager.showInfoWithImageWithoutButton(mMediaPopupInfo, mMediaPopupCallback);

        doThrow(RemoteException.class).when(mPopupManager).update(anyInt(), any());
        mediaPopupManager.showInfoWithImageWithoutButton(mMediaPopupInfo, mMediaPopupCallback);
    }

    /**
     * Method to test showButtonlessPopup.
     **/
    @Test
    public void test_showButtonlessPopup() throws Exception {
        when(mContext.getResources()).thenReturn(mock(Resources.class));
        when(mPopupManager.createIntent()).thenReturn(mock(Intent.class));
        when(mMediaPopupInfo.getPopupId()).thenReturn(1);
        when(mPopupIdReceiptNoMap.containsKey(1)).thenReturn(false);
        mediaPopupManager.showButtonlessPopup(mMediaPopupInfo, mMediaPopupCallback);

        when(mMediaPopupInfo.getCloseableStatus()).thenReturn(MediaConstants.MediaPopupCloseableStatus.NOT_CLOSEABLE);
        mediaPopupManager.showButtonlessPopup(mMediaPopupInfo, mMediaPopupCallback);

        doThrow(RemoteException.class).when(mPopupManager).show(any(), any());
        Whitebox.setInternalState(mediaPopupManager,"mPopupManager",mPopupManager);
        mediaPopupManager.showButtonlessPopup(mMediaPopupInfo, mMediaPopupCallback);

    }

    /**
     * Method to test showPopup.
     **/
    @Test
    public void testshowPopup() throws Exception {
        when(mMediaPopupInfo.getButtonText()).thenReturn(new String[3]);
        when(mPopupManager.createIntent()).thenReturn(mock(Intent.class));
        when(mContext.getResources()).thenReturn(mock(Resources.class));
        when(mMediaPopupInfo.getPopupType()).thenReturn(MediaConstants.MediaPopupType.TWO_BUTTON);
        mediaPopupManager.showPopup(mMediaPopupInfo, mediaPopupListener);
        when(mMediaPopupInfo.getPopupType()).thenReturn(MediaConstants.MediaPopupType.SOURCE_POPUP);
        mediaPopupManager.showPopup(mMediaPopupInfo, mediaPopupListener);
        when(mMediaPopupInfo.getPopupType()).thenReturn(MediaConstants.MediaPopupType.INFO_POPUP);
        mediaPopupManager.showPopup(mMediaPopupInfo, mediaPopupListener);
        when(mMediaPopupInfo.getPopupType()).thenReturn(MediaConstants.MediaPopupType.BUTTON_LESS_WITH_IMG_POPUP);
        mediaPopupManager.showPopup(mMediaPopupInfo, mediaPopupListener);
        when(mMediaPopupInfo.getPopupType()).thenReturn(-1);
        mediaPopupManager.showPopup(mMediaPopupInfo, mediaPopupListener);
        mediaPopupManager.showPopup(null, null);
    }

}