/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

/**
 * Interface for Call Handler factory that creates objects
 * which purpose is to process IVA Call related requests
 */
public interface IIVACallHandlerFactory {
    /**
     * create IVA Call Maker
     * @return {@link IIVACallMaker}
     */
    IIVACallMaker createCallMaker();

    /**
     * create IVA Call Starter
     * @return {@link IIVACallStarter}
     */
    IIVACallStarter createCallStarter();

    /**
     * create IVA Call Canceller
     * @return {@link IIVACallCanceler}
     */
    IIVACallCanceler createCallCanceller();

    /**
     * create IVA Call Terminator
     * @return {@link IIVACallTerminator}
     */
    IIVACallTerminator createCallTerminator();
}
