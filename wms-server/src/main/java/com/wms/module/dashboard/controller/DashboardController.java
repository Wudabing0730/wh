package com.wms.module.dashboard.controller;

import com.wms.common.R;
import com.wms.module.inbound.entity.InboundOrder;
import com.wms.module.inbound.mapper.InboundOrderMapper;
import com.wms.module.outbound.entity.OutboundOrder;
import com.wms.module.outbound.mapper.OutboundOrderMapper;
import com.wms.module.stock.entity.InventoryCheck;
import com.wms.module.stock.entity.Stock;
import com.wms.module.stock.mapper.InventoryCheckMapper;
import com.wms.module.stock.mapper.StockMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private StockMapper stockMapper;
    @Autowired
    private InboundOrderMapper inboundMapper;
    @Autowired
    private OutboundOrderMapper outboundMapper;
    @Autowired
    private InventoryCheckMapper checkMapper;

    @GetMapping("/overview")
    public R<?> overview() {
        Map<String, Object> data = new HashMap<>();

        List<Stock> stocks = stockMapper.selectList(null);
        int totalProducts = stocks.size();
        BigDecimal totalQuantity = stocks.stream()
                .map(s -> s.getQuantity() != null ? s.getQuantity() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        data.put("totalProducts", totalProducts);
        data.put("totalQuantity", totalQuantity);

        Long pendingInbound = inboundMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<InboundOrder>()
                        .eq(InboundOrder::getStatus, 0));
        Long pendingOutbound = outboundMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<OutboundOrder>()
                        .eq(OutboundOrder::getStatus, 0));
        Long pendingCheck = checkMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<InventoryCheck>()
                        .eq(InventoryCheck::getStatus, 0));

        data.put("pendingInbound", pendingInbound);
        data.put("pendingOutbound", pendingOutbound);
        data.put("pendingCheck", pendingCheck);

        return R.ok(data);
    }

    @GetMapping("/charts")
    public R<?> charts() {
        Map<String, Object> data = new HashMap<>();

        List<Stock> stocks = stockMapper.selectList(null);
        List<Map<String, Object>> stockList = new ArrayList<>();
        for (Stock s : stocks) {
            Map<String, Object> item = new HashMap<>();
            item.put("productId", s.getProductId());
            item.put("quantity", s.getQuantity());
            stockList.add(item);
        }
        data.put("stockDistribution", stockList);

        Long inboundCount = inboundMapper.selectCount(null);
        Long outboundCount = outboundMapper.selectCount(null);
        data.put("inboundCount", inboundCount);
        data.put("outboundCount", outboundCount);

        return R.ok(data);
    }
}
