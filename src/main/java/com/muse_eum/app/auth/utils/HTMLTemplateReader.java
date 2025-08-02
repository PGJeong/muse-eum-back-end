package com.muse_eum.app.auth.utils;

import com.muse_eum.app.common.entity.BaseResponseStatus;
import com.muse_eum.app.common.exception.BaseException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

public class HTMLTemplateReader {
    public static String loadTemplateAsString(String templatePath) {
        try {
            Resource resource = new ClassPathResource(templatePath);
            InputStream inputStream = resource.getInputStream();
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new BaseException(BaseResponseStatus.MAIL_SEND_FAIL);
        }
    }
}
