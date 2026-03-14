/*============================================================================
 * Copyright (c) 2019-2020 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 ============================================================================*/

#include "loop_back_app.h"

GST_DEBUG_CATEGORY_EXTERN ( loopback_debug);
#define GST_CAT_DEFAULT loopback_debug

/**
 * @brief Update the DAP processing module with parameter changes
 */bool dlb_dap_get_channel_format_ar_mask (uint64_t speakers, dlb_dap_channel_format_t *fmt);

/**
 * Get DAP height filter mode
 */
int get_dap_height_filter_mode (const uint64_t speakers, const int virtualization_enabled,
                                const int height_filter_enabled)
{
    if (height_filter_enabled) {
        if (speakers & AR_SPEAKER_HEIGHTS_MASK)
            return QAP_DAP_CPDP_HEIGHT_FILTER_UP_FIRING;
        else if (virtualization_enabled)
            return QAP_DAP_CPDP_HEIGHT_FILTER_FRONT_FIRING;
    }

    return QAP_DAP_CPDP_HEIGHT_FILTER_DISABLED;
}

/* This function is used only for dbus get property */
bool get_dap_height_filter_enabled (const uint64_t speakers, const int virtualization_enabled,
                                const int height_filter_mode)
{
     if (height_filter_mode != QAP_DAP_CPDP_HEIGHT_FILTER_DISABLED) {
         if (height_filter_mode == QAP_DAP_CPDP_HEIGHT_FILTER_UP_FIRING && (speakers & AR_SPEAKER_HEIGHTS_MASK))
             return true;
         else if (height_filter_mode == QAP_DAP_CPDP_HEIGHT_FILTER_FRONT_FIRING && virtualization_enabled)
             return true;
     }
     return false;
}

/*validate speaker-mask for Extended Graph */
int validate_extended_graph_spkr_mask ( uint64_t spkr_mask )
{
   int ret=0;
   switch( spkr_mask ) {
      case AR_SPEAKER_9_1_6_MASK :
      case AR_SPEAKER_7_1_4_MASK :
      break;
      default:
             GST_CAT_DEBUG(GST_CAT_DEFAULT, "Invalid speaker-mask for Extended Graph ! Not Supported \n");
             ret=-1;
    }
   return ret;
}

/* check if the speaker-mask provided is valid for regular graph.
   The below mask are provided as per Dolby's specification
 */
int is_valid_regular_graph_spkr_mask( uint64_t spkr_mask)
{

     GST_CAT_DEBUG(GST_CAT_DEFAULT," speaker mask is %lld ",spkr_mask);

     switch(spkr_mask) {
         case AR_SPEAKER_20_MASK: {
             GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 2 channels");
         }
             break;
         case AR_SPEAKER_21_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 2.1 channels");
         }
             break;
         case AR_SPEAKER_201_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 2.0.1 channels");
         }
             break;
         case AR_SPEAKER_211_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 2.1.1 channels");
         }
             break;
         case AR_SPEAKER_202_MASK: {
               GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 2.0.2 channels");
         }
             break;
         case AR_SPEAKER_212_MASK: {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 2.1.2 channels");
         }
             break;
         case AR_SPEAKER_30_MASK: {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 3 channels");
         }
             break;
         case AR_SPEAKER_31_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 3.1 channels");

         }
             break;
         case AR_SPEAKER_302_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 3.0.2 channels");

         }
             break;
         case AR_SPEAKER_312_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 3.1.2 channels");

         }
             break;
         case AR_SPEAKER_311_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 3.1.1 channels");

         }
             break;
         case AR_SPEAKER_301_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 3.0.1 channels");

         }
             break;
         case AR_SPEAKER_40_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 4 channels");

         }
            break;
         case AR_SPEAKER_402_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 4.0.2 channels");

         }
             break;
         case AR_SPEAKER_404_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 4.0.4 channels");

         }
             break;
         case AR_SPEAKER_412_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 4.1.2 channels");

         }
             break;
         case AR_SPEAKER_414_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 4.1.4 channels");

         }
             break;
         case AR_SPEAKER_41_MASK:  {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 4.1 channels");

         }
             break;
         case AR_SPEAKER_411_MASK:  {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 4.1.1 channels");

         }
             break;
         case AR_SPEAKER_401_MASK:  {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 4.0.1 channels");

         }
             break;
         case AR_SPEAKER_50_MASK:  {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 5.0 channels");

         }
             break;
         case AR_SPEAKER_502_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 5.0.2 channels");

         }
             break;
         case AR_SPEAKER_504_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 5.0.4 channels");

         }
             break;
         case AR_SPEAKER_512_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 5.1.2 channels");

         }
             break;
         case AR_SPEAKER_514_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 5.1.4 channels");

         }
             break;
         case AR_SPEAKER_51_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 5.1 channels");

         }
             break;
         case AR_SPEAKER_511_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 5.1.1 channels");

         }
             break;
         case AR_SPEAKER_501_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 5.0.1 channels");

         }
             break;
          case AR_SPEAKER_60_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 6.0 channels");

         }
             break;
         case AR_SPEAKER_61_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 6.1 channels");

         }
             break;

         case AR_SPEAKER_612_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 6.1.2 channels");

         }
             break;

          case AR_SPEAKER_602_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 6.0.2 channels");

         }
             break;

         case AR_SPEAKER_614_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 6.1.4 channels");

         }
             break;
         case AR_SPEAKER_604_MASK:  {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 6.0.4 channels");

         }
            break;
         case AR_SPEAKER_70_MASK:  {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 7.0 channels");

         }
            break;
         case AR_SPEAKER_702_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 7.0.2 channels");

         }
            break;
         case AR_SPEAKER_704_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 7.0.4 channels");

         }
            break;
         case AR_SPEAKER_712_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 7.1.2 channels");

         }
            break;
         case AR_SPEAKER_714_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 7.1.4 channels");

         }
            break;
         case AR_SPEAKER_71_MASK: {
              GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP: output-speaker-mask set to 7.1 channels");

         }
           break;
         default: {

             return -1;
         }
             break;
     }
     return 0;

}


