package com.hazchem.supervision.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.dto.disposal.*;
import com.hazchem.supervision.entity.disposal.DisposalRecord;
import com.hazchem.supervision.entity.disposal.TransferManifest;
import com.hazchem.supervision.entity.disposal.WasteRecord;
import com.hazchem.supervision.entity.enterprise.DisposalDetail;
import com.hazchem.supervision.entity.enterprise.Enterprise;
import com.hazchem.supervision.exception.BusinessException;
import com.hazchem.supervision.mapper.disposal.DisposalRecordMapper;
import com.hazchem.supervision.mapper.disposal.TransferManifestMapper;
import com.hazchem.supervision.mapper.disposal.WasteRecordMapper;
import com.hazchem.supervision.mapper.enterprise.DisposalDetailMapper;
import com.hazchem.supervision.mapper.enterprise.EnterpriseMapper;
import com.hazchem.supervision.service.DisposalService;
import com.hazchem.supervision.vo.disposal.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
public class DisposalServiceImpl implements DisposalService {

    private final WasteRecordMapper wasteRecordMapper;
    private final TransferManifestMapper transferManifestMapper;
    private final DisposalRecordMapper disposalRecordMapper;
    private final EnterpriseMapper enterpriseMapper;
    private final DisposalDetailMapper disposalDetailMapper;

    private static final int WASTE_STATUS_PENDING_TRANSFER = 0;
    private static final int WASTE_STATUS_TRANSFERRING = 1;
    private static final int WASTE_STATUS_DISPOSING = 2;
    private static final int WASTE_STATUS_COMPLETED = 3;

    private static final int MANIFEST_STATUS_PENDING_CONFIRM = 0;
    private static final int MANIFEST_STATUS_PENDING_TRANSPORT = 1;
    private static final int MANIFEST_STATUS_TRANSPORTING = 2;
    private static final int MANIFEST_STATUS_PENDING_RECEIVE = 3;
    private static final int MANIFEST_STATUS_RECEIVED = 4;
    private static final int MANIFEST_STATUS_DISPOSING = 5;
    private static final int MANIFEST_STATUS_COMPLETED = 6;

    private static final int DISPOSAL_STATUS_PROCESSING = 1;
    private static final int DISPOSAL_STATUS_COMPLETED = 2;

