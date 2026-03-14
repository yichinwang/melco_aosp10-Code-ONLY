/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.meaastatusbarservice;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.os.RemoteException;
import androidx.annotation.NonNull;
import android.text.TextUtils;
import com.android.systemui.R;
import com.android.systemui.service.statusbar.CameraManagerHelper;
import com.android.systemui.service.statusbar.featureset.FeatureUtils;
import com.android.systemui.service.statusbar.model.ShortcutsRepository;
import com.android.systemui.service.statusbar.model.StatusBarShortcut;
import com.android.systemui.service.statusbar.model.favouriteshortcuts.ShortcutInfoProvider;
import com.android.systemui.service.statusbar.model.favouriteshortcuts.ShortcutInfoProviderFactory;
import com.android.systemui.service.statusbar.utils.Utils;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VehicleConfig;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

import static com.android.systemui.service.statusbar.Constants.DISPLAY_TYPE_7_INCH;
import static com.android.systemui.service.statusbar.meaastatusbarservice.StatusBarShortcutsController.FAVORITE_SHORTCUTS_MAX;
import static com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants.MarketAreaProxy.LATAM;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com> on 05/06/20.
 */
public class ShortcutInteractor {
    private static final String TAG = ShortcutInteractor.class.getSimpleName();
    private static final String RES_TYPE_STRING = "string";
    private static final int DEFAULT_SHORTCUT_CAMERA_POSITION = 0;
    private static final int DEFAULT_SHORTCUT_COMPASS_POSITION = 2;
    private static final int DEFAULT_SHORTCUT_EXTTEMP_POSITION = 6;

    private Context mContext;
    private ShortcutsRepository mShortcutsRepository;
    private final LinkedHashSet<StatusBarShortcut> mShortcuts = new LinkedHashSet<>();
    private final List<StatusBarShortcut> mShortcutsSecondParty = new CopyOnWriteArrayList<>();
    private String[] mFavoritesIds = new String[FAVORITE_SHORTCUTS_MAX];

    private ShortcutInfoProvider mShortcutInfoProvider;
    private byte mCarlineVcByteValue;
    private String mVehicleModelStringValue;
    private int mMarketArea;

    private ShortcutInteractor() {
    }

    public static ShortcutInteractor getInstance() {
        return ShortcutInteractor.InstanceHolder.sInstance;
    }

    public void init(Context context, ShortcutsRepository shortcutsRepository) {
        GLog.i(TAG, "init()");
        mContext = context;
        mShortcutsRepository = shortcutsRepository;
    }

    public LinkedHashSet<StatusBarShortcut> getShortcuts() {
        return mShortcuts;
    }

    String[] getFavoriteShortcuts() {
        return mFavoritesIds;
    }

    void fillSecondPartyShortcuts() {
        mShortcutsSecondParty.clear();
        for (StatusBarShortcut shortcut : mShortcuts) {
            if (shortcut.isSecondPartyApp()) {
                mShortcutsSecondParty.add(shortcut);
            }
        }
    }

    void setVehicleInfo(byte carlineVcByteValue, String vehicleModelStringValue, int marketArea) {
        mCarlineVcByteValue = carlineVcByteValue;
        mVehicleModelStringValue = vehicleModelStringValue;
        mMarketArea = marketArea;
        GLog.d(TAG, "Vehicle info: Vehicle line " + mCarlineVcByteValue +
                ", Vehicle model " + mVehicleModelStringValue +
                ", Market area " + mMarketArea);
    }

    void addShortcut(StatusBarShortcut s) {
        GLog.d(TAG, "addShortcut: " + s);

        synchronized (mShortcuts) {
            mShortcuts.add(s);
            addToFavoriteIfNeeded(s.getUniqueId());
        }
    }

