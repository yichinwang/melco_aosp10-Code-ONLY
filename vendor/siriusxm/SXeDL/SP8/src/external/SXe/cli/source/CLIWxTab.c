/************************************************************************
 *
 *            CLI_WXTAB.C
 *            ===========
 *
 *                                 Copyright 2013 Sirius XM Radio, Inc. 
 *                                                 All Rights Reserved. 
 *               Licensed Materials - Property of Sirius XM Radio, Inc. 
 *
 *    Test Program for the SXM WxTab SDK
 *
 ************************************************************************/
#include <sxm_build.h>
#if SXM_USE_WXTAB
#include <sxm_wxtab.h>
#include <sxm_sdk_cli.h>

#define CLI_WXTAB_STORED_MAX (10)

static int update = 0;
static int extract_windex = 0;
static int extract_sindex = 0;
static SXMWXTabWeatherObject stored_w[CLI_WXTAB_STORED_MAX];
static SXMWXTabSkiObject stored_s[CLI_WXTAB_STORED_MAX];
static PPOISpec ppois[256];

#if SXM_USE_FIX
/* for fixed point operations, need strings to print numbers correctly */
static char sPrint1[SXM_FIXED_DISPLAY_BUFFER_SIZE], sPrint2[SXM_FIXED_DISPLAY_BUFFER_SIZE];
#else
/* Value to use for float point comparisons. If value is smaller than this define, it means that amount is 0 */
#define CLI_WXTAB_PAMOUNT_LOWEST_VALUE (0.001f)
#endif

static void callback_wxtab(int type, int param) {
    cli_print_status("wxtab", type, param);
}

static Value *help_command(CliParserDesc, int);

static void show_location(SXMWxTabLocation *location) {
    int rc = SXM_E_OK; 

    if ((rc = sxm_states_register()) != SXM_E_OK)
        cli_sdk_error("sxm_states_register", rc);

    cli_printf("State: %s, LocID: %u",
        sxm_states_abbr(location->state), location->id);
    sxm_states_unregister();
    if (location->user_flag & SXM_LOCATION_IS_IN_PPOIS)
    {
        cli_printf("Location in PPOI list, flag 0x%x", location->user_flag & 0xFF);
    }
    if (location->user_flag & SXM_LOCATION_IS_IN_EXTRACTION)
    {
        cli_printf("Located in extraction area.");
    }
    cli_printf("Name: %s", location->name);
#if SXM_USE_FIX
    cli_printf("Coordinates: lat %s, lon %s", sxm_fix_sprint(sPrint1, location->lat), sxm_fix_sprint(sPrint2, location->lon));
    cli_printf("Airport ICAO code %s", location->icao);

    if (location->valid & (1 << SXM_WXTAB_LOCATION_ICOD_VALID))
        cli_printf("distance to airport %s", sxm_fix_sprint(sPrint1, location->icod));
    else
        cli_printf("");

    if (location->valid & (1 << SXM_WXTAB_LOCATION_DISTANCE_VALID))
        cli_printf("Distance to center point %s", sxm_fix_sprint(sPrint1, location->distance));
#else
    cli_printf("Coordinates: lat %f, lon %f", location->lat, location->lon);
    cli_printf("Airport ICAO code %s", location->icao);

    if (location->valid & (1 << SXM_WXTAB_LOCATION_ICOD_VALID))
        cli_printf("distance to airport %f m", location->icod);
    else
        cli_printf("");

    if (location->valid & (1 << SXM_WXTAB_LOCATION_DISTANCE_VALID))
        cli_printf("Distance to center point %f", location->distance);
#endif
    cli_printf("--------------------------------");
}

