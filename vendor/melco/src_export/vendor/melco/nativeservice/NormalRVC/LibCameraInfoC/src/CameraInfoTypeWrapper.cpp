/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraInfoTypeWrapper.h"
#include "ConfigProvider/Config.h"

#include <cutils/properties.h>
#include <linux/fs.h>
#include <sys/ioctl.h>

#define ME_DEVINFO_PATH "/dev/block/by-name/me-devinfo"
#define MAX_DIG_INPUTS_COUNT 2
#define EMMC_SUBPARTITIONS_COUNT 512
#define EMMC_BLOCKSIZE 512
#define UFS_SUBPARTITIONS_COUNT 64
#define UFS_BLOCKSIZE 4096

using namespace com::mitsubishielectric::ahu::normalrvc;

static struct CameraMeDevinfoData WrapperInternalData;

//===================================================================================================
/*
 * @brief take externalBuffer or alocate UFS_BLOCKSIZE(4096) of memmory for buffer and fill it
 * with camera command line information.
 *
 * @externalBuffer pointer to string memmory region or can be NULL
 *
 * @return if seccessed return pointer to camera information othewise NULL
 *
 */
char* ReadMeDevinfo(char* externalBuffer)
{
    FILE* fp = NULL;
    int ret = 0;
    char signature[9];
    char* StringStoradge;
    uint32_t blockSize = UFS_BLOCKSIZE;
    uint32_t SubpartitionsCount = UFS_SUBPARTITIONS_COUNT;

    fp = fopen(ME_DEVINFO_PATH, "rb");
    if (!fp)
        return NULL;

    ret = ioctl(fileno(fp), BLKPBSZGET, &blockSize);
    if (ret < 0) {
        fclose(fp);
        return NULL;
    }

    if (blockSize == EMMC_BLOCKSIZE)
        SubpartitionsCount = EMMC_SUBPARTITIONS_COUNT;

    StringStoradge = (externalBuffer != NULL) ? externalBuffer : (char*)calloc(1, UFS_BLOCKSIZE);

    for (uint32_t block = 0; block < SubpartitionsCount; block++) {
        memset(signature, 0, 9);
        fseek(fp, block * blockSize, SEEK_SET);
        ret = fread(signature, 9, 1, fp);
        if (ret <= 0)
            break;

        if (!strncmp(signature, "camera", strlen("camera"))) {
            fseek(fp, block * blockSize, SEEK_SET);
            if (StringStoradge) {
                ret = fread(StringStoradge, UFS_BLOCKSIZE, 1, fp);
            }
            break;
        }
    }
    fclose(fp);

    if (ret <= 0 && externalBuffer != NULL) {
        free(StringStoradge);
        return NULL;
    }

    return StringStoradge;
}

