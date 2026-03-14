package com.fca.uconnect.managers;

import com.fca.uconnect.InvalidID;
import com.fca.uconnect.PropertyNotSupported;

import com.fca.uconnect.InvalidRemoteViews;

import android.widget.RemoteViews;

/**
 * IStatusBarManager
 * 
 * Icons or dynamic content placed on the status bar will not persist over ignition cycles so they must
 * be added each time an app runs.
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
 *          <td style="text-align: left;">2019-06-14
 *          </td>
 *          <td style="text-align: left;">1.1
 *          </td>
 *          <td style="text-align: left;">DCR 14223, 14224
 *          </td>
 *          <td style="text-align: left;">MY21 R1, removed unneeded import.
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
 *          <td style="text - align: left; ">MY21, added a comment for onContentShownChange.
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
 *          2.7 DCR 18872. Updated comments in addIconToStatusBarList and setDynamicContentToNotification, to include updated handling of the
 *          RemoteViews parameter.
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
 *      </tr>
 *</table>
 *
 */
public interface IStatusBarManager extends IFcaBaseInterface {
    
    /**
     * This interface version.
     */
    public static final String version = "3.2";
    
    /**
     * Status bar priorities are defined by HMI.
     */
    public static final int VALUE_PRIORITY_ONE   = 1;
    public static final int VALUE_PRIORITY_TWO   = 2;
    public static final int VALUE_PRIORITY_THREE = 3;
    public static final int VALUE_PRIORITY_FOUR  = 4;
    public static final int VALUE_PRIORITY_FIVE  = 5;

    /**
     * Set dynamic content (icon, text, both) to notification area. Will be subject to priority arbitration.
     * 
	 * The firmware should not render the RemoteViews object passed as argument directly on the notification pop-up. Instead,
     * the firmware should create a copy of this object and render this copy on the notification pop-up.
	 *
	 * Whenever an app wants to update a notification content, it is expected that the app will generate a new RemoteViews object
	 * and call setDynamicContentToNotification again with the new one. The firmware shall then update the notification.
	 * 
	 * In case the app tries to pass a RemoteView object that has already been passed on a previous call to this API then firmware shall
	 * throw a InvalidRemoteViews exception.
	 *	 
     * @param dynamicContentRv
     * @param priority for the app. Apps using the same priority will be overridden.
     * @param callback
     * @return id for the content. The Id is used to remove the content.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @throws InvalidRemoteViews in case the app tries to pass a RemoteView object that has already been passed.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_STATUSBAR_WRITE_LOW)
     */
	int setDynamicContentToNotification(RemoteViews dynamicContentRv, int priority, FCAIStatusBarDynamicContent callback)
	        throws InvalidRemoteViews, PropertyNotSupported;

	/**
     * Remove previously set dynamic content from the notification area.  Pass in the returned Id use
     * 
     * @param id returned from the setDynamicContentToNotification API call.
     * @return boolean success indicator
     * @throws PropertyNotSupported if the platform does not support this API.
     * @throws InvalidID if the Id was not returned by the setDynamicContentToNotification API call.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_STATUSBAR_WRITE_LOW)
     */
	boolean removeNotification(int id) throws PropertyNotSupported, InvalidID;

    /**
     * Add an icon to the reconfigurable selection list in the status bar.
	 *
	 * The firmware should not render the RemoteViews object passed as argument directly on the status bar. Instead,
     * the firmware should create a copy of this object and render this copy on the Status Bar.
	 *
	 * Whenever an app wants to update an icon that is already on the Status Bar it is expected to generate a new RemoteViews object
	 * and call addIconToStatusBarList again with the new object. The firmware shall then replace the old icon with the new RemoteViews.
	 * 
	 * In case the app tries to pass a RemoteView object that has already been passed on a previous call to this API then firmware shall
	 * throw a InvalidRemoteViews exception.
	 *
     * @param iconCfgRv
     * @param callback
     * @return id for the icon. This id is used to remove the icon.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @throws InvalidRemoteViews in case the app tries to pass a RemoteView object that has already been passed.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_STATUSBAR_WRITE_LOW)
     */
	int addIconToStatusBarList(RemoteViews iconCfgRv, FCAIStatusBarIconCallback callback) 
	        throws PropertyNotSupported, InvalidRemoteViews;
	
	 /**
     * Remove an icon from the reconfigurable selection list in the status bar.
     * 
     * @param id returned from the addIconToStatusBarList API call.
     * @return boolean success indicator.
     * @throws PropertyNotSupported if the platform does not support this API.
     * @throws InvalidID if the Id was not returned by the addIconToStatusBarList API call.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_STATUSBAR_WRITE_LOW)
     */
	boolean removeIconFromStatusBarlist(int id) throws InvalidID;
	
    /**
     * Registers listening for changes to the Status Bar Dynamic Content.
     * 
     * @param callBack for status bar dynamic content notifications.
     * @return boolean value to determine success
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_STATUSBAR_READ_LOW)
     */
    boolean registerStatusBarDynamicContentChange(FCAIStatusBarDynamicContent callBack);

    /**
     * Unregisters listening for changes to the Status Bar Dynamic Content.
     * 
     * @param callBack for status bar dynamic content notifications.
     * @return boolean value to determine success
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_STATUSBAR_READ_LOW)
     */
    boolean unregisterStatusBarDynamicContentChange(FCAIStatusBarDynamicContent callBack);
	
    /**
     * Registers listening for changes to the Status Bar Icon.
     * 
     * @param callBack for status bar icon notifications.
     * @return boolean value to determine success
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_STATUSBAR_READ_LOW)
     */
    boolean registerStatusBarIconChange(FCAIStatusBarIconCallback callBack);

    /**
     * Unregisters listening for changes to the Status Bar Icon.
     * 
     * @param callBack for status bar icon notifications.
     * @return boolean value to determine success
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_STATUSBAR_READ_LOW)
     */
    boolean unregisterStatusBarIconChange(FCAIStatusBarIconCallback callBack);

	/**
	 * Notifications related to the clickable area in the status bar for app icons and text.
	 */
    
	public interface FCAIStatusBarDynamicContent {
		default void onContentPressed(int id) { }
		
		/**
		 * Notification to let an app know if its icon was removed from the status bar.
		 * @param id of the icon
		 * @param isShown icon state
		 */
		default void onContentShownChange(int id, boolean isShown) { }
	}

	/**
	 * Notifications related to the clickable area in the status bar for app icons.
	 */
	public interface FCAIStatusBarIconCallback {
		default void onIconPressed(int id) { }
		default void onIconShownChange(int id, boolean isShown) { }
	}
}