static void show_weather(SXMWXTabWeatherObject *weather) {
    int i;

    puts("--------------------------------");
    puts("---Weather reporting location---");
    puts("--------------------------------");

    show_location(&weather->location);
    for (i = 0; i <= SXM_WXTAB_FORECAST_MAX; i++)
    {
        if (CLI_ISBITSET(weather->data[i].valid,
            SXM_WXTAB_FORECAST_VALID)) {
            cli_printf("Forecast type %d", i);
            cli_printf("Weather event %u", weather->data[i].event);

            if (CLI_ISBITSET(weather->data[i].valid,
                SXM_WXTAB_WEATHER_TEMP_VALID))
                cli_printf("Current temperature %d",
                    weather->data[i].temp_cur);

            if (CLI_ISBITSET(weather->data[i].valid,
                SXM_WXTAB_WEATHER_TMIN_VALID))
                cli_printf("Minimum temperature %d",
                    weather->data[i].temp_min);

            if (CLI_ISBITSET(weather->data[i].valid,
                SXM_WXTAB_WEATHER_TMAX_VALID))
                cli_printf("Maximum temperature %d",
                    weather->data[i].temp_max);
            else
                cli_printf("");

            if (CLI_ISBITSET(weather->data[i].valid,
                SXM_WXTAB_WEATHER_POP_VALID)) {
                byte pop = 0;

                switch (weather->data[i].pop) {
                    case 0:
                    case 1:
                    case 2:
                    case 3:
                        pop = (byte)(weather->data[i].pop * 10);
                        break;
                    case 4:
                        pop = 50;
                        break;
                    case 5:
                        pop = 70;
                        break;
                    case 6:
                        pop = 90;
                        break;
                    case 7:
                        pop = 100;
                        break;
                }

                cli_printf("Probability of precipitation %u%%", pop);
            }

            if (CLI_ISBITSET(weather->data[i].valid, 
                SXM_WXTAB_WEATHER_PRECIP_VALID)) {
                const char *ptype = "\0";
                SXMFLOAT pamount_min = 0, pamount_max = 0;

                switch (weather->data[i].ptype) {
                    case 0:
                        ptype = "Rain";
                        break;
                    case 1:
                        ptype = "Snow";
                        break;
                    case 2:
                        ptype = "Mixed";
                        break;
                    case 3:
                        ptype = "Unknown";
                        break;
                }

#if SXM_USE_FIX
                switch (weather->data[i].amount) {
                    case 0:
                        pamount_max = sxm_fix_real(0, 1000);
                        break;
                    case 1:
                        pamount_min = sxm_fix_real(0, 1000);
                        pamount_max = sxm_fix_real(0, 10000);
                        break;
                    case 2:
                        pamount_min = sxm_fix_real(0, 10000);
                        pamount_max = sxm_fix_real(0, 25000);
                        break;
                    case 3:
                        pamount_min = sxm_fix_real(0, 25000);
                        pamount_max = sxm_fix_real(0, 50000);
                        break;
                    case 4:
                        pamount_min = sxm_fix_real(0, 50000);
                        pamount_max = sxm_fix_real(0, 75000);
                        break;
                    case 5:
                        pamount_min = sxm_fix_real(0, 75000);
                        pamount_max = sxm_fix_real(1, 00000);
                        break;
                    case 6:
                        pamount_min = sxm_fix_real(1, 00000);
                        pamount_max = sxm_fix_real(1, 50000);
                        break;
                    case 7:
                        pamount_min = sxm_fix_real(1, 50000);
                        pamount_max = sxm_fix_real(2, 00000);
                        break;
                    case 8:
                        pamount_min = sxm_fix_real(2, 00000);
                        pamount_max = sxm_fix_real(2, 50000);
                        break;
                    case 9:
                        pamount_min = sxm_fix_real(2, 50000);
                        pamount_max = sxm_fix_real(3, 00000);
                        break;
                    case 10:
                        pamount_min = sxm_fix_real(3, 00000);
                        pamount_max = sxm_fix_real(4, 00000);
                        break;
                    case 11:
                        pamount_min = sxm_fix_real(4, 00000);
                        pamount_max = sxm_fix_real(5, 00000);
                        break;
                    case 12:
                        pamount_min = sxm_fix_real(5, 00000);
                        pamount_max = sxm_fix_real(6, 00000);
                        break;
                    case 13:
                        pamount_min = sxm_fix_real(6, 00000);
                        pamount_max = sxm_fix_real(8, 00000);
                        break;
                    case 14:
                        pamount_min = sxm_fix_real(8, 00000);
                        pamount_max = sxm_fix_real(10, 00000);
                        break;
                    case 15:
                        pamount_min = sxm_fix_real(10, 00000);
                        pamount_max = sxm_fix_real(12, 00000);
                        break;
                    case 16:
                        pamount_min = sxm_fix_real(12, 00000);
                        pamount_max = sxm_fix_real(14, 00000);
                        break;
                    case 17:
                        pamount_min = sxm_fix_real(14, 00000);
                        pamount_max = sxm_fix_real(16, 00000);
                        break;
                    case 18:
                        pamount_min = sxm_fix_real(16, 00000);
                        pamount_max = sxm_fix_real(20, 00000);
                        break;
                    case 19:
                        pamount_min = sxm_fix_real(20, 00000);
                        pamount_max = sxm_fix_real(24, 00000);
                        break;
                    case 20:
                        pamount_min = sxm_fix_real(24, 00000);
                        pamount_max = sxm_fix_real(28, 00000);
                        break;
                    case 21:
                        pamount_min = sxm_fix_real(28, 00000);
                        pamount_max = sxm_fix_real(32, 00000);
                        break;
                    case 22:
                        pamount_min = sxm_fix_real(32, 00000);
                        pamount_max = sxm_fix_real(36, 00000);
                        break;
                    case 23:
                        pamount_min = sxm_fix_real(36, 00000);
                        pamount_max = sxm_fix_real(40, 00000);
                        break;
                    case 24:
                        pamount_min = sxm_fix_real(40, 00000);
                        pamount_max = sxm_fix_real(44, 00000);
                        break;
                    case 25:
                        pamount_min = sxm_fix_real(44, 00000);
                        pamount_max = sxm_fix_real(48, 00000);
                        break;
                    case 26:
                        pamount_min = sxm_fix_real(48, 00000);
                        pamount_max = sxm_fix_real(52, 00000);
                        break;
                    case 27:
                        pamount_min = sxm_fix_real(52, 00000);
                        pamount_max = sxm_fix_real(56, 00000);
                        break;
                    case 28:
                        pamount_min = sxm_fix_real(56, 00000);
                        pamount_max = sxm_fix_real(60, 00000);
                        break;
                    case 29:
                        pamount_min = sxm_fix_real(60, 00000);
                        pamount_max = sxm_fix_real(64, 00000);
                        break;
                    case 30:
                        pamount_min = sxm_fix_real(64, 00000);
                        break;
                }
                cli_printf("Precipitation type %s", ptype);

                if ((pamount_min > 0) && (pamount_max > 0))
                    cli_printf("amount from %s to %s inches.",
                        sxm_fix_sprint(sPrint1, pamount_min), sxm_fix_sprint(sPrint2, pamount_max));
                else if ((pamount_min == 0) && (pamount_max > 0))
                    cli_printf("amount upto %s inches.",
                        sxm_fix_sprint(sPrint1, pamount_max));
                else if ((pamount_min > 0) && (pamount_max == 0))
                    cli_printf("amount from %s inches.", sxm_fix_sprint(sPrint1, pamount_min));
                else if ((pamount_min == 0) && (pamount_max == 0))
                    cli_printf("amount is unknown.");
#else
                switch (weather->data[i].amount) {
                    case 0:
                        pamount_max = 0.01f;
                        break;
                    case 1:
                        pamount_min = 0.01f;
                        pamount_max = 0.1f;
                        break;
                    case 2:
                        pamount_min = 0.1f;
                        pamount_max = 0.25f;
                        break;
                    case 3:
                        pamount_min = 0.25f;
                        pamount_max = 0.5f;
                        break;
                    case 4:
                        pamount_min = 0.5f;
                        pamount_max = 0.75f;
                        break;
                    case 5:
                        pamount_min = 0.75f;
                        pamount_max = 1.0f;
                        break;
                    case 6:
                        pamount_min = 1.0f;
                        pamount_max = 1.5f;
                        break;
                    case 7:
                        pamount_min = 1.5f;
                        pamount_max = 2.0f;
                        break;
                    case 8:
                        pamount_min = 2.0f;
                        pamount_max = 2.5f;
                        break;
                    case 9:
                        pamount_min = 2.5f;
                        pamount_max = 3.0f;
                        break;
                    case 10:
                        pamount_min = 3.0f;
                        pamount_max = 4.0f;
                        break;
                    case 11:
                        pamount_min = 4.0f;
                        pamount_max = 5.0f;
                        break;
                    case 12:
                        pamount_min = 5.0f;
                        pamount_max = 6.0f;
                        break;
                    case 13:
                        pamount_min = 6.0f;
                        pamount_max = 8.0f;
                        break;
                    case 14:
                        pamount_min = 8.0f;
                        pamount_max = 10.0f;
                        break;
                    case 15:
                        pamount_min = 10.0f;
                        pamount_max = 12.0f;
                        break;
                    case 16:
                        pamount_min = 12.0f;
                        pamount_max = 14.0f;
                        break;
                    case 17:
                        pamount_min = 14.0f;
                        pamount_max = 16.0f;
                        break;
                    case 18:
                        pamount_min = 16.0f;
                        pamount_max = 20.0f;
                        break;
                    case 19:
                        pamount_min = 20.0f;
                        pamount_max = 24.0f;
                        break;
                    case 20:
                        pamount_min = 24.0f;
                        pamount_max = 28.0f;
                        break;
                    case 21:
                        pamount_min = 28.0f;
                        pamount_max = 32.0f;
                        break;
                    case 22:
                        pamount_min = 32.0f;
                        pamount_max = 36.0f;
                        break;
                    case 23:
                        pamount_min = 36.0f;
                        pamount_max = 40.0f;
                        break;
                    case 24:
                        pamount_min = 40.0f;
                        pamount_max = 44.0f;
                        break;
                    case 25:
                        pamount_min = 44.0f;
                        pamount_max = 48.0f;
                        break;
                    case 26:
                        pamount_min = 48.0f;
                        pamount_max = 52.0f;
                        break;
                    case 27:
                        pamount_min = 52.0f;
                        pamount_max = 56.0f;
                        break;
                    case 28:
                        pamount_min = 56.0f;
                        pamount_max = 60.0f;
                        break;
                    case 29:
                        pamount_min = 60.0f;
                        pamount_max = 64.0f;
                        break;
                    case 30:
                        pamount_min = 64.0f;
                        break;
                }
                cli_printf("Precipitation type %s", ptype);

                if ((pamount_min > CLI_WXTAB_PAMOUNT_LOWEST_VALUE) &&
                    (pamount_max > CLI_WXTAB_PAMOUNT_LOWEST_VALUE))
                    cli_printf("amount from %f to %f inches.",
                        pamount_min, pamount_max);
                else if ((pamount_min < CLI_WXTAB_PAMOUNT_LOWEST_VALUE) && 
                    (pamount_max > CLI_WXTAB_PAMOUNT_LOWEST_VALUE))
                    cli_printf("amount upto %f inches.",
                        pamount_max);
                else if ((pamount_min > CLI_WXTAB_PAMOUNT_LOWEST_VALUE) && 
                    (pamount_max < CLI_WXTAB_PAMOUNT_LOWEST_VALUE))
                    cli_printf("amount from %f inches.", pamount_min);
                else if ((pamount_min < CLI_WXTAB_PAMOUNT_LOWEST_VALUE) &&
                    (pamount_max < CLI_WXTAB_PAMOUNT_LOWEST_VALUE))
                    cli_printf("amount is unknown.");
#endif
            }

            if (CLI_ISBITSET(weather->data[i].valid, 
                SXM_WXTAB_WEATHER_WIND_VALID)) {

                if (weather->data[i].wspeed == 0xf)
                    cli_printf("Wind speed is 75 MPH or greather");
                else if (weather->data[i].wspeed == 0)
                    cli_printf("Wind speed is 0 MPH");
                else
                    cli_printf("Wind speed is %u MPH",
                        weather->data[i].wspeed * 5);

                if (weather->data[i].wspeed != 0) {
                    const char *direction = "\0";

                    switch (weather->data[i].wdir) {
                        case 0:
                            direction = "N";
                            break;
                        case 1:
                            direction = "NNE";
                            break;
                        case 2:
                            direction = "NE";
                            break;
                        case 3:
                            direction = "ENE";
                            break;
                        case 4:
                            direction = "E";
                            break;
                        case 5:
                            direction = "ESE";
                            break;
                        case 6:
                            direction = "SE";
                            break;
                        case 7:
                            direction = "SSE";
                            break;
                        case 8:
                            direction = "S";
                            break;
                        case 9:
                            direction = "SSW";
                            break;
                        case 10:
                            direction = "SW";
                            break;
                        case 11:
                            direction = "WSW";
                            break;
                        case 12:
                            direction = "W";
                            break;
                        case 13:
                            direction = "WNW";
                            break;
                        case 14:
                            direction = "NW";
                            break;
                        case 15:
                            direction = "NNW";
                            break;
                    }

                    cli_printf("direction: %s", direction);
                }
            }

            if (CLI_ISBITSET(weather->data[i].valid, 
                SXM_WXTAB_WEATHER_HUMID_VALID)) {
                byte humid_min = 0;
                byte humid_max = 0;

                switch (weather->data[i].humidity) {
                    case 0:
                        humid_max = 10;
                        break;
                    case 1:
                        humid_min = 10;
                        humid_max = 20;
                        break;
                    case 2:
                        humid_min = 20;
                        humid_max = 30;
                        break;
                    case 3:
                        humid_min = 30;
                        humid_max = 50;
                        break;
                    case 4:
                        humid_min = 50;
                        humid_max = 70;
                        break;
                    case 5:
                        humid_min = 70;
                        humid_max = 80;
                        break;
                    case 6:
                        humid_min = 80;
                        humid_max = 90;
                        break;
                    case 7:
                        humid_min = 90;
                        humid_max = 100;
                        break;
                }
                cli_printf("Humidity %u-%u%%.", humid_min,
                    humid_max);
            }

            if (CLI_ISBITSET(weather->data[i].valid, 
                SXM_WXTAB_WEATHER_CLOUD_VALID))
                switch(weather->data[i].cloud) {
                    case 0:
                        puts("No clouds.");
                        break;
                    case 1:
                        puts("Few clouds."); 
                        break;
                    case 2:
                        puts("Scattered clouds.");
                        break;
                    case 3:
                        puts("Broken clouds.");
                        break;
                    case 4:
                        puts("Overcast.");
                        break;
                }

            if (CLI_ISBITSET(weather->data[i].valid, 
                SXM_WXTAB_WEATHER_UV_VALID))
                switch(weather->data[i].uv) {
                    case 0:
                        puts("Low UV.");
                        break;
                    case 1:
                    case 2:
                        puts("Moderate UV."); 
                        break;
                    case 3:
                        puts("High UV.");
                        break;
                    case 4:
                    case 5:
                    case 6:
                        puts("Very high UV.");
                        break;
                    case 7:
                        puts("Extreme UV.");
                        break;
                }

            if (CLI_ISBITSET(weather->data[i].valid, 
                SXM_WXTAB_WEATHER_AIR_VALID))
                switch(weather->data[i].airq) {
                    case 0:
                        puts("Good air quality.");
                        break;
                    case 1:
                        puts("Moderate air quality.");
                        break;
                    case 2:
                        puts("Air quality unhealthy "
                            "for sensitive groups.");
                        break;
                    case 3:
                        puts("Unhealthy air quality.");
                        break;
                    case 4:
                        puts("Very unhealthy air quality.");
                        break;
                    case 5:
                        puts("Dangerous air quality.");
                        break;
                }

            if (CLI_ISBITSET(weather->data[i].valid, 
                SXM_WXTAB_WEATHER_POLLEN_VALID))
                switch(weather->data[i].pollen) {
                    case 0:
                    case 1:
                    case 2:
                    case 3:
                        puts("Low pollen level.");
                        break;
                    case 4:
                    case 5:
                    case 6:
                    case 7:
                        puts("Moderate pollen level.");
                        break;
                    case 8:
                    case 9:
                    case 10:
                    case 11:
                    case 12:
                        puts("High pollen level.");
                        break;
                }
        }
    }

    puts("--------------------------------");
    puts("--------------------------------");
    puts("");
}

