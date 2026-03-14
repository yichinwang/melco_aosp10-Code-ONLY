/**
 * @file       SiriusxmHmiServiceInterfaceTest.java
 * @brief      This file contains test implementation of SiriusxmHmiServiceInterface class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Abhijith
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm;

import android.os.Handler;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.TestUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventHandler;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.radio.MixedPresetModelImpl;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LiveProgress;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmChannelContent;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ONE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ZERO;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for SiriusxmHmiServiceInterface class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({RadioHmiServiceInterface.class, ServiceInterfaceManager.class,
        ServiceEventHandler.class})
public class SiriusxmHmiServiceInterfaceTest {

    /**
     * Variable to store mock object of SiriusxmHmiServiceInterface.
     */
    @InjectMocks
    SiriusxmHmiServiceInterface mSiriusxmHmiServiceInterface;

    /**
     * Variable to store mock object of ISiriusxmServiceInterface.
     */
    @Mock
    ISiriusxmServiceInterface mSiriusxmServiceInterface;

    /**
     * Variable to store mock object of SiriusxmHmiData.
     */
    @Mock
    private SiriusxmHmiData mSiriusxmHmiData;

    /**
     * Variable to store invalid value.
     */
    int INVALID_VALUE = -1;

    /**
     * Variable to store object of positive boundary
     */
    private static final int TEAM_ID = 30;

    /**
     * Variable to store object of positive boundary
     */
    private static final int LEAGUE_ID = 20;

    /**
     * Variable to store mock object of ChannelInfo.
     */
    @Mock
    ChannelInfo mChannelInfo;

    /**
     * Variable to store mock object of MetadataInfo.
     */
    @Mock
    MetadataInfo mMetadataInfo;

    /**
     * Variable to store the mock object of SportsTeamAlertInfo.
     */
    @Mock
    SportsTeamAlertInfo mSportsTeamAlertInfo;

    /**
     * Variable to store object of ArtistSongAlertInfo list.
     */
    @Mock
    List<ArtistSongAlertInfo> mArtistSongAlertInfoList;

    /**
     * variable to store mock object of SiriusxmChannelContent.
     */
    @Mock
    private SiriusxmChannelContent mSiriusxmChannelContent;

    /**
     * variable to store mock object of RadioHmiData.
     */
    @Mock
    private RadioHmiData mRadioHmiData;

    /**
     * variable to store mock object of RadioHmiServiceInterface.
     */
    @Mock
    private RadioHmiServiceInterface mRadioHmiServiceInterface;

    /**
     * variable to store mock object of CategoryInfoList.
     */
    @Mock
    List<CategoryInfo> superCategoryInfoList;

    /**
     * ArrayList to store Preset list.
     */
    private List<SiriusxmPresetInfo> mPresetList= new ArrayList<SiriusxmPresetInfo>();

    /**
     * Variable to store object of ServiceInterfaceManager class.
     */
    private ServiceInterfaceManager mServiceInterfaceManager;

    /**
     * Variable to store object of SportsBanner list.
     */
    @Mock
    List<ChannelInfo> mSportBannerList;

    /**
     * Variable to store object of ServiceEventHandler.
     */
    ServiceEventHandler mServiceEventHandler;

    /**
     * @brief     Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        mSiriusxmHmiServiceInterface.initialize(mSiriusxmServiceInterface);
    }

    /**
     * @brief     Method to test initialize().
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_initialize() throws Exception {
        mSiriusxmHmiServiceInterface.initialize(mSiriusxmServiceInterface);
        Field mSiriusxmServiceInterfaceField = mSiriusxmHmiServiceInterface.getClass().getDeclaredField("mSiriusxmServiceInterface");
        mSiriusxmServiceInterfaceField.setAccessible(true);
        ISiriusxmServiceInterface mISiriusxmServiceInterface = (ISiriusxmServiceInterface) mSiriusxmServiceInterfaceField.get(mSiriusxmHmiServiceInterface);
        assertEquals(mSiriusxmServiceInterface, mISiriusxmServiceInterface);
    }

    /**
     * @brief     Method to test initialize() with null.
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_initialize_null() throws Exception {
        mSiriusxmHmiServiceInterface.initialize(null);
        Field mSiriusxmServiceInterfaceField = mSiriusxmHmiServiceInterface.getClass().getDeclaredField("mSiriusxmServiceInterface");
        mSiriusxmServiceInterfaceField.setAccessible(true);
        ISiriusxmServiceInterface mISiriusxmServiceInterface = (ISiriusxmServiceInterface) mSiriusxmServiceInterfaceField.get(mSiriusxmHmiServiceInterface);
        assertEquals(null, mISiriusxmServiceInterface);
    }

    /**
     * @brief     Method to test getCurrentMetadata().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getCurrentMetadata() throws RemoteException {
        Mockito.when(mSiriusxmServiceInterface.getCurrentMetaData()).thenReturn(mMetadataInfo);
        assertEquals(mMetadataInfo, mSiriusxmHmiServiceInterface.getCurrentMetaData());
    }

    /**
     * @brief     Method to test getCurrentMetadata() return exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getCurrentMetadata_exception() throws RemoteException {
        Mockito.when(mSiriusxmServiceInterface.getCurrentMetaData()).thenThrow(new RemoteException());
        assertEquals(null, mSiriusxmHmiServiceInterface.getCurrentMetaData());
    }

    /**
     * @brief     Method to test getCurrentMetadata() with return null.
     * @exception Exception: Handle unhandled exception.
     */
    @Test
    public void test_getCurrentMetadata_null() throws RemoteException {
        Mockito.when(mSiriusxmServiceInterface.getCurrentMetaData()).thenReturn(null);
        assertEquals(null, mSiriusxmHmiServiceInterface.getCurrentMetaData());
    }


    /**
     * @brief     Method to test getCurrentChannelInfo().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getCurrentChannelInfo() throws RemoteException {
        Mockito.when(mSiriusxmServiceInterface.getCurrentChannelInfo()).thenReturn(mChannelInfo);
        assertEquals(mChannelInfo, mSiriusxmHmiServiceInterface.getCurrentChannelInfo());
    }

    /**
     * @brief     Method to test getCurrentChannelInfo() returns exception
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_getCurrentChannelInfo_exception() throws RemoteException {
        Mockito.when(mSiriusxmServiceInterface.getCurrentChannelInfo()).thenThrow(new RemoteException());
        assertEquals(null, mSiriusxmHmiServiceInterface.getCurrentChannelInfo());
    }

    /**
     * @brief     Method to test getCurrentChannelInfo() with return null
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getCurrentChannelInfo_null() throws RemoteException {
        Mockito.when(mSiriusxmServiceInterface.getCurrentChannelInfo()).thenReturn(null);
        assertEquals(null, mSiriusxmHmiServiceInterface.getCurrentChannelInfo());
    }

    /**
     * @brief     Method to test seek with previous button press
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_seek_prev() throws RemoteException {
        mSiriusxmHmiServiceInterface.seek(Constants.SkipDirection.PREV, SiriusxmConstants.SeekMode.SEEK_FREQUENCY);
        verify(mSiriusxmServiceInterface, times(1)).requestTimeShift(Constants.SkipDirection.PREV);
    }

    /**
     * @brief     Method to test seek with next button press
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_seek_next() throws RemoteException {
        mSiriusxmHmiServiceInterface.seek(Constants.SkipDirection.NEXT, SiriusxmConstants.SeekMode.SEEK_FREQUENCY);
        verify(mSiriusxmServiceInterface, times(1)).requestTimeShift(Constants.SkipDirection.NEXT);
    }

    /**
     * @brief     Method to test seek with Invalid button
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_seek_invalid() throws RemoteException {
        mSiriusxmHmiServiceInterface.seek(INVALID_VALUE, SiriusxmConstants.SeekMode.SEEK_FREQUENCY);
        verify(mSiriusxmServiceInterface, times(1)).requestTimeShift(INVALID_VALUE);
    }

    /**
     * @brief     Method to test seek with null
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_seek_null() throws RemoteException {

        mSiriusxmHmiServiceInterface.seek(INVALID_VALUE, SiriusxmConstants.SeekMode.SEEK_FREQUENCY);
        verify(mSiriusxmServiceInterface, times(1)).requestTimeShift(INVALID_VALUE);
    }

    /**
     * @brief     Method to test getSuperCategoryList()
     * @exception RemoteException: Handle RemoteException
     */
    @Test
    public void test_getSuperCategoryList() throws RemoteException {
        mSiriusxmHmiServiceInterface.getSuperCategoryList();
        verify(mSiriusxmHmiData, times(1)).
                getSuperCategoryInfoList();
    }

    /**
     * @brief     Method to test tuneChannel() for handling Exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_tuneChannel_ForException() throws RemoteException {
        when(mSiriusxmServiceInterface.tuneChannel(22)).thenThrow(RemoteException.class);
        assertEquals(0, mSiriusxmHmiServiceInterface.tuneChannel(22));
    }

    /**
     * @brief     Method to test tuneChannel() to call at least once.
     * @exception RemoteException: Handles RemoteException.
     */
    @Test
    public void test_tuneChannel_ForVerify() throws Exception {
        mSiriusxmHmiServiceInterface.initialize(mSiriusxmServiceInterface);
        mServiceInterfaceManager = PowerMockito.mock(ServiceInterfaceManager.class);
        mServiceEventHandler = PowerMockito.mock(ServiceEventHandler.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
        PowerMockito.when(mServiceInterfaceManager.getRadioHmiData()).thenReturn(mRadioHmiData);
        PowerMockito.when(mServiceInterfaceManager.getRadioHmiServiceInterface()).thenReturn(mRadioHmiServiceInterface);
        PowerMockito.when(mServiceInterfaceManager.getServiceHandler()).thenReturn(mServiceEventHandler);
        mSiriusxmHmiServiceInterface.tuneChannel(22);
        verify(mSiriusxmServiceInterface, atLeastOnce()).tuneChannel(22);
    }

    /**
     * @brief     Method to test tuneChannel() for Invalid channel.
     * @exception IllegalAccessException: Handles IllegalAccessException.
     * @exception NoSuchFieldException  : Handles NoSuchFieldException.
     */
    @Test
    public void test_tuneChannel_ForInvalidChannel() throws IllegalAccessException,
            NoSuchFieldException {
        Field field = mSiriusxmHmiServiceInterface.getClass().getDeclaredField
                ("mSiriusxmServiceInterface");
        field.setAccessible(true);
        field.set(mSiriusxmHmiServiceInterface, null);
        assertEquals(0, mSiriusxmHmiServiceInterface.tuneChannel(20183));
    }

    /**
     * @brief     Method to test tuneChannel() for valid channel number.
     * @exception RemoteException: Handles RemoteException.
     */
    @Test
    public void test_tuneChannel_ForValidChannel() throws RemoteException ,IllegalAccessException,
            NoSuchFieldException {
        Field field = mSiriusxmHmiServiceInterface.getClass().getDeclaredField
                ("mSiriusxmServiceInterface");
        field.setAccessible(true);
        field.set(mSiriusxmHmiServiceInterface, null);
        when(mSiriusxmServiceInterface.tuneChannel(0)).thenReturn(0);
        assertEquals(0, mSiriusxmHmiServiceInterface.tuneChannel(0));
    }

    /**
     * @brief     Method to test getChannelInfo() to call at least once.
     * @exception RemoteException: Handles RemoteException.
     */
    @Test
    public void test_getChannelInfo_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.getCurrentChannelInfo();
        verify(mSiriusxmServiceInterface, atLeastOnce()).getCurrentChannelInfo();
    }

    /**
     * @brief Method to test getChannelInfo() to handle exception.
     */
    @Test
    public void test_getChannelInfo_ForException() {
        when(mSiriusxmHmiServiceInterface.getCurrentChannelInfo()).thenThrow(RemoteException
                .class);
        assertEquals(null, mSiriusxmHmiServiceInterface.getCurrentChannelInfo());
    }

    /**
     * @brief     Method to test getChannelInfo() for valid channel number.
     * @exception RemoteException: Handles RemoteException.
     */
    @Test
    public void test_getChannelInfo_ForValidChannel() throws RemoteException {
        when(mSiriusxmServiceInterface.getCurrentChannelInfo()).thenReturn(mChannelInfo);
        assertEquals(mChannelInfo, mSiriusxmHmiServiceInterface.
                getCurrentChannelInfo());
    }

    /**
     * @brief     Method to test getChannelInfo() for invalid channel number.
     * @exception NoSuchFieldException: Handles NoSuchFieldException.
     */
    @Test
    public void test_getChannelInfo_ForInvalidChannel() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mSiriusxmHmiServiceInterface.getClass().getDeclaredField
                ("mSiriusxmServiceInterface");
        field.setAccessible(true);
        field.set(mSiriusxmHmiServiceInterface, null);
        assertEquals(null, mSiriusxmHmiServiceInterface.
                getCurrentChannelInfo());
    }


    /**
     * @brief     Method to test getMetadata().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getMetadata() throws RemoteException {
        MetaData metadataInfo = null;
        when(mSiriusxmHmiServiceInterface.getMetaDataByChannelNumber(10, true)).thenReturn(metadataInfo);
        assertEquals(metadataInfo, mSiriusxmHmiServiceInterface.getMetaDataByChannelNumber(10, true));
    }

    /**
     * @brief     Method to test getMetadata().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getImageUriString() throws RemoteException {
        Mockito.when(mSiriusxmServiceInterface.getImageUriString(SiriusxmConstants.ImageType
                .CHANNEL_LOGO, 1)).thenReturn(null);
        assertEquals(null, mSiriusxmHmiServiceInterface.getImageUriString(SiriusxmConstants
                .ImageType.CHANNEL_LOGO, 1));
    }

    /**
     * @brief     Method to test getImageUriString() return exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getImageUriString_exception() throws RemoteException {
        Mockito.when(mSiriusxmServiceInterface.getImageUriString(SiriusxmConstants.ImageType
                .CHANNEL_LOGO, 1)).thenThrow(new RemoteException());
        assertEquals(null, mSiriusxmHmiServiceInterface.getImageUriString(SiriusxmConstants
                .ImageType.CHANNEL_LOGO, 1));
    }

    /**
     * @brief     Method to test method test_addSongAlert().
     * @exception RemoteException:        NoSuchFieldException exception for No Field errors.
     * @exception NoSuchFieldException:   NoSuchFieldException exception for No Field errors.
     * @exception IllegalAccessException: IllegalAccessException exception for
     *                                    IllegalAccessException errors.
     */
    @Test
    public void test_addSongAlert() throws RemoteException, NoSuchFieldException,
            IllegalAccessException {
        SiriusxmHmiServiceInterface spyInterface = Mockito.spy(new SiriusxmHmiServiceInterface
                (mSiriusxmHmiData));
        ISiriusxmServiceInterface mSiriusxmServiceInterface = Mockito.mock
                (ISiriusxmServiceInterface.class);
        setReflectPrivateField("mSiriusxmServiceInterface").set(spyInterface,
                mSiriusxmServiceInterface);
        spyInterface.addSongAlert(2);
        verify(mSiriusxmServiceInterface, atLeastOnce()).addSongAlert(2);
    }

    /**
     * @brief     Method to test method test_addSongAlertWithInvalidNumber().
     * @exception RemoteException : NoSuchFieldException exception for No Field errors.
     * @exception NoSuchFieldException : NoSuchFieldException exception for No Field errors.
     * @exception IllegalAccessException : IllegalAccessException exception for
     *                                     IllegalAccessException errors.
     */
    @Test
    public void test_addSongAlertWithInvalidNumber() throws RemoteException,
            NoSuchFieldException, IllegalAccessException {
        SiriusxmHmiServiceInterface spyInterface = Mockito.spy(new SiriusxmHmiServiceInterface
                (mSiriusxmHmiData));
        ISiriusxmServiceInterface mSiriusxmServiceInterface = Mockito.mock
                (ISiriusxmServiceInterface.class);
        setReflectPrivateField("mSiriusxmServiceInterface").set(spyInterface,
                mSiriusxmServiceInterface);
        spyInterface.addSongAlert(-1);
        verify(mSiriusxmServiceInterface, atLeastOnce()).addSongAlert(-1);
    }

    /**
     * @brief Method to test method test_addArtistAlert().
     * @exception RemoteException:        NoSuchFieldException exception for No Field errors.
     * @exception NoSuchFieldException:   NoSuchFieldException exception for No Field errors.
     * @exception IllegalAccessException: IllegalAccessException exception for
     *                                    IllegalAccessException errors.
     */
    @Test
    public void test_addArtistAlert() throws RemoteException, NoSuchFieldException,
            IllegalAccessException {
        SiriusxmHmiServiceInterface spyInterface = Mockito.spy(new SiriusxmHmiServiceInterface
                (mSiriusxmHmiData));
        ISiriusxmServiceInterface mSiriusxmServiceInterface = Mockito.mock
                (ISiriusxmServiceInterface.class);
        setReflectPrivateField("mSiriusxmServiceInterface").set(spyInterface,
                mSiriusxmServiceInterface);
        spyInterface.addArtistAlert(2);
        verify(mSiriusxmServiceInterface, atLeastOnce()).addArtistAlert(2);
    }

    /**
     * @brief Method to test method test_addArtistAlertWithInvalidNumber().
     * @exception RemoteException:        NoSuchFieldException exception for No Field errors.
     * @exception NoSuchFieldException:   NoSuchFieldException exception for No Field errors.
     * @exception IllegalAccessException: IllegalAccessException exception for
     *                                    IllegalAccessException errors.
     */
    @Test
    public void test_addArtistAlertWithInvalidNumber() throws RemoteException,
            NoSuchFieldException, IllegalAccessException {
        SiriusxmHmiServiceInterface spyInterface = Mockito.spy(new SiriusxmHmiServiceInterface
                (mSiriusxmHmiData));
        ISiriusxmServiceInterface mSiriusxmServiceInterface = Mockito.mock
                (ISiriusxmServiceInterface.class);
        setReflectPrivateField("mSiriusxmServiceInterface").set(spyInterface,
                mSiriusxmServiceInterface);
        spyInterface.addArtistAlert(-1);
        verify(mSiriusxmServiceInterface, atLeastOnce()).addArtistAlert(-1);
    }

    /**
     * @brief  Method for reflection of private variable.
     * @param  declarable name of the declared variable.
     * @return object of the reflection field.
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException.
     */
    public Field setReflectPrivateField(String declarable) throws NoSuchFieldException {
        Field field = mSiriusxmHmiServiceInterface.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief      Method to test getArtistAndSongAlerts() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getArtistAndSongAlerts_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.getArtistAndSongAlerts();
        verify(mSiriusxmServiceInterface, atLeastOnce()).getArtistAndSongAlerts();
    }

    /**
     * @brief     Method to test getArtistAndSongAlerts() for valid.
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_getArtistAndSongAlerts_ForValid() throws IllegalAccessException,
            NoSuchFieldException, RemoteException {
        Field field = mSiriusxmHmiServiceInterface.getClass().getDeclaredField
                ("mSiriusxmServiceInterface");
        field.setAccessible(true);
        field.set(mSiriusxmHmiServiceInterface, null);
        when(mSiriusxmServiceInterface.getArtistAndSongAlerts()).thenReturn
                (mArtistSongAlertInfoList);
        assertEquals(mArtistSongAlertInfoList, mSiriusxmServiceInterface.getArtistAndSongAlerts());
    }

    /**
     * @brief     Method to test getArtistAndSongAlerts() for Null.
     * @exception IllegalAccessException: Handles IllegalAccessException.
     * @exception NoSuchFieldException  : Handles NoSuchFieldException.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getArtistAndSongAlerts_ForNull() throws IllegalAccessException,
            NoSuchFieldException, RemoteException {
        Field field = mSiriusxmHmiServiceInterface.getClass().getDeclaredField
                ("mSiriusxmServiceInterface");
        field.setAccessible(true);
        field.set(mSiriusxmHmiServiceInterface, null);
        when(mSiriusxmServiceInterface.getArtistAndSongAlerts()).thenReturn(null);
        assertEquals(null, mSiriusxmServiceInterface.getArtistAndSongAlerts());
    }

    /**
     * @brief Method to test removeArtistAndSongAlert() to handle exception.
     */
    @Test
    public void test_removeArtistAndSongAlert_ForException() {
        when(mSiriusxmHmiServiceInterface.removeArtistAndSongAlert(3)).thenThrow(RemoteException
                .class);
        assertEquals(-1, mSiriusxmHmiServiceInterface.removeArtistAndSongAlert(3));
    }

    /**
     * @brief     Method to test removeArtistAndSongAlert() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_removeArtistAndSongAlert_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.removeArtistAndSongAlert(10);
        verify(mSiriusxmServiceInterface, times(1)).removeArtistAndSongAlert(10);
    }

    /**
     * @brief Method to test enableOrDisableArtistAndSongAlert() to handle exception.
     */
    @Test
    public void test_enableOrDisableArtistAndSongAlert_ForException() {
        when(mSiriusxmHmiServiceInterface.enableOrDisableArtistAndSongAlert(SiriusxmConstants
                .AlertNotifications.ENABLE, 10)).thenThrow(RemoteException.class);
        assertEquals(-1, mSiriusxmHmiServiceInterface.enableOrDisableArtistAndSongAlert
                (SiriusxmConstants.AlertNotifications.ENABLE, 10));
    }

    /**
     * @brief     Method to test enableOrDisableArtistAndSongAlert() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_enableOrDisableArtistAndSongAlert_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.enableOrDisableArtistAndSongAlert(SiriusxmConstants
                .AlertNotifications.ENABLE, 10);
        verify(mSiriusxmServiceInterface, times(1)).enableOrDisableArtistAndSongAlert
                (SiriusxmConstants.AlertNotifications.ENABLE, 10);
    }

    /**
     * @brief     Method to test getServiceState() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getServiceState_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.getServiceState();
        verify(mSiriusxmServiceInterface, atLeastOnce()).getServiceState();
    }

    /**
     * @brief     Method to test getFilteredCategoryList() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getFilteredCategoryList_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.getFilteredCategoryList("Sports");
        verify(mSiriusxmServiceInterface, atLeastOnce()).getFilteredCategoryList("Sports");
    }

    /**
     * @brief     Method to test getFilteredChannelList() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getFilteredChannelList_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.getFilteredChannelList("Music", "Pop");
        verify(mSiriusxmServiceInterface, atLeastOnce()).getFilteredChannelList("Music", "Pop");
    }

    /**
     * @brief     Method to test initializeLiveSportsInfoList() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_initializeLiveSportsInfoList_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.initializeLiveSportsInfoList();
        verify(mSiriusxmServiceInterface, atLeastOnce()).getLiveSportsChannelList();
    }

    /**
     * @brief     Method to test intializeChannelInfoList() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_intializeChannelInfoList_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.intializeChannelInfoList();
        List<ChannelInfo> channelInfoList = new ArrayList<>();
        verify(mSiriusxmHmiData, atLeastOnce()).setChannelList(channelInfoList);
    }

    /**
     * @brief     Method to test getCurrentArtistAndSongAlertDetails() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getCurrentArtistAndSongAlertDetails_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.getCurrentArtistAndSongAlertDetails();
        verify(mSiriusxmServiceInterface, atLeastOnce()).getCurrentArtistAndSongAlertDetails();
    }

    /**
     * @brief     Method to test initializeSuperCategoryInfoList() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_initializeSuperCategoryInfoList_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.initializeSuperCategoryInfoList();
        verify(mSiriusxmServiceInterface).getSuperCategoryList();
    }

    /**
     * @brief     Method to test enableArtistAndSongAlertAll() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_enableArtistAndSongAlertAll_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.enableArtistAndSongAlertAll(SiriusxmConstants
                .AlertNotifications.ENABLE);
        verify(mSiriusxmServiceInterface, atLeastOnce()).enableArtistAndSongAlertAll
                (SiriusxmConstants.AlertNotifications.ENABLE);
    }

    /**
     * @brief     Method to test getRelatedChannelList() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getRelatedChannelList_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.getRelatedChannelList();
        verify(mSiriusxmServiceInterface, atLeastOnce()).getRelatedChannelList();
    }

    /**
     * @brief     Method to test getCurrentArtistSongAlertCount() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getCurrentArtistSongAlertCount_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.getCurrentArtistSongAlertCount();
        verify(mSiriusxmServiceInterface, atLeastOnce()).getCurrentArtistSongAlertCount();
    }

    /**
     * @brief     Method to test getForYouList() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getForYouList_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.getForYouList();
        verify(mSiriusxmServiceInterface, atLeastOnce()).getForYouList();
    }

    /**
     * @brief     Method to test requestPlayState() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_requestPlayState_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.requestPlayState(SiriusxmConstants.PlayState.PLAY);
        verify(mSiriusxmServiceInterface, atLeastOnce()).requestPlayState(SiriusxmConstants
                .PlayState.PLAY);
    }

    /**
     * @brief     Method to test getCurrentPlayState() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getCurrentPlayState_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.getCurrentPlayState();
        verify(mSiriusxmServiceInterface, atLeastOnce()).getCurrentPlayState();
    }

    /**
     * @brief     Method to test getSportsLeagueList() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getSportsLeagueList_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.getSportsLeagueList();
        verify(mSiriusxmServiceInterface, atLeastOnce()).getAllSportsLeague();
    }

    /**
     * @brief     Method to test getSportsLeagueList() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getSportsLeagueTeamList_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.getSportsLeagueTeamList(LEAGUE_ID);
        verify(mSiriusxmServiceInterface, atLeastOnce()).getSportTeamForLeague(LEAGUE_ID);
    }

    /**
     * @brief     Method to test getSportsLeagueList() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getSportsAlerts_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.getSportsAlerts();
        verify(mSiriusxmServiceInterface, atLeastOnce()).getAllSportTeamAlerts();
    }

    /**
     * @brief     Method to test getSportsLeagueList() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_removeSportsTeamAlert_ForVerify() throws RemoteException {
        when(mSiriusxmHmiServiceInterface.removeSportsTeamAlert(TEAM_ID, LEAGUE_ID , 2)).thenReturn(CONST_ZERO);
        Assert.assertEquals(CONST_ZERO,mSiriusxmHmiServiceInterface.removeSportsTeamAlert(TEAM_ID, LEAGUE_ID, 3));
    }

    /**
     * @brief     Method to test getSportsLeagueList() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_addNewSportsTeamAlerts() throws RemoteException {
        SportsTeamAlertInfo sportsTeamAlertInfo = new SportsTeamAlertInfo();
        sportsTeamAlertInfo.setLeagueId(20);
        sportsTeamAlertInfo.setTeamId(30);
        mSiriusxmHmiServiceInterface.addNewSportsTeamAlerts(sportsTeamAlertInfo, 0);
        verify(mSiriusxmServiceInterface, atLeastOnce()).addSportsTeamAlert(sportsTeamAlertInfo.getTeamId()
                ,sportsTeamAlertInfo.getLeagueId(), 0);
    }

    /**
     * @brief Method to test setTuneStart() for true.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setTuneStart_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.setTuneStart(true);
        verify(mSiriusxmServiceInterface, atLeastOnce()).setTuneStart(true);
    }

    /**
     * @brief Method to test setBlockExplicit() for true.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setBlockExplicit_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.setBlockExplicit(true);
        verify(mSiriusxmServiceInterface, atLeastOnce()).setBlockExplicit(true);
    }

    /**
     * @brief Method to test getTuneStart() for exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getTuneStart_ForException() {
        when(mSiriusxmHmiServiceInterface.getTuneStart()).thenThrow(RemoteException.class);
        assertEquals(0, mSiriusxmHmiServiceInterface.getTuneStart());
    }

    /**
     * @brief Method to test getBlockExplicit() for exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getBlockExplicit_ForException() {
        when(mSiriusxmHmiServiceInterface.getBlockExplicit()).thenThrow(RemoteException.class);
        assertEquals(0, mSiriusxmHmiServiceInterface.getBlockExplicit());
    }

    /**
     * @brief Method to test getTuneStart() for true.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getTuneStatrt_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.getTuneStart();
        verify(mSiriusxmServiceInterface, atLeastOnce()).getTuneStart();
    }

    /**
     * @brief Method to test getBlockExplicit() for true.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getBlockExplicit_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.getBlockExplicit();
        verify(mSiriusxmServiceInterface, atLeastOnce()).getBlockExplicit();
    }

    /**
     * @brief Method to test setTuneStart() for exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setTuneStart_ForException() {
        when(mSiriusxmHmiServiceInterface.setTuneStart(true)).thenThrow(RemoteException.class);
        assertEquals(0, mSiriusxmHmiServiceInterface.setTuneStart(true));
    }

    /**
     * @brief Method to test setBlockExplicit() for exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setBlockExplicit_ForException() {
        when(mSiriusxmHmiServiceInterface.setBlockExplicit(true)).thenThrow(RemoteException.class);
        assertEquals(0, mSiriusxmHmiServiceInterface.setBlockExplicit(true));
    }


    /**
     * @brief Method to test showSubscriptionModal() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_showSubscriptionModal_ForVerify() throws RemoteException {
        Mockito.when(mSiriusxmServiceInterface.getServiceState()).thenReturn(SiriusxmConstants.ServiceState.READY);
        mSiriusxmHmiServiceInterface.showSubscriptionModal();
        verify(mSiriusxmServiceInterface, atLeastOnce()).getContactPhoneNumber();
    }

    /**
     * @brief Method to test showSubscriptionModal() for exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_showSubscriptionModal_ForException() throws RemoteException {
        when(mSiriusxmHmiServiceInterface.showSubscriptionModal())
                .thenThrow(RemoteException.class);
        assertEquals(0, mSiriusxmHmiServiceInterface.showSubscriptionModal());
    }

    /**
     * @brief Method to test getRadioId() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getRadioId_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.getRadioId();
        verify(mSiriusxmServiceInterface, atLeastOnce()).getRadioId();
    }

    /**
     * @brief Method to test getRadioId() for exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getRadioId_ForException() throws RemoteException {
        when(mSiriusxmHmiServiceInterface.getRadioId())
                .thenThrow(RemoteException.class);
        assertEquals("", mSiriusxmHmiServiceInterface.getRadioId());
    }

    /**
     * @brief Method to test showUpsellModal() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_showUpsellModal_ForVerify() throws RemoteException {
        Mockito.when(mSiriusxmServiceInterface.getServiceState()).thenReturn(SiriusxmConstants.ServiceState.READY);
        mSiriusxmHmiServiceInterface.showUpsellModal();
        verify(mSiriusxmServiceInterface, atLeastOnce()).getContactPhoneNumber();
    }

    /**
     * @brief Method to test showUpsellModal() for exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_showUpsellModal_ForException() throws RemoteException {
        when(mSiriusxmHmiServiceInterface.showUpsellModal())
                .thenThrow(RemoteException.class);
        assertEquals(0, mSiriusxmHmiServiceInterface.showUpsellModal());
    }

    /**
     * @brief Method to test getChannelAvailabilability().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getChannelAvailabilability_ForVerify() throws RemoteException {
        when(mSiriusxmHmiServiceInterface.getChannelAvailabilability(100L)).thenReturn(true);
        assertEquals(true, mSiriusxmHmiServiceInterface.getChannelAvailabilability(100L));
    }

    /**
     * @brief Method to test getChannelAvailabilability() for exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getChannelAvailabilability_ForException() throws RemoteException {
        when(mSiriusxmHmiServiceInterface.getChannelAvailabilability(10L))
                .thenThrow(RemoteException.class);
        assertEquals(false, mSiriusxmHmiServiceInterface.getChannelAvailabilability(10L));
    }

    /**
     * @brief Method to test setAllNotifications().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setAllNotifications_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.setAllNotifications(SiriusxmConstants.AlertNotifications.ENABLE);
        verify(mSiriusxmServiceInterface, atLeastOnce()).setAllNotifications(SiriusxmConstants.AlertNotifications.ENABLE);
    }

    /**
     * @brief Method to test getAllNotifications() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getAllNotifications_ForVerify() {
        when(mSiriusxmHmiServiceInterface.getAllNotifications())
                .thenReturn(SiriusxmConstants.ApiResult.RESULT_SUCCESS);
        assertEquals(SiriusxmConstants.ApiResult.RESULT_SUCCESS, mSiriusxmHmiServiceInterface.getAllNotifications());
    }

    /**
     * @brief Method to test getAllNotifications() for exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getAllNotifications_ForException() throws RemoteException {
        when(mSiriusxmHmiServiceInterface.getAllNotifications())
                .thenThrow(RemoteException.class);
        assertEquals(0, mSiriusxmHmiServiceInterface.getAllNotifications());
    }

    /**
     * @brief Method to test getContactPhoneNumber() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getContactPhoneNumber_ForVerify() {
        when(mSiriusxmHmiServiceInterface.getContactPhoneNumber())
                .thenReturn(SiriusxmConstants.ApiResult.RESULT_FAIL);
        assertEquals(SiriusxmConstants.ApiResult.RESULT_FAIL, mSiriusxmHmiServiceInterface.getContactPhoneNumber());
    }

    /**
     * @brief Method to test getAllNotifications() for exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getContactPhoneNumber_ForException() throws RemoteException {
        when(mSiriusxmHmiServiceInterface.getContactPhoneNumber())
                .thenThrow(RemoteException.class);
        assertEquals(0, mSiriusxmHmiServiceInterface.getContactPhoneNumber());
    }

    /**
     * @brief Method to test getAllArtistAndSongAlertStatus() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getAllArtistAndSongAlertStatus_ForVerify() {
        when(mSiriusxmHmiServiceInterface.getAllArtistAndSongAlertStatus())
                .thenReturn(SiriusxmConstants.ApiResult.RESULT_SUCCESS);
        assertEquals(SiriusxmConstants.ApiResult.RESULT_SUCCESS, mSiriusxmHmiServiceInterface.getAllArtistAndSongAlertStatus());
    }

    /**
     * @brief Method to test getAllArtistAndSongAlertStatus() for exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getAllArtistAndSongAlertStatus_ForException() throws RemoteException {
        when(mSiriusxmHmiServiceInterface.getAllArtistAndSongAlertStatus())
                .thenThrow(RemoteException.class);
        assertEquals(0, mSiriusxmHmiServiceInterface.getAllArtistAndSongAlertStatus());
    }

    /**
     * @brief Method to test getAllSportsTeamAlertStatus() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getAllSportsTeamAlertStatus_ForVerify() {
        when(mSiriusxmHmiServiceInterface.getAllSportsTeamAlertStatus())
                .thenReturn(SiriusxmConstants.ApiResult.RESULT_SUCCESS);
        assertEquals(SiriusxmConstants.ApiResult.RESULT_SUCCESS, mSiriusxmHmiServiceInterface
                .getAllSportsTeamAlertStatus());
    }

    /**
     * @brief Method to test getAllSportsTeamAlertStatus() for exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getAllSportsTeamAlertStatus_ForException() throws RemoteException {
        when(mSiriusxmHmiServiceInterface.getAllSportsTeamAlertStatus())
                .thenThrow(RemoteException.class);
        assertEquals(0, mSiriusxmHmiServiceInterface.getAllSportsTeamAlertStatus());
    }

    /**
     * @brief Method to test addSportsTeamAlert() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_addSportsTeamAlert_ForVerify() {
        when(mSiriusxmHmiServiceInterface.addSportsTeamAlert(10,2, 0))
                .thenReturn(SiriusxmConstants.ApiResult.RESULT_SUCCESS);
        assertEquals(SiriusxmConstants.ApiResult.RESULT_SUCCESS, mSiriusxmHmiServiceInterface
                .addSportsTeamAlert(10, 2, 0));
    }

    /**
     * @brief Method to test addSportsTeamAlert() for exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_addSportsTeamAlert_ForException() throws RemoteException {
        when(mSiriusxmHmiServiceInterface.addSportsTeamAlert(10,4, 1)).thenReturn(-1);
        assertEquals(0, mSiriusxmHmiServiceInterface.addSportsTeamAlert(10, 4, 2));
    }

    /**
     * @brief Method to test getCurrentSportsAlertDetails() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getCurrentSportsAlertDetails_ForVerify() {
        when(mSiriusxmHmiServiceInterface.getCurrentSportsAlertDetails())
                .thenReturn(SiriusxmConstants.ApiResult.RESULT_SUCCESS);
        assertEquals(SiriusxmConstants.ApiResult.RESULT_SUCCESS, mSiriusxmHmiServiceInterface
                .getCurrentSportsAlertDetails());
    }

    /**
     * @brief Method to test getCurrentSportsAlertDetails() for exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getCurrentSportsAlertDetails_ForException() throws RemoteException {
        when(mSiriusxmHmiServiceInterface.getCurrentSportsAlertDetails())
                .thenThrow(RemoteException.class);
        assertEquals(-1, mSiriusxmHmiServiceInterface.getCurrentSportsAlertDetails());
    }


    /**
     * @brief Method to test getSubscriptionStatus() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getSubscriptionStatus_ForVerify() {
        when(mSiriusxmHmiServiceInterface.getSubscriptionStatus())
                .thenReturn(SiriusxmConstants.ApiResult.RESULT_FAIL);
        assertEquals(SiriusxmConstants.ApiResult.RESULT_FAIL, mSiriusxmHmiServiceInterface
                .getSubscriptionStatus());
    }

    /**
     * @brief Method to test getSubscriptionStatus() for exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getSubscriptionStatus_ForException() throws RemoteException {
        when(mSiriusxmHmiServiceInterface.getSubscriptionStatus())
                .thenThrow(RemoteException.class);
        assertEquals(CONST_ZERO, mSiriusxmHmiServiceInterface.getSubscriptionStatus());
    }

    /**
     * @brief Method to test getSupportWebAddress() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getSupportWebAddress_ForVerify() throws Exception{
        mSiriusxmHmiServiceInterface.getSupportWebAddress();
    }

    /**
     * @brief Method to test getActivePhone() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getActivePhone_ForVerify() {
        when(mSiriusxmHmiServiceInterface.getActivePhone())
                .thenReturn("0E:1C");
        assertEquals("0E:1C", mSiriusxmHmiServiceInterface
                .getActivePhone());
    }

    /**
     * @brief Method to test getActivePhone() for exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getActivePhone_ForException() throws RemoteException {
        when(mSiriusxmHmiServiceInterface.getActivePhone())
                .thenThrow(RemoteException.class);
        assertEquals("", mSiriusxmHmiServiceInterface.getActivePhone());
    }

    /**
     * @brief Method to test dial() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_dial_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.dial("0123","0E:1C");
        verify(mSiriusxmServiceInterface, atLeastOnce()).dial("0123","0E:1C");
    }

    /**
     * @brief Method to test isActiveCallAvailable() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_isActiveCallAvailable_ForVerify() {
        when(mSiriusxmHmiServiceInterface.isActiveCallAvailable())
                .thenReturn(true);
        assertEquals(true, mSiriusxmHmiServiceInterface
                .isActiveCallAvailable());
    }

    /**
     * @brief Method to test getCurrentLiveProgress for exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getCurrentLiveProgress_ForException() throws RemoteException {
        when(mSiriusxmHmiServiceInterface.getCurrentLiveProgress()).thenThrow(RemoteException
                .class);
        assertEquals(null, mSiriusxmHmiServiceInterface.getCurrentLiveProgress());
    }

    /**
     * @brief Method to test getCurrentLiveProgress for null.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_isActiveCallAvailable_ForException() throws RemoteException {
        when(mSiriusxmHmiServiceInterface.isActiveCallAvailable())
                .thenThrow(RemoteException.class);
        assertEquals(false, mSiriusxmHmiServiceInterface.isActiveCallAvailable());
    }

    /**
     * @brief Method to test getPresetList().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getPresetList() throws RemoteException{
        mSiriusxmHmiServiceInterface.getPresetList();
        when(mSiriusxmHmiServiceInterface.getPresetList()).thenReturn(mPresetList);
        assertEquals(mPresetList, mSiriusxmHmiServiceInterface.getPresetList());
    }

    /**
     * @brief Method to test getPresetList exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getPresetList_ForException() throws RemoteException{
        mSiriusxmHmiServiceInterface.getPresetList();
        when(mSiriusxmHmiServiceInterface.getPresetList()).thenThrow(RemoteException.class);
        assertEquals(null, mSiriusxmHmiServiceInterface.getPresetList());
    }

    /**
     * @brief     Method to test getPresetList() for invalid list.
     * @exception NoSuchFieldException: Handles NoSuchFieldException.
     */
    @Test
    public void test_getPresetList_ForInvalidList() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mSiriusxmHmiServiceInterface.getClass().getDeclaredField
                ("mSiriusxmServiceInterface");
        field.setAccessible(true);
        field.set(mSiriusxmHmiServiceInterface, null);
        assertEquals(null, mSiriusxmHmiServiceInterface.getPresetList());
    }

    /**
     * @brief Method to test getPresetList().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getPresetListVisibleItems() throws RemoteException{
        mSiriusxmHmiServiceInterface.getPresetListVisibleItems(15);
        when(mSiriusxmHmiServiceInterface.getPresetListVisibleItems(15)).
                thenReturn(mPresetList);
        assertEquals(mPresetList, mSiriusxmHmiServiceInterface.
                getPresetListVisibleItems(15));
    }

    /**
     * @brief Method to test getPresetList exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getPresetListVisibleItems_ForException() throws RemoteException{
        mSiriusxmHmiServiceInterface.getPresetListVisibleItems(15);
        when(mSiriusxmHmiServiceInterface.getPresetListVisibleItems(15)).
                thenThrow(RemoteException.class);
        assertEquals(mPresetList, mSiriusxmHmiServiceInterface.
                getPresetListVisibleItems(15));
    }

    /**
     * @brief     Method to test getPresetListVisibleItems() for invalid list.
     * @exception NoSuchFieldException: Handles NoSuchFieldException.
     */
    @Test
    public void test_getPresetListVisibleItems_ForInvalidList() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mSiriusxmHmiServiceInterface.getClass().getDeclaredField
                ("mSiriusxmServiceInterface");
        field.setAccessible(true);
        field.set(mSiriusxmHmiServiceInterface, null);
        assertEquals(mPresetList, mSiriusxmHmiServiceInterface.
                getPresetListVisibleItems(15));
    }

    /**
     * @brief Method to test storePreset.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_storePreset() throws Exception {
        when(mSiriusxmHmiServiceInterface.storePreset(CONST_ONE, mSiriusxmChannelContent)).
                thenReturn(CONST_ZERO);
        assertEquals(CONST_ZERO, mSiriusxmHmiServiceInterface.storePreset(CONST_ONE,
                mSiriusxmChannelContent));
    }

    /**
     * @brief     Method to test getPresetList() for invalid list.
     * @exception NoSuchFieldException: Handles NoSuchFieldException.
     */
    @Test
    public void test_storePreset_ForInvalidList() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mSiriusxmHmiServiceInterface.getClass().getDeclaredField
                ("mSiriusxmServiceInterface");
        field.setAccessible(true);
        field.set(mSiriusxmHmiServiceInterface, null);
        assertEquals(CONST_ZERO, mSiriusxmHmiServiceInterface.storePreset(CONST_ONE,
                mSiriusxmChannelContent));
    }

    /**
     * @brief Method to test storePreset channel.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_storePresetChannel() throws RemoteException {
        mSiriusxmChannelContent.setContentType(SiriusxmConstants.ChannelType.LIVE);
        when(mSiriusxmHmiServiceInterface.storePreset(CONST_ONE, mSiriusxmChannelContent)).
                thenReturn(CONST_ONE);
        when(mSiriusxmServiceInterface.storePreset(CONST_ONE,
                SiriusxmConstants.VehicleFavType.CHANNEL)).thenReturn(CONST_ONE);
        assertEquals(CONST_ONE, mSiriusxmHmiServiceInterface.storePreset(CONST_ONE,
                mSiriusxmChannelContent));
    }

    /**
     * @brief Method to test storePreset sports.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_storePresetSports() throws RemoteException {
        mSiriusxmChannelContent.setContentType(SiriusxmConstants.ChannelType.SPORTS);
        mSiriusxmChannelContent.setSelectedCategory(SiriusxmConstants.VehicleFavType.HOME_TEAM);
        when(mSiriusxmHmiServiceInterface.storePreset(CONST_ONE, mSiriusxmChannelContent)).
                thenReturn(CONST_ONE);
        when(mSiriusxmServiceInterface.storePreset(CONST_ONE,
                SiriusxmConstants.VehicleFavType.CHANNEL)).thenReturn(CONST_ONE);
        assertEquals(CONST_ONE, mSiriusxmHmiServiceInterface.storePreset(CONST_ONE,
                mSiriusxmChannelContent));
    }



    /**
     * @brief Method to test test_deletePreset_one() to zero.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_deletePresetOne() throws RemoteException {
        when(mSiriusxmHmiServiceInterface.deletePreset(CONST_ONE)).thenReturn(CONST_ONE);
        assertEquals(CONST_ONE, mSiriusxmHmiServiceInterface.deletePreset(CONST_ONE));
    }

    /**
     * @brief Method to test deletePreset when exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_deletePresetException() throws RemoteException {
        Mockito.when(mSiriusxmHmiServiceInterface.deletePreset(CONST_ONE)).
                thenThrow(new RemoteException());
        assertEquals(CONST_ZERO, mSiriusxmHmiServiceInterface.deletePreset(CONST_ONE));
    }

    /**
     * @brief Method to test tunePresetWithKey().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_tunePresetWithKey() throws RemoteException {
        when(mSiriusxmHmiServiceInterface.tunePresetWithKey(CONST_ONE)).thenReturn(CONST_ONE);
        assertEquals(CONST_ONE, mSiriusxmHmiServiceInterface.tunePresetWithKey(CONST_ONE));
    }

    /**
     * @brief Method to test tunePresetWithKey() for exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_tunePresetWithKey_forException()  {
        when(mSiriusxmHmiServiceInterface.tunePresetWithKey(CONST_ONE)).
                thenThrow(RemoteException.class);
        assertEquals(CONST_ZERO, mSiriusxmHmiServiceInterface.tunePresetWithKey(CONST_ONE));
    }

    /**
     * @brief Method to test getSiriusxmPreset().
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getSiriusxmPreset() throws RemoteException {
        mSiriusxmHmiServiceInterface.getSiriusxmPreset();
        when(mSiriusxmServiceInterface.getSiriusxmPreset()).thenReturn(CONST_ONE);
        assertEquals(CONST_ONE, mSiriusxmServiceInterface.getSiriusxmPreset());
    }

    /**
     * @brief Method to test getSiriusxmPreset() for ecxeption.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getSiriusxmPreset_forException() throws RemoteException {
        when(mSiriusxmServiceInterface.getSiriusxmPreset()).thenThrow(RemoteException.class);
        mSiriusxmHmiServiceInterface.getSiriusxmPreset();
    }



    /**
     * @brief Method to test getCurrentLiveProgress for null.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getCurrentLiveProgress_ForNull() throws RemoteException {
        when(mSiriusxmHmiServiceInterface.getCurrentLiveProgress()).thenReturn(null);
        assertEquals(null, mSiriusxmHmiServiceInterface.getCurrentLiveProgress());
    }

    /**
     * @brief Method to test getCurrentLiveProgress for Valid.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getCurrentLiveProgress_ForValid() throws RemoteException {
        LiveProgress liveProgress = new LiveProgress();
        when(mSiriusxmHmiServiceInterface.getCurrentLiveProgress()).thenReturn(liveProgress);
        assertEquals(liveProgress, mSiriusxmHmiServiceInterface.getCurrentLiveProgress());
    }
    /**
     * @brief     Method to test tuneToTeamBroadcast() for handling Exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_tuneToTeamBroadcast_ForException() throws RemoteException {
        when(mSiriusxmHmiServiceInterface.tuneToTeamBroadcast(SiriusxmConstants.BroadCast.AWAY))
                .thenThrow(RemoteException.class);
        assertEquals(0, mSiriusxmHmiServiceInterface
                .tuneToTeamBroadcast(SiriusxmConstants.BroadCast.AWAY));
    }

    /**
     * @brief     Method to test tuneToTeamBroadcast() for home team.
     * @exception RemoteException: Handles RemoteException.
     */
    @Test
    public void test_tuneToTeamBroadcast_homeTeam() throws RemoteException {
        mSiriusxmHmiServiceInterface.tuneToTeamBroadcast(SiriusxmConstants.BroadCast.HOME);
        verify(mSiriusxmServiceInterface, atLeastOnce())
                .tuneToTeamBroadcast(SiriusxmConstants.BroadCast.HOME);
    }

    /**
     * @brief  Method to test enableSportsAlert() for home team.
     */
    @Test
    public void test_enableSportsAlert() {
        SiriusxmHmiServiceInterface siriusxmHmiServiceInterface = spy(mSiriusxmHmiServiceInterface);
        siriusxmHmiServiceInterface.enableSportsAlert(SiriusxmConstants.BroadCast.HOME);
        verify(siriusxmHmiServiceInterface, atLeastOnce())
                .enableSportsAlert(SiriusxmConstants.BroadCast.HOME);
    }

    /**
     * @brief  Method to test enableSportsAlert() for home team.
     */
    @Test
    public void test_enableOrDisableTeamSportsAlerts() {
        SiriusxmHmiServiceInterface siriusxmHmiServiceInterface = spy(mSiriusxmHmiServiceInterface);
        siriusxmHmiServiceInterface.enableOrDisableTeamSportsAlerts(0,0);
        verify(siriusxmHmiServiceInterface, atLeastOnce())
                .enableOrDisableTeamSportsAlerts(0,0);
    }

    /**
     * @brief  Method to test enableSportsAlert() for home team.
     */
    @Test
    public void test_setUserMessageEventFeedback() throws RemoteException {
        mSiriusxmHmiServiceInterface.setUserMessageEventFeedback(0,  0);
        Mockito.verify(mSiriusxmServiceInterface, atLeastOnce())
                .setUserMessageEventFeedback(0,  0);
    }

    /**
     * @brief  Method to test enableSportsAlert() for home team.
     */
    @Test
    public void test_stopDirectTuneLiveUpdate() throws RemoteException {
        mSiriusxmHmiServiceInterface.stopDirectTuneLiveUpdate();
        Mockito.verify(mSiriusxmServiceInterface, atLeastOnce())
                .stopDirectTuneLiveUpdate();
    }




    /**
     * @brief     Method to test tuneToTeamBroadcast() for visitor team.
     * @exception RemoteException: Handles RemoteException.
     */
    @Test
    public void test_tuneToTeamBroadcast_visitorTeam() throws RemoteException {
        mSiriusxmHmiServiceInterface.tuneToTeamBroadcast(SiriusxmConstants.BroadCast.AWAY);
        verify(mSiriusxmServiceInterface, atLeastOnce())
                .tuneToTeamBroadcast(SiriusxmConstants.BroadCast.AWAY);
    }

    /**
     * @brief     Method to test tuneToTeamBroadcast() for Invalid value.
     * @exception IllegalAccessException: Handles IllegalAccessException.
     * @exception NoSuchFieldException  : Handles NoSuchFieldException.
     */
    @Test
    public void test_tuneToTeamBroadcast_ForInvalid() throws IllegalAccessException,
            NoSuchFieldException {
        Field field = mSiriusxmHmiServiceInterface.getClass().getDeclaredField
                ("mSiriusxmServiceInterface");
        field.setAccessible(true);
        field.set(mSiriusxmHmiServiceInterface, null);
        assertEquals(0, mSiriusxmHmiServiceInterface.tuneToTeamBroadcast(999));
    }

    /**
     * @brief     Method to test setCurrentMessageEventVisible().
     * @exception RemoteException: Handles RemoteException.
     */
    @Test
    public void test_setCurrentMessageEventVisible() throws RemoteException {
        mSiriusxmHmiServiceInterface.initialize(mSiriusxmServiceInterface);
        mSiriusxmHmiServiceInterface.setCurrentMessageEventVisible(4);
        verify(mSiriusxmServiceInterface, atLeastOnce())
                .setCurrentMessageEventVisible(4);
    }

    /**
     * @brief Method to test setCurrentMessageEventVisible when exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_setCurrentMessageEventVisible_ForException() throws RemoteException {
        Mockito.when(mSiriusxmHmiServiceInterface.setCurrentMessageEventVisible(3)).
                thenThrow(new RemoteException());
        mSiriusxmHmiServiceInterface.setCurrentMessageEventVisible(3);
        Mockito.verify(mSiriusxmServiceInterface, atLeastOnce()).setCurrentMessageEventVisible(3);
    }

    /**
     * @brief     Method to test setCurrentHighlightedIndex().
     * @exception RemoteException: Handles RemoteException.
     */
    @Test
    public void test_setCurrentHighlightedIndex() throws RemoteException {
        mSiriusxmHmiServiceInterface.setCurrentHighlightedIndex(10);
        verify(mSiriusxmServiceInterface, atLeastOnce())
                .setCurrentHighlightedIndex(10);
    }

    /**
     * @brief     Method to test addSportsTeamAlertState() for team alert state.
     * @exception RemoteException: Handles RemoteException.
     */
    @Test
    public void test_addSportsTeamAlertState() throws RemoteException {
        mSiriusxmHmiServiceInterface.addSportsTeamAlertState(10, 10, true);
        verify(mSiriusxmServiceInterface, atLeastOnce())
                .addSportsTeamAlertState(10, 10, true);
    }

    /**
     * @brief Method to test addSportsTeamAlertState when exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_addSportsTeamAlertState_ForException() throws RemoteException {
        Mockito.when(mSiriusxmHmiServiceInterface.addSportsTeamAlertState(10, 10,
                false)).thenThrow(new RemoteException());
        assertEquals(CONST_ZERO, mSiriusxmHmiServiceInterface.addSportsTeamAlertState(10,
                10, false));
    }

    /**
     * @brief     Method to test getLoadingStateInfo() content.
     * @exception RemoteException: Handles RemoteException.
     */
    @Test
    public void test_getLoadingStateInfo() throws RemoteException {
        mSiriusxmHmiServiceInterface.getLoadingStateInfo();
        verify(mSiriusxmServiceInterface, atLeastOnce())
                .getLoadingStateInfo();
    }

    /**
     * @brief Method to test getLoadingStateInfo when exception.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getLoadingStateInfo_ForException() throws RemoteException {
        Mockito.when(mSiriusxmHmiServiceInterface.getLoadingStateInfo()).thenThrow(new RemoteException());
        assertEquals(null, mSiriusxmHmiServiceInterface.getLoadingStateInfo());
    }

    /**
     * @brief Method to test getLoadingStateInfo for channel data.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getLoadingStateInfo_ForChannelData() throws RemoteException {
        ChannelData channelData = new ChannelData(20L, "Sxm Pops", "", "");
        Mockito.when(mSiriusxmHmiServiceInterface.getLoadingStateInfo()).thenReturn(channelData);
        assertEquals(channelData, mSiriusxmHmiServiceInterface.getLoadingStateInfo());
    }

    /**
     * @brief     Method to test getSportsBannerList() for verify.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getSportsBannerList_ForVerify() throws RemoteException {
        mSiriusxmHmiServiceInterface.getSportsBannerList();
        verify(mSiriusxmServiceInterface, atLeastOnce()).getSportsBannerList();
    }

    /**
     * @brief     Method to test getSportsBannerList() for valid.
     * @exception IllegalAccessException : Handles IllegalAccessException.
     * @exception NoSuchFieldException : Handles NoSuchFieldException.
     */
    @Test
    public void test_getSportsBannerList_ForValid() throws IllegalAccessException,
            NoSuchFieldException, RemoteException {
        Field field = mSiriusxmHmiServiceInterface.getClass().getDeclaredField
                ("mSiriusxmServiceInterface");
        field.setAccessible(true);
        field.set(mSiriusxmHmiServiceInterface, null);
        when(mSiriusxmServiceInterface.getSportsBannerList()).thenReturn
                (mSportBannerList);
        assertEquals(mSportBannerList, mSiriusxmServiceInterface.getSportsBannerList());
    }

    /**
     * @brief     Method to test getSportsBannerList() for Null.
     * @exception IllegalAccessException: Handles IllegalAccessException.
     * @exception NoSuchFieldException  : Handles NoSuchFieldException.
     * @exception RemoteException: Handle RemoteException.
     */
    @Test
    public void test_getSportsBannerList_ForNull() throws IllegalAccessException,
            NoSuchFieldException, RemoteException {
        Field field = mSiriusxmHmiServiceInterface.getClass().getDeclaredField
                ("mSiriusxmServiceInterface");
        field.setAccessible(true);
        field.set(mSiriusxmHmiServiceInterface, null);
        when(mSiriusxmServiceInterface.getSportsBannerList()).thenReturn(null);
        assertEquals(null, mSiriusxmServiceInterface.getSportsBannerList());
    }

    /**
     * @brief Method to test getImageUriCategoryString().
     */
    @Test
    public void test_getImageUriCategoryString(){
        String superCategoryName = "superCategoryName";
        mSiriusxmHmiServiceInterface.getImageUriCategoryString(1,superCategoryName);
    }

    /**
     * @brief Method to test isSiriusServiceBound().
     */
    @Test
    public void test_isSiriusServiceBound(){
        mSiriusxmHmiServiceInterface.isSiriusServiceBound();
    }

    /**
     * @brief Method to test tuneToNextOrPreviousChannel().
     */
    @Test
    public void test_tuneToNextOrPreviousChannel(){
        mSiriusxmHmiServiceInterface.tuneToNextOrPreviousChannel(1);
    }

    /**
     * @brief Method to test tuneChannelWithStep().
     */
    @Test
    public void test_tuneChannelWithStep(){
        mSiriusxmHmiServiceInterface.tuneChannelWithStep(1,1);
    }

    /**
     * @brief Method to test getCurrentChannelIndex().
     */
    @Test
    public void test_getCurrentChannelIndex(){
        mSiriusxmHmiServiceInterface.getCurrentChannelIndex();
    }

    /**
     * @brief Method to test setNowPlayUpdateReceiveFlag().
     */
    @Test
    public void test_setNowPlayUpdateReceiveFlag(){
        mSiriusxmHmiServiceInterface.setNowPlayUpdateReceiveFlag(true);
    }

    /**
     * @brief Method to test getNowPlayUpdateReceiveFlag().
     */
    @Test
    public void test_getNowPlayUpdateReceiveFlag(){
        mSiriusxmHmiServiceInterface.getNowPlayUpdateReceiveFlag();
    }

    /**
     * @brief Method to test getSiriusPresetList().
     */
    @Test
    public void test_getSiriusPresetList(){
        mSiriusxmHmiServiceInterface.getSiriusPresetList();
    }

    /**
     * @brief Method to test getFallBackStatus().
     */
    @Test
    public void test_getFallBackStatus(){
        mSiriusxmHmiServiceInterface.getFallBackStatus();
    }

    /**
     * @brief Method to test setReplayToggleState().
     */
    @Test
    public void test_setReplayToggleState() throws Exception{
        mSiriusxmHmiServiceInterface.setReplayToggleState(true);
    }

    /**
     * @brief Method to test getReplayToggleState().
     */
    @Test
    public void test_getReplayToggleState() throws Exception{
        mSiriusxmHmiServiceInterface.getReplayToggleState();
    }

    /**
     * @brief Method to test.
     */
    @Test
    public void test_getSoundState() throws Exception{
        String guid = "guid";
        mSiriusxmHmiServiceInterface.getSoundState();
        mSiriusxmHmiServiceInterface.setUserMessageEventFeedbackWithGuId(1,guid);
        mSiriusxmHmiServiceInterface.removeInboxMessage(guid);
        mSiriusxmHmiServiceInterface.getStartUpStatus();
        mSiriusxmHmiServiceInterface.getChannelInfoForDirectTune();
        mSiriusxmHmiServiceInterface.getChannelTunedStatus();
        mSiriusxmHmiServiceInterface.cancelTimeTracker();
    }

    /**
     * @brief Method to test playConfirmationTone().
     */
    @Test
    public void test_playConfirmationTone() throws Exception{
        mSiriusxmHmiServiceInterface.playConfirmationTone(1);
    }

    /**
     * @brief Method to test playAlert().
     */
    @Test
    public void test_playAlert() throws Exception{
        mSiriusxmHmiServiceInterface.playAlert(1);
    }

    /**
     * @brief Method to test playSoundEffect().
     */
    @Test
    public void test_playSoundEffect() throws Exception{
        mSiriusxmHmiServiceInterface.playSoundEffect(1);
    }

    /**
     * @brief Method to test setIgnstatus().
     */
    @Test
    public void test_setIgnstatus() throws Exception{
        mSiriusxmHmiServiceInterface.setIgnstatus(true);
    }

    /**
     * @brief Method to test getIgnstatus().
     */
    @Test
    public void test_getIgnstatus() throws Exception{
        mSiriusxmHmiServiceInterface.getIgnstatus();
    }

    /**
     * @brief Method to test initializeCategory().
     */
    @Test
    public void test_initializeCategory() throws Exception{
        List<CategoryInfo> superCategoryInfoList = new ArrayList<>();
        CategoryInfo categoryInfo = new CategoryInfo("Sports");
        superCategoryInfoList.add(categoryInfo);
        mSiriusxmHmiServiceInterface.initializeCategory(superCategoryInfoList);
    }

}