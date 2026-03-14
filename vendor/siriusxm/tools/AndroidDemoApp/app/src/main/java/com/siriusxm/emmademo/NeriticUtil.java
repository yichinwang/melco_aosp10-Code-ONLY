package com.siriusxm.emmademo;

import com.siriusxm.emma.generated.ApiNeriticLink;
import com.siriusxm.emma.generated.AppNeriticLink;
import com.siriusxm.emma.generated.Category;
import com.siriusxm.emma.generated.NeriticLink;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.SuperCategory;

public class NeriticUtil {

    private static final String TAG = NeriticUtil.class.getSimpleName();

    public static void handleNeriticLink(final NeriticLink neriticLink, ServiceManager serviceManager, MainViewCallback cb) {
        if (neriticLink.getType().get() == NeriticLink.LinkType.Api) {

            ApiNeriticLink apiNeriticLink = new ApiNeriticLink();
            if (neriticLink.getApiNeriticLink(apiNeriticLink) != Status.OK) {
                cb.appendError(TAG, "Could not retrieve ApiNeriticLink from NeriticLink");
                return;
            }

            cb.appendInfo("Tuning to content");
            ControlsUtil.tune(serviceManager, apiNeriticLink);
        }
        else if (neriticLink.getType().get() == NeriticLink.LinkType.App) {

            AppNeriticLink appNeriticLink = new AppNeriticLink();
            if (neriticLink.getAppNeriticLink(appNeriticLink) != Status.OK) {
                cb.appendError(TAG, "Could not retrieve ApiNeriticLink from NeriticLink");
                return;
            }

            String targetScreenName = appNeriticLink.getScreen();
            switch(targetScreenName) {
                case "Categories":
                    Category category = new Category();
                    if(appNeriticLink.getCategory(category) != Status.OK) {
                        cb.appendError(TAG, "Failed to get category from Neritic Link");
                    }

                    cb.appendInfo("Listing content in category " + category.name());
                    cb.displayCategoryDialog(category);
                    break;
                case "SuperCategory":
                    SuperCategory superCategory = new SuperCategory();
                    if(appNeriticLink.getSuperCategory(superCategory) != Status.OK) {
                        cb.appendError(TAG, "Failed to get category from Neritic Link");
                    }

                    cb.appendInfo("Listing content in super category " + superCategory.name());
                    cb.displaySuperCategoryDialog(superCategory);
                    break;
                default:
                    cb.appendError(TAG, "AppNeriticLink to " + targetScreenName + " was not handled");
            }
        }
        else if (neriticLink.getType().get() == NeriticLink.LinkType.Unknown) {
            cb.appendError(TAG, "NeriticLink of type Unknown");
        }
    }
}