/* Because we are not allowing for setting virtualization angle for speakers
 * that are not present in the layout we want to overwrite default values
 * so we have downmixed channel angles the same as real speakers positions. */

void dap_update_virtualisation_mode( uint64_t spkr_mask, struct dap_dbus_handle *u )
{
    /* Flag indicating surrounds speakers presence in output configuration */
    int surr_speakers_present
            = ( spkr_mask & AR_SPEAKER_LS_RS_MASK);
    /* Flag indicating surrounds speakers presence in output configuration */
    int rear_surr_speakers_present
            = (spkr_mask & AR_SPEAKER_LRS_RRS_MASK);
    /* Flag indicating height speakers presence in output configuration */
    int height_speakers_present
            = (spkr_mask & AR_SPEAKER_HEIGHTS_MASK);
    int rear_height_speakers_present
            = (spkr_mask &
                    (AR_SPEAKER_LTR_RTR_MASK | AR_SPEAKER_LRH_RRH_MASK));

     /* If there is no height speakers and front speakers are virtualized
       set angle of downmixed height channels to front speakers angle. */
    if (!height_speakers_present && u->static_params.front_angle)
         u->static_params.height_angle = u->static_params.front_angle;

    /* For configuration without surround speakers set implicitly surround
       angle to front angle if specified or 30 where we assume LR are in
        correct positions. */

    if ( !surr_speakers_present ) {
          u->static_params.surr_angle =
                        u->static_params.front_angle ?
                        u->static_params.front_angle : 30;
    }
    else if (!height_speakers_present) {
        u->static_params.rear_height_angle =
                rear_surr_speakers_present ?
                        u->static_params.rear_surr_angle :
                        u->static_params.surr_angle;

    }
    else if (rear_surr_speakers_present && !rear_height_speakers_present)    {
        u->static_params.rear_height_angle =
                u->static_params.height_angle;
    }

    /* When the surround virtualizer is enabled and speaker layout is without
     * height speakers. In this case, for proper working of the virtualizer,
     * the height filter mode must be set to DAP_CPDP_HEIGHT_FILTER_FRONT_FIRING.
     * In order to properly set the height filter mode, the height filter
     * must be enabled. The height filter switch can be overriden. */
    if (!height_speakers_present)
        u->dynamic_params.height_filter_enable = 1;
    else
        u->dynamic_params.height_filter_enable = 0;

}


