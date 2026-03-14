package com.siriusxm.emmademo;

import android.util.Log;

import com.siriusxm.emma.generated.ArtistRadioChannel;
import com.siriusxm.emma.generated.Episode;
import com.siriusxm.emma.generated.IAudioPlayerService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.IVehicleInfo;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.MediaController;
import com.siriusxm.emma.generated.NowPlayingArtistRadioInformation;
import com.siriusxm.emma.generated.NowPlayingEpisodeInformation;
import com.siriusxm.emma.generated.NowPlayingInformationType;
import com.siriusxm.emma.generated.NowPlayingLiveChannelInformation;
import com.siriusxm.emma.generated.NowPlayingSportsChannelInformation;
import com.siriusxm.emma.generated.Presets;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.Show;
import com.siriusxm.emma.generated.SportsEvent;
import com.siriusxm.emma.generated.SportsTeam;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StringType;
import com.siriusxm.emma.generated.VectorArtistRadioChannel;
import com.siriusxm.emma.generated.VectorLiveChannel;
import com.siriusxm.emma.generated.VectorStringType;
import com.siriusxm.emma.generated.IVehicleInfo.PresetInfo;

import java.lang.ref.WeakReference;

public class PresetsUtil {

    private static final String TAG = PresetsUtil.class.getSimpleName();

    static void printPresets(ServiceManager serviceManager, MainViewCallback cb) {
        Presets presets = new Presets();

        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if (!userDataService.getPresets(presets).isSuccessful()) {
            cb.displayError(TAG, "Failed to get the presets");
            return;
        }

        String text = getPresetsResultString(presets);
        cb.displaySuccess(text);
        Log.d(TAG, "Presets Count: " + presets.count());
    }

    static Results getPresets(ServiceManager serviceManager, MainViewCallback cb) {
        Presets presets = new Presets();

        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if (userDataService == null || !userDataService.getPresets(presets).isSuccessful()) {
            cb.displayError(TAG, "Failed to get the presets");
            return null;
        }

        Results res = new Results();
        VectorStringType keys = presets.getKeys();
        String[] data = new String[(int)keys.size()];
        StringType[] keyData = new StringType[(int)keys.size()];

        for (int i = 0; i < keys.size(); i++) {
            keyData[i] = keys.at(i);
            Presets.Preset preset = presets.getType(keys.at(i)).get();
            if (preset == Presets.Preset.LiveChannel) {
                LiveChannel channel = new LiveChannel();
                if (presets.getLiveChannel(keys.at(i), channel) != Status.OK) {
                    data[i] = keyData[i].get() + " " + "BAD VALUE";
                    continue;
                }
                data[i] = keyData[i].get() + " " + channel.name();
            } else if (preset == Presets.Preset.Show) {
                Show show = new Show();
                if (presets.getShow(keys.at(i), show) != Status.OK) {
                    data[i] = keyData[i].get() + " " + "BAD VALUE";
                    continue;
                }
                data[i] = keyData[i].get() + " " + show.longTitle();
            } else if (preset == Presets.Preset.SportsTeam) {
                SportsTeam team = new SportsTeam();
                if (presets.getSportsTeam(keys.at(i), team) != Status.OK) {
                    data[i] = keyData[i].get() + " " + "BAD VALUE";
                    continue;
                }
                data[i] = keyData[i].get() + " " + team.name();
            } else if (preset == Presets.Preset.ArtistRadioChannel) {
                ArtistRadioChannel artistRadioChannel = new ArtistRadioChannel();
                if (presets.getArtistRadioChannel(keys.at(i), artistRadioChannel) != Status.OK) {
                    data[i] = keyData[i].get() + " " + "BAD VALUE";
                    continue;
                }
                data[i] = keyData[i].get() + " " + artistRadioChannel.getName();
            } else {
                data[i] = keyData[i].get() + " " + "BAD VALUE";
            }

        }
        res.data = data;
        res.key = keyData;
        res.presets = presets;
        return res;
    }

