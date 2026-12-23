package com.backfill.support;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import com.backfill.common.ApiException;
import com.backfill.common.ErrorCode;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;

public final class ApiErrors {

    private ApiErrors() {
    }

    public static void assertFailsWith(ErrorCode code, ThrowingCallable call) {
        assertThatExceptionOfType(ApiException.class).isThrownBy(call)
                .satisfies(ex -> org.assertj.core.api.Assertions.assertThat(ex.code()).isEqualTo(code));
    }
}