/*Set dap speaker mask */
uint64_t set_dap_output_speaker_mask ( gst_dolby_graph_type_t  graph_type , uint64_t spkr_mask )
{
    /* For Regular speaker-mask, check if it is valid
        or set to default 5.1.2 channel mask
       For dec->dap graph, speaker-mask should be regular*/

    if ( GST_GRAPH_TYPE_DOLBY_DEC_OAR_DAP == graph_type || GST_GRAPH_TYPE_DOLBY_DEC_DAP == graph_type  )
    {
            GST_CAT_DEBUG(GST_CAT_DEFAULT," Validating speaker-mask for DAP in regular graph ... ");

        if ( -1 == is_valid_regular_graph_spkr_mask(spkr_mask) )
        {
            GST_CAT_DEBUG(GST_CAT_DEFAULT," speaker-mask is invalid for regular graph!, use -h option to get valid speaker-mask for loop-back\n");
            GST_CAT_DEBUG(GST_CAT_DEFAULT," DAP: output-speaker-mask set to 5.1.2 channels \n");
            spkr_mask = AR_SPEAKER_512_MASK;
        }

    } else if ( GST_GRAPH_TYPE_DOLBY_DEC_DAP_OAR == graph_type )
    {
          /* For Extended speaker-mask:
        1. Remove extended speakers from mask
        2. Remove more than 2 heights if existing */
        GST_CAT_DEBUG(GST_CAT_DEFAULT," extended speakers will be removed for DAP output-speaker-mask");
        if (spkr_mask & AR_SPEAKER_HEIGHTS_MASK)
        {
            spkr_mask &= ~AR_SPEAKER_HEIGHTS_MASK;
            spkr_mask |= AR_SPEAKER_LTM_RTM_MASK;
        }
        spkr_mask &= ~AR_SPEAKER_EXTENDED_MASK;
    }
    return spkr_mask;
}


/* Based on spkr-mask and DAP properties OAR speaker-bitfield property has to be mapped*/
uint64_t set_oar_speaker_bitfield ( gst_dolby_graph_type_t  graph_type , uint64_t speaker_bitfield , int virt_mode  )
{
  /* Remove single height speaker from mask and add LRtm */
    if (speaker_bitfield & AR_SPEAKER_SH_MASK)
    {
        speaker_bitfield &= ~AR_SPEAKER_SH_MASK;
        speaker_bitfield |= AR_SPEAKER_LTM_RTM_MASK;
    }

    if ( GST_GRAPH_TYPE_DOLBY_DEC_OAR_DAP == graph_type )
    {
        if (virt_mode == DATMOS_VIRT_SPEAKER)
        {
                /* Flag indicating surrounds speakers presence in output configuration */
            int surr_speakers_present = (speaker_bitfield & AR_SPEAKER_LS_RS_MASK);
            /* Flag indicating surrounds speakers presence in output configuration */
            int rear_surr_speakers_present = (speaker_bitfield & AR_SPEAKER_LRS_RRS_MASK);
            /* Flag indicating height speakers presence in output configuration */
            int height_speakers_present = (speaker_bitfield & AR_SPEAKER_HEIGHTS_MASK);

            /* 6.x VH, 6.x VH+SB, 6.x.2 SB, 6.x.4 SB, 7.x VH, 7.x VH+SB, 7.x.2 SB, 7.x.4 SB */
            if (rear_surr_speakers_present)
            {
                speaker_bitfield = AR_SPEAKER_714_MASK;
            }
            /* 4.x VH, 5.x VH, 4.x.2, 5.x.2 4.x.4, 5.x.4 */
            else if (surr_speakers_present)
            {
                /* 4.x.4, 5.x.4 */
                if (speaker_bitfield & AR_SPEAKER_LTR_RTR_MASK)
                {
                    speaker_bitfield = AR_SPEAKER_514_MASK;
                }
                /* 4.x VH, 5.x VH, 4.x.2, 5.x.2 */
                else
                {
                    speaker_bitfield = height_speakers_present ? AR_SPEAKER_512_MASK : AR_SPEAKER_514_MASK;
                }
            }
            /* 2.0 VH, 2.x.2, , 3.x VH, 3.x.2 */
            else
            {
                speaker_bitfield = AR_SPEAKER_512_MASK;
            }
        }
        /* If Headphone virtualization is enabled set OAR to 7.1.2 */
        else if (virt_mode == DATMOS_VIRT_HEADPHONE)
        {
            speaker_bitfield = AR_SPEAKER_712_MASK;
        }
        /* Virtualization disabled */
        else
        {
                /* OAR speaker configuration w/ or wo/ lfe are the same with the exception of 2.0 */
            if (speaker_bitfield != AR_SPEAKER_20_MASK)
                speaker_bitfield |= AR_SPEAKER_LFE_MASK;

            switch (speaker_bitfield)
            {
            case AR_SPEAKER_20_MASK:
                speaker_bitfield = AR_SPEAKER_20_MASK;
                break;
            case AR_SPEAKER_21_MASK:
            case AR_SPEAKER_31_MASK:
            case AR_SPEAKER_41_MASK:
            case AR_SPEAKER_51_MASK:
                speaker_bitfield = AR_SPEAKER_51_MASK;
                break;
            case AR_SPEAKER_61_MASK:
            case AR_SPEAKER_71_MASK:
                speaker_bitfield = AR_SPEAKER_71_MASK;
                break;
            case AR_SPEAKER_212_MASK:
            case AR_SPEAKER_312_MASK:
            case AR_SPEAKER_412_MASK:
            case AR_SPEAKER_512_MASK:
                speaker_bitfield = AR_SPEAKER_512_MASK;
                break;
            case AR_SPEAKER_414_MASK:
            case AR_SPEAKER_514_MASK:
                speaker_bitfield = AR_SPEAKER_514_MASK;
                break;
            case AR_SPEAKER_612_MASK:
            case AR_SPEAKER_712_MASK:
                speaker_bitfield = AR_SPEAKER_712_MASK;
                break;
            case AR_SPEAKER_614_MASK:
            case AR_SPEAKER_714_MASK:
                speaker_bitfield = AR_SPEAKER_714_MASK;
                break;
            default:
                GST_CAT_DEBUG(GST_CAT_DEFAULT,"OAR init params: invalid config");
            }
        }
    }
    /* Graph is extended graph, return the speaker-bitfield as it is */
    return speaker_bitfield;

}

