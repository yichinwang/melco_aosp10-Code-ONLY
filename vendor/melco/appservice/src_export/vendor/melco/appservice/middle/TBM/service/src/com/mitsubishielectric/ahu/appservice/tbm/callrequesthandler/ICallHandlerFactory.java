/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

/**
 * Create call handler factories for E-Call, Assist call and IVA call
 */
public interface ICallHandlerFactory {
    /**
     * get E-Call Handler factory
     * @return {@link IECallHandlerFactory}
     */
    IECallHandlerFactory getECallHandlerFactory();

    /**
     * get Assist Call Handler factory
     * @return {@link IAssistCallHandlerFactory}
     */
    IAssistCallHandlerFactory getAssistCallHandlerFactory();

    /**
     * get IVA Call Handler factory
     * @return {@link IIVACallHandlerFactory}
     */
    IIVACallHandlerFactory getIVACallHandlerFactory();
}
