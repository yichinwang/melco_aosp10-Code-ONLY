/**
 * @file        SourceSelectionModelImplAutoTest.java
 * @brief       This file contains test implementation of ShortcutSelectionModelImpl class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jimmy Venattu
 */
package com.mitsubishielectric.ahu.app.media.domain.model;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.Subject;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IShortcutSelectionPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.ShortcutData;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.when;

/**
 * @brief Test for ShortcutSelectionModelImpl class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ShortcutSelectionModelImpl.class})

public class ShortcutSelectionModelImplTest extends MediaBaseTest {
    /**
     * Variable to store mock object of IShortcutSelectionPresenter
     */
    @Mock
    IShortcutSelectionPresenter mSourceSelectionPresenter;
    /**
     * Variable to store mock object of IMediaBasePresenter
     */
    @Mock
    IMediaBasePresenter mMediaBasePresenter;
    /**
     * Variable to store mock object of ArrayList<Integer>
     */
    @Mock
    ArrayList<Integer> mEventList;
    /**
     * Variable to store mock object of ServiceInterfaceManager
     */
    @Mock
    ServiceInterfaceManager mServiceInterfaceManager;
    /**
     * Variable to store mock object of RadioHmiData
     */
    @Mock
    RadioHmiData mRadioHmiData;
    /**
     * Variable to store mock object of RadioHmiServiceInterface
     */
    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;
    /**
     * Variable to store mock object of MediaHmiServiceInterface
     */
    @Mock
    MediaHmiServiceInterface mMediaHmiServiceInterface;
    /**
     * Variable to store mock object of MediaHmiData
     */
    @Mock
    MediaHmiData mMediaHmiData;
    /**
     * Variable to store mock object of mServiceEventManager
     */
    @Mock
    ServiceEventManager mServiceEventManager;
    /**
     * Variable to store mock object of MediaHmiSettingsServiceInterface
     */
    @Mock
    MediaHmiSettingsServiceInterface mMediaHmiSettingsServiceInterface;
    /**
     * Variable to store mock object of ShortcutSelectionModelImpl
     */
    @InjectMocks
    ShortcutSelectionModelImpl mShortcutSelectionModelImpl;

    @Before
    public void setUp() throws Exception {
        super.setUp();
        MockitoAnnotations.initMocks(this);
        mServiceInterfaceManager = getServiceInterfaceManager();
    }

    /**
    * @breif Method to test addShortcut.
    */
    @Test
    public void testAddShortcut() throws Exception {
        mShortcutSelectionModelImpl.addShortcut("15", 0, MediaConstants.WIDGET_SIZE_H100_W50);
    }

    /**
    * @breif Method to test removeShortcut.
    */
    @Test
    public void testRemoveShortcut() throws Exception {
        mShortcutSelectionModelImpl.removeShortcut("shortcutId");
    }

    /**
    * @breif Method to test getShortcuts.
    */
    @Test
    public void testGetShortcuts() throws Exception {
        List<ShortcutData> expected = Arrays.asList(new ShortcutData(0, "15",
                MediaConstants.WIDGET_SIZE_H100_W50));
        when(mServiceInterfaceManager.getMediaHmiServiceInterface().getShortcuts())
                .thenReturn(expected);
        List<ShortcutData> result = mShortcutSelectionModelImpl.getShortcuts();
        Assert.assertEquals(expected, result);
    }

    /**
    * @breif Method to test getCurrentSourceState.
    */
    @Test
    public void testGetCurrentSourceState() throws Exception {
        SourceStateInfo stateInfo =  new SourceStateInfo(0);
        when(mShortcutSelectionModelImpl.getCurrentSourceState()).thenReturn(stateInfo);
        SourceStateInfo result = mShortcutSelectionModelImpl.getCurrentSourceState();
        Assert.assertEquals(stateInfo, result);
    }

    /**
    * @breif Method to test getConnectionStatus.
    */
    @Test
    public void testGetConnectionStatus() throws Exception {
        int result = mShortcutSelectionModelImpl.getConnectionStatus(0);
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test getConnectedDeviceType.
    */
    @Test
    public void testGetConnectedDeviceType() throws Exception {
        int result = mShortcutSelectionModelImpl.getConnectedDeviceType(0);
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test getJudgementState.
    */
    @Test
    public void testGetJudgementState() throws Exception {
        int result = mShortcutSelectionModelImpl.getJudgementState(0);
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test playConfirmationTone.
    */
    @Test
    public void testPlayConfirmationTone() throws Exception {
        mShortcutSelectionModelImpl.playConfirmationTone(0);
    }

    /**
    * @breif Method to test getProjectionType.
    */
    @Test
    public void testGetProjectionType() throws Exception {
        int result = mShortcutSelectionModelImpl.getProjectionType(0);
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test isProjection.
    */
    @Test
    public void testIsProjection() throws Exception {
        when( mShortcutSelectionModelImpl.isProjection(0)).thenReturn(true);
        boolean result = mShortcutSelectionModelImpl.isProjection(0);
        Assert.assertEquals(true, result);
    }

    /**
    * @breif Method to test isLastProjectionSource.
    */
    @Test
    public void testIsLastProjectionSource() throws Exception {
        when( mShortcutSelectionModelImpl.isLastProjectionSource(0)).thenReturn(true);
        boolean result = mShortcutSelectionModelImpl.isLastProjectionSource(0);
        Assert.assertEquals(true, result);
    }

    /**
    * @breif Method to test isLastProjectionSourceActive.
    */
    @Test
    public void testIsLastProjectionSourceActive() throws Exception {
        when(mShortcutSelectionModelImpl.isLastProjectionSourceActive()).thenReturn(true);
        boolean result = mShortcutSelectionModelImpl.isLastProjectionSourceActive();
        Assert.assertEquals(true, result);
    }

    /**
    * @breif Method to test getCurrentSourceState2.
    */
    @Test
    public void testGetCurrentSourceState2() throws Exception {
        SourceStateInfo stateInfo =  new SourceStateInfo(0);
        when( mShortcutSelectionModelImpl.getCurrentSourceState()).thenReturn(stateInfo);
        SourceStateInfo result = mShortcutSelectionModelImpl.getCurrentSourceState();
        Assert.assertEquals(stateInfo, result);
    }

    /**
    * @breif Method to test switchSource.
    */
    @Test
    public void testSwitchSource() throws Exception {
        mShortcutSelectionModelImpl.switchSource(0);
    }

    /**
    * @breif Method to test getSourceOrder.
    */
    @Test
    public void testGetSourceOrder() throws Exception {
        when(mShortcutSelectionModelImpl.getSourceOrder()).thenReturn(new int[]{0});
        int[] result = mShortcutSelectionModelImpl.getSourceOrder();
        Assert.assertArrayEquals(new int[]{0}, result);
    }
}