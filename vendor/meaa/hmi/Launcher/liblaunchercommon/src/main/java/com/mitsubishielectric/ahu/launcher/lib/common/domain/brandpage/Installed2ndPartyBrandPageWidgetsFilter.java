/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.json.Installed2ndPartyBrandPageWidgetsRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.json.CanArch;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.json.HomePageAppWidget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.json.HomePageAppWidgetPlacementsItem;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.config.ConfigManager;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.SystemWidget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.Widget;

import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public class Installed2ndPartyBrandPageWidgetsFilter {

    private static final String TAG = Installed2ndPartyBrandPageWidgetsFilter.class.getSimpleName();
    private static final String VALID_WIDGET_SIZE = "50%";
    private static final int VALID_PAGE_NUMBER = 2;

    private final ConfigManager mConfigManager;
    private final Installed2ndPartyBrandPageWidgetsRepository mInstalled2ndPartyBrandPageWidgetsRepository;

    public Installed2ndPartyBrandPageWidgetsFilter(final ConfigManager configManager,
                                                   final Installed2ndPartyBrandPageWidgetsRepository installed2ndPartyBrandPageWidgetsRepository) {
        mConfigManager = configManager;
        mInstalled2ndPartyBrandPageWidgetsRepository = installed2ndPartyBrandPageWidgetsRepository;
    }

    public List<Widget> filter(final List<Widget> allWidgets) {
        String logString = String.format(Locale.US, "filter(%s)",
                allWidgets);
        GLog.d(TAG, logString);

        List<HomePageAppWidget> availableBrandPageWidgets =
                mInstalled2ndPartyBrandPageWidgetsRepository.getBrandPageWidgets();

        return allWidgets.stream()
                .filter(widget -> {
                    if (!(widget instanceof SystemWidget)) {
                        return true;
                    }

                    return availableBrandPageWidgets
                            .stream()
                            .flatMap((Function<HomePageAppWidget, Stream<HomePageAppWidgetPlacementsItem>>) appWidget
                                    -> appWidget.getHomePageAppWidgetPlacements().stream())
                            .anyMatch(placement -> {
                                boolean isPageNumberMatch = placement.getPageNumber() == VALID_PAGE_NUMBER;
                                boolean isWidgetSizeMatch = placement.getWidgetSize().equals(VALID_WIDGET_SIZE);
                                boolean isWidgetNameMatch = widget.getType().contains(placement.getWidgetName());

                                @VCConstants.VehicleLineConfiguration int currentVehicleLine =
                                        mConfigManager.getVehicleLine();
                                CanArch currentCanArch = CanArch.create(mConfigManager.getCanArch());
                                boolean isVehicleLineSupported = placement.getVehicleLine()
                                        .containsVehicleLine(currentCanArch, currentVehicleLine);

                                return isPageNumberMatch && isWidgetSizeMatch
                                        && isWidgetNameMatch && isVehicleLineSupported;
                            });
                })
                .collect(Collectors.toList());
    }
}
