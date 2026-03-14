/* pa_qti_stt_test.c
 *
 * Copyright (c) 2020 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 *
 */

#include <stdio.h>
#include <getopt.h>
#include <stdlib.h>
#include <stdint.h>
#include <errno.h>
#include <gio/gio.h>

#define MAX_SECTORS 8
#define PA_QTI_MAX_G_OBJ_PATH 256
#define PA_QTI_QAHW_DBUS_OBJECT_PATH_PREFIX "/org/pulseaudio/ext/qahw"
#define PA_QTI_QAHW_DBUS_MODULE_IFACE "org.PulseAudio.Ext.Qahw.Module"
#define PA_QTI_MODULE_ID "primary"

#define memscpy(dst, dst_size, src, bytes_to_copy) \
        (void) memcpy(dst, src, MIN(dst_size, bytes_to_copy))

int debug;
int terminate;
struct qahw_source_tracking_param {
    uint8_t   vad[MAX_SECTORS];
    uint16_t  doa_speech;
    uint16_t  doa_noise[3];
    uint8_t   polar_activity[360];
}st_params;

struct pa_sound_focus_param {
    uint16_t  start_angle[MAX_SECTORS];
    uint8_t   enable[MAX_SECTORS];
    uint16_t  gain_step;
}sf_params = {.start_angle = {45, 125 , 210, 330,
                              65535, 65535, 65535, 65535},
              .enable = {1, 0, 1, 0},
              .gain_step = 50};

static pthread_mutex_t sourcetrack_lock;

static void pa_qti_stt_usage(void)
{
     printf("\nUsage : pa_qti_stt_test [--sf_input] [--verbose] [-h]\n");
     printf("\n--sf_input(optional) : Pass this if you want to set intial soundfocus param values\n");
     printf("\n--verbose(optional) : Pass this if you want more debug logs\n");
     printf("\nEg: pa_qti_stt_test\n");
     printf("\nEg: pa_qti_stt_test --sf_input\n");
     printf("\nFor Help : Run pa_qti_stt_test -h\n");
}

static void read_soundfocus_param(void)
{
     uint16_t start_angle[4] = {0};
     uint8_t enable_sector[4] = {0};
     uint16_t gain_step;

     printf("\nEnter soundfocusparams startangle :::::");
     scanf("%hd %hd %hd %hd",&start_angle[0], &start_angle[1],
                             &start_angle[2], &start_angle[3]);
     memscpy(&sf_params.start_angle, sizeof(sf_params.start_angle), start_angle, sizeof(start_angle));

     printf("\nEnter soundfocusparams enablesector :::::");
     scanf("%hhd %hhd %hhd %hhd",&enable_sector[0], &enable_sector[1],
                                 &enable_sector[2], &enable_sector[3]);
     memscpy(&sf_params.enable, sizeof(sf_params.enable), enable_sector, sizeof(enable_sector));

     printf("\nEnter soundfocusparams gainstep:::::");
     scanf("%hd",&gain_step);
     memscpy(&sf_params.gain_step, sizeof(sf_params.gain_step), &gain_step, sizeof(gain_step));

     if (debug) {
         printf("Input Given\n");
         printf("angle1:%d angle2:%d\n", sf_params.start_angle[0], sf_params.start_angle[1]);
         printf("angle3:%d angle4:%d\n", start_angle[2], sf_params.start_angle[3]);
         printf("sector1:%d sector2:%d\n", sf_params.enable[0], sf_params.enable[1]);
         printf("sector3:%d sector4:%d\n", sf_params.enable[2], sf_params.enable[3]);
         printf("gain_step:%d\n", sf_params.gain_step);
     }

}

void terminate_signal_handler(int signal __unused)
{
    pthread_mutex_lock(&sourcetrack_lock);
    terminate = 1;
    pthread_mutex_unlock(&sourcetrack_lock);
}

