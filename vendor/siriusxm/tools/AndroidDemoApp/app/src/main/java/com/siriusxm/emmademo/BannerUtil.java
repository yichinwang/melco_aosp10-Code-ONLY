package com.siriusxm.emmademo;

import com.siriusxm.emma.generated.Banner;
import com.siriusxm.emma.generated.Episode;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.Show;
import com.siriusxm.emma.generated.SportsEvent;

public class BannerUtil {

    public static Banner getBanner(IUserDataService userDataService, LiveChannel liveChannel) {
        Banner banner = new Banner();

        if (userDataService.getBanner(liveChannel, banner).isSuccessful()) {
            return banner;
        }

        return null;
    }

    public static Banner getBanner(IUserDataService userDataService, Episode episode) {
        Banner banner = new Banner();

        if (userDataService.getBanner(episode, banner).isSuccessful()) {
            return banner;
        }

        return null;
    }

    public static Banner getBanner(IUserDataService userDataService, Show show) {
        Banner banner = new Banner();

        if (userDataService.getBanner(show, banner).isSuccessful()) {
            return banner;
        }

        return null;
    }

    public static Banner getBanner(IUserDataService userDataService, SportsEvent event) {
        Banner banner = new Banner();

        if (userDataService.getBanner(event, banner).isSuccessful()) {
            return banner;
        }

        return null;
    }
}
