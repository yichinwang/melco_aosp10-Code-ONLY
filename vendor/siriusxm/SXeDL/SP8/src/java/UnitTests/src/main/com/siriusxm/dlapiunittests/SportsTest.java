
package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.CObject;
import com.sxm.sxedl.Sport;

import com.sxm.sxedl.DlException;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;

import java.io.IOException;

public class SportsTest extends DlTestCase {

    private static void checkH2HEvt(Sport.H2HEvent event) {
        assertEquals("Wrong homeid", 1, event.homeid.intValue());
        assertEquals("Wrong visitid", 2, event.visitid.intValue());
        assertEquals("Wrong state", 3, event.state.intValue());
        assertEquals("Wrong division", "division", event.division);
        assertEquals("Wrong day", 10, event.starttime.day);
        assertEquals("Wrong hour", 10, event.starttime.hour);
        assertEquals("Wrong min", 20, event.starttime.min);
        assertEquals("Wrong mon", 9, event.starttime.mon);
        assertEquals("Wrong year", 2015, event.starttime.year);
        assertEquals("Wrong homescore", 5, event.homescore.intValue());
        assertEquals("Wrong visitscore", 6, event.visitscore.intValue());
        assertEquals("Wrong result", 7, event.result.intValue());
        assertEquals("Wrong homechan", 8, event.homechan.intValue());
        assertEquals("Wrong visitchan", 9, event.visitchan.intValue());
        assertEquals("Wrong nationchan", 10, event.nationchan.intValue());
        assertEquals("Wrong clock", 11, event.clock.intValue());
        assertEquals("Wrong tableage", 12, event.tableage.intValue());
        assertEquals("Wrong afid", 13, event.afid.intValue());
        assertEquals("Wrong afname", "afname", event.afname);
        assertEquals("Wrong tableix", 14, event.tableix.intValue());
    }
    
    private void startSport(Sport s) throws DlException {
        assertNotNull("Null Sport", s);
        Sport.DataServiceStartParams in = new Sport.DataServiceStartParams();
        in.dbgLvl = 1;
        Sport.SXMError err = s.start(in);
        assertEquals("Wrong error code", Sport.SXMError.SXM_ERR_OK, err);
    }

    private EventStream getEventStream() {
        return getEventStream(Sport.SERVICE_NAME, Sport.EVENTS);
    }

    /* Test startService */
    public void testStartService() throws DlException {
        Sport s = getSports();
        assertNotNull("Null Sport", s);
        startSport(s);
    }

    /* Test normal get version */
    public void testVersion() throws DlException {
        Sport s = getSports();
        assertNotNull("Null Sport", s);

        Sport.Version out = new Sport.Version();

        Sport.SXMError err = s.version(out);
        assertEquals("Wrong version value", 1, out.version);
    }

