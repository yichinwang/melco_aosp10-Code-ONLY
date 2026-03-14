package com.fca.uconnect.managers;

import java.util.ArrayList;

import com.fca.uconnect.PropertyNotSupported;

/**
 * IEventNotificationManager defines app Intents that shall be used for events defined by Stellantis and includes an interface to an 
 * event data store for the current profile. The event data store is persisted over ignition cycles.
 * 
 * The app Intents are used by firmware apps to invoke app activities. Apps interested in the defined events can 
 * register to receive the intent using manifest entries. The manifest entries defined in this interface were defined 
 * to give the firmware apps the package and activity names for the apps associated with certain events.
 * 
 * Event Data Store Requirements:
 * 1. Events shall be persisted over ignition cycles.
 * 2. Events when set shall be for the current profile.
 * 3. On Clear Personal Data all saved events for all profiles shall be deleted.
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
 *          <td style="text - align: left; ">2020-8-17
 *          </td>
 *          <td style="text - align: left; ">2.2
 *          </td>
 *          <td style="text - align: left; ">DCR 16562-16563
 *          </td>
 *          <td style="text - align: left; ">MY22, these intent definitions and API were added to support 
 *          event notification between 2nd party apps and the firmware.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-10-07
 *          </td>
 *          <td style="text - align: left; ">2.3
 *          </td>
 *          <td style="text - align: left; ">DCR 17648-17649
 *          </td>
 *          <td style="text - align: left; ">MY22, clarified interface usage and added class name 
 *          needed for explicit intent definitions. Also removed the action variables as they are not needed for 
 *          explicit intents. Added trailer towing and CPA intents. Added remove event.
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
 *          <td style="text - align: left; ">2021-05-07
 *          </td>
 *          <td style="text - align: left; ">2.6
 *          </td>
 *          <td style="text - align: left; ">DCR 18819-18820
 *          </td>
 *          <td style="text - align: left; ">MY22, updated intent and event definitions to support the
 *          new CPA launch and event flows.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-06-28
 *          </td>
 *          <td style="text - align: left; ">2.7
 *          </td>
 *          <td style="text - align: left; ">DCR 18872
 *          </td>
 *          <td style="text - align: left; ">MY22, updated intent and event definition comments to reflect 
 *          tow nav and not CPA. Added intent and event definition for Reset Performance Values.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-05-13
 *          </td>
 *          <td style="text - align: left; ">3.0
 *          </td>
 *          <td style="text - align: left; ">DCR 18784
 *          </td>
 *          <td style="text - align: left; ">MY23, removed the activity undefined call back. There is no supporting
 *          use-case.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-06-24
 *          </td>
 *          <td style="text - align: left; ">3.1
 *          </td>
 *          <td style="text - align: left; ">DCR 1
 *          </td>
 *          <td style="text - align: left; ">MY23, removed comment references to activity undefined call back. 
 *          From CAE 2.6, updated intent and event definitions to support the new CPA launch and event flows.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-10-18
 *          </td>
 *          <td style="text - align: left; ">3.2
 *          </td>
 *          <td style="text - align: left; ">DCR 19975
 *          </td>
 *          <td style="text - align: left; ">MY23, added touch event API
 *          </td>
 *      </tr>
 *</table>
 *
 */

public interface IEventNotificationManager extends IFcaBaseInterface {
 
    /**
     * This interface version.
     */
    public static final String version = "3.2";
    
    // String type, package name of activity/view      
    public static final String EXTRA_APP_NAME = "com.fca.Uconnect.CommonApp.extra.APP_NAME";
    // String type, class Name of activity/view
    public static final String EXTRA_SCREEN_NAME = "com.fca.Uconnect.CommonApp.extra.SCREEN_NAME";
    // long type, MotionEvent.getRawX()
    public static final String EXTRA_TOUCH_X_LOCATION = "com.fca.Uconnect.CommonApp.extra.TOUCH_X_LOCATION";
    // long type, MotionEvent.getRawY()
    public static final String EXTRA_TOUCH_Y_LOCATION = "com.fca.Uconnect.CommonApp.extra.TOUCH_Y_LOCATION";
    // String type, {STATE_PRESSED, MotionEvent.getAction()
    public static final String EXTRA_KEY_ACTION = "com.fca.Uconnect.CommonApp.extra.KEY_ACTION";
    // long type, System.getCurrentTimeMillis()
    public static final String EXTRA_TIMESTAMP = "com.fca.Uconnect.CommonApp.extra.TIMESTAMP";
    // String type, KeyEvent.keyCodeToString(getKeyCode())
    public static final String EXTRA_KEY = "com.fca.Uconnect.CommonApp.extra.KEY";
    // String type, From activity resource entry
    public static final String EXTRA_KEY_LABEL = "com.fca.Uconnect.CommonApp.extra.KEY_LABEL";
    // String type, "hu" (for soft key), "swc" or "ics" for hard keys
    public static final String EXTRA_SOURCE = "com.fca.Uconnect.CommonApp.extra.SOURCE";
    // String type
    public static final String EXTRA_STATE = "com.fca.Uconnect.CommonApp.extra.STATE";
    // String type, {"BOTTOM", "GLOBAL", "MIDDLE", "POPUPS", "STATUS"}
    public static final String EXTRA_LAYER_NAME = "com.fca.Uconnect.CommonApp.extra.LAYER_NAME";
    
