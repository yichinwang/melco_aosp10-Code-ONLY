/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model;

/*
        Patterns for different screens

        7" = 50:50
        |---------------------|
        | |-------| |-------| |
        | |       | |       | |
        | |   50  | |   50  | |
        | |       | |       | |
        | |-------| |-------| |
        |---------------------|


        8.4" = 50:50
        |---------------------|
        | |-------| |-------| |
        | |       | |       | |
        | |   50  | |   50  | |
        | |       | |       | |
        | |-------| |-------| |
        |---------------------|


        10.1" Landscape = 50:50 | 50:25:25 | 25:25:50 | 25:25:25:25
        |---------------------------|       |---------------------------|
        | |----------| |----------| |       | |----------| |----------| |
        | |          | |          | |       | |          | |    25    | |
        | |          | |          | |       | |          | |----------| |
        | |    50    | |    50    | |       | |    50    |              |
        | |          | |          | |       | |          | |----------| |
        | |          | |          | |       | |          | |    25    | |
        | |----------| |----------| |       | |----------| |----------| |
        |---------------------------|       |---------------------------|

        |---------------------------|       |---------------------------|
        | |----------| |----------| |       | |----------| |----------| |
        | |    25    | |          | |       | |    25    | |    25    | |
        | |----------| |          | |       | |----------| |----------| |
        |              |    50    | |       |                           |
        | |----------| |          | |       | |----------| |----------| |
        | |    25    | |          | |       | |    25    | |    25    | |
        | |----------| |----------| |       | |----------| |----------| |
        |---------------------------|       |---------------------------|


        10.1" Portrait = 50:50 | 50:25:25 | 25:25:50 | 25:25:25:25
        |---------------------------|       |---------------------------|
        | |-----------------------| |       | |-----------------------| |
        | |                       | |       | |                       | |
        | |          50           | |       | |          50           | |
        | |                       | |       | |                       | |
        | |-----------------------| |       | |-----------------------| |
        |                           |       |                           |
        | |-----------------------| |       | |----------| |----------| |
        | |                       | |       | |          | |          | |
        | |          50           | |       | |    25    | |    25    | |
        | |                       | |       | |          | |          | |
        | |-----------------------| |       | |----------| |----------| |
        |---------------------------|       |---------------------------|

        |---------------------------|       |---------------------------|
        | |----------| |----------| |       | |----------| |----------| |
        | |          | |          | |       | |          | |          | |
        | |    25    | |    25    | |       | |    25    | |    25    | |
        | |          | |          | |       | |          | |          | |
        | |----------| |----------| |       | |----------| |----------| |
        |                           |       |                           |
        | |-----------------------| |       | |----------| |----------| |
        | |                       | |       | |          | |          | |
        | |          50           | |       | |    25    | |    25    | |
        | |                       | |       | |          | |          | |
        | |-----------------------| |       | |----------| |----------| |
        |---------------------------|       |---------------------------|


        10.25" = 50:50 | 33:33:33
        |---------------------------|       |----------------------------|
        | |----------| |----------| |       | |------| |------| |------| |
        | |          | |          | |       | |      | |      | |      | |
        | |          | |          | |       | |      | |      | |      | |
        | |    50    | |    50    | |       | |  33  | |  33  | |  33  | |
        | |          | |          | |       | |      | |      | |      | |
        | |          | |          | |       | |      | |      | |      | |
        | |----------| |----------| |       | |------| |------| |------| |
        |---------------------------|       |----------------------------|

*/

import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.ScreenDiagonal;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize.H100_W33;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize.H100_W50;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize.H50_W100;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize.H50_W50;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 15.03.20
 */
// TODO avoid using classes from the presentation layer
public enum PageLayoutType {
    LAYOUT_UNDEFINED,
    LAYOUT_50x50,
    LAYOUT_50x25x25,
    LAYOUT_25x25x50,
    LAYOUT_33x33x33,
    LAYOUT_25x25x25x25;

    private static final String NAME_UNDEFINED = "Undefined";
    private static final String NAME_50x50 = "50x50";
    private static final String NAME_50x25x25 = "50x25x25";
    private static final String NAME_25x25x50 = "25x25x50";
    private static final String NAME_33x33x33 = "33x33x33";
    private static final String NAME_25x25x25x25 = "25x25x25x25";

    static {
        LAYOUT_UNDEFINED.mName = NAME_UNDEFINED;
        LAYOUT_UNDEFINED.mWidgetSizes = new ArrayList<>();

        LAYOUT_50x50.mName = NAME_50x50;
        LAYOUT_50x50.mWidgetSizes = Arrays.asList(H100_W50, H100_W50);

        LAYOUT_50x25x25.mName = NAME_50x25x25;
        if (ScreenDiagonal.getInstance() == ScreenDiagonal.P_10_1) {
            LAYOUT_50x25x25.mWidgetSizes = Arrays.asList(H50_W100, H50_W50, H50_W50);
        } else {
            LAYOUT_50x25x25.mWidgetSizes = Arrays.asList(H100_W50, H50_W50, H50_W50);
        }

        LAYOUT_25x25x50.mName = NAME_25x25x50;
        if (ScreenDiagonal.getInstance() == ScreenDiagonal.P_10_1) {
            LAYOUT_25x25x50.mWidgetSizes = Arrays.asList(H50_W50, H50_W50, H50_W100);
        } else {
            LAYOUT_25x25x50.mWidgetSizes = Arrays.asList(H50_W50, H50_W50, H100_W50);
        }

        LAYOUT_33x33x33.mName = NAME_33x33x33;
        LAYOUT_33x33x33.mWidgetSizes = Arrays.asList(H100_W33, H100_W33, H100_W33);

        LAYOUT_25x25x25x25.mName = NAME_25x25x25x25;
        LAYOUT_25x25x25x25.mWidgetSizes = Arrays.asList(H50_W50, H50_W50, H50_W50, H50_W50);
    }

    private String mName;
    private List<WidgetSize> mWidgetSizes;

    public static final PageLayoutType create(String name) {
        if(name == null) {
            return LAYOUT_UNDEFINED;
        }

        switch (name) {
            case NAME_UNDEFINED:
                return LAYOUT_UNDEFINED;

            case NAME_50x25x25:
                return LAYOUT_50x25x25;
            case NAME_25x25x50:
                return LAYOUT_25x25x50;
            case NAME_33x33x33:
                return LAYOUT_33x33x33;
            case NAME_25x25x25x25:
                return LAYOUT_25x25x25x25;
            default:
            case NAME_50x50:
                return LAYOUT_50x50;
        }
    }


    public String getName() {
        return mName;
    }

    public List<WidgetSize> getWidgetSizes() {
        return mWidgetSizes;
    }

    public int getWidgetsCount() {
        return mWidgetSizes.size();
    }
}
