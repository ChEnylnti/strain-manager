package com.chenylnti.strainmanager.stage;

import java.util.Map;

public interface StageRecordService {

    StageRecordVO get(String projectId, Integer stageNo);

    StageRecordVO save(String projectId, Integer stageNo, StageRecordRequest request);

    Map<Integer, StageRecordVO> list(String projectId);
}
