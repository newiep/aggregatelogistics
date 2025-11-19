package com.kexing.sdk.model.sf;

import lombok.Data;

/**
 * 扩展字段
 *
 * <p>配置获取:<em><a href="https://open.sf-express.com/Api/ApiDetails?level3=393&amp;interName=%E4%B8%8B%E8%AE%A2%E5%8D%95%E6%8E%A5%E5%8F%A3-EXP_RECE_CREATE_ORDER">下订单接口</a></em>
 *
 * @author newiep
 * @since 0.0.1
 */
@Data
public class ExtraInfo {
    /**
     * 扩展字段说明
     */
    private String attrName;

    /**
     * 扩展字段值
     */
    private String attrVal;
}
