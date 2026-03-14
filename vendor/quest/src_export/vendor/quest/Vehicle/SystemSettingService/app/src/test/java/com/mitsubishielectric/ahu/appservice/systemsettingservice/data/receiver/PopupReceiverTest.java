package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.receiver;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.doAnswer;
import static org.powermock.api.mockito.PowerMockito.doNothing;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.util.concurrent.RoboExecutorService;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.meta.When;

import androidx.annotation.NonNull;

@RunWith(PowerMockRunner.class)
@PrepareForTest({PopupReceiver.class, PopupManager.class,PopupControlManager.class})
public class PopupReceiverTest {

    @InjectMocks
    PopupReceiver mPopupReceiver;

    @Mock
    PopupControlManager popupControlManager;

    @Mock
    private Context mContext;

    /**
     * Variable to store mocked object of PopupManager.
     */
    @Mock
    private PopupManager mPopupManager;
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mockStatic(PopupControlManager.class);
        mockStatic(PopupManager.class);
        when(PopupControlManager.getInstance()).thenAnswer((Answer<PopupControlManager>) invocation -> popupControlManager);
        when(PopupManager.getInstance()).thenAnswer((Answer<PopupManager>) invocation -> mPopupManager);
        mPopupReceiver = new PopupReceiver();

    }

    /**
     * @brief Method to test getInstance method.
     */
    @Test
    public void test_getInstance() {
        PopupReceiver result = new PopupReceiver();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test onReceive method.
     */
    @Test
    public void test_onReceive() throws Exception {
        Intent mIntent = PowerMockito.mock(Intent.class);
        Bundle bundle = mock(Bundle.class);
        when(mIntent.getExtras()).thenReturn(bundle);
        when(bundle.getString(SystemSettingServiceConstant.PopupConstant.EXTRA_POPUP_ID_KEY)).thenReturn("");
        mPopupReceiver.onReceive(mContext,mIntent);
    }
}