    void addAlexaShortcut(StatusBarShortcut s, IFeatureSetService featureSetService, int market) {
        GLog.d(TAG, "addAlexaShortcut: " + s);

        synchronized (mShortcuts) {
            mShortcuts.add(s);

            final String alexaPackageName =
                    mContext.getResources().getString(R.string.meaa_statusbar_shortcut_alexa);
            for (String mFavoritesId : mFavoritesIds) {
                if (alexaPackageName.equals(mFavoritesId)) {
                    GLog.d(TAG, "addAlexaToFavorites: Alexa is already favorite");
                    return;
                }
            }
            ShortcutInfoProvider provider = initShortcutInfoProvider(featureSetService, market, true);
            String[] defaultFavoriteIds = mContext.getResources()
                    .getStringArray(provider.getFavouriteShortcutsIds());
            for (int i = 0; i < defaultFavoriteIds.length; i++) {
                if (alexaPackageName.equals(defaultFavoriteIds[i])) {
                    if (i < mFavoritesIds.length) {
                        mFavoritesIds[i] = alexaPackageName;
                    } else {
                        final String shortcut = mFavoritesIds[0];
                        GLog.d(TAG, "addAlexaToFavorites: " +
                                "mFavoritesIds[0]= " + shortcut + ", pos=" + i);
                        //There's a place for Alexa in case no ext. temp
                        if (shortcut == null) {
                            mFavoritesIds[0] = alexaPackageName;
                        }
                    }
                    GLog.d(TAG, "addAlexaToFavorites: Alexa added, " +
                            "mFavoritesIds=" + mFavoritesIds.length +
                            "defaultFavoriteIds=" + defaultFavoriteIds.length);
                    break;
                }
            }
        }
    }

    private void addToFavoriteIfNeeded(String id) {
        GLog.d(TAG, "addToFavoriteIfNeeded: " + id);
        for (int i = 0; i < mFavoritesIds.length; i++) {
            if (id.equals(mFavoritesIds[i])) {
                GLog.d(TAG, "addToFavoriteIfNeeded: " + id + ". Is already favorite");
                return;
            }
        }

        String[] defaultFavoriteIds = mContext.getResources()
                .getStringArray(mShortcutInfoProvider.getFavouriteShortcutsIds());
        for (int i = 0; i < defaultFavoriteIds.length; i++) {
            if (id.equals(defaultFavoriteIds[i])) {
                if (mFavoritesIds[i] == null) {
                    mFavoritesIds[i] = id;
                    GLog.d(TAG, "addToFavoriteIfNeeded: " + id + ". Added successfully");
                }
                return;
            }
        }
    }

    void addShortcut(int position, StatusBarShortcut s) {
        GLog.d(TAG, "addShortcut: " + s + "; position: " + position);

        synchronized (mShortcuts) {
            List<StatusBarShortcut> tempShortcutsList = new ArrayList<>(mShortcuts);

            if (position > tempShortcutsList.size()) {
                position = tempShortcutsList.size();
            }

            tempShortcutsList.add(position, s);
            mShortcuts.clear();
            mShortcuts.addAll(tempShortcutsList);
        }
    }

    void addSecondPartyShortcut(StatusBarShortcut s) {
        GLog.d(TAG, "addSecondPartyShortcut: " + s);
        mShortcutsSecondParty.add(s);
    }

    void removeShortcut(String uniqueId) {
        GLog.d(TAG, "removeShortcut, uniqueId" + uniqueId);
        final List<StatusBarShortcut> operatedList = new ArrayList<>();
        mShortcuts.stream()
                .filter(statusBarShortcut -> statusBarShortcut.getUniqueId().equals(uniqueId))
                .forEach(statusBarShortcut -> operatedList.add(statusBarShortcut));
        GLog.d(TAG, "removeShortcut, operatedList size=" + operatedList.size());
        operatedList.stream().forEach(statusBarShortcut -> removeShortcut(statusBarShortcut));
    }

    void removeShortcut(StatusBarShortcut s) {
        GLog.d(TAG, "removeShortcut: " + s);

        synchronized (mShortcuts) {
            mShortcuts.remove(s);
        }
    }

    void saveShortcuts() {
        GLog.d(TAG, "saveShortcuts()");

        synchronized (mShortcuts) {
            mShortcutsRepository.saveShortcuts(mShortcuts);
        }
    }

