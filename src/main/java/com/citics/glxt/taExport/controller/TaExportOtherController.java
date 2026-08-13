package com.citics.glxt.taExport.controller;

import com.citics.glxt.authorize.LoginUser;
import com.citics.glxt.authorize.TokenService;
import com.citics.glxt.common.annotation.MethodLog;
import com.citics.glxt.common.json.JSON;
import com.citics.glxt.common.result.ResultModel;
import com.citics.glxt.taExport.entity.CommonRes;
import com.citics.glxt.taExport.entity.MasterfeederFundScheme;
import com.citics.glxt.taExport.model.dto.TaOtherRecordDto;
import com.citics.glxt.taExport.service.TaExportEntryService;
import com.citics.glxt.taExport.service.TaOtherRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Slf4j
@Api(tags={"参数留痕服务-TA其他台账接口"})
@RestController
@RequestMapping("/service/param/ta/export/other")
public class TaExportOtherController {

    @Resource
    private TaExportEntryService taExportEntryService;
    @Resource
    private TaOtherRecordService taOtherRecordService;
    @Resource
    private TokenService tokenService;

    /**
     * TA其他类型台账-单查询
     */
    @ApiOperation(value = "TA其他类型台账-单查询")
    @MethodLog(desc = "TA其他类型台账-单查询")
    @GetMapping("/query/{id}")
    public ResultModel<?> taOtherRecordQueryById(@PathVariable Long id) {
        return ResultModel.success(taOtherRecordService.getOne(id));
    }

    /**
     * TA其他类型台账-分页查询
     */
    @ApiOperation(value = "TA其他类型台账-分页查询")
    @MethodLog(desc = "TA其他类型台账-分页查询")
    @PostMapping("/page")
    public ResultModel<?> taOtherRecordPage(@RequestBody TaOtherRecordDto dto) {
        return ResultModel.success(taOtherRecordService.page(dto));
    }

    /**
     * TA其他类型台账-展示
     */
    @ApiOperation(value = "TA其他类型台账-展示")
    @MethodLog(desc = "TA其他类型台账-展示")
    @PostMapping("/display")
    public ResultModel<?> taOtherRecordDisplay(@RequestBody TaOtherRecordDto dto) {
        return ResultModel.success(taOtherRecordService.display(dto));
    }

    /**
     * TA其他类型台账-分页展示
     */
    @ApiOperation(value = "TA其他类型台账-分页展示")
    @MethodLog(desc = "TA其他类型台账-分页展示")
    @PostMapping("/displayPage")
    public ResultModel<?> taOtherRecordDisplayPage(@RequestBody TaOtherRecordDto dto) {
        return ResultModel.success(taOtherRecordService.displayPage(dto));
    }

    /**
     * TA其他类型台账-生成台账
     */
    @ApiOperation(value = "TA其他类型台账-生成台账")
    @MethodLog(desc = "TA其他类型台账-生成台账")
    @PostMapping("/fetch")
    public ResultModel<?> fetchOtherData(@RequestBody TaOtherRecordDto dto, HttpServletRequest req) {
        LoginUser loginUser = tokenService.getLoginUser(req);
        if (loginUser != null && loginUser.getSysUser() != null) {
            dto.setCreateBy(loginUser.getSysUser().getUserId());
        }
        try {
            String err = taExportEntryService.generateTaOtherRecordData(dto);
            if (StringUtils.isEmpty(err)) {
                return ResultModel.success();
            } else {
                return ResultModel.error("生成失败：" + err);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultModel.error("生成失败：" + e.getMessage());
        }
    }

    /**
     * TA其他类型台账-生成台账前的check方法
     */
    @ApiOperation(value = "TA其他类型台账-生成台账前的check方法")
    @MethodLog(desc = "TA其他类型台账-生成台账前的check方法")
    @PostMapping("/fetch-check")
    public ResultModel<?> fetchCheck(@RequestBody TaOtherRecordDto dto) {
        try {
            List<MasterfeederFundScheme> resList = taExportEntryService.fetchCheck(dto);
            return ResultModel.success(resList);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultModel.error("fetchCheck方法失败：" + e.getMessage());
        }
    }

    /**
     * TA其他类型台账-导出EXCEL
     */
    @ApiOperation(value = "TA其他类型台账-导出EXCEL")
    @MethodLog(desc = "TA其他类型台账-导出EXCEL")
    @PostMapping("/export")
    public ResultModel<?> exportTaOtherDataExcel(@RequestBody TaOtherRecordDto dto, HttpServletRequest req) {
        LoginUser loginUser = tokenService.getLoginUser(req);
        if (loginUser != null && loginUser.getSysUser() != null) {
            dto.setTbr(loginUser.getSysUser().getUserId());
        }
        CommonRes commonRes = taExportEntryService.exportTaOtherDataExcel(dto);
        if (commonRes.getMsg() == null) {
            return ResultModel.success(commonRes.getData());
        } else {
            return ResultModel.error("导出EXCEL失败：" + commonRes.getMsg());
        }
    }

    /**
     * TA其他类型台账-同步TA系统
     */
    @ApiOperation(value = "TA其他类型台账-同步TA系统")
    @MethodLog(desc = "TA其他类型台账-同步TA系统")
    @PostMapping("/sync")
    public ResultModel<?> exportTaOtherDataInterface(@RequestBody TaOtherRecordDto dto, HttpServletRequest req) {
        LoginUser loginUser = tokenService.getLoginUser(req);
        if (loginUser != null && loginUser.getSysUser() != null) {
            dto.setTbr(loginUser.getSysUser().getUserId());
        }
        String errMsg = taExportEntryService.exportTaOtherDataInterface(dto);
        if (errMsg == null) {
            return ResultModel.success();
        } else {
            return ResultModel.error("同步失败：" + errMsg);
        }
    }

    /**
     * TA其他类型台账-修改状态
     */
    @ApiOperation(value = "TA其他类型台账-修改状态")
    @MethodLog(desc = "TA其他类型台账-修改状态")
    @PostMapping("/recover")
    public ResultModel<?> taOtherRecordRecover(@RequestBody TaOtherRecordDto dto) {
        String err = null;
        try {
            err = taExportEntryService.recoverStatus(dto);
        } catch (Exception e) {
            try {
                log.error("TA其他类型台账-修改状态失败, dto={}, err={}", JSON.marshal(dto), e.getMessage());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            err = e.getMessage();
        }

        if (StringUtils.isEmpty(err)) {
            return ResultModel.success();
        } else {
            return ResultModel.error("修改状态失败：" + err);
        }
    }
}

