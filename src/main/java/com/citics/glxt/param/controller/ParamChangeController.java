package com.citics.glxt.param.controller;

import com.citics.glxt.authorize.LoginUser;
import com.citics.glxt.authorize.TokenService;
import com.citics.glxt.common.annotation.MethodLog;
import com.citics.glxt.common.result.ResultModel;
import com.citics.glxt.param.model.dto.ParamChangeDto;
import com.citics.glxt.param.service.ParamChangeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@Slf4j
@Api(tags = {"参数留痕服务-参数记录操作"})
@RestController
@RequestMapping("/service/param/log")
public class ParamChangeController {
    @Resource
    private ParamChangeService paramChangeService;
    @Resource
    private TokenService tokenService;

    @ApiOperation("查询留痕记录")
    @PostMapping("/query")
    public ResultModel<?> query(@RequestBody ParamChangeDto dto){
        return paramChangeService.selectParamChangeList(dto);
    }

    /**
     * 留痕记录-参数还原校验
     */
    @ApiOperation(value = "留痕记录-参数还原校验")
    @MethodLog(desc = "留痕记录-参数还原校验")
    @PostMapping("/revert/check")
    public ResultModel<?> checkRevertParam(@RequestBody ParamChangeDto dto) {
        return paramChangeService.checkRevertParam(dto);
    }

    /**
     * 留痕记录-参数还原
     */
    @ApiOperation(value = "留痕记录-参数还原")
    @MethodLog(desc = "留痕记录-参数还原")
    @PostMapping("/revert")
    public ResultModel<?> revertParam(@RequestBody ParamChangeDto dto, HttpServletRequest req) {
        LoginUser loginUser = tokenService.getLoginUser(req);
        if (loginUser != null && loginUser.getSysUser() != null) {
            dto.setUpdateBy(loginUser.getSysUser().getUserId());
        }
        return paramChangeService.revertParam(dto);
    }

    /**
     * 留痕记录-批量参数还原
     */
    @ApiOperation(value = "留痕记录-批量参数还原")
    @MethodLog(desc = "留痕记录-批量参数还原")
    @PostMapping("/revert/batch")
    public ResultModel<?> batchRevertParam(@RequestBody ParamChangeDto dto, HttpServletRequest req) {
        LoginUser loginUser = tokenService.getLoginUser(req);
        if (loginUser != null && loginUser.getSysUser() != null) {
            dto.setUpdateBy(loginUser.getSysUser().getUserId());
        }
        return paramChangeService.batchRevertParam(dto);
    }
}
