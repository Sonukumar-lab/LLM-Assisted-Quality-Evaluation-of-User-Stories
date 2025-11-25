package com.llms;

public interface LLMService {
    String getId();
    String callApi(String userInput) throws Exception;
}
