/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.thememanager;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.RemoteException;
import android.os.UserHandle;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.overlay.IMeaaThemeManagerService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * Created by Oleksandr Strelchuk (oleksandr.strelchuk@globallogic.com)
 * </p>
 *
 * <p>
 * MeaaThemeManagerService allows themes managing(enable/disable theme {@link MeaaTheme}) and getting
 * information(obtain all themes in the system, active theme etc) about them.
 * </p>
 */
public final class MeaaThemeManagerService {
    private static final String HMI_RES_PACKAGE = "hmi.common.resources";
    private static final String TAG = MeaaThemeManagerService.class.getSimpleName();

    private final PackageManager mPackageManager;
    private final Context mContext;
    private IMeaaThemeManagerService mThemeManagerService;

    MeaaThemeManagerService(Context context) {
        mContext = context;
        mPackageManager = context.getPackageManager();
    }

    void setMeaaThemeService(IMeaaThemeManagerService meaaThemeService) {
        mThemeManagerService = meaaThemeService;
    }

    /**
     * Enables specified {@link MeaaTheme theme} for particular user. When a theme becomes active,
     * the previous active theme is disabled automatically.
     * @hide
     *
     * @param meaaTheme {@link MeaaTheme} theme to be enabled.
     * @param userId id of user the theme should be enabled for.
     */
    @SystemApi
    public void enableTheme(MeaaTheme meaaTheme, int userId) {
        GLog.d(TAG, "enableTheme: " + meaaTheme + " calling package " +
                mContext.getPackageName() + " userId " + userId);
        if (meaaTheme == null) {
            GLog.d(TAG, "enableTheme: meaaTheme is null");
            return;
        }
        if (mThemeManagerService != null) {
            final String parentOverlay = meaaTheme.getParentOverlay();
            if (parentOverlay != null) {
                // We need to apply multiply themes
                enableThemeChainInternal(meaaTheme, userId);
            } else {
                enableThemeInternal(meaaTheme, true, userId);
            }
        }
    }

    /**
     * Enables specified {@link MeaaTheme theme} for current user. When a theme becomes active,
     * the previous active theme is disabled automatically.
     * @hide
     *
     * @param meaaTheme {@link MeaaTheme} theme to be enabled.
     */
    @SystemApi
    public void enableTheme(MeaaTheme meaaTheme) {
        enableTheme(meaaTheme, UserHandle.USER_CURRENT);
    }

    private void enableThemeInternal(MeaaTheme meaaTheme, boolean exclusive, int userId) {
        try {
            if (exclusive) {
                mThemeManagerService.enableThemeExclusive(meaaTheme.getPackageName(), userId);
            } else {
                mThemeManagerService.enableTheme(meaaTheme.getPackageName(), userId);
            }
        } catch (RemoteException e) {
            GLog.w(TAG, "enableTheme: failed");
        }
    }

    //Parent theme has lower priority
    private void setPriorityInternal(MeaaTheme theme, MeaaTheme parentTheme, int userId) {
        try {
            mThemeManagerService.setThemePriority(theme.getPackageName(), parentTheme.getPackageName(), userId);
        } catch (RemoteException e) {
            GLog.w(TAG, "setThemePriority: failed");
        }
    }

    // Theme chain is a sequence of themes in which one is the parent of the another
    private void enableThemeChainInternal(MeaaTheme mainTheme, int userId) {
        GLog.d(TAG, "enableThemeChain: main theme " + mainTheme + " user id " + userId);
        final Set<String> tracedPackages = new HashSet<>();
        final List<MeaaTheme> themeChainList = new ArrayList<>();

        // Collect all themes in this chain from first parent to last child
        // and find loop if exists
        String parentOverlay = mainTheme.getParentOverlay();
        while (parentOverlay != null) {
            if (tracedPackages.contains(parentOverlay)) {
                GLog.w(TAG, "enableThemeChain: Loop in chain is detected. Aborted for " + mainTheme);
                return;
            }
            tracedPackages.add(parentOverlay);
            final MeaaTheme parentOverlayTheme = createThemeByPackageName(parentOverlay);

            if (parentOverlayTheme != null) {
                themeChainList.add(parentOverlayTheme);
                parentOverlay = parentOverlayTheme.getParentOverlay();
            } else {
                GLog.w(TAG, "enableThemeChain: parent overlay  " + parentOverlay + " is null");
                return;
            }
        }

        // Loop is not detected. Carry on theme applying.
        // Enable themes from top(first parent) to bottom(last child)
        enableThemeInternal(mainTheme, true, userId);
        MeaaTheme head = mainTheme;
        for (int i = 0; i < themeChainList.size(); i++) {
            final MeaaTheme currentTheme = themeChainList.get(i);
            setPriorityInternal(head, currentTheme, userId);
            enableThemeInternal(currentTheme, false, userId);

            head = currentTheme;
        }
    }

