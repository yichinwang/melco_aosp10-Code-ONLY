package com.fca.uconnect.managers;

import java.net.URI;
import java.util.HashMap;

import com.fca.uconnect.ProfileDataNotAvailableException;
import com.fca.uconnect.PropertyNotSupported;

/**
 * IProfilesManager allows applications to get and set a profile and the data associated with the profile.
 * 
 * The key value pair definitions used in getConnectedProfileData() are included in the HMI specification 
 * package.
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
 *          <td style="text-align: left;">MY21, removed profile key information. Now included in HMI spec,
 *          renamed clearLocalPersonalData to deleteLocalProfile and updated associated call backs, changed
 *          registerFailChange to registerFailCallback, added onProfileDataChange, added a getter to 
 *          FCAProfile.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text-align: left;">2019-09-25
 *          </td>
 *          <td style="text-align: left;">1.2
 *          </td>
 *          <td style="text-align: left;">DCR 14629
 *          </td>
 *          <td style="text-align: left;">MY21, added method permissions, added constructor to FCAProfile.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-01-13
 *          </td>
 *          <td style="text - align: left; ">1.3
 *          </td>
 *          <td style="text - align: left; ">DCR 15077
 *          </td>
 *          <td style="text - align: left; ">MY21, removed the protobuffer ByteString as it created a firmware
 *          dependency on protobuffers. Changed the set and get for token to a string. This was needed as
 *          serialization required a type.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2020-07-17
 *          </td>
 *          <td style="text - align: left; ">2.1
 *          </td>
 *          <td style="text - align: left; ">DCR 16346-16347
 *          </td>
 *          <td style="text - align: left; ">MY22, updates for single sign-on. FCAProfile has been 
 *          refactored to an interface to include support for name and avatar retrieval.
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
 *          <td style="text - align: left; ">2020-11-12
 *          </td>
 *          <td style="text - align: left; ">2.3
 *          </td>
 *          <td style="text - align: left; ">DCR 17648-17649
 *          </td>
 *          <td style="text - align: left; ">MY22, updated documentation to provide clarity on token use
 *          and valet mode implementation.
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
 *          <td style="text - align: left; ">MY22, added comment for returned Avatar only valid on the platform 
 *          it was retrieved from.
 *          </td>
 *      </tr>
 *      <tr>
 *          <td style="text - align: left; ">2021-05-13
 *          </td>
 *          <td style="text - align: left; ">3.0
 *          </td>
 *          <td style="text - align: left; ">DCR 18784
 *          </td>
 *          <td style="text - align: left; ">MY23, the following API have been removed due to no use-case:
 *          IProfilesManager
 *              String getToken() throws PropertyNotSupported;
 *              boolean setNewToken(String token) throws PropertyNotSupported;
 *              boolean deleteToken() throws PropertyNotSupported;  
 *              boolean clearCloudPersonalData() throws PropertyNotSupported;
 *              boolean deleteLocalProfile() throws PropertyNotSupported;
 *          FcaProfileCallback
 *              abstract public void onClearCloudPersonalData(boolean successFail);
 *              abstract public void onDeleteLocalPersonalData(boolean successFail);
 *          FcaProfileChangeCallback
 *              abstract public void onTokenChange(String newToken);  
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
 *          <td style="text - align: left; ">2021-10-22
 *          </td>
 *          <td style="text - align: left; ">3.2
 *          </td>
 *          <td style="text - align: left; ">DCR 19975
 *          </td>
 *          <td style="text - align: left; ">MY23, remove restriction, vehicle is stopped (not driving).
 *          Deprecated registerProfileListChange and unregisterProfileListChange were duplicated.
 *          </td>
 *      </tr>
 *</table>
 *  
 */
public interface IProfilesManager extends IFcaBaseInterface {

    /**
     * This interface version.
     */
    public static final String version = "3.2";
    
    public static final int VALUE_TYPE_FULL = 0;
    public static final int VALUE_TYPE_DIFF = 1;

    /**
     * Defines automatic sync as a setting for profile data upload.  
     * 
     * When set, user profile data placed in the head unit will immediately be applied to the 
     * cloud as it is changed.
     */
    public static final int VALUE_UPLOAD_SYNC_TYPE_AUTO = 0;
    