    void loadShortcuts(IFeatureSetService featureSetService, int market) {
        GLog.d(TAG, "loadShortcuts()");

        boolean hasAlexa = FeatureUtils.isAlexaAvailable(mContext);
        GLog.d(TAG, "loadShortcuts(), hasAlexa=" + hasAlexa);

        mShortcutInfoProvider = initShortcutInfoProvider(featureSetService, market, hasAlexa);

        mShortcuts.clear();
        List<StatusBarShortcut> list = mShortcutsRepository.getShortcuts();

        GLog.d(TAG, "list from repository = " + list.toString());
        String displayType = mContext.getResources().getString(R.string.display_type);
        removeTempShortcutIfNeeded(list, displayType);
        if (mShortcutsRepository.getCarline() == mCarlineVcByteValue && !list.isEmpty()) {
            GLog.d(TAG, "Loaded shortcuts from personal account service " + list.size());
            final ArrayList<StatusBarShortcut> shortcuts = getAvailableShortcuts(list, featureSetService);
            mShortcuts.addAll(shortcuts);
            addVehicleFeaturesIfNeeded(featureSetService, displayType);
            GLog.d(TAG, "Loaded shortcuts available " + mShortcuts.size());
        } else {
            loadDefaultShortcuts(mShortcutInfoProvider.getShortcutsSetXml(), featureSetService);
        }
        enableCompassShortcutClickabilityIfNeeded();
        GLog.d(TAG, "mShortcuts loaded = " + mShortcuts.size());
        setDefaultIcons();
        loadShortcutsSecondParty();
        loadFavoriteShortcuts(featureSetService);
    }

    private void enableCompassShortcutClickabilityIfNeeded() {
        mShortcuts.stream().filter(statusBarShortcut -> statusBarShortcut.getUniqueId().equals(mContext
                .getString(R.string.meaa_statusbar_shortcut_compass)))
                .findFirst().ifPresent(s -> {
            boolean clickable = mMarketArea == LATAM;
            s.setClickable(clickable);
            GLog.d(TAG, "Set compass shortcut clickable: " + clickable);
        });
    }

    private void removeTempShortcutIfNeeded(List<StatusBarShortcut> list, String displayType) {
        if (TextUtils.equals(displayType, DISPLAY_TYPE_7_INCH)) {
            Iterator<StatusBarShortcut> iter = list.iterator();
            while (iter.hasNext()) {
                StatusBarShortcut shortcut = iter.next();

                if (shortcut.getUniqueId().equals(mContext.getString(R.string.meaa_statusbar_shortcut_temp))) {
                    iter.remove();
                    GLog.d(TAG, "Temperature shortcut has deleted");
                }
            }
        }
    }

    private void addVehicleFeaturesIfNeeded(IFeatureSetService featureSetService, String displayType) {

        final ArrayList<StatusBarShortcut> statusBarShortcutsDefault =
                CameraManagerHelper.filterShortcuts(getAvailableShortcuts(mShortcutInfoProvider.getShortcutsSetXml(), featureSetService));

        // Check whether ExtTemp shortcut is present in shortcuts
        if (!TextUtils.equals(displayType, DISPLAY_TYPE_7_INCH)) {
            boolean isExtTempAvailable = VehicleConfig.isExtTempAvailable(VehicleConfigManager.getInstance());
            if (isExtTempAvailable) {
                addFeature(mContext.getString(R.string.meaa_statusbar_shortcut_temp),
                        DEFAULT_SHORTCUT_EXTTEMP_POSITION, statusBarShortcutsDefault);
            } else {
                GLog.d(TAG, "ExtTemp is not available");
            }
        }
        //Check whether Compass is available and present in shortcuts
        if (VehicleConfig.isCompassAvailable(featureSetService)) {
            addFeature(mContext.getString(R.string.meaa_statusbar_shortcut_compass),
                    DEFAULT_SHORTCUT_COMPASS_POSITION, statusBarShortcutsDefault);
        }
        //Check whether Vehicle Camera is available and present in shortcuts
        boolean isVehicleCameraAvailable = VehicleConfig.isVehicleCameraAvailable(featureSetService);
        if (isVehicleCameraAvailable) {
            //Remove Camera shortcut if it is present in PA
            removeShortcut(mContext.getString(R.string.meaa_statusbar_shortcut_cameras));
            addFeature(mContext.getString(R.string.meaa_statusbar_shortcut_vehicle_cameras),
                    DEFAULT_SHORTCUT_CAMERA_POSITION, statusBarShortcutsDefault);
        }
        //Check whether Camera is available and present in shortcuts
        if (!isVehicleCameraAvailable && VehicleConfig.isCameraAvailable(featureSetService)) {
            //Adding or replacing because the camera has different types
            addOrReplaceFeature(mContext.getString(R.string.meaa_statusbar_shortcut_cameras),
                    DEFAULT_SHORTCUT_CAMERA_POSITION, statusBarShortcutsDefault);
        }
    }