static void show_ski(SXMWXTabSkiObject *ski) {
    puts("--------------------------------");
    puts("------Ski area information------");
    puts("--------------------------------");

    show_location(&ski->location);

    if (CLI_ISBITSET(ski->conditions.valid,
        SXM_WXTAB_SKI_CONDITIONS_VALID)) {

        if (CLI_ISBITSET(ski->conditions.valid,
            SXM_WXTAB_SKI_CONDITIONS_OPSTAT_VALID)) {
            if (ski->conditions.status) {
                puts("Ski area is operational.");
            } else {
                puts("Ski area is non-operational.");
            }
        }
        
        if (CLI_ISBITSET(ski->conditions.valid,
            SXM_WXTAB_SKI_CONDITIONS_EVENT_VALID)) {
            cli_printf("Weather event code %u.", ski->conditions.event);
        }
        
        if (CLI_ISBITSET(ski->conditions.valid,
            SXM_WXTAB_SKI_CONDITIONS_TEMP_VALID)) {
            cli_printf("Temperature %d F.", ski->conditions.temp);
        }

        if (CLI_ISBITSET(ski->conditions.valid,
            SXM_WXTAB_SKI_CONDITIONS_SWIND_VALID)) {
            switch(ski->conditions.wind) {
                case 0:
                    puts("Calm wind.");
                    break;
                case 1:
                    puts("Mild wind.");
                    break;
                case 2:
                    puts("Moderate wind.");
                    break;
                case 3:
                    puts("Strong wind.");
                    break;
                case 4:
                    puts("Gusty wind.");
                    break;
                case 5:
                    puts("Very strong wind.");
                    break;
                case 6:
                    puts("Wind is too strong - skiing not recommended.");
                    break;
            }
        }

        if (CLI_ISBITSET(ski->conditions.valid,
            SXM_WXTAB_SKI_CONDITIONS_SNOW_VALID)) {
            switch(ski->conditions.snow) {
                case 0:
                    puts("Powder snow.");
                    break;
                case 1:
                    puts("Hard packed snow.");
                    break;
                case 2:
                    puts("Wet packed snow.");
                    break;
                case 3:
                    puts("Loose granular snow.");
                    break;
                case 4:
                    puts("Wet granular snow.");
                    break;
                case 5:
                    puts("Frozen granular snow.");
                    break;
                case 6:
                    puts("ICY snow.");
                    break;
                case 7:
                    puts("Mixed conditions snow.");
                    break;
            }
        }

        if (CLI_ISBITSET(ski->conditions.valid,
            SXM_WXTAB_SKI_CONDITIONS_BMIN_VALID) && 
            CLI_ISBITSET(ski->conditions.valid,
            SXM_WXTAB_SKI_CONDITIONS_BMAX_VALID)) {
            cli_printf("Base snow depth from %u to %u inches",
                ski->conditions.bmin, ski->conditions.bmax);
        } else if (CLI_ISBITSET(ski->conditions.valid,
            SXM_WXTAB_SKI_CONDITIONS_BMIN_VALID)) {
            cli_printf("Minimum base snow depth %u inches",
                ski->conditions.bmin);
        } else if (CLI_ISBITSET(ski->conditions.valid,
            SXM_WXTAB_SKI_CONDITIONS_BMAX_VALID)) {
            cli_printf("Maximum base snow depth %u inches",
                ski->conditions.bmax);
        }

        if (CLI_ISBITSET(ski->conditions.valid,
            SXM_WXTAB_SKI_CONDITIONS_NEW_VALID)) {

            byte min = 0, max = 0;

            switch(ski->conditions.new_snow) {
                case 1:
                    max = 1;
                    break;
                case 2:
                    min = 1;
                    max = 2;
                    break;
                case 3:
                    min = 2;
                    max = 3;
                    break;
                case 4:
                    min = 3;
                    max = 4;
                    break;
                case 5:
                    min = 4;
                    max = 6;
                    break;
                case 6:
                    min = 6;
                    max = 8;
                    break;
                case 7:
                    min = 8;
                    max = 10;
                    break;
                case 8:
                    min = 10;
                    max = 12;
                    break;
                case 9:
                    min = 12;
                    max = 16;
                    break;
                case 10:
                    min = 16;
                    max = 20;
                    break;
                case 11:
                    min = 20;
                    max = 24;
                    break;
                case 12:
                    min = 24;
                    max = 30;
                    break;
                case 13:
                    min = 30;
                    max = 36;
                    break;
                case 14:
                    min = 36;
                    max = 42;
                    break;
                case 15:
                    min = 42;
                    break;
            }

            if (min && max) {
                cli_printf("New snow depth from %u to %u inches.", min, max);
            } else if (min) {
                cli_printf("New snow depth more than %u inches.", min);
            } else if (max) {
                cli_printf("New snow depth less than %u inches.", max);
            } else {
                cli_printf("No new snow.");
            }
        }

        if (CLI_ISBITSET(ski->conditions.valid,
            SXM_WXTAB_SKI_CONDITIONS_LIFT_VALID)) {
            if (ski->conditions.lifts == 31) {
                puts("More than 30 ski lifts are available.");
            } else {
                cli_printf("%u ski lifts are available.",
                    ski->conditions.lifts);
            }
        }

        if (CLI_ISBITSET(ski->conditions.valid,
            SXM_WXTAB_SKI_CONDITIONS_TRAIL_VALID)) {

            byte min = 0, max = 0;
            switch (ski->conditions.trails) {
                case 1:
                    min = 1;
                    max = 5;
                    break;
                case 2:
                    min = 6;
                    max = 10;
                    break;
                case 3:
                    min = 11;
                    max = 15;
                    break;
                case 4:
                    min = 16;
                    max = 20;
                    break;
                case 5:
                    min = 21;
                    max = 25;
                    break;
                case 6:
                    min = 26;
                    max = 30;
                    break;
                case 7:
                    min = 31;
                    max = 35;
                    break;
                case 8:
                    min = 36;
                    max = 40;
                    break;
                case 9:
                    min = 41;
                    max = 45;
                    break;
                case 10:
                    min = 46;
                    max = 50;
                    break;
                case 11:
                    min = 51;
                    max = 60;
                    break;
                case 12:
                    min = 61;
                    max = 80;
                    break;
                case 13:
                    min = 81;
                    max = 100;
                    break;
                case 14:
                    min = 101;
                    max = 150;
                    break;
                case 15:
                    min = 150;
                    break;
            }

            if (min && max) {
                cli_printf("Ski trails available: from %u to %u.", min, max);
            } else if (max) {
                cli_printf("Up to %u ski trails available.", max);
            } else if (min) {
                cli_printf("More than %u ski trails available.", min);
            } else {
                cli_printf("No ski trails available.");
            }
        }

        if (CLI_ISBITSET(ski->conditions.valid,
            SXM_WXTAB_SKI_CONDITIONS_MAKE_VALID)) {
            if (ski->conditions.making) {
                puts("Ski area has made snow in the last 24hrs.");
            } else {
                puts("Ski area has not made snow in the last 24hrs.");
            }
        }

        if (CLI_ISBITSET(ski->conditions.valid,
            SXM_WXTAB_SKI_CONDITIONS_GROOM_VALID)) {
            if (ski->conditions.grooming) {
                puts("Ski area has groomed its ski runs in the last 24hrs.");
            } else {
                puts("Ski area has not groomed its ski runs in the last 24hrs.");
            }
        }

        if (CLI_ISBITSET(ski->conditions.valid,
            SXM_WXTAB_SKI_CONDITIONS_NIGHT_VALID)) {
            if (ski->conditions.night) {
                puts("Ski area currently permits night skiing.");
            } else {
                puts("Ski area currently not permits night skiing.");
            }
        }

        if (CLI_ISBITSET(ski->conditions.valid,
            SXM_WXTAB_SKI_CONDITIONS_BOARD_VALID)) {
            if (ski->conditions.boarding) {
                puts("Ski area is available for snowboarding.");
            } else {
                puts("Snowboarding does not available in this Ski area.");
            }
        }
    }


    puts("--------------------------------");
    puts("--------------------------------");
    puts("");
}

