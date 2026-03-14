/************************************************************************
 *
 *            SXM_WXTAB_DATABASE.C
 *            ====================
 *
 ************************************************************************/

#define DEBUG_TAG "wxtab"

#include "sxm_wxtab_internal.h"

static WxTabService *service = NULL;


/************************************************************************
 *
 *                Private declarations
 *            ============================
 *
 ************************************************************************/
static void wxtab_db_ro_session_close(WxTabDBROSession *db);
static void wxtab_db_rw_session_close(WxTabDBRWSession *db);
static int wxtab_db_ro_session_open(WxTabDBROSession *db);
static int wxtab_db_rw_session_open(WxTabDBRWSession *db);
static int wxtab_db_load_state_to_cache(WxTabDBROSession *db_session, int state);

/************************************************************************
 *
 *            Database interface functions
 *            ============================
 *
 ************************************************************************/

/*******************************************************************************
 *
 * Function    :  sxm_wxtab_db_start
 *
 * Description :  Start the DB session to access data in ro mode
 *
 * Parameters  :
 *          1  :  s = reference to the service which start the DB
 *
 * Returns     :
 *             : SXM_E_OK - DB opened w/o error
 *             : SXM_E_NO_WXTAB - there is no WxTab DB file
 *             : SXM_E_BAD_WXTAB - there is a bad (corrupted) WxTab DB
 *
 ********************************************************************************/