    static class Results {
        public String[] data;
        public StringType[] key;
        public Presets presets;
    }

    static String getPresetData(ServiceManager serviceManager, MainViewCallback cb, String strId) {
        String result = "";
        Presets presets = new Presets();

        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if (userDataService == null || !userDataService.getPresets(presets).isSuccessful()) {
            cb.displayError(TAG, "Failed to get the presets");
            return result;
        }

        StringType key = new StringType(strId);
        Presets.Preset preset = presets.getType(key).get();
        if (preset == Presets.Preset.LiveChannel) {
            LiveChannel channel = new LiveChannel();
            if (presets.getLiveChannel(key, channel) == Status.OK) {
                result = channel.name();
            }
        } else if (preset == Presets.Preset.Show) {
            Show show = new Show();
            if (presets.getShow(key, show) == Status.OK) {
                result = show.longTitle();
            }
        } else if (preset == Presets.Preset.SportsTeam) {
            SportsTeam team = new SportsTeam();
            if (presets.getSportsTeam(key, team) == Status.OK) {
                result = team.name();
            }
        } else if (preset == Presets.Preset.ArtistRadioChannel) {
            ArtistRadioChannel artistRadioChannel = new ArtistRadioChannel();
            if (presets.getArtistRadioChannel(key, artistRadioChannel) == Status.OK) {
                result = artistRadioChannel.getName();
            }
        }

        return result;
    }

    static void setPreset(final ServiceManager serviceManager, final MainViewCallback cb, String id) {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            cb.displayError(TAG, "Could not get next free preset id");
            return;
        }
        final IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService();
        if(audioPlayerService == null) {
            cb.displayError(TAG, "Could not get next free preset id");
            return;
        }

        NowPlayingInformationType nowPlayingInformationType = new NowPlayingInformationType();
        audioPlayerService.nowPlayingInformationType(nowPlayingInformationType);

        StringType strId = new StringType(id);

