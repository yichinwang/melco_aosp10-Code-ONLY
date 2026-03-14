package com.fca.uconnect.appmanager;

/**
 * Application Management Constant and Intent Definitions.
 *
 * These intents must be used called with a sendBroadcast. More instructions
 * can be found in the Uconnect Developer Portal under Code Requirements.
 * 
 * NOTE: the intent definitions in this class override the previous AppManager_intent.txt
 * definitions. AppManager_intent.txt is no longer valid.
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
 *          <td style="text - align: left; ">2019-05-23
 *          </td>
 *          <td style="text - align: left; ">1.0
 *          </td>
 *          <td style="text - align: left; ">DCR 13822
 *          </td>
 *          <td style="text - align: left; ">MY21, initial version.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2019-08-12
 *          </td>
 *          <td style="text - align: left; ">1.1
 *          </td>
 *          <td style="text - align: left; ">DCR 14223, 14224
 *          </td>
 *          <td style="text - align: left; ">MY21, changed keys to consistent values, 
 *              changed error code to consistent values, added intent CLEAR_PERSONAL_DATA_RTN, 
 *              modified VERIFY_DRM, added comments for APP_RTN
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2019-09-20
 *          </td>
 *          <td style="text - align: left; ">1.2
 *          </td>
 *          <td style="text - align: left; ">DCR 14629
 *          </td>
 *          <td style="text - align: left; ">MY21, updates based on Harman proposal. Added error values for
 *          verify DRM to determine subscribed, registered.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-01-13
 *          </td>
 *          <td style="text - align: left; ">1.3
 *          </td>
 *          <td style="text - align: left; ">DCR 15077
 *          </td>
 *          <td style="text - align: left; ">MY21, Updated the sequence of events in clear personal data to 
 *          better support handling TBM clear personal data failure. Changed references to ERROR_PACKAGE_NOT_FOUND 
 *          to ERROR_APK_NOT_FOUND.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-04-24
 *          </td>
 *          <td style="text - align: left; ">1.4
 *          </td>
 *          <td style="text - align: left; ">DCR 15836-15838
 *          </td>
 *          <td style="text - align: left; ">MY21, added ERROR_INSTALL_CONDITION to support install 
 *          condition error checking.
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
 *          <td style="text - align: left; ">2020-08-18
 *          </td>
 *          <td style="text - align: left; ">2.2
 *          </td>
 *          <td style="text - align: left; ">DCR 16562-16563
 *          </td>
 *          <td style="text - align: left; ">MY22, updated conditions for the DRM grantlist error. Documentation only.
 *          Also, added comments the clarify that the DRM properties jar file is valid with or without additional lines 
 *          in the manifest.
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
 *          <td style="text - align: left; ">2021-06-24
 *          </td>
 *          <td style="text - align: left; ">3.1
 *          </td>
 *          <td style="text - align: left; ">DCR 18820
 *          </td>
 *          <td style="text - align: left; ">MY23, removed extra EXTRA_PACKAGE_NAME. It was causing app failures 
 *          when used.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-10-25
 *          </td>
 *          <td style="text - align: left; ">3.2
 *          </td>
 *          <td style="text - align: left; ">DCR 19975
 *          </td>
 *          <td style="text - align: left; ">MY23, version number updated as part of the package
 *          release.
 *          </td>
 *      </tr>
 *</table>
 *
 */
public class AppManager {
   
    /**
     * This class version.
     */
    public static final String version = "3.2";
    
