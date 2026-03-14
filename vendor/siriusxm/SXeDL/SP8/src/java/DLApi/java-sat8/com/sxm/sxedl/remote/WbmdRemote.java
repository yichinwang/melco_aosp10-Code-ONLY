/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class WbmdRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.Wbmd {
    public WbmdRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractAct(com.sxm.sxedl.Wbmd.WbmdActExtractParam input, com.sxm.sxedl.Wbmd.WbmdAct output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractAct", input, output, com.sxm.sxedl.Wbmd.WbmdAct.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractActList(com.sxm.sxedl.Wbmd.WbmdActListExtractParam input, com.sxm.sxedl.Wbmd.WbmdActExtractListResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractActList", input, output, com.sxm.sxedl.Wbmd.WbmdActExtractListResult.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractAudioCategory(com.sxm.sxedl.Wbmd.WbmdExtractAudioCategoryIn input, com.sxm.sxedl.Wbmd.WbmdAudioCategoryObject output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractAudioCategory", input, output, com.sxm.sxedl.Wbmd.WbmdAudioCategoryObject.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractAudioCategoryList(com.sxm.sxedl.Wbmd.WbmdExtractAudioCategoryListIn input, com.sxm.sxedl.Wbmd.WbmdAudioCategoryList output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractAudioCategoryList", input, output, com.sxm.sxedl.Wbmd.WbmdAudioCategoryList.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractAudioChannel(com.sxm.sxedl.Wbmd.WbmdExtractAudioChannelIn input, com.sxm.sxedl.Wbmd.WbmdAudioChannelObject output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractAudioChannel", input, output, com.sxm.sxedl.Wbmd.WbmdAudioChannelObject.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractAudioChannelList(com.sxm.sxedl.Wbmd.WbmdExtractAudioChannelListIn input, com.sxm.sxedl.Wbmd.WbmdAudioChannelList output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractAudioChannelList", input, output, com.sxm.sxedl.Wbmd.WbmdAudioChannelList.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractAudioContent(com.sxm.sxedl.Wbmd.WbmdExtractAudioContentIn input, com.sxm.sxedl.Wbmd.WbmdAudioContentObject output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractAudioContent", input, output, com.sxm.sxedl.Wbmd.WbmdAudioContentObject.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractAudioNowPlayContent(com.sxm.sxedl.Wbmd.WbmdExtractAudioNowPlayContentIn input, com.sxm.sxedl.Wbmd.WbmdAudioContentObject output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractAudioNowPlayContent", input, output, com.sxm.sxedl.Wbmd.WbmdAudioContentObject.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractAudioSuperCategory(com.sxm.sxedl.Wbmd.WbmdExtractAudioSuperCategoryIn input, com.sxm.sxedl.Wbmd.WbmdAudioSuperCategoryObject output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractAudioSuperCategory", input, output, com.sxm.sxedl.Wbmd.WbmdAudioSuperCategoryObject.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractAudioSuperCategoryList(com.sxm.sxedl.Wbmd.WbmdAudioSuperCategoryList output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractAudioSuperCategoryList", input, output, com.sxm.sxedl.Wbmd.WbmdAudioSuperCategoryList.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractCat(com.sxm.sxedl.Wbmd.WbmdCatExtractParam input, com.sxm.sxedl.Wbmd.WbmdCat output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractCat", input, output, com.sxm.sxedl.Wbmd.WbmdCat.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractCatAll(com.sxm.sxedl.Wbmd.WbmdAllCat output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractCatAll", input, output, com.sxm.sxedl.Wbmd.WbmdAllCat.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractCatVersion(com.sxm.sxedl.Wbmd.WbmdVerCat output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractCatVersion", input, output, com.sxm.sxedl.Wbmd.WbmdVerCat.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractChAll(com.sxm.sxedl.Wbmd.WbmdChannel output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractChAll", input, output, com.sxm.sxedl.Wbmd.WbmdChannel.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractChEntryCh(com.sxm.sxedl.Wbmd.WbmdChExtractEntryChParam input, com.sxm.sxedl.Wbmd.WbmdChannelEntry output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractChEntryCh", input, output, com.sxm.sxedl.Wbmd.WbmdChannelEntry.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractChEntryChanlist(com.sxm.sxedl.Wbmd.WbmdExtractChEntryListParam input, com.sxm.sxedl.Wbmd.WbmdChannelEntryList output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractChEntryChanlist", input, output, com.sxm.sxedl.Wbmd.WbmdChannelEntryList.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractChEntrySid(com.sxm.sxedl.Wbmd.WbmdChExtractEntrySidParam input, com.sxm.sxedl.Wbmd.WbmdChannelEntry output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractChEntrySid", input, output, com.sxm.sxedl.Wbmd.WbmdChannelEntry.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractChEntrySidlist(com.sxm.sxedl.Wbmd.WbmdExtractChEntryListParam input, com.sxm.sxedl.Wbmd.WbmdChannelEntryList output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractChEntrySidlist", input, output, com.sxm.sxedl.Wbmd.WbmdChannelEntryList.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractChEntrySortSidlist(com.sxm.sxedl.Wbmd.WbmdExtractChSortSidlistParam input, com.sxm.sxedl.Wbmd.WbmdChannel output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractChEntrySortSidlist", input, output, com.sxm.sxedl.Wbmd.WbmdChannel.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractChHeader(com.sxm.sxedl.Wbmd.WbmdChannelHeader output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractChHeader", input, output, com.sxm.sxedl.Wbmd.WbmdChannelHeader.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractChVersion(com.sxm.sxedl.Wbmd.WbmdVerCh output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractChVersion", input, output, com.sxm.sxedl.Wbmd.WbmdVerCh.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractChWattrSortSidlist(com.sxm.sxedl.Wbmd.WbmdExtractChSortSidlistParam input, com.sxm.sxedl.Wbmd.WbmdChanAttr output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractChWattrSortSidlist", input, output, com.sxm.sxedl.Wbmd.WbmdChanAttr.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractCut(com.sxm.sxedl.Wbmd.WbmdCutExtractParam input, com.sxm.sxedl.Wbmd.WbmdCut output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractCut", input, output, com.sxm.sxedl.Wbmd.WbmdCut.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractCutList(com.sxm.sxedl.Wbmd.WbmdCutExtractListParam input, com.sxm.sxedl.Wbmd.WbmdCutExtractListResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractCutList", input, output, com.sxm.sxedl.Wbmd.WbmdCutExtractListResult.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractCutNotification(com.sxm.sxedl.Wbmd.WbmdCutNotificationExtractParam input, com.sxm.sxedl.Wbmd.WbmdMrefNotification output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractCutNotification", input, output, com.sxm.sxedl.Wbmd.WbmdMrefNotification.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractCutNotificationBySid(com.sxm.sxedl.Wbmd.WbmdCutNotBySidExtractParam input, com.sxm.sxedl.Wbmd.WbmdMrefNotification output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractCutNotificationBySid", input, output, com.sxm.sxedl.Wbmd.WbmdMrefNotification.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractEvt(com.sxm.sxedl.Wbmd.WbmdEvtExtractParam input, com.sxm.sxedl.Wbmd.WbmdEvt output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractEvt", input, output, com.sxm.sxedl.Wbmd.WbmdEvt.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractEvtAll(com.sxm.sxedl.Wbmd.WbmdEvtAll output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractEvtAll", input, output, com.sxm.sxedl.Wbmd.WbmdEvtAll.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractExtChAll(com.sxm.sxedl.Wbmd.WbmdExtChannel output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doPost("wbmd/extractExtChAll", input, output, com.sxm.sxedl.Wbmd.WbmdExtChannel.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractExtChVersion(com.sxm.sxedl.Wbmd.WbmdVerExtCh output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractExtChVersion", input, output, com.sxm.sxedl.Wbmd.WbmdVerExtCh.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractExtCutList(com.sxm.sxedl.Wbmd.WbmdExtListExtractParam input, com.sxm.sxedl.Wbmd.WbmdExtCutExtractListResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractExtCutList", input, output, com.sxm.sxedl.Wbmd.WbmdExtCutExtractListResult.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractExtPgList(com.sxm.sxedl.Wbmd.WbmdExtListExtractParam input, com.sxm.sxedl.Wbmd.WbmdExtPgExtractListResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractExtPgList", input, output, com.sxm.sxedl.Wbmd.WbmdExtPgExtractListResult.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractExtVersion(com.sxm.sxedl.Wbmd.WbmdExtVer output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractExtVersion", input, output, com.sxm.sxedl.Wbmd.WbmdExtVer.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractFlashPad(com.sxm.sxedl.Wbmd.WbmdFlashPadExtractParam input, com.sxm.sxedl.Wbmd.WbmdFlashPadEntry output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractFlashPad", input, output, com.sxm.sxedl.Wbmd.WbmdFlashPadEntry.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractPgForMref(com.sxm.sxedl.Wbmd.WbmdPgForMrefExtractParam input, com.sxm.sxedl.Wbmd.WbmdProgram output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractPgForMref", input, output, com.sxm.sxedl.Wbmd.WbmdProgram.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractPgForMrefList(com.sxm.sxedl.Wbmd.WbmdPgExtractForMrefListParam input, com.sxm.sxedl.Wbmd.WbmdPgExtractListResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractPgForMrefList", input, output, com.sxm.sxedl.Wbmd.WbmdPgExtractListResult.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractPgForSid(com.sxm.sxedl.Wbmd.WbmdPgExtractForSidParam input, com.sxm.sxedl.Wbmd.WbmdPgExtractListResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractPgForSid", input, output, com.sxm.sxedl.Wbmd.WbmdPgExtractListResult.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractPgNotification(com.sxm.sxedl.Wbmd.WbmdPgNotificationExtractParam input, com.sxm.sxedl.Wbmd.WbmdMrefNotification output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractPgNotification", input, output, com.sxm.sxedl.Wbmd.WbmdMrefNotification.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractPgNotificationBySid(com.sxm.sxedl.Wbmd.WbmdPgNotBySidExtractParam input, com.sxm.sxedl.Wbmd.WbmdMrefNotification output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractPgNotificationBySid", input, output, com.sxm.sxedl.Wbmd.WbmdMrefNotification.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractSegForMref(com.sxm.sxedl.Wbmd.WbmdSegForMrefExtractParam input, com.sxm.sxedl.Wbmd.WbmdSegment output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractSegForMref", input, output, com.sxm.sxedl.Wbmd.WbmdSegment.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractSegForMrefList(com.sxm.sxedl.Wbmd.WbmdSegExtractForMrefListParam input, com.sxm.sxedl.Wbmd.WbmdSegExtractListResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractSegForMrefList", input, output, com.sxm.sxedl.Wbmd.WbmdSegExtractListResult.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractSegForSid(com.sxm.sxedl.Wbmd.WbmdSegExtractForSidParam input, com.sxm.sxedl.Wbmd.WbmdSegExtractListResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractSegForSid", input, output, com.sxm.sxedl.Wbmd.WbmdSegExtractListResult.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractSegNotification(com.sxm.sxedl.Wbmd.WbmdSegNotificationExtractParam input, com.sxm.sxedl.Wbmd.WbmdMrefNotification output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractSegNotification", input, output, com.sxm.sxedl.Wbmd.WbmdMrefNotification.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractSegNotificationBySid(com.sxm.sxedl.Wbmd.WbmdSegNotBySidExtractParam input, com.sxm.sxedl.Wbmd.WbmdMrefNotification output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractSegNotificationBySid", input, output, com.sxm.sxedl.Wbmd.WbmdMrefNotification.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractSuperCat(com.sxm.sxedl.Wbmd.WbmdSuperCatExtractParam input, com.sxm.sxedl.Wbmd.WbmdSuperCat output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractSuperCat", input, output, com.sxm.sxedl.Wbmd.WbmdSuperCat.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractSuperCatAll(com.sxm.sxedl.Wbmd.WbmdAllSuperCat output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractSuperCatAll", input, output, com.sxm.sxedl.Wbmd.WbmdAllSuperCat.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractSuperCatId(com.sxm.sxedl.Wbmd.WbmdCatExtractParam input, com.sxm.sxedl.Wbmd.WbmdSuperCatIdList output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractSuperCatId", input, output, com.sxm.sxedl.Wbmd.WbmdSuperCatIdList.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError extractVersion(com.sxm.sxedl.Wbmd.WbmdVer output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/extractVersion", input, output, com.sxm.sxedl.Wbmd.WbmdVer.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError getDebugLevel(com.sxm.sxedl.Wbmd.DebugLevel output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/getDebugLevel", input, output, com.sxm.sxedl.Wbmd.DebugLevel.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError setDebugLevel(com.sxm.sxedl.Wbmd.DebugLevel input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doPost("wbmd/setDebugLevel", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError setExtCacheTime(com.sxm.sxedl.Wbmd.WbmdExtCacheTimeParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doPost("wbmd/setExtCacheTime", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError status(com.sxm.sxedl.Wbmd.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/status", input, output, com.sxm.sxedl.Wbmd.Status.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError stop() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doPost("wbmd/stop", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Wbmd.SXMError version(com.sxm.sxedl.Wbmd.Version output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wbmd.SXMError.fromValue(doGet("wbmd/version", input, output, com.sxm.sxedl.Wbmd.Version.class));
    }
}
