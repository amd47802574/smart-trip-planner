package com.zhilvyuntu.backend.config;

import feign.Request;
import org.springframework.context.annotation.Bean;

import java.util.concurrent.TimeUnit;

public class FeignConfig {

  /** 行程生成会调用 LLM + RAG，默认 60s 易超时，延长至 5 分钟。 */
  @Bean
  public Request.Options feignRequestOptions() {
    return new Request.Options(15, TimeUnit.SECONDS, 300, TimeUnit.SECONDS, true);
  }
}
