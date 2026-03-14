package com.mitsubishielectric.ahu.appservice.rovfotaservice.hmi;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;

import android.content.Context;

import java.lang.reflect.Field;

@RunWith(PowerMockRunner.class)
@PrepareForTest({RovHmiNotifier.class, LogUtility.class,})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class RovHmiNotifierTest {

    /**
     * instance of RovHmiNotifier
     */
    private RovHmiNotifier mRovHmiNotifier;
    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * instance of RovHmiNotifier
     */
    private RovHmiAdapter mRovHmiAdapter;

    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mRovHmiNotifier.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mRovHmiNotifier, value);
    }

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
        mRovHmiNotifier = new RovHmiNotifier(mRovHmiAdapter, mock(Context.class));
    }

    @Test
    public void sendCloseStatusToHmi1() throws Exception{
        mRovHmiNotifier.sendCloseStatusToHmi();
    }
    @Test
    public void sendCloseStatusToHmi2() throws Exception{
        setPrivateField("mRovHmiAdapter", mock(RovHmiAdapter.class));
        mRovHmiNotifier.sendCloseStatusToHmi();
    }

    @Test
    public void updateRequestToHmi1() throws Exception{
        int delayProhibited = 0; int mVehicleLineConfigValue = 101;
        mRovHmiNotifier.updateRequestToHmi(delayProhibited, mVehicleLineConfigValue);
    }
    @Test
    public void updateRequestToHmi2() throws Exception{
        setPrivateField("mRovHmiAdapter", mock(RovHmiAdapter.class));
        int delayProhibited = 0; int mVehicleLineConfigValue = 101;
        mRovHmiNotifier.updateRequestToHmi(delayProhibited, mVehicleLineConfigValue);
    }

    @Test
    public void sendConnectionStatusToHmi1() throws Exception{
        mRovHmiNotifier.sendConnectionStatusToHmi(true);
    }

    @Test
    public void sendConnectionStatusToHmi2() throws Exception{
        setPrivateField("mRovHmiAdapter", mock(RovHmiAdapter.class));
        mRovHmiNotifier.sendConnectionStatusToHmi(true);
    }

    @Test
    public void errorMessageToHmi1() throws Exception{
        int errorCode = 0;
        mRovHmiNotifier.errorMessageToHmi(errorCode);
    }

    @Test
    public void errorMessageToHm2() throws Exception{
        setPrivateField("mRovHmiAdapter", mock(RovHmiAdapter.class));
        int errorCode = 0;
        mRovHmiNotifier.errorMessageToHmi(errorCode);
    }
    @Test
    public void progressMessageToHmi1() throws Exception{
        int progress = 20;
        int remainTime = 40000;
        int totalTime = 100000;
        mRovHmiNotifier.progressMessageToHmi(progress, remainTime, totalTime);
    }

    @Test
    public void progressMessageToHmi2() throws Exception{
        setPrivateField("mRovHmiAdapter", mock(RovHmiAdapter.class));
        int progress = 20;
        int remainTime = 40000;
        int totalTime = 100000;
        mRovHmiNotifier.progressMessageToHmi(progress, remainTime, totalTime);
    }

    @Test
    public void updateCompleteToHmi1() throws Exception{
        mRovHmiNotifier.updateCompleteToHmi("");
    }

    @Test
    public void updateCompleteToHmi2() throws Exception{
        setPrivateField("mRovHmiAdapter", mock(RovHmiAdapter.class));
        mRovHmiNotifier.updateCompleteToHmi("");
    }

    @Test
    public void updateRebootToHmi1() throws Exception{
        mRovHmiNotifier.updateRebootToHmi();
    }

    @Test
    public void updateRebootToHmi2() throws Exception{
        setPrivateField("mRovHmiAdapter", mock(RovHmiAdapter.class));
        mRovHmiNotifier.updateRebootToHmi();
    }

    @Test
    public void estimatedTimeToHmi1() throws Exception{
        int estTime = 100000;
        mRovHmiNotifier.estimatedTimeToHmi(estTime);
    }

    @Test
    public void estimatedTimeToHmi2() throws Exception{
        setPrivateField("mRovHmiAdapter", mock(RovHmiAdapter.class));
        int estTime = 100000;
        mRovHmiNotifier.estimatedTimeToHmi(estTime);
    }

    @Test
    public void updateVehicleLineConfigValueToHmi1() throws Exception{
        mRovHmiNotifier.updateVehicleModelValueToHmi(1);
    }

    @Test
    public void updateVehicleLineConfigValueToHmi2() throws Exception{
        setPrivateField("mRovHmiAdapter", mock(RovHmiAdapter.class));
        mRovHmiNotifier.updateVehicleModelValueToHmi(1);
    }
}