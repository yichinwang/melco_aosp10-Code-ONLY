package com.siriusxm.emmademo;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Environment;
import android.text.TextUtils;
import android.util.Log;

import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.Bool;
import com.siriusxm.emma.generated.Configuration;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.ImageSelector;
import com.siriusxm.emma.generated.ImageSet;
import com.siriusxm.emma.generated.ProfileAvatar;
import com.siriusxm.emma.generated.ProfileConfig;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StringType;
import com.siriusxm.emma.generated.UserProfile;
import com.siriusxm.emma.generated.VectorProfileAvatar;
import com.siriusxm.emma.generated.VectorUnsignedChar;
import com.siriusxm.emma.generated.VectorUserProfile;
import com.siriusxm.emma.platform.clientinfo.ClientInfoImpl;
import com.siriusxm.emmademo.util.EmmaBiConsumer;
import com.siriusxm.emmademo.util.EmmaConsumer;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.Semaphore;

public class ProfilesUtil {

    private static final String TAG = ProfilesUtil.class.getSimpleName();

    private ServiceManager mServiceManager;
    private MainViewCallback mMainViewCallback;

    private Semaphore mMutex = new Semaphore(1, false);

    // Right now we expose drivers to MainActivity with int values 0 <= mCurrentDriverIndex < 7,
    // but internally they are keyed "driver0", ..., "driver6", only because the C++ demo app uses that in
    // its file format.
    static final int NUM_DRIVERS = 7;
    private int mCurrentDriverIndex = 0;
    // Key strings are driver0, driver1, ...
    private HashMap<String, String> mGupIdsByDriverName;


    public ProfilesUtil(ServiceManager serviceManager, MainViewCallback cb) {
        mServiceManager = serviceManager;
        mMainViewCallback = cb;
        mGupIdsByDriverName = loadVehicleProfiles();
    }

    private boolean tryAcquireMutex() {
        boolean result = mMutex.tryAcquire();
        if (!result) {
            mMainViewCallback.displayError(TAG, "Aborted: a profile action is ongoing");
        }
        return result;
    }

    public void createProfile(String profileName, String profileAvatar) {
        if (!tryAcquireMutex()) {
            return;
        }
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }

        StringType name = new StringType(profileName);
        StringType avatar = new StringType(profileAvatar);
        Bool isDemo = new Bool(false);

        UserProfile newUserProfile = new UserProfile(name, avatar, isDemo);
        VectorUserProfile profiles = new VectorUserProfile() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();

                if (this.status() != AsyncStatus.OK) {
                    mMainViewCallback.displayError(TAG, "Failed to create the profile\n Note: This is expected if there is one profile" +
                                            " and it (the active profile) has no name, because the only thing a user can do" +
                                            " at that point is to give the default profile a name");
                    mMutex.release();
                    return;
                }

                long size = this.size();
                if (size == 0) {
                    mMainViewCallback.displayError(TAG, "Profiles list is empty after creating profile!");
                    mMutex.release();
                    return;
                }