    /**
     * Intent requests AppManager to install app(s)
     * <p>
     * App Install Sequence:
     * 1. If the installing app does not have a valid permissions Android will not allow Broadcast.
     * 2. If there are no apps to be installed return, ERROR_NO_APPS_LISTED.
     * 3. For each app:
     *    a. if the app apk is not found at the URI return, ERROR_APK_NOT_FOUND
     *    b. if the app was not signed by FCA return, ERROR_APK_NOT_SIGNED.
     *    c. if the file system does not have space return, ERROR_FILESIZE
     *    d. if app manager can't write to the file system return, ERROR_IO.
     *    e. if PackageInstaller is unable to install the app return a PackageInstaller error code.
     *    f. install app
     * <p>
     * Parameters:
     * action: {@link #ACTION_INSTALL_APPS}
     * package: "com.fca.uconnectservice" (explicit intent), {@link android.content.Intent#setPackage}
     * <p>
     * ClipData: {@link android.content.ClipData}: set over {@link android.content.Intent#setClipData}
     * , mandatory if install more than 1 app with single request but optional if install only 1
     * package (because it can pass Uri via {@link android.content.Intent#setData})), host one or
     * more ClipData.Item, each ClipData.Item contains the {@link android.net.Uri} of apk file,
     * which generate by {@link androidx.core.content.FileProvider#getUriForFile}
     * <p>
     * data(optional): {@link android.net.Uri} which created by
     * {@link androidx.core.content.FileProvider#getUriForFile} , pass via
     * {@link android.content.Intent#setData(android.net.Uri)}, only applicable if install 1 app at
     * a time.
     * <p>
     * Extras: {@link android.content.Intent#putExtra}
     * 1. {@link #EXTRA_REQUEST_CODE}: int type, similar meaning of
     * requestCode in {@link android.app.Activity#startActivityForResult}, AppManager will
     * set this code as message id in response Message {@link android.os.Message}
     * 2. {@link #EXTRA_CALLBACK}: {@link android.os.Messenger}object,
     * AppManager sends back result over it
     * 3. {@link #EXTRA_CONTINUE_ON_FAIL}: optional, boolean type, when
     * installing multiple apps in one request, AppManager will continue to install next
     * app if previous fails, AppManager considers it as false if omit this parameter in Intent
     * <p>
     * Callback:
     * Message object, which includes:
     * message id: request code that included in request Intent
     * message.arg1: int type, Result, value is either {@link #RESULT_OK}
     * {@link #RESULT_NOK},{@link #RESULT_UNKNOWN}
     * <p>
     * message.arg2: int type, Error code if RESULT is {@link #RESULT_NOK}
     * data({@link android.os.Bundle} type, retrieve over {@link android.os.Message#getData}),include:
     * 1. {@link #EXTRA_STATE}: int type, overall State, value is either
     * {@link #STATE_UNKNOWN}, {@link #STATE_INSTALL_STARTED}, {@link #STATE_INSTALL_FINISHED},
     * {@link #STATE_INSTALL_FAILED}
     * 2. {@link #EXTRA_PROGRESS}: float[2] type, [0] indicates the overall progress, [1] indicates
     * the current package installing progress, retrieve over
     * {@link android.os.Bundle#getFloatArray(String)}
     * 3. {@link android.content.Intent#EXTRA_PACKAGE_NAME}: String type, indicate what's the
     * package current installing
     * <p>
     * Example code published in the Uconnect Developer portal.
     */
    public static final String ACTION_INSTALL_APPS = "com.fca.Uconnect.CommonApp.INSTALL_APPS";
    
