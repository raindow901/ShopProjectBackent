package com.test.vo;

import lombok.Data;

import java.util.List;
@Data
public class PageVO {
    private List<SellerProductVO> content;
    private Long total;
    private Long size;
}