void sourcetrack_signal_handler(int signal __unused)
{
/* Function to read keyboard interupt to enable user to set parameters
   for sourcetracking usecase Dynamically */

    pthread_mutex_lock(&sourcetrack_lock);
    read_soundfocus_param();
    pthread_mutex_unlock(&sourcetrack_lock);
}

static int pa_qti_set_soundfocus_params(GDBusConnection *conn, char *g_obj_path)
{
   GVariantBuilder sf_builder;
   GVariant *sector, *enable, *gain, *sf_value;
   GVariant *ret;
   GError *error = NULL;


   if (debug)
       printf("Enter: conn %p..obj path %s\n", conn, g_obj_path);

   g_variant_builder_init(&sf_builder, G_VARIANT_TYPE("(aqayq)"));
   sector  = g_variant_new_fixed_array(G_VARIANT_TYPE_UINT16,
                                     (gconstpointer)&sf_params.start_angle[0],
                                     MAX_SECTORS, sizeof(guint16));
   g_variant_builder_add_value(&sf_builder, sector);
   enable = g_variant_new_fixed_array(G_VARIANT_TYPE_BYTE,
                                     (gconstpointer)&sf_params.enable[0],
                                     MAX_SECTORS, sizeof(guchar));
   g_variant_builder_add_value(&sf_builder, enable);
   g_variant_builder_add(&sf_builder, "q", (guint16)sf_params.gain_step);


   sf_value = g_variant_builder_end(&sf_builder);
   sf_value = g_variant_new("(@(aqayq))", sf_value);
   if (debug) {
      printf("Sf value %s\n",g_variant_print(sf_value, FALSE));
   }

   ret = g_dbus_connection_call_sync(conn,
                                     NULL,
                                     g_obj_path,
                                     PA_QTI_QAHW_DBUS_MODULE_IFACE,
                                     "SetSoundFocus",
                                     sf_value,
                                     NULL,
                                     G_DBUS_CALL_FLAGS_NONE,
                                     -1,
                                     NULL,
                                     &error);
    if (ret == NULL) {
        g_printerr("%s: Error invoking SetSoundFocus: %s\n", __func__, error->message);
        g_error_free(error);
        return -1;
    }

    g_variant_unref(ret);
    return 0;
}

static int pa_qti_get_soundfocus_params(GDBusConnection *conn, char *g_obj_path)
{
   GVariant *sector, *enable, *sf_value;
   GVariantIter sf_value_i, ret_i;
   gconstpointer value;
   GVariant *ret;
   GError *error = NULL;
   gsize n_elements = 0;

   if (debug)
       printf("Enter: conn %p..obj path %s\n", conn, g_obj_path);

   ret = g_dbus_connection_call_sync(conn,
                                     NULL,
                                     g_obj_path,
                                     PA_QTI_QAHW_DBUS_MODULE_IFACE,
                                     "GetSoundFocus",
                                     NULL,
                                     G_VARIANT_TYPE("((aqayq))"),
                                     G_DBUS_CALL_FLAGS_NONE,
                                     -1,
                                     NULL,
                                     &error);
    if (ret == NULL) {
        g_printerr("%s: Error invoking GetSoundFocus: %s\n", __func__, error->message);
        g_error_free(error);
        return -1;
    }

    if (debug)
        printf("Return value %s\n", g_variant_print(ret, FALSE));

    g_variant_iter_init(&ret_i, ret);
    sf_value = g_variant_iter_next_value(&ret_i);
    g_variant_iter_init(&sf_value_i, sf_value);
    sector = g_variant_iter_next_value(&sf_value_i);
    value = g_variant_get_fixed_array(sector, &n_elements, sizeof(guint16));
    memscpy(&sf_params.start_angle[0], (MAX_SECTORS * sizeof(guint16)), value, (n_elements * sizeof(guint16)));
    enable = g_variant_iter_next_value(&sf_value_i);
    value = g_variant_get_fixed_array(enable, &n_elements, sizeof(guchar));
    memscpy(&sf_params.enable[0], (MAX_SECTORS * sizeof(guchar)), value, (n_elements * sizeof(guchar)));
    g_variant_iter_next(&sf_value_i, "q", &sf_params.gain_step);

    g_variant_unref(sf_value);
    g_variant_unref(sector);
    g_variant_unref(enable);
    g_variant_unref(ret);
    return 0;
}