void MeDevinfoReader(char* externalBuffer)
{
    uint32_t InputId, camInput;
    uint32_t InputsCount = 0;
    char* StringStoradge;
    char* token = NULL;

    if (WrapperInternalData.DataReceived)
        return;

    memset(&WrapperInternalData, 0, sizeof(WrapperInternalData));
    StringStoradge = ReadMeDevinfo(externalBuffer);

    if (StringStoradge == NULL) {
        // Defaults
        WrapperInternalData.MeDevinfoCameraData[0].Type = CT_DRVC;
        WrapperInternalData.MeDevinfoCameraData[1].Type = CT_NOCAM;
        WrapperInternalData.MeDevinfoCameraData[2].Type = CT_CHMSL;
        WrapperInternalData.MeDevinfoCameraData[3].Type = CT_AUX;
        WrapperInternalData.MeDevinfoCameraData[0].BitOrder = DO_LSB;
        WrapperInternalData.MeDevinfoCameraData[0].CameraWidth = 1024;
        WrapperInternalData.MeDevinfoCameraData[0].CameraHeight = 768;
        WrapperInternalData.MeDevinfoCameraData[1].CameraWidth = 0;
        WrapperInternalData.MeDevinfoCameraData[1].CameraHeight = 0;
        WrapperInternalData.MeDevinfoCameraData[2].CameraWidth = 720;
        WrapperInternalData.MeDevinfoCameraData[2].CameraHeight = 507;
        WrapperInternalData.MeDevinfoCameraData[3].CameraWidth = 720;
        WrapperInternalData.MeDevinfoCameraData[3].CameraHeight = 507;
        WrapperInternalData.DataReceived = true;

        for (camInput = CI_MAIN, InputId = 0; camInput < CI_COUNT && InputId < MAX_INPUTS_COUNT;
             InputId++) {
            if (WrapperInternalData.MeDevinfoCameraData[InputId].Type == CT_NOCAM)
                continue;

            WrapperInternalData.phyInputMap[camInput] = InputId;
            camInput++;
        }

        return;
    }

    token = strtok(StringStoradge, " ");
    //=============================================================================
    // Subpartition exist. Remove defaults.
    WrapperInternalData.MeDevinfoCameraData[0].Type = CT_NOCAM;
    WrapperInternalData.MeDevinfoCameraData[1].Type = CT_NOCAM;
    WrapperInternalData.MeDevinfoCameraData[2].Type = CT_NOCAM;
    WrapperInternalData.MeDevinfoCameraData[3].Type = CT_NOCAM;
    WrapperInternalData.MeDevinfoCameraData[0].BitOrder = DO_NA;

    for (InputId = 0; InputId < MAX_INPUTS_COUNT; InputId++) {
        token = strtok(NULL, " ");
        if (!token)
            goto out;

        if (!strncmp(token, "none", strlen("none")))
            WrapperInternalData.MeDevinfoCameraData[InputId].Type = CT_NOCAM;
        else if (!strncmp(token, "arvc", strlen("arvc")))
            WrapperInternalData.MeDevinfoCameraData[InputId].Type = CT_ARVC;
        else if (!strncmp(token, "drvc", strlen("drvc")))
            WrapperInternalData.MeDevinfoCameraData[InputId].Type = CT_DRVC;
        else if (!strncmp(token, "t-svc", strlen("t-svc")))
            WrapperInternalData.MeDevinfoCameraData[InputId].Type = CT_T_SVC;
        else if (!strncmp(token, "svc", strlen("svc")))
            WrapperInternalData.MeDevinfoCameraData[InputId].Type = CT_SVC;
        else if (!strncmp(token, "ffc", strlen("ffc")))
            WrapperInternalData.MeDevinfoCameraData[InputId].Type = CT_FFC;
        else if (!strncmp(token, "aux", strlen("aux")))
            WrapperInternalData.MeDevinfoCameraData[InputId].Type = CT_AUX;
        else if (!strncmp(token, "chmsl", strlen("chmsl")))
            WrapperInternalData.MeDevinfoCameraData[InputId].Type = CT_CHMSL;
        else if (!strncmp(token, "_chmsl", strlen("_chmsl")))
            WrapperInternalData.MeDevinfoCameraData[InputId].Type = CT_SUB_CHMSL;
        else
            break;
        InputsCount++;
    }

    for (camInput = CI_MAIN, InputId = 0; camInput < CI_COUNT && InputId < MAX_INPUTS_COUNT;
         InputId++) {
        if (WrapperInternalData.MeDevinfoCameraData[InputId].Type == CT_NOCAM)
            continue;

        if (!camInput && WrapperInternalData.MeDevinfoCameraData[InputId].Type == CT_SUB_CHMSL) {
            WrapperInternalData.phyInputMap[CI_OPT_2] = InputId;
            continue;
        }

        WrapperInternalData.phyInputMap[camInput] = InputId;
        camInput++;
    }

    //=============================================================================
    // Input Image size
    for (InputId = 0; InputId < MAX_DIG_INPUTS_COUNT; InputId++) {
        token = strtok(NULL, " ");
        if (!token)
            goto out;

        WrapperInternalData.MeDevinfoCameraData[InputId].CameraWidth = atoi(token);

        token = strtok(NULL, " ");
        if (!token)
            goto out;

        WrapperInternalData.MeDevinfoCameraData[InputId].CameraHeight = atoi(token);
    }
    // Ser type
    token = strtok(NULL, " ");
    if (!token)
        goto out;
    for (InputId = 0; InputId < MAX_DIG_INPUTS_COUNT; InputId++)
        WrapperInternalData.MeDevinfoCameraData[InputId].DType = (DataType)atoi(token);
    // Bit order
    token = strtok(NULL, " ");
    if (!token)
        goto out;
    for (InputId = 0; InputId < MAX_DIG_INPUTS_COUNT; InputId++)
        WrapperInternalData.MeDevinfoCameraData[InputId].BitOrder = (DataOrder)atoi(token);
    // Clipping
    for (InputId = 0; InputId < InputsCount; InputId++) {
        token = strtok(NULL, " ");
        if (!token)
            goto out;

        WrapperInternalData.MeDevinfoCameraData[InputId].ClipTop = atoi(token);

        token = strtok(NULL, " ");
        if (!token)
            goto out;

        WrapperInternalData.MeDevinfoCameraData[InputId].ClipBottom = atoi(token);

        token = strtok(NULL, " ");
        if (!token)
            goto out;

        WrapperInternalData.MeDevinfoCameraData[InputId].ClipLeft = atoi(token);

        token = strtok(NULL, " ");
        if (!token)
            goto out;

        WrapperInternalData.MeDevinfoCameraData[InputId].ClipRight = atoi(token);
    }
    // Display_L adjustment
    for (InputId = 0; InputId < InputsCount; InputId++) {
        token = strtok(NULL, " ");
        if (!token)
            goto out;

        WrapperInternalData.MeDevinfoCameraData[InputId].DisplayAdjTop = atoi(token);

        token = strtok(NULL, " ");
        if (!token)
            goto out;

        WrapperInternalData.MeDevinfoCameraData[InputId].DisplayAdjBottom = atoi(token);

        token = strtok(NULL, " ");
        if (!token)
            goto out;

        WrapperInternalData.MeDevinfoCameraData[InputId].DisplayAdjLeft = atoi(token);

        token = strtok(NULL, " ");
        if (!token)
            goto out;

        WrapperInternalData.MeDevinfoCameraData[InputId].DisplayAdjRight = atoi(token);
    }
    // Display_P adjustment
    for (InputId = 0; InputId < InputsCount; InputId++) {
        token = strtok(NULL, " ");
        if (!token)
            goto out;

        WrapperInternalData.MeDevinfoCameraData[InputId].DisplayPresentTop = atoi(token);

        token = strtok(NULL, " ");
        if (!token)
            goto out;

        WrapperInternalData.MeDevinfoCameraData[InputId].DisplayPresentBottom = atoi(token);

        token = strtok(NULL, " ");
        if (!token)
            goto out;

        WrapperInternalData.MeDevinfoCameraData[InputId].DisplayPresentLeft = atoi(token);

        token = strtok(NULL, " ");
        if (!token)
            goto out;

        WrapperInternalData.MeDevinfoCameraData[InputId].DisplayPresentRight = atoi(token);
    }

    token = strtok(NULL, "");
    if (!token)
        goto out;
    WrapperInternalData.FullScreenMode = (atoi(token) == 1);
out:
    if (externalBuffer == NULL)
        free(StringStoradge);
    return;
}