    private final void addFeature(final String uniqueIdToBeAdded, final int position,
                                  List<StatusBarShortcut> statusBarShortcutsDefault) {
        GLog.d(TAG, uniqueIdToBeAdded + " present in PROXI, addFeature");
        boolean featurePresentInStorage = mShortcuts.stream().
                anyMatch(statusBarShortcut ->
                        statusBarShortcut.getUniqueId().equals(uniqueIdToBeAdded));
        GLog.d(TAG, uniqueIdToBeAdded + " present in PA storage = " + featurePresentInStorage);
        if (!featurePresentInStorage) {
            //no feature in pa storage
            statusBarShortcutsDefault.stream().filter(statusBarShortcut ->
                    statusBarShortcut.getUniqueId().equals(uniqueIdToBeAdded)).findFirst().ifPresent(statusBarShortcut -> {
                GLog.d(TAG, "adding " + uniqueIdToBeAdded + ", statusBarShortcut=" +
                        statusBarShortcut + ", items=" + mShortcuts.size());
                addShortcut(position, statusBarShortcut);
                GLog.d(TAG, "added " + uniqueIdToBeAdded + ", statusBarShortcut=" + statusBarShortcut +
                        ", items=" + mShortcuts.size());
            });
        } else {
            GLog.d(TAG, uniqueIdToBeAdded + " addFeature present in PA, ignoring adding");
        }
    }

    private final void addOrReplaceFeature(final String uniqueIdToBeAdded, final int position,
                                           List<StatusBarShortcut> statusBarShortcutsDefault) {
        boolean featureInStorage = mShortcuts.stream().
                anyMatch(statusBarShortcut ->
                        statusBarShortcut.getUniqueId().equals(uniqueIdToBeAdded));

        GLog.d(TAG, "addOrReplaceFeature uniqueIdToBeAdded=" + uniqueIdToBeAdded +
                " present in PA storage = " + featureInStorage);
        if (!featureInStorage) {
            addFeature(uniqueIdToBeAdded, position, statusBarShortcutsDefault);
        } else {
            // if the feature type from PA does not match the default feature type,
            // then it is necessary to replace the feature shortcut
            StatusBarShortcut currentFeatureShortcut = mShortcuts.stream()
                    .filter(shortcut -> shortcut.getUniqueId().equals(uniqueIdToBeAdded))
                    .findFirst().get();

            StatusBarShortcut defaultFeatureShortcut = statusBarShortcutsDefault.stream()
                    .filter(statusBarShortcut -> statusBarShortcut.getUniqueId()
                            .equals(uniqueIdToBeAdded))
                    .findFirst().get();

            if (currentFeatureShortcut.getFeatureId() != defaultFeatureShortcut.getFeatureId()) {
                removeShortcut(currentFeatureShortcut);
                addShortcut(position, defaultFeatureShortcut);
                GLog.d(TAG, "feature=" + uniqueIdToBeAdded + " is present in PA, but its FeatureId is different." +
                        " Replaced");
            } else {
                GLog.d(TAG, uniqueIdToBeAdded + "addOrReplaceFeature present in PA, ignoring adding");
            }
        }
    }

    @NonNull
    private ShortcutInfoProvider initShortcutInfoProvider(IFeatureSetService featureSetService,
                                                          int marketArea, boolean hasAlexa) {
        boolean hasComfort = VehicleConfig.isComfortAvailable(featureSetService);
        final int orientation = mContext.getResources().getConfiguration().orientation;
        return ShortcutInfoProviderFactory
                .create(hasComfort, hasAlexa,  orientation, marketArea);
    }

    void setDefaultIcons() {
        synchronized (mShortcuts) {
            for (StatusBarShortcut s : mShortcuts) {
                s.setDefaultIcons(mContext);
            }
        }
    }

    void saveFavoriteShortcuts() {
        mShortcutsRepository.saveFavoriteShortcutNames(mFavoritesIds);
    }

