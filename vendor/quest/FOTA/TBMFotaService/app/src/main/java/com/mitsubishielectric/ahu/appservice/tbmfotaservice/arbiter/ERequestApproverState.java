//
// Source code for Arbiter Approve State
//

package com.mitsubishielectric.ahu.appservice.tbmfotaservice.arbiter;

//constant defines installation request approval state
public enum ERequestApproverState {

    // Tbm Update Request Granted by Arbiter
    ON_REQUEST_GRANTED,
    // Tbm Update Request Denied by Arbiter
    ON_REQUEST_DENIED,
    // Tbm Update Request None
    ON_REQUEST_NONE
}
