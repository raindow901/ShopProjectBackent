package com.test.util;

import com.test.vo.ResultVO;

public class ResultVOUtil {
    public static ResultVO success(Object data){
        ResultVO resultVO = new ResultVO();
        resultVO.setCode(0);
        resultVO.setMsg("成功了喵");
        resultVO.setData(data);
        return resultVO;
    }
    public static ResultVO fail(String message){
        ResultVO resultVO = new ResultVO();
        resultVO.setCode(-1);
        resultVO.setMsg(message);
        resultVO.setData(null);
        return resultVO;
    }
}