uint32_t remapCItoPhy(enum CamInput input)
{
    uint32_t res = 0;
    if (input < CI_COUNT) {
        res = WrapperInternalData.phyInputMap[input];
    }
    else {
        res = WrapperInternalData.phyInputMap[CI_MAIN];
    }
    if (res >= MAX_INPUTS_COUNT) {
        res = 0;
    }
    return res;
}

enum CameraType getCameraTypeForInput(enum CamInput input)
{
    uint32_t phyInput = 0;
    MeDevinfoReader(NULL);
    phyInput = remapCItoPhy(input);
    return WrapperInternalData.MeDevinfoCameraData[phyInput].Type;
}

void readMedevInfoFromSerdes(void* data)
{
    CameraMeDevinfoData* source = (CameraMeDevinfoData*)data;

    if (source) {
        memcpy(&WrapperInternalData, source, sizeof(WrapperInternalData));
    }
}

enum CameraType getCameraType()
{
    CameraType returnCemeraType = getCameraTypeForInput(CI_MAIN);
    for (int ciX = CI_OPT_1; ciX < CI_COUNT; ciX++) {
        CameraType ciXtype = getCameraTypeForInput((CamInput)ciX);
        if ((ciXtype != CT_NOCAM) && ((ciXtype == CT_AUX) || (ciXtype == CT_T_SVC) ||
                                      (ciXtype == CT_CHMSL) || (ciXtype == CT_SUB_CHMSL)))
            return CT_MULTIPLE;
    }
    return returnCemeraType;
}

uint32_t getCameraImageWidth(enum CamInput input)
{
    uint32_t phyInput = remapCItoPhy(input);
    return WrapperInternalData.MeDevinfoCameraData[phyInput].CameraWidth;
}

