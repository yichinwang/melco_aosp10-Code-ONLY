/*============================================================================
 * Copyright (c) 2019 - 2020 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 ============================================================================*/
#include "loop_back_app.h"

GST_DEBUG_CATEGORY_EXTERN ( loopback_debug);
#define GST_CAT_DEFAULT loopback_debug

/** DAP Interface */
#define DAP_INTERFACE   "com.qcom.dolby.harmonious.properties.DAP"
/** DAP Object path */
#define DAP_OBJECT_PATH "/com/qcom/dolby/harmonious/properties/DAP"

#define BIT_SET(n) (1<<n)

/**
 * BIT Mask for speaker enable mask
 */
enum speaker_presence_mask {
    SP_LR_ID = BIT_SET(0),
    SP_C_ID = BIT_SET(1),
    SP_LFE_ID = BIT_SET(2),
    SP_LRS_ID = BIT_SET(3),
    SP_LRTM_ID = BIT_SET(4),
    SP_LRE_ID = BIT_SET(5),
    SP_LRRS_ID = BIT_SET(6),
    SP_LRTF_ID = BIT_SET(7),
    SP_LRTR_ID = BIT_SET(8),
    SP_LRSE_ID = BIT_SET(9),
    SP_LRRSE_ID = BIT_SET(10),
    SP_LRSC_ID = BIT_SET(11),
    SP_LRC_ID = BIT_SET(12),
    SP_LRW_ID = BIT_SET(13),
    SP_LRS1_ID = BIT_SET(14),
    SP_LRS2_ID = BIT_SET(15),
    SP_LRRS1_ID = BIT_SET(16),
    SP_LRRS2_ID = BIT_SET(17),
    SP_LRCS_ID = BIT_SET(18),
    SP_CS_ID = BIT_SET(19),
    SP_LRFH_ID = BIT_SET(20),
    SP_LRRH_ID = BIT_SET(21),
};

/** DAP DBUS interface property list */
enum propertyList {
    DAP_PROP_VLAMP_EN,
    DAP_PROP_VIRTUALIZATION_MODE,
    DAP_PROP_VIRT_FRONT_SPKR_ANG,
    DAP_PROP_VIRT_HEIGHT_SPKR_ANG,
    DAP_PROP_VIRT_REAR_HEIGHT_SPKR_ANG,
    DAP_PROP_VIRT_SRND_SPKR_ANG,
    DAP_PROP_VIRT_REAR_SRND_SPKR_ANG,
    DAP_PROP_MODE,
    DAP_PROP_MODE_VMCAL,
    DAP_PROP_VOLUME_MODELER_EN,
    DAP_PROP_CALIBRATION_BOOST,
    DAP_PROP_VOLMAX_BOOST,
    DAP_PROP_PRE_GAIN,
    DAP_PROP_POST_GAIN,
    DAP_PROP_SYSTEM_GAIN,
    DAP_PROP_HEIGHT_FILTER_EN,
    DAP_PROP_UPDATED_SPKR_PRESENCE_MASK,
    DAP_PROP_PULSE_SINK_DEVICE,
    DAP_PROP_DLB_SURROUND_MODE,
    DAP_PROP_DLB_SURROUND_CENTER_SPREAD,
    DAP_PROP_SURROUND_BOOST,
    DAP_PROP_XML_FILE,
    DAP_PROP_ENDPOINT_NAME,
    DAP_PROP_BASS_EXTRACTION_EN,
    DAP_PROP_BASS_CUTOFF_FREQ,
    DAP_PROP_BASS_LFE_GAIN,
    DAP_PROP_MEDIA_INTELLIGENCE_EN,
    DAP_PROP_DIALOG_ENHANCER_EN,
    DAP_PROP_DIALOG_AMOUNT,
    DAP_PROP_DIALOG_DUCKING,
    DAP_PROP_AUDIO_REG_EN,
    DAP_PROP_AUDIO_REG_RELAXATION_AMOUNT,
    DAP_PROP_AUDIO_REG_SPEAKER_DISTORTION_EN,
    DAP_PROP_AUDIO_REG_TIMBRE_PRESERVATION,
    DAP_PROP_VOLUME_LEVELER_EN,
    DAP_PROP_VOLUME_LEVELER_AMOUNT,
    DAP_PROP_VOLUME_LEVELER_IN_TARGET,
    DAP_PROP_VOLUME_LEVELER_OUT_TARGET,
    DAP_PROP_IEQ_EN,
    DAP_PROP_IEQ_AMOUNT,
    DAP_PROP_MI_VOLUME_LEVELER_EN,
    DAP_PROP_MI_IEQ_EN,
    DAP_PROP_MI_DIALOG_ENHANCER_EN,
    DAP_PROP_MI_SURROUND_BOOST_EN,
    DAP_PROP_BASS_ENHANCEMENT_EN,
    DAP_PROP_BASS_ENHANCEMENT_BOOST,
    DAP_PROP_BASS_ENHANCEMENT_CUTOFF_FREQ,
    DAP_PROP_BASS_ENHANCEMENT_WIDTH,
    DAP_PROP_COUNT
};

/* struct for DBus prop handler */
typedef struct pa_dbus_property_handler {
    const char *property_name;
    const char *type;
} pa_dbus_property_handler;

/* DAP Property list and types */
static pa_dbus_property_handler dap_property_handlers[DAP_PROP_COUNT] = {
[DAP_PROP_SURROUND_BOOST] = { .property_name = "surround_decoder_boost", .type = "y" },
[DAP_PROP_VLAMP_EN] = { .property_name = "vlamp_en", .type = "b" },
[DAP_PROP_VIRTUALIZATION_MODE] = { .property_name = "virt_mode", .type = "y" },
[DAP_PROP_VIRT_FRONT_SPKR_ANG] = { .property_name = "Virtualizer_front_speaker_angle", .type = "y" },
[DAP_PROP_VIRT_SRND_SPKR_ANG] = { .property_name = "Virtualizer_surround_speaker_angle", .type = "y" },
[DAP_PROP_VIRT_HEIGHT_SPKR_ANG] = { .property_name = "Virtualizer_height_speaker_angle", .type = "y" },
[DAP_PROP_VIRT_REAR_HEIGHT_SPKR_ANG] = { .property_name = "Virtualizer_rear_height_speaker_angle", .type = "y" },
[DAP_PROP_VIRT_REAR_SRND_SPKR_ANG] = { .property_name = "Virtualizer_rear_surround_speaker_angle", .type = "y" },
[DAP_PROP_MODE] = { .property_name = "mode", .type = "y" },
[DAP_PROP_MODE_VMCAL] = { .property_name = "vmcal", .type = "d" },
[DAP_PROP_VOLUME_MODELER_EN]= { .property_name = "volume_modeler_enable", .type = "b" },
[DAP_PROP_CALIBRATION_BOOST] = { .property_name = "volume_calibration_boost", .type = "y" },
[DAP_PROP_VOLMAX_BOOST] = { .property_name = "volume_maximizer_boost", .type = "y" },
[DAP_PROP_PRE_GAIN] = { .property_name = "pre_gain", .type = "i" },
[DAP_PROP_POST_GAIN] = { .property_name = "post_gain", .type = "i" },
[DAP_PROP_SYSTEM_GAIN] = { .property_name = "system_gain", .type = "i" },
[DAP_PROP_HEIGHT_FILTER_EN] = { .property_name = "height_filter_en", .type = "b" },
[DAP_PROP_UPDATED_SPKR_PRESENCE_MASK ]= { .property_name = "updated_speaker_mask", .type = "t" },
[DAP_PROP_DLB_SURROUND_MODE]= { .property_name = "DlbSurroundMode", .type = "b" },
[DAP_PROP_DLB_SURROUND_CENTER_SPREAD]= { .property_name = "DlbSurroundCenterSpread", .type = "b" },
[DAP_PROP_PULSE_SINK_DEVICE]  = { .property_name = "pulsesink_device_name", .type = "s" },
[DAP_PROP_XML_FILE]  = { .property_name = "xml_file_name", .type = "s" },
[DAP_PROP_ENDPOINT_NAME]  = { .property_name = "endpoint_name", .type = "s" },
[DAP_PROP_BASS_EXTRACTION_EN]= { .property_name = "bass_extraction_enable", .type = "b" },
[DAP_PROP_BASS_CUTOFF_FREQ] = { .property_name = "bass_cutoff_freq", .type = "i" },
[DAP_PROP_BASS_LFE_GAIN] = { .property_name = "bass_lfe_gain", .type = "i" },
[DAP_PROP_MEDIA_INTELLIGENCE_EN]= { .property_name = "media_intelligence_enable", .type = "b" },
[DAP_PROP_DIALOG_ENHANCER_EN]= { .property_name = "dialog_enhancer_enable", .type = "b" },
[DAP_PROP_DIALOG_AMOUNT] = { .property_name = "dialog_enhancer_amount", .type = "y" },
[DAP_PROP_DIALOG_DUCKING] = { .property_name = "dialog_enhancer_ducking", .type = "y" },
[DAP_PROP_AUDIO_REG_EN] = { .property_name = "audio_regulator_enable", .type = "b" },
[DAP_PROP_AUDIO_REG_RELAXATION_AMOUNT] = { .property_name = "audio_regulator_relaxation_amount", .type = "y" },
[DAP_PROP_AUDIO_REG_SPEAKER_DISTORTION_EN] = { .property_name = "audio_regulator_speaker_dist_enable", .type = "b" },
[DAP_PROP_AUDIO_REG_TIMBRE_PRESERVATION] = { .property_name = "audio_regulator_timbre_preservation", .type = "y" },
[DAP_PROP_VOLUME_LEVELER_EN] = { .property_name = "volume_leveler_enable", .type = "b" },
[DAP_PROP_VOLUME_LEVELER_AMOUNT] = { .property_name = "volume_leveler_amount", .type = "y" },
[DAP_PROP_VOLUME_LEVELER_IN_TARGET] = { .property_name = "volume_leveler_in_target", .type = "i" },
[DAP_PROP_VOLUME_LEVELER_OUT_TARGET] = { .property_name = "volume_leveler_out_target", .type = "i" },
[DAP_PROP_IEQ_EN] = { .property_name = "intelligent_eq_enable", .type = "b" },
[DAP_PROP_IEQ_AMOUNT] = { .property_name = "intelligent_eq_amount", .type = "y" },
[DAP_PROP_MI_VOLUME_LEVELER_EN] = { .property_name = "mi_vol_leveler_enable", .type = "b" },
[DAP_PROP_MI_IEQ_EN] = { .property_name = "mi_ieq_enable", .type = "b" },
[DAP_PROP_MI_DIALOG_ENHANCER_EN] = { .property_name = "mi_dialog_enhancer_enable", .type = "b" },
[DAP_PROP_MI_SURROUND_BOOST_EN] = { .property_name = "mi_surround_boost_enable", .type = "b" },
[DAP_PROP_BASS_ENHANCEMENT_EN]= { .property_name = "bass_enhancement_enable", .type = "b" },
[DAP_PROP_BASS_ENHANCEMENT_BOOST] = { .property_name = "bass_enhancement_boost", .type = "i" },
[DAP_PROP_BASS_ENHANCEMENT_CUTOFF_FREQ] = { .property_name = "bass_enhancement_cutoff_freq", .type = "i" },
[DAP_PROP_BASS_ENHANCEMENT_WIDTH]= { .property_name = "bass_enhancement_width", .type = "i" },
};


