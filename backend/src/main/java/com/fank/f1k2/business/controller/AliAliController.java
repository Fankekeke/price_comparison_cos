package com.fank.f1k2.business.controller;

import cn.hutool.core.date.DateUtil;
import com.alibaba.dashscope.app.Application;
import com.alibaba.dashscope.app.ApplicationParam;
import com.alibaba.dashscope.app.ApplicationResult;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fank.f1k2.business.entity.UserInfo;
import com.fank.f1k2.business.service.IUserInfoService;
import com.fank.f1k2.common.utils.R;
import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversation;
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversationOutput;
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversationParam;
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversationResult;
import com.alibaba.dashscope.common.MultiModalMessage;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/business/ai/")
public class AliAliController {

    @Resource
    private Generation generation;

    @Resource
    private IUserInfoService userInfoService;

    /**
     * 测试demo
     *
     * @param content 用书输入文本内容
     */
    @Async
    public String send(@RequestBody String content, Integer userQuestionsId) throws NoApiKeyException, InputRequiredException {
        ApplicationParam param = ApplicationParam.builder()
                // 若没有配置环境变量，可用百炼API Key将下行替换为：.apiKey("sk-xxx")。但不建议在生产环境中直接将API Key硬编码到代码中，以减少API Key泄露风险。
                .apiKey("sk-8708e79ecd22430997cfa90ec24ad22e")
                .appId("aab575875f5d420bbc53d1464168b03f")
                .prompt(content)
                .build();

        Application application = new Application();
        ApplicationResult result = application.call(param);

        String combinedContent = result.getOutput().getText();
        return combinedContent;
    }

    /**
     * 获取知识图谱
     */
    @GetMapping(value = "queryMindMap")
    public R queryMindMap() throws NoApiKeyException, InputRequiredException {
        ApplicationParam param = ApplicationParam.builder()
                // 若没有配置环境变量，可用百炼API Key将下行替换为：.apiKey("sk-xxx")。但不建议在生产环境中直接将API Key硬编码到代码中，以减少API Key泄露风险。
                .apiKey("sk-8708e79ecd22430997cfa90ec24ad22e")
                .appId("aab575875f5d420bbc53d1464168b03f")
                .prompt("根据现在的知识库返回知识图谱可视化，使用json格式,{ \"nodes\": [ { \"id\": \"n1\", \"name\": \"人工智能\", \"category\": \"学科\", \"value\": 100 }, { \"id\": \"n2\", \"name\": \"机器学习\", \"category\": \"子领域\", \"value\": 80 }, { \"id\": \"n3\", \"name\": \"深度学习\", \"category\": \"子领域\", \"value\": 60 }, { \"id\": \"n4\", \"name\": \"神经网络\", \"category\": \"技术\", \"value\": 50 } ], \"links\": [ { \"source\": \"n1\", \"target\": \"n2\", \"relation\": \"包含\", \"weight\": 1.0 }, { \"source\": \"n2\", \"target\": \"n3\", \"relation\": \"演化自\", \"weight\": 0.8 }, { \"source\": \"n3\", \"target\": \"n4\", \"relation\": \"核心技术\", \"weight\": 0.9 } ], \"categories\": [ { \"name\": \"学科\" }, { \"name\": \"子领域\" }, { \"name\": \"技术\" } ] } 按照此模板来返回多返回点node节点，只返回json数据内容")
                .build();

        Application application = new Application();
        ApplicationResult result = application.call(param);

        String combinedContent = result.getOutput().getText();
        return R.ok(combinedContent);
    }

    @PostMapping(value = "recognitionImage")
    public R recognitionImage(@RequestParam("avatar") MultipartFile file) throws NoApiKeyException, InputRequiredException {
        try {

            // 将图片转为base64字符串
            String imageBase64 = "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(file.getBytes());

            // 3. 构建用户消息
            MultiModalMessage userMessage = MultiModalMessage.builder().role(Role.USER.getValue())
                    .content(Arrays.asList(new HashMap<String, Object>(){{put("image", imageBase64);}},
                            new HashMap<String, Object>(){{put("text", "介绍此？请描述它的特征需要进行哪些步骤，以及各部分价格，600字以内。");}})).build();

            MultiModalConversationParam param = MultiModalConversationParam.builder()
                    .model(MultiModalConversation.Models.QWEN_VL_PLUS)
                    .message(userMessage)
                    .apiKey("sk-fkeeb84a761e0941ad8b8bc9519d419dc0")
                    .build();
            MultiModalConversation conv = new MultiModalConversation();
            MultiModalConversationResult result = conv.call(param);
            MultiModalConversationOutput.Choice ss = result.getOutput().getChoices().get(0);
            String combinedContent = ss.getMessage().getContent().get(0).get("text").toString(); // 合并多个回复内容
            return R.ok(combinedContent);

        } catch (Exception e) {
            System.err.println("API 调用失败: " + e.getMessage());
            e.printStackTrace();
            return R.error(e.getMessage());
        }
    }
}