package com.kexing.sdk.model.jd.route;

import lombok.Data;
import com.kexing.sdk.constant.JingdongScanType;
import com.kexing.sdk.enums.ExpressStateEnum;
import com.kexing.sdk.model.ExpressData;
import com.kexing.sdk.utils.DateUtils;

/**
 * 极兔路由轨迹信息.
 *
 * @author Ze.Wang
 * @since 0.0.8
 */
@Data
public class JingdongRouteItem extends ExpressData {
    //    public void setScanNetworkCity(String scanNetworkCity) {
    //        super.setAreaName(scanNetworkCity);
    //    }

    /**
     * 运单号.
     */
    private String waybillCode;

    public void setOperationTime(String operationTime) {
        super.setTime(DateUtils.strToTimestamp(operationTime));
        super.setFtime(operationTime);
    }

    public void setOperationRemark(String operationRemark) {
        super.setContext(operationRemark);
    }

    /**
     * 处理路由状态.
     *
     * @param category 路由状态
     */
    public void setCategory(Integer category) {
        // 收件
        if (category.equals(JingdongScanType.COLLECTED)
            || category.equals(JingdongScanType.COLLECTING)
            || category.equals(JingdongScanType.ORDER)) {
            super.setStatus(ExpressStateEnum.COLLECTED.getValue());
            return;
        }

        if (category.equals(JingdongScanType.REJECTED)
            || category.equals(JingdongScanType.REFUND)) {
            super.setStatus(ExpressStateEnum.BACK.getValue());
            return;
        }

        if (category.equals(JingdongScanType.DELIVERING)) {
            super.setStatus(ExpressStateEnum.DELIVERING.getValue());
            return;
        }
        // 已签收
        if (category.equals(JingdongScanType.SIGNED)) {
            super.setStatus(ExpressStateEnum.SIGNED.getValue());
            return;
        }

        // 疑难
        if (category.equals(JingdongScanType.CANCELLED)) {
            super.setStatus(ExpressStateEnum.EXCEPTION.getValue());
            return;
        }

        super.setStatus(ExpressStateEnum.TRANSITING.getValue());
    }
    
}
