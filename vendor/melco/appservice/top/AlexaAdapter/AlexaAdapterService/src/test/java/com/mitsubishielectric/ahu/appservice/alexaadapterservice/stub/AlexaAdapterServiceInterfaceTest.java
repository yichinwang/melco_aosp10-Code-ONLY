/**
 * @file        AlexaAdapterServiceInterfaceTest.java
 * Class used to test alexa adapter service interface class.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.stub;

import android.content.Context;
import android.os.RemoteException;

import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.AlexaAdapterManager;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAdapterScreenListener;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterLog;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.Controller;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAdapterServiceInterface;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAppListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaMediaListener;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaPhoneListener;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.AlexaAdapterServiceManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaSamManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.PermissionManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.Collections;
import java.util.List;

/**
 * Class used to test alexa adapter service interface class.
 */

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterLog.class,
        LogdogCyclicData.class, AlexaAdapterServiceManager.class,
        IAlexaAdapterServiceInterface.Stub.class, IAlexaAdapterServiceInterface.class})
public class AlexaAdapterServiceInterfaceTest {

    /**
     * Variable to store the object of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Variable to store the instance of AlexaAdapterServiceManager.
     */
    private AlexaAdapterServiceManager mAlexaAdapterServiceManager;

    /**
     * Variable to store the instance of AlexaAdapterServiceInterface.
     */
    private AlexaAdapterServiceInterface mAlexaAdapterServiceInterface;

    /**
     * Method to setup each unit tests.
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        PowerMockito.mockStatic(AlexaAdapterServiceManager.class);
        PowerMockito.mockStatic(IAlexaAdapterServiceInterface.class);
        PowerMockito.mockStatic(IAlexaAdapterServiceInterface.Stub.class);
        PowerMockito.suppress(methodsDeclaredIn(IAlexaAdapterServiceInterface.class));
        PowerMockito.suppress(methodsDeclaredIn(IAlexaAdapterServiceInterface.Stub.class));
        AlexaAdapterLog logUtility = mock(AlexaAdapterLog.class);
        mContext = mock(Context.class);
        mAlexaAdapterServiceManager = mock(AlexaAdapterServiceManager.class);
        Whitebox.setInternalState(AlexaAdapterLog.class, "sAlexaLogUtils", logUtility);
        Whitebox.setInternalState(AlexaAdapterServiceManager.class, "sInstance",
                mAlexaAdapterServiceManager);
        Whitebox.setInternalState(mAlexaAdapterServiceManager, "mLogUtility",
                logUtility);
        when(AlexaAdapterServiceManager.getInstance())
                .thenReturn(mAlexaAdapterServiceManager);
        mAlexaAdapterServiceInterface = new AlexaAdapterServiceInterface();
        AlexaSamManager samManager = AlexaSamManager.getInstance();
        Whitebox.setInternalState(samManager, "mAdapterLog", logUtility);
        Whitebox.setInternalState(PermissionManager.getInstance(), "mContext", mContext);
    }

    /**
     * Method to test register alexa_app_listener.
     */
    @Test
    public void test_registerAlexaAppListener() {
        String packageName = AlexaAdapterManager.ALEXA_APP_PACKAGE_NAME;
        String mediaBrowserServiceClassName = AlexaAdapterManager.ALEXA_APP_BROWSER_CLASS_NAME;
        IAlexaAppListener listener = mock(IAlexaAppListener.class);
        mAlexaAdapterServiceInterface.registerAlexaAppListener(packageName,
                mediaBrowserServiceClassName, listener);
        verify(mAlexaAdapterServiceManager).registerAlexaAppListener(packageName,
                mediaBrowserServiceClassName, listener);
    }

    /**
     * Method to test un_register alexa_app_listener.
     */
    @Test
    public void test_unRegisterAlexaAppListener() {
        IAlexaAppListener iAlexaAppListener = mock(IAlexaAppListener.class);
        mAlexaAdapterServiceInterface.unRegisterAlexaAppListener(iAlexaAppListener);
        verify(mAlexaAdapterServiceManager).unRegisterAlexaAppListener(iAlexaAppListener);
    }

