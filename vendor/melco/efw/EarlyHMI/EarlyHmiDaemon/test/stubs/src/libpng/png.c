#include "png.h"

png_structp png_create_read_struct(png_const_charp user_png_ver,
                                   png_voidp error_ptr,
                                   png_error_ptr error_fn,
                                   png_error_ptr warn_fn)
{
    return png_structp_mock;
}

png_infop png_create_info_struct(png_const_structrp png_ptr) { return png_infop_mock; }

jmp_buf* png_set_longjmp_fn(png_structrp png_ptr, png_longjmp_ptr longjmp_fn, size_t jmp_buf_size)
{
    jmp_buf_mock = &png_ptr->mock_jb;
    return jmp_buf_mock;
}

void png_set_alpha_mode(png_structrp png_str, int mode, double output_gamma)
{
    if (longjmp_mode) {
        longjmp(*jmp_buf_mock, longjmp_mode);
    }
}

void png_init_io(png_structrp png_ptr, png_FILE_p fp)
{
    if (failed_read_mode) {
        freopen("test", "test", fp);
        failed_read_mode = 0;
    }
}

void png_read_info(png_structrp png_ptr, png_inforp info_ptr) {}
void png_read_image(png_structrp png_ptr, png_bytepp image) {}

png_uint_32 png_get_image_width(png_const_structrp png_ptr, png_const_inforp info_ptr)
{
    return image_width_mock;
}

png_uint_32 png_get_image_height(png_const_structrp png_ptr, png_const_inforp info_ptr)
{
    return image_height_mock;
}

png_byte png_get_color_type(png_const_structrp png_ptr, png_const_inforp info_ptr)
{
    return color_type_mock;
}

png_byte png_get_bit_depth(png_const_structrp png_ptr, png_const_inforp info_ptr)
{
    return bit_depth_mock;
}

void png_set_strip_16(png_structrp png_ptr) {}

void png_set_palette_to_rgb(png_structrp png_ptr) {}
void png_set_expand_gray_1_2_4_to_8(png_structrp png_ptr) {}
void png_set_tRNS_to_alpha(png_structrp png_ptr) {}

png_uint_32 png_get_valid(png_const_structrp png_ptr, png_const_inforp info_ptr, png_uint_32 flag)
{
    return valid_mock;
}

void png_set_filler(png_structrp png_ptr, png_uint_32 filler, int flags) {}

void png_set_gray_to_rgb(png_structrp png_ptr) {}

void png_read_update_info(png_structrp png_ptr, png_inforp info_ptr) {}

void png_destroy_read_struct(png_structpp png_ptr_ptr,
                             png_infopp info_ptr_ptr,
                             png_infopp end_info_ptr_ptr)
{
}

// Mocks

void __png_mock_reset()
{
    png_structp_mock = NULL;
    png_infop_mock = NULL;
    // jmp_buf_mock = NULL;
    image_width_mock = 0;
    image_height_mock = 0;
    color_type_mock = 0;
    bit_depth_mock = 0;
    valid_mock = 0;
    longjmp_mode = 0;
    failed_read_mode = 0;
}

void __png_structp_mock_set(png_structp val) { png_structp_mock = val; }
void __png_infop_mock_set(png_infop val) { png_infop_mock = val; }
// void __png_jmp_buf_mock_set(jmp_buf* val) { jmp_buf_mock = val; }
void __png_image_width_mock_set(png_uint_32 val) { image_width_mock = val; }
void __png_image_height_mock_set(png_uint_32 val) { image_height_mock = val; }
void __png_color_type_mock_set(png_byte val) { color_type_mock = val; }
void __png_bit_depth_mock_set(png_byte val) { bit_depth_mock = val; }
void __png_valid_mock_set(png_uint_32 val) { valid_mock = val; }
void __png_longjmp_mode_set(png_uint_32 val) { longjmp_mode = val; }
void __png_failed_read_mode_set(png_uint_32 val) { failed_read_mode = val; }
