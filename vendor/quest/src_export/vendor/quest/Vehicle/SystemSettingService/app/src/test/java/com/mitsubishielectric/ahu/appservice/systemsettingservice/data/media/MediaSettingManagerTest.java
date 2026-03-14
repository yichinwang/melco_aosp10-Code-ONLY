/**
 * @file       MediaSettingManagerTest.java
 * @brief      This file contains the Junit test cases for MediaSettingManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.media;


import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaServiceCallback;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaSettingsInterface;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceInterface;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Class contains the JUnit test cases for MediaSettingManager class.
 * All the test cases for methods in the MediaSettingManager is included in this class.
 */

@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*","org.robolectric.*","android.*"})
@PrepareForTest({ })
public class MediaSettingManagerTest {

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();
    /**
     * Variable to store mocked object of IMediaSettingsInterface.
     */
    @Mock
    private IMediaSettingsInterface mMediaSettingsInterface;

    /**
     * Variable to store mocked object of Context.
     */
    @Mock
    private Context mContext;

    @Mock
    private LogUtility mLogUtility;

    /**
     * Variable to store mocked object of MediaSettingManager.
     */
    @InjectMocks
    private MediaSettingManager mMediaSettingManager;

    /**
     * Variable to store mock object of IMediaServiceCallback.
     */
    @Mock
    private IMediaServiceCallback mMediaServiceCallback;

    /**
     * Variable to store mocked object of IBinder.
     */
    @Mock
    IBinder iBinder;
    /**
     * Member variable to hold the instance of hash map containing kind and value
     */
    private HashMap<Integer, Integer> mProprtyValue = new HashMap<>();


    /**
     * Variable is used for instance of VolumeData class.
     */
    private VolumeData mVolumeData;

