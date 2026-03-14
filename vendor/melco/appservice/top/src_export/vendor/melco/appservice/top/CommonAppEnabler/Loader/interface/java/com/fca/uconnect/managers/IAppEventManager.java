package com.fca.uconnect.managers;

/**
 * IAppEventManager defines firmware Intents for events defined by Stellantis that are used by apps.
 * 
 * The firmware Intents are used by apps to invoke firmware activities or services.
 * 
 * Note: the restrictions placed on apps by Android 8+ where implicit (broadcasts that don't target 
 * your app specifically) intents can't use manifest declared receivers does not apply to system apps. 
 * As the Actions defined in this interface are system apps these definitions are implicit Intents that 
 * invoke system apps.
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
 *          <td style="text - align: left; ">2020-10-06
 *          </td>
 *          <td style="text - align: left; ">2.3
 *          </td>
 *          <td style="text - align: left; ">DCR 17648-17649
 *          </td>
 *          <td style="text - align: left; ">MY22, added constants to support CPA Maybe later
 *          and "Cancel/X" button press.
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
 *          <td style="text - align: left; ">2021-02-07
 *          </td>
 *          <td style="text - align: left; ">2.6
 *          </td>
 *          <td style="text - align: left; ">DCR 18819
 *          </td>
 *          <td style="text - align: left; ">MY22, removed the interface.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-02-07
 *          </td>
 *          <td style="text - align: left; ">3.1
 *          </td>
 *          <td style="text - align: left; ">DCR 18820
 *          </td>
 *          <td style="text - align: left; ">MY23, added interface back, added show camera intent for trailer tow pages.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-10-18
 *          </td>
 *          <td style="text - align: left; ">3.2
 *          </td>
 *          <td style="text - align: left; ">DCR 19975
 *          </td>
 *          <td style="text - align: left; ">MY23, cleaned up left over comments, added touch event API.
 *          </td>
 *      </tr>
 *</table>
 *
 */

public interface IAppEventManager extends IFcaBaseInterface {

    /**
     * This interface version.
     */
    public static final String version = "3.2";
    
    /*
     * Firmware Intent Definitions
     * 
     * Each required firmware Action should have an Action name defined so that an app can 
     * send an implicit Intent to start the firmware activity.
     * 
     * String ACTION_FIRMWARE_ACTIVITY = "CAE.action.FIRMWARE_ACTIVITY";
     * 
     * Implicit Intent example:
     * Intent intent = new Intent();
     * intent.setAction(ACTION_FIRMWARE_ACTIVITY);
     */
    
   /**
    * Requirements: On the Trailer Tow Pages a button will exist that takes the user to the system cameras app.
    * When this intent is sent by Tow Pages, the camera app is expected to be launched and displayed on foreground.
    */
    public static final String ACTION_TOW_PAGES_SHOW_CAMERAS =  "CAE.action.TOW_PAGES_SHOW_CAMERAS";
    
    /**
     * Requirements: On receipt of the intent the firmware shall activate collection of touch 
     * events.
     */
    public static final String ACTION_ACTIVATE_TOUCH_EVENTS =  "CAE.action.TOUCH_EVENTS"; 
    
     /**
      * Requirements: On receipt of the intent the firmware shall de-activate collection of touch 
      * events.
      */
    public static final String ACTION_DEACTIVATE_TOUCH_EVENTS =  "CAE.action.NO_TOUCH_EVENTS"; 
    
    /**
     * Requirements: On receipt of the intent the firmware shall activate collection of key press 
     * events.
     */
     public static final String ACTION_ACTIVATE_KEY_EVENTS =  "CAE.action.KEY_EVENTS";
     
    /**
     * Requirements: On receipt of the intent the firmware shall de-activate collection of key press 
     * events.
     */
     public static final String ACTION_DEACTIVATE_KEY_EVENTS =  "CAE.action.NO_KEY_EVENTS";
     
    /**
     * Requirements: On receipt of the intent the firmware shall activate collection of screen transition 
     * events.
     */
     public static final String ACTION_ACTIVATE_SCREEN_EVENTS =  "CAE.action.SCREEN_EVENTS";
     
    /**
     * Requirements: On receipt of the intent the firmware shall de-activate collection of screen transition 
     * events.
     */
     public static final String ACTION_DEACTIVATE_SCREEN_EVENTS =  "CAE.action.NO_SCREEN_EVENTS";
}