    /**
     * Intent requests AppManager to uninstall app(s)
     * <p>
     * App Uninstall Sequence:
     * 1. If the uninstalling app does not have a valid permissions Android will not allow Broadcast.
     * 2. If there are no apps to be uninstalled return, ERROR_NO_APPS_LISTED.
     * 3. For each app:
     *    a. if the app package is not installed return, ERROR_APK_NOT_FOUND
     *    b. if app manager can't write to the file system return, ERROR_IO.
     *    c. if PackageInstaller is unable to uninstall the app return a PackageInstaller error code.
     *    d. uninstall app
     * <p>
     * Parameters:
     * action: {@link #ACTION_UNINSTALL_APPS}
     * package: "com.fca.uconnectservice" (explicit intent) {@link android.content.Intent#setPackage}
     * ClipData(mandatory if uninstall more than 1 app with single request but optional if uninstall
     * only 1 package which can pass via extra): host one or more ClipData.Item, each
     * ClipData.Item contains the package name string that needs to be uninstalled
     * Extras {@link android.content.Intent#putExtra}:
     * 1. {@link #EXTRA_REQUEST_CODE}: int type, similar meaning of
     * requestCode in {@link android.app.Activity#startActivityForResult}, AppManager will
     * set this code as message id in response Message {@link android.os.Message}
     * 2. {@link #EXTRA_CALLBACK}: Messenger {@link android.os.Messenger}
     * object, AppManager sends back result over it
     * 3. {@link #EXTRA_CONTINUE_ON_FAIL}: optional, boolean type, when
     * uninstalling multiple apps in one request, AppManager will continue to uninstall next
     * app if previous fails, AppManager considers it as false if omit this parameter in Intent
     * 4. {@link android.content.Intent#EXTRA_PACKAGE_NAME}: (Optional) String type, the package
     * name of the app needs to be uninstalled, this is more convenient if only uninstall one
     * package with single request
     * <p>
     * Callback:
     * Message object, which includes:
     * message id: request code that included in request Intent
     * message.arg1: int type, Result, value is either {@link #RESULT_OK}
     * {@link #RESULT_NOK},{@link #RESULT_UNKNOWN}
     * message.arg2: int type, Error code if RESULT is {@link #RESULT_NOK}
     * data(Bundle type, {@link android.os.Message#getData}): which include:
     * 1. {@link #EXTRA_STATE}: int type, int type, overall State, value is either
     * {@link #STATE_UNKNOWN}, {@link #STATE_UNINSTALL_STARTED},
     * {@link #STATE_UNINSTALL_FINISHED}, {@link #STATE_UNINSTALL_FAILED}
     * 2. {@link #EXTRA_PROGRESS}: float[2] type, overall installing progress if uninstall multiple
     * apps in one request, [0] indicates the overall progress, [1] indicates individual app
     * uninstall progress, note AOSP doesn't support detail progress update for package uninstalling,
     * for the progress actually change from 0.0f -> 1.0f which is quite different from installing.
     * retrieve over {@link android.os.Bundle#getFloatArray(String)}
     * <p>
     * 3. {@link android.content.Intent#EXTRA_PACKAGE_NAME}: String type, indicate what's the
     * package current uninstalling
     * <p>
     * Example code published in the Uconnect Developer portal.
     */
    public static final String ACTION_UNINSTALL_APPS = "com.fca.Uconnect.CommonApp.UNINSTALL_APPS";

    /**
     * Intent requests AppManager to perform RTN
     * <p>
     * App Return To New Sequence:
     * 1. If the requesting app does not have a valid permissions return Android will not allow Broadcast.
     * 2. App Manager requests TBMController.tbmReset( Restore App )
     * 3. App Manager waits for success ack (TBMController.onResetAckReceived( Restore App  )
     * 4. App Manager requests HU app RTN. This will remove installed apps and install the apps
     *    in the KIM package.
     * <p>
     * NOTE: apps flagged in drm.rstExempt shall not be uninstalled.
     * <p>
     * Parameters:
     * action: {@link #ACTION_APP_RTN}
     * package: "com.fca.uconnectservice" (explicit intent),{@link android.content.Intent#setPackage}
     * Extras {@link android.content.Intent#putExtra}:
     * 1. {@link #EXTRA_REQUEST_CODE}: int type, similar meaning of requestCode in
     * {@link android.app.Activity#startActivityForResult}, AppManager will set this code as
     * message id in response Message {@link android.os.Message}
     * 2. {@link #EXTRA_CALLBACK}: Messenger {@link android.os.Messenger} object, AppManager sends
     * back result over it
     * <p>
     * Callback:
     * Message object, which includes:
     * message id: request code that included in request Intent
     * 1. message.arg1: int type, Result, value is either {@link #RESULT_OK}
     * {@link #RESULT_NOK}
     * 2. message.arg2: int type, error code if result is {@link #RESULT_NOK}
     * <p>
     * Example code published in the Uconnect Developer portal.
     */
    public static final String ACTION_APP_RTN = "com.fca.Uconnect.CommonApp.APP_RTN";
    
