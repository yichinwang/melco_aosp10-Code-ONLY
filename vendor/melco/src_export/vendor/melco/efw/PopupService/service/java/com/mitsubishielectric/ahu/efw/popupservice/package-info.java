/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

/**
 * PopupService controls display of a system popup that does not depend on a application (activity).
 * It mainly does the following:
 * - Accept show, cancel and update requests from a application.
 * - Determine the display of popup using the priority.
 * - Hold a lower priority popup as needed.
 * - Notify the appolication of the display status of popup.
 */
package com.mitsubishielectric.ahu.efw.popupservice;