static Value *wxtab_debug_command(CliParserDesc parserDesc, int si) {
    int rc = 0;

    cli_parser_get_debug_level(parserDesc, si, &rc);

    rc = sxm_wxtab_set_debug(rc);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_wxtab_set_debug", rc);

    CLI_RET_INT(rc);
}

static Value *wxtab_start_command(CliParserDesc parserDesc, int si) {
    int rc;
    int level = 0;

    cli_parser_get_debug_level(parserDesc, si, &level);
    if ((rc = sxm_wxtab_start(callback_wxtab, level)) != 0)
        cli_sdk_error("sxm_wxtab_start", rc);
    else
        cli_stoplist_push(sxm_wxtab_stop);
    CLI_RET_INT(rc);
}

static Value *wxtab_status_command(CliParserDesc parserDesc, int si) {

    SXMStatus status;
    int rc = sxm_wxtab_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_wxtab_status", rc);
    }
    else
    {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}

static Value *wxtab_stop_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_wxtab_stop()) != SXM_E_OK)
        cli_sdk_error("sxm_wxtab_stop", rc);
    else
        cli_stoplist_remove(sxm_wxtab_stop);
    CLI_RET_INT(rc);
}

static Value *wxtab_remove_command(CliParserDesc parserDesc, int si) {
    ptr handle;
    int rc;

    ARG_HANDLE(0, wxtab_remove, VALUE_HANDLE_WXTAB_REQ, handle);

    if ((rc = sxm_wxtab_remove(handle)) != SXM_E_OK)
        cli_sdk_error("sxm_wxtab_remove", rc);
    CLI_RET_INT(rc);
}

