/************************************************************************
 *                                                                      *
 *            SXM_FISHMAP_PROTOCOL.C                                    *
 *            ======================                                    *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Implementation of the bitstream decoder for pts service           *
 *                                                                      *
 ************************************************************************/
#include <sxm_build.h>

#if SXM_USE_FISHMAP

#define DEBUG_TAG ((NULL != service) ? service->ds.service : "pts")

#include "sxm_pts_internal.h"
#include "sxm_pts.h"
#include <math.h>
#include <util/sxm_list.h>
#include <util/sxm_noname_internal.h>
#include <time.h>
#include "sxm_pts_fix.h"

/* Special debug macros */
#define SXM_PTS_LOG_AU_PACKET(_carId, _auSize) \
    DEBUG_PKT("Incoming AU (CARID: %u, Size: %u)", (_carId), (_auSize))

#define SXM_PTS_LOG_DESCRIPTION_AU(_productId, _productType, _signature) \
    DEBUG_PKT("Description AU (PRODUCT_ID: %u, PRODUCT_TYPE: %u, SIGNATURE: %u)", \
              (_productId), (_productType), (_signature))

#define SXM_PTS_LOG_DESCRIPTION_DATA_COMPLETE(_updateType, _productId, _productType, _signature) \
    EVENT_PKT("PROCESSED DESCRIPTION (PRODUCT_ID: %u, PRODUCT_TYPE: %u, SIGNATURE: %u)", \
              (_productId), (_productType), (_signature))

#define SXM_PTS_LOG_UPDATE_AU(_auct, _autot, _productId, _productType, _descSignature, _signature) \
    DEBUG_PKT("Update AU %u/%u (PRODUCT_ID: %u, PRODUCT_TYPE: %u, PRODUCT_DESC_SIGNATURE: %u, SIGNATURE: %u)", \
              (_auct), (_autot), (_productId), (_productType), (_descSignature), (_signature))

#define SXM_PTS_LOG_UPDATE_DATA_COMPLETE(_updateType, _productId, _productType, _signature) \
    EVENT_PKT("PROCESSED UPDATE (PRODUCT_ID: %u, PRODUCT_TYPE: %u, SIGNATURE: %u)", \
              (_productId), (_productType), (_signature))

#ifdef SXM_DEBUG_PKT_METRICS
SXESDK_API uint pts_packets = 0;
SXESDK_API uint pts_bytes = 0;
#endif /* #ifdef SXM_DEBUG_PKT_METRICS */

/*******************************************************************************
*
* Function    :  send_products
*
* Description :  Send product notification about one product to application's data service
*                callback.
*
* Parameters  :
*           1 : service = Specific instance of pts cervice
*           2 : product = Id of sendinf product
*
* Returns     :  nothing
*
* Note        :  This is used after getting new full update for product
*
********************************************************************************/
static void send_product(PTSService *service, UINT16 product)
{
    UINT16 i, j;
    UINT16 product_index = service->product_index_map->productIdIndexes[product];

    if (!BITP(service->product_index_map->productIdMap.pset, product)) {
        return;
    }

    LOCK(service->service_mutex);
    for (i = 0; i < PTS_MAX_REQUESTS; i++) {
        if (service->requests[i] != NULL) {
            service->requests[i]->flags |= PTS_REQUEST_FLAG_IN_USE;
            UNLOCK(service->service_mutex);
            if (BITP(service->requests[i]->pset.pset, product)) {
                if ((service->references_pd[product_index].link_to_description != SXM_PTS_LINK_INVAL) &&
                    (service->references_pu[product_index].link_to_update != SXM_PTS_LINK_INVAL)) {
                    for (j = 0; j < service->references_pu[product_index].autot; j++) {
                        PTSPUPayloadLink link;
                        if (sxm_fragged_buffer_read_shift(service->data_buffer_pu.buffer,
                            service->references_pu[product_index].link_to_update,
                            (UINT32)sizeof(PTSPUPayloadLink) * j,
                            (UINT32)sizeof(PTSPUPayloadLink),
                            (byte *)&link) == sizeof(PTSPUPayloadLink)) {
                            if (sxm_mbr_intersects(&link.mbr, &service->requests[i]->mbr)) {
                                service->requests[i]->callback(service->requests[i],
                                                               product,
                                                               service->requests[i]->cx);
                                service->requests[i]->initial = FALSE;
                                break;
                            }
                        }
                    }
                }
            }
            LOCK(service->service_mutex);
            service->requests[i]->flags =
                (uint)(service->requests[i]->flags & ~((uint)PTS_REQUEST_FLAG_IN_USE));
        }
    }
    UNLOCK(service->service_mutex);
}

/*******************************************************************************
*
* Function    :  send_one_payload
*
* Description :  Send product notification about one packet to application's data service
*                callback.
*
* Parameters  :
*           1 : service = Specific instance of pts cervice
*           2 : product     = Id of sendinf product
*           3 : payload     = Id of update packet
*
* Returns     :  nothing
*
* Note        :  This is used at getting one AU for first time getting product
*
********************************************************************************/
static void send_one_payload(PTSService *service, UINT16 product, UINT16 payload)
{
    UINT16 i;
    UINT16 product_index = service->product_index_map->productIdIndexes[product];

    if (!BITP(service->product_index_map->productIdMap.pset, product)) {
        return;
    }

    LOCK(service->service_mutex);
    for (i = 0; i < PTS_MAX_REQUESTS; i++) {
        if (service->requests[i] != NULL) {
            service->requests[i]->flags |= PTS_REQUEST_FLAG_IN_USE;
            UNLOCK(service->service_mutex);
            if (BITP(service->requests[i]->pset.pset, product)) {
                if ((service->references_pd[product_index].link_to_description != SXM_PTS_LINK_INVAL) &&
                    (service->references_pu[product_index].link_to_update != SXM_PTS_LINK_INVAL)) {
                    PTSPUPayloadLink link;
                    if (sxm_fragged_buffer_read_shift(service->data_buffer_pu.buffer,
                                                      service->references_pu[product_index].link_to_update,
                                                      (UINT32)sizeof(PTSPUPayloadLink) * payload,
                                                      (UINT32)sizeof(PTSPUPayloadLink),
                                                      (byte *)&link) == sizeof(PTSPUPayloadLink)) {
                        if (sxm_mbr_intersects(&link.mbr, &service->requests[i]->mbr)) {
                            service->requests[i]->callback(service->requests[i],
                                                           product,
                                                           service->requests[i]->cx);
                        }
                    }
                }
            }
            LOCK(service->service_mutex);
            service->requests[i]->flags =
                (uint)(service->requests[i]->flags & ~((uint)PTS_REQUEST_FLAG_IN_USE));
        }
    }
    UNLOCK(service->service_mutex);
}

static byte check_product_id(PTSService* service, UINT16 product_id) {
    if (service->product_request_map[product_id] > 0) {
        return TRUE;
    }
    return FALSE;
}

/*******************************************************************************
*
* Function    :  validate_updates_product
*
* Description :  Check that update for product was get full
*
* Parameters  :
*           1 : product_id  = Id if checked product
*           2 : service = Specific instance of pts cervice
*
* Returns     :  nothing
*
* Note        :  This is using after getting product update or product description AU
*
********************************************************************************/
static void validate_updates_product(UINT16 product_id, PTSService* service) {
    UINT16 i;
    int rc;
    PTSProductUpdateReference* prod_ref;
    UINT16 product_index = service->product_index_map->productIdIndexes[product_id];

    if (!BITP(service->product_index_map->productIdMap.pset, product_id)) {
        return;
    }

    if (service->references_pu_n[product_index].link_to_update == SXM_PTS_LINK_INVAL) {
        return;
    }

    if ((service->references_pu_n[product_index].description_signature ==
         service->references_pd[product_index].description_signature) ||
        ((service->references_pd_n[product_index].link_to_description != SXM_PTS_LINK_INVAL) &&
         (service->references_pu_n[product_index].description_signature ==
          service->references_pd_n[product_index].description_signature))) {

        prod_ref = &service->references_pu_n[product_index];
        for (i = 0; i < service->references_pu_n[product_index].autot; i++) {
            PTSPUPayloadLink link;
            if (sxm_fragged_buffer_read_shift(service->data_buffer_pu_n.buffer,
                                              prod_ref->link_to_update,
                                              (UINT32)(sizeof(PTSPUPayloadLink) * i),
                                              sizeof(PTSPUPayloadLink),
                                              (byte*)&link) != sizeof(PTSPUPayloadLink)) {

                sxm_fragged_buffer_remove(service->data_buffer_pu_n.buffer,
                                          prod_ref->link_to_update,
                                          &service->data_buffer_pd.stat);

                prod_ref->link_to_update = SXM_PTS_LINK_INVAL;

                return;
            }

            if (link.payload_shift == (INT32)SXM_PTS_LINK_INVAL) {
                return;
            }
        }

        if (service->references_pu[product_index].link_to_update != SXM_PTS_LINK_INVAL) {

            sxm_fragged_buffer_remove(service->data_buffer_pu.buffer,
                                      service->references_pu[product_index].link_to_update,
                                      &service->data_buffer_pd.stat);

            service->references_pu[product_index].link_to_update = SXM_PTS_LINK_INVAL;
        }

        if ((service->references_pd_n[product_index].link_to_description != SXM_PTS_LINK_INVAL) &&
            (service->references_pu_n[product_index].description_signature ==
             service->references_pd_n[product_index].description_signature)) {

            if (service->references_pd[product_index].link_to_description != SXM_PTS_LINK_INVAL) {

                sxm_fragged_buffer_remove(service->data_buffer_pd.buffer,
                                          service->references_pd[product_index].link_to_description,
                                          &service->data_buffer_pd.stat);

                service->references_pd[product_index].link_to_description = SXM_PTS_LINK_INVAL;
            }

            service->references_pd[product_index] = service->references_pd_n[product_index];
            rc = sxm_fragged_buffer_copy(service->data_buffer_pd_n.buffer,
                                         service->data_buffer_pd.buffer,
                                         service->references_pd_n[product_index].link_to_description,
                                         service->references_pd_n[product_index].size,
                                         &service->data_buffer_pd.stat);
            if (rc >= 0) {
                service->references_pd[product_index].link_to_description = (UINT32)rc;
            } else {
                ERROR_UTL("Failed to copy product description (%d)", rc);
                return;
            }
        }

        service->references_pu_n[product_index].id_genertor =
                                    service->references_pu[product_index].id_genertor;
        service->references_pu[product_index] = service->references_pu_n[product_index];
        rc = sxm_fragged_buffer_copy(service->data_buffer_pu_n.buffer,
                                     service->data_buffer_pu.buffer,
                                     service->references_pu_n[product_index].link_to_update,
                                     service->references_pu_n[product_index].length,
                                     &service->data_buffer_pd.stat);
        if (rc >= 0) {
            service->references_pu[product_index].link_to_update = (UINT32)rc;
        } else {
            ERROR_UTL("Failed to copy product update (%d)", rc);
            return;
        }

        /* All sequenced PUAUs were collected and verified.
         * Collected PUAUs for the new data signature has been copied into the current fragged buffer.
         */
        SXM_PTS_LOG_UPDATE_DATA_COMPLETE(SXM_DS_UPDATE_NEW_DATA, product_id,
                                         service->references_pd[product_index].type,
                                         service->references_pu[product_index].update_signature);

        send_product(service, product_id);
    }
}