static int pa_qti_get_sourcetrack_params(GDBusConnection *conn, char *g_obj_path)
{
   GVariant *vad, *doa_noise, *polar_activity, *st_value;
   GVariantIter ret_i, st_value_i;
   gconstpointer value;
   GVariant *ret;
   GError *error = NULL;
   gsize n_elements = 0;

   if (debug)
       printf("Enter: conn %p..obj path %s\n", conn, g_obj_path);

   ret = g_dbus_connection_call_sync(conn,
                                     NULL,
                                     g_obj_path,
                                     PA_QTI_QAHW_DBUS_MODULE_IFACE,
                                     "GetSourceTracking",
                                     NULL,
                                     G_VARIANT_TYPE("((ayqaqay))"),
                                     G_DBUS_CALL_FLAGS_NONE,
                                     -1,
                                     NULL,
                                     &error);
    if (ret == NULL) {
        g_printerr("%s: Error invoking GetSourceTracking: %s\n", __func__, error->message);
        g_error_free(error);
        return -1;
    }
    if (debug)
        printf("Return value %s\n",g_variant_print(ret, FALSE));

    g_variant_iter_init(&ret_i, ret);
    st_value = g_variant_iter_next_value(&ret_i);
    g_variant_iter_init(&st_value_i, st_value);
    vad = g_variant_iter_next_value(&st_value_i);
    value = g_variant_get_fixed_array(vad, &n_elements, sizeof(guchar));
    memscpy(&st_params.vad[0], (MAX_SECTORS * sizeof(guchar)), value, (n_elements * sizeof(guchar)));
    g_variant_iter_next(&st_value_i, "q", &st_params.doa_speech);
    doa_noise = g_variant_iter_next_value(&st_value_i);
    value = g_variant_get_fixed_array(doa_noise, &n_elements, sizeof(guint16));
    memscpy(&st_params.doa_noise[0], (3 * sizeof(guint16)), value, (n_elements * sizeof(guint16)));
    polar_activity = g_variant_iter_next_value(&st_value_i);
    value = g_variant_get_fixed_array(polar_activity, &n_elements, sizeof(guchar));
    memscpy(&st_params.polar_activity[0], (360 * sizeof(gchar)), value, (n_elements * sizeof(guchar)));

    g_variant_unref(st_value);
    g_variant_unref(vad);
    g_variant_unref(doa_noise);
    g_variant_unref(polar_activity);
    g_variant_unref(ret);
    return 0;
}

