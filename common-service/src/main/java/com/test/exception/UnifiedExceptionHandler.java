package com.test.exception;

import com.test.util.ResultVOUtil;
import com.test.vo.ResultVO;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class UnifiedExceptionHandler {
    @ExceptionHandler(value = Exception.class)
    public ResultVO handlerException(Exception e){
        log.info("服务器内部异常，{}",e.getMessage());
        ResultVO resultVO = ResultVOUtil.fail(e.getMessage());
        return resultVO;
    }
}