static int sxm_pts_parse_pd_contour(SXMBitBuff *pkt, PTSService* service, PTSPDHeader *hdr) {
    PTSProductContourDescription product;
    PTSPDContourPayload payload;
    char product_name[SXM_PTS_MAX_SIZE_PRODUCT_NAME];
    char product_text[SXM_PTS_MAX_SIZE_PRODUCT_TEXT];
    char value_unit_name[SXM_PTS_MAX_SIZE_VALUE_UNIT_NAME];
    PTSDataBuffer* data_buf;
    PTSProductDescriptionReference* reference;
    int rc_write;
    int rc;
    UINT32 link;
    UINT32 size;
    UINT16 product_index;

    product.header = *hdr;
    NEXT_TO(INT8, payload.lat_lon_granularity, 5);
    payload.lat_lon_granularity = TO_SIGN(INT8, payload.lat_lon_granularity, 5);
    if (payload.lat_lon_granularity > 9) {
        ERROR_PKT_EXT("SXM-1315322",
                      "LAT_LON_GRANULARITY is out of range: %d > 9 (PRODUCT_ID: %u)",
                      payload.lat_lon_granularity, hdr->product_id);
        return SXM_E_INVAL;
    }

    NEXT_TO(INT8, payload.value_granularity, 6);
    payload.value_granularity = TO_SIGN(INT8, payload.value_granularity, 6);

    NEXT_TO(INT32, payload.value_min, 32);

    NEXT_TO(INT32, payload.value_max, 32);

    if (payload.value_min >= payload.value_max) {
        ERROR_PKT_EXT("SXM-1394764",
                      "VALUE_MIN (%d) >= VALUE_MAX (%d) (PRODUCT_ID: %u)",
                      payload.value_min, payload.value_max, hdr->product_id);
        return SXM_E_INVAL;
    }

    UTF8STRING(product_name, SXM_PTS_MAX_LENGTH_PRODUCT_NAME);
    if (pkt->err != 0) {
        ERROR_PKT_EXT("SXM-1315331",
                      "Failed to read PRODUCT_NAME (PRODUCT_ID: %u, err: %u)",
                      hdr->product_id, pkt->err);
        return SXM_E_INVAL;
    }

    payload.product_name_length = (UINT8)(strlen(product_name) + 1);

    UTF8STRING(product_text, SXM_PTS_MAX_LENGTH_PRODUCT_TEXT);
    if (pkt->err != 0) {
        ERROR_PKT_EXT("SXM-1315332",
                      "Failed to read PRODUCT_TEXT (PRODUCT_ID: %u, err: %u)",
                      hdr->product_id, pkt->err);
        return SXM_E_INVAL;
    }
    payload.product_text_length = (UINT16)(strlen(product_text) + 1);

    UTF8STRING(value_unit_name, SXM_PTS_MAX_LENGTH_VALUE_UNIT_NAME);
    if (pkt->err != 0) {
        ERROR_PKT_EXT("SXM-1315333",
                      "Failed to read VALUE_UNIT_NAME (PRODUCT_ID: %u, err: %u)",
                      hdr->product_id, pkt->err);
        return SXM_E_INVAL;
    }
    payload.value_unit_name_length = (UINT8)(strlen(value_unit_name) + 1);
    product.payload = payload;

    if (!BITP(service->product_index_map->productIdMap.pset, hdr->product_id)) {
        return SXM_E_INVAL;
    }
    product_index = service->product_index_map->productIdIndexes[hdr->product_id];
    if (service->references_pd[product_index].link_to_description == SXM_PTS_LINK_INVAL) {
        data_buf = &service->data_buffer_pd;
        reference = service->references_pd;
    }
    else {
        if (service->references_pd_n[product_index].link_to_description != SXM_PTS_LINK_INVAL) {
            sxm_fragged_buffer_remove(service->data_buffer_pd_n.buffer,
                                      service->references_pd_n[product_index].link_to_description,
                                      &service->data_buffer_pd_n.stat);
        }
        data_buf = &service->data_buffer_pd_n;
        reference = service->references_pd_n;
    }

    rc_write = sxm_fragged_buffer_write(data_buf->buffer, (byte*)(void*)&product,
                                        (UINT32)sizeof(PTSProductContourDescription),
                                        &data_buf->stat);

    if (rc_write != SXM_FRAGG_NO_MEM) {
        link = (UINT32)rc_write;
        size = sizeof(PTSProductContourDescription);

        rc_write = sxm_fragged_buffer_append(data_buf->buffer, link, size,
                                             (byte*)product_name, payload.product_name_length,
                                             &data_buf->stat);
        if (rc_write != SXM_FRAGG_NO_MEM) {
            size += payload.product_name_length;
            rc_write = sxm_fragged_buffer_append(data_buf->buffer, link, size,
                                                 (byte*)product_text, payload.product_text_length,
                                                 &data_buf->stat);
            if (rc_write != SXM_FRAGG_NO_MEM) {
                size += payload.product_text_length;
                rc_write = sxm_fragged_buffer_append(data_buf->buffer, link, size,
                                                     (byte*)value_unit_name,
                                                     payload.value_unit_name_length,
                                                     &data_buf->stat);
                if (rc_write != SXM_FRAGG_NO_MEM) {
                    size += payload.value_unit_name_length;

                    SXM_PTS_LOG_DESCRIPTION_DATA_COMPLETE(SXM_DS_UPDATE_UNKNOWN,
                                hdr->product_id, hdr->product_type, hdr->signature);

                    reference[product_index].link_to_description = link;
                    reference[product_index].type = hdr->product_type;
                    reference[product_index].description_signature = product.header.signature;
                    reference[product_index].size = size;
                    service->callback(SXM_CALLBACK_PTS_PRODUCTS_UPDATE, SXM_PTS_CONTOUR_LINE);

                    rc = SXM_E_OK;
                }
                else {
                    rc = SXM_E_NOMEM;
                }
            }
            else {
                rc = SXM_E_NOMEM;
            }
        }
        else {
            rc = SXM_E_NOMEM;
        }
    }
    else {
        rc = SXM_E_NOMEM;
        link = SXM_PTS_LINK_INVAL;
    }

    if (rc == SXM_E_NOMEM && link != SXM_PTS_LINK_INVAL) {
        sxm_fragged_buffer_remove(data_buf->buffer, (UINT32)link, &data_buf->stat);
    }
    return rc;
}