static void read_sourcetrack_data(void)
{
    int idx =0, status = 0,count = 0, sect = 0;
    const gchar *s_address = NULL;
    GDBusConnection *conn = NULL;
    char g_obj_path[PA_QTI_MAX_G_OBJ_PATH] = "";
    GError *error = NULL;

    printf("Get Pulse DBUS address\n");
    s_address = getenv("PULSE_DBUS_SERVER");
    if (!s_address) {
        g_info("Pulse DBus server address not set, use default address\n");
        conn = g_dbus_connection_new_for_address_sync(
                             "unix:path=/var/run/pulse/dbus-socket",
                             G_DBUS_CONNECTION_FLAGS_AUTHENTICATION_CLIENT,
                             NULL, NULL, &error);
    } else {
        g_info("server address %s\n", s_address);
        conn = g_dbus_connection_new_for_address_sync(s_address,
                             G_DBUS_CONNECTION_FLAGS_AUTHENTICATION_CLIENT,
                             NULL, NULL, &error);
    }

    if (conn == NULL) {
         g_printerr("%s: Error connecting to D-Bus address %s: %s\n", __func__, s_address, error->message);
         g_error_free(error);
         return;
    }

    printf("Get PA QAHW dbus object path\n");
    g_snprintf(g_obj_path, PA_QTI_MAX_G_OBJ_PATH,
               "%s/%s", PA_QTI_QAHW_DBUS_OBJECT_PATH_PREFIX, PA_QTI_MODULE_ID);

    if (debug)
        printf("Dbus conn %p...object path %s\n", conn, g_obj_path);

    printf("Read STT parameters\n");
    while (!terminate) {
        sleep(1);

        pthread_mutex_lock(&sourcetrack_lock);
        printf("Set SoundFocus Params from app\n");
        status = pa_qti_set_soundfocus_params(conn, &g_obj_path[0]);
        if (status != 0)
            printf("Error.Failed Set SoundFocus Params\n");

        printf("Get SoundFocus Params from app\n");
        status = pa_qti_get_soundfocus_params(conn, &g_obj_path[0]);
        if (status < 0) {
                printf("Failed to get sound focus params\n");
        } else {
           for (idx = 0; idx < 4; idx++){
                printf("\nstart_angle[%d]=%d",idx,
                        sf_params.start_angle[idx]);
                printf(" enable[%d]=%d",idx,
                        sf_params.enable[idx]);
                printf(" gain=%d\n",sf_params.gain_step);
           }
        }

        printf("Get SourceTrack Params from app\n");
        status = pa_qti_get_sourcetrack_params(conn, &g_obj_path[0]);
        if (status < 0) {
            printf ("Failed to get source tracking params\n");
        } else {
            for (idx = 0; idx < 4; idx++){
                printf("vad[%d]=%d ",idx, st_params.vad[idx]);
                if (idx < 3)
                    printf("doa_noise[%d]=%d \n",
                            idx, st_params.doa_noise[idx]);
            }
            printf("doa_speech=%d\n",st_params.doa_speech);
            printf("polar_activity:");
            for (sect = 0; sect < 4; sect++ ){
                printf("\nSector No-%d:\n",sect + 1);
                idx = sf_params.start_angle[sect];
                count = sf_params.start_angle[(sect + 1)%4] -
                        sf_params.start_angle[sect];
                if (count <0)
                    count = count + 360;
                do {
                    printf("%d,",st_params.polar_activity[idx%360]);
                    count--;
                    idx++;
                } while (count);
                printf("\n");
            }
        }
        pthread_mutex_unlock(&sourcetrack_lock);
    }
}

int main (int argc, char *argv) {
   int source_index;
   int sf_input = 0;

   struct option long_options[] = {
        {"sf_params", no_argument, &sf_input, 1},
        {"verbose", no_argument, &debug, 1},
        {"help", no_argument, 0, 'h'},
        {0,0,0,0}
   };

   int opt = 0;
   int opt_index = 0;

   while ((opt = getopt_long(argc,
                          (char * const *)argv,
                          "-h",
                          long_options,
                          &opt_index)) != -1) {

       printf("for argument %c, value is %s\n", opt, optarg);

       switch(opt) {
           case 0:
               printf("option %s: %d\n", long_options[opt_index].name,
                                      *(long_options[opt_index].flag));
               break;
           case 'h':
           default :
               pa_qti_stt_usage();
               return 0;
               break;
       }
   }

   if (sf_input)
       read_soundfocus_param();

   if (pthread_mutex_init(&sourcetrack_lock, NULL) != 0) {
       printf("\n mutex init failed\n");
       return 0;
   }

   if (signal(SIGQUIT, sourcetrack_signal_handler) == SIG_ERR)
      printf("Failed to register SIGQUIT:%d\n",errno);
   else
      printf("NOTE::::To set sourcetracking params at runtime press 'Ctrl+\\' from keyboard\n");

   if (signal(SIGINT, terminate_signal_handler) == SIG_ERR)
      printf("Failed to register SIGQUIT:%d\n",errno);

   read_sourcetrack_data();
   pthread_mutex_destroy(&sourcetrack_lock);

   return 0;
}