    /**
     * Method to test register alexa media_listener.
     */
    @Test
    public void test_registerAlexaMediaListener() {
        String packageName = AlexaAdapterManager.ALEXA_APP_PACKAGE_NAME;
        IAlexaMediaListener mediaListener = mock(IAlexaMediaListener.class);
        mAlexaAdapterServiceInterface.registerAlexaMediaListener(packageName, mediaListener);
        verify(mAlexaAdapterServiceManager).registerAlexaMediaListener(packageName, mediaListener);
    }

    /**
     * Method to test un_register alexa media_listener.
     */
    @Test
    public void test_unRegisterAlexaMediaListener() {
        IAlexaMediaListener listener = mock(IAlexaMediaListener.class);
        mAlexaAdapterServiceInterface.unRegisterAlexaMediaListener(listener);
        verify(mAlexaAdapterServiceManager).unRegisterAlexaMediaListener(listener);
    }

    /**
     * Method to test register alexa phone_listener.
     */
    @Test
    public void test_registerAlexaPhoneListener() {
        IAlexaPhoneListener listener = mock(IAlexaPhoneListener.class);
        mAlexaAdapterServiceInterface.registerAlexaPhoneListener(listener);
        verify(mAlexaAdapterServiceManager).registerAlexaPhoneListener(listener);
    }

    /**
     * Method to test un_register alexa_phone_listener.
     */
    @Test
    public void test_unRegisterAlexaPhoneListener() {
        IAlexaPhoneListener listener = mock(IAlexaPhoneListener.class);
        mAlexaAdapterServiceInterface.unRegisterAlexaPhoneListener(listener);
        verify(mAlexaAdapterServiceManager).unRegisterAlexaPhoneListener(listener);
    }

    /**
     * Method to test request auth_state.
     */
    @Test
    public void test_requestAuthState() {
        mAlexaAdapterServiceInterface.requestAuthState();
        verify(mAlexaAdapterServiceManager).requestAuthState();
    }

    /**
     * Method to test change audio_source.
     */
    @Test
    public void test_changeAudioSource() {
        mAlexaAdapterServiceInterface.changeAudioSource();
        verify(mAlexaAdapterServiceManager).changeAudioSource();
    }

    /**
     * Method to test change shuffle_mode.
     */
    @Test
    public void test_changeShuffleMode() {
        mAlexaAdapterServiceInterface.changeShuffleMode(true);
        verify(mAlexaAdapterServiceManager).changeShuffleMode(true);
    }

    /**
     * Method to test change loop_mode.
     */
    @Test
    public void test_changeLoopMode() {
        mAlexaAdapterServiceInterface.changeLoopMode(true);
        verify(mAlexaAdapterServiceManager).changeLoopMode(true);
    }

    /**
     * Method to test change thumb_up_state.
     */
    @Test
    public void test_changeThumbUpState() {
        mAlexaAdapterServiceInterface.changeThumbUpState(true);
        verify(mAlexaAdapterServiceManager).changeThumbUpState(true);
    }

    /**
     * Method to test change thumb_down_state.
     */
    @Test
    public void test_changeThumbDownState() {
        mAlexaAdapterServiceInterface.changeThumbDownState(true);
        verify(mAlexaAdapterServiceManager).changeThumbDownState(true);
    }

    /**
     * Method to test play_next.
     */
    @Test
    public void test_playNext() {
        mAlexaAdapterServiceInterface.playNext();
        verify(mAlexaAdapterServiceManager).playNext();
    }

    /**
     * Method to test play_previous.
     */
    @Test
    public void test_playPrevious() {
        mAlexaAdapterServiceInterface.playPrevious();
        verify(mAlexaAdapterServiceManager).playPrevious();
    }

    /**
     * Method to test play.
     */
    @Test
    public void test_play() {
        mAlexaAdapterServiceInterface.play();
        verify(mAlexaAdapterServiceManager).play();
    }

    @Test
    public void test_pause() {
        mAlexaAdapterServiceInterface.pause();
        verify(mAlexaAdapterServiceManager).pause();
    }

