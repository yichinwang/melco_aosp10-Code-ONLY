/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.amm;

/** IStartStopStreamResultNotifier is an interface for notifier AMM results. */
public interface IStartStopStreamResultNotifier {

    /** Notify AMM to start */
    void notifyStartResult(EStartStopStreamResult status);

    /** Notify AMM to stop */
    void notifyStopResult(EStartStopStreamResult status);
}
