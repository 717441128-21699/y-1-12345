package com.hazchem.supervision.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.dto.enterprise.EnterpriseAddDTO;
import com.hazchem.supervision.dto.enterprise.EnterprisePageQueryDTO;
import com.hazchem.supervision.dto.enterprise.EnterpriseUpdateDTO;
import com.hazchem.supervision.entity.enterprise.*;
import com.hazchem.supervision.exception.BusinessException;
import com.hazchem.supervision.mapper.enterprise.*;
import com.hazchem.supervision.service.EnterpriseService;
import com.hazchem.supervision.vo.enterprise.EnterpriseListVO;
import com.hazchem.supervision.vo.enterprise.EnterpriseVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EnterpriseServiceImpl implements EnterpriseService {

    private final EnterpriseMapper enterpriseMapper;
    private final ProducerDetailMapper producerDetailMapper;
    private final TransporterDetailMapper transporterDetailMapper;
    private final ConsumerDetailMapper consumerDetailMapper;
    private final DisposalDetailMapper disposalDetailMapper;

    private static final int TYPE_PRODUCER = 1;
    private static final int TYPE_STORAGE = 2;
    private static final int TYPE_TRANSPORTER = 3;
    private static final int TYPE_CONSUMER = 4;
    private static final int TYPE_DISPOSAL = 5;

    @Override
    public PageResult<EnterpriseListVO> pageList(EnterprisePageQueryDTO queryDTO) {
        Page<Enterprise> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<Enterprise> wrapper = buildQueryWrapper(queryDTO);
        wrapper.orderByDesc(Enterprise::getCreateTime);
        enterpriseMapper.selectPage(page, wrapper);

        List<EnterpriseListVO> records = new ArrayList<>();
        for (Enterprise enterprise : page.getRecords()) {
            EnterpriseListVO vo = BeanUtil.copyProperties(enterprise, EnterpriseListVO.class);
            vo.setTypeName(getTypeName(enterprise.getType()));
            vo.setRiskLevelName(getRiskLevelName(enterprise.getRiskLevel()));
            records.add(vo);
        }

        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public EnterpriseVO getById(Long id) {
        Enterprise enterprise = enterpriseMapper.selectById(id);
        if (enterprise == null) {
            throw new BusinessException("企业不存在");
        }

        EnterpriseVO vo = BeanUtil.copyProperties(enterprise, EnterpriseVO.class);
        vo.setTypeName(getTypeName(enterprise.getType()));
        vo.setStatusName(getStatusName(enterprise.getStatus()));
        vo.setRiskLevelName(getRiskLevelName(enterprise.getRiskLevel()));

        Integer type = enterprise.getType();
        if (TYPE_PRODUCER == type) {
            ProducerDetail detail = getProducerDetail(id);
            if (detail != null) {
                vo.setProducerDetail(BeanUtil.copyProperties(detail, EnterpriseVO.ProducerDetailVO.class));
            }
        } else if (TYPE_TRANSPORTER == type) {
            TransporterDetail detail = getTransporterDetail(id);
            if (detail != null) {
                vo.setTransporterDetail(BeanUtil.copyProperties(detail, EnterpriseVO.TransporterDetailVO.class));
            }
        } else if (TYPE_CONSUMER == type) {
            ConsumerDetail detail = getConsumerDetail(id);
            if (detail != null) {
                vo.setConsumerDetail(BeanUtil.copyProperties(detail, EnterpriseVO.ConsumerDetailVO.class));
            }
        } else if (TYPE_DISPOSAL == type) {
            DisposalDetail detail = getDisposalDetail(id);
            if (detail != null) {
                vo.setDisposalDetail(BeanUtil.copyProperties(detail, EnterpriseVO.DisposalDetailVO.class));
            }
        }

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(EnterpriseAddDTO addDTO) {
        Enterprise enterprise = BeanUtil.copyProperties(addDTO, Enterprise.class);
        enterpriseMapper.insert(enterprise);

        Long enterpriseId = enterprise.getId();
        Integer type = addDTO.getType();

        if (TYPE_PRODUCER == type && addDTO.getProducerDetail() != null) {
            ProducerDetail detail = BeanUtil.copyProperties(addDTO.getProducerDetail(), ProducerDetail.class);
            detail.setEnterpriseId(enterpriseId);
            producerDetailMapper.insert(detail);
        } else if (TYPE_TRANSPORTER == type && addDTO.getTransporterDetail() != null) {
            TransporterDetail detail = BeanUtil.copyProperties(addDTO.getTransporterDetail(), TransporterDetail.class);
            detail.setEnterpriseId(enterpriseId);
            transporterDetailMapper.insert(detail);
        } else if (TYPE_CONSUMER == type && addDTO.getConsumerDetail() != null) {
            ConsumerDetail detail = BeanUtil.copyProperties(addDTO.getConsumerDetail(), ConsumerDetail.class);
            detail.setEnterpriseId(enterpriseId);
            consumerDetailMapper.insert(detail);
        } else if (TYPE_DISPOSAL == type && addDTO.getDisposalDetail() != null) {
            DisposalDetail detail = BeanUtil.copyProperties(addDTO.getDisposalDetail(), DisposalDetail.class);
            detail.setEnterpriseId(enterpriseId);
            disposalDetailMapper.insert(detail);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(EnterpriseUpdateDTO updateDTO) {
        Enterprise enterprise = enterpriseMapper.selectById(updateDTO.getId());
        if (enterprise == null) {
            throw new BusinessException("企业不存在");
        }

        Enterprise updateEntity = BeanUtil.copyProperties(updateDTO, Enterprise.class);
        enterpriseMapper.updateById(updateEntity);

        Long enterpriseId = updateDTO.getId();
        Integer type = updateDTO.getType() != null ? updateDTO.getType() : enterprise.getType();

        if (TYPE_PRODUCER == type) {
            if (updateDTO.getProducerDetail() != null) {
                ProducerDetail existing = getProducerDetail(enterpriseId);
                ProducerDetail detail = BeanUtil.copyProperties(updateDTO.getProducerDetail(), ProducerDetail.class);
                detail.setEnterpriseId(enterpriseId);
                if (existing != null) {
                    detail.setId(existing.getId());
                    producerDetailMapper.updateById(detail);
                } else {
                    producerDetailMapper.insert(detail);
                }
            }
        } else if (TYPE_TRANSPORTER == type) {
            if (updateDTO.getTransporterDetail() != null) {
                TransporterDetail existing = getTransporterDetail(enterpriseId);
                TransporterDetail detail = BeanUtil.copyProperties(updateDTO.getTransporterDetail(), TransporterDetail.class);
                detail.setEnterpriseId(enterpriseId);
                if (existing != null) {
                    detail.setId(existing.getId());
                    transporterDetailMapper.updateById(detail);
                } else {
                    transporterDetailMapper.insert(detail);
                }
            }
        } else if (TYPE_CONSUMER == type) {
            if (updateDTO.getConsumerDetail() != null) {
                ConsumerDetail existing = getConsumerDetail(enterpriseId);
                ConsumerDetail detail = BeanUtil.copyProperties(updateDTO.getConsumerDetail(), ConsumerDetail.class);
                detail.setEnterpriseId(enterpriseId);
                if (existing != null) {
                    detail.setId(existing.getId());
                    consumerDetailMapper.updateById(detail);
                } else {
                    consumerDetailMapper.insert(detail);
                }
            }
        } else if (TYPE_DISPOSAL == type) {
            if (updateDTO.getDisposalDetail() != null) {
                DisposalDetail existing = getDisposalDetail(enterpriseId);
                DisposalDetail detail = BeanUtil.copyProperties(updateDTO.getDisposalDetail(), DisposalDetail.class);
                detail.setEnterpriseId(enterpriseId);
                if (existing != null) {
                    detail.setId(existing.getId());
                    disposalDetailMapper.updateById(detail);
                } else {
                    disposalDetailMapper.insert(detail);
                }
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Enterprise enterprise = enterpriseMapper.selectById(id);
        if (enterprise == null) {
            throw new BusinessException("企业不存在");
        }

        enterpriseMapper.deleteById(id);

        Integer type = enterprise.getType();
        if (TYPE_PRODUCER == type) {
            LambdaQueryWrapper<ProducerDetail> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ProducerDetail::getEnterpriseId, id);
            producerDetailMapper.delete(wrapper);
        } else if (TYPE_TRANSPORTER == type) {
            LambdaQueryWrapper<TransporterDetail> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(TransporterDetail::getEnterpriseId, id);
            transporterDetailMapper.delete(wrapper);
        } else if (TYPE_CONSUMER == type) {
            LambdaQueryWrapper<ConsumerDetail> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ConsumerDetail::getEnterpriseId, id);
            consumerDetailMapper.delete(wrapper);
        } else if (TYPE_DISPOSAL == type) {
            LambdaQueryWrapper<DisposalDetail> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(DisposalDetail::getEnterpriseId, id);
            disposalDetailMapper.delete(wrapper);
        }
    }

    @Override
    public List<EnterpriseListVO> listByType(Integer type) {
        LambdaQueryWrapper<Enterprise> wrapper = new LambdaQueryWrapper<>();
        if (type != null) {
            wrapper.eq(Enterprise::getType, type);
        }
        wrapper.eq(Enterprise::getStatus, 1);
        wrapper.orderByDesc(Enterprise::getCreateTime);
        List<Enterprise> list = enterpriseMapper.selectList(wrapper);

        List<EnterpriseListVO> result = new ArrayList<>();
        for (Enterprise enterprise : list) {
            EnterpriseListVO vo = BeanUtil.copyProperties(enterprise, EnterpriseListVO.class);
            vo.setTypeName(getTypeName(enterprise.getType()));
            vo.setRiskLevelName(getRiskLevelName(enterprise.getRiskLevel()));
            result.add(vo);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> countByRegion(String regionCode) {
        LambdaQueryWrapper<Enterprise> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(regionCode)) {
            wrapper.likeRight(Enterprise::getRegionCode, regionCode);
        }
        wrapper.select(Enterprise::getRegionCode, Enterprise::getRegionName, Enterprise::getType);
        List<Enterprise> list = enterpriseMapper.selectList(wrapper);

        Map<String, Map<String, Object>> regionMap = new HashMap<>();
        for (Enterprise enterprise : list) {
            if (StrUtil.isBlank(enterprise.getRegionCode())) {
                continue;
            }
            String key = enterprise.getRegionCode();
            Map<String, Object> regionData = regionMap.computeIfAbsent(key, k -> {
                Map<String, Object> map = new HashMap<>();
                map.put("regionCode", enterprise.getRegionCode());
                map.put("regionName", enterprise.getRegionName());
                map.put("total", 0);
                map.put("producerCount", 0);
                map.put("storageCount", 0);
                map.put("transporterCount", 0);
                map.put("consumerCount", 0);
                map.put("disposalCount", 0);
                return map;
            });

            Integer type = enterprise.getType();
            regionData.put("total", (int) regionData.get("total") + 1);

            if (TYPE_PRODUCER == type) {
                regionData.put("producerCount", (int) regionData.get("producerCount") + 1);
            } else if (TYPE_STORAGE == type) {
                regionData.put("storageCount", (int) regionData.get("storageCount") + 1);
            } else if (TYPE_TRANSPORTER == type) {
                regionData.put("transporterCount", (int) regionData.get("transporterCount") + 1);
            } else if (TYPE_CONSUMER == type) {
                regionData.put("consumerCount", (int) regionData.get("consumerCount") + 1);
            } else if (TYPE_DISPOSAL == type) {
                regionData.put("disposalCount", (int) regionData.get("disposalCount") + 1);
            }
        }

        return new ArrayList<>(regionMap.values());
    }

    private LambdaQueryWrapper<Enterprise> buildQueryWrapper(EnterpriseQueryDTO queryDTO) {
        LambdaQueryWrapper<Enterprise> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(queryDTO.getName())) {
            wrapper.like(Enterprise::getName, queryDTO.getName());
        }
        if (queryDTO.getType() != null) {
            wrapper.eq(Enterprise::getType, queryDTO.getType());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(Enterprise::getStatus, queryDTO.getStatus());
        }
        if (queryDTO.getRiskLevel() != null) {
            wrapper.eq(Enterprise::getRiskLevel, queryDTO.getRiskLevel());
        }
        if (StrUtil.isNotBlank(queryDTO.getRegionCode())) {
            wrapper.likeRight(Enterprise::getRegionCode, queryDTO.getRegionCode());
        }
        if (StrUtil.isNotBlank(queryDTO.getCreditCode())) {
            wrapper.like(Enterprise::getCreditCode, queryDTO.getCreditCode());
        }
        return wrapper;
    }

    private ProducerDetail getProducerDetail(Long enterpriseId) {
        LambdaQueryWrapper<ProducerDetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProducerDetail::getEnterpriseId, enterpriseId);
        return producerDetailMapper.selectOne(wrapper);
    }

    private TransporterDetail getTransporterDetail(Long enterpriseId) {
        LambdaQueryWrapper<TransporterDetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TransporterDetail::getEnterpriseId, enterpriseId);
        return transporterDetailMapper.selectOne(wrapper);
    }

    private ConsumerDetail getConsumerDetail(Long enterpriseId) {
        LambdaQueryWrapper<ConsumerDetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ConsumerDetail::getEnterpriseId, enterpriseId);
        return consumerDetailMapper.selectOne(wrapper);
    }

    private DisposalDetail getDisposalDetail(Long enterpriseId) {
        LambdaQueryWrapper<DisposalDetail> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DisposalDetail::getEnterpriseId, enterpriseId);
        return disposalDetailMapper.selectOne(wrapper);
    }

    private String getTypeName(Integer type) {
        if (type == null) {
            return null;
        }
        return switch (type) {
            case 1 -> "生产企业";
            case 2 -> "储存企业";
            case 3 -> "运输企业";
            case 4 -> "使用企业";
            case 5 -> "废弃处置企业";
            default -> "未知";
        };
    }

    private String getStatusName(Integer status) {
        if (status == null) {
            return null;
        }
        return status == 1 ? "正常" : "禁用";
    }

    private String getRiskLevelName(Integer riskLevel) {
        if (riskLevel == null) {
            return null;
        }
        return switch (riskLevel) {
            case 1 -> "低";
            case 2 -> "中";
            case 3 -> "高";
            case 4 -> "极高";
            default -> "未知";
        };
    }
}