    void addShortcutToFavorite(int position, @NonNull StatusBarShortcut statusBarShortcut) {
        String shortcutId = statusBarShortcut.getUniqueId();
        for (int i = 0; i < mFavoritesIds.length; i++) {
            if (mFavoritesIds[i] != null &&
                    mFavoritesIds[i].equals(shortcutId)) {
                mFavoritesIds[i] = mFavoritesIds[position];
            }
        }
        mFavoritesIds[position] = shortcutId;
    }

    void removeShortcutFromFavorite(StatusBarShortcut statusBarShortcut) {
        for (int i = 0; i < mFavoritesIds.length; i++) {
            if (mFavoritesIds[i] != null
                    && mFavoritesIds[i].equals(statusBarShortcut.getUniqueId())) {
                mFavoritesIds[i] = null;
                break;
            }
        }
    }

    void loadFavoriteShortcuts(IFeatureSetService featureSetService) {
        String[] defaultFavoriteIds = mContext.getResources()
                .getStringArray(mShortcutInfoProvider.getFavouriteShortcutsIds());

        defaultFavoriteIds = excludeVehicleFeaturesFromFavourites(defaultFavoriteIds, featureSetService);

        GLog.d(TAG, "loadShortcuts defaultFavoriteIds=" + defaultFavoriteIds.length +
                ", mFavoritesIds=" + mFavoritesIds.length);
        if (defaultFavoriteIds.length != mFavoritesIds.length) {
            mFavoritesIds = new String[defaultFavoriteIds.length];
        }

        GLog.d(TAG, "loadShortcuts after comparing quantity with default mFavoritesIds=" + mFavoritesIds.length);

        Arrays.fill(mFavoritesIds, null);
        String[] favorites = mShortcutsRepository.getFavoriteShortcutNames();

        if (mShortcutsRepository.getCarline() == mCarlineVcByteValue && favorites != null) {
            GLog.d(TAG, "Loaded favorite shortcuts favorites="
                    + Arrays.toString(favorites));
            favorites = excludeVehicleFeaturesFromFavourites(favorites, featureSetService);
            System.arraycopy(favorites, 0, mFavoritesIds, 0,
                    Math.min(favorites.length, mFavoritesIds.length));
            GLog.d(TAG, "Loaded favorite shortcuts from personal account service, favorites= "
                    + Arrays.toString(favorites));
        } else {
            mFavoritesIds = defaultFavoriteIds;
            GLog.d(TAG, "Loaded default favorite shortcuts");
        }
        excludeNonexistentShortcutIdFromFavorite();
    }


    private String[] excludeVehicleFeaturesFromFavourites(String[] favoriteIds, IFeatureSetService featureSetService) {
        String[] result;
        final List<String> list = new ArrayList<>(Arrays.asList(favoriteIds));
        boolean isFeaturesChanged = false;
        if (!VehicleConfig.isCompassAvailable(featureSetService)) {
            GLog.d(TAG, "no compass " + favoriteIds.length);

            boolean resultOfRemoving = list.remove(mContext.getString(R.string.meaa_statusbar_shortcut_compass));
            GLog.d(TAG, "compass removed, resultOfRemoving " + resultOfRemoving);
            isFeaturesChanged = resultOfRemoving;
        }

        if (!VehicleConfig.isVehicleCameraAvailable(featureSetService)) {
            boolean resultOfRemoving = list.
                    remove(mContext.getString(R.string.meaa_statusbar_shortcut_vehicle_cameras));
            GLog.d(TAG, "vehicle camera removed, size=" + list.size()
                    + ",resultOfRemoving " + resultOfRemoving);
            isFeaturesChanged = isFeaturesChanged || resultOfRemoving;
        }

        if (!VehicleConfig.isCameraAvailable(featureSetService)) {
            boolean resultOfRemoving = list.
                    remove(mContext.getString(R.string.meaa_statusbar_shortcut_cameras));
            GLog.d(TAG, "camera removed, size=" + list.size()
                    + ",resultOfRemoving " + resultOfRemoving);
            isFeaturesChanged = isFeaturesChanged || resultOfRemoving;
        }
        if (!VehicleConfig.isExtTempAvailable(VehicleConfigManager.getInstance())) {
            boolean resultOfRemoving = list.remove(mContext.getString(R.string.meaa_statusbar_shortcut_temp));
            GLog.d(TAG, "extTemp removed, resultOfRemoving " + resultOfRemoving);
            if (resultOfRemoving) {
                isFeaturesChanged = resultOfRemoving;
            }
        }

        if (isFeaturesChanged) {
            result = list.toArray(new String[0]);
        } else {
            GLog.d(TAG, "default returned");
            result = favoriteIds;
        }
        return result;
    }