static int sxm_pts_parse_pd_recommendation(SXMBitBuff *pkt, PTSService* service, PTSPDHeader *hdr) {

    PTSProductRecommendationDescription product;
    PTSPDRecommendationPayload payload;
    char product_name[SXM_PTS_MAX_SIZE_PRODUCT_NAME];
    char product_text[SXM_PTS_MAX_SIZE_PRODUCT_TEXT];
    PTSDataBuffer* data_buf;
    PTSProductDescriptionReference* reference;
    int i;
    int rc_write;
    int rc = SXM_E_OK;
    UINT32 link;
    UINT32 size;
    UINT16 product_index;

    product.header = *hdr;
    NEXT_TO(INT8, payload.lat_lon_granularity, 5);

    payload.lat_lon_granularity = TO_SIGN(INT8, payload.lat_lon_granularity, 5);

    NEXT_TO(UINT8, payload.num_recommendations, 8);

    UTF8STRING(product_name, SXM_PTS_MAX_LENGTH_PRODUCT_NAME);
    if (pkt->err != 0) {
        ERROR_PKT_EXT("SXM-1315338",
                      "Failed to read PRODUCT_NAME (PRODUCT_ID: %u, err: %u)",
                      hdr->product_id, pkt->err);
        return SXM_E_INVAL;
    }
    payload.product_name_length = (UINT8)(strlen(product_name) + 1);

    UTF8STRING(product_text, SXM_PTS_MAX_LENGTH_PRODUCT_TEXT);
    if (pkt->err != 0) {
        ERROR_PKT_EXT("SXM-1315339",
                      "Failed to read PRODUCT_TEXT (PRODUCT_ID: %u, err: %u)",
                      hdr->product_id, pkt->err);
        return SXM_E_INVAL;
    }

    payload.product_text_length = (UINT16)(strlen(product_text) + 1);
    product.payload = payload;

    if (!BITP(service->product_index_map->productIdMap.pset, hdr->product_id)) {
        return SXM_E_INVAL;
    }
    product_index = service->product_index_map->productIdIndexes[hdr->product_id];
    if (service->references_pd[product_index].link_to_description == SXM_PTS_LINK_INVAL) {
        data_buf = &service->data_buffer_pd;
        reference = service->references_pd;
    }
    else {
        if (service->references_pd_n[product_index].link_to_description != SXM_PTS_LINK_INVAL) {
            sxm_fragged_buffer_remove(service->data_buffer_pd_n.buffer,
                                      service->references_pd_n[product_index].link_to_description,
                                      &service->data_buffer_pd_n.stat);
        }
        data_buf = &service->data_buffer_pd_n;
        reference = service->references_pd_n;
    }

    rc_write = sxm_fragged_buffer_write(data_buf->buffer, (byte*)(void*)&product,
                                        (UINT32)sizeof(PTSProductRecommendationDescription),
                                        &data_buf->stat);
    if (rc_write != SXM_FRAGG_NO_MEM) {
        link = (UINT32)rc_write;
        size = sizeof(PTSProductRecommendationDescription);

        rc_write = sxm_fragged_buffer_append(data_buf->buffer, link, size, (byte*)product_name,
                                             payload.product_name_length, &data_buf->stat);
        if (rc_write != SXM_FRAGG_NO_MEM) {
            size += payload.product_name_length;
            rc_write = sxm_fragged_buffer_append(data_buf->buffer, link, size, (byte*)product_text,
                                                 payload.product_text_length, &data_buf->stat);
            if (rc_write != SXM_FRAGG_NO_MEM) {
                size += payload.product_text_length;

                for (i = 0; i < payload.num_recommendations + 1; i++) {
                    char recom_name[SXM_PTS_MAX_SIZE_RECOMMENDATION_NAME];
                    char recom_text[SXM_PTS_MAX_SIZE_RECOMMENDATION_TEXT];
                    PTSRecommendationBlockHdr rhdr;
                    UTF8STRING(recom_name, SXM_PTS_MAX_LENGTH_RECOMMENDATION_NAME);
                    if (pkt->err != 0) {
                        ERROR_PKT_EXT("SXM-1315341",
                                      "Product %u recommendation[%d] NAME reading failed (err: %u)",
                                      hdr->product_id, i, pkt->err);
                        rc = SXM_E_INVAL;
                        break;
                    }
                    rhdr.recommendation_name_length = (UINT8)(strlen(recom_name) + 1);
                    UTF8STRING(recom_text, SXM_PTS_MAX_LENGTH_RECOMMENDATION_TEXT);
                    if (pkt->err != 0) {
                        ERROR_PKT_EXT("SXM-1315342",
                                      "Product %u recommendation[%d] TEXT reading failed (err: %u)",
                                      hdr->product_id, i, pkt->err);
                        rc = SXM_E_INVAL;
                        break;
                    }
                    rhdr.recommendation_text_length = (UINT16)(strlen(recom_text) + 1);

                    rc_write = sxm_fragged_buffer_append(data_buf->buffer, link, size, (byte*)&rhdr,
                                                         (UINT32)sizeof(PTSRecommendationBlockHdr),
                                                         &data_buf->stat);
                    if (rc_write == SXM_FRAGG_NO_MEM) {
                        rc = SXM_E_NOMEM;
                        break;
                    }
                    size = size + (UINT32)(sizeof(PTSRecommendationBlockHdr));

                    rc_write = sxm_fragged_buffer_append(data_buf->buffer,
                                                         link, size,
                                                         (byte*)recom_name,
                                                         rhdr.recommendation_name_length,
                                                         &data_buf->stat);
                    if (rc_write == SXM_FRAGG_NO_MEM) {
                        rc = SXM_E_NOMEM;
                        break;
                    }
                    size += rhdr.recommendation_name_length;
                    rc_write = sxm_fragged_buffer_append(data_buf->buffer,
                                                         link, size,
                                                         (byte*)recom_text,
                                                         rhdr.recommendation_text_length,
                                                         &data_buf->stat);
                    if (rc_write == SXM_FRAGG_NO_MEM) {
                        rc = SXM_E_NOMEM;
                        break;
                    }
                    size += rhdr.recommendation_text_length;
                }

                if (rc == SXM_E_OK) {

                    SXM_PTS_LOG_DESCRIPTION_DATA_COMPLETE(SXM_DS_UPDATE_UNKNOWN,
                                hdr->product_id, hdr->product_type, hdr->signature);

                    reference[product_index].link_to_description = link;
                    reference[product_index].type = hdr->product_type;
                    reference[product_index].description_signature = product.header.signature;
                    reference[product_index].size = size;
                    service->callback(SXM_CALLBACK_PTS_PRODUCTS_UPDATE, SXM_PTS_RECOMMENDATION_AREAS);
                }
            }
            else {
                rc = SXM_E_NOMEM;
            }
        }
        else {
            rc = SXM_E_NOMEM;
        }
    }
    else {
        rc = SXM_E_NOMEM;
        link = SXM_PTS_LINK_INVAL;
    }

    if ((rc != SXM_E_OK) && (link != SXM_PTS_LINK_INVAL)) {
        sxm_fragged_buffer_remove(data_buf->buffer, link, &data_buf->stat);
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_pts_complete_pd_au
*
* Description :  Processing new Product Description AU
*
* Parameters  :
*           1 : pkt     = Bit buffer with au
*           2 : service = Specific instance of pts cervice
*
* Returns     :  SXM_E_OK - if PD processed successfull
*                SXM_E_INVAL
*                SXM_E_NOMEM - no memory for stored PD
*
* Note        :  This is using when new au is Product Description
*
********************************************************************************/
static int sxm_pts_complete_pd_au(SXMBitBuff *pkt, PTSService* service) {
    PTSPDHeader hdr;
    int rc = SXM_E_INVAL;
    UINT16 product_index;
    hdr.pvn = PTS_PVN;
    hdr.car_id = PTS_CARID_PD;

    NEXT_TO(UINT16, hdr.product_id, SXM_PTS_PRODUCT_ID_BITLEN);

    NEXT_TO(UINT32, hdr.signature, SXM_PTS_SIGNATURE_BITLEN);

    NEXT_TO(UINT16, hdr.product_type, SXM_PTS_PRODUCT_TYPE_BITLEN);

    SXM_PTS_LOG_DESCRIPTION_AU(hdr.product_id, hdr.product_type, hdr.signature);

    if (!BITP(service->product_index_map->productIdMap.pset, hdr.product_id)) {
        if (service->product_index_map->currentIndex >= service->description->pts_max_product_count) {
            ERROR_PKT("Unsupported Product ID: %u", hdr.product_id);
            return SXM_E_INVAL;
        }
        BITS(service->product_index_map->productIdMap.pset, hdr.product_id);
        service->product_index_map->productIdIndexes[hdr.product_id] =
                                    service->product_index_map->currentIndex;
        service->product_index_map->currentIndex++;
    }
    product_index = service->product_index_map->productIdIndexes[hdr.product_id];

    if ((service->references_pd[product_index].link_to_description != SXM_PTS_LINK_INVAL) &&
        (service->references_pd[product_index].description_signature == hdr.signature)) {

        DEBUG_PKT("Product %u description is already saved (Type: %u, Signature: %u)",
                  hdr.product_id, hdr.product_type, hdr.signature);
        return SXM_E_OK;
    }

    if ((service->references_pd_n[product_index].link_to_description != SXM_PTS_LINK_INVAL) &&
        (service->references_pd_n[product_index].description_signature == hdr.signature)) {

        DEBUG_PKT("Product %u description is already saved (Type: %u, Signature: %u)",
                  hdr.product_id, hdr.product_type, hdr.signature);
        return SXM_E_OK;
    }

    switch (hdr.product_type) {
    case SXM_PTS_CONTOUR_LINE:
        rc = sxm_pts_parse_pd_contour(pkt, service, &hdr);
        break;
    case SXM_PTS_RECOMMENDATION_AREAS:
        rc = sxm_pts_parse_pd_recommendation(pkt, service, &hdr);
        break;
    default:
        ERROR_PKT_EXT("SXM-1328506",
            "Invalid product type: %u", hdr.product_type);
        rc = SXM_E_INVAL;
        break;
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  remove_unrequested_pu
*
* Description :  Removing one Product Update which not presenty in any request
*
* Parameters  :
*           1 : service = Specific instance of pts cervice
*           2 : ref     = Pointer to Product Update References array
*           3 : buf     = Pointer to buffer with product description datas
*
* Returns     :  SXM_E_OK - if Product Description removed
*                SXM_FRAGG_NO_MEM - if no unused PU.
*
* Note        :  This is using when no empty memory for addin new product update
*
********************************************************************************/
static int remove_unrequested_pu(PTSService* service,
                                 PTSProductUpdateReference* ref,
                                 SXMFraggedBuffer* buf,
                                 SXMFraggedBufferChangeStat* stat) {
    int p_id;
    LOCK(service->service_mutex);
    for (p_id = 0; p_id < PTS_NUM_PRODUCT_IDS; p_id++) {
        UINT16 product_index;
        if (!BITP(service->product_index_map->productIdMap.pset, p_id)) {
            continue;
        }
        product_index = service->product_index_map->productIdIndexes[p_id];
        if ((ref[product_index].link_to_update != SXM_PTS_LINK_INVAL) &&
            (service->product_request_map[p_id] == 0)) {

            sxm_fragged_buffer_remove(buf, ref[product_index].link_to_update, stat);
            ref[product_index].link_to_update = SXM_PTS_LINK_INVAL;
            UNLOCK(service->service_mutex);
            return SXM_E_OK;
        }
    }
    UNLOCK(service->service_mutex);
    return SXM_FRAGG_NO_MEM;
}

static int sxm_pts_complete_pu_contour_au(SXMBitBuff *pkt, PTSService* service,
                                          PTSProductDescriptionReference *prod_desc_ref,
                                          PTSProductUpdateReference *prod_ref,
                                          PTSDataBuffer* data_buf, PTSDataBuffer* desc_buf,
                                          PTSPUPayloadLink *link, PTSPUHeader *hdr)
{
    PTSProductContourDescription prod_desc;
    UINT32 bb_lat_size, bb_lng_size, bb_size_lon, bb_size_lat;
    int bb_size_lat_clog, bb_size_lon_clog;
    int clv_size;
    UINT32 all_points_count = 0;
    UINT16 num_lines, line;
    SXMFLOAT bb_nw_lat, bb_se_lat, bb_nw_lon, bb_se_lon;
    UINT8 points_int_line_bits, delta_lat_bits, delta_lon_bits;
    int alloc_rc;
    UINT16 product_index;

    sxm_fragged_buffer_read(desc_buf->buffer, prod_desc_ref->link_to_description,
                            (UINT32)sizeof(PTSProductContourDescription), (byte *)&prod_desc);

    bb_lat_size = (sxm_fix_clog2_fix(180) - (prod_desc.payload.lat_lon_granularity - 3)) < 1 ?
                     1U : (UINT32)(sxm_fix_clog2_fix(180) - (prod_desc.payload.lat_lon_granularity - 3));
    bb_lng_size = (sxm_fix_clog2_fix(360) - (prod_desc.payload.lat_lon_granularity - 3)) < 1 ?
                    1U : (UINT32)(sxm_fix_clog2_fix(360) - (prod_desc.payload.lat_lon_granularity - 3));

    NEXT_TO(INT32, hdr->bb_nw_lat, bb_lat_size);
    hdr->bb_nw_lat = TO_SIGN(INT32, hdr->bb_nw_lat, bb_lat_size);

    NEXT_TO(INT32, hdr->bb_nw_lon, bb_lng_size);
    hdr->bb_nw_lon = TO_SIGN(INT32, hdr->bb_nw_lon, bb_lng_size);

    NEXT_TO(INT32, hdr->bb_se_lat, bb_lat_size);
    hdr->bb_se_lat = TO_SIGN(INT32, hdr->bb_se_lat, bb_lat_size);

    NEXT_TO(INT32, hdr->bb_se_lon, bb_lng_size);
    hdr->bb_se_lon = TO_SIGN(INT32, hdr->bb_se_lon, bb_lng_size);
    if ((hdr->bb_nw_lon >= hdr->bb_se_lon) || (hdr->bb_nw_lat <= hdr->bb_se_lat)) {
        ERROR_PKT_EXT("SXM-1317529", 
                      "Invalid boundary box "
                      "(PRODUCT_ID: %u, BB_NW_LAT: %d, BB_NW_LON: %d, BB_SE_LAT: %d, BB_SE_LON: %d)",
                      hdr->product_id, hdr->bb_nw_lat, hdr->bb_nw_lon, hdr->bb_se_lat, hdr->bb_se_lon);
        return SXM_E_INVAL;
    }

    bb_nw_lat = sxm_fix_granularity_apply(hdr->bb_nw_lat, prod_desc.payload.lat_lon_granularity - 3);

    bb_se_lat = sxm_fix_granularity_apply(hdr->bb_se_lat, prod_desc.payload.lat_lon_granularity - 3);

    bb_nw_lon = sxm_fix_granularity_apply(hdr->bb_nw_lon, prod_desc.payload.lat_lon_granularity - 3);

    bb_se_lon = sxm_fix_granularity_apply(hdr->bb_se_lon, prod_desc.payload.lat_lon_granularity - 3);

    link->mbr.ll.lat = MIN(bb_se_lat, bb_nw_lat);
    link->mbr.ll.lon = MIN(bb_se_lon, bb_nw_lon);
    link->mbr.ur.lat = MAX(bb_se_lat, bb_nw_lat);
    link->mbr.ur.lon = MAX(bb_se_lon, bb_nw_lon);
    link->payload_shift = (INT32)prod_ref->length;

    bb_size_lat = (UINT32)(hdr->bb_nw_lat - hdr->bb_se_lat + 1);
    bb_size_lat_clog = sxm_fix_clog2_fix((INT32)bb_size_lat);
    bb_size_lon = (UINT32)(hdr->bb_se_lon - hdr->bb_nw_lon + 1);
    bb_size_lon_clog = sxm_fix_clog2_fix((INT32)bb_size_lon);

    /* This is to restrict the size of encoded values(CONTOUR_LINE_VALUE) to 32 bits. */
    clv_size = sxm_fix_clog2_fix((long long int)prod_desc.payload.value_max -
                                 (long long int)prod_desc.payload.value_min + 1) -
                                 prod_desc.payload.value_granularity;
    if (!IS_IN_RANGE(clv_size, 0, 32)) {
        ERROR_PKT_EXT("SXM-1315334",
                      "CONTOUR LINE VALUE size (%d) is out of range [0 - 32] "
                      "(PRODUCT_ID: %u, VALUE_MIN: %d, VALUE_MAX: %d, VALUE_GRANULARITY: %d)",
                      clv_size, hdr->product_id, prod_desc.payload.value_min,
                      prod_desc.payload.value_max, prod_desc.payload.value_granularity);
        return SXM_E_INVAL;
    }

    NEXT_TO_ADD(UINT8, points_int_line_bits, 5, 1);

    NEXT_TO_ADD(UINT8, delta_lat_bits, 5, 1);

    NEXT_TO_ADD(UINT8, delta_lon_bits, 5, 1);

    NEXT_TO_ADD(UINT16, num_lines, 16, 1);

    for (line = 0; line < num_lines; line++) {
        UINT32 num_points_in_tec_line;

        SKIP(clv_size); // contour_line_value
        SKIP(bb_size_lat_clog); // anchor_lat
        SKIP(bb_size_lon_clog); // anchor_lon
        NEXT_TO_ADD(UINT32, num_points_in_tec_line, points_int_line_bits, 1);
        all_points_count += num_points_in_tec_line + 1; // Anchor point it is point too.

        SKIP((UINT32)(delta_lat_bits + delta_lon_bits) * (num_points_in_tec_line));
    }

    link->contour_count = (UINT16)(num_lines);
    link->points_count = (UINT32)all_points_count;
    link->data_size = (UINT32)(pkt->e - pkt->ob);

    if (!BITP(service->product_index_map->productIdMap.pset, prod_desc.header.product_id)) {
        return SXM_E_INVAL;
    }
    product_index = service->product_index_map->productIdIndexes[prod_desc.header.product_id];

    do {
        alloc_rc = sxm_fragged_buffer_append(data_buf->buffer,
                                             prod_ref->link_to_update,
                                             prod_ref->length, pkt->ob,
                                             (UINT32)(pkt->e - pkt->ob),
                                             &data_buf->stat);
        if (alloc_rc == SXM_FRAGG_NO_MEM) {
            int rem_rc;
            rem_rc = remove_unrequested_pu(service, prod_ref - product_index,
                                           data_buf->buffer, &data_buf->stat);
            if (rem_rc == SXM_FRAGG_NO_MEM) {
                return SXM_E_NOMEM;
            }
        }
    } while (alloc_rc == SXM_FRAGG_NO_MEM);

    prod_ref->length += link->data_size;

    link->uid = service->references_pu->id_genertor++;

    return SXM_E_OK;
}

static int sxm_pts_complete_pu_recommendation_au(SXMBitBuff *pkt,
                                                 PTSService* service,
                                                 PTSProductDescriptionReference *prod_desc_ref,
                                                 PTSProductUpdateReference *prod_ref,
                                                 PTSDataBuffer* data_buf,
                                                 PTSDataBuffer* desc_buf,
                                                 PTSPUPayloadLink *link,
                                                 PTSPUHeader *hdr)
{
    PTSProductRecommendationDescription prod_desc;
    UINT32 bb_lat_size, bb_lng_size, bb_size_lon, bb_size_lat;
    int bb_size_lat_clog, bb_size_lon_clog;
    int rec_size;
    UINT32 all_points_count = 0;
    UINT16 num_poly, poly;
    SXMFLOAT  bb_nw_lat, bb_se_lat, bb_nw_lon, bb_se_lon;
    UINT8 points_in_polygon_bits, delta_lat_bits, delta_lon_bits;
    int alloc_rc;
    UINT16 product_index;

    sxm_fragged_buffer_read(desc_buf->buffer, prod_desc_ref->link_to_description,
        (UINT32)sizeof(PTSProductRecommendationDescription), (byte *)&prod_desc);

    bb_lat_size = sxm_fix_clog2_fix(180) - (prod_desc.payload.lat_lon_granularity - 3) < 1 ?
                    1 : (UINT32)(sxm_fix_clog2_fix(180) - (prod_desc.payload.lat_lon_granularity - 3));
    bb_lng_size = sxm_fix_clog2_fix(360) - (prod_desc.payload.lat_lon_granularity - 3) < 1 ?
                    1 : (UINT32)(sxm_fix_clog2_fix(360) - (prod_desc.payload.lat_lon_granularity - 3));

    NEXT_TO(INT32, hdr->bb_nw_lat, bb_lat_size);
    hdr->bb_nw_lat = TO_SIGN(INT32, hdr->bb_nw_lat, bb_lat_size);

    NEXT_TO(INT32, hdr->bb_nw_lon, bb_lng_size);
    hdr->bb_nw_lon = TO_SIGN(INT32, hdr->bb_nw_lon, bb_lng_size);

    NEXT_TO(INT32, hdr->bb_se_lat, bb_lat_size);
    hdr->bb_se_lat = TO_SIGN(INT32, hdr->bb_se_lat, bb_lat_size);

    NEXT_TO(INT32, hdr->bb_se_lon, bb_lng_size);
    hdr->bb_se_lon = TO_SIGN(INT32, hdr->bb_se_lon, bb_lng_size);

    if ((hdr->bb_nw_lon >= hdr->bb_se_lon) || (hdr->bb_nw_lat <= hdr->bb_se_lat)) {
        ERROR_PKT_EXT("SXM-1394910",
                      "Invalid boundary box "
                      "(PRODUCT_ID: %u, BB_NW_LAT: %d, BB_NW_LON: %d, BB_SE_LAT: %d, BB_SE_LON: %d)",
                      hdr->product_id, hdr->bb_nw_lat, hdr->bb_nw_lon, hdr->bb_se_lat, hdr->bb_se_lon);
        return SXM_E_INVAL;
    }

    bb_nw_lat = sxm_fix_granularity_apply(hdr->bb_nw_lat, prod_desc.payload.lat_lon_granularity - 3);

    bb_se_lat = sxm_fix_granularity_apply(hdr->bb_se_lat, prod_desc.payload.lat_lon_granularity - 3);

    bb_nw_lon = sxm_fix_granularity_apply(hdr->bb_nw_lon, prod_desc.payload.lat_lon_granularity - 3);

    bb_se_lon = sxm_fix_granularity_apply(hdr->bb_se_lon, prod_desc.payload.lat_lon_granularity - 3);

    link->mbr.ll.lat = MIN(bb_se_lat, bb_nw_lat);
    link->mbr.ll.lon = MIN(bb_se_lon, bb_nw_lon);
    link->mbr.ur.lat = MAX(bb_se_lat, bb_nw_lat);
    link->mbr.ur.lon = MAX(bb_se_lon, bb_nw_lon);
    link->payload_shift = (INT32)prod_ref->length;

    bb_size_lat = (UINT32)(hdr->bb_nw_lat - hdr->bb_se_lat + 1);
    bb_size_lat_clog = sxm_fix_clog2_fix((INT32)bb_size_lat);
    bb_size_lon = (UINT32)(hdr->bb_se_lon - hdr->bb_nw_lon + 1);
    bb_size_lon_clog = sxm_fix_clog2_fix((INT32)bb_size_lon);

    rec_size = sxm_fix_clog2_fix(prod_desc.payload.num_recommendations+1);

    NEXT_TO_ADD(UINT8, points_in_polygon_bits, 5, 1);

    NEXT_TO_ADD(UINT8, delta_lat_bits, 5, 1);

    NEXT_TO_ADD(UINT8, delta_lon_bits, 5, 1);

    NEXT_TO_ADD(UINT16, num_poly, 16, 1);

    for (poly = 0; poly < num_poly; poly++) {

        UINT32 num_points_in_tec_poly, skip_count;
        SKIP(rec_size); //recommendation
        SKIP(bb_size_lat_clog); // anchor_lat
        SKIP(bb_size_lon_clog); // anchor_lon
        NEXT_TO_ADD(UINT32, num_points_in_tec_poly, points_in_polygon_bits, 2);
        all_points_count += num_points_in_tec_poly + 1U; //Anchor point is it point too

        skip_count = (UINT32)(delta_lat_bits + delta_lon_bits) * (num_points_in_tec_poly);
        SKIP(skip_count);
    }
    link->contour_count = num_poly;
    link->points_count = all_points_count;
    link->data_size = (UINT32)(pkt->e - pkt->ob);

    if (!BITP(service->product_index_map->productIdMap.pset, prod_desc.header.product_id)) {
        return SXM_E_INVAL;
    }
    product_index = service->product_index_map->productIdIndexes[prod_desc.header.product_id];

    do {
        alloc_rc = sxm_fragged_buffer_append(data_buf->buffer,
                                             prod_ref->link_to_update,
                                             prod_ref->length, pkt->ob,
                                             (UINT32)(pkt->e - pkt->ob),
                                             &data_buf->stat);
        if (alloc_rc == SXM_FRAGG_NO_MEM) {
            int rem_rc = remove_unrequested_pu(service, prod_ref - product_index,
                                               data_buf->buffer, &data_buf->stat);
            if (rem_rc == SXM_FRAGG_NO_MEM) {
                return SXM_E_NOMEM;
            }
        }
    } while (alloc_rc == SXM_FRAGG_NO_MEM);

    prod_ref->length += link->data_size;

    link->uid = service->references_pu->id_genertor++;

    return SXM_E_OK;
}

/*******************************************************************************
*
* Function    :  sxm_pts_complete_pu_au
*
* Description :  Processing new Product Update AU
*
* Parameters  :
*           1 : pkt     = Bit buffer with au
*           2 : service = Specific instance of pts cervice
*
* Returns     :  SXM_E_OK - if PU processed successfull
*                SXM_E_INVAL
*                SXM_E_NOMEM - no memory for stored PD
*
* Note        :  This is using when new au is Product Description
*
********************************************************************************/
static int sxm_pts_complete_pu_au(SXMBitBuff *pkt, PTSService* service) {
    PTSPUHeader hdr;
    UINT16 aucnt;
    PTSProductDescriptionReference *prod_desc_ref;
    PTSProductUpdateReference *prod_ref;
    PTSDataBuffer* data_buf;
    PTSDataBuffer* desc_buf;
    PTSPUPayloadLink link;
    byte provider_dates;
    PTSProviderDates dates;
    int rc;
    UINT16 product_index;

    hdr.pvn = PTS_PVN;
    hdr.car_id = PTS_CARID_PU;

    NEXT_TO(UINT16, hdr.product_id, SXM_PTS_PRODUCT_ID_BITLEN);

    if (hdr.product_id >= service->description->pts_max_product_count) {
        ERROR_PKT("Unsupported Product ID (%u) > max (%u)",
                   hdr.product_id, service->description->pts_max_product_count - 1);
        return SXM_E_INVAL;
    }

    if (!BITP(service->product_index_map->productIdMap.pset, hdr.product_id)) {
        ERROR_PKT("Unsupported Product ID: %u", hdr.product_id);
        return SXM_E_INVAL;
    }
    product_index = service->product_index_map->productIdIndexes[hdr.product_id];

    LOCK(service->service_mutex);
    if (!check_product_id(service, hdr.product_id)) {
        UNLOCK(service->service_mutex);
        return SXM_E_OK;
    }
    UNLOCK(service->service_mutex);

    NEXT_TO(UINT32, hdr.product_desc_signature, SXM_PTS_SIGNATURE_BITLEN);

    NEXT_TO(UINT32, hdr.signature, SXM_PTS_SIGNATURE_BITLEN);

    NEXT_TO_ADD(UINT16, hdr.autot, 10, 1);

    NEXT_TO(UINT16, aucnt, 10);

    if (aucnt >= hdr.autot) {
        ERROR_PKT_EXT("SXM-1315358",
                      "AUCNT (%u) > AUTOT (%u)", aucnt, hdr.autot - 1);
        return SXM_E_INVAL;
    }

    if (aucnt == hdr.autot - 1) {
        RetransmitEventStruct data;
        data.service = service;
        data.product_id = hdr.product_id;
        service->productRetransmitStartTimes[hdr.product_id] = sxm_time_now_utc();
        sxm_lli_send_event(service->lli, &data, PTS_SEND_RETRANSMIT_EVENT, sizeof(RetransmitEventStruct));
    }

    NEXT_TO(UINT8, provider_dates, 1);
    if (provider_dates == 1) {
        NEXT_TO(UINT32, dates.issue_date_time, 32);
        NEXT_TO(UINT32, dates.start_date_time, 32);
        NEXT_TO(UINT32, dates.end_date_time, 32);
    }
    else {
        dates.issue_date_time = 0;
        dates.start_date_time = 0;
        dates.end_date_time = 0;
    }

    /* Check that we have product description for this PU */
    if (!(((service->references_pd[product_index].link_to_description != SXM_PTS_LINK_INVAL) &&
           (service->references_pd[product_index].description_signature == hdr.product_desc_signature)) ||
          ((service->references_pd_n[product_index].link_to_description != SXM_PTS_LINK_INVAL) &&
           (service->references_pd_n[product_index].description_signature == hdr.product_desc_signature))))
    {
        DEBUG_PKT("Description has not been received yet (Product ID: %u, Signature: %u)",
                  hdr.product_id, hdr.product_desc_signature);
        return SXM_E_NOENT;
    }

    data_buf = NULL;

    //Check that PD place in "current" cfile(PD).
    if ((service->references_pd[product_index].link_to_description != SXM_PTS_LINK_INVAL) &&
        (service->references_pd[product_index].description_signature == hdr.product_desc_signature)) {
        prod_desc_ref = &service->references_pd[product_index];
        desc_buf = &service->data_buffer_pd;

        //Check that we get PU first time
        if ((service->references_pu[product_index].link_to_update == SXM_PTS_LINK_INVAL)
            || (service->references_pu[product_index].update_signature == hdr.signature)) {
            data_buf = &service->data_buffer_pu;
            prod_ref = &service->references_pu[product_index];
        }
    }

    if (data_buf == NULL) {
        //Check that PD place in "new" cfile(PD_n).
        if ((service->references_pd_n[product_index].link_to_description != SXM_PTS_LINK_INVAL) &&
            (service->references_pd_n[product_index].description_signature == hdr.product_desc_signature)) {
            prod_desc_ref = &service->references_pd_n[product_index];
            desc_buf = &service->data_buffer_pd_n;
        }

        //Check that we already have PUAU, but with old signature
        if ((service->references_pu_n[product_index].link_to_update != SXM_PTS_LINK_INVAL)
            && (service->references_pu_n[product_index].update_signature != hdr.signature)) {
            sxm_fragged_buffer_remove(service->data_buffer_pu_n.buffer,
                                      service->references_pu_n[product_index].link_to_update,
                                      &service->data_buffer_pu_n.stat);
            service->references_pu_n[product_index].link_to_update = SXM_PTS_LINK_INVAL;
        }

        if ((service->references_pu_n[product_index].link_to_update == SXM_PTS_LINK_INVAL)
            || (service->references_pu_n[product_index].update_signature == hdr.signature)) {
            data_buf = &service->data_buffer_pu_n;
            prod_ref = &service->references_pu_n[product_index];
        }
    }

    if (data_buf == NULL) {
        WARN_PKT("Got update with inappropriate product signature (%u)", hdr.signature);
        return SXM_E_INVAL;
    }

    SXM_PTS_LOG_UPDATE_AU(aucnt, hdr.autot, hdr.product_id, prod_desc_ref->type,
                          hdr.product_desc_signature, hdr.signature);

    /* Check that current AU is already saved */
    if ((prod_ref->link_to_update != SXM_PTS_LINK_INVAL) &&
        (prod_ref->description_signature == hdr.product_desc_signature) &&
        (prod_ref->update_signature == hdr.signature)) {
        if (sxm_fragged_buffer_read_shift(data_buf->buffer,
                                          prod_ref->link_to_update,
                                          (UINT32)sizeof(PTSPUPayloadLink) * (aucnt),
                                          (UINT32)sizeof(PTSPUPayloadLink), (byte *)&link) == sizeof(PTSPUPayloadLink)) {
            if (link.payload_shift != (INT32)SXM_PTS_LINK_INVAL) {
                return SXM_E_OK;
            }
        }
        else {
            sxm_fragged_buffer_remove(data_buf->buffer, prod_ref->link_to_update, &data_buf->stat);
            prod_ref->link_to_update = SXM_PTS_LINK_INVAL;
        }
    }

    //Check that have old and invalid PUAU and remove it
    if ((prod_ref->link_to_update != SXM_PTS_LINK_INVAL) &&
        ((prod_ref->description_signature != hdr.product_desc_signature) ||
            (prod_ref->update_signature != hdr.signature))) {
        sxm_fragged_buffer_remove(data_buf->buffer, prod_ref->link_to_update, &data_buf->stat);
        prod_ref->link_to_update = SXM_PTS_LINK_INVAL;
    }

    /* Create link to data if not exist */
    if (prod_ref->link_to_update == SXM_PTS_LINK_INVAL) {
        int fb;
        do {
            fb = sxm_fragged_buffer_allocate(data_buf->buffer,
                                             (UINT32)sizeof(PTSPUPayloadLink) * (hdr.autot),
                                             0xFF, &data_buf->stat);
            if (fb == SXM_FRAGG_NO_MEM) {
                int rem_rc = remove_unrequested_pu(service,
                                                   prod_ref - product_index,
                                                   data_buf->buffer,
                                                   &data_buf->stat);
                if (rem_rc == SXM_FRAGG_NO_MEM) {
                    ERROR_UTL("Buffer allocation failed (size: %zu)",
                              sizeof(PTSPUPayloadLink) * hdr.autot);
                    return SXM_E_NOMEM;
                }
            }
        } while (fb == SXM_FRAGG_NO_MEM);

        prod_ref->length = (UINT32)(sizeof(PTSPUPayloadLink) * (hdr.autot));
        prod_ref->link_to_update = (UINT32)fb;
    }

    prod_ref->autot = hdr.autot;
    prod_ref->description_signature = hdr.product_desc_signature;
    prod_ref->update_signature = hdr.signature;

    sxm_fragged_buffer_read_shift(data_buf->buffer,
                                  prod_ref->link_to_update,
                                  (UINT32)sizeof(PTSPUPayloadLink) * (aucnt),
                                  (UINT32)sizeof(PTSPUPayloadLink), (byte *)&link);

    if (prod_desc_ref->type == SXM_PTS_CONTOUR_LINE) {
        rc = sxm_pts_complete_pu_contour_au(pkt, service, prod_desc_ref,
                                prod_ref, data_buf, desc_buf, &link, &hdr);
        if (rc != SXM_E_OK) {
            return rc;
        }
    }
    else if (prod_desc_ref->type == SXM_PTS_RECOMMENDATION_AREAS) {
        rc = sxm_pts_complete_pu_recommendation_au(pkt, service, prod_desc_ref,
                                        prod_ref, data_buf, desc_buf, &link, &hdr);
        if (rc != SXM_E_OK) {
            return rc;
        }
    }
    else {
        return SXM_E_INVAL;
    }

    link.provider_dates = provider_dates;
    link.dates = dates;

    sxm_fragged_buffer_replace(data_buf->buffer,
                               prod_ref->link_to_update,
                               (UINT32)sizeof(PTSPUPayloadLink)*(aucnt),
                               (byte *)&link,
                               sizeof(PTSPUPayloadLink),
                               &data_buf->stat);

    if (data_buf == &service->data_buffer_pu) {
        send_one_payload(service, hdr.product_id, aucnt);
    }
    else {
        validate_updates_product(hdr.product_id, service);
    }

    return SXM_E_OK;
}

/*******************************************************************************
*
* Function    :  send_all_products
*
* Description :  Send product notification(s) to application's data service
*                callback.
*
* Parameters  :
*           1 : service = Specific instance of pts cervice
*           2 : req = pointer to information pertaining to a product request
*
* Returns     :  nothing
*
* Note        :  This is used at startup and after a request is modified
*
********************************************************************************/
static void send_all_products(PTSService *service, PTSRequest *req)
{
    UINT16 j;
    UINT32 i;
    for (i = 0; i < PTS_NUM_PRODUCT_IDS; i++) {
        UINT16 product_index;
        if (!BITP(service->product_index_map->productIdMap.pset, i)) {
            continue;
        }
        product_index = service->product_index_map->productIdIndexes[i];
        if (BITP(req->pset.pset, i)) {
            if ((service->references_pd[product_index].link_to_description != SXM_PTS_LINK_INVAL) &&
                (service->references_pu[product_index].link_to_update != SXM_PTS_LINK_INVAL)) {
                for (j = 0; j < service->references_pu[product_index].autot; j++) {
                    PTSPUPayloadLink link;
                    if (sxm_fragged_buffer_read_shift(service->data_buffer_pu.buffer,
                        service->references_pu[product_index].link_to_update,
                        (UINT32)sizeof(PTSPUPayloadLink) * j,
                        (UINT32)sizeof(PTSPUPayloadLink),
                        (byte *)&link) == sizeof(PTSPUPayloadLink)) {
                        if (sxm_mbr_intersects(&link.mbr, &req->mbr)) {
                            req->callback(req, (UINT16)i, req->cx);
                            break;
                        }
                    }
                }
            }
        }
    }
    req->initial = 0;
}

/*******************************************************************************
*
* Function    :  sxm_pts_check_all_requests
*
* Description :  Check all requests and send callback for all existing products
*
* Parameters  :
*          1  :  service -  PTSService
*
* Returns     :  nothing
*
********************************************************************************/
static void  sxm_pts_check_all_requests(PTSService *service)
{
    int i;
    PTSRequest *req;

    //Scan through all possible requests.  If they are new then the initial
    //flag is set
    LOCK(service->service_mutex);
    for (i = 0; i < PTS_MAX_REQUESTS; i++)
    {
        if ((req = service->requests[i]) != NULL)
        {
            service->requests[i]->flags |= PTS_REQUEST_FLAG_IN_USE;
            UNLOCK(service->service_mutex);
            if (req->initial)
            {
                send_all_products(service, req);
            }
            LOCK(service->service_mutex);
            service->requests[i]->flags =
                (uint)(service->requests[i]->flags & ~((uint)PTS_REQUEST_FLAG_IN_USE));
        }
    }
    UNLOCK(service->service_mutex);
}

/*******************************************************************************
*
* Function    :  sxm_pts_queue_callback
*
* Description :  Handler function for processing custom data service event
*
* Parameters  :
*          1  :  msgType - message type
*          2  :  msgSize - message size
*          3  :  pData   - Pointer to message data.
*
* Returns     :  nothing
*
********************************************************************************/
void sxm_pts_queue_callback(uint msgType, uint msgSize, void *pData) 
{
    switch (msgType) {
        case PTS_SEND_PRODUCT_EVENT: {
            if ((pData != NULL) && (msgSize == sizeof(ptr))) {
                PTSService *service = *((PTSService **)pData);
                if (service != NULL) {
                    sxm_pts_check_all_requests(service);
                }
            }
            break;
        }
        case PTS_SEND_RETRANSMIT_EVENT: {
            if ((pData != NULL) && (msgSize == sizeof(RetransmitEventStruct))) {
                RetransmitEventStruct *data = ((RetransmitEventStruct *)pData);
                if ((data->service != NULL) && (data->service->retransmit_callback != NULL)) {
                    SXMTime_t time = data->service->productRetransmitStartTimes[data->product_id];
                    SXMTime retrTime;
                    if (time != 0) {
                        sxm_time_decode(time, &retrTime);
                    }
                    else {
                        memset(&retrTime, 0, sizeof(SXMTime));
                    }
                    data->service->retransmit_callback(data->product_id,
                                                       retrTime,
                                                       data->service->ret_clb_data);
                }
            }
            break;
        }
        default:
            break;
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_pts_complete_au
 *
 * Description :  Process a full pts au.  Store data
 *                in NVM and then determine if data is of interest to the 
 *                application.  Send notification to application via callback
 *                function as necessary.
 *
 * Parameters  :  
 *          1  :  buff = pointer to the compressed, raw received data
 *          2  :  pl = amount of data received
 *          3  :  dsuser = pointer to specific PTS service
 *
 * Returns     :  nothing
 *
 * Note        :  
 *
 ********************************************************************************/

void sxm_pts_complete_au(byte *buff, int pl, ptr dsuser)
{
    SXMBitBuff apkt, *pkt;
    uint pvn, cid, crc;
    PTSService *service = (PTSService*)dsuser;

    UNUSED_VAR(dsuser);

#ifdef SXM_DEBUG_PKT_METRICS
    // Update statistics
    pts_packets++;
    pts_bytes += (uint)pl;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

    sxm_bitbuff_setup(&apkt, buff, (uint)(pl - CRC_BYTELEN));
    pkt = &apkt;

    NEXT(pvn, 4);

    NEXT(cid, 4);

    if (pvn != PTS_PVN) {
        ERROR_PKT_EXT("SXM-1315313",
            "Unsupported PVN (%u != %u)", pvn, PTS_PVN);
        return;
    }

    if (sxm_crc32_check(buff, (uint)pl, &crc) == 0)
    {
        WARN_PKT_EXT("SXM-1315348",
            "CRC check failed. AU CRC: 0x%X", crc);
        return;
    }

    switch (cid)
    {
    case PTS_CARID_PD:
        sxm_pts_complete_pd_au(pkt, service);
        break;
    case PTS_CARID_PU:
        sxm_pts_complete_pu_au(pkt, service);
        break;
    default:
        ERROR_PKT_EXT("SXM-1394760",
            "Unsupported CARID: %u", cid);
        break;
    }

    SXM_PTS_LOG_AU_PACKET(cid, pl);
}

static void map_sections(PTSService *service)
{
    if (service->cycle_use) {
        uint i, write_map_size;

        service->references_pu = (PTSProductUpdateReference *)
                                    sxm_cfile_base_section(service->cycles.croot_pu,
                                                           PTS_PRODUCT_REFERENCE_SECTION);

        service->references_pu_n = (PTSProductUpdateReference *)
                                    sxm_cfile_base_section(service->cycles.croot_pu_n,
                                                          PTS_PRODUCT_REFERENCE_SECTION);

        service->references_pd = (PTSProductDescriptionReference*)
                                    sxm_cfile_base_section(service->cycles.croot_pd,
                                                           PTS_PRODUCT_REFERENCE_SECTION);

        service->references_pd_n = (PTSProductDescriptionReference *)
                                    sxm_cfile_base_section(service->cycles.croot_pd_n,
                                                           PTS_PRODUCT_REFERENCE_SECTION);

        service->product_index_map = (PTSProductIndexStruct *)
                                        sxm_cfile_base_section(service->cycles.croot_base,
                                                               PTS_PRODUCT_INDEX_SECTION);

        service->data_buffer_pu.buffer = (SXMFraggedBuffer*)
                                            sxm_cfile_base_section(service->cycles.croot_pu,
                                                                   PTS_DATA_BUFFER_START_SECTION);
        sxm_fragged_buffer_load_in(service->data_buffer_pu.buffer);
        service->data_buffer_pu.stat.size = (service->data_buffer_pu.buffer->block_count + 7) / 8;

        if (service->data_buffer_pu.stat.block_change != NULL) {
            sxe_free(service->data_buffer_pu.stat.block_change);
        }

        service->data_buffer_pu.stat.block_change =
                    sxe_calloc(service->data_buffer_pu.stat.size, sizeof(byte));

        service->data_buffer_pu_n.buffer = (SXMFraggedBuffer*)
                                            sxm_cfile_base_section(service->cycles.croot_pu_n,
                                                                   PTS_DATA_BUFFER_START_SECTION);
        sxm_fragged_buffer_load_in(service->data_buffer_pu_n.buffer);
        service->data_buffer_pu_n.stat.size = (service->data_buffer_pu_n.buffer->block_count + 7) / 8;

        if (service->data_buffer_pu_n.stat.block_change != NULL)
            sxe_free(service->data_buffer_pu_n.stat.block_change);

        service->data_buffer_pu_n.stat.block_change =
                sxe_calloc(service->data_buffer_pu_n.stat.size, sizeof(byte));

        service->data_buffer_pd.buffer =
                (SXMFraggedBuffer*)sxm_cfile_base_section(service->cycles.croot_pd,
                                                          PTS_DATA_BUFFER_START_SECTION);
        sxm_fragged_buffer_load_in(service->data_buffer_pd.buffer);
        service->data_buffer_pd.stat.size = (service->data_buffer_pd.buffer->block_count + 7) / 8;

        if (service->data_buffer_pd.stat.block_change != NULL)
            sxe_free(service->data_buffer_pd.stat.block_change);

        service->data_buffer_pd.stat.block_change =
                sxe_calloc(service->data_buffer_pd.stat.size, sizeof(byte));

        service->data_buffer_pd_n.buffer = (SXMFraggedBuffer*)
                                            sxm_cfile_base_section(service->cycles.croot_pd_n,
                                                                   PTS_DATA_BUFFER_START_SECTION);
        sxm_fragged_buffer_load_in(service->data_buffer_pd_n.buffer);
        service->data_buffer_pd_n.stat.size = (service->data_buffer_pd_n.buffer->block_count + 7) / 8;

        if (service->data_buffer_pd_n.stat.block_change != NULL)
            sxe_free(service->data_buffer_pd_n.stat.block_change);

        service->data_buffer_pd_n.stat.block_change =
                sxe_calloc(service->data_buffer_pd_n.stat.size, sizeof(byte));

        service->cycles.write_map_size = 0;
        for (i = PTS_DATA_BUFFER_START_SECTION;
             i < (uint)(ARRAY_SIZE((service->cycles.croot_pd)->sections)); i++) {
            service->cycles.write_map_size += service->cycles.croot_pd->sections[i].length;
        }
        write_map_size = 0;
        for (i = PTS_DATA_BUFFER_START_SECTION;
             i < (uint)(ARRAY_SIZE((service->cycles.croot_pd_n)->sections)); i++) {
            write_map_size += service->cycles.croot_pd_n->sections[i].length;
        }
        service->cycles.write_map_size = MAX(service->cycles.write_map_size, write_map_size);
        write_map_size = 0;
        for (i = PTS_DATA_BUFFER_START_SECTION;
             i < (uint)(ARRAY_SIZE((service->cycles.croot_pu)->sections)); i++) {
            write_map_size += service->cycles.croot_pu->sections[i].length;
        }
        service->cycles.write_map_size = MAX(service->cycles.write_map_size, write_map_size);
        write_map_size = 0;
        for (i = PTS_DATA_BUFFER_START_SECTION;
             i < (uint)(ARRAY_SIZE((service->cycles.croot_pu_n)->sections)); i++) {
            write_map_size += service->cycles.croot_pu_n->sections[i].length;
        }
        service->cycles.write_map_size = MAX(service->cycles.write_map_size, write_map_size);
        service->cycles.write_map_size = (service->cycles.write_map_size + 31) / 32;
        if (service->cycles.write_map != NULL) {
            sxe_free(service->cycles.write_map);
        }
        service->cycles.write_map = sxe_calloc(service->cycles.write_map_size, sizeof(uint));
    }
    else {
        service->references_pu = (PTSProductUpdateReference *)service->buffers.data_pu;
        service->references_pu_n = (PTSProductUpdateReference *)service->buffers.data_pu_n;
        service->references_pd = (PTSProductDescriptionReference*)service->buffers.data_pd;
        service->references_pd_n = (PTSProductDescriptionReference *)service->buffers.data_pd_n;

        service->data_buffer_pu.buffer =
            (SXMFraggedBuffer*)(service->buffers.data_pu +
                                sizeof(PTSProductUpdateReference) * service->description->pts_max_product_count);
        sxm_fragged_buffer_load_in(service->data_buffer_pu.buffer);
        service->data_buffer_pu.stat.block_change = NULL;

        service->data_buffer_pu_n.buffer =
            (SXMFraggedBuffer*)(service->buffers.data_pu_n +
                                sizeof(PTSProductUpdateReference) * service->description->pts_max_product_count);
        sxm_fragged_buffer_load_in(service->data_buffer_pu_n.buffer);
        service->data_buffer_pu_n.stat.block_change = NULL;

        service->data_buffer_pd.buffer =
            (SXMFraggedBuffer*)(service->buffers.data_pd +
                                sizeof(PTSProductDescriptionReference) * service->description->pts_max_product_count);
        sxm_fragged_buffer_load_in(service->data_buffer_pd.buffer);
        service->data_buffer_pd.stat.block_change = NULL;

        service->data_buffer_pd_n.buffer =
            (SXMFraggedBuffer*)(service->buffers.data_pd_n +
                                sizeof(PTSProductDescriptionReference) * service->description->pts_max_product_count);
        sxm_fragged_buffer_load_in(service->data_buffer_pd_n.buffer);
        service->data_buffer_pd_n.stat.block_change = NULL;

        service->product_index_map = (PTSProductIndexStruct *)service->buffers.data_base;
    }
}

static void reset_sections(PTSService *service,
                           SXMCFileRootBlock *croot,
                           size_t cfile_size,
                           size_t ref_sec_size,
                           UINT32 carousel_size)
{
    if (service->cycle_use) {
        byte section = PTS_DATA_BUFFER_START_SECTION;
        uint size;
        uint sec_size;
        memset(croot, 0, (size_t)(cfile_size * sizeof(SXMSector)));
        sxm_cfile_set_format(croot,
                             service->description->pts_cfile_format,
                             service->description->pts_cfile_schema_version);
        sxm_cfile_add_section(croot, PTS_PRODUCT_REFERENCE_SECTION, (uint)ref_sec_size);
        memset(sxm_cfile_base_section(croot, PTS_PRODUCT_REFERENCE_SECTION),
               0xFF, ref_sec_size * sizeof(SXMSector));
        size = (uint)cfile_size - CSIZE(SXMCFileRootBlock, 1) - (uint)ref_sec_size;
        sec_size = MIN(size, (ushort)((ushort)-1 - (ushort)ref_sec_size - 1));
        while (size > 0) {
            sxm_cfile_add_section(croot, section, sec_size);
            size -= sec_size;
            section++;
            sec_size = MIN(size, (ushort)-1);
        }
        sxm_fragged_buffer_init(sxm_cfile_base_section(croot, PTS_DATA_BUFFER_START_SECTION),
                                (UINT32)(carousel_size * PTS_CAROUSEL_SIZE_KOEF), 1024, IN_BUFFER_INIT);
    }
}

static int pts_cfile_init(PTSService *service,
                          size_t cfile_size,
                          size_t first_section_size,
                          UINT32 carousel_size,
                          ptr* data,
                          SXMCFile* cycle,
                          SXMCFileRootBlock **croot) {
    int rc;
    int ok = 1;
    UINT32 block_count = CSIZE(byte, cfile_size);
    //sxm_cfile_alloc_and_load return the number of bytes read, if it succeeds
    rc = sxm_cfile_alloc_and_load(cycle, cfile_size, data);

    if (*data == NULL)
    {
        return SXM_E_NOMEM;
    }

    *croot = (SXMCFileRootBlock *)(void*)*data;

    //  if the save failed we can't rely on any products, scrap the whole file
    if (rc == (int)block_count)
    {
        uint schema;
        rc = sxm_cfile_check_format(*croot, service->description->pts_cfile_format, &schema);
        if ((rc == SXM_E_OK) && (service->description->pts_cfile_schema_version == schema))
        {
            rc = (sxm_cfile_validate(*croot) != SXM_CFILE_FULLY_VALID) ? 0 : (int)block_count;
        }
        else
        {
            rc = 0;
        }
    }

    if (rc != (int)block_count)
    {
        ok = 0;
        reset_sections(service, *croot, block_count, first_section_size, carousel_size);
    }

    // Commit here if not OK so we have a good starting point
    if (!ok)
    {
        sxm_cfile_secure_all(cycle, *croot, NULL);
    }
    return SXM_E_OK;
}

/*******************************************************************************
*
* Function    :  sxm_pts_cfile_start
*
* Description :  Validate and open data files related to the data service
*
* Parameters  :
*          1  :  service = description of pts service including pointers to
*             :  cfile file handle
*
* Returns     :  SXM_E_OK = success
*             :  SXM_E_NOMEM = memory allocation failed
*             :  SXM_E_PIPE = files system error
*
* Note        :
*
********************************************************************************/
static int sxm_pts_cfile_start(PTSService *service)
{
    if (service->cycle_use) {
        int rc;
        size_t base_size;
        UINT32 block_count;
        BOOL ok = TRUE;
        char name[SXE_FILE_PATH_MAX_SIZE];

        size_t cfile_pu_size = (size_t)(sizeof(SXMCFileRootBlock) +
                               sizeof(PTSProductUpdateReference) * service->description->pts_max_product_count +
                               (size_t)(service->description->pts_pu_carousel_size * PTS_CAROUSEL_SIZE_KOEF));

        size_t cfile_pd_size = (size_t)(sizeof(SXMCFileRootBlock) +
                               sizeof(PTSProductDescriptionReference) * service->description->pts_max_product_count +
                               (size_t)(service->description->pts_pd_carousel_size * PTS_CAROUSEL_SIZE_KOEF));

        sxm_sprintf(name, "%s_pu", service->description->pts_cfile_name);
        service->cycles.cycle_pu = sxm_cfile_open(service->description->pts_service_name, name);
        if (service->cycles.cycle_pu == NULL)
        {
            PLOG_DBF("Failed to open cycle file '%s/%s'",
                     service->description->pts_service_name, name);
            return SXM_E_PIPE;
        }
        pts_cfile_init(service, cfile_pu_size,
                       CSIZE(PTSProductUpdateReference,
                             service->description->pts_max_product_count),
                       service->description->pts_pu_carousel_size,
                       (ptr*)&service->buffers.data_pu,
                       service->cycles.cycle_pu,
                       &service->cycles.croot_pu);

        sxm_sprintf(name, "%s_pu_n", service->description->pts_cfile_name);
        service->cycles.cycle_pu_n = sxm_cfile_open(service->description->pts_service_name, name);
        if (service->cycles.cycle_pu_n == NULL)
        {
            sxm_cfile_close(service->cycles.cycle_pu, NULL);
            service->cycles.cycle_pu = NULL;
            PLOG_DBF("Failed to open cycle file '%s/%s'",
                     service->description->pts_service_name, name);
            return SXM_E_PIPE;
        }
        pts_cfile_init(service, cfile_pu_size,
                       CSIZE(PTSProductUpdateReference,
                             service->description->pts_max_product_count),
                       service->description->pts_pu_carousel_size,
                       (ptr*)&service->buffers.data_pu_n,
                       service->cycles.cycle_pu_n,
                       &service->cycles.croot_pu_n);

        sxm_sprintf(name, "%s_pd", service->description->pts_cfile_name);
        service->cycles.cycle_pd = sxm_cfile_open(service->description->pts_service_name, name);
        if (service->cycles.cycle_pd == NULL)
        {
            sxm_cfile_close(service->cycles.cycle_pu, NULL);
            sxm_cfile_close(service->cycles.cycle_pu_n, NULL);
            service->cycles.cycle_pu = NULL;
            service->cycles.cycle_pu_n = NULL;
            PLOG_DBF("Failed to open cycle file '%s/%s'",
                     service->description->pts_service_name, name);
            return SXM_E_PIPE;
        }
        pts_cfile_init(service, cfile_pd_size,
                       CSIZE(PTSProductDescriptionReference,
                             service->description->pts_max_product_count),
                       service->description->pts_pd_carousel_size,
                       (ptr*)&service->buffers.data_pd,
                       service->cycles.cycle_pd,
                       &service->cycles.croot_pd);

        sxm_sprintf(name, "%s_pd_n", service->description->pts_cfile_name);
        service->cycles.cycle_pd_n = sxm_cfile_open(service->description->pts_service_name, name);
        if (service->cycles.cycle_pd_n == NULL)
        {
            sxm_cfile_close(service->cycles.cycle_pu, NULL);
            sxm_cfile_close(service->cycles.cycle_pu_n, NULL);
            sxm_cfile_close(service->cycles.cycle_pd, NULL);
            service->cycles.cycle_pu = NULL;
            service->cycles.cycle_pu_n = NULL;
            service->cycles.cycle_pd = NULL;
            PLOG_DBF("Failed to open cycle file '%s/%s'",
                     service->description->pts_service_name, name);
            return SXM_E_PIPE;
        }
        pts_cfile_init(service, cfile_pd_size,
                       CSIZE(PTSProductDescriptionReference,
                             service->description->pts_max_product_count),
                       service->description->pts_pd_carousel_size,
                       (ptr*)&service->buffers.data_pd_n,
                       service->cycles.cycle_pd_n,
                       &service->cycles.croot_pd_n);

        sxm_sprintf(name, "%s_base", service->description->pts_cfile_name);
        service->cycles.cycle_base = sxm_cfile_open(service->description->pts_service_name, name);
        if (service->cycles.cycle_base == NULL)
        {
            sxm_cfile_close(service->cycles.cycle_pu, NULL);
            sxm_cfile_close(service->cycles.cycle_pu_n, NULL);
            sxm_cfile_close(service->cycles.cycle_pd, NULL);
            sxm_cfile_close(service->cycles.cycle_pd_n, NULL);
            service->cycles.cycle_pu = NULL;
            service->cycles.cycle_pu_n = NULL;
            service->cycles.cycle_pd = NULL;
            service->cycles.cycle_pd_n = NULL;
            PLOG_DBF("Failed to open cycle file '%s/%s'",
                     service->description->pts_service_name, name);
            return SXM_E_PIPE;
        }

        base_size = (size_t)(sizeof(PTSProductIndexStruct) + sizeof(SXMCFileRootBlock));
        block_count = CSIZE(byte, base_size);
        rc = sxm_cfile_alloc_and_load(service->cycles.cycle_base, base_size,
                                      (ptr*)&service->buffers.data_base);

        if (service->buffers.data_base == NULL)
        {
            sxm_cfile_close(service->cycles.cycle_pu, NULL);
            sxm_cfile_close(service->cycles.cycle_pu_n, NULL);
            sxm_cfile_close(service->cycles.cycle_pd, NULL);
            sxm_cfile_close(service->cycles.cycle_pd_n, NULL);
            sxm_cfile_close(service->cycles.cycle_base, NULL);
            service->cycles.cycle_pu = NULL;
            service->cycles.cycle_pu_n = NULL;
            service->cycles.cycle_pd = NULL;
            service->cycles.cycle_pd_n = NULL;
            service->cycles.cycle_base = NULL;
            PLOG_DBF("Failed to load cycle file");
            return SXM_E_PIPE;
        }

        service->cycles.croot_base = (SXMCFileRootBlock *)(void*)service->buffers.data_base;
        // if the save failed we can't rely on any products, scrap the whole file
        if (rc == (int)block_count)
        {
            uint schema;
            rc = sxm_cfile_check_format(service->cycles.croot_base,
                                        service->description->pts_cfile_format,
                                        &schema);
            if ((rc == SXM_E_OK) && (service->description->pts_cfile_schema_version == schema))
            {
                rc = (sxm_cfile_validate(service->cycles.croot_base) != SXM_CFILE_FULLY_VALID) ? 0 : (int)block_count;
            }
            else
            {
                rc = 0;
            }
        }

        if (rc != (int)block_count)
        {
            ok = FALSE;
            memset(service->cycles.croot_base, 0, (size_t)(block_count * sizeof(SXMSector)));
            sxm_cfile_set_format(service->cycles.croot_base,
                                 service->description->pts_cfile_format,
                                 service->description->pts_cfile_schema_version);
            sxm_cfile_add_section(service->cycles.croot_base,
                                  PTS_PRODUCT_INDEX_SECTION,
                                  (uint)CSIZE(PTSProductIndexStruct, 1));
        }

        // Commit here if not OK so we have a good starting point
        if (!ok)
        {
            sxm_cfile_secure_all(service->cycles.cycle_base, service->cycles.croot_base, NULL);
        }
    }
    else {
        size_t buffer_pd_size = (size_t)(sizeof(PTSProductDescriptionReference) * service->description->pts_max_product_count +
                                (size_t)(service->description->pts_pd_carousel_size * PTS_CAROUSEL_SIZE_KOEF));

        size_t buffer_pu_size = (size_t)(sizeof(PTSProductUpdateReference) * service->description->pts_max_product_count +
                                (size_t)(service->description->pts_pu_carousel_size * PTS_CAROUSEL_SIZE_KOEF));

        service->buffers.data_pd = (byte*)sxe_malloc(buffer_pd_size);
        if (service->buffers.data_pd == NULL) {
            PLOG_PAL("Failed allocate memory for carousel");
            return SXM_E_NOMEM;
        }
        service->buffers.data_pd_size = (UINT32)buffer_pd_size;
        memset(service->buffers.data_pd, 0xFF, service->buffers.data_pd_size);
        sxm_fragged_buffer_init(service->buffers.data_pd +
                                    sizeof(PTSProductDescriptionReference) * service->description->pts_max_product_count,
                                (UINT32)(service->description->pts_pd_carousel_size * PTS_CAROUSEL_SIZE_KOEF),
                                1024, IN_BUFFER_INIT);

        service->buffers.data_pd_n = (byte*)sxe_malloc(buffer_pd_size);
        if (service->buffers.data_pd_n == NULL) {
            sxe_free(service->buffers.data_pd);
            PLOG_PAL("Failed allocate memory for carousel");
            return SXM_E_NOMEM;
        }
        service->buffers.data_pd_n_size = (UINT32)buffer_pd_size;
        memset(service->buffers.data_pd_n, 0xFF, service->buffers.data_pd_n_size);
        sxm_fragged_buffer_init(service->buffers.data_pd_n +
                                    sizeof(PTSProductDescriptionReference) * service->description->pts_max_product_count,
                                (UINT32)(service->description->pts_pd_carousel_size * PTS_CAROUSEL_SIZE_KOEF),
                                1024, IN_BUFFER_INIT);

        service->buffers.data_pu = (byte*)sxe_malloc(buffer_pu_size);
        if (service->buffers.data_pu == NULL) {
            sxe_free(service->buffers.data_pd);
            sxe_free(service->buffers.data_pd_n);
            PLOG_PAL("Failed allocate memory for carousel");
            return SXM_E_NOMEM;
        }
        service->buffers.data_pu_size = (UINT32)buffer_pu_size;
        memset(service->buffers.data_pu, 0xFF, service->buffers.data_pu_size);
        sxm_fragged_buffer_init(service->buffers.data_pu +
                                    sizeof(PTSProductUpdateReference) * service->description->pts_max_product_count,
                                (UINT32)(service->description->pts_pu_carousel_size * PTS_CAROUSEL_SIZE_KOEF),
                                1024, IN_BUFFER_INIT);

        service->buffers.data_pu_n = (byte*)sxe_malloc(buffer_pu_size);
        if (service->buffers.data_pu_n == NULL) {
            sxe_free(service->buffers.data_pd);
            sxe_free(service->buffers.data_pd_n);
            sxe_free(service->buffers.data_pu);
            PLOG_PAL("Failed allocate memory for carousel");
            return SXM_E_NOMEM;
        }
        service->buffers.data_pu_n_size = (UINT32)buffer_pu_size;
        memset(service->buffers.data_pu_n, 0xFF, service->buffers.data_pu_n_size);
        sxm_fragged_buffer_init(service->buffers.data_pu_n +
                                    sizeof(PTSProductUpdateReference) * service->description->pts_max_product_count,
                                (UINT32)(service->description->pts_pu_carousel_size * PTS_CAROUSEL_SIZE_KOEF),
                                1024, IN_BUFFER_INIT);

        service->buffers.data_base = (byte*)sxe_calloc(sizeof(PTSProductIndexStruct), sizeof(byte));
        if (service->buffers.data_base == NULL) {
            sxe_free(service->buffers.data_pd);
            sxe_free(service->buffers.data_pd_n);
            sxe_free(service->buffers.data_pu);
            sxe_free(service->buffers.data_pu_n);
            PLOG_PAL("Failed allocate memory for carousel");
            return SXM_E_NOMEM;
        }
    }
    map_sections(service);
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  sxm_pts_protocol_start
 *
 * Description :  Validate and open data files related to the data service
 *
 * Parameters  :  
 *          1  :  ims = pointer to information about the data service
 *
 * Returns     :  SXM_E_PIPE = file system error
 *             :  SXM_E_NOMEM = memory allocation failed
 *             :  SXM_E_OK = storage validated and opened
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_pts_protocol_start(PTSService *service)
{
    return sxm_pts_cfile_start(service);
}

/*******************************************************************************
*
* Function    :  sxm_pts_cfile_stop
*
* Description :  Closes cfile associated with pts data service.
*
* Parameters  :
*          1  :  svc = description of weather service including pointers to
*             :  cfile file handle
*          2  :  cycle = cfile pointer
           3  :  croot = cfile root struct pointer
* Returns     :  nothing
*
* Note        :  Called when data service is being turned off by application
*
********************************************************************************/
static void sxm_pts_cfile_stop(PTSService *svc,
                               SXMCFile* cycle,
                               SXMCFileRootBlock* croot,
                               PTSDataBuffer *dataBuffer)
{
    if (cycle != NULL) {
        if (croot != NULL) {
            pts_cfile_save(svc, cycle, croot, dataBuffer, NULL);
        }
        sxm_cfile_close(cycle, NULL);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_pts_protocol_stop
 *
 * Description :  Close data files related to the data service
 *
 * Parameters  :  
 *           1 : service = Specific instance of pts cervice
 *
 * Returns     :  nothing
 *
 * Note        :  
 *
 ********************************************************************************/
void sxm_pts_protocol_stop(PTSService *service)
{
    if (service->cycle_use == TRUE) {

        if (service->cycles.cycle_pu != NULL)
        {
            sxm_pts_cfile_stop(service,
                               service->cycles.cycle_pu,
                               service->cycles.croot_pu,
                               &service->data_buffer_pu);
            service->cycles.cycle_pu = NULL;
        }

        if (service->cycles.cycle_pu_n != NULL)
        {
            sxm_pts_cfile_stop(service,
                               service->cycles.cycle_pu_n,
                               service->cycles.croot_pu_n,
                               &service->data_buffer_pu_n);
            service->cycles.cycle_pu_n = NULL;
        }

        if (service->cycles.cycle_pd != NULL)
        {
            sxm_pts_cfile_stop(service,
                               service->cycles.cycle_pd,
                               service->cycles.croot_pd,
                               &service->data_buffer_pd);
            service->cycles.cycle_pd = NULL;
        }

        if (service->cycles.cycle_pd_n != NULL)
        {
            sxm_pts_cfile_stop(service,
                               service->cycles.cycle_pd_n,
                               service->cycles.croot_pd_n,
                               &service->data_buffer_pd_n);
            service->cycles.cycle_pd_n = NULL;
        }

        if (service->cycles.cycle_base != NULL)
        {
            sxm_cfile_shutdown(service->cycles.cycle_base,
                               service->cycles.croot_base);
            service->cycles.cycle_base = NULL;
        }
    }

    if (service->cycles.write_map != NULL) {
        sxe_free(service->cycles.write_map);
        service->cycles.write_map = NULL;
    }

    if (service->buffers.data_pu != NULL)
    {
        sxe_free(service->buffers.data_pu);
        service->buffers.data_pu = NULL;
    }

    if (service->data_buffer_pu.stat.block_change != NULL)
    {
        sxe_free(service->data_buffer_pu.stat.block_change);
        service->data_buffer_pu.stat.block_change = NULL;
    }

    if (service->buffers.data_pu_n != NULL)
    {
        sxe_free(service->buffers.data_pu_n);
        service->buffers.data_pu_n = NULL;
    }

    if (service->data_buffer_pu_n.stat.block_change != NULL)
    {
        sxe_free(service->data_buffer_pu_n.stat.block_change);
        service->data_buffer_pu_n.stat.block_change = NULL;
    }

    if (service->buffers.data_pd != NULL)
    {
        sxe_free(service->buffers.data_pd);
        service->buffers.data_pd = NULL;
    }

    if (service->data_buffer_pd.stat.block_change != NULL)
    {
        sxe_free(service->data_buffer_pd.stat.block_change);
        service->data_buffer_pd.stat.block_change = NULL;
    }

    if (service->buffers.data_pd_n != NULL)
    {
        sxe_free(service->buffers.data_pd_n);
        service->buffers.data_pd_n = NULL;
    }

    if (service->data_buffer_pd_n.stat.block_change != NULL)
    {
        sxe_free(service->data_buffer_pd_n.stat.block_change);
        service->data_buffer_pd_n.stat.block_change = NULL;
    }

    if (service->buffers.data_base != NULL)
    {
        sxe_free(service->buffers.data_base);
        service->buffers.data_base = NULL;
    }

    return;
}

void pts_time_convert(PTSTime time, SXMTime *sxmtime) {
    if (time != 0) {
        SXMTime_t unix_time = 1483228800U + time;
        sxm_time_decode(unix_time, sxmtime);
    }
    else {
        memset(sxmtime, 0, sizeof(SXMTime));
    }
    return;
}

/** Defines root size in sectors */
#define SXM_CFILE_ROOT_SIZE_IN_SECTORS \
    ((sizeof(SXMCFileRootBlock) + sizeof(SXMSector) - 1) / sizeof(SXMSector))

int pts_cfile_save(PTSService *svc,
                   SXMCFile* cycle,
                   SXMCFileRootBlock* croot,
                   PTSDataBuffer *dataBuffer,
                   SXMIOStat *pStat) {
    int rc = 0;
    int realRc;
    BOOL isChange = FALSE;
    SXMCFileSection *sec;

    if ((svc == NULL) || (cycle == NULL) || (croot == NULL) || (dataBuffer == NULL)) {
        return -1;
    }

    if (svc->cycle_use) {
        if (dataBuffer->stat.block_change != NULL) {
            sec = &croot->sections[PTS_PRODUCT_REFERENCE_SECTION];
            if (sec->length != 0) {
                realRc = sxm_cfile_write(cycle, sec->off, sec->length, (const SXMSector*)croot + sec->off);
                if (realRc > 0) {
                    rc = (realRc != sec->length) ? -1 : realRc;
                }
                else {
                    rc = -1;
                }
            }
            else {
                rc = -1;
            }

            if (rc > 0) {
                uint i = 0;
                uint sector_size = sizeof(SXMSector);
                uint fragment_size = dataBuffer->buffer->block_size;
                uint step = MIN(sector_size, fragment_size);
                uint data_size = dataBuffer->buffer->block_count * dataBuffer->buffer->block_size +
                                 dataBuffer->buffer->shift_to_empty_map + dataBuffer->buffer->map_size;
                uint current = 0U;
                uint fragged_header_size =
                        dataBuffer->buffer->shift_to_empty_map + dataBuffer->buffer->map_size;
                memset(svc->cycles.write_map, 0, svc->cycles.write_map_size * sizeof(uint));
                for (current = 0U; current < data_size; current += step) {
                    uint sector_i = current / sector_size;
                    if (current < fragged_header_size) {
                        BITS(svc->cycles.write_map, sector_i);
                    }
                    else {
                        uint fragment_i = (current - fragged_header_size) / fragment_size;
                        uint fragment_b = fragment_i / 8;
                        byte fragment_bit = fragment_i % 8;
                        byte fragment_mask = (byte)(0x01 << fragment_bit);
                        if (dataBuffer->stat.block_change[fragment_b] & fragment_mask) {
                            BITS(svc->cycles.write_map, sector_i);
                            isChange = TRUE;
                        }
                    }
                }
                if (isChange) {

                    for (i = 0; i < svc->cycles.write_map_size * sizeof(svc->cycles.write_map[0]) * 8; i++) {
                        if (BITP(svc->cycles.write_map, i)) {
                            uint section = i / ((ushort)(-1)) + PTS_DATA_BUFFER_START_SECTION;
                            uint sector = i % ((ushort)(-1));
                            sec = &croot->sections[section];
                            if (sec->length != 0) {
                                realRc = sxm_cfile_write(cycle, (uint)sec->off + sector, 1U,
                                                         (const SXMSector*)croot + sec->off + sector);
                                rc = (realRc != 1) ? -1 : rc + realRc;
                                if (rc < 0)
                                    break;
                            }
                        }
                    }
                }

                if (rc > 0) {
                    const SXMCFileSection * const esec = &croot->sections[ARRAY_SIZE(croot->sections)];
                    for (sec = &croot->sections[0]; sec < esec; ++sec) {
                        if (sec->length) {
                            sec->ts = sxm_cfile_time_now();
                            sec->crc = sxm_crc32_calculate((const SXMSector*)croot + sec->off,
                                                           (uint)sizeof(SXMSector) * sec->length);
                            sec->mask &= (ushort)~SXM_CFILE_MASK_CORRUPTED;
                        }
                    }
                    memset(dataBuffer->stat.block_change, 0, dataBuffer->stat.size * sizeof(byte));
                    /* Calculate CRC over the root block */
                    croot->ts = sxm_cfile_time_now();
                    croot->crc = sxm_crc32_calculate(croot, offsetof(SXMCFileRootBlock, crc));

                    /* Write root to the file */
                    realRc = sxm_cfile_write(cycle, 0U, (uint)SXM_CFILE_ROOT_SIZE_IN_SECTORS, croot);
                    if (realRc == SXM_CFILE_ROOT_SIZE_IN_SECTORS) {
                        rc = rc + (int)SXM_CFILE_ROOT_SIZE_IN_SECTORS;
                        if (pStat != NULL) {
                            pStat->sectorsWritten = (size_t)(pStat->sectorsWritten + (size_t)(rc));
                        }
                    }
                    else {
                        rc = -1;
                    }
                }
            }
        }
        else {
            rc = sxm_cfile_secure_all(cycle, croot, pStat);
        }
    }
    else {
        rc = 0;
    }
    return rc;
}

#endif /* #if SXM_USE_FISHMAP */