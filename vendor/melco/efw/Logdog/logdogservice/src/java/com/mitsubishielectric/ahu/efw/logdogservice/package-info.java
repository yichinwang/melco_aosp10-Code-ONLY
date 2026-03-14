/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

/**
 * <p>This module is providing the functions that accept requests from the App controlling Logdog,
 *    and notify Logdog daemon.</p>
 * <p>Requests are:</p>
 * <ol>
 *     <li><p>Log file backup</p><p>Log backup request is accepted.  As an argument, output kind
 *     is taken.  When a log backup request is accepted successfully, Logdog service requests
 *     Logdog daemon for log backup.  The execution result of backup will be notified to the
 *     requestor via listener.</p><p>In case when USB memory or SD card is specified as the output
 *     sink, at first Logdog daemon copies logs on volatile memory to eMMC and then moves all logs
 *     in eMMC to USB memory or SD card.  In case when eMMC is specified as the output sink,
 *     Logdog daemon copies logs on volatile memory to eMMC.</p></li>
 *     <li><p>Getting/Changing Log-Acquisition-Enabled Setting</p><p>Request for getting
 *     log-acquisition-enabled setting is accepted.  When the request is accepted successfully,
 *     Logdog service requests Logdog daemon for log-acquisition-enabled setting information.
 *     Log-acquisition-enabled setting information will be notified to the requestor via listener.
 *     </p><p>In the same way, request for changing log-acquisition-enabled setting is accepted.
 *     When the request is accepted successfully, Logdog service requests Logdog daemon for
 *     changing log-acquisition-enabled setting.  The result of the change request will be
 *     notified to the requestor via listener.</p></li>
 *     <li><p>Getting screenshot</p><p>Request for getting screenshot is accepted.  When the
 *     request is accepted successfully, Logdog service requests Logdog daemon for getting
 *     screenshot. Output kind is passed as an argument. The result of the request will be
 *     notified to the requestor via listener.</p><p>Note: What method should be used for getting
 *     screenshot, where to save as what filename (with date time string) is under consideration.
 *     It will be appended to Logdog daemon functional design.</p></li>
 * </ol>
 * <p>To return the above request results to the caller App, the interface to register listener
 *    is prepared.</p>
 * <p>This module is provided to the App controlling Logdog as a framework service.</p>
 */
package com.mitsubishielectric.ahu.efw.logdogservice;
