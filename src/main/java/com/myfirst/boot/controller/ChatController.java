package com.myfirst.boot.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.myfirst.boot.common.result.R;
import com.myfirst.boot.entity.dto.UserQueryDTO;
import com.myfirst.boot.entity.po.ChatMessage;
import com.myfirst.boot.entity.dto.ChatMessageDTO;
import com.myfirst.boot.entity.po.SysUser;
import com.myfirst.boot.service.ChatMessageService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system/chat")

@Api(tags = "聊天推送")
public class ChatController {

    private final ChatMessageService chatMessageService;

    public ChatController(ChatMessageService chatMessageService) {
        this.chatMessageService = chatMessageService;
    }

    /**
     * 查询私聊聊天记录
     */
    @ApiOperation("查询私聊聊天记录")
    @GetMapping("/private/list")
    public List<ChatMessage> getPrivateMsg(@RequestParam Long userId1, @RequestParam Long userId2) {
        return chatMessageService.getPrivateMsg(userId1, userId2);
    }

    /**
     * 查询群聊聊天记录
     */
    @ApiOperation("查询群聊聊天记录")
    @GetMapping("/group/list")
    public List<ChatMessage> getGroupMsg() {
        return chatMessageService.getGroupMsg();
    }

    /**
     * 删除单条消息（逻辑删除）
     */
    @ApiOperation("删除单条消息（逻辑删除）")
    @DeleteMapping("/{id}")
    public String deleteMsg(@PathVariable Long id) {
        boolean success = chatMessageService.deleteMsg(id);
        return success ? "删除成功" : "删除失败";
    }

    /**
     * 后台推送消息给指定用户
     */
    @ApiOperation("后台推送消息给指定用户")
    @PostMapping("/push/private")
    public String pushToUser(@RequestBody ChatMessageDTO dto) {
        chatMessageService.pushMsgToUser(dto);
        return "推送成功";
    }

    /**
     * 后台推送消息给全体在线用户
     */
    @ApiOperation("后台推送消息给全体在线用户")
    @PostMapping("/push/all")
    public String pushToAll(@RequestBody ChatMessageDTO dto) {
        chatMessageService.pushMsgToAll(dto);
        return "推送成功";
    }

    /**
     * 批量标记私聊消息为已读
     */
    @ApiOperation("批量标记私聊消息为已读")
    @PostMapping("/mark-read")
    public String markRead(@RequestBody List<Long> msgIds) {
        chatMessageService.batchMarkRead(msgIds);
        return "标记已读成功";
    }
}
