package com.kexing.sdk.model.sf;

import lombok.Data;

import java.util.List;

/**
 * 面单打印结果返回
 *
 * @author Ze.Wang
 * @since 0.0.1
 */
@Data
public class Obj {
    /**
     * 面单列表
     */
    private List<PrintFile> files;

    private String clientCode;

    private String templateCode;

    private String fileType;

}