static void wxtab_updated(ptr req, ptr user) {

    UNUSED_VAR(req);
    UNUSED_VAR(user);

    cli_printf("WxTab collection updated");
    update = 1;
}

static void wxtab_ppoi_updated(ptr user, uint filter) {

    UNUSED_VAR(user);
    UNUSED_VAR(filter);

    cli_printf("WxTab PPOI collection updated");
}

static Value *wxtab_request_command(CliParserDesc parserDesc, int si) {
    SXMMBR *mbr = NULL;
    SXMPoint *point = NULL;
    ptr rv;
    int rc;

    mbr = (SXMMBR *)cli_parser_get_object_subtype(parserDesc, si,
                                                  VALUE_OBJECT_MBR);
    if (!mbr)
    {
        cli_parser_error("First argument to request must be MBR");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    point = (SXMPoint *)cli_parser_get_object_subtype(parserDesc, si + 1,
                                                      VALUE_OBJECT_POINT);

    rc = sxm_wxtab_request(mbr, point, wxtab_updated, NULL, &rv);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_wxtab_request", rc);
        rv = NULL;
    }

    CLI_RET_HANDLE(VALUE_HANDLE_WXTAB_REQ, rv);
}

static Value *wxtab_begin_command(CliParserDesc parserDesc, int si) {
    ptr handle;
    int rc;
    int type = SXM_WXTAB_EXTRACT_WEATHER;
    SXMPoint *point = NULL;

    ARG_HANDLE(0, wxtab_begin, VALUE_HANDLE_WXTAB_REQ, handle);

    // extracting type (optional, by default 0 - weather)
    if (cli_parser_get_int(parserDesc, si + 1, &type))
    {
        // extracting center location (optional, by default NULL)
        point = (SXMPoint *)cli_parser_get_object_subtype(parserDesc, si + 2,
                                                          VALUE_OBJECT_POINT);
    }

    extract_windex = 0;
    extract_sindex = 0;

    if  ((rc = sxm_wxtab_begin(handle, type, point)) != SXM_E_OK)
        cli_sdk_error("sxm_wxtab_begin", rc);

    CLI_RET_INT(rc);
}