/* create dolby_graph based on speaker mask value */
gst_dolby_graph_type_t get_dolby_graph_type( uint64_t speaker_mask )
{
    dlb_dap_channel_format_t ch_fmt;
    gst_dolby_graph_type_t graph_type = GST_GRAPH_TYPE_DOLBY_DEC_OAR_DAP ;

    dlb_dap_get_channel_format_ar_mask(speaker_mask, &ch_fmt);

    if ((speaker_mask & AR_SPEAKER_EXTENDED_MASK) ||
            (4 < ch_fmt.height_channel_num))
    {
        //result = DATMOS_HT_GRAPH_TYPE_EXTENDED;
        graph_type=GST_GRAPH_TYPE_DOLBY_DEC_DAP_OAR;
    }
    else if (speaker_mask & AR_SPEAKER_LS_RS_MASK)
    {
        if (((2 >= ch_fmt.height_channel_num) &&
                ((speaker_mask & AR_SPEAKER_LTM_RTM_MASK) ||
                        (speaker_mask & AR_SPEAKER_SH_MASK))))
        {
            //result = DATMOS_HT_GRAPH_TYPE_REGULAR;
            graph_type =GST_GRAPH_TYPE_DOLBY_DEC_OAR_DAP;
        }
        else if ((4 == ch_fmt.height_channel_num) &&
                (speaker_mask & AR_SPEAKER_LTF_RTF_MASK) &&
                (speaker_mask & AR_SPEAKER_LTR_RTR_MASK))
        {
            //result = DATMOS_HT_GRAPH_TYPE_REGULAR;
            graph_type =GST_GRAPH_TYPE_DOLBY_DEC_OAR_DAP;
        }
        else if (0 == ch_fmt.height_channel_num)
        {
            //result = DATMOS_HT_GRAPH_TYPE_REGULAR;
            graph_type =GST_GRAPH_TYPE_DOLBY_DEC_OAR_DAP;
        }
        else
        {
            //result = DATMOS_HT_GRAPH_TYPE_EXTENDED;
            graph_type=GST_GRAPH_TYPE_DOLBY_DEC_DAP_OAR;
        }
    }
    return graph_type;
}


