/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    HuReqAction.java
/// @brief    HuReqAction.
/// @details  HuReqAction.
/// @version 1.0
/// @author  zhangshuo
/// @date    2018-09-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-09-13               zhangshuo         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.aap.audiofocus;

import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;

public class HuReqAction {
    FocusState mLastState;
    ResourceConst.AudioFocusNotify mEvent;
    ResourceConst.AudioId mSelfAudioId;
    ResourceConst.AudioId mCauseAudioId;

    /**
    * get last state.
    * @return FocusState focusState.
    */
    public FocusState getLastState() {
        return mLastState;
    }

    /**
    * set last state.
    * @param lastState lastState.
    */
    public void setLastState(FocusState lastState) {
        this.mLastState = lastState;
    }

    /**
    * get event.
    * @return ResourceConst.AudioFocusNotify mEvent.
    */
    public ResourceConst.AudioFocusNotify getEvent() {
        return mEvent;
    }

    /**
    * set event.
    * @param event event.
    */
    public void setEvent(ResourceConst.AudioFocusNotify event) {
        this.mEvent = event;
    }

    /**
    * get Self AudioId.
    * @return ResourceConst.AudioId mSelfAudioId.
    */
    public ResourceConst.AudioId getSelfAudioId() {
        return mSelfAudioId;
    }

    /**
    * set Self AudioId.
    * @param selfAudioId ResourceConst.AudioId.
    */
    public void setSelfAudioId(ResourceConst.AudioId selfAudioId) {
        this.mSelfAudioId = selfAudioId;
    }

    /**
    * get cause AudioId.
    * @return ResourceConst.AudioId mCauseAudioId.
    */
    public ResourceConst.AudioId getCauseAudioId() {
        return mCauseAudioId;
    }

    /**
    * set Cause AudioId.
    * @param causeAudioId ResourceConst.AudioId.
    */
    public void setCauseAudioId(ResourceConst.AudioId causeAudioId) {
        this.mCauseAudioId = causeAudioId;
    }
}