static void init_properties_by_mode(struct dap_dbus_handle *u, decoder_bin_t *comp_holder, datmos_dap_mode mode)
{
    volume_leveler_t volume = {0};
    int volume_modeler_calibration ;
    intelligent_equalizer_t ieq = {0};
    dialog_enhancer_t de_var = {0};
    media_intelligence_t mi = {0};
    audio_regulator_t reg = {0};

    if (u->static_params.xml_file_success ) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP params will be set as per XML file");
        return;
    }

    switch (mode) {
        case DATMOS_DAP_MOVIE:
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP params set to MOVIE mode:default");
            u->dynamic_params.surround_boost = 48;
            u->dynamic_params.volume_leveler_en = 1;
            volume.volume_leveler_enable = 1;
            volume.is_valid_vol_lev_en = 1;
            u->dynamic_params.volume_leveler_amount = 3;
            volume.volume_leveler_amount = 3;
            volume.is_valid_vol_lev_amt = 1;
            u->dynamic_params.b_volume_modeler = 1;
            u->dynamic_params.vmcal = 0.0;
            u->dynamic_params.intelligent_equalizer_en = 0;
            u->dynamic_params.intelligent_equalizer_amount = 0;
            ieq.ieq_en = 0;
            ieq.is_valid_ieq_en = 1;
            u->dynamic_params.b_dialog_enhancer = 1;
            u->dynamic_params.dialog_enhancer_amount = 3;
            u->dynamic_params.dialog_enhancer_ducking = 0;
            de_var.dialog_enhancer_enable = 1;
            de_var.is_valid_de_en = 1;
            de_var.dialog_enhance_amt = 3;
            de_var.is_valid_de_amt = 1;
            de_var.dialog_enhance_ducking_amt = 0;
            de_var.is_valid_de_ducking = 1;
            u->dynamic_params.vol_max_boost = QAP_DAP_CPDP_VOLMAX_BOOST_MIN;
        break;

        case DATMOS_DAP_MUSIC:
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP params set to MUSIC mode:default");
            u->dynamic_params.surround_boost = 0;
            u->dynamic_params.volume_leveler_en = 1;
            volume.volume_leveler_enable = 1;
            volume.is_valid_vol_lev_en = 1;
            u->dynamic_params.volume_leveler_amount = 0;
            volume.volume_leveler_amount = 0;
            volume.is_valid_vol_lev_amt = 1;
            u->dynamic_params.b_volume_modeler = 1;
            u->dynamic_params.vmcal = 0.0;
            u->dynamic_params.intelligent_equalizer_en = 1;
            u->dynamic_params.intelligent_equalizer_amount = 6;
            ieq.ieq_en = 1;
            ieq.is_valid_ieq_en = 1;
            ieq.ieq_set = 6;
            ieq.is_valid_ieq_set = 1;
            u->dynamic_params.b_dialog_enhancer = 0;
            u->dynamic_params.dialog_enhancer_amount = 0;
            u->dynamic_params.dialog_enhancer_ducking = 0;
            de_var.dialog_enhancer_enable = 0;
            de_var.is_valid_de_en = 1;
            de_var.dialog_enhance_amt = 0;
            de_var.is_valid_de_amt = 1;
            de_var.dialog_enhance_ducking_amt = 0;
            de_var.is_valid_de_ducking = 1;
            u->dynamic_params.vol_max_boost = QAP_DAP_CPDP_VOLMAX_BOOST_MIN;
        break;

        case DATMOS_DAP_NIGHT:
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP params set to NIGHT mode:default");
            u->dynamic_params.surround_boost = 0;
            u->dynamic_params.volume_leveler_en = 1;
            volume.volume_leveler_enable = 1;
            volume.is_valid_vol_lev_en = 1;
            u->dynamic_params.volume_leveler_amount = 7;
            volume.volume_leveler_amount = 7;
            volume.is_valid_vol_lev_amt = 1;
            u->dynamic_params.b_volume_modeler = 1;
            u->dynamic_params.vmcal = 0.0;
            u->dynamic_params.intelligent_equalizer_en = 0;
            u->dynamic_params.intelligent_equalizer_amount = 0;
            ieq.ieq_en = 0;
            ieq.is_valid_ieq_en = 1;
            u->dynamic_params.b_dialog_enhancer = 1;
            u->dynamic_params.dialog_enhancer_amount = 7;
            u->dynamic_params.dialog_enhancer_ducking = 0;
            de_var.dialog_enhancer_enable = 1;
            de_var.is_valid_de_en = 1;
            de_var.dialog_enhance_amt = 7;
            de_var.is_valid_de_amt = 1;
            de_var.dialog_enhance_ducking_amt = 0;
            de_var.is_valid_de_ducking = 1;
            u->dynamic_params.vol_max_boost = QAP_DAP_CPDP_VOLMAX_BOOST_MIN;
        break;

        case DATMOS_DAP_OFF:
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP params set to OFF mode:default");
        default:
            u->dynamic_params.surround_boost = 0;
            u->dynamic_params.volume_leveler_en = 0;
            volume.volume_leveler_enable = 0;
            volume.is_valid_vol_lev_en = 1;
            u->dynamic_params.volume_leveler_amount = 0;
            volume.volume_leveler_amount = 0;
            volume.is_valid_vol_lev_amt = 1;
            u->dynamic_params.b_volume_modeler = 0;
            u->dynamic_params.vmcal = 0.0;
            u->dynamic_params.intelligent_equalizer_en = 0;
            u->dynamic_params.intelligent_equalizer_amount = 0;
            ieq.ieq_en = 0;
            ieq.is_valid_ieq_en = 1;
            u->dynamic_params.b_dialog_enhancer = 0;
            u->dynamic_params.dialog_enhancer_amount = 0;
            u->dynamic_params.dialog_enhancer_ducking = 0;
            de_var.dialog_enhancer_enable = 0;
            de_var.is_valid_de_en = 1;
            de_var.dialog_enhance_amt = 0;
            de_var.is_valid_de_amt = 1;
            de_var.dialog_enhance_ducking_amt = 0;
            de_var.is_valid_de_ducking = 1;
            u->dynamic_params.vol_max_boost = QAP_DAP_CPDP_VOLMAX_BOOST_DEFAULT;
        break;
    }

    g_object_set(G_OBJECT(comp_holder->dap), "surround-boost", u->dynamic_params.surround_boost, NULL );
    g_object_set(G_OBJECT(comp_holder->dap), "volume-modeler-enable", u->dynamic_params.b_volume_modeler, NULL );
    volume_modeler_calibration = (int) (u->dynamic_params.vmcal
                                                 * (1 << QAP_DAP_CPDP_VOLUME_MODELER_CALIBRATION_FRAC_BITS));
    g_object_set(G_OBJECT(comp_holder->dap), "volume-modeler-calibration", volume_modeler_calibration, NULL);
    g_object_set(G_OBJECT(comp_holder->dap), "intelligent-equilizer", &ieq, NULL );
    g_object_set(G_OBJECT(comp_holder->dap), "dialog-enhancer", &de_var, NULL );
    g_object_set(G_OBJECT(comp_holder->dap), "volume-boost", u->dynamic_params.vol_max_boost, NULL );

    /* The following properties have the same values for all modes, but are reset every time a mode is changed*/
    u->dynamic_params.volume_leveler_in_target = QAP_DAP_LEVELER_IN_TARGET_DOLBY;
    volume.volume_leveler_in_target = QAP_DAP_LEVELER_IN_TARGET_DOLBY;
    volume.is_valid_vol_lev_in_target = 1;
    volume.volume_leveler_out_target =
                u->dynamic_params.b_vlamp ? QAP_DAP_CPDP_VOLUME_LEVELER_OUT_TARGET_DEFAULT:
                                            QAP_DAP_LEVELER_OUT_TARGET_DOLBY_NO_AMP;
    u->dynamic_params.volume_leveler_out_target = volume.volume_leveler_out_target;
    volume.is_valid_vol_lev_out_target = 1;
    g_object_set(G_OBJECT(comp_holder->dap), "volume-leveler", &volume, NULL );

    u->dynamic_params.b_surroundmode = true;
    g_object_set(G_OBJECT(comp_holder->dap), "surround-decoder-enable", u->dynamic_params.b_surroundmode, NULL );
    u->dynamic_params.b_surroundcenterspread = false;
    g_object_set(G_OBJECT(comp_holder->dap), "surround-decoder-center-spreading-enable", u->dynamic_params.b_surroundcenterspread, NULL );

    u->dynamic_params.pregain = QAP_DAP_CPDP_PREGAIN_DEFAULT;
    g_object_set(G_OBJECT(comp_holder->dap), "pregain", u->dynamic_params.pregain, NULL );
    u->dynamic_params.post_gain = QAP_DAP_CPDP_POSTGAIN_DEFAULT;
    g_object_set(G_OBJECT(comp_holder->dap), "post-gain", u->dynamic_params.post_gain, NULL );
    u->dynamic_params.system_gain = QAP_DAP_CPDP_SYSTEM_GAIN_DEFAULT;
    g_object_set(G_OBJECT(comp_holder->dap), "system-gain", u->dynamic_params.system_gain, NULL );

    u->dynamic_params.volume_cal_boost = QAP_DAP_CPDP_CALIBRATION_BOOST_DEFAULT;
    g_object_set(G_OBJECT(comp_holder->dap), "calibration-boost", u->dynamic_params.volume_cal_boost, NULL );

    mi.mi_surround_boost_en = 1;
    mi.is_valid_mi_surround_boost = 1;
    g_object_set(G_OBJECT(comp_holder->dap), "media-intelligence", &mi, NULL );

    u->dynamic_params.audio_regulator_en = 0;
    u->dynamic_params.audio_regulator_relaxation_amount = QAP_DAP_CPDP_REGULATOR_RELAXATION_AMOUNT_DEFAULT;
    u->dynamic_params.audio_regulator_speaker_dist_en = 0;
    u->dynamic_params.audio_regulator_timbre_preservation = QAP_DAP_CPDP_REGULATOR_TP_AMOUNT_DEFAULT;
    reg.regulator_relaxation_amount = QAP_DAP_CPDP_REGULATOR_RELAXATION_AMOUNT_DEFAULT;
    reg.is_valid_regulator_relaxation_amount = 1;
    reg.regulator_timbre_preservation = QAP_DAP_CPDP_REGULATOR_TP_AMOUNT_DEFAULT;
    reg.is_valid_regulator_timbre_preservation = 1;
    g_object_set(G_OBJECT(comp_holder->dap), "audio-regulator", &reg, NULL );
}

