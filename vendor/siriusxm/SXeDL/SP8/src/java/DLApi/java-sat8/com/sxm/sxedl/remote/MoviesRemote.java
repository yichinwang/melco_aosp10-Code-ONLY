/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class MoviesRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.Movies {
    public MoviesRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.Movies.SXMError extract(com.sxm.sxedl.Movies.GeoExtractParam input, com.sxm.sxedl.Movies.MoviesExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Movies.SXMError.fromValue(doGet("movies/extract", input, output, com.sxm.sxedl.Movies.MoviesExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Movies.SXMError getDebugLevel(com.sxm.sxedl.Movies.DebugLevel output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Movies.SXMError.fromValue(doGet("movies/getDebugLevel", input, output, com.sxm.sxedl.Movies.DebugLevel.class));
    }
    @Override
    public com.sxm.sxedl.Movies.SXMError getMbr(com.sxm.sxedl.Movies.MBR output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Movies.SXMError.fromValue(doGet("movies/getMbr", input, output, com.sxm.sxedl.Movies.MBR.class));
    }
    @Override
    public com.sxm.sxedl.Movies.SXMError modify(com.sxm.sxedl.Movies.GeoModifyParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Movies.SXMError.fromValue(doPost("movies/modify", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Movies.SXMError poiextract(com.sxm.sxedl.Movies.PoiExtractParam input, com.sxm.sxedl.Movies.MoviesExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Movies.SXMError.fromValue(doGet("movies/poiextract", input, output, com.sxm.sxedl.Movies.MoviesExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Movies.SXMError ppoiset(com.sxm.sxedl.Movies.PpoiSetParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Movies.SXMError.fromValue(doPost("movies/ppoiset", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Movies.SXMError remove() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Movies.SXMError.fromValue(doPost("movies/remove", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Movies.SXMError request(com.sxm.sxedl.Movies.GeoRequestParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Movies.SXMError.fromValue(doPost("movies/request", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Movies.SXMError setDebugLevel(com.sxm.sxedl.Movies.DebugLevel input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Movies.SXMError.fromValue(doPost("movies/setDebugLevel", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Movies.SXMError start(com.sxm.sxedl.Movies.DataServiceStartParams input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Movies.SXMError.fromValue(doPost("movies/start", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Movies.SXMError status(com.sxm.sxedl.Movies.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Movies.SXMError.fromValue(doGet("movies/status", input, output, com.sxm.sxedl.Movies.Status.class));
    }
    @Override
    public com.sxm.sxedl.Movies.SXMError stop() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Movies.SXMError.fromValue(doPost("movies/stop", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Movies.SXMError version(com.sxm.sxedl.Movies.Version output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Movies.SXMError.fromValue(doGet("movies/version", input, output, com.sxm.sxedl.Movies.Version.class));
    }
}
