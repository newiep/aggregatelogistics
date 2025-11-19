package com.kexing.sdk.model.sf;

import lombok.Data;

import java.util.List;

/**
 * 面单文件对象
 *
 * @author Ze.Wang
 * @since 0.0.1
 */
@Data
public class PrintFile {

    private String url;

    private String token;

    private String waybillNo;

    private Integer seqNo;

    private String areaNo;

    private Integer pageNo;

    private String pageCount;

}
