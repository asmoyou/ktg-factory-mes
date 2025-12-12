package com.ktg.mes.pay.mapper;

import com.ktg.mes.pay.domain.PieceworkRecord;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

public interface PieceworkRecordMapper {

    PieceworkRecord selectById(Long id);

    List<PieceworkRecord> selectList(PieceworkRecord filter);

    int insert(PieceworkRecord record);

    int batchInsert(@Param("records") List<PieceworkRecord> records);

    int updateStatus(@Param("id") Long id, @Param("status") String status, @Param("settleId") Long settleId);

    int updateQuantities(PieceworkRecord record);

    int voidByFeedback(@Param("feedbackId") Long feedbackId);

    List<PieceworkRecord> selectUnsettledByPeriodAndUsers(@Param("from") Date from,
                                                          @Param("to") Date to,
                                                          @Param("userNames") List<String> userNames);
}