void dlb_dap_update_dynamic (struct dap_dbus_handle *u, decoder_bin_t *comp_holder)
{
    dap_params_t dap_params;
    int idx = 0;
    static const unsigned int ieq_nb_bands = 20;
    static const unsigned int ieq_band_centers[] = { 65, 136, 223, 332, 467, 634, 841, 1098, 1416, 1812, 2302, 2909,
                                                     3663, 4598, 5756, 7194, 8976, 11186, 13927, 17326 };
    static const int ieq_band_targets[] = { 117, 133, 188, 176, 141, 149, 175, 185, 185, 200, 236, 242, 228, 213, 182,
                                            132, 110, 68, -27, -240 };

    int volume_modeler_calibration ;
    int32_t height_filter_mode;
    memset(&dap_params, 0, sizeof(dap_params_t));

    g_object_set(G_OBJECT(comp_holder->dap), "dap-profile", u->dynamic_params.mode, NULL );
    GST_CAT_DEBUG(GST_CAT_DEFAULT,"dlb_dap_update_dynamic: dap-profile property set to %d", u->dynamic_params.mode);

    volume_modeler_calibration = (int) (u->dynamic_params.vmcal
                                                 * (1 << QAP_DAP_CPDP_VOLUME_MODELER_CALIBRATION_FRAC_BITS));
    g_object_set(G_OBJECT(comp_holder->dap), "volume-modeler-calibration", volume_modeler_calibration, NULL);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: vmcal = %lf", u->dynamic_params.vmcal);
    g_object_set(G_OBJECT(comp_holder->dap), "surround-decoder-enable", u->dynamic_params.b_surroundmode, NULL );
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: Surround Mode %d", u->dynamic_params.b_surroundmode);
    g_object_set(G_OBJECT(comp_holder->dap), "surround-decoder-center-spreading-enable", u->dynamic_params.b_surroundcenterspread, NULL );
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: Surround Center Spread %d", u->dynamic_params.b_surroundcenterspread);
    g_object_set(G_OBJECT(comp_holder->dap), "surround-boost", u->dynamic_params.surround_boost, NULL );
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: surround boost = %u", u->dynamic_params.surround_boost);

    g_object_set(G_OBJECT(comp_holder->dap), "volume-modeler-enable", u->dynamic_params.b_volume_modeler, NULL );
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: b_volume_modeler = %u", u->dynamic_params.b_volume_modeler);
    g_object_set(G_OBJECT(comp_holder->dap), "calibration-boost", u->dynamic_params.volume_cal_boost, NULL );
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: volume_cal_boost = %u", u->dynamic_params.volume_cal_boost);
    g_object_set(G_OBJECT(comp_holder->dap), "volume-boost", u->dynamic_params.vol_max_boost, NULL );
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: vol_max_boost = %u", u->dynamic_params.vol_max_boost);

    g_object_set(G_OBJECT(comp_holder->dap), "pregain", u->dynamic_params.pregain, NULL );
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: pregain = %d", u->dynamic_params.pregain);
    g_object_set(G_OBJECT(comp_holder->dap), "post-gain", u->dynamic_params.post_gain, NULL );
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: post_gain = %d", u->dynamic_params.post_gain);
    g_object_set(G_OBJECT(comp_holder->dap), "system-gain", u->dynamic_params.system_gain, NULL );
    GST_CAT_DEBUG(GST_CAT_DEFAULT,"dlb_dap_update_dynamic: system_gain : %d", u->dynamic_params.system_gain);

    g_object_set(G_OBJECT(comp_holder->dap), "disable-mi-process", u->dynamic_params.b_media_intelligence, NULL );
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: b_media_intelligence = %u", u->dynamic_params.b_media_intelligence);

    dap_params.de_var.dialog_enhancer_enable = u->dynamic_params.b_dialog_enhancer;
    dap_params.de_var.is_valid_de_en = 1;
    dap_params.de_var.dialog_enhance_amt = u->dynamic_params.dialog_enhancer_amount;
    dap_params.de_var.is_valid_de_amt = 1;
    dap_params.de_var.dialog_enhance_ducking_amt = u->dynamic_params.dialog_enhancer_ducking;
    dap_params.de_var.is_valid_de_ducking = 1;
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: b_dialog_enhancer = %u", u->dynamic_params.b_dialog_enhancer);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: dialog_enhancer_amount = %u", u->dynamic_params.dialog_enhancer_amount);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: dialog_enhancer_ducking = %u", u->dynamic_params.dialog_enhancer_ducking);
    g_object_set(G_OBJECT(comp_holder->dap), "dialog-enhancer", &dap_params.de_var, NULL );

    dap_params.audio_regulator.regulator_enable = u->dynamic_params.audio_regulator_en;
    dap_params.audio_regulator.is_valid_regulator_enable = 1;
    dap_params.audio_regulator.regulator_relaxation_amount = u->dynamic_params.audio_regulator_relaxation_amount;
    dap_params.audio_regulator.is_valid_regulator_relaxation_amount = 1;
    dap_params.audio_regulator.regulator_speaker_dist_enable = u->dynamic_params.audio_regulator_speaker_dist_en;
    dap_params.audio_regulator.is_valid_regulator_speaker_dist_enable = 1;
    dap_params.audio_regulator.regulator_timbre_preservation = u->dynamic_params.audio_regulator_timbre_preservation;
    dap_params.audio_regulator.is_valid_regulator_timbre_preservation = 1;
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: audio_regulator_en = %u", u->dynamic_params.audio_regulator_en);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: audio_regulator_relaxation_amount = %u", u->dynamic_params.audio_regulator_relaxation_amount);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: audio_regulator_speaker_dist_en = %u", u->dynamic_params.audio_regulator_speaker_dist_en);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: audio_regulator_timbre_preservation= %u", u->dynamic_params.audio_regulator_timbre_preservation);
    g_object_set(G_OBJECT(comp_holder->dap), "audio-regulator", &dap_params.audio_regulator, NULL );

    dap_params.volume.volume_leveler_enable = u->dynamic_params.volume_leveler_en;
    dap_params.volume.is_valid_vol_lev_en = 1;
    dap_params.volume.volume_leveler_amount = u->dynamic_params.volume_leveler_amount;
    dap_params.volume.is_valid_vol_lev_amt = 1;
    dap_params.volume.volume_leveler_in_target = u->dynamic_params.volume_leveler_in_target;
    dap_params.volume.is_valid_vol_lev_in_target = 1;
    dap_params.volume.volume_leveler_out_target = u->dynamic_params.volume_leveler_out_target;
    dap_params.volume.is_valid_vol_lev_out_target = 1;
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: volume_leveler_en = %u", u->dynamic_params.volume_leveler_en);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: volume_leveler_amount = %u", u->dynamic_params.volume_leveler_amount);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: volume_leveler_in_target = %d", u->dynamic_params.volume_leveler_in_target);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: volume_leveler_out_target = %d", u->dynamic_params.volume_leveler_out_target);
    g_object_set(G_OBJECT(comp_holder->dap), "volume-leveler", &dap_params.volume, NULL );

    dap_params.intelligent_equalizer.ieq_bands_set.num_bands = ieq_nb_bands;
    for (idx = 0; idx < (int) ieq_nb_bands; idx++) {
        dap_params.intelligent_equalizer.ieq_bands_set.band_centers[idx] = ieq_band_centers[idx];
        dap_params.intelligent_equalizer.ieq_bands_set.band_targets[idx] = ieq_band_targets[idx];
    }
    dap_params.intelligent_equalizer.is_valid_ieq_bands_set = 1;
    dap_params.intelligent_equalizer.ieq_en = u->dynamic_params.intelligent_equalizer_en;
    dap_params.intelligent_equalizer.is_valid_ieq_en = 1;
    dap_params.intelligent_equalizer.ieq_set = u->dynamic_params.intelligent_equalizer_amount;
    dap_params.intelligent_equalizer.is_valid_ieq_set = 1;
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: intelligent_equalizer_en = %u", u->dynamic_params.intelligent_equalizer_en);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: intelligent_equalizer_amount = %u", u->dynamic_params.intelligent_equalizer_amount);
    g_object_set(G_OBJECT(comp_holder->dap), "intelligent-equilizer", &dap_params.intelligent_equalizer, NULL );

    dap_params.media_intelligence.mi_vol_leveler_en = u->dynamic_params.mi_vol_leveler_en;
    dap_params.media_intelligence.is_valid_mi_vol_leveler = 1;
    dap_params.media_intelligence.mi_ieq_en = u->dynamic_params.mi_ieq_en;
    dap_params.media_intelligence.is_valid_mi_ieq = 1;
    dap_params.media_intelligence.mi_dialog_enhancer_en = u->dynamic_params.mi_dialog_enhancer_en;
    dap_params.media_intelligence.is_valid_mi_dialog_enhancer = 1;
    dap_params.media_intelligence.mi_surround_boost_en = u->dynamic_params.mi_surround_boost_en;
    dap_params.media_intelligence.is_valid_mi_surround_boost = 1;
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: mi_ieq_en = %u", u->dynamic_params.mi_ieq_en);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: mi_dialog_enhancer_en = %u", u->dynamic_params.mi_dialog_enhancer_en);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: mi_surround_boost_en = %u", u->dynamic_params.mi_surround_boost_en);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: b_bass_enhancement_enable = %u", u->dynamic_params.b_bass_enhancement_enable);
    g_object_set(G_OBJECT(comp_holder->dap), "media-intelligence", &dap_params.media_intelligence, NULL );

    dap_params.bass_enhancer.bass_enhancer_enable = u->dynamic_params.b_bass_enhancement_enable;
    dap_params.bass_enhancer.is_valid_bass_enhancer_enable = 1;
    dap_params.bass_enhancer.bass_enhancer_boost_set = u->dynamic_params.bass_enhancement_boost;
    dap_params.bass_enhancer.is_valid_bass_enhancer_boost_set = 1;
    dap_params.bass_enhancer.bass_enhancer_cutoff_freq = u->dynamic_params.bass_enhancement_cutoff_freq;
    dap_params.bass_enhancer.is_valid_bass_enhancer_cutoff_freq = 1;
    dap_params.bass_enhancer.bass_enhancer_width_set = u->dynamic_params.bass_enhancement_width;
    dap_params.bass_enhancer.is_valid_bass_enhancer_width_set = 1;
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: b_bass_enhancement_enable = %u", u->dynamic_params.b_bass_enhancement_enable);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: bass_enhancement_boost = %u", u->dynamic_params.bass_enhancement_boost);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: bass_enhancement_cutoff_freq = %u", u->dynamic_params.bass_enhancement_cutoff_freq);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "dlb_dap_update_dynamic: bass_enhancement_width = %u", u->dynamic_params.bass_enhancement_width);
    g_object_set(G_OBJECT(comp_holder->dap), "bass-enhancer", &dap_params.bass_enhancer, NULL );
}

