package com.hazchem.supervision.service;

import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.dto.disposal.*;
import com.hazchem.supervision.vo.disposal.*;

import java.util.List;

public interface DisposalService {

    void addWasteRecord(WasteRecordAddDTO addDTO);

    void updateWasteRecord(WasteRecordUpdateDTO updateDTO);

    void deleteWasteRecord(Long id);

    WasteRecordVO getWasteRecordById(Long id);

    PageResult<WasteRecordListVO> pageWasteRecords(WasteRecordPageQueryDTO queryDTO);

    Long createTransferManifest(TransferManifestCreateDTO createDTO);

    TransferManifestVO getTransferManifestById(Long id);

    PageResult<TransferManifestListVO> pageTransferManifests(TransferManifestPageQueryDTO queryDTO);

    void transporterConfirmManifest(Long manifestId, Long transporterId, String transporterName);

    void startTransport(Long manifestId);

    void receiveManifest(Long manifestId, String receiverName);

    void startDisposal(Long manifestId);

    void addDisposalRecord(DisposalRecordAddDTO addDTO);

    void completeDisposal(Long recordId, String disposalResult);

    DisposalRecordVO getDisposalRecordById(Long id);

    PageResult<DisposalRecordVO> pageDisposalRecords(DisposalRecordPageQueryDTO queryDTO);

    List<DisposalRecordVO> listDisposalRecordsByManifestId(Long manifestId);
}
