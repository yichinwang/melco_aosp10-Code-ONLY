/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.app.appdrawerservice;

import android.os.Binder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.appdrawerservice.data.ApplicationRepositoryImpl;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IOnAllApplicationsChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IOnApplicationsChangeListener;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatcher;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import static junit.framework.Assert.assertFalse;
import static junit.framework.Assert.assertTrue;
import static junit.framework.TestCase.assertEquals;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.reflect.Whitebox.getInternalState;
import static org.powermock.reflect.Whitebox.setInternalState;

/**
 * Created by Stepan Tarasenko (stepan.tarasenko@globallogic.com) on 28.10.20
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
public class AppDrawerApplicationsManagerTest {

    private static final String PACKAGE_NAME_APP_1 = "package_name_app_1";
    private static final String PACKAGE_NAME_APP_2 = "package_name_app_2";
    private static final String PACKAGE_NAME_APP_3 = "package_name_app_3";
    private static final String PACKAGE_NAME_APP_4 = "package_name_app_4";
    private static final String PACKAGE_NAME_APP_5 = "package_name_app_5";
    private static final String PACKAGE_NAME_APP_6 = "package_name_app_6";
    private static final String PACKAGE_NAME_APP_7 = "package_name_app_7";
    private static final String VEHICLE_CATEGORY = "app_drawer_content_vehicle_name";
    private static final String COMFORT_CATEGORY = "app_drawer_content_comfort_name";
    private static final String DUMMY_CATEGORY = "dummy_category";

    @InjectMocks
    private AppDrawerApplicationsManager mApplicationsManager;
    @Mock
    private ApplicationRepositoryImpl mApplicationRepository;
    @Mock
    private IOnAllApplicationsChangeListener mOnAllApplicationChangeListener;
    @Mock
    private IOnApplicationsChangeListener mOnApplicationsChangeListener;

    @Captor
    private ArgumentCaptor<Map<String, String>> mActualDisabledApplicationsCaptor;

    @Before
    public void setUp() {
        mApplicationsManager = AppDrawerApplicationsManager.getInstance();
        MockitoAnnotations.initMocks(this);

        when(mOnAllApplicationChangeListener.asBinder()).thenReturn(new Binder());
        when(mOnApplicationsChangeListener.asBinder()).thenReturn(new Binder());

        List<R1LApplication> allApplications = createAllApplications();
        Map<String, R1LApplication> packageToApplications = createAppNameToApplications(allApplications);

        setInternalState(mApplicationsManager, "mAllApplications", allApplications);
        setInternalState(mApplicationsManager, "mPackageToApplications", packageToApplications);
        setInternalState(mApplicationsManager, "mFavouriteApplicationsPackageNames",
                createFavouritesNames());
        setInternalState(mApplicationsManager, "mRecentApplicationsPackageNames",
                createRecentNames());

        mApplicationsManager.subscribeOnAllApplicationsChanged(mOnAllApplicationChangeListener);
        mApplicationsManager.
                subscribeOnFavouriteApplicationsChanged(mOnApplicationsChangeListener);
        mApplicationsManager.
                subscribeOnRecentApplicationsChanged(mOnApplicationsChangeListener);

        clearInvocations(mOnAllApplicationChangeListener, mOnApplicationsChangeListener,
                mOnApplicationsChangeListener);
    }

    @After
    public void tearDown() {
        mApplicationsManager.unsubscribeOnAllApplicationsChanged(mOnAllApplicationChangeListener);
        mApplicationsManager.
                unsubscribeOnFavouriteApplicationsChanged(mOnApplicationsChangeListener);
        mApplicationsManager.
                unsubscribeOnRecentApplicationsChanged(mOnApplicationsChangeListener);
    }

    @Test
    public void removeApplicationFromFavouritesTest() throws RemoteException {
        mApplicationsManager.removeApplicationFromFavourites(PACKAGE_NAME_APP_1);

        List<R1LApplication> expectedApplications = createAllApplications();
        expectedApplications.get(0).setFavorite(false);

        ApplicationsListsMatcher matcher = new ApplicationsListsMatcher(expectedApplications);

        List<String> expectedFavourites = createFavouritesNames();
        expectedFavourites.remove(PACKAGE_NAME_APP_1);
        List<String> allAppPackages = createAllAppNames();

        verify(mApplicationRepository).saveFavoriteApplications(expectedFavourites, allAppPackages);
        verify(mOnAllApplicationChangeListener)
                .onChanged(argThat(matcher), eq(expectedApplications.get(0).getUniqueName()));
        verify(mOnApplicationsChangeListener)
                .onChanged(expectedFavourites, PACKAGE_NAME_APP_1);
    }

    @Test
    public void addApplicationToFavouritesToPositionTest() throws RemoteException {
        List<R1LApplication> expectedApplications = createAllApplications();
        expectedApplications.get(2).setFavorite(true);

        List<String> expectedFavourites = createFavouritesNames();
        expectedFavourites.add(1, PACKAGE_NAME_APP_3);
        List<String> allAppPackages = createAllAppNames();

        ApplicationsListsMatcher matcher = new ApplicationsListsMatcher(expectedApplications);

        mApplicationsManager.addApplicationToFavouritesToPosition(1, PACKAGE_NAME_APP_3);

        verify(mApplicationRepository).saveFavoriteApplications(
                expectedFavourites, allAppPackages);
        verify(mOnAllApplicationChangeListener)
                .onChanged(argThat(matcher), eq(expectedApplications.get(2).getUniqueName()));
        verify(mOnApplicationsChangeListener).
                onChanged(expectedFavourites, PACKAGE_NAME_APP_3);
    }

    @Test
    public void swapFavoritesTest() throws RemoteException {
        List<String> expectedFavourites = createFavouritesNames();
        Collections.swap(expectedFavourites, 0, 1);
        List<String> allAppPackages = createAllAppNames();

        mApplicationsManager.swapFavorites(PACKAGE_NAME_APP_1, PACKAGE_NAME_APP_2);

        verify(mOnApplicationsChangeListener)
                .onChanged(expectedFavourites, null);
        verify(mApplicationRepository).saveFavoriteApplications(
                expectedFavourites, allAppPackages);
    }

    @Test
    public void moveFavoriteTest() throws RemoteException {
        List<String> expectedFavourites = createFavouritesNames();
        expectedFavourites.remove(PACKAGE_NAME_APP_3);
        expectedFavourites.add(0, PACKAGE_NAME_APP_3);
        List<String> allAppPackages = createAllAppNames();

        mApplicationsManager.moveFavorite(PACKAGE_NAME_APP_3, PACKAGE_NAME_APP_1);

        verify(mOnApplicationsChangeListener)
                .onChanged(expectedFavourites, null);
        verify(mApplicationRepository).saveFavoriteApplications(
                expectedFavourites, allAppPackages);
    }

    @Test
    public void addApplicationToRecentTestEmptyPackageName() {
        mApplicationsManager.addApplicationToRecent(null);
        verifyZeroInteractions(mApplicationRepository);
    }

    @Test
    public void addApplicationToRecentTestAlreadyAddedApp() {
        mApplicationsManager.addApplicationToRecent(PACKAGE_NAME_APP_1);
        verifyZeroInteractions(mApplicationRepository);
    }

    @Test
    public void addApplicationToRecentTestMoveToFirst() {
        List<String> expectedFavourites = createRecentNames();
        Collections.swap(expectedFavourites, 0, 1);

        mApplicationsManager.addApplicationToRecent(PACKAGE_NAME_APP_2);
        verify(mApplicationRepository).saveRecentApplications(expectedFavourites);
    }

    @Test
    public void addApplicationToRecentTestAddNew() throws RemoteException {
        List<String> expectedFavourites = createRecentNames();
        expectedFavourites.add(0, PACKAGE_NAME_APP_7);
        expectedFavourites.remove(PACKAGE_NAME_APP_6);

        mApplicationsManager.addApplicationToRecent(PACKAGE_NAME_APP_7);
        verify(mOnApplicationsChangeListener)
                .onChanged(expectedFavourites, PACKAGE_NAME_APP_7);
        verify(mApplicationRepository).saveRecentApplications(expectedFavourites);
    }

    @Test
    public void getFavoritesCountTest() {
        setInternalState(mApplicationsManager, "mAllApplications", new ArrayList<>());
        assertEquals(0, mApplicationsManager.getFavoritesCount());
        setInternalState(mApplicationsManager, "mAllApplications", createAllApplications());
        assertEquals(2, mApplicationsManager.getFavoritesCount());
    }

    @Test
    public void disableApplicationsByAntiTheftTest() {
        List<R1LApplication> applications = createAllApplications();
        setInternalState(mApplicationsManager, "mAllApplications", applications);
        mApplicationsManager.disableApplicationsByAntiTheft();
        List<R1LApplication> modifiedApps = getInternalState(mApplicationsManager,
                "mAllApplications", AppDrawerApplicationsManager.class);
        modifiedApps.forEach(application -> {
            if (application.getCategories().contains(VEHICLE_CATEGORY)
                    || application.getCategories().contains(COMFORT_CATEGORY)) {
                assertFalse(application.isDisabledByAntiTheft());
            } else {
                assertTrue(application.isDisabledByAntiTheft());
            }
        });
    }

    @Test
    public void enableApplicationsByAntiTheftTest() {
        List<R1LApplication> applications = createAllApplications();
        setInternalState(mApplicationsManager, "mAllApplications", applications);
        mApplicationsManager.enableApplicationsByAntiTheft();
        applications.forEach(application -> assertFalse(application.isDisabledByAntiTheft()));
    }

    @Test
    public void disableApplicationsByOtaTest() {
        List<R1LApplication> applications = createAllApplications();
        setInternalState(mApplicationsManager, "mAllApplications", applications);
        mApplicationsManager.disableApplicationsByOta();
        List<R1LApplication> modifiedApps = getInternalState(mApplicationsManager,
                "mAllApplications", AppDrawerApplicationsManager.class);
        modifiedApps.forEach(application -> {
            if (application.getCategories().contains(VEHICLE_CATEGORY)
                    || application.getCategories().contains(COMFORT_CATEGORY)) {
                assertFalse(application.isDisabledByOta());
            } else {
                assertTrue(application.isDisabledByOta());
            }
        });
    }

    @Test
    public void enableApplicationsByOtaTest() throws RemoteException {
        List<R1LApplication> applications = createAllApplications();
        applications.forEach(app -> app.setIsDisabledByOta(true));

        setInternalState(mApplicationsManager, "mAllApplications", applications);

        List<R1LApplication> expectedApplications = createAllApplications();
        ApplicationsListsMatcher matcher = new ApplicationsListsMatcher(expectedApplications);

        mApplicationsManager.enableApplicationsByOta();
        verify(mOnAllApplicationChangeListener).onChanged(argThat(matcher), isNull());
    }

    @Test
    public void updateApplicationByAppManagerTest_disable() throws RemoteException {
        List<R1LApplication> expectedApplications = createAllApplications();
        expectedApplications.get(0).setIsDisabledByAppManager(true);
        expectedApplications.get(0).setAppManagerErrorCode(1);

        String disabledPackageName = expectedApplications.get(0).getUniqueName();

        mApplicationsManager.updateApplicationByAppManager(disabledPackageName, true, 1);

        verify(mApplicationRepository)
                .saveDisabledByAppManagerApplications(mActualDisabledApplicationsCaptor.capture());

        Map<String, String> actualDisabledApplications = mActualDisabledApplicationsCaptor.getValue();
        assertEquals(1, actualDisabledApplications.size());
        assertTrue(actualDisabledApplications.containsKey(disabledPackageName));
        assertEquals("trueSPLIT1", actualDisabledApplications.get(disabledPackageName));

        ApplicationsListsMatcher matcher = new ApplicationsListsMatcher(expectedApplications);
        verify(mOnAllApplicationChangeListener)
                .onChanged(argThat(matcher), eq(expectedApplications.get(0).getUniqueName()));
    }

    @Test
    public void enableApplicationByAppManagerTest_enable() throws RemoteException {
        List<R1LApplication> applications = createAllApplications();
        applications.get(0).setIsDisabledByAppManager(true);
        applications.get(0).setAppManagerErrorCode(1);
        setInternalState(mApplicationsManager, "mAllApplications", createAllApplications());
        setInternalState(mApplicationsManager, "mPackageToApplications",
                createAppNameToApplications(applications));

        List<R1LApplication> expectedApplications = createAllApplications();
        String disabledPackageName = expectedApplications.get(0).getUniqueName();

        mApplicationsManager.
                updateApplicationByAppManager(disabledPackageName, false, 0);

        verify(mApplicationRepository)
                .saveDisabledByAppManagerApplications(mActualDisabledApplicationsCaptor.capture());

        Map<String, String> actualDisabledApplications = mActualDisabledApplicationsCaptor.getValue();
        assertEquals(1, actualDisabledApplications.size());
        assertTrue(actualDisabledApplications.containsKey(disabledPackageName));
        assertEquals("falseSPLIT0", actualDisabledApplications.get(disabledPackageName));

        ApplicationsListsMatcher matcher = new ApplicationsListsMatcher(expectedApplications);
        verify(mOnAllApplicationChangeListener)
                .onChanged(argThat(matcher), eq(expectedApplications.get(0).getUniqueName()));
    }

    @Test
    public void setApplicationEnabledByTBMTest() throws RemoteException {
        List<R1LApplication> expectedApplications = createAllApplications();
        String disabledPackageName = expectedApplications.get(0).getUniqueName();
        expectedApplications.get(0).setTBMEnableCode(1);

        mApplicationsManager.setApplicationEnabledByTBM(disabledPackageName, 1);

        verify(mApplicationRepository)
                .saveDisabledByTBMApplications(mActualDisabledApplicationsCaptor.capture());

        Map<String, String> actualDisabledApplications = mActualDisabledApplicationsCaptor.getValue();
        assertEquals(1, actualDisabledApplications.size());
        assertTrue(actualDisabledApplications.containsKey(disabledPackageName));
        assertEquals(String.valueOf(1), actualDisabledApplications.get(disabledPackageName));

        ApplicationsListsMatcher matcher = new ApplicationsListsMatcher(expectedApplications);
        verify(mOnAllApplicationChangeListener)
                .onChanged(argThat(matcher), eq(expectedApplications.get(0).getUniqueName()));
    }

    @Test
    public void setApplicationAvailableTest() throws RemoteException {
        List<R1LApplication> expectedApplications = createAllApplications();
        String disabledPackageName = expectedApplications.get(0).getUniqueName();
        expectedApplications.get(0).setAvailable(false);

        List<String> expectedFavourites = createFavouritesNames();
        List<String> expectedRecent = createRecentNames();

        mApplicationsManager.setApplicationAvailable(disabledPackageName, false, true);

        ApplicationsListsMatcher matcher = new ApplicationsListsMatcher(expectedApplications);
        verify(mOnAllApplicationChangeListener)
                .onChanged(argThat(matcher), eq(expectedApplications.get(0).getUniqueName()));
        verify(mOnApplicationsChangeListener)
                .onChanged(expectedFavourites, disabledPackageName);
        verify(mOnApplicationsChangeListener).onChanged(expectedRecent, disabledPackageName);

        verify(mApplicationRepository)
                .saveTemporaryAvailableUnAvailableApp(mActualDisabledApplicationsCaptor.capture());
        Map<String, String> actualAvailableUnAvailableApps
                = mActualDisabledApplicationsCaptor.getValue();
        assertEquals(1, actualAvailableUnAvailableApps.size());
        assertTrue(actualAvailableUnAvailableApps.containsKey(disabledPackageName));
        assertEquals(String.valueOf(false), actualAvailableUnAvailableApps.get(disabledPackageName));
    }

    @Test
    public void setApplicationEnabledTest() throws RemoteException {
        List<R1LApplication> expectedApplications = createAllApplications();
        String disabledPackageName = expectedApplications.get(0).getUniqueName();
        expectedApplications.get(0).setEnabled(false);

        mApplicationsManager.setApplicationEnabled(disabledPackageName, false);

        ApplicationsListsMatcher matcher = new ApplicationsListsMatcher(expectedApplications);
        verify(mOnAllApplicationChangeListener).
                onChanged(argThat(matcher), eq(expectedApplications.get(0).getUniqueName()));

        verify(mApplicationRepository).
                saveTemporaryEnabledDisabledApp(mActualDisabledApplicationsCaptor.capture());
        Map<String, String> actualTemporaryEnabledDisabledApps =
                mActualDisabledApplicationsCaptor.getValue();
        assertEquals(1, actualTemporaryEnabledDisabledApps.size());
        assertTrue(actualTemporaryEnabledDisabledApps.containsKey(disabledPackageName));
        assertEquals(String.valueOf(false),
                actualTemporaryEnabledDisabledApps.get(disabledPackageName));
    }

    private List<R1LApplication> createAllApplications() {
        R1LApplication app1 = new R1LApplication(PACKAGE_NAME_APP_1, PACKAGE_NAME_APP_1);
        app1.setCategories(Collections.singletonList(VEHICLE_CATEGORY));
        R1LApplication app2 = new R1LApplication(PACKAGE_NAME_APP_2, PACKAGE_NAME_APP_2);
        app2.setCategories(Collections.singletonList(COMFORT_CATEGORY));
        R1LApplication app3 = new R1LApplication(PACKAGE_NAME_APP_3, PACKAGE_NAME_APP_3);
        app3.setCategories(Collections.singletonList(VEHICLE_CATEGORY));
        R1LApplication app4 = new R1LApplication(PACKAGE_NAME_APP_4, PACKAGE_NAME_APP_4);
        app4.setCategories(Collections.singletonList(DUMMY_CATEGORY));
        R1LApplication app5 = new R1LApplication(PACKAGE_NAME_APP_5, PACKAGE_NAME_APP_5);
        app5.setCategories(Collections.singletonList(DUMMY_CATEGORY));
        R1LApplication app6 = new R1LApplication(PACKAGE_NAME_APP_6, PACKAGE_NAME_APP_6);
        app6.setCategories(Collections.singletonList(DUMMY_CATEGORY));
        app1.setFavorite(true);
        app2.setFavorite(true);
        List<R1LApplication> allApplications = new ArrayList<>();
        allApplications.add(app1);
        allApplications.add(app2);
        allApplications.add(app3);
        allApplications.add(app4);
        allApplications.add(app5);
        allApplications.add(app6);
        return allApplications;
    }

    private Map<String, R1LApplication> createAppNameToApplications(List<R1LApplication> apps) {
        Map<String, R1LApplication> appNamesToApplications = new ConcurrentHashMap<>();
        apps.forEach(app -> appNamesToApplications.put(app.getUniqueName(), app));
        return appNamesToApplications;
    }

    private List<String> createFavouritesNames() {
        return createAllApplications().stream()
                .filter(R1LApplication::isFavorite)
                .map(R1LApplication::getPackageName)
                .collect(Collectors.toList());
    }

    private List<String> createAllAppNames() {
        return createAllApplications().stream()
                  .map(R1LApplication::getPackageName)
                  .collect(Collectors.toList());
    }

    private List<String> createRecentNames() {
        List<String> names = new ArrayList<>();
        names.add(PACKAGE_NAME_APP_1);
        names.add(PACKAGE_NAME_APP_2);
        names.add(PACKAGE_NAME_APP_3);
        names.add(PACKAGE_NAME_APP_4);
        names.add(PACKAGE_NAME_APP_5);
        names.add(PACKAGE_NAME_APP_6);
        return names;
    }

    static class ApplicationsListsMatcher implements ArgumentMatcher<List<R1LApplication>> {
        private final List<R1LApplication> mExpected;

        public ApplicationsListsMatcher(List<R1LApplication> expected) {
            mExpected = expected;
        }

        @Override
        public boolean matches(List<R1LApplication> argument) {
            boolean result;
            for (R1LApplication appExpected : mExpected) {
                result = false;
                for (R1LApplication appArgument : argument) {
                    result = Objects.equals(appExpected.getUniqueName(),
                            appArgument.getUniqueName()) &&
                            appExpected.isFavorite() == appArgument.isFavorite() &&
                            appExpected.isEnabled() == appArgument.isEnabled() &&
                            appExpected.isAvailable() == appArgument.isAvailable() &&
                            appExpected.isDisabledByOta() == appArgument.isDisabledByOta() &&
                            appExpected.isDisabledByAppManager() ==
                                    appArgument.isDisabledByAppManager() &&
                            appExpected.getAppManagerErrorCode() ==
                                    appArgument.getAppManagerErrorCode() &&
                            appExpected.getTBMEnableCode() == appArgument.getTBMEnableCode();
                    if (result) {
                        break;
                    }
                }
                if (!result) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public String toString() {
            return mExpected.toString();
        }
    }
}