DBusHandlerResult dap_set_property (DBusConnection *conn, DBusMessage *msg, void *userdata)
{
    DBusHandlerResult r = DBUS_HANDLER_RESULT_HANDLED;
    const char *dap_property_string = NULL;
    DBusMessageIter msg_iter;
    int16_t prop_range = 0;
    dbus_bool_t ret;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) userdata;
    decoder_bin_t *comp_holder = (decoder_bin_t *) &app_ctx->decoder_components;
    struct dap_dbus_handle * u = (struct dap_dbus_handle *) &app_ctx->dap_props;
    DBusMessage *reply = NULL;
    const char* property;
    const char *property_interface;
    unsigned char byte_val;
    int32_t int_val;
    DBusMessageIter variant_iter;

    assert(u);
    assert(conn);
    assert(msg);
    assert(dbus_message_get_interface(msg));
    assert(dbus_message_get_member(msg));
    assert(dbus_message_get_signature(msg));

    dbus_message_iter_init(msg, &msg_iter);
    dbus_message_iter_get_basic(&msg_iter, &property_interface);
    dbus_message_iter_next(&msg_iter);
    dbus_message_iter_get_basic(&msg_iter, &property);

    /* check for property string */
    for (prop_range = 0; prop_range < DAP_PROP_COUNT; prop_range++) {
        if (strcmp(dap_property_handlers[prop_range].property_name, property) == 0) {
            break;
        }
    }

    if (!comp_holder->is_dap_plugin_available) {
        r = DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP plugin not ready, not able to set property\n");
        dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
        return r;
    }


    dbus_message_iter_next(&msg_iter);
    dbus_message_iter_recurse(&msg_iter, &variant_iter);

    switch (prop_range) {
        case DAP_PROP_VLAMP_EN: {
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.b_vlamp);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.b_vlamp = %u\n", u->dynamic_params.b_vlamp);
        }
        break;
        case DAP_PROP_VIRTUALIZATION_MODE: {
            dbus_message_iter_get_basic(&variant_iter, &byte_val);
            u->static_params.virt_mode = byte_val;
            u->static_params.is_static_params_updated = true;
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->static_params.virt_mode = %u\n", u->static_params.virt_mode);
        }
        break;
        case DAP_PROP_VIRT_FRONT_SPKR_ANG: {
            dbus_message_iter_get_basic(&variant_iter, &byte_val);
            u->static_params.front_angle = byte_val;
            u->static_params.is_static_params_updated = true;
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->static_params.front_angle = %u\n", u->static_params.front_angle);
        }
        break;
        case DAP_PROP_VIRT_SRND_SPKR_ANG: {
            dbus_message_iter_get_basic(&variant_iter, &byte_val);
            u->static_params.surr_angle = byte_val;
            u->static_params.is_static_params_updated = true;
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->static_params.surr_angle = %u\n", u->static_params.surr_angle);
        }
        break;
        case DAP_PROP_VIRT_HEIGHT_SPKR_ANG: {
            dbus_message_iter_get_basic(&variant_iter, &byte_val);
            u->static_params.height_angle = byte_val;
            u->static_params.is_static_params_updated = true;
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->static_params.height_angle = %u\n", u->static_params.height_angle);
        }
        break;
        case DAP_PROP_VIRT_REAR_HEIGHT_SPKR_ANG: {
            dbus_message_iter_get_basic(&variant_iter, &byte_val);
            u->static_params.rear_height_angle = byte_val;
            u->static_params.is_static_params_updated = true;
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->static_params.rear_height_angle = %u\n", u->static_params.rear_height_angle);
        }
        break;
        case DAP_PROP_VIRT_REAR_SRND_SPKR_ANG: {
            dbus_message_iter_get_basic(&variant_iter, &byte_val);
            u->static_params.rear_surr_angle = byte_val;
            u->static_params.is_static_params_updated = true;
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->static_params.rear_surr_angle = %u\n", u->static_params.rear_surr_angle);
        }
        break;
        case DAP_PROP_MODE: {
            dbus_message_iter_get_basic(&variant_iter, &byte_val);
            if (byte_val > DATMOS_DAP_CUSTOM_D) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Incorrect mode setting, %u\n", byte_val);
            } else if (byte_val > DATMOS_DAP_OFF && !u->static_params.xml_file_success ) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "This mode selection requires xml file, %u\n", byte_val);
            } else {
                u->dynamic_params.mode = byte_val;
                g_object_set(G_OBJECT(comp_holder->dap), "dap-profile", u->dynamic_params.mode, NULL );
                GST_CAT_DEBUG(GST_CAT_DEFAULT,"dap-profile property set to %d\n ", u->dynamic_params.mode);
                if(!u->static_params.xml_file_success)
                    init_properties_by_mode(u, comp_holder, u->dynamic_params.mode);
            }
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_MODE_VMCAL: {
            int volume_modeler_calibration ;
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.vmcal);
            volume_modeler_calibration = (int) (u->dynamic_params.vmcal
                                                 * (1 << QAP_DAP_CPDP_VOLUME_MODELER_CALIBRATION_FRAC_BITS));
            g_object_set(G_OBJECT(comp_holder->dap), "volume-modeler-calibration", volume_modeler_calibration, NULL);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.vmcal = %lf\n", u->dynamic_params.vmcal);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_HEIGHT_FILTER_EN: {
            int32_t height_filter_mode;
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.b_height_filter);
            height_filter_mode = get_dap_height_filter_mode(u->static_params.speakers, u->static_params.virt_mode,
                                                               u->dynamic_params.b_height_filter);
            g_object_set(G_OBJECT(comp_holder->dap), "height-filter", height_filter_mode, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "ht filter en val = %u\n", u->dynamic_params.b_height_filter);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_UPDATED_SPKR_PRESENCE_MASK: {
            dbus_message_iter_get_basic(&variant_iter, &u->static_params.updated_speakers);
            uint64_t spkr_mask = &u->static_params.updated_speakers;
            GST_CAT_DEBUG(GST_CAT_DEFAULT," Recieved channel mask " );
            GST_CAT_DEBUG(GST_CAT_DEFAULT," Speaker-mask will be updated in next playback");
            u->static_params.is_speakers_updated = true;
            u->static_params.is_static_params_updated=true;
        }
        break;
        case DAP_PROP_DLB_SURROUND_MODE: {
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.b_surroundmode);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Surround Mode = %d\n", u->dynamic_params.b_surroundmode);
            if (comp_holder->is_dap_plugin_available) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Surround Mode %d", u->dynamic_params.b_surroundmode);
                g_object_set(G_OBJECT(comp_holder->dap), "surround-decoder-enable", u->dynamic_params.b_surroundmode, NULL );
                property_changed(conn, property, DBUS_TYPE_BOOLEAN, &u->dynamic_params.b_surroundmode, property_interface, 1);
            } else {
                r = DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
        }
        dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
        return r;
        case DAP_PROP_DLB_SURROUND_CENTER_SPREAD: {
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.b_surroundcenterspread);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Surround Center Spread = %d\n", u->dynamic_params.b_surroundcenterspread);
            if (comp_holder->is_dap_plugin_available) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Surround Center Spread %d", u->dynamic_params.b_surroundcenterspread);
                g_object_set(G_OBJECT(comp_holder->dap), "surround-decoder-center-spreading-enable", u->dynamic_params.b_surroundcenterspread, NULL );
                property_changed(conn, property, DBUS_TYPE_BOOLEAN, &u->dynamic_params.b_surroundcenterspread, property_interface, 1);
            } else {
                r = DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
        }
        dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
        return r;
        case DAP_PROP_PULSE_SINK_DEVICE: {
            const char *pulsesink_device_name;

            dbus_message_iter_get_basic(&variant_iter, &pulsesink_device_name);

            GST_CAT_DEBUG(GST_CAT_DEFAULT, "set pulsesink device = %s", pulsesink_device_name);
            gst_element_set_state(app_ctx->pipeline, GST_STATE_READY);
            g_object_set(G_OBJECT(app_ctx->pulsesink), "device", pulsesink_device_name, NULL );
            gst_element_set_state(app_ctx->pipeline, GST_STATE_PLAYING);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "pulsesink device is set to %s", pulsesink_device_name);

            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );

            if (reply)
                dbus_message_unref(reply);

            return r;
        }
        break;
        case DAP_PROP_SURROUND_BOOST: {
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.surround_boost);
            g_object_set(G_OBJECT(comp_holder->dap), "surround-boost", u->dynamic_params.surround_boost, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "surround boost = %u\n", u->dynamic_params.surround_boost);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_XML_FILE: {
            const char *dap_property_value_string;
            dbus_message_iter_get_basic(&variant_iter, &dap_property_value_string);
            u->static_params.is_static_params_updated = true;
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "set xml file as = %s", dap_property_value_string);
            u->static_params.xml_file_set = true;
            strlcpy(u->static_params.xml_file_name, dap_property_value_string, MAX_XML_FILE_NAME_LENGTH);
        }
        break;
        case DAP_PROP_ENDPOINT_NAME: {
            const char *dap_property_value_string;
            dbus_message_iter_get_basic(&variant_iter, &dap_property_value_string);
            u->static_params.is_static_params_updated = true;
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "set endpoint name as = %s", dap_property_value_string);
            u->static_params.endpoint_name_set = true;
            strlcpy(u->static_params.endpoint_name, dap_property_value_string, MAX_ENDPOINT_NAME_LENGTH);
        }
        break;
        case DAP_PROP_VOLUME_MODELER_EN: {
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.b_volume_modeler);
            g_object_set(G_OBJECT(comp_holder->dap), "volume-modeler-enable", u->dynamic_params.b_volume_modeler, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.b_volume_modeler = %u\n", u->dynamic_params.b_volume_modeler);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_CALIBRATION_BOOST: {
            dbus_message_iter_get_basic(&variant_iter, &byte_val);
            u->dynamic_params.volume_cal_boost = byte_val;
            g_object_set(G_OBJECT(comp_holder->dap), "calibration-boost", u->dynamic_params.volume_cal_boost, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.volume_cal_boost = %u\n", u->dynamic_params.volume_cal_boost);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_VOLMAX_BOOST: {
            dbus_message_iter_get_basic(&variant_iter, &byte_val);
            u->dynamic_params.vol_max_boost = byte_val;
            g_object_set(G_OBJECT(comp_holder->dap), "volume-boost", u->dynamic_params.vol_max_boost, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.vol_max_boost = %u\n", u->dynamic_params.vol_max_boost);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_PRE_GAIN: {
            dbus_message_iter_get_basic(&variant_iter, &int_val);
            u->dynamic_params.pregain = int_val;
            g_object_set(G_OBJECT(comp_holder->dap), "pregain", u->dynamic_params.pregain, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.pregain = %d\n", u->dynamic_params.pregain);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_POST_GAIN: {
            dbus_message_iter_get_basic(&variant_iter, &int_val);
            u->dynamic_params.post_gain = int_val;
            g_object_set(G_OBJECT(comp_holder->dap), "post-gain", u->dynamic_params.post_gain, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.post_gain = %d\n", u->dynamic_params.post_gain);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_SYSTEM_GAIN: {
            dbus_message_iter_get_basic(&variant_iter, &int_val);
            u->dynamic_params.system_gain = int_val;
            g_object_set(G_OBJECT(comp_holder->dap), "system-gain", u->dynamic_params.system_gain, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.system_gain = %d\n", u->dynamic_params.system_gain);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_BASS_EXTRACTION_EN: {
            dbus_message_iter_get_basic(&variant_iter, &u->static_params.b_bass_extraction_enable);
             u->static_params.is_static_params_updated = true;
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->static_params.b_bass_extraction = %u\n", u->static_params.b_bass_extraction_enable);
        }
        break;
        case DAP_PROP_BASS_CUTOFF_FREQ: {
            dbus_message_iter_get_basic(&variant_iter, &int_val);
            u->static_params.bass_cutoff = int_val;
            u->static_params.is_static_params_updated = true;
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->static_params.bass_cutoff = %d\n", u->static_params.bass_cutoff);
        }
        break;
        case DAP_PROP_BASS_LFE_GAIN: {
            dbus_message_iter_get_basic(&variant_iter, &int_val);
            u->static_params.bass_lfe_gain = int_val;
            u->static_params.is_static_params_updated = true;
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->static_params.bass_lfe_gain = %d\n", u->static_params.bass_lfe_gain);
        }
        break;
        case DAP_PROP_MEDIA_INTELLIGENCE_EN: {
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.b_media_intelligence);
            g_object_set(G_OBJECT(comp_holder->dap), "disable-mi-process", u->dynamic_params.b_media_intelligence, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.b_media_intelligence = %u\n", u->dynamic_params.b_media_intelligence);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_DIALOG_ENHANCER_EN: {
            dialog_enhancer_t de_var = {0};
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.b_dialog_enhancer);
            de_var.dialog_enhancer_enable = u->dynamic_params.b_dialog_enhancer;
            de_var.is_valid_de_en = 1;
            g_object_set(G_OBJECT(comp_holder->dap), "dialog-enhancer", &de_var, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.b_dialog_enhancer = %u\n", u->dynamic_params.b_dialog_enhancer);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_DIALOG_AMOUNT: {
            dialog_enhancer_t de_var = {0};
            dbus_message_iter_get_basic(&variant_iter, &byte_val);
            u->dynamic_params.dialog_enhancer_amount = byte_val;
            de_var.dialog_enhance_amt = u->dynamic_params.dialog_enhancer_amount;
            de_var.is_valid_de_amt = 1;
            g_object_set(G_OBJECT(comp_holder->dap), "dialog-enhancer", &de_var, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.dialog_enhancer_amount = %u\n", u->dynamic_params.dialog_enhancer_amount);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_DIALOG_DUCKING: {
            dialog_enhancer_t de_var = {0};
            dbus_message_iter_get_basic(&variant_iter, &byte_val);
            u->dynamic_params.dialog_enhancer_ducking = byte_val;
            de_var.dialog_enhance_ducking_amt = u->dynamic_params.dialog_enhancer_ducking;
            de_var.is_valid_de_ducking = 1;
            g_object_set(G_OBJECT(comp_holder->dap), "dialog-enhancer", &de_var, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.dialog_enhancer_ducking = %u\n", u->dynamic_params.dialog_enhancer_ducking);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_AUDIO_REG_EN: {
            audio_regulator_t reg = {0};
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.audio_regulator_en);
            reg.regulator_enable = u->dynamic_params.audio_regulator_en;
            reg.is_valid_regulator_enable = 1;
            g_object_set(G_OBJECT(comp_holder->dap), "audio-regulator", &reg, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.audio_regulator_en = %u\n", u->dynamic_params.audio_regulator_en);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_AUDIO_REG_RELAXATION_AMOUNT: {
            audio_regulator_t reg = {0};
            dbus_message_iter_get_basic(&variant_iter, &byte_val);
            u->dynamic_params.audio_regulator_relaxation_amount = byte_val;
            reg.regulator_relaxation_amount = u->dynamic_params.audio_regulator_relaxation_amount;
            reg.is_valid_regulator_relaxation_amount = 1;
            g_object_set(G_OBJECT(comp_holder->dap), "audio-regulator", &reg, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.audio_regulator_relaxation_amount = %u\n", u->dynamic_params.audio_regulator_relaxation_amount);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_AUDIO_REG_SPEAKER_DISTORTION_EN: {
            audio_regulator_t reg = {0};
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.audio_regulator_speaker_dist_en);
            reg.regulator_speaker_dist_enable = u->dynamic_params.audio_regulator_speaker_dist_en;
            reg.is_valid_regulator_speaker_dist_enable = 1;
            g_object_set(G_OBJECT(comp_holder->dap), "audio-regulator", &reg, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.audio_regulator_speaker_dist_en = %u\n", u->dynamic_params.audio_regulator_speaker_dist_en);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_AUDIO_REG_TIMBRE_PRESERVATION: {
            audio_regulator_t reg = {0};
            dbus_message_iter_get_basic(&variant_iter, &byte_val);
            u->dynamic_params.audio_regulator_timbre_preservation = byte_val;
            reg.regulator_timbre_preservation = u->dynamic_params.audio_regulator_timbre_preservation;
            reg.is_valid_regulator_timbre_preservation = 1;
            g_object_set(G_OBJECT(comp_holder->dap), "audio-regulator", &reg, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.audio_regulator_timbre_preservation= %u\n", u->dynamic_params.audio_regulator_timbre_preservation);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_VOLUME_LEVELER_EN: {
            volume_leveler_t volume = {0};
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.volume_leveler_en);
            volume.volume_leveler_enable = u->dynamic_params.volume_leveler_en;
            volume.is_valid_vol_lev_en = 1;
            g_object_set(G_OBJECT(comp_holder->dap), "volume-leveler", &volume, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.volume_leveler_en = %u\n", u->dynamic_params.volume_leveler_en);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_VOLUME_LEVELER_AMOUNT: {
            volume_leveler_t volume = {0};
            dbus_message_iter_get_basic(&variant_iter, &byte_val);
            u->dynamic_params.volume_leveler_amount = byte_val;
            volume.volume_leveler_amount = u->dynamic_params.volume_leveler_amount;
            volume.is_valid_vol_lev_amt = 1;
            g_object_set(G_OBJECT(comp_holder->dap), "volume-leveler", &volume, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.volume_leveler_amount = %u\n", u->dynamic_params.volume_leveler_amount);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_VOLUME_LEVELER_IN_TARGET: {
            volume_leveler_t volume = {0};
            dbus_message_iter_get_basic(&variant_iter, &int_val);
            u->dynamic_params.volume_leveler_in_target = int_val;
            volume.volume_leveler_in_target = u->dynamic_params.volume_leveler_in_target;
            volume.is_valid_vol_lev_in_target = 1;
            g_object_set(G_OBJECT(comp_holder->dap), "volume-leveler", &volume, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.volume_leveler_in_target = %d\n", u->dynamic_params.volume_leveler_in_target);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_VOLUME_LEVELER_OUT_TARGET: {
            volume_leveler_t volume = {0};
            dbus_message_iter_get_basic(&variant_iter, &int_val);
            u->dynamic_params.volume_leveler_out_target = int_val;
            volume.volume_leveler_out_target = u->dynamic_params.volume_leveler_out_target;
            volume.is_valid_vol_lev_out_target = 1;
            g_object_set(G_OBJECT(comp_holder->dap), "volume-leveler", &volume, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.volume_leveler_out_target = %d\n", u->dynamic_params.volume_leveler_out_target);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_IEQ_EN: {
            intelligent_equalizer_t ieq = {0};
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.intelligent_equalizer_en);
            ieq.ieq_en = u->dynamic_params.intelligent_equalizer_en;
            ieq.is_valid_ieq_en = 1;
            g_object_set(G_OBJECT(comp_holder->dap), "intelligent-equilizer", &ieq, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.intelligent_equalizer_en = %u\n", u->dynamic_params.intelligent_equalizer_en);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_IEQ_AMOUNT: {
            intelligent_equalizer_t ieq = {0};
            dbus_message_iter_get_basic(&variant_iter, &byte_val);
            u->dynamic_params.intelligent_equalizer_amount = byte_val;
            ieq.ieq_set = u->dynamic_params.intelligent_equalizer_amount;
            ieq.is_valid_ieq_set = 1;
            g_object_set(G_OBJECT(comp_holder->dap), "intelligent-equilizer", &ieq, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.intelligent_equalizer_amount = %u\n", u->dynamic_params.intelligent_equalizer_amount);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_MI_VOLUME_LEVELER_EN: {
            media_intelligence_t mi = {0};
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.mi_vol_leveler_en);
            mi.mi_vol_leveler_en = u->dynamic_params.mi_vol_leveler_en;
            mi.is_valid_mi_vol_leveler = 1;
            g_object_set(G_OBJECT(comp_holder->dap), "media-intelligence", &mi, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.mi_vol_leveler_en = %u\n", u->dynamic_params.mi_vol_leveler_en);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_MI_IEQ_EN: {
            media_intelligence_t mi = {0};
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.mi_ieq_en);
            mi.mi_ieq_en = u->dynamic_params.mi_ieq_en;
            mi.is_valid_mi_ieq = 1;
            g_object_set(G_OBJECT(comp_holder->dap), "media-intelligence", &mi, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.mi_ieq_en = %u\n", u->dynamic_params.mi_ieq_en);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_MI_DIALOG_ENHANCER_EN: {
            media_intelligence_t mi = {0};
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.mi_dialog_enhancer_en);
            mi.mi_dialog_enhancer_en = u->dynamic_params.mi_dialog_enhancer_en;
            mi.is_valid_mi_dialog_enhancer = 1;
            g_object_set(G_OBJECT(comp_holder->dap), "media-intelligence", &mi, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.mi_dialog_enhancer_en = %u\n", u->dynamic_params.mi_dialog_enhancer_en);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_MI_SURROUND_BOOST_EN: {
            media_intelligence_t mi = {0};
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.mi_surround_boost_en);
            mi.mi_surround_boost_en = u->dynamic_params.mi_surround_boost_en;
            mi.is_valid_mi_surround_boost = 1;
            g_object_set(G_OBJECT(comp_holder->dap), "media-intelligence", &mi, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.mi_surround_boost_en = %u\n", u->dynamic_params.mi_surround_boost_en);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_BASS_ENHANCEMENT_EN: {
            bass_enhancer_t bass_enhancer = {0};
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.b_bass_enhancement_enable);
            bass_enhancer.bass_enhancer_enable = u->dynamic_params.b_bass_enhancement_enable;
            bass_enhancer.is_valid_bass_enhancer_enable = 1;
            g_object_set(G_OBJECT(comp_holder->dap), "bass-enhancer", &bass_enhancer, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.b_bass_enhancement_enable = %u\n", u->dynamic_params.b_bass_enhancement_enable);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_BASS_ENHANCEMENT_BOOST: {
            bass_enhancer_t bass_enhancer = {0};
            dbus_message_iter_get_basic(&variant_iter, &int_val);
            u->dynamic_params.bass_enhancement_boost = int_val;
            bass_enhancer.bass_enhancer_boost_set = u->dynamic_params.bass_enhancement_boost;
            bass_enhancer.is_valid_bass_enhancer_boost_set = 1;
            g_object_set(G_OBJECT(comp_holder->dap), "bass-enhancer", &bass_enhancer, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.bass_enhancement_boost = %u\n", u->dynamic_params.bass_enhancement_boost);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_BASS_ENHANCEMENT_CUTOFF_FREQ: {
            bass_enhancer_t bass_enhancer = {0};
            dbus_message_iter_get_basic(&variant_iter, &int_val);
            u->dynamic_params.bass_enhancement_cutoff_freq = int_val;
            bass_enhancer.bass_enhancer_cutoff_freq = u->dynamic_params.bass_enhancement_cutoff_freq;
            bass_enhancer.is_valid_bass_enhancer_cutoff_freq = 1;
            g_object_set(G_OBJECT(comp_holder->dap), "bass-enhancer", &bass_enhancer, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.bass_enhancement_cutoff_freq = %u\n", u->dynamic_params.bass_enhancement_cutoff_freq);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        case DAP_PROP_BASS_ENHANCEMENT_WIDTH: {
            bass_enhancer_t bass_enhancer = {0};
            dbus_message_iter_get_basic(&variant_iter, &int_val);
            u->dynamic_params.bass_enhancement_width = int_val;
            bass_enhancer.bass_enhancer_width_set = u->dynamic_params.bass_enhancement_width;
            bass_enhancer.is_valid_bass_enhancer_width_set = 1;
            g_object_set(G_OBJECT(comp_holder->dap), "bass-enhancer", &bass_enhancer, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "u->dynamic_params.bass_enhancement_width = %u\n", u->dynamic_params.bass_enhancement_width);
            dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL );
            return r;
        }
        break;
        default: {
            return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
        }
    }

    reply = dbus_message_new_method_return(msg);
    dbus_connection_send(conn, reply, NULL);

    finish: if (reply)
        dbus_message_unref(reply);

    return r;
}

static const char *signature_from_basic_type (int type)
{
    switch (type) {
        case DBUS_TYPE_BOOLEAN: {
            return DBUS_TYPE_BOOLEAN_AS_STRING;
        }
        case DBUS_TYPE_BYTE: {
            return DBUS_TYPE_BYTE_AS_STRING;
        }
        case DBUS_TYPE_INT16: {
            return DBUS_TYPE_INT16_AS_STRING;
        }
        case DBUS_TYPE_UINT16: {
            return DBUS_TYPE_UINT16_AS_STRING;
        }
        case DBUS_TYPE_INT32: {
            return DBUS_TYPE_INT32_AS_STRING;
        }
        case DBUS_TYPE_UINT32: {
            return DBUS_TYPE_UINT32_AS_STRING;
        }
        case DBUS_TYPE_INT64: {
            return DBUS_TYPE_INT64_AS_STRING;
        }
        case DBUS_TYPE_UINT64: {
            return DBUS_TYPE_UINT64_AS_STRING;
        }
        case DBUS_TYPE_DOUBLE: {
            return DBUS_TYPE_DOUBLE_AS_STRING;
        }
        case DBUS_TYPE_STRING: {
            return DBUS_TYPE_STRING_AS_STRING;
        }
        case DBUS_TYPE_OBJECT_PATH: {
            return DBUS_TYPE_OBJECT_PATH_AS_STRING;
        }
        case DBUS_TYPE_SIGNATURE: {
            return DBUS_TYPE_SIGNATURE_AS_STRING;
        }
        default: {
            return "variant not found";
        }
    }
}

void dlb_dbus_append_basic_variant (DBusMessageIter *iter, int type, void *data)
{
    DBusMessageIter variant_iter;

    assert(iter);
    assert(dbus_type_is_basic(type));
    assert(data);

    assert(dbus_message_iter_open_container(iter, DBUS_TYPE_VARIANT, signature_from_basic_type(type), &variant_iter));
    assert(dbus_message_iter_append_basic(&variant_iter, type, data));
    assert(dbus_message_iter_close_container(iter, &variant_iter));
}

void dlb_dbus_append_basic_variant_dict_entry (DBusMessageIter *iter, const char *key, int type, void *data)
{
    DBusMessageIter new_entry_iter;

    assert(iter);
    assert(key);
    assert(dbus_type_is_basic(type));
    assert(data);

    assert(dbus_message_iter_open_container(iter, DBUS_TYPE_STRUCT, NULL, &new_entry_iter));
    assert(dbus_message_iter_append_basic(&new_entry_iter, DBUS_TYPE_STRING, &key));
    dlb_dbus_append_basic_variant(&new_entry_iter, type, data);
    assert(dbus_message_iter_close_container(iter, &new_entry_iter));
}

void dlb_dbus_send_basic_variant_reply (DBusConnection *c, DBusMessage *in_reply_to, int type, void *data)
{
    DBusMessage *reply = NULL;
    DBusMessageIter msg_iter;
    DBusMessageIter variant_iter;

    assert(c);
    assert(in_reply_to);
    assert(dbus_type_is_basic(type));
    assert(data);

    assert((reply = dbus_message_new_method_return(in_reply_to)));
    dbus_message_iter_init_append(reply, &msg_iter);
    assert(dbus_message_iter_open_container(&msg_iter, DBUS_TYPE_VARIANT, signature_from_basic_type(type),
                                            &variant_iter));
    assert(dbus_message_iter_append_basic(&variant_iter, type, data));
    assert(dbus_message_iter_close_container(&msg_iter, &variant_iter));
    assert(dbus_connection_send(c, reply, NULL));
    dbus_message_unref(reply);
}

DBusHandlerResult dap_get_property (DBusConnection *conn, DBusMessage *msg, void *userdata)
{

    const char *dap_property_string = NULL;
    DBusMessageIter msg_iter;
    dbus_bool_t dap_property_value_bool;
    dbus_uint64_t dap_property_value_uint64;
    char* dap_property_value_string;
    double dap_property_value_double;
    unsigned char dap_property_value_byte;
    int32_t dap_property_value_int;
    int16_t prop_range = 0;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) userdata;
    decoder_bin_t *comp_holder = (decoder_bin_t *) &app_ctx->decoder_components;
    struct dap_dbus_handle * u = (struct dap_dbus_handle *) &app_ctx->dap_props;
    const char* property;

    assert(conn);
    assert(msg);
    assert(u);
    assert(dbus_message_iter_init(msg, &msg_iter));
    assert(dbus_message_iter_next(&msg_iter));

    dbus_message_iter_get_basic(&msg_iter, &dap_property_string);

    for (prop_range = 0; prop_range < DAP_PROP_COUNT; prop_range++) {
        if (strcmp(dap_property_handlers[prop_range].property_name, dap_property_string) == 0) {
            break;
        }
    }

    if (!comp_holder->is_dap_plugin_available) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "dap_plugin NOT available, returning DBUS_HANDLER_RESULT_NOT_YET_HANDLED\n");
        return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }

    switch (prop_range) {
        case DAP_PROP_DLB_SURROUND_MODE:
            g_object_get(G_OBJECT(comp_holder->dap), "surround-decoder-enable", &dap_property_value_bool, NULL );
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
        break;
        case DAP_PROP_VLAMP_EN:
            dap_property_value_bool = u->dynamic_params.b_vlamp;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
        break;
        case DAP_PROP_VIRTUALIZATION_MODE:
            g_object_get(G_OBJECT(comp_holder->dap), "virtualizer-enable", &dap_property_value_byte, NULL );
            if (u->static_params.is_static_params_updated && (dap_property_value_byte != u->static_params.virt_mode)) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Value of static property will be updated after the current playback is concluded\n");
            }
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BYTE, &dap_property_value_byte);
        break;
        case DAP_PROP_VIRT_FRONT_SPKR_ANG: {
            virtualizer_t *virtualizer = NULL;
            g_object_get(G_OBJECT(comp_holder->dap), "virtualizer", &virtualizer, NULL );
            if (!virtualizer) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Could not retrive propety from DAP\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            dap_property_value_byte = virtualizer->virtualizer_front_speaker_angle;
            if (u->static_params.is_static_params_updated && (dap_property_value_byte != u->static_params.front_angle)) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Value of static property will be updated after the current playback is concluded\n");
            }
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BYTE, &dap_property_value_byte);
        }
        break;
        case DAP_PROP_VIRT_SRND_SPKR_ANG: {
            virtualizer_t *virtualizer = NULL;
            g_object_get(G_OBJECT(comp_holder->dap), "virtualizer", &virtualizer, NULL);
            if (!virtualizer) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Could not retrive propety from DAP\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            dap_property_value_byte = virtualizer->virtualizer_surround_speaker_angle;
            if (u->static_params.is_static_params_updated && (dap_property_value_byte != u->static_params.surr_angle)) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Value of static property will be updated after the current playback is concluded\n");
            }
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BYTE, &dap_property_value_byte);
        }
        break;
        case DAP_PROP_VIRT_HEIGHT_SPKR_ANG: {
            virtualizer_t *virtualizer = NULL;
            g_object_get(G_OBJECT(comp_holder->dap), "virtualizer", &virtualizer, NULL);
            if (!virtualizer) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Could not retrive propety from DAP\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            dap_property_value_byte = virtualizer->virtualizer_height_speaker_angle;
            if (u->static_params.is_static_params_updated && (dap_property_value_byte != u->static_params.height_angle)) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Value of static property will be updated after the current playback is concluded\n");
            }
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BYTE, &dap_property_value_byte);
        }
        break;
        case DAP_PROP_VIRT_REAR_HEIGHT_SPKR_ANG: {
            virtualizer_t *virtualizer = NULL;
            g_object_get(G_OBJECT(comp_holder->dap), "virtualizer", &virtualizer, NULL);
            if (!virtualizer) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Could not retrive propety from DAP\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            dap_property_value_byte = virtualizer->virtualizer_rear_height_speaker_angle;
            if (u->static_params.is_static_params_updated && (dap_property_value_byte != u->static_params.rear_height_angle)) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Value of static property will be updated after the current playback is concluded\n");
            }
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BYTE, &dap_property_value_byte);
        }
        break;
        case DAP_PROP_VIRT_REAR_SRND_SPKR_ANG: {
            virtualizer_t *virtualizer = NULL;
            g_object_get(G_OBJECT(comp_holder->dap), "virtualizer", &virtualizer, NULL);
            if (!virtualizer) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Could not retrive propety from DAP\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            dap_property_value_byte = virtualizer->virtualizer_rear_surround_speaker_angle;
            if (u->static_params.is_static_params_updated && (dap_property_value_byte != u->static_params.rear_surr_angle)) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Value of static property will be updated after the current playback is concluded\n");
            }
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BYTE, &dap_property_value_byte);
        }
        break;
        case DAP_PROP_MODE:
            // DAP profile value in DAP context is updated only if xml file is parsed
            // If xml file is not parsed, DAP profile value is displayed from loop_back_app context
            if(!u->static_params.xml_file_success)
                dap_property_value_byte = u->dynamic_params.mode;
            else
                g_object_get(G_OBJECT(comp_holder->dap), "dap-profile", &dap_property_value_byte, NULL );
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BYTE, &dap_property_value_byte);
        break;
        case DAP_PROP_MODE_VMCAL:
            g_object_get(G_OBJECT(comp_holder->dap), "volume-modeler-calibration", &dap_property_value_int, NULL);
            dap_property_value_double = ((double)dap_property_value_int/(1 << QAP_DAP_CPDP_VOLUME_MODELER_CALIBRATION_FRAC_BITS));
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_DOUBLE, &dap_property_value_double);
        break;
        case DAP_PROP_HEIGHT_FILTER_EN:
            g_object_get(G_OBJECT(comp_holder->dap), "height-filter", &dap_property_value_int, NULL );
            dap_property_value_bool = get_dap_height_filter_enabled(u->static_params.speakers, u->static_params.virt_mode, dap_property_value_int);
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
        break;
        case DAP_PROP_UPDATED_SPKR_PRESENCE_MASK:
            g_object_get(G_OBJECT(comp_holder->dap), "output-speaker-mask", &dap_property_value_uint64, NULL );
            if (u->static_params.is_static_params_updated && (dap_property_value_uint64 != u->static_params.updated_speakers)) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Value of static property will be updated after the current playback is concluded\n");
            }
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_UINT64, &dap_property_value_uint64);
        break;
        case DAP_PROP_PULSE_SINK_DEVICE: {
            sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) userdata;
            gchar *strval;

            g_object_get(G_OBJECT(app_ctx->pulsesink), "device", &strval, NULL);
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_STRING, &strval);
            g_free (strval);
        }
        break;
        case DAP_PROP_DLB_SURROUND_CENTER_SPREAD:
            g_object_get(G_OBJECT(comp_holder->dap), "surround-decoder-center-spreading-enable", &dap_property_value_bool, NULL );
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
        break;
        case DAP_PROP_SURROUND_BOOST:
            g_object_get(G_OBJECT(comp_holder->dap), "surround-boost", &dap_property_value_byte, NULL );
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BYTE, &dap_property_value_byte);
        break;
        case DAP_PROP_XML_FILE: {
            dap_property_value_string = u->static_params.xml_file_name;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_STRING, &dap_property_value_string);
        }
        break;
        case DAP_PROP_ENDPOINT_NAME: {
            dap_property_value_string = u->static_params.endpoint_name;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_STRING, &dap_property_value_string);
        }
        break;
        case DAP_PROP_VOLUME_MODELER_EN:
            g_object_get(G_OBJECT(comp_holder->dap), "volume-modeler-enable", &dap_property_value_bool, NULL );
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
        break;
        case DAP_PROP_CALIBRATION_BOOST: {
            g_object_get(G_OBJECT(comp_holder->dap), "calibration-boost", &dap_property_value_byte, NULL );
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BYTE, &dap_property_value_byte);
        }
        break;
        case DAP_PROP_VOLMAX_BOOST: {
            g_object_get(G_OBJECT(comp_holder->dap), "volume-boost", &dap_property_value_byte, NULL );
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BYTE, &dap_property_value_byte);
        }
        break;
        case DAP_PROP_PRE_GAIN: {
            g_object_get(G_OBJECT(comp_holder->dap), "pregain", &dap_property_value_int, NULL );
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dap_property_value_int);
        }
        break;
        case DAP_PROP_POST_GAIN: {
            g_object_get(G_OBJECT(comp_holder->dap), "post-gain", &dap_property_value_int, NULL );
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dap_property_value_int);
        }
        break;
        case DAP_PROP_SYSTEM_GAIN: {
            g_object_get(G_OBJECT(comp_holder->dap), "system-gain", &dap_property_value_int, NULL );
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dap_property_value_int);
        }
        break;
        case DAP_PROP_BASS_EXTRACTION_EN: {
            g_object_get(G_OBJECT(comp_holder->dap), "bass-extraction-enable", &dap_property_value_bool, NULL );
            if (u->static_params.is_static_params_updated && (dap_property_value_bool != u->static_params.b_bass_extraction_enable)) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Value of static property will be updated after the current playback is concluded\n");
            }
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
        }
        break;
        case DAP_PROP_BASS_CUTOFF_FREQ: {
            g_object_get(G_OBJECT(comp_holder->dap), "bass-extraction-cutoff-freq", &dap_property_value_int, NULL );
            if (u->static_params.is_static_params_updated && (dap_property_value_int != u->static_params.bass_cutoff)) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Value of static property will be updated after the current playback is concluded\n");
            }
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dap_property_value_int);
        }
        break;
        case DAP_PROP_BASS_LFE_GAIN: {
            g_object_get(G_OBJECT(comp_holder->dap), "bass-extraction-lfe-gain", &dap_property_value_int, NULL );
            if (u->static_params.is_static_params_updated && (dap_property_value_int != u->static_params.bass_lfe_gain)) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Value of static property will be updated after the current playback is concluded\n");
            }
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dap_property_value_int);
        }
        break;
        case DAP_PROP_MEDIA_INTELLIGENCE_EN:
            g_object_get(G_OBJECT(comp_holder->dap), "disable-mi-process", &dap_property_value_bool, NULL );
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
        break;
        case DAP_PROP_DIALOG_ENHANCER_EN: {
            dialog_enhancer_t *de_var = NULL;
            g_object_get(G_OBJECT(comp_holder->dap), "dialog-enhancer", &de_var, NULL );
            if (!de_var) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Could not retrive propety from DAP\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            dap_property_value_bool = de_var->dialog_enhancer_enable;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
        }
        break;
        case DAP_PROP_DIALOG_AMOUNT: {
            dialog_enhancer_t *de_var = NULL;
            g_object_get(G_OBJECT(comp_holder->dap), "dialog-enhancer", &de_var, NULL );
            if (!de_var) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Could not retrive propety from DAP\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            dap_property_value_byte = de_var->dialog_enhance_amt;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BYTE, &dap_property_value_byte);
        }
        break;
        case DAP_PROP_DIALOG_DUCKING: {
            dialog_enhancer_t *de_var = NULL;
            g_object_get(G_OBJECT(comp_holder->dap), "dialog-enhancer", &de_var, NULL );
            if (!de_var) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Could not retrive propety from DAP\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            dap_property_value_byte = de_var->dialog_enhance_ducking_amt;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BYTE, &dap_property_value_byte);
        }
        break;
        case DAP_PROP_AUDIO_REG_EN: {
            audio_regulator_t *reg = NULL;
            g_object_get(G_OBJECT(comp_holder->dap), "audio-regulator", &reg, NULL );
            if (!reg) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Could not retrive propety from DAP\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            dap_property_value_bool = reg->regulator_enable;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
        }
        break;
        case DAP_PROP_AUDIO_REG_RELAXATION_AMOUNT: {
            audio_regulator_t *reg = NULL;
            g_object_get(G_OBJECT(comp_holder->dap), "audio-regulator", &reg, NULL );
            if (!reg) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Could not retrive propety from DAP\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            dap_property_value_byte = reg->regulator_relaxation_amount;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BYTE, &dap_property_value_byte);
        }
        break;
        case DAP_PROP_AUDIO_REG_SPEAKER_DISTORTION_EN: {
            audio_regulator_t *reg = NULL;
            g_object_get(G_OBJECT(comp_holder->dap), "audio-regulator", &reg, NULL );
            if (!reg) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Could not retrive propety from DAP\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            dap_property_value_bool = reg->regulator_speaker_dist_enable;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
        }
        break;
        case DAP_PROP_AUDIO_REG_TIMBRE_PRESERVATION: {
            audio_regulator_t *reg = NULL;
            g_object_get(G_OBJECT(comp_holder->dap), "audio-regulator", &reg, NULL );
            if (!reg) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Could not retrive propety from DAP\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            dap_property_value_byte = reg->regulator_timbre_preservation;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BYTE, &dap_property_value_byte);
        }
        break;
        case DAP_PROP_VOLUME_LEVELER_EN: {
            volume_leveler_t *volume = NULL;
            g_object_get(G_OBJECT(comp_holder->dap), "volume-leveler", &volume, NULL );
            if (!volume) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Could not retrive propety from DAP\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            dap_property_value_bool = volume->volume_leveler_enable;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
        }
        break;
        case DAP_PROP_VOLUME_LEVELER_AMOUNT: {
            volume_leveler_t *volume = NULL;
            g_object_get(G_OBJECT(comp_holder->dap), "volume-leveler", &volume, NULL );
            if (!volume) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Could not retrive propety from DAP\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            dap_property_value_byte = volume->volume_leveler_amount;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BYTE, &dap_property_value_byte);
        }
        break;

        case DAP_PROP_VOLUME_LEVELER_IN_TARGET: {
            volume_leveler_t *volume = NULL;
            g_object_get(G_OBJECT(comp_holder->dap), "volume-leveler", &volume, NULL );
            if (!volume) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Could not retrive propety from DAP\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            dap_property_value_int = volume->volume_leveler_in_target;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dap_property_value_int);
        }
        break;
        case DAP_PROP_VOLUME_LEVELER_OUT_TARGET: {
            volume_leveler_t *volume = NULL;
            g_object_get(G_OBJECT(comp_holder->dap), "volume-leveler", &volume, NULL );
            if (!volume) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Could not retrive propety from DAP\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            dap_property_value_int = volume->volume_leveler_out_target;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dap_property_value_int);
        }
        break;
        case DAP_PROP_IEQ_EN: {
            intelligent_equalizer_t *ieq = NULL;
            g_object_get(G_OBJECT(comp_holder->dap), "intelligent-equilizer", &ieq, NULL );
            if (!ieq) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Could not retrive propety from DAP\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            dap_property_value_bool = ieq->ieq_en;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
        }
        break;
        case DAP_PROP_IEQ_AMOUNT: {
            intelligent_equalizer_t *ieq = NULL;
            g_object_get(G_OBJECT(comp_holder->dap), "intelligent-equilizer", &ieq, NULL );
            if (!ieq) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Could not retrive propety from DAP\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            dap_property_value_byte = ieq->ieq_set;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BYTE, &dap_property_value_byte);
        }
        break;
        case DAP_PROP_MI_VOLUME_LEVELER_EN: {
            media_intelligence_t *mi = NULL;
            g_object_get(G_OBJECT(comp_holder->dap), "media-intelligence", &mi, NULL );
            if (!mi) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Could not retrive propety from DAP\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            dap_property_value_bool = mi->mi_vol_leveler_en;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
        }
        break;
        case DAP_PROP_MI_IEQ_EN: {
            media_intelligence_t *mi = NULL;
            g_object_get(G_OBJECT(comp_holder->dap), "media-intelligence", &mi, NULL );
            if (!mi) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Could not retrive propety from DAP\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            dap_property_value_bool = mi->mi_ieq_en;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
        }
        break;
        case DAP_PROP_MI_DIALOG_ENHANCER_EN: {
            media_intelligence_t *mi = NULL;
            g_object_get(G_OBJECT(comp_holder->dap), "media-intelligence", &mi, NULL );
            if (!mi) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Could not retrive propety from DAP\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            dap_property_value_bool = mi->mi_dialog_enhancer_en;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
        }
        break;
        case DAP_PROP_MI_SURROUND_BOOST_EN: {
            media_intelligence_t *mi = NULL;
            g_object_get(G_OBJECT(comp_holder->dap), "media-intelligence", &mi, NULL );
            if (!mi) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Could not retrive propety from DAP\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            dap_property_value_bool = mi->mi_surround_boost_en;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
        }
        break;
        case DAP_PROP_BASS_ENHANCEMENT_EN: {
            bass_enhancer_t *bass_enhancer = NULL;
            g_object_get(G_OBJECT(comp_holder->dap), "bass-enhancer", &bass_enhancer, NULL );
            if (!bass_enhancer) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Could not retrive propety from DAP\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            dap_property_value_bool = bass_enhancer->bass_enhancer_enable;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
        }
        break;
        case DAP_PROP_BASS_ENHANCEMENT_BOOST: {
            bass_enhancer_t *bass_enhancer = NULL;
            g_object_get(G_OBJECT(comp_holder->dap), "bass-enhancer", &bass_enhancer, NULL );
            if (!bass_enhancer) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Could not retrive propety from DAP\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            dap_property_value_int = bass_enhancer->bass_enhancer_boost_set;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dap_property_value_int);
        }
        break;
        case DAP_PROP_BASS_ENHANCEMENT_CUTOFF_FREQ: {
            bass_enhancer_t *bass_enhancer = NULL;
            g_object_get(G_OBJECT(comp_holder->dap), "bass-enhancer", &bass_enhancer, NULL );
            if (!bass_enhancer) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Could not retrive propety from DAP\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            dap_property_value_int = bass_enhancer->bass_enhancer_cutoff_freq;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dap_property_value_int);
        }
        break;
        case DAP_PROP_BASS_ENHANCEMENT_WIDTH: {
            bass_enhancer_t *bass_enhancer = NULL;
            g_object_get(G_OBJECT(comp_holder->dap), "bass-enhancer", &bass_enhancer, NULL );
            if (!bass_enhancer) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Could not retrive propety from DAP\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            dap_property_value_int = bass_enhancer->bass_enhancer_width_set;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dap_property_value_int);
        }
        break;
        default: {
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "return DBUS_HANDLER_RESULT_NOT_YET_HANDLED\n");
            return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
        }
    }

}

