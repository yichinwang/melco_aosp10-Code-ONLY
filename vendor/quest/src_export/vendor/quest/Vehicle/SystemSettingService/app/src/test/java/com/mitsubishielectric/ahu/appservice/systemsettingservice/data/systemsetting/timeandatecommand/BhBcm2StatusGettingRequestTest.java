package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(PowerMockRunner.class)
@PrepareForTest({BhBcm2StatusGettingRequest.class, AbstractCommand.class})
@PowerMockIgnore("org.mockito.*")
public class BhBcm2StatusGettingRequestTest {
    /**
     * Variable to store object of BhBcm2StatusGettingRequest.
     */
    BhBcm2StatusGettingRequest mBhBcm2StatusGettingRequest;


    /**
     * Mock of Parcel class.
     */
    @Mock
    private Parcel mParcel;
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mBhBcm2StatusGettingRequest = new BhBcm2StatusGettingRequest();
    }
    /**
     * @brief Method to test getInstance method.
     */
    @Test
    public void test_getInstance() {
        BhBcm2StatusGettingRequest result = new BhBcm2StatusGettingRequest();
        Assert.assertNotNull(result);
    }
    /**
     * @brief Method to test getInstance_Parcel method.
     */
    @Test
    public void test_getInstance_Parcel() {
        BhBcm2StatusGettingRequest result = new BhBcm2StatusGettingRequest(mParcel);
        Assert.assertNotNull(result);
    }
}