    private static final int ENTERPRISE_TYPE_DISPOSAL = 5;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addWasteRecord(WasteRecordAddDTO addDTO) {
        WasteRecord wasteRecord = BeanUtil.copyProperties(addDTO, WasteRecord.class);
        wasteRecord.setRecordNo(generateRecordNo());
        wasteRecord.setStatus(WASTE_STATUS_PENDING_TRANSFER);
        wasteRecordMapper.insert(wasteRecord);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateWasteRecord(WasteRecordUpdateDTO updateDTO) {
        WasteRecord wasteRecord = wasteRecordMapper.selectById(updateDTO.getId());
        if (wasteRecord == null) {
            throw new BusinessException("废弃记录不存在");
        }
        if (wasteRecord.getStatus() != WASTE_STATUS_PENDING_TRANSFER) {
            throw new BusinessException("只有待转移状态的记录才能修改");
        }
        WasteRecord updateEntity = BeanUtil.copyProperties(updateDTO, WasteRecord.class);
        wasteRecordMapper.updateById(updateEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteWasteRecord(Long id) {
        WasteRecord wasteRecord = wasteRecordMapper.selectById(id);
        if (wasteRecord == null) {
            throw new BusinessException("废弃记录不存在");
        }
        if (wasteRecord.getStatus() != WASTE_STATUS_PENDING_TRANSFER) {
            throw new BusinessException("只有待转移状态的记录才能删除");
        }
        wasteRecordMapper.deleteById(id);
    }

    @Override
    public WasteRecordVO getWasteRecordById(Long id) {
        WasteRecord wasteRecord = wasteRecordMapper.selectById(id);
        if (wasteRecord == null) {
            throw new BusinessException("废弃记录不存在");
        }
        WasteRecordVO vo = BeanUtil.copyProperties(wasteRecord, WasteRecordVO.class);
        vo.setStatusName(getWasteStatusName(wasteRecord.getStatus()));
        vo.setWasteTypeName(getWasteTypeName(wasteRecord.getWasteType()));

        Enterprise enterprise = enterpriseMapper.selectById(wasteRecord.getEnterpriseId());
        if (enterprise != null) {
            vo.setEnterpriseName(enterprise.getName());
        }

        return vo;
    }

    @Override
    public PageResult<WasteRecordListVO> pageWasteRecords(WasteRecordPageQueryDTO queryDTO) {
        Page<WasteRecord> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<WasteRecord> wrapper = buildWasteQueryWrapper(queryDTO);
        wrapper.orderByDesc(WasteRecord::getCreateTime);
        wasteRecordMapper.selectPage(page, wrapper);

        List<WasteRecordListVO> records = new ArrayList<>();
        for (WasteRecord wasteRecord : page.getRecords()) {
            WasteRecordListVO vo = BeanUtil.copyProperties(wasteRecord, WasteRecordListVO.class);
            vo.setStatusName(getWasteStatusName(wasteRecord.getStatus()));
            vo.setWasteTypeName(getWasteTypeName(wasteRecord.getWasteType()));

            Enterprise enterprise = enterpriseMapper.selectById(wasteRecord.getEnterpriseId());
            if (enterprise != null) {
                vo.setEnterpriseName(enterprise.getName());
            }

            records.add(vo);
        }

        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTransferManifest(TransferManifestCreateDTO createDTO) {
        WasteRecord wasteRecord = wasteRecordMapper.selectById(createDTO.getWasteRecordId());
        if (wasteRecord == null) {
            throw new BusinessException("废弃记录不存在");
        }
        if (wasteRecord.getStatus() != WASTE_STATUS_PENDING_TRANSFER) {
            throw new BusinessException("废弃记录状态不正确，无法生成转移联单");
        }

        Long disposalUnitId = createDTO.getDisposalUnitId();
        if (disposalUnitId == null) {
            disposalUnitId = matchDisposalUnit(wasteRecord.getWasteType());
            if (disposalUnitId == null) {
                throw new BusinessException("未找到具备相应资质的处置单位");
            }
        } else {
            verifyDisposalQualification(disposalUnitId, wasteRecord.getWasteType());
        }

        Enterprise generator = enterpriseMapper.selectById(createDTO.getGeneratorId());
        if (generator == null) {
            throw new BusinessException("产生单位不存在");
        }

        Enterprise disposalUnit = enterpriseMapper.selectById(disposalUnitId);
        if (disposalUnit == null) {
            throw new BusinessException("处置单位不存在");
        }

        TransferManifest manifest = new TransferManifest();
        manifest.setManifestNo(generateManifestNo());
        manifest.setWasteRecordId(wasteRecord.getId());
        manifest.setGeneratorId(createDTO.getGeneratorId());
        manifest.setGeneratorName(generator.getName());
        manifest.setDisposalUnitId(disposalUnitId);
        manifest.setDisposalUnitName(disposalUnit.getName());
        manifest.setTransporterId(createDTO.getTransporterId());

        if (createDTO.getTransporterId() != null) {
            Enterprise transporter = enterpriseMapper.selectById(createDTO.getTransporterId());
            if (transporter != null) {
                manifest.setTransporterName(transporter.getName());
            }
        }

        manifest.setChemicalId(wasteRecord.getChemicalId());
        manifest.setChemicalName(wasteRecord.getChemicalName());
        manifest.setQuantity(wasteRecord.getQuantity());
        manifest.setUnit(wasteRecord.getUnit());
        manifest.setPackageType(createDTO.getPackageType());
        manifest.setWasteCategory(wasteRecord.getHazardCategory());
        manifest.setWasteCode(createDTO.getWasteCode());
        manifest.setTransportRoute(createDTO.getTransportRoute());
        manifest.setExpectedTransportDate(createDTO.getExpectedTransportDate());
        manifest.setStatus(MANIFEST_STATUS_PENDING_CONFIRM);

        transferManifestMapper.insert(manifest);

        wasteRecord.setStatus(WASTE_STATUS_TRANSFERRING);
        wasteRecordMapper.updateById(wasteRecord);

        return manifest.getId();
    }

    @Override
    public TransferManifestVO getTransferManifestById(Long id) {
        TransferManifest manifest = transferManifestMapper.selectById(id);
        if (manifest == null) {
            throw new BusinessException("转移联单不存在");
        }
        TransferManifestVO vo = BeanUtil.copyProperties(manifest, TransferManifestVO.class);
        vo.setStatusName(getManifestStatusName(manifest.getStatus()));
        return vo;
    }

    @Override
    public PageResult<TransferManifestListVO> pageTransferManifests(TransferManifestPageQueryDTO queryDTO) {
        Page<TransferManifest> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<TransferManifest> wrapper = buildManifestQueryWrapper(queryDTO);
        wrapper.orderByDesc(TransferManifest::getCreateTime);
        transferManifestMapper.selectPage(page, wrapper);

        List<TransferManifestListVO> records = new ArrayList<>();
        for (TransferManifest manifest : page.getRecords()) {
            TransferManifestListVO vo = BeanUtil.copyProperties(manifest, TransferManifestListVO.class);
            vo.setStatusName(getManifestStatusName(manifest.getStatus()));
            records.add(vo);
        }

        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transporterConfirmManifest(Long manifestId, Long transporterId, String transporterName) {
        TransferManifest manifest = transferManifestMapper.selectById(manifestId);
        if (manifest == null) {
            throw new BusinessException("转移联单不存在");
        }
        if (manifest.getStatus() != MANIFEST_STATUS_PENDING_CONFIRM) {
            throw new BusinessException("联单状态不正确，无法确认");
        }

        manifest.setTransporterId(transporterId);
        manifest.setTransporterName(transporterName);
        manifest.setStatus(MANIFEST_STATUS_PENDING_TRANSPORT);
        manifest.setTransporterSign(transporterName);
        manifest.setTransporterSignTime(LocalDateTime.now());
        transferManifestMapper.updateById(manifest);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startTransport(Long manifestId) {
        TransferManifest manifest = transferManifestMapper.selectById(manifestId);
        if (manifest == null) {
            throw new BusinessException("转移联单不存在");
        }
        if (manifest.getStatus() != MANIFEST_STATUS_PENDING_TRANSPORT) {
            throw new BusinessException("联单状态不正确，无法开始运输");
        }

        manifest.setStatus(MANIFEST_STATUS_TRANSPORTING);
        manifest.setActualDepartureTime(LocalDateTime.now());
        transferManifestMapper.updateById(manifest);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void receiveManifest(Long manifestId, String receiverName) {
        TransferManifest manifest = transferManifestMapper.selectById(manifestId);
        if (manifest == null) {
            throw new BusinessException("转移联单不存在");
        }
        if (manifest.getStatus() != MANIFEST_STATUS_TRANSPORTING) {
            throw new BusinessException("联单状态不正确，无法接收");
        }

        manifest.setStatus(MANIFEST_STATUS_RECEIVED);
        manifest.setActualArrivalTime(LocalDateTime.now());
        manifest.setReceiverSign(receiverName);
        manifest.setReceiverSignTime(LocalDateTime.now());
        transferManifestMapper.updateById(manifest);

        WasteRecord wasteRecord = wasteRecordMapper.selectById(manifest.getWasteRecordId());
        if (wasteRecord != null) {
            wasteRecord.setStatus(WASTE_STATUS_DISPOSING);
            wasteRecordMapper.updateById(wasteRecord);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startDisposal(Long manifestId) {
        TransferManifest manifest = transferManifestMapper.selectById(manifestId);
        if (manifest == null) {
            throw new BusinessException("转移联单不存在");
        }
        if (manifest.getStatus() != MANIFEST_STATUS_RECEIVED) {
            throw new BusinessException("联单状态不正确，无法开始处置");
        }

        manifest.setStatus(MANIFEST_STATUS_DISPOSING);
        transferManifestMapper.updateById(manifest);

        DisposalRecord disposalRecord = new DisposalRecord();
        disposalRecord.setManifestId(manifestId);
        disposalRecord.setDisposalUnitId(manifest.getDisposalUnitId());
        disposalRecord.setChemicalName(manifest.getChemicalName());
        disposalRecord.setQuantity(manifest.getQuantity());
        disposalRecord.setUnit(manifest.getUnit());
        disposalRecord.setDisposalStartTime(LocalDateTime.now());
        disposalRecord.setStatus(DISPOSAL_STATUS_PROCESSING);
        disposalRecordMapper.insert(disposalRecord);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addDisposalRecord(DisposalRecordAddDTO addDTO) {
        TransferManifest manifest = transferManifestMapper.selectById(addDTO.getManifestId());
        if (manifest == null) {
            throw new BusinessException("转移联单不存在");
        }

        DisposalRecord disposalRecord = BeanUtil.copyProperties(addDTO, DisposalRecord.class);
        if (disposalRecord.getStatus() == null) {
            disposalRecord.setStatus(DISPOSAL_STATUS_PROCESSING);
        }
        disposalRecordMapper.insert(disposalRecord);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeDisposal(Long recordId, String disposalResult) {
        DisposalRecord disposalRecord = disposalRecordMapper.selectById(recordId);
        if (disposalRecord == null) {
            throw new BusinessException("处置记录不存在");
        }
        if (disposalRecord.getStatus() != DISPOSAL_STATUS_PROCESSING) {
            throw new BusinessException("处置记录状态不正确，无法完成");
        }

        disposalRecord.setStatus(DISPOSAL_STATUS_COMPLETED);
        disposalRecord.setDisposalEndTime(LocalDateTime.now());
        disposalRecord.setDisposalResult(disposalResult);
        disposalRecordMapper.updateById(disposalRecord);

        TransferManifest manifest = transferManifestMapper.selectById(disposalRecord.getManifestId());
        if (manifest != null) {
            manifest.setStatus(MANIFEST_STATUS_COMPLETED);
            transferManifestMapper.updateById(manifest);

            WasteRecord wasteRecord = wasteRecordMapper.selectById(manifest.getWasteRecordId());
            if (wasteRecord != null) {
                wasteRecord.setStatus(WASTE_STATUS_COMPLETED);
                wasteRecordMapper.updateById(wasteRecord);
            }
        }
    }

    @Override
    public DisposalRecordVO getDisposalRecordById(Long id) {
        DisposalRecord disposalRecord = disposalRecordMapper.selectById(id);
        if (disposalRecord == null) {
            throw new BusinessException("处置记录不存在");
        }
        DisposalRecordVO vo = BeanUtil.copyProperties(disposalRecord, DisposalRecordVO.class);
        vo.setStatusName(getDisposalStatusName(disposalRecord.getStatus()));

        TransferManifest manifest = transferManifestMapper.selectById(disposalRecord.getManifestId());
        if (manifest != null) {
            vo.setManifestNo(manifest.getManifestNo());
        }

        Enterprise enterprise = enterpriseMapper.selectById(disposalRecord.getDisposalUnitId());
        if (enterprise != null) {
            vo.setDisposalUnitName(enterprise.getName());
        }

        return vo;
    }

    @Override
    public PageResult<DisposalRecordVO> pageDisposalRecords(DisposalRecordPageQueryDTO queryDTO) {
        Page<DisposalRecord> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<DisposalRecord> wrapper = buildDisposalQueryWrapper(queryDTO);
        wrapper.orderByDesc(DisposalRecord::getCreateTime);
        disposalRecordMapper.selectPage(page, wrapper);

        List<DisposalRecordVO> records = new ArrayList<>();
        for (DisposalRecord disposalRecord : page.getRecords()) {
            DisposalRecordVO vo = BeanUtil.copyProperties(disposalRecord, DisposalRecordVO.class);
            vo.setStatusName(getDisposalStatusName(disposalRecord.getStatus()));

            TransferManifest manifest = transferManifestMapper.selectById(disposalRecord.getManifestId());
            if (manifest != null) {
                vo.setManifestNo(manifest.getManifestNo());
            }

            Enterprise enterprise = enterpriseMapper.selectById(disposalRecord.getDisposalUnitId());
            if (enterprise != null) {
                vo.setDisposalUnitName(enterprise.getName());
            }

            records.add(vo);
        }

        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public List<DisposalRecordVO> listDisposalRecordsByManifestId(Long manifestId) {
        LambdaQueryWrapper<DisposalRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DisposalRecord::getManifestId, manifestId);
        wrapper.orderByDesc(DisposalRecord::getCreateTime);
        List<DisposalRecord> list = disposalRecordMapper.selectList(wrapper);

        List<DisposalRecordVO> result = new ArrayList<>();
        for (DisposalRecord disposalRecord : list) {
            DisposalRecordVO vo = BeanUtil.copyProperties(disposalRecord, DisposalRecordVO.class);
            vo.setStatusName(getDisposalStatusName(disposalRecord.getStatus()));
            result.add(vo);
        }
        return result;
    }

    private Long matchDisposalUnit(Integer wasteType) {
        LambdaQueryWrapper<Enterprise> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Enterprise::getType, ENTERPRISE_TYPE_DISPOSAL);
        wrapper.eq(Enterprise::getStatus, 1);
        List<Enterprise> disposalEnterprises = enterpriseMapper.selectList(wrapper);

        disposalEnterprises.sort((e1, e2) -> Long.compare(e1.getId(), e2.getId()));

        for (Enterprise enterprise : disposalEnterprises) {
            if (hasQualification(enterprise.getId(), wasteType)) {
                return enterprise.getId();
            }
        }
        return null;
    }

    private boolean hasQualification(Long enterpriseId, Integer wasteType) {
        LambdaQueryWrapper<DisposalDetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DisposalDetail::getEnterpriseId, enterpriseId);
        DisposalDetail detail = disposalDetailMapper.selectOne(wrapper);
        if (detail == null || StrUtil.isBlank(detail.getDisposalTypes())) {
            return false;
        }
        String wasteTypeName = getWasteTypeName(wasteType);
        if (StrUtil.isBlank(wasteTypeName)) {
            return false;
        }
        return detail.getDisposalTypes().contains(wasteTypeName);
    }

    private void verifyDisposalQualification(Long disposalUnitId, Integer wasteType) {
        Enterprise enterprise = enterpriseMapper.selectById(disposalUnitId);
        if (enterprise == null) {
            throw new BusinessException("处置单位不存在");
        }
        if (enterprise.getType() != ENTERPRISE_TYPE_DISPOSAL) {
            throw new BusinessException("该企业不是废弃处置企业");
        }
        if (!hasQualification(disposalUnitId, wasteType)) {
            throw new BusinessException("该处置单位不具备相应废弃类型的处理资质");
        }
    }

    private LambdaQueryWrapper<WasteRecord> buildWasteQueryWrapper(WasteRecordQueryDTO queryDTO) {
        LambdaQueryWrapper<WasteRecord> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(queryDTO.getRecordNo())) {
            wrapper.like(WasteRecord::getRecordNo, queryDTO.getRecordNo());
        }
        if (queryDTO.getEnterpriseId() != null) {
            wrapper.eq(WasteRecord::getEnterpriseId, queryDTO.getEnterpriseId());
        }
        if (StrUtil.isNotBlank(queryDTO.getChemicalName())) {
            wrapper.like(WasteRecord::getChemicalName, queryDTO.getChemicalName());
        }
        if (queryDTO.getWasteType() != null) {
            wrapper.eq(WasteRecord::getWasteType, queryDTO.getWasteType());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(WasteRecord::getStatus, queryDTO.getStatus());
        }
        return wrapper;
    }

    private LambdaQueryWrapper<TransferManifest> buildManifestQueryWrapper(TransferManifestQueryDTO queryDTO) {
        LambdaQueryWrapper<TransferManifest> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(queryDTO.getManifestNo())) {
            wrapper.like(TransferManifest::getManifestNo, queryDTO.getManifestNo());
        }
        if (queryDTO.getGeneratorId() != null) {
            wrapper.eq(TransferManifest::getGeneratorId, queryDTO.getGeneratorId());
        }
        if (queryDTO.getDisposalUnitId() != null) {
            wrapper.eq(TransferManifest::getDisposalUnitId, queryDTO.getDisposalUnitId());
        }
        if (queryDTO.getTransporterId() != null) {
            wrapper.eq(TransferManifest::getTransporterId, queryDTO.getTransporterId());
        }
        if (StrUtil.isNotBlank(queryDTO.getChemicalName())) {
            wrapper.like(TransferManifest::getChemicalName, queryDTO.getChemicalName());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(TransferManifest::getStatus, queryDTO.getStatus());
        }
        return wrapper;
    }

    private LambdaQueryWrapper<DisposalRecord> buildDisposalQueryWrapper(DisposalRecordQueryDTO queryDTO) {
        LambdaQueryWrapper<DisposalRecord> wrapper = new LambdaQueryWrapper<>();
        if (queryDTO.getManifestId() != null) {
            wrapper.eq(DisposalRecord::getManifestId, queryDTO.getManifestId());
        }
        if (queryDTO.getDisposalUnitId() != null) {
            wrapper.eq(DisposalRecord::getDisposalUnitId, queryDTO.getDisposalUnitId());
        }
        if (StrUtil.isNotBlank(queryDTO.getChemicalName())) {
            wrapper.like(DisposalRecord::getChemicalName, queryDTO.getChemicalName());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(DisposalRecord::getStatus, queryDTO.getStatus());
        }
        return wrapper;
    }

    private String generateRecordNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "WR" + dateStr;
        LambdaQueryWrapper<WasteRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(WasteRecord::getRecordNo, prefix);
        Long count = wasteRecordMapper.selectCount(wrapper);
        int seq = (count != null ? count.intValue() : 0) + 1;
        return prefix + String.format("%04d", seq);
    }

    private String generateManifestNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "TM" + dateStr;
        LambdaQueryWrapper<TransferManifest> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(TransferManifest::getManifestNo, prefix);
        Long count = transferManifestMapper.selectCount(wrapper);
        int seq = (count != null ? count.intValue() : 0) + 1;
        return prefix + String.format("%04d", seq);
    }

    private String getWasteStatusName(Integer status) {
        if (status == null) {
            return null;
        }
        return switch (status) {
            case 0 -> "待转移";
            case 1 -> "转移中";
            case 2 -> "处置中";
            case 3 -> "已完成";
            default -> "未知";
        };
    }

    private String getWasteTypeName(Integer wasteType) {
        if (wasteType == null) {
            return null;
        }
        return switch (wasteType) {
            case 1 -> "废酸";
            case 2 -> "废碱";
            case 3 -> "废有机溶剂";
            case 4 -> "废矿物油";
            case 5 -> "废乳化液";
            case 6 -> "废涂料";
            case 7 -> "废电池";
            case 8 -> "废催化剂";
            case 9 -> "其他危险废物";
            default -> null;
        };
    }

    private String getManifestStatusName(Integer status) {
        if (status == null) {
            return null;
        }
        return switch (status) {
            case 0 -> "待确认";
            case 1 -> "待运输";
            case 2 -> "运输中";
            case 3 -> "待接收";
            case 4 -> "已接收";
            case 5 -> "处置中";
            case 6 -> "已完成";
            default -> "未知";
        };
    }

    private String getDisposalStatusName(Integer status) {
        if (status == null) {
            return null;
        }
        return switch (status) {
            case 1 -> "处置中";
            case 2 -> "已完成";
            default -> "未知";
        };
    }
}
