package com.siriusxm.emmademo;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.util.Log;
import androidx.appcompat.app.AlertDialog;

import com.siriusxm.emma.generated.Artist;
import com.siriusxm.emma.generated.ArtistAndSongAlert;
import com.siriusxm.emma.generated.ArtistAndSongAlertType;
import com.siriusxm.emma.generated.ArtistAndSongAlerts;
import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.Bool;
import com.siriusxm.emma.generated.Cut;
import com.siriusxm.emma.generated.IAudioPlayerService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.NowPlayingLiveChannelInformation;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.SportsAlertItem;
import com.siriusxm.emma.generated.SportsAlerts;
import com.siriusxm.emma.generated.SportsTeam;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.VectorArtist;
import com.siriusxm.emma.generated.VectorArtistAndSongAlert;
import com.siriusxm.emma.generated.VectorSportsFavoriteItem;
import com.siriusxm.emmademo.util.EmmaBiConsumer;

import java.util.ArrayList;
import java.util.HashMap;

public class AlertsUtil {

    private static final String TAG = AlertsUtil.class.getSimpleName();
    // Singleton
    private static AlertsUtil sInstance;

    private ServiceManager mServiceManager;
    private MainViewCallback mMainViewCallback;

    public static AlertsUtil getInstance(ServiceManager serviceManager, MainViewCallback cb) {
        if(sInstance == null) {
            sInstance = new AlertsUtil(serviceManager, cb);
        } else {
            sInstance.updateInstance(serviceManager, cb);
        }
        return sInstance;
    }

    public static void deInitialize() {
        sInstance = null;
    }

    private AlertsUtil(ServiceManager serviceManager, MainViewCallback cb) {
        mServiceManager = serviceManager;
        mMainViewCallback = cb;
    }

    private void updateInstance(ServiceManager serviceManager, MainViewCallback cb) {
        mServiceManager = serviceManager;
        mMainViewCallback = cb;
    }

    void printArtistAndSongAlerts() {
        Log.d(TAG, "printArtistAndSongAlerts() called");

        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }

        ArtistAndSongAlerts artistAndSongAlerts = new ArtistAndSongAlerts();
        if (!userDataService.getArtistAndSongAlerts(artistAndSongAlerts).isSuccessful()) {
            mMainViewCallback.displayError(TAG, "getArtistAndSongAlerts failed");
            return;
        }

        VectorArtistAndSongAlert alerts = new VectorArtistAndSongAlert();
        if (artistAndSongAlerts.getAlerts(alerts) != Status.OK) {
            mMainViewCallback.displayError(TAG, "getAlerts failed");
            return;
        }

