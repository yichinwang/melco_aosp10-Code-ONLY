package com.sxm.sxedl;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.InputStream;
import java.io.IOException;

public class BinarySerializer extends StdSerializer<Binary> {

    // required by jackson
    public BinarySerializer() {
        this(null);
    }

    public BinarySerializer(Class<Binary> t) {
        super(t);
    }

    @Override
    public void serialize(
            Binary value, JsonGenerator jgen, SerializerProvider provider)
            throws IOException, JsonProcessingException {


        // pick a number dividable by 3
        final int INPUT_SIZE = 3 * 4 * 100;
        // output string is 4/3 times bigger
        final int OUTPUT_SIZE = (INPUT_SIZE / 3 + 1) * 4;

        // temporary buffers
        byte input[] = new byte[INPUT_SIZE];
        byte output[] = new byte[OUTPUT_SIZE];

        // calculate required capacity
        int binarySize = (int)value.getSize();
        if (binarySize < 0) {
            binarySize = value.getInputStream().available();
        }
        if (binarySize <= 0) {
            binarySize = INPUT_SIZE;
        }

        // resulting string
        StringBuilder b64String = new StringBuilder((binarySize / 3 + 1) * 4);

        // One long string builder.
        Base64.Encoder encoder = new Base64.Encoder(Base64.NO_WRAP, output);
        InputStream is = value.getInputStream();

        // read until EOF
        int chunkSize;
        while ((chunkSize = is.read(input)) >= 0) {
            // add chunk
            encoder.process(input, 0, chunkSize, false );
            b64String.append(new String( encoder.output, 0, encoder.op, "US-ASCII"));
        }

        // add tails and padding
        encoder.process(input, 0, 0, true);
        b64String.append(new String( encoder.output, 0, encoder.op, "US-ASCII"));

        // send resulting string
        jgen.writeString(b64String.toString());
    }
}
