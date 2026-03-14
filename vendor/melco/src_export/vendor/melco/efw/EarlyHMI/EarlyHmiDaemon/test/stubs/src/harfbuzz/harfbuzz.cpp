/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockHarfbuzz.h"
#include <freetype.h>

using ::com::mitsubishielectric::ahu::earlyhmi::test::MockHarfbuzz;

MockHarfbuzz* hbMock;

void ::com::mitsubishielectric::ahu::earlyhmi::test::SetGlobalMockHarfbuzz(MockHarfbuzz* mock)
{
    hbMock = mock;
}

hb_buffer_t* hb_buffer_create() { return hbMock->hb_buffer_create(); }

void hb_buffer_add_utf8(hb_buffer_t* buffer,
                        const char* text,
                        int text_length,
                        unsigned int item_offset,
                        int item_length)
{
    hbMock->hb_buffer_add_utf8(buffer, text, text_length, item_offset, item_length);
}

void hb_buffer_guess_segment_properties(hb_buffer_t* buffer)
{
    hbMock->hb_buffer_guess_segment_properties(buffer);
}

void hb_shape(hb_font_t* font,
              hb_buffer_t* buffer,
              const hb_feature_t* features,
              unsigned int num_features)
{
    hbMock->hb_shape(font, buffer, features, num_features);
}

hb_glyph_info_t* hb_buffer_get_glyph_infos(hb_buffer_t* buffer, unsigned int* length)
{
    return hbMock->hb_buffer_get_glyph_infos(buffer, length);
}

hb_glyph_position_t* hb_buffer_get_glyph_positions(hb_buffer_t* buffer, unsigned int* length)
{
    return hbMock->hb_buffer_get_glyph_positions(buffer, length);
}

void hb_buffer_destroy(hb_buffer_t* buffer) { hbMock->hb_buffer_destroy(buffer); }

hb_font_t* hb_ft_font_create_referenced(FT_Face ft_face)
{
    return hbMock->hb_ft_font_create_referenced(ft_face);
}

void hb_font_destroy(hb_font_t* font) { hbMock->hb_font_destroy(font); }
