package com.ktg.mes.pay.mapper;

import com.ktg.mes.pay.domain.PieceRateRule;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

public interface PieceRateRuleMapper {

    PieceRateRule selectById(Long id);

    List<PieceRateRule> selectList(PieceRateRule filter);

    int insert(PieceRateRule rule);

    int update(PieceRateRule rule);

    int deleteByIds(Long[] ids);

    /**
     * 按产品+工序+有效期匹配，按 priority DESC, create_time DESC 排序
     */
    List<PieceRateRule> matchRules(@Param("itemCode") String itemCode,
                                   @Param("processCode") String processCode,
                                   @Param("now") Date now);
}

