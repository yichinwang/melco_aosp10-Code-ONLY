/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionAction;

public final class StateMachineConstants {

    /**
     * String representation of USB_ATTACHED data for {@link TransitionAction#ACT_NOTIFY}
     * in state transition table
     */
    protected static final String USB_ATTACHED_DATA = "ATTACHED_USB";

    /**
     * String representation of USB_DETACHED data for {@link TransitionAction#ACT_NOTIFY}
     * in state transition table
     */
    protected static final String USB_DETACHED_DATA = "DETACHED_USB";

    /**
     * Action USB_ATTACHED int data value for {@link TransitionAction#ACT_NOTIFY}
     */
    public static final int USB_ATTACHED_EVENT = 0;

    /**
     * Action USB_DETACHED int data value for {@link TransitionAction#ACT_NOTIFY}
     */
    public static final int USB_DETACHED_EVENT = 1;

    private StateMachineConstants() {}
}
