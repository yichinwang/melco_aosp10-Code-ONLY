///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    MediaInfo.java
/// @brief   MediaInfo.
/// @details MediaInfo
/// @version 1.0
/// @author  yinyn
/// @date    2019-03-19
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                        NAME                  DESCRIPTION
/// 2019-03-19                  yinyn                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.adapter;

public class MediaInfo {
    String source;
    String song;
    String artist;
    String album;
    byte[] albumArt;
    String songId;
    int duration;
    int playlistNum;
    int mode;

    /**
     * get source.
     * @return the source
     */
    public String getSource() {
        return source;
    }

    /**
     * set source.
     * @param source the source to set
     */
    public void setSource(String source) {
        this.source = source;
    }

    /**
     * return song.
     * @return the song
     */
    public String getSong() {
        return song;
    }

    /**
     * set song.
     * @param song the song to set
     */
    public void setSong(String song) {
        this.song = song;
    }

    /**
     * get artist.
     * @return the artist
     */
    public String getArtist() {
        return artist;
    }

    /**
     * set artist.
     * @param artist the artist to set
     */
    public void setArtist(String artist) {
        this.artist = artist;
    }

    /**
     * get album.
     * @return the album
     */
    public String getAlbum() {
        return album;
    }

    /**
     * set album.
     * @param album the album to set
     */
    public void setAlbum(String album) {
        this.album = album;
    }

    /**
     * get albumart.
     * @return the albumArt
     */
    public byte[] getAlbumArt() {
        return albumArt;
    }

    /**
     * set albumart.
     * @param albumArt the albumArt to set
     */
    public void setAlbumArt(byte[] albumArt) {
        this.albumArt = albumArt;
    }

    /**
     * get song id.
     * @return the songId
     */
    public String getSongId() {
        return songId;
    }

    /**
     * set song id.
     * @param songId the songId to set
     */
    public void setSongId(String songId) {
        this.songId = songId;
    }

    /**
     * return duration.
     * @return the duration
     */
    public int getDuration() {
        return duration;
    }

    /**
     * set duration.
     * @param duration the duration to set
     */
    public void setDuration(int duration) {
        this.duration = duration;
    }

    /**
     * return playlistNum.
     * @return the playlistNum
     */
    public int getPlaylistNum() {
        return playlistNum;
    }

    /**
     * set playlistNum.
     * @param playlistNum the playlistNum to set
     */
    public void setPlaylistNum(int playlistNum) {
        this.playlistNum = playlistNum;
    }

    /**
     * return mode.
     * @return the mode
     */
    public int getMode() {
        return mode;
    }

    /**
     * set mode.
     * @param mode the mode to set
     */
    public void setMode(int mode) {
        this.mode = mode;
    }
}