    /**
     *
     * Disables {@link MeaaTheme theme} for particular user if it's non-base theme
     *
     * If the non-base theme is disabled then the base theme will be enabled automatically,
     * since in the system one theme is always enabled. Has no effect if the base theme is enabled
     * and we try to disable it.
     * @hide
     *
     * @param meaaTheme {@link MeaaTheme} theme to be disabled.
     * @param userId id of user the theme should be disabled for.
     */
    @SystemApi
    public void disableTheme(MeaaTheme meaaTheme, int userId) {
        GLog.d(TAG, "disableTheme: " + meaaTheme + " calling package " +
                mContext.getPackageName() + " userId " + userId);
        if (mThemeManagerService != null) {
            final MeaaTheme activeTheme = getActiveTheme(userId);
            if (meaaTheme.equals(activeTheme)) {
                final String parentOverlay = meaaTheme.getParentOverlay();
                // If there is a theme chain we need to disable all themes in this sequence.
                // Since there is no API to disable several themes simultaneously we enable one with
                // exclude option and then disable it.
                if (parentOverlay != null) {
                    enableThemeInternal(meaaTheme, true, userId);
                }
                try {
                    mThemeManagerService.disableTheme(meaaTheme.getPackageName(), userId);
                } catch (RemoteException e) {
                    GLog.w(TAG, "disableTheme: failed");
                }
            } else {
                GLog.d(TAG, "disableTheme: aborted. Theme " + meaaTheme + " is not active");
            }
        }
    }

    /**
     *
     * Disables {@link MeaaTheme theme} for current user if it's non-base theme
     *
     * If the non-base theme is disabled then the base theme will be enabled automatically,
     * since in the system one theme is always enabled. Has no effect if the base theme is
     * enabled and we try to disable it.
     * @hide
     *
     * @param meaaTheme {@link MeaaTheme} theme to be disabled.
     */
    @SystemApi
    public void disableTheme(MeaaTheme meaaTheme) {
        disableTheme(meaaTheme, UserHandle.USER_CURRENT);
    }

    /**
     * Retrieves all existing {@link MeaaTheme themes} in the system for the specified user.
     * @hide
     *
     * @param userId id of user to get themes for.
     * @return list of all themes in the system.
     */
    @SystemApi
    public List<MeaaTheme> getAllThemesInTheSystem(int userId) {
        final List<MeaaTheme> meaaThemes = new ArrayList<>();
        if (mThemeManagerService != null) {
            List<String> themeNames = null;
            try {
                themeNames = mThemeManagerService.getAllThemesInSystem(HMI_RES_PACKAGE, userId);
            } catch (RemoteException e) {
                GLog.w(TAG, "getAllThemesInTheSystem: failed");
            }

            GLog.d(TAG, "getAllThemesInTheSystem: themeNames " + themeNames);

            if (themeNames != null) {
                for (String themeName : themeNames) {
                    final MeaaTheme theme = createThemeByPackageName(themeName);
                    if (theme != null) {
                        meaaThemes.add(theme);
                    }
                }
            }
        } else {
            GLog.d(TAG, "getAllThemesInTheSystem: service is null");
        }
        return meaaThemes.stream().sorted(ThemeComparator.INSTANCE).collect(Collectors.toList());
    }

    /**
     * Retrieves all existing {@link MeaaTheme themes} in the system for the current user.
     *
     * @return list of all themes in the system.
     */
    public List<MeaaTheme> getAllThemesInTheSystem() {
        return getAllThemesInTheSystem(UserHandle.USER_CURRENT);
    }

    /**
     * Retrieves all {@link MeaaTheme themes} that match the specified brand.
     *
     * @param brand integer which corresponds PROXI_BRAND_CONFIGURATION.
     * @return list of themes that match the specified brand.
     */
    public List<MeaaTheme> getAllThemesByBrand(int brand) {
        final List<MeaaTheme> allThemesInTheSystem = getAllThemesInTheSystem();

        GLog.d(TAG, "getAllThemesByBrand: allThemesInTheSystem " + allThemesInTheSystem);
        final List<MeaaTheme> allThemesByBrand = allThemesInTheSystem.stream().
                filter(meaaTheme -> brand == meaaTheme.getBrandConfiguration()).
                collect(Collectors.toList());
        if (allThemesByBrand != null) {
            GLog.d(TAG, "getAllThemesByBrand: allThemesByBrand="
                    + allThemesByBrand.size());
        }
        return allThemesByBrand;
    }

    /**
     * Retrieves all {@link MeaaTheme themes} that match the specified vehicleModel and brand .
     *
     * @param vehicleModel String which corresponds VEHICLE_MODEL
     * @param brand integer PROXI_BRAND_CONFIGURATION_2.
     * @return list of themes that match the specified brand.
     */
    public List<MeaaTheme> getAllThemesByVehicleModel(final String vehicleModel, final int brand) {
        GLog.d(TAG, "getAllThemesByVehicleModel: vehicleModel= " + vehicleModel);

        final List<MeaaTheme> allThemesInTheSystem = getAllThemesInTheSystem();
        final List<MeaaTheme> resultThemes = allThemesInTheSystem.stream()
                .filter(meaaTheme ->
                        Arrays.asList(meaaTheme.getSupportedVehicleModels())
                                .contains(vehicleModel))
                .collect(Collectors.toList());
        GLog.d(TAG, "getAllThemesByVehicleModel result: resultThemes= " + resultThemes.size());
        return resultThemes;
    }

