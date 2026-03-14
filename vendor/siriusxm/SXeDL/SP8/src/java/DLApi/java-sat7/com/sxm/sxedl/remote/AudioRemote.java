/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class AudioRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.Audio {
    public AudioRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError amtGetActiveMode(com.sxm.sxedl.Audio.AMTGetActiveModeOut output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/amtGetActiveMode", input, output, com.sxm.sxedl.Audio.AMTGetActiveModeOut.class));
    }
    @Override
    public com.sxm.sxedl.Audio.CsReqStatusCode cs(com.sxm.sxedl.Audio.CsOpReq input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.CsReqStatusCode.fromValue(doPost("audio/cs", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError csExtractCurTrackMetaInfo(com.sxm.sxedl.Audio.CsCurTrackMetaInfo output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/csExtractCurTrackMetaInfo", input, output, com.sxm.sxedl.Audio.CsCurTrackMetaInfo.class));
    }
    @Override
    public com.sxm.sxedl.Audio.CsReqStatusCode csGetOverrides(com.sxm.sxedl.Audio.Overrides output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.CsReqStatusCode.fromValue(doGet("audio/csGetOverrides", input, output, com.sxm.sxedl.Audio.Overrides.class));
    }
    @Override
    public com.sxm.sxedl.Audio.CsReqStatusCode csSetOverrides(com.sxm.sxedl.Audio.Overrides input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.CsReqStatusCode.fromValue(doPost("audio/csSetOverrides", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.CsReqStatusCode csStartAllChanScan(com.sxm.sxedl.Audio.CsStartAll input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.CsReqStatusCode.fromValue(doPost("audio/csStartAllChanScan", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.CsReqStatusCode csStartCategoryScan(com.sxm.sxedl.Audio.CsStartCategory input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.CsReqStatusCode.fromValue(doPost("audio/csStartCategoryScan", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.CsReqStatusCode csStartChannelListScan(com.sxm.sxedl.Audio.CsStartChannelList input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.CsReqStatusCode.fromValue(doPost("audio/csStartChannelListScan", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError disableDiagSignalStatus() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doPost("audio/disableDiagSignalStatus", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError disableTuneStart(com.sxm.sxedl.Audio.DisableTuneStartIn input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doPost("audio/disableTuneStart", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError enableDiagSignalStatus() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doPost("audio/enableDiagSignalStatus", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError enableTuneStart(com.sxm.sxedl.Audio.EnableTuneStartIn input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doPost("audio/enableTuneStart", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError extractCategory(com.sxm.sxedl.Audio.ExtractCategoryIn input, com.sxm.sxedl.Audio.AudioCategoryObject output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/extractCategory", input, output, com.sxm.sxedl.Audio.AudioCategoryObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError extractCategoryList(com.sxm.sxedl.Audio.ExtractCategoryListIn input, com.sxm.sxedl.Audio.CategoryList output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/extractCategoryList", input, output, com.sxm.sxedl.Audio.CategoryList.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError extractChannel(com.sxm.sxedl.Audio.ExtractContentIn input, com.sxm.sxedl.Audio.AudioChannelObject output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/extractChannel", input, output, com.sxm.sxedl.Audio.AudioChannelObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError extractChannelBrowse(com.sxm.sxedl.Audio.ExtractChannelBrowseIn input, com.sxm.sxedl.Audio.AudioContentObject output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/extractChannelBrowse", input, output, com.sxm.sxedl.Audio.AudioContentObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError extractChannelIdList(com.sxm.sxedl.Audio.ExtractChannelListIn input, com.sxm.sxedl.Audio.ChannelIdList output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/extractChannelIdList", input, output, com.sxm.sxedl.Audio.ChannelIdList.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError extractChannelIdNameList(com.sxm.sxedl.Audio.ExtractChannelListIn input, com.sxm.sxedl.Audio.ChannelIdList output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/extractChannelIdNameList", input, output, com.sxm.sxedl.Audio.ChannelIdList.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError extractChannelList(com.sxm.sxedl.Audio.ExtractChannelListIn input, com.sxm.sxedl.Audio.ChannelList output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/extractChannelList", input, output, com.sxm.sxedl.Audio.ChannelList.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError extractContent(com.sxm.sxedl.Audio.ExtractContentIn input, com.sxm.sxedl.Audio.AudioContentObject output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/extractContent", input, output, com.sxm.sxedl.Audio.AudioContentObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError extractCurPlaybackMetaInfo(com.sxm.sxedl.Audio.CurPlaybackMetaInfo output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/extractCurPlaybackMetaInfo", input, output, com.sxm.sxedl.Audio.CurPlaybackMetaInfo.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError extractCurPlaybackProgressInfo(com.sxm.sxedl.Audio.CurPlaybackProgressInfo output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/extractCurPlaybackProgressInfo", input, output, com.sxm.sxedl.Audio.CurPlaybackProgressInfo.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError extractDisplay(com.sxm.sxedl.Audio.Display output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/extractDisplay", input, output, com.sxm.sxedl.Audio.Display.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError extractErrno(com.sxm.sxedl.Audio.AudioErrno output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/extractErrno", input, output, com.sxm.sxedl.Audio.AudioErrno.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError extractEvent(com.sxm.sxedl.Audio.Event output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/extractEvent", input, output, com.sxm.sxedl.Audio.Event.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError extractGameList(com.sxm.sxedl.Audio.GameListIn input, com.sxm.sxedl.Audio.GameListOut output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/extractGameList", input, output, com.sxm.sxedl.Audio.GameListOut.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError extractLeagueInfoList(com.sxm.sxedl.Audio.LeagueInfoList output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/extractLeagueInfoList", input, output, com.sxm.sxedl.Audio.LeagueInfoList.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError extractLeagueList(com.sxm.sxedl.Audio.LeagueListOut output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/extractLeagueList", input, output, com.sxm.sxedl.Audio.LeagueListOut.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError extractLink(com.sxm.sxedl.Audio.Link output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/extractLink", input, output, com.sxm.sxedl.Audio.Link.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError extractPackage(com.sxm.sxedl.Audio.Package output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/extractPackage", input, output, com.sxm.sxedl.Audio.Package.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError extractRadio(com.sxm.sxedl.Audio.Radio output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/extractRadio", input, output, com.sxm.sxedl.Audio.Radio.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError extractRadioAll(com.sxm.sxedl.Audio.AudioRadioAllObject output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/extractRadioAll", input, output, com.sxm.sxedl.Audio.AudioRadioAllObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError extractSid(com.sxm.sxedl.Audio.AudioSidExtractResult output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/extractSid", input, output, com.sxm.sxedl.Audio.AudioSidExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError extractSignal(com.sxm.sxedl.Audio.Signal output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/extractSignal", input, output, com.sxm.sxedl.Audio.Signal.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError extractSubscription(com.sxm.sxedl.Audio.Subscription output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/extractSubscription", input, output, com.sxm.sxedl.Audio.Subscription.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError extractTeamInfo(com.sxm.sxedl.Audio.TeamInfoIn input, com.sxm.sxedl.Audio.Team output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/extractTeamInfo", input, output, com.sxm.sxedl.Audio.Team.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError extractTeamList(com.sxm.sxedl.Audio.TeamInfoListIn input, com.sxm.sxedl.Audio.TeamInfoListOut output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/extractTeamList", input, output, com.sxm.sxedl.Audio.TeamInfoListOut.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError extractTime(com.sxm.sxedl.Audio.Time output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/extractTime", input, output, com.sxm.sxedl.Audio.Time.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError getLock(com.sxm.sxedl.Audio.AudioLockObject output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/getLock", input, output, com.sxm.sxedl.Audio.AudioLockObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError getSound(com.sxm.sxedl.Audio.AudioSoundObject output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/getSound", input, output, com.sxm.sxedl.Audio.AudioSoundObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError gzConfigure(com.sxm.sxedl.Audio.ConfigureParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doPost("audio/gzConfigure", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError igsGetGraphic(com.sxm.sxedl.Audio.IgsIn input, com.sxm.sxedl.Audio.IgsImage output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/igsGetGraphic", input, output, com.sxm.sxedl.Audio.IgsImage.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError igsGetGraphicByRef(com.sxm.sxedl.Audio.IgsImageId input, com.sxm.sxedl.Audio.IgsImage output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/igsGetGraphicByRef", input, output, com.sxm.sxedl.Audio.IgsImage.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError igsStatus(com.sxm.sxedl.Audio.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/igsStatus", input, output, com.sxm.sxedl.Audio.Status.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError igsVersion(com.sxm.sxedl.Audio.DataBaseVersion output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/igsVersion", input, output, com.sxm.sxedl.Audio.DataBaseVersion.class));
    }
    @Override
    public com.sxm.sxedl.Audio.IrOpOutCode ir(com.sxm.sxedl.Audio.IrOpReq input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.IrOpOutCode.fromValue(doPost("audio/ir", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError irExtractChannel(com.sxm.sxedl.Audio.IrCurChannelInfo output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/irExtractChannel", input, output, com.sxm.sxedl.Audio.IrCurChannelInfo.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError irExtractCurIrBufferInfo(com.sxm.sxedl.Audio.ReplayInfo output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/irExtractCurIrBufferInfo", input, output, com.sxm.sxedl.Audio.ReplayInfo.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError irExtractIrList(com.sxm.sxedl.Audio.IrExtractListIn input, com.sxm.sxedl.Audio.IrExtractListOut output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/irExtractIrList", input, output, com.sxm.sxedl.Audio.IrExtractListOut.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError leagueVersion(com.sxm.sxedl.Audio.LeagueVersion output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/leagueVersion", input, output, com.sxm.sxedl.Audio.LeagueVersion.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError pixExtractImage(com.sxm.sxedl.Audio.PixIn input, com.sxm.sxedl.Audio.PixImage output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/pixExtractImage", input, output, com.sxm.sxedl.Audio.PixImage.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError pixStatus(com.sxm.sxedl.Audio.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/pixStatus", input, output, com.sxm.sxedl.Audio.Status.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError pixVersion(com.sxm.sxedl.Audio.DataBaseVersion output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/pixVersion", input, output, com.sxm.sxedl.Audio.DataBaseVersion.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError presetVersion(com.sxm.sxedl.Audio.PresetVersion output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/presetVersion", input, output, com.sxm.sxedl.Audio.PresetVersion.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError presets(com.sxm.sxedl.Audio.Presets output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/presets", input, output, com.sxm.sxedl.Audio.Presets.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError sdkVersion(com.sxm.sxedl.Audio.SxeVerNum output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/sdkVersion", input, output, com.sxm.sxedl.Audio.SxeVerNum.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError seekAppCallbackEnable(com.sxm.sxedl.Audio.SeekMonCbParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doPost("audio/seekAppCallbackEnable", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError seekDefine(com.sxm.sxedl.Audio.SeekMonDefParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doPost("audio/seekDefine", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError seekExtractMatch(com.sxm.sxedl.Audio.ParamId input, com.sxm.sxedl.Audio.SeekMonMatch output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/seekExtractMatch", input, output, com.sxm.sxedl.Audio.SeekMonMatch.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError seekExtractMatchList(com.sxm.sxedl.Audio.SeekMonMatchList output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/seekExtractMatchList", input, output, com.sxm.sxedl.Audio.SeekMonMatchList.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError seekUndefine(com.sxm.sxedl.Audio.SeekMonUnDefParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doPost("audio/seekUndefine", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError seekUndefineAll() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doPost("audio/seekUndefineAll", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError setCategory(com.sxm.sxedl.Audio.AudioSetCategoryParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doPost("audio/setCategory", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError setLock(com.sxm.sxedl.Audio.AudioLockObject input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doPost("audio/setLock", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError setSmartFavorite(com.sxm.sxedl.Audio.SetSmartFavoriteIn input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doPost("audio/setSmartFavorite", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError setSound(com.sxm.sxedl.Audio.AudioSoundObject input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doPost("audio/setSound", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError setUtcOffset(com.sxm.sxedl.Audio.UtcOffset input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doPost("audio/setUtcOffset", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SfReqStatusCode sf(com.sxm.sxedl.Audio.SfOpReq input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.SfReqStatusCode.fromValue(doPost("audio/sf", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError sfCleanUpEventList(com.sxm.sxedl.Audio.SfCleanUpEventListIn input, com.sxm.sxedl.Audio.SfNumOfEvents output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Audio.SXMError.fromValue(doPost("audio/sfCleanUpEventList", input, output, com.sxm.sxedl.Audio.SfNumOfEvents.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SfReqStatusCode sfConfigure(com.sxm.sxedl.Audio.SfConfigureIn input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.SfReqStatusCode.fromValue(doPost("audio/sfConfigure", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError sfExtractCurPlaybackMetaInfo(com.sxm.sxedl.Audio.SfCurPlaybackMetaInfo output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/sfExtractCurPlaybackMetaInfo", input, output, com.sxm.sxedl.Audio.SfCurPlaybackMetaInfo.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError sfExtractCurPlaybackProgressInfo(com.sxm.sxedl.Audio.SfCurPlaybackProgressInfo output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/sfExtractCurPlaybackProgressInfo", input, output, com.sxm.sxedl.Audio.SfCurPlaybackProgressInfo.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError sfExtractEventList(com.sxm.sxedl.Audio.SfExtractEventListIn input, com.sxm.sxedl.Audio.SfExtractEventListOut output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/sfExtractEventList", input, output, com.sxm.sxedl.Audio.SfExtractEventListOut.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError sfExtractGameList(com.sxm.sxedl.Audio.GameListIn input, com.sxm.sxedl.Audio.GameListOut output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/sfExtractGameList", input, output, com.sxm.sxedl.Audio.GameListOut.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError sfExtractLeagueList(com.sxm.sxedl.Audio.LeagueListOut output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/sfExtractLeagueList", input, output, com.sxm.sxedl.Audio.LeagueListOut.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError sfExtractSportsLeagueInfo(com.sxm.sxedl.Audio.LeagueInfoList output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/sfExtractSportsLeagueInfo", input, output, com.sxm.sxedl.Audio.LeagueInfoList.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError sfExtractSportsTeamInfo(com.sxm.sxedl.Audio.TeamInfoListIn input, com.sxm.sxedl.Audio.TeamInfoListOut output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/sfExtractSportsTeamInfo", input, output, com.sxm.sxedl.Audio.TeamInfoListOut.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError sfExtractTeamInfo(com.sxm.sxedl.Audio.TeamInfoIn input, com.sxm.sxedl.Audio.Team output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/sfExtractTeamInfo", input, output, com.sxm.sxedl.Audio.Team.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError sfTeamsConfigure(com.sxm.sxedl.Audio.ConfigureParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doPost("audio/sfTeamsConfigure", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError start(com.sxm.sxedl.Audio.AudioStartParams input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doPost("audio/start", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError statusMonitor(com.sxm.sxedl.Audio.StatusMonitorIn input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doPost("audio/statusMonitor", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError stop(com.sxm.sxedl.Audio.AudioStopParams input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doPost("audio/stop", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError subNotificationCalc(com.sxm.sxedl.Audio.SubNotificationCalcIn input, com.sxm.sxedl.Audio.SubNotificationCalcOut output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/subNotificationCalc", input, output, com.sxm.sxedl.Audio.SubNotificationCalcOut.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError teamVersion(com.sxm.sxedl.Audio.TeamVersion output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/teamVersion", input, output, com.sxm.sxedl.Audio.TeamVersion.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError timeSetEpochBias(com.sxm.sxedl.Audio.TimeEpochBias input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doPost("audio/timeSetEpochBias", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.TmReqStatusCode tm(com.sxm.sxedl.Audio.TmOpReq input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.TmReqStatusCode.fromValue(doPost("audio/tm", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.TmReqStatusCode tmChannelDefine(com.sxm.sxedl.Audio.TmChannelDefine input, com.sxm.sxedl.Audio.TmChannelDefineOut output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Audio.TmReqStatusCode.fromValue(doPost("audio/tmChannelDefine", input, output, com.sxm.sxedl.Audio.TmChannelDefineOut.class));
    }
    @Override
    public com.sxm.sxedl.Audio.TmReqStatusCode tmChannelTune(com.sxm.sxedl.Audio.TmChannelTune input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.TmReqStatusCode.fromValue(doPost("audio/tmChannelTune", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.TmReqStatusCode tmChannelUndefine(com.sxm.sxedl.Audio.TmChannelUndefine input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.TmReqStatusCode.fromValue(doPost("audio/tmChannelUndefine", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError tmExtractCurChannel(com.sxm.sxedl.Audio.TmCurChannelInfo output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/tmExtractCurChannel", input, output, com.sxm.sxedl.Audio.TmCurChannelInfo.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError tmExtractCurPlaybackMetaInfo(com.sxm.sxedl.Audio.TmCurPlaybackMetaInfo output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/tmExtractCurPlaybackMetaInfo", input, output, com.sxm.sxedl.Audio.TmCurPlaybackMetaInfo.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError tmExtractCurPlaybackProgressInfo(com.sxm.sxedl.Audio.TmCurPlaybackProgressInfo output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/tmExtractCurPlaybackProgressInfo", input, output, com.sxm.sxedl.Audio.TmCurPlaybackProgressInfo.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError tmExtractIrList(com.sxm.sxedl.Audio.IrExtractListIn input, com.sxm.sxedl.Audio.IrExtractListOut output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/tmExtractIrList", input, output, com.sxm.sxedl.Audio.IrExtractListOut.class));
    }
    @Override
    public com.sxm.sxedl.Audio.TmReqStatusCode tmGetOverrides(com.sxm.sxedl.Audio.OverridesIn input, com.sxm.sxedl.Audio.OverrideObject output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Audio.TmReqStatusCode.fromValue(doGet("audio/tmGetOverrides", input, output, com.sxm.sxedl.Audio.OverrideObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.TmReqStatusCode tmGetQualMusicChList(com.sxm.sxedl.Audio.TmQualifiedMusicChanInfoStruct output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.TmReqStatusCode.fromValue(doGet("audio/tmGetQualMusicChList", input, output, com.sxm.sxedl.Audio.TmQualifiedMusicChanInfoStruct.class));
    }
    @Override
    public com.sxm.sxedl.Audio.TmReqStatusCode tmSetOverrides(com.sxm.sxedl.Audio.OverrideObject input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.TmReqStatusCode.fromValue(doPost("audio/tmSetOverrides", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError trafficVersion(com.sxm.sxedl.Audio.TrafficVersion output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/trafficVersion", input, output, com.sxm.sxedl.Audio.TrafficVersion.class));
    }
    @Override
    public com.sxm.sxedl.Audio.TsReqStatusCode ts(com.sxm.sxedl.Audio.TsOpReq input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.TsReqStatusCode.fromValue(doPost("audio/ts", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.TsReqStatusCode tsConfigure(com.sxm.sxedl.Audio.TsConfigureIn input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.TsReqStatusCode.fromValue(doPost("audio/tsConfigure", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError tsExtractCurTrackMetaInfo(com.sxm.sxedl.Audio.TsCurTrackMetaInfo output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/tsExtractCurTrackMetaInfo", input, output, com.sxm.sxedl.Audio.TsCurTrackMetaInfo.class));
    }
    @Override
    public com.sxm.sxedl.Audio.TsReqStatusCode tsGetOverrides(com.sxm.sxedl.Audio.Overrides output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.TsReqStatusCode.fromValue(doGet("audio/tsGetOverrides", input, output, com.sxm.sxedl.Audio.Overrides.class));
    }
    @Override
    public com.sxm.sxedl.Audio.TsReqStatusCode tsSetOverrides(com.sxm.sxedl.Audio.Overrides input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.TsReqStatusCode.fromValue(doPost("audio/tsSetOverrides", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.AtuReqStatus tuneChan(com.sxm.sxedl.Audio.TuneSidChanIn input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.AtuReqStatus.fromValue(doPost("audio/tuneChan", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.AtuReqStatus tuneChanDn(com.sxm.sxedl.Audio.TuneChanUpDnIn input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.AtuReqStatus.fromValue(doPost("audio/tuneChanDn", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.AtuReqStatus tuneChanUp(com.sxm.sxedl.Audio.TuneChanUpDnIn input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.AtuReqStatus.fromValue(doPost("audio/tuneChanUp", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.AtuReqStatus tuneSid(com.sxm.sxedl.Audio.TuneSidChanIn input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.AtuReqStatus.fromValue(doPost("audio/tuneSid", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.TwnReqStatusCode twn(com.sxm.sxedl.Audio.TwnOpReq input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.TwnReqStatusCode.fromValue(doPost("audio/twn", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.TwnReqStatusCode twnConfigure(com.sxm.sxedl.Audio.TwnConfigureIn input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.TwnReqStatusCode.fromValue(doPost("audio/twnConfigure", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError twnExtractBulletinStatus(com.sxm.sxedl.Audio.TwnExtractBulletinStatus output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/twnExtractBulletinStatus", input, output, com.sxm.sxedl.Audio.TwnExtractBulletinStatus.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError twnExtractCurPlaybackMetaInfo(com.sxm.sxedl.Audio.TwnCurPlaybackMetaInfo output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/twnExtractCurPlaybackMetaInfo", input, output, com.sxm.sxedl.Audio.TwnCurPlaybackMetaInfo.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError twnExtractCurPlaybackProgressInfo(com.sxm.sxedl.Audio.TwnCurPlaybackProgressInfo output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/twnExtractCurPlaybackProgressInfo", input, output, com.sxm.sxedl.Audio.TwnCurPlaybackProgressInfo.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError twnExtractMarketIdList(com.sxm.sxedl.Audio.TwnMarketsIdList output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/twnExtractMarketIdList", input, output, com.sxm.sxedl.Audio.TwnMarketsIdList.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError twnExtractMarketName(com.sxm.sxedl.Audio.TwnMarketNameExtractParam input, com.sxm.sxedl.Audio.TwnMarketName output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/twnExtractMarketName", input, output, com.sxm.sxedl.Audio.TwnMarketName.class));
    }
    @Override
    public com.sxm.sxedl.Audio.TwnReqStatusCode twnGetOverrides(com.sxm.sxedl.Audio.Overrides output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.TwnReqStatusCode.fromValue(doGet("audio/twnGetOverrides", input, output, com.sxm.sxedl.Audio.Overrides.class));
    }
    @Override
    public com.sxm.sxedl.Audio.TwnReqStatusCode twnSetOverrides(com.sxm.sxedl.Audio.Overrides input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Audio.TwnReqStatusCode.fromValue(doPost("audio/twnSetOverrides", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Audio.SXMError twnTrafficMarkets(com.sxm.sxedl.Audio.TrafficMarkets output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Audio.SXMError.fromValue(doGet("audio/twnTrafficMarkets", input, output, com.sxm.sxedl.Audio.TrafficMarkets.class));
    }
}
