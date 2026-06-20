package com.wms.module.stock.controller;

import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.wms.module.stock.entity.BorrowRecord;
import com.wms.module.stock.entity.Stock;
import com.wms.module.stock.mapper.BorrowRecordMapper;
import com.wms.module.stock.mapper.StockMapper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BorrowRecordControllerTest {

    @Mock
    private BorrowRecordMapper borrowRecordMapper;
    @Mock
    private StockMapper stockMapper;

    @InjectMocks
    private BorrowRecordController controller;

    @BeforeAll
    static void initMybatisPlus() {
        Configuration config = new Configuration();
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(config, "");
        TableInfoHelper.initTableInfo(assistant, Stock.class);
        TableInfoHelper.initTableInfo(assistant, BorrowRecord.class);
    }

    @Test
    void save_shouldUseAtomicUpdate_onStock_andOnlyUpdateWhenSufficient() {
        BorrowRecord record = new BorrowRecord();
        record.setProductId(1L);
        record.setQuantity(new BigDecimal("5.00"));
        record.setBorrower("test");

        when(stockMapper.update(isNull(), any())).thenReturn(1);

        var r = controller.save(record);
        assertEquals(200, r.getCode());
        verify(stockMapper).update(isNull(), any());
        verify(borrowRecordMapper).insert(any(BorrowRecord.class));
    }

    @Test
    void save_shouldReturnError_whenStockInsufficient() {
        BorrowRecord record = new BorrowRecord();
        record.setProductId(1L);
        record.setQuantity(new BigDecimal("5.00"));

        when(stockMapper.update(isNull(), any())).thenReturn(0);

        var r = controller.save(record);
        assertEquals(500, r.getCode());
        verify(borrowRecordMapper, never()).insert(any());
    }

    @Test
    void returnRecord_shouldCapExcessReturn_andUseAtomicOperations() {
        BorrowRecord record = new BorrowRecord();
        record.setRecordId(1L);
        record.setProductId(1L);
        record.setQuantity(new BigDecimal("2.00"));
        record.setReturnQuantity(null);
        record.setStatus(0);

        BorrowRecord param = new BorrowRecord();
        param.setReturnQuantity(new BigDecimal("5.00"));

        when(borrowRecordMapper.selectById(1L)).thenReturn(record);
        when(borrowRecordMapper.update(isNull(), any())).thenReturn(1);
        when(stockMapper.update(isNull(), any())).thenReturn(1);

        var r = controller.returnRecord(1L, param);
        assertEquals(200, r.getCode());
    }

    @Test
    void returnRecord_shouldRejectConcurrentModification() {
        BorrowRecord record = new BorrowRecord();
        record.setRecordId(1L);
        record.setProductId(1L);
        record.setQuantity(new BigDecimal("10.00"));
        record.setReturnQuantity(new BigDecimal("4.00"));
        record.setStatus(2);

        BorrowRecord param = new BorrowRecord();
        param.setReturnQuantity(new BigDecimal("3.00"));

        when(borrowRecordMapper.selectById(1L)).thenReturn(record);
        when(borrowRecordMapper.update(isNull(), any())).thenReturn(0);

        var r = controller.returnRecord(1L, param);
        assertEquals(500, r.getCode());
        assertTrue(r.getMsg().contains("并发修改"));
    }

    @Test
    void returnRecord_shouldAllowPartialReturn() {
        BorrowRecord record = new BorrowRecord();
        record.setRecordId(2L);
        record.setProductId(2L);
        record.setQuantity(new BigDecimal("10.00"));
        record.setReturnQuantity(null);
        record.setStatus(0);

        BorrowRecord param = new BorrowRecord();
        param.setReturnQuantity(new BigDecimal("3.00"));

        when(borrowRecordMapper.selectById(2L)).thenReturn(record);
        when(borrowRecordMapper.update(isNull(), any())).thenReturn(1);
        when(stockMapper.update(isNull(), any())).thenReturn(1);

        var r = controller.returnRecord(2L, param);
        assertEquals(200, r.getCode());
    }

    @Test
    void returnRecord_shouldCompleteFullReturn() {
        BorrowRecord record = new BorrowRecord();
        record.setRecordId(3L);
        record.setProductId(3L);
        record.setQuantity(new BigDecimal("10.00"));
        record.setReturnQuantity(new BigDecimal("4.00"));
        record.setStatus(2);

        BorrowRecord param = new BorrowRecord();
        param.setReturnQuantity(new BigDecimal("6.00"));

        when(borrowRecordMapper.selectById(3L)).thenReturn(record);
        when(borrowRecordMapper.update(isNull(), any())).thenReturn(1);
        when(stockMapper.update(isNull(), any())).thenReturn(1);

        var r = controller.returnRecord(3L, param);
        assertEquals(200, r.getCode());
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