        boolean gotError = false;
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < alerts.size(); i++) {
            ArtistAndSongAlert alert = alerts.at(i);
            ArtistAndSongAlerts.Alert type = alert.getType().get();
            if (type == ArtistAndSongAlerts.Alert.Unknown) {
                builder.append("ERROR: Unknown alert type\n");
                gotError = true;
            } else if (type == ArtistAndSongAlerts.Alert.Artist) {
                Artist artist = new Artist();
                if (alert.getArtist(artist) != Status.OK) {
                    builder.append("ERROR: alerts getArtist() failed\n");
                    gotError = true;
                } else {
                    builder.append("Artist alert: ").append(artist.name()).append('\n');
                }
            } else if (type == ArtistAndSongAlerts.Alert.Song) {
                Cut cut = new Cut();
                if (alert.getSong(cut) != Status.OK) {
                    builder.append("ERROR: Alerts getSong() failed\n");
                    gotError = true;
                } else {
                    builder.append("Song alert: ").append(cut.title()).append('\n');
                }
            }
        }
        String displayText = builder.toString();
        if (gotError) {
            mMainViewCallback.displayError(TAG, displayText);
        } else {
            mMainViewCallback.displaySuccess(displayText);
        }
    }

    // Calls cb.displayError() when returning null, otherwise does not call cb.
    static Cut getCut(ServiceManager sm, MainViewCallback cb) {
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            return null;
        }

        NowPlayingLiveChannelInformation nowPlayingInformation = new NowPlayingLiveChannelInformation();
        if (!audioPlayerService.getNowPlayingLiveChannelInformation(nowPlayingInformation).isSuccessful()) {
            cb.displayError(TAG, "getNowPlayingLiveChannelInformation() failed");
            return null;
        }
        LiveChannel liveChannel = new LiveChannel();
        if (nowPlayingInformation.getChannel(liveChannel) != Status.OK) {
            cb.displayError(TAG, "getChannel() failed");
            return null;
        }
        if (liveChannel.isNull()) {
            cb.displayError(TAG, "liveChannel is null");
            return null;
        }
        Cut cut = new Cut();
        liveChannel.getLiveCut(cut);
        if (cut.isNull()) {
            cb.displayError(TAG, "cut is null");
            return null;
        }

        return cut;
    }

    void addArtistAlert() {
        Log.d(TAG, "addArtistAlert() called");

        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }

        Cut cut = getCut(mServiceManager, mMainViewCallback);
        if (cut == null) {
            // Already displayError'd in cb.
            return;
        }

        VectorArtist artists = new VectorArtist();
        cut.getArtists(artists);
        if (artists.empty()) {
            mMainViewCallback.displayError(TAG, "artists are null");
            return;
        }

        try {
            Artist artist = artists.front();
            if (artist.isNull()) {
                mMainViewCallback.displayError(TAG, "artist is null");
                return;
            }

            if (!artist.alertAvailable()) {
                mMainViewCallback.displayError(TAG, "Cannot set alert for this artist!");
                return;
            }

            ArtistAndSongAlerts artistAndSongAlerts = new ArtistAndSongAlerts();
            if (!userDataService.getArtistAndSongAlerts(artistAndSongAlerts).isSuccessful()) {
                mMainViewCallback.displayError(TAG, "getArtistAndSongAlerts failed");
                return;
            }

            if (artistAndSongAlerts.isAlert(artist)) {
                Log.d(TAG, "did not add " + artist.name() + " to artist alerts because it already exists.");
                mMainViewCallback.displaySuccess("Didn't add " + artist.name() + "because it exists already");
                return;
            }

            if (artistAndSongAlerts.addAlert(new ArtistAndSongAlert(artist)) != Status.OK) {
                mMainViewCallback.displayError(TAG, "addAlert() failed");
                return;
            }
            Log.d(TAG, "Added " + artist.name() + " to artist alerts");
            mMainViewCallback.displaySuccess("Added " + artist.name() + " to artist alerts");
        } finally {
            // Prevent from being GC'd while artist references into artists.
            artists.status();
        }
    }

    void addSongAlert() {
        Log.d(TAG, "addSongAlert() called");
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }

        ArtistAndSongAlerts artistAndSongAlerts = new ArtistAndSongAlerts();
        if (!userDataService.getArtistAndSongAlerts(artistAndSongAlerts).isSuccessful()) {
            mMainViewCallback.displayError(TAG, "getArtistAndSongAlerts failed");
            return;
        }


        Cut cut = getCut(mServiceManager, mMainViewCallback);
        if (cut == null) {
            // Already displayError'd in cb.
            return;
        }

        if (artistAndSongAlerts.isAlert(cut)) {
            Log.d(TAG, "did not add '" + cut.title() + "' to artist alerts because it already exists.");
            mMainViewCallback.displaySuccess("Didn't add '" + cut.title() + "' because it exists already");
            return;
        }


        if (artistAndSongAlerts.addAlert(new ArtistAndSongAlert(cut)) != Status.OK) {
            mMainViewCallback.displayError(TAG, "addAlert() failed");
            return;
        }
        Log.d(TAG, "Added '" + cut.title() + "' to song alerts");
        mMainViewCallback.displaySuccess("Added '" + cut.title() + "' to song alerts");
    }

    void removeFirstAlert() {
        Log.d(TAG, "removeFirstAlert() called");
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }

        ArtistAndSongAlerts artistAndSongAlerts = new ArtistAndSongAlerts();
        if (!userDataService.getArtistAndSongAlerts(artistAndSongAlerts).isSuccessful()) {
            mMainViewCallback.displayError(TAG, "getArtistAndSongAlerts() failed");
            return;
        }

        VectorArtistAndSongAlert alerts = new VectorArtistAndSongAlert();
        if (artistAndSongAlerts.getAlerts(alerts) != Status.OK) {
            mMainViewCallback.displayError(TAG, "getAlerts() failed");
            return;
        }

        if (alerts.empty()) {
            String message = "Cannot remove first alert when there are no alerts.";
            Log.d(TAG, message);
            mMainViewCallback.displaySuccess(message);
            return;
        }

        try {
            ArtistAndSongAlert alert = alerts.at(0);
            if (artistAndSongAlerts.removeAlert(alert) != Status.OK) {
                mMainViewCallback.displayError(TAG, "removeAlert() failed");
                return;
            }
            String message = "Successfully removed the first artist alert";
            Log.d(TAG, message);
            mMainViewCallback.displaySuccess(message);
        } finally {
            // Keep alerts from getting GC'd while alert references into the vector.
            alerts.status();
        }
    }

    static void enableArtistAndSongAlerts(ServiceManager sm, MainViewCallback cb) {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }

        ArtistAndSongAlerts alerts = new ArtistAndSongAlerts();
        if (!userDataService.getArtistAndSongAlerts(alerts).isSuccessful()) {
            cb.displayError(TAG, "Could not getArtistAndSongAlerts");
            return;
        }

        if (alerts.enableAlerts() != Status.OK) {
            cb.displayError(TAG, "Could not enableAlerts");
            return;
        }

        cb.displaySuccess("Successfully enabled artist and song alerts");
    }

    static void disableArtistAndSongAlerts(ServiceManager sm, MainViewCallback cb) {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            return;
        }

        ArtistAndSongAlerts alerts = new ArtistAndSongAlerts();
        if (!userDataService.getArtistAndSongAlerts(alerts).isSuccessful()) {
            cb.displayError(TAG, "Could not getArtistAndSongAlerts");
            return;
        }

        if (alerts.disableAlerts() != Status.OK) {
            cb.displayError(TAG, "Could not disableAlerts");
            return;
        }

        cb.displaySuccess("Successfully disabled artist and song alerts");
    }

    static void printSportsAlerts(ServiceManager sm, final MainViewCallback cb) {
        Log.d(TAG, "printSportsAlerts() called");

        cb.displayGeneralInfo("Getting sports teams");
        SportsUtil.getSportsFavoritesItems(sm, new EmmaBiConsumer<Boolean, VectorSportsFavoriteItem>() {
            @Override
            public void accept(Boolean success, VectorSportsFavoriteItem vectorSportsFavoriteItem) {
                if (!success) {
                    cb.displayError(TAG, "Failed to retrieve teams");
                    return;
                }

                if (vectorSportsFavoriteItem.size() == 0) {
                    cb.displaySuccess("No Favorite Teams found");
                    return;
                }



                StringBuilder msg = new StringBuilder();
                for (int i = 0; i < vectorSportsFavoriteItem.size(); i++) {
                    SportsAlertItem item = new SportsAlertItem(vectorSportsFavoriteItem.at(i));
                    SportsTeam team = new SportsTeam();
                    if (item.getSportsTeam(team) != Status.OK) {
                        cb.displayError(TAG, "getSportsTeam failed");
                        return;
                    }
                    msg.append(team.name()).append(" ").append(item.flashEnabled()).append("\n");
                }
                cb.displaySuccess(msg.toString());
            }
        });
    }

    void addSportsAlert(final ServiceManager sm, final MainViewCallback cb, int leagueId, int teamId) {
        Log.d(TAG, "addSportsAlert() called");

        cb.displayGeneralInfo("Getting sports teams");
        //get the favorited sports teams
        SportsUtil.getAllSportsTeams(sm, new EmmaBiConsumer<Boolean, ArrayList<SportsTeam>>() {
            @Override
            public void accept(Boolean success, final ArrayList<SportsTeam> sportsTeams) {
                if (!success) {
                    cb.displayError(TAG, "Failed to get teams");
                    return;
                }

                if (sportsTeams.size() == 0) {
                    cb.displayGeneralInfo("No Favorite Teams found");
                    return;
                }

                SportsUtil.getSportsFavoritesItems(sm, new EmmaBiConsumer<Boolean, VectorSportsFavoriteItem>() {
                    @Override
                    public void accept(Boolean success, VectorSportsFavoriteItem vectorSportsFavoriteItem) {
                        if (!success) {
                            cb.displayError(TAG, "Failed to retrieve team alerts");
                            return;
                        }

                        // check if alert already exists
                        for (int i = 0; i < vectorSportsFavoriteItem.size(); i++) {
                            SportsTeam alertSportsTeam = new SportsTeam();
                            vectorSportsFavoriteItem.at(i).getSportsTeam(alertSportsTeam);
                            if (alertSportsTeam.teamId() == teamId && alertSportsTeam.leagueId() == leagueId) {
                                cb.displayGeneralInfo("Alert already exists");
                                return;
                            }
                        }

                        // If team not found in alert map, we can add alert for this team.
                        for (SportsTeam team : sportsTeams) {
                            if (team.teamId() == teamId && team.leagueId() == leagueId) {
                                final StringBuilder msg = new StringBuilder();
                                msg.append("Attempting to add alert for ").append(team.name()).append(", LeagueId: ").append(leagueId).append(", TeamId: ").append(teamId);
                                cb.displayGeneralInfo(msg.toString());
                                SportsAlertItem sportsAlertItem = new SportsAlertItem(team, new Bool(true));
                                final String teamName = team.name();

                                IUserDataService userDataService = ServiceUtil.getUserDataService();
                                if(userDataService == null) {
                                    return;
                                }
                                SportsAlerts sportsFavorites = new SportsAlerts() {
                                    @Override
                                    public void onResult() {
                                        this.swigTakeOwnership();
                                        super.onResult();
                                        boolean success = this.status() == AsyncStatus.OK;
                                        if (success) {
                                            cb.displaySuccess("Successfully added team alert for team " + teamName);
                                        } else {
                                            cb.displayError(TAG, "Failed to add team alert for team " + teamName);
                                        }
                                    }
                                };
                                sportsFavorites.swigReleaseOwnership();
                                userDataService.addSportsFavoriteItemAsync(sportsAlertItem, sportsFavorites);
                                return;
                            }
                        }
                        cb.displayGeneralInfo("No sports team alerts to add");
                    }
                });
            }
        });
    }

    void addMimosaSportsAlerts(final ServiceManager sm, final MainViewCallback cb) {
        Log.d(TAG, "addSportsAlert() called");

        cb.displayGeneralInfo("Getting sports teams");
        //get the favorited sports teams
        SportsUtil.getAllSportsTeams(sm, new EmmaBiConsumer<Boolean, ArrayList<SportsTeam>>() {
            @Override
            public void accept(Boolean success, final ArrayList<SportsTeam> sportsTeams) {
                if (!success) {
                    cb.displayError(TAG, "Failed to get teams");
                    return;
                }

                if (sportsTeams.size() == 0) {
                    cb.displayGeneralInfo("No Favorite Teams found");
                    return;
                }

                for (SportsTeam team : sportsTeams) {
                    if (team == null || team.isNull()) {
                        continue;
                    }
                    String name = team.nickname();
                    if (name != null) {
                        name = name.toLowerCase();
                    }

                    if (name != null && name.contains("diamondback") || name.contains("braves") || name.contains("yankees") || name.contains("sox")) {
                        SportsAlertItem sportsAlertItem = new SportsAlertItem(team, new Bool(true));
                        final String teamName = team.name();
                        final String teamNickName = team.nickname();

                        IUserDataService userDataService = ServiceUtil.getUserDataService();
                        if(userDataService == null) {
                            return;
                        }
                        SportsAlerts sportsFavorites = new SportsAlerts() {
                            @Override
                            public void onResult() {
                                this.swigTakeOwnership();
                                super.onResult();
                                boolean success = this.status() == AsyncStatus.OK;
                                if (success) {
                                    cb.appendInfo("Successfully added team alert for team " + teamName + " nickname " + teamNickName);
                                } else {
                                    cb.appendInfo("Failed to add team alert for team " + teamName);
                                }
                            }
                        };
                        sportsFavorites.swigReleaseOwnership();
                        userDataService.addSportsFavoriteItemAsync(sportsAlertItem, sportsFavorites);
                    }
                }
                cb.appendInfo("Finished Adding mimosa teams!");
            }
        });
    }

    void removeSportsAlert(final ServiceManager sm, final MainViewCallback cb, int leagueId, int teamId) {
        Log.d(TAG, "removeSportsAlert() called");

        cb.displayGeneralInfo("Getting sports teams");
        SportsUtil.getSportsFavoritesItems(sm, new EmmaBiConsumer<Boolean, VectorSportsFavoriteItem>() {
            @Override
            public void accept(Boolean success, VectorSportsFavoriteItem vectorSportsFavoriteItem) {
                if (!success) {
                    cb.displayError(TAG, "Failed to retrieve team alerts");
                    return;
                }

                if (vectorSportsFavoriteItem.size() == 0) {
                    cb.displayGeneralInfo("No Favorite Team alerts found");
                    return;
                }

                final StringBuilder msg = new StringBuilder();

                for (int i = 0; i < vectorSportsFavoriteItem.size(); i++) {
                    SportsAlertItem item = new SportsAlertItem(vectorSportsFavoriteItem.at(i));
                    SportsTeam team = new SportsTeam();
                    if (item.getSportsTeam(team) != Status.OK) {
                        cb.displayError(TAG, "getSportsTeam failed");
                        return;
                    }
                    if (team.teamId() == teamId && team.leagueId() == leagueId) {
                        msg.append("Attempting to remove alert for ").append(team.name()).append(", LeagueId: ").append(leagueId).append(", TeamId: ").append(teamId);
                        cb.displayGeneralInfo(msg.toString());

                        IUserDataService userDataService = ServiceUtil.getUserDataService();
                        if(userDataService == null) {
                            return;
                        }
                        SportsAlerts sportsFavorites = new SportsAlerts() {
                            @Override
                            public void onResult() {
                                this.swigTakeOwnership();
                                super.onResult();
                                boolean success = this.status() == AsyncStatus.OK;
                                if (success) {
                                    cb.displaySuccess("Successfully removed team alert for team " + team.name());
                                } else {
                                    cb.displayError(TAG, "Failed to remove team alert for team " + team.name());
                                }
                            }
                        };
                        sportsFavorites.swigReleaseOwnership();
                        userDataService.removeSportsFavoriteItemAsync(item, sportsFavorites);
                    }

                }
            }
        });
    }

    void toggleSportsAlert(final ServiceManager sm, final MainViewCallback cb, final Context context) {
        Log.d(TAG, "toggleSportsAlert() called");

        cb.displayGeneralInfo("Getting sports teams...");
        SportsUtil.getSportsFavoritesItems(sm, new EmmaBiConsumer<Boolean, VectorSportsFavoriteItem>() {
            @Override
            public void accept(Boolean success, VectorSportsFavoriteItem vectorSportsFavoriteItem) {
                if (!success) {
                    cb.displayError(TAG, "Failed to retrieve team alerts.");
                    return;
                }

                if (vectorSportsFavoriteItem.size() == 0) {
                    cb.displayGeneralInfo("No Favorite Team alerts found.");
                    return;
                }

                ArrayList<String> itemArrayList = new ArrayList<>();

                for (int i = 0; i < vectorSportsFavoriteItem.size(); i++ ) {
                    SportsAlertItem item = new SportsAlertItem(vectorSportsFavoriteItem.at(i));
                    SportsTeam team = new SportsTeam();

                    if (item.getSportsTeam(team) != Status.OK) {
                        cb.displayError(TAG, "getSportsTeam failed");
                        return;
                    }

                    itemArrayList.add(team.name());
                }

                String [] items = itemArrayList.toArray(new String[itemArrayList.size()]);
                final AlertDialog.Builder builder = new AlertDialog.Builder(context);
                builder.setTitle("Choose team")
                    .setItems(items, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int i) {
                            final StringBuilder msg = new StringBuilder();
                            SportsAlertItem item = new SportsAlertItem(vectorSportsFavoriteItem.at(i));
                            vectorSportsFavoriteItem.status();  // Call to keep vectorSportsFavoriteItem.front() alive.
                            final SportsTeam team = new SportsTeam();
                            item.getSportsTeam(team);

                            IUserDataService userDataService = ServiceUtil.getUserDataService();
                            if(userDataService == null) {
                                return;
                            }
                            SportsAlerts sportsFavorites = new SportsAlerts() {
                                @Override
                                public void onResult() {
                                    this.swigTakeOwnership();
                                    super.onResult();
                                    boolean success = this.status() == AsyncStatus.OK;
                                    if (success) {
                                        cb.displaySuccess("Successfully toggled alert for team " + team.name() + ".");
                                    } else {
                                        cb.displayError(TAG, "Failed to toggle alert for team " + team.name() + ".");
                                    }
                                }
                            };
                            SportsAlertItem toggleItem = new SportsAlertItem(team, new Bool(!item.flashEnabled()));
                            sportsFavorites.swigReleaseOwnership();
                            userDataService.updateSportsFavoriteItemAsync(toggleItem, sportsFavorites);
                        }
                    });

                ((Activity)context).runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        builder.show();
                    }
                });
            }
        });
    }

    static String buildArtistAndSongAlertNotification(LiveChannel channel, ArtistAndSongAlertType alertType){
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("\n Got ArtistAndSongAlert: type = " + alertType.toString());

        if (channel == null || channel.isNull()){
            stringBuilder.append("channel is null");
            return stringBuilder.toString();
        }

        long channelNumber = channel.channelNumber();
        String channelName = channel.name();
        String shortName = channel.shortName();

        Cut cut = new Cut();
        channel.getLookAheadCut(cut);

        if (cut.isNull()){
            stringBuilder.append("cut is null");
            return stringBuilder.toString();
        }

        String songName = cut.title();
        VectorArtist artists = new VectorArtist();
        cut.getArtists(artists);

        if (artists.isNull()){
            stringBuilder.append("artists is null");
            return stringBuilder.toString();
        }

        if (artists.empty()){
            stringBuilder.append("artists are empty");
            return stringBuilder.toString();
        }

        Artist artist = artists.front();

        if (artist.isNull()){
            stringBuilder.append("artist is null");
            return stringBuilder.toString();
        }
        else{
            String artistName = artist.name();
            stringBuilder.append( songName + ", by " + artistName + " is playing on channel " + channelName + "(short name:" + shortName + ", "+ channelNumber + ")\n");
        }

        return stringBuilder.toString();
    }

}
