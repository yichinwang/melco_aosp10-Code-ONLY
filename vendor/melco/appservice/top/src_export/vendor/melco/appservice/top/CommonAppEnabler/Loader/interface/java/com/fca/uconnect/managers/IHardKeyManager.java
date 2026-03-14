package com.fca.uconnect.managers;

/**
 * IHardKeyManager provides an interface to the physical HU knobs.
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
 *          <td style="text-align: left;">MY21, removed the back key as no supporting use-case.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text-align: left;">2019-09-25
 *          </td>
 *          <td style="text-align: left;">1.2
 *          </td>
 *          <td style="text-align: left;">DCR 14629
 *          </td>
 *          <td style="text-align: left;">MY21, added method permissions.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-01-13
 *          </td>
 *          <td style="text - align: left; ">1.3
 *          </td>
 *          <td style="text - align: left; ">DCR 15077
 *          </td>
 *          <td style="text - align: left; ">MY21, no changes. This version released  as part of the package.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-04-24
 *          </td>
 *          <td style="text - align: left; ">1.4
 *          </td>
 *          <td style="text - align: left; ">DCR 15836-15838
 *          </td>
 *          <td style="text - align: left; ">MY21, version number updated as part of the package release.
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
 *         </tr>
 *</table>
 *  
 */
public interface IHardKeyManager extends IFcaBaseInterface {

    /**
     * This interface version.
     */
    public static final String version = "3.2";
    
    /**
     * Constants for tuner Scroll knob
     * 
     */
    public static int KEYCODE_TUNER_SCROLL_KNOB = 1;

    /**
     * Constants for tuner Scroll knob press
     * 
     */
    public static int KEYCODE_TUNER_SCROLL_KNOB_PRESS = 2;

    /**
     * Registers listening to changes to hard keys.
     * 
     * @param KeyCode identifying the hard key.
     * @param callBack for the hard key.
     * @return boolean value to determine success
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_HARDKEY_READ_LOW)
     */
    boolean registerKeyChange(int KeyCode, FCAIHardKeyCallback callBack);
    
    /**
     * Unregisters listening to changes to hard keys.
     * 
     * @param KeyCode identifying the hard key.
     * @param callBack for the hard key.
     * @return boolean value to determine success
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_HARDKEY_READ_LOW)
     */
    boolean unregisterKeyChange(int KeyCode, FCAIHardKeyCallback callBack);
    
    /**
     * Registers listening to changes to the scroll knob.
     * 
     * @param KeyCode identifying the scroll knob.
     * @param callBack for the scroll knob.
     * @return boolean value to determine success
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_HARDKEY_READ_LOW)
     */
    boolean registerScrollKnobChange(int KeyCode, FCAIScrollKnobCallback callBack);
    
    /**
     * Unregisters listening to changes to the scroll knob.
     * 
     * @param KeyCode identifying the scroll knob.
     * @param callBack for the scroll knob.
     * @return boolean value to determine success
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_HARDKEY_READ_LOW)
     */
    boolean unregisterScrollKnobChange(int KeyCode, FCAIScrollKnobCallback callBack);
    
    /**
     * Notification of hard key (i.e. back key) state change.
     */
    interface FCAIHardKeyCallback {
        
        abstract void onKeyPress(int KeyCode);
        abstract void onKeyUp(int KeyCode);
    }
    
    /**
     * Notification of scroll knob state change.
     */
    interface FCAIScrollKnobCallback {
        
        /**
         * Notification of any rotational changes in the scroll knob.
         * 
         * @param KeyCode identifying the scroll knob.
         * @param steps, If steps > 0 then it means knob rotated in clockwise direction and value of steps means 
         * total numbers steps of knob rotation. If steps < 0 then it means knob rotated in anti-clockwise direction 
         * and value of steps means total numbers steps of knob rotation. E.g. If steps=5 then knob rotated in clockwise 
         * direction in 5 steps. A step is the click or indent you feel when rotating the knob.
         */
        abstract void onSteps(int KeyCode, int steps);
    }
}