    /**
     * Intent requests AppManager to perform clear all personal data and RTN
     * <p>
     * App Clear Personal Data Return To New Sequence:
     * 1. If the requesting app does not have a valid permissions Android will not allow Broadcast.
     * 2. App Manager requests TBMController.tbmReset( Clear Personal Data ), also does delete of WiFi information.
     * 3. App Manager waits for success ack (TBMController.onResetAckReceived( Clear Personal Data  ).
     * 4. App Manager requests TBMController.tbmReset( Restore App ).
     * 5. App Manager waits for success ack TBMController.onResetAckReceived( Restore App ).
     * 6. App Manager requests HU Clear Personal Data.
     * 7. App Manager requests HU app RTN. This will remove installed apps and install the apps
     *    in the KIM package.
     * <p>
     * Note: All steps in this process shall be executed even if there is a failure in one of the steps.
     * <p>
     * NOTE: apps flagged in drm.rstExempt shall not be uninstalled.
     * <p>
     * Parameters:
     * action: {@link #ACTION_CLEAR_PERSONAL_DATA_RTN}
     * package: "com.fca.uconnectservice" (explicit intent),{@link android.content.Intent#setPackage}
     * Extras {@link android.content.Intent#putExtra}:
     * 1. {@link #EXTRA_REQUEST_CODE}: int type, similar meaning of requestCode in
     * {@link android.app.Activity#startActivityForResult}, AppManager will set this code as
     * message id in response Message {@link android.os.Message}
     * 2. {@link #EXTRA_CALLBACK}: Messenger {@link android.os.Messenger} object, AppManager sends
     * back result over it
     * <p>
     * Callback:
     * Message object, which includes:
     * message id: request code that included in request Intent
     * 1. message.arg1: int type, Result, value is either {@link #RESULT_OK}
     * {@link #RESULT_NOK}
     * 2. message.arg2: int type, error code if result is {@link #RESULT_NOK}
     *    A RESULT_NOK will be sent for a failure in any step of the clear personal data. In the case of
     *    a failure all steps that can be executed shall still be executed.
     * <p>
     * Example code published in the Uconnect Developer portal.
     */
    public static final String ACTION_CLEAR_PERSONAL_DATA_RTN = "com.fca.Uconnect.CommonApp.CLEAR_PERSONAL_DATA_RTN";

    /**
     * Intent requests AppManager to perform DRM verification
     * <p>
     * Verify DRM Sequence:
     * 1. If the requesting app does not have a valid permissions Android will not allow Broadcast.
     * 2. if the app package is not installed return, ERROR_APK_NOT_FOUND.
     * 3. if DRM is not present return, ERROR_NO_DRM.
     * Note: if app package is included in the registrationExempt then skip the registration and 
     * subscription check.
     * 4. if DRM stage is NOT_REGISTERED or BASIC_STAGE_1 return, ERROR_VEH_NOT_REGISTERED.
     * 5. if DRM stage is FULL_STAGE_2 return, ERROR_NO_ACTIVE_SUBSCRIPTION.
     * 6. if app package is not in the appDRM property grant list return, ERROR_DRM_GRANTLIST.
     * 7. if the current date is not within the begin time stamp through end date time stamp
     *    return, ERROR_DRM_EXPIRY.
     * <p>
     * Parameters:
     * action: {@link #ACTION_VERIFY_DRM}
     * package: "com.fca.uconnectservice" (explicit intent),{@link android.content.Intent#setPackage}
     * Extras {@link android.content.Intent#putExtra}:
     * 1. {@link #EXTRA_REQUEST_CODE}: int type, similar meaning of
     * requestCode in {@link android.app.Activity#startActivityForResult}, AppManager will
     * set this code as message id in response Message {@link android.os.Message}
     * 2. {@link #EXTRA_CALLBACK}: Messenger {@link android.os.Messenger} object, AppManager sends
     * back result over it
     * 3.  {@link android.content.Intent#EXTRA_PACKAGE_NAME}: String type, the package name of the
     * app needs to be verified
     * <p>
     * Callback:
     * Message object, which includes:
     * message id: request code that included in request Intent
     * message.arg1: int type, Result, value is either {@link #RESULT_OK}, {@link #RESULT_NOK}
     * message.arg2: int type, error code if result is {@link #RESULT_NOK}
     * <p>
     * Example code published in the Uconnect Developer portal.
     */
    public static final String ACTION_VERIFY_DRM = "com.fca.Uconnect.CommonApp.VERIFY_DRM";