static Value *wxtab_end_command(CliParserDesc parserDesc, int si) {
    ptr handle;
    int rc;

    ARG_HANDLE(0, wxtab_end, VALUE_HANDLE_WXTAB_REQ, handle);

    if ((rc = sxm_wxtab_end(handle)) != SXM_E_OK)
        cli_sdk_error("sxm_wxtab_end", rc);
    CLI_RET_INT(rc);
}

static Value *wxtab_extract_weather_command(CliParserDesc parserDesc, int si) {
    SXMWXTabWeatherObject weather;
    ptr handle;
    int rc;
    int mask = 0xFFFF;

    ARG_HANDLE(0, wxtab_extract, VALUE_HANDLE_WXTAB_REQ, handle);

    cli_parser_get_int(parserDesc, si + 1, &mask);

    memset(&weather, 0, sizeof(weather));

    rc = sxm_wxtab_extract_weather(handle, (uint)mask, &weather);
    if (rc == SXM_E_OK)
    {
        show_weather(&weather);
        if  (extract_windex < CLI_WXTAB_STORED_MAX)
            memcpy(&stored_w[extract_windex], &weather, sizeof(weather));
    } else 
        cli_printf("No more weather objects in the list");

    extract_windex++;
    CLI_RET_INT(rc);
}

