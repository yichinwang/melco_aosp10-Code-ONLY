package com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.Message;

import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.IWiFiDetailsModel;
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
public class EikServiceEventHandlerTest {

    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Instance of IWiFiDetailsModel.
     */
    @Mock
    IWiFiDetailsModel mIWiFiDetailsModel ;

    @Mock
    EikServiceEventHandler mEikServiceEventHandler;

    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mEikServiceEventHandler.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mEikServiceEventHandler, value);
    }
    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);
        when(LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
        mEikServiceEventHandler = new EikServiceEventHandler(mIWiFiDetailsModel);
    }


    @Test
    public void testHandleMessage_ifIf() throws Exception{
        Message message = mock(Message.class);
        message.what = WifiClientSettingsHmiConstants.BACK_BUTTON_EVENT;
        mEikServiceEventHandler.handleMessage(message);
    }

    @Test
    public void testHandleMessage_ifElse() throws Exception{
        Message message = mock(Message.class);
        message.what = WifiClientSettingsHmiConstants.BACK_BUTTON_EVENT;
        setPrivateField("mIWiFiDetailsModel", null);
        mEikServiceEventHandler.handleMessage(message);
    }

    @Test
    public void testHandleMessage_else() throws Exception{
        Message message = mock(Message.class);
        message.what = -1;
        mEikServiceEventHandler.handleMessage(message);
    }
}
