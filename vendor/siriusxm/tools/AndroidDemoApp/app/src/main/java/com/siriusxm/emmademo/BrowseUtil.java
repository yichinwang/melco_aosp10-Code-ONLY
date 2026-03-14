package com.siriusxm.emmademo;

import android.util.Log;

import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.Category;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.Show;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.SuperCategory;
import com.siriusxm.emma.generated.SupportConfig;
import com.siriusxm.emma.generated.VectorCategory;
import com.siriusxm.emma.generated.VectorEpisode;
import com.siriusxm.emma.generated.VectorShow;
import com.siriusxm.emma.generated.VectorSuperCategory;
import com.siriusxm.emmademo.util.EmmaBiConsumer;

public class BrowseUtil {

    private static final String TAG = BrowseUtil.class.getSimpleName();

    public static VectorSuperCategory getSuperCategories(ServiceManager sm) throws InterruptedException {
        IUserDataService userDataService = ServiceUtil.getUserDataService();

        VectorSuperCategory vectorSuperCategory = new VectorSuperCategory();
        if(userDataService != null && userDataService.getSuperCategories(vectorSuperCategory).isSuccessful()) {
            Log.d(TAG, "Called GetSuperCategories successfully");
            Log.d(TAG, "No of SuperCategories: " + vectorSuperCategory.size());
        }
        return vectorSuperCategory;
    }

    public static VectorCategory getSubCategories(SuperCategory superCategory) {
        VectorCategory subCategories = new VectorCategory();
        if (superCategory.getCategories(subCategories) == Status.Error) {
            Log.e(TAG,"Failed to retrieve the subCategories");
            return subCategories;
        }

        Log.d(TAG,"No of subcategories under SuperCategory(" + superCategory.name() + ") is " + subCategories.size());
        return subCategories;
    }

    public static void getShows(Category subCategory, final EmmaBiConsumer<Boolean, VectorShow> cb) {
        VectorShow shows = new VectorShow(){
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                Log.d(TAG, "getAodOnDemandShowsAsync with status: " + this.status() + "and count is " + this.size());
                if (this.status() != AsyncStatus.OK) {
                    cb.accept(false, null);
                    return;
                }
                cb.accept(true, this);
            }
        };

        Log.d(TAG,"getAodOnDemandShowsAsync on subCategory " + subCategory.name());
        shows.swigReleaseOwnership();
        subCategory.getAodOnDemandShowsAsync(shows);
    }

    public static void getEpisodes(Show show, final EmmaBiConsumer<Boolean, VectorEpisode> cb) {
        final String mediumTitle = show.mediumTitle();
        VectorEpisode episodes = new VectorEpisode(){
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                Log.d(TAG,"getEpisodesAsync (" + mediumTitle + ") with status: " + this.status());
                if (this.status() != AsyncStatus.OK) {
                    cb.accept(false, null);
                    return;
                }
                cb.accept(true, this);
            }
        };
        Log.d(TAG, "getEpisodesAsync for show " + mediumTitle);
        episodes.swigReleaseOwnership();
        show.getEpisodesAsync(episodes);
    }

    public static void getContactPhoneNumber(final ServiceManager serviceManager, final EmmaBiConsumer<Boolean, String> prefCb) {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            Log.e(TAG, "Failed to get the support config");
            prefCb.accept(Boolean.valueOf(false), null);
            return;
        }

        SupportConfig supportConfig = new SupportConfig() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                if (this.status() != AsyncStatus.OK) {
                    Log.e(TAG, "Failed to get the support config");
                    prefCb.accept(Boolean.valueOf(false), null);
                    return;
                }
                if (this.isNull()) {
                    Log.e(TAG, "Got the support config, but it was Null");
                    prefCb.accept(Boolean.valueOf(false), null);
                    return;
                }
                String contactPhoneNumber = this.contactPhoneNumber();
                Log.d(TAG,"Contact Phone number is " + contactPhoneNumber);
                prefCb.accept(Boolean.valueOf(true), contactPhoneNumber);
            }
        };

        supportConfig.swigReleaseOwnership();
        userDataService.getSupportConfigAsync(supportConfig);
    }
}
