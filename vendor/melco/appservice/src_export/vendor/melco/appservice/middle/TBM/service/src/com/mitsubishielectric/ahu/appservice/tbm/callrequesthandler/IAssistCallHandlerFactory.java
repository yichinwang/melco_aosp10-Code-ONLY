/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

/**
 * Interface for Call Handler factory that creates objects
 * which purpose is to process Assist Call related requests
 */
public interface IAssistCallHandlerFactory {
    /**
     * create Assist Call Maker
     * @return {@link IAssistCallMaker}
     */
    IAssistCallMaker createCallMaker();

    /**
     * create Assist Call Starter
     * @return {@link IAssistCallStarter}
     */
    IAssistCallStarter createCallStarter();

    /**
     * create Assist Call Canceller
     * @return {@link IAssistCallCanceller}
     */
    IAssistCallCanceller createCallCanceller();

    /**
     * create Assist Call Terminator
     * @return {@link IAssistCallTerminator}
     */
    IAssistCallTerminator createCallTerminator();
}
