/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appdrawer.model;

import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public interface ApplicationRepository {

    CompletableFuture<List<R1LApplication>> getFirstPartyApplications();
    CompletableFuture<List<String>> getRecentApplicationsPackageNames();
    CompletableFuture<List<String>> getFavouriteApplicationsPackageNames();
    CompletableFuture<Map<String, String>> getApplicationsImages();
    CompletableFuture<List<String>> getAllowedByAntiTheftApplications();
    CompletableFuture<Map<String, String>> getDisabledByTBMApplications();
    CompletableFuture<Map<String, String>> getDisabledByAppManagerApplications();
    CompletableFuture<Map<String, String>> getPackagesToIconResourceNames();
    CompletableFuture<Map<String, String>> getTemporaryAvailableUnAvailableApp();
    CompletableFuture<Map<String, String>> getTemporaryEnabledDisabledApp();
    CompletableFuture<Map<String, String>> getTemporaryEnabledDisabledAppShortcut();
    CompletableFuture<Map<String, String[]>> getApplicationsByCategories();
    void saveFavoriteApplications(List<String> favorites);
    void saveRecentApplications(List<String> list);
    void saveAllowedByAntiTheftApplications(List<String> list);
    void saveAllowedByOtaApplications(List<String> list);
    void saveApplicationsIconsResNames(Map<String, String> packageNameToImageResName);
    void saveApplicationsImages(Map<String, String> packageNameToImageData);
    void saveTemporaryAvailableUnAvailableApp(Map<String, String> map);
    void saveTemporaryEnabledDisabledApp(Map<String, String> map);
    void saveTemporaryEnabledDisabledAppShortcut(Map<String, String> map);
    void saveDisabledByTBMApplications(Map<String, String> list);
    void saveDisabledByAppManagerApplications(Map<String, String> list);

}