    private void excludeNonexistentShortcutIdFromFavorite() {
        GLog.d(TAG, "excludeNonexistentShortcutIdFromFavorite()");
        for (int i = 0; i < mFavoritesIds.length; i++) {
            final String favoriteShortcutId = mFavoritesIds[i];
            if (!isShortcutExist(favoriteShortcutId)) {
                GLog.d(TAG, "excludeNonexistentShortcutIdFromFavorite(): Shortcut with id " +
                        mFavoritesIds[i] + " does not exist. Remove id from favorites");
                if (CameraManagerHelper.isCamerasShortcut(mContext, favoriteShortcutId)) {
                    String validCameraShortcutId = CameraManagerHelper.
                            getValidShortcutUniqueId(mContext, favoriteShortcutId);
                    mFavoritesIds[i] = isShortcutExist(validCameraShortcutId) ?
                            validCameraShortcutId :
                            null;
                    GLog.d(TAG, "excludeNonexistentShortcutIdFromFavorite(): replaced to id="
                            + validCameraShortcutId);
                } else {
                    mFavoritesIds[i] = null;
                }
            }
        }
    }

    private boolean isShortcutExist(String id) {
        if (id == null) {
            return false;
        }
        for (StatusBarShortcut statusBarShortcut : mShortcuts) {
            if (id.equals(statusBarShortcut.getUniqueId())) {
                return true;
            }
        }
        return false;
    }

    void loadShortcutsSecondParty() {
        GLog.d(TAG, "loadShortcutsSecondParty()");
        GLog.d(TAG, "loadShortcutsSecondParty. mShortcuts = " + mShortcuts);
        GLog.d(TAG, "loadShortcutsSecondParty. mShortcutsSecondParty = " + mShortcutsSecondParty);

        if (mShortcutsSecondParty.isEmpty()) {
            fillSecondPartyShortcuts();
        }

        if (!mShortcutsSecondParty.isEmpty()) {
            cleanSecondPartyShortcuts();
            for (StatusBarShortcut shortcut : mShortcutsSecondParty) {
                String packageName = shortcut.getPackageName();
                if (!isAppInstall(packageName)) {
                    GLog.d(TAG, "loadShortcutsSecondParty() app not install: " + packageName);
                    continue;
                }
                Resources resources = Utils.getResourcesFromPackage(mContext, packageName);

                int id = resources.getIdentifier(
                        shortcut.getShortcutResourceName(),
                        RES_TYPE_STRING,
                        packageName);

                shortcut.setTitle(resources.getString(id));
                addShortcut(shortcut);
                GLog.d(TAG, "SecondPartyShortcut added: " + shortcut.toString());
            }
        }
        saveShortcuts();
    }

    private void cleanSecondPartyShortcuts() {
        GLog.d(TAG, "cleanSecondPartyShortcuts");
        GLog.d(TAG, "cleanSecondPartyShortcuts. mShortcuts = " + mShortcuts);
        GLog.d(TAG, "cleanSecondPartyShortcuts. mShortcutsSecondParty = " + mShortcutsSecondParty);

        synchronized (mShortcuts) {
            for (Iterator<StatusBarShortcut> iterator = mShortcuts.iterator(); iterator.hasNext(); ) {
                StatusBarShortcut shortcut = iterator.next();
                if (shortcut.isSecondPartyApp()) {
                    GLog.d(TAG, "Remove second party app: " + shortcut.toString());
                    iterator.remove();
                }
            }
        }
    }

    StatusBarShortcut getShortcutByPackageName(final String packageName) {
        Optional<StatusBarShortcut> result = mShortcuts.stream().filter(shortcut -> shortcut
                .getPackageName().equals(packageName)).findFirst();
        return result.isPresent() ? result.get() : null;
    }

