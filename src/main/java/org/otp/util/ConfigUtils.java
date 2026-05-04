package org.otp.util;

import java.util.Properties;

public class ConfigUtils {

    public static Properties loadConfig(String fileName) {
        Properties props = new Properties();
        try (var inputStream = ConfigUtils.class.getClassLoader()
                .getResourceAsStream(fileName)) {

            if (inputStream == null) {
                throw new RuntimeException("Файл не найден: " + fileName);
            }

            props.load(inputStream);
            return props;

        } catch (Exception e) {
            throw new RuntimeException("Ошибка загрузки: " + fileName, e);
        }
    }

}
