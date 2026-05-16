package com.homelyhaat.aiassist.util;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public final class UtcTime {

    private UtcTime() {
    }

    public static OffsetDateTime now() {
        return OffsetDateTime.now(ZoneOffset.UTC);
    }
}
