package com.crmlite.common;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Patcher {

    protected JsonNode fromString(String jsonString){
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode node;
            node = mapper.readTree(jsonString);
            return node;
        } catch (Throwable thr) {
            throw new RuntimeException("Error occured while parsing json into JsonNode object", thr);
        }
    }

}