uint32_t getCameraImageHeight(enum CamInput input)
{
    uint32_t phyInput = remapCItoPhy(input);
    return WrapperInternalData.MeDevinfoCameraData[phyInput].CameraHeight;
}

uint32_t getIsCameraFullScreenMode(void) { return WrapperInternalData.FullScreenMode ? 1 : 0; }

uint32_t getIsCameraDataReceived(void) { return WrapperInternalData.DataReceived ? 1 : 0; }

void setIsCameraDataReceived(int setValue)
{
    WrapperInternalData.DataReceived = (setValue != 0);
    return;
}

enum DataType getCameraDataType(enum CamInput input)
{
    uint32_t phyInput = remapCItoPhy(input);
    return WrapperInternalData.MeDevinfoCameraData[phyInput].DType;
}

enum DataOrder getCameraBitOrder(enum CamInput input)
{
    uint32_t phyInput = remapCItoPhy(input);
    return WrapperInternalData.MeDevinfoCameraData[phyInput].BitOrder;
}

uint32_t getCameraClipTop(enum CamInput input)
{
    uint32_t phyInput = remapCItoPhy(input);
    return WrapperInternalData.MeDevinfoCameraData[phyInput].ClipTop;
}

uint32_t getCameraClipBottom(enum CamInput input)
{
    uint32_t phyInput = remapCItoPhy(input);
    return WrapperInternalData.MeDevinfoCameraData[phyInput].ClipBottom;
}

uint32_t getCameraClipLeft(enum CamInput input)
{
    uint32_t phyInput = remapCItoPhy(input);
    return WrapperInternalData.MeDevinfoCameraData[phyInput].ClipLeft;
}

uint32_t getCameraClipRight(enum CamInput input)
{
    uint32_t phyInput = remapCItoPhy(input);
    return WrapperInternalData.MeDevinfoCameraData[phyInput].ClipRight;
}

uint32_t getCameraDisplayTop(enum CamInput input)
{
    uint32_t phyInput = remapCItoPhy(input);
    return WrapperInternalData.MeDevinfoCameraData[phyInput].DisplayPresentTop;
}

uint32_t getCameraDisplayBottom(enum CamInput input)
{
    uint32_t phyInput = remapCItoPhy(input);
    return WrapperInternalData.MeDevinfoCameraData[phyInput].DisplayPresentBottom;
}

uint32_t getCameraDisplayLeft(enum CamInput input)
{
    uint32_t phyInput = remapCItoPhy(input);
    return WrapperInternalData.MeDevinfoCameraData[phyInput].DisplayPresentLeft;
}

uint32_t getCameraDisplayRight(enum CamInput input)
{
    uint32_t phyInput = remapCItoPhy(input);
    return WrapperInternalData.MeDevinfoCameraData[phyInput].DisplayPresentRight;
}

uint32_t getCameraDisplayAdjTop(enum CamInput input)
{
    uint32_t phyInput = remapCItoPhy(input);
    return WrapperInternalData.MeDevinfoCameraData[phyInput].DisplayAdjTop;
}

uint32_t getCameraDisplayAdjBottom(enum CamInput input)
{
    uint32_t phyInput = remapCItoPhy(input);
    return WrapperInternalData.MeDevinfoCameraData[phyInput].DisplayAdjBottom;
}

uint32_t getCameraDisplayAdjLeft(enum CamInput input)
{
    uint32_t phyInput = remapCItoPhy(input);
    return WrapperInternalData.MeDevinfoCameraData[phyInput].DisplayAdjLeft;
}

uint32_t getCameraDisplayAdjRight(enum CamInput input)
{
    uint32_t phyInput = remapCItoPhy(input);
    return WrapperInternalData.MeDevinfoCameraData[phyInput].DisplayAdjRight;
}

uint32_t getSubchanelsForInput(enum CamInput input)
{
    uint32_t SubchannelsCount = 0;
    uint32_t basicIndex = 0;
    if (remapCItoPhy(input) > 1)
        basicIndex = 2;

    SubchannelsCount +=
        WrapperInternalData.MeDevinfoCameraData[basicIndex].Type != CT_NOCAM ? 1 : 0;
    SubchannelsCount +=
        WrapperInternalData.MeDevinfoCameraData[basicIndex + 1].Type != CT_NOCAM ? 1 : 0;
    return SubchannelsCount;
}
