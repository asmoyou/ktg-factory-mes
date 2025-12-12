package com.ktg.mes.pay.controller;

import com.ktg.common.annotation.Log;
import com.ktg.common.core.controller.BaseController;
import com.ktg.common.core.domain.AjaxResult;
import com.ktg.common.core.page.TableDataInfo;
import com.ktg.common.enums.BusinessType;
import com.ktg.common.utils.poi.ExcelUtil;
import com.ktg.mes.pay.domain.PieceworkSettlement;
import com.ktg.mes.pay.domain.PieceworkSettlementLine;
import com.ktg.mes.pay.service.IPieceworkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/mes/pay/settlement")
public class PieceworkSettlementController extends BaseController {

    @Autowired
    private IPieceworkService pieceworkService;

    @PreAuthorize("@ss.hasPermi('mes:pay:piece:settlement:list')")
    @GetMapping("/list")
    public TableDataInfo list(PieceworkSettlement filter) {
        startPage();
        List<PieceworkSettlement> list = pieceworkService.selectSettlementList(filter);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('mes:pay:piece:settlement:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return AjaxResult.success(pieceworkService.selectSettlement(id));
    }

    @PreAuthorize("@ss.hasPermi('mes:pay:piece:settlement:add')")
    @Log(title = "计件结算", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult generate(@RequestParam("from") Date from,
                               @RequestParam("to") Date to,
                               @RequestParam("userNames") List<String> userNames) {
        return AjaxResult.success(pieceworkService.generateSettlement(from, to, userNames));
    }

    @PreAuthorize("@ss.hasPermi('mes:pay:piece:settlement:edit')")
    @Log(title = "计件结算确认", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/confirm")
    public AjaxResult confirm(@PathVariable Long id) {
        pieceworkService.confirmSettlement(id, getUsername());
        return AjaxResult.success();
    }

    @PreAuthorize("@ss.hasPermi('mes:pay:piece:settlement:remove')")
    @Log(title = "计件结算作废", businessType = BusinessType.DELETE)
    @PutMapping("/{id}/void")
    public AjaxResult voidSettle(@PathVariable Long id) {
        pieceworkService.voidSettlement(id);
        return AjaxResult.success();
    }

    @PreAuthorize("@ss.hasPermi('mes:pay:piece:settlement:export')")
    @Log(title = "计件结算导出", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PieceworkSettlement filter) {
        List<PieceworkSettlement> list = pieceworkService.selectSettlementList(filter);
        ExcelUtil<PieceworkSettlement> util = new ExcelUtil<>(PieceworkSettlement.class);
        util.exportExcel(response, list, "计件结算");
    }
}