static Value *wxtab_extract_ski_command(CliParserDesc parserDesc, int si) {
    SXMWXTabSkiObject ski;
    ptr handle;
    int rc;

    ARG_HANDLE(0, wxtab_extract, VALUE_HANDLE_WXTAB_REQ, handle);

    rc = sxm_wxtab_extract_ski(handle, &ski);
    if  (rc == SXM_E_OK) {
            show_ski(&ski);
            if  (extract_sindex < CLI_WXTAB_STORED_MAX)
                memcpy(&stored_s[extract_sindex], &ski, sizeof(ski));
    } else 
        cli_printf("No more ski objects in the list");

    extract_sindex++;
    CLI_RET_INT(rc);
}

static Value *wxtab_modify_command(CliParserDesc parserDesc, int si) {
    SXMMBR *mbr = NULL;
    SXMPoint *point = NULL;
    ptr handle;
    int rc;

    ARG_HANDLE(0, wxtab_modify, VALUE_HANDLE_WXTAB_REQ, handle);

    mbr = (SXMMBR *)cli_parser_get_object_subtype(parserDesc, si + 1,
                                                  VALUE_OBJECT_MBR);

    point = (SXMPoint *)cli_parser_get_object_subtype(parserDesc, si + 2,
                                                      VALUE_OBJECT_POINT);

    if ((rc = sxm_wxtab_modify(handle, mbr, point)) != 0)
        cli_sdk_error("sxm_wxtab_modify", rc);

    CLI_RET_INT(rc);
}

static Value *wxtab_mbr_command(CliParserDesc parserDesc, int si)
{
    int rc;
    ptr handle;
    SXMMBR mbr;

    ARG_HANDLE(0, wxtab_get_mbr, VALUE_HANDLE_WXTAB_REQ, handle);

    rc = sxm_wxtab_get_mbr(handle, &mbr);
    if (rc == SXM_E_OK)
    {
        SXMMBR *p = HEAPNEW(SXMMBR);
        *p = mbr;
        CLI_RET_OBJECT(VALUE_OBJECT_MBR, p);
    }
    else
    {
        cli_sdk_error("sxm_wxtab_get_mbr", rc);
        CLI_RET_ERROR(rc);
    }
}

