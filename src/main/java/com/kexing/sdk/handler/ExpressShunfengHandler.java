package com.kexing.sdk.handler;

import cn.hutool.http.Header;
import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSON;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;

import com.kexing.sdk.config.ShunfengConfig;
import com.kexing.sdk.constant.CommonConstant;
import com.kexing.sdk.constant.ExpressResponseStatus;
import com.kexing.sdk.enums.ExpressCompanyCodeEnum;
import com.kexing.sdk.enums.ExpressEnum;
import com.kexing.sdk.enums.ExpressStateEnum;
import com.kexing.sdk.model.*;
import com.kexing.sdk.model.sf.*;
import com.kexing.sdk.utils.DateUtils;
import com.kexing.sdk.utils.DigestUtils;
import com.kexing.sdk.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;

/**
 * 顺丰.
 *
 * @author Ze.Wang
 * @since 0.0.1
 */
@Slf4j
public class ExpressShunfengHandler implements ExpressHandler {

    private final ShunfengConfig SFConfig;

    private static final String SUCCESS_FLAG = "A1000";

    private static final int MAX_PRINT_SIZE = 20;

    public ExpressShunfengHandler(ShunfengConfig sfConfig) {
        this.SFConfig = sfConfig;
    }

    /**
     * 查询轨迹信息.
     *
     * @param expressParam 快递号、手机、快递公司编码
     * @return 查询接口
     */
    @Override
    public ExpressResponse<List<ExpressResult>> getExpressInfo(ExpressParam expressParam) {
        String mobile = expressParam.getMobile().trim();
        if (StringUtils.isEmpty(mobile) || mobile.length() < 4) {
            return ExpressResponse.failed("请输入手机号后四位");
        }
        mobile = mobile.substring(mobile.length() - 4);
        Map<String, Object> paramItemsMap = new HashMap<>(5);
        List<String> expressNos = expressParam.getExpressNos();
        paramItemsMap.put("checkPhoneNo", mobile);
        paramItemsMap.put("methodType", "1");
        paramItemsMap.put("trackingType", "1");
        paramItemsMap.put("language", "0");
        paramItemsMap.put("trackingNumber", expressNos);

        String responseData = sendRequest("EXP_RECE_SEARCH_ROUTES", paramItemsMap);
        return disposeResult(responseData, expressParam);

    }

    /**
     * 结果处理.
     *
     * @param responseData 响应
     * @return 处理结果
     */
    private ExpressResponse<List<ExpressResult>> disposeResult(String responseData,
                                                               ExpressParam expressParam) {
        List<String> expressNos = expressParam.getExpressNos();
        ShunfengResult result = JSON.parseObject(responseData, ShunfengResult.class);

        if (!SUCCESS_FLAG.equals(result.getApiResultCode())) {
            return ExpressResponse.failed(result.getApiErrorMsg());
        }

        ApiResultData data = result.getApiResultData();
        if (data == null) {
            return ExpressResponse.failed("顺丰返回数据为空");
        }

        if (!Boolean.TRUE.equals(data.getSuccess())) {
            return ExpressResponse.failed(data.getErrorMsg());
        }

        List<RouteResps> routeResps = Optional.ofNullable(data.getMsgData())
                .map(MsgData::getRouteResps)
                .orElse(Collections.emptyList());

        if (routeResps.isEmpty()) {
            return ExpressResponse.failed(CommonConstant.NO_INFO);
        }

        // 构建 mailNo -> RouteResps 的映射
        Map<String, RouteResps> routeRespsMap = new HashMap<>(routeResps.size());
        for (RouteResps resps : routeResps) {
            routeRespsMap.put(resps.getMailNo(), resps);
        }

        // 构建返回结果列表
        List<ExpressResult> expressResults = new ArrayList<>(expressNos.size());
        for (String expressNo : expressNos) {
            RouteResps resps = routeRespsMap.get(expressNo);
            ExpressResult expressResult = disposeRoute(resps, expressParam, responseData);
            expressResults.add(expressResult);
        }

        return ExpressResponse.ok(expressResults);
    }

