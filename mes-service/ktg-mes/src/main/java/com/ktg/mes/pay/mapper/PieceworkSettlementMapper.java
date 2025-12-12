package com.ktg.mes.pay.mapper;

import com.ktg.mes.pay.domain.PieceworkSettlement;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface PieceworkSettlementMapper {

    PieceworkSettlement selectById(Long id);

    List<PieceworkSettlement> selectList(PieceworkSettlement filter);

    int insert(PieceworkSettlement settlement);

    int update(PieceworkSettlement settlement);

    int deleteByIds(Long[] ids);

    int updateStatus(@Param("id") Long id, @Param("status") String status);
}

