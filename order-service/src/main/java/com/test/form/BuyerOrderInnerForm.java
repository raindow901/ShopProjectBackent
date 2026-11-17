package com.test.form;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BuyerOrderInnerForm {
    private Integer productId;
    private Integer productQuantity;
}
