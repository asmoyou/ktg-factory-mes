package com.ktg.mes.pay.controller;

import com.ktg.common.annotation.Log;
import com.ktg.common.core.controller.BaseController;
import com.ktg.common.core.domain.AjaxResult;
import com.ktg.common.core.page.TableDataInfo;
import com.ktg.common.enums.BusinessType;
import com.ktg.mes.pay.domain.PieceRateRule;
import com.ktg.mes.pay.service.IPieceworkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/mes/pay/rule")
public class PieceRateRuleController extends BaseController {

    @Autowired
    private IPieceworkService pieceworkService;

    @PreAuthorize("@ss.hasPermi('mes:pay:piece:rule:list')")
    @GetMapping("/list")
    public TableDataInfo list(PieceRateRule rule) {
        startPage();
        List<PieceRateRule> list = pieceworkService.selectRuleList(rule);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('mes:pay:piece:rule:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return AjaxResult.success(pieceworkService.selectRule(id));
    }

    @PreAuthorize("@ss.hasPermi('mes:pay:piece:rule:add')")
    @Log(title = "计价规则", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PieceRateRule rule) {
        return toAjax(pieceworkService.insertRule(rule));
    }

    @PreAuthorize("@ss.hasPermi('mes:pay:piece:rule:edit')")
    @Log(title = "计价规则", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PieceRateRule rule) {
        return toAjax(pieceworkService.updateRule(rule));
    }

    @PreAuthorize("@ss.hasPermi('mes:pay:piece:rule:remove')")
    @Log(title = "计价规则", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(pieceworkService.deleteRules(ids));
    }
}

