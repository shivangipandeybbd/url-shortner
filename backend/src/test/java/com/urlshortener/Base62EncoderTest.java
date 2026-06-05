package com.urlshortener;

import com.urlshortener.util.Base62Encoder;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class Base62EncoderTest {

    private final Base62Encoder encoder = new Base62Encoder();

    @Test
    void encode_producesNonEmptyString() {
        assertThat(encoder.encode(1L)).isNotBlank();
    }

    @Test
    void encode_isUrlSafe() {
        for (long i = 1; i <= 1000; i++) {
            String code = encoder.encode(i);
            assertThat(code).matches("[0-9a-zA-Z]+");
        }
    }

    @Test
    void encode_decode_roundTrip() {
        long original = 123456L;
        String code = encoder.encode(original);
        assertThat(encoder.decode(code)).isEqualTo(original);
    }

    @Test
    void differentIds_produceDifferentCodes() {
        assertThat(encoder.encode(1L)).isNotEqualTo(encoder.encode(2L));
    }
}