    /**
     * 路由处理.
     *
     * @param routeResps   路由信息
     * @param expressParam 快递参数
     * @param responseData 响应
     * @return 处理结果
     */
    private ExpressResult disposeRoute(RouteResps routeResps, ExpressParam expressParam, String responseData) {
        ExpressResult expressResult = new ExpressResult();
        if (expressParam.isViewOriginal()) {
            expressResult.setOriginalResult(responseData);
        }
        expressResult.setCom(ExpressCompanyCodeEnum.SF.getValue());
        expressResult.setNu(routeResps.getMailNo());
        List<Route> routes = routeResps.getRoutes();
        if (routes == null || routes.isEmpty()) {
            expressResult.setState(ExpressStateEnum.NO_INFO.getValue());
            expressResult.setMsg(CommonConstant.NO_INFO);
            return expressResult;
        }
        //默认正序，改为倒序
        Collections.reverse(routes);
        ExpressData latestData = routes.get(0);
        if (expressParam.isViewRoute()) {
            List<ExpressData> data = new ArrayList<>(routes.size());
            data.addAll(routes);
            expressResult.setData(data);
        }
        expressResult.setState(latestData.getStatus());
        if (ExpressStateEnum.SIGNED.getValue().equals(expressResult.getState())) {
            expressResult.setIscheck(CommonConstant.YES);
        }
        return expressResult;
    }

    /**
     * 运费预估.
     *
     * @param expressPriceParam 起始省份、起始城市、目的身份、目的城市、重量、长、宽、高
     * @return 运费
     */
    @Override
    public ExpressResponse<ExpressPriceResult> getExpressPrice(
            ExpressPriceParam expressPriceParam) {
        return ExpressResponse.failed(CommonConstant.NO_SOPPORT);
    }

    /**
     * 创建订单.
     *
     * @param createOrderParam 下单参数，主要包含物品信息、收件人信息、寄件人信息等
     * @return 快递单号等信息
     */
    @Override
    public ExpressResponse<OrderResult> createOrder(CreateOrderParam createOrderParam) {

        Map<String, Object> cargoDetailsMap =
                JSON.parseObject(JSON.toJSONString(createOrderParam.getCargoDetail()), HashMap.class);
        cargoDetailsMap.put("sourceArea", "CHN");

        List<Map<String, Object>> cargoDetailsList = new ArrayList<>();
        cargoDetailsList.add(cargoDetailsMap);

        Map<String, Object> contactInfoSendMap =
                JSON.parseObject(JSON.toJSONString(createOrderParam.getSendContactInfo()),
                        HashMap.class);
        contactInfoSendMap.put("contactType", 1);
        contactInfoSendMap.put("country", "CN");
        Map<String, Object> contactInfoReceiptMap =
                JSON.parseObject(JSON.toJSONString(createOrderParam.getReceiptContactInfo()),
                        HashMap.class);
        contactInfoReceiptMap.put("contactType", 2);
        contactInfoReceiptMap.put("country", "CN");
        List<Map<String, Object>> contactInfoList = new ArrayList<>();
        contactInfoList.add(contactInfoSendMap);
        contactInfoList.add(contactInfoReceiptMap);

        Map<String, Object> paramItemsMap = new HashMap<>();
        paramItemsMap.put("language", "zh-CN");
        paramItemsMap.put("orderId", createOrderParam.getOrderId());
        paramItemsMap.put("cargoDetails", cargoDetailsList);
        paramItemsMap.put("contactInfoList", contactInfoList);
        paramItemsMap.put("cargoDesc", createOrderParam.getCargo());
        paramItemsMap.put("parcelQty", createOrderParam.getCount());
        paramItemsMap.put("payMethod", SFConfig.getPayMethod());
        if (SFConfig.getMonthlyCard() != null) {
            paramItemsMap.put("monthlyCard", SFConfig.getMonthlyCard());
        }
        paramItemsMap.put("expressTypeId", SFConfig.getExpressType());
        if (Objects.equals(createOrderParam.getNeedBack(), ExpressEnum.NEED_SIGN_BACK.getValue()) && createOrderParam.getBackFileType() != null) {
            //签回单，文件类型
            if (ExpressEnum.SIGN_TYPE_FILE.getValue().equals(createOrderParam.getBackFileType())) {
                paramItemsMap.put("isSignBack", ExpressEnum.NEED_SIGN_BACK.getValue());
                paramItemsMap.put("extraInfoList", SFConfig.getExtraList());
            } else if (ExpressEnum.SIGN_TYPE_PHOTO.getValue().equals(createOrderParam.getBackFileType())) {
                paramItemsMap.put("serviceList", SFConfig.getServiceList());
            } else {
                log.error("不支持的签回单类型：{}", createOrderParam.getBackFileType());
            }
        }
        String responseData = sendRequest("EXP_RECE_CREATE_ORDER", paramItemsMap);

        return disposeCreateOrderResult(responseData, createOrderParam.getOrderId());
    }

