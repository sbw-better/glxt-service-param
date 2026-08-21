package com.citics.glxt.taExport.service.impl;

import com.citics.glxt.taExport.domain.TaOtherRecord;
import com.citics.glxt.taExport.domain.TaOtherRecordContentExcel;
import com.citics.glxt.taExport.service.TaOtherRecordContentExcelService;
import com.citics.glxt.taExport.service.TaOtherRecordService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class TaExportFirstGenerationBatchTest {

    @Mock
    private TaOtherRecordService taOtherRecordService;
    @Mock
    private TaOtherRecordContentExcelService excelContentService;

    private TaExportServiceImpl service;

    @Before
    public void setUp() {
        service = new TaExportServiceImpl();
        ReflectionTestUtils.setField(service, "taOtherRecordService", taOtherRecordService);
        ReflectionTestUtils.setField(service, "taOtherRecordContentExcelService", excelContentService);
    }

    @Test
    public void firstGenerationBatchWritesParentsBeforeChildrenAndReleasesBatchObjects() {
        List<TaOtherRecord> mainRecords = new ArrayList<>(Arrays.asList(mainRecord("U1"), mainRecord("U2")));
        Map<String, List<TaOtherRecordContentExcel>> childMap = new LinkedHashMap<>();
        childMap.put("U1", Arrays.asList(new TaOtherRecordContentExcel(), new TaOtherRecordContentExcel()));
        childMap.put("U2", Arrays.asList(new TaOtherRecordContentExcel()));

        doAnswer(invocation -> {
            List<TaOtherRecord> records = invocation.getArgument(0);
            records.get(0).setId(101L);
            records.get(1).setId(102L);
            return null;
        }).when(taOtherRecordService).addBatch(anyList());

        Integer childCount = ReflectionTestUtils.invokeMethod(
                service, "flushExcelInsertBatch", 60L, 1, mainRecords, childMap);

        assertEquals(Integer.valueOf(3), childCount);
        assertTrue(mainRecords.isEmpty());
        assertTrue(childMap.isEmpty());
        verify(taOtherRecordService).addBatch(anyList());

        ArgumentCaptor<List> childBatches = ArgumentCaptor.forClass(List.class);
        verify(excelContentService).addBatch(childBatches.capture());
        List<TaOtherRecordContentExcel> writtenChildren = new ArrayList<>();
        for (List batch : childBatches.getAllValues()) {
            writtenChildren.addAll(batch);
        }
        assertEquals(Long.valueOf(101L), writtenChildren.get(0).getTpifQtlxtzId());
        assertEquals(Long.valueOf(101L), writtenChildren.get(1).getTpifQtlxtzId());
        assertEquals(Long.valueOf(102L), writtenChildren.get(2).getTpifQtlxtzId());
    }

    private TaOtherRecord mainRecord(String uniqueKey) {
        TaOtherRecord record = new TaOtherRecord();
        record.setUniqueKey(uniqueKey);
        return record;
    }
}
