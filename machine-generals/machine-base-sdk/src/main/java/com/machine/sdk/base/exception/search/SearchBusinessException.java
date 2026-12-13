package com.machine.sdk.base.exception.search;

import com.machine.sdk.base.exception.BusinessException;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class SearchBusinessException extends BusinessException {

    public SearchBusinessException(String code,
                                   String message) {
        super(code, message);
    }

    public SearchBusinessException(String code,
                                   String message,
                                   Throwable cause) {
        super(code, message, cause);
    }

}
