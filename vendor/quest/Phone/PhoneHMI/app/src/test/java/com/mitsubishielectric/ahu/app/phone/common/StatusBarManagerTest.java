package com.mitsubishielectric.ahu.app.phone.common;

import android.content.Context;

import com.mitsubishielectric.ahu.app.phone.domain.model.IPhoneModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({LogUtility.class, PhoneBaseModel.class})

public class StatusBarManagerTest {

    StatusBarManager mStatusBarManager;

    @Mock
    Context mContext;

    @Mock
    IPhoneModel mPhoneModel;

    @Before
    public void setUp() throws Exception {

        mContext = PowerMockito.mock(Context.class);

        PowerMockito.mockStatic(PhoneBaseModel.class);
        mPhoneModel = mock(PhoneBaseModel.class);
        when(PhoneBaseModel.getInstance()).thenReturn(mPhoneModel);

        MockitoAnnotations.openMocks(this);
//        mStatusBarManager = StatusBarManager.getInstance(mContext);
    }

    @Test
    public void setShortcutIconAvailability() {
    }

    @Test
    public void getInstance() {
    }

    @Test
    public void setStatusBarVisibility() {
    }

    @Test
    public void setSiriStatusBarVisibility() {
    }

    @Test
    public void setDeviceId() {
    }

    @Test
    public void setScreenToService() {
    }

    @Test
    public void setTopActivityPackage() {
    }

    @Test
    public void hideCallStatus() {
    }

    @Test
    public void callStatusChanged() {
    }

    @Test
    public void rebindSuccessPhoneService() {
    }

    @Test
    public void callDurationChanged() {
    }

    @Test
    public void updateCallDuration() {
    }

    @Test
    public void callAudioTransferStatusChanged() {
    }

    @Test
    public void callMuteStatusChanged() {
    }

    @Test
    public void removeMultiCallScreen() {
    }

    @Test
    public void closePU0047Popup() {
    }

    @Test
    public void closeEndCallAndDialPopup() {
    }

    @Test
    public void dismissEndCallAndDialPopup() {
    }

    @Test
    public void switchToCallTab() {
    }

    @Test
    public void isShortcutEnable() {
    }

    @Test
    public void resetPhoneTab() {
    }

    @Test
    public void incomingCallStatusChanged() {
    }

    @Test
    public void onDisconnected() {
    }

    @Test
    public void onConnected() {
    }

    @Test
    public void changeTabEnableStatus() {
    }

    @Test
    public void loadScreen() {
    }

    @Test
    public void loadScreenOnRebind() {
    }

    @Test
    public void voiceRecognitionStatusChanged() {
    }

    @Test
    public void showDeviceManager() {
    }

    @Test
    public void handleDeviceManagerPopup() {
    }

    @Test
    public void onRootViewUpdated() {
    }

    @Test
    public void updateStatusBarOnLanguageChanges() {
    }
}