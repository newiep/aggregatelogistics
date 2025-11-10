package com.kexing.sdk.model.sf;

import lombok.Data;

/**
 * 面单打印
 *
 * @author Ze.Wang
 * @since 0.0.1
 */
@Data
public class Document {
    /**
     * 主运单号
     */
    private String masterWaybillNo;

    /**
     * 子运单号
     */
    private String branchWaybillNo;

    /**
     * 序号
     */
    private Integer seq = 1;

    /**
     * 总数
     */
    private Integer sum;
}
