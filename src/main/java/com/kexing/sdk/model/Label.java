package com.kexing.sdk.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;


/**
 * 面单信息
 *
 * @author Ze.Wang
 * @since 0.0.1
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Label {

    /**
     * url，面单文件下载 url
     */
    private String url;

    /**
     * 下载面单文件需要的 token
     */
    private String token;
}