    private void loadDefaultShortcuts(int allShortcutsInitialSetXML, IFeatureSetService featureSetService) {
        ArrayList<StatusBarShortcut> checkedList = getAvailableShortcuts(allShortcutsInitialSetXML, featureSetService);

        mShortcuts.addAll(CameraManagerHelper.filterShortcuts(checkedList));
        mShortcutsRepository.loadEnabledDisabledShortcuts(mShortcuts);
        mShortcutsRepository.loadClickableNonClickable(mShortcuts);

        GLog.d(TAG, "Loaded default shortcuts " + mShortcuts.size());
    }

    @NonNull
    private ArrayList<StatusBarShortcut> getAvailableShortcuts(int allShortcutsInitialSetXML, IFeatureSetService featureSetService) {
        ArrayList<StatusBarShortcut> allShortcuts = StatusBarShortcutParser
                .parseStatusBarShortcuts(mContext, allShortcutsInitialSetXML);
        GLog.d(TAG, "getAvailableShortcuts by default= " + allShortcuts.size());
        return getAvailableShortcuts(allShortcuts, featureSetService);
    }

    private ArrayList<StatusBarShortcut> getAvailableShortcuts(List<StatusBarShortcut> allShortcuts, IFeatureSetService featureSetService) {
        final ArrayList<StatusBarShortcut> availableShortcuts = new ArrayList<>();
        for (StatusBarShortcut statusBarShortcut : allShortcuts) {
            GLog.d(TAG, "checkAvailabilityFeatures statusBarShortcut package " +
                    statusBarShortcut.getPackageName() + " featureId=" +
                    statusBarShortcut.getFeatureId());
            try {
                if (statusBarShortcut.getFeatureId() == StatusBarShortcut.NO_FEATURE_ID ||
                        (featureSetService.isAvailable(statusBarShortcut.getFeatureId()))) {
                    GLog.d(TAG, "checkAvailabilityFeatures package=" + statusBarShortcut.getPackageName() +
                            " featureId=" + statusBarShortcut.getFeatureId() +
                            " proxiConf= " + statusBarShortcut.getProxiConfiguration());
                    if (isShortcutAvailable(statusBarShortcut, featureSetService)) {
                        availableShortcuts.add(statusBarShortcut);
                    }
                }
            } catch (RemoteException e) {
                GLog.w(TAG, "error to get status for feature=" + statusBarShortcut.getFeatureId());
            }
        }
        GLog.d(TAG, "getAvailableShortcuts size= " + availableShortcuts.size());
        return availableShortcuts;
    }

    private boolean isShortcutAvailable(StatusBarShortcut statusBarShortcut, IFeatureSetService featureSetService) {
        boolean result = false;
        boolean found = false;

        final String statusBarShortcutId = statusBarShortcut.getUniqueId();

        if (statusBarShortcutId.equals(mContext.getString(R.string.meaa_statusbar_shortcut_compass))) {
            found = true;
            if (VehicleConfig.isCompassAvailable(featureSetService)) {
                result = true;
            }
            GLog.d(TAG, "compass is available" + result +
                    ", package " + statusBarShortcut.getPackageName() +
                    ", found " + found);
        }

        if (!found && statusBarShortcutId.equals(mContext.getString(R.string.meaa_statusbar_shortcut_temp))) {
            found = true;
            if (VehicleConfig.isExtTempAvailable(VehicleConfigManager.getInstance())) {
                result = true;
            }
            GLog.d(TAG, "ext.temp is available" + result +
                    ", package " + statusBarShortcut.getPackageName() +
                    ", found " + found);
        }

        if (!found && statusBarShortcut.getProxiConfiguration() == null) {
            GLog.d(TAG, "no proxi, shortcut is available");
            result = true;
        }

        GLog.d(TAG, "isShortcutAvailable=" + result + ",for id=" + statusBarShortcutId + ",found=" + found);
        return result;
    }

    private boolean isAppInstall(String packageName) {
        PackageManager packageManager = mContext.getPackageManager();
        Intent intent = packageManager.getLaunchIntentForPackage(packageName);
        return intent != null;
    }

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final ShortcutInteractor sInstance = new ShortcutInteractor();
    }
}
