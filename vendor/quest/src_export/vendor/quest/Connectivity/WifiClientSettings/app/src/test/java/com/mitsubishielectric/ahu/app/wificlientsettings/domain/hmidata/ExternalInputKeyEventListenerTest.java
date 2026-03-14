package com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata;


import static org.powermock.api.mockito.PowerMockito.when;

import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class ExternalInputKeyEventListenerTest {

    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    @Mock
    ExternalInputKeyEventListener mExternalInputKeyEventListener;

    @Mock
    EikServiceEventHandler eikServiceEventHandler;

    @Mock
    ExternalInputKeyInterfaceServiceManager externalInputKeyInterfaceServiceManager;

    @Before
    public void setup() throws Exception{
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);
        when(LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
        mExternalInputKeyEventListener = new ExternalInputKeyEventListener(eikServiceEventHandler,externalInputKeyInterfaceServiceManager);
    }

    @Test
    public void testOnKeyLongPressCB() throws Exception{
        mExternalInputKeyEventListener.onKeyLongPressCB(1);
    }

    @Test
    public void testOnKeyShortPressCB() throws Exception{
        mExternalInputKeyEventListener.onKeyShortPressCB(1);
    }

    @Test
    public void testOnKeyCB_ifSwitch1() throws Exception{
        int key = EKey.BACK;
        int value = WifiClientSettingsHmiConstants.HK_ACTION_VALUE_TWO;
        mExternalInputKeyEventListener.onKeyCB(key,value,1);
    }

    @Test
    public void testOnKeyCB_ifSwitchDefault() throws Exception{
        int key = -1;
        int value = WifiClientSettingsHmiConstants.HK_ACTION_VALUE_TWO;
        mExternalInputKeyEventListener.onKeyCB(key,value,1);
    }

    @Test
    public void testOnKeyCB_else() throws Exception{
        Field mEikServiceEventHandler = ExternalInputKeyEventListener.class.getDeclaredField("mEikServiceEventHandler");
        mEikServiceEventHandler.setAccessible(true);
        mEikServiceEventHandler.set(mExternalInputKeyEventListener,null);
        int key = -1;
        int value = WifiClientSettingsHmiConstants.HK_ACTION_VALUE_TWO;
        mExternalInputKeyEventListener.onKeyCB(key,value,1);
    }
}