    /*
     * App Action Intent Definitions
     * 
     * Each Action (firmware event) is defined by a requirement and shall have a package name and Activity (class name) that can be associated 
     * with the event. This is done by using manifest receiver declarations for an explicit broadcast intent. 
     * The app that wants to receive the intent must have entries for package and class in its manifest to receive 
     * the intent. 
     * 
     * <meta-data android:name="com.fca.uconnect.CAE.package.EVENT" android:value="com.fca.uconnect.apppackage" />
     * <meta-data android:name="com.fca.uconnect.CAE.class.EVENT" android:value="com.fca.uconnect.apppackage.SomeActivity" />
     * 
     * The apps will also need to expose the activity to other apps as shown below.
     * <activity
     *      android:name=".SomeActivity"
     *      android:label="@string/title_activity_someactivity"
     *      android:exported="true">
     * </activity>
     * 
     * It should be noted that the app can also be included in the app drawer by including <category android:name="android.intent.category.LAUNCHER"
     * 
     * Example explicit Intent:
     * Intent intent = new Intent();
     * intent.setComponent(new ComponentName("com.fca.uconnect.apppackage", "com.fca.uconnect.apppackage.SomeActivity"));
     * startActivity(intent);
     */
            
    /**
     * Requirement: TUTORIAL_REQUEST Intent is sent after profile creation.
     * 
     * An app that wants to receive the Intent for this event must have these entries in its 
     * manifest.
     * 
     * <meta-data android:name="com.fca.uconnect.CAE.package.TUTORIAL_REQUEST" android:value="com.fca.uconnect.apppackage" />
     * <meta-data android:name="com.fca.uconnect.CAE.class.TUTORIAL_REQUEST" android:value="com.fca.uconnect.appackage.SomeActivity" />
     */
    public static final String PACKAGE_TUTORIAL_REQUEST = "com.fca.uconnect.CAE.package.TUTORIAL_REQUEST";
    public static final String CLASS_TUTORIAL_REQUEST = "com.fca.uconnect.CAE.class.TUTORIAL_REQUEST";
    
    /**
     * Requirement: CPA_NEW_LOGIN Intent is sent to launch the CPA app after the following two events.
     * 
     * 1. After profile creation (See Personal Account HMI - slide "New Profile Setup" flow).
     * 2. After the customization of the Default profile (See Personal Account HMI - slide 
     *    "Default Profiles - No Custom Profiles").
     * 
     * An app that wants to receive the Intent this event must have these entries in its manifest.
     * 
     * <meta-data android:name="com.fca.uconnect.CAE.package.CPA_NEW_LOGIN" android:value="com.fca.uconnect.apppackage" />
     * <meta-data android:name="com.fca.uconnect.CAE.class.CPA_NEW_LOGIN" android:value="com.fca.uconnect.appackage.SomeActivity" />
     */
    public static final String PACKAGE_CPA_NEW_LOGIN = "com.fca.uconnect.CAE.package.CPA_NEW_LOGIN";
    public static final String CLASS_CPA_NEW_LOGIN = "com.fca.uconnect.CAE.class.CPA_NEW_LOGIN";
    
    /**
     * Requirement: CPA_EDIT_LOGIN Intent is sent when the FCA account button is pressed 
     * in the "Edit" profile page. The 'Cloud Login Page' (CPA app) is launched and the "Maybe Later" 
     * will not be an option when accessing login page from Edit Profile. Refer to HMI requirement  
     * CONPR1 and CONPR3 - Connected Personal Account HMI Logic and Flow )
     * 
     * An app that wants to receive the Intent this event must have these entries in its 
     * manifest.
     * 
     * <meta-data android:name="com.fca.uconnect.CAE.package.CPA_EDIT_LOGIN" 
     *     android:value="com.fca.uconnect.apppackage" />
     * <meta-data android:name="com.fca.uconnect.CAE.class.CPA_EDIT_LOGIN" 
     *     android:value="com.fca.uconnect.appackage.SomeActivity" />
     */
    public static final String PACKAGE_CPA_EDIT_LOGIN = "com.fca.uconnect.CAE.package.CPA_EDIT_LOGIN";
    public static final String CLASS_CPA_EDIT_LOGIN = "com.fca.uconnect.CAE.class.CPA_EDIT_LOGIN";
    