    /**
     * 结果处理.
     *
     * @param responseData 响应
     * @return 处理结果
     */
    private ExpressResponse<OrderResult> disposeCreateOrderResult(String responseData, String orderId) {
        OrderResult orderResult = new OrderResult();
        orderResult.setOrderId(orderId);
        orderResult.setExpressCode(getExpressCompanyCode());

        ShunfengResult result = JSON.parseObject(responseData, ShunfengResult.class);

        // 校验 API 调用结果
        if (!SUCCESS_FLAG.equals(result.getApiResultCode())) {
            return ExpressResponse.failed(result.getApiErrorMsg());
        }

        ApiResultData data = result.getApiResultData();
        if (data == null) {
            return ExpressResponse.failed("顺丰返回数据为空");
        }

        // 校验业务结果
        if (!Boolean.TRUE.equals(data.getSuccess())) {
            return ExpressResponse.failed(data.getErrorMsg());
        }

        // 获取运单列表
        List<WaybillNoInfo> waybillNoInfoList = Optional.ofNullable(data.getMsgData())
                .map(MsgData::getWaybillNoInfoList)
                .orElse(Collections.emptyList());

        if (waybillNoInfoList.isEmpty()) {
            return ExpressResponse.failed("未返回运单号");
        }

        // 主运单号
        orderResult.setExpressNo(waybillNoInfoList.get(0).getWaybillNo());

        List<String> branchBillNos = new ArrayList<>();
        // 分支运单号（从 offset = 1 开始）
        for (WaybillNoInfo waybillNoInfo: waybillNoInfoList) {
            if (waybillNoInfo.getWaybillType() == 2) {
                branchBillNos.add(waybillNoInfo.getWaybillNo());
            } else if (waybillNoInfo.getWaybillType() == 3) {
                //暂时认为签回单最多只有一张
                orderResult.setSignBackNo(waybillNoInfo.getWaybillNo());
            }
        }

        orderResult.setBranchBillNo(branchBillNos);

        // 返回成功结果
        return ExpressResponse.ok(orderResult);
    }


    /**
     * 打印面单.
     *
     * @param orderResult 下单返回结果
     * @return 面单文件链接等
     */
    @Override
    public ExpressResponse<OrderResult> printOrder(OrderResult orderResult) {

        Map<String, Object> paramItemsMap = new HashMap<>();
        paramItemsMap.put("templateCode", SFConfig.getTemplateCode());
        paramItemsMap.put("version", SFConfig.getPrintVersion());
        paramItemsMap.put("sync", SFConfig.getSync());

        List<Document> allDocuments = new ArrayList<>();
        Integer billNoNum = orderResult.getBranchBillNo().size() + 1;
        Document document = new Document();
        document.setMasterWaybillNo(orderResult.getExpressNo());
        document.setSum(billNoNum);
        allDocuments.add(document);
        int seq = 1;
        for (String branchBillNo : orderResult.getBranchBillNo()) {
            Document branchDoc = new Document();
            branchDoc.setMasterWaybillNo(orderResult.getExpressNo());
            branchDoc.setBranchWaybillNo(branchBillNo);
            branchDoc.setSeq(++seq);
            branchDoc.setSum(billNoNum);
            allDocuments.add(branchDoc);
        }

        // 批量处理
        List<Label> allPrintLabel = new ArrayList<>();
        for (int i = 0; i < allDocuments.size(); i += MAX_PRINT_SIZE) {
            int end = Math.min(i + MAX_PRINT_SIZE, allDocuments.size());
            List<Document> batch = allDocuments.subList(i, end);
            paramItemsMap.put("documents", batch);

            String responseData = sendRequest("COM_RECE_CLOUD_PRINT_WAYBILLS", paramItemsMap);
            ExpressResponse<OrderResult> response = disposePrintOrderResult(responseData, orderResult);

            if (response.getCode() != ExpressResponseStatus.SUCCESS) {
                break; // 任意一批失败则直接返回
            }

            // 合并打印文件结果
            OrderResult result = response.getData();
            if (result != null && result.getLabelList() != null) {
                allPrintLabel.addAll(result.getLabelList());
            }
        }
        orderResult.setLabelList(allPrintLabel);
        return ExpressResponse.ok(orderResult);
    }

