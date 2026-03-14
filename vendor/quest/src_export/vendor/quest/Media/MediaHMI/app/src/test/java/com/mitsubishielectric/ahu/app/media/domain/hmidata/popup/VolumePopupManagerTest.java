/**
 * @file        VolumePopupManagerTest.java
 * @brief       This file contains the test cases for VolumePopupManager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Austin Renitez C
 */


package com.mitsubishielectric.ahu.app.media.domain.hmidata.popup;

import android.content.Context;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.MixedPresetModelImpl;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.hmi.support.volume.VolumeManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import junit.framework.Assert;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.when;

/**
 * @brief All the test cases for methods in the VolumePopupManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MixedPresetModelImpl.class,
        LogUtility.class,
        MediaHmiServiceInterface.class, VolumePopupManager.class,
        VolumeManager.class, ServiceInterfaceManager.class})


public class VolumePopupManagerTest {



    /**
     * Variable for VolumePopupManager instance
     */

    VolumePopupManager mVolumePopupManager;

    /**
     * Mock for VolumeManager
     */
    private VolumeManager mVolumeManager;

    /**
     * saving current volume levels
     */
    private int[] mCurrentVolumes = new int[] {1,2,3,4,5};;

    /**
     * Variable to store mock object of MediaHmiData
     */
    @Mock
    MediaHmiData mMediaHmiData;

    /**
     * Mock for ServiceInterfaceManager
     */
    @Mock
    private ServiceInterfaceManager mServiceInterfaceManager;

    /**
     * Mock for MediaHmiSettingsServiceInterface
     */
    @Mock
    MediaHmiSettingsServiceInterface mMediaHmiSettingsServiceInterface;

    /**
     * Mock for VolumeData
     */
    @Mock
    VolumeData mVolumeData;

    /**
     * Mock for Context
     */
    @Mock
    Context mContext;

    /**
     * Mock for LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Member variable for keeping Group icons
     */
    private final VolumeManager.EVolumeGroup[] mVolumeGroupOrder = { VolumeManager.EVolumeGroup.VOLUME_GROUP_ENTERTAINMENT,
            VolumeManager.EVolumeGroup.VOLUME_GROUP_PHONE,
            VolumeManager.EVolumeGroup.VOLUME_GROUP_RINGTONE,
            VolumeManager.EVolumeGroup.VOLUME_GROUP_NAVIGATION,
            VolumeManager.EVolumeGroup.VOLUME_GROUP_VR, };

    /**
     * @brief Method which initialize mocks
     * @throws Exception : Handles exception
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID)).thenReturn(mLogUtility);
        mVolumePopupManager = VolumePopupManager.getInstance();
        mVolumeManager = PowerMockito.mock(VolumeManager.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        getReflectPrivateField(mVolumePopupManager.getClass(), "mVolumeManager").set(mVolumePopupManager,
                mVolumeManager);
        setReflectPrivateField("mCurrentVolumes").set(mVolumePopupManager, mCurrentVolumes);
    }

    /**
     * @brief Function to test onAttachedToService
     */
    @Test
    public void test_onAttachedToService() {
        Mockito.when(mVolumeManager.isAttached()).thenReturn(true);
        mVolumePopupManager.onAttachedToService();

    }

    /**
     * @brief Function to test onDropDownClick
     */
    @Test
    public void test_onDropDownClick() {
        PowerMockito.when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
        when(ServiceInterfaceManager.getInstance().getMediaHmiData()).thenReturn(mMediaHmiData);
        when(mMediaHmiData.getApplicationType()).thenReturn(MediaConstants.ApplicationType.MEDIA_HMI);
        PowerMockito.when(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface()).thenReturn(mMediaHmiSettingsServiceInterface);
        mVolumePopupManager.onDropDownClick();
        mMediaHmiSettingsServiceInterface.getAllVolumeLevel(Constants.VolumeRequest.REQ_VOL_POPUP_GET);
        Mockito.verify(mMediaHmiSettingsServiceInterface, atLeastOnce()).getAllVolumeLevel(Constants.VolumeRequest.REQ_VOL_POPUP_GET);
    }

    /**
     * @brief Function to test onDropDownClick
     */
    @Test
    public void test_onDropDownClick_false() {
        PowerMockito.when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
        when(ServiceInterfaceManager.getInstance().getMediaHmiData()).thenReturn(mMediaHmiData);
        when(mMediaHmiData.getApplicationType()).thenReturn(MediaConstants.ApplicationType.MEDIA_WIDGET);
        PowerMockito.when(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface()).thenReturn(null);
        mVolumePopupManager.onDropDownClick();
        mMediaHmiSettingsServiceInterface.getAllVolumeLevel(Constants.VolumeRequest.REQ_VOL_POPUP_GET);
        Mockito.verify(mMediaHmiSettingsServiceInterface, atLeastOnce()).getAllVolumeLevel(Constants.VolumeRequest.REQ_VOL_POPUP_GET);
    }

    /**
     * @brief Function to test onGroupChangeVolume
     * @throws Exception : Handles Exception
     */
    @Test
    public void test_onGroupChangeVolume() throws Exception {
        int volumeGroup = 2;
        int volumeLevel = 10;
        PowerMockito.when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
        when(ServiceInterfaceManager.getInstance().getMediaHmiData()).thenReturn(mMediaHmiData);
        when(mMediaHmiData.getApplicationType()).thenReturn(MediaConstants.ApplicationType.MEDIA_HMI);
        PowerMockito.when(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface()).thenReturn(mMediaHmiSettingsServiceInterface);
        PowerMockito.whenNew(VolumeData.class).withAnyArguments().thenReturn(mVolumeData);
        mVolumePopupManager.onGroupChangeVolume(volumeGroup, volumeLevel);
        mMediaHmiSettingsServiceInterface.setVolumeGroupVolLevel(mVolumeData);
        Mockito.verify(mMediaHmiSettingsServiceInterface, atLeastOnce()).setVolumeGroupVolLevel(mVolumeData);
    }

    /**
     * @brief Function to test onGroupChangeVolume
     * @throws Exception : Handles Exception
     */
    @Test
    public void test_onGroupChangeVolume_false() throws Exception {
        int volumeGroup = 2;
        int volumeLevel = 10;
        PowerMockito.when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
        when(ServiceInterfaceManager.getInstance().getMediaHmiData()).thenReturn(mMediaHmiData);
        when(mMediaHmiData.getApplicationType()).thenReturn(MediaConstants.ApplicationType.MEDIA_WIDGET);
        PowerMockito.when(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface()).thenReturn(mMediaHmiSettingsServiceInterface);
        PowerMockito.whenNew(VolumeData.class).withAnyArguments().thenReturn(mVolumeData);
        mVolumePopupManager.onGroupChangeVolume(volumeGroup, volumeLevel);
        mMediaHmiSettingsServiceInterface.setVolumeGroupVolLevel(mVolumeData);
        Mockito.verify(mMediaHmiSettingsServiceInterface, atLeastOnce()).setVolumeGroupVolLevel(mVolumeData);
    }

    /**
     * @brief Function to test init
     * @throws Exception : Handles Exception
     */
    @Test
    public void test_init() throws Exception {
        PowerMockito.whenNew(VolumeManager.class).withAnyArguments().thenReturn(mVolumeManager);
        PowerMockito.when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
        when(ServiceInterfaceManager.getInstance().getMediaHmiData()).thenReturn(mMediaHmiData);
        when(mMediaHmiData.getApplicationType()).thenReturn(MediaConstants.ApplicationType.MEDIA_HMI);
        mVolumePopupManager.init(mContext);
        VolumeManager volumeManager = (VolumeManager) getReflectPrivateField(mVolumePopupManager.getClass(),
                "mVolumeManager").get(mVolumePopupManager);
        Assert.assertEquals(volumeManager, mVolumeManager);
    }

    /**
     * @brief Function to test getInstance
     * @throws NoSuchFieldException : Handles NoSuchFieldException
     * @throws IllegalAccessException : Handles IllegalAccessException
     */
    @Test
    public void test_getInstance() throws NoSuchFieldException, IllegalAccessException {
        mVolumePopupManager = null;
        mVolumePopupManager = VolumePopupManager.getInstance();
        VolumePopupManager volumePopupManager = (VolumePopupManager) getReflectPrivateField(mVolumePopupManager.getClass(),
                "sVolumePopupManagerInstance").get(mVolumePopupManager);
        Assert.assertEquals(mVolumePopupManager, volumePopupManager);

    }

    /**
     * @brief Function to test show volume popup for Media
     */
    @Test
    public void test_showVolumePopup_Media() {
        int volumeGroup = 0;
        int volumeLevel = 10;
        Mockito.when(mVolumeManager.isAttached()).thenReturn(true);
        mVolumePopupManager.showVolumePopup(volumeGroup, volumeLevel);
    }

    /**
     * @brief Function to test show volume popup for Navigation
     */
    @Test
    public void test_showVolumePopup_Navi() {
        int volumeGroup = 1;
        int volumeLevel = 10;
        Mockito.when(mVolumeManager.isAttached()).thenReturn(true);
        mVolumePopupManager.showVolumePopup(volumeGroup, volumeLevel);
    }

    /**
     * @brief Function to test show volume popup for Phone
     */
    @Test
    public void test_showVolumePopup_Phone() {
        int volumeGroup = 2;
        int volumeLevel = 10;
        Mockito.when(mVolumeManager.isAttached()).thenReturn(true);
        mVolumePopupManager.showVolumePopup(volumeGroup, volumeLevel);
    }

    /**
     * @brief Function to test show volume popup for voice recognition
     */
    @Test
    public void test_showVolumePopup_Vr() {
        int volumeGroup = 3;
        int volumeLevel = 10;
        Mockito.when(mVolumeManager.isAttached()).thenReturn(true);
        mVolumePopupManager.showVolumePopup(volumeGroup, volumeLevel);
    }

    /**
     * @brief Function to test show volume popup for voice recognition
     */
    @Test
    public void test_showVolumePopup_PhoneRing() {
        int volumeGroup = 4;
        int volumeLevel = 10;
        Mockito.when(mVolumeManager.isAttached()).thenReturn(true);
        mVolumePopupManager.showVolumePopup(volumeGroup, volumeLevel);
    }

    /**
     * @brief Function to test showExpandedVolumePopup
     */
    @Test
    public void test_showExpandedVolumePopup() {
        int currentVolumeGroup = 0;
        int[] volumeLevel = {10, 10, 10, 10, 10};
        Mockito.when(mVolumeManager.isAttached()).thenReturn(true);
        mVolumePopupManager.showExpandedVolumePopup(currentVolumeGroup, volumeLevel);
    }

    /**
     * @brief Function to test onStop
     */
    @Test
    public void test_onStop() {
        Mockito.when(mVolumeManager.isAttached()).thenReturn(true);
        mVolumePopupManager.onStop();
        Mockito.verify( mVolumeManager, atLeastOnce()).onStop();
    }

    @Test
    public void test_onDetachedFromService(){
        mVolumePopupManager.onDetachedFromService();
    }

    /**
     * @brief Method to test updateScreenDimensions
     */
    @Test
    public void test_getActiveEVolumeGroup() throws Exception{
        String methodName = "getActiveEVolumeGroup";
        setReflectPrivateMethod(methodName, int.class).invoke(mVolumePopupManager,
                AudioModeManager.VOLUME_GROUP_ENTERTAINMENT);
    }

    /**
     * @brief Method to test updateScreenDimensions
     */
    @Test
    public void test_getActiveEVolumeGroup_default() throws Exception{
        String methodName = "getActiveEVolumeGroup";
        setReflectPrivateMethod(methodName, int.class).invoke(mVolumePopupManager,
                6);
    }

    /**
     * @brief Method to test updateScreenDimensions
     */
    @Test
    public void test_updateVolumeValues() throws Exception{
        String methodName = "updateVolumeValues";
        int[] volumeLevel = {1, -1, 3, 4, 5};
        setReflectPrivateMethod(methodName, int[].class).invoke(mVolumePopupManager,
                volumeLevel);
    }

    /**
     * @brief Method to test updateScreenDimensions
     */
    @Test
    public void test_updateVolumeValues_null() throws Exception{
        String methodName = "updateVolumeValues";
        int[] volumeLevel = null;
        setReflectPrivateMethod(methodName, int[].class).invoke(mVolumePopupManager,
                volumeLevel);
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void tearDown() {
        mVolumePopupManager = null;
    }

    /**
     * @brief Method for reflection of private variable.
     * @param classType class type variable
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field getReflectPrivateField(Class classType, String declarable)
            throws NoSuchFieldException {
        Field field = classType.getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**`
     * @brief Method for reflection of private method with parameter
     * @param name : Name of method to be used reflection
     * @param parameterTypes : Types of parameter in the method
     * @return Method : reflection of the method
     * @throws Exception : Handles unhandled exception
     */
    public Method setReflectPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mVolumePopupManager.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mVolumePopupManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    @Test
    public void  test_hideVolumePopup() {
        mVolumePopupManager.hideVolumePopup();
    }
}