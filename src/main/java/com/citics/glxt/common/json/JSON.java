package com.citics.glxt.common.json;

import com.fasterxml.jackson.core.JsonGenerationException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;

import java.io.IOException;

public class JSON {
    private static ObjectMapper objectMapper = new ObjectMapper();
    private static final ObjectWriter objectWriter = objectMapper.writerWithDefaultPrettyPrinter();
    public static String marshal(Object value) throws Exception{
        try {
            return objectWriter.writeValueAsString(value);
        }catch (JsonGenerationException e){
            throw new Exception(e);
        }catch (JsonMappingException e){
            throw new Exception(e);
        }catch (IOException e){
            throw new Exception(e);
        }
    }
}