                UserProfile newProfile = this.at(size - 1);
                activateUserProfile(newProfile, new EmmaBiConsumer<Boolean, UserProfile>() {
                    @Override
                    public void accept(Boolean result, UserProfile updatedProfile) {
                        if (!result.booleanValue()) {
                            mMainViewCallback.displayError(TAG, "Could not activate the newly created profile");
                            mMutex.release();
                            return;
                        }
                        mMainViewCallback.displaySuccess("Successfully created and activated the profile");
                        updateVehicleProfilePointer(mCurrentDriverIndex, updatedProfile.gupId());
                        mMutex.release();
                    }
                });
            }
        };

        profiles.swigReleaseOwnership();
        userDataService.addUserProfileAsync(newUserProfile, profiles);
    }

    public void modifyActiveProfile(String profileName, String profileAvatar) {
        if (!tryAcquireMutex()) {
            return;
        }
        final StringType name = new StringType(profileName);
        final StringType avatar = new StringType(profileAvatar);

        getActiveProfileAndReassignTempGupId(new EmmaConsumer<UserProfile>() {
            @Override
            public void accept(UserProfile profile) {
                if (profile.status() != AsyncStatus.OK) {
                    mMainViewCallback.displayError(TAG, "Could not get the active user profile");
                    mMutex.release();
                    return;
                }
                profile = profile.updateName(name);
                profile = profile.updateAvatar(avatar);

                VectorUserProfile profiles = new VectorUserProfile() {
                    @Override
                    public void onResult() {
                        this.swigTakeOwnership();
                        super.onResult();
                        if (this.status() != AsyncStatus.OK) {
                            mMainViewCallback.displayError(TAG, "Failed to update the requested user profile");
                            mMutex.release();
                            return;
                        }
                        mMainViewCallback.displaySuccess("Successfully modified the profile");
                        mMutex.release();
                    }
                };
                IUserDataService userDataService = ServiceUtil.getUserDataService();
                if(userDataService == null) {
                    return;
                }
                profiles.swigReleaseOwnership();
                userDataService.updateUserProfileAsync(profile, profiles);
            }
        });
    }

    private long findProfile(UserProfile profile, VectorUserProfile profiles) {
        for (long i = 0, e = profiles.size(); i < e; i++) {
            UserProfile item = profiles.at(i);
            if (item.gupId().equals(profile.gupId())) {
                return i;
            }
        }
        return -1;
    }

    // First Boolean result indicates success/failure.  pickSuccessorProfile alters behavior depending
    // on whether we're deleting or switching to next.
    private void helpSwitchNextProfile(final boolean pickSuccessorProfile,
                                       final EmmaBiConsumer<Boolean, UserProfile> activeProfileConsumer) {
        getActiveProfileAndReassignTempGupId(new EmmaConsumer<UserProfile>() {
            @Override
            public void accept(final UserProfile profile) {
                if (profile.status() != AsyncStatus.OK) {
                    mMainViewCallback.displayError(TAG, "Could not get the active user profile");
                    activeProfileConsumer.accept(new Boolean(false), null);
                    return;
                }
                VectorUserProfile profiles = new VectorUserProfile() {
                    @Override
                    public void onResult() {
                        this.swigTakeOwnership();
                        super.onResult();
                        if (this.status() != AsyncStatus.OK) {
                            mMainViewCallback.displayError(TAG, "Could not get the profiles list");
                            activeProfileConsumer.accept(new Boolean(false), null);
                            return;
                        }

                        // index == -1 indicates the profile was (mysteriously, perhaps due to
                        // a data update) not found.
                        long index = findProfile(profile, this);
                        if (index == -1) {
                            // TODO: It would be nice to output this fact somehow.
                        }
                        long nextIndex;
                        if (pickSuccessorProfile) {
                            nextIndex = (index + 1) % this.size();
                        } else {
                            nextIndex = (index == 0) ? 1 : 0;
                        }
                        // Cap our index based on size
                        if(nextIndex > 0 && nextIndex >= this.size()) {
                            nextIndex--;
                        }
                        UserProfile nextProfile = this.at(nextIndex);
                        activateUserProfile(nextProfile, new EmmaBiConsumer<Boolean, UserProfile>() {
                            @Override
                            public void accept(Boolean result, UserProfile upToDateProfile) {
                                if (!result.booleanValue()) {
                                    mMainViewCallback.displayError(TAG, "Failed to set the next profile as active");
                                    activeProfileConsumer.accept(result, null);
                                    return;
                                }
                                updateVehicleProfilePointer(mCurrentDriverIndex, upToDateProfile.gupId());
                                activeProfileConsumer.accept(result, profile);
                            }
                        });
                    }
                };
                IUserDataService userDataService = ServiceUtil.getUserDataService();
                if(userDataService == null) {
                    return;
                }
                profiles.swigReleaseOwnership();
                userDataService.getUserProfilesAsync(profiles);
            }
        });
    }

    public void switchNextProfile() {
        if (!tryAcquireMutex()) {
            return;
        }
        helpSwitchNextProfile(true, new EmmaBiConsumer<Boolean, UserProfile>() {
            @Override
            public void accept(Boolean aBoolean, UserProfile userProfile) {
                // Error cases already called displayError.
                if (aBoolean.booleanValue()) {
                    mMainViewCallback.displaySuccess("Successfully set the next profile as active");
                }
                mMutex.release();
            }
        });
    }

    public void deleteProfile() {
        if (!tryAcquireMutex()) {
            return;
        }
        helpSwitchNextProfile(false, new EmmaBiConsumer<Boolean, UserProfile>() {
            @Override
            public void accept(Boolean aBoolean, UserProfile activeProfile) {
                if (!aBoolean.booleanValue()) {
                    // displayError already called.
                    mMutex.release();
                    return;
                }
                IUserDataService userDataService = ServiceUtil.getUserDataService();
                if(userDataService == null) {
                    return;
                }

                VectorUserProfile newProfiles = new VectorUserProfile() {
                    @Override
                    public void onResult() {
                        this.swigTakeOwnership();
                        super.onResult();
                        if (this.status() != AsyncStatus.OK) {
                            mMainViewCallback.displayError(TAG, "Failed to delete active profile");
                            mMutex.release();
                            return;
                        }
                        mMainViewCallback.displaySuccess("Successfully deleted active profile");
                        mMutex.release();
                    }
                };
                newProfiles.swigReleaseOwnership();
                userDataService.deleteUserProfileAsync(activeProfile, newProfiles);
            }
        });
    }

    private static String buildProfileString(UserProfile profile) {
        return "ProfileName: " + profile.name() + ", Avatar: " + profile.avatar() +
                ", gupId: " + profile.gupId() + ", IsPrimaryAccount: " + profile.isPrimaryAccount();
    }

    private static String buildProfilesString(VectorUserProfile profiles) {
        if (profiles.empty()) {
            return "Profile List is Empty";
        }

        StringBuilder strResult = new StringBuilder();

        for (int i = 0; i < profiles.size(); i++) {
            UserProfile profile = profiles.at(i);
            String str = buildProfileString(profile);
            strResult.append(str).append("\n");
        }
        return strResult.toString();
    }

    public void printProfilesList() {
        if (!tryAcquireMutex()) {
            return;
        }
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }
        VectorUserProfile profiles = new VectorUserProfile() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();

                if (this.status() != AsyncStatus.OK) {
                    mMainViewCallback.displayError(TAG, "Could not get user profiles list");
                    mMutex.release();
                    return;
                }

                mMainViewCallback.displaySuccess(buildProfilesString(this));
                mMutex.release();
            }
        };
        profiles.swigReleaseOwnership();
        userDataService.getUserProfilesAsync(profiles);
    }



    public Integer currentDriverOrNull() {
        if (!tryAcquireMutex()) {
            return null;
        }
        int index = mCurrentDriverIndex;
        mMutex.release();
        return new Integer(index);
    }

    private static String driverKey(int driverIndex) {
        return "driver" + driverIndex;
    }

    private String maybeGupIdForDriverIndex(int driverIndex) {
        String key = driverKey(driverIndex);
        String gupIdOrNull = mGupIdsByDriverName.get(key);
        return gupIdOrNull;
    }

    public void printActiveProfile() {
        if (!tryAcquireMutex()) {
            return;
        }
        getActiveProfileAndReassignTempGupId(new EmmaConsumer<UserProfile>() {
            @Override
            public void accept(UserProfile profile) {
                if (profile.status() != AsyncStatus.OK) {
                    mMainViewCallback.displayError(TAG, "Could not get the active user profile");
                    mMutex.release();
                    return;
                }
                mMainViewCallback.displaySuccess(buildProfileString(profile));
                mMutex.release();
            }
        });
    }

    // cb uses the UserProfile status() to see success or not.
    private void getActiveProfileAndReassignTempGupId(final EmmaConsumer<UserProfile> cb) {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }
        UserProfile profile = new UserProfile() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                if (this.status() != AsyncStatus.OK) {
                    cb.accept(this);
                    return;
                }
                String gupId = this.gupId();
                if (!gupId.isEmpty()) {
                    // If the vehicle profiles file has not been initialized (or not been completely initialized),
                    // we will (to be friendly to users of the demo app) initialize the current driver's profile
                    // to the current active profile.
                    maybeInitializeVehicleProfile(gupId);

                    String tempGupId = this.tempGupIdFromServer();
                    if (!tempGupId.isEmpty()) {
                        reassignTempGupId(tempGupId, gupId);
                    }
                }
                cb.accept(this);
            }
        };
        profile.swigReleaseOwnership();
        userDataService.getUserProfileActiveAsync(profile);
    }

    private static boolean profileHasGupId(UserProfile profile, String gupId) {
        Log.d(TAG, "profileHasGupId, gupId=" + gupId + " profile.gupId()=" + profile.gupId());
        return !gupId.isEmpty() && (profile.tempGupIdFromServer().equals(gupId) || profile.gupId().equals(gupId));
    }

    private File vehicleProfilesFile() {
        File d = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
        // Check if directory exists and try to create if not
        if (d.exists() || d.mkdirs()) {
            File f = new File(d, "vehicleprofiles.txt");
            // Create file if it does not exist
            try {
                f.createNewFile();
            } catch (IOException ex) {
                mMainViewCallback.displayError(TAG, "File " + f.getPath() + " does not exist and could not be created: " + ex.getMessage());
                return null;
            }
            return f;
        } else {
            mMainViewCallback.displayError(TAG, "Directory " + d.getPath() + " does not exist and could not be created. Check read/write permissions.");
        }
        return null;
    }

    private static void writeFile(File file, String text) throws IOException {
        OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(file));
        try {
            writer.write(text);
        } finally {
            writer.close();
        }
    }

    private static String readFile(File file) throws IOException {
        byte[] bytes = ClientInfoImpl.readAllBytes(file);
        return new String(bytes, StandardCharsets.US_ASCII);
    }

    private HashMap<String, String> loadVehicleProfiles() {
        HashMap<String, String> gupIdsOrNull = loadVehicleProfilesFromFile();
        if (gupIdsOrNull == null) {
            gupIdsOrNull = new HashMap<String, String>();
        }
        return gupIdsOrNull;
    }

    private HashMap<String, String> loadVehicleProfilesFromFile() {
        String text;
        try {
            text = readFile(vehicleProfilesFile());
        } catch (IOException ex) {
            return null;
        }
        String[] lines = text.split("\n");
        HashMap<String, String> gupIds = new HashMap<String, String>();
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] parts = line.split(":", 2);
            String driverName = parts[0].trim();
            String driverGupId = parts[1].trim();
            if (driverName.isEmpty() || driverGupId.isEmpty()) {
                Log.d(TAG, "vehicle profiles file cannot be parsed");
                return null;
            }
            if (null != gupIds.get(driverName)) {
                Log.d(TAG, "vehicle profiles file contains duplicate entries for driver " + driverName);
                return null;
            }
            gupIds.put(driverName, driverGupId);
        }
        return gupIds;
    }

    private String vehicleProfilesString() {
        StringBuilder builder = new StringBuilder();
        for (HashMap.Entry<String, String> entry : mGupIdsByDriverName.entrySet()) {
            builder.append(entry.getKey());
            builder.append(": ");
            builder.append(entry.getValue());
            builder.append('\n');
        }
        return builder.toString();
    }

    public void removeAllVehicleProfiles() {
        String text;
        try {
            text = readFile(vehicleProfilesFile());
        } catch (IOException ex) {
            return;
        }
        String[] lines = text.split("\n");
        HashMap<String, String> gupIds = new HashMap<String, String>();
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] parts = line.split(":", 2);
            String driverName = parts[0].trim();
            if (null != gupIds.get(driverName)) {
                Log.d(TAG, "vehicle profiles file contains duplicate entries for driver " + driverName);
                return;
            }
            gupIds.put(driverName, "");
        }
        mGupIdsByDriverName = gupIds;
    }

    private void storeVehicleProfiles() {
        String profilesString = vehicleProfilesString();
        try {
            writeFile(vehicleProfilesFile(), profilesString);
        } catch (IOException ex) {
            mMainViewCallback.displayError(TAG, "Could not write vehicle profiles to file: " + ex.getMessage());
        }
    }

    private void maybeInitializeVehicleProfile(String gupId) {
        boolean changed = false;
        for (int index = 0; index < NUM_DRIVERS; index++) {
            String key = driverKey(index);
            boolean has = null != mGupIdsByDriverName.get(key);
            if (!has) {
                mGupIdsByDriverName.put(key, gupId);
                changed = true;
            }
        }
        if (changed) {
            storeVehicleProfiles();
        }
    }

    private void reassignTempGupId(String tempGupId, String gupId) {
        boolean changed = false;
        for (HashMap.Entry<String, String> entry : mGupIdsByDriverName.entrySet()) {
            String value = entry.getValue();
            if (value.equals(tempGupId)) {
                entry.setValue(gupId);
                changed = true;
            }
        }
        if (changed) {
            storeVehicleProfiles();
        }
    }

    private void activateUserProfile(UserProfile profile, final EmmaBiConsumer<Boolean, UserProfile> cb) {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }
        UserProfile updatedActiveProfile = new UserProfile() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                if (this.status() != AsyncStatus.OK) {
                    cb.accept(new Boolean(false), null);
                    return;
                }

                // It's cb's responsibility to update the vehicle profile pointer.
                cb.accept(new Boolean(true), this);
            }
        };
        updatedActiveProfile.swigReleaseOwnership();
        userDataService.setUserProfileActiveAsync(profile, updatedActiveProfile);
    }

    private void activateProfile(final String gupId, final EmmaBiConsumer<Boolean, UserProfile> cb) {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }
        VectorUserProfile profiles = new VectorUserProfile() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                if (this.status() != AsyncStatus.OK) {
                    cb.accept(new Boolean(false), null);
                    return;
                }

                for (int i = 0; i < this.size(); i++) {
                    UserProfile profile = this.at(i);
                    if (profileHasGupId(profile, gupId)) {
                        activateUserProfile(profile, cb);
                        return;
                    }
                }
                cb.accept(new Boolean(false), null);
            }
        };

        profiles.swigReleaseOwnership();
        userDataService.getUserProfilesAsync(profiles);
    }

    public void displayVehicleProfiles() {
        if (!tryAcquireMutex()) {
            return;
        }
        mMainViewCallback.displaySuccess(vehicleProfilesString());
        mMutex.release();
    }

    private boolean updateVehicleProfilePointer(int driverIndex, String gupId) {
        String key = driverKey(driverIndex);
        String oldGupId = mGupIdsByDriverName.get(key);
        mGupIdsByDriverName.put(key, gupId);
        if (oldGupId == null || !oldGupId.equals(gupId)) {
            storeVehicleProfiles();
            return true;
        }
        return false;
    }

    public void toggleDrivers(final int driverIndex) {
        if (!tryAcquireMutex()) {
            return;
        }
        if (mCurrentDriverIndex == driverIndex) {
            mMainViewCallback.displaySuccess("Selected driver (" + driverIndex + ") is already the current driver.");
            mMutex.release();
            return;
        }

        getActiveProfileAndReassignTempGupId(new EmmaConsumer<UserProfile>() {
            @Override
            public void accept(final UserProfile profile) {
                if (profile.status() != AsyncStatus.OK) {
                    mMainViewCallback.displayError(TAG, "Could not get active profile");
                    mMutex.release();
                    return;
                }

                final String gupId = maybeGupIdForDriverIndex(driverIndex);
                if (gupId == null) {
                    // This case is not really possible because getActiveProfileAndReassignTempGupId will have
                    // initialized all the drivers' gupIds (for 0 <= driverIndex < 7).
                    mMainViewCallback.displayError(TAG, "Selected driver (" + driverIndex + ") does not have a gupId");
                    mMutex.release();
                    return;
                }

                if (profileHasGupId(profile, gupId)) {
                    mCurrentDriverIndex = driverIndex;
                    mMainViewCallback.displaySuccess("Switched to driver (" + driverIndex + "), no change to active" +
                                                     " profile (" + gupId + ")");
                    mMutex.release();
                    return;
                }

                activateProfile(gupId, new EmmaBiConsumer<Boolean, UserProfile>() {
                    @Override
                    public void accept(Boolean result, UserProfile activatedProfile) {
                        mCurrentDriverIndex = driverIndex;
                        if (!result.booleanValue()) {
                            // This case could happen if the driver's profile got deleted (by another driver).  Maybe
                            // we should now reassign the driver's gup id to the current profile.
                            boolean isStored = updateVehicleProfilePointer(driverIndex, profile.gupId());
                            mMainViewCallback.displaySuccess("Could not activate profile for driver (" + driverIndex + "). \n" +
                                    "GupId was Empty or did not match the tempGupID from server or the profile gupId, so assigning current profile gupId: " +
                                    profile.gupId() + " to driver\n" +
                                    (isStored ? "Updated and Stored vehicle profile" : "") + "\n");
                            loadVehicleProfiles();
                            mMutex.release();
                            return;
                        }

                        String activatedGupId = activatedProfile.gupId();
                        updateVehicleProfilePointer(driverIndex, activatedGupId);
                        mMainViewCallback.displaySuccess("Switched to driver (" + driverIndex + ") and activated profile (" +
                                                         activatedGupId + ")");
                        mMutex.release();                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                               
                    }
                });
            }
        });
    }

    public int numDrivers() {
        return NUM_DRIVERS;
    }

    public void requestAccountConsolidation() {
        Log.d(TAG, "Entered requestAccountConsolidation");
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }
        boolean isConsolidated = userDataService.isAccountConsolidated();
        Log.d(TAG, "Got isAccountConsolidated : " + isConsolidated);
        if (isConsolidated) {
            Log.d(TAG, "Account not eligible for consolidation.");
            mMainViewCallback.displayError(TAG, "Not eligible for consolidation.");
            return;
        }
        Bool isPhoneConnected = new Bool(false);
        if (userDataService.requestAccountConsolidation(isPhoneConnected).isSuccessful()) {
            mMainViewCallback.displaySuccess("Request Account Consolidation Successful");
            Log.d(TAG, "Request Account Consolidation Successful.");
        } else {
            mMainViewCallback.displayError(TAG,"Request Account Consolidation Failed.");
            Log.d(TAG, "Request Account Consolidation Failed.");
        }
    }

    public void getProfileAvatars(EmmaConsumer<List<ProfileAvatar>> avatarsConsumer) {
        // Get the profile configuration to retrieve a list of avatars.
        Configuration config = new Configuration();
        ProfileConfig profileConfig = new ProfileConfig() {
            @Override
            public void onResult() {
                boolean result = true;
                this.swigTakeOwnership();
                super.onResult();
                ArrayList<ProfileAvatar> itemArrayList = new ArrayList<ProfileAvatar>();
                Log.i(TAG,"getProfileConfigAsync returned status:" + this.status().toString());

                if (this.status() == AsyncStatus.OK){
                    itemArrayList = getProfileAvatarsFromProfileConfig(this);
                }
                else{
                    mMainViewCallback.displayError(TAG,"Failed to get Profile Avatars");
                }

                avatarsConsumer.accept(itemArrayList);
            }
        };

        profileConfig.swigReleaseOwnership();
        config.getProfileConfigAsync(profileConfig);
    }

    ArrayList<ProfileAvatar> getProfileAvatarsFromProfileConfig(ProfileConfig profileConfig){
        Log.i(TAG, "Entry getProfileAvatarsFromProfileConfig");
        ArrayList<ProfileAvatar> itemArrayList = new ArrayList<>();
        VectorProfileAvatar vectorProfileAvatar = new VectorProfileAvatar();

        if(profileConfig.profileAvatars(vectorProfileAvatar) != Status.OK) {
            Log.e(TAG, "getProfileAvatarsFromProfileConfig: Failed to get profile avatars.");
            return itemArrayList;
        }

        if(vectorProfileAvatar.size() == 0) {
            Log.d(TAG, "getProfileAvatarsFromProfileConfig: Profile avatar list was empty.");
            return itemArrayList;
        }

        Log.i(TAG, "getProfileAvatarsFromProfileConfig: Successfully retrieved " + vectorProfileAvatar.size() + " avatars.");

        // Clients are responsible for setting a limit on the number of available avatars.
        // The following example uses a limit of 8 avatars.
        final int MAX_AVATARS = 8;

        for(int i = 0; i < MAX_AVATARS; i++) {
            ProfileAvatar avatar = new ProfileAvatar(vectorProfileAvatar.at(i));
            itemArrayList.add(avatar);
        }

        return itemArrayList;
    }

    public void getProfileAvatarUri(final ProfileAvatar avatar, final EmmaConsumer<String> uriConsumer) {
        ImageSet imageSet = new ImageSet();
        avatar.getImageSet(imageSet);

        // TODO: once the requirements are clear, create an enum for this. Pass to the ImageSelector constructor.
        int width = 100;
        int height = 100;
        ImageSelector.Image imageType = ImageSelector.Image.ProfileAvatarImage;
        ImageSelector imageSelector = new ImageSelector(imageType);

        // Get the image URI for the avatar.
        // Due to a known EMMA issue, this method returns empty until the getImageDataForSelectorAsync method is called.
        // A temporary workaround is shown beneath this line.
        String localUri = imageSet.localUrlForSelector(imageSelector);

        if(TextUtils.isEmpty(localUri)) {
            /// Begin temporary workaround. EMMA issue to be fixed in a future release.
            VectorUnsignedChar vector = new VectorUnsignedChar() {
                @Override
                public void onResult() {
                    this.swigTakeOwnership();
                    super.onResult();

                    if(status() != AsyncStatus.OK) {
                        Log.e(TAG, "getProfileAvatarUri: Could not get image data. Status: " + this.status());
                        return;
                    }

                    String uri =  imageSet.localUrlForSelector(imageSelector);
                    Log.i(TAG, "getProfileAvatarUri: " + uri);

                    if(TextUtils.isEmpty(uri)) {
                        Log.d(TAG, "getProfileAvatarUri: No uri for avatar: " + avatar.avatarId());
                    } else {
                        uriConsumer.accept(uri);
                    }
                }
            };
            vector.swigReleaseOwnership();
            imageSet.getImageDataForSelectorAsync(imageSelector, vector);
            // End temporary workaround.
        } else {
            uriConsumer.accept(localUri);
        }
    }
}
