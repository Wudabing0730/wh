package com.wms.module.stock.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wms.module.stock.entity.BorrowRecord;
import com.wms.module.stock.entity.Stock;
import com.wms.module.stock.mapper.BorrowRecordMapper;
import com.wms.module.stock.mapper.StockMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BorrowRecordControllerTest {

    @Mock
    private BorrowRecordMapper borrowRecordMapper;
    @Mock
    private StockMapper stockMapper;

    @InjectMocks
    private BorrowRecordController controller;

    @Test
    void returnRecord_shouldCapExcessReturnAndIncrementStockByCappedAmount_only() {
        BorrowRecord record = new BorrowRecord();
        record.setRecordId(1L);
        record.setProductId(1L);
        record.setQuantity(new BigDecimal("2.00"));
        record.setReturnQuantity(null);
        record.setStatus(0);

        Stock stock = new Stock();
        stock.setStockId(1L);
        stock.setProductId(1L);
        stock.setQuantity(new BigDecimal("10.00"));

        BorrowRecord param = new BorrowRecord();
        param.setReturnQuantity(new BigDecimal("5.00"));

        when(borrowRecordMapper.selectById(1L)).thenReturn(record);
        when(stockMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(stock);

        controller.returnRecord(1L, param);

        ArgumentCaptor<Stock> stockCaptor = ArgumentCaptor.forClass(Stock.class);
        verify(stockMapper).updateById(stockCaptor.capture());
        assertEquals(new BigDecimal("12.00"), stockCaptor.getValue().getQuantity());

        ArgumentCaptor<BorrowRecord> recordCaptor = ArgumentCaptor.forClass(BorrowRecord.class);
        verify(borrowRecordMapper).updateById(recordCaptor.capture());
        assertEquals(new BigDecimal("2.00"), recordCaptor.getValue().getReturnQuantity());
        assertEquals(1, (int) recordCaptor.getValue().getStatus());
    }

    @Test
    void returnRecord_shouldAllowPartialReturn_andTrackCorrectly() {
        BorrowRecord record = new BorrowRecord();
        record.setRecordId(2L);
        record.setProductId(2L);
        record.setQuantity(new BigDecimal("10.00"));
        record.setReturnQuantity(null);
        record.setStatus(0);

        Stock stock = new Stock();
        stock.setStockId(2L);
        stock.setProductId(2L);
        stock.setQuantity(new BigDecimal("50.00"));

        BorrowRecord param = new BorrowRecord();
        param.setReturnQuantity(new BigDecimal("3.00"));

        when(borrowRecordMapper.selectById(2L)).thenReturn(record);
        when(stockMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(stock);

        controller.returnRecord(2L, param);

        ArgumentCaptor<Stock> stockCaptor = ArgumentCaptor.forClass(Stock.class);
        verify(stockMapper).updateById(stockCaptor.capture());
        assertEquals(new BigDecimal("53.00"), stockCaptor.getValue().getQuantity());

        ArgumentCaptor<BorrowRecord> recordCaptor = ArgumentCaptor.forClass(BorrowRecord.class);
        verify(borrowRecordMapper).updateById(recordCaptor.capture());
        assertEquals(new BigDecimal("3.00"), recordCaptor.getValue().getReturnQuantity());
        assertEquals(2, (int) recordCaptor.getValue().getStatus());
    }

    @Test
    void returnRecord_shouldAccumulateWithPreviousPartialReturn_correctly() {
        BorrowRecord record = new BorrowRecord();
        record.setRecordId(3L);
        record.setProductId(3L);
        record.setQuantity(new BigDecimal("10.00"));
        record.setReturnQuantity(new BigDecimal("4.00"));
        record.setStatus(2);

        Stock stock = new Stock();
        stock.setStockId(3L);
        stock.setProductId(3L);
        stock.setQuantity(new BigDecimal("100.00"));

        BorrowRecord param = new BorrowRecord();
        param.setReturnQuantity(new BigDecimal("6.00"));

        when(borrowRecordMapper.selectById(3L)).thenReturn(record);
        when(stockMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(stock);

        controller.returnRecord(3L, param);

        ArgumentCaptor<Stock> stockCaptor = ArgumentCaptor.forClass(Stock.class);
        verify(stockMapper).updateById(stockCaptor.capture());
        assertEquals(new BigDecimal("106.00"), stockCaptor.getValue().getQuantity());

        ArgumentCaptor<BorrowRecord> recordCaptor = ArgumentCaptor.forClass(BorrowRecord.class);
        verify(borrowRecordMapper).updateById(recordCaptor.capture());
        assertEquals(new BigDecimal("10.00"), recordCaptor.getValue().getReturnQuantity());
        assertEquals(1, (int) recordCaptor.getValue().getStatus());
    }

    @Test
    void returnRecord_shouldCumulateOverReturnToStock_byOnlyOutstandingAmount() {
        BorrowRecord record = new BorrowRecord();
        record.setRecordId(4L);
        record.setProductId(4L);
        record.setQuantity(new BigDecimal("5.00"));
        record.setReturnQuantity(new BigDecimal("3.00"));
        record.setStatus(2);

        Stock stock = new Stock();
        stock.setStockId(4L);
        stock.setProductId(4L);
        stock.setQuantity(new BigDecimal("20.00"));

        BorrowRecord param = new BorrowRecord();
        param.setReturnQuantity(new BigDecimal("10.00"));

        when(borrowRecordMapper.selectById(4L)).thenReturn(record);
        when(stockMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(stock);

        controller.returnRecord(4L, param);

        ArgumentCaptor<Stock> stockCaptor = ArgumentCaptor.forClass(Stock.class);
        verify(stockMapper).updateById(stockCaptor.capture());
        assertEquals(new BigDecimal("22.00"), stockCaptor.getValue().getQuantity());

        ArgumentCaptor<BorrowRecord> recordCaptor = ArgumentCaptor.forClass(BorrowRecord.class);
        verify(borrowRecordMapper).updateById(recordCaptor.capture());
        assertEquals(new BigDecimal("5.00"), recordCaptor.getValue().getReturnQuantity());
        assertEquals(1, (int) recordCaptor.getValue().getStatus());
    }

    @Test
    void delete_shouldRejectStatusZero_andStatusTwo() {
        BorrowRecord record0 = new BorrowRecord();
        record0.setRecordId(10L);
        record0.setStatus(0);
        when(borrowRecordMapper.selectById(10L)).thenReturn(record0);
        var r1 = controller.delete(10L);
        assertEquals(500, r1.getCode());

        BorrowRecord record2 = new BorrowRecord();
        record2.setRecordId(11L);
        record2.setStatus(2);
        when(borrowRecordMapper.selectById(11L)).thenReturn(record2);
        var r2 = controller.delete(11L);
        assertEquals(500, r2.getCode());
    }

    @Test
    void delete_shouldAllowStatusOne() {
        BorrowRecord record1 = new BorrowRecord();
        record1.setRecordId(12L);
        record1.setStatus(1);
        when(borrowRecordMapper.selectById(12L)).thenReturn(record1);
        var r = controller.delete(12L);
        assertEquals(200, r.getCode());
        verify(borrowRecordMapper).deleteById(12L);
    }
}