    /* Test get version with broken url. DlException expected */
    public void testVersionBroken() throws DlException {
        Sport s = getBrokenSports();
        assertNotNull("Null Sport", s);

        Sport.Version out = new Sport.Version();

        try {
            Sport.SXMError err = s.version(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal get debug level */
    public void testGetDebugLevel() throws DlException {
        Sport s = getSports();
        assertNotNull("Null Sport", s);

        Sport.DebugLevel out = new Sport.DebugLevel();

        Sport.SXMError err = s.getDebugLevel(out);
        assertEquals("Wrong error code", Sport.SXMError.SXM_ERR_OK, err);
    }

    /* Test get debug level with broken url. DlException expected */
    public void testGetDebugLevelBroken() throws DlException {
        Sport s = getBrokenSports();
        assertNotNull("Null Sport", s);

        Sport.DebugLevel out = new Sport.DebugLevel();

        try {
            Sport.SXMError err = s.getDebugLevel(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal set debug level */
    public void testSetDebugLevel() throws DlException {
        Sport s = getSports();
        assertNotNull("Null Sport", s);

        Sport.DebugLevel in = new Sport.DebugLevel();

        /* Test normal set debug level with valid parameters */
        in.level = 1;
        Sport.SXMError err = s.setDebugLevel(in);
        assertEquals("Wrong error code", Sport.SXMError.SXM_ERR_OK, err);

        /* Test normal set debug level with invalid parameters */
        in.level = 0;
        err = s.setDebugLevel(in);
        assertEquals("Wrong error code", Sport.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test set debug level with broken url. DlException expected */
    public void testSetDebugLevelBroken() throws DlException {
        Sport s = getBrokenSports();
        assertNotNull("Null Sport", s);

        Sport.DebugLevel in = new Sport.DebugLevel();

        try {
            Sport.SXMError err = s.setDebugLevel(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal get status */
    public void testStatus() throws DlException {
        Sport s = getSports();
        assertNotNull("Null Sport", s);

        Sport.Status out = new Sport.Status();

        Sport.SXMError err = s.status(out);
        assertEquals("Wrong error code", Sport.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null service", out.service);
        assertEquals("Wrong service value", 1, out.service.value());
        assertNotNull("Null substate", out.substate);
        assertEquals("Wrong substate value", 2, out.substate.value());
    }

    /* Test get status with broken url. DlException expected */
    public void testStatusBroken() throws DlException {
        Sport s = getBrokenSports();
        assertNotNull("Null Sport", s);

        Sport.Status out = new Sport.Status();

        try {
            Sport.SXMError err = s.status(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal request */
    public void testRequest() throws DlException {
        Sport s = getSports();
        assertNotNull("Null Sport", s);

        // Check for null name
        Sport.SportsRequestParam in = new Sport.SportsRequestParam();
        in.leagueid = 1;
        in.name = null;
        Sport.SXMError err = s.request(in);
        assertEquals("Wrong error code", Sport.SXMError.SXM_ERR_PARAM, err);

        // Test request without mandatory leagueid
        in = new Sport.SportsRequestParam();
        in.name = "sport";
        err = s.request(in);
        assertEquals("Wrong error code", Sport.SXMError.SXM_ERR_PARAM, err);

        // Test request with valid leagueid and name
        in = new Sport.SportsRequestParam();
        in.leagueid = 1;
        in.name = "sport";
        err = s.request(in);
        assertEquals("Wrong error code", Sport.SXMError.SXM_ERR_OK, err);
    }

    /* Test request with broken url. DlException expected */
    public void testRequestBroken() throws DlException {
        Sport s = getBrokenSports();
        assertNotNull("Null Sport", s);

        Sport.SportsRequestParam in = new Sport.SportsRequestParam();

        try {
            Sport.SXMError err = s.request(in);
            fail("Missing exception");
        } catch (DlException e) {

        }

    }

    /* Test normal remove */
    public void testRemove() throws DlException {
        Sport s = getSports();
        assertNotNull("Null Sport", s);

        // Check for null name
        Sport.SportsRequestParam in = new Sport.SportsRequestParam();
        in.leagueid = 1;
        in.name = null;
        Sport.SXMError err = s.remove(in);
        assertEquals("Wrong error code", Sport.SXMError.SXM_ERR_PARAM, err);

        // Test remove with valid leagueid and name
        in = new Sport.SportsRequestParam();
        in.leagueid = 1;
        in.name = "sport";
        err = s.remove(in);
        assertEquals("Wrong error code", Sport.SXMError.SXM_ERR_OK, err);

        // Test remove with invalid name
        in = new Sport.SportsRequestParam();
        in.leagueid = 1;
        in.name = "test";
        err = s.remove(in);
        assertEquals("Wrong error code", Sport.SXMError.SXM_ERR_PARAM, err);

    }

    /* Test remove with broken url. DlException expected */
    public void testRemoveBroken() throws DlException {
        Sport s = getBrokenSports();
        assertNotNull("Null Sport", s);

        Sport.SportsRequestParam in = new Sport.SportsRequestParam();

        try {
            Sport.SXMError err = s.remove(in);
            fail("Missing exception");
        } catch (DlException e) {

        }

    }

    /* Test normal extractSports */
    public void testExtractSports() throws DlException {
        Sport s = getSports();
        assertNotNull("Null Sport", s);

        Sport.SportsExtractParam in = new Sport.SportsExtractParam();
        Sport.SportsExtractResult out = new Sport.SportsExtractResult();

        //Test extract with optional sportid
        in.sportid = 0;
        Sport.SXMError err = s.extractsports(in, out);
        assertEquals("Wrong error code", Sport.SXMError.SXM_ERR_OK, err);

        //Test extract without optional sportid
        err = s.extractsports(in, out);
        assertEquals("Wrong error code", Sport.SXMError.SXM_ERR_OK, err);


        Sport.SportObject obj = out.data[0];
        assertEquals("Wrong id", new Integer(1), obj.id);
        assertEquals("Wrong name", "football", obj.name);
    }

    /* Test extractSports with broken url. DlException expected */
    public void testExtractSportsBroken() throws DlException {
        Sport s = getBrokenSports();
        assertNotNull("Null Sport", s);

        Sport.SportsExtractParam in = new Sport.SportsExtractParam();
        Sport.SportsExtractResult out = new Sport.SportsExtractResult();

        try {
            Sport.SXMError err = s.extractsports(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal extractLeagues */
    public void testExtractLeagues() throws DlException {
        Sport s = getSports();
        assertNotNull("Null Sport", s);

        Sport.LeaguesExtractParam in = new Sport.LeaguesExtractParam();
        Sport.LeaguesExtractResult out = new Sport.LeaguesExtractResult();

        //Test extract
        in.sportid = 0;
        in.leagueid = 0;
        Sport.SXMError err = s.extractleagues(in, out);
        assertEquals("Wrong error code", Sport.SXMError.SXM_ERR_OK, err);


        Sport.LeagueObject obj = out.data[0];
        assertEquals("Wrong id", new Integer(1), obj.id);
        assertEquals("Wrong name", "nhl", obj.name);
        assertEquals("Wrong gdref", new Integer(2), obj.gdref);
        assertEquals("Wrong season", new Boolean(true), obj.season);
        assertEquals("Wrong longname", "longname", obj.longname);
        assertEquals("Wrong shortname", "shortname", obj.shortname);

        Sport.LeagueObject[] obj2 = obj.subleagues;
        assertNotNull("Null subleagues[]", obj2);
        assertEquals("Wrong array size", 1, obj2.length);
        Sport.LeagueObject subleagues = obj2[0];

        assertEquals("Wrong id", new Integer(2), subleagues.id);
        assertEquals("Wrong name", "western", subleagues.name);
        assertEquals("Wrong gdref", new Integer(3), subleagues.gdref);
        assertEquals("Wrong season", new Boolean(true), subleagues.season);
        assertEquals("Wrong longname", "longname", subleagues.longname);
        assertEquals("Wrong shortname", "shortname", subleagues.shortname);
    }

    /* Test extractLeagues with broken url. DlException expected */
    public void testExtractLeaguesBroken() throws DlException {
        Sport s = getBrokenSports();
        assertNotNull("Null Sport", s);

        Sport.LeaguesExtractParam in = new Sport.LeaguesExtractParam();
        Sport.LeaguesExtractResult out = new Sport.LeaguesExtractResult();

        try {
            Sport.SXMError err = s.extractleagues(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }


    /* Test normal extractTeams */
    public void testExtractTeams() throws DlException {
        Sport s = getSports();
        assertNotNull("Null Sport", s);

        Sport.TeamsExtractParam in = new Sport.TeamsExtractParam();
        Sport.TeamsExtractResult out = new Sport.TeamsExtractResult();

        // Test extract
        in.teamid = 0;
        in.name = "sport";
        Sport.SXMError err = s.extractteams(in, out);
        assertEquals("Wrong error code", Sport.SXMError.SXM_ERR_OK, err);

        Sport.TeamObject teamobj = out.data[0];
        assertEquals("Wrong id", new Integer(1), teamobj.id);
        assertEquals("Wrong abbr", "abbr", teamobj.abbr);
        assertEquals("Wrong name", "name", teamobj.name);
        assertEquals("Wrong nick", "nick", teamobj.nick);

        assertNotNull("NULL element in array", teamobj.events[0]);
        Sport.H2HEvent event = teamobj.events[0];
        checkH2HEvt(event);
    }

    /* Test request with broken url. DlException expected */
    public void testExtractTeamsBroken() throws DlException {
        Sport s = getBrokenSports();
        assertNotNull("Null Sport", s);

        Sport.TeamsExtractParam in = new Sport.TeamsExtractParam();
        Sport.TeamsExtractResult out = new Sport.TeamsExtractResult();

        try {
            Sport.SXMError err = s.extractteams(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }

    }


    /* Test normal extractNews */
    public void testExtractNews() throws DlException {
        Sport s = getSports();
        assertNotNull("Null Sport", s);

        Sport.ExtractParam in = new Sport.ExtractParam();
        Sport.NewsExtractResult out = new Sport.NewsExtractResult();

        in.name = "name";
        in.tableid = 0;
        // Test extract
        Sport.SXMError err = s.extractnews(in, out);
        assertEquals("Wrong error code", Sport.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong data", "string", out.data[0]);
        assertEquals("Wrong day", 14, out.tableepoch.day);
        assertEquals("Wrong hour", 10, out.tableepoch.hour);
        assertEquals("Wrong min", 12, out.tableepoch.min);
        assertEquals("Wrong mon", 9, out.tableepoch.mon);
        assertEquals("Wrong year", 2015, out.tableepoch.year);
    }

    /* Test request with broken url. DlException expected */
    public void testExtractNewsBroken() throws DlException {
        Sport s = getBrokenSports();
        assertNotNull("Null Sport", s);

        Sport.ExtractParam in = new Sport.ExtractParam();
        Sport.NewsExtractResult out = new Sport.NewsExtractResult();

        try {
            Sport.SXMError err = s.extractnews(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }

    }


    /* Test normal extractH2H */
    public void testExtractH2H() throws DlException {
        Sport s = getSports();
        assertNotNull("Null Sport", s);

        Sport.ExtractParam in = new Sport.ExtractParam();
        Sport.H2HExtractResult out = new Sport.H2HExtractResult();

        // Test extract

        in.name = "name";
        in.tableid = 0;

        Sport.SXMError err = s.extracth2h(in, out);
        assertEquals("Wrong error code", Sport.SXMError.SXM_ERR_OK, err);

        assertEquals("Wrong afid", new Integer(52), out.header.afid);
        assertEquals("Wrong afname", "afname", out.header.afname);

        assertNotNull("NULL element in array", out.data[0]);
        Sport.H2HEvent event = out.data[0];
        checkH2HEvt(event);

    }

    /* Test request with broken url. DlException expected */
    public void testExtractH2HBroken() throws DlException {
        Sport s = getBrokenSports();
        assertNotNull("Null Sport", s);

        Sport.ExtractParam in = new Sport.ExtractParam();
        Sport.H2HExtractResult out = new Sport.H2HExtractResult();

        try {
            Sport.SXMError err = s.extracth2h(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }


    /* Test normal ExtractGolfrankedevent */
    public void testExtractGolfrankedevent() throws DlException {
        Sport s = getSports();
        assertNotNull("Null Sport", s);

        Sport.ExtractParam in = new Sport.ExtractParam();
        Sport.GolfScheduleExtractResult out = new Sport.GolfScheduleExtractResult();

        // Test extract

        in.name = "name";
        in.tableid = 0;

        Sport.SXMError err = s.extractgolfrankedevents(in, out);
        assertEquals("Wrong error code", Sport.SXMError.SXM_ERR_OK, err);


        Sport.GolfSchedule gs = out.data[0];
        assertEquals("Wrong state", new Integer(1), gs.state);
        assertNotNull("Null starttime", gs.starttime);
        assertEquals("Wrong day", 14, gs.starttime.day);
        assertEquals("Wrong hour", 10, gs.starttime.hour);
        assertEquals("Wrong min", 12, gs.starttime.min);
        assertEquals("Wrong mon", 9, gs.starttime.mon);
        assertEquals("Wrong year", 2015, gs.starttime.year);
        assertEquals("Wrong tourney", "tourney", gs.tourney);
        assertEquals("Wrong course", "course", gs.course);
        assertEquals("Wrong yards", new Integer(2), gs.yards);
        assertEquals("Wrong purse", new Integer(3), gs.purse);
        assertEquals("Wrong purse", new Integer(4), gs.nationchan);

        Sport.GolfRanking gr = gs.ranking[0];
        assertEquals("Wrong rank", "rank", gr.rank);
        assertEquals("Wrong player", "player", gr.player);
        assertEquals("Wrong score", "score", gr.score);

        assertNotNull("Null tableepoch", out.tableepoch);
        assertEquals("Wrong day", 14, out.tableepoch.day);
        assertEquals("Wrong hour", 10, out.tableepoch.hour);
        assertEquals("Wrong min", 12, out.tableepoch.min);
        assertEquals("Wrong mon", 9, out.tableepoch.mon);
        assertEquals("Wrong year", 2015, out.tableepoch.year);
    }

    /* Test request with broken url. DlException expected */
    public void testExtractGolfrankedeventBroken() throws DlException {
        Sport s = getBrokenSports();
        assertNotNull("Null Sport", s);

        Sport.ExtractParam in = new Sport.ExtractParam();
        Sport.GolfScheduleExtractResult out = new Sport.GolfScheduleExtractResult();

        try {
            Sport.SXMError err = s.extractgolfrankedevents(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }


    /* Test normal ExtractAutorankedevent */
    public void testExtractAutorankedevent() throws DlException {
        Sport s = getSports();
        assertNotNull("Null Sport", s);

        Sport.ExtractParam in = new Sport.ExtractParam();
        Sport.AutoScheduleExtractResult out = new Sport.AutoScheduleExtractResult();

        // Test extract

        in.name = "name";
        in.tableid = 0;

        Sport.SXMError err = s.extractautorankedevents(in, out);
        assertEquals("Wrong error code", Sport.SXMError.SXM_ERR_OK, err);


        Sport.AutoSchedule as = out.data[0];
        assertEquals("Wrong state", new Integer(1), as.state);
        assertEquals("Wrong race", "race", as.race);
        assertEquals("Wrong track", "track", as.track);
        assertEquals("Wrong laps", new Integer(3), as.laps);
        assertEquals("Wrong winner", "winner", as.winner);
        assertEquals("Wrong nationchan", new Integer(4), as.nationchan);

        Sport.AutoRanking ar = as.ranking[0];
        assertEquals("Wrong rank", "rank", ar.rank);
        assertEquals("Wrong driver", "driver", ar.driver);
        assertEquals("Wrong laps", new Integer(1), ar.laps);
        assertEquals("Wrong number", "number", ar.number);
        assertEquals("Wrong make", "make", ar.make);

        assertEquals("Wrong day", 10, as.starttime.day);
        assertEquals("Wrong hour", 10, as.starttime.hour);
        assertEquals("Wrong min", 20, as.starttime.min);
        assertEquals("Wrong mon", 9, as.starttime.mon);
        assertEquals("Wrong year", 2015, as.starttime.year);

    }

    /* Test request with broken url. DlException expected */
    public void testExtractAutorankedeventBroken() throws DlException {
        Sport s = getBrokenSports();
        assertNotNull("Null Sport", s);

        Sport.ExtractParam in = new Sport.ExtractParam();
        Sport.AutoScheduleExtractResult out = new Sport.AutoScheduleExtractResult();

        try {
            Sport.SXMError err = s.extractautorankedevents(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code", 
             Sport.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(Sport.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }

    /* Check there is EvtDsSportsStatus event in "sports" event stream. */
    public void testEvtDsSportsStatus0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        testStartService();

        SxmEvent e = fetchEvent(s, Sport.EvtDsSportsStatus.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Sport.EvtDsSportsStatus.NAME, e.getName());
        assertTrue(e instanceof Sport.EvtDsSportsStatus);

        Sport.EvtDsSportsStatus event = (Sport.EvtDsSportsStatus)e;

        assertEquals(Sport.SportsStatusCode.SXM_CALLBACK_SPORTS_UPDATING, event.getData().type);
        assertEquals(2, event.getData().param.intValue());
    }

    /* Check there is EvtDsSportsData event in "sports" event stream. */
    public void testEvtDsSportsData0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        testStartService();

        SxmEvent e = fetchEvent(s, Sport.EvtDsSportsData.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Sport.EvtDsSportsData.NAME, e.getName());
        assertTrue(e instanceof Sport.EvtDsSportsData);

        Sport.EvtDsSportsData event = (Sport.EvtDsSportsData)e;

        assertEquals("name", event.getData().name);
        assertEquals(1, event.getData().tableid.intValue());
        assertNotNull(event.getData().tableepoch);
        assertEquals("Wrong year", 2015, event.getData().tableepoch.year);
        assertEquals("Wrong mon", 9, event.getData().tableepoch.mon);
        assertEquals("Wrong day", 10, event.getData().tableepoch.day);
        assertEquals("Wrong hour", 10, event.getData().tableepoch.hour);
        assertEquals("Wrong min", 20, event.getData().tableepoch.min);
        assertEquals("tablename", event.getData().tablename);
        assertEquals(2, event.getData().tableage.intValue());
        assertEquals(Sport.InfoType.NEWS, event.getData().tableclass);
        assertEquals(3, event.getData().param.intValue());
        assertEquals(Sport.SportsDataType.SXM_SPORTS_TABLE, event.getData().type);
        assertEquals(4, event.getData().leagueid.intValue());
        assertEquals("NHL League", event.getData().leaguename);
    }
}