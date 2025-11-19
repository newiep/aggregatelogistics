package com.kexing.sdk.model;

import java.io.Serializable;

import com.kexing.sdk.enums.ExpressEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 下单参数.
 *
 * @author Ze.Wang
 * @since 0.0.1
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CreateOrderParam extends BaseParam implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 打印类型, NON:只下单不打印 FILE：生成文件链接 HTML：
     */
    private String printType = "NON";

    /**
     * 物品信息.
     */
    private CargoDetail cargoDetail;

    /**
     * 发件人信息.
     */
    private ContactInfo sendContactInfo;

    /**
     * 收件人信息.
     */
    private ContactInfo receiptContactInfo;

    /**
     * 业务订单号.
     */
    private String orderId;

    /**
     * 拖寄物类型描述
     */
    private String cargo = "";

    /**
     * 包裹总数量，一个包裹对应一个运单号
     */
    private Integer count = 1;

    /**
     * 付款方式，支持以下值： 1:寄方付 2:收方付 3:第三方付
     */
    private Integer payMethod = 1;

    /**
     * 是否需要回单
     */
    private Integer needBack = 0;

    /**
     * 签回单类型，1: file  2: photo
     */
    private Integer backFileType;
}
