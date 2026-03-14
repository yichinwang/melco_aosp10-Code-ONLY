package com.fca.uconnect.managers;

/**
 * IPowerModeManager is used to get notification of HU shutdown and allows apps to delay the
 * shutdown process for 2.5 minutes. As Specified in CFTS009 the shutdown delay will keep CAN
 * awake.
 * 
 * NOTE: thread handling difference, onStateChange will be synchronous, and app should 
 * handle pre-shutdown activities before returning the state change thread.
 * 
 * @author Fiat Chrysler Automobiles
 * 
 * <b>Change Log</b> 
 * 
 *<table>
 *      <tr>
 *          <th class="colFirst" scope="col">Date</th>
 *          <th class="colFirst" scope="col">Version</th>
 *          <th class="colFirst" scope="col">CR</th>
 *          <th class="colLast" scope="col">Description</th>
 *      </tr>
 *      <tr>
 *          <td style="text-align: left;">2019-03-22
 *          </td>
 *          <td style="text-align: left;">1.0
 *          </td>
 *          <td style="text-align: left;">DCR 13822
 *          </td>
 *          <td style="text-align: left;">MY21 R1, initial version.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text-align: left;">2019-06-26
 *          </td>
 *          <td style="text-align: left;">1.1
 *          </td>
 *          <td style="text-align: left;">DCR 14223, 14224
 *          </td>
 *          <td style="text-align: left;">MY21, removed suspend state, added comments to assist 
 *          developers in handling the power mode states.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text-align: left;">2019-09-25
 *          </td>
 *          <td style="text-align: left;">1.2
 *          </td>
 *          <td style="text-align: left;">DCR 14629
 *          </td>
 *          <td style="text-align: left;">MY21, added method permissions, added comment that this API will
 *          leave the HU up (CAN) for 2.5 minutes. Added API to support PHEV charge now providing the 
 *          ability to leave the backlight on.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-01-13
 *          </td>
 *          <td style="text - align: left; ">1.3
 *          </td>
 *          <td style="text - align: left; ">DCR 15077
 *          </td>
 *          <td style="text - align: left; ">MY21, added comments that CAN will be kept awake by these API.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-04-17
 *          </td>
 *          <td style="text - align: left; ">1.4
 *          </td>
 *          <td style="text - align: left; ">DCR 15836-15838
 *          </td>
 *          <td style="text - align: left; ">MY21, added missed permission, SRXX-3865, for setPopupState.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-04-27
 *          </td>
 *          <td style="text - align: left; ">1.5
 *          </td>
 *          <td style="text - align: left; ">DCR 15834-15835
 *          </td>
 *          <td style="text - align: left; ">MY21, version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-06-08
 *          </td>
 *          <td style="text - align: left; ">2.0
 *          </td>
 *          <td style="text - align: left; ">DCR 16054-16055
 *          </td>
 *          <td style="text - align: left; ">MY22, version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-07-21
 *          </td>
 *          <td style="text - align: left; ">2.1
 *          </td>
 *          <td style="text - align: left; ">DCR 16346-16347
 *          </td>
 *          <td style="text - align: left; ">MY22, version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-07-21
 *          </td>
 *          <td style="text - align: left; ">2.2
 *          </td>
 *          <td style="text - align: left; ">DCR 16562-16563
 *          </td>
 *          <td style="text - align: left; ">MY22, version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-12-09
 *          </td>
 *          <td style="text - align: left; ">2.3
 *          </td>
 *          <td style="text - align: left; ">DCR 17648-17649
 *          </td>
 *          <td style="text - align: left; ">MY22, version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-02-07
 *          </td>
 *          <td style="text - align: left; ">2.4
 *          </td>
 *          <td style="text - align: left; ">DCR 17816-17941
 *          </td>
 *          <td style="text - align: left; ">MY22, version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-02-07
 *          </td>
 *          <td style="text - align: left; ">2.5
 *          </td>
 *          <td style="text - align: left; ">DCR 18410
 *          </td>
 *          <td style="text - align: left; ">MY22, version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-05-13
 *          </td>
 *          <td style="text - align: left; ">3.0
 *          </td>
 *          <td style="text - align: left; ">DCR 18784
 *          </td>
 *          <td style="text - align: left; ">MY23, version number updated as part of the package release.
 *          use-case.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-07-02
 *          </td>
 *          <td style="text - align: left; ">3.1
 *          </td>
 *          <td style="text - align: left; ">DCR 18820
 *          </td>
 *          <td style="text - align: left; ">MY23, includes changes from 2.6 DCR 18819-18820 and 
 *          2.7 DCR 18872. Version number updated as part of the package release.
 *          </td>
 *      </tr>
 *      <tr>
 *             <td style="text - align: left; ">2021-10-25
 *             </td>
 *             <td style="text - align: left; ">3.2
 *             </td>
 *             <td style="text - align: left; ">DCR 19975
 *             </td>
 *             <td style="text - align: left; ">MY23, version number updated as part of the package
 *              release.
 *            </td>
 *       </tr>
 *</table>
 *  
 */

