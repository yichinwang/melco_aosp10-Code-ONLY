/************************************************************************
 *                                    *
 *            CLI_IGS.C                            *
 *            =========                            *
 *                                    *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                    *
 *    Test Program for the SXM Igs SDK                    *
 *                                    *
 ************************************************************************/
#include <sxm_build.h>

#if SXM_USE_IGS
#include <sxm_igs.h>
#include <sxm_sdk_cli.h>
#include <CLIImageInternal.h>

static SXMIgsImage image;
static SXMIgsImageId image_id;
static int debugLevel = 0;

static void request_igs(int sxm_class, int type, int id) {
    cli_printf("igs: (sxm_class=%d) (type=%d) (id=%d)", sxm_class, type, id);
}

static void callback_igs(int type, int param) {
    cli_print_status("Igs", type, param);
}

static Value* save_image(CliParserDesc parserDesc, int si) {
    char *path = NULL;
    int rc;
    ARG_QSTRING(0, file path, path);

    cli_printf("Saving '%s' image as %s",
        (image.img.format == SXM_IMAGE_PNG ? "png" : "jpeg"), path);

    cli_image_show(&image.img);
    rc = cli_image_write(path, &image.img);
    if (rc != SXM_E_OK) {
        cli_sdk_error("Failed to save image", rc);
    }
    else {
        cli_printf("Image has been extracted to %s", path);
    }

    CLI_RET_INT(rc);
}

static void meta_image( void ) {
    const char *fn = "";
    if (image.img.format == SXM_IMAGE_JPEG)
        fn = "jpg";
    else
        fn = "png";
    cli_printf("Meta data for image:\n"
               "\tFormat: %s, File Size: %d\n"
               "\t[spec:%d, ref_id: %d, rev_num: %d, seq: %d]",
               fn, image.img.size,
               image.imageID.image_spec, image.imageID.ref_id,
               image.imageID.rev_num, image.imageID.seq_num);
}

static Value *help_command(CliParserDesc, int);

static Value *igs_background_command(CliParserDesc parserDesc, int si) {
    int rc;
    int sid;

    ARG_INT(0, background, sid);

    rc = sxm_igs_get_graphic(SXM_IMAGE_CHANNEL,
                             SXM_IGS_BACKGROUND,
                             sid, &image);
    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_igs_get_graphic", rc);
        CLI_RET_INT(rc);
    }

    return save_image(parserDesc, si + 1);
}

static Value *igs_category_command(CliParserDesc parserDesc, int si) {
    int rc;
    int cid;

    ARG_INT(0, category, cid);

    rc = sxm_igs_get_graphic(SXM_IMAGE_CATEGORY,
                             SXM_IGS_BACKGROUND,
                             cid, &image);
    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_igs_get_graphic", rc);
        CLI_RET_INT(rc);
    }

    return save_image(parserDesc, si + 1);
}

static Value *igs_channel_command(CliParserDesc parserDesc, int si) {
    int rc;
    int sid;

    ARG_INT(0, channel, sid);

    rc = sxm_igs_get_graphic(SXM_IMAGE_CHANNEL,
                             SXM_IGS_PRIMARY,
                             sid, &image);
    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_igs_get_graphic", rc);
        CLI_RET_INT(rc);
    }

    return save_image(parserDesc, si + 1);
}

static Value *igs_background_meta_command(CliParserDesc parserDesc, int si) {
    int rc;
    int sid;

    ARG_INT(0, background, sid);

    rc = sxm_igs_get_graphic_meta(SXM_IMAGE_CHANNEL,
                                  SXM_IGS_BACKGROUND,
                                  sid, &image);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_igs_get_graphic_meta", rc);
    else
        meta_image();

    CLI_RET_INT(rc);
}

static Value *igs_category_meta_command(CliParserDesc parserDesc, int si) {
    int rc;
    int cid;

    ARG_INT(0, category, cid);

    rc = sxm_igs_get_graphic_meta(SXM_IMAGE_CATEGORY,
                                  SXM_IGS_BACKGROUND,
                                  cid, &image);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_igs_get_graphic_meta", rc);
    else
        meta_image();

    CLI_RET_INT(rc);
}

static Value *igs_channel_meta_command(CliParserDesc parserDesc, int si) {
    int rc;
    int sid;

    ARG_INT(0, channel, sid);

    rc = sxm_igs_get_graphic_meta(SXM_IMAGE_CHANNEL,
                                  SXM_IGS_PRIMARY,
                                  sid, &image);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_igs_get_graphic_meta", rc);
    else
        meta_image();

    CLI_RET_INT(rc);
}

static Value *igs_background_by_ref_command(CliParserDesc parserDesc, int si) {
    int rc;
    int ref_id = 0;;

    cli_parser_get_int(parserDesc, si, &ref_id);

    image_id.ref_id = (ushort)ref_id;
    image_id.image_spec = SXM_SET_IMAGE_SPEC(SXM_IGS_BACKGROUND, SXM_IMAGE_CHANNEL);

    if ((rc = sxm_igs_get_graphic_by_ref(&image_id, &image)) != SXM_E_OK) {
        cli_sdk_error("sxm_igs_get_graphic_by_ref", rc);
        CLI_RET_INT(rc);
    }

    return save_image(parserDesc, si + 1);
}

