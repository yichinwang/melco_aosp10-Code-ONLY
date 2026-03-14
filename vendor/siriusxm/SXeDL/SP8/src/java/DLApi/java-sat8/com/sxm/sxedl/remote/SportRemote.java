/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class SportRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.Sport {
    public SportRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.Sport.SXMError extractautorankedevents(com.sxm.sxedl.Sport.ExtractParam input, com.sxm.sxedl.Sport.AutoScheduleExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Sport.SXMError.fromValue(doGet("sports/extractautorankedevents", input, output, com.sxm.sxedl.Sport.AutoScheduleExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Sport.SXMError extractgolfrankedevents(com.sxm.sxedl.Sport.ExtractParam input, com.sxm.sxedl.Sport.GolfScheduleExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Sport.SXMError.fromValue(doGet("sports/extractgolfrankedevents", input, output, com.sxm.sxedl.Sport.GolfScheduleExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Sport.SXMError extracth2h(com.sxm.sxedl.Sport.ExtractParam input, com.sxm.sxedl.Sport.H2HExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Sport.SXMError.fromValue(doGet("sports/extracth2h", input, output, com.sxm.sxedl.Sport.H2HExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Sport.SXMError extractleagues(com.sxm.sxedl.Sport.LeaguesExtractParam input, com.sxm.sxedl.Sport.LeaguesExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Sport.SXMError.fromValue(doGet("sports/extractleagues", input, output, com.sxm.sxedl.Sport.LeaguesExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Sport.SXMError extractnews(com.sxm.sxedl.Sport.ExtractParam input, com.sxm.sxedl.Sport.NewsExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Sport.SXMError.fromValue(doGet("sports/extractnews", input, output, com.sxm.sxedl.Sport.NewsExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Sport.SXMError extractsports(com.sxm.sxedl.Sport.SportsExtractParam input, com.sxm.sxedl.Sport.SportsExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Sport.SXMError.fromValue(doGet("sports/extractsports", input, output, com.sxm.sxedl.Sport.SportsExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Sport.SXMError extractteams(com.sxm.sxedl.Sport.TeamsExtractParam input, com.sxm.sxedl.Sport.TeamsExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Sport.SXMError.fromValue(doGet("sports/extractteams", input, output, com.sxm.sxedl.Sport.TeamsExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Sport.SXMError getDebugLevel(com.sxm.sxedl.Sport.DebugLevel output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Sport.SXMError.fromValue(doGet("sports/getDebugLevel", input, output, com.sxm.sxedl.Sport.DebugLevel.class));
    }
    @Override
    public com.sxm.sxedl.Sport.SXMError remove(com.sxm.sxedl.Sport.SportsRequestParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Sport.SXMError.fromValue(doPost("sports/remove", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Sport.SXMError request(com.sxm.sxedl.Sport.SportsRequestParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Sport.SXMError.fromValue(doPost("sports/request", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Sport.SXMError setDebugLevel(com.sxm.sxedl.Sport.DebugLevel input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Sport.SXMError.fromValue(doPost("sports/setDebugLevel", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Sport.SXMError start(com.sxm.sxedl.Sport.DataServiceStartParams input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Sport.SXMError.fromValue(doPost("sports/start", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Sport.SXMError status(com.sxm.sxedl.Sport.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Sport.SXMError.fromValue(doGet("sports/status", input, output, com.sxm.sxedl.Sport.Status.class));
    }
    @Override
    public com.sxm.sxedl.Sport.SXMError stop() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Sport.SXMError.fromValue(doPost("sports/stop", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Sport.SXMError version(com.sxm.sxedl.Sport.Version output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Sport.SXMError.fromValue(doGet("sports/version", input, output, com.sxm.sxedl.Sport.Version.class));
    }
}