    /**
     * Method to test request audio_source.
     */
    @Test
    public void test_requestAudioSource() {
        mAlexaAdapterServiceInterface.requestAudioSource(AlexaAdapterManager.MEDIA);
        verify(mAlexaAdapterServiceManager).requestAudioSource(AlexaAdapterManager.MEDIA);
    }

    /**
     * Method to test abandon alexa_session.
     */
    @Test
    public void test_abandonAlexaSession() {
        mAlexaAdapterServiceInterface.abandonAudioSource(AlexaAdapterManager.WUW);
        verify(mAlexaAdapterServiceManager).abandonAudioSource(AlexaAdapterManager.WUW);
    }

    /**
     * Method to test update playback_controller.
     */
    @Test
    public void test_updatePlaybackController() {
        Controller controller = mock(Controller.class);
        List<Controller> controllers = Collections.singletonList(controller);
        mAlexaAdapterServiceInterface.updatePlaybackController(controllers);
        verify(mAlexaAdapterServiceManager).updatePlaybackController(controllers);
    }

    /**
     * Method to test interrupt alexa_session.
     */
    @Test
    public void test_interruptAlexaSession() {
        mAlexaAdapterServiceInterface.interruptAlexaSession();
        verify(mAlexaAdapterServiceManager).interruptAlexaSession();
    }

    /**
     * Method to test close alexa_session.
     */
    @Test
    public void test_closeAlexaSession() {
        mAlexaAdapterServiceInterface.closeAlexaSession();
        verify(mAlexaAdapterServiceManager).closeAlexaSession();
    }

    /**
     * Method to test request metadata.
     */
    @Test
    public void test_requestMetadata() {
        mAlexaAdapterServiceInterface.requestMetadata();
        verify(mAlexaAdapterServiceManager).requestMetadata();
    }

    /**
     * Method to test request playback_state.
     */
    @Test
    public void test_requestPlaybackState() {
        mAlexaAdapterServiceInterface.requestPlaybackState();
        verify(mAlexaAdapterServiceManager).requestPlaybackState();
    }

    /**
     * Method to test getStartedButtonActivated.
     */
    @Test
    public void test_getStartedButtonActivated() {
        mAlexaAdapterServiceInterface.getStartedButtonActivated();
        verify(mAlexaAdapterServiceManager).getStartedButtonActivated();
    }

    /**
     * Method to test alexaButtonActivated.
     */
    @Test
    public void test_alexaButtonActivated() {
        mAlexaAdapterServiceInterface.alexaButtonActivated();
        verify(mAlexaAdapterServiceManager).alexaButtonActivated();
    }

    /**
     * Method to test abandon subscribeAlexaAdapterScreenListener.
     */
    @Test
    public void test_subscribeAlexaAdapterScreenListener() throws RemoteException {
        IAlexaAdapterScreenListener listener = mock(IAlexaAdapterScreenListener.class);
        mAlexaAdapterServiceInterface.subscribeAlexaAdapterScreenListener(listener);
        verify(mAlexaAdapterServiceManager).subscribeAlexaAdapterScreenListener(listener);
    }

    /**
     * Method to test abandon subscribeAlexaAdapterScreenListener.
     */
    @Test
    public void test_setDisplayCardStatusTrue() throws RemoteException {
        mAlexaAdapterServiceInterface.setDisplayCardStatus(true);
        verify(mAlexaAdapterServiceManager).setDisplayCardStatus(true);
    }

    /**
     * Method to test abandon subscribeAlexaAdapterScreenListener.
     */
    @Test
    public void test_setDisplayCardStatusFalse() throws RemoteException {
        mAlexaAdapterServiceInterface.setDisplayCardStatus(false);
        verify(mAlexaAdapterServiceManager).setDisplayCardStatus(false);
    }

    /**
     * Method test forceChangeAudioSource.
     */
    @Test
    public void test_forceChangeAudioSource() {
        mAlexaAdapterServiceInterface.forceChangeAudioSource();
        verify(mAlexaAdapterServiceManager).forceChangeAudioSource();
    }
}
