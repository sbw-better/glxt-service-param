package com.citics.glxt.taExport.controller;

import com.citics.glxt.authorize.LoginUser;
import com.citics.glxt.authorize.TokenService;
import com.citics.glxt.common.annotation.MethodLog;
import com.citics.glxt.common.result.ResultModel;
import com.citics.glxt.taExport.domain.TaExportGenRes;
import com.citics.glxt.taExport.model.dto.TaExportGenResDto;
import com.citics.glxt.taExport.service.TaExportEntryService;
import com.citics.glxt.taExport.service.TaExportGenResService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Slf4j
@Api(tags={"参数留痕服务-TA通用接口"})
@RestController
@RequestMapping("/service/param/ta/export/common")
public class TaExportCommonController {

    @Resource
    private TaExportGenResService taExportGenResService;
    @Resource
    private TaExportEntryService taExportEntryService;
    @Resource
    private TokenService tokenService;

    /**
     * 查询参数变更台账-查询台账生成结果
     */
    @ApiOperation(value = "TA通用-查询台账生成结果")
    @MethodLog(desc = "TA通用-查询台账生成结果")
    @PostMapping("/fetch/query")
    public ResultModel<?> getGenerateResult(@RequestBody TaExportGenResDto dto, HttpServletRequest req) {

        LoginUser loginUser = tokenService.getLoginUser(req);
        if (loginUser != null && loginUser.getSysUser() != null) {
            dto.setCreateBy(loginUser.getSysUser().getUserId());
        }

        TaExportGenRes res = new TaExportGenRes();
        if (dto.getCreateBy() != null) {
            List<TaExportGenRes> resList = taExportGenResService.list(dto);
            if (!StringUtils.isEmpty(resList)) {
                res = resList.get(0);
            }
        }
        if (res != null) {
            return ResultModel.success(res);
        } else {
            return ResultModel.error("没有查询到相关信息! ");
        }
    }

    /**
     * TA陆享158代销交易日历预设基金状态Q7文件传送深证通
     */
    @ApiOperation(value = "TA陆享158代销交易日历预设基金状态Q7文件传送深证通")
    @MethodLog(desc = "TA陆享158代销交易日历预设基金状态Q7文件传送深证通")
    @GetMapping("/send/{brokerCode}")
    public ResultModel<?> tradeCalendarProdStatus158(@PathVariable Long brokerCode) {

        String err = null;
        try {
            err = taExportEntryService.tradeCalendarProdStatusSwitch(brokerCode);
        } catch (Exception e) {
            e.printStackTrace();
            err = "出现异常! ";
        }

        if (StringUtils.isEmpty(err)) {
            return ResultModel.success();
        } else {
            return ResultModel.error("发送失败:" , err);
        }
    }

    /**
     * TA各代销机构Q7文件生成并发送
     */
    @ApiOperation(value = "TA各代销机构Q7文件生成并发送")
    @MethodLog(desc = "TA各代销机构Q7文件生成并发送")
    @GetMapping("/q7/send")
    public ResultModel<?> taQ7FileGenerateAndSend() {

        try {
            taExportEntryService.taQ7FileGenerateAndSend();
        } catch (Exception e) {
            e.printStackTrace();
            return ResultModel.error("发送失败:" + e.getMessage());
        }
        return ResultModel.success();
    }

}

