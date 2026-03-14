/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

/**
 * Interface for Call Handler factory that creates objects
 * which purpose is to process E-Call related requests
 */
public interface IECallHandlerFactory {
    /**
     * create E-Call Maker
     * @return {@link IECallMaker}
     */
    IECallMaker createCallMaker();

    /**
     * create E-Call Canceller
     * @return {@link IECallCanceller}
     */
    IECallCanceller createCallCanceller();

    /**
     * create E-Call Terminator
     * @return {@link IECallTerminator}
     */
    IECallTerminator createCallTerminator();
}
