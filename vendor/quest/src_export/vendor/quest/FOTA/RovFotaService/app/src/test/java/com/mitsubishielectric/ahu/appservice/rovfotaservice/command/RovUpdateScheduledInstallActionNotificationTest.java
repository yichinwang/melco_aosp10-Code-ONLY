package com.mitsubishielectric.ahu.appservice.rovfotaservice.command;

import com.mitsubishielectric.ahu.appservice.rovfotaservice.command.door.RovDoorStatusNotification;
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
import static org.powermock.api.mockito.PowerMockito.mock;

import android.os.Parcel;

@RunWith(PowerMockRunner.class)
@PrepareForTest({RovDoorStatusNotification.class, LogUtility.class,})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class RovUpdateScheduledInstallActionNotificationTest {

    private RovUpdateScheduledInstallActionNotification mRovUpdateScheduledInstallActionNotification;
    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
    }

    @Test
    public void instanceCretion(){
        mRovUpdateScheduledInstallActionNotification = new RovUpdateScheduledInstallActionNotification(1,0);
        mRovUpdateScheduledInstallActionNotification = new RovUpdateScheduledInstallActionNotification(mock(Parcel.class));
    }
}