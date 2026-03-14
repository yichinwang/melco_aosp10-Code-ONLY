/**
 * @file ERequestApproverState.java
 * @brief This file contains the Arbiter approve state
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Ebin Joy
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice.arbiter;

//constant defines installation request approval state
public enum ERequestApproverState {
    // Rov Update Request Granted by Arbiter
    ON_REQUEST_GRANTED,
    // Rov Update Request Denied by Arbiter
    ON_REQUEST_DENIED,
    // Rov Update Request None
    ON_REQUEST_NONE
}