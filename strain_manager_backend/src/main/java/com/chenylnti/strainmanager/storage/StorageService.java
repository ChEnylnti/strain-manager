package com.chenylnti.strainmanager.storage;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chenylnti.strainmanager.auth.AuthenticatedUser;
import com.chenylnti.strainmanager.common.BusinessException;
import com.chenylnti.strainmanager.project.ProjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StorageService {

    private final StorageBoxMapper boxMapper;
    private final StorageBoxWellMapper wellMapper;
    private final ProjectMapper projectMapper;

    public List<StorageBoxVO> listBoxes() {
        return boxMapper.selectList(new LambdaQueryWrapper<StorageBox>()
                        .isNull(StorageBox::getDeletedAt)
                        .orderByAsc(StorageBox::getSortOrder)
                        .orderByDesc(StorageBox::getCreatedAt))
                .stream()
                .map(box -> StorageBoxVO.from(box, listWells(box.getId())))
                .toList();
    }

    @Transactional
    public StorageBoxVO createBox(CreateStorageBoxRequest request, Authentication authentication) {
        var now = OffsetDateTime.now();
        var box = new StorageBox();
        box.setId(UUID.randomUUID().toString());
        box.setName(request.name());
        box.setType(request.type() == null || request.type().isBlank() ? "other" : request.type());
        box.setRowsCount(request.rowsCount() == null ? 9 : request.rowsCount());
        box.setColsCount(request.colsCount() == null ? 9 : request.colsCount());
        box.setDescription(request.description());
        box.setSortOrder(0);
        box.setCreatedBy(currentUserId(authentication));
        box.setCreatedAt(now);
        box.setUpdatedAt(now);
        boxMapper.insert(box);
        return StorageBoxVO.from(box, List.of());
    }

    @Transactional
    public StorageWellVO placeProject(
            String boxId,
            String wellCode,
            PlaceWellRequest request,
            Authentication authentication
    ) {
        var box = requireBox(boxId);
        validateWellCode(box, wellCode);
        var project = projectMapper.selectById(request.projectId());

        if (project == null || project.getDeletedAt() != null) {
            throw new BusinessException(40401, "项目不存在");
        }

        var existingWell = wellMapper.selectOne(new LambdaQueryWrapper<StorageBoxWell>()
                .eq(StorageBoxWell::getBoxId, boxId)
                .eq(StorageBoxWell::getWellCode, wellCode));

        if (existingWell != null) {
            throw new BusinessException(40901, "该孔位已占用");
        }

        var well = new StorageBoxWell();
        well.setId(UUID.randomUUID().toString());
        well.setBoxId(boxId);
        well.setWellCode(wellCode);
        well.setProjectId(project.getId());
        well.setProjectNameSnapshot(project.getName());
        well.setStageSnapshot(project.getCurrentStage());
        well.setPlacedBy(currentUserId(authentication));
        well.setPlacedAt(OffsetDateTime.now());
        well.setRemark(request.remark());
        wellMapper.insert(well);
        return StorageWellVO.from(well);
    }

    @Transactional
    public void removeWell(String boxId, String wellCode) {
        wellMapper.delete(new LambdaQueryWrapper<StorageBoxWell>()
                .eq(StorageBoxWell::getBoxId, boxId)
                .eq(StorageBoxWell::getWellCode, wellCode));
    }

    private List<StorageWellVO> listWells(String boxId) {
        return wellMapper.selectList(new LambdaQueryWrapper<StorageBoxWell>()
                        .eq(StorageBoxWell::getBoxId, boxId)
                        .orderByAsc(StorageBoxWell::getWellCode))
                .stream()
                .map(StorageWellVO::from)
                .toList();
    }

    private StorageBox requireBox(String boxId) {
        var box = boxMapper.selectById(boxId);

        if (box == null || box.getDeletedAt() != null) {
            throw new BusinessException(40401, "菌种盒不存在");
        }

        return box;
    }

    private void validateWellCode(StorageBox box, String wellCode) {
        if (wellCode == null || !wellCode.matches("^[A-Z][0-9]{1,2}$")) {
            throw new BusinessException(40001, "孔位格式不正确");
        }

        var row = wellCode.charAt(0) - 'A' + 1;
        var col = Integer.parseInt(wellCode.substring(1));
        if (row < 1 || row > box.getRowsCount() || col < 1 || col > box.getColsCount()) {
            throw new BusinessException(40001, "孔位超出菌种盒范围");
        }
    }

    private String currentUserId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof AuthenticatedUser user) {
            return user.id();
        }
        return null;
    }
}
