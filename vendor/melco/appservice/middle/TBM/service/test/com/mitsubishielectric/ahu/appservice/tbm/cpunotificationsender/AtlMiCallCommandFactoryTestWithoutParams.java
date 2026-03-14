/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender;

import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Test for {@link AtlMiCallCommandFactory} class
 */
public class AtlMiCallCommandFactoryTestWithoutParams {
    private ICallCommandFactory mCommandFactory;

    @Before
    public void setUp() throws Exception {
        mCommandFactory = new AtlMiCallCommandFactory();
    }

    /**
     * Check that {@link AtlMiCallCommandFactory#createCallRequestCommand(ECallRequest, ECallAction)}
     * with ECallRequest == null return nullptr CpuCmd
     *
     * Expected result: createCallRequestCommand should return NullPtr
     */
    @Test (expected = NullPointerException.class)
    public void createCallRequestCommandWithNullECallRequest() {
        mCommandFactory.createCallRequestCommand(null, ECallAction.NO_ACTION);
    }

    /**
     * Check that {@link AtlMiCallCommandFactory#createCallRequestCommand(ECallRequest, ECallAction)}
     * with ECallAction == null return nullptr CpuCmd
     *
     * Expected result: createCallRequestCommand should return NullPtr
     */
    @Test (expected = NullPointerException.class)
    public void createCallRequestCommandWithNullECallAction() {
        mCommandFactory.createCallRequestCommand(ECallRequest.CALL_REQUEST_NO_CALL, null);
    }

    /**
     * Check that {@link AtlMiCallCommandFactory#createCallRequestCommand(ECallRequest, ECallAction)}
     * can create CPU command for all allowed combination {@link ECallRequest} and {@link ECallAction}
     */
    @Test
    public void createCallRequestCommandCombinationTest() {
        final Set<ECallRequest> callRequestsNotAllowed = new HashSet<>(Arrays.asList(

        ));

        final Set<ECallAction> callActionsNotAllowed = new HashSet<>(Arrays.asList(

        ));

        for (ECallRequest callRequest : ECallRequest.values()) {
            for (ECallAction callAction : ECallAction.values()) {

                if (!callRequestsNotAllowed.contains(callRequest) &&
                        !callActionsNotAllowed.contains(callAction)) {
                    Assert.assertNotNull(
                            mCommandFactory.createCallRequestCommand(callRequest, callAction));
                }
            }
        }
    }
}
