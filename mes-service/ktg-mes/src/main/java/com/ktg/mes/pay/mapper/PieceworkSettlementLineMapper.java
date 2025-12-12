package com.ktg.mes.pay.mapper;

import com.ktg.mes.pay.domain.PieceworkSettlementLine;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface PieceworkSettlementLineMapper {

    int batchInsert(@Param("lines") List<PieceworkSettlementLine> lines);

    List<PieceworkSettlementLine> selectBySettlementId(Long settlementId);

    int deleteBySettlementId(Long settlementId);
}

