package com.mitsubishielectric.ahu.appservice.rovfotaservice.command.tbm;

import com.mitsubishielectric.ahu.appservice.rovfotaservice.command.door.RovDoorStatusRequest;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.*;

import android.os.Parcel;

@RunWith(PowerMockRunner.class)
@PrepareForTest({RovTbmStatusFd2Notification.class, LogUtility.class,})
public class RovTbmStatusFd2NotificationTest {

    RovTbmStatusFd2Notification mRovTbmStatusFd2NotificationTest;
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
         mRovTbmStatusFd2NotificationTest = new RovTbmStatusFd2Notification();
        Parcel parcel = Mockito.mock(Parcel.class);
         mRovTbmStatusFd2NotificationTest = new RovTbmStatusFd2Notification(parcel);
    }
}