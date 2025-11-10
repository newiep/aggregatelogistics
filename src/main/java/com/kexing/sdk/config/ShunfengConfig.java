package com.kexing.sdk.config;

import com.kexing.sdk.model.sf.AddOnService;
import com.kexing.sdk.model.sf.ExtraInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 顺丰快递配置.
 *
 * <p>API配置,包含[partnerId,checkWord,isProduct标识测试与生产环境<br>
 * 配置获取:<em><a href="http://qiao.sf-express.com/">顺丰开放平台</a></em>
 *
 * @author Ze.Wang
 * @since 0.0.1
 */
@Data
@NoArgsConstructor
public class ShunfengConfig {

    private String partnerId;

    private String checkWord;

    private int isProduct = 1;

    /**
     * 付款方式，支持以下值： 1:寄方付 2:收方付 3:第三方付
     */
    private Integer payMethod = 1;

    /**
     * 月结卡号，月结支付时传值，现结不需传值
     */
    private String monthlyCard;

    /**
     * 快件产品类别, 255: 顺丰卡航
     */
    private Integer expressType = 255;

    /**
     * 面单打印模板
     */
    private String templateCode;

    /**
     * 版本号，固定值
     */
    private String printVersion = "2.0";

    /**
     * true:同步 false：异步，默认同步
     */
    private Boolean sync = true;

    /**
     * 增值服务
     */
    private List<AddOnService> serviceList = new ArrayList<>();

    /**
     * 拓展属性
     */
    private List<ExtraInfo> extraList = new ArrayList<>();

    @Builder
    public ShunfengConfig(String partnerId, String checkWord, int isProduct) {
        this.partnerId = partnerId;
        this.checkWord = checkWord;
        this.isProduct = isProduct;
    }

    /**
     * 增加增值服务
     */
    public boolean addAddOnService(AddOnService serviceItem) {
        return this.serviceList.add(serviceItem);
    }

    /**
     * 增加拓展属性
     */
    public boolean addExtraInfo(ExtraInfo extraInfo) {
        return this.extraList.add(extraInfo);
    }
}