    /**
     * Requirement: TOW_NAV_SETTINGS intent is sent when Towing Information on the Tow Nav page is selected.
     * 
     * This intent will send the trailer number as an extra on the intent.
     * 
     * The recipient of the intent shall be the Nav provider and the intention is to allow the customer
     * to enter trailer settings specific to routing.
     * 
     * <meta-data android:name="com.fca.uconnect.CAE.package.TOW_NAV_SETTINGS" 
     *     android:value="com.fca.uconnect.apppackage" />
     * <meta-data android:name="com.fca.uconnect.CAE.class.TOW_NAV_SETTINGS" 
     *     android:value="com.fca.uconnect.appackage.SomeActivity" />
     */
    public static final String PACKAGE_TOW_NAV_SETTINGS = "com.fca.uconnect.CAE.package.TOW_NAV_SETTINGS";
    public static final String CLASS_TOW_NAV_SETTINGS = "com.fca.uconnect.CAE.class.TOW_NAV_SETTINGS";
    
    /**
     * Requirement: intent launched when Reset Performance Values is selected from the Reset section of the 
     * Vehicle Settings.
     * 
     * The recipient of the intent shall be a performance app and the intention is to notify the performance app that
     * the Reset Performance Values has been selected.
     * 
     * <meta-data android:name="com.fca.uconnect.CAE.package.RESET_PERFORMANCE_VALUES" 
     *     android:value="com.fca.uconnect.apppackage" />
     * <meta-data android:name="com.fca.uconnect.CAE.class.RESET_PERFORMANCE_VALUES" 
     *     android:value="com.fca.uconnect.appackage.SomeActivity" />
     */
    public static final String PACKAGE_RESET_PERFORMANCE_VALUES = "com.fca.uconnect.CAE.package.RESET_PERFORMANCE_VALUES";
    public static final String CLASS_RESET_PERFORMANCE_VALUES = "com.fca.uconnect.CAE.class.RESET_PERFORMANCE_VALUES";
    
    /**
     * Requirement: Firmware collects MotionEvents that are not type "move" if {@link IAppEventManager#ACTION_ACTIVATE_TOUCH_EVENTS}
     * has been sent. 
     * 
     * The firmware shall send the event data as the event occurs unless the CPU utilization exceeds 90%. 
     * In the cases where CPU utilization exceeds 90% the firmware shall cache the event until the CPU 
     * utilization is less than 90%.
     * 
     * Intent: {@link #PACKAGE_TOUCH_EVENT} {@link #CLASS_TOUCH_EVENT}
     *
     * Extras {@link android.content.Intent#getExtra}:
     * 1. {@link #EXTRA_APP_NAME}: String type, package name of activity/view
     * 2. {@link #EXTRA_SCREEN_NAME}: String type, class Name of activity/view
     * 3. {@link #EXTRA_TOUCH_X_LOCATION}: long type, MotionEvent.getRawX()
     * 4. {@link #EXTRA_TOUCH_Y_LOCATION}: long type, MotionEvent.getRawY()
     * 5. {@link #EXTRA_KEY_ACTION}: String type, {STATE_PRESSED, MotionEvent.getAction()
     * 6. {@link #EXTRA_TIMESTAMP}: long type, System.getCurrentTimeMillis();
     *
     * Manifest entries required to receive the intent.
     * <meta-data android:name="com.fca.uconnect.CAE.package.TOUCH_EVENT" android:value="com.fca.uconnect.apppackage" />
     * <meta-data android:name="com.fca.uconnect.CAE.class.TOUCH_EVENT" android:value="com.fca.uconnect.appackage.Activity" />
     */
     public static final String PACKAGE_TOUCH_EVENT = "com.fca.uconnect.CAE.package.TOUCH_EVENT";
     public static final String CLASS_TOUCH_EVENT = "com.fca.uconnect.CAE.class.TOUCH_EVENT";
     
