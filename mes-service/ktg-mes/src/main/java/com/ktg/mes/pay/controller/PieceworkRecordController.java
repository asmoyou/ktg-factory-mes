package com.ktg.mes.pay.controller;

import com.ktg.common.annotation.Log;
import com.ktg.common.core.controller.BaseController;
import com.ktg.common.core.domain.AjaxResult;
import com.ktg.common.core.page.TableDataInfo;
import com.ktg.common.enums.BusinessType;
import com.ktg.common.utils.poi.ExcelUtil;
import com.ktg.mes.pay.domain.PieceworkRecord;
import com.ktg.mes.pay.service.IPieceworkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

@RestController
@RequestMapping("/mes/pay/record")
public class PieceworkRecordController extends BaseController {

    @Autowired
    private IPieceworkService pieceworkService;

    @PreAuthorize("@ss.hasPermi('mes:pay:piece:record:list')")
    @GetMapping("/list")
    public TableDataInfo list(PieceworkRecord record) {
        startPage();
        List<PieceworkRecord> list = pieceworkService.selectRecordList(record);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('mes:pay:piece:record:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        PieceworkRecord filter = new PieceworkRecord();
        filter.setId(id);
        List<PieceworkRecord> list = pieceworkService.selectRecordList(filter);
        return list.isEmpty() ? AjaxResult.error("记录不存在") : AjaxResult.success(list.get(0));
    }

    @PreAuthorize("@ss.hasPermi('mes:pay:piece:record:export')")
    @Log(title = "计件明细", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PieceworkRecord record) {
        List<PieceworkRecord> list = pieceworkService.selectRecordList(record);
        ExcelUtil<PieceworkRecord> util = new ExcelUtil<>(PieceworkRecord.class);
        util.exportExcel(response, list, "计件明细");
    }
}

