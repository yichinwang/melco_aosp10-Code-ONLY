/**
 * @file      TbmActionUpdateNotificationTest.java
 * @brief     Test class for TbmActionUpdateNotification
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Subin Suresh
 */

package com.mitsubishielectric.ahu.appservice.tbmfotaservice.command;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;


import android.os.Parcel;

@RunWith(PowerMockRunner.class)
@PrepareForTest({TbmActionUpdateNotification.class, LogUtility.class,})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class TbmActionUpdateNotificationTest {

    TbmActionUpdateNotification tbmActionUpdateNotification;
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
    public void instanceCretion() {
        tbmActionUpdateNotification = new TbmActionUpdateNotification(0);
        tbmActionUpdateNotification = new TbmActionUpdateNotification(Mockito.mock(Parcel.class));
    }
}