int sxm_wxtab_db_start(WxTabService *s)
{
    int rc;

    service = s;

    ENTER_DBF("s: %p", s);

    sxm_mutex_init(&s->db.db_mutex, SXM_MUTEX_TYPE_REGULAR);

    rc = wxtab_db_ro_session_open(&s->db.ro);

    if (rc != SXM_E_OK)
    {
        (void)sxm_wxtab_db_stop(s);
    }

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_wxtab_db_stop
 *
 * Description :  Completes DB processing
 *
 * Parameters  :
 *          1  :  s - service instance
 *
 * Returns     :
 *             : SXM_E_OK - DB closed w/o error
 *             : SXM_E_STATE - invalid state of the DB
 *
 ********************************************************************************/
int sxm_wxtab_db_stop(WxTabService *s)
{
    int rc;

    if (s && service)
    {
        ENTER_DBF("s: %p", s);

        LOCK(s->db.db_mutex);

        // Release all resources used by the DB
        sxm_wxtab_db_data_unload(&s->db);
        wxtab_db_ro_session_close(&s->db.ro);
        wxtab_db_rw_session_close(&s->db.upd);

        UNLOCK(s->db.db_mutex);

        sxm_mutex_destroy(&s->db.db_mutex);

        // Wipe out whole DB data
        memset(&s->db, 0, sizeof(s->db));

        rc = SXM_E_OK;

        LEAVE_DBF("%s", sxm_sdk_format_result(rc));

        service = NULL;
    }
    else
    {
        rc = SXM_E_STATE;
    }

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_wxtab_db_data_unload
 *
 * Description :  Unload resources allocated for DB data
 *
 * Parameters  :  db_session - valid DB session structure pointer
 *
 ********************************************************************************/
void sxm_wxtab_db_data_unload(WxTabDB *db)
{
    int i;

    ENTER_DBF("db: %p", db);

    for (i = 0; i < WXTAB_NUM_LOADED_STATES_MAX; i++)
    {
        if (db->ro.states[i].state_id != 0)
        {
            sxe_free(db->ro.states[i].state_data);
            db->ro.states[i].state_data = NULL;
            db->ro.states[i].state_id = 0;
        }
    }

    LEAVE_DBF("");

    return;
}

/*******************************************************************************
 *
 * Function    : sxm_wxtab_db_version
 *
 * Description : Returns version of DB for session
 *
 * Returns     : Version
 *
 ********************************************************************************/
int sxm_wxtab_db_version(WxTabDB *db)
{
    CALLR_DBF("db: %p, version: %u", db, db->ro.version);

    return (int)db->ro.version;
}

/*******************************************************************************
 *
 * Function    : sxm_wxtab_db_load_updating_state
 *
 * Description : Loads requested state from T-File for an update
 *
 * Returns     : SXM_E_OK if loaded successfully
 *               SXM_E_NOMEM if another state is already loaded
 *               SXM_E_BAD_DB if loading failed
 *
 ********************************************************************************/
int sxm_wxtab_db_load_updating_state(WxTabDBRWSession *db_session, int state, 
    WxTabDbLoadedState **loaded_state)
{
    int rc = SXM_E_NOMEM;

    ENTER_DBF("db_session: %p, state: %d, loaded_state: %p",
        db_session, state, loaded_state);

    // only 1 state is allowed for an update

    if (db_session->state.state_id == state)
    {
        rc = SXM_E_OK;

        if (loaded_state)
        {
            *loaded_state = &db_session->state;
        }
    }
    else if (db_session->state.state_id == 0)
    {
        // state should be loaded if slot is available and state exists
        // in database
        if (!db_session->root->sblocks[state])
        {
            // if state doesn't exist, need to allocate the block
            db_session->state.state_data = 
                (WxTabDbState *)sxe_calloc(1, sizeof(WxTabDbState));
        }
        else
        {
            db_session->state.state_data = (WxTabDbState *)
                sxm_tfile_alloc_and_read(db_session->tfile, (uint)db_session->root->sblocks[state], 
                1, &db_session->chain, &rc);
        }

        if (db_session->state.state_data) {
            // in case if function returned positive result,
            // lets update state_id to show that data is loaded
            db_session->state.state_id = (byte)state;
            *loaded_state = &db_session->state;
            rc = SXM_E_OK;
        } else
            // if loading is failed, lets show that something is wrong
            rc = SXM_E_BAD_DB;
    }

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************
 *
 * Function    : sxm_wxtab_db_start_update
 *
 * Description : Starts update session
 *
 * Returns     : SXM_E_OK if session started successfully
 *               SXM_E_BUSY if session is in progress
 *               SXM_E_FAULT if session cannot be opened
 *
 ********************************************************************************/
int sxm_wxtab_db_start_update(WxTabDB *db)
{
    int rc;

    ENTER_DBF("db: %p", db);
    rc = wxtab_db_rw_session_open(&db->upd);
    LEAVE_DBF("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************
 *
 * Function    : sxm_wxtab_db_store_update_changes
 *
 * Description : Store cached changes to T-File
 *
 * Returns     : SXM_E_OK if stored
 *               SXM_E_PIPE if writing failed
 *
 ********************************************************************************/
int sxm_wxtab_db_store_update_changes(WxTabDB *db)
{
    int rc;
    SXMTFileStream *tstream = NULL;

    ENTER_DBF("db: %p", db);

    if (db->upd.state.state_id == 0)
    {
        // nothing to store, just skip
        LEAVE_DBF("%s", sxm_sdk_format_result(SXM_E_OK));
        return SXM_E_OK;
    }

    LOCK(db->db_mutex);

    // if we have any data ready to store, lets start transaction
    rc = sxm_tfile_start(db->upd.tfile);
    if (rc != SXM_E_OK)
    {
        // something wrong with database, exiting
        UNLOCK(db->db_mutex);
        LEAVE_DBF("%s", sxm_sdk_format_result(SXM_E_PIPE));
        return SXM_E_PIPE;
    }

    switch (0) { default:
    {
        uint blocks, blockc;

        if (db->upd.root->sblocks[db->upd.state.state_id])
        {
            // if we are going to update existing state
            // lets mark existing state block as free
            rc = sxm_tfile_free(db->upd.tfile, db->upd.chain);
            sxm_tfile_chain_free(db->upd.chain);
            db->upd.chain = NULL;
            if (rc != SXM_E_OK)
            {
                ERROR_DBF("Cannot free blocks for state %d",
                    db->upd.state.state_id);
                break;
            }
        }

        rc = sxm_tstream_create(db->upd.tfile, &tstream);
        if (rc != SXM_E_OK)
        {
            ERROR_DBF("Cannot create TFile stream (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tstream_write(tstream, db->upd.state.state_data,
            sizeof(WxTabDbState), FALSE);
        if (rc != SXM_E_OK)
        {
            ERROR_DBF("Cannot write TFile stream (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tstream_commit(tstream, &blocks, &blockc);
        if (rc != SXM_E_OK)
        {
            ERROR_DBF("Cannot commit TFile stream (%s)", sxm_sdk_format_result(rc));
            break;
        }

        if (blockc != 1)
        {
            ERROR_DBF("Unexpected number of committed blocks (blockc = %u)",
                blockc);
            break;
        }

        rc = sxm_tstream_destroy(tstream);
        if (rc != SXM_E_OK)
        {
            ERROR_DBF("Failed to destroy TFile stream (%s)", sxm_sdk_format_result(rc));
            break;
        }

        tstream = NULL;

        db->upd.root->sblocks[db->upd.state.state_id] = (int)blocks;
        DEBUG_DBF("State id %u placed to block %u", db->upd.state.state_id,
            blocks);

        rc = sxm_tfile_commit(db->upd.tfile);
    }}

    if (rc != SXM_E_OK)
    {
        // cancelling transaction
        sxm_tfile_cancel(db->upd.tfile);
    }
    else
    {
        // set flag to activate lazy reload
        db->ro.updated = TRUE;
    }

    UNLOCK(db->db_mutex);

    if (rc == SXM_E_OK)
    {
        LOCK(service->coll.mutex);
        if (service->coll.state != WXTAB_COLLECTION_STATE_IDLE)
        {
            service->coll.db_update = TRUE;
        }
        UNLOCK(service->coll.mutex);
    }

    db->upd.state.state_id = 0;

    if (db->upd.state.state_data)
    {
        sxe_free(db->upd.state.state_data);
        db->upd.state.state_data = NULL;
    }

    sxm_tfile_chain_free(db->upd.chain);
    db->upd.chain = NULL;

    if (tstream != NULL)
    {
        (void)sxm_tstream_destroy(tstream);
    }

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************
 *
 * Function    : sxm_wxtab_db_complete_update
 *
 * Description : Store version, commit TFile and reload ro db
 *
 * Returns     : SXM_E_OK if stored
 *               SXM_E_PIPE if writing failed
 *
 ********************************************************************************/
int sxm_wxtab_db_complete_update(WxTabDB *db, uint new_version)
{
    int rc = SXM_E_PIPE;
    uint *user_data;

    ENTER_DBF("db: %p, new_version: %u", db, new_version);

    LOCK(db->db_mutex);

    rc = sxm_tfile_start(db->upd.tfile);
    if (SXM_E_OK != rc)
    {
        ERROR_DBF("TFile update failed (%s)", sxm_sdk_format_result(rc));
    }
    else
    {
        user_data = sxm_tfile_other_user(db->upd.tfile);
        if (user_data != NULL)
        {
            user_data[0] = new_version;

            // Commit TFile
            rc = sxm_tfile_commit(db->upd.tfile);
            if (SXM_E_OK != rc)
            {
                ERROR_DBF("TFile commit failed (%s)", sxm_sdk_format_result(rc));
                // canceling transaction
                (void)sxm_tfile_cancel(db->upd.tfile);
            }
        }
    }

    wxtab_db_rw_session_close(&db->upd);
    // reloading the contents
    wxtab_db_ro_session_close(&db->ro);
    rc = wxtab_db_ro_session_open(&db->ro);

    UNLOCK(db->db_mutex);

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_wxtab_db_reset_update
*
* Description : Close tfile and reload contents.
*
* Returns     : SXM_E_OK if stored
*               SXM_E_PIPE if writing failed
*
********************************************************************************/
int sxm_wxtab_db_reset_update(WxTabDB *db)
{
    int rc = SXM_E_PIPE;

    ENTER_DBF("db: %p", db);

    LOCK(db->db_mutex);

    wxtab_db_rw_session_close(&db->upd);
    // reloading the contents
    wxtab_db_ro_session_close(&db->ro);
    rc = wxtab_db_ro_session_open(&db->ro);

    UNLOCK(db->db_mutex);

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************
 *
 * Function    : sxm_wxtab_db_reload_states
 *
 * Description : Loading states data to cache according to the mask
 *
 * Returns     : SXM_E_OK Success
 *               SXM_E_BAD_DB if loading is failed
 *
 ********************************************************************************/
int sxm_wxtab_db_reload_states(WxTabDB *db, UINT32 *states_mask)
{
    int rc = SXM_E_OK;

    ENTER_DBF("db: %p, states_mask: %p", db, states_mask);

    LOCK(db->db_mutex);

    if (db->ro.updated)
    {
        wxtab_db_ro_session_close(&db->ro);
        rc = wxtab_db_ro_session_open(&db->ro);
    }

    if (rc == SXM_E_OK)
    {
        int i;
        sxm_wxtab_db_data_unload(&service->db);

        for (i = 1; ((i <= WXTAB_STATES_NUMBER_MAX) && (rc == SXM_E_OK));
            i++)
        {
            if (BITP(states_mask, i))
            {
                rc = wxtab_db_load_state_to_cache(&db->ro, i);
            }
        }
    }

    UNLOCK(db->db_mutex);

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************
 *
 * Function    : sxm_wxtab_db_load_state
 *
 * Description : Loading state data to provided structure
 *
 * Returns     : SXM_E_OK Success
 *               SXM_E_NOENT if no entries for this state
 *               SXM_E_BAD_DB if loading is failed
 *
 ********************************************************************************/
int sxm_wxtab_db_load_state(WxTabDB *db, UINT8 *state_id, BOOL skip, 
    WxTabDbState *state_data)
{
    int rc = SXM_E_OK;

    ENTER_DBF("db: %p, state_id: %u, skip: %u, state_data: %p",
            db, *state_id, skip, state_data);

    LOCK(db->db_mutex);

    if (db->ro.updated)
    {
        wxtab_db_ro_session_close(&db->ro);
        rc = wxtab_db_ro_session_open(&db->ro);
    }

    if (rc != SXM_E_OK)
    {
        UNLOCK(db->db_mutex);
        LEAVE_DBF("%s", sxm_sdk_format_result(rc));
        return rc;
    }

    if (skip)
    {
        while (!db->ro.root->sblocks[*state_id])
        {
            if (*state_id >= WXTAB_STATES_NUMBER_MAX)
            {
                // for some reason, nothing was found, let's stop
                UNLOCK(db->db_mutex);
                LEAVE_DBF("%s", sxm_sdk_format_result(SXM_E_NOENT));
                return SXM_E_NOENT;
            }
            (*state_id)++; 
        }
    }
    else if (!db->ro.root->sblocks[*state_id])
    {
        UNLOCK(db->db_mutex);
        LEAVE_DBF("%s", sxm_sdk_format_result(SXM_E_NOENT));
        return SXM_E_NOENT;
    }

    rc = sxm_tfile_read(db->ro.tfile, 
        (uint)db->ro.root->sblocks[*state_id], 1, NULL,
        state_data);

    if (rc != 1)
    {
        rc = SXM_E_BAD_DB;
    }
    else
    {
        rc = SXM_E_OK;
    }

    UNLOCK(db->db_mutex);

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************
 *
 *            Database private functions
 *            ============================
 *
 *******************************************************************************/

/*******************************************************************************
 *
 * Function    :  wxtab_db_ro_session_close
 *
 * Description :
 *
 ********************************************************************************/
static void wxtab_db_ro_session_close(WxTabDBROSession *db)
{
    ENTER_DBF("db: %p", db);

    // Close the DB file if it exists
    if (db->tfile)
    {
        sxm_tfile_close(db->tfile);
        db->tfile = NULL;
        db->updated = FALSE;
    }

    LEAVE_DBF("");

    return;
}

/*******************************************************************************
 *
 * Function    :  wxtab_db_rw_session_close
 *
 * Description :
 *
 ********************************************************************************/
static void wxtab_db_rw_session_close(WxTabDBRWSession *db)
{
    ENTER_DBF("db: %p", db);

    // Close the DB file if it exists
    if (db->tfile)
    {
        sxm_tfile_close(db->tfile);
        db->tfile = NULL;
        db->root = NULL;

        // we use single state block for update session
        // so lets free it
        if (db->state.state_data)
        {
            sxe_free(db->state.state_data);
            db->state.state_data = NULL;
            db->state.state_id = 0;
        }

        sxm_tfile_chain_free(db->chain);
        db->chain = NULL;
    }

    LEAVE_DBF("");

    return;
}

/*******************************************************************************
 *
 * Function    :  wxtab_db_ro_session_open
 *
 * Description :
 *
 *******************************************************************************/
static int wxtab_db_ro_session_open(WxTabDBROSession *db)
{
    int rc;

    ENTER_DBF("db: %p", db);

    if (db->tfile)
    {
        WARN_DBF("DB already loaded");
        rc = SXM_E_STATE;
    }
    else
    {
        uint schema;

        db->tfile = sxm_tfile_open('W', WXTAB_SERVICE_NAME,
            WXTAB_SERVICE_DB_NAME, "rb",
            WXTAB_SERVICE_NAME, &schema, &rc);
        if  (!db->tfile)
        {
            ERROR_DBF("Failed to open %s tfile (%s)",
                WXTAB_SERVICE_DB_NAME, sxm_sdk_format_result(rc));
        }
        else if (schema != WXTAB_TFILE_SCHEMA_VERSION)
        {
            ERROR_DBF("Unsupported DB schema version is %u", schema);
            rc = SXM_E_BAD_DB;
        }
        else if ((db->root = (WxTabDbRoot *)sxm_tfile_root(db->tfile)) == NULL)
        {
            ERROR_DBF("Cannot get root");
            rc = SXM_E_BAD_DB;
        }
        else 
        {
            db->version = *((uint*)sxm_tfile_user(db->tfile));
            DEBUG_DBF("DB version is %u", db->version);
            rc = SXM_E_OK;
        }
    }

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************
 *
 * Function    : wxtab_db_load_state_to_cache
 *
 * Description :
 *
 ********************************************************************************/
static int wxtab_db_load_state_to_cache(WxTabDBROSession *db_session, int state)
{
    int rc = SXM_E_NOMEM, i, free_slot = -1;

    ENTER_DBF("db_session: %p, state: %d", db_session, state);

    // checking if we have this state already loaded
    for (i = 0; i < WXTAB_NUM_LOADED_STATES_MAX; i++)
    {
        if (db_session->states[i].state_id == state)
        {
            rc = SXM_E_OK;
            break;
        }
        else if (db_session->states[i].state_id == 0)
        {
            free_slot = i;
        }
    }

    if (rc != SXM_E_OK)
    {
        // state should be loaded if slot is available and state exists
        // in database
        if (!db_session->root->sblocks[state])
        {
            // state doesn't exist in DB, just skip
            rc = SXM_E_OK;
        }
        else if (free_slot != -1)
        {
            db_session->states[free_slot].state_data = (WxTabDbState *)
                sxm_tfile_alloc_and_read(db_session->tfile,
                (uint)db_session->root->sblocks[state], 1, NULL, &rc);
            // OK, we found free place; lets load the data
            if (db_session->states[free_slot].state_data) {
                // in case if function returned positive result,
                // lets update state_id to show that data is loaded
                db_session->states[free_slot].state_id = (byte)state;
                rc = SXM_E_OK;
            } else
                // if loading is failed, lets show that something is wrong
                rc = SXM_E_BAD_DB;
        }
    }

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************
 *
 * Function    :  wxtab_db_rw_session_open
 *
 * Description :
 *
 *******************************************************************************/
static int wxtab_db_rw_session_open(WxTabDBRWSession *db)
{
    int rc;

    ENTER_DBF("db: %p", db);

    if (db->tfile)
    {
        WARN_DBF("DB already loaded");
        rc = SXM_E_STATE;
    }
    else
    {
        uint schema;

        db->tfile = sxm_tfile_open('W', WXTAB_SERVICE_NAME,
            WXTAB_SERVICE_DB_NAME, "r+b",
            WXTAB_SERVICE_NAME, &schema, &rc);
        if (!db->tfile)
        {
            ERROR_DBF("Failed to open %s tfile (%s)",
                WXTAB_SERVICE_DB_NAME, sxm_sdk_format_result(rc));
        }
        else if (schema != WXTAB_TFILE_SCHEMA_VERSION)
        {
            ERROR_DBF("Unsupported DB schema version is %u", schema);
            rc = SXM_E_BAD_DB;
        }
        else if ((db->root = (WxTabDbRoot *)sxm_tfile_root(db->tfile)) == NULL)
        {
            ERROR_DBF("Cannot get root");
            rc = SXM_E_BAD_DB;
        }
        else 
        {
            rc = SXM_E_OK;
        }
    }

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));

    return rc;
}
