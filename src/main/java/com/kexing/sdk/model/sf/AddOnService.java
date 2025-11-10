package com.kexing.sdk.model.sf;

import lombok.Data;

/**
 * 增值服务项
 *
 * @author newiep
 * @since 0.0.1
 * @link https://open.sf-express.com/developSupport/734349?activeIndex=313317
 */
@Data
public class AddOnService {
    /**
     * 增值服务 service code
     */
    private String name;

    /**
     * 对应 name 值
     */
    private String value;

    /**
     * 拓展值字段1
     */
    private String value1;

    /**
     * 拓展值字段2
     */
    private String value2;

}
