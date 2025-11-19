package com.kexing.sdk.model;

import java.io.Serializable;
import java.util.List;

import lombok.Data;

/**
 * 下单结果.
 *
 * @author Ze.Wang
 * @since 0.0.1
 */
@Data
public class OrderResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 快递代码
     */
    private String expressCode;

    /**
     * 订单号.
     */
    private String orderId;
    /**
     * （母）运单号.
     */
    private String expressNo;

    /**
     * 子运单号
     */
    private List<String> branchBillNo;

    /**
     * 签回单号
     */
    private String signBackNo;

    /**
     * 面单列表
     */
    private List<Label> labelList;
}
