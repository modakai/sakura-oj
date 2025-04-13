package com.sakura.oj.judge.codesandbox;

import com.sakura.oj.judge.codesandbox.model.ExecuteCodeRequest;
import com.sakura.oj.judge.codesandbox.model.ExecuteCodeResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@AllArgsConstructor
public class CodeSandboxProxy implements CodeSandbox {

    private CodeSandbox codeSandbox;

    @Override
    public ExecuteCodeResponse executeCode(ExecuteCodeRequest executeCodeRequest) {
        log.info("-------------代码沙箱请求开始-------------");
        log.info("代码沙箱请求参数：{}", executeCodeRequest);
        ExecuteCodeResponse executeCodeResponse = codeSandbox.executeCode(executeCodeRequest);
        log.info("代码沙箱响应结果：{}", executeCodeResponse);
        log.info("-------------代码沙箱请求结束-------------");
        return executeCodeResponse;
    }
}