/**
 * @brief Update the DAP processing module with parameter changes
 */
uint64_t dlb_dap_update_static (struct dap_dbus_handle *u, decoder_bin_t *comp_holder,gst_dolby_graph_type_t dolby_graph )
{
    /* All dynamic properties will be handled as they are set, hence removed from this function */
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Enter dlb_dap_update_static\n");

    /* DAP prop set */
    dap_params_t dap_params;
    uint64_t output_spkr_mask;
    /* This will ensure that only the static properties that are modified are set */
    /* NOTE: please keeep the sequence for the following properties in order:
        endpoint, virt_mode , XML */
    memset(&dap_params, 0, sizeof(dap_params_t));
    dlb_dap_channel_format_t out_ch_fmt;

    if(u->static_params.endpoint_name_set) {
        gchar *strval;
        g_object_set(G_OBJECT(comp_holder->dap), "xml-endpoint", u->static_params.endpoint_name, NULL );
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Retrieving the endpoint name from DAP context\n");
        g_object_get(G_OBJECT(comp_holder->dap), "xml-endpoint", &strval, NULL );
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "endpoint name in DAP context is  = %s\n", strval);
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "endpoint name in DBus context is  = %s\n", u->static_params.endpoint_name);
        if(strval != NULL) {
            if (!strcmp(strval, u->static_params.endpoint_name)){
                u->static_params.endpoint_name_success = true;
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "endpoint name set as per user\n");
            }
        }
        if (!u->static_params.endpoint_name_success)
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "failed to set endpoint name\n");
        /* xml-endpoint property will be set only when user sets a new endpoint */
        u->static_params.endpoint_name_set = false;
    }
    GST_CAT_DEBUG(GST_CAT_DEFAULT, " DAP virtualisation mode set to : %d ",u->static_params.virt_mode);
    g_object_set(G_OBJECT(comp_holder->dap), "virtualizer-enable", u->static_params.virt_mode, NULL );
    /* xml file parsing checked. If an XML file is set by DBus, always check it */
    if (u->static_params.xml_file_set) {
        gchar *strval;
        unsigned char dap_property_value_byte;
        g_object_set(G_OBJECT(comp_holder->dap), "xml-file-location", u->static_params.xml_file_name, NULL );
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Retrieving the xml file from DAP context\n");
        g_object_get(G_OBJECT(comp_holder->dap), "xml-file-location", &strval, NULL );
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "xml file in DAP context is  = %s\n", strval);
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "xml file in DBus context is  = %s\n", u->static_params.xml_file_name);
        if(strval != NULL) {
            if (!strcmp(strval, u->static_params.xml_file_name)){
                u->static_params.xml_file_success = true;
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "xml file successfully parsed\n");
                /* DAP profile needs to be set after the XML file is parsed */
                g_object_set(G_OBJECT(comp_holder->dap), "dap-profile", u->dynamic_params.mode, NULL );
            }
        }
        if (!u->static_params.xml_file_success)
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "xml file parse failed\n");
        /* xml-file-location property will be set only when user sets a new xml file name */
        u->static_params.xml_file_set = false;
    }

    dlb_dap_get_channel_format_ar_mask(u->static_params.speakers, &out_ch_fmt);

    dap_params.is_output_mode_set = 1;

    /* validate the speaker-mask and update dap property */
    output_spkr_mask = set_dap_output_speaker_mask(dolby_graph,u->static_params.speakers);
    GST_CAT_DEBUG(GST_CAT_DEFAULT," Dap output-speaker-mask set to %lld ",output_spkr_mask);
    g_object_set(G_OBJECT(comp_holder->dap), "output-speaker-mask",output_spkr_mask, NULL );


    /* While these parameters are run-time configurable in DAP, they are not
     * meant to be exposed to the end user. So, these parameters are considered
     * static and set only when DAP is initialized. */

    /* update virtualisation angles only for regular graph and if virtualisation  mode is set as SPEAKER mode */
    if ( GST_GRAPH_TYPE_DOLBY_DEC_OAR_DAP == dolby_graph && DATMOS_VIRT_SPEAKER == u->static_params.virt_mode )
        dap_update_virtualisation_mode( output_spkr_mask,u);

    dap_params.height_filter_mode = get_dap_height_filter_mode(u->static_params.speakers, u->static_params.virt_mode,
                                                               u->dynamic_params.height_filter_enable);

    /* Set properties of DAP */
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP params height filter set to %d", dap_params.height_filter_mode);
    g_object_set(G_OBJECT(comp_holder->dap), "height-filter", dap_params.height_filter_mode, NULL );
    dap_params.rear_height_filter_mode = dap_params.height_filter_mode;

    GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP params rear height filter set to %d", dap_params.rear_height_filter_mode);
    g_object_set(G_OBJECT(comp_holder->dap), "rear-height-filter", dap_params.rear_height_filter_mode, NULL );

    GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP params virtualizer angles set");

    dap_params.virtualizer.virtualizer_height_speaker_angle = u->static_params.height_angle;
    dap_params.virtualizer.is_valid_virtualizer_height_speaker_angle = 1;

    dap_params.virtualizer.virtualizer_front_speaker_angle = u->static_params.front_angle;
    dap_params.virtualizer.is_valid_virtualizer_front_speaker_angle = 1;

    dap_params.virtualizer.virtualizer_surround_speaker_angle = u->static_params.surr_angle;
    dap_params.virtualizer.is_valid_virtualizer_surround_speaker_angle = 1;

    dap_params.virtualizer.virtualizer_rear_surround_speaker_angle = u->static_params.rear_surr_angle;
    dap_params.virtualizer.is_valid_virtualizer_rear_surround_speaker_angle = 1;

    dap_params.virtualizer.virtualizer_rear_height_speaker_angle = u->static_params.rear_height_angle;
    dap_params.virtualizer.is_valid_virtualizer_rear_height_speaker_angle = 1;

    GST_CAT_DEBUG(GST_CAT_DEFAULT, "\t{ virtualizer height speaker_angle = %d", dap_params.virtualizer.virtualizer_height_speaker_angle);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "\t  virtualizer front speaker angle = %d", dap_params.virtualizer.virtualizer_front_speaker_angle);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "\t  virtualizer surround speaker angle= %d", dap_params.virtualizer.virtualizer_surround_speaker_angle);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "\t  virtualizer rear surround speaker angle = %d", dap_params.virtualizer.virtualizer_rear_surround_speaker_angle);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "\t  virtualizer rear height speaker angle = %d }", dap_params.virtualizer.virtualizer_rear_height_speaker_angle);
    g_object_set(G_OBJECT(comp_holder->dap), "virtualizer", &dap_params.virtualizer, NULL );

    /* Bass extraction */
    dap_params.bass_extraction_enable = u->static_params.b_bass_extraction_enable;
    dap_params.bass_extraction_cutoff_freq = u->static_params.bass_cutoff;
    dap_params.bass_extraction_lfe_gain = u->static_params.bass_lfe_gain;

    GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP params bass extraction = %d", dap_params.bass_extraction_enable);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "DAP params bass extraction cutoff freq = %d", dap_params.bass_extraction_cutoff_freq);
    g_object_set(G_OBJECT(comp_holder->dap), "bass-extraction-enable", dap_params.bass_extraction_enable, NULL );
    g_object_set(G_OBJECT(comp_holder->dap), "bass-extraction-cutoff-freq", dap_params.bass_extraction_cutoff_freq,
                 NULL );
    g_object_set(G_OBJECT(comp_holder->dap), "bass-extraction-lfe-gain", dap_params.bass_extraction_lfe_gain,
                 NULL );

    return output_spkr_mask;
}

bool dlb_dap_get_channel_format_ar_mask (uint64_t speakers, dlb_dap_channel_format_t *fmt)
{
    int idx, heights = 0, grounds = 0, lfe = 0;

    if (fmt == NULL ) {
        return false;
    }

    for (idx = 0; idx <= AR_SPEAKER_MASK_MAX_INDEX; ++idx) {
        uint64_t mask = 1 << idx;
        if (speakers & mask & AR_SPEAKER_HEIGHTS_MASK) {
            heights = AR_SPEAKER_IS_SINGLE(mask) ? heights + 1 : heights + 2;
        } else if (speakers & mask & AR_SPEAKER_LFE_MASK) {
            lfe = 1;
        } else if (speakers & mask) {
            grounds = AR_SPEAKER_IS_SINGLE(mask) ? grounds + 1 : grounds + 2;
        }
    }

    fmt->ground_channel_num = grounds;
    fmt->height_channel_num = heights;
    fmt->lfe = lfe;
    fmt->channel_num = grounds + heights + lfe;

    return true;
}