    /**
     * 面单打印结果处理.
     *
     * @param responseData 响应
     * @return 处理结果
     */
    private ExpressResponse<OrderResult> disposePrintOrderResult(String responseData, OrderResult orderResult) {
        ShunfengResult result = JSON.parseObject(responseData, ShunfengResult.class);

        // 校验 API 调用结果
        if (!SUCCESS_FLAG.equals(result.getApiResultCode())) {
            return ExpressResponse.failed(result.getApiErrorMsg());
        }

        ApiResultData data = result.getApiResultData();
        if (data == null) {
            return ExpressResponse.failed("顺丰返回数据为空");
        }

        // 校验业务结果
        if (!Boolean.TRUE.equals(data.getSuccess())) {
            return ExpressResponse.failed(data.getErrorMsg());
        }

        List<Label> labelList = Optional.ofNullable(data.getObj())
                .map(Obj::getFiles)
                .orElse(Collections.emptyList())
                .stream()
                .sorted(Comparator.comparing(PrintFile::getPageNo)
                        .thenComparing(PrintFile::getSeqNo))
                .map(f -> new Label(f.getUrl(), f.getToken()))
                .collect(Collectors.toList());

        orderResult.setLabelList(labelList);
        // 返回成功结果
        return ExpressResponse.ok(orderResult);
    }

    private String sendRequest(String serviceCode, Map<String, Object> paramItemsMap) {
        Map<String, Object> paramMap = getBaseParam(serviceCode, paramItemsMap);

        return HttpRequest.post(getRequestUrl())
                .header(Header.CONTENT_TYPE, "application/x-www-form-urlencoded")
                .form(paramMap)
                .execute().body();
    }

    private String getRequestUrl() {
        String requestUrl = "https://sfapi.sf-express.com/std/service";
        if (SFConfig.getIsProduct() == 0) {
            requestUrl = "https://sfapi-sbox.sf-express.com/std/service";
        }
        return requestUrl;
    }

    private Map<String, Object> getBaseParam(String serviceCode,
                                             Map<String, Object> paramItemsMap) {
        Map<String, Object> paramMap = new HashMap<>(6);
        String partnerId = SFConfig.getPartnerId();
        String requestId = UUID.randomUUID().toString();
        Long timestamp = DateUtils.currentTimeMillis();
        String msgDigest = null;
        paramMap.put("partnerID", partnerId);
        paramMap.put("requestID", requestId);
        paramMap.put("serviceCode", serviceCode);
        paramMap.put("timestamp", timestamp);
        String param = JSON.toJSONString(paramItemsMap);
        paramMap.put("msgData", param);

        StringBuilder beforeDigestStr = new StringBuilder(param);
        beforeDigestStr.append(timestamp).append(SFConfig.getCheckWord());
        try {
            msgDigest = URLEncoder.encode(beforeDigestStr.toString(), "UTF-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        msgDigest = Base64.getEncoder().encodeToString(DigestUtils.md5Digest(msgDigest));
        paramMap.put("msgDigest", msgDigest);
        log.info("service: {}, params:{}", serviceCode, paramMap);
        return paramMap;
    }

    /**
     * 获取当前快递公司编码.
     *
     * @return 快递公司编码
     */
    @Override
    public String getExpressCompanyCode() {
        return ExpressCompanyCodeEnum.SF.getValue();
    }

}