    /**
     * Intent requests AppManager to return last reset (ACTION_APP_RTN) epoch time(milliseconds).
     * <p>
     * Parameters:
     * action: {@link #ACTION_CHECK_LAST_RESET}
     * package: "com.fca.uconnectservice" (explicit intent),{@link android.content.Intent#setPackage}
     * Extras {@link android.content.Intent#putExtra}:
     * 1. {@link #EXTRA_REQUEST_CODE}: int type, similar meaning of
     * requestCode in {@link android.app.Activity#startActivityForResult}, AppManager will
     * set this code as message id in response Message {@link android.os.Message}
     * 2. {@link #EXTRA_CALLBACK}: Messenger {@link android.os.Messenger} object, AppManager sends
     * back result over it
     *
     * <p>
     * Callback:
     * Message object, which includes:
     * message id: request code that included in request Intent
     * 1. message.arg1: int type, Result, value is either {@link #RESULT_OK}
     * {@link #RESULT_NOK}
     * 2. message.arg2: int type, error code if result is {@link #RESULT_NOK}
     * 3. data(Bundle type, {@link android.os.Message#getData}): which include:
     *   {@link #EXTRA_TIME}, long type, last reset epoch time in milliseconds, retrieve over
     *   {@link android.os.Bundle#getLong}
     * <p>
     * Example code published in the Uconnect Developer portal.
     */
    public static final String ACTION_CHECK_LAST_RESET = "com.fca.Uconnect.CommonApp.CHECK_LAST_RESET";

    /**
     * Intent requests AppManager to return DRM raw data in JSON format for a single app or the entire
     * DRM property file if request is not for a single app. 
     * <p>
     * Get DRM also can be used by AppManager to query DRM info actively from Aota/Drm service. 
     * The expectation is that Aota/Drm service would implement the get DRM intent to allow app manager
     * to get the DRM. The main use-case for this is if the DRM version app manager has becomes corrupt.
     * <p>
     * Parameters:
     * action: {@link #ACTION_GET_DRM}
     * package: "com.fca.uconnectservice" if sends by 2nd party apps or Drm app package name if
     * sends by AppManager (explicit intent), set over {@link android.content.Intent#setPackage}
     * Extras {@link android.content.Intent#putExtra}:
     * 1. {@link #EXTRA_REQUEST_CODE}: int type, similar meaning of
     * requestCode in {@link android.app.Activity#startActivityForResult}, AppManager will
     * set this code as message id in response Message {@link android.os.Message}
     * 2. {@link #EXTRA_CALLBACK}: Messenger {@link android.os.Messenger} object, AppManager sends
     * back result over it
     * 3.  {@link android.content.Intent#EXTRA_PACKAGE_NAME} (Optional): String type, Omitted
     * means all DRM will be returned
     * <p>
     * Callback:
     * Message object, which includes:
     * message id: request code that included in request Intent
     * 1. message.arg1: int type, Result, value is either {@link #RESULT_OK}
     * {@link #RESULT_NOK}
     * 2. message.arg2: int type, error code if result is {@link #RESULT_NOK}
     * 3. data(Bundle type, {@link android.os.Message#getData}): which include:
     *   a. if AppManager is responding to a get DRM request from an app:
     *      {@link android.content.Intent#EXTRA_TEXT}, String type, the Drm content, entire Drm 
     *      file content if omit package name in request intent extra, retrieve over 
     *      {@link android.os.Bundle#getString}. the string content should same as content in DRM file, 
     *      include the new line character at the end of each properties.
     *   b. if AppManager is requesting DRM from an app
     *   {@link android.content.Intent#EXTRA_STREAM} if it is Drm app responds to App Manager,
     *   Drm file uri {@link android.net.Uri}
     * <p>
     * Example code published in the Uconnect Developer portal.
     */
    public static final String ACTION_GET_DRM = "com.fca.Uconnect.CommonApp.GET_DRM";

    /**
     * Intent requests AppManager to process new Drm
     * <p>
     * Process New DRM (New DRM properties is contained in a jar file) Sequence:
     * 1. If the requesting app does not have a valid permissions Android will not allow Broadcast.
     * 2. If the DRM properties jar is not found at the URI return, ERROR_NO_DRM.
     * 3. If the DRM properties jar does not have a valid FCA signature return, ERROR_SIGNATURE.
     *    DRM properties jar generated by the FCA servers are valid with or without the following two 
     *    lines in the DRM manifest.
     *       Manifest-Version: 1.0
     *       Created-By: 11.0.2 (Oracle Corporation)
     * 4. If the DRP properties can't be parsed return, ERROR_PARSE_FILE.
     * 5. install/update DRM properties.
     * <p>
     * Parameters:
     * action: @link #ACTION_PROCESS_NEW_DRM}
     * package: "com.fca.uconnectservice" (explicit intent), {@link android.content.Intent#setPackage}
     * data: Drm file {@link android.net.Uri} which created by
     * {@link androidx.core.content.FileProvider#getUriForFile} , pass via
     * {@link android.content.Intent#setData(android.net.Uri)}
     *  <p>
     * Extras{@link android.content.Intent#putExtra} (optional):
     * 1. "com.fca.Uconnect.CommonApp.extra.REQUEST_CODE": int type, similar meaning of
     * requestCode in {@link android.app.Activity#startActivityForResult}, AppManager will
     * set this code as message id in response Message {@link android.os.Message}
     * 2. "com.fca.Uconnect.CommonApp.extra.CALLBACK": Messenger object, AppManager sends
     * back result over it
     * Callback (if set CallBack in request intent):
     * Message object, which includes:
     * message id: request code that included in request Intent
     * message.arg1: int type, Result, value is either {@link #RESULT_OK}, {@link #RESULT_NOK}
     * <p>
     * Example code published in the Uconnect Developer portal.
     */
    public static final String ACTION_PROCESS_NEW_DRM = "com.fca.Uconnect.CommonApp.PROCESS_NEW_DRM";

