package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres;

import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleInfoMessageNotificationCommand.class, AbstractCommand.class ,LogUtility.class})
@PowerMockIgnore("org.mockito.*")
public class VehicleInfoMessageNotificationCommandTest {
    /**
     * Variable to store object of VehicleInfoMessageNotificationCommand.
     */
    VehicleInfoMessageNotificationCommand mVehicleInfoMessageNotificationCommand;

    /**
     * Mock of Parcel class.
     */
    @Mock
    private Parcel mParcel;

    @Mock
    LogUtility mLogUtility;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        suppress(constructor(AbstractCommand.class, new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));
        mVehicleInfoMessageNotificationCommand = new VehicleInfoMessageNotificationCommand();
    }

    /**
     * @brief Method to test getInstance method.
     */
    @Test
    public void test_getInstance() {
        VehicleInfoMessageNotificationCommand result = new VehicleInfoMessageNotificationCommand();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test getInstance_Parcel method.
     */
    @Test
    public void test_getInstance_Parcel() {
        VehicleInfoMessageNotificationCommand result = new VehicleInfoMessageNotificationCommand(mParcel);
        Assert.assertNotNull(result);
    }
}