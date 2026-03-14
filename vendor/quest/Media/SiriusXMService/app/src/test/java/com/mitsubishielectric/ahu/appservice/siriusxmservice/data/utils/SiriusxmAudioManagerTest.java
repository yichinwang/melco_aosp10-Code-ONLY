package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.content.Context;
import android.media.AudioManager;
import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief SiriusXM testing class file for SiriusxmAudioManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({
        SiriusxmAudioManager.class,
        LogUtility.class,
        AudioModeManager.class,
        ExtSrvManager.class
})
@PowerMockListener(AnnotationEnabler.class)
public class SiriusxmAudioManagerTest {
    //Field mExtSrvManager of type ExtSrvManager - was not mocked since Mockito doesn't mock a Final class when 'mock-maker-inline' option is not set
    //Field mAudioModeManager of type AudioModeManager - was not mocked since Mockito doesn't mock a Final class when 'mock-maker-inline' option is not set

    /**
     * Member variable to keep instance of SiriusxmAudioManager.
     */
    @InjectMocks
    SiriusxmAudioManager siriusxmAudioManager;

    /**
     *  Member variable to keep the value for AudioModeManager
     */
    @Mock
    private AudioModeManager mAudioModeManager;

    /**
     *  Member variable to keep the value for IBinder.
     */
    @Mock
    private IBinder audioBinder;

    /**
     *  Member variable to keep the value for context
     */
    @Mock
    private Context mContext;

    /**
     * Member variable for keeping the value for ExtSrvManager
     */
    @Mock
    ExtSrvManager mExtSrvManager;

    /**
     * Member variable for keeping the int  TYPE
     */
    public static final int TYPE = 2;

    /**
     * Member variable for keeping the value for LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the value for AudioManager
     */
    @Mock
    private AudioManager mAudioManager;

    /**
     * Member variable for keeping the value for  AudioModeManager.Callback<AudioModeManager.ResultIgnoringVolumeChange>
     */
    @Mock
    private AudioModeManager.Callback<AudioModeManager.ResultIgnoringVolumeChange> mResultIgnoringVolumeChangeCallback;

    /**
     * @brief Method which initializes mocks.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(AudioModeManager.class);
        try {
            Field stepExprField = siriusxmAudioManager.getClass().getDeclaredField("mLogUtility");
            FieldSetter.setField(siriusxmAudioManager, stepExprField, mLogUtility);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, e.getMessage());
        }
        mAudioManager = mock(AudioManager.class);
    }

    /**
     * @brief Method to initialize audio manager.
     */
    @Test
    public void testInit() {
        siriusxmAudioManager.init(null, mExtSrvManager);
    }

    /**
     * @brief Method to play confirmation tone.
     */
    @Test
    public void testPlayConfirmationTone() throws Exception {
        siriusxmAudioManager.playConfirmationTone(0);
        mAudioModeManager.playConfirmationTone(0);
    }

    /**
     * @brief Method to test bindExtService.
     */
    @Test
    public void testBindExtService() {
        siriusxmAudioManager.bindExtService(audioBinder);
    }

    /**
     * @brief Method to  test getInstance
     */
    @Test
    public void test_getRadioAudioManagerInstance() throws Exception {
        SiriusxmAudioManager result = SiriusxmAudioManager.getSiriusxmAudioManagerInstance();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to  test getInstance if not null
     */
    @Test
    public void test_getRadioAudioManagerInstanceNotNull() throws Exception {
        try {
            Field stepExprField = siriusxmAudioManager.getClass().getDeclaredField("sRadioAudioManager");
            FieldSetter.setField(siriusxmAudioManager, stepExprField, siriusxmAudioManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, e.getMessage());
        }
        SiriusxmAudioManager result = SiriusxmAudioManager.getSiriusxmAudioManagerInstance();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to  test playConfirmationTone
     */
    @Test
    public void test_playConfirmationTone() {
        try {
            Field stepExprField = siriusxmAudioManager.getClass().getDeclaredField("mAudioModeManager");
            FieldSetter.setField(siriusxmAudioManager, stepExprField, mAudioModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, e.getMessage());
        }
        siriusxmAudioManager.playConfirmationTone(TYPE);
    }

    /**
     * @brief Method to play Alert.
     */
    @Test
    public void testPlayAlert() throws Exception {
        siriusxmAudioManager.playAlert(0);
    }

    /**
     * @brief Method to play sound effect.
     */
    @Test
    public void testPlaySoundEffect() throws Exception {
        when(mContext.getSystemService(Context.AUDIO_SERVICE)).thenReturn
                (mAudioManager);
        siriusxmAudioManager.playSoundEffect(0);
    }

    /**
     * @brief Method to disable volume.
     */
    @Test
    public void testDisableVolume() throws Exception {
        siriusxmAudioManager.disableVolumeChange();
    }

    /**
     * @brief Method to  test enableVolumeChange
     */
    @Test
    public void test_enableVolumeChange() {
        try {
            Field stepExprField = siriusxmAudioManager.getClass().getDeclaredField("mAudioModeManager");
            FieldSetter.setField(siriusxmAudioManager, stepExprField, mAudioModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, e.getMessage());
        }
        siriusxmAudioManager.enableVolumeChange();
        verify(mAudioModeManager, atLeast(1)).requestIgnoringVolumeChange(AudioModeManager.MUTE_OFF,
                AudioModeManager.VOLUME_GROUP_ENTERTAINMENT, mResultIgnoringVolumeChangeCallback);
    }

    /**
     * @brief Method to  test disableVolumeChange
     */
    @Test
    public void test_disableVolumeChange() {
        try {
            Field stepExprField = siriusxmAudioManager.getClass().getDeclaredField("mAudioModeManager");
            FieldSetter.setField(siriusxmAudioManager, stepExprField, mAudioModeManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, e.getMessage());
        }
        siriusxmAudioManager.disableVolumeChange();
        verify(mAudioModeManager, atLeast(0)).requestIgnoringVolumeChange(AudioModeManager.MUTE_ON,
                AudioModeManager.VOLUME_GROUP_ENTERTAINMENT, mResultIgnoringVolumeChangeCallback);
    }

    /**
     * @brief Method to test enable volume.
     */
    @Test
    public void testEnableVolume() throws Exception {
        siriusxmAudioManager.enableVolumeChange();
    }

    /**
     * @brief Method to test requestSiriusXmMuteState.
     */
    @Test
    public void testRequestSiriusXmMuteState() {
        siriusxmAudioManager.requestSiriusXmMuteState();
    }

    /**
     * @brief Method to test changeSiriusXmMute.
     */
    @Test
    public void testChangeSiriusXmMute() {
        siriusxmAudioManager.changeSiriusXmMute(1);
    }

    /**
     * @brief Method to test unMuteAudio .
     */
    @Test
    public void testUnmuteAudio() {
        siriusxmAudioManager.unMuteAudio();
    }
}