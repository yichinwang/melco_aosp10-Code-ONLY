package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.audiomanager;

import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.method;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IClusterStatus;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Util.class})
public class IpcAudioModeManagerTest {
    
    IpcAudioModeManager mIpcAudioModeManager;

    @Mock
    IClusterStatus mClusterStatus;
    @Mock
    IBinder mIBinder;

    @Mock
    Util mUtil;

    @Mock
    LogUtility mLogUtility;

    Object mEntertainmentMuteStateListenerObject;

    AudioModeManager mAudioModeManager;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(Util.class);
        PowerMockito.when(Util.getInstance()).thenReturn(mUtil);
        mIpcAudioModeManager = IpcAudioModeManager.getInstance();
       // mAudioModeManager = AudioModeManager.getInstance();

    }


    @Test
    public void test_setListener() {
        mIpcAudioModeManager.setListener(mClusterStatus);
    }

    @Test
    public void test_setAudioManagerBinder() {
        Whitebox.setInternalState(mIpcAudioModeManager, "mLogUtility", mLogUtility);
        mIpcAudioModeManager.setAudioManagerBinder(mIBinder);
    }

    @Test
    public void test_setAudioManagerBinder_null() {
        mIpcAudioModeManager.setAudioManagerBinder(null);
    }

    @Test
    public void test_requestMuteState() throws Exception {
        Whitebox.invokeMethod(mIpcAudioModeManager, "requestMuteState");
    }

    @Test
    public void test_requestMuteState_null() throws Exception {
        Whitebox.setInternalState(mIpcAudioModeManager, "mAudioModeManager", (Object[]) null);
        Whitebox.invokeMethod(mIpcAudioModeManager, "requestMuteState");
    }

    @Test
    public void test_onEntertainmentMuteStateChanged() throws Exception {
        Field privateField = mIpcAudioModeManager.getClass()
                .getDeclaredField("mEntertainmentMuteStateListener");
        privateField.setAccessible(true);
        mEntertainmentMuteStateListenerObject = privateField.get(mIpcAudioModeManager);
        PowerMockito.when(mUtil.isMuteStatusSupport()).thenReturn(true);
        Whitebox.setInternalState(mIpcAudioModeManager, "mIsMuteOn", true);
        Whitebox.invokeMethod(mEntertainmentMuteStateListenerObject, "onEntertainmentMuteStateChanged", 1);
        Whitebox.invokeMethod(mEntertainmentMuteStateListenerObject, "onEntertainmentMuteStateChanged", 0);
    }

    @Test
    public void test_isMuteOn() {
        mIpcAudioModeManager.isMuteOn();
    }

}