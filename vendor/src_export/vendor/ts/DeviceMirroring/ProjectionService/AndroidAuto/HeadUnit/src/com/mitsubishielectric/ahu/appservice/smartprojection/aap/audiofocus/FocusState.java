/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    FocusState.java
/// @brief    FocusState.
/// @details  Focus state.
/// @version 1.0
/// @author  guoxin
/// @date    2018-06-08
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-08               guoxin         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.aap.audiofocus;

import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;

public interface FocusState {

    public FocusState doMdReqActionAndGetNextState(FocusState lastState,
            int event);

    public FocusState doHuReqActionAndGetNextState(HuReqAction huReqAction);

    public void enterState(boolean isMdReq, int reqIndex);

    public void exitState();
}