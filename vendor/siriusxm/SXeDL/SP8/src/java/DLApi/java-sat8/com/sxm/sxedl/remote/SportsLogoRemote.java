/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class SportsLogoRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.SportsLogo {
    public SportsLogoRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.SportsLogo.SXMError extractAssignmentTable(com.sxm.sxedl.SportsLogo.SportsLogoAssignmentTable output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.SportsLogo.SXMError.fromValue(doGet("sportslogo/extractAssignmentTable", input, output, com.sxm.sxedl.SportsLogo.SportsLogoAssignmentTable.class));
    }
    @Override
    public com.sxm.sxedl.SportsLogo.SXMError extractLeagueLogo(com.sxm.sxedl.SportsLogo.SportsLogoExtractLeagueLogoParam input, com.sxm.sxedl.SportsLogo.SportsLogoImage output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.SportsLogo.SXMError.fromValue(doGet("sportslogo/extractLeagueLogo", input, output, com.sxm.sxedl.SportsLogo.SportsLogoImage.class));
    }
    @Override
    public com.sxm.sxedl.SportsLogo.SXMError extractLogo(com.sxm.sxedl.SportsLogo.SportsLogoExtractImageParam input, com.sxm.sxedl.SportsLogo.SportsLogoImage output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.SportsLogo.SXMError.fromValue(doGet("sportslogo/extractLogo", input, output, com.sxm.sxedl.SportsLogo.SportsLogoImage.class));
    }
    @Override
    public com.sxm.sxedl.SportsLogo.SXMError extractTeamLogo(com.sxm.sxedl.SportsLogo.SportsLogoExtractLeagueTeamLogoParam input, com.sxm.sxedl.SportsLogo.SportsLogoImage output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.SportsLogo.SXMError.fromValue(doGet("sportslogo/extractTeamLogo", input, output, com.sxm.sxedl.SportsLogo.SportsLogoImage.class));
    }
    @Override
    public com.sxm.sxedl.SportsLogo.SXMError extractVersion(com.sxm.sxedl.SportsLogo.SportsLogoVersionParam input, com.sxm.sxedl.SportsLogo.Version output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.SportsLogo.SXMError.fromValue(doGet("sportslogo/extractVersion", input, output, com.sxm.sxedl.SportsLogo.Version.class));
    }
    @Override
    public com.sxm.sxedl.SportsLogo.SXMError getDebugLevel(com.sxm.sxedl.SportsLogo.DebugLevel output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.SportsLogo.SXMError.fromValue(doGet("sportslogo/getDebugLevel", input, output, com.sxm.sxedl.SportsLogo.DebugLevel.class));
    }
    @Override
    public com.sxm.sxedl.SportsLogo.SXMError request() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.SportsLogo.SXMError.fromValue(doPost("sportslogo/request", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.SportsLogo.SXMError setDebugLevel(com.sxm.sxedl.SportsLogo.DebugLevel input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.SportsLogo.SXMError.fromValue(doPost("sportslogo/setDebugLevel", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.SportsLogo.SXMError start(com.sxm.sxedl.SportsLogo.DataServiceStartParams input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.SportsLogo.SXMError.fromValue(doPost("sportslogo/start", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.SportsLogo.SXMError status(com.sxm.sxedl.SportsLogo.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.SportsLogo.SXMError.fromValue(doGet("sportslogo/status", input, output, com.sxm.sxedl.SportsLogo.Status.class));
    }
    @Override
    public com.sxm.sxedl.SportsLogo.SXMError stop() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.SportsLogo.SXMError.fromValue(doPost("sportslogo/stop", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.SportsLogo.SXMError version(com.sxm.sxedl.SportsLogo.Version output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.SportsLogo.SXMError.fromValue(doGet("sportslogo/version", input, output, com.sxm.sxedl.SportsLogo.Version.class));
    }
}
