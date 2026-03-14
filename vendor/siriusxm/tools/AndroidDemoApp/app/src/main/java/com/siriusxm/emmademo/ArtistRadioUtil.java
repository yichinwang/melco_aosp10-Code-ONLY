package com.siriusxm.emmademo;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import androidx.appcompat.app.AlertDialog;

import com.siriusxm.emma.generated.Album;
import com.siriusxm.emma.generated.Artist;
import com.siriusxm.emma.generated.ArtistRadioChannel;
import com.siriusxm.emma.generated.ArtistRadioContent;
import com.siriusxm.emma.generated.ArtistRadioCreationInfo;
import com.siriusxm.emma.generated.ArtistRadioTrack;
import com.siriusxm.emma.generated.FavoriteItem;
import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.VectorArtistRadioChannel;
import com.siriusxm.emmademo.util.EmmaBiConsumer;

import java.util.ArrayList;

public class ArtistRadioUtil {

    private static final String TAG = ArtistRadioUtil.class.getSimpleName();
    // Singleton
    private static ArtistRadioUtil sInstance;


    private ServiceManager mServiceManager;
    private MainViewCallback mMainViewCallback;
    private final Object mLock = new Object();

    public static ArtistRadioUtil getInstance(ServiceManager serviceManager, MainViewCallback cb) {
        if (sInstance == null) {
            sInstance = new ArtistRadioUtil(serviceManager, cb);
        } else {
            sInstance.updateInstance(serviceManager, cb);
        }
        return sInstance;
    }

    private ArtistRadioUtil(ServiceManager serviceManager, MainViewCallback cb) {
        mServiceManager = serviceManager;
        mMainViewCallback = cb;
    }

    private void updateInstance(ServiceManager serviceManager, MainViewCallback cb) {
        mServiceManager = serviceManager;
        mMainViewCallback = cb;
    }

    public void getArtistRadioStations(final EmmaBiConsumer<Boolean, ArtistRadioContent> cb) {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            mMainViewCallback.displayError(TAG, "getArtistRadioStations -- UserDataService is null");
            return;
        }

        ArtistRadioContent artistRadioContent = new ArtistRadioContent() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();

                boolean status = this.status() == AsyncStatus.OK;
                if (!status) {
                    mMainViewCallback.displayError(TAG, "Failed to get Artist Radio Channel list");
                    //update dialog and dismiss, or just update text
                }