DBusHandlerResult dap_get_all_properties (DBusConnection *conn, DBusMessage *msg, void *userdata)
{

    DBusMessage *reply = NULL;
    DBusMessageIter msg_iter, dict_iter;
    dbus_bool_t dap_property_value_bool;
    dbus_uint64_t dap_property_value_uint64;
    char* dap_property_value_string;
    double dap_property_value_double;
    unsigned char dap_property_value_byte;
    int32_t dap_property_value_int;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) userdata;
    decoder_bin_t *comp_holder = (decoder_bin_t *) &app_ctx->decoder_components;
    struct dap_dbus_handle * u = (struct dap_dbus_handle *) &app_ctx->dap_props;

    dialog_enhancer_t *de_var = NULL;
    audio_regulator_t *reg = NULL;
    volume_leveler_t *volume = NULL;
    bass_enhancer_t *bass_enhancer = NULL;
    media_intelligence_t *mi = NULL;
    intelligent_equalizer_t *ieq = NULL;
    virtualizer_t *virtualizer = NULL;

    assert(u);
    assert(conn);
    assert(msg);
    assert((reply = dbus_message_new_method_return(msg)));

    dbus_message_iter_init_append(reply, &msg_iter);

    if (!comp_holder->is_dap_plugin_available) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "dap_plugin NOT available, returning DBUS_HANDLER_RESULT_NOT_YET_HANDLED\n");
        return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }

    /* Add all properties to container */
    assert(dbus_message_iter_open_container(&msg_iter, DBUS_TYPE_ARRAY, "(sv)", &dict_iter));

    g_object_get(G_OBJECT(comp_holder->dap), "surround-decoder-enable", &dap_property_value_bool, NULL );
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_DLB_SURROUND_MODE].property_name,
                                             DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_VLAMP_EN].property_name,
                                             DBUS_TYPE_BOOLEAN, &u->dynamic_params.b_vlamp);

    g_object_get(G_OBJECT(comp_holder->dap), "virtualizer-enable", &dap_property_value_byte, NULL );
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_VIRTUALIZATION_MODE].property_name,
                                             DBUS_TYPE_BYTE, &dap_property_value_byte);

    // DAP profile value in DAP context is updated only if xml file is parsed
    // If xml file is not parsed, DAP profile value is displayed from loop_back_app context
    if(!u->static_params.xml_file_success)
        dap_property_value_byte = u->dynamic_params.mode;
    else
        g_object_get(G_OBJECT(comp_holder->dap), "dap-profile", &dap_property_value_byte, NULL );
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_MODE].property_name,
                                             DBUS_TYPE_BYTE, &dap_property_value_byte);

    g_object_get(G_OBJECT(comp_holder->dap), "volume-modeler-calibration", &dap_property_value_int, NULL);
    dap_property_value_double = ((double)dap_property_value_int/(1 << QAP_DAP_CPDP_VOLUME_MODELER_CALIBRATION_FRAC_BITS));
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_MODE_VMCAL].property_name,
                                             DBUS_TYPE_DOUBLE, &dap_property_value_double);

    g_object_get(G_OBJECT(comp_holder->dap), "height-filter", &dap_property_value_int, NULL );
    dap_property_value_bool = get_dap_height_filter_enabled(u->static_params.speakers, u->static_params.virt_mode, dap_property_value_int);
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_HEIGHT_FILTER_EN].property_name,
                                             DBUS_TYPE_BOOLEAN, &dap_property_value_bool);

    g_object_get(G_OBJECT(comp_holder->dap), "virtualizer", &virtualizer, NULL );
    if (virtualizer) {
        dap_property_value_byte = virtualizer->virtualizer_front_speaker_angle;
        dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_VIRT_FRONT_SPKR_ANG].property_name,
                                             DBUS_TYPE_BYTE, &dap_property_value_byte);
        dap_property_value_byte = virtualizer->virtualizer_surround_speaker_angle;
        dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_VIRT_SRND_SPKR_ANG].property_name,
                                             DBUS_TYPE_BYTE, &dap_property_value_byte);
        dap_property_value_byte = virtualizer->virtualizer_height_speaker_angle;
        dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_VIRT_HEIGHT_SPKR_ANG].property_name,
                                             DBUS_TYPE_BYTE, &dap_property_value_byte);
        dap_property_value_byte = virtualizer->virtualizer_rear_height_speaker_angle;
        dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_VIRT_REAR_HEIGHT_SPKR_ANG].property_name,
                                             DBUS_TYPE_BYTE, &dap_property_value_byte);
        dap_property_value_byte = virtualizer->virtualizer_rear_surround_speaker_angle;
        dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_VIRT_REAR_SRND_SPKR_ANG].property_name,
                                             DBUS_TYPE_BYTE, &dap_property_value_byte);
    }

    g_object_get(G_OBJECT(comp_holder->dap), "output-speaker-mask", &dap_property_value_uint64, NULL );
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter,
                                             dap_property_handlers[DAP_PROP_UPDATED_SPKR_PRESENCE_MASK].property_name,
                                             DBUS_TYPE_UINT64, &dap_property_value_uint64);

    g_object_get(G_OBJECT(comp_holder->dap), "surround-decoder-center-spreading-enable", &dap_property_value_bool, NULL );
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_DLB_SURROUND_CENTER_SPREAD].property_name,
                                             DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
    g_object_get(G_OBJECT(comp_holder->dap), "surround-boost", &dap_property_value_byte, NULL );
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_SURROUND_BOOST].property_name,
                                             DBUS_TYPE_BYTE, &dap_property_value_byte);
    g_object_get(G_OBJECT(comp_holder->dap), "volume-modeler-enable", &dap_property_value_bool, NULL );
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_VOLUME_MODELER_EN].property_name,
                                             DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
    g_object_get(G_OBJECT(comp_holder->dap), "calibration-boost", &dap_property_value_byte, NULL );
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_CALIBRATION_BOOST].property_name,
                                             DBUS_TYPE_BYTE, &dap_property_value_byte);
    g_object_get(G_OBJECT(comp_holder->dap), "volume-boost", &dap_property_value_byte, NULL );
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_VOLMAX_BOOST].property_name,
                                             DBUS_TYPE_BYTE, &dap_property_value_byte);
    g_object_get(G_OBJECT(comp_holder->dap), "pregain", &dap_property_value_int, NULL );
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_PRE_GAIN].property_name,
                                             DBUS_TYPE_INT32, &dap_property_value_int);
    g_object_get(G_OBJECT(comp_holder->dap), "post-gain", &dap_property_value_int, NULL );
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_POST_GAIN].property_name,
                                             DBUS_TYPE_INT32, &dap_property_value_int);
    g_object_get(G_OBJECT(comp_holder->dap), "system-gain", &dap_property_value_int, NULL );
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_SYSTEM_GAIN].property_name,
                                             DBUS_TYPE_INT32, &dap_property_value_int);

    g_object_get(G_OBJECT(comp_holder->dap), "bass-extraction-enable", &dap_property_value_bool, NULL );
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_BASS_EXTRACTION_EN].property_name,
                                             DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
    g_object_get(G_OBJECT(comp_holder->dap), "bass-extraction-cutoff-freq", &dap_property_value_int, NULL );
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_BASS_CUTOFF_FREQ].property_name,
                                             DBUS_TYPE_INT32, &dap_property_value_int);
    g_object_get(G_OBJECT(comp_holder->dap), "bass-extraction-lfe-gain", &dap_property_value_int, NULL );
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_BASS_LFE_GAIN].property_name,
                                             DBUS_TYPE_INT32, &dap_property_value_int);

    g_object_get(G_OBJECT(comp_holder->dap), "disable-mi-process", &dap_property_value_bool, NULL );
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_MEDIA_INTELLIGENCE_EN].property_name,
                                             DBUS_TYPE_BOOLEAN, &dap_property_value_bool);

    g_object_get(G_OBJECT(comp_holder->dap), "dialog-enhancer", &de_var, NULL );
    if (de_var) {
        dap_property_value_bool = de_var->dialog_enhancer_enable;
        dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_DIALOG_ENHANCER_EN].property_name,
                                             DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
        dap_property_value_byte = de_var->dialog_enhance_amt;
        dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_DIALOG_AMOUNT].property_name,
                                             DBUS_TYPE_BYTE, &dap_property_value_byte);
        dap_property_value_byte = de_var->dialog_enhance_ducking_amt;
        dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_DIALOG_DUCKING].property_name,
                                             DBUS_TYPE_BYTE, &dap_property_value_byte);
    }

    g_object_get(G_OBJECT(comp_holder->dap), "audio-regulator", &reg, NULL );
    if (reg) {
        dap_property_value_bool = reg->regulator_enable;
        dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_AUDIO_REG_EN].property_name,
                                             DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
        dap_property_value_byte = reg->regulator_relaxation_amount;
        dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_AUDIO_REG_RELAXATION_AMOUNT].property_name,
                                             DBUS_TYPE_BYTE, &dap_property_value_byte);
        dap_property_value_bool = reg->regulator_speaker_dist_enable;
        dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_AUDIO_REG_SPEAKER_DISTORTION_EN].property_name,
                                             DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
        dap_property_value_byte = reg->regulator_timbre_preservation;
        dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_AUDIO_REG_TIMBRE_PRESERVATION].property_name,
                                             DBUS_TYPE_BYTE, &dap_property_value_byte);
    }

    g_object_get(G_OBJECT(comp_holder->dap), "volume-leveler", &volume, NULL );
    if (volume) {
        dap_property_value_bool = volume->volume_leveler_enable;
        dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_VOLUME_LEVELER_EN].property_name,
                                             DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
        dap_property_value_byte = volume->volume_leveler_amount;
        dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_VOLUME_LEVELER_AMOUNT].property_name,
                                             DBUS_TYPE_BYTE, &dap_property_value_byte);
        dap_property_value_int = volume->volume_leveler_in_target;
        dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_VOLUME_LEVELER_IN_TARGET].property_name,
                                             DBUS_TYPE_INT32, &dap_property_value_int);
        dap_property_value_int = volume->volume_leveler_out_target;
        dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_VOLUME_LEVELER_OUT_TARGET].property_name,
                                             DBUS_TYPE_INT32, &dap_property_value_int);
    }

    g_object_get(G_OBJECT(comp_holder->dap), "intelligent-equilizer", &ieq, NULL );
    if (ieq) {
        dap_property_value_bool = ieq->ieq_en;
        dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_IEQ_EN].property_name,
                                             DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
        dap_property_value_byte = ieq->ieq_set;
        dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_IEQ_AMOUNT].property_name,
                                             DBUS_TYPE_BYTE, &dap_property_value_byte);
    }

    g_object_get(G_OBJECT(comp_holder->dap), "media-intelligence", &mi, NULL );
    if (mi) {
        dap_property_value_bool = mi->mi_vol_leveler_en;
        dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_MI_VOLUME_LEVELER_EN].property_name,
                                             DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
        dap_property_value_bool = mi->mi_ieq_en;
        dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_MI_IEQ_EN].property_name,
                                             DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
        dap_property_value_bool = mi->mi_dialog_enhancer_en;
        dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_MI_DIALOG_ENHANCER_EN].property_name,
                                             DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
        dap_property_value_bool = mi->mi_surround_boost_en;
        dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_MI_SURROUND_BOOST_EN].property_name,
                                             DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
    }

    g_object_get(G_OBJECT(comp_holder->dap), "bass-enhancer", &bass_enhancer, NULL );
    if (bass_enhancer) {
        dap_property_value_bool = bass_enhancer->bass_enhancer_enable;
        dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_BASS_ENHANCEMENT_EN].property_name,
                                             DBUS_TYPE_BOOLEAN, &dap_property_value_bool);
        dap_property_value_int = bass_enhancer->bass_enhancer_boost_set;
        dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_BASS_ENHANCEMENT_BOOST].property_name,
                                             DBUS_TYPE_INT32, &dap_property_value_int);
        dap_property_value_int = bass_enhancer->bass_enhancer_cutoff_freq;
        dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_BASS_ENHANCEMENT_CUTOFF_FREQ].property_name,
                                             DBUS_TYPE_INT32, &dap_property_value_int);
        dap_property_value_int = bass_enhancer->bass_enhancer_width_set;
        dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dap_property_handlers[DAP_PROP_BASS_ENHANCEMENT_WIDTH].property_name,
                                             DBUS_TYPE_INT32, &dap_property_value_int);
    }

    assert(dbus_message_iter_close_container(&msg_iter, &dict_iter));
    assert(dbus_connection_send(conn, reply, NULL));
    dbus_message_unref(reply);
}

