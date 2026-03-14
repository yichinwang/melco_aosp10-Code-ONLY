package com.mitsubishielectric.ahu.appservice.vehicleservice.data.receiver;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.epb.EpbPopupControlManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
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

import static org.mockito.Mockito.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({PopupManager.class})
public class PopupReceiverTest {

    /**
     * Instance of the class.
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Instance of the class.
     */
    @Mock
    EpbPopupControlManager mEpbPopupControlManager;

    /**
     * Instance of the class.
     */
    @Mock
    Context mContext;

    /**
     * Instance of the class.
     */
    @Mock
    Intent mIntent;

    /**
     * Instance of the class.
     */
    @InjectMocks
    PopupReceiver popupReceiver;

    /**
     * Instance of the class.
     */
    PopupManager mPopupManager;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(PopupManager.class);
        mPopupManager= PowerMockito.mock(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
    }

    @Test
    public void testOnReceive() throws Exception {
        when(mIntent.getAction()).thenReturn(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_ACTION,
                "popup_action_button1","popup_action_button2","popup_action_close_button","com.vehicleservice.action.keysense",
                "android.intent.action.SEND","default");
        for (int i=0;i<7;i++) {
            try {
                popupReceiver.onReceive(mContext, mIntent);
            }
            catch (Exception ex){

            }

        }
    }
}