package com.machine.sdk.self.exception;

import com.machine.sdk.base.exception.BusinessException;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class SelfSdkException extends BusinessException {

    /**
     * HTTP 调用的响应状态码，非 HTTP 状态异常时为空
     */
    private Integer httpStatus;

    public SelfSdkException(String code,
                            String message) {
        super(code, message);
    }

    public SelfSdkException(String code,
                            String message,
                            Throwable cause) {
        super(code, message, cause);
    }

    public SelfSdkException(String code,
                            String message,
                            Integer httpStatus) {
        super(code, message);
        this.httpStatus = httpStatus;
    }

}