    public static final String UCONNECT_SERVICE_PACKAGE = "com.fca.uconnectservice";
    
    /**
     * Intent that AppManager start 2nd party app service over
     * {@link android.content.Context#startForegroundService}
     * guidance: https://developer.android.com/about/versions/oreo/background?hl=en#services
     * app service needs to call {@link android.app.Service#startForeground} when service starting
     * up, otherwise ANR error
     * example:
     * <service android:name=".XXXService"
     *     android:exported="true"
     *     android:permission="com.fca.Uconnect.CommonApp.permission.AUTO_START">
     *     <intent-filter>
     *         <action android:name="com.fca.Uconnect.CommonApp.AUTO_START"/>
     *     </intent-filter>
     * </service>
     */
    public static final String ACTION_AUTO_START = "com.fca.Uconnect.CommonApp.AUTO_START";
    
    // AppManager sends out to tell the intent handling result
    public static final int RESULT_UNKNOWN = -1;
    public static final int RESULT_OK = android.content.pm.PackageInstaller.STATUS_SUCCESS; // 0
    public static final int RESULT_NOK = android.content.pm.PackageInstaller.STATUS_FAILURE; // 1

    /**
     * int,  error code if any during install/uninstall
     * the other error codes maybe:
     * {@link android.content.pm.PackageInstaller#STATUS_FAILURE} (1)
     * {@link android.content.pm.PackageInstaller#STATUS_FAILURE_BLOCKED} (2)
     * {@link android.content.pm.PackageInstaller#STATUS_FAILURE_ABORTED} (3)
     * {@link android.content.pm.PackageInstaller#STATUS_FAILURE_INVALID} (4)
     * {@link android.content.pm.PackageInstaller#STATUS_FAILURE_CONFLICT} (5)
     * {@link android.content.pm.PackageInstaller#STATUS_FAILURE_STORAGE} (6)
     * {@link android.content.pm.PackageInstaller#STATUS_FAILURE_INCOMPATIBLE} (7)
     */
    public static final String ERROR_CODE = "com.fca.Uconnect.CommonApp.ERROR_CODE";
    public static final int ERROR_CODE_BASE = 10;
    public static final int ERROR_NONE                         = 0;
    public static final int ERROR_NO_APPS_LISTED               = ERROR_CODE_BASE + 1; 
    public static final int ERROR_SIGNATURE                    = ERROR_CODE_BASE + 2; 
    public static final int ERROR_NO_DRM                       = ERROR_CODE_BASE + 3;
    /**
     * DRM grant list error is sent when the DRM grantlist is empty or missing
     * com.fca.uconnect.aota, com.fca.uconnect.tc, or com.fca.uconnect.aotaupdater.
     */
    public static final int ERROR_DRM_GRANTLIST                = ERROR_CODE_BASE + 4; 
    public static final int ERROR_DRM_EXPIRY                   = ERROR_CODE_BASE + 5; 
    public static final int ERROR_VEH_NOT_REGISTERED           = ERROR_CODE_BASE + 6;
    public static final int ERROR_NO_ACTIVE_SUBSCRIPTION       = ERROR_CODE_BASE + 7;
    public static final int ERROR_PARSE_FILE                   = ERROR_CODE_BASE + 8; 
    public static final int ERROR_APK_NOT_FOUND                = ERROR_CODE_BASE + 9; 
    public static final int ERROR_APK_NOT_SIGNED               = ERROR_CODE_BASE + 10; 
    public static final int ERROR_FILESIZE                     = ERROR_CODE_BASE + 11; 
    public static final int ERROR_IO                           = ERROR_CODE_BASE + 12; 
    /**
     * Error Intent Failure is set when an exception condition other than the listed Errors
     * above occurs. 
     */
    public static final int ERROR_INTENT_FAILURE               = ERROR_CODE_BASE + 13; 
    public static final int ERROR_INSTALL_CONDITION            = ERROR_CODE_BASE + 14;