        if(nowPlayingInformationType.get() == MediaController.NowPlayingInformation.LiveChannel) {
            Log.d(TAG,"Presetting a Live Channel");
            NowPlayingLiveChannelInformation nowPlayingLiveChannelInformation = new NowPlayingLiveChannelInformation();
            if (!audioPlayerService.getNowPlayingLiveChannelInformation(nowPlayingLiveChannelInformation).isSuccessful()) {
                cb.displayError(TAG, "Failed to get the NowPlayingChannelInformation");
                return;
            }

            LiveChannel presetChannel = new LiveChannel();
            if (nowPlayingLiveChannelInformation.getChannel(presetChannel) != Status.OK) {
                cb.displayError(TAG, "Failed to get the PresetChannel from nowPlayingChannelInformation");
                return;
            }

            if (!presetChannel.isNull()) {
                if (presetChannel.isInPresets()) {
                    Log.d(TAG, "Currently playing channel/program is already presetted");
                    cb.displaySuccess("Currently playing channel/program is already presetted");
                    return;
                }

                if (userDataService.setPreset(strId, presetChannel).isSuccessful()) {
                    Log.d(TAG, "Added Live Channel to Preset Set");
                    cb.displaySuccess("Added Live Channel to Preset");
                } else {
                    cb.displayError(TAG, "Cannot set the LiveChannel as preset");
                }
            } else {
                cb.displayError(TAG, "LiveChannel is null and cannot set the LiveChannel as preset");
            }
        } else if (nowPlayingInformationType.get() == MediaController.NowPlayingInformation.AudioEpisode) {
            Log.d(TAG, "Presetting a Show");

            NowPlayingEpisodeInformation nowPlayingEpisodeInformation = new NowPlayingEpisodeInformation();
            if (!audioPlayerService.getNowPlayingEpisodeInformation(nowPlayingEpisodeInformation).isSuccessful()) {
                cb.displayError(TAG, "Failed to get the NowPlayingChannelInformation");
                return;
            }

            Episode nowPlayingEpisode = new Episode();
            if (nowPlayingEpisodeInformation.getEpisode(nowPlayingEpisode) != Status.OK) {
                cb.displayError(TAG, "Now Playing Episode is null");
                return;
            }

            Log.d(TAG, "Now Playing Episode is not null");
            Show nowPlayingShow = new Show();
            if (nowPlayingEpisode.getShow(nowPlayingShow) != Status.OK) {
                cb.displayError(TAG, "Now Playing show is null");
                return;
            }

            if (!nowPlayingShow.isNull()) {
                if (nowPlayingShow.isInPresets()) {
                    Log.d(TAG, "Currently playing show is already presetted");
                    cb.displaySuccess("Currently playing show is already presetted");
                    return;
                }

                if (userDataService.setPreset(strId, nowPlayingShow).isSuccessful()) {
                    Log.d(TAG, "Added Shows to Preset Set");
                    cb.displaySuccess("Added Shows to Preset Set");
                } else {
                    cb.displayError(TAG, "Cannot set Show as preset");
                }
            } else {
                cb.displayError(TAG, "Retrived show is null and Cannot set Show as preset");
            }
        } else if (nowPlayingInformationType.get() == MediaController.NowPlayingInformation.SportsChannel) {
            NowPlayingSportsChannelInformation nowPlayingSportsChannelInformation = new NowPlayingSportsChannelInformation();
            if (audioPlayerService.getNowPlayingSportsChannelInformation(nowPlayingSportsChannelInformation).isSuccessful()) {
                final SportsEvent sportsEvent = new SportsEvent();
                if (nowPlayingSportsChannelInformation.getSportsEvent(sportsEvent) == Status.OK) {
                    //get home team, then get away team, then create dialog to allow for setting as preset
                    cb.displayPresetSportsDialog(sportsEvent);
                }
            }
        } else if (nowPlayingInformationType.get() == MediaController.NowPlayingInformation.ArtistRadioChannel) {
            NowPlayingArtistRadioInformation nowPlayingArtistRadioInformation = new NowPlayingArtistRadioInformation();
            if (!audioPlayerService.getNowPlayingArtistRadioInformation(nowPlayingArtistRadioInformation).isSuccessful()) {
                cb.displayError(TAG, "Failed to get the nowPlayingArtistRadioInformation");
                return;
            }

            ArtistRadioChannel presetArtistRadioChannel = new ArtistRadioChannel();
            if (nowPlayingArtistRadioInformation.getArtistRadioChannel(presetArtistRadioChannel) != Status.OK) {
                cb.displayError(TAG, "Failed to get the presetArtistRadioChannel from nowPlayingArtistRadioInformation");
                return;
            }

            if (!presetArtistRadioChannel.isNull()) {
                if (presetArtistRadioChannel.isInPresets()) {
                    Log.d(TAG, "Currently playing ArtistRadioChannel is already presetted");
                    cb.displaySuccess("Currently playing ArtistRadioChannel is already presetted");
                    return;
                }

                if (userDataService.setPreset(strId, presetArtistRadioChannel).isSuccessful()) {
                    Log.d(TAG, "Added Artist Radio Channel to Preset Set");
                    cb.displaySuccess("Added Artist Radio Channel to Preset");
                } else {
                    cb.displayError(TAG, "Cannot set the artistRadioChannel as preset");
                }
            } else {
                cb.displayError(TAG, "Retrived ArtistRadioChannel is null and Cannot set ArtistRadioChannel as preset");
            }
        }
    }

    static void removePreset(ServiceManager serviceManager, MainViewCallback cb, String id) {
        Presets presets = new Presets();
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if (userDataService == null || !userDataService.getPresets(presets).isSuccessful()) {
            cb.displayError(TAG, "Failed to get the presets");
            return;
        }

        if (presets.count() == 0) {
            cb.displaySuccess("Preset list is empty");
            return;
        }

        StringBuilder strResult = new StringBuilder();
        StringType key = new StringType(id);

        if (userDataService.removePreset(key).isSuccessful()) {
            String str = "Removed the preset(" + key.get() + ")";
            Log.d(TAG, str);
            strResult.append(str).append("\n");
        } else {
            String str = "Failed to remove the preset(" + key.get() + ")";
            Log.d(TAG, str);
            strResult.append(str).append("\n");
        }

        cb.displaySuccess(strResult.toString());
    }

    static void presetSportsTeam(ServiceManager serviceManager, SportsTeam sportsTeam, MainViewCallback cb, String id) {
        IUserDataService userDataService = ServiceUtil.getUserDataService();
        if(userDataService == null) {
            cb.displayError(TAG, "Could not get presets");
            return;
        }

        Log.d(TAG,"Team Details: " + sportsTeam.name());
        StringType strId = new StringType(id);

        if (!sportsTeam.isNull()) {
            if (sportsTeam.isInPresets()) {
                Log.d(TAG, "Currently playing SportsTeam is already presetted");
                cb.displaySuccess("Currently playing SportsTeam is already presetted");
                return;
            }

            if (!userDataService.setPreset(strId, sportsTeam).isSuccessful()) {
                cb.displayError(TAG, "Couldn't add sports team preset");
                return;
            }
            cb.displaySuccess("Added the sports team as preset " + id);
        } else {
            cb.displayError(TAG, "Retrived SportsTeam is null and Cannot set SportsTeam as preset");
        }
    }

    private static String getPresetsResultString(Presets presets) {
        StringBuilder strResult = new StringBuilder();

        strResult.append("Printing Presets \n");
        if (presets.count() == 0) {
            strResult.append("Empty Preset List");
        } else {
            VectorStringType keys = presets.getKeys();
            for (int i = 0; i < keys.size(); i++) {
                StringType key = keys.at(i);
                Presets.Preset presetType = presets.getType(key).get();
                if (presetType == Presets.Preset.LiveChannel) {
                    // get LiveChannel
                    LiveChannel channel = new LiveChannel();
                    if (presets.getLiveChannel(key, channel) != Status.OK || channel.isNull()) {
                        continue;
                    }
                    String str = "Key: " + key.get() + ", LiveChannelNumber: " + channel.channelNumber();
                    Log.d(TAG, str);
                    strResult.append(str).append("\n");
                } else if (presetType == Presets.Preset.Show) {
                    // get Shows
                    Show show = new Show();
                    if (presets.getShow(key, show) != Status.OK || show.isNull()) {
                        continue;
                    }
                    String str = "Key: " + key.get() + ", ShowTitle: " + show.mediumTitle() + ", Guid: " + show.showGUID();
                    Log.d(TAG, str);
                    strResult.append(str).append("\n");
                } else if (presetType == Presets.Preset.SportsTeam) {
                    SportsTeam sportsTeam = new SportsTeam();
                    if (presets.getSportsTeam(key, sportsTeam) != Status.OK || sportsTeam.isNull()) {
                        continue;
                    }
                    String str = "Key: " + key.get() + ", SportsTeamName: " + sportsTeam.name() + ", TeamGui: " + sportsTeam.teamGuid();
                    Log.d(TAG, str);
                    strResult.append(str).append("\n");
                } else if (presetType == Presets.Preset.ArtistRadioChannel) {
                    ArtistRadioChannel artistRadioChannel = new ArtistRadioChannel();
                    if (presets.getArtistRadioChannel(key, artistRadioChannel) != Status.OK || artistRadioChannel.isNull()) {
                        continue;
                    }
                    String str = "Key: " + key.get() + ", artistRadioChannel: " + ArtistRadioUtil.getData(artistRadioChannel);
                    Log.d(TAG, str);
                    strResult.append(str).append("\n");
                } else {
                    Log.e(TAG, "Unknown Preset Type: " + presetType);
                    strResult.append("Unknown Preset Type: ").append(presetType).append("\n");
                }
            }
        }
        return strResult.toString();
    }
}
