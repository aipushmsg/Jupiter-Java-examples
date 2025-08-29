package com.jupiter.common.config;

import cn.hutool.core.util.StrUtil;
import cn.hutool.setting.dialect.Props;
import lombok.Getter;

import java.io.File;
import java.nio.file.Paths;

/**
 * Jupiter配置管理类
 */
@Getter
public class JupiterConfig {
    private static Props props;
    
    private final String privateKey;
    private final String rpcUrl;
    private final String apiKey;
    private final String apiBaseUrl;
    
    static {
        try {
            // 首先尝试从classpath加载.env文件
            props = new Props(".env");
        } catch (Exception e) {
            try {
                // 如果classpath中没有找到，则尝试从项目根目录加载
                String projectRoot = Paths.get("").toAbsolutePath().toString();
                File envFile = new File(projectRoot, ".env");
                if (envFile.exists()) {
                    props = new Props(envFile.getAbsolutePath());
                }
            } catch (Exception ex) {
                // 如果所有方法都失败了，抛出异常
                throw new RuntimeException("无法加载配置文件.env或.env文件不存在");
            }
        }
    }
    
    public JupiterConfig() {
        this.privateKey = props.getStr("PRIVATE_KEY");
        this.rpcUrl = props.getStr("RPC_URL");
        this.apiKey = props.getStr("API_KEY");
        
        // 免费用户使用lite-api.jup.ag，付费用户使用api.jup.ag
        this.apiBaseUrl = StrUtil.isNotBlank(apiKey) ? "https://api.jup.ag" : "https://lite-api.jup.ag";
        
        validateConfig();
    }
    
    private void validateConfig() {
        if (StrUtil.isBlank(privateKey)) {
            throw new IllegalStateException("错误：必须在.env文件中设置PRIVATE_KEY或设置PRIVATE_KEY环境变量");
        }
        if (StrUtil.isBlank(rpcUrl)) {
            throw new IllegalStateException("错误：必须在.env文件中设置RPC_URL或设置RPC_URL环境变量");
        }
    }

    public boolean hasApiKey() {
        return StrUtil.isNotBlank(apiKey);
    }
}