    /**
     * Variable is used for instance of VolumeLevel class.
     */
    private int[] mVolumeLevel = {Constants.INVALID_VALUE, Constants.INVALID_VALUE,
            Constants.INVALID_VALUE, Constants.INVALID_VALUE};

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in MediaSettingManager class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mMediaSettingManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mMediaSettingManager, value);

    }

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mVolumeData = new VolumeData(1, mVolumeLevel, 6);
        mMediaSettingManager = MediaSettingManager.getInstance();
        setPrivateField("mMediaSettingsInterface", mMediaSettingsInterface);
    }

    /**
     * Method to test getInstance.
     */
    @Test
    public void testGetInstance() {
        Object result = mMediaSettingManager.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * Method to test bindService.
     */
    @Test
    public void testBindService() {
        mMediaSettingManager.bindService(mContext);
    }

    /**
     * @brief Method to test the service connected.
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        when(IMediaServiceCallback.Stub.asInterface(iBinder)).thenReturn(mMediaServiceCallback);
        when(mMediaServiceCallback.getSettingsSyncConnection()).thenReturn(mMediaSettingsInterface);
        mMediaSettingManager.onServiceConnected(null, iBinder);
    }

    /**
     * @brief Method to test the service connected.
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {
        when(IMediaServiceCallback.Stub.asInterface(iBinder)).thenReturn(mMediaServiceCallback);
        when(mMediaServiceCallback.getSettingsSyncConnection()).thenReturn(mMediaSettingsInterface);
        setPrivateField("mMediaServiceCallback", mMediaServiceCallback);
        mMediaSettingManager.onServiceDisconnected(null);
    }

    /**
     * Method to test setDefaultVolumeLevel.
     */
    @Test
    public void test_setDefaultVolumeLevel() {
        mMediaSettingManager.setDefaultVolumeLevel();
    }


    /**
     * Method to test bindService with null MediaServiceCallback.
     */
    @Test
    public void testBindServiceInvalid() {
        mMediaServiceCallback = null;
        mMediaSettingManager.bindService(mContext);
    }

    /**
     * Method to test setProperty & getProperty for case BALANCE_FADE_BALANCE.
     */
    @Test
    public void testSetPropertyCaseBalanceFadeBalance() throws Exception {
      
        mMediaSettingManager.setProperty(199, 100);
        when(mMediaSettingsInterface.getBalanceFadeSettings()).thenReturn(new BalanceFadeValues(100, 100,
                100, 100.0f, 100.0f));
        int result = mMediaSettingManager.getProperty(199);
        Assert.assertEquals(100, result);
    }

    /**
     * Method to test setProperty & getProperty for case BALANCE_FADE_FADE.
     */
    @Test
    public void testSetPropertyCaseBalanceFadeFade() throws RemoteException {
        mMediaSettingManager.setProperty(200, 100);
        when(mMediaSettingsInterface.getBalanceFadeSettings()).thenReturn(new BalanceFadeValues(100, 100,
                100, 100.0f, 100.0f));
        int result = mMediaSettingManager.getProperty(200);
        Assert.assertEquals(100, result);
    }

    /**
     * Method to test setProperty & getProperty for case BALANCE_FADE_BALANCE_AXIS_POINT.
     */
    @Test
    public void testSetPropertyCaseBalanceFadeBalanceAxisPoint() throws RemoteException {
        mMediaSettingManager.setProperty(208, 100);
        when(mMediaSettingsInterface.getBalanceFadeSettings()).thenReturn(new BalanceFadeValues(100, 100,
                100, 100.0f, 100.0f));
        int result = mMediaSettingManager.getProperty(208);
        Assert.assertEquals(100, result);
    }

    /**
     * Method to test setProperty & getProperty for case BALANCE_FADE_FADE_AXIS_POINT.
     */
    @Test
    public void testSetPropertyCaseBalanceFadeFadeAxisPoint() throws RemoteException {
        mMediaSettingManager.setProperty(209, 100);
        when(mMediaSettingsInterface.getBalanceFadeSettings()).thenReturn(new BalanceFadeValues(100, 100,
                100, 100.0f, 100.0f));
        int result = mMediaSettingManager.getProperty(209);
        Assert.assertEquals(100, result);
    }

    /**
     * Method to test setProperty & getProperty for case EQUALIZER_BASS.
     */
    @Test
    public void testSetPropertyCaseEqualizerBass() throws RemoteException {
        mMediaSettingManager.setProperty(196, 100);
        when(mMediaSettingsInterface.getEqualizerSettings()).thenReturn(new EqualizerValues(100, 100,
                100));
        int result = mMediaSettingManager.getProperty(196);
        Assert.assertEquals(100, result);
    }

    /**
     * Method to test setProperty & getProperty for case EQUALIZER_MIDDLE.
     */
    @Test
    public void testSetPropertyCaseEqualizerMiddle() throws RemoteException {
        mMediaSettingManager.setProperty(197, 100);
        when(mMediaSettingsInterface.getEqualizerSettings()).thenReturn(new EqualizerValues(100, 100,
                100));
        int result = mMediaSettingManager.getProperty(197);
        Assert.assertEquals(100, result);
    }

    /**
     * Method to test setProperty & getProperty for case EQUALIZER_TERBLE
     */
    @Test
    public void test_setPropertyCaseEqualizerTerble() throws RemoteException {
        mMediaSettingManager.setProperty(198, 100);
        when(mMediaSettingsInterface.getEqualizerSettings()).thenReturn(new EqualizerValues(100, 100,
                100));
        int result = mMediaSettingManager.getProperty(198);
        Assert.assertEquals(100, result);
    }

    /**
     * Method to test setProperty & getProperty for case SPEED_ADJUSTED_VOLUME.
     */
    @Test
    public void testSetPropertyCaseSpeedAdjustedVolume() throws RemoteException {
        mMediaSettingManager.setProperty(188, 100);
        when(mMediaSettingsInterface.getSpeedAdjustedVolumeSettings()).thenReturn(100);
        int result = mMediaSettingManager.getProperty(188);
        Assert.assertEquals(100, result);
    }

    /**
     * Method to test setProperty & getProperty for case SURROUND_SOUND.
     */
    @Test
    public void testSetPropertyCaseSurroundSound() throws RemoteException {
        mMediaSettingManager.setProperty(189, 100);
        when(mMediaSettingsInterface.getSurroundSoundSettings()).thenReturn(100);
        int result = mMediaSettingManager.getProperty(189);
        Assert.assertEquals(100, result);
    }

    /**
     * Method to test setProperty & getProperty for case LOUDNESS.
     */
    @Test
    public void testSetPropertyCaseLoudness() throws RemoteException {
        mMediaSettingManager.setProperty(190, 100);
        when(mMediaSettingsInterface.getLoudnessSettings()).thenReturn(100);
        int result = mMediaSettingManager.getProperty(190);
        Assert.assertEquals(100, result);
    }

    /**
     * Method to test setProperty & getProperty for case AUX_VOLUME_OFFSET.
     */
    @Test
    public void testSetPropertyCaseAuxVolumeOffset() throws RemoteException {
        mMediaSettingManager.setProperty(191, 100);
        when(mMediaSettingsInterface.getAuxVolumeOffsetSettings()).thenReturn(100);
        int result = mMediaSettingManager.getProperty(191);
        Assert.assertEquals(100, result);
    }

    /**
     * Method to test setProperty & getProperty for case AUTO_PLAY.
     */
    @Test
    public void testSetPropertyCaseAutoPlay() throws RemoteException {
        mMediaSettingManager.setProperty(192, 100);
        when(mMediaSettingsInterface.getAutoPlaySettings()).thenReturn(100);
        int result = mMediaSettingManager.getProperty(192);
        Assert.assertEquals(100, result);
    }

    /**
     * Method to test setProperty & getProperty for case VOLUME_MEDIA.
     */
    @Test
    public void testSetPropertyCaseVolumeData() throws Exception {
        mMediaSettingManager.setProperty(203, 100);
        when(mMediaSettingsInterface.getVolumeAdjustmentFeatures(0)).thenReturn(100);
        mProprtyValue.put(VsmServiceInterfaceConstants.Kind.VOLUME_MEDIA, 203);
        setPrivateField("mProprtyValue", mProprtyValue);
        int result = mMediaSettingManager.getProperty(203);
        Assert.assertEquals(203, result);
    }

    /**
     * Method to test setProperty for case VOLUME_PHONE.
     */
    @Test
    public void testSetPropertyCaseVolumePhone() throws Exception {
        mMediaSettingManager.setProperty(202, 100);
        when(mMediaSettingsInterface.getVolumeAdjustmentFeatures(
                2)).thenReturn(100);
        mProprtyValue.put(VsmServiceInterfaceConstants.Kind.VOLUME_PHONE, 202);
        setPrivateField("mProprtyValue", mProprtyValue);
        int result = mMediaSettingManager.getProperty(202);
        Assert.assertEquals(202, result);
    }

    /**
     * Method to test setProperty for case VOLUME_NAVIGATION.
     */
    @Test
    public void testSetPropertyCaseVolumeNavigation() throws Exception {
        mMediaSettingManager.setProperty(204, 100);
        when(mMediaSettingsInterface.getVolumeAdjustmentFeatures(
                1)).thenReturn(100);
        mProprtyValue.put(VsmServiceInterfaceConstants.Kind.VOLUME_NAVIGATION, 204);
        setPrivateField("mProprtyValue", mProprtyValue);
        int result = mMediaSettingManager.getProperty(204);
        Assert.assertEquals(204, result);
    }

    /**
     * Method to test setProperty for case VOLUME_VOICE.
     */
    @Test
    public void testSetPropertyCaseVolumeVoice() throws Exception {
        mMediaSettingManager.setProperty(201, 100);
        when(mMediaSettingsInterface.getVolumeAdjustmentFeatures(
                3)).thenReturn(100);
        mProprtyValue.put(VsmServiceInterfaceConstants.Kind.VOLUME_VOICE, 201);
        setPrivateField("mProprtyValue", mProprtyValue);
        int result = mMediaSettingManager.getProperty(201);
        Assert.assertEquals(201, result);
    }


    /**
     * Method to test getProperty.
     */
    @Test
    public void test_getProperty() throws Exception {
        when(mMediaSettingsInterface.getEqualizerSettings()).thenReturn(new EqualizerValues(100, 100,
                100));
        when(mMediaSettingsInterface.getBalanceFadeSettings()).thenReturn(new BalanceFadeValues(100, 100,
                100, 100.0f, 100.0f));
        mProprtyValue.put(VsmServiceInterfaceConstants.Kind.VOLUME_VOICE, 201);
        mProprtyValue.put(VsmServiceInterfaceConstants.Kind.VOLUME_PHONE, 202);
        mProprtyValue.put(VsmServiceInterfaceConstants.Kind.VOLUME_MEDIA, 203);
        mProprtyValue.put(VsmServiceInterfaceConstants.Kind.VOLUME_NAVIGATION, 204);
        setPrivateField("mProprtyValue", mProprtyValue);
        for (int i = 188; i < 210; i++) {
            mMediaSettingManager.getProperty(i);
        }
    }

    /**
     * Method to test notifyRadioOffWithDoorStatus.
     */
    @Test
    public void test_notifyRadioOffWithDoorStatus() throws Exception {
        mMediaSettingManager.notifyRadioOffWithDoorStatus(0);

    }

    /**
     * Method to test notifyAutoOnRadioStatus.
     */
    @Test
    public void test_notifyAutoOnRadioStatus() throws Exception {
        mMediaSettingManager.notifyAutoOnRadioStatus(0);

    }

    /**
     * Method to test notifyVolumeAdjustment.
     */
    @Test
    public void test_notifyVolumeAdjustment() throws Exception {
        mMediaSettingManager.notifyVolumeAdjustment(0, 0);

    }

    /**
     * Method to test notifyAllVolumeLevel.
     */
    @Test
    public void test_notifyAllVolumeLevel() throws Exception {
        mVolumeData.setVolume(null);
        mMediaSettingManager.notifyAllVolumeLevel(mVolumeData);

    }
 /**
     * Method to test notifyAllVolumeLevel.
     */
    @Test
    public void test_getAllVolumeLevel() throws Exception {
        setPrivateField("mMediaSettingsInterface",null);
        mMediaSettingManager.getAllVolumeLevel();
        setPrivateField("mMediaSettingsInterface",mMediaSettingsInterface);
        doThrow(RemoteException.class).when(mMediaSettingsInterface).getAllVolumeLevel(Constants.VolumeRequest.REQ_VEH_VOL_ADJ_GET);
        mMediaSettingManager.getAllVolumeLevel();

    }

    /**
     * Method to test notifyAllVolumeLevel.
     */
    @Test
    public void test_notifyLoudnessStatus() throws Exception {
        mMediaSettingManager.notifyLoudnessStatus(1);
    }

    /**
     * Method to test notifyAllVolumeLevel.
     */
    @Test
    public void test_notifyAutoPlayStatus() throws Exception {
        mMediaSettingManager.notifyAutoPlayStatus(1);
    }

    /**
     * Method to test notifyAllVolumeLevel.
     */
    @Test
    public void test_onSurroundSoundAvailabilityChange() throws Exception {
        mMediaSettingManager.onSurroundSoundAvailabilityChange(true);
    }

    /**
     * Method to test notifyAllVolumeLevel.
     */
    @Test
    public void test_notifySurroundSoundStatus() throws Exception {
        mMediaSettingManager.notifySurroundSoundStatus(1);
    }

    /**
     * Method to test notifyAllVolumeLevel.
     */
    @Test
    public void test_notifySourceChange() throws Exception {
        mMediaSettingManager.notifySourceChange(5);
    }

    /**
     * Method to test isOptionAvailable.
     */
    @Test
    public void test_isOptionAvailable() throws Exception {
        for (int i = 186; i < 2048; i++) {
            mMediaSettingManager.isOptionAvailable(i);
        }
    }

    /**
     * @brief Method to test setDefaultValue method.
     */
    @Test
    public void test_setProperty() throws Exception {
        int[] setting = new int[]{199, 200, 208, 209, 196, 197, 188, 190, 191, 192, 203, 202, 204, 201, 1001};
        for (int i : setting) {
            if (i == 199) {
                doThrow(RemoteException.class).when(mMediaSettingsInterface).setBalanceSettings(2);

            }
            if (i == 200) {
                doThrow(RemoteException.class).when(mMediaSettingsInterface).setFadeSettings(2);

            }
            if (i == 208) {
                doThrow(RemoteException.class).when(mMediaSettingsInterface).setBalancePixelPosition(2);

            }
            if (i == 209) {
                doThrow(RemoteException.class).when(mMediaSettingsInterface).setFadePixelPosition(2);

            }
            if (i == 196) {
                doThrow(RemoteException.class).when(mMediaSettingsInterface).setEqualizerBassSettings(any());

            }
            if (i == 197) {
                doThrow(RemoteException.class).when(mMediaSettingsInterface).setEqualizerMiddleSettings(any());

            }
            if (i == 198) {
                doThrow(RemoteException.class).when(mMediaSettingsInterface).setEqualizerTrebleSettings(any());
            }
            if (i == 188) {
                doThrow(RemoteException.class).when(mMediaSettingsInterface).setSpeedAdjustedVolumeSettings(2);

            }
            if (i == 189) {
                doThrow(RemoteException.class).when(mMediaSettingsInterface).setSurroundSoundSettings(2);

            }
            if (i == 190) {
                doThrow(RemoteException.class).when(mMediaSettingsInterface).setLoudnessSettings(2);

            }
            if (i == 191) {
                doThrow(RemoteException.class).when(mMediaSettingsInterface).setAuxVolumeOffsetSettings(any());

            }
            if (i == 192) {
                doThrow(RemoteException.class).when(mMediaSettingsInterface).setAutoPlaySettings(2);

            }
            if (i == 203) {
                doThrow(RemoteException.class).when(mMediaSettingsInterface).setVolumeGroupVolLevel(any());

            }
            if (i == 202) {
                doThrow(RemoteException.class).when(mMediaSettingsInterface).setVolumeGroupVolLevel(any());

            }
            if (i == 204) {
                doThrow(RemoteException.class).when(mMediaSettingsInterface).setVolumeGroupVolLevel(any());

            }
            if (i == 201) {
                doThrow(RemoteException.class).when(mMediaSettingsInterface).setVolumeGroupVolLevel(any());

            }
            if (i == 1001) {
                doThrow(RemoteException.class).when(mMediaSettingsInterface).setVolumeGroupVolLevel(any());

            }
            mMediaSettingManager.setProperty(i, 2);

        }
    }


}