    // AppManager sends out to tell the current install/uninstall state
    public static final String EXTRA_STATE = "com.fca.Uconnect.CommonApp.extra.STATE";
    public static final int STATE_CODE_BASE = 50;
    public static final int STATE_UNKNOWN = 0;
    public static final int STATE_INSTALL_STARTED = STATE_CODE_BASE + 1; //51
    public static final int STATE_INSTALL_FINISHED = STATE_CODE_BASE + 2; //52
    public static final int STATE_INSTALL_FAILED = STATE_CODE_BASE + 3; //53
    public static final int STATE_UNINSTALL_STARTED = STATE_CODE_BASE + 4; //54
    public static final int STATE_UNINSTALL_FINISHED = STATE_CODE_BASE + 5; //55
    public static final int STATE_UNINSTALL_FAILED = STATE_CODE_BASE + 6; //56

    // int, request code, similar meaning in
    // {@link android.app.Activity#startActivityForResult(Intent, int requestCode)
    public static final String EXTRA_REQUEST_CODE = "com.fca.Uconnect.CommonApp.extra.REQUEST_CODE";

    // {@link android.os.Messenger}, call back when AppManager completing a request/intent, eg. app install
    public static final String EXTRA_CALLBACK = "com.fca.Uconnect.CommonApp.extra.CALLBACK";

    // boolean, tells AppManager if continue when an app install/uninstall fail, if more than 1 app
    // included in one request/intent
    public static final String EXTRA_CONTINUE_ON_FAIL = "com.fca.Uconnect.CommonApp.extra.CONTINUE_ON_FAIL";

    // float[2] array, AppManager sends out to notify the progress of install/uninstall
    // [0]-overall progress, [1]-one package install progress, not meaningful in uninstall case
    public static final String EXTRA_PROGRESS = "com.fca.Uconnect.CommonApp.extra.PROGRESS";

    // long, milliseconds from epoch time
    public static final String EXTRA_TIME = "com.fca.Uconnect.CommonApp.extra.TIME";
    
    public static final String EXTRA_PACKAGE_NAME = "com.fca.Uconnect.CommonApp.extra.PACKAGE";

    public static class Permission {
        public static final String INSTALL_APPS = "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_APPMANAGER_INSTALL_APPS";
        public static final String UNINSTALL_APPS = "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_APPMANAGER_UNINSTALL_APPS";
        public static final String APP_RTN = "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_APPMANAGER_APP_RTN";
        public static final String CLEAR_PERSONAL_DATA_RTN = "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_APPMANAGER_CLEAR_PERSONAL_DATA";
        public static final String VERIFY_DRM = "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_APPMANAGER_VERIFY_DRM";
        public static final String CHECK_LAST_RESET = "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_APPMANAGER_CHECK_LAST_RESET";
        public static final String GET_DRM = "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_APPMANAGER_GET_DRM";
        public static final String PROCESS_NEW_DRM = "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_APPMANAGER_PROCESS_NEW_DRM";
        /**
         * This permission has been added to ensure that only AppManager can launch the auto start intent.
         */
        public static final String AUTO_START = "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_APPMANAGER_AUTO_START";
    }

    public static final String META_DATA_LABEL_STATUS_BAR = "com.fca.Uconnect.CommonApp.label.STATUS_BAR";
    public static final String META_DATA_ICON_STATUS_BAR = "com.fca.Uconnect.CommonApp.icon.STATUS_BAR";
    public static final String META_DATA_LABEL_MENU_BAR = "com.fca.Uconnect.CommonApp.label.MENU_BAR";
    public static final String META_DATA_ICON_MENU_BAR = "com.fca.Uconnect.CommonApp.icon.MENU_BAR";

}