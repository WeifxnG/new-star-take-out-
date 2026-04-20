package com.sky.service.impl;

import com.sky.common.api.client.OrderFeignClient;
import com.sky.common.api.dto.GoodsSalesDTO;
import com.sky.common.api.dto.OrderMetricsQueryDTO;
import com.sky.common.api.result.Result;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.service.WorkspaceService;
import com.sky.vo.*;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl implements ReportService {

    private static final int ORDER_STATUS_COMPLETED = 5;

    @Autowired
    private OrderFeignClient orderFeignClient;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private WorkspaceService workspaceService;

    /**
     * 钀ヤ笟棰濈粺璁?
     * @param begin
     * @param end
     * @return
     */
    @Override
    public TurnoverReportVO getTurnoverStatistics(LocalDate begin, LocalDate end) {
        //褰撳墠闆嗗悎鐢ㄤ簬瀛樻斁浠巄egin鍒癳nd鑼冨洿鍐呯殑姣忓ぉ鐨勬棩鏈?
        List<LocalDate> dateList = new ArrayList<>();

        dateList.add(begin);

        while (!begin.equals(end)) {
            //鏃ユ湡璁＄畻锛岃绠楁寚瀹氭棩鏈熺殑鍚庝竴澶╁搴旂殑鏃ユ湡
            begin = begin.plusDays(1);
            dateList.add(begin);
        }

        List<Double> turnoverList = new ArrayList<>();
        //瀛樻斁姣忓ぉ鐨勮惀涓氶
        for (LocalDate date : dateList) {
            //鑾峰彇鈥滆繖涓€澶┾€濆叿浣撶殑鏃堕棿 0:00  鍒?4:00
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);

            //鎶婃悳绱㈡潯浠跺鎵樼粰order-service
            Double turnover = sumOrders(beginTime, endTime, ORDER_STATUS_COMPLETED);
            turnover = turnover == null ? 0.0 : turnover;
            turnoverList.add(turnover);
        }
        //灏佽杩斿洖缁撴灉
        return TurnoverReportVO
                .builder()
                .dateList(org.apache.commons.lang3.StringUtils.join(dateList, ","))
                .turnoverList(StringUtils.join(turnoverList, ","))
                .build();
    }


    /**
     * 鐢ㄦ埛缁熻
     * @param begin
     * @param end
     * @return
     */
    @Override
    public UserReportVO getUserStatistics(LocalDate begin, LocalDate end) {
        //瀛樻斁浠巄egin鍒癳nd涔嬮棿鐨勬瘡澶╁搴旂殑鏃ユ湡
        List<LocalDate> dateList = new ArrayList<>();

        dateList.add(begin);

        while (!begin.equals(end)) {
            begin = begin.plusDays(1);
            dateList.add(begin);
        }

        //瀛樻斁姣忓ぉ鏂板鐢ㄦ埛鐨勬暟閲忕殑闆嗗悎
        List<Integer> newUserList = new ArrayList<>();
        //瀛樻斁鎬荤敤鎴锋暟閲忕殑闆嗗悎
        List<Integer> totalUserList = new ArrayList<>();

        for (LocalDate date : dateList) {
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);

            Map map = new HashMap();
            map.put("end", endTime);
    //瀛樻斁姣忓ぉ鐨勬€荤敤鎴锋暟閲?select count(id) from user where create_time < ?
            Integer totalUser = userMapper.countByMap(map);


            map.put("begin", beginTime);
    //瀛樻斁姣忓ぉ鐨勬柊澧炵敤鎴锋暟閲?select count(id) from user where create_time < ? and create_time > ?
            Integer newUser = userMapper.countByMap(map);

            totalUserList.add(totalUser);
            newUserList.add(newUser);
        }

        //灏佽缁撴灉鏁版嵁
        return UserReportVO
                .builder()
                .dateList(StringUtils.join(dateList, ","))
                .totalUserList(StringUtils.join(totalUserList, ","))
                .newUserList(StringUtils.join(newUserList, ","))
                .build();
    }



    /**
     * 缁熻鎸囧畾鏃堕棿鍖洪棿鍐呯殑璁㈠崟鏁版嵁
     * @param begin
     * @param end
     * @return
     */
    public OrderReportVO getOrderStatistics(LocalDate begin, LocalDate end) {
        //瀛樻斁浠巄egin鍒癳nd涔嬮棿鐨勬瘡澶╁搴旂殑鏃ユ湡
        List<LocalDate> dateList = new ArrayList<>();

        dateList.add(begin);

        while (!begin.equals(end)) {
            begin = begin.plusDays(1);
            dateList.add(begin);
        }

        //瀛樻斁姣忓ぉ鐨勮鍗曟€绘暟
        List<Integer> orderCountList = new ArrayList<>();
        //瀛樻斁姣忓ぉ鐨勬湁鏁堣鍗曟暟
        List<Integer> validOrderCountList = new ArrayList<>();

        //閬嶅巻dateList闆嗗悎锛屾煡璇㈡瘡澶╃殑鏈夋晥璁㈠崟鏁板拰璁㈠崟鎬绘暟
        for (LocalDate date : dateList) {
            //鏌ヨ姣忓ぉ鐨勮鍗曟€绘暟 select count(id) from orders where order_time > ? and order_time < ?
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);
            Integer orderCount = getOrderCount(beginTime, endTime, null);

            //鏌ヨ姣忓ぉ鐨勬湁鏁堣鍗曟暟 select count(id) from orders where order_time > ? and order_time < ? and status = 5
            Integer validOrderCount = getOrderCount(beginTime, endTime, ORDER_STATUS_COMPLETED);

            orderCountList.add(orderCount);
            validOrderCountList.add(validOrderCount);
        }

        //璁＄畻鏃堕棿鍖洪棿鍐呯殑璁㈠崟鎬绘暟閲?
        Integer totalOrderCount = orderCountList.stream().reduce(Integer::sum).get();

        //璁＄畻鏃堕棿鍖洪棿鍐呯殑鏈夋晥璁㈠崟鏁伴噺
        Integer validOrderCount = validOrderCountList.stream().reduce(Integer::sum).get();

        Double orderCompletionRate = 0.0;
        if(totalOrderCount != 0){
            //璁＄畻璁㈠崟瀹屾垚鐜?
            orderCompletionRate = validOrderCount.doubleValue() / totalOrderCount;
        }

        return  OrderReportVO.builder()
                .dateList(StringUtils.join(dateList,","))
                .orderCountList(StringUtils.join(orderCountList,","))
                .validOrderCountList(StringUtils.join(validOrderCountList,","))
                .totalOrderCount(totalOrderCount)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .build();
    }

    /**               姝ゆ柟娉曚负涓婇潰鏂规硶鎶藉彇鍑虹殑鏂规硶
     * 鏍规嵁鏉′欢缁熻璁㈠崟鏁伴噺
     * @param begin
     * @param end
     * @param status
     * @return
     */
    private Integer getOrderCount(LocalDateTime begin, LocalDateTime end, Integer status){
        OrderMetricsQueryDTO queryDTO = new OrderMetricsQueryDTO();
        queryDTO.setBegin(begin);
        queryDTO.setEnd(end);
        queryDTO.setStatus(status);

        Integer count = requireData(orderFeignClient.countByCondition(queryDTO), "统计订单数量");
        return count == null ? 0 : count;
    }





    /**
     * 缁熻鎸囧畾鏃堕棿鍖洪棿鍐呯殑閿€閲忔帓鍚嶅墠10
     * @param begin
     * @param end
     * @return
     */
    public SalesTop10ReportVO getSalesTop10(LocalDate begin, LocalDate end) {
        LocalDateTime beginTime = LocalDateTime.of(begin, LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.of(end, LocalTime.MAX);

        OrderMetricsQueryDTO queryDTO = new OrderMetricsQueryDTO();
        queryDTO.setBegin(beginTime);
        queryDTO.setEnd(endTime);
        List<GoodsSalesDTO> salesTop10 = requireData(orderFeignClient.getSalesTop10(queryDTO), "查询销量Top10");
        if (salesTop10 == null) {
            salesTop10 = new ArrayList<>();
        }



        //瀛楄妭娴?
        List<String> names = salesTop10.stream().map(GoodsSalesDTO::getName).collect(Collectors.toList());
        String nameList = StringUtils.join(names, ",");

        List<Integer> numbers = salesTop10.stream().map(GoodsSalesDTO::getNumber).collect(Collectors.toList());
        String numberList = StringUtils.join(numbers, ",");

        //灏佽杩斿洖缁撴灉鏁版嵁
        return SalesTop10ReportVO
                .builder()
                .nameList(nameList)
                .numberList(numberList)
                .build();
    }

    /**
     * 委托 order-service 汇总订单金额。
     *
     * @param begin 开始时间
     * @param end 结束时间
     * @param status 订单状态
     * @return 营业额
     */
    private Double sumOrders(LocalDateTime begin, LocalDateTime end, Integer status) {
        OrderMetricsQueryDTO queryDTO = new OrderMetricsQueryDTO();
        queryDTO.setBegin(begin);
        queryDTO.setEnd(end);
        queryDTO.setStatus(status);
        Double amount = requireData(orderFeignClient.sumByCondition(queryDTO), "汇总订单金额");
        return amount == null ? 0.0 : amount;
    }

    /**
     * 统一校验 Feign 返回结果。
     *
     * @param result 远程结果
     * @param action 操作说明
     * @param <T> 数据类型
     * @return 数据体
     */
    private <T> T requireData(Result<T> result, String action) {
        if (result == null || result.getCode() == null || result.getCode() != 1) {
            String message = result == null ? "远程服务无响应" : result.getMsg();
            throw new IllegalStateException(action + "失败: " + message);
        }
        return result.getData();
    }

    /**
     * 瀵煎嚭杩愯惀鏁版嵁鎶ヨ〃
     * @param response
     */
    @Override
    public void exportBusinessData(HttpServletResponse response) {
        //1. 鏌ヨ鏁版嵁搴擄紝鑾峰彇钀ヤ笟鏁版嵁---鏌ヨ鏈€杩?0澶╃殑杩愯惀鏁版嵁
        LocalDate dateBegin = LocalDate.now().minusDays(30);
        LocalDate dateEnd = LocalDate.now().minusDays(1);

        //鏌ヨ姒傝鏁版嵁
        BusinessDataVO businessDataVO = workspaceService.getBusinessData(LocalDateTime.of(dateBegin, LocalTime.MIN), LocalDateTime.of(dateEnd, LocalTime.MAX));

        //2. 閫氳繃POI灏嗘暟鎹啓鍏ュ埌Excel鏂囦欢涓?
        InputStream in = this.getClass().getClassLoader().getResourceAsStream("template/杩愯惀鏁版嵁鎶ヨ〃妯℃澘.xlsx");

        try {
            //鍩轰簬妯℃澘鏂囦欢鍒涘缓涓€涓柊鐨凟xcel鏂囦欢
            XSSFWorkbook excel = new XSSFWorkbook(in);

            //鑾峰彇琛ㄦ牸鏂囦欢鐨凷heet椤?
            XSSFSheet sheet = excel.getSheet("Sheet1");

            //濉厖鏁版嵁--鏃堕棿
            sheet.getRow(1).getCell(1).setCellValue("时间: " + dateBegin + " 至 " + dateEnd);

            //鑾峰緱绗?琛?
            XSSFRow row = sheet.getRow(3);
            row.getCell(2).setCellValue(businessDataVO.getTurnover());
            row.getCell(4).setCellValue(businessDataVO.getOrderCompletionRate());
            row.getCell(6).setCellValue(businessDataVO.getNewUsers());

            //鑾峰緱绗?琛?
            row = sheet.getRow(4);
            row.getCell(2).setCellValue(businessDataVO.getValidOrderCount());
            row.getCell(4).setCellValue(businessDataVO.getUnitPrice());

            //濉厖鏄庣粏鏁版嵁
            for (int i = 0; i < 30; i++) {
                LocalDate date = dateBegin.plusDays(i);
                //鏌ヨ鏌愪竴澶╃殑钀ヤ笟鏁版嵁
                BusinessDataVO businessData = workspaceService.getBusinessData(LocalDateTime.of(date, LocalTime.MIN), LocalDateTime.of(date, LocalTime.MAX));

                //鑾峰緱鏌愪竴琛?
                row = sheet.getRow(7 + i);
                row.getCell(1).setCellValue(date.toString());
                row.getCell(2).setCellValue(businessData.getTurnover());
                row.getCell(3).setCellValue(businessData.getValidOrderCount());
                row.getCell(4).setCellValue(businessData.getOrderCompletionRate());
                row.getCell(5).setCellValue(businessData.getUnitPrice());
                row.getCell(6).setCellValue(businessData.getNewUsers());
            }

            //3. 閫氳繃杈撳嚭娴佸皢Excel鏂囦欢涓嬭浇鍒板鎴风娴忚鍣?
            ServletOutputStream out = response.getOutputStream();
            excel.write(out);

            //鍏抽棴璧勬簮
            out.close();
            excel.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

