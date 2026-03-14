/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <stdio.h>
#include <string.h>
#include <cstdlib>
#include <vector>
#include "Socket.h"

namespace common = com::mitsubishielectric::ahu::common;

const char *updsplash = "requestUpdate_Splash:";
const char *updanime = "requestUpdate_StartupAnime:";
const char *getsplashname = "getCurrentFileName_SS";
const char *getanimename = "getCurrentFileName_SA";
const char *checksplash = "request_check_SSSAdata:SS";
const char *checkanime = "request_check_SSSAdata:SA";
const char *writepart =
    "request_write_me-devinfo:/vendor/etc/me-devinfo/cma000000.img";
const char *checkpart = "request_check_subpartitiondata:SP%s";
const char *updatepart =
    "requestUpdate_SubPartition:SP%s:/vendor/etc/me-devinfo/cma00000000.img";
const char *getefuse = "get_eFuseStatus";
const int BUFFER_TMP_LENGTH = 256;

int main(int argc, char *argv[]) {
    if ((argc < 2) || (argc > 3)) {
        printf("Usage: EventEmulator [-sp | -st] <file>\n");
        exit(EXIT_FAILURE);
    }

    std::vector<uint8_t> data;
    int reqlen;
    char *reqname;
    bool bAddFname = true;
    char buffer_tmp[BUFFER_TMP_LENGTH] = { 0 };

    if (strncmp(argv[1], "-sp", strlen("-sp")) == 0) {
        reqlen = strlen(updsplash);
        reqname = const_cast<char *>(updsplash);
    } else if (strncmp(argv[1], "-st", strlen("-st")) == 0) {
        reqlen = strlen(updanime);
        reqname = const_cast<char *>(updanime);
    } else if (strncmp(argv[1], "-getsp", strlen("-getsp")) == 0) {
        reqlen = strlen(getsplashname);
        reqname = const_cast<char *>(getsplashname);
        bAddFname = false;
    } else if (strncmp(argv[1], "-getst", strlen("-getst")) == 0) {
        reqlen = strlen(getanimename);
        reqname = const_cast<char *>(getanimename);
        bAddFname = false;
    } else if (strncmp(argv[1], "-chksp", strlen("-chksp")) == 0) {
        reqlen = strlen(checksplash);
        reqname = const_cast<char *>(checksplash);
        bAddFname = false;
    } else if (strncmp(argv[1], "-chkst", strlen("-chkst")) == 0) {
        reqlen = strlen(checkanime);
        reqname = const_cast<char *>(checkanime);
        bAddFname = false;
    } else if (strncmp(argv[1], "-mdev", strlen("-mdev")) == 0) {
        reqlen = strlen(writepart);
        reqname = const_cast<char *>(writepart);
        bAddFname = false;
    } else if (strncmp(argv[1], "-updatedev", strlen("-updatedev")) == 0) {
        const char* partition = argc == 2 ? "1" : argv[2];
        snprintf(buffer_tmp, BUFFER_TMP_LENGTH, updatepart, partition);
        reqlen = strlen(buffer_tmp);
        reqname = const_cast<char *>(buffer_tmp);
        bAddFname = false;
    } else if (strncmp(argv[1], "-checkdev", strlen("-checkdev")) == 0) {
        const char* partition = argc == 2 ? "1" : argv[2];
        snprintf(buffer_tmp, BUFFER_TMP_LENGTH, checkpart, partition);
        reqlen = strlen(buffer_tmp);
        reqname = const_cast<char *>(buffer_tmp);
        bAddFname = false;
    } else if (strncmp(argv[1], "-getefuse", strlen("-getefuse")) == 0) {
        reqlen = strlen(getefuse);
        reqname = const_cast<char *>(getefuse);
        bAddFname = false;
    } else {
        printf("Unknown option %s\n", argv[1]);
        exit(EXIT_FAILURE);
    }

    if (bAddFname)
        data.resize(reqlen + strlen(argv[2]));
    else
        data.resize(reqlen);

    memcpy(&data[0], &reqname[0], reqlen);
    if (bAddFname) {
        memcpy(&data[reqlen], &argv[2][0], strlen(argv[2]));
    }
    common::Socket eventSock;

    if (!eventSock.connect("diagdomainsocket")) {
        printf("Cannot connect to diagdomainsocket\n");
        exit(EXIT_FAILURE);
    }
    printf("Connected to diagdomainsocket\n");

    eventSock.write(data);
    printf("Send: ");
    for (auto i = data.begin(); i != data.end(); ++i) printf("%c", (char)*i);
    printf("\n");

    std::vector<uint8_t> responce = eventSock.read();
    printf("Responce: ");
    for (auto i = responce.begin(); i != responce.end(); ++i)
        printf("%c", (char)*i);
    printf("\n");

    eventSock.disconnect();

    printf("Exit\n");
    exit(EXIT_SUCCESS);
}