                mMainViewCallback.appendInfo("Got Artist Radio Channels");
                cb.accept(status, this);
                //dismiss dialog
            }
        };

        artistRadioContent.swigReleaseOwnership();
        userDataService.getArtistRadioChannelListAsync(artistRadioContent);
        mMainViewCallback.displayGeneralInfo("Getting Artist Radio Channels ... ");
    }

    public void createArtistRadioStationsDialog(final Context context, final EmmaBiConsumer<Integer, VectorArtistRadioChannel> nextAction) {

        EmmaBiConsumer<Boolean, ArtistRadioContent> createDialogConsumer = new EmmaBiConsumer<Boolean, ArtistRadioContent>() {
            @Override
            public void accept(Boolean success, ArtistRadioContent artistRadioContent) {
                if (!success) {
                    mMainViewCallback.displayError(TAG, "Failed to get ArtistRadioContent");
                    return;
                }

                final VectorArtistRadioChannel vectorArtistRadioChannel = new VectorArtistRadioChannel();
                if (artistRadioContent.getArtistRadioChannels(vectorArtistRadioChannel) != Status.OK) {
                    mMainViewCallback.displayError(TAG, "Failed to get ArtistRadioChannels from ArtistRadioContent");
                    return;
                }

                if (vectorArtistRadioChannel.size() == 0) {
                    mMainViewCallback.displaySuccess("Successfully called getArtistRadioChannels, but there were none.");
                    return;
                }

                ArrayList<String> itemArrayList = new ArrayList<>();
                for (int i = 0; i < vectorArtistRadioChannel.size(); i++ ) {
                    ArtistRadioChannel artistRadioChannel = vectorArtistRadioChannel.at(i);
                    itemArrayList.add(artistRadioChannel.getName());
                }

                String [] items = itemArrayList.toArray(new String[itemArrayList.size()]);

                final AlertDialog.Builder builder = new AlertDialog.Builder(context);
                builder.setTitle("Choose ArtistRadioChannel")
                        .setItems(items, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int item) {
                                nextAction.accept(item, vectorArtistRadioChannel);
                                vectorArtistRadioChannel.status();
                            }
                        });

                ((Activity)context).runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        builder.show();
                    }
                });
            }
        };

        getArtistRadioStations(createDialogConsumer);
    }

    public void createArtistRadioStation(final ArtistRadioCreationInfo artistRadioCreationInfo) {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            mMainViewCallback.displayError(TAG, "createArtistRadioStation -- UserDataService is null");
            return;
        }

        ArtistRadioChannel artistRadioChannel = new ArtistRadioChannel() {
            @Override
            public void onResult() {
                this.swigTakeOwnership();
                super.onResult();

                boolean status = (this.status() == AsyncStatus.OK) ? true : false;
                if (!status) {
                    mMainViewCallback.displayError(TAG, "Failed to create Artist Radio Channel");
                    //update dialog and dismiss, or just update text
                    return;
                }

                mMainViewCallback.displaySuccess("Successfully created Artist Radio: " + getData(this));
                //dismiss dialog
            }
        };

        artistRadioChannel.swigReleaseOwnership();
        userDataService.createArtistRadioChannel(artistRadioCreationInfo, artistRadioChannel);
        //show dialog
        mMainViewCallback.displayGeneralInfo("Creating Artist Radio Channel based on " + getData(artistRadioCreationInfo));

    }

    public void printArtistRadioChannels(final ArtistRadioContent artistRadioContent) {
        final VectorArtistRadioChannel vectorArtistRadioChannel = new VectorArtistRadioChannel();
        if (artistRadioContent.getArtistRadioChannels(vectorArtistRadioChannel) != Status.OK) {
            mMainViewCallback.displayError(TAG, "Failed to get ArtistRadioChannels from ArtistRadioContent");
            return;
        }

        StringBuilder msg = new StringBuilder("Artist Radio Channels\n");
        for (int i = 0; i < vectorArtistRadioChannel.size(); i++) {
            msg.append(getData(vectorArtistRadioChannel.at(i)))
                    .append("\n");
        }

        mMainViewCallback.displaySuccess(msg.toString());
    }

    public static String getData(final ArtistRadioCreationInfo artistRadioCreationInfo) {
        StringBuilder data = new StringBuilder();
        data.append("Name: ")
                .append(artistRadioCreationInfo.getName())
                .append("\nGuid: ")
                .append(artistRadioCreationInfo.getGUID());
        return data.toString();
    }

    public static String getData(final ArtistRadioChannel artistRadioChannel) {
        StringBuilder data = new StringBuilder();
        data.append("Name: ")
                .append(artistRadioChannel.getName().toString())
                .append("\nGuid: ")
                .append(artistRadioChannel.getGUID().toString());
        return data.toString();
    }

    public static void isFavorite(final  ArtistRadioChannel artistRadioChannel, MainViewCallback cb){
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            cb.displayError(TAG, "createArtistRadioStation -- UserDataService is null");
            return;
        }
        cb.displaySuccess("checking if artist is favorite...");
        FavoriteItem favItem = new FavoriteItem(artistRadioChannel);
        FavoriteItem favItemOut = new FavoriteItem(){
            @Override
            public void onResult(){
                this.swigTakeOwnership();
                if(this.status()==AsyncStatus.OK) {
                    StringBuilder data = new StringBuilder();
                    data.append("Name: ")
                            .append(artistRadioChannel.getName().toString())
                            .append("\nGuid: ")
                            .append(artistRadioChannel.getGUID().toString())
                            .append("\nisFavorite: ");
                    if (!this.isNull()) {
                        data.append(true).append("\n");
                    } else {
                        data.append(false).append("\n");
                    }
                    cb.displaySuccess(data.toString());
                }
                cb.displayError(TAG,"\nasync status error\n");
            }
        };
        userDataService.isFavoriteAsync(favItem,favItemOut);
    }

    public static String getData(final ArtistRadioTrack artistRadioTrack) {
        StringBuilder data = new StringBuilder();
        data.append("Track Name: ")
                .append(artistRadioTrack.getName().toString())
                .append("\nAffinity: ")
                .append(artistRadioTrack.getAffinity().get().toString())
                .append("\nChannel GUID: ")
                .append(artistRadioTrack.getChannelGUID().toString());

        Album album = new Album();
        Status albumStatus = artistRadioTrack.getAlbum(album);
        if (albumStatus == Status.OK) {
            //append album info
            data.append("\nAlbum Title: ")
                    .append(album.title().toString());
        }

        Artist artist = new Artist();
        Status artistStatus = artistRadioTrack.getArtist(artist);
        if (artistStatus == Status.OK) {
            //append artist info
            data.append("\nArtist Name: ")
                    .append(artist.name());
        }

        return data.toString();
    }

    public static String getAffinityAsString(ArtistRadioTrack.AffinityType affinity) {
        if (affinity == ArtistRadioTrack.AffinityType.LIKE) {
            return "LIKE";
        } else if (affinity == ArtistRadioTrack.AffinityType.DISLIKE) {
            return "DISLIKE";
        } else {
            return "NEUTRAL";
        }
    }
}