    /**
     * Defines manual sync as a setting for profile data upload.  
     * 
     * When set, user profile data from the head unit will only be applied to the cloud on 
     * manual request by the user.
     */
    public static final int VALUE_UPLOAD_SYNC_TYPE_MANUAL = 1;
    
    /**
     * Defines automatic sync as a setting for profile data download.  
     * 
     * When set, user profile data placed in the cloud will immediately be applied to the 
     * head unit as it is changed.
     */
    public static final int VALUE_DOWNLOAD_SYNC_TYPE_AUTO = 0;
    
    /**
     * Defines manual sync as a setting for profile data download.  
     * 
     * When set, user profile data from the cloud will only be applied to the head unit on 
     * manual request by the user.
     */
    public static final int VALUE_DOWNLOAD_SYNC_TYPE_MANUAL = 1;

    /**
     * Valet profile ID used to identify if valet mode is active.
     */
    public static final String VALUE_PROFILE_ID_VALET_MODE = "FCAValetModeProfile"; 
    
    /**
     * Gets the current profile
     * 
     * @return an FCAProfile 
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws ProfileDataNotAvailableException if the profile is currently locked by the firmware.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
     */
    FCAProfile getCurrentProfile() throws PropertyNotSupported, ProfileDataNotAvailableException;

    /**
     * Gets the current profile lists.
     * 
     * @return a list of FCAProfiles. 
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws ProfileDataNotAvailableException if the profile is currently locked by the firmware.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
     */
    FCAProfile[] getProfileList() throws PropertyNotSupported, ProfileDataNotAvailableException;

    /**
     * Gets the current profile Data
     * 
     * @param type of profile data. Differential or full.
     * @return key value pairs for profile data
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws ProfileDataNotAvailableException if the profile is currently locked by the firmware.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
     */
    HashMap<String,String> getConnectedProfileData(int type) throws PropertyNotSupported, 
        ProfileDataNotAvailableException;

    /**
     * Sets the current profile data.
     * 
     * @param key value pairs for profile data.
     * @param type of profile data. Differential or full.
     * @return true if method executed successfully
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws ProfileDataNotAvailableException if the profile is currently locked by the firmware.
     * @triggers onSetConnectedProfileDataFailed()
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_WRITE_HIGH)
     */
   boolean setConnectedProfileData(HashMap<String,String> data, int type) throws PropertyNotSupported, 
       ProfileDataNotAvailableException;
   
    /**
     * Get the upload sync type.
     * 
     * @return manual or auto integer indicators
     * @see VALUE_UPLOAD_SYNC_TYPE_AUTO or VALUE_UPLOAD_SYNC_TYPE_MANUAL
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
     */
    int getUploadSyncType() throws PropertyNotSupported;
    
    /**
     * Set the upload sync type.
     * 
     * @param sync type for uploads
     * @see VALUE_UPLOAD_SYNC_TYPE_AUTO or VALUE_UPLOAD_SYNC_TYPE_MANUAL
     * @return manual or auto integer indicators
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @triggers onUploadSyncTypeChange
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_WRITE_HIGH)
     */
    boolean setUploadSyncType(int type) throws PropertyNotSupported;
    
    /**
     * Get the download sync type.
     * 
     * @return manual or auto integer indicators
     * @see VALUE_DOWNLOAD_SYNC_TYPE_AUTO or VALUE_DOWNLOAD_SYNC_TYPE_MANUAL
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
     */
    int getDownloadSyncType() throws PropertyNotSupported;
    
    /**
     * Set the upload sync type.
     * 
     * @param sync type for uploads
     * @see VALUE_DOWNLOAD_SYNC_TYPE_AUTO or VALUE_DOWNLOAD_SYNC_TYPE_MANUAL
     * @return manual or auto integer indicators
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @triggers onDownloadSyncTypeChange
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_WRITE_HIGH)
     */
    boolean setDownloadSyncType(int type) throws PropertyNotSupported;
    
