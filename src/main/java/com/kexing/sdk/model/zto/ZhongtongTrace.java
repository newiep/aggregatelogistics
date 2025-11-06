package com.kexing.sdk.model.zto;

import lombok.ToString;
import com.kexing.sdk.constant.ZhongtongScanType;
import com.kexing.sdk.enums.ExpressStateEnum;
import com.kexing.sdk.model.ExpressData;
import com.kexing.sdk.utils.DateUtils;

/**
 * 路由信息.
 *
 * @author Ze.Wang
 * @since 1.0.0
 */
@ToString
public class ZhongtongTrace extends ExpressData {
    private static final long serialVersionUID = 1L;

    public void setScanCity(ZhongtongScanSite scanSite) {
        super.setAreaName(scanSite.getName());
    }

    public void setScanDate(Long scanDate) {
        super.setTime(DateUtils.millisToSeconds(scanDate));
        super.setFtime(DateUtils.millLongToDateStr(scanDate));
    }

    public void setDesc(String desc) {
        super.setContext(desc);
    }

    /**
     * 处理路由状态.
     *
     * @param scanType 路由状态
     */
    public void setScanType(String scanType) {
        // 收件
        if (scanType.equals(ZhongtongScanType.COLLECTED)) {
            super.setStatus(ExpressStateEnum.COLLECTED.getValue());
            return;
        }
        // 已签收
        if (scanType.equals(ZhongtongScanType.SIGNED)
            || scanType.equals(ZhongtongScanType.THIRD_PARTY_SIGNED)
            || scanType.equals(ZhongtongScanType.CLIENT_SIGNED)) {
            super.setStatus(ExpressStateEnum.SIGNED.getValue());
            return;
        }
        // 正在派送途中
        if (scanType.equals(ZhongtongScanType.DELIVERING)) {
            super.setStatus(ExpressStateEnum.DELIVERING.getValue());
            return;
        }
        // 代理收件
        if (scanType.equals(ZhongtongScanType.AGENT)) {
            super.setStatus(ExpressStateEnum.AGENT.getValue());
            return;
        }

        // 退回
        if (scanType.equals(ZhongtongScanType.BACK)
            || scanType.equals(ZhongtongScanType.BACK_SIGNED)) {
            super.setStatus(ExpressStateEnum.BACK.getValue());
            return;
        }

        // 疑难
        if (scanType.equals(ZhongtongScanType.PROBLEM)) {
            super.setStatus(ExpressStateEnum.EXCEPTION.getValue());
            return;
        }

        super.setStatus(ExpressStateEnum.TRANSITING.getValue());
    }

}