public interface IPowerModeManager extends IFcaBaseInterface {

    /**
     * This interface version.
     */
    public static final String version = "3.2";
    
    /**
     * Sent when vehicle is preparing to turn off, onStateChange will be synchronous, and app should handle 
     * shutdown activities before returning the thread (exiting the callback method).
     */
    public static int STATE_PREPARE_SHUTDOWN = 1;

    /**
     * Sent when vehicle is preparing to suspend, onStateChange will be synchronous, and app 
     * should handle suspend activities before returning the thread (exiting the callback method).
     * 
     * There no guarantee will get a resume from suspend so apps should save data on prepare suspend.
     */
    public static int STATE_PREPARE_SUSPEND = 2;
    
    /**
     * Sent when a shutdown sequence is canceled.
     */
    public static int STATE_SHUTDOWN_CANCELED = 0;

    /**
     * Sent when system is resumed.
     * 
     * Apps need to be aware that many services many not be up and running when the app starts.
     */
    public static int STATE_RESUME = 4;
    
    /**
     * Should be set when the pop-up is closed or if the set conditions for the pop-up are no longer 
     * met prior to ign_off.
     */
    public static int POPUP_STATE_INACTIVE = 0;

    /**
     *  Should be set if the set conditions for the pop-up are met prior to ign_off.  
     *  This will prevent a blip where the back light is shut off, then turned back on.
     */
    public static int POPUP_STATE_PENDING = 1;

    /**
     * Should be called when the pop-up is created.
     */
    public static int POPUP_STATE_DISPLAYED = 2;
     
    /**
     * PHEV Charge-now pop-up.
     */
    public static int POPUP_TYPE_CHARGE_NOW = 101;
  
    /**
     * Set the pop-up type and state for cases when an app can display its own pop-up, 
     * but we need to communicate with the firmware to keep the back light on.
     * 
     * An app will still be responsible to delay the shutdown.
     * 
     * Use-Case: PHEV to show the Charge-now pop-up. PHEV can receive the ign State, 
     * and also display its own pop-up, but needs to tell the firmware to leave the light on.
     * 
     * @param popupTypeID indicates the type of pop-up being displayed.
     * @param popupState of the pop-up.
     * @return boolean if the set is successful and false if not.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_POWERMODE_WRITE_LOW)
     */
    boolean setPopupState(int popupTypeID, int popupState);

    /**
     * Registers listening to changes to the power state.
     * 
     * These API have a 2.5 minute deadman timer. Apps must return prior to the deadman
     * timer expiration.
     * 
     * @param callBack for power state notifications.
     * @return boolean value to determine success
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_POWERMODE_READ_LOW)
     */
    boolean registerPowerStateChange(FCAPowerStateCallback callBack);

    /**
     * Unregisters listening to changes to the power state.
     * 
     * @param callBack for power state notifications.
     * @return boolean value to determine success
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_POWERMODE_READ_LOW)
     */
    boolean unregisterPowerStateChange(FCAPowerStateCallback callBack);
     
    /**
     * Callback interface for power state change notifications.
     * 
     * Note: thread handling difference, onStateChange will be synchronous, and an app should 
     * handle all prepare suspend or shutdown activities before returning the state change thread 
     * (exiting the callback method).
     * 
     * There is a 2.5 minute timer on this activity as it will keep CAN awake as specified in CFTS009.
     */
    interface FCAPowerStateCallback {

        default void onStateChange(int state) { }
    }
}