    /**
     * Retrieves all {@link MeaaTheme themes} that belong to specified group.
     *
     * @return list of themes for the specified group.
     */
    public List<MeaaTheme> getAllThemesByGroupName(String groupName) {
        if (TextUtils.isEmpty(groupName)) {
            return Collections.emptyList();
        }
        final List<MeaaTheme> allThemesInTheSystem = getAllThemesInTheSystem();
        final List<MeaaTheme> allThemesForGroupName = allThemesInTheSystem.stream().
                filter(meaaTheme -> groupName.equals(meaaTheme.getGroup())).
                collect(Collectors.toList());
        GLog.d(TAG, "getAllThemesByGroupName: group = " + groupName + " themes : "
                + allThemesForGroupName);

        return allThemesForGroupName;
    }

    /**
     * Returns currently enabled theme in the system for the specified user.
     * @hide
     *
     * @param userId id of user to get active theme for.
     * @return enabled  {@link MeaaTheme theme}
     */
    @SystemApi
    public MeaaTheme getActiveTheme(int userId) {
        MeaaTheme meaaTheme = null;
        if (mThemeManagerService != null) {
            List<String> activeThemes = new ArrayList<>();
            try {
                activeThemes = mThemeManagerService.getActiveThemes(HMI_RES_PACKAGE, userId);
            } catch (RemoteException e) {
                GLog.w(TAG, "getActiveTheme: failed");
            }
            //if all themes are disabled return base theme
            if (activeThemes.isEmpty()) {
                GLog.d(TAG, "getActiveTheme: activeThemePackage is null");
                return null;
            } else {
                if (activeThemes.size() == 1) {
                    meaaTheme = createThemeByPackageName(activeThemes.get(0));
                } else {
                    meaaTheme = findActiveThemeInChain(createThemesFromNames(activeThemes));
                }
            }
        } else {
            GLog.d(TAG, "getActiveTheme: service is null");
        }
        return meaaTheme;
    }

    /**
     * Returns currently enabled theme in the system for current user.
     *
     * @return enabled  {@link MeaaTheme theme}
     */
    public MeaaTheme getActiveTheme() {
        return getActiveTheme(UserHandle.USER_CURRENT);
    }

    private MeaaTheme findActiveThemeInChain(List<MeaaTheme> activeThemeChain) {
        if (activeThemeChain.isEmpty()) {
            return null;
        }

        MeaaTheme basisTheme = activeThemeChain.remove(0);
        String basisThemeName = basisTheme.getPackageName();
        boolean isBasisThemeParent;

        // In the theme chain the active one is the theme which is not the parent of any
        // of the other themes.
        do {
            isBasisThemeParent = false;
            final ListIterator<MeaaTheme> themesIterator = activeThemeChain.listIterator();
            while (themesIterator.hasNext()) {
                final MeaaTheme currentTheme = themesIterator.next();
                final String parentOverlay = currentTheme.getParentOverlay();
                if (basisThemeName.equals(parentOverlay)) {
                    isBasisThemeParent = true;
                    basisTheme = currentTheme;
                    basisThemeName = currentTheme.getPackageName();
                    themesIterator.remove();
                    break;
                }
            }
        } while (!activeThemeChain.isEmpty() && isBasisThemeParent);

        return basisTheme;
    }

    private List<MeaaTheme> createThemesFromNames(List<String> themeNames) {
        final List<MeaaTheme> themes =  new ArrayList<>();
        for (String themeName : themeNames) {
            final MeaaTheme theme = createThemeByPackageName(themeName);
            if (theme != null) {
                themes.add(theme);
            }
        }
        return themes;
    }

    private MeaaTheme createThemeByPackageName(String themeName) {
        ApplicationInfo applicationInfo = null;
        try {
            applicationInfo = mPackageManager
                    .getApplicationInfo(themeName, PackageManager.GET_META_DATA);
        } catch (PackageManager.NameNotFoundException e) {
            GLog.w(TAG, "createThemeByPackageName: could not get application info");
        }

        if (applicationInfo != null) {
            return MeaaTheme.createThemeFromAppInfo(applicationInfo, mContext);
        }

        return null;
    }

    private enum ThemeComparator implements Comparator<MeaaTheme> {
        INSTANCE;

        public int compare(MeaaTheme t1, MeaaTheme t2) {
            return extractInt(t1.getPackageName()) - extractInt(t2.getPackageName());
        }

        private int extractInt(String s) {
            String num = s.replaceAll("\\D", "");
            return num.isEmpty() ? 0 : Integer.parseInt(num);
        }
    }
}
