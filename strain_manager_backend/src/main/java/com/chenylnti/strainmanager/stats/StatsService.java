package com.chenylnti.strainmanager.stats;

import com.chenylnti.strainmanager.identity.IdentityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final StatsMapper statsMapper;
    private final IdentityService identityService;

    public StatsOverviewVO overview() {
        return new StatsOverviewVO(
                statsMapper.countProjects(),
                statsMapper.countProjectsByStatus("active"),
                statsMapper.countProjectsByStatus("completed"),
                statsMapper.countProjectsByStatus("archived"),
                statsMapper.countProjectsByStatus("deferred"),
                statsMapper.countStageRecords(),
                statsMapper.countStorageBoxes(),
                statsMapper.countOccupiedWells(),
                identityService.countUsers(),
                statsMapper.countProjectsGroupByStatus(),
                statsMapper.countProjectsGroupByStage()
        );
    }
}
