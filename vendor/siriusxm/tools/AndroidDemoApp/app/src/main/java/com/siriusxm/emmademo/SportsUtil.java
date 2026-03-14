package com.siriusxm.emmademo;

import android.graphics.Bitmap;
import android.util.Log;

import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.ISportsService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.ImageSelector;
import com.siriusxm.emma.generated.ImageSet;
import com.siriusxm.emma.generated.Milliseconds;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.SportsAlerts;
import com.siriusxm.emma.generated.SportsEvent;
import com.siriusxm.emma.generated.SportsLeague;
import com.siriusxm.emma.generated.SportsLeaguesList;
import com.siriusxm.emma.generated.SportsTeam;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.VectorSportsEvent;
import com.siriusxm.emma.generated.VectorSportsFavoriteItem;
import com.siriusxm.emma.generated.VectorSportsLeague;
import com.siriusxm.emma.generated.VectorSportsTeam;
import com.siriusxm.emma.generated.VectorUnsignedChar;
import com.siriusxm.emmademo.util.EmmaBiConsumer;

import java.util.ArrayList;

public class SportsUtil {

    private static final String TAG = SportsUtil.class.getSimpleName();

    private static final int TEAM_LOGO_WIDTH = 180;
    private static final int TEAM_LOGO_HEIGHT = 144;

    public static void getLiveSportsEvent(ServiceManager serviceManager, final EmmaBiConsumer<Boolean, VectorSportsEvent> cb) {
        ISportsService sportsService = ServiceUtil.getSportsService();
        if(sportsService == null) {
            cb.accept(false, null);
            return;
        }

        VectorSportsEvent sportsEvents = new VectorSportsEvent() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                Log.d(TAG,"onResult: Received the SportsEvents Object Update and number of sports are " + this.size());
                boolean success = this.status() == AsyncStatus.OK;
                cb.accept(Boolean.valueOf(success), this);
            }
        };


        Milliseconds updateFrom = new Milliseconds(1000);
        sportsEvents.swigReleaseOwnership();
        sportsService.getSportsLiveEventListAsync(sportsEvents);
    }

    public static void getSportsTeamLogoFromImageSet(ImageSet imageSet, final EmmaBiConsumer<Boolean, Bitmap> cb) {
        ImageSelector sel = new ImageSelector(ImageSelector.Image.TeamLogoOnWhite, TEAM_LOGO_WIDTH, TEAM_LOGO_HEIGHT);

        VectorUnsignedChar imageData = new VectorUnsignedChar() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                if (this.status() != AsyncStatus.OK) {
                    Log.e(TAG, "Could not getImageData");
                    cb.accept(Boolean.valueOf(false), null);
                    return;
                }

                final Bitmap imageBitmap = AudioPlayerServiceListener.convertToBitmap(this);
                cb.accept(Boolean.valueOf(true), imageBitmap);
                // TODO: And look at the other code that handles getting an image from an ImageSet.
                // Can we dedup it?
            }
        };

        imageData.swigReleaseOwnership();
        imageSet.getImageDataForSelectorAsync(sel, imageData);
    }

    public static void getSportsTeamLogo(SportsTeam team, final EmmaBiConsumer<Boolean, Bitmap> cb) {
        ImageSet imageSet = new ImageSet();
        if (team.getImageSet(imageSet) != Status.OK) {
            Log.e(TAG, "Could not get team image set");
            cb.accept(Boolean.valueOf(false), null);
            return;
        }

        getSportsTeamLogoFromImageSet(imageSet, cb);
    }

    public static void getSportsTeam(final boolean homeTeam, SportsEvent event,
                                     final EmmaBiConsumer<Boolean, SportsTeam> cb) {
        SportsTeam team = new SportsTeam() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                if (this.status() != AsyncStatus.OK) {
                    Log.e(TAG, "Could not retrieve " + (homeTeam ? "home" : "away") + " team");
                    cb.accept(Boolean.valueOf(false), null);
                    return;
                }
                cb.accept(Boolean.valueOf(true), this);
            }
        };
        team.swigReleaseOwnership();
        if (homeTeam) {
            event.getHomeTeamAsync(team);
        } else {
            event.getAwayTeamAsync(team);
        }
    }

    // Gets the favorite sports teams.
    public static void getAllSportsTeams(ServiceManager serviceManager, final EmmaBiConsumer<Boolean, ArrayList<SportsTeam>> cb) {
        ISportsService sportsService = ServiceUtil.getSportsService();
        if(sportsService == null) {
            cb.accept(false, null);
            return;
        }

        SportsLeaguesList sportsLeaguesList = new SportsLeaguesList() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                if (this.status() != AsyncStatus.OK) {
                    Log.e(TAG, "getAllSportsTeams failing to getLeagueListAsync");
                    cb.accept(false, null);
                    return;
                }

                //get all sports teams from leagues
                VectorSportsLeague vectorSportsLeague = new VectorSportsLeague();
                this.leagues(vectorSportsLeague);

                ArrayList<SportsTeam> sportsTeams = new ArrayList<SportsTeam>();
                for (int i = 0; i < vectorSportsLeague.size(); i++) {
                    SportsLeague sportsLeague = vectorSportsLeague.at(i);
                    VectorSportsTeam vectorSportsTeam = new VectorSportsTeam();
                    if (sportsLeague.teams(vectorSportsTeam) == Status.OK) {
                        for (int j = 0; j < vectorSportsTeam.size(); j++) {
                            sportsTeams.add(new SportsTeam(vectorSportsTeam.at(j)));
                            vectorSportsTeam.status();
                        }
                    }
                    this.status();
                }

                if (sportsTeams.size() == 0) {
                    Log.e(TAG, "getAllSportsTeams failing to get any sports teams");
                    cb.accept(false, null);
                    return;
                } else {
                    cb.accept(true, sportsTeams);
                }
            }
        };
        sportsLeaguesList.swigReleaseOwnership();
        sportsService.getLeagueListAsync(sportsLeaguesList);
    }

    //gets the sports alerts
    public static void getSportsFavoritesItems(ServiceManager serviceManager, final EmmaBiConsumer<Boolean, VectorSportsFavoriteItem> cb) {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            VectorSportsFavoriteItem vectorSportsFavoriteItem = new VectorSportsFavoriteItem();
            cb.accept(false, vectorSportsFavoriteItem);
            return;
        }

        SportsAlerts sportsFavorites = new SportsAlerts() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();
                boolean success = this.status() == AsyncStatus.OK;

                VectorSportsFavoriteItem vectorSportsFavoriteItem = new VectorSportsFavoriteItem();
                this.getFavorites(vectorSportsFavoriteItem);
                cb.accept(success, vectorSportsFavoriteItem);

            }
        };
        sportsFavorites.swigReleaseOwnership();
        userDataService.getSportsFavoritesAsync(sportsFavorites);
    }
}