    /**
     * Registers callback for changes to sync type.
     * 
     * @param callback
     * @return boolean value to determine success
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
     */
    boolean registerSyncTypeChange(FcaSyncTypeCallback callback) throws PropertyNotSupported;

    /**
     * Unregisters callback for changes to sync type.
     * 
     * @param callback
     * @return boolean value to determine success
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
     */
    boolean unregisterSyncTypeChange(FcaSyncTypeCallback callback) throws PropertyNotSupported;

    /**
     * Registers callback for profile changes.
     * 
     * @param callback
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @return boolean value to determine success
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
     */
    boolean registerProfileChange(FcaProfileChangeCallback callback) throws PropertyNotSupported;

    /**
     * Unregisters callback for profile changes.
     * 
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
     */
    boolean unregisterProfileChange(FcaProfileChangeCallback callback) throws PropertyNotSupported;

    /**
     * registers listening to changes to profile list
     * @param callback
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @return true if method executed successfully
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
     */
    @Deprecated
    boolean registerProfileListChange(FcaProfileChangeCallback callback) throws PropertyNotSupported;

    /**
     * unregisters listening to changes to profile list
     * @param callback
     * @return boolean value to determine success
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
     */
    @Deprecated 
    boolean unregisterProfileListChange(FcaProfileChangeCallback callback) throws PropertyNotSupported;
    
    /**
     * 
     * @param callback
     * @return boolean value to determine success
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
     */
    boolean registerFailCallback(FcaFailCallback callback) throws PropertyNotSupported;
    
    /**
     * 
     * @param callback
     * @return boolean value to determine success
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
     */
    boolean unregisterFailCallback(FcaFailCallback callback) throws PropertyNotSupported;

    /**
     * Callback interface to register for notification of sync type changes.
     */
    public interface FcaSyncTypeCallback {  
        abstract public void onUploadSyncTypeChange(int newSyncType);
        abstract public void onDownloadSyncTypeChange(int newSyncType);
    }
    
 
    
    /**
     * Callback interface to register for changes to the current profile and profile list.
     */    
    public interface FcaProfileChangeCallback {
        /**
         * Callback triggered when switching profiles.
         * 
         * Note: Android will leave services running between profiles. So a service
         * can receive this callback. However, for MY21 FCA requested the firmware 
         * terminate services on profile change. Apps need to confirm if this behavior 
         * was propagated to subsequent releases.
         * 
         * @param currentProfile is the profile that was switched to.
         */
        abstract public void onCurrentProfileChange(FCAProfile currentProfile);
        abstract public void onProfileListChange(FCAProfile[] updatedProfiles);
 
        /**
         * Notification of the profile data change. The app will need to request the
         * data using the getConnectedProfileData(int) method.
         */
        abstract public void onProfileDataChange();
    }
    
    /**
     * Callback for profile action failures.
     */
    public interface FcaFailCallback {
        abstract public void onUploadSyncTypeFailed();
        abstract public void onDownloadSyncTypeFail();
        abstract public void onSetConnectedProfileDataFailed();
    }

    /**
     * Interface used to identify FCA user profiles.
     * 
     * The implementing class is created by the firmware when an Android profile is created.
     */
    public interface FCAProfile {
        
        /**
         * Get the profile ID.
         * 
         * Note: when the vehicle is in valet mode this API will return the constant's
         * VALUE_PROFILE_ID_VALET_MODE value.
         * 
         * @return the profile ID string.
         */
        abstract public String getProfileID();
        
        /**
         * Get the user name associated with the current profile.
         * 
         * @return the username as a string.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_DATA_READ_HIGH)
         */
         abstract public String getUsername() throws PropertyNotSupported;
      
        /**
         * Get the Avatar URI associated with the current profile.
         * 
         * With the URI, the app should instantiate a content resolver, then call openInputStream(uri).  
         * NOTE: returned Avatar is only valid on the platform it was retrieved from. Formats on differnt platforms
         * may differ.
         * 
         * @return a URI for the Avatar.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_USER_DATA_READ_HIGH)
         */
         abstract public URI getAvatarURI() throws PropertyNotSupported;
    }
}