    /**
     * Requirement: Firmware collects KeyEvents if {@link IAppEventManager#ACTION_ACTIVATE_KEY_EVENTS}
     * has been sent. 
     *
     * The firmware shall send the event data as the event occurs unless the CPU utilization exceeds 90%. 
     * In the cases where CPU utilization exceeds 90% the firmware shall cache the event until the CPU 
     * utilization is less than 90%.
     * 
     * Intent: {@link #PACKAGE_KEY_EVENT} {@link #CLASS_KEY_EVENT}
     *
     * Extras {@link android.content.Intent#getExtra}:
     * 1. {@link #EXTRA_APP_NAME}: String type, package name of activity/view
     * 2. {@link #EXTRA_SCREEN_NAME}: String type, class Name of activity/view
     * 3. {@link #EXTRA_KEY}: String type, KeyEvent.keyCodeToString(getKeyCode());
     * 4. {@link #EXTRA_KEY_LABEL}: String type, From activity resource entry
     * 5. {@link #EXTRA_SOURCE}: String type, "hu" (for soft key), "swc" or "ics" for hard keys
     * 6. {@link #EXTRA_STATE}: String type,{"STATE_PRESSED", "STATE_LONG_PRESSED", "STATE_RELEASED", "KEY_MULTIPLE"}
     * 7. {@link #EXTRA_TIMESTAMP}: long type, System.getCurrentTimeMillis();
     *
     * Manifest entries required to receive the intent.
     * <meta-data android:name="com.fca.uconnect.CAE.package.KEY_EVENT" android:value="com.fca.uconnect.apppackage" />
     * <meta-data android:name="com.fca.uconnect.CAE.class.KEY_EVENT" android:value="com.fca.uconnect.appackage.Activity" />
     */
     public static final String PACKAGE_KEY_EVENT = "com.fca.uconnect.CAE.package.KEY_EVENT";
     public static final String CLASS_KEY_EVENT = "com.fca.uconnect.CAE.class.KEY_EVENT";    
   
    /**
     * Requirement: Firmware collects screen transition events if {@link IAppEventManager#ACTION_ACTIVATE_SCREEN_EVENTS}
     * has been sent. 
     *
     * The firmware shall send the event data as the event occurs unless the CPU utilization exceeds 90%. 
     * In the cases where CPU utilization exceeds 90% the firmware shall cache the event until the CPU 
     * utilization is less than 90%.
     * 
     * Intent: {@link #PACKAGE_SCREEN_EVENT} {@link #CLASS_SCREEN_EVENT}
     *
     * Extras {@link android.content.Intent#getExtra}:
     * 1. {@link #EXTRA_LAYER_NAME}: String type, {"BOTTOM", "GLOBAL", "MIDDLE", "POPUPS", "STATUS"}
     * 2. {@link #EXTRA_SCREEN_NAME}: String type, class Name of activity/view
     * 3. {@link #EXTRA_STATE}: String type, {"ON", "OFF"}
     * 4. {@link #EXTRA_TIMESTAMP}: long type, System.getCurrentTimeMillis();
     *
     * Manifest entries required to receive the intent.
     * <meta-data android:name="com.fca.uconnect.CAE.package.SCREEN_EVENT" android:value="com.fca.uconnect.apppackage" />
     * <meta-data android:name="com.fca.uconnect.CAE.class.SCREEN_EVENT" android:value="com.fca.uconnect.appackage.Activity" />
     */
     public static final String PACKAGE_SCREEN_EVENT = "com.fca.uconnect.CAE.package.SCREEN_EVENT";
     public static final String CLASS_SCREEN_EVENT = "com.fca.uconnect.CAE.class.SCREEN_EVENT";    

    /**
     * Requirement: sent with the current trailer number as an extra.
     */
    public static final String EXTRA_TRAILER_NUMBER = "com.fca.uconnect.CAE.extra.TRAILER_NUMBER";
    
    /*
     * Event definitions for the Firmware Event Data Store
     */
    
    /**
     * Customer tutorials have been viewed.
     * 
     * Not found in the Firmware Event Data Store means the tutorials are not complete.
     */
    public static final int EVENT_TUTORIALS_COMPLETE = 1;
    
    /**
     * CPA Connected Event
     * 
     * If EVENT_CPA_CONNECTED is in the Firmware Event Data Store the current profile is connected.
     * If EVENT_CPA_CONNECTED is NOT in the Firmware Event Data Store the current profile is not connected.
     * 
     * EVENT_CPA_CONNECTED shall be used by the firmware to set the cloud icon that appears next to the profile avatar 
     * on the All Profiles tab and the Edit Profile tab as specified in Personal Account HMI req: ALLPR6.
     */    
    public static final int EVENT_CPA_CONNECTED      = 2;

    /**
     * Set the event for the current profile.
     * 
     * @param EVENT 
     * @return true if request was successful, false if the request failed.
     * @throws PropertyNotSupported if this method is not available.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_EVENT_WRITE_LOW
     */
    abstract public boolean set(int event) throws PropertyNotSupported;
    
    /**
     * Remove the event for the current profile.
     * 
     * @param EVENT 
     * @return true if request was successful, false if the request failed.
     * @throws PropertyNotSupported if this method is not available.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_EVENT_WRITE_LOW
     */
    abstract public boolean remove(int event) throws PropertyNotSupported;
    
    /**
     * Gets the list of events associated with the current profile.
     * 
     * @return an array of events. If there are no events then null is returned.
     * 
     * @throws PropertyNotSupported if this method is not available.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_EVENT_READ_LOW
     */
    abstract public ArrayList<Integer> getEvents() throws PropertyNotSupported;
}