static Value *wxtab_show_command(CliParserDesc parserDesc, int si) {
    int index = 0;

    cli_parser_get_int(parserDesc, si, &index);
    if (index < 0 || index >= CLI_WXTAB_STORED_MAX)
    {
        cli_parser_error("wxtab_show: invlid index");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if (index < extract_windex)
        show_weather(&stored_w[index]);
    else if (index < extract_sindex)
        show_ski(&stored_s[index]);

    CLI_RET_INT(0);
}

static Value *wxtab_locations_command(CliParserDesc parserDesc, int si) {
    int type = SXM_WXTAB_EXTRACT_WEATHER;
    int state = 0;
    int rc = SXM_E_OK;
    SXMWxTabLocation location;

    cli_parser_get_int(parserDesc, si, &type);
    if ((type != SXM_WXTAB_EXTRACT_WEATHER) &&
        (type != SXM_WXTAB_EXTRACT_SKI))
    {
        cli_parser_error("wxtab_locations: invalid type");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    cli_parser_get_int(parserDesc, si + 1, &state);
    if ((state < 0) || (state > SXM_STATES_INDEX_MAX))
    {
        cli_parser_error("wxtab_locations: invalid state value");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if ((rc = sxm_wxtab_locations_begin(type, state)) != SXM_E_OK) {
        cli_sdk_error("sxm_wxtab_locations_begin", rc);
        CLI_RET_INT(rc);
    }

    while((rc = sxm_wxtab_locations_extract(&location)) == SXM_E_OK)
        show_location(&location);

    if (rc != SXM_E_NOENT)
        cli_sdk_error("sxm_wxtab_locations_extract", rc);

    rc = sxm_wxtab_locations_end();

    CLI_RET_INT(rc);
}

static Value *wxtab_wait_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(si);

    while (update == 0)
        sxm_sleep(1);
    update = 0;
    CLI_RET_INT(0);
}

static Value *wxtab_version_command(CliParserDesc parserDesc, int si) {
    int ret;
    uint ver;

    UNUSED_VAR(si);

    ret = sxm_wxtab_get_version(&ver);
    if (ret == SXM_E_OK)
        cli_printf("Version is %d", ver);
    else
        cli_sdk_error("sxm_wxtab_get_version", ret);

    CLI_RET_INT(ret);
}

static Value *wxtab_poi_begin_command(CliParserDesc parserDesc, int si) 
{
    int rc, idx;
    ushort filter = 0;
    const SXMMBR *mbr;
    int type = SXM_WXTAB_EXTRACT_WEATHER;

    // extracting type
    if (!cli_parser_get_int(parserDesc, si, &type))
    {
        cli_parser_error("Expected argument");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    mbr = (const SXMMBR *)cli_parser_get_object_subtype(parserDesc, si + 1, VALUE_OBJECT_MBR);
    idx = mbr ? 2 : 1; // Init the start idx of command line options

    do  {
        ushort val = 0;
        int param = 0;
        const char *opt = cli_parser_get_string(parserDesc, si + idx);
        if (!opt) {
            if (0 != (rc = cli_parser_get_int(parserDesc, si + idx, &param))) {
                val = (ushort)param;
            }
        }
        else {
            rc = !0;
            if (strequ("/ppoi", opt))
                val = SXM_LOCATION_IS_IN_PPOIS;
            else if (strequ("/col", opt))
                val = SXM_LOCATION_IS_IN_COLLECTION;
            else if (strequ("/ext", opt))
                val = SXM_LOCATION_IS_IN_EXTRACTION;
            else if (strequ("/all", opt))
                val = SXM_LOCATION_ALL;
            else {
                cli_printf("Unknown option %s", opt);
                val = 0;
                rc = 0;
            }
        }
        if (rc) {
            filter |= val;
            ++idx;
        }
    } while (rc != 0);
    
    if  ((rc = sxm_wxtab_poi_begin(mbr, filter, type)) != SXM_E_OK) {
        cli_sdk_error("sxm_wxtab_poi_begin", rc);
    }

    CLI_RET_INT(rc);
}

static Value *wxtab_poi_end_command(CliParserDesc parserDesc, int si) 
{
    int rc;
    UNUSED_VAR(si);

    if ((rc = sxm_wxtab_poi_end()) != SXM_E_OK)
        cli_sdk_error("sxm_wxtab_poi_end", rc);
    CLI_RET_INT(rc);
}

static Value *wxtab_poi_extract_weather_command(CliParserDesc parserDesc, int si) 
{
    SXMWXTabWeatherObject weather;
    int rc;
    int mask = 0xFFFF;

    cli_parser_get_int(parserDesc, si, &mask);

    memset(&weather, 0, sizeof(weather));

    rc = sxm_wxtab_poi_extract_weather((uint)mask, &weather);
    if (rc == SXM_E_OK)
    {
        show_weather(&weather);
    } else 
        cli_printf("No more weather objects in the list");

    CLI_RET_INT(rc);
}

static Value *wxtab_poi_extract_ski_command(CliParserDesc parserDesc, int si) 
{
    SXMWXTabSkiObject ski;
    int rc;

    UNUSED_VAR(si);

    memset(&ski, 0, sizeof(ski));

    rc = sxm_wxtab_poi_extract_ski(&ski);
    if (rc == SXM_E_OK)
    {
        show_ski(&ski);
    } else 
        cli_printf("No more ski objects in the list");

    CLI_RET_INT(rc);
}

static Value *wxtab_ppoi_remove_command(CliParserDesc parserDesc, int si) 
{
    int rc;
    UNUSED_VAR(si);

    if ((rc = sxm_wxtab_set_ppoi_list(0, NULL, NULL, NULL)) == SXM_E_OK)
    {
        cli_printf("PPOI list has been removed");
    }
    else
    {
        cli_sdk_error("sxm_wxtab_set_ppoi_list", rc);
    }
    CLI_RET_INT(rc);
}

static Value *wxtab_ppoi_set_command(CliParserDesc parserDesc, int si) 
{
    int rc = SXM_E_OK, ret;
    uint ppois_count = 0;

    while ((ppois_count < CLI_ARRAY_SIZE(ppois)) &&
           cli_parser_get_int(parserDesc, si + (int)ppois_count * 2, &ret) != 0)
    {
        ppois[ppois_count].ppoi_id = (uint)ret;
        if (cli_parser_get_int(parserDesc, si + (int)ppois_count * 2 + 1, &ret) == 0)
        {
            rc = PARSE_E_ARG;
            break;
        }
        ppois[ppois_count].type_flags = (byte)ret;
        ++ppois_count;
    }

    if (rc == SXM_E_OK)
    {
        rc =  sxm_wxtab_set_ppoi_list(ppois_count, &ppois[0], wxtab_ppoi_updated, NULL);
        if (rc == SXM_E_OK)
        {
            cli_printf("PPOI list of %u items has been set", ppois_count);
        }
    }
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_wxtab_set_ppoi_list", rc);
    }
    CLI_RET_INT(rc);
}

static Prefix commands[] = {
    {"debug", wxtab_debug_command, "[debug].  change the debug level on "
        "the wxtab module"},
    {"help", help_command, "print this text"},
    {"remove", wxtab_remove_command, "[req].  remove a request"},
    {"start", wxtab_start_command, "[debug].  start the wxtab service"},
    {"status", wxtab_status_command, "show the status of the wxtab module"},
    {"stop", wxtab_stop_command, "stop the wxtab service"},
    {"begin", wxtab_begin_command, "[req] [type].  start an extraction"},
    {"end", wxtab_end_command, "[req].  end an extraction"},
    {"extract_w", wxtab_extract_weather_command, "[req] [time_mask]."
        " extract and display a weather conditions or forecast"},
    {"extract_s", wxtab_extract_ski_command, "[req]."
        " extract and display ski area conditions"},
    {"modify", wxtab_modify_command, "[req] [mbr] [point].  modify a "
        "wxtab request"},
    {"mbr", wxtab_mbr_command, "[req]. the actual collection MBR" },
    {"remove", wxtab_remove_command, "[req].  remove a request"},
    {"request", wxtab_request_command, "[mbr] [point].  start a wxtab "
        "request"},
    {"poi_begin", wxtab_poi_begin_command, "[type] [mbr] [<number>,/ppoi,/col,/ext,/all]. start poi extraction"}, 
    {"poi_end", wxtab_poi_end_command, "end poi extraction"},
    {"poi_extract_w", wxtab_poi_extract_weather_command, "[time_mask]. extract and display a weather "
        "condition or forecast for POI location"},
    {"poi_extract_s", wxtab_poi_extract_ski_command, "extract and display ski "
        "conditions for POI location"},
    {"ppoi_remove", wxtab_ppoi_remove_command, "remove list of PPOI"},
    {"ppoi_set", wxtab_ppoi_set_command, "<id1> <id1_flags> <id2> <id2_flags> ... set list of PPOI"},
    {"show", wxtab_show_command, "[N].  show Nth wxtab object (ski"
        " conditions or weather conditions or forecasts depending "
        "on extraction type)"},
    {"wait", wxtab_wait_command, "wait for a status update"},
    {"locations", wxtab_locations_command, "[type] [state].  show "
        "locations for specified type and state (for state = 0 "
        "all locations of specified type will be shown)"},
    {"version", wxtab_version_command, "show baseline version"},
    {NULL, NULL, NULL}
};

static Value *help_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_wxtab_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "wxtab", si, commands);
}
#endif
