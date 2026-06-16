package com.hazchem.supervision.controller;

import com.hazchem.supervision.common.PageResult;
import com.hazchem.supervision.common.Result;
import com.hazchem.supervision.dto.disposal.TransferManifestCreateDTO;
import com.hazchem.supervision.dto.disposal.TransferManifestPageQueryDTO;
import com.hazchem.supervision.service.DisposalService;
import com.hazchem.supervision.vo.disposal.TransferManifestListVO;
import com.hazchem.supervision.vo.disposal.TransferManifestVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transfer-manifest")
@RequiredArgsConstructor
public class TransferManifestController {

    private final DisposalService disposalService;

    @GetMapping("/page")
    public Result<PageResult<TransferManifestListVO>> page(TransferManifestPageQueryDTO queryDTO) {
        return Result.success(disposalService.pageTransferManifests(queryDTO));
    }

    @GetMapping("/{id}")
    public Result<TransferManifestVO> getById(@PathVariable Long id) {
        return Result.success(disposalService.getTransferManifestById(id));
    }

    @PostMapping
    public Result<Long> create(@Valid @RequestBody TransferManifestCreateDTO createDTO) {
        Long manifestId = disposalService.createTransferManifest(createDTO);
        return Result.success(manifestId);
    }

    @PutMapping("/{id}/transporter-confirm")
    public Result<Void> transporterConfirm(
            @PathVariable Long id,
            @RequestParam Long transporterId,
            @RequestParam String transporterName) {
        disposalService.transporterConfirmManifest(id, transporterId, transporterName);
        return Result.success();
    }

    @PutMapping("/{id}/start-transport")
    public Result<Void> startTransport(@PathVariable Long id) {
        disposalService.startTransport(id);
        return Result.success();
    }

    @PutMapping("/{id}/receive")
    public Result<Void> receive(@PathVariable Long id, @RequestParam String receiverName) {
        disposalService.receiveManifest(id, receiverName);
        return Result.success();
    }

    @PutMapping("/{id}/start-disposal")
    public Result<Void> startDisposal(@PathVariable Long id) {
        disposalService.startDisposal(id);
        return Result.success();
    }
}