static Value *igs_primary_by_ref_command(CliParserDesc parserDesc, int si) {
    int rc;
    int ref_id = 0;;

    cli_parser_get_int(parserDesc, si, &ref_id);

    image_id.ref_id = (ushort)ref_id;
    image_id.image_spec = SXM_SET_IMAGE_SPEC(SXM_IGS_PRIMARY, SXM_IMAGE_CHANNEL);

    if ((rc = sxm_igs_get_graphic_by_ref(&image_id, &image)) != SXM_E_OK) {
        cli_sdk_error("sxm_igs_get_graphic_by_ref", rc);
        CLI_RET_INT(rc);
    }
    return save_image(parserDesc, si + 1);
}

static Value *igs_debug_command(CliParserDesc parserDesc, int si) {
    int rc = 0;

    cli_parser_get_debug_level(parserDesc, si, &debugLevel);

    rc = sxm_igs_set_debug(debugLevel);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_igs_set_debug", rc);

    CLI_RET_INT(rc);
}

static Value *igs_start_command(CliParserDesc parserDesc, int si) {
    int rc;

    cli_parser_get_debug_level(parserDesc, si, &debugLevel);

    if ((rc = sxm_igs_start(callback_igs, debugLevel)) != 0)
        cli_sdk_error("sxm_igs_start", rc);
    else 
        cli_stoplist_push(sxm_igs_stop);
    CLI_RET_INT(rc);
}

static Value *igs_status_command(CliParserDesc parserDesc, int si) {
    int rc;
    SXMStatus status;

    UNUSED_VAR(si);

    rc = sxm_igs_status(&status);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_igs_status", rc);
    }
    else
    {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}

static Value *igs_stop_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_igs_stop()) != SXM_E_OK)
        cli_sdk_error("sxm_igs_stop", rc);
    else
        cli_stoplist_remove(sxm_igs_stop);
    CLI_RET_INT(rc);
}

static Value *igs_remove_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_igs_request(NULL, NULL)) != SXM_E_OK)
        cli_sdk_error("sxm_igs_request", rc);
    CLI_RET_INT(rc);
}

static Value *igs_request_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_igs_request(NULL, request_igs)) != SXM_E_OK)
        cli_sdk_error("sxm_igs_request", rc);
    CLI_RET_INT(rc);
}

static Value *igs_nocfile_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_igs_cfile_clean()) != SXM_E_OK)
        cli_sdk_error("sxm_igs_cfile_clean", rc);
    CLI_RET_INT(rc);

}

static Value *igs_reset_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    rc = sxm_igs_stop();
    if (rc != SXM_E_OK && rc != SXM_E_STATE)
        cli_sdk_error("Cannot stop IGS service", rc);

    if ((rc = sxm_igs_cfile_clean()) != SXM_E_OK)
        cli_sdk_error("sxm_igs_cfile_clean", rc);

    if ((rc = sxm_igs_start(callback_igs, debugLevel)) != SXM_E_OK)
        cli_sdk_error("Cannot start IGS service", rc);

    CLI_RET_INT(rc);
}

static Value *igs_version_command(CliParserDesc parserDesc, int si) {
    int ret;
    uint ver;

    UNUSED_VAR(si);

    ret = sxm_igs_get_version(&ver);
    if (ret == SXM_E_OK)
        cli_printf("Version is %d", ver);
    else
        cli_sdk_error("sxm_igs_get_version", ret);

    CLI_RET_INT(ret);
}

static Prefix commands[] = {

        {
        "background",
        igs_background_command,
        "sid path.  get background image for channel"
        },

        {
        "category",
        igs_category_command,
        "cid path.  get background image for category"
        },

        {
        "channel",
        igs_channel_command,
        "sid path.  get logo image for channel"
        },

        {
        "background_meta",
        igs_background_meta_command,
        "sid.  get meta data of background image for channel"
        },

        {
        "category_meta",
        igs_category_meta_command,
        "cid.  get meta data of background image for category"
        },

        {
        "channel_meta",
        igs_channel_meta_command,
        "sid.  get meta data of logo image for channel"
        },

        {
        "background_ref",
        igs_background_by_ref_command,
        "ref_id path.  get background image by reference ID"
        },

        {
        "primary_ref",
        igs_primary_by_ref_command,
        "ref_id path.  get primary image by reference ID"
        },

        {
        "debug",
        igs_debug_command,
        "[debug].  change the debug level on the igs module"
        },

        {
        "help",
        help_command,
        "print this text"
        },

        {"remove",
        igs_remove_command,
        "remove a service callback"
        },

        {"request",
        igs_request_command,
        "request a service callback"
        },

        {
        "start",
        igs_start_command,
        "[debug].  start the igs service"
        },

        {
        "status",
        igs_status_command,
        "show the status of the igs module"
        },

        {
        "nocfile",
        igs_nocfile_command,
        "delete the engine-cycle file"
        },

        {
        "reset",
        igs_reset_command,
        "restarts the service with clearing all previously collected data"
        },

        {
        "stop",
        igs_stop_command,
        "stop the igs service"
        },

        {"version",
        igs_version_command,
        "show baseline version"
        },

        { NULL, NULL, NULL }
};

static Value *help_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_igs_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "igs", si, commands);
}
#endif
