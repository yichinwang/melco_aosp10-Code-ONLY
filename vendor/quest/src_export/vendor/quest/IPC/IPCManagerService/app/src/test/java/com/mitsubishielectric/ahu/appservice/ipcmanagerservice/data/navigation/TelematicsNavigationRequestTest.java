/**
 * @file       TelematicsNavigationRequestTest.java
 * @brief      Test class for TelematicsNavigationRequest.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Junit test class for the TelematicNavigationRequest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({TelematicsNavigationRequest.class,
        TelematicNavigationReqData.class, Parcel.class})
public class TelematicsNavigationRequestTest {

    /**
     * Variable to store instance of Parcel.
     */
    @Mock
    Parcel parcel;

    /**
     * @brief Mocking to check TelematicsNavigationRequest instantiation.
     */
    @Test
    public void test_getData() throws Exception {
        PowerMockito.suppress(PowerMockito.constructor(AbstractCommand.class, Parcel.class));
        TelematicsNavigationRequest result = new TelematicsNavigationRequest(parcel);
        Assert.assertNotNull(result);
    }

}
