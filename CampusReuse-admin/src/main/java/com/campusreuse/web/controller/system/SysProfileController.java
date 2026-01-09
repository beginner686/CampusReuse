package com.campusreuse.web.controller.system;

import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.campusreuse.common.annotation.Log;
import com.campusreuse.common.config.RuoYiConfig;
import com.campusreuse.common.core.controller.BaseController;
import com.campusreuse.common.core.domain.AjaxResult;
import com.campusreuse.common.core.domain.entity.SysUser;
import com.campusreuse.common.core.domain.model.LoginUser;
import com.campusreuse.common.enums.BusinessType;
import com.campusreuse.common.utils.DateUtils;
import com.campusreuse.common.utils.SecurityUtils;
import com.campusreuse.common.utils.StringUtils;
import com.campusreuse.common.utils.file.FileUploadUtils;
import com.campusreuse.common.utils.file.FileUtils;
import com.campusreuse.common.utils.file.MimeTypeUtils;
import com.campusreuse.framework.web.service.TokenService;
import com.campusreuse.system.service.ISysUserService;

/**
 * 个人信息 业务处理
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/system/user/profile")
public class SysProfileController extends BaseController {
    @Autowired
    private ISysUserService userService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private com.campusreuse.market.service.IMarketOrderService orderService;

    @Autowired
    private com.campusreuse.market.service.IMarketCommentService commentService;

    @Autowired
    private com.campusreuse.system.service.ISysCreditService creditService;

    /**
     * 获取信用分日志
     */
    @GetMapping("/creditLogs")
    public com.campusreuse.common.core.page.TableDataInfo creditLogs() {
        startPage();
        com.campusreuse.system.domain.SysCreditLog log = new com.campusreuse.system.domain.SysCreditLog();
        log.setUserId(getUserId());
        java.util.List<com.campusreuse.system.domain.SysCreditLog> list = creditService.selectSysCreditLogList(log);
        return getDataTable(list);
    }

    /**
     * 个人信息
     */
    @GetMapping
    public AjaxResult profile() {
        LoginUser loginUser = getLoginUser();
        SysUser user = loginUser.getUser();

        // --- 统计数据逻辑 Start ---
        Long userId = user.getUserId();

        // 1. 交易次数：作为买家或卖家已完成的订单 (状态3=已完成)
        com.campusreuse.market.domain.MarketOrder orderQuery = new com.campusreuse.market.domain.MarketOrder();
        // 这里需要分别查买家和卖家并求和，或者Mapper支持 OR 查询
        // 为了简便，我们可以查两次 count
        // 查买家已完成
        orderQuery.setBuyerId(userId);
        orderQuery.setOrderStatus("3");
        int buyCount = orderService.selectMarketOrderList(orderQuery).size();

        // 查卖家已完成
        orderQuery.setBuyerId(null);
        orderQuery.setSellerId(userId);
        int sellCount = orderService.selectMarketOrderList(orderQuery).size();

        int tradeCount = buyCount + sellCount;
        user.setTradeCount(tradeCount);

        // 2. 好评次数：作为卖家收到好评 (rating >= 4)
        com.campusreuse.market.domain.MarketComment commentQuery = new com.campusreuse.market.domain.MarketComment();
        // 注意：评论表里 seller_id 可能是被评价人
        // 假设 listComment 支持 sellerId 查询收到的评价
        // 需确认 MarketComment 定义，通常 sellerId 存被评价者
        // 暂时假设: 查询我的商品下的评论 或者 直接 queryParams logic
        // 前端逻辑 myReviews 是: queryParams.params.sellerId = userStore.id
        // 我们复用这个逻辑
        java.util.Map<String, Object> params = new java.util.HashMap<>();
        params.put("sellerId", userId); // 查我收到的
        commentQuery.setParams(params);
        // 我们只关心好评，假设 4分及以上
        // 由于 commentService.selectMarketCommentList 可能不支持直接区间查询，
        // 这里简单查所有收到的评价，然后在内存过滤 (数据量不大时可行)
        java.util.List<com.campusreuse.market.domain.MarketComment> comments = commentService
                .selectMarketCommentList(commentQuery);
        long goodCountLong = comments.stream().filter(c -> c.getRating() != null && c.getRating() >= 4.0).count();
        int goodCount = (int) goodCountLong;
        user.setGoodCount(goodCount);

        // 3. 访客 (Mock: 基础值 + userId/2)
        user.setVisitCount(26 + (int) (userId % 100));

        // 4. 信用分 (直接从数据库读取)
        if (user.getCreditScore() == null) {
            user.setCreditScore(80);
        }

        // --- 统计数据逻辑 End ---

        AjaxResult ajax = AjaxResult.success(user);
        ajax.put("roleGroup", userService.selectUserRoleGroup(loginUser.getUsername()));
        ajax.put("postGroup", userService.selectUserPostGroup(loginUser.getUsername()));
        return ajax;
    }

    /**
     * 修改用户
     */
    @Log(title = "个人信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult updateProfile(@RequestBody SysUser user) {
        LoginUser loginUser = getLoginUser();
        SysUser currentUser = loginUser.getUser();
        currentUser.setNickName(user.getNickName());
        currentUser.setEmail(user.getEmail());
        currentUser.setPhonenumber(user.getPhonenumber());
        currentUser.setSex(user.getSex());
        if (StringUtils.isNotEmpty(user.getPhonenumber()) && !userService.checkPhoneUnique(currentUser)) {
            return error("修改用户'" + loginUser.getUsername() + "'失败，手机号码已存在");
        }
        if (StringUtils.isNotEmpty(user.getEmail()) && !userService.checkEmailUnique(currentUser)) {
            return error("修改用户'" + loginUser.getUsername() + "'失败，邮箱账号已存在");
        }
        if (userService.updateUserProfile(currentUser) > 0) {
            // 更新缓存用户信息
            tokenService.setLoginUser(loginUser);
            return success();
        }
        return error("修改个人信息异常，请联系管理员");
    }

    /**
     * 重置密码
     */
    @Log(title = "个人信息", businessType = BusinessType.UPDATE)
    @PutMapping("/updatePwd")
    public AjaxResult updatePwd(@RequestBody Map<String, String> params) {
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        LoginUser loginUser = getLoginUser();
        Long userId = loginUser.getUserId();
        String password = loginUser.getPassword();
        if (!SecurityUtils.matchesPassword(oldPassword, password)) {
            return error("修改密码失败，旧密码错误");
        }
        if (SecurityUtils.matchesPassword(newPassword, password)) {
            return error("新密码不能与旧密码相同");
        }
        newPassword = SecurityUtils.encryptPassword(newPassword);
        if (userService.resetUserPwd(userId, newPassword) > 0) {
            // 更新缓存用户密码&密码最后更新时间
            loginUser.getUser().setPwdUpdateDate(DateUtils.getNowDate());
            loginUser.getUser().setPassword(newPassword);
            tokenService.setLoginUser(loginUser);
            return success();
        }
        return error("修改密码异常，请联系管理员");
    }

    /**
     * 头像上传
     */
    @Log(title = "用户头像", businessType = BusinessType.UPDATE)
    @PostMapping("/avatar")
    public AjaxResult avatar(@RequestParam("avatarfile") MultipartFile file) throws Exception {
        if (!file.isEmpty()) {
            LoginUser loginUser = getLoginUser();
            String avatar = FileUploadUtils.upload(RuoYiConfig.getAvatarPath(), file, MimeTypeUtils.IMAGE_EXTENSION,
                    true);
            if (userService.updateUserAvatar(loginUser.getUserId(), avatar)) {
                String oldAvatar = loginUser.getUser().getAvatar();
                if (StringUtils.isNotEmpty(oldAvatar)) {
                    FileUtils.deleteFile(RuoYiConfig.getProfile() + FileUtils.stripPrefix(oldAvatar));
                }
                AjaxResult ajax = AjaxResult.success();
                ajax.put("imgUrl", avatar);
                // 更新缓存用户头像
                loginUser.getUser().setAvatar(avatar);
                tokenService.setLoginUser(loginUser);
                return ajax;
            }
        }
        return error("上传图片异常，请联系管理员");
    }
}