int dap_prop_initialize (void *dap_prop)
{

    struct dap_dbus_handle *dap_prop_obj = (struct dap_dbus_handle *) dap_prop;

    assert(dap_prop_obj);

    /* set defaults one time, values set one at time will go with default initially */

    dap_prop_obj->dynamic_params.b_vlamp = false;
    dap_prop_obj->static_params.virt_mode = DATMOS_VIRT_SPEAKER;
    dap_prop_obj->static_params.front_angle = 15;
    dap_prop_obj->static_params.height_angle = 15;
    dap_prop_obj->static_params.rear_height_angle = 0;
    dap_prop_obj->static_params.surr_angle = 30;
    dap_prop_obj->static_params.rear_surr_angle = 0;
    dap_prop_obj->dynamic_params.mode = DATMOS_DAP_OFF;

    dap_prop_obj->dynamic_params.b_height_filter = true;
    dap_prop_obj->static_params.speakers = 1039;
    dap_prop_obj->static_params.updated_speakers = 0;
    dap_prop_obj->static_params.is_speakers_updated = false;
    dap_prop_obj->static_params.b_bass_extraction_enable = true;
    dap_prop_obj->static_params.bass_cutoff = 200;
    dap_prop_obj->static_params.bass_lfe_gain = 0;
    dap_prop_obj->static_params.xml_file_set = false;
    dap_prop_obj->static_params.xml_file_success = false;
    dap_prop_obj->static_params.endpoint_name_set = false;
    dap_prop_obj->static_params.endpoint_name_success = false;
    strlcpy(dap_prop_obj->static_params.xml_file_name, "", MAX_XML_FILE_NAME_LENGTH);
    strlcpy(dap_prop_obj->static_params.endpoint_name, "", MAX_ENDPOINT_NAME_LENGTH);
    dap_prop_obj->dynamic_params.b_media_intelligence = false;

    dap_prop_obj->dynamic_params.surround_boost = 0;
    dap_prop_obj->dynamic_params.volume_leveler_en = 0;
    dap_prop_obj->dynamic_params.volume_leveler_amount = 0;
    dap_prop_obj->dynamic_params.volume_leveler_in_target = QAP_DAP_LEVELER_IN_TARGET_DOLBY;
    dap_prop_obj->dynamic_params.volume_leveler_out_target = QAP_DAP_LEVELER_OUT_TARGET_DOLBY_NO_AMP;
    dap_prop_obj->dynamic_params.b_volume_modeler = 0;
    dap_prop_obj->dynamic_params.vmcal = 0.0;
    dap_prop_obj->dynamic_params.intelligent_equalizer_en = 0;
    dap_prop_obj->dynamic_params.intelligent_equalizer_amount = 0;
    dap_prop_obj->dynamic_params.b_dialog_enhancer = 0;
    dap_prop_obj->dynamic_params.dialog_enhancer_amount = 0;
    dap_prop_obj->dynamic_params.dialog_enhancer_ducking = 0;
    dap_prop_obj->dynamic_params.b_surroundmode = true;
    dap_prop_obj->dynamic_params.b_surroundcenterspread = false;
    dap_prop_obj->dynamic_params.b_bass_enhancement_enable = false;
    dap_prop_obj->dynamic_params.bass_enhancement_boost = 0;
    dap_prop_obj->dynamic_params.bass_enhancement_cutoff_freq = 0;
    dap_prop_obj->dynamic_params.bass_enhancement_width = 0;
    dap_prop_obj->dynamic_params.vol_max_boost = QAP_DAP_CPDP_VOLMAX_BOOST_MIN;
    dap_prop_obj->dynamic_params.pregain = QAP_DAP_CPDP_PREGAIN_DEFAULT;
    dap_prop_obj->dynamic_params.post_gain = QAP_DAP_CPDP_POSTGAIN_DEFAULT;
    dap_prop_obj->dynamic_params.system_gain = QAP_DAP_CPDP_SYSTEM_GAIN_DEFAULT;
    dap_prop_obj->dynamic_params.volume_cal_boost = QAP_DAP_CPDP_CALIBRATION_BOOST_DEFAULT;

    dap_prop_obj->dynamic_params.mi_vol_leveler_en = 0;
    dap_prop_obj->dynamic_params.mi_ieq_en = 0;
    dap_prop_obj->dynamic_params.mi_dialog_enhancer_en = 0;
    dap_prop_obj->dynamic_params.mi_surround_boost_en = 1;
    dap_prop_obj->dynamic_params.audio_regulator_en = 0;
    dap_prop_obj->dynamic_params.audio_regulator_relaxation_amount = QAP_DAP_CPDP_REGULATOR_RELAXATION_AMOUNT_DEFAULT;
    dap_prop_obj->dynamic_params.audio_regulator_speaker_dist_en = 0;
    dap_prop_obj->dynamic_params.audio_regulator_timbre_preservation = QAP_DAP_CPDP_REGULATOR_TP_AMOUNT_DEFAULT;

    return 0;
}

int dap_prop_deinitialize (void *dap_prop)
{
    